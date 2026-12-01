package dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cliente extends EntidadDominio {
    private String codigoCliente;
    private boolean registrado;
    private final String nombre;
    private final String apellidos;
    private final String telefono;
    private final String correo;
    private final String lugarResidencia;
    private TarjetaFidelizacion tarjetaFidelizacion;
    private final List<InscripcionCampania> inscripcionesCampania = new ArrayList<>();

    public Cliente(Long id, String codigoCliente, boolean registrado, String nombre, String apellidos,
                   String telefono, String correo, String lugarResidencia) {
        super(id);
        this.nombre = ReglasDominio.obligatorio(nombre, "El nombre");
        this.apellidos = ReglasDominio.obligatorio(apellidos, "Los apellidos");
        this.telefono = ReglasDominio.opcional(telefono);
        this.correo = ReglasDominio.opcional(correo);
        this.lugarResidencia = ReglasDominio.opcional(lugarResidencia);
        if (registrado && (codigoCliente == null || codigoCliente.isBlank())) {
            throw new IllegalArgumentException("Un cliente registrado debe tener código.");
        }
        if (!registrado && codigoCliente != null && !codigoCliente.isBlank()) {
            throw new IllegalArgumentException("Un cliente no registrado no puede tener código.");
        }
        this.registrado = registrado;
        this.codigoCliente = registrado ? codigoCliente.trim() : null;
    }

    public String getCodigoCliente() { return codigoCliente; }
    public boolean isRegistrado() { return registrado; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public String getLugarResidencia() { return lugarResidencia; }
    public TarjetaFidelizacion getTarjetaFidelizacion() { return tarjetaFidelizacion; }

    public void registrar(String codigoCliente) {
        if (registrado) {
            throw new IllegalStateException("El cliente ya está registrado.");
        }
        this.codigoCliente = ReglasDominio.obligatorio(codigoCliente, "El código de cliente");
        this.registrado = true;
    }

    public void asignarTarjeta(TarjetaFidelizacion tarjeta, java.time.LocalDate fecha) {
        java.util.Objects.requireNonNull(tarjeta, "La tarjeta es obligatoria.").asignarA(this, fecha);
    }

    public List<InscripcionCampania> getInscripcionesCampania() {
        return Collections.unmodifiableList(inscripcionesCampania);
    }

    void asignarTarjetaInterna(TarjetaFidelizacion tarjeta) {
        if (tarjetaFidelizacion != null
                && !ReglasDominio.mismoObjetoOId(tarjetaFidelizacion, tarjeta)) {
            throw new IllegalStateException("El cliente ya tiene una tarjeta asignada.");
        }
        tarjetaFidelizacion = tarjeta;
    }

    void retirarTarjetaInterna(TarjetaFidelizacion tarjeta) {
        if (tarjetaFidelizacion == tarjeta) {
            tarjetaFidelizacion = null;
        }
    }

    void agregarInscripcionInterna(InscripcionCampania inscripcion) {
        validarInscripcionInterna(inscripcion.getCampania());
        inscripcionesCampania.add(inscripcion);
    }

    void validarInscripcionInterna(CampaniaPromocional campania) {
        if (inscripcionesCampania.stream().anyMatch(i ->
                ReglasDominio.mismoObjetoOId(i.getCampania(), campania))) {
            throw new IllegalArgumentException("El cliente ya está inscrito en esta campaña.");
        }
    }
}
