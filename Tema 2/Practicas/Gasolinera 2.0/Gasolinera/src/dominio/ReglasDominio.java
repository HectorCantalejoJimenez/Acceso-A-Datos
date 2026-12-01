package dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class ReglasDominio {
    static final int ESCALA_MONETARIA = 2;
    static final RoundingMode REDONDEO = RoundingMode.HALF_UP;

    private ReglasDominio() {
    }

    static String obligatorio(String valor, String nombre) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(nombre + " es obligatorio.");
        }
        return valor.trim();
    }

    static String opcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    static BigDecimal importe(BigDecimal valor, String nombre, boolean permitirCero) {
        if (valor == null || (permitirCero ? valor.signum() < 0 : valor.signum() <= 0)) {
            throw new IllegalArgumentException(nombre + (permitirCero
                    ? " no puede ser negativo." : " debe ser positivo."));
        }
        if (valor.stripTrailingZeros().scale() > ESCALA_MONETARIA) {
            throw new IllegalArgumentException(nombre + " admite como máximo dos decimales.");
        }
        BigDecimal normalizado = valor.setScale(ESCALA_MONETARIA, REDONDEO);
        if (normalizado.precision() > 12) {
            throw new IllegalArgumentException(nombre + " supera el máximo de DECIMAL(12,2).");
        }
        return normalizado;
    }

    static BigDecimal cantidad(BigDecimal valor, int escala) {
        BigDecimal normalizada = valor.setScale(escala, REDONDEO);
        if (normalizada.setScale(6, REDONDEO).precision() > 12) {
            throw new IllegalArgumentException("La cantidad supera el máximo de DECIMAL(12,6).");
        }
        return normalizada;
    }

    static BigDecimal importeCalculado(BigDecimal cantidad, BigDecimal precio) {
        BigDecimal resultado = cantidad.multiply(precio).setScale(2, REDONDEO);
        if (resultado.signum() <= 0 || resultado.precision() > 12) {
            throw new IllegalArgumentException("El importe calculado no cabe en DECIMAL(12,2) o se redondea a cero.");
        }
        return resultado;
    }

    static boolean mismoObjetoOId(EntidadDominio a, EntidadDominio b) {
        return a == b || (a != null && b != null && a.getId() != null
                && a.getId().equals(b.getId()));
    }
}
