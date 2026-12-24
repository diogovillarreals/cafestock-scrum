# CaféStock · Sprint 2

**Escenario A · Inventario y ventas de una cafetería**

CaféStock es una aplicación de escritorio en Java y Swing. Permite registrar productos y ventas, consultar el inventario, obtener un reporte de ventas por fechas y calcular cuántas unidades pedir de cada producto.

[Tablero de Trello](https://trello.com/b/FAkNTyRm) · [Repositorio en GitHub](https://github.com/diogovillarreals/cafestock-scrum)

## Ejecutar la aplicación

Se necesita **Java 17 o superior**. El repositorio incluye el ejecutable y los datos de prueba.

1. Descarga el proyecto y extrae el ZIP, o clona el repositorio.
2. Abre una terminal en la carpeta que contiene `pom.xml`.
3. Comprueba la versión de Java y ejecuta la aplicación desde `dist`.

```bash
java -version
cd dist
java -jar cafestock-1.0-SNAPSHOT.jar
```

**Directorio de ejecución.** CaféStock busca la carpeta `data` en el directorio desde el que se inicia. Al ejecutar el JAR desde `dist`, la aplicación carga los 12 productos y las 15 ventas de ejemplo. Si se inicia desde la raíz del proyecto, usa otra carpeta `data` y el inventario puede aparecer vacío.

## Funcionalidades

| Historia | Uso |
| --- | --- |
| HU-A1 · Registrar producto | Ingresa el nombre, el precio de venta, el stock actual y el mínimo. El sistema asigna un ID secuencial de solo lectura y rechaza nombres repetidos aunque cambien las mayúsculas o los espacios sobrantes. |
| HU-A2 · Consultar y editar el inventario | Busca un producto por ID o nombre en el panel derecho. Puedes editar sus datos y conservar el mismo ID. |
| HU-A3 · Registrar venta | Selecciona el producto, la fecha y la cantidad. Al registrar la venta, la aplicación calcula el total y descuenta las unidades del inventario. |
| HU-A4 · Reporte de ventas | Selecciona dos fechas y pulsa **Consultar**. El reporte incluye ambos días, suma los importes y muestra hasta cinco productos ordenados por unidades vendidas. En caso de empate, se ordenan por nombre. |
| HU-A5 · Sugerencia de reposición | Ingresa de 1 a 30 días hasta el próximo pedido y pulsa **Calcular sugerencia** para ver cuántas unidades pedir de cada producto. |

## Archivos de datos

Al ejecutar el JAR desde `dist`, la aplicación guarda los cambios en dos archivos que vuelve a leer al abrirse.

| Archivo | Contenido |
| --- | --- |
| `dist/data/productos.csv` | ID, nombre, precio de venta, stock actual y stock mínimo. |
| `dist/data/ventas.csv` | Historial de ventas con fecha, ID y nombre del producto, cantidad e importe. |

Ambos archivos se relacionan mediante el ID del producto. En los datos de ejemplo, los identificadores van de `0001` a `0012`. El siguiente registro recibe el ID `0013`.

## Pruebas y compilación

Para trabajar con el código fuente se necesita un JDK 17 o superior y Maven. En NetBeans, abre el proyecto que contiene `pom.xml` y selecciona **Test** en el menú contextual del proyecto.

Desde una terminal en la raíz del proyecto, ejecuta las pruebas de JUnit y genera el JAR con Maven.

```bash
mvn clean package
```

Maven genera `target/cafestock-1.0-SNAPSHOT.jar`. El ejecutable incluido en `dist` se conserva hasta que se reemplace manualmente.

En el cierre del Sprint 2 se ejecutaron **62 pruebas de JUnit** con 62 aprobadas, sin fallos, errores ni omisiones.

## Equipo CaféStock

| Integrante | Rol en el Sprint 2 |
| --- | --- |
| Pablo Vizuete | Scrum Master y desarrollador |
| Diogo Villarreal | Product Owner y desarrollador |
| Steven Arauz | Desarrollador |
| Erick Guachagmira | Desarrollador |
