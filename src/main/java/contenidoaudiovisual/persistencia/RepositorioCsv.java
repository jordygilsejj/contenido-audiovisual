package contenidoaudiovisual.persistencia;

import contenidoaudiovisual.excepcion.DatoInvalidoException;
import contenidoaudiovisual.modelo.CatalogoContenido;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Lee y escribe el catálogo en un archivo CSV.
 * El repositorio no conoce los tipos concretos: delega en los conversores que recibe.
 */
public class RepositorioCsv implements LectorCatalogo, EscritorCatalogo {

    private static final String SEPARADOR = ",";
    private static final String COMENTARIO = "#";
    private static final String MARCA_BOM = "﻿";
    private static final String ENCABEZADO = "# Contenido audiovisual - formato CSV (ver README.md)";

    private final Path archivo;
    private final List<ConversorCsv> conversores;

    public RepositorioCsv(Path archivo, List<ConversorCsv> conversores) {
        this.archivo = archivo;
        this.conversores = List.copyOf(conversores);
    }

    public static RepositorioCsv conConversoresPorDefecto(Path archivo) {
        return new RepositorioCsv(archivo, List.of(
                new ConversorPelicula(),
                new ConversorSerie(),
                new ConversorDocumental(),
                new ConversorTemporada(),
                new ConversorActor(),
                new ConversorInvestigador()));
    }

    @Override
    public CatalogoContenido cargar() throws IOException {
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        Map<String, List<LineaCsv>> registros = agruparPorEtiqueta(lineas);
        CatalogoContenido catalogo = new CatalogoContenido();
        for (ConversorCsv conversor : conversores) {
            procesarRegistros(conversor, registros.getOrDefault(conversor.getEtiqueta(), List.of()), catalogo);
        }
        return catalogo;
    }

    @Override
    public void guardar(CatalogoContenido catalogo) throws IOException {
        List<String> lineas = new ArrayList<>();
        lineas.add(ENCABEZADO);
        for (ConversorCsv conversor : conversores) {
            lineas.addAll(conversor.escribirLineas(catalogo));
        }
        crearCarpetaPadre();
        Files.write(archivo, lineas, StandardCharsets.UTF_8);
    }

    private Map<String, List<LineaCsv>> agruparPorEtiqueta(List<String> lineas) {
        Map<String, List<LineaCsv>> registros = new HashMap<>();
        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i).replace(MARCA_BOM, "").trim();
            if (esRegistro(linea)) {
                LineaCsv registro = new LineaCsv(i + 1, dividir(linea));
                validarEtiqueta(registro);
                registros.computeIfAbsent(registro.etiqueta(), clave -> new ArrayList<>()).add(registro);
            }
        }
        return registros;
    }

    private boolean esRegistro(String linea) {
        return !linea.isEmpty() && !linea.startsWith(COMENTARIO);
    }

    private String[] dividir(String linea) {
        return Arrays.stream(linea.split(SEPARADOR, -1)).map(String::trim).toArray(String[]::new);
    }

    private void validarEtiqueta(LineaCsv registro) {
        boolean conocida = conversores.stream().anyMatch(c -> c.getEtiqueta().equals(registro.etiqueta()));
        if (!conocida) {
            throw new DatoInvalidoException(
                    "Línea " + registro.numero() + ": tipo de registro desconocido '" + registro.campos()[0] + "'.");
        }
    }

    private void procesarRegistros(ConversorCsv conversor, List<LineaCsv> registros, CatalogoContenido catalogo) {
        for (LineaCsv registro : registros) {
            try {
                conversor.leerLinea(registro.campos(), catalogo);
            } catch (DatoInvalidoException e) {
                throw new DatoInvalidoException("Línea " + registro.numero() + ": " + e.getMessage());
            }
        }
    }

    private void crearCarpetaPadre() throws IOException {
        Path padre = archivo.toAbsolutePath().getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
    }

    private record LineaCsv(int numero, String[] campos) {

        String etiqueta() {
            return campos[0].toUpperCase(Locale.ROOT);
        }
    }
}