/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.negocio;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 *
 * @author Dell G15
 */
@DisplayName("HU-A5 - Cálculo de unidades de reposición")
class CalculadoraReposicionTest {

// HU-A5-CP1
    @Test
    @DisplayName("CP1 - Cálculo normal de reposición")
    void calculaUnidadesDeReposicionConValoresNormales() {

        double promedioDiario = 14.0 / 7.0;
        int diasHastaPedido = 5;
        int stockActual = 4;
        CalculadoraReposicion calculadora = new CalculadoraReposicion();
        
        int resultado = calculadora.unidadesAPedir(promedioDiario, diasHastaPedido, stockActual);

        assertEquals(6, resultado);
    }

        // HU-A5-CP4
    @Test
    @DisplayName("CP4 - Redondeo hacia arriba")
    void redondeaLaSugerenciaHaciaArriba() {

        double promedioDiario = 10.0 / 7.0;
        int diasHastaPedido = 3;
        int stockActual = 2;
        CalculadoraReposicion calculadora = new CalculadoraReposicion();

        int resultado = calculadora.unidadesAPedir(
                promedioDiario, diasHastaPedido, stockActual);

        assertEquals(3, resultado);
    }

    // HU-A5-CP5
    @Test
    @DisplayName("CP5 - Stock suficiente")
    void sugiereCeroCuandoElStockEsSuficiente() {

        double promedioDiario = 14.0 / 7.0;
        int diasHastaPedido = 5;
        int stockActual = 20;
        CalculadoraReposicion calculadora = new CalculadoraReposicion();

        int resultado = calculadora.unidadesAPedir(
                promedioDiario, diasHastaPedido, stockActual);

        assertEquals(0, resultado);
    }

    // HU-A5-CP6
    @Test
    @DisplayName("CP6 - Sin ventas en el período")
    void sugiereCeroCuandoNoHayVentas() {

        double promedioDiario = 0.0;
        int diasHastaPedido = 5;
        int stockActual = 4;
        CalculadoraReposicion calculadora = new CalculadoraReposicion();

        int resultado = calculadora.unidadesAPedir(
                promedioDiario, diasHastaPedido, stockActual);

        assertEquals(0, resultado);
    }
}
