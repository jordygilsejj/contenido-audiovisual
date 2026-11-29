package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.modelo.CatalogoContenido;

import java.io.IOException;

/** Abstracción para quien solo necesita leer el catálogo. */
public interface LectorCatalogo {

    CatalogoContenido cargar() throws IOException;
}