package dominio;

import java.math.BigDecimal;

public class CondicionesResponsableTienda implements CondicionesFuncion {
    private final BigDecimal presupuestoAutorizado;

    public CondicionesResponsableTienda(BigDecimal presupuestoAutorizado) {
        this.presupuestoAutorizado = ReglasDominio.importe(
                presupuestoAutorizado, "El presupuesto autorizado", true);
    }

    public BigDecimal getPresupuestoAutorizado() {
        return presupuestoAutorizado;
    }
}
