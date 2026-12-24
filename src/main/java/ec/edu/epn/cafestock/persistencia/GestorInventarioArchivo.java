/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.epn.cafestock.persistencia;

import ec.edu.epn.cafestock.modelo.IdProducto;
import ec.edu.epn.cafestock.modelo.Producto;
import ec.edu.epn.cafestock.modelo.Venta;
import ec.edu.epn.cafestock.modelo.VentaRegistrada;
import ec.edu.epn.cafestock.validacion.ValidarCampos;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

/**
 *
 * @author Dell G15
 */
public class GestorInventarioArchivo implements RepositorioProductos {

    private static final char SEPARADOR = ',';
    private static final char COMILLA = '"';
    private static final int CANTIDAD_CAMPOS = 5;
    private static final int CANTIDAD_CAMPOS_VENTA = 7;
    private static final String TIPO_VENTA = "VENTA";
    private static final Path RUTA_POR_DEFECTO = Paths.get("data", "productos.csv");
    private static final Path RUTA_BLOQUEO = Path.of(
            System.getProperty("java.io.tmpdir"), "cafestock-inventario.lock");
    private static final Object BLOQUEO_ARCHIVOS = new Object();

    private final Path rutaArchivo;
    private final Path rutaVentas;

    public GestorInventarioArchivo() {
        this(RUTA_POR_DEFECTO);
    }

    public GestorInventarioArchivo(Path rutaArchivo) {
        this(rutaArchivo, resolverRutaVentasPorDefecto(rutaArchivo));
    }

    public GestorInventarioArchivo(Path rutaProductos, Path rutaVentas) {
        this.rutaArchivo = Objects.requireNonNull(rutaProductos, "La ruta de productos no puede ser nula.");
        this.rutaVentas = Objects.requireNonNull(rutaVentas, "La ruta de ventas no puede ser nula.");
    }
    
    private static Path resolverRutaVentasPorDefecto(Path rutaProductos) {
        Path validada = Objects.requireNonNull(rutaProductos, "La ruta del archivo no puede ser nula.");
        Path directorioPadre = validada.getParent();
        return directorioPadre != null ? directorioPadre.resolve("ventas.csv") : Paths.get("ventas.csv");
    }
    
    public Path getRutaArchivo() {
        return rutaArchivo;
    }
    
    public Path getRutaVentas() {
        return rutaVentas;
    }

    @Override
    public <T> T conBloqueoDeEscritura(Supplier<T> operacion) {
        // Una escritura iniciada por el servicio ya tiene el bloqueo de archivo.
        if (Thread.holdsLock(BLOQUEO_ARCHIVOS)) {
            return operacion.get();
        }
        synchronized (BLOQUEO_ARCHIVOS) {
            try (FileChannel canal = FileChannel.open(
                    RUTA_BLOQUEO, StandardOpenOption.CREATE, StandardOpenOption.WRITE); 
                    FileLock bloqueo = canal.lock()) {
                return operacion.get();
            } catch (IOException error) {
                throw new PersistenciaInventarioException(
                        "No se pudo bloquear el inventario para guardar los cambios.", error);
            }
        }
    }

    @Override
    public void guardar(List<Producto> productos) {
        conBloqueoDeEscritura(() -> {
            recuperarSiQuedoPendiente();
            guardarSoloProductos(productos);
            return null;
        });
    }

    @Override
    public void guardarVenta(List<Producto> productosActualizados, Venta venta, BigDecimal total) {
        conBloqueoDeEscritura(() -> {
            recuperarSiQuedoPendiente();
            migrarSiCorresponde();

            List<VentaRegistrada> ventas = new ArrayList<>(leerVentasDesdeArchivo(rutaVentas));
            long ultimoNumero = ventas.stream().mapToLong(VentaRegistrada::numero).max().orElse(0);
            Producto producto = venta.getProducto();
            ventas.add(new VentaRegistrada(
                    Math.incrementExact(ultimoNumero),
                    venta.getFechaVenta(),
                    producto.getCodigo(),
                    producto.getNombre(),
                    venta.getCantidad(),
                    total
            ));

            guardarAmbosConRecuperacion(productosActualizados, ventas);
            return null;
        });
    }

    @Override
    public List<Producto> cargar() {
        return conBloqueoDeEscritura(() -> {
            recuperarSiQuedoPendiente();
            migrarSiCorresponde();
            return leerProductosDesdeArchivo(rutaArchivo);
        });
    }

