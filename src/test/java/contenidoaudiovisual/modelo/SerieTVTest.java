package contenidoaudiovisual.modelo;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SerieTVTest {

    private SerieTV serie;

    @BeforeEach
    void preparar() {
        serie = new SerieTV("Breaking Bad", 2008, "Drama");
    }

    @Test
    void serieSinTemporadas_duraCero() {
        assertEquals(0, serie.getDuracionMinutos());
        assertTrue(serie.getTemporadas().isEmpty());
        assertEquals("Serie", serie.getTipo());
    }

    @Test
    void laDuracionEsLaSumaDeLasTemporadas() {
        serie.agregarTemporada(new Temporada(1, 10, 50));
        serie.agregarTemporada(new Temporada(2, 8, 45));

        assertEquals(500 + 360, serie.getDuracionMinutos());
        assertEquals(2, serie.getTemporadas().size());
    }

    @Test
    void temporadaRepetida_lanzaExcepcion() {
        serie.agregarTemporada(new Temporada(1, 10, 50));

        assertThrows(DatoInvalidoException.class, () -> serie.agregarTemporada(new Temporada(1, 5, 40)));
    }

    @Test
    void temporadaNula_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> serie.agregarTemporada(null));
    }

    @Test
    void lasTemporadasNoSePuedenModificarDesdeAfuera() {
        assertThrows(UnsupportedOperationException.class,
                () -> serie.getTemporadas().add(new Temporada(1, 1, 1)));
    }

    @Test
    void laSerieTambienTieneReparto() {
        serie.agregarActor(new Actor("Bryan Cranston", "Estadounidense"));

        assertEquals(1, serie.getReparto().size());
    }

    @Test
    void descripcion_incluyeTemporadasYReparto() {
        serie.agregarTemporada(new Temporada(1, 7, 47));

        assertEquals("[Serie] Breaking Bad (2008) - Drama - 329 min | temporadas: 1, reparto: 0 actor(es)",
                serie.getDescripcion());
    }

    @Test
    void serieConDatosInvalidos_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new SerieTV("", 2008, "Drama"));
        assertThrows(DatoInvalidoException.class, () -> new SerieTV("Serie", 1500, "Drama"));
    }
}