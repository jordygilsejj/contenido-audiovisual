package contenidoaudiovisual.modelo;

import contenidoaudiovisual.excepcion.DatoInvalidoException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Contenido con actores. Evita repetir la lógica del reparto en Película y Serie. */
public abstract class ContenidoConReparto extends ContenidoAudiovisual implements ConReparto {

    private final List<Actor> reparto = new ArrayList<>();

    protected ContenidoConReparto(String titulo, int anio, String genero) {
        super(titulo, anio, genero);
    }

    @Override
    public void agregarActor(Actor actor) {
        if (actor == null) {
            throw new DatoInvalidoException("El actor no puede ser nulo.");
        }
        if (contieneActor(actor.getNombre())) {
            throw new DatoInvalidoException("El actor '" + actor.getNombre() + "' ya está en el reparto.");
        }
        reparto.add(actor);
    }

    private boolean contieneActor(String nombre) {
        return reparto.stream().anyMatch(actor -> actor.getNombre().equalsIgnoreCase(nombre));
    }

    @Override
    public List<Actor> getReparto() {
        return Collections.unmodifiableList(reparto);
    }

    protected String describirReparto() {
        return "reparto: " + reparto.size() + " actor(es)";
    }
}