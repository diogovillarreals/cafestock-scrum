package ec.edu.epn.cafestock.servicio;

import ec.edu.epn.cafestock.modelo.Producto;
import ec.edu.epn.cafestock.persistencia.RepositorioProductos;
import java.util.List;
import java.util.Objects;
import ec.edu.epn.cafestock.validacion.ValidarCampos;
import java.math.BigDecimal;
import java.util.ArrayList;
import ec.edu.epn.cafestock.modelo.Venta;
import ec.edu.epn.cafestock.negocio.CalculadoraTotalVenta;
import ec.edu.epn.cafestock.validacion.ValidadorVenta;

public class ServicioProductos {

    private final RepositorioProductos repositorio;
    private final RegistroProductos registro;

    public ServicioProductos(RepositorioProductos repositorio) {
        this.repositorio = Objects.requireNonNull(
                repositorio,
                "El repositorio no puede ser nulo."
        );

        this.registro = new RegistroProductos(this.repositorio);
    }

    public List<Producto> listarProductos() {
        return List.copyOf(repositorio.cargar());
    }

    public String siguienteId() {
        return registro.siguienteId();
    }

    public List<Producto> registrarProducto(Producto producto) {
        Objects.requireNonNull(
                producto,
                "El producto no puede ser nulo."
        );

        return registro.registrar(producto);
    }
    public List<Producto> actualizarProducto(Producto editado) {
        return repositorio.conBloqueoDeEscritura(() -> aplicarEdicion(editado));
    }

    private List<Producto> aplicarEdicion(Producto editado) {
    if (editado == null) {
        throw new IllegalArgumentException(
                "Selecciona un producto para editar."
        );
    }

    String codigo = ValidarCampos.validarObligatorio(
            editado.getCodigo(), "ID"
    );

    BigDecimal precio = ValidarCampos.validarPrecio(
            editado.getPrecio() == null
                    ? null
                    : editado.getPrecio().toPlainString()
    );

    int stockActual = ValidarCampos.validarStock(
            Integer.toString(editado.getStockActual()),
            "Stock actual"
    );

    int stockMinimo = ValidarCampos.validarStock(
            Integer.toString(editado.getStockMinimo()),
            "Stock mínimo"
    );

    List<Producto> productos =
            new ArrayList<>(repositorio.cargar());

    int posicion = -1;

    for (int i = 0; i < productos.size(); i++) {
        String codigoGuardado =
                productos.get(i).getCodigo().strip();

        if (codigoGuardado.equalsIgnoreCase(codigo)) {
            posicion = i;
            break;
        }
    }

    if (posicion == -1) {
        throw new IllegalArgumentException(
                "El producto ya no existe en el inventario."
        );
    }

    Producto original = productos.get(posicion);
    String nombre = RegistroProductos.validarNombreUnico(productos, editado.getNombre(), original.getCodigo());

    Producto actualizado = new Producto(
            original.getCodigo(),
            nombre,
            precio,
            stockActual,
            stockMinimo
    );

    productos.set(posicion, actualizado);

    repositorio.guardar(productos);

    return List.copyOf(productos);
    
    
}
    public List<Producto> registrarVenta(Venta venta) {
        return repositorio.conBloqueoDeEscritura(() -> guardarVentaConStockActualizado(venta));
    }

    private List<Producto> guardarVentaConStockActualizado(Venta venta) {
        if (venta == null || venta.getProducto() == null) {
            throw new IllegalArgumentException(
                    "La venta y el producto son obligatorios."
            );
        }

        List<Producto> productos
                = new ArrayList<>(repositorio.cargar());

        // Buscar el producto por su código
        String codigo = venta.getProducto().getCodigo();

        int posicion = -1;

        for (int i = 0; i < productos.size(); i++) {

            if (productos.get(i).getCodigo()
                    .strip()
                    .equalsIgnoreCase(codigo.strip())) {

                posicion = i;
                break;
            }
        }

        if (posicion == -1) {
            throw new IllegalArgumentException(
                    "El producto no existe en el inventario."
            );
        }

        Producto original = productos.get(posicion);

        int cantidad = ValidadorVenta.validarCantidadContraStock(
                String.valueOf(venta.getCantidad()),
                original
        );

        BigDecimal precioConfirmado = venta.getProducto().getPrecio();
        if (precioConfirmado == null || original.getPrecio().compareTo(precioConfirmado) != 0) {
            throw new IllegalArgumentException(
                    "El precio cambió. Vuelve a abrir Registrar venta y revisa el total actualizado.");
        }

        BigDecimal total = CalculadoraTotalVenta.calcular(original.getPrecio(), cantidad);
        int nuevoStock = original.getStockActual() - cantidad;

        Producto actualizado = new Producto(
                original.getCodigo(),
                original.getNombre(),
                original.getPrecio(),
                nuevoStock,
                original.getStockMinimo()
        );

        productos.set(posicion, actualizado);

        repositorio.guardarVenta(productos, new Venta(original, cantidad, venta.getFechaVenta()), total);

        return List.copyOf(productos);
    }
}
