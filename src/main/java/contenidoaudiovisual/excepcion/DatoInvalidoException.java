package contenidoaudiovisual.excepcion;

/** Se lanza cuando un dato no cumple las reglas del sistema (vacío, fuera de rango, duplicado, etc.). */
public class DatoInvalidoException extends RuntimeException {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}