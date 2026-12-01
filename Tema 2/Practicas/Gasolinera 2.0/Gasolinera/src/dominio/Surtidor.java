package dominio;

import java.util.Objects;

public class Surtidor extends EntidadDominio {
    private final String codigoEquipo;
    private final int numeroVisible;
    private final String tipoCombustible;
    private EstadoSurtidor estado;

    public Surtidor(Long id, String codigoEquipo, int numeroVisible,
                    String tipoCombustible, EstadoSurtidor estado) {
        super(id);
        this.codigoEquipo = ReglasDominio.obligatorio(codigoEquipo, "El código de equipo");
        if (numeroVisible <= 0) {
            throw new IllegalArgumentException("El número visible debe ser positivo.");
        }
        this.numeroVisible = numeroVisible;
        this.tipoCombustible = ReglasDominio.obligatorio(tipoCombustible, "El combustible");
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio.");
    }

    public String getCodigoEquipo() {
        return codigoEquipo;
    }

    public int getNumeroVisible() {
        return numeroVisible;
    }

    public String getTipoCombustible() {
        return tipoCombustible;
    }

    public EstadoSurtidor getEstado() {
        return estado;
    }

    public void cambiarEstado(EstadoSurtidor estado) {
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio.");
    }
}
