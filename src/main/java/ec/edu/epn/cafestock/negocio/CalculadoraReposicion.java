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
        double unidadesFaltantes = demandaProyectada - stockActual;

        return redondearSinNegativos(unidadesFaltantes);
    }

    private int redondearSinNegativos(double unidadesFaltantes) {
        int unidadesRedondeadas = (int) Math.ceil(unidadesFaltantes);
        return Math.max(0, unidadesRedondeadas);
    }

    public int unidadesAPedirDesdeTotalSemanal(int vendidasEn7Dias, int diasHastaPedido, int stockActual) {
        long demanda = (long) vendidasEn7Dias * diasHastaPedido;
        long faltante = demanda - 7L * stockActual;
        return Math.toIntExact((Math.max(0L, faltante) + 6L) / 7L);
    }
}
