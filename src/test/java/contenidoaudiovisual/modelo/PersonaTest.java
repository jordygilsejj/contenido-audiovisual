package contenidoaudiovisual.modelo;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PersonaTest {

    @Test
    void crearActor_guardaLosDatos() {
        Actor actor = new Actor("Bryan Cranston", "Estadounidense");

        assertEquals("Bryan Cranston", actor.getNombre());
        assertEquals("Estadounidense", actor.getNacionalidad());
        assertEquals("Bryan Cranston (Estadounidense)", actor.toString());
    }

    @Test
    void actorSinNombre_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Actor("", "Ecuatoriana"));
    }

    @Test
    void actorSinNacionalidad_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Actor("Ana", null));
    }

    @Test
    void crearInvestigador_guardaLosDatos() {
        Investigador investigador = new Investigador("David Attenborough", "Zoología");

        assertEquals("David Attenborough", investigador.getNombre());
        assertEquals("Zoología", investigador.getEspecialidad());
        assertEquals("David Attenborough (Zoología)", investigador.toString());
    }

    @Test
    void investigadorSinNombre_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Investigador("  ", "Zoología"));
    }

    @Test
    void investigadorSinEspecialidad_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Investigador("Ana", ""));
    }
}