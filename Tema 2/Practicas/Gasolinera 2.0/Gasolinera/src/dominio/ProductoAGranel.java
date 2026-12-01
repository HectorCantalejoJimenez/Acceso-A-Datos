package dominio;

import java.math.BigDecimal;
import java.util.Objects;

public final class ProductoAGranel extends Producto {
    private final int precisionPesada;

    public ProductoAGranel(Long id, Gasolinera gasolinera, String referenciaComercial,
                           String descripcion, BigDecimal precioVenta,
                           EstadoComercializacion estadoComercializacion, int precisionPesada) {
        super(id, gasolinera, referenciaComercial, descripcion, precioVenta, estadoComercializacion);
        if (precisionPesada < 0 || precisionPesada > 6) {
            throw new IllegalArgumentException("La precisión de pesada debe estar entre 0 y 6.");
        }
        this.precisionPesada = precisionPesada;
    }

    public int getPrecisionPesada() {
        return precisionPesada;
    }

    @Override
    public BigDecimal normalizarCantidad(BigDecimal cantidad) {
        Objects.requireNonNull(cantidad, "La cantidad es obligatoria.");
        if (cantidad.signum() <= 0 || cantidad.stripTrailingZeros().scale() > precisionPesada) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser positiva y respetar la precisión de pesada de " + precisionPesada + ".");
        }
        return ReglasDominio.cantidad(cantidad, precisionPesada);
    }
}
