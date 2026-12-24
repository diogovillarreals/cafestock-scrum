package ec.edu.epn.cafestock.servicio;

import ec.edu.epn.cafestock.modelo.Producto;
import ec.edu.epn.cafestock.modelo.SugerenciaReposicion;
import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import ec.edu.epn.cafestock.negocio.CalculadoraReposicion;
import ec.edu.epn.cafestock.negocio.CalculadoraVentasUltimos7Dias;
import ec.edu.epn.cafestock.validacion.ValidadorDiasPedido;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServicioReposicion {

    private final CalculadoraVentasUltimos7Dias calculadoraVentas
            = new CalculadoraVentasUltimos7Dias();

    private final CalculadoraReposicion calculadoraReposicion
            = new CalculadoraReposicion();

    public List<SugerenciaReposicion> generarSugerencias(
            List<Producto> productos, List<VentaRegistrada> ventas,
            int diasHastaPedido, LocalDate fechaReferencia) {

        int dias = ValidadorDiasPedido.validar(diasHastaPedido);

        List<SugerenciaReposicion> sugerencias = new ArrayList<>();

        for (Producto producto : productos) {

            int totalSemanal = calculadoraVentas.calcularTotalVendido(
                    ventas, producto.getCodigo(), fechaReferencia);

            double promedio = totalSemanal / 7.0;

            int unidades = calculadoraReposicion.unidadesAPedirDesdeTotalSemanal(
                    totalSemanal, dias, producto.getStockActual());

            sugerencias.add(new SugerenciaReposicion(
                    producto.getCodigo(), producto.getNombre(),
                    producto.getStockActual(), promedio, unidades));
        }

        return List.copyOf(sugerencias);
    }
}
