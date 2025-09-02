import java.util.ArrayList;
import java.util.List;

public class Cliente {
    private String id;
    private String nombre;
    private List<Libro> librosComprados = new ArrayList<>();

    public Cliente(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public List<Libro> getLibrosComprados() { return new ArrayList<>(librosComprados); }
    void agregarCompra(Libro libro) { librosComprados.add(libro); }

    @Override public String toString() {
        return nombre + " [" + id + "] — compras: " + librosComprados.size();
    }
}

