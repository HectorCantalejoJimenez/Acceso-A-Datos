package dominio;

import java.time.LocalDate;
import java.util.Objects;

public class CondicionesExpendedor implements CondicionesFuncion {
    private final String numeroAcreditacion;
    private final LocalDate fechaCaducidad;

    public CondicionesExpendedor(String numeroAcreditacion, LocalDate fechaCaducidad) {
        this.numeroAcreditacion = ReglasDominio.obligatorio(numeroAcreditacion, "El número de acreditación");
        this.fechaCaducidad = Objects.requireNonNull(fechaCaducidad, "La fecha de caducidad es obligatoria.");
    }

    public String getNumeroAcreditacion() {
        return numeroAcreditacion;
    }

    public LocalDate getFechaCaducidad() {
        return fechaCaducidad;
    }
}
