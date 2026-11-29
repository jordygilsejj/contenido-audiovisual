package contenidoaudiovisual.controlador;

import contenidoaudiovisual.modelo.CatalogoContenido;
import contenidoaudiovisual.modelo.ContenidoAudiovisual;
import contenidoaudiovisual.modelo.Documental;
import contenidoaudiovisual.modelo.Pelicula;
import contenidoaudiovisual.modelo.SerieTV;
import contenidoaudiovisual.persistencia.EscritorCatalogo;
import contenidoaudiovisual.persistencia.LectorCatalogo;
import contenidoaudiovisual.vista.Vista;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba el controlador con una vista y un repositorio falsos. Como el controlador depende de
 * interfaces (DIP), no hace falta consola ni archivos reales.
 */
class ControladorContenidoTest {

    private FakeVista vista;
    private FakeRepositorio repositorio;
    private ControladorContenido controlador;

    @BeforeEach
    void preparar() {
        vista = new FakeVista();
        repositorio = new FakeRepositorio();
        controlador = new ControladorContenido(repositorio, repositorio, vista);
    }

    private void ejecutarConEntradas(String... entradas) {
        vista.encolar(entradas);
        controlador.iniciar();
    }

    private boolean contiene(List<String> textos, String fragmento) {
        return textos.stream().anyMatch(texto -> texto.contains(fragmento));
    }

    private CatalogoContenido catalogoConInceptionYDark() {
        CatalogoContenido catalogo = new CatalogoContenido();
        catalogo.agregar(new Pelicula("Inception", 2010, "Ciencia ficción", 148, "Christopher Nolan"));
        catalogo.agregar(new SerieTV("Dark", 2017, "Drama"));
        return catalogo;
    }

    // ---------- Menú y carga ----------

    @Test
    void opcionCero_salePidiendoSoloUnaOpcion() {
        ejecutarConEntradas("0");

        assertTrue(contiene(vista.mensajes, "¡Hasta pronto!"));
        assertTrue(vista.errores.isEmpty());
    }

    @Test
    void alIniciar_cargaLosDatosDelRepositorio() {
        repositorio.catalogoInicial = catalogoConInceptionYDark();

        ejecutarConEntradas("0");

        assertEquals(2, controlador.getCatalogo().cantidad());
        assertTrue(contiene(vista.mensajes, "Datos cargados: 2"));
    }

    @Test
    void siFallaLaCarga_avisaYSigueConCatalogoVacio() {
        repositorio.fallarAlCargar = true;

        ejecutarConEntradas("0");

        assertTrue(contiene(vista.errores, "No se pudo cargar"));
        assertTrue(controlador.getCatalogo().estaVacio());
    }

    @Test
    void opcionInvalida_muestraErrorYContinua() {
        ejecutarConEntradas("99", "0");

        assertTrue(contiene(vista.errores, "Opción no válida."));
    }

    @Test
    void siSeAcabaLaEntrada_terminaSinFallar() {
        ejecutarConEntradas();

        assertTrue(contiene(vista.mensajes, "Entrada finalizada."));
    }

    // ---------- Listar y buscar ----------

    @Test
    void listarTodo_muestraTodoElContenido() {
        repositorio.catalogoInicial = catalogoConInceptionYDark();

        ejecutarConEntradas("1", "0");

        assertEquals(2, vista.ultimaLista.size());
    }

    @Test
    void listarPeliculas_muestraSoloPeliculas() {
        repositorio.catalogoInicial = catalogoConInceptionYDark();

        ejecutarConEntradas("2", "0");

        assertEquals(1, vista.ultimaLista.size());
        assertTrue(vista.ultimaLista.get(0) instanceof Pelicula);
    }

    @Test
    void listarSeriesYDocumentales_filtraPorTipo() {
        repositorio.catalogoInicial = catalogoConInceptionYDark();

        ejecutarConEntradas("3", "0");
        assertTrue(vista.ultimaLista.get(0) instanceof SerieTV);

        ejecutarConEntradas("4", "0");
        assertTrue(vista.ultimaLista.isEmpty());
    }

    @Test
    void buscarTituloExistente_loMuestra() {
        repositorio.catalogoInicial = catalogoConInceptionYDark();

        ejecutarConEntradas("5", "inception", "0");

        assertEquals(1, vista.ultimaLista.size());
        assertEquals("Inception", vista.ultimaLista.get(0).getTitulo());
    }

    @Test
    void buscarTituloInexistente_avisaQueNoSeEncontro() {
        ejecutarConEntradas("5", "Nada", "0");

        assertTrue(contiene(vista.mensajes, "No se encontró contenido con el título 'Nada'"));
    }

    // ---------- Agregar ----------

    @Test
    void agregarPelicula_laRegistraEnElCatalogo() {
        ejecutarConEntradas("6", "Matrix", "1999", "Ciencia ficción", "136", "Wachowski", "0");

        Pelicula matrix = controlador.getCatalogo().buscarPorTitulo("Matrix", Pelicula.class).orElseThrow();
        assertEquals(136, matrix.getDuracionMinutos());
        assertTrue(contiene(vista.mensajes, "Se agregó correctamente: Matrix"));
    }

