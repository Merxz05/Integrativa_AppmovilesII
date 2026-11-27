# Documentación de Cambios (`Quevemos mvp.2`) y Guía de Defensa (ICC802 – Etapa 3)

> **Proyecto:** ¿Qué vemos? (QueVemos)  
> **Asignatura:** ICC802 – Desarrollo de Aplicaciones Móviles II (Etapa 3: Demostración Funcional)  
> **Docente:** Enrique Javier Pino Gaete  
> **Fecha de análisis:** 27/11/2026

---

## 1. Registro de Cambios del Equipo en `Quevemos mvp.2`

Respecto a la versión base del MVP (Room v4, Perfiles personalizables, Consenso Social con filtros de categorías y Ficha Técnica con streaming CL), el equipo realizó una actualización focalizada el **26/11/2026** sobre **5 archivos** para transformar la pantalla de inicio en un catálogo multipropósito estilo plataforma de streaming con **carruseles verticales organizados por género**.

### 1.1. Resumen Archivo por Archivo

| Archivo Modificado | Capa | Cambio Realizado |
| :--- | :--- | :--- |
| `domain/repository/MovieRepository.kt` | Dominio | Se agregó el contrato `suspend fun getMoviesByGenre(genreId: Int, page: Int = 1): Result<List<Movie>>`. |
| `data/repository/MovieRepositoryImpl.kt` | Datos | Se implementó `getMoviesByGenre(...)` reutilizando el endpoint `TmdbApi.discoverMovies(withGenres = genreId.toString(), page = page)`. Además, se re-lanza explícitamente `CancellationException` dentro de `runCatching` para respetar la cancelación estructurada de corrutinas. |
| `ui/home/HomeUiState.kt` | Presentación | Se incorporó `val moviesByGenre: Map<String, List<Movie>> = emptyMap()` dentro de `HomeUiState.Success`. |
| `ui/home/HomeViewModel.kt` | Presentación | Se añadieron 9 categorías ordenadas (`Drama`, `Acción`, `Comedia`, `Terror`, `Romance`, `Ciencia ficción`, `Animación`, `Aventura`, `Suspenso`), carga progresiva en segundo plano (`loadGenreMovies()` con `genreJob`), caché en memoria (`cachedGenres` + `orderedGenres()`), y control de concurrencia en búsqueda (`ensureActive()`, cancelación de `searchJob` y verificación `_searchQuery.value == query`). |
| `ui/home/HomeScreen.kt` | UI (Compose) | Se reemplazó el `LazyRow` único por un `LazyColumn` vertical: primero muestra el carrusel de **Películas populares** (o resultados de búsqueda) y, cuando el buscador está vacío, renderiza un `LazyRow` por cada género cargado en `moviesByGenre`, conservando en todos el botón ❤️ de "Me gusta" y la navegación a `MovieDetailScreen`. |

### 1.2. Módulos que se Mantuvieron sin Cambios
- **Persistencia local Room v4 (`QueVemosDatabase`):** `user_profiles` (con foto de galería, emoji y color de acento), `movie_interactions` (❤️ Me gusta, 👎 No me gusta, 👁️ Ya vista) y `movie_ratings` (calificación 1–5 estrellas + reseña breve).
- **Perfiles (`ProfilesScreen` y `ProfileCustomizationScreen`).**
- **Consenso Grupal (`CalculateGroupConsensusUseCase` y `ConsensusScreen`):** Ordenamiento de mayor a menor afinidad (`#1`, `#2`, `#3`), exclusión de vistas/rechazadas y filtros de sesión (*¿Qué tienen ganas de ver hoy?* y *Excluir categorías hoy*).
- **Ficha Técnica (`MovieDetailScreen`):** Sinopsis, géneros, reparto, streaming en región `CL`, likes/dislikes/vistas y reseñas del grupo.

### 1.3. Ajuste de Pruebas Unitarias Realizado
En `app/src/test/java/com/example/quevemos/ui/home/HomeViewModelTest.kt`, se actualizó `FakeMovieRepository` para implementar el nuevo método `getMoviesByGenre(genreId: Int, page: Int)` del contrato `MovieRepository`, dejando tanto `testDebugUnitTest` como `assembleDebug` en verde.

