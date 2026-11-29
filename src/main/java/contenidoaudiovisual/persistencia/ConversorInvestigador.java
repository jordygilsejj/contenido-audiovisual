package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import contenidoaudiovisual.modelo.CatalogoContenido;
import contenidoaudiovisual.modelo.Documental;
import contenidoaudiovisual.modelo.Investigador;

import java.util.List;

/** Línea: INVESTIGADOR,nombre,especialidad,tituloDocumental */
public class ConversorInvestigador extends ConversorBase {

    public ConversorInvestigador() {
        super("INVESTIGADOR", 4);
    }

    @Override
    protected void procesarCampos(String[] campos, CatalogoContenido catalogo) {
        Documental documental = catalogo.buscarPorTitulo(campos[3], Documental.class)
                .orElseThrow(() -> new DatoInvalidoException("No existe el documental '" + campos[3] + "'."));
        documental.agregarInvestigador(new Investigador(campos[1], campos[2]));
    }

    @Override
    public List<String> escribirLineas(CatalogoContenido catalogo) {
        return catalogo.obtenerPorTipo(Documental.class).stream()
                .flatMap(documental -> documental.getInvestigadores().stream()
                        .map(i -> crearLinea(i.getNombre(), i.getEspecialidad(), documental.getTitulo())))
                .toList();
    }
}