package contenidoaudiovisual;

import contenidoaudiovisual.controlador.ControladorContenido;
import contenidoaudiovisual.persistencia.RepositorioCsv;
import contenidoaudiovisual.vista.Vista;
import contenidoaudiovisual.vista.VistaConsola;

import java.nio.file.Path;
import java.util.Scanner;

/** Punto de entrada: arma las piezas del sistema y las conecta. */
public class Main {

    private static final String ARCHIVO_POR_DEFECTO = "datos/contenido.csv";

    public static void main(String[] args) {
        Path archivo = Path.of(args.length > 0 ? args[0] : ARCHIVO_POR_DEFECTO);
        RepositorioCsv repositorio = RepositorioCsv.conConversoresPorDefecto(archivo);
        Vista vista = new VistaConsola(new Scanner(System.in), System.out);
        new ControladorContenido(repositorio, repositorio, vista).iniciar();
    }
}