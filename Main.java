import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

/**
 * Sistema de gestion de inventario y ventas.
 * Permite registrar productos, realizar ventas, actualizar el stock
 * y generar reportes de ventas e inventario.
 */
public class SistemaInventarioVentas {

    /**
     * Representa un producto almacenado en el inventario.
     */
    static class Producto {
        String nombre;
        int cantidad;
        double precio;

        /**
         * Crea un nuevo producto con su nombre, cantidad y precio.
         *
         * @param nombre   nombre del producto
         * @param cantidad cantidad disponible en inventario
         * @param precio   precio por unidad del producto
         */
        Producto(String nombre, int cantidad, double precio) {
            this.nombre = nombre;
            this.cantidad = cantidad;
            this.precio = precio;
        }
    }

    /**
     * Representa una venta realizada dentro del sistema.
     */
    static class Venta {
        String producto;
        int cantidadVendida;
        double totalPagado;

        /**
         * Crea un nuevo registro de venta.
         *
         * @param producto        nombre del producto vendido
         * @param cantidadVendida cantidad de unidades vendidas
         * @param totalPagado     valor total pagado por la venta
         */
        Venta(String producto, int cantidadVendida, double totalPagado) {
            this.producto = producto;
            this.cantidadVendida = cantidadVendida;
            this.totalPagado = totalPagado;
        }
    }

    // Objeto encargado de leer los datos ingresados por el usuario.
    static Scanner scanner = new Scanner(System.in).useLocale(Locale.US);

    // Lista donde se almacenan los productos registrados.
    static ArrayList<Producto> inventario = new ArrayList<>();

    // Lista donde se almacenan las ventas realizadas.
    static ArrayList<Venta> ventas = new ArrayList<>();

