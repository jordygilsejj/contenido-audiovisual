package contenidoaudiovisual.modelo;

import contenidoaudiovisual.util.Validador;

public class Actor extends Persona {

    private final String nacionalidad;

    public Actor(String nombre, String nacionalidad) {
        super(nombre);
        this.nacionalidad = Validador.textoNoVacio(nacionalidad, "nacionalidad");
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    @Override
    public String toString() {
        return getNombre() + " (" + nacionalidad + ")";
    }
}