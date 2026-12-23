package ec.edu.epn.cafestock.modelo;

public record SugerenciaReposicion(
        String codigoProducto,
        String nombreProducto,
        int stockActual,
        double promedioDiario,
        int unidadesAPedir) {
}