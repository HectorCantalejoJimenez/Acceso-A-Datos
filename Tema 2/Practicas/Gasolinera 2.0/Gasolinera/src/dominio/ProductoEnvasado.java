package dominio;

import java.math.BigDecimal;
import java.util.Objects;

public final class ProductoEnvasado extends Producto {
    private final String formatoEnvase;

    public ProductoEnvasado(Long id, Gasolinera gasolinera, String referenciaComercial,
                            String descripcion, BigDecimal precioVenta,
                            EstadoComercializacion estadoComercializacion, String formatoEnvase) {
        super(id, gasolinera, referenciaComercial, descripcion, precioVenta, estadoComercializacion);
        this.formatoEnvase = ReglasDominio.obligatorio(formatoEnvase, "El formato del envase");
    }

    public String getFormatoEnvase() {
        return formatoEnvase;
    }

    @Override
    public BigDecimal normalizarCantidad(BigDecimal cantidad) {
        Objects.requireNonNull(cantidad, "La cantidad es obligatoria.");
        if (cantidad.signum() <= 0 || cantidad.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Un producto envasado se vende en unidades enteras positivas.");
        }
        return ReglasDominio.cantidad(cantidad, 0);
    }
}
