package contenidoaudiovisual.util;

import contenidoaudiovisual.excepcion.DatoInvalidoException;

/** Validaciones reutilizables para evitar repetir las mismas comprobaciones en cada clase. */
public final class Validador {

    private Validador() {
    }

    /** Valida que el texto no esté vacío ni tenga comas o saltos de línea (romperían el CSV). */
    public static String textoNoVacio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalidoException("El campo '" + campo + "' no puede estar vacío.");
        }
        if (valor.contains(",") || valor.contains("\n") || valor.contains("\r")) {
            throw new DatoInvalidoException("El campo '" + campo + "' no puede contener comas ni saltos de línea.");
        }
        return valor.trim();
    }

    public static int enteroPositivo(int valor, String campo) {
        if (valor <= 0) {
            throw new DatoInvalidoException("El campo '" + campo + "' debe ser mayor que cero.");
        }
        return valor;
    }

    public static int enteroEnRango(int valor, int minimo, int maximo, String campo) {
        if (valor < minimo || valor > maximo) {
            throw new DatoInvalidoException(
                    "El campo '" + campo + "' debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    public static int convertirAEntero(String texto, String campo) {
        String limpio = texto == null ? "" : texto.trim();
        try {
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException("El campo '" + campo + "' debe ser un número entero.");
        }
    }
}