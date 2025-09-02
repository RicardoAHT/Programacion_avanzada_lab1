import java.util.Objects;

public class Autor {
    private String nombre;
    private String nacionalidad;

    public Autor(String nombre, String nacionalidad) {
        this.nombre = nombre;
        this.nacionalidad = nacionalidad;
    }

    public String getNombre() { return nombre; }
    public String getNacionalidad() { return nacionalidad; }

    @Override public String toString() { return nombre + " (" + nacionalidad + ")"; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Autor)) return false;
        Autor a = (Autor) o;
        return Objects.equals(nombre, a.nombre) && Objects.equals(nacionalidad, a.nacionalidad);
    }

    @Override public int hashCode() { return Objects.hash(nombre, nacionalidad); }
}
