package contenidoaudiovisual.modelo;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Comprueba el Principio de Sustitución de Liskov: cualquier subclase funciona como su clase base. */
class ContenidoAudiovisualTest {

    private List<ContenidoAudiovisual> crearUnoDeCadaTipo() {
        SerieTV serie = new SerieTV("Dark", 2017, "Drama");
        serie.agregarTemporada(new Temporada(1, 10, 55));
        return List.of(
                new Pelicula("Inception", 2010, "Ciencia ficción", 148, "Christopher Nolan"),
                serie,
                new Documental("Cosmos", 2014, "Ciencia", 570, "Astronomía"));
    }

    @Test
    void cadaTipo_sePuedeUsarComoContenidoAudiovisual() {
        for (ContenidoAudiovisual contenido : crearUnoDeCadaTipo()) {
            assertFalse(contenido.getTitulo().isEmpty());
            assertFalse(contenido.getTipo().isEmpty());
            assertTrue(contenido.getDuracionMinutos() > 0);
            assertTrue(contenido.getDescripcion().contains(contenido.getTitulo()));
        }
    }

    @Test
    void peliculaYSerie_sePuedenUsarComoContenidoConReparto() {
        for (ContenidoAudiovisual contenido : crearUnoDeCadaTipo()) {
            if (contenido instanceof ContenidoConReparto conReparto) {
                conReparto.agregarActor(new Actor("Ana", "Ecuatoriana"));
                assertTrue(conReparto.getReparto().size() == 1);
            }
        }
    }

    @Test
    void soloElDocumental_tieneInvestigadores() {
        long conInvestigadores = crearUnoDeCadaTipo().stream()
                .filter(contenido -> contenido instanceof ConInvestigadores)
                .count();

        assertTrue(conInvestigadores == 1);
    }
}