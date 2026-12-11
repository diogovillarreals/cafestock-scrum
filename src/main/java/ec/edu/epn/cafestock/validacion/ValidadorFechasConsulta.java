package ec.edu.epn.cafestock.validacion;

import java.time.LocalDate;

public final class ValidadorFechasConsulta {

    private ValidadorFechasConsulta() {
    }

    public static void validar(LocalDate fechaInicial, LocalDate fechaFinal) {
        validarFechaObligatoria(fechaInicial, "La fecha inicial es obligatoria.");
        validarFechaObligatoria(fechaFinal, "La fecha final es obligatoria.");

        if (fechaInicial.isAfter(fechaFinal)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final.");
        }
    }

    private static void validarFechaObligatoria(LocalDate fecha, String mensaje) {
        if (fecha == null) {
            throw new IllegalArgumentException(mensaje);
        }
    }
}
