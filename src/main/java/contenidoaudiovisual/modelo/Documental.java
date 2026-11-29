package contenidoaudiovisual.modelo;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import contenidoaudiovisual.util.Validador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Documental extends ContenidoAudiovisual implements ConInvestigadores {

    private final int duracionMinutos;
    private final String tema;
    private final List<Investigador> investigadores = new ArrayList<>();

    public Documental(String titulo, int anio, String genero, int duracionMinutos, String tema) {
        super(titulo, anio, genero);
        this.duracionMinutos = Validador.enteroPositivo(duracionMinutos, "duración");
        this.tema = Validador.textoNoVacio(tema, "tema");
    }

    public String getTema() {
        return tema;
    }

    @Override
    public void agregarInvestigador(Investigador investigador) {
        if (investigador == null) {
            throw new DatoInvalidoException("El investigador no puede ser nulo.");
        }
        if (contieneInvestigador(investigador.getNombre())) {
            throw new DatoInvalidoException("El investigador '" + investigador.getNombre() + "' ya está registrado.");
        }
        investigadores.add(investigador);
    }

    private boolean contieneInvestigador(String nombre) {
        return investigadores.stream().anyMatch(i -> i.getNombre().equalsIgnoreCase(nombre));
    }

    @Override
    public List<Investigador> getInvestigadores() {
        return Collections.unmodifiableList(investigadores);
    }

    @Override
    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    @Override
    public String getTipo() {
        return "Documental";
    }

    @Override
    protected String getDetalle() {
        return "tema: " + tema + ", investigadores: " + investigadores.size();
    }
}