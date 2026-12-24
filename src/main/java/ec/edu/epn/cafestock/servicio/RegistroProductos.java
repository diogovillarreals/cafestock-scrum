package ec.edu.epn.cafestock.servicio;

import ec.edu.epn.cafestock.modelo.IdProducto;
import ec.edu.epn.cafestock.modelo.Producto;
import ec.edu.epn.cafestock.persistencia.RepositorioProductos;
import ec.edu.epn.cafestock.validacion.ValidarCampos;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RegistroProductos {

    private final RepositorioProductos gestorInventario;

    public RegistroProductos(RepositorioProductos gestorInventario) {
        this.gestorInventario = Objects.requireNonNull(gestorInventario);
    }

    public List<Producto> registrar(Producto producto) {
        return gestorInventario.conBloqueoDeEscritura(() -> registrarProducto(producto));
    }

    public String siguienteId() {
        return IdProducto.siguiente(gestorInventario.cargar());
    }

    private List<Producto> registrarProducto(Producto producto) {
        List<Producto> productos = new ArrayList<>(gestorInventario.cargar());
        String nombre = validarNombreUnico(productos, producto.getNombre(), null);

        // El ID del formulario es una vista previa. El definitivo se asigna bajo el bloqueo.
        productos.add(new Producto(IdProducto.siguiente(productos), nombre, producto.getPrecio(),
                producto.getStockActual(), producto.getStockMinimo()));
        gestorInventario.guardar(productos);
        return List.copyOf(productos);
    }

    static String validarNombreUnico(List<Producto> productos, String nombre, String idEditado) {
        String limpio = limpiarNombre(nombre);
        for (Producto existente : productos) {
            if (!existente.getCodigo().equals(idEditado)
                    && limpiarNombre(existente.getNombre()).equalsIgnoreCase(limpio)) {
                throw new IllegalArgumentException("Ya existe un producto registrado con ese nombre.");
            }
        }
        return limpio;
    }

    private static String limpiarNombre(String nombre) {
        String texto = nombre == null ? "" : nombre.replaceAll("(?U)\\s+", " ");
        return Normalizer.normalize(ValidarCampos.validarObligatorio(texto, "Nombre"), Normalizer.Form.NFC);
    }
}
