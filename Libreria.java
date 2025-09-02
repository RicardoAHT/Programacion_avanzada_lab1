import java.util.*;
import java.util.stream.Collectors;

public class Libreria {
    private Map<Libro, Integer> catalogo = new HashMap<>();

    public void agregarLibro(Libro l, int cantidad) {
        if (l == null || cantidad <= 0) throw new IllegalArgumentException("Datos inválidos");
        catalogo.merge(l, cantidad, Integer::sum);
    }

    public boolean eliminarLibroPorIsbn(String isbn) {
        Libro target = null;
        for (Libro l : catalogo.keySet())
            if (l.getIsbn().equalsIgnoreCase(isbn)) { target = l; break; }
        if (target != null) { catalogo.remove(target); return true; }
        return false;
    }

    /** Búsqueda "contiene" (no exacta) */
    public List<Libro> buscarPorTituloContiene(String q) {
        if (q == null) return Collections.emptyList();
        String s = q.toLowerCase();
        return catalogo.keySet().stream()
                .filter(l -> l.getTitulo().toLowerCase().contains(s))
                .collect(Collectors.toList());
    }

    public List<Libro> buscarPorAutor(String nombreAutor) {
        if (nombreAutor == null) return Collections.emptyList();
        return catalogo.keySet().stream()
                .filter(l -> l.getAutores().stream()
                        .anyMatch(a -> a.getNombre().equalsIgnoreCase(nombreAutor)))
                .collect(Collectors.toList());
    }

    public boolean venderLibro(String isbn, Cliente cliente) {
        if (isbn == null || cliente == null) return false;
        for (Map.Entry<Libro, Integer> e : catalogo.entrySet()) {
            Libro libro = e.getKey();
            int stock = e.getValue();
            if (libro.getIsbn().equalsIgnoreCase(isbn) && stock > 0) {
                catalogo.put(libro, stock - 1);
                cliente.agregarCompra(libro);
                return true;
            }
        }
        return false;
    }

    public int disponibilidad(String isbn) {
        return catalogo.entrySet().stream()
                .filter(e -> e.getKey().getIsbn().equalsIgnoreCase(isbn))
                .map(Map.Entry::getValue)
                .findFirst().orElse(0);
    }

    public Map<Libro, Integer> getCatalogo() { return Collections.unmodifiableMap(catalogo); }

    /** Útil para reconstruir historial desde JSON */
    public Map<String, Libro> mapaPorIsbn() {
        Map<String, Libro> m = new HashMap<>();
        for (Libro l : catalogo.keySet()) m.put(l.getIsbn(), l);
        return m;
    }
}

