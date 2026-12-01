package dominio;

public abstract class EntidadDominio {
    private Long id;

    protected EntidadDominio(Long id) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("El id debe ser positivo.");
        }
        this.id = id;
    }

    public final Long getId() {
        return id;
    }

    public final void asignarId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El id debe ser positivo.");
        }
        if (this.id != null) {
            throw new IllegalStateException("El id de una entidad no se puede sustituir.");
        }
        this.id = id;
    }
}
