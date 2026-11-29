package contenidoaudiovisual.vista;

import contenidoaudiovisual.modelo.ContenidoAudiovisual;
import contenidoaudiovisual.modelo.Pelicula;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VistaConsolaTest {

    private ByteArrayOutputStream buffer;

    private VistaConsola crearVista(String entrada) {
        buffer = new ByteArrayOutputStream();
        return new VistaConsola(new Scanner(entrada), new PrintStream(buffer, true, StandardCharsets.UTF_8));
    }

    private String salida() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void leerTexto_muestraElMensajeYDevuelveElTextoSinEspacios() {
        VistaConsola vista = crearVista("  Inception  \n");

        assertEquals("Inception", vista.leerTexto("Título: "));
        assertTrue(salida().contains("Título: "));
    }

    @Test
    void leerEntero_devuelveElNumeroIngresado() {
        assertEquals(42, crearVista("42\n").leerEntero("Número: "));
    }

    @Test
    void leerEntero_repiteLaPreguntaSiElValorNoEsNumerico() {
        VistaConsola vista = crearVista("abc\n\n7\n");

        assertEquals(7, vista.leerEntero("Número: "));
        assertTrue(salida().contains("Ingrese un número entero válido."));
    }

    @Test
    void leerEntero_sinMasEntrada_lanzaExcepcion() {
        VistaConsola vista = crearVista("");

        assertThrows(NoSuchElementException.class, () -> vista.leerEntero("Número: "));
    }

    @Test
    void mostrarMenu_muestraTodasLasOpciones() {
        VistaConsola vista = crearVista("");
        Map<Integer, String> opciones = new LinkedHashMap<>();
        opciones.put(1, "Listar todo");
        opciones.put(0, "Salir");

        vista.mostrarMenu(opciones);

        assertTrue(salida().contains("1. Listar todo"));
        assertTrue(salida().contains("0. Salir"));
    }

    @Test
    void mostrarContenidos_conListaVacia_avisaQueNoHayResultados() {
        VistaConsola vista = crearVista("");

        vista.mostrarContenidos(List.<ContenidoAudiovisual>of());

        assertTrue(salida().contains("Sin resultados."));
    }

    @Test
    void mostrarContenidos_muestraLaDescripcionDeCadaElemento() {
        VistaConsola vista = crearVista("");
        List<Pelicula> peliculas = List.of(
                new Pelicula("Inception", 2010, "Ciencia ficción", 148, "Christopher Nolan"),
                new Pelicula("Parasite", 2019, "Drama", 132, "Bong Joon-ho"));

        vista.mostrarContenidos(peliculas);

        assertTrue(salida().contains("Inception"));
        assertTrue(salida().contains("Parasite"));
    }

    @Test
    void mostrarMensajeYError_imprimenElTexto() {
        VistaConsola vista = crearVista("");

        vista.mostrarMensaje("Hola");
        vista.mostrarError("Algo falló");

        assertTrue(salida().contains("Hola"));
        assertTrue(salida().contains("Error: Algo falló"));
    }
}