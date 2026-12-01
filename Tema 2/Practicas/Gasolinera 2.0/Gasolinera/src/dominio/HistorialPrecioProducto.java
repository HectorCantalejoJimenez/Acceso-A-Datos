package dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class HistorialPrecioProducto extends EntidadDominio {
    private final Producto producto;
    private final BigDecimal precioAnterior;
    private final BigDecimal precioNuevo;
    private final LocalDateTime fechaHora;

    public HistorialPrecioProducto(Long id, Producto producto, BigDecimal precioAnterior,
                                   BigDecimal precioNuevo, LocalDateTime fechaHora) {
        super(id);
        this.producto = Objects.requireNonNull(producto, "El producto es obligatorio.");
        this.precioAnterior = ReglasDominio.importe(precioAnterior, "El precio anterior", false);
        this.precioNuevo = ReglasDominio.importe(precioNuevo, "El precio nuevo", false);
        if (this.precioAnterior.compareTo(this.precioNuevo) == 0) {
            throw new IllegalArgumentException("El historial requiere un cambio real de precio.");
        }
        this.fechaHora = Objects.requireNonNull(fechaHora, "La fecha del cambio es obligatoria.");
    }

    public Producto getProducto() { return producto; }
    public BigDecimal getPrecioAnterior() { return precioAnterior; }
    public BigDecimal getPrecioNuevo() { return precioNuevo; }
    public LocalDateTime getFechaHora() { return fechaHora; }
}
