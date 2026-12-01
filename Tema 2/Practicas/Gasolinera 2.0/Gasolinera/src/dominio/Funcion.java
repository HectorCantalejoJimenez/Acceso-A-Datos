package dominio;

import java.util.Locale;

public class Funcion extends EntidadDominio {
    private final String codigo;
    private final String nombre;

    public Funcion(Long id, String codigo, String nombre) {
        super(id);
        this.codigo = ReglasDominio.obligatorio(codigo, "El código de función").toUpperCase(Locale.ROOT);
        this.nombre = ReglasDominio.obligatorio(nombre, "El nombre de función");
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }
}
