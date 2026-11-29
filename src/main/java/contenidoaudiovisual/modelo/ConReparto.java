package contenidoaudiovisual.modelo;

import java.util.List;

/** Contenido que tiene actores (películas y series). */
public interface ConReparto {

    void agregarActor(Actor actor);

    List<Actor> getReparto();
}