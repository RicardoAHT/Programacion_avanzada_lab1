import java.util.List;

public class Librotexto extends Libro {
    private NivelEducativo nivelEducativo;

    public Librotexto(String titulo, String isbn, double precio, int anioPublicacion,
                      List<Autor> autores, NivelEducativo nivelEducativo) {
        super(titulo, isbn, precio, anioPublicacion, autores);
        this.nivelEducativo = nivelEducativo;
    }

    public NivelEducativo getNivelEducativo() { return nivelEducativo; }

    @Override public String toString() { return super.toString() + " — Texto " + nivelEducativo; }
}
