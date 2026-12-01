package dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class DevolucionTienda extends EntidadDominio {
    private final LineaVentaTienda lineaVenta;
    private final BigDecimal cantidad;
    private final String motivo;
    private final LocalDateTime fechaHora;
    private final Empleado empleadoAcepta;
    private final BigDecimal importeReintegrado;
    private final boolean aptaParaVolverAVender;

    DevolucionTienda(Long id, LineaVentaTienda lineaVenta, BigDecimal cantidad, String motivo,
                     LocalDateTime fechaHora, Empleado empleadoAcepta,
                     BigDecimal importeReintegrado, boolean aptaParaVolverAVender) {
        super(id);
        this.lineaVenta = Objects.requireNonNull(lineaVenta, "La línea de venta es obligatoria.");
        this.cantidad = Objects.requireNonNull(cantidad, "La cantidad es obligatoria.");
        this.motivo = ReglasDominio.obligatorio(motivo, "El motivo de devolución");
        this.fechaHora = Objects.requireNonNull(fechaHora, "La fecha de devolución es obligatoria.");
        this.empleadoAcepta = Objects.requireNonNull(empleadoAcepta, "El empleado es obligatorio.");
        this.importeReintegrado = ReglasDominio.importe(
                importeReintegrado, "El importe reintegrado", false);
        this.aptaParaVolverAVender = aptaParaVolverAVender;
    }

    public LineaVentaTienda getLineaVenta() { return lineaVenta; }
    public BigDecimal getCantidad() { return cantidad; }
    public String getMotivo() { return motivo; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public Empleado getEmpleadoAcepta() { return empleadoAcepta; }
    public BigDecimal getImporteReintegrado() { return importeReintegrado; }
    public boolean isAptaParaVolverAVender() { return aptaParaVolverAVender; }
}
