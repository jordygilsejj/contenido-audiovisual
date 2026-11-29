package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import contenidoaudiovisual.modelo.CatalogoContenido;
import contenidoaudiovisual.modelo.SerieTV;
import contenidoaudiovisual.modelo.Temporada;
import contenidoaudiovisual.util.Validador;

import java.util.List;

/** Línea: TEMPORADA,tituloSerie,numero,episodios,duracionEpisodioMinutos */
public class ConversorTemporada extends ConversorBase {

    public ConversorTemporada() {
        super("TEMPORADA", 5);
    }

    @Override
    protected void procesarCampos(String[] campos, CatalogoContenido catalogo) {
        SerieTV serie = catalogo.buscarPorTitulo(campos[1], SerieTV.class)
                .orElseThrow(() -> new DatoInvalidoException("No existe la serie '" + campos[1] + "'."));
        int numero = Validador.convertirAEntero(campos[2], "número de temporada");
        int episodios = Validador.convertirAEntero(campos[3], "episodios");
        int duracion = Validador.convertirAEntero(campos[4], "duración del episodio");
        serie.agregarTemporada(new Temporada(numero, episodios, duracion));
    }

    @Override
    public List<String> escribirLineas(CatalogoContenido catalogo) {
        return catalogo.obtenerPorTipo(SerieTV.class).stream()
                .flatMap(serie -> serie.getTemporadas().stream()
                        .map(t -> crearLinea(serie.getTitulo(), t.getNumero(),
                                t.getCantidadEpisodios(), t.getDuracionEpisodioMinutos())))
                .toList();
    }
}