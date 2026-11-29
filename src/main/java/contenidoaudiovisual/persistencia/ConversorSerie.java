package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.modelo.CatalogoContenido;
import contenidoaudiovisual.modelo.SerieTV;
import contenidoaudiovisual.util.Validador;

import java.util.List;

/** Línea: SERIE,titulo,anio,genero */
public class ConversorSerie extends ConversorBase {

    public ConversorSerie() {
        super("SERIE", 4);
    }

    @Override
    protected void procesarCampos(String[] campos, CatalogoContenido catalogo) {
        int anio = Validador.convertirAEntero(campos[2], "año");
        catalogo.agregar(new SerieTV(campos[1], anio, campos[3]));
    }

    @Override
    public List<String> escribirLineas(CatalogoContenido catalogo) {
        return catalogo.obtenerPorTipo(SerieTV.class).stream()
                .map(s -> crearLinea(s.getTitulo(), s.getAnio(), s.getGenero()))
                .toList();
    }
}