package com.example.data

import com.example.R
import com.example.domain.MediaItem
import com.example.domain.MediaType
import com.example.domain.NotificationItem

object DemoCatalog {

    val allItems: List<MediaItem> = listOf(
        // Featured Hero & Trending Sci-Fi / Prestige Movies
        MediaItem(
            id = 693134,
            mediaType = MediaType.MOVIE,
            title = "Solstice Horizon",
            overview = "A lone cartographer crosses the ringed dunes of Arrakis-9 to recover a dormant beacon before an orbital eclipse seals the basin for a century.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_dune_vista,
            releaseYear = "2025",
            rating = 8.6,
            genres = listOf("Sci-Fi", "Adventure"),
            runtimeLabel = "2h 28m",
            tagline = "Beyond the ridge, the sky remembers.",
            cast = listOf("Nora Lindholm", "Tomasz Kowalski", "Hana Takahashi", "Devon Brooks"),
            cardPaletteIndex = 0
        ),
        MediaItem(
            id = 718821,
            mediaType = MediaType.TV,
            title = "Aethelred Station",
            overview = "Sixteen months above an icy exoplanet, the rotating ring crew intercepts a telemetry echo broadcast from their own station—dated four days in the future.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_orbital_horizon,
            releaseYear = "2025",
            rating = 8.9,
            genres = listOf("Sci-Fi", "Mystery"),
            runtimeLabel = "2 Seasons • 18 Episodes",
            tagline = "Orbit holds no secrets forever.",
            cast = listOf("Maya Al-Mansoor", "Julian Mercer", "Kenji Sato", "Elena Rostova"),
            cardPaletteIndex = 1
        ),
        MediaItem(
            id = 845111,
            mediaType = MediaType.TV,
            title = "Harbour After Rain",
            overview = "When the city’s tidal grid drops offline during a twilight storm, a veteran maritime investigator traces a ghost freighter across neon-lit bays.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_noir_city,
            releaseYear = "2024",
            rating = 8.4,
            genres = listOf("Thriller", "Crime"),
            runtimeLabel = "1 Season • 8 Episodes",
            tagline = "Every reflection hides an alibi.",
            cast = listOf("Daniel Cho", "Claire Vance", "Rafael Ortiz", "Ingrid Holm"),
            cardPaletteIndex = 2
        ),
        MediaItem(
            id = 912649,
            mediaType = MediaType.TV,
            title = "Citadel of Dusk",
            overview = "Above a sea of lavender clouds, three rival lantern guilds vie for stewardship of an ancient stone fortress as winter climbs the ridge.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_cloud_citadel,
            releaseYear = "2025",
            rating = 8.7,
            genres = listOf("Fantasy", "Drama"),
            runtimeLabel = "3 Seasons • 24 Episodes",
            tagline = "Light the bridge before the mist rises.",
            cast = listOf("Freya Ashworth", "Soren Lind", "Amara Okafor", "Theo Sterling"),
            cardPaletteIndex = 3
        ),
        MediaItem(
            id = 533535,
            mediaType = MediaType.MOVIE,
            title = "Glass Meridian",
            overview = "Two deep-sea engineers map a luminous ridge below the Pacific floor only to awaken an acoustic current linked to an atmospheric anomaly.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_orbital_horizon,
            releaseYear = "2024",
            rating = 7.9,
            genres = listOf("Sci-Fi", "Thriller"),
            runtimeLabel = "2h 04m",
            tagline = "Silence bends at depth.",
            cast = listOf("Liam Chen", "Sofia Morales", "Arthur Hayes"),
            cardPaletteIndex = 4
        ),
        MediaItem(
            id = 1022789,
            mediaType = MediaType.MOVIE,
            title = "Amber Dune",
            overview = "Caravan pilots smuggling fresh ice across the southern salt flats strike an uneasy pact with an exiled archivist chasing a lost star chart.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_dune_vista,
            releaseYear = "2024",
            rating = 8.1,
            genres = listOf("Adventure", "Drama"),
            runtimeLabel = "2h 12m",
            tagline = "No road survives the wind.",
            cast = listOf("Zara Haddad", "Callum Reid", "Tariq Nassar"),
            cardPaletteIndex = 5
        ),
        MediaItem(
            id = 1051896,
            mediaType = MediaType.MOVIE,
            title = "Nocturne Pier",
            overview = "An audio archivist restoring midnight harbor recordings uncovers a coded distress call hidden beneath forty years of ferry horns and rain.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_noir_city,
            releaseYear = "2025",
            rating = 8.2,
            genres = listOf("Mystery", "Noir"),
            runtimeLabel = "1h 54m",
            tagline = "Listen between the waves.",
            cast = listOf("Lucas Meyer", "Hannah Park", "Gabriel Silva"),
            cardPaletteIndex = 2
        ),
        MediaItem(
            id = 1149210,
            mediaType = MediaType.MOVIE,
            title = "Crown of Lanterns",
            overview = "On the eve of the equinox, a young bridge-keeper must carry the last ember across a storm-swept viaduct suspended above the clouds.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_cloud_citadel,
            releaseYear = "2024",
            rating = 8.0,
            genres = listOf("Fantasy", "Adventure"),
            runtimeLabel = "2h 17m",
            tagline = "One flame divides the sky.",
            cast = listOf("Elise Moreau", "Noah Grant", "Priya Nair"),
            cardPaletteIndex = 3
        ),
        MediaItem(
            id = 1210440,
            mediaType = MediaType.MOVIE,
            title = "Aurora Vector",
            overview = "A flight director guides a damaged survey craft through a geomagnetic storm using only analog star sights and a fading relay link.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_orbital_horizon,
            releaseYear = "2025",
            rating = 7.8,
            genres = listOf("Sci-Fi", "Drama"),
            runtimeLabel = "1h 59m",
            tagline = "Trust the horizon line.",
            cast = listOf("Owen Brooks", "Aisha Patel", "Viktor Novak"),
            cardPaletteIndex = 1
        ),
        MediaItem(
            id = 1290888,
            mediaType = MediaType.MOVIE,
            title = "Velvet Skyline",
            overview = "An architect tasked with restoring a forgotten coastal tower discovers sealed blueprints for a twin transit line running beneath the bay.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_noir_city,
            releaseYear = "2023",
            rating = 7.6,
            genres = listOf("Drama", "Mystery"),
            runtimeLabel = "1h 48m",
            tagline = "The city keeps its first draft.",
            cast = listOf("Camila Vega", "Jonas Berg", "Rachel Kim"),
            cardPaletteIndex = 4
        ),
        MediaItem(
            id = 1351002,
            mediaType = MediaType.MOVIE,
            title = "Dust & Ringlight",
            overview = "When the twin moons align over the Red Mesa, rival observatory teams race to photograph a fleeting atmospheric mirage.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_dune_vista,
            releaseYear = "2025",
            rating = 8.3,
            genres = listOf("Sci-Fi", "Romance"),
            runtimeLabel = "2h 06m",
            tagline = "Chasing light across two worlds.",
            cast = listOf("Elias Thorne", "Nadia Benali", "Samir Rao"),
            cardPaletteIndex = 0
        ),
        MediaItem(
            id = 1412301,
            mediaType = MediaType.MOVIE,
            title = "Cloudward",
            overview = "A spirited glider apprentice leaves her cliffside village to deliver an encrypted atlas to the high council before monsoon season closes the pass.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_cloud_citadel,
            releaseYear = "2023",
            rating = 7.9,
            genres = listOf("Animation", "Fantasy"),
            runtimeLabel = "1h 44m",
            tagline = "Every wind knows the way home.",
            cast = listOf("Iris Bennett", "Leo Takahashi", "Maren Solberg"),
            cardPaletteIndex = 5
        ),
        MediaItem(
            id = 200101,
            mediaType = MediaType.TV,
            title = "Meridian Watch",
            overview = "An elite diplomatic courier team negotiates high-stakes treaties aboard a night-express orbiting three frontier colonies.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_orbital_horizon,
            releaseYear = "2024",
            rating = 8.3,
            genres = listOf("Sci-Fi", "Drama"),
            runtimeLabel = "2 Seasons • 16 Episodes",
            tagline = "Diplomacy travels at Mach twelve.",
            cast = listOf("Claire Dubois", "Marcus Cole", "Yuki Tanaka"),
            cardPaletteIndex = 1
        ),
        MediaItem(
            id = 200102,
            mediaType = MediaType.TV,
            title = "Saffron Sands",
            overview = "Spanning three generations of weather-watchers, a family defends their valley’s underground cisterns from shifting desert borders.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_dune_vista,
            releaseYear = "2024",
            rating = 8.1,
            genres = listOf("Drama", "Adventure"),
            runtimeLabel = "1 Season • 10 Episodes",
            tagline = "Water remembers every promise.",
            cast = listOf("Leila Farooq", "Benicio Cruz", "Tessa Ward"),
            cardPaletteIndex = 0
        ),
        MediaItem(
            id = 200103,
            mediaType = MediaType.TV,
            title = "Blue Hour Precinct",
            overview = "Between midnight and dawn, a quiet coastal detective unit solves cases the daytime city leaves washed up on the concrete.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_noir_city,
            releaseYear = "2025",
            rating = 8.5,
            genres = listOf("Crime", "Mystery"),
            runtimeLabel = "2 Seasons • 20 Episodes",
            tagline = "Night shifts tell the truth.",
            cast = listOf("David Osei", "Lauren Abbott", "Min-Jun Seo"),
            cardPaletteIndex = 2
        ),
        MediaItem(
            id = 200104,
            mediaType = MediaType.TV,
            title = "Highbridge Chronicles",
            overview = "Cartographers, stonemasons, and sky-ship captains unite to mend the fractured arches linking seven floating mountain realms.",
            posterUrl = null,
            backdropUrl = null,
            fallbackRes = R.drawable.img_hero_cloud_citadel,
            releaseYear = "2024",
            rating = 8.6,
            genres = listOf("Fantasy", "Action"),
            runtimeLabel = "1 Season • 10 Episodes",
            tagline = "Build higher than the storm.",
            cast = listOf("Gideon Hart", "Ananya Sharma", "Sienna Brooks"),
            cardPaletteIndex = 3
        )
    )

