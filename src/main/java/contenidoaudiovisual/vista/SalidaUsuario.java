package contenidoaudiovisual.vista;

import contenidoaudiovisual.modelo.ContenidoAudiovisual;

import java.util.List;

/** Lo que el controlador necesita para mostrar información al usuario. */
public interface SalidaUsuario {

    void mostrarMensaje(String mensaje);

    void mostrarError(String mensaje);

    void mostrarContenidos(List<? extends ContenidoAudiovisual> contenidos);
}