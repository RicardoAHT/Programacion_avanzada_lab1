import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Libro implements Catalogable {
    private String titulo;
    private String isbn;
    private double precio;
    private int anioPublicacion;
    private List<Autor> autores = new ArrayList<>();

    protected Libro(String titulo, String isbn, double precio, int anioPublicacion, List<Autor> autores) {
        this.titulo = titulo;
        this.isbn = isbn;
        this.precio = precio;
        this.anioPublicacion = anioPublicacion;
        if (autores != null) this.autores.addAll(autores);
    }

    @Override public String getTitulo() { return titulo; }
    @Override public String getIsbn()   { return isbn;   }
    public double getPrecio()           { return precio; }
    public int getAnioPublicacion()     { return anioPublicacion; }
    @Override public List<Autor> getAutores() { return new ArrayList<>(autores); }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Libro)) return false;
        return Objects.equals(isbn, ((Libro) o).isbn);
    }
    @Override public int hashCode() { return Objects.hash(isbn); }

    @Override public String toString() {
        return getTitulo() + " — ISBN " + getIsbn() + " (" + getAnioPublicacion() + ")";
    }
}