    public List<VentaRegistrada> cargarVentas() {
        return conBloqueoDeEscritura(() -> {
            recuperarSiQuedoPendiente();
            if (Files.exists(rutaVentas)) {
                return List.copyOf(leerVentasDesdeArchivo(rutaVentas));
            }
            if (Files.exists(rutaArchivo)) {
                migrarSiCorresponde();
                return List.copyOf(leerVentasDesdeArchivo(rutaVentas));
            }
            return List.of();
        });
    }

    /** Convierte el inventario anterior y su historial juntos, una sola vez al abrir. */
    public void migrarIdentificadores() {
        conBloqueoDeEscritura(() -> {
            List<Producto> originales = cargar();
            Map<String, String> ids = new LinkedHashMap<>();
            boolean hayCambios = false;
            String siguiente = IdProducto.siguiente(originales);
            List<Producto> nuevos = new ArrayList<>();
            for (Producto producto : originales) {
                String anterior = producto.getCodigo();
                String id = anterior;
                if (!IdProducto.esSecuencial(anterior)) {
                    hayCambios = true;
                    id = siguiente;
                    siguiente = IdProducto.incrementar(id);
                }
                if (ids.putIfAbsent(anterior, id) != null) {
                    throw new PersistenciaInventarioException("ID de producto repetido: " + anterior);
                }
                nuevos.add(new Producto(id, producto.getNombre(), producto.getPrecio(),
                        producto.getStockActual(), producto.getStockMinimo()));
            }
            if (!hayCambios) {
                return null;
            }
            List<VentaRegistrada> ventas = new ArrayList<>();
            for (VentaRegistrada venta : cargarVentas()) {
                String id = ids.get(venta.codigoProducto());
                if (id == null) {
                    throw new PersistenciaInventarioException(
                            "La venta " + venta.numero() + " no tiene un producto asociado.");
                }
                ventas.add(new VentaRegistrada(venta.numero(), venta.fechaVenta(), id,
                        venta.nombreProducto(), venta.cantidad(), venta.total()));
            }
            guardarAmbosConRecuperacion(nuevos, ventas);
            return null;
        });
    }

