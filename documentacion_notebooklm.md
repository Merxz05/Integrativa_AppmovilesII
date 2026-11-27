# Documentación Técnica del Proyecto QueVemos (MVP Completo)

> **Destinatario:** Ingestión de Conocimiento y RAG en NotebookLM / Informe Técnico y Presentación Académica (ICC802)  
> **Rol:** Arquitecto de Software Senior  
> **Fecha de Actualización:** Noviembre 2026  
> **Versión del Proyecto:** 1.0 — MVP Funcional Completo (Compilación y Pruebas Unitarias Verificadas)  
> **Plataforma:** Android Nativo (Kotlin 2.2.10 / Jetpack Compose / Room / Clean Architecture + MVVM)

---

## 1. Resumen Ejecutivo y Propósito

### 1.1. ¿Qué es QueVemos?
**QueVemos** es una aplicación móvil nativa para Android diseñada bajo un enfoque **local-first** (privacidad en el dispositivo sin necesidad de cuentas en la nube) que resuelve el problema cotidiano de decidir qué película ver de forma individual o en grupo.

Combina el catálogo actualizado en tiempo real de **The Movie Database (TMDB)** con una base de datos local **Room** que almacena múltiples perfiles en un mismo dispositivo (usuario principal e invitados), sus géneros preferidos, películas marcadas con **"Me gusta" ❤️** y calificaciones con reseñas breves. Sobre esos datos ejecuta un **Algoritmo de Consenso Social** propio que cruza los gustos de 2 o más integrantes para recomendar las películas con mayor compatibilidad grupal y mostrar **en qué plataformas de streaming están disponibles en Chile (`CL`)**.

### 1.2. Problemas que Resuelve
1. **Parálisis por elección en grupo:** Elimina la fricción al elegir película entre pareja, amigos o familia mediante un motor de consenso ponderado con regla anti-egoísmo.
2. **Privacidad local-first sin fricción de registro:** Múltiples perfiles locales (principal + invitados) persistidos en SQLite/Room sin requerir cuentas externas, correos ni almacenamiento de datos personales en servidores de terceros.
3. **Ciclo completo de descubrimiento:** Permite buscar títulos en TMDB, explorar populares, marcar favoritos ❤️ por perfil, calificar con reseñas breves y consultar dónde ver cada película (suscripción, arriendo o compra).

### 1.3. Stack Tecnológico Oficial

| Componente | Tecnología | Versión / Detalle |
| :--- | :--- | :--- |
| **Lenguaje** | Kotlin | `2.2.10` (Compatibilidad Java 11, Built-in Kotlin en AGP 9) |
| **UI Framework** | Jetpack Compose + Material 3 | Compose BOM `2026.02.01`, `material3`, `material-icons-core` |
| **Navegación** | Jetpack Navigation Compose | `androidx.navigation:navigation-compose:2.10.2` |
| **Arquitectura** | Clean Architecture + MVVM + UDF | Separación estricta `data` / `domain` / `ui` con `StateFlow` |
| **Persistencia Local** | AndroidX Room + KSP | Room `2.8.5` (`room-runtime`, `room-ktx`, `room-compiler`) + KSP `2.3.14` |
| **Cliente HTTP / Red** | Retrofit + OkHttp | Retrofit `2.11.0`, Gson Converter `2.11.0`, OkHttp `4.12.0` (`AuthInterceptor`) |
| **Carga de Imágenes** | Coil Compose | `io.coil-kt:coil-compose:2.7.0` (`AsyncImage`) |
| **Concurrencia** | Kotlin Coroutines | `kotlinx-coroutines-android:1.9.0` (`viewModelScope`, `Flow`, `async`) |
| **Construcción** | Gradle + AGP | Gradle Wrapper `9.6.0` (Kotlin DSL) + AGP `9.5.0` + `libs.versions.toml` |
| **SDK Android** | Android SDK | `minSdk: 24` (Android 7.0) / `targetSdk: 37` / `compileSdk: 37` |
| **API Externa** | TMDB API v3 (Auth Bearer v4) | `/movie/popular`, `/search/movie`, `/discover/movie`, `/movie/{id}` |
| **Pruebas Automatizadas** | JUnit 4 + Coroutines Test | JUnit `4.13.2`, `kotlinx-coroutines-test:1.9.0`, Espresso `3.5.1` |

