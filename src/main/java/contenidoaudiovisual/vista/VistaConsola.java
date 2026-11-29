package contenidoaudiovisual.vista;

import contenidoaudiovisual.modelo.ContenidoAudiovisual;

import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Vista por consola. Solo muestra y lee datos, sin lógica de negocio. */
public class VistaConsola implements Vista {

    private final Scanner entrada;
    private final PrintStream salida;

    public VistaConsola(Scanner entrada, PrintStream salida) {
        this.entrada = entrada;
        this.salida = salida;
    }

    @Override
    public void mostrarMenu(Map<Integer, String> opciones) {
        salida.println();
        salida.println("===== CONTENIDO AUDIOVISUAL =====");
        opciones.forEach((numero, descripcion) -> salida.println(numero + ". " + descripcion));
    }

    @Override
    public String leerTexto(String mensaje) {
        salida.print(mensaje);
        return entrada.nextLine().trim();
    }

    @Override
    public int leerEntero(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                mostrarError("Ingrese un número entero válido.");
            }
        }
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        salida.println(mensaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        salida.println("Error: " + mensaje);
    }

    @Override
    public void mostrarContenidos(List<? extends ContenidoAudiovisual> contenidos) {
        if (contenidos.isEmpty()) {
            salida.println("Sin resultados.");
            return;
        }
        contenidos.forEach(contenido -> salida.println(" - " + contenido.getDescripcion()));
    }
}