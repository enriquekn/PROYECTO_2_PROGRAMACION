import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

/**
 * Clase principal del programa.
 *
 */
public class Main {

    public static void main(String[] args) {

        Scanner teclado = new Scanner(System.in);

        GestorProductos catalogo = new GestorProductos();
        GestorColaPedidos colaPedidos = new GestorColaPedidos();

        catalogo.crearCategoria("Bebidas");
        catalogo.crearCategoria("Comidas");
        catalogo.crearCategoria("Postres");

        // El camarero será el mismo durante esta ejecución del programa.
        Camarero camarero = new Camarero("Carlos", "C01");

        // Creamos los productos en variables para poder usarlos tanto en el catálogo como en los tickets
        Producto cafe = new Bebida("Café", 1.80, "Bebidas", 10, "mediano");
        Producto bocadillo = new Comida("Bocadillo", 3.50, "Comidas", 10, true);
        Producto zumo = new Bebida("Zumo", 2.20, "Bebidas", 10, "grande");
        Producto galleta = new Producto("Galleta", 1.00, "Postres", 10);
        Producto croissant = new Comida("Croissant", 1.70, "Comidas", 10, false);

        try {
            Producto productoInvalido = new Producto("Tarta", -2.50, "Postres", 10);
            catalogo.agregarProducto(productoInvalido);
        } catch (IllegalArgumentException e) {
            System.out.println("Error al crear el producto: " + e.getMessage());
        }

        catalogo.agregarProducto(cafe);
        catalogo.agregarProducto(bocadillo);
        catalogo.agregarProducto(zumo);
        catalogo.agregarProducto(galleta);
        catalogo.agregarProducto(croissant);

        Ticket t1 = new Ticket(new Cliente("Ana", "600111222"), camarero);
        t1.agregarProducto(cafe, 2);
        colaPedidos.agregarTicket(t1);

        Ticket t2 = new Ticket(new Cliente("Luis", "600333444"), camarero);
        t2.agregarProducto(bocadillo, 1);
        colaPedidos.agregarTicket(t2);

        Ticket t3 = new Ticket(new Cliente("Marta", "600555666"), camarero);
        t3.agregarProducto(zumo, 1);
        colaPedidos.agregarTicket(t3);

        // Esta clase se encarga del archivo donde guardamos el historial.
        GestorTickets gestorTickets = new GestorTickets();

        System.out.println("=== NUEVO TICKET ===");
        Cliente cliente = crearCliente(teclado);
        Ticket ticketActual = new Ticket(cliente, camarero);

        int opcion;

        do {
            mostrarMenu(ticketActual);
            opcion = leerEntero(teclado, "Seleccione una opción: ");

            switch (opcion) {
                case 1:
                    mostrarCatalogo(catalogo);
                    break;

                case 2:
                    agregarProductoAlTicket(teclado, catalogo, ticketActual);
                    break;

                case 3:
                    ticketActual.mostrarTicket();
                    break;

                case 4:
                    aplicarDescuento(teclado, ticketActual);
                    break;

                case 5:
                    System.out.printf("Total actual del ticket: %.2f €%n",
                            ticketActual.calcularTotal());
                    break;

                case 6:
                    /*
                     * Finalizamos el ticket actual y lo guardamos en disco.
                     * Después se crea un nuevo cliente y un nuevo Ticket.
                     */
                    if (gestorTickets.guardarTicket(ticketActual)) {
                        colaPedidos.agregarTicket(ticketActual);
                        System.out.println("Ticket nº "
                                + ticketActual.getNumeroTicket()
                                + " guardado correctamente.");

                        System.out.println("\n=== NUEVO TICKET ===");
                        cliente = crearCliente(teclado);
                        ticketActual = new Ticket(cliente, camarero);

                        System.out.println("Nuevo ticket nº "
                                + ticketActual.getNumeroTicket()
                                + " creado.");
                    } else {
                        System.out.println("No se puede guardar un ticket vacío.");
                    }
                    break;

                case 7:
                    gestorTickets.mostrarTicketsGuardados();
                    break;

                case 8:
                    eliminarProducto(teclado, ticketActual);
                    break;

                case 9:
                    crearCategoriaProducto(teclado, catalogo);
                    break;

                case 10:
                    colaPedidos.atenderSiguienteTicket();
                    break;

                case 11:
                    gestorTickets.exportarTicketJSON(ticketActual);
                    break;


                case 0:
                    if (ticketActual.getContadorProductos() > 0) {
                        System.out.println("ATENCIÓN: el ticket actual tiene productos "
                                + "pero no se ha finalizado ni guardado.");
                    }
                    System.out.println("Gracias por utilizar Cafetería Java.");
                    break;

                default:
                    System.out.println("Opción incorrecta. Inténtelo de nuevo.");
            }

            System.out.println();

        } while (opcion != 0);

        teclado.close();
    }

    /**
     * Muestra las opciones principales e indica qué ticket está abierto.
     */
    private static void mostrarMenu(Ticket ticketActual) {
        System.out.println("================================");
        System.out.println("         CAFETERÍA JAVA");
        System.out.println("       Ticket actual: nº "
                + ticketActual.getNumeroTicket());
        System.out.println("================================");
        System.out.println("1. Ver productos disponibles");
        System.out.println("2. Añadir producto al ticket actual");
        System.out.println("3. Mostrar ticket actual");
        System.out.println("4. Aplicar descuento a un producto");
        System.out.println("5. Consultar total actual");
        System.out.println("6. Finalizar y guardar ticket");
        System.out.println("7. Ver tickets guardados");
        System.out.println("8. Eliminar producto del ticket actual");
        System.out.println("9. Crear categoría productos");
        System.out.println("10. Atender siguiente ticket en la cola");
        System.out.println("11. Exportar ticket a JSON.");
        System.out.println("0. Salir");
        System.out.println("================================");
    }

