package dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public final class Repostaje extends EntidadDominio {
    private final Long idCliente;
    private final LocalDate fecha;
    private final BigDecimal importe;
    private final BigDecimal litros;
    private final String combustible;

    public Repostaje(Long id, Long idCliente, LocalDate fecha, BigDecimal importe,
                     BigDecimal litros, String combustible) {
        super(id);
        if (idCliente == null || idCliente <= 0) {
            throw new IllegalArgumentException("El id del cliente debe ser positivo.");
        }
        this.idCliente = idCliente;
        this.fecha = Objects.requireNonNull(fecha, "La fecha del repostaje es obligatoria.");
        this.importe = importePositivo(importe, "El importe");
        this.litros = importePositivo(litros, "Los litros");
        this.combustible = ReglasDominio.obligatorio(combustible, "El combustible");
    }

    private static BigDecimal importePositivo(BigDecimal valor, String nombre) {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException(nombre + " debe ser positivo.");
        }
        return valor.stripTrailingZeros();
    }

    public Long getIdCliente() {
        return idCliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public BigDecimal getLitros() {
        return litros;
    }

    public String getCombustible() {
        return combustible;
    }
}
