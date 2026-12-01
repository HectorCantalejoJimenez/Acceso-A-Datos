package dominio;

import java.time.LocalDateTime;
import java.util.Objects;

public final class IncidenciaTrabajo extends EntidadDominio {
    private final String referencia;
    private final Gasolinera gasolinera;
    private final String descripcion;
    private final LocalDateTime fechaHoraApertura;
    private EstadoIncidencia estado;
    private Empleado empleadoResponsable;

    public IncidenciaTrabajo(Long id, String referencia, Gasolinera gasolinera, String descripcion,
                             LocalDateTime fechaHoraApertura, EstadoIncidencia estado,
                             Empleado empleadoResponsable) {
        super(id);
        this.referencia = ReglasDominio.obligatorio(referencia, "La referencia de incidencia");
        this.gasolinera = Objects.requireNonNull(gasolinera, "La gasolinera es obligatoria.");
        this.descripcion = ReglasDominio.obligatorio(descripcion, "La descripción");
        this.fechaHoraApertura = Objects.requireNonNull(fechaHoraApertura, "La fecha de apertura es obligatoria.");
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio.");
        cambiarResponsable(empleadoResponsable);
    }

    public String getReferencia() { return referencia; }
    public Gasolinera getGasolinera() { return gasolinera; }
    public String getDescripcion() { return descripcion; }
    public LocalDateTime getFechaHoraApertura() { return fechaHoraApertura; }
    public EstadoIncidencia getEstado() { return estado; }
    public Empleado getEmpleadoResponsable() { return empleadoResponsable; }

    public void cambiarEstado(EstadoIncidencia estado) {
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio.");
    }

    public void cambiarResponsable(Empleado nuevoResponsable) {
        if (nuevoResponsable != null
                && !ReglasDominio.mismoObjetoOId(nuevoResponsable.getGasolinera(), gasolinera)) {
            throw new IllegalArgumentException("El responsable debe pertenecer a la gasolinera de la incidencia.");
        }
        if (empleadoResponsable != null) {
            empleadoResponsable.retirarIncidenciaInterna(this);
        }
        empleadoResponsable = nuevoResponsable;
        if (nuevoResponsable != null) {
            nuevoResponsable.agregarIncidenciaInterna(this);
        }
    }
}
