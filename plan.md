# Plan de desarrollo de Lectio

Este plan se reconstruyó para documentar el estado actual del proyecto. Los prompts de ejemplo son resúmenes propuestos, no transcripciones literales del historial.

## Arquitectura y fuentes de datos

- Aplicación Android nativa con Kotlin y Jetpack Compose.
- API de libros: Open Library, base URL `https://openlibrary.org/`.
- Búsqueda: `GET /search.json?q={consulta}&limit=30&fields=...`.
- Ediciones: `GET /works/{workId}/editions.json`.
- Portadas: `https://covers.openlibrary.org/b/id/{coverId}-M.jpg` o consulta por ISBN.
- Persistencia: Room para libros guardados, estado de lectura y citas.
- Cámara: CameraX y ML Kit Barcode Scanning/Text Recognition.
- Imágenes: Coil 3.

## Diseño visual

- Fondo azul oscuro: `BgDeep #0A0D14`, `BgMid #111826`.
- Acentos: Mint `#8FE3CF`, Teal `#6FD8DD`, Lavender `#C4B5FD`, Sky `#93C5FD`, Peach `#F9B8A4`, Violet `#8B5CF6`.
- Tarjetas con radios de 6 dp y portadas con radios de 2 dp.
- Estilo Liquid Glass con transparencias, bordes y luces radiales estáticas; no se usa desenfoque real.

## Fases y tareas

### 1. Requisitos y alcance
- [x] Definir biblioteca personal, consulta de libros, escáner ISBN y apoyo escolar.
- [x] Definir pantallas Inicio, Buscar, Ficha, Biblioteca, Escáner y Perfil.

Prompt sugerido: «Define el alcance de una app Android para descubrir libros, guardar lecturas, escanear ISBN y apoyar trabajos escolares».

### 2. Proyecto Android y marca
- [x] Crear módulo Android `:app`, paquete `com.librolens.a528a3_1apis`, mínimo API 26.
- [x] Configurar el nombre visible Lectio.
- [x] Configurar `Icono.jpg` como icono de launcher generado por Gradle.
- [ ] Crear o conectar el repositorio remoto de GitHub. El proyecto actual no tiene un remoto GitHub confirmado.

Prompt sugerido: «Configura el proyecto Android Studio de Lectio, su icono de launcher, identificador y repositorio remoto; informa qué pasos requieren credenciales».

### 3. Interfaz Compose
- [x] Implementar navegación inferior y seis pantallas.
- [x] Aplicar el tema oscuro, tarjetas de cristal, categorías y listas lazy.
- [x] Ajustar radios de tarjetas a 6 dp y portadas a 2 dp.

Prompt sugerido: «Construye la interfaz Liquid Glass de Lectio en Compose con Inicio, Buscar, ficha, Biblioteca, Escáner y Perfil».

### 4. Retrofit y acceso a Open Library
- [x] Crear `OpenLibraryApi`, DTOs y `BookRepository`.
- [x] Consultar búsqueda y ediciones con Retrofit/Gson.
- [ ] Añadir un encabezado User-Agent identificable.
- [ ] Configurar caché HTTP y política para modo sin conexión; actualmente solo hay datos de muestra como respaldo de búsqueda.

Prompt sugerido: «Implementa Retrofit para Open Library, con modelos, repositorio, User-Agent de la app y caché HTTP; incluye tratamiento de errores de red».

### 5. Buscar y consultar fichas
- [x] Mostrar título, autores, año, páginas, idioma, ISBN, primera frase y portada cuando existen.
- [x] Cargar ediciones de una obra desde Open Library.
- [x] Permitir guardar el libro desde Buscar o la ficha.

Prompt sugerido: «Conecta Buscar y la ficha de Lectio a Open Library y usa datos de muestra solo como respaldo sin conexión».

### 6. Categorías
- [x] Explorar Ciencia ficción, Programación, Historia, Novela, Ciencia y Apoyo escolar.
- [x] Traducir categorías a consultas por asunto en la búsqueda de Open Library.

Prompt sugerido: «Añade categorías de exploración y filtra los resultados de Open Library por asunto».

### 7. Biblioteca personal
- [x] Persistir libros y estado Pendiente/Leyendo/Leído con Room.
- [x] Mantener filtros, progreso y estadísticas del perfil.
- [x] Persistir citas académicas con opción de eliminarlas.

Prompt sugerido: «Implementa la biblioteca local con Room, estado de lectura, progreso y citas persistentes».

### 8. Escáner ISBN
- [x] Mostrar vista previa CameraX con solicitud de permiso y control de linterna.
- [x] Leer códigos EAN-13, aceptar prefijos ISBN 978/979 y verificar el dígito de control.
- [ ] Probar lectura en dispositivos reales con distintas cámaras e iluminación.

Prompt sugerido: «Implementa la lectura de ISBN-13 con CameraX y ML Kit, validación del ISBN, permisos y linterna».

### 9. Lectura de portada
- [x] Reconocer texto de portada con ML Kit Text Recognition.
- [x] Usar el texto reconocido para buscar en Open Library y permitir confirmar el resultado.
- [ ] Validar manualmente la precisión con una colección de portadas y condiciones variadas.

Prompt sugerido: «Reconoce texto de la portada, busca coincidencias en Open Library y deja que el usuario elija el libro correcto».

### 10. Apoyo escolar
- [x] Agregar la categoría Apoyo escolar.
- [x] Crear una cita APA aproximada, copiarla y guardarla en Perfil.
- [x] Mostrar y eliminar citas guardadas.

Prompt sugerido: «Añade apoyo escolar con datos de autor y libro, generación de citas APA aproximadas y un perfil que conserve las citas».

### 11. Optimización, pruebas y entrega
- [x] Usar listas lazy con claves, Coil al tamaño de imagen y fondo sin blur.
- [x] Confirmar compilación de `app:assembleDebug`.
- [ ] Ejecutar pruebas automatizadas y pruebas funcionales en dispositivo.
- [ ] Preparar y verificar una compilación de distribución/release.
- [ ] Publicar el repositorio en GitHub si se requiere entrega remota.

Prompt sugerido: «Revisa rendimiento, ejecuta pruebas y genera una compilación de entrega; informa por separado cualquier prueba o publicación no realizada».

## Estructura principal

```text
app/src/main/java/com/middleware/librolens/
├── data/       Book, OpenLibraryApi, BookRepository, LibraryDatabase, SampleData
├── ui/         AppRoot, theme, components, screens
└── util/       Citation
```
