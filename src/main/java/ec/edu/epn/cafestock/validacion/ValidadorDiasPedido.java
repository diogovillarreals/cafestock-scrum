/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.validacion;

/**
 *
 * @author pablo.vizuete
 */
public class ValidadorDiasPedido {

    private static final int DIAS_MINIMOS = 1;
    private static final int DIAS_MAXIMOS = 30;

    private static final String MENSAJE_DIAS_INVALIDOS
            = "Los días deben estar entre "
            + DIAS_MINIMOS + " y " + DIAS_MAXIMOS + ".";

    private ValidadorDiasPedido() {
    }

    public static int validar(int dias) {
        if (dias < DIAS_MINIMOS || dias > DIAS_MAXIMOS) {
            throw new IllegalArgumentException(MENSAJE_DIAS_INVALIDOS);
        }

        return dias;
    }
}