    val trendingSuggestions: List<String> = listOf(
        "Sci-Fi",
        "Solstice",
        "Mystery",
        "Citadel",
        "Noir",
        "Orbit"
    )

    fun trending(): List<MediaItem> = allItems.take(8)

    fun popularMovies(): List<MediaItem> =
        allItems.filter { it.mediaType == MediaType.MOVIE }

    fun nowPlayingMovies(): List<MediaItem> =
        allItems.filter { it.mediaType == MediaType.MOVIE && it.releaseYear == "2025" }

    fun topRatedMovies(): List<MediaItem> =
        allItems.filter { it.mediaType == MediaType.MOVIE }.sortedByDescending { it.rating }

    fun popularSeries(): List<MediaItem> =
        allItems.filter { it.mediaType == MediaType.TV }

    fun topRatedSeries(): List<MediaItem> =
        allItems.filter { it.mediaType == MediaType.TV }.sortedByDescending { it.rating }

    fun findByKey(type: MediaType, id: Int): MediaItem? =
        allItems.firstOrNull { it.mediaType == type && it.id == id }

    fun similar(type: MediaType, id: Int): List<MediaItem> {
        val current = findByKey(type, id) ?: return allItems.take(6)
        val sameGenre = allItems.filter {
            it.stableKey != current.stableKey &&
                it.genres.any { genre -> genre in current.genres }
        }
        return (sameGenre + allItems.filter { it.stableKey != current.stableKey })
            .distinctBy { it.stableKey }
            .take(6)
    }

    fun search(query: String): List<MediaItem> {
        val q = query.trim().lowercase()
        if (q.length < 2) return emptyList()
        return allItems.filter { item ->
            item.title.lowercase().contains(q) ||
                item.overview.lowercase().contains(q) ||
                item.genres.any { it.lowercase().contains(q) } ||
                item.cast.any { it.lowercase().contains(q) }
        }
    }

    fun notifications(): List<NotificationItem> = listOf(
        NotificationItem(
            id = "n1",
            title = "Solstice Horizon now streaming",
            subtitle = "Featured in 4K HDR • Sci-Fi Adventure",
            badge = "NEW",
            mediaType = MediaType.MOVIE,
            mediaId = 693134
        ),
        NotificationItem(
            id = "n2",
            title = "Aethelred Station — Season 2",
            subtitle = "All new episodes available on your watchlist",
            badge = "SERIES",
            mediaType = MediaType.TV,
            mediaId = 718821
        ),
        NotificationItem(
            id = "n3",
            title = "Citadel of Dusk finale",
            subtitle = "Catch the season three cliffhanger tonight",
            badge = "FINALE",
            mediaType = MediaType.TV,
            mediaId = 912649
        )
    )
}
