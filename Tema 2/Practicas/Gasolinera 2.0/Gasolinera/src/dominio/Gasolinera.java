package dominio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Gasolinera extends EntidadDominio {
    private final String codigo;
    private final String nombreComercial;
    private final String direccion;
    private final String telefono;
    private final LocalDate fechaApertura;
    private final ConfiguracionFacturacion configuracionFacturacion;
    private final List<Surtidor> surtidores;

    public Gasolinera(Long id, String codigo, String nombreComercial, String direccion,
                      String telefono, LocalDate fechaApertura,
                      ConfiguracionFacturacion configuracionFacturacion,
                      List<Surtidor> surtidores) {
        super(id);
        this.codigo = ReglasDominio.obligatorio(codigo, "El código de gasolinera");
        this.nombreComercial = ReglasDominio.obligatorio(nombreComercial, "El nombre comercial");
        this.direccion = ReglasDominio.obligatorio(direccion, "La dirección");
        this.telefono = ReglasDominio.opcional(telefono);
        this.fechaApertura = Objects.requireNonNull(fechaApertura, "La fecha de apertura es obligatoria.");
        this.configuracionFacturacion = Objects.requireNonNull(
                configuracionFacturacion, "La configuración de facturación es obligatoria.");
        this.surtidores = new ArrayList<>(Objects.requireNonNull(surtidores, "La lista de surtidores es obligatoria."));
        if (this.surtidores.isEmpty() || this.surtidores.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("La gasolinera debe tener al menos un surtidor.");
        }
        validarNumerosVisibles();
    }

    private void validarNumerosVisibles() {
        Set<Integer> numeros = new HashSet<>();
        for (Surtidor surtidor : surtidores) {
            if (!numeros.add(surtidor.getNumeroVisible())) {
                throw new IllegalArgumentException("No se puede repetir el número visible en la gasolinera.");
            }
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombreComercial() {
        return nombreComercial;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public LocalDate getFechaApertura() {
        return fechaApertura;
    }

    public ConfiguracionFacturacion getConfiguracionFacturacion() {
        return configuracionFacturacion;
    }

    public List<Surtidor> getSurtidores() {
        return Collections.unmodifiableList(surtidores);
    }

    public void agregarSurtidor(Surtidor surtidor) {
        Objects.requireNonNull(surtidor, "El surtidor es obligatorio.");
        if (surtidores.stream().anyMatch(s -> s.getNumeroVisible() == surtidor.getNumeroVisible())) {
            throw new IllegalArgumentException("El número visible ya está utilizado en esta gasolinera.");
        }
        surtidores.add(surtidor);
    }

    public void retirarSurtidor(Surtidor surtidor) {
        Objects.requireNonNull(surtidor, "El surtidor es obligatorio.");
        if (!surtidores.contains(surtidor)) {
            throw new IllegalArgumentException("El surtidor no pertenece a esta gasolinera.");
        }
        if (surtidores.size() == 1) {
            throw new IllegalStateException("La gasolinera debe conservar al menos un surtidor.");
        }
        surtidores.remove(surtidor);
    }
}
