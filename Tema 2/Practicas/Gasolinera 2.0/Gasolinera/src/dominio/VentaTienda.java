package dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class VentaTienda extends EntidadDominio {
    private final String referenciaTicket;
    private final Gasolinera gasolinera;
    private final Empleado empleado;
    private final Cliente cliente;
    private final LocalDateTime fechaHora;
    private final List<LineaVentaTienda> lineas = new ArrayList<>();
    private final List<PagoTienda> pagos = new ArrayList<>();
    private boolean registrada;

    public VentaTienda(Long id, String referenciaTicket, Gasolinera gasolinera,
                       Empleado empleado, Cliente cliente, LocalDateTime fechaHora) {
        super(id);
        this.referenciaTicket = ReglasDominio.obligatorio(referenciaTicket, "La referencia de ticket");
        this.gasolinera = Objects.requireNonNull(gasolinera, "La gasolinera es obligatoria.");
        this.empleado = Objects.requireNonNull(empleado, "El empleado es obligatorio.");
        if (!ReglasDominio.mismoObjetoOId(empleado.getGasolinera(), gasolinera)) {
            throw new IllegalArgumentException("El empleado debe pertenecer a la gasolinera de la venta.");
        }
        this.cliente = cliente;
        this.fechaHora = Objects.requireNonNull(fechaHora, "La fecha de venta es obligatoria.");
    }

    public String getReferenciaTicket() { return referenciaTicket; }
    public Gasolinera getGasolinera() { return gasolinera; }
    public Empleado getEmpleado() { return empleado; }
    public Cliente getCliente() { return cliente; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public boolean isRegistrada() { return registrada; }

    public List<LineaVentaTienda> getLineas() {
        return Collections.unmodifiableList(lineas);
    }

    public List<PagoTienda> getPagos() {
        return Collections.unmodifiableList(pagos);
    }

    public LineaVentaTienda agregarLinea(Long id, Producto producto, int numeroOrden, BigDecimal cantidad) {
        if (registrada) {
            throw new IllegalStateException("No se pueden modificar las líneas de una venta registrada.");
        }
        if (lineas.stream().anyMatch(l -> l.getNumeroOrden() == numeroOrden)) {
            throw new IllegalArgumentException("El número de orden ya existe en este ticket.");
        }
        return new LineaVentaTienda(id, this, producto, numeroOrden, cantidad);
    }

    void agregarLineaInterna(LineaVentaTienda linea) {
        lineas.add(linea);
    }

    public void registrar() {
        if (registrada) {
            throw new IllegalStateException("La venta ya está registrada.");
        }
        if (lineas.isEmpty()) {
            throw new IllegalStateException("No se puede registrar una venta sin líneas.");
        }
        registrada = true;
    }

    public BigDecimal getTotal() {
        return lineas.stream()
                .map(LineaVentaTienda::getImporte)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add)
                .setScale(2, ReglasDominio.REDONDEO);
    }

    public BigDecimal getTotalPagado() {
        return pagos.stream()
                .map(PagoTienda::getImporte)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add)
                .setScale(2, ReglasDominio.REDONDEO);
    }

    public EstadoCobro getEstadoCobro() {
        return getTotalPagado().compareTo(getTotal()) == 0 && !lineas.isEmpty()
                ? EstadoCobro.PAGADA : EstadoCobro.PENDIENTE;
    }

    public PagoTienda registrarPago(Long id, BigDecimal importe, LocalDateTime fechaHora, MedioPago medioPago) {
        if (!registrada) {
            throw new IllegalStateException("Registra la venta antes de recibir pagos.");
        }
        BigDecimal importeValidado = ReglasDominio.importe(importe, "El pago", false);
        if (getTotalPagado().add(importeValidado).compareTo(getTotal()) > 0) {
            throw new IllegalArgumentException("El pago supera el importe pendiente de la venta.");
        }
        PagoTienda pago = new PagoTienda(id, this, importeValidado, fechaHora, medioPago);
        pagos.add(pago);
        return pago;
    }

    void agregarPagoInterno(PagoTienda pago) {
        pagos.add(pago);
    }
}
