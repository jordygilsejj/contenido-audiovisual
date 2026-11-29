package contenidoaudiovisual.util;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidadorTest {

    @Test
    void textoNoVacio_devuelveElTextoSinEspaciosExtremos() {
        assertEquals("Hola", Validador.textoNoVacio("  Hola ", "campo"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void textoNoVacio_rechazaTextoVacioOSoloEspacios(String valor) {
        assertThrows(DatoInvalidoException.class, () -> Validador.textoNoVacio(valor, "campo"));
    }

    @Test
    void textoNoVacio_rechazaNulo() {
        assertThrows(DatoInvalidoException.class, () -> Validador.textoNoVacio(null, "campo"));
    }

    @Test
    void textoNoVacio_rechazaComas() {
        assertThrows(DatoInvalidoException.class, () -> Validador.textoNoVacio("a,b", "campo"));
    }

    @Test
    void textoNoVacio_rechazaSaltosDeLinea() {
        assertThrows(DatoInvalidoException.class, () -> Validador.textoNoVacio("a\nb", "campo"));
    }

    @Test
    void textoNoVacio_elMensajeIndicaElCampo() {
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class,
                () -> Validador.textoNoVacio("", "director"));
        assertTrue(error.getMessage().contains("director"));
    }

    @Test
    void enteroPositivo_aceptaUnoYRechazaCeroYNegativos() {
        assertEquals(1, Validador.enteroPositivo(1, "campo"));
        assertThrows(DatoInvalidoException.class, () -> Validador.enteroPositivo(0, "campo"));
        assertThrows(DatoInvalidoException.class, () -> Validador.enteroPositivo(-5, "campo"));
    }

    @Test
    void enteroEnRango_aceptaLosLimites() {
        assertDoesNotThrow(() -> Validador.enteroEnRango(10, 10, 20, "campo"));
        assertDoesNotThrow(() -> Validador.enteroEnRango(20, 10, 20, "campo"));
    }

    @Test
    void enteroEnRango_rechazaValoresFueraDelRango() {
        assertThrows(DatoInvalidoException.class, () -> Validador.enteroEnRango(9, 10, 20, "campo"));
        assertThrows(DatoInvalidoException.class, () -> Validador.enteroEnRango(21, 10, 20, "campo"));
    }

    @Test
    void convertirAEntero_aceptaNumerosConEspacios() {
        assertEquals(42, Validador.convertirAEntero(" 42 ", "campo"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "", "12.5"})
    void convertirAEntero_rechazaTextoQueNoEsEntero(String texto) {
        assertThrows(DatoInvalidoException.class, () -> Validador.convertirAEntero(texto, "campo"));
    }

    @Test
    void convertirAEntero_rechazaNulo() {
        assertThrows(DatoInvalidoException.class, () -> Validador.convertirAEntero(null, "campo"));
    }
}