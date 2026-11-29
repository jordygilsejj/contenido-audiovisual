package contenidoaudiovisual.modelo;

import contenidoaudiovisual.util.Validador;

/** Clase base de todo el contenido del catálogo. Cada tipo define su duración, su nombre y su detalle. */
public abstract class ContenidoAudiovisual {

    public static final int ANIO_MINIMO = 1888;
    public static final int ANIO_MAXIMO = 2100;

    private final String titulo;
    private final int anio;
    private final String genero;

    protected ContenidoAudiovisual(String titulo, int anio, String genero) {
        this.titulo = Validador.textoNoVacio(titulo, "título");
        this.anio = Validador.enteroEnRango(anio, ANIO_MINIMO, ANIO_MAXIMO, "año");
        this.genero = Validador.textoNoVacio(genero, "género");
    }

    public String getTitulo() {
        return titulo;
    }

    public int getAnio() {
        return anio;
    }

    public String getGenero() {
        return genero;
    }

    public abstract int getDuracionMinutos();

    public abstract String getTipo();

    protected abstract String getDetalle();

    public String getDescripcion() {
        return String.format("[%s] %s (%d) - %s - %d min | %s",
                getTipo(), titulo, anio, genero, getDuracionMinutos(), getDetalle());
    }
}