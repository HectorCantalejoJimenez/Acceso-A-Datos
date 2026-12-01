package dominio;

import java.util.Objects;

public class CondicionesGenericas implements CondicionesFuncion {
    private final String descripcion;

    public CondicionesGenericas(String descripcion) {
        this.descripcion = ReglasDominio.obligatorio(descripcion, "La descripción de condiciones");
    }

    public String getDescripcion() {
        return descripcion;
    }
}