    private void migrarSiCorresponde() {
        if (Files.notExists(rutaArchivo)) {
            crearArchivoVacioSiNoExiste(rutaArchivo);
            crearArchivoVacioSiNoExiste(rutaVentas);
            return;
        }

        List<RegistroCsv> registros;
        try (BufferedReader reader = Files.newBufferedReader(rutaArchivo, StandardCharsets.UTF_8)) {
            LectorCsv lector = new LectorCsv(reader, rutaArchivo);
            registros = lector.leerTodosLosRegistros();
        } catch (IOException e) {
            throw new PersistenciaInventarioException(
                    "Error al leer '" + rutaArchivo + "' durante la migración: " + e.getMessage(), e);
        }

        List<Producto> productos = new ArrayList<>();
        List<VentaRegistrada> ventasEnProductos = new ArrayList<>();
        for (RegistroCsv registro : registros) {
            if (registro.campos.size() == CANTIDAD_CAMPOS_VENTA
                    && TIPO_VENTA.equals(registro.campos.get(0))) {
                ventasEnProductos.add(convertirRegistroAVenta(registro, rutaArchivo));
            } else {
                productos.add(convertirRegistroAProducto(registro, rutaArchivo));
            }
        }

        if (ventasEnProductos.isEmpty()) {
            crearArchivoVacioSiNoExiste(rutaVentas);
            return;
        }

        // Respaldo del archivo original antes de separar
        try {
            Path respaldoOriginal = rutaArchivo.resolveSibling(
                    rutaArchivo.getFileName().toString() + ".migracion.bak");
            Files.copy(rutaArchivo, respaldoOriginal, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaInventarioException(
                    "No se pudo crear respaldo previo de '" + rutaArchivo + "' antes de migrar.", e);
        }

        // Fusionar con ventas.csv si ya existe, detectando conflictos
        List<VentaRegistrada> ventasExistentes = Files.exists(rutaVentas)
                ? leerVentasDesdeArchivo(rutaVentas)
                : List.of();
        Map<Long, VentaRegistrada> mapaVentas = new LinkedHashMap<>();
        for (VentaRegistrada v : ventasExistentes) {
            mapaVentas.put(v.numero(), v);
        }
        for (VentaRegistrada v : ventasEnProductos) {
            VentaRegistrada previa = mapaVentas.get(v.numero());
            if (previa != null) {
                if (!sonVentasIguales(previa, v)) {
                    throw new PersistenciaInventarioException(
                            "Conflicto al migrar la venta #" + v.numero()
                            + ": ya existe en '" + rutaVentas + "' con datos diferentes.");
                }
            } else {
                mapaVentas.put(v.numero(), v);
            }
        }

        guardarAmbosConRecuperacion(productos, new ArrayList<>(mapaVentas.values()));
    }

    private boolean sonVentasIguales(VentaRegistrada a, VentaRegistrada b) {
        return a.numero() == b.numero()
                && a.fechaVenta().equals(b.fechaVenta())
                && a.codigoProducto().equals(b.codigoProducto())
                && a.nombreProducto().equals(b.nombreProducto())
                && a.cantidad() == b.cantidad()
                && a.total().compareTo(b.total()) == 0;
    }

    private void guardarSoloProductos(List<Producto> productos) {
        Objects.requireNonNull(productos, "La lista de productos no puede ser nula.");
        List<String> lineas = new ArrayList<>(productos.size());
        for (int i = 0; i < productos.size(); i++) {
            Producto producto = productos.get(i);
            validarProductoParaGuardar(producto, i + 1);
            lineas.add(formatearProductoCsv(producto));
        }
        escribirAtomicamente(rutaArchivo, lineas);
    }

    private void guardarAmbosConRecuperacion(List<Producto> productos, List<VentaRegistrada> ventas) {
        Objects.requireNonNull(productos, "La lista de productos no puede ser nula.");
        Objects.requireNonNull(ventas, "La lista de ventas no puede ser nula.");

        List<String> lineasProductos = new ArrayList<>(productos.size());
        for (int i = 0; i < productos.size(); i++) {
            Producto producto = productos.get(i);
            validarProductoParaGuardar(producto, i + 1);
            lineasProductos.add(formatearProductoCsv(producto));
        }
        List<String> lineasVentas = new ArrayList<>(ventas.size());
        for (VentaRegistrada venta : ventas) {
            lineasVentas.add(formatearVentaCsv(venta));
        }

        Path dir = rutaArchivo.getParent() != null ? rutaArchivo.getParent() : Path.of(".");
        Path marcadorPendiente = dir.resolve(".cafestock-tx.pendiente");
        Path bakProductos = dir.resolve("." + rutaArchivo.getFileName() + ".tx.bak");
        Path bakVentas = dir.resolve("." + rutaVentas.getFileName() + ".tx.bak");
        Path tmpProductos = null;
        Path tmpVentas = null;

        try {
            Files.createDirectories(dir);
            if (rutaVentas.getParent() != null) {
                Files.createDirectories(rutaVentas.getParent());
            }

            tmpProductos = escribirTemporal(rutaArchivo, lineasProductos);
            tmpVentas = escribirTemporal(rutaVentas, lineasVentas);

            if (Files.exists(rutaArchivo)) {
                Files.copy(rutaArchivo, bakProductos, StandardCopyOption.REPLACE_EXISTING);
            }
            if (Files.exists(rutaVentas)) {
                Files.copy(rutaVentas, bakVentas, StandardCopyOption.REPLACE_EXISTING);
            }

            Files.writeString(marcadorPendiente, "PENDIENTE", StandardCharsets.UTF_8);

            moverAtomicamente(tmpProductos, rutaArchivo);
            tmpProductos = null;
            moverAtomicamente(tmpVentas, rutaVentas);
            tmpVentas = null;

            Files.deleteIfExists(marcadorPendiente);
            Files.deleteIfExists(bakProductos);
            Files.deleteIfExists(bakVentas);
        } catch (IOException | RuntimeException e) {
            restaurarRespaldos(bakProductos, bakVentas, marcadorPendiente);
            limpiarTemporalSinOcultarError(tmpProductos, e);
            limpiarTemporalSinOcultarError(tmpVentas, e);
            if (e instanceof PersistenciaInventarioException pie) {
                throw pie;
            }
            throw new PersistenciaInventarioException(
                    "Error al guardar productos y ventas de forma conjunta: " + e.getMessage(), e);
        }
    }

    private void recuperarSiQuedoPendiente() {
        Path dir = rutaArchivo.getParent() != null ? rutaArchivo.getParent() : Path.of(".");
        Path marcadorPendiente = dir.resolve(".cafestock-tx.pendiente");
        if (Files.notExists(marcadorPendiente)) {
            return;
        }
        Path bakProductos = dir.resolve("." + rutaArchivo.getFileName() + ".tx.bak");
        Path bakVentas = dir.resolve("." + rutaVentas.getFileName() + ".tx.bak");
        restaurarRespaldos(bakProductos, bakVentas, marcadorPendiente);
    }

    private void restaurarRespaldos(Path bakProductos, Path bakVentas, Path marcadorPendiente) {
        try {
            if (Files.exists(bakProductos)) {
                Files.move(bakProductos, rutaArchivo, StandardCopyOption.REPLACE_EXISTING);
            }
            if (Files.exists(bakVentas)) {
                Files.move(bakVentas, rutaVentas, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.deleteIfExists(marcadorPendiente);
        } catch (IOException ex) {
            throw new PersistenciaInventarioException(
                    "No se pudo recuperar el estado previo tras una escritura interrumpida.", ex);
        }
    }

    private void crearArchivoVacioSiNoExiste(Path ruta) {
        try {
            Path padre = ruta.getParent();
            if (padre != null) {
                Files.createDirectories(padre);
            }
            if (Files.notExists(ruta)) {
                Files.createFile(ruta);
            }
        } catch (IOException e) {
            throw new PersistenciaInventarioException(
                    "No se pudo inicializar el archivo '" + ruta + "': " + e.getMessage(), e);
        }
    }

    private Path escribirTemporal(Path destino, List<String> lineas) throws IOException {
        Path padre = destino.getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
        String nombreBase = destino.getFileName() != null ? destino.getFileName().toString() : "archivo.csv";
        Path temporal = destino.resolveSibling(nombreBase + "." + UUID.randomUUID() + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
            for (String linea : lineas) {
                writer.write(linea);
                writer.newLine();
            }
        }
        return temporal;
    }

    private void moverAtomicamente(Path origen, Path destino) throws IOException {
        Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private void escribirAtomicamente(Path destino, List<String> lineas) {
        Path temporal = null;
        try {
            temporal = escribirTemporal(destino, lineas);
            moverAtomicamente(temporal, destino);
        } catch (IOException | RuntimeException e) {
            limpiarTemporalSinOcultarError(temporal, e);
            if (e instanceof PersistenciaInventarioException pie) {
                throw pie;
            }
            throw new PersistenciaInventarioException(
                    "Error al guardar en '" + destino + "': " + e.getMessage(), e);
        }
    }

    private List<Producto> leerProductosDesdeArchivo(Path ruta) {
        List<Producto> productos = new ArrayList<>();
        if (Files.notExists(ruta)) {
            return productos;
        }
        try (BufferedReader reader = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            LectorCsv lector = new LectorCsv(reader, ruta);
            for (RegistroCsv registro : lector.leerTodosLosRegistros()) {
                productos.add(convertirRegistroAProducto(registro, ruta));
            }
            return productos;
        } catch (IOException e) {
            throw new PersistenciaInventarioException(
                    "Error al cargar el inventario desde '" + ruta + "': " + e.getMessage(), e);
        }
    }

    private List<VentaRegistrada> leerVentasDesdeArchivo(Path ruta) {
        List<VentaRegistrada> ventas = new ArrayList<>();
        if (Files.notExists(ruta)) {
            return ventas;
        }
        try (BufferedReader reader = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            LectorCsv lector = new LectorCsv(reader, ruta);
            for (RegistroCsv registro : lector.leerTodosLosRegistros()) {
                ventas.add(convertirRegistroAVenta(registro, ruta));
            }
            return ventas;
        } catch (IOException e) {
            throw new PersistenciaInventarioException(
                    "Error al cargar ventas desde '" + ruta + "': " + e.getMessage(), e);
        }
    }

    private void validarProductoParaGuardar(Producto producto, int posicion) {
        if (producto == null) {
            throw new PersistenciaInventarioException(
                    "No se puede guardar un producto nulo en '" + rutaArchivo + "' (elemento #" + posicion + ").");
        }
        try {
            ValidarCampos.validarObligatorio(producto.getCodigo(), "ID");
            ValidarCampos.validarObligatorio(producto.getNombre(), "Nombre");
        } catch (IllegalArgumentException ex) {
            throw new PersistenciaInventarioException(
                    "Producto inválido en '" + rutaArchivo + "' (elemento #" + posicion + "): " + ex.getMessage(),
                    ex);
        }
        BigDecimal precio = producto.getPrecio();
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PersistenciaInventarioException(
                    "Precio inválido en '" + rutaArchivo + "' (elemento #" + posicion
                    + "): debe ser un número mayor que cero.");
        }
        if (producto.getStockActual() < 0) {
            throw new PersistenciaInventarioException(
                    "Stock actual inválido en '" + rutaArchivo + "' (elemento #" + posicion
                    + "): debe ser mayor o igual que cero.");
        }
        if (producto.getStockMinimo() < 0) {
            throw new PersistenciaInventarioException(
                    "Stock mínimo inválido en '" + rutaArchivo + "' (elemento #" + posicion
                    + "): debe ser mayor o igual que cero.");
        }
    }

    private String formatearProductoCsv(Producto producto) {
        return escaparCampoCsv(producto.getCodigo().strip()) + SEPARADOR
                + escaparCampoCsv(producto.getNombre().strip()) + SEPARADOR
                + escaparCampoCsv(producto.getPrecio().toPlainString()) + SEPARADOR
                + escaparCampoCsv(Integer.toString(producto.getStockActual())) + SEPARADOR
                + escaparCampoCsv(Integer.toString(producto.getStockMinimo()));
    }

    private String formatearVentaCsv(VentaRegistrada venta) {
        return String.join(String.valueOf(SEPARADOR),
                TIPO_VENTA,
                Long.toString(venta.numero()),
                venta.fechaVenta().toString(),
                escaparCampoCsv(venta.codigoProducto()),
                escaparCampoCsv(venta.nombreProducto()),
                Integer.toString(venta.cantidad()),
                venta.total().toPlainString());
    }

    private VentaRegistrada convertirRegistroAVenta(RegistroCsv registro, Path ruta) {
        List<String> campos = registro.campos;
        if (campos.size() != CANTIDAD_CAMPOS_VENTA || !TIPO_VENTA.equals(campos.get(0))) {
            throw new PersistenciaInventarioException(
                    "Error de formato de venta en '" + ruta + "' (línea " + registro.lineaInicio + ").");
        }
        try {
            return new VentaRegistrada(
                    Long.parseLong(campos.get(1).strip()),
                    LocalDate.parse(campos.get(2).strip()),
                    campos.get(3),
                    campos.get(4),
                    Integer.parseInt(campos.get(5).strip()),
                    new BigDecimal(campos.get(6).strip()));
        } catch (IllegalArgumentException | DateTimeParseException error) {
            throw new PersistenciaInventarioException(
                    "Venta inválida en '" + ruta + "' (línea " + registro.lineaInicio + ").",
                    error);
        }
    }

    private Producto convertirRegistroAProducto(RegistroCsv registro, Path ruta) {
        List<String> campos = registro.campos;
        int lineaInicio = registro.lineaInicio;

        if (campos.size() != CANTIDAD_CAMPOS) {
            throw new PersistenciaInventarioException(
                    "Error de formato CSV en '" + ruta + "' (registro iniciado en línea " + lineaInicio
                    + "): se esperaban " + CANTIDAD_CAMPOS + " campos y se encontraron " + campos.size() + ".");
        }

        String codigoRaw = campos.get(0);
        String nombreRaw = campos.get(1);
        String precioRaw = campos.get(2).strip();
        String stockActualRaw = campos.get(3).strip();
        String stockMinimoRaw = campos.get(4).strip();

        String codigo;
        String nombre;
        try {
            codigo = ValidarCampos.validarObligatorio(codigoRaw, "ID (campo 1)");
            nombre = ValidarCampos.validarObligatorio(nombreRaw, "Nombre (campo 2)");
        } catch (IllegalArgumentException ex) {
            throw new PersistenciaInventarioException(
                    "Dato obligatorio inválido en '" + ruta + "' (registro iniciado en línea " + lineaInicio
                    + "): " + ex.getMessage(), ex);
        }

        if (precioRaw.isEmpty()) {
            throw new PersistenciaInventarioException(
                    "Precio vacío en '" + ruta + "' (registro iniciado en línea " + lineaInicio + ", campo 3).");
        }

        BigDecimal precio;
        try {
            precio = new BigDecimal(precioRaw);
        } catch (NumberFormatException ex) {
            throw new PersistenciaInventarioException(
                    "Precio inválido '" + precioRaw + "' en '" + ruta
                    + "' (registro iniciado en línea " + lineaInicio + ", campo 3).", ex);
        }

        if (precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PersistenciaInventarioException(
                    "Precio fuera de rango (" + precio.toPlainString() + ") en '" + ruta
                    + "' (registro iniciado en línea " + lineaInicio + ", campo 3): debe ser mayor que cero.");
        }

        int stockActual = parsearEnteroEstricto(stockActualRaw, "Stock actual (campo 4)", lineaInicio, ruta);
        int stockMinimo = parsearEnteroEstricto(stockMinimoRaw, "Stock mínimo (campo 5)", lineaInicio, ruta);

        return new Producto(codigo, nombre, precio, stockActual, stockMinimo);
    }

    private int parsearEnteroEstricto(String texto, String nombreCampo, int lineaInicio, Path ruta) {
        if (texto.isEmpty()) {
            throw new PersistenciaInventarioException(
                    nombreCampo + " vacío en '" + ruta + "' (registro iniciado en línea " + lineaInicio + ").");
        }
        int valor;
        try {
            valor = Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            throw new PersistenciaInventarioException(
                    nombreCampo + " inválido '" + texto + "' en '" + ruta
                    + "' (registro iniciado en línea " + lineaInicio + ").", ex);
        }
        if (valor < 0) {
            throw new PersistenciaInventarioException(
                    nombreCampo + " negativo (" + valor + ") en '" + ruta
                    + "' (registro iniciado en línea " + lineaInicio + "): debe ser mayor o igual que cero.");
        }
        return valor;
    }

    private String escaparCampoCsv(String valor) {
        String texto = valor != null ? valor : "";
        boolean requiereComillas = false;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == SEPARADOR || c == COMILLA || c == '\n' || c == '\r') {
                requiereComillas = true;
                break;
            }
        }
        if (!requiereComillas) {
            return texto;
        }
        StringBuilder sb = new StringBuilder(texto.length() + 4);
        sb.append(COMILLA);
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == COMILLA) {
                sb.append(COMILLA).append(COMILLA);
            } else {
                sb.append(c);
            }
        }
        sb.append(COMILLA);
        return sb.toString();
    }

    private void limpiarTemporalSinOcultarError(Path archivoTemporal, Throwable causaOriginal) {
        if (archivoTemporal == null) {
            return;
        }
        try {
            Files.deleteIfExists(archivoTemporal);
        } catch (IOException exBorrado) {
            causaOriginal.addSuppressed(exBorrado);
        }
    }

    private static final class RegistroCsv {
        private final int lineaInicio;
        private final List<String> campos;

        private RegistroCsv(int lineaInicio, List<String> campos) {
            this.lineaInicio = lineaInicio;
            this.campos = campos;
        }
    }

    private static final class LectorCsv {
        private final Reader reader;
        private final Path ruta;
        private int lineaActual = 1;
        private boolean ultimoCaracterEraCr = false;

        private LectorCsv(Reader reader, Path ruta) {
            this.reader = reader;
            this.ruta = ruta;
        }

        private List<RegistroCsv> leerTodosLosRegistros() throws IOException {
            List<RegistroCsv> registros = new ArrayList<>();
            while (true) {
                int primerCaracter = leerSiguienteCaracter();
                if (primerCaracter == -1) {
                    break;
                }
                char c = (char) primerCaracter;
                if (c == '\n') {
                    if (ultimoCaracterEraCr) {
                        ultimoCaracterEraCr = false;
                        continue;
                    }
                    lineaActual++;
                    continue;
                }
                if (c == '\r') {
                    ultimoCaracterEraCr = true;
                    lineaActual++;
                    continue;
                }
                ultimoCaracterEraCr = false;
                int lineaInicioRegistro = lineaActual;
                List<String> campos = leerRegistroEmpezandoCon(c, lineaInicioRegistro);
                registros.add(new RegistroCsv(lineaInicioRegistro, campos));
            }
            return registros;
        }

        private List<String> leerRegistroEmpezandoCon(char primerChar, int lineaInicioRegistro) throws IOException {
            List<String> campos = new ArrayList<>(CANTIDAD_CAMPOS);
            StringBuilder campoActual = new StringBuilder();
            boolean enComillas = false;
            boolean campoEntreComillas = false;
            boolean esperabaSeparadorOFin = false;
            char caracterActual = primerChar;

            while (true) {
                if (esperabaSeparadorOFin) {
                    if (caracterActual == SEPARADOR) {
                        campos.add(campoActual.toString());
                        campoActual.setLength(0);
                        esperabaSeparadorOFin = false;
                        campoEntreComillas = false;
                    } else if (caracterActual == '\n') {
                        if (!ultimoCaracterEraCr) {
                            lineaActual++;
                        }
                        ultimoCaracterEraCr = false;
                        campos.add(campoActual.toString());
                        return campos;
                    } else if (caracterActual == '\r') {
                        ultimoCaracterEraCr = true;
                        lineaActual++;
                        campos.add(campoActual.toString());
                        consumirLfSiSigue();
                        return campos;
                    } else {
                        throw new PersistenciaInventarioException(
                                "Carácter inesperado '" + caracterActual + "' tras comilla de cierre en '"
                                + ruta + "' (registro iniciado en línea " + lineaInicioRegistro
                                + ", línea actual " + lineaActual + ").");
                    }
                } else if (enComillas) {
                    if (caracterActual == COMILLA) {
                        int siguiente = leerSiguienteCaracter();
                        if (siguiente == -1) {
                            throw new PersistenciaInventarioException(
                                    "Comillas sin cerrar en '" + ruta + "' (registro iniciado en línea "
                                    + lineaInicioRegistro + ", línea actual " + lineaActual + ").");
                        }
                        if ((char) siguiente == COMILLA) {
                            campoActual.append(COMILLA);
                        } else {
                            enComillas = false;
                            esperabaSeparadorOFin = true;
                            caracterActual = (char) siguiente;
                            continue;
                        }
                    } else {
                        if (caracterActual == '\n') {
                            if (!ultimoCaracterEraCr) {
                                lineaActual++;
                            }
                            ultimoCaracterEraCr = false;
                            campoActual.append('\n');
                        } else if (caracterActual == '\r') {
                            ultimoCaracterEraCr = true;
                            lineaActual++;
                            consumirLfSiSigue();
                            campoActual.append('\n');
                        } else {
                            ultimoCaracterEraCr = false;
                            campoActual.append(caracterActual);
                        }
                    }
                } else {
                    if (campoActual.length() == 0 && !campoEntreComillas && caracterActual == COMILLA) {
                        enComillas = true;
                        campoEntreComillas = true;
                    } else if (caracterActual == COMILLA) {
                        throw new PersistenciaInventarioException(
                                "Comilla doble sin escapar dentro de campo no entrecomillado en '"
                                + ruta + "' (registro iniciado en línea " + lineaInicioRegistro
                                + ", línea actual " + lineaActual + ").");
                    } else if (caracterActual == SEPARADOR) {
                        campos.add(campoActual.toString());
                        campoActual.setLength(0);
                        campoEntreComillas = false;
                    } else if (caracterActual == '\n') {
                        if (!ultimoCaracterEraCr) {
                            lineaActual++;
                        }
                        ultimoCaracterEraCr = false;
                        campos.add(campoActual.toString());
                        return campos;
                    } else if (caracterActual == '\r') {
                        ultimoCaracterEraCr = true;
                        lineaActual++;
                        campos.add(campoActual.toString());
                        consumirLfSiSigue();
                        return campos;
                    } else {
                        ultimoCaracterEraCr = false;
                        campoActual.append(caracterActual);
                    }
                }

                int siguiente = leerSiguienteCaracter();
                if (siguiente == -1) {
                    if (enComillas) {
                        throw new PersistenciaInventarioException(
                                "Comillas sin cerrar al final del archivo '" + ruta
                                + "' (registro iniciado en línea " + lineaInicioRegistro
                                + ", línea actual " + lineaActual + ").");
                    }
                    campos.add(campoActual.toString());
                    return campos;
                }
                caracterActual = (char) siguiente;
            }
        }

        private void consumirLfSiSigue() throws IOException {
            reader.mark(1);
            int siguiente = reader.read();
            if (siguiente == '\n') {
                ultimoCaracterEraCr = false;
            } else {
                reader.reset();
            }
        }

        private int leerSiguienteCaracter() throws IOException {
            return reader.read();
        }
    }

    public static class PersistenciaInventarioException extends RuntimeException {
        public PersistenciaInventarioException(String mensaje) {
            super(mensaje);
        }

        public PersistenciaInventarioException(String mensaje, Throwable causa) {
            super(mensaje, causa);
        }
    }
}
