package contenidoaudiovisual.modelo;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeliculaTest {

    private Pelicula pelicula;

    @BeforeEach
    void preparar() {
        pelicula = new Pelicula("Inception", 2010, "Ciencia ficción", 148, "Christopher Nolan");
    }

    @Test
    void crearPelicula_guardaLosDatos() {
        assertEquals("Inception", pelicula.getTitulo());
        assertEquals(2010, pelicula.getAnio());
        assertEquals("Ciencia ficción", pelicula.getGenero());
        assertEquals(148, pelicula.getDuracionMinutos());
        assertEquals("Christopher Nolan", pelicula.getDirector());
        assertEquals("Película", pelicula.getTipo());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void tituloVacio_lanzaExcepcion(String titulo) {
        assertThrows(DatoInvalidoException.class, () -> new Pelicula(titulo, 2010, "Drama", 100, "Director"));
    }

    @Test
    void tituloNulo_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Pelicula(null, 2010, "Drama", 100, "Director"));
    }

    @Test
    void tituloConComa_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Pelicula("Uno, dos", 2010, "Drama", 100, "Director"));
    }

    @Test
    void anioEnLosLimites_esValido() {
        assertDoesNotThrow(() -> new Pelicula("Antigua", ContenidoAudiovisual.ANIO_MINIMO, "Drama", 10, "Director"));
        assertDoesNotThrow(() -> new Pelicula("Futura", ContenidoAudiovisual.ANIO_MAXIMO, "Drama", 10, "Director"));
    }

    @Test
    void anioFueraDeLosLimites_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Pelicula("A", ContenidoAudiovisual.ANIO_MINIMO - 1, "Drama", 10, "D"));
        assertThrows(DatoInvalidoException.class, () -> new Pelicula("A", ContenidoAudiovisual.ANIO_MAXIMO + 1, "Drama", 10, "D"));
    }

    @Test
    void generoVacio_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Pelicula("A", 2010, " ", 100, "Director"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void duracionNoPositiva_lanzaExcepcion(int duracion) {
        assertThrows(DatoInvalidoException.class, () -> new Pelicula("A", 2010, "Drama", duracion, "Director"));
    }

    @Test
    void directorVacio_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Pelicula("A", 2010, "Drama", 100, ""));
    }

    @Test
    void agregarActor_aumentaElReparto() {
        pelicula.agregarActor(new Actor("Leonardo DiCaprio", "Estadounidense"));

        assertEquals(1, pelicula.getReparto().size());
        assertEquals("Leonardo DiCaprio", pelicula.getReparto().get(0).getNombre());
    }

    @Test
    void agregarActorRepetido_ignoraMayusculas_lanzaExcepcion() {
        pelicula.agregarActor(new Actor("Leonardo DiCaprio", "Estadounidense"));

        assertThrows(DatoInvalidoException.class,
                () -> pelicula.agregarActor(new Actor("LEONARDO DICAPRIO", "Estadounidense")));
    }

    @Test
    void agregarActorNulo_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> pelicula.agregarActor(null));
    }

    @Test
    void elRepartoNoSePuedeModificarDesdeAfuera() {
        assertThrows(UnsupportedOperationException.class,
                () -> pelicula.getReparto().add(new Actor("Ana", "Ecuatoriana")));
    }

    @Test
    void descripcion_incluyeTipoTituloYDetalle() {
        assertEquals("[Película] Inception (2010) - Ciencia ficción - 148 min | "
                + "director: Christopher Nolan, reparto: 0 actor(es)", pelicula.getDescripcion());
    }

    @Test
    void descripcion_reflejaLaCantidadDeActores() {
        pelicula.agregarActor(new Actor("Ana", "Ecuatoriana"));

        assertTrue(pelicula.getDescripcion().contains("reparto: 1 actor(es)"));
    }
}