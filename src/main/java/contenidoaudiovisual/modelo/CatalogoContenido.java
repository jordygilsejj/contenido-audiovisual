package contenidoaudiovisual.modelo;

import contenidoaudiovisual.excepcion.DatoInvalidoException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Guarda y consulta el contenido del sistema. No sabe nada de archivos ni de pantalla. */
public class CatalogoContenido {

    private final List<ContenidoAudiovisual> contenidos = new ArrayList<>();

    public void agregar(ContenidoAudiovisual contenido) {
        if (contenido == null) {
            throw new DatoInvalidoException("El contenido no puede ser nulo.");
        }
        if (buscarPorTitulo(contenido.getTitulo()).isPresent()) {
            throw new DatoInvalidoException("Ya existe contenido con el título '" + contenido.getTitulo() + "'.");
        }
        contenidos.add(contenido);
    }

    public Optional<ContenidoAudiovisual> buscarPorTitulo(String titulo) {
        if (titulo == null) {
            return Optional.empty();
        }
        return contenidos.stream()
                .filter(contenido -> contenido.getTitulo().equalsIgnoreCase(titulo.trim()))
                .findFirst();
    }

    public <T extends ContenidoAudiovisual> Optional<T> buscarPorTitulo(String titulo, Class<T> tipo) {
        return buscarPorTitulo(titulo).filter(tipo::isInstance).map(tipo::cast);
    }

    public <T extends ContenidoAudiovisual> List<T> obtenerPorTipo(Class<T> tipo) {
        return contenidos.stream().filter(tipo::isInstance).map(tipo::cast).toList();
    }

    public List<ContenidoAudiovisual> getContenidos() {
        return Collections.unmodifiableList(contenidos);
    }

    public int cantidad() {
        return contenidos.size();
    }

    public boolean estaVacio() {
        return contenidos.isEmpty();
    }
}