package ec.edu.epn.cafestock.modelo;

import java.math.BigInteger;
import java.util.List;
import java.util.Locale;

public final class IdProducto {
    private IdProducto() {}

    public static boolean esSecuencial(String codigo) {
        return codigo != null && codigo.matches("[0-9]{4}|[1-9][0-9]{4,}")
                && !codigo.equals("0000");
    }

    public static String siguiente(List<Producto> productos) {
        BigInteger mayor = productos.stream()
                .map(Producto::getCodigo)
                .filter(IdProducto::esSecuencial)
                .map(BigInteger::new)
                .max(BigInteger::compareTo)
                .orElse(BigInteger.ZERO);
        return incrementar(mayor.toString());
    }

    public static String incrementar(String id) {
        return String.format(Locale.ROOT, "%04d", new BigInteger(id).add(BigInteger.ONE));
    }
}