    /**
     * Crea un cliente usando los datos introducidos por teclado.
     */
    private static Cliente crearCliente(Scanner teclado) {
        String nombre;
        String telefono;

        do {
            System.out.print("Nombre del cliente: ");
            nombre = teclado.nextLine().trim();

            if (nombre.isEmpty()) {
                System.out.println("El nombre no puede estar vacío.");
            }
        } while (nombre.isEmpty());

        System.out.print("Teléfono del cliente: ");
        telefono = teclado.nextLine().trim();

        return new Cliente(nombre, telefono);
    }

    /**
     * Recorre el array del catálogo y muestra todos los productos.
     */
    private static void mostrarCatalogo(GestorProductos catalogo) {
        catalogo.mostrarCategorias();
    }

    /**
     * Permite elegir un producto del catálogo y añadirlo al ticket actual.
     */
    private static void agregarProductoAlTicket(Scanner teclado,
                                                 GestorProductos catalogo,
                                                 Ticket ticket) {

        ArrayList<Producto> listaProductos = catalogo.obtenerTodosLosProductos();

        catalogo.mostrarProductosNumerados();

        int numeroProducto = leerEntero(teclado,
                "Seleccione el número del producto que desea añadir: ");

        if (numeroProducto < 1 || numeroProducto > listaProductos.size()) {
            System.out.println("El producto seleccionado no existe.");
            return;
        }

        Producto productoElegido = listaProductos.get(numeroProducto - 1);

        int cantidad = leerEntero(teclado, "Introduce cantidad: ");

        boolean agregado = ticket.agregarProducto(productoElegido, cantidad);

        if (agregado) {
            System.out.println("Producto añadido correctamente: "
                    + productoElegido.getNombre());
        }
    }

    /**
     * Permite elegir un producto del ticket y eliminarlo del ticket actual.
     */
    private static void eliminarProducto(Scanner teclado,
                                         Ticket ticketActual) {
        if (ticketActual.getProductos().isEmpty()) {
            System.out.println("No hay productos en el ticket.");
            return;
        }

        ticketActual.mostrarTicket();

        int numeroProducto = leerEntero(teclado,
                "Seleccione el número del producto que desea eliminar: ");

        if (numeroProducto < 1 || numeroProducto > ticketActual.getProductos().size()) {
            System.out.println("El producto seleccionado no existe.");
            return;
        }

        Producto productoElegido = ticketActual.getProductos().get(numeroProducto - 1);

        int cantidad = leerEntero(teclado, "Introduce cantidad: ");

        if (cantidad <= 0) {
            System.out.println("La cantidad debe ser mayor que 0.");
            return;
        }

        boolean eliminado = ticketActual.eliminarProducto(productoElegido, cantidad);

        if (eliminado) {
            System.out.println("Producto eliminado correctamente: "
                    + productoElegido.getNombre());
        }
    }

    public static void crearCategoriaProducto(Scanner teclado, GestorProductos catalogo) {

        String categoria;

        do {
            System.out.print("Introduce el nombre de la nueva categoría: ");
            categoria = teclado.nextLine().trim();

            if (categoria.isEmpty()) {
                System.out.println("El nombre no puede estar vacío.");
            }
        } while (categoria.isEmpty());

        catalogo.crearCategoria(categoria);
        System.out.println("Categoría '" + categoria + "' creada correctamente.");
        mostrarCatalogo(catalogo);

    }

    /**
     * Aplica un descuento a un producto para demostrar la interfaz
     * Descontable. Igual que en la versión anterior, el descuento se calcula
     * y se muestra, pero no modifica el precio original del catálogo.
     */
    private static void aplicarDescuento(Scanner teclado, Ticket ticket) {

        if (ticket.getContadorProductos() == 0) {
            System.out.println("No hay productos en el ticket.");
            return;
        }

        System.out.println("\n--- PRODUCTOS DEL TICKET ---");

        ArrayList<Producto> productos = ticket.getProductos();

        for (int i = 0; i < ticket.getContadorProductos(); i++) {
            System.out.println((i + 1) + ". " + productos.get(i).mostrarInformacion());
        }

        int numeroProducto = leerEntero(teclado,
                "Seleccione el producto al que desea aplicar el descuento: ");

        if (numeroProducto < 1 || numeroProducto > ticket.getContadorProductos()) {
            System.out.println("El producto seleccionado no existe en el ticket.");
            return;
        }

        double porcentaje = leerDouble(teclado,
                "Introduzca el porcentaje de descuento (0-100): ");

        if (porcentaje < 0 || porcentaje > 100) {
            System.out.println("El porcentaje debe estar entre 0 y 100.");
            return;
        }

        Producto producto = productos.get(numeroProducto - 1);
        Descontable descontable = producto;
        double precioConDescuento = descontable.aplicarDescuento(porcentaje);

        System.out.println("\n--- DESCUENTO ---");
        System.out.println("Producto: " + producto.getNombre());
        System.out.printf("Precio original: %.2f €%n", producto.getPrecio());
        System.out.printf("Descuento aplicado: %.2f%%%n", porcentaje);
        System.out.printf("Precio con descuento: %.2f €%n", precioConDescuento);
    }

    private static int leerEntero(Scanner teclado, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = teclado.nextLine();

            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Debe introducir un número entero.");
            }
        }
    }

    private static double leerDouble(Scanner teclado, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = teclado.nextLine().replace(',', '.');

            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Debe introducir un número válido.");
            }
        }
    }
}
