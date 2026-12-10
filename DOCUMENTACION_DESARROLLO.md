# Documentación de desarrollo — Lectio

## Registro de pasos

Los prompts de esta tabla son resúmenes que describen el trabajo y pueden usarse para redactar el informe; no son transcripciones literales.

| No. | Pasos realizados / prompt resumido | Resultados verificables |
|---:|---|---|
| 4 | Plan de desarrollo con fases, librerías, endpoints, paleta, estructura y tareas. | Se creó `plan.md` con 11 fases, checklists y prompts sugeridos. Se identifican pendientes y decisiones no verificadas. |
| 5 | Diseñar la interfaz de Lectio en Compose con Liquid Glass y bajo costo de dibujo. | Base Compose con Inicio, Buscar, Ficha, Biblioteca, Escáner y Perfil; fondo radial estático, listas lazy, navegación inferior; tarjetas 6 dp y portadas 2 dp. |
| 6 | Crear proyecto Android Studio, poner `Icono.jpg` como launcher y preparar GitHub. | Proyecto `:app`, paquete `com.librolens.a528a3_1apis`, mínimo API 26, nombre Lectio e icono configurado. **GitHub queda pendiente:** no se encontró repositorio Git/remoto configurado. |
| 7 | Integrar la base y verificar compilación. | `app:assembleDebug` terminó correctamente. Esto verifica compilación; no sustituye pruebas automatizadas o en dispositivo. |
| 8 | Crear la capa de red con Retrofit, modelos y repositorio; agregar User-Agent y caché. | Retrofit/Gson, DTOs `OpenLibraryBookDto`, `BookRepository`, búsqueda y consulta de ediciones implementados. **User-Agent y caché HTTP no están implementados.** |
| 9 | Buscar libros reales, mostrar ficha y consultar otras ediciones. | Búsqueda por Open Library, ficha con metadatos disponibles y consulta de `/works/{id}/editions.json`. La disponibilidad depende de los registros de Open Library. |
| 10 | Crear biblioteca personal con Room. | Room persiste libros guardados, estado de lectura y citas. |
| 11 | Explorar libros por categorías. | Categorías Ciencia ficción, Programación, Historia, Novela, Ciencia y Apoyo escolar conectadas a consultas por asunto. |
| 12 | Escanear ISBN con CameraX y ML Kit. | Vista previa, permiso, linterna, lectura EAN-13 con prefijo 978/979 y validación del dígito de control. **Pendiente:** pruebas de cámara en dispositivos reales. |
| 13 | Leer portada y verificar coincidencias. | OCR de portada con ML Kit; el texto abre una búsqueda en Open Library para que el usuario confirme el resultado. **Pendiente:** medir precisión con portadas reales. |
| 14 | Añadir apoyo escolar, perfil de autor y citas. | Filtro Apoyo escolar, autor/datos bibliográficos en fichas, cita APA aproximada copiada y persistida en Perfil. |
| 15 | Optimizar, probar y entregar. | Listas lazy, carga de portadas con Coil al tamaño del componente y fondo sin blur; compilación debug correcta. **Pendiente:** pruebas automatizadas, pruebas en dispositivos y build release/publicación. |

## Bloques de código donde se accede a la API

El acceso se centraliza en `OpenLibraryApi.kt`. Este es el código actual del contrato Retrofit:

```kotlin
interface OpenLibraryApi {
    @GET("works/{workId}/editions.json")
    suspend fun editions(
        @Path("workId") workId: String
    ): OpenLibraryEditionsResponse

    @GET("search.json")
    suspend fun search(
        @Query("q") query: String,
        @Query("limit") limit: Int = 30,
        @Query("fields") fields: String =
            "key,title,author_name,first_publish_year,isbn," +
                "number_of_pages_median,language,subject,cover_i,first_sentence",
    ): OpenLibrarySearchResponse

    companion object {
        fun create(): OpenLibraryApi = Retrofit.Builder()
            .baseUrl("https://openlibrary.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenLibraryApi::class.java)
    }
}
```

La búsqueda forma consultas como `subject:"history"` y las ediciones se solicitan por ID de obra. El cliente actual no configura un interceptor User-Agent ni caché HTTP; no documentarlos como implementados.

## Referencias bibliográficas consultadas

Se conservan fuentes oficiales que se consultaron para implementar la integración. No se incluyen el artículo de DEV Community ni el repositorio de GitHub de listas de APIs porque no se consultaron para desarrollar esta aplicación.

- Open Library. (s. f.). *Search API*. Open Library Developer Center. Recuperado el 1 de diciembre de 2026, de https://openlibrary.org/dev/docs/api/search
- Open Library. (s. f.). *Books API*. Open Library Developer Center. Recuperado el 1 de diciembre de 2026, de https://openlibrary.org/dev/docs/api/books
- Open Library. (s. f.). *Open Library Search Tips*. Recuperado el 1 de diciembre de 2026, de https://openlibrary.org/search/howto
- Android Developers. (s. f.). *ML Kit Analyzer*. Recuperado el 1 de diciembre de 2026, de https://developer.android.com/media/camera/camerax/mlkitanalyzer
- Android Developers. (s. f.). *Save data in a local database using Room*. Recuperado el 1 de diciembre de 2026, de https://developer.android.com/training/data-storage/room
- Android Developers. (s. f.). *Nested scrolling modifiers*. Recuperado el 1 de diciembre de 2026, de https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll-modifiers

Agregar a esta bibliografía cada nueva fuente que se consulte durante el desarrollo y eliminar cualquier enlace que no se haya usado realmente.

## Estado y límites de la verificación

- Compilación debug: correcta.
- Pruebas automatizadas: no ejecutadas.
- Escáner/cámara en dispositivo físico: no probado como parte de esta verificación.
- User-Agent y caché HTTP: no configurados.
- Remoto GitHub: no configurado o no verificable desde el proyecto actual.
- Publicación de release: no realizada.
