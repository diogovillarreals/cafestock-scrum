package ec.edu.epn.cafestock.validacion;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("HU-A5 - Validación del campo de días hasta el próximo pedido")
class ValidacionCampoDiasPedidoTest {

    // HU-A5-CP12
    @Test
    @Disabled("Pendiente de implementación en la tarjeta 7")
    @DisplayName("CP12 - Campo de días vacío")
    void rechazaCampoDiasVacio() {
    }

    // HU-A5-CP13
    @Test
    @Disabled("Pendiente de implementación en la tarjeta 7")
    @DisplayName("CP13 - Letras en el campo de días")
    void rechazaLetrasEnCampoDias() {
    }
}
