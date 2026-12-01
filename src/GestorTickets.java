import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Se encarga de guardar y consultar los tickets finalizados.
 *
 * Los tickets se almacenan en un archivo de texto llamado "tickets.txt".
 * De esta forma el historial permanece disponible aunque cerremos el programa
 * y volvamos a ejecutarlo más tarde.
 */
public class GestorTickets {

    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    private static final String NOMBRE_ARCHIVO = "tickets.txt";

    /**
     * Guarda un ticket al final del archivo.
     *
     * FileWriter con el parámetro true trabaja en modo "añadir", por lo que
     * no borra los tickets guardados anteriormente.
     *
     * @return true si se ha guardado correctamente
     */
    public boolean guardarTicket(Ticket ticket) {
        if (ticket == null || ticket.getContadorProductos() == 0) {
            return false;
        }

        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(NOMBRE_ARCHIVO, true))) {

            escritor.write(ticket.generarTextoTicket());
            escritor.write("\n");
            return true;

        } catch (IOException e) {
            System.out.println("Error al guardar el ticket: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lee el archivo línea a línea y muestra todos los tickets almacenados.
     */
    public void mostrarTicketsGuardados() {
        File archivo = new File(NOMBRE_ARCHIVO);

        if (!archivo.exists() || archivo.length() == 0) {
            System.out.println("Todavía no hay tickets guardados.");
            return;
        }

        System.out.println("\n========== HISTORIAL DE TICKETS ==========");

        try (BufferedReader lector = new BufferedReader(
                new FileReader(archivo))) {

            String linea;
            while ((linea = lector.readLine()) != null) {
                System.out.println(linea);
            }

        } catch (IOException e) {
            System.out.println("Error al leer los tickets: " + e.getMessage());
        }
    }

    /**
     * Exporta los datos principales de un Ticket a "ticket.json" usando Jackson.
     */
    public void exportarTicketJSON(Ticket ticket) {
        if (ticket == null) {
            System.out.println("No hay ningún ticket para exportar.");
            return;
        }

        // 1. Creamos la estructura exacta del ejemplo del enunciado
        Map<String, Object> jsonTicket = new LinkedHashMap<>();
        jsonTicket.put("cliente", ticket.getCliente().getNombre());
        jsonTicket.put("camarero", ticket.getCamarero().getNombre());

        ArrayList<Map<String, Object>> listaProductos = new ArrayList<>();
        ArrayList<Producto> productos = ticket.getProductos();
        ArrayList<Integer> cantidades = ticket.getCantidades();

        for (int i = 0; i < productos.size(); i++) {
            Producto p = productos.get(i);
            int cantidad = cantidades.get(i);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("Nombre", p.getNombre());
            item.put("Precio", p.getPrecio());
            item.put("Cantidad", cantidad);
            listaProductos.add(item);
        }

        double totalRedondeado = Math.round(ticket.calcularTotal() * 100.0) / 100.0;

        jsonTicket.put("Productos", listaProductos);
        jsonTicket.put("Total", totalRedondeado);

        Path ruta = Path.of("ticket.json");
        try {
            MAPPER.writeValue(ruta.toFile(), jsonTicket);
            System.out.println("Ticket exportado correctamente a ticket.json");
        } catch (IOException e) {
            System.out.println("Error al escribir el archivo ticket.json: " + e.getMessage());
        }
    }
}