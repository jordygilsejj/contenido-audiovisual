package contenidoaudiovisual.modelo;

import java.util.List;

/** Contenido que tiene investigadores (documentales). */
public interface ConInvestigadores {

    void agregarInvestigador(Investigador investigador);

    List<Investigador> getInvestigadores();
}