package dominio;

import java.time.LocalDate;
import java.util.Objects;

public class TarjetaFidelizacion extends EntidadDominio {
    private final String numeroTarjeta;
    private final LocalDate fechaEmision;
    private Cliente cliente;
    private LocalDate fechaAsignacion;

    public TarjetaFidelizacion(Long id, String numeroTarjeta, LocalDate fechaEmision) {
        super(id);
        this.numeroTarjeta = ReglasDominio.obligatorio(numeroTarjeta, "El número de tarjeta");
        this.fechaEmision = Objects.requireNonNull(fechaEmision, "La fecha de emisión es obligatoria.");
    }

    public String getNumeroTarjeta() { return numeroTarjeta; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getFechaAsignacion() { return fechaAsignacion; }

    public void asignarA(Cliente cliente, LocalDate fechaAsignacion) {
        Objects.requireNonNull(cliente, "El cliente es obligatorio.");
        Objects.requireNonNull(fechaAsignacion, "La fecha de asignación es obligatoria.");
        if (fechaAsignacion.isBefore(fechaEmision)) {
            throw new IllegalArgumentException("La fecha de asignación no puede preceder a la emisión.");
        }
        if (this.cliente != null) {
            if (ReglasDominio.mismoObjetoOId(this.cliente, cliente)
                    && this.fechaAsignacion.equals(fechaAsignacion)) {
                return;
            }
            throw new IllegalStateException("La tarjeta ya está asignada; libérela antes de reasignarla.");
        }
        cliente.asignarTarjetaInterna(this);
        this.cliente = cliente;
        this.fechaAsignacion = fechaAsignacion;
    }

    public void retirarAsignacion() {
        if (cliente != null) {
            cliente.retirarTarjetaInterna(this);
            cliente = null;
            fechaAsignacion = null;
        }
    }
}
