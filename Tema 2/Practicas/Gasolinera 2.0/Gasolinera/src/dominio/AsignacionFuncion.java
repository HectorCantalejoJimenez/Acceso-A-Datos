package dominio;

import java.time.LocalDate;
import java.util.Objects;

public final class AsignacionFuncion extends EntidadDominio {
    private final Empleado empleado;
    private final Funcion funcion;
    private final LocalDate fechaInicio;
    private LocalDate fechaFin;
    private final CondicionesFuncion condiciones;

    public AsignacionFuncion(Long id, Empleado empleado, Funcion funcion, LocalDate fechaInicio,
                             LocalDate fechaFin, CondicionesFuncion condiciones) {
        super(id);
        this.empleado = Objects.requireNonNull(empleado, "El empleado es obligatorio.");
        this.funcion = Objects.requireNonNull(funcion, "La función es obligatoria.");
        this.fechaInicio = Objects.requireNonNull(fechaInicio, "La fecha de inicio es obligatoria.");
        this.condiciones = Objects.requireNonNull(condiciones, "Las condiciones son obligatorias.");
        if (fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha fin no puede ser anterior a la fecha inicio.");
        }
        validarTipoCondiciones(funcion.getCodigo(), condiciones);
        this.fechaFin = fechaFin;
        empleado.agregarAsignacionInterna(this);
    }

    private static void validarTipoCondiciones(String codigo, CondicionesFuncion condiciones) {
        boolean correcto = switch (codigo) {
            case "CAJERO" -> condiciones instanceof CondicionesCajero;
            case "EXPENDEDOR" -> condiciones instanceof CondicionesExpendedor;
            case "RESPONSABLE_TIENDA" -> condiciones instanceof CondicionesResponsableTienda;
            case "JEFE_ESTACION" -> condiciones instanceof CondicionesJefeEstacion;
            default -> true;
        };
        if (!correcto) {
            throw new IllegalArgumentException("Las condiciones no corresponden a la función " + codigo + ".");
        }
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public Funcion getFuncion() {
        return funcion;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public CondicionesFuncion getCondiciones() {
        return condiciones;
    }

    public boolean estaVigente(LocalDate fecha) {
        Objects.requireNonNull(fecha, "La fecha es obligatoria.");
        return !fecha.isBefore(fechaInicio) && (fechaFin == null || !fecha.isAfter(fechaFin));
    }

    public void cerrar(LocalDate fechaFin) {
        Objects.requireNonNull(fechaFin, "La fecha de fin es obligatoria.");
        if (this.fechaFin != null) {
            throw new IllegalStateException("La asignación ya está cerrada.");
        }
        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha fin no puede ser anterior a la fecha inicio.");
        }
        this.fechaFin = fechaFin;
    }
}
