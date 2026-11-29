# Contenido Audiovisual

Sistema en consola, hecho en Java, para gestionar **películas, series, documentales, actores, temporadas e investigadores**. Los datos se cargan y se guardan en un archivo CSV.

Actividad: *Código Limpio a Contenido Audiovisual*.

## Cómo ejecutarlo

Necesitas **JDK 17 o superior**, **Maven** (viene incluido en IntelliJ IDEA) y **Git**.

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/jordygilsejj/contenido-audiovisual.git
   ```
2. Abrir la carpeta en IntelliJ IDEA (`File > Open`) y esperar a que Maven termine de cargar.
3. Abrir `src/main/java/contenidoaudiovisual/Main.java` y pulsar el triángulo verde para ejecutar.

El programa usa el archivo `datos/contenido.csv`. Ejecútalo siempre desde la raíz del proyecto.

## Cómo ejecutar las pruebas

En IntelliJ: clic derecho sobre `src/test/java` y elegir **Run 'All Tests'**.

O desde la terminal:

```bash
mvn test
```

## Estructura del proyecto

```
contenido-audiovisual/
├── datos/contenido.csv                 # datos de ejemplo
├── docs/diagrama-clases.png            # diagrama de clases
├── src/main/java/contenidoaudiovisual/
│   ├── Main.java
│   ├── modelo/                         # MODELO: películas, series, actores...
│   ├── vista/                          # VISTA: menú por consola
│   ├── controlador/                    # CONTROLADOR: conecta vista y modelo
│   ├── persistencia/                   # lectura y escritura del CSV
│   ├── excepcion/                      # DatoInvalidoException
│   └── util/                           # Validador
└── src/test/java/                      # pruebas unitarias (JUnit 5)
```

## Diagrama de clases

![Diagrama de clases](docs/diagrama-clases.png)

## Formato del CSV

Una línea por registro. Las líneas que empiezan con `#` se ignoran.

| Registro | Campos |
|---|---|
| `PELICULA` | titulo, anio, genero, duracionMinutos, director |
| `SERIE` | titulo, anio, genero |
| `DOCUMENTAL` | titulo, anio, genero, duracionMinutos, tema |
| `TEMPORADA` | tituloSerie, numero, episodios, duracionEpisodioMinutos |
| `ACTOR` | nombre, nacionalidad, tituloPeliculaOSerie |
| `INVESTIGADOR` | nombre, especialidad, tituloDocumental |

Ejemplo:

```csv
PELICULA,Inception,2010,Ciencia ficción,148,Christopher Nolan
SERIE,Breaking Bad,2008,Drama
TEMPORADA,Breaking Bad,1,7,47
ACTOR,Bryan Cranston,Estadounidense,Breaking Bad
```

## Cambios realizados

- **Manejo de archivos:** lectura y escritura del CSV con `RepositorioCsv`, con un conversor para cada tipo de registro.
- **Código limpio:** nombres claros, métodos pequeños, validaciones en un solo lugar (`Validador`) y sin código repetido.
- **SOLID:**
    - *SRP*: cada clase hace una sola cosa.
    - *OCP*: para un tipo nuevo se agrega un conversor, sin modificar el repositorio.
    - *LSP*: película, serie y documental se usan como `ContenidoAudiovisual`.
    - *ISP*: interfaces pequeñas (`LectorCatalogo`, `EscritorCatalogo`, `ConReparto`, `ConInvestigadores`).
    - *DIP*: el controlador recibe sus dependencias por el constructor.
- **MVC:** el modelo guarda los datos y reglas, la vista muestra el menú y el controlador los conecta.
- **Pruebas:** JUnit 5, con casos normales, límite y excepcionales.

## Menú de la aplicación

```
1. Listar todo el contenido        7. Agregar serie
2. Listar películas                8. Agregar documental
3. Listar series                   9. Agregar temporada a una serie
4. Listar documentales            10. Agregar actor
5. Buscar por título              11. Agregar investigador
6. Agregar película               12. Guardar datos en el archivo
0. Salir
```

Los cambios solo se escriben en el archivo al elegir la opción **12**.