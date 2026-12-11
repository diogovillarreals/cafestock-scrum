package ec.edu.epn.cafestock.validacion;

import java.time.LocalDate;

public final class ValidadorFechasConsulta {

    private ValidadorFechasConsulta() {
    }

    public static void validar(LocalDate fechaInicial, LocalDate fechaFinal) {
                if (fechaInicial == null) {
            throw new IllegalArgumentException("La fecha inicial es obligatoria.");
        }
        if (fechaFinal == null) {
            throw new IllegalArgumentException("La fecha final es obligatoria.");
        }
        if (fechaInicial.isAfter(fechaFinal)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la fecha final.");
        }
    }
}