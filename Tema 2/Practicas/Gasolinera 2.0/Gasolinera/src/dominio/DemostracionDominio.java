package dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class DemostracionDominio {
    private DemostracionDominio() {
    }

    public static void main(String[] args) {
        ConfiguracionFacturacion configuracion = new ConfiguracionFacturacion(
                null, "CFG-01", "T", 1, "Gracias por su compra");
        Surtidor surtidor = new Surtidor(
                null, "SUR-01", 1, "Gasolina 95", EstadoSurtidor.EN_SERVICIO);
        Gasolinera gasolinera = new Gasolinera(
                null, "EST-01", "Estación Centro", "Calle Mayor 10", null,
                LocalDate.of(2020, 1, 1), configuracion, List.of(surtidor));
        Empleado empleado = new Empleado(
                null, "EMP-01", "12345678A", "Ana López", null, null,
                LocalDate.of(2022, 3, 1), gasolinera, null);
        Proveedor proveedor = new Proveedor(
                null, "PROV-01", "B12345678", "Suministros SL", null, null, null);

        ProductoEnvasado bebida = new ProductoEnvasado(
                null, gasolinera, "BEB-001", "Agua 1,5 L", new BigDecimal("2.50"),
                EstadoComercializacion.ACTIVO, "Botella 1,5 L");
        ProductoAGranel frutosSecos = new ProductoAGranel(
                null, gasolinera, "GRA-001", "Almendras", new BigDecimal("4.99"),
                EstadoComercializacion.ACTIVO, 3);
        new AcuerdoSuministro(null, proveedor, bebida, "AGUA-15", new BigDecimal("1.20"), 2);
        new AcuerdoSuministro(null, proveedor, frutosSecos, "ALM-KG", new BigDecimal("3.10"), 1);
        bebida.validarAltaCompleta();
        frutosSecos.validarAltaCompleta();

        VentaTienda venta = new VentaTienda(
                null, configuracion.emitirReferenciaTicket(), gasolinera, empleado, null,
                LocalDateTime.now());
        LineaVentaTienda lineaEnvasada = venta.agregarLinea(
                null, bebida, 1, new BigDecimal("3"));
        LineaVentaTienda lineaGranel = venta.agregarLinea(
                null, frutosSecos, 2, new BigDecimal("0.375"));
        venta.registrar();
        venta.registrarPago(null, venta.getTotal(), LocalDateTime.now(), MedioPago.TARJETA);

        System.out.println("Venta " + venta.getReferenciaTicket());
        System.out.println(bebida.getDescripcion() + " (unidades): " + lineaEnvasada.getCantidad()
                + " -> " + lineaEnvasada.getImporte() + " EUR");
        System.out.println(frutosSecos.getDescripcion() + " (kg): " + lineaGranel.getCantidad()
                + " -> " + lineaGranel.getImporte() + " EUR");
        System.out.println("Ejemplo HALF_UP (0,500 kg): "
                + frutosSecos.calcularImporte(new BigDecimal("0.500")) + " EUR");
        System.out.println("Total: " + venta.getTotal() + " EUR; cobro: " + venta.getEstadoCobro());

        comprobarRechazo("unidades fraccionarias", () -> bebida.normalizarCantidad(new BigDecimal("1.5")));
        comprobarRechazo("pesada con precisión excesiva",
                () -> frutosSecos.normalizarCantidad(new BigDecimal("0.1234")));
    }

    private static void comprobarRechazo(String caso, Runnable operacion) {
        try {
            operacion.run();
            throw new IllegalStateException("No se rechazó " + caso + ".");
        } catch (IllegalArgumentException esperado) {
            System.out.println("Validación correcta: se rechaza " + caso + ".");
        }
    }
}
