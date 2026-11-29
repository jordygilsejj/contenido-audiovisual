package contenidoaudiovisual.controlador;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import contenidoaudiovisual.modelo.Actor;
import contenidoaudiovisual.modelo.CatalogoContenido;
import contenidoaudiovisual.modelo.ContenidoAudiovisual;
import contenidoaudiovisual.modelo.ContenidoConReparto;
import contenidoaudiovisual.modelo.Documental;
import contenidoaudiovisual.modelo.Investigador;
import contenidoaudiovisual.modelo.Pelicula;
import contenidoaudiovisual.modelo.SerieTV;
import contenidoaudiovisual.modelo.Temporada;
import contenidoaudiovisual.persistencia.EscritorCatalogo;
import contenidoaudiovisual.persistencia.LectorCatalogo;
import contenidoaudiovisual.vista.Vista;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Conecta la vista con el modelo. Depende de abstracciones (LectorCatalogo, EscritorCatalogo y Vista),
 * que recibe por el constructor (inyección de dependencias).
 */
public class ControladorContenido {

    private static final int OPCION_SALIR = 0;

    private final LectorCatalogo lector;
    private final EscritorCatalogo escritor;
    private final Vista vista;
    private final Map<Integer, Runnable> acciones = new HashMap<>();
    private final Map<Integer, String> descripciones = new LinkedHashMap<>();
    private CatalogoContenido catalogo = new CatalogoContenido();

    public ControladorContenido(LectorCatalogo lector, EscritorCatalogo escritor, Vista vista) {
        this.lector = lector;
        this.escritor = escritor;
        this.vista = vista;
        registrarOpciones();
    }

    public void iniciar() {
        cargarDatos();
        try {
            ejecutarMenu();
        } catch (NoSuchElementException e) {
            vista.mostrarMensaje("Entrada finalizada.");
        }
        vista.mostrarMensaje("¡Hasta pronto!");
    }

    public CatalogoContenido getCatalogo() {
        return catalogo;
    }

    public void cargarDatos() {
        try {
            catalogo = lector.cargar();
            vista.mostrarMensaje("Datos cargados: " + catalogo.cantidad() + " contenido(s).");
        } catch (IOException | DatoInvalidoException e) {
            vista.mostrarError("No se pudo cargar el archivo (" + e.getMessage() + "). Se inicia con un catálogo vacío.");
        }
    }

    public void guardarDatos() {
        try {
            escritor.guardar(catalogo);
            vista.mostrarMensaje("Datos guardados correctamente.");
        } catch (IOException e) {
            vista.mostrarError("No se pudo guardar el archivo: " + e.getMessage());
        }
    }

    private void registrarOpciones() {
        registrar(1, "Listar todo el contenido", this::listarTodo);
        registrar(2, "Listar películas", () -> listarPorTipo(Pelicula.class));
        registrar(3, "Listar series", () -> listarPorTipo(SerieTV.class));
        registrar(4, "Listar documentales", () -> listarPorTipo(Documental.class));
        registrar(5, "Buscar por título", this::buscarPorTitulo);
        registrar(6, "Agregar película", this::agregarPelicula);
        registrar(7, "Agregar serie", this::agregarSerie);
        registrar(8, "Agregar documental", this::agregarDocumental);
        registrar(9, "Agregar temporada a una serie", this::agregarTemporada);
        registrar(10, "Agregar actor a una película o serie", this::agregarActor);
        registrar(11, "Agregar investigador a un documental", this::agregarInvestigador);
        registrar(12, "Guardar datos en el archivo", this::guardarDatos);
        descripciones.put(OPCION_SALIR, "Salir");
    }

    private void registrar(int numero, String descripcion, Runnable accion) {
        acciones.put(numero, accion);
        descripciones.put(numero, descripcion);
    }

    private void ejecutarMenu() {
        int opcion;
        do {
            vista.mostrarMenu(descripciones);
            opcion = vista.leerEntero("Seleccione una opción: ");
            ejecutarOpcion(opcion);
        } while (opcion != OPCION_SALIR);
    }

