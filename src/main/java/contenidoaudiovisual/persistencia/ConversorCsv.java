package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.modelo.CatalogoContenido;

import java.util.List;

/** Sabe leer y escribir un tipo de registro del CSV. Para soportar un tipo nuevo se crea otro conversor. */
public interface ConversorCsv {

    String getEtiqueta();

    void leerLinea(String[] campos, CatalogoContenido catalogo);

    List<String> escribirLineas(CatalogoContenido catalogo);
}