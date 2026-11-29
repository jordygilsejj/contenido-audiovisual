package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.modelo.CatalogoContenido;
import contenidoaudiovisual.modelo.Pelicula;
import contenidoaudiovisual.util.Validador;

import java.util.List;

/** Línea: PELICULA,titulo,anio,genero,duracionMinutos,director */
public class ConversorPelicula extends ConversorBase {

    public ConversorPelicula() {
        super("PELICULA", 6);
    }

    @Override
    protected void procesarCampos(String[] campos, CatalogoContenido catalogo) {
        int anio = Validador.convertirAEntero(campos[2], "año");
        int duracion = Validador.convertirAEntero(campos[4], "duración");
        catalogo.agregar(new Pelicula(campos[1], anio, campos[3], duracion, campos[5]));
    }

    @Override
    public List<String> escribirLineas(CatalogoContenido catalogo) {
        return catalogo.obtenerPorTipo(Pelicula.class).stream()
                .map(p -> crearLinea(p.getTitulo(), p.getAnio(), p.getGenero(), p.getDuracionMinutos(), p.getDirector()))
                .toList();
    }
}