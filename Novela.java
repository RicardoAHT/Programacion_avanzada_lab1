import java.util.List;

public class Novela extends Libro {
    private Genero genero;

    public Novela(String titulo, String isbn, double precio, int anioPublicacion,
                  List<Autor> autores, Genero genero) {
        super(titulo, isbn, precio, anioPublicacion, autores);
        this.genero = genero;
    }

    public Genero getGenero() { return genero; }

    @Override public String toString() { return super.toString() + " — Novela " + genero; }
}
