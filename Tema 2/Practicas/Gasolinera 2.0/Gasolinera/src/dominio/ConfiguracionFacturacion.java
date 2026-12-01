package dominio;

public class ConfiguracionFacturacion extends EntidadDominio {
    private final String codigoConfiguracion;
    private final String serieTicket;
    private long siguienteNumero;
    private final String textoPie;

    public ConfiguracionFacturacion(Long id, String codigoConfiguracion, String serieTicket,
                                    long siguienteNumero, String textoPie) {
        super(id);
        this.codigoConfiguracion = ReglasDominio.obligatorio(
                codigoConfiguracion, "El código de configuración");
        this.serieTicket = ReglasDominio.obligatorio(serieTicket, "La serie del ticket");
        if (siguienteNumero <= 0) {
            throw new IllegalArgumentException("El siguiente número debe ser positivo.");
        }
        this.siguienteNumero = siguienteNumero;
        this.textoPie = ReglasDominio.opcional(textoPie);
    }

    public String getCodigoConfiguracion() {
        return codigoConfiguracion;
    }

    public String getSerieTicket() {
        return serieTicket;
    }

    public long getSiguienteNumero() {
        return siguienteNumero;
    }

    public String getTextoPie() {
        return textoPie;
    }

    public String emitirReferenciaTicket() {
        String referencia = serieTicket + "-" + siguienteNumero;
        siguienteNumero = Math.incrementExact(siguienteNumero);
        return referencia;
    }
}
