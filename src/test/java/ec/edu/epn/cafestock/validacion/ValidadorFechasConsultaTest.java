package ec.edu.epn.cafestock.validacion;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorFechasConsultaTest {

    @Test
    void rechazaFechaInicialPosteriorALaFinal() {
        LocalDate inicial = LocalDate.of(2026, 12, 4);
        LocalDate finalConsulta = LocalDate.of(2026, 12, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> ValidadorFechasConsulta.validar(inicial, finalConsulta)
        );
    }

    @Test
    void rechazaFechaInicialAusente() {
        LocalDate finalConsulta = LocalDate.of(2026, 12, 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> ValidadorFechasConsulta.validar(null, finalConsulta)
        );
    }

    @Test
    void rechazaFechaFinalAusente() {
        LocalDate inicial = LocalDate.of(2026, 12, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> ValidadorFechasConsulta.validar(inicial, null)
        );
    }

    @Test
    void rechazaAmbasFechasAusentes() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ValidadorFechasConsulta.validar(null, null)
        );
    }
}