package dominio;

import java.time.LocalDate;
import java.util.Objects;

public final class InscripcionCampania extends EntidadDominio {
    private final CampaniaPromocional campania;
    private final Cliente cliente;
    private final LocalDate fechaInscripcion;

    public InscripcionCampania(Long id, CampaniaPromocional campania,
                               Cliente cliente, LocalDate fechaInscripcion) {
        super(id);
        this.campania = Objects.requireNonNull(campania, "La campaña es obligatoria.");
        this.cliente = Objects.requireNonNull(cliente, "El cliente es obligatorio.");
        this.fechaInscripcion = Objects.requireNonNull(
                fechaInscripcion, "La fecha de inscripción es obligatoria.");
        if (!cliente.isRegistrado()) {
            throw new IllegalArgumentException("Solo los clientes registrados pueden inscribirse.");
        }
        campania.validarInscripcion(cliente);
        cliente.validarInscripcionInterna(campania);
        campania.agregarInscripcionInterna(this);
        cliente.agregarInscripcionInterna(this);
    }

    public CampaniaPromocional getCampania() { return campania; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getFechaInscripcion() { return fechaInscripcion; }
}