---

## 2. Arquitectura y Estructura de Archivos (Clean Architecture)

El proyecto aplica **Clean Architecture** y los principios **S.O.L.I.D.** (en particular **SRP** e **Inversión de Dependencias — DIP**): la capa `domain` es Kotlin puro sin dependencias de Android, Room, Retrofit ni Gson; las capas `data` y `ui` dependen hacia adentro de `domain`.

### 2.1. Árbol Completo de Directorios

```text
Quevemos (arquitectura)/
├── gradle/
│   ├── libs.versions.toml                         # Catálogo centralizado de versiones, librerías y plugins (AGP, Kotlin, KSP, Room, Compose, Nav)
│   └── wrapper/                                   # Gradle Wrapper v9.6.0
├── build.gradle.kts                               # Plugins raíz (android-application, kotlin-compose, ksp)
├── settings.gradle.kts                            # Repositorios (Google, MavenCentral) y módulo :app
├── local.properties                               # Ruta local del SDK Android y TMDB_READ_ACCESS_TOKEN (no versionado)
├── documentacion_notebooklm.md                    # Esta documentación técnica integral
└── app/
    ├── build.gradle.kts                           # Configuración de compilación, KSP, BuildConfig y dependencias del módulo :app
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml                # Permiso INTERNET y declaración de MainActivity (adjustResize)
        │   └── java/com/example/quevemos/
        │       ├── MainActivity.kt                # Punto de entrada Android (enableEdgeToEdge + QuevemosTheme + QueVemosNavGraph)
        │       │
        │       ├── domain/                        # CAPA DE DOMINIO (Kotlin puro, sin frameworks)
        │       │   ├── model/
        │       │   │   ├── Movie.kt               # Entidad pura de película (incluye fullPosterUrl y genreIds)
        │       │   │   ├── MovieDetail.kt         # Ficha técnica completa (MovieDetail, CastMember, StreamingProvider)
        │       │   │   ├── UserProfile.kt         # Perfil local (principal o invitado, avatarEmoji, favoriteGenreIds)
        │       │   │   ├── LikedMovie.kt          # Película marcada con "Me gusta" ❤️ por un perfil
        │       │   │   ├── MovieRating.kt         # Calificación (1..5 estrellas) y reseña breve por perfil
        │       │   │   ├── RecommendedMovie.kt    # Resultado del consenso (movie, matchPercentage, matchedGenres, reasonSummary)
        │       │   │   └── TmdbGenres.kt          # Catálogo oficial estático de 13 géneros de TMDB en español
        │       │   ├── repository/
        │       │   │   ├── MovieRepository.kt     # Contrato remoto TMDB (popular, search, detail, consensus)
        │       │   │   └── ProfileRepository.kt   # Contrato local Room (perfiles, likes, calificaciones/reseñas)
        │       │   └── usecase/
        │       │       └── CalculateGroupConsensusUseCase.kt  # Motor puro del Algoritmo de Consenso Social
        │       │
        │       ├── data/                          # CAPA DE DATOS E INFRAESTRUCTURA
        │       │   ├── local/
        │       │   │   ├── QueVemosDatabase.kt    # RoomDatabase v3 Singleton con pre-población inicial de demo
        │       │   │   ├── converter/
        │       │   │   │   └── GenreIdsConverter.kt           # TypeConverter List<Int> <-> String CSV
        │       │   │   ├── entity/
        │       │   │   │   ├── UserProfileEntity.kt           # Tabla user_profiles
        │       │   │   │   ├── LikedMovieEntity.kt            # Tabla liked_movies (PK compuesta + FK CASCADE)
        │       │   │   │   └── MovieRatingEntity.kt           # Tabla movie_ratings (PK compuesta + FK CASCADE)
        │       │   │   └── dao/
        │       │   │       ├── UserProfileDao.kt              # CRUD reactivo de perfiles
        │       │   │       ├── LikedMovieDao.kt               # Toggle y consultas de Me gusta
        │       │   │       └── MovieRatingDao.kt              # Upsert, borrado y consultas de reseñas por película
        │       │   ├── remote/
        │       │   │   ├── TmdbClient.kt          # Singleton OkHttpClient con AuthInterceptor + Retrofit + Gson
        │       │   │   ├── api/
        │       │   │   │   └── TmdbApi.kt         # Interfaz Retrofit (/popular, /search, /discover, /movie/{id})
        │       │   │   └── dto/
        │       │   │       ├── MovieResponse.kt   # DTO paginado de TMDB
        │       │   │       ├── MovieDto.kt        # DTO de película en listados
        │       │   │       └── MovieDetailDto.kt  # DTO de detalle con credits y watch/providers
        │       │   ├── mapper/
        │       │   │   ├── MovieMapper.kt         # MovieDto -> Movie (resuelve URL w500)
        │       │   │   ├── MovieDetailMapper.kt   # MovieDetailDto -> MovieDetail (resuelve streaming región CL)
        │       │   │   ├── UserProfileMapper.kt   # UserProfileEntity <-> UserProfile
        │       │   │   ├── LikedMovieMapper.kt    # LikedMovieEntity <-> LikedMovie
        │       │   │   └── MovieRatingMapper.kt   # MovieRatingEntity <-> MovieRating
        │       │   └── repository/
        │       │       ├── MovieRepositoryImpl.kt   # Consumo concurrente TMDB + manejo granular HTTP/IO
        │       │       └── ProfileRepositoryImpl.kt # Integración de los 3 DAOs de Room
        │       │
        │       └── ui/                            # CAPA DE PRESENTACIÓN (Jetpack Compose + Material 3)
        │           ├── navigation/
        │           │   └── QueVemosNavGraph.kt    # Grafo Navigation Compose (home, profiles, consensus, movie_detail/{movieId})
        │           ├── home/
        │           │   ├── HomeUiState.kt         # Sealed interface (Loading, Success, Error)
        │           │   ├── HomeViewModel.kt       # Populares, buscador con debounce (350ms), perfil activo y likes
        │           │   └── HomeScreen.kt          # HomeScreen (Stateful) + HomeContent (Stateless) + Previews
        │           ├── profiles/
        │           │   ├── ProfilesUiState.kt     # Estado de gestión de perfiles y diálogos
        │           │   ├── ProfilesViewModel.kt   # CRUD reactivo y protección del perfil principal
        │           │   └── ProfilesScreen.kt      # Lista de perfiles, diálogo de edición/creación con FilterChips y borrado
        │           ├── consensus/
        │           │   ├── ConsensusUiState.kt    # Estado de participantes, likes count y recomendaciones
        │           │   ├── ConsensusViewModel.kt  # Orquestador Room + TMDB Discover + CalculateGroupConsensusUseCase
        │           │   └── ConsensusScreen.kt     # Selector multiperfil, botón de cálculo y tarjetas con % Match y razón
        │           ├── detail/
        │           │   ├── MovieDetailUiState.kt  # Estado de ficha técnica, likes y reseñas locales
        │           │   ├── MovieDetailViewModel.kt# Carga de detalle TMDB + persistencia de likes y reseñas por perfil
        │           │   └── MovieDetailScreen.kt   # Backdrop, streaming CL, sinopsis, reparto y calificación 1-5 estrellas
        │           └── theme/
        │               ├── Color.kt               # Paleta oficial cinematográfica 60-30-10
        │               ├── Theme.kt               # QuevemosTheme (darkTheme = true, dynamicColor = false)
        │               └── Type.kt                # Tipografía Material 3
        └── test/java/com/example/quevemos/
            ├── ExampleUnitTest.kt                 # Test base JUnit
            ├── domain/usecase/
            │   └── CalculateGroupConsensusUseCaseTest.kt  # Pruebas del motor de consenso social
            └── ui/home/
                └── HomeViewModelTest.kt           # Pruebas de HomeViewModel (Loading, Success, Error, búsqueda debounce)
```

