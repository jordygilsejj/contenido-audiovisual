package contenidoaudiovisual.modelo;

import contenidoaudiovisual.util.Validador;

/** Datos comunes de las personas que aparecen en el catálogo. */
public abstract class Persona {

    private final String nombre;

    protected Persona(String nombre) {
        this.nombre = Validador.textoNoVacio(nombre, "nombre");
    }

    public String getNombre() {
        return nombre;
    }
}