---

## 2. Guion Paso a Paso para Presentar los 2 Flujos en Vivo

### Preparación previa (2 minutos antes de exponer)
1. Abre la app en el emulador o celular con conexión a internet activa.
2. En **Perfiles**, asegúrate de tener 2 perfiles bien armados para la historia de la diapositiva:
   - Perfil 1: **`Tú (Principal)`** (ej. géneros Acción, Ciencia Ficción, Suspenso).
   - Perfil 2: **`Polola`** (edita el perfil `"Invitado"` para ponerle nombre real o `"Polola"` con géneros Comedia, Romance, Aventura y algún ❤️ en común).
3. Vuelve a **Inicio (`HomeScreen`)** para arrancar la demo limpio.

---

### Flujo 1: *"Vamos a ver una película esta noche con mi polola, me gustaría ver una que nos guste a ambos"*

1. **Contexto en `HomeScreen` (15 seg):**
   - Muestra brevemente el Home con los carruseles por género (menciona la mejora reciente del equipo: carga progresiva por categorías con caché en memoria) y el selector de perfil activo arriba.
   - Pulsa el botón dorado principal **"¿Qué vemos en grupo?"**.
2. **Selección de participantes y filtros en `ConsensusScreen` (30 seg):**
   - Selecciona ambos perfiles (`Tú` y `Polola`), mostrando cómo cada chip refleja en vivo sus `❤️` y películas `👁️` ya vistas desde Room.
   - Muestra los filtros en la misma página: *"Si esta noche no queremos ver Terror, lo excluimos aquí (`✕ Terror`); o si queremos algo específico como Comedia, lo marcamos arriba"*.
   - Pulsa **"Encontrar película para el grupo"**.
3. **Ranking por Afinidad (30 seg):**
   - Explica las tarjetas ordenadas estrictamente de mayor a menor afinidad (`#1 · XX% Match`, `#2`, `#3`):
     - Muestra el **badge de Match**, los **géneros coincidentes** y la **caja explicativa (`💡`)** que justifica por qué la app la recomienda para ambos.
     - Recalca que películas ya marcadas como `👁️ Vista` o `👎 No me gusta` por cualquiera de los dos quedan excluidas automáticamente.
4. **Ficha Técnica y Streaming (`MovieDetailScreen`) (25 seg):**
   - Toca la recomendación `#1` para abrir su ficha técnica.
   - Muestra la tarjeta **"¿Dónde verla?" (Región `CL`)** con los logos de las plataformas de streaming (Netflix, Disney+, Prime Video, Max, etc.), además de sinopsis, duración y reparto principal.

---

### Flujo 2: *"Después de ver la película recomendada quiero votarla y dejarle una reseña"*

1. **Marcar como vista y preferencia en la misma ficha (20 seg):**
   - En la misma `MovieDetailScreen` de la película elegida, toca **`👁️ Vista`** (explica: *"esto la excluye de futuros consensos para que no nos la vuelva a sugerir"*) y **`❤️ Me gusta`** (explica: *"esto refuerza con peso +2.0 sus géneros en mi perfil"*).
2. **Votación con estrellas y reseña del Perfil 1 (20 seg):**
   - Baja hasta **"Calificación y reseña local"**.
   - Selecciona **5 estrellas**, escribe una reseña breve (ej. *"Buenísima para ver en pareja, muy entretenida"*) y pulsa **"Guardar reseña"**. Muestra el mensaje de confirmación local (`✓ Calificación guardada en tu dispositivo`).
3. **Votación y reseña del Perfil 2 (Polola) (20 seg):**
   - Cambia el chip de perfil a **`Polola`** en esa misma sección.
   - Marca su `👁️ Vista` + `❤️ Me gusta`, dale **4 o 5 estrellas**, escribe su breve opinión y pulsa **"Guardar reseña"**.
   - Señala el bloque **"Reseñas del grupo (2)"** donde aparecen ambas valoraciones persistidas en **Room (`movie_ratings`)**.
4. **Cierre demostrando retroalimentación al Match (15 seg):**
   - Vuelve atrás a `ConsensusScreen` y vuelve a presionar **"Encontrar película para el grupo"**: la película recién vista ya **desapareció del ranking** y los contadores `❤️ / 👁️` de ambos perfiles se actualizaron en tiempo real.

