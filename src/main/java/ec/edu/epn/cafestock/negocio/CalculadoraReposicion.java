/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.negocio;

/**
 *
 * @author Dell G15
 */
public class CalculadoraReposicion {

    public int unidadesAPedir(
            double promedioDiario,
            int diasHastaPedido,
            int stockActual) {

        double demandaProyectada = promedioDiario * diasHastaPedido;
        double sugerencia = demandaProyectada - stockActual;
        return Math.max(0, (int) Math.ceil(sugerencia));
    }
}