    @Test
    void agregarPeliculaConAnioInvalido_muestraErrorYNoLaGuarda() {
        ejecutarConEntradas("6", "Matrix", "1500", "Ciencia ficción", "136", "Wachowski", "0");

        assertTrue(contiene(vista.errores, "año"));
        assertTrue(controlador.getCatalogo().estaVacio());
    }

    @Test
    void agregarTituloRepetido_muestraError() {
        repositorio.catalogoInicial = catalogoConInceptionYDark();

        ejecutarConEntradas("6", "Inception", "2010", "Drama", "100", "Otro", "0");

        assertTrue(contiene(vista.errores, "Ya existe"));
        assertEquals(2, controlador.getCatalogo().cantidad());
    }

    @Test
    void agregarSerieConTemporadaYActor_calculaLaDuracion() {
        ejecutarConEntradas(
                "7", "Dark", "2017", "Drama",
                "9", "Dark", "1", "10", "55",
                "10", "Dark", "Louis Hofmann", "Alemana",
                "0");

        SerieTV serie = controlador.getCatalogo().buscarPorTitulo("Dark", SerieTV.class).orElseThrow();
        assertEquals(550, serie.getDuracionMinutos());
        assertEquals(1, serie.getReparto().size());
    }

    @Test
    void agregarDocumentalConInvestigador_loRegistra() {
        ejecutarConEntradas(
                "8", "Cosmos", "2014", "Ciencia", "570", "Astronomía",
                "11", "Cosmos", "Carl Sagan", "Astronomía",
                "0");

        Documental documental = controlador.getCatalogo().buscarPorTitulo("Cosmos", Documental.class).orElseThrow();
        assertEquals(1, documental.getInvestigadores().size());
    }

    @Test
    void agregarTemporadaASerieInexistente_muestraError() {
        ejecutarConEntradas("9", "Nada", "0");

        assertTrue(contiene(vista.errores, "No existe una serie"));
    }

    @Test
    void agregarActorAUnDocumental_muestraError() {
        ejecutarConEntradas(
                "8", "Cosmos", "2014", "Ciencia", "570", "Astronomía",
                "10", "Cosmos",
                "0");

        assertTrue(contiene(vista.errores, "No existe una película o serie"));
    }

    @Test
    void agregarActorRepetido_muestraError() {
        repositorio.catalogoInicial = catalogoConInceptionYDark();

        ejecutarConEntradas(
                "10", "Inception", "Leonardo DiCaprio", "Estadounidense",
                "10", "Inception", "leonardo dicaprio", "Estadounidense",
                "0");

        assertTrue(contiene(vista.errores, "ya está en el reparto"));
    }

    @Test
    void agregarInvestigadorAUnaPelicula_muestraError() {
        repositorio.catalogoInicial = catalogoConInceptionYDark();

        ejecutarConEntradas("11", "Inception", "0");

        assertTrue(contiene(vista.errores, "No existe un documental"));
    }

    // ---------- Guardar ----------

    @Test
    void guardar_delegaEnElRepositorio() {
        repositorio.catalogoInicial = catalogoConInceptionYDark();

        ejecutarConEntradas("12", "0");

        assertEquals(1, repositorio.guardados);
        assertEquals(2, repositorio.ultimoGuardado.cantidad());
        assertTrue(contiene(vista.mensajes, "Datos guardados correctamente."));
    }

    @Test
    void siFallaElGuardado_muestraError() {
        repositorio.fallarAlGuardar = true;

        ejecutarConEntradas("12", "0");

        assertTrue(contiene(vista.errores, "No se pudo guardar"));
    }

    // ---------- Dobles de prueba ----------

    private static class FakeVista implements Vista {

        private final Deque<String> entradas = new ArrayDeque<>();
        private final List<String> mensajes = new ArrayList<>();
        private final List<String> errores = new ArrayList<>();
        private List<ContenidoAudiovisual> ultimaLista = List.of();

        void encolar(String... valores) {
            entradas.addAll(Arrays.asList(valores));
        }

        @Override
        public void mostrarMenu(Map<Integer, String> opciones) {
            // El menú no se verifica en estas pruebas.
        }

        @Override
        public String leerTexto(String mensaje) {
            if (entradas.isEmpty()) {
                throw new NoSuchElementException("No hay más entradas");
            }
            return entradas.poll();
        }

        @Override
        public int leerEntero(String mensaje) {
            return Integer.parseInt(leerTexto(mensaje));
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            mensajes.add(mensaje);
        }

        @Override
        public void mostrarError(String mensaje) {
            errores.add(mensaje);
        }

        @Override
        public void mostrarContenidos(List<? extends ContenidoAudiovisual> contenidos) {
            ultimaLista = new ArrayList<>(contenidos);
        }
    }

    private static class FakeRepositorio implements LectorCatalogo, EscritorCatalogo {

        private CatalogoContenido catalogoInicial = new CatalogoContenido();
        private boolean fallarAlCargar;
        private boolean fallarAlGuardar;
        private int guardados;
        private CatalogoContenido ultimoGuardado;

        @Override
        public CatalogoContenido cargar() throws IOException {
            if (fallarAlCargar) {
                throw new IOException("archivo no encontrado");
            }
            return catalogoInicial;
        }

        @Override
        public void guardar(CatalogoContenido catalogo) throws IOException {
            if (fallarAlGuardar) {
                throw new IOException("disco lleno");
            }
            guardados++;
            ultimoGuardado = catalogo;
        }
    }
}