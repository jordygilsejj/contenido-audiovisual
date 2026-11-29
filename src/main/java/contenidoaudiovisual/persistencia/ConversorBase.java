package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import contenidoaudiovisual.modelo.CatalogoContenido;

import java.util.Arrays;

/** Parte común de los conversores: valida la cantidad de campos y arma las líneas. */
public abstract class ConversorBase implements ConversorCsv {

    private static final String SEPARADOR = ",";

    private final String etiqueta;
    private final int cantidadCampos;

    protected ConversorBase(String etiqueta, int cantidadCampos) {
        this.etiqueta = etiqueta;
        this.cantidadCampos = cantidadCampos;
    }

    @Override
    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public final void leerLinea(String[] campos, CatalogoContenido catalogo) {
        if (campos.length != cantidadCampos) {
            throw new DatoInvalidoException("Se esperaban " + cantidadCampos + " campos para " + etiqueta
                    + " y se encontraron " + campos.length + ".");
        }
        procesarCampos(campos, catalogo);
    }

    protected abstract void procesarCampos(String[] campos, CatalogoContenido catalogo);

    protected String crearLinea(Object... valores) {
        String datos = String.join(SEPARADOR, Arrays.stream(valores).map(String::valueOf).toList());
        return etiqueta + SEPARADOR + datos;
    }
}