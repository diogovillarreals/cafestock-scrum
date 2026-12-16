package ec.edu.epn.cafestock.servicio;

import ec.edu.epn.cafestock.modelo.ProductoVendido;
import ec.edu.epn.cafestock.modelo.ReporteVentas;
import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import ec.edu.epn.cafestock.negocio.CalculadoraReporteVentas;
import ec.edu.epn.cafestock.ventas.CalculadoraVentas;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ServicioReporteVentas {

    private static final String MENSAJE_SIN_VENTAS = "No hay ventas en ese período";
    private static final String MENSAJE_CON_VENTAS = "";
    
    public ReporteVentas generarReporte(
            LocalDate fechaInicial,
            LocalDate fechaFinal,
            List<VentaRegistrada> ventas) {
        
        List<VentaRegistrada> ventasSeguras = (ventas == null) ? List.of() : ventas;
        
        BigDecimal totalVentas = CalculadoraVentas.calcularTotalVentas(
                fechaInicial, fechaFinal, ventasSeguras);

        CalculadoraReporteVentas calculadora = new CalculadoraReporteVentas();

        List<ProductoVendido> productosMasVendidos = calculadora.obtenerTop5(
                ventasSeguras, fechaInicial, fechaFinal);

        String mensaje = productosMasVendidos.isEmpty()
                ? MENSAJE_SIN_VENTAS
                : MENSAJE_CON_VENTAS;

        return new ReporteVentas(totalVentas, productosMasVendidos, mensaje);
    }
}