    /**
     * Metodo principal del programa.
     * Controla la ejecucion general del sistema mediante un menu de opciones.
     *
     * @param args argumentos de la linea de comandos
     */
    public static void main(String[] args) {
        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opcion: ");

            switch (opcion) {
                case 1:
                    ingresarProducto();
                    break;
                case 2:
                    realizarVenta();
                    break;
                case 3:
                    generarReporteVentas();
                    break;
                case 4:
                    generarReporteStock();
                    break;
                case 5:
                    System.out.println("Gracias por usar el sistema. Hasta luego.");
                    break;
                default:
                    System.out.println("Opcion invalida. Intente nuevamente.");
            }

            System.out.println();
        } while (opcion != 5);
    }

    /**
     * Muestra en pantalla el menu principal del sistema.
     */
    static void mostrarMenu() {
        System.out.println("=== Sistema de Gestion de Inventario y Ventas ===");
        System.out.println("1. Ingresar nuevo producto");
        System.out.println("2. Realizar venta");
        System.out.println("3. Generar reporte de ventas");
        System.out.println("4. Generar reporte de stock");
        System.out.println("5. Salir");
    }

    /**
     * Permite registrar un nuevo producto en el inventario.
     * Valida que el nombre no este vacio, que el producto no exista,
     * que la cantidad no sea negativa y que el precio sea mayor que cero.
     */
    static void ingresarProducto() {
        String nombre = leerTexto("Ingrese nombre del producto: ");

        if (nombre.isEmpty()) {
            System.out.println("El nombre del producto no puede estar vacio.");
            return;
        }

        if (buscarProducto(nombre) != -1) {
            System.out.println("Ese producto ya existe en el inventario.");
            return;
        }

        int cantidad = leerEntero("Ingrese cantidad disponible: ");
        if (cantidad < 0) {
            System.out.println("La cantidad no puede ser negativa.");
            return;
        }

        double precio = leerDouble("Ingrese precio por unidad: ");
        if (precio <= 0) {
            System.out.println("El precio debe ser mayor que cero.");
            return;
        }

        inventario.add(new Producto(nombre, cantidad, precio));
        System.out.println("Producto '" + nombre + "' agregado exitosamente.");
    }

    /**
     * Permite realizar la venta de un producto registrado.
     * Verifica que el inventario no este vacio, que el producto exista,
     * que la cantidad ingresada sea valida y que haya stock suficiente.
     */
    static void realizarVenta() {
        if (inventario.isEmpty()) {
            System.out.println("No hay productos registrados en el inventario.");
            return;
        }

        String nombre = leerTexto("Ingrese nombre del producto a vender: ");
        int posicion = buscarProducto(nombre);

        if (posicion == -1) {
            System.out.println("El producto no existe.");
            return;
        }

        int cantidadVenta = leerEntero("Ingrese cantidad a vender: ");
        if (cantidadVenta <= 0) {
            System.out.println("La cantidad a vender debe ser mayor que cero.");
            return;
        }

        Producto producto = inventario.get(posicion);

        if (cantidadVenta > producto.cantidad) {
            System.out.println("Stock insuficiente. Solo hay " + producto.cantidad + " unidades disponibles.");
            return;
        }

        // Calcula el total de la venta y actualiza la cantidad disponible.
        double total = calcularTotal(producto.precio, cantidadVenta);
        producto.cantidad -= cantidadVenta;

        // Registra la venta en la lista de ventas realizadas.
        ventas.add(new Venta(producto.nombre, cantidadVenta, total));

        System.out.println("Venta realizada. Total a pagar: " + total);
    }

    /**
     * Genera y muestra en pantalla el reporte de todas las ventas realizadas.
     * Tambien calcula el valor total acumulado de las ventas.
     */
    static void generarReporteVentas() {
        if (ventas.isEmpty()) {
            System.out.println("No se han realizado ventas.");
            return;
        }

        double acumulado = 0;
        System.out.println("=== Reporte de Ventas ===");

        for (Venta venta : ventas) {
            System.out.println("Producto: " + venta.producto +
                    ", Cantidad vendida: " + venta.cantidadVendida +
                    ", Total pagado: " + venta.totalPagado);
            acumulado += venta.totalPagado;
        }

        System.out.println("Total general vendido: " + acumulado);
    }

    /**
     * Genera y muestra en pantalla el reporte del stock actual.
     * Presenta el nombre, la cantidad disponible y el precio de cada producto.
     */
    static void generarReporteStock() {
        if (inventario.isEmpty()) {
            System.out.println("No hay productos registrados.");
            return;
        }

        System.out.println("=== Reporte de Stock ===");

        for (Producto producto : inventario) {
            System.out.println("Producto: " + producto.nombre +
                    ", Cantidad disponible: " + producto.cantidad +
                    ", Precio: " + producto.precio);
        }
    }

    /**
     * Busca un producto en el inventario a partir de su nombre.
     * La comparacion se realiza sin distinguir mayusculas de minusculas.
     *
     * @param nombreBuscado nombre del producto que se desea buscar
     * @return la posicion del producto si existe; de lo contrario, retorna -1
     */
    static int buscarProducto(String nombreBuscado) {
        for (int i = 0; i < inventario.size(); i++) {
            if (inventario.get(i).nombre.equalsIgnoreCase(nombreBuscado)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Calcula el valor total de una venta.
     *
     * @param precio   precio unitario del producto
     * @param cantidad cantidad de unidades vendidas
     * @return total a pagar por la venta
     */
    static double calcularTotal(double precio, int cantidad) {
        return precio * cantidad;
    }

    /**
     * Solicita y lee un texto ingresado por el usuario.
     *
     * @param mensaje mensaje que se muestra en pantalla
     * @return texto ingresado por el usuario sin espacios al inicio o al final
     */
    static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    /**
     * Solicita y lee un numero entero.
     * Si el dato ingresado no es valido, vuelve a solicitarlo.
     *
     * @param mensaje mensaje que se muestra en pantalla
     * @return numero entero ingresado por el usuario
     */
    static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (scanner.hasNextInt()) {
                int numero = scanner.nextInt();
                scanner.nextLine();
                return numero;
            }
            System.out.println("Entrada invalida. Debe ingresar un numero entero.");
            scanner.nextLine();
        }
    }

    /**
     * Solicita y lee un numero decimal.
     * Si el dato ingresado no es valido, vuelve a solicitarlo.
     *
     * @param mensaje mensaje que se muestra en pantalla
     * @return numero decimal ingresado por el usuario
     */
    static double leerDouble(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            if (scanner.hasNextDouble()) {
                double numero = scanner.nextDouble();
                scanner.nextLine();
                return numero;
            }
            System.out.println("Entrada invalida. Debe ingresar un numero.");
            scanner.nextLine();
        }
    }
}
