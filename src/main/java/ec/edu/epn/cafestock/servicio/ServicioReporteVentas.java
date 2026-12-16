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

    public ReporteVentas generarReporte(
            LocalDate fechaInicial,
            LocalDate fechaFinal,
            List<VentaRegistrada> ventas) {

        BigDecimal totalVentas = CalculadoraVentas.calcularTotalVentas(
                fechaInicial, fechaFinal, ventas);

        CalculadoraReporteVentas calculadora = new CalculadoraReporteVentas();

        List<ProductoVendido> productosMasVendidos = calculadora.obtenerTop5(
                ventas, fechaInicial, fechaFinal);

        String mensaje = productosMasVendidos.isEmpty()
                ? "No hay ventas en ese período"
                : "";

        return new ReporteVentas(totalVentas, productosMasVendidos, mensaje);
    }
}