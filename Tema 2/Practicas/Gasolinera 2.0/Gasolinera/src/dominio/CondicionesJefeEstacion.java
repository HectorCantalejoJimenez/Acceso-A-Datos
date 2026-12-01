package dominio;

public class CondicionesJefeEstacion implements CondicionesFuncion {
    private final int nivelAutorizacion;

    public CondicionesJefeEstacion(int nivelAutorizacion) {
        if (nivelAutorizacion <= 0) {
            throw new IllegalArgumentException("El nivel de autorización debe ser positivo.");
        }
        this.nivelAutorizacion = nivelAutorizacion;
    }

    public int getNivelAutorizacion() {
        return nivelAutorizacion;
    }
}
