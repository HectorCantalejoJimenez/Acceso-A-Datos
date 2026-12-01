package dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class PagoTienda extends EntidadDominio {
    private final VentaTienda venta;
    private final BigDecimal importe;
    private final LocalDateTime fechaHora;
    private final MedioPago medioPago;

    PagoTienda(Long id, VentaTienda venta, BigDecimal importe,
               LocalDateTime fechaHora, MedioPago medioPago) {
        super(id);
        this.venta = Objects.requireNonNull(venta, "La venta es obligatoria.");
        this.importe = ReglasDominio.importe(importe, "El pago", false);
        this.fechaHora = Objects.requireNonNull(fechaHora, "La fecha del pago es obligatoria.");
        this.medioPago = Objects.requireNonNull(medioPago, "El medio de pago es obligatorio.");
    }

    public VentaTienda getVenta() { return venta; }
    public BigDecimal getImporte() { return importe; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public MedioPago getMedioPago() { return medioPago; }
}