---

## 3. Flujo de Ejecución y Navegación Principal

### 3.1. Grafo de Pantallas (`QueVemosNavGraph`)

```text
MainActivity (enableEdgeToEdge + QuevemosTheme)
 └── QueVemosNavGraph (startDestination = "home")
      ├── "home" (HomeScreen)
      │    ├── Buscador TMDB en tiempo real (debounce 350 ms)
      │    ├── Selector rápido de perfil activo + Botón ❤️ por póster (guarda en Room)
      │    ├── Botón "Perfiles" ──────────────────▶ "profiles" (ProfilesScreen)
      │    ├── Botón "¿Qué vemos en grupo?" ──────▶ "consensus" (ConsensusScreen)
      │    └── Tap en póster ─────────────────────▶ "movie_detail/{movieId}" (MovieDetailScreen)
      │
      ├── "profiles" (ProfilesScreen)
      │    ├── CRUD de perfiles locales (Room: user_profiles)
      │    └── Selección de avatar emoji + FilterChips de TmdbGenres
      │
      ├── "consensus" (ConsensusScreen)
      │    ├── Selección de 2+ perfiles con contador de likes ("🍿 Tú (2 ❤️)")
      │    ├── Botón "Encontrar película para el grupo" -> TMDB /discover + Algoritmo
      │    └── Tap en recomendación ──────────────▶ "movie_detail/{movieId}" (MovieDetailScreen)
      │
      └── "movie_detail/{movieId}" (MovieDetailScreen)
           ├── Ficha técnica + Reparto (/credits) + Streaming Región CL (/watch/providers)
           ├── Botón ❤️ para el perfil activo (Room: liked_movies)
           └── Calificación 1-5 estrellas + Reseña breve por perfil (Room: movie_ratings)
```

