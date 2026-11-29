package contenidoaudiovisual.modelo;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TemporadaTest {

    @Test
    void crearTemporada_guardaLosDatos() {
        Temporada temporada = new Temporada(2, 13, 47);

        assertEquals(2, temporada.getNumero());
        assertEquals(13, temporada.getCantidadEpisodios());
        assertEquals(47, temporada.getDuracionEpisodioMinutos());
    }

    @Test
    void duracionTotal_esEpisodiosPorDuracion() {
        assertEquals(611, new Temporada(1, 13, 47).getDuracionTotalMinutos());
    }

    @Test
    void valorMinimoPermitido_esUno() {
        assertEquals(1, new Temporada(1, 1, 1).getDuracionTotalMinutos());
    }

    @Test
    void numeroInvalido_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Temporada(0, 10, 50));
    }

    @Test
    void episodiosInvalidos_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Temporada(1, 0, 50));
    }

    @Test
    void duracionInvalida_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Temporada(1, 10, -5));
    }
}