import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Persistencia {
    private static final Gson G = new GsonBuilder().setPrettyPrinting().create();

    /* --------- CATÁLOGO --------- */
    public static void guardarCatalogo(Libreria lib, String archivo) {
        List<SLibro> lista = new ArrayList<>();
        for (Map.Entry<Libro,Integer> e : lib.getCatalogo().entrySet()) {
            lista.add(SLibro.from(e.getKey(), e.getValue()));
        }
        try (Writer w = Files.newBufferedWriter(Path.of(archivo))) {
            G.toJson(lista, w);
        } catch (IOException ex) {
            System.err.println("Error guardando catálogo: " + ex.getMessage());
        }
    }

    public static void cargarCatalogo(Libreria lib, String archivo) {
        Path p = Path.of(archivo);
        if (!Files.exists(p)) return;
        try (Reader r = Files.newBufferedReader(p)) {
            SLibro[] arr = G.fromJson(r, SLibro[].class);
            if (arr != null) for (SLibro s : arr) lib.agregarLibro(s.toLibro(), s.stock);
        } catch (IOException ex) {
            System.err.println("Error cargando catálogo: " + ex.getMessage());
        }
    }

    /* --------- CLIENTES --------- */
    public static void guardarClientes(RepositorioClientes repo, String archivo) {
        List<SCliente> out = new ArrayList<>();
        for (Cliente c : repo.listar()) {
            SCliente sc = new SCliente();
            sc.id = c.getId();
            sc.nombre = c.getNombre();
            sc.comprasIsbn = new ArrayList<>();
            for (Libro l : c.getLibrosComprados()) sc.comprasIsbn.add(l.getIsbn());
            out.add(sc);
        }
        try (Writer w = Files.newBufferedWriter(Path.of(archivo))) {
            G.toJson(out, w);
        } catch (IOException ex) {
            System.err.println("Error guardando clientes: " + ex.getMessage());
        }
    }

    public static void cargarClientes(RepositorioClientes repo, String archivo, Libreria lib) {
        Path p = Path.of(archivo);
        if (!Files.exists(p)) return;
        try (Reader r = Files.newBufferedReader(p)) {
            SCliente[] arr = G.fromJson(r, SCliente[].class);
            if (arr == null) return;
            Map<String, Libro> porIsbn = lib.mapaPorIsbn();
            for (SCliente sc : arr) {
                Cliente c = repo.obtenerOCrear(sc.id, sc.nombre);
                if (sc.comprasIsbn != null) {
                    for (String isbn : sc.comprasIsbn) {
                        Libro l = porIsbn.get(isbn);
                        if (l != null) c.agregarCompra(l);
                    }
                }
            }
        } catch (IOException ex) {
            System.err.println("Error cargando clientes: " + ex.getMessage());
        }
    }

    /* --------- DTOs internos --------- */
    static class SLibro {
        String type, titulo, isbn;
        double precio;
        int anioPublicacion;
        List<Autor> autores;
        String genero;          // si Novela
        String nivelEducativo;  // si Librotexto
        int stock;

        static SLibro from(Libro l, int stock) {
            SLibro s = new SLibro();
            s.titulo = l.getTitulo();
            s.isbn = l.getIsbn();
            s.precio = l.getPrecio();
            s.anioPublicacion = l.getAnioPublicacion();
            s.autores = l.getAutores();
            s.stock = stock;
            if (l instanceof Novela n) { s.type="Novela"; s.genero = n.getGenero().name(); }
            else if (l instanceof Librotexto t) { s.type="Librotexto"; s.nivelEducativo = t.getNivelEducativo().name(); }
            else { s.type="Libro"; }
            return s;
        }

        Libro toLibro() {
            if ("Novela".equals(type))
                return new Novela(titulo, isbn, precio, anioPublicacion, autores, Genero.valueOf(genero));
            if ("Librotexto".equals(type))
                return new Librotexto(titulo, isbn, precio, anioPublicacion, autores, NivelEducativo.valueOf(nivelEducativo));
            return new Novela(titulo, isbn, precio, anioPublicacion, autores, Genero.FICCION);
        }
    }

    static class SCliente {
        String id;
        String nombre;
        List<String> comprasIsbn;
    }
}
