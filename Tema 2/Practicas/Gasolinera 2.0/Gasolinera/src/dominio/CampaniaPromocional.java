package dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class CampaniaPromocional extends EntidadDominio {
    private final String codigo;
    private final String nombre;
    private final String descripcion;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private final List<InscripcionCampania> inscripciones = new ArrayList<>();

    public CampaniaPromocional(Long id, String codigo, String nombre, String descripcion,
                               LocalDate fechaInicio, LocalDate fechaFin) {
        super(id);
        this.codigo = ReglasDominio.obligatorio(codigo, "El código de campaña");
        this.nombre = ReglasDominio.obligatorio(nombre, "El nombre de campaña");
        this.descripcion = ReglasDominio.obligatorio(descripcion, "La descripción de campaña");
        this.fechaInicio = Objects.requireNonNull(fechaInicio, "La fecha de inicio es obligatoria.");
        this.fechaFin = Objects.requireNonNull(fechaFin, "La fecha de fin es obligatoria.");
        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha fin no puede ser anterior a la fecha inicio.");
        }
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public List<InscripcionCampania> getInscripciones() {
        return Collections.unmodifiableList(inscripciones);
    }

    public InscripcionCampania inscribir(Long id, Cliente cliente, LocalDate fechaInscripcion) {
        return new InscripcionCampania(id, this, cliente, fechaInscripcion);
    }

    void validarInscripcion(Cliente cliente) {
        if (inscripciones.stream().anyMatch(i -> ReglasDominio.mismoObjetoOId(i.getCliente(), cliente))) {
            throw new IllegalArgumentException("El cliente ya está inscrito en esta campaña.");
        }
    }

    void agregarInscripcionInterna(InscripcionCampania inscripcion) {
        inscripciones.add(inscripcion);
    }
}
