package dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Producto extends EntidadDominio {
    private final Gasolinera gasolinera;
    private final String referenciaComercial;
    private final String descripcion;
    private BigDecimal precioVenta;
    private EstadoComercializacion estadoComercializacion;
    private final List<AcuerdoSuministro> acuerdosSuministro = new ArrayList<>();

    protected Producto(Long id, Gasolinera gasolinera, String referenciaComercial, String descripcion,
                       BigDecimal precioVenta, EstadoComercializacion estadoComercializacion) {
        super(id);
        this.gasolinera = Objects.requireNonNull(gasolinera, "La gasolinera es obligatoria.");
        this.referenciaComercial = ReglasDominio.obligatorio(
                referenciaComercial, "La referencia comercial");
        this.descripcion = ReglasDominio.obligatorio(descripcion, "La descripción");
        this.precioVenta = ReglasDominio.importe(precioVenta, "El precio de venta", false);
        this.estadoComercializacion = Objects.requireNonNull(
                estadoComercializacion, "El estado de comercialización es obligatorio.");
    }

    public Gasolinera getGasolinera() { return gasolinera; }
    public String getReferenciaComercial() { return referenciaComercial; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public EstadoComercializacion getEstadoComercializacion() { return estadoComercializacion; }
    public List<AcuerdoSuministro> getAcuerdosSuministro() {
        return Collections.unmodifiableList(acuerdosSuministro);
    }

    public abstract BigDecimal normalizarCantidad(BigDecimal cantidad);

    public final BigDecimal calcularImporte(BigDecimal cantidad) {
        BigDecimal cantidadValida = normalizarCantidad(cantidad);
        return ReglasDominio.importeCalculado(cantidadValida, precioVenta);
    }

    public final void cambiarPrecioVenta(BigDecimal nuevoPrecio) {
        precioVenta = ReglasDominio.importe(nuevoPrecio, "El precio de venta", false);
    }

    public final void retirarDeComercializacion() {
        estadoComercializacion = EstadoComercializacion.RETIRADO;
    }

    public final void activarComercializacion() {
        estadoComercializacion = EstadoComercializacion.ACTIVO;
    }

    public final void validarAltaCompleta() {
        if (acuerdosSuministro.isEmpty()) {
            throw new IllegalStateException("El producto necesita al menos un acuerdo de suministro.");
        }
    }

    void validarAcuerdoInterno(AcuerdoSuministro acuerdo) {
        if (acuerdosSuministro.stream().anyMatch(a ->
                ReglasDominio.mismoObjetoOId(a.getProveedor(), acuerdo.getProveedor()))) {
            throw new IllegalArgumentException("Ya existe un acuerdo con este proveedor para el producto.");
        }
    }

    void agregarAcuerdoInterno(AcuerdoSuministro acuerdo) {
        validarAcuerdoInterno(acuerdo);
        acuerdosSuministro.add(acuerdo);
    }
}
