package contenidoaudiovisual.modelo;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogoContenidoTest {

    private CatalogoContenido catalogo;

    @BeforeEach
    void preparar() {
        catalogo = new CatalogoContenido();
    }

    private Pelicula pelicula(String titulo) {
        return new Pelicula(titulo, 2010, "Drama", 120, "Director");
    }

    @Test
    void catalogoNuevo_estaVacio() {
        assertTrue(catalogo.estaVacio());
        assertEquals(0, catalogo.cantidad());
    }

    @Test
    void agregarContenido_incrementaLaCantidad() {
        catalogo.agregar(pelicula("Inception"));

        assertFalse(catalogo.estaVacio());
        assertEquals(1, catalogo.cantidad());
    }

    @Test
    void agregarContenidoNulo_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> catalogo.agregar(null));
    }

    @Test
    void agregarTituloRepetido_ignoraMayusculas_lanzaExcepcion() {
        catalogo.agregar(pelicula("Inception"));

        assertThrows(DatoInvalidoException.class, () -> catalogo.agregar(pelicula("INCEPTION")));
        assertEquals(1, catalogo.cantidad());
    }

    @Test
    void mismoTituloEnOtroTipo_tambienSeRechaza() {
        catalogo.agregar(pelicula("Dark"));

        assertThrows(DatoInvalidoException.class, () -> catalogo.agregar(new SerieTV("Dark", 2017, "Drama")));
    }

    @Test
    void buscarPorTitulo_ignoraMayusculasYEspacios() {
        Pelicula inception = pelicula("Inception");
        catalogo.agregar(inception);

        assertSame(inception, catalogo.buscarPorTitulo("  inception ").orElseThrow());
    }

    @Test
    void buscarPorTitulo_inexistente_devuelveVacio() {
        assertTrue(catalogo.buscarPorTitulo("Nada").isEmpty());
    }

    @Test
    void buscarPorTitulo_nulo_devuelveVacio() {
        assertTrue(catalogo.buscarPorTitulo(null).isEmpty());
    }

    @Test
    void buscarPorTituloYTipo_conTipoIncorrecto_devuelveVacio() {
        catalogo.agregar(pelicula("Inception"));

        assertTrue(catalogo.buscarPorTitulo("Inception", SerieTV.class).isEmpty());
        assertTrue(catalogo.buscarPorTitulo("Inception", Pelicula.class).isPresent());
    }

    @Test
    void obtenerPorTipo_devuelveSoloElTipoPedido() {
        catalogo.agregar(pelicula("Inception"));
        catalogo.agregar(pelicula("Parasite"));
        catalogo.agregar(new SerieTV("Dark", 2017, "Drama"));
        catalogo.agregar(new Documental("Cosmos", 2014, "Ciencia", 570, "Astronomía"));

        assertEquals(2, catalogo.obtenerPorTipo(Pelicula.class).size());
        assertEquals(1, catalogo.obtenerPorTipo(SerieTV.class).size());
        assertEquals(1, catalogo.obtenerPorTipo(Documental.class).size());
        assertEquals(3, catalogo.obtenerPorTipo(ContenidoConReparto.class).size());
        assertEquals(4, catalogo.obtenerPorTipo(ContenidoAudiovisual.class).size());
    }

    @Test
    void getContenidos_noSePuedeModificarDesdeAfuera() {
        assertThrows(UnsupportedOperationException.class, () -> catalogo.getContenidos().add(pelicula("X")));
    }
}