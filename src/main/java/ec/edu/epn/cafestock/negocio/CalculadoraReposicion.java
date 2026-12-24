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

        int vendidasEn7Dias = Math.toIntExact(
                Math.round(promedioDiario * 7.0));

        return unidadesAPedirDesdeTotalSemanal(
                vendidasEn7Dias, diasHastaPedido, stockActual);
    }

    public int unidadesAPedirDesdeTotalSemanal(int vendidasEn7Dias, int diasHastaPedido, int stockActual) {
        long demanda = (long) vendidasEn7Dias * diasHastaPedido;
        long faltante = demanda - 7L * stockActual;
        return Math.toIntExact((Math.max(0L, faltante) + 6L) / 7L);
    }
}