### 3.2. Flujo de Datos Unidireccional (UDF)
En todas las pantallas se cumple estrictamente:
1. **UI → ViewModel (Eventos):** Acciones del usuario (`onSearchQueryChange`, `onToggleLike`, `onSaveProfile`, `onCalculateClick`, `onSaveRating`).
2. **ViewModel → Domain/Data:** Invocación asíncrona dentro de `viewModelScope` hacia interfaces `MovieRepository`, `ProfileRepository` o casos de uso (`CalculateGroupConsensusUseCase`).
3. **Data → ViewModel → UI (Estado Inmutable):** Actualización de `StateFlow<*UiState>` observada por Compose vía `collectAsState()`, recomponiendo automáticamente solo los componentes afectados.

---

## 4. Desglose Detallado por Módulos y Archivos

### 4.1. Capa de Dominio (`com.example.quevemos.domain`)

- **`Movie.kt`**: `data class Movie(id, title, overview, fullPosterUrl, releaseDate, voteAverage, genreIds)`. Modelo puro sin anotaciones de red.
- **`MovieDetail.kt`**: Modela la ficha técnica extendida (`MovieDetail`), miembros del reparto (`CastMember`) y proveedores de streaming (`StreamingProvider` con logo ya resuelto).
- **`UserProfile.kt`**: `data class UserProfile(id, name, avatarEmoji, isMainUser, favoriteGenreIds)`.
- **`LikedMovie.kt`**: `data class LikedMovie(profileId, movieId, title, posterUrl, genreIds)`.
- **`MovieRating.kt`**: `data class MovieRating(profileId, movieId, rating, review, updatedAt)`.
- **`RecommendedMovie.kt`**: `data class RecommendedMovie(movie, matchPercentage, matchedGenres, reasonSummary)`.
- **`TmdbGenres.kt`**: Objeto estático con los 13 géneros oficiales de TMDB en español (`28 -> Acción`, `12 -> Aventura`, `16 -> Animación`, `35 -> Comedia`, `80 -> Crimen`, `99 -> Documental`, `18 -> Drama`, `10751 -> Familia`, `14 -> Fantasía`, `27 -> Terror`, `10749 -> Romance`, `878 -> Ciencia Ficción`, `53 -> Suspenso`) y lookup `getName(id)`.
- **`MovieRepository.kt`**:
  - `suspend fun getPopularMovies(page: Int = 1): Result<List<Movie>>`
  - `suspend fun searchMovies(query: String, page: Int = 1): Result<List<Movie>>`
  - `suspend fun getMovieDetail(movieId: Int): Result<MovieDetail>`
  - `suspend fun getMoviesForConsensus(genreIds: List<Int>, excludedMovieIds: Set<Int> = emptySet()): Result<List<Movie>>`
