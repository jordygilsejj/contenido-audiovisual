package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import contenidoaudiovisual.modelo.Actor;
import contenidoaudiovisual.modelo.CatalogoContenido;
import contenidoaudiovisual.modelo.Documental;
import contenidoaudiovisual.modelo.Investigador;
import contenidoaudiovisual.modelo.Pelicula;
import contenidoaudiovisual.modelo.SerieTV;
import contenidoaudiovisual.modelo.Temporada;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositorioCsvTest {

    @TempDir
    Path carpeta;

    private RepositorioCsv repositorioConContenido(String contenido) throws IOException {
        Path archivo = carpeta.resolve("contenido.csv");
        Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
        return RepositorioCsv.conConversoresPorDefecto(archivo);
    }

    private CatalogoContenido cargar(String contenido) throws IOException {
        return repositorioConContenido(contenido).cargar();
    }

    private String mensajeDeErrorAlCargar(String contenido) {
        DatoInvalidoException error = assertThrows(DatoInvalidoException.class, () -> cargar(contenido));
        return error.getMessage();
    }

    // ---------- Lectura: casos normales ----------

    @Test
    void cargarArchivoValido_creaTodosLosObjetos() throws IOException {
        CatalogoContenido catalogo = cargar("""
                PELICULA,Inception,2010,Ciencia ficción,148,Christopher Nolan
                SERIE,Dark,2017,Drama
                DOCUMENTAL,Cosmos,2014,Ciencia,570,Astronomía
                TEMPORADA,Dark,1,10,55
                ACTOR,Leonardo DiCaprio,Estadounidense,Inception
                ACTOR,Louis Hofmann,Alemana,Dark
                INVESTIGADOR,Neil deGrasse Tyson,Astrofísica,Cosmos
                """);

        assertEquals(3, catalogo.cantidad());

        Pelicula pelicula = catalogo.buscarPorTitulo("Inception", Pelicula.class).orElseThrow();
        assertEquals("Christopher Nolan", pelicula.getDirector());
        assertEquals(1, pelicula.getReparto().size());

        SerieTV serie = catalogo.buscarPorTitulo("Dark", SerieTV.class).orElseThrow();
        assertEquals(550, serie.getDuracionMinutos());
        assertEquals(1, serie.getReparto().size());

        Documental documental = catalogo.buscarPorTitulo("Cosmos", Documental.class).orElseThrow();
        assertEquals(1, documental.getInvestigadores().size());
    }

    @Test
    void elOrdenDeLasLineasNoImporta() throws IOException {
        CatalogoContenido catalogo = cargar("""
                ACTOR,Leonardo DiCaprio,Estadounidense,Inception
                TEMPORADA,Dark,1,10,55
                PELICULA,Inception,2010,Ciencia ficción,148,Christopher Nolan
                SERIE,Dark,2017,Drama
                """);

        assertEquals(1, catalogo.buscarPorTitulo("Inception", Pelicula.class).orElseThrow().getReparto().size());
        assertEquals(1, catalogo.buscarPorTitulo("Dark", SerieTV.class).orElseThrow().getTemporadas().size());
    }

    @Test
    void ignoraComentariosYLineasEnBlanco() throws IOException {
        CatalogoContenido catalogo = cargar("""
                # Esto es un comentario

                PELICULA,Inception,2010,Ciencia ficción,148,Christopher Nolan

                # otro comentario
                """);

        assertEquals(1, catalogo.cantidad());
    }

    @Test
    void ignoraLaMarcaBomAlInicioDelArchivo() throws IOException {
        CatalogoContenido catalogo = cargar("﻿PELICULA,Inception,2010,Ciencia ficción,148,Christopher Nolan\n");

        assertEquals(1, catalogo.cantidad());
    }

    @Test
    void ignoraMayusculasEnLaEtiquetaYEspaciosEnLosCampos() throws IOException {
        CatalogoContenido catalogo = cargar("pelicula , Inception , 2010 , Drama , 148 , Nolan\n");

        assertEquals("Inception", catalogo.buscarPorTitulo("Inception").orElseThrow().getTitulo());
    }

    @Test
    void archivoVacio_devuelveCatalogoVacio() throws IOException {
        assertTrue(cargar("").estaVacio());
    }

    @Test
    void cargarArchivoDeEjemploDelProyecto() throws IOException {
        CatalogoContenido catalogo = RepositorioCsv
                .conConversoresPorDefecto(Path.of("datos", "contenido.csv")).cargar();

        assertEquals(6, catalogo.cantidad());
        assertEquals(2, catalogo.obtenerPorTipo(Pelicula.class).size());
        assertEquals(2, catalogo.obtenerPorTipo(SerieTV.class).size());
        assertEquals(2, catalogo.obtenerPorTipo(Documental.class).size());
    }

    // ---------- Lectura: casos excepcionales ----------

    @Test
    void archivoInexistente_lanzaIOException() {
        RepositorioCsv repositorio = RepositorioCsv.conConversoresPorDefecto(carpeta.resolve("no-existe.csv"));

        assertThrows(IOException.class, repositorio::cargar);
    }

    @Test
    void etiquetaDesconocida_indicaLineaYEtiqueta() {
        String mensaje = mensajeDeErrorAlCargar("LIBRO,Don Quijote,1605\n");

        assertTrue(mensaje.contains("Línea 1"));
        assertTrue(mensaje.contains("LIBRO"));
    }

    @Test
    void cantidadDeCamposIncorrecta_lanzaExcepcion() {
        String mensaje = mensajeDeErrorAlCargar("PELICULA,Inception,2010\n");

        assertTrue(mensaje.contains("6 campos"));
    }

    @Test
    void numeroInvalido_indicaElCampo() {
        String mensaje = mensajeDeErrorAlCargar("PELICULA,Inception,abc,Drama,148,Nolan\n");

        assertTrue(mensaje.contains("año"));
    }

    @Test
    void errorEnUnaLineaPosterior_indicaElNumeroDeLinea() {
        String mensaje = mensajeDeErrorAlCargar("# comentario\nPELICULA,Inception,2010,Drama,0,Nolan\n");

        assertTrue(mensaje.contains("Línea 2"));
    }

    @Test
    void actorDeContenidoInexistente_lanzaExcepcion() {
        String mensaje = mensajeDeErrorAlCargar("ACTOR,Ana,Ecuatoriana,Nada\n");

        assertTrue(mensaje.contains("Nada"));
    }

    @Test
    void temporadaDeSerieInexistente_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> cargar("TEMPORADA,Nada,1,10,50\n"));
    }

    @Test
    void investigadorDeDocumentalInexistente_lanzaExcepcion() {
        assertThrows(DatoInvalidoException.class, () -> cargar("INVESTIGADOR,Ana,Biología,Nada\n"));
    }

    @Test
    void tituloRepetidoEnElArchivo_lanzaExcepcion() {
        String mensaje = mensajeDeErrorAlCargar("""
                PELICULA,Inception,2010,Drama,148,Nolan
                PELICULA,Inception,2011,Drama,100,Otro
                """);

        assertTrue(mensaje.contains("Ya existe"));
    }

    // ---------- Escritura ----------

    private CatalogoContenido crearCatalogoDeEjemplo() {
        CatalogoContenido catalogo = new CatalogoContenido();

        Pelicula pelicula = new Pelicula("Inception", 2010, "Ciencia ficción", 148, "Christopher Nolan");
        pelicula.agregarActor(new Actor("Leonardo DiCaprio", "Estadounidense"));

        SerieTV serie = new SerieTV("Dark", 2017, "Drama");
        serie.agregarTemporada(new Temporada(1, 10, 55));
        serie.agregarTemporada(new Temporada(2, 8, 50));
        serie.agregarActor(new Actor("Louis Hofmann", "Alemana"));

        Documental documental = new Documental("Cosmos", 2014, "Ciencia", 570, "Astronomía");
        documental.agregarInvestigador(new Investigador("Neil deGrasse Tyson", "Astrofísica"));

        catalogo.agregar(pelicula);
        catalogo.agregar(serie);
        catalogo.agregar(documental);
        return catalogo;
    }

    @Test
    void guardarYCargar_conservaTodosLosDatos() throws IOException {
        RepositorioCsv repositorio = RepositorioCsv.conConversoresPorDefecto(carpeta.resolve("salida.csv"));
        CatalogoContenido original = crearCatalogoDeEjemplo();

        repositorio.guardar(original);
        CatalogoContenido recargado = repositorio.cargar();

        assertEquals(original.cantidad(), recargado.cantidad());
        for (int i = 0; i < original.cantidad(); i++) {
            assertEquals(original.getContenidos().get(i).getDescripcion(),
                    recargado.getContenidos().get(i).getDescripcion());
        }
        assertEquals(2, recargado.buscarPorTitulo("Dark", SerieTV.class).orElseThrow().getTemporadas().size());
    }

    @Test
    void guardar_escribeUnaLineaPorRegistro() throws IOException {
        Path archivo = carpeta.resolve("salida.csv");

        RepositorioCsv.conConversoresPorDefecto(archivo).guardar(crearCatalogoDeEjemplo());

        String texto = Files.readString(archivo, StandardCharsets.UTF_8);
        assertTrue(texto.contains("PELICULA,Inception,2010,Ciencia ficción,148,Christopher Nolan"));
        assertTrue(texto.contains("TEMPORADA,Dark,2,8,50"));
        assertTrue(texto.contains("ACTOR,Louis Hofmann,Alemana,Dark"));
        assertTrue(texto.contains("INVESTIGADOR,Neil deGrasse Tyson,Astrofísica,Cosmos"));
    }

    @Test
    void guardarCatalogoVacio_creaArchivoQueSePuedeCargar() throws IOException {
        RepositorioCsv repositorio = RepositorioCsv.conConversoresPorDefecto(carpeta.resolve("vacio.csv"));

        repositorio.guardar(new CatalogoContenido());

        assertTrue(repositorio.cargar().estaVacio());
    }

    @Test
    void guardar_creaLasCarpetasQueNoExisten() throws IOException {
        Path archivo = carpeta.resolve("uno").resolve("dos").resolve("salida.csv");

        RepositorioCsv.conConversoresPorDefecto(archivo).guardar(crearCatalogoDeEjemplo());

        assertTrue(Files.exists(archivo));
    }
}