/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.validacion;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 *
 * @author Dell G15
 */
@DisplayName("HU-A5 - Validación de días hasta el próximo pedido")
class ValidadorDiasPedidoTest {

    // HU-A5-CP7
    @Test
    @DisplayName("CP7 - Límite mínimo permitido")
    void aceptaElLimiteMinimoPermitido() {
        int diasValidados = ValidadorDiasPedido.validar(1);

        assertEquals(1, diasValidados);
    }

    // HU-A5-CP8
    @Test
    @DisplayName("CP8 - Límite máximo permitido")
    void aceptaElLimiteMaximoPermitido() {
        int diasValidados = ValidadorDiasPedido.validar(30);

        assertEquals(30, diasValidados);
    }

    // HU-A5-CP9
    @Test
    @DisplayName("CP9 - Días iguales a cero")
    void rechazaDiasIgualesACero() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> ValidadorDiasPedido.validar(0)
        );
        assertTrue(ex.getMessage().contains("1") && ex.getMessage().contains("30"),
                "El mensaje debe indicar que los días deben estar entre 1 y 30.");
    }

    // HU-A5-CP10
    @Test
    @DisplayName("CP10 - Días superiores al máximo")
    void rechazaDiasSuperioresAlMaximo() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> ValidadorDiasPedido.validar(31)
        );
        assertTrue(ex.getMessage().contains("1") && ex.getMessage().contains("30"),
                "El mensaje debe indicar que los días deben estar entre 1 y 30.");
    }

    // HU-A5-CP11
    @Test
    @DisplayName("CP11 - Días negativos")
    void rechazaDiasNegativos() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> ValidadorDiasPedido.validar(-2)
        );
        assertTrue(ex.getMessage().contains("1") && ex.getMessage().contains("30"),
                "El mensaje debe indicar que los días deben estar entre 1 y 30.");
    }
}