- **`ProfileRepository.kt`**:
  - Perfiles: `getAllProfiles(): Flow<List<UserProfile>>`, `saveProfile`, `updateProfile`, `deleteProfile`.
  - Likes: `getAllLikes()`, `getLikesForProfile(profileId)`, `getLikesByProfiles(profileIds)`, `toggleLike(profileId, movie)`.
  - Reseñas: `getRatingsForMovie(movieId)`, `saveRating(rating)`, `deleteRating(profileId, movieId)`.

#### Algoritmo de Consenso Social (`CalculateGroupConsensusUseCase.kt`)
Caso de uso puro invocado mediante `operator fun invoke(selectedProfiles, likesByProfile, candidateMovies): List<RecommendedMovie>`:
1. **Exclusión de ya vistas por todo el grupo:** Filtra cualquier película presente en los `likedMovieIds` de **todos** los perfiles seleccionados.
2. **Perfil de afinidad ponderado por integrante:**
   - **Peso fuerte (`+2.0` por aparición):** Cada género de las películas marcadas con ❤️ por ese perfil en Room.
   - **Peso base (`+1.0`):** Cada género declarado en `favoriteGenreIds`.
3. **Afinidad individual ($0.0$ a $100.0$):** Suma los pesos coincidentes de los géneros de la película y normaliza sobre la suma de los top-$k$ pesos del perfil (donde $k$ es la cantidad de géneros distintos de la película).
4. **Bonus por coincidencia directa de gustos (`+10.0`):** Si la película comparte género con películas marcadas con ❤️ por 2 o más participantes, suma `+10%` a la afinidad grupal (con tope `100.0`).
5. **Regla Anti-Egoísmo (`× 0.60`):** Si algún integrante del grupo obtiene `0%` de afinidad con sus likes y géneros favoritos, la afinidad grupal se multiplica por `0.60` para priorizar títulos que satisfagan a todo el grupo.
6. **Puntaje Final (`0..100`):**
   $$\text{matchPercentage} = \text{round}\big(0.85 \times \text{AfinidadGrupal} + 0.15 \times (\text{voteAverage} \times 10)\big)$$
7. **Explicabilidad (`reasonSummary`):** Genera una frase natural en español nombrando los perfiles y géneros que coincidieron (ej. *"Coincide con los Me gusta ❤️ de Max y Ana en Ciencia Ficción y Aventura"*).

---

### 4.2. Capa de Datos (`com.example.quevemos.data`)

#### Red Remota (`data/remote/`)
- **`TmdbClient.kt`**: Singleton con `OkHttpClient` equipado con un `Interceptor` que inyecta automáticamente en cada petición:
  - `Authorization: Bearer ${BuildConfig.TMDB_READ_ACCESS_TOKEN}`
  - `Accept: application/json`
- **`TmdbApi.kt`**: Endpoints Retrofit:
  - `GET movie/popular`
  - `GET search/movie`
  - `GET discover/movie` (con `with_genres` usando `|` como OR y `vote_count.gte = 100`)
  - `GET movie/{movie_id}?append_to_response=credits,watch/providers` (obtiene detalle, reparto y streaming en 1 sola llamada HTTP).
- **`MovieRepositoryImpl.kt`**:
  - Descarga concurrente con `coroutineScope` + `async` de páginas 1 y 2 para `getMoviesForConsensus`.
  - Traducción granular de excepciones a mensajes claros en español (`IOException` para sin internet; `HttpException` discriminando `401`, `404`, `500/502/503`).

#### Base de Datos Local (`data/local/`)
- **`QueVemosDatabase.kt`**: Base de datos Room **versión 3** (`quevemos_db`), Singleton thread-safe con `fallbackToDestructiveMigration(dropAllTables = true)` y callback `onCreate` que pre-puebla 2 perfiles iniciales (`Tú (Principal)` y `Invitado`) y 3 películas con "Me gusta" de demostración.
- **`GenreIdsConverter.kt`**: `@TypeConverter` entre `List<Int>` y `String` CSV.
- **Entidades y DAOs:**
  - `UserProfileEntity` / `UserProfileDao` (`user_profiles`).
  - `LikedMovieEntity` / `LikedMovieDao` (`liked_movies`).
  - `MovieRatingEntity` / `MovieRatingDao` (`movie_ratings`).
- **`ProfileRepositoryImpl.kt`**: Implementación unificada inyectando los 3 DAOs y convirtiendo entidades mediante `UserProfileMapper`, `LikedMovieMapper` y `MovieRatingMapper`.

---

### 4.3. Capa de Presentación (`com.example.quevemos.ui`)

- **Sistema de Diseño (`ui/theme/Color.kt`, `Theme.kt`, `Type.kt`):**
  - **Regla 60-30-10 en Modo Oscuro Cinematográfico** (`darkTheme = true`, `dynamicColor = false`):
    - **60% Base:** `CineBackground` (`#10141F`), `CineSurface` (`#181E2E`), `CineSurfaceVariant` (`#232B42`).
    - **30% Neutros:** `TextPrimary` (`#F3F4F6`), `TextSecondary` (`#9CA3AF`).
    - **10% Acento / CTA:** `BrandPrimary` (`#F59E0B` Ámbar dorado), `OnBrandPrimary` (`#10141F`), `BrandSecondary` (`#38BDF8` Cian eléctrico).
    - **Semánticos:** `SemanticError` (`#EF4444`), `SemanticSuccess` (`#22C55E`).
- **`HomeScreen.kt` + `HomeViewModel.kt`:**
  - Separación Stateful (`HomeScreen`) / Stateless (`HomeContent`) con `@Preview`.
  - Buscador TMDB con debounce de `350 ms`, chips para cambiar perfil activo, botón ❤️ directo en cada póster, botón `"Perfiles"` en la cabecera y botón principal `"¿Qué vemos en grupo?"`.
- **`ProfilesScreen.kt` + `ProfilesViewModel.kt`:**
  - Listado reactivo de perfiles con tarjetas y chips de géneros, FAB para agregar invitados, diálogo de creación/edición (nombre, selector de 8 emojis de avatar, `FilterChip` multiselección de los 13 géneros) y diálogo de confirmación de borrado (protegiendo siempre al perfil principal).
- **`ConsensusScreen.kt` + `ConsensusViewModel.kt`:**
  - Selector de participantes mostrando avatar, nombre y contador de likes `(N ❤️)` en vivo, acceso rápido `+ Perfil`, botón `"Encontrar película para el grupo"` (habilitado con 2+ perfiles), tarjetas ordenadas por `% Match` (badge codificado por color: verde `>= 80%`, ámbar `>= 60%`, cian `< 60%`), póster, sinopsis y caja explicativa del consenso. Tocar cualquier tarjeta abre `MovieDetailScreen`.
- **`MovieDetailScreen.kt` + `MovieDetailViewModel.kt`:**
  - Cabecera con backdrop degradado y póster, duración, año, puntaje TMDB, toggle ❤️ por perfil, sección **"¿Dónde verla?"** (logos de plataformas en suscripción y arriendo/compra priorizando región **`CL`**), sinopsis completa, carrusel de reparto principal (top 10) y módulo de **calificación de 1 a 5 estrellas (`48.dp` táctiles)** + reseña breve persistida en Room con listado de opiniones de todos los perfiles locales.

---

## 5. Modelos de Datos, Esquema Relacional Room y Variables de Entorno

### 5.1. Esquema Relacional Local (Room v3 — `quevemos_db`)

```text
+----------------------------------+
|          user_profiles           |
+----------------------------------+
| PK  id : INTEGER (AUTOINCREMENT) |
|     name : TEXT                  |
|     avatarEmoji : TEXT           |
|     isMainUser : INTEGER (BOOL)  |
|     favoriteGenreIds : TEXT (CSV)|
+----------------+-----------------+
                 | 1
                 | (FK ON DELETE CASCADE)
       +---------+---------+
       | N                 | N
       v                   v
+--------------------------+  +--------------------------+
|       liked_movies       |  |      movie_ratings       |
+--------------------------+  +--------------------------+
| PK,FK profileId : INT    |  | PK,FK profileId : INT    |
| PK    movieId : INT      |  | PK    movieId : INT      |
|       title : TEXT       |  |       rating : INT (1-5) |
|       posterUrl : TEXT   |  |       review : TEXT      |
|       genreIds : TEXT    |  |       updatedAt : LONG   |
+--------------------------+  +--------------------------+
```

*Integridad referencial:* Al eliminar un perfil invitado desde `ProfilesScreen`, SQLite elimina automáticamente en cascada todos sus registros asociados en `liked_movies` y `movie_ratings`.

### 5.2. Variables de Entorno y Configuración (`local.properties`)

```properties
sdk.dir=C\:\\Users\\maxim\\AppData\\Local\\Android\\Sdk
TMDB_READ_ACCESS_TOKEN=<TOKEN_BEARER_TMDB_V4>
```

Inyectada en compilación mediante `app/build.gradle.kts` hacia `BuildConfig.TMDB_READ_ACCESS_TOKEN` y consumida exclusivamente por el `AuthInterceptor` de `TmdbClient`.

### 5.3. Privacidad y Protección de Datos (Enfoque Local-First)
- Toda la información de usuarios (nombres de perfiles, gustos de géneros, películas favoritas y reseñas personales) permanece almacenada exclusivamente en el almacenamiento privado de la aplicación en el dispositivo mediante **SQLite/Room**.
- No se envían identificadores personales, nombres de perfiles ni reseñas a TMDB ni a servidores externos; las peticiones HTTP a TMDB son estrictamente de lectura anónima sobre el catálogo público autenticado por API token.

---

## 6. Pruebas Automatizadas, Calidad y Evolución Futura

### 6.1. Cobertura de Pruebas Unitarias Implementadas (`./gradlew testDebugUnitTest`)
- **`CalculateGroupConsensusUseCaseTest.kt`**:
  - Verifica la exclusión de películas que todos los perfiles ya marcaron con "Me gusta".
  - Verifica la regla anti-egoísmo (`× 0.60`), asegurando que una película que agrada a ambos participantes supera a una película perfecta para un solo integrante.
  - Verifica el bonus (`+10%`) por géneros compartidos en "Me gusta" y la generación del resumen explicativo en español.
  - Verifica el manejo seguro de entradas vacías.
- **`HomeViewModelTest.kt`**:
  - Verifica las transiciones de estado `Loading → Success` y `Loading → Error` inyectando un `FakeMovieRepository` con `StandardTestDispatcher`.
  - Verifica la búsqueda con debounce (`350 ms`) sobre `/search/movie`.

### 6.2. Verificación Técnica del Entorno
- **Build & Tests:** `./gradlew.bat testDebugUnitTest assembleDebug` ➔ **`BUILD SUCCESSFUL`** (KSP + Room v3 + Unit Tests + Debug APK verificados).
- **Emulador local:** Enlace simbólico (Junction) verificado en `C:\Users\maxim\.android\avd` ➔ `D:\Android studio\avd` (`Pixel_10_Pro.avd`).

### 6.3. Oportunidades de Evolución Post-MVP
1. **Inyección de Dependencias con Hilt:** Reemplazar los `ViewModelProvider.Factory` manuales por módulos `@HiltViewModel` y `@Module` para escalar a más pantallas.
2. **Soporte para Series de TV (`/search/multi`, `/discover/tv`):** Extender los DTOs y el consenso grupal para alternar entre películas y series.
3. **Caché Offline de Populares (`CachedMovieEntity`) y Paging 3:** Permitir navegar por el catálogo sin conexión y cargar páginas infinitas en `HomeScreen`.
4. **Pruebas Instrumentadas de UI (`createComposeRule`):** Automatizar flujos visuales end-to-end en `HomeScreen`, `ProfilesScreen` y `ConsensusScreen`.
