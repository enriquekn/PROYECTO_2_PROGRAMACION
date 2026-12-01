import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GestorProductos {

    private HashMap<String, ArrayList<Producto>> productosPorCategoria;
    private ArrayList<Producto> todosLosProductos;

    // Constructor vacío: el gestor nace con su mapa listo para usar
    public GestorProductos() {
        this.productosPorCategoria = new HashMap<>();
        this.todosLosProductos = new ArrayList<>();
    }

    /**
     * Agrega un producto clasificándolo automáticamente por su categoría.
     */
    public void agregarProducto(Producto producto) {
        if (producto == null) {
            return;
        }

        String categoria = producto.getCategoria();

        // Si la categoría aún no existe en el mapa, creamos su lista vacía
        if (!productosPorCategoria.containsKey(categoria)) {
            productosPorCategoria.put(categoria, new ArrayList<>());
        }

        // Añadimos el producto a la lista de su categoría
        productosPorCategoria.get(categoria).add(producto);
        // Y también lo añadimos a la lista general para mantener ambas sincronizadas
        todosLosProductos.add(producto);
    }

    /**
     * Crear categoría por separado.
     */
    public void crearCategoria(String categoria)  {
        if (categoria != null && !categoria.isBlank()) {
            productosPorCategoria.putIfAbsent(categoria, new ArrayList<>());
        }
    }

    /**
     * Muestra los productos de una categoría específica
     */
    public ArrayList<Producto> getProductosPorCategoria(String categoria) {
        return productosPorCategoria.getOrDefault(categoria, new ArrayList<>());
    }

    /**
     * Muestra los nombres de las categorías disponibles
     */
    public ArrayList<String> getCategoriasDisponibles() {
        return new ArrayList<>(productosPorCategoria.keySet());
    }

    /**
     * Muestra todas las categorías con sus productos.
     */
    public void mostrarCategorias() {
        if (productosPorCategoria.isEmpty()) {
            System.out.println("El catálogo está vacío.");
            return;
        }
        for (Map.Entry<String, ArrayList<Producto>> entrada : productosPorCategoria.entrySet()) {
            String categoria = entrada.getKey();
            ArrayList<Producto> listaProductos = entrada.getValue();

            System.out.println("\n--- " + categoria.toUpperCase() + " ---");
            for (Producto p : listaProductos) {
                System.out.println("  - " + p.mostrarInformacion());
            }
        }
    }

    /**
     * Muestra todos los productos numerados del 1 al N para selección en menú.
     */
    public void mostrarProductosNumerados() {
        if (todosLosProductos.isEmpty()) {
            System.out.println("El catálogo está vacío.");
            return;
        }

        System.out.println("\n=== PRODUCTOS DISPONIBLES ===");
        for (int i = 0; i < todosLosProductos.size(); i++) {
            System.out.println((i + 1) + ". " + todosLosProductos.get(i).mostrarInformacion());
        }
    }

    /**
     * Muestra todos los productos en un ArrayList
     */
    public ArrayList<Producto> obtenerTodosLosProductos() {
        return new ArrayList<>(todosLosProductos);
    }



}
