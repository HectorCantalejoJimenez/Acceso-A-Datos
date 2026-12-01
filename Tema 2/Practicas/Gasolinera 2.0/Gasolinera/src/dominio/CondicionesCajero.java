package dominio;

import java.math.BigDecimal;

public class CondicionesCajero implements CondicionesFuncion {
    private final BigDecimal limiteDevolucion;

    public CondicionesCajero(BigDecimal limiteDevolucion) {
        this.limiteDevolucion = ReglasDominio.importe(limiteDevolucion, "El límite de devolución", true);
    }

    public BigDecimal getLimiteDevolucion() {
        return limiteDevolucion;
    }
}
