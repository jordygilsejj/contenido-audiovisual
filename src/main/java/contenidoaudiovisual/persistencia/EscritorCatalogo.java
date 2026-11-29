package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.modelo.CatalogoContenido;

import java.io.IOException;

/** Abstracción para quien solo necesita guardar el catálogo. */
public interface EscritorCatalogo {

    void guardar(CatalogoContenido catalogo) throws IOException;
}