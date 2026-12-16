/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.modelo;
import java.math.BigDecimal;
import java.util.List;

/**
 *
 * @author Dell G15
 */
public record ReporteVentas(
        BigDecimal totalVentas,
        List<ProductoVendido> productosMasVendidos,
        String mensaje) {
}
