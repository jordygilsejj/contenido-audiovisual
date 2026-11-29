package contenidoaudiovisual.modelo;

import contenidoaudiovisual.util.Validador;

public class Temporada {

    private final int numero;
    private final int cantidadEpisodios;
    private final int duracionEpisodioMinutos;

    public Temporada(int numero, int cantidadEpisodios, int duracionEpisodioMinutos) {
        this.numero = Validador.enteroPositivo(numero, "número de temporada");
        this.cantidadEpisodios = Validador.enteroPositivo(cantidadEpisodios, "episodios");
        this.duracionEpisodioMinutos = Validador.enteroPositivo(duracionEpisodioMinutos, "duración del episodio");
    }

    public int getNumero() {
        return numero;
    }

    public int getCantidadEpisodios() {
        return cantidadEpisodios;
    }

    public int getDuracionEpisodioMinutos() {
        return duracionEpisodioMinutos;
    }

    public int getDuracionTotalMinutos() {
        return cantidadEpisodios * duracionEpisodioMinutos;
    }
}