package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import contenidoaudiovisual.modelo.Actor;
import contenidoaudiovisual.modelo.CatalogoContenido;
import contenidoaudiovisual.modelo.ContenidoConReparto;

import java.util.List;

/** Línea: ACTOR,nombre,nacionalidad,tituloPeliculaOSerie */
public class ConversorActor extends ConversorBase {

    public ConversorActor() {
        super("ACTOR", 4);
    }

    @Override
    protected void procesarCampos(String[] campos, CatalogoContenido catalogo) {
        ContenidoConReparto contenido = catalogo.buscarPorTitulo(campos[3], ContenidoConReparto.class)
                .orElseThrow(() -> new DatoInvalidoException(
                        "No existe una película o serie con el título '" + campos[3] + "'."));
        contenido.agregarActor(new Actor(campos[1], campos[2]));
    }

    @Override
    public List<String> escribirLineas(CatalogoContenido catalogo) {
        return catalogo.obtenerPorTipo(ContenidoConReparto.class).stream()
                .flatMap(contenido -> contenido.getReparto().stream()
                        .map(actor -> crearLinea(actor.getNombre(), actor.getNacionalidad(), contenido.getTitulo())))
                .toList();
    }
}