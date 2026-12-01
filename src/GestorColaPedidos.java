import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.Queue;

public class GestorColaPedidos {

    private Queue<Ticket> colaTickets = new LinkedList<>();

    /**
     * Añade un ticket al final de la cola (FIFO).
     */
    public void agregarTicket(Ticket ticket){

        if (ticket == null) {
            return;
        }
        colaTickets.offer(ticket);
    }

    /**
     * Atiende (saca) el primer ticket de la cola siguiendo el orden FIFO,
     * muestra su información y el número de tickets que quedan pendientes.
     */
    public Ticket atenderSiguienteTicket() {

        try {
            Ticket atendido = colaTickets.remove();
            System.out.println("\n=== TICKET ATENDIDO ===");
            atendido.mostrarTicket();
            System.out.println("Tickets pendientes en cola: " + colaTickets.size());
            return atendido;
        } catch (NoSuchElementException e) {
            System.out.println("No hay tickets pendientes en la cola.");
            return null;
        }

    }

    public int getCantidadPendientes() {
        return colaTickets.size();
    }
}
