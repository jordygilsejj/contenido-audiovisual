package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.modelo.CatalogoContenido;
import contenidoaudiovisual.modelo.Documental;
import contenidoaudiovisual.util.Validador;

import java.util.List;

/** Línea: DOCUMENTAL,titulo,anio,genero,duracionMinutos,tema */
public class ConversorDocumental extends ConversorBase {

    public ConversorDocumental() {
        super("DOCUMENTAL", 6);
    }

    @Override
    protected void procesarCampos(String[] campos, CatalogoContenido catalogo) {
        int anio = Validador.convertirAEntero(campos[2], "año");
        int duracion = Validador.convertirAEntero(campos[4], "duración");
        catalogo.agregar(new Documental(campos[1], anio, campos[3], duracion, campos[5]));
    }

    @Override
    public List<String> escribirLineas(CatalogoContenido catalogo) {
        return catalogo.obtenerPorTipo(Documental.class).stream()
                .map(d -> crearLinea(d.getTitulo(), d.getAnio(), d.getGenero(), d.getDuracionMinutos(), d.getTema()))
                .toList();
    }
}