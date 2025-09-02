import java.util.*;

public class RepositorioClientes {
    private Map<String, Cliente> clientes = new HashMap<>();

    public Cliente obtenerOCrear(String id, String nombre) {
        return clientes.computeIfAbsent(id, k -> new Cliente(id, nombre));
    }

    public Cliente buscarPorId(String id) { return clientes.get(id); }

    public void registrarCompra(String id, String nombre, Libro libro) {
        Cliente c = obtenerOCrear(id, nombre);
        c.agregarCompra(libro);
    }

    public Collection<Cliente> listar() { return clientes.values(); }
}
