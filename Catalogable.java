import java.util.List;

public interface Catalogable {
    String getTitulo();
    String getIsbn();
    List<Autor> getAutores();
}
