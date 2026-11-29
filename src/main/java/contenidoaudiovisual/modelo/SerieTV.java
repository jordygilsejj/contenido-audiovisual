package contenidoaudiovisual.modelo;

import contenidoaudiovisual.excepcion.DatoInvalidoException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SerieTV extends ContenidoConReparto {

    private final List<Temporada> temporadas = new ArrayList<>();

    public SerieTV(String titulo, int anio, String genero) {
        super(titulo, anio, genero);
    }

    public void agregarTemporada(Temporada temporada) {
        if (temporada == null) {
            throw new DatoInvalidoException("La temporada no puede ser nula.");
        }
        if (existeTemporada(temporada.getNumero())) {
            throw new DatoInvalidoException("La temporada " + temporada.getNumero() + " ya existe en la serie.");
        }
        temporadas.add(temporada);
    }

    private boolean existeTemporada(int numero) {
        return temporadas.stream().anyMatch(temporada -> temporada.getNumero() == numero);
    }

    public List<Temporada> getTemporadas() {
        return Collections.unmodifiableList(temporadas);
    }

    @Override
    public int getDuracionMinutos() {
        return temporadas.stream().mapToInt(Temporada::getDuracionTotalMinutos).sum();
    }

    @Override
    public String getTipo() {
        return "Serie";
    }

    @Override
    protected String getDetalle() {
        return "temporadas: " + temporadas.size() + ", " + describirReparto();
    }
}