---

## 3. Banco de Preguntas Difíciles y Respuestas Modelo (Para Defensa ante Docente)

1. **¿Por qué en la diapositiva del Flujo 1 dice "Filtro de plataforma" y "Abre plataforma directa", pero en la app el filtro previo es por género y las plataformas se ven en la ficha?**
   - *Respuesta:* "En este MVP funcional conectamos el endpoint `/discover/movie` para cruzar géneros y excluir vistas/rechazadas en tiempo real, y luego en la ficha técnica consultamos `/movie/{id}?append_to_response=credits,watch/providers` para mostrar la disponibilidad real en Chile (`CL`). Como TMDB expone los proveedores de streaming de forma detallada por película (y el *deep-linking* oficial depende de cada app externa instalada), dejamos el filtro previo por suscripción activa y el lanzamiento directo a la app de streaming como evolución inmediata post-MVP."
2. **¿Cómo funciona exactamente el algoritmo de consenso? ¿Qué pasa si a uno le encanta el Terror y al otro lo odia?**
   - *Respuesta:* "Es un caso de uso puro (`CalculateGroupConsensusUseCase`) sin dependencias de Android. Pondera cada género con `+2.0` por cada película con ❤️, `+1.0` por género favorito declarado y `-1.5` por cada película con 👎. Si dos o más coinciden en un género con ❤️ suma un bonus `+10%`. Y lo más importante: aplica una **regla anti-egoísmo (`× 0.60`)** cuando algún participante tiene `0%` de afinidad, además de excluir cualquier película vista `👁️` o rechazada `👎` por alguno. Finalmente combina `85%` de afinidad grupal con `15%` de calificación TMDB."
3. **¿Cómo cumplen con la Ley N° 19.628 de Protección de Datos Personales?**
   - *Respuesta:* "Adoptamos una arquitectura **local-first** usando SQLite vía **Room**. Todos los datos personales (nombres de perfiles, fotos de galería copiadas a `filesDir`, gustos, historial de vistas y reseñas) viven exclusivamente en el almacenamiento privado del dispositivo. No enviamos datos personales a ningún servidor propio ni a TMDB; hacia TMDB solo salen consultas anónimas de catálogo autenticado mediante un `OkHttp AuthInterceptor` con el token inyectado desde `local.properties`."
4. **¿Qué arquitectura y patrones de diseño aplicaron?**
   - *Respuesta:* "**Clean Architecture** en 3 capas (`domain`, `data`, `ui`) + **MVVM** con **Unidirectional Data Flow (UDF)** usando `StateFlow` y `Flow`. Aplicamos **Inversión de Dependencias (DIP)**: los ViewModels dependen de interfaces de dominio (`MovieRepository`, `ProfileRepository`) y no de Retrofit ni Room. También usamos el patrón **Repository**, **Mapper** (separando DTOs/Entities de modelos de dominio), **Singleton** (en `QueVemosDatabase` y `TmdbClient`) e **Interceptor** (OkHttp)."
5. **¿Cómo optimizaron el rendimiento y consumo de red?**
   - *Respuesta:* "En cuatro frentes: (1) en `HomeViewModel` cargamos primero populares y luego las categorías por género progresivamente con **caché en memoria** y cancelación estructurada (`CancellationException` / `ensureActive`); (2) el buscador usa **debounce de 350 ms** para evitar peticiones por cada tecla; (3) en consenso descargamos páginas 1 y 2 en **paralelo con `async`**; y (4) en detalle usamos `append_to_response=credits,watch/providers` para traer ficha, reparto y plataformas en **1 sola llamada HTTP** en lugar de 3."
6. **¿Cómo garantizan la integridad de datos en Room si se borra un perfil invitado?**
   - *Respuesta:* "Tanto `movie_interactions` como `movie_ratings` tienen llave primaria compuesta `(profileId, movieId)` y una `ForeignKey` hacia `user_profiles(id)` con `onDelete = ForeignKey.CASCADE`, además de eliminar el archivo físico de foto en `AvatarStorageHelper`. Así nunca quedan registros ni imágenes huérfanas, y el perfil principal está protegido contra eliminación accidental."
