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
    private ValidadorDiasPedido() {
    }

    public static int validar(int dias) {
    if (dias < 1 || dias > 30) {
        throw new IllegalArgumentException(
                "Los días deben estar entre 1 y 30.");
    }
    return dias;
}
}
