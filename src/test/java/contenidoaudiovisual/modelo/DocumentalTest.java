package contenidoaudiovisual.modelo;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DocumentalTest {

    private Documental documental;

    @BeforeEach
    void preparar() {
        documental = new Documental("Cosmos", 2014, "Ciencia", 570, "Astronomía");
    }

    @Test
    void crearDocumental_guardaLosDatos() {
        assertEquals("Cosmos", documental.getTitulo());
        assertEquals(570, documental.getDuracionMinutos());
        assertEquals("Astronomía", documental.getTema());
        assertEquals("Documental", documental.getTipo());
    }

    @Test
    void temaVacio_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Documental("A", 2014, "Ciencia", 60, " "));
    }

    @Test
    void duracionCero_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> new Documental("A", 2014, "Ciencia", 0, "Tema"));
    }

    @Test
    void agregarInvestigador_aumentaLaLista() {
        documental.agregarInvestigador(new Investigador("Neil deGrasse Tyson", "Astrofísica"));

        assertEquals(1, documental.getInvestigadores().size());
    }

    @Test
    void investigadorRepetido_lanzaExcepcion() {
        documental.agregarInvestigador(new Investigador("Carl Sagan", "Astronomía"));

        assertThrows(DatoInvalidoException.class,
                () -> documental.agregarInvestigador(new Investigador("carl sagan", "Astronomía")));
    }

    @Test
    void investigadorNulo_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> documental.agregarInvestigador(null));
    }

    @Test
    void losInvestigadoresNoSePuedenModificarDesdeAfuera() {
        assertThrows(UnsupportedOperationException.class,
                () -> documental.getInvestigadores().add(new Investigador("Ana", "Biología")));
    }

    @Test
    void descripcion_incluyeTemaEInvestigadores() {
        assertEquals("[Documental] Cosmos (2014) - Ciencia - 570 min | tema: Astronomía, investigadores: 0",
                documental.getDescripcion());
    }
}