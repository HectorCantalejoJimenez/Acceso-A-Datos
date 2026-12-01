package dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Proveedor extends EntidadDominio {
    private final String codigoInterno;
    private final String identificacionFiscal;
    private final String razonSocial;
    private final String telefono;
    private final String correo;
    private final String direccion;
    private final List<AcuerdoSuministro> acuerdosSuministro = new ArrayList<>();

    public Proveedor(Long id, String codigoInterno, String identificacionFiscal, String razonSocial,
                     String telefono, String correo, String direccion) {
        super(id);
        this.codigoInterno = ReglasDominio.obligatorio(codigoInterno, "El código interno");
        this.identificacionFiscal = ReglasDominio.obligatorio(
                identificacionFiscal, "La identificación fiscal");
        this.razonSocial = ReglasDominio.obligatorio(razonSocial, "La razón social");
        this.telefono = ReglasDominio.opcional(telefono);
        this.correo = ReglasDominio.opcional(correo);
        this.direccion = ReglasDominio.opcional(direccion);
    }

    public String getCodigoInterno() { return codigoInterno; }
    public String getIdentificacionFiscal() { return identificacionFiscal; }
    public String getRazonSocial() { return razonSocial; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
    public String getDireccion() { return direccion; }
    public List<AcuerdoSuministro> getAcuerdosSuministro() {
        return Collections.unmodifiableList(acuerdosSuministro);
    }

    public void validarAltaCompleta() {
        if (acuerdosSuministro.isEmpty()) {
            throw new IllegalStateException("El proveedor necesita al menos un acuerdo de suministro.");
        }
    }

    void validarAcuerdoInterno(AcuerdoSuministro acuerdo) {
        if (acuerdosSuministro.stream().anyMatch(a ->
                ReglasDominio.mismoObjetoOId(a.getProducto(), acuerdo.getProducto())
                        || a.getReferenciaProveedor().equals(acuerdo.getReferenciaProveedor()))) {
            throw new IllegalArgumentException("El proveedor ya usa esa pareja o referencia.");
        }
    }

    void agregarAcuerdoInterno(AcuerdoSuministro acuerdo) {
        validarAcuerdoInterno(acuerdo);
        acuerdosSuministro.add(acuerdo);
    }
}
