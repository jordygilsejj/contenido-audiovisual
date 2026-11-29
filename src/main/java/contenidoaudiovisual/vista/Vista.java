package contenidoaudiovisual.vista;

import java.util.Map;

/** Vista completa: entrada, salida y menú. La consola es una implementación; podría haber otra. */
public interface Vista extends EntradaUsuario, SalidaUsuario {

    void mostrarMenu(Map<Integer, String> opciones);
}