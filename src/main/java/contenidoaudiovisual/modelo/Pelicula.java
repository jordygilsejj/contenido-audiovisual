package contenidoaudiovisual.modelo;

import contenidoaudiovisual.util.Validador;

public class Pelicula extends ContenidoConReparto {

    private final int duracionMinutos;
    private final String director;

    public Pelicula(String titulo, int anio, String genero, int duracionMinutos, String director) {
        super(titulo, anio, genero);
        this.duracionMinutos = Validador.enteroPositivo(duracionMinutos, "duración");
        this.director = Validador.textoNoVacio(director, "director");
    }

    public String getDirector() {
        return director;
    }

    @Override
    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    @Override
    public String getTipo() {
        return "Película";
    }

    @Override
    protected String getDetalle() {
        return "director: " + director + ", " + describirReparto();
    }
}