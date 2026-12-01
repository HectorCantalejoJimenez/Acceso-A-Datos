package dominio;

import java.math.BigDecimal;
import java.util.Objects;

public final class AcuerdoSuministro extends EntidadDominio {
    private final Proveedor proveedor;
    private final Producto producto;
    private final String referenciaProveedor;
    private final BigDecimal precioCompra;
    private final int plazoEntregaDias;

    public AcuerdoSuministro(Long id, Proveedor proveedor, Producto producto,
                             String referenciaProveedor, BigDecimal precioCompra, int plazoEntregaDias) {
        super(id);
        this.proveedor = Objects.requireNonNull(proveedor, "El proveedor es obligatorio.");
        this.producto = Objects.requireNonNull(producto, "El producto es obligatorio.");
        this.referenciaProveedor = ReglasDominio.obligatorio(
                referenciaProveedor, "La referencia del proveedor");
        this.precioCompra = ReglasDominio.importe(precioCompra, "El precio de compra", false);
        if (plazoEntregaDias < 0) {
            throw new IllegalArgumentException("El plazo de entrega no puede ser negativo.");
        }
        this.plazoEntregaDias = plazoEntregaDias;
        producto.validarAcuerdoInterno(this);
        proveedor.validarAcuerdoInterno(this);
        producto.agregarAcuerdoInterno(this);
        proveedor.agregarAcuerdoInterno(this);
    }

    public Proveedor getProveedor() { return proveedor; }
    public Producto getProducto() { return producto; }
    public String getReferenciaProveedor() { return referenciaProveedor; }
    public BigDecimal getPrecioCompra() { return precioCompra; }
    public int getPlazoEntregaDias() { return plazoEntregaDias; }
}
