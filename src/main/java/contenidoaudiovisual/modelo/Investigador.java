package contenidoaudiovisual.modelo;

import contenidoaudiovisual.util.Validador;

public class Investigador extends Persona {

    private final String especialidad;

    public Investigador(String nombre, String especialidad) {
        super(nombre);
        this.especialidad = Validador.textoNoVacio(especialidad, "especialidad");
    }

    public String getEspecialidad() {
        return especialidad;
    }

    @Override
    public String toString() {
        return getNombre() + " (" + especialidad + ")";
    }
}