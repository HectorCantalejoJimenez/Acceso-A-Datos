package dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class Empleado extends EntidadDominio {
    private final String numeroInterno;
    private final String documentoIdentidad;
    private final String nombre;
    private final String telefono;
    private final String correo;
    private final LocalDate fechaIncorporacion;
    private Gasolinera gasolinera;
    private Empleado supervisor;
    private final List<AsignacionFuncion> asignaciones = new ArrayList<>();
    private final List<IncidenciaTrabajo> incidenciasAsignadas = new ArrayList<>();

    public Empleado(Long id, String numeroInterno, String documentoIdentidad, String nombre,
                    String telefono, String correo, LocalDate fechaIncorporacion,
                    Gasolinera gasolinera, Empleado supervisor) {
        super(id);
        this.numeroInterno = ReglasDominio.obligatorio(numeroInterno, "El número interno");
        this.documentoIdentidad = ReglasDominio.obligatorio(documentoIdentidad, "El documento de identidad");
        this.nombre = ReglasDominio.obligatorio(nombre, "El nombre");
        this.telefono = ReglasDominio.opcional(telefono);
        this.correo = ReglasDominio.opcional(correo);
        this.fechaIncorporacion = Objects.requireNonNull(fechaIncorporacion, "La fecha de incorporación es obligatoria.");
        this.gasolinera = Objects.requireNonNull(gasolinera, "La gasolinera es obligatoria.");
        cambiarSupervisor(supervisor);
    }

    public String getNumeroInterno() { return numeroInterno; }
    public String getDocumentoIdentidad() { return documentoIdentidad; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public LocalDate getFechaIncorporacion() { return fechaIncorporacion; }
    public Gasolinera getGasolinera() { return gasolinera; }
    public Empleado getSupervisor() { return supervisor; }

    public void cambiarGasolinera(Gasolinera gasolinera) {
        Gasolinera nuevoDestino = Objects.requireNonNull(gasolinera, "La gasolinera es obligatoria.");
        if (incidenciasAsignadas.stream().anyMatch(i ->
                !ReglasDominio.mismoObjetoOId(i.getGasolinera(), nuevoDestino))) {
            throw new IllegalStateException(
                    "Reasigne las incidencias actuales antes de cambiar al empleado de gasolinera.");
        }
        this.gasolinera = nuevoDestino;
        if (supervisor != null && supervisor.getGasolinera() != gasolinera) {
            supervisor = null;
        }
    }

    public void cambiarSupervisor(Empleado supervisor) {
        if (ReglasDominio.mismoObjetoOId(supervisor, this)) {
            throw new IllegalArgumentException("Un empleado no puede supervisarse a sí mismo.");
        }
        if (supervisor != null
                && !ReglasDominio.mismoObjetoOId(supervisor.gasolinera, gasolinera)) {
            throw new IllegalArgumentException("El supervisor debe pertenecer a la misma gasolinera.");
        }
        for (Empleado actual = supervisor; actual != null; actual = actual.supervisor) {
            if (ReglasDominio.mismoObjetoOId(actual, this)) {
                throw new IllegalArgumentException("La relación de supervisión no puede contener ciclos.");
            }
        }
        this.supervisor = supervisor;
    }

    public List<AsignacionFuncion> getAsignaciones() {
        return Collections.unmodifiableList(asignaciones);
    }

    public List<IncidenciaTrabajo> getIncidenciasAsignadas() {
        return Collections.unmodifiableList(incidenciasAsignadas);
    }

    public AsignacionFuncion asignarFuncion(Long id, Funcion funcion, LocalDate fechaInicio,
                                             CondicionesFuncion condiciones) {
        return new AsignacionFuncion(id, this, funcion, fechaInicio, null, condiciones);
    }

    public void cerrarFuncion(String codigoFuncion, LocalDate fechaFin) {
        String codigo = ReglasDominio.obligatorio(codigoFuncion, "El código de función").toUpperCase(Locale.ROOT);
        AsignacionFuncion vigente = asignaciones.stream()
                .filter(a -> a.getFuncion().getCodigo().equals(codigo) && a.getFechaFin() == null)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("El empleado no tiene esa función vigente."));
        vigente.cerrar(fechaFin);
    }

    void agregarAsignacionInterna(AsignacionFuncion asignacion) {
        for (AsignacionFuncion existente : asignaciones) {
            if (existente.getFuncion().getCodigo().equals(asignacion.getFuncion().getCodigo())
                    && periodosSeSolapan(existente, asignacion)) {
                throw new IllegalArgumentException("Los periodos de la misma función no pueden solaparse.");
            }
        }
        asignaciones.add(asignacion);
    }

    private boolean periodosSeSolapan(AsignacionFuncion a, AsignacionFuncion b) {
        return (a.getFechaFin() == null || !a.getFechaFin().isBefore(b.getFechaInicio()))
                && (b.getFechaFin() == null || !b.getFechaFin().isBefore(a.getFechaInicio()));
    }

    void agregarIncidenciaInterna(IncidenciaTrabajo incidencia) {
        if (!incidenciasAsignadas.contains(incidencia)) {
            incidenciasAsignadas.add(incidencia);
        }
    }

    void retirarIncidenciaInterna(IncidenciaTrabajo incidencia) {
        incidenciasAsignadas.remove(incidencia);
    }
}