    private void ejecutarOpcion(int opcion) {
        if (opcion == OPCION_SALIR) {
            return;
        }
        Runnable accion = acciones.get(opcion);
        if (accion == null) {
            vista.mostrarError("Opción no válida.");
            return;
        }
        try {
            accion.run();
        } catch (DatoInvalidoException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private void listarTodo() {
        vista.mostrarContenidos(catalogo.getContenidos());
    }

    private <T extends ContenidoAudiovisual> void listarPorTipo(Class<T> tipo) {
        vista.mostrarContenidos(catalogo.obtenerPorTipo(tipo));
    }

    private void buscarPorTitulo() {
        String titulo = vista.leerTexto("Título a buscar: ");
        catalogo.buscarPorTitulo(titulo).ifPresentOrElse(
                contenido -> vista.mostrarContenidos(List.of(contenido)),
                () -> vista.mostrarMensaje("No se encontró contenido con el título '" + titulo + "'."));
    }

    private void agregarPelicula() {
        DatosBasicos datos = pedirDatosBasicos();
        int duracion = vista.leerEntero("Duración (minutos): ");
        String director = vista.leerTexto("Director: ");
        registrarContenido(new Pelicula(datos.titulo(), datos.anio(), datos.genero(), duracion, director));
    }

    private void agregarSerie() {
        DatosBasicos datos = pedirDatosBasicos();
        registrarContenido(new SerieTV(datos.titulo(), datos.anio(), datos.genero()));
    }

    private void agregarDocumental() {
        DatosBasicos datos = pedirDatosBasicos();
        int duracion = vista.leerEntero("Duración (minutos): ");
        String tema = vista.leerTexto("Tema: ");
        registrarContenido(new Documental(datos.titulo(), datos.anio(), datos.genero(), duracion, tema));
    }

    private void agregarTemporada() {
        SerieTV serie = pedirContenido("Título de la serie: ", SerieTV.class, "una serie");
        int numero = vista.leerEntero("Número de temporada: ");
        int episodios = vista.leerEntero("Cantidad de episodios: ");
        int duracion = vista.leerEntero("Duración de cada episodio (minutos): ");
        serie.agregarTemporada(new Temporada(numero, episodios, duracion));
        vista.mostrarMensaje("Temporada agregada a '" + serie.getTitulo() + "'.");
    }

    private void agregarActor() {
        ContenidoConReparto contenido = pedirContenido(
                "Título de la película o serie: ", ContenidoConReparto.class, "una película o serie");
        String nombre = vista.leerTexto("Nombre del actor: ");
        String nacionalidad = vista.leerTexto("Nacionalidad: ");
        contenido.agregarActor(new Actor(nombre, nacionalidad));
        vista.mostrarMensaje("Actor agregado a '" + contenido.getTitulo() + "'.");
    }

    private void agregarInvestigador() {
        Documental documental = pedirContenido("Título del documental: ", Documental.class, "un documental");
        String nombre = vista.leerTexto("Nombre del investigador: ");
        String especialidad = vista.leerTexto("Especialidad: ");
        documental.agregarInvestigador(new Investigador(nombre, especialidad));
        vista.mostrarMensaje("Investigador agregado a '" + documental.getTitulo() + "'.");
    }

    private DatosBasicos pedirDatosBasicos() {
        String titulo = vista.leerTexto("Título: ");
        int anio = vista.leerEntero("Año: ");
        String genero = vista.leerTexto("Género: ");
        return new DatosBasicos(titulo, anio, genero);
    }

    private <T extends ContenidoAudiovisual> T pedirContenido(String mensaje, Class<T> tipo, String descripcionTipo) {
        String titulo = vista.leerTexto(mensaje);
        return catalogo.buscarPorTitulo(titulo, tipo).orElseThrow(() ->
                new DatoInvalidoException("No existe " + descripcionTipo + " con el título '" + titulo + "'."));
    }

    private void registrarContenido(ContenidoAudiovisual contenido) {
        catalogo.agregar(contenido);
        vista.mostrarMensaje("Se agregó correctamente: " + contenido.getTitulo());
    }

    private record DatosBasicos(String titulo, int anio, String genero) {
    }
}