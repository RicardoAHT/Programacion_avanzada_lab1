import java.util.*;
import java.nio.file.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final String ARCH_CATALOGO = "catalogo.json";
    private static final String ARCH_CLIENTES  = "clientes.json";

    public static void main(String[] args) {
        Libreria libreria = new Libreria();
        RepositorioClientes repo = new RepositorioClientes();

        // Cargar si existen
        Persistencia.cargarCatalogo(libreria, ARCH_CATALOGO);
        Persistencia.cargarClientes(repo, ARCH_CLIENTES, libreria);

        // Si no hay nada, sembrar 20+ libros
        if (libreria.getCatalogo().isEmpty()) {
            sembrarDatos(libreria);
            Persistencia.guardarCatalogo(libreria, ARCH_CATALOGO);
        }

        System.out.println("===== Librería (consola) =====");
        int op;
        do {
            menu();
            op = leerEntero("Opción: ");
            switch (op) {
                case 1 -> listarCatalogo(libreria);
                case 2 -> buscarPorAutor(libreria);
                case 3 -> buscarPorTitulo(libreria);
                case 4 -> vender(libreria, repo);
                case 5 -> consultarStock(libreria);
                case 6 -> agregarLibroInteractivo(libreria);
                case 7 -> eliminarLibro(libreria);
                case 8 -> listarClientes(repo);
                case 0 -> System.out.println("Saliendo...");
                default -> System.out.println("Opción no válida.");
            }
        } while (op != 0);

        // Guardar al salir
        Persistencia.guardarCatalogo(libreria, ARCH_CATALOGO);
        Persistencia.guardarClientes(repo, ARCH_CLIENTES);
    }

    private static void menu() {
        System.out.println("""
            \n1) Listar catálogo
            2) Buscar por autor
            3) Buscar por título (contiene)
            4) Vender por ISBN (guarda cliente/historial)
            5) Consultar disponibilidad
            6) Agregar libro
            7) Eliminar libro por ISBN
            8) Listar clientes e historial
            0) Salir
            """);
    }

    private static int leerEntero(String msg) {
        System.out.print(msg);
        while (!sc.hasNextInt()) { System.out.print("Número: "); sc.next(); }
        int v = sc.nextInt(); sc.nextLine(); return v;
    }

    private static String leerLinea(String msg) { System.out.print(msg); return sc.nextLine(); }

    /* --------- Acciones --------- */
    private static void listarCatalogo(Libreria libreria) {
        System.out.println("\n--- Catálogo ---");
        libreria.getCatalogo().forEach((libro, stock) ->
                System.out.println(stock + " uds — " + libro));
    }

    private static void buscarPorAutor(Libreria libreria) {
        String autor = leerLinea("Autor: ");
        List<Libro> res = libreria.buscarPorAutor(autor);
        if (res.isEmpty()) System.out.println("Sin resultados.");
        else res.forEach(System.out::println);
    }

    private static void buscarPorTitulo(Libreria libreria) {
        String q = leerLinea("Texto a buscar en el título: ");
        List<Libro> res = libreria.buscarPorTituloContiene(q);
        if (res.isEmpty()) System.out.println("Sin resultados.");
        else res.forEach(System.out::println);
    }

    private static void vender(Libreria libreria, RepositorioClientes repo) {
        String isbn = leerLinea("ISBN a vender: ");
        String id   = leerLinea("ID (Cédula): ");
        String nom  = leerLinea("Nombre completo: ");

        // Buscar cliente existente o crear
        Cliente c = repo.obtenerOCrear(id, nom);

        boolean ok = libreria.venderLibro(isbn, c);
        if (ok) {
            System.out.println("Venta realizada a " + c.getNombre());
            System.out.println("Compras acumuladas: " + c.getLibrosComprados());
            // Persistir cambios
            Persistencia.guardarCatalogo(libreria, ARCH_CATALOGO);
            Persistencia.guardarClientes(repo, ARCH_CLIENTES);
        } else {
            System.out.println("No hay stock o ISBN inválido.");
        }
    }

    private static void consultarStock(Libreria libreria) {
        String isbn = leerLinea("ISBN: ");
        System.out.println("Stock: " + libreria.disponibilidad(isbn));
    }

    private static void agregarLibroInteractivo(Libreria libreria) {
        System.out.println("Tipo: 1) Novela  2) Libro de Texto");
        int tipo = leerEntero("> ");
        String titulo = leerLinea("Título: ");
        String isbn   = leerLinea("ISBN: ");
        double precio = Double.parseDouble(leerLinea("Precio: "));
        int anio      = Integer.parseInt(leerLinea("Año publicación: "));
        int stock     = Integer.parseInt(leerLinea("Stock inicial: "));

        // Autores: "Nombre1|Pais1, Nombre2|Pais2"
        String rawAutores = leerLinea("Autores (Nombre|Pais, ...): ");
        List<Autor> autores = new ArrayList<>();
        if (!rawAutores.isBlank()) {
            for (String token : rawAutores.split(",")) {
                String[] parts = token.trim().split("\\|");
                String nom = parts[0].trim();
                String nac = (parts.length > 1) ? parts[1].trim() : "";
                autores.add(new Autor(nom, nac));
            }
        }

        Libro nuevo;
        if (tipo == 1) {
            System.out.println("Género: " + Arrays.toString(Genero.values()));
            Genero g = Genero.valueOf(leerLinea("> ").toUpperCase());
            nuevo = new Novela(titulo, isbn, precio, anio, autores, g);
        } else {
            System.out.println("NivelEducativo: " + Arrays.toString(NivelEducativo.values()));
            NivelEducativo n = NivelEducativo.valueOf(leerLinea("> ").toUpperCase());
            nuevo = new Librotexto(titulo, isbn, precio, anio, autores, n);
        }

        libreria.agregarLibro(nuevo, stock);
        Persistencia.guardarCatalogo(libreria, ARCH_CATALOGO);
        System.out.println("Libro agregado y guardado en JSON.");
    }

    private static void eliminarLibro(Libreria libreria) {
        String isbn = leerLinea("ISBN a eliminar completamente: ");
        boolean ok = libreria.eliminarLibroPorIsbn(isbn);
        if (ok) {
            Persistencia.guardarCatalogo(libreria, ARCH_CATALOGO);
            System.out.println("Eliminado del catálogo y JSON.");
        } else {
            System.out.println("ISBN no encontrado.");
        }
    }

    private static void listarClientes(RepositorioClientes repo) {
        System.out.println("\n--- Clientes e historial ---");
        for (Cliente c : repo.listar()) {
            System.out.println(c);
            for (Libro l : c.getLibrosComprados()) {
                System.out.println("   • " + l);
            }
        }
    }

    /* --------- Semilla 20+ libros --------- */
    private static void sembrarDatos(Libreria lib) {
        Autor asimov = new Autor("Isaac Asimov", "EE.UU.");
        Autor herbert = new Autor("Frank Herbert", "EE.UU.");
        Autor orwell = new Autor("George Orwell", "Reino Unido");
        Autor tolkien = new Autor("J. R. R. Tolkien", "Reino Unido");
        Autor marquez = new Autor("Gabriel García Márquez", "Colombia");
        Autor saintEx = new Autor("Antoine de Saint-Exupéry", "Francia");
        Autor austen = new Autor("Jane Austen", "Reino Unido");
        Autor cervantes = new Autor("Miguel de Cervantes", "España");
        Autor lee = new Autor("Harper Lee", "EE.UU.");
        Autor bradbury = new Autor("Ray Bradbury", "EE.UU.");
        Autor eco = new Autor("Umberto Eco", "Italia");
        Autor zafon = new Autor("Carlos Ruiz Zafón", "España");
        Autor king = new Autor("Stephen King", "EE.UU.");
        Autor brown = new Autor("Dan Brown", "EE.UU.");
        Autor strang = new Autor("Gilbert Strang", "EE.UU.");
        Autor young = new Autor("Hugh D. Young", "EE.UU.");
        Autor freedman = new Autor("Roger A. Freedman", "EE.UU.");
        Autor campbell = new Autor("Neil A. Campbell", "EE.UU.");
        Autor chang = new Autor("Raymond Chang", "EE.UU.");
        Autor gray = new Autor("Henry Gray", "Reino Unido");

        lib.agregarLibro(new Novela("Fundación", "978-84-450-7563-9", 59900, 1951, List.of(asimov), Genero.CIENCIA_FICCION), 3);
        lib.agregarLibro(new Novela("Dune", "978-0-441-17271-9", 65000, 1965, List.of(herbert), Genero.CIENCIA_FICCION), 4);
        lib.agregarLibro(new Novela("1984", "978-0-452-28423-4", 42000, 1949, List.of(orwell), Genero.DRAMA), 5);
        lib.agregarLibro(new Novela("El Señor de los Anillos", "978-0-261-10238-3", 120000, 1954, List.of(tolkien), Genero.FICCION), 3);
        lib.agregarLibro(new Novela("Cien años de soledad", "978-0-06-088328-7", 58000, 1967, List.of(marquez), Genero.DRAMA), 6);
        lib.agregarLibro(new Novela("Crónica de una muerte anunciada", "978-0-307-38985-2", 36000, 1981, List.of(marquez), Genero.DRAMA), 5);
        lib.agregarLibro(new Novela("El Principito", "978-0-15-601219-5", 30000, 1943, List.of(saintEx), Genero.FICCION), 8);
        lib.agregarLibro(new Novela("Orgullo y prejuicio", "978-0-19-953556-9", 35000, 1813, List.of(austen), Genero.ROMANCE), 5);
        lib.agregarLibro(new Novela("Don Quijote de la Mancha", "978-84-376-0494-7", 70000, 1605, List.of(cervantes), Genero.FICCION), 3);
        lib.agregarLibro(new Novela("Matar a un ruiseñor", "978-0-06-112008-4", 40000, 1960, List.of(lee), Genero.DRAMA), 4);
        lib.agregarLibro(new Novela("Fahrenheit 451", "978-1-4516-7331-9", 38000, 1953, List.of(bradbury), Genero.CIENCIA_FICCION), 5);
        lib.agregarLibro(new Novela("El nombre de la rosa", "978-84-663-0623-9", 52000, 1980, List.of(eco), Genero.MISTERIO), 4);
        lib.agregarLibro(new Novela("La sombra del viento", "978-84-08-05190-1", 48000, 2001, List.of(zafon), Genero.MISTERIO), 6);
        lib.agregarLibro(new Novela("It", "978-1-5011-7681-9", 58000, 1986, List.of(king), Genero.DRAMA), 4);
        lib.agregarLibro(new Novela("El Código Da Vinci", "978-0-385-50420-8", 45000, 2003, List.of(brown), Genero.MISTERIO), 5);

        lib.agregarLibro(new Librotexto("Álgebra Lineal", "978-84-9988-000-1", 89900, 2020, List.of(strang), NivelEducativo.UNIVERSIDAD), 3);
        lib.agregarLibro(new Librotexto("Física Universitaria", "978-32-423-8000-0", 110000, 2019, List.of(young, freedman), NivelEducativo.UNIVERSIDAD), 2);
        lib.agregarLibro(new Librotexto("Biología", "978-32-423-7000-0", 105000, 2018, List.of(campbell), NivelEducativo.UNIVERSIDAD), 2);
        lib.agregarLibro(new Librotexto("Química", "978-32-423-6000-0", 99000, 2016, List.of(chang), NivelEducativo.UNIVERSIDAD), 2);
        lib.agregarLibro(new Librotexto("Anatomía de Gray", "978-32-423-5000-0", 135000, 2015, List.of(gray), NivelEducativo.UNIVERSIDAD), 1);
    }
}
