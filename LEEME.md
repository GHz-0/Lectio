# Lectio (diseño liquid glass)

La app está implementada en Jetpack Compose y consulta libros reales de Open Library. Room conserva la biblioteca y las citas; CameraX y ML Kit permiten leer códigos ISBN y reconocer texto de portadas. Los datos de ejemplo quedan como respaldo cuando no hay conexión.

## Qué incluye

- **Inicio:** saludo, buscador de acceso rápido con botón de escáner, "Continuar leyendo", temas en tarjetas y recomendados.
- **Buscar:** buscador de cristal, chips de categorías (incluido "Apoyo escolar"), tiras de libros con portada, autor, año y botón de guardar.
- **Ficha del libro:** portada, datos disponibles (año, páginas, idioma), título, autores, sinopsis, guardado en biblioteca, cita APA aproximada (se copia y se guarda en Perfil) y ediciones obtenidas de Open Library cuando están disponibles.
- **Biblioteca:** cuadrícula de dos columnas con filtros (Todos, Pendientes, Leyendo, Leídos), borde y luz de color por libro y barra de progreso.
- **Escáner:** vista previa de CameraX, permiso de cámara, linterna y selector de modo. ML Kit reconoce ISBN-13 de libros (978/979) y texto de portadas; los resultados de portada se pueden confirmar desde Buscar. Incluye "Simular lectura (demo)".
- **Perfil:** estadísticas de la biblioteca, citas guardadas con opción de eliminarlas e información de Open Library.
- **Barra inferior:** píldora flotante de cristal con cuatro destinos, como en las capturas de referencia.

## Cómo ejecutarla

Abre la carpeta raíz `LibroLens-base` en Android Studio y sincroniza Gradle. Selecciona la configuración `app` y ejecútala en Android 8.0 (API 26) o superior. La búsqueda necesita conexión a internet; el escáner solicita permiso de cámara al abrirse.

El identificador de la app es `com.librolens.a528a3_1apis`; el guion se representa como `_` porque los guiones no son válidos en identificadores de paquete Android. La actividad de inicio es `A3_1ApisActivity` y el nombre visible de la app es **Lectio**.

## Estructura

```
com.middleware.librolens
├── MainActivity.kt
├── data        (BookRepository, Retrofit/OpenLibraryApi, Room/LibraryDatabase, SampleData)
├── util        (Citation: cita APA y copiar al portapapeles)
└── ui
    ├── AppRoot.kt         (navegación y barra inferior)
    ├── theme              (colores, formas, tema)
    ├── components         (Glass, GlassComponents, GlassTabBar, BookComponents, AppBackground, Insets)
    └── screens            (Home, Search, BookDetail, Library, Scanner, Profile)
```

## Ajustes rápidos de diseño

- **Redondeo de esquinas:** `ui/theme/Theme.kt`, objeto `AppShapes`: tarjetas a 6 dp. Las portadas usan 2 dp en `BookComponents.kt` y `BookDetailScreen.kt`.
- **Intensidad del cristal:** `ui/components/Glass.kt`, parámetros `fillAlpha` y `borderAlpha` de la función `glass`.
- **Colores y luces de fondo:** `ui/theme/Color.kt` y `ui/components/AppBackground.kt`.
- **Tamaño de la portada en la ficha:** `BookDetailScreen.kt`, los pesos `1.1f` (portada) y `0.9f` (datos) del primer `Row`. Con `1.2f` y `0.8f` la portada crece un poco más.

## Rendimiento

El aspecto de las capturas se logra con translucidez, degradados, bordes y luces de color, que son baratos de dibujar. Lo que sí pesa es el desenfoque real del fondo (blur), las sombras (elevation) en muchos elementos y las animaciones infinitas, y esta base evita las tres cosas.

- El fondo es estático, con dos degradados radiales creados una sola vez.
- Las tiras y tarjetas usan translucidez sin blur.
- La barra inferior usa un fondo casi opaco en lugar de desenfoque.
- Las listas usan `LazyColumn` y `LazyVerticalGrid` con `key`.
- Las portadas se cargan con Coil al tamaño del componente.

Si más adelante se desea desenfoque real en la barra inferior, la librería Haze lo permite en Android 12 o superior. Conviene limitarlo a ese único elemento.

## Estado de implementación

| Área | Estado |
|---|---|
| Open Library | Búsqueda por texto y categoría, con autores, ISBN, año, idioma, páginas, primera frase y portada cuando están disponibles. |
| Biblioteca | Favoritos y estado de lectura (pendiente, leyendo, leído) persistidos con Room. |
| Cámara | CameraX con lectura de EAN-13 ISBN-13 y validación del dígito de control. |
| Portadas | ML Kit OCR reconoce texto y abre una búsqueda para que el lector elija el libro correcto. |
| Apoyo escolar y citas | Categoría de libros de texto, cita APA aproximada copiada y guardada en Perfil. |
| Ediciones | Se consultan en Open Library al abrir una ficha, si el registro tiene ediciones asociadas. |
| Barra inferior | Se oculta al desplazar hacia arriba y vuelve al desplazar hacia abajo. |

La búsqueda usa internet. Si falla la conexión, la app presenta datos de ejemplo para que se puedan seguir probando las pantallas. Open Library no siempre contiene páginas, ISBN, sinopsis o ediciones para cada registro; en esos casos se muestran los campos disponibles. Las citas se generan solo con los metadatos recibidos y conviene revisarlas antes de entregarlas.

## Fuentes consultadas

- [Open Library Search API](https://openlibrary.org/dev/docs/api/search): consultas de libros y campos de búsqueda.
- [Open Library Books API](https://openlibrary.org/dev/docs/api/books): obras, ediciones y consulta de ediciones por obra.
- [Open Library Search Tips](https://openlibrary.org/search/howto): sintaxis de búsqueda por asunto.
- [CameraX ML Kit Analyzer](https://developer.android.com/media/camera/camerax/mlkitanalyzer): análisis de códigos ISBN y texto en cámara.
- [Room](https://developer.android.com/training/data-storage/room): persistencia local de biblioteca y citas.
- [Nested scrolling en Compose](https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll-modifiers): ocultar y mostrar la barra al desplazar.

Añadir a esta lista las nuevas fuentes que se consulten durante el desarrollo.

## Verificación

La tarea `app:assembleDebug` terminó correctamente después de integrar estas funciones.
