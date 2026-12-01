package dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class LineaVentaTienda extends EntidadDominio {
    private final VentaTienda venta;
    private final Producto producto;
    private final int numeroOrden;
    private final BigDecimal cantidad;
    private final BigDecimal precioUnitario;
    private final BigDecimal importe;
    private final List<DevolucionTienda> devoluciones = new ArrayList<>();

    LineaVentaTienda(Long id, VentaTienda venta, Producto producto, int numeroOrden, BigDecimal cantidad) {
        super(id);
        this.venta = Objects.requireNonNull(venta, "La venta es obligatoria.");
        this.producto = Objects.requireNonNull(producto, "El producto es obligatorio.");
        if (numeroOrden <= 0) {
            throw new IllegalArgumentException("El número de orden debe ser positivo.");
        }
        if (!ReglasDominio.mismoObjetoOId(producto.getGasolinera(), venta.getGasolinera())) {
            throw new IllegalArgumentException("El producto debe pertenecer a la gasolinera de la venta.");
        }
        if (producto.getEstadoComercializacion() != EstadoComercializacion.ACTIVO) {
            throw new IllegalArgumentException("No se puede vender un producto retirado.");
        }
        producto.validarAltaCompleta();
        this.numeroOrden = numeroOrden;
        this.cantidad = producto.normalizarCantidad(cantidad);
        this.precioUnitario = producto.getPrecioVenta();
        this.importe = ReglasDominio.importeCalculado(this.cantidad, precioUnitario);
        venta.agregarLineaInterna(this);
    }

    public VentaTienda getVenta() { return venta; }
    public Producto getProducto() { return producto; }
    public int getNumeroOrden() { return numeroOrden; }
    public BigDecimal getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getImporte() { return importe; }
    public List<DevolucionTienda> getDevoluciones() {
        return Collections.unmodifiableList(devoluciones);
    }

    public DevolucionTienda registrarDevolucion(Long id, BigDecimal cantidad,
                                                String motivo, LocalDateTime fechaHora,
                                                Empleado empleadoAcepta,
                                                boolean aptaParaVolverAVender) {
        if (venta.getEstadoCobro() != EstadoCobro.PAGADA) {
            throw new IllegalStateException("Solo se pueden devolver líneas de ventas pagadas.");
        }
        Objects.requireNonNull(empleadoAcepta, "El empleado que acepta es obligatorio.");
        if (!ReglasDominio.mismoObjetoOId(
                empleadoAcepta.getGasolinera(), venta.getGasolinera())) {
            throw new IllegalArgumentException("El empleado debe pertenecer a la gasolinera de la venta.");
        }
        if (fechaHora == null || fechaHora.isBefore(venta.getFechaHora())) {
            throw new IllegalArgumentException("La fecha de devolución no puede preceder a la venta.");
        }
        BigDecimal cantidadValidada = producto.normalizarCantidad(cantidad);
        BigDecimal cantidadDevuelta = devoluciones.stream()
                .map(DevolucionTienda::getCantidad)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (cantidadDevuelta.add(cantidadValidada).compareTo(this.cantidad) > 0) {
            throw new IllegalArgumentException("La cantidad devuelta supera la cantidad comprada.");
        }
        BigDecimal yaReintegrado = devoluciones.stream()
                .map(DevolucionTienda::getImporteReintegrado)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
        BigDecimal importeCalculado = cantidadValidada.multiply(precioUnitario)
                .setScale(2, ReglasDominio.REDONDEO);
        BigDecimal saldo = importe.subtract(yaReintegrado).setScale(2, ReglasDominio.REDONDEO);
        BigDecimal importeReintegrado = importeCalculado.min(saldo);
        if (importeReintegrado.signum() <= 0) {
            throw new IllegalArgumentException("La devolución no genera un importe reintegrable positivo.");
        }
        DevolucionTienda devolucion = new DevolucionTienda(
                id, this, cantidadValidada, motivo, fechaHora, empleadoAcepta,
                importeReintegrado, aptaParaVolverAVender);
        devoluciones.add(devolucion);
        return devolucion;
    }
}
