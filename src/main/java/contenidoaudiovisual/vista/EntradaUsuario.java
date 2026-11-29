package contenidoaudiovisual.vista;

/** Lo que el controlador necesita para pedir datos al usuario. */
public interface EntradaUsuario {

    String leerTexto(String mensaje);

    int leerEntero(String mensaje);
}