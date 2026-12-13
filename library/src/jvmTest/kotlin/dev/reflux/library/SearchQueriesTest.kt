package dev.reflux.library

import dev.reflux.core.metadata.Credit
import dev.reflux.core.metadata.CreditRole
import dev.reflux.core.model.Movie
import dev.reflux.sources.local.LocalFolderSource
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * SEARCH-04: a fixed list of queries, each with the work it must put first (or the works it must find), run on a library of
 * thirty-five films and three shows. It is the list a change to search is held to: what changes an answer here changes it on purpose.
 */
class SearchQueriesTest {
    private val root: Path = Files.createTempDirectory("reflux-queries")
    private val library = Library(testDatabase()) { 1_790_000_000_000L }
    private val source = LocalFolderSource(root)
    private val provider = FakeMetadataProvider()

    @AfterTest
    fun cleanUp() {
        root.toFile().deleteRecursively()
    }

    private fun file(relative: String) = root.resolve(relative).also { it.parent.createDirectories(); it.writeBytes(ByteArray(8)) }

    private fun film(id: String, title: String, year: Int, genres: List<String>, director: String, cast: List<String> = emptyList(), original: String? = null) {
        val ref = provider.movie(id, title, year, original = original)
        provider.works[ref] = provider.works.getValue(ref).copy(
            genres = genres, runtimeMinutes = 110,
            credits = listOf(Credit(director, CreditRole.DIRECTOR)) + cast.map { Credit(it, CreditRole.ACTOR) },
        )
        file("Movies/${title.replace(":", "")} ($year).mkv")
    }

    private fun series(id: String, title: String, year: Int, original: String? = null) {
        val ref = provider.show(id, title, year, mapOf(1 to 2))
        provider.works[ref] = provider.works.getValue(ref).copy(originalTitle = original, genres = listOf("Drama"))
        file("TV/$title/Season 1/$title.S01E01.mkv")
        file("TV/$title/Season 1/$title.S01E02.mkv")
    }

    @BeforeTest
    fun setUp() = runTest {
        film("1", "Heat", 1995, listOf("Crime", "Thriller"), "Michael Mann", listOf("Al Pacino", "Robert De Niro"))
        film("2", "Alien", 1979, listOf("Horror", "Science Fiction"), "Ridley Scott", listOf("Sigourney Weaver"))
        film("3", "Aliens", 1986, listOf("Action", "Science Fiction"), "James Cameron", listOf("Sigourney Weaver"))
        film("4", "Gladiator", 2000, listOf("Action", "Drama"), "Ridley Scott", listOf("Russell Crowe"))
        film("5", "Inception", 2010, listOf("Science Fiction", "Action"), "Christopher Nolan", listOf("Leonardo DiCaprio"))
        film("6", "Interstellar", 2014, listOf("Science Fiction", "Drama"), "Christopher Nolan", listOf("Matthew McConaughey"))
        film("7", "The Dark Knight", 2008, listOf("Action", "Crime"), "Christopher Nolan", listOf("Christian Bale"))
        film("8", "The Dark Knight Rises", 2012, listOf("Action", "Crime"), "Christopher Nolan", listOf("Christian Bale"))
        film("9", "Dunkirk", 2017, listOf("War", "Drama"), "Christopher Nolan")
        film("10", "Arrival", 2016, listOf("Science Fiction", "Drama"), "Denis Villeneuve", listOf("Amy Adams"))
        film("11", "Blade Runner 2049", 2017, listOf("Science Fiction"), "Denis Villeneuve", listOf("Ryan Gosling"))
        film("12", "Blade Runner", 1982, listOf("Science Fiction"), "Ridley Scott", listOf("Harrison Ford"))
        film("13", "Dune", 2021, listOf("Science Fiction", "Adventure"), "Denis Villeneuve", listOf("Timothée Chalamet"))
        film("14", "Dune", 1984, listOf("Science Fiction", "Adventure"), "David Lynch")
        film("15", "Amélie", 2001, listOf("Comedy", "Romance"), "Jean-Pierre Jeunet", listOf("Audrey Tautou"), original = "Le Fabuleux Destin d'Amélie Poulain")
        film("16", "Spirited Away", 2001, listOf("Animation", "Fantasy"), "Hayao Miyazaki", original = "Sen to Chihiro no Kamikakushi")
        film("17", "Parasite", 2019, listOf("Thriller", "Drama"), "Bong Joon-ho", original = "Gisaengchung")
        film("18", "Das Boot", 1981, listOf("War", "Drama"), "Wolfgang Petersen")
        film("19", "La La Land", 2016, listOf("Comedy", "Music", "Romance"), "Damien Chazelle", listOf("Ryan Gosling", "Emma Stone"))
        film("20", "The Godfather", 1972, listOf("Crime", "Drama"), "Francis Ford Coppola", listOf("Marlon Brando", "Al Pacino"))
        film("21", "The Godfather Part II", 1974, listOf("Crime", "Drama"), "Francis Ford Coppola", listOf("Al Pacino"))
        film("22", "Pulp Fiction", 1994, listOf("Crime", "Thriller"), "Quentin Tarantino", listOf("John Travolta"))
        film("23", "Jackie Brown", 1997, listOf("Crime", "Thriller"), "Quentin Tarantino")
        film("24", "Groundhog Day", 1993, listOf("Comedy", "Fantasy"), "Harold Ramis", listOf("Bill Murray"))
        film("25", "Ghostbusters", 1984, listOf("Comedy", "Fantasy"), "Ivan Reitman", listOf("Bill Murray"))
        film("26", "Lost in Translation", 2003, listOf("Drama", "Romance"), "Sofia Coppola", listOf("Bill Murray"))
        film("27", "The Matrix", 1999, listOf("Science Fiction", "Action"), "Lana Wachowski", listOf("Keanu Reeves"))
        film("28", "Seven Samurai", 1954, listOf("Action", "Drama"), "Akira Kurosawa", original = "Shichinin no Samurai")
        film("29", "Spider-Man: Into the Spider-Verse", 2018, listOf("Animation", "Action"), "Bob Persichetti")
        film("30", "Toy Story", 1995, listOf("Animation", "Family"), "John Lasseter", listOf("Tom Hanks"))
        film("31", "Forrest Gump", 1994, listOf("Drama", "Comedy"), "Robert Zemeckis", listOf("Tom Hanks"))
        film("32", "Cast Away", 2000, listOf("Drama", "Adventure"), "Robert Zemeckis", listOf("Tom Hanks"))
        film("33", "Mad Max: Fury Road", 2015, listOf("Action", "Adventure"), "George Miller", listOf("Tom Hardy"))
        film("34", "Casablanca", 1942, listOf("Drama", "Romance"), "Michael Curtiz", listOf("Humphrey Bogart"))
        film("35", "Vertigo", 1958, listOf("Thriller", "Mystery"), "Alfred Hitchcock", listOf("James Stewart"))
        film("36", "Psycho", 1960, listOf("Horror", "Thriller"), "Alfred Hitchcock", listOf("Anthony Perkins"))
        series("50", "Dark", 2017)
        series("51", "Money Heist", 2017, original = "La casa de papel")
        series("52", "Breaking Bad", 2008)
        library.addSource(source, root.toString())
        library.scan(source)
        library.refreshMetadata(provider, "en-US")
    }

    private fun name(entry: LibraryEntry) = (entry.item as? Movie)?.let { "${it.title} (${it.year})" } ?: entry.item.title

    private fun found(query: String) = library.smartSearch(query).results.map(::name)

    /** Each query and the work it must put first; every one is asked twice, and the answers must agree. */
    private val first = listOf(
        "heat" to "Heat (1995)",
        "HEAT" to "Heat (1995)",
        "  heat  " to "Heat (1995)",
        "alien" to "Alien (1979)",
        "aliens" to "Aliens (1986)",
        "dark knight" to "The Dark Knight (2008)",
        "the dark knight rises" to "The Dark Knight Rises (2012)",
        "dune" to "Dune (1984)",
        "dune 2021" to "Dune (2021)",
        "amelie" to "Amélie (2001)",
        "AMÉLIE" to "Amélie (2001)",
        "spider man" to "Spider-Man: Into the Spider-Verse (2018)",
        "blade runner" to "Blade Runner (1982)",
        "blade runner 2049" to "Blade Runner 2049 (2017)",
        "godfather" to "The Godfather (1972)",
        "godfather part ii" to "The Godfather Part II (1974)",
        "pulp" to "Pulp Fiction (1994)",
        "groundhog" to "Groundhog Day (1993)",
        "das boot" to "Das Boot (1981)",
        "boot" to "Das Boot (1981)",
        "toy story" to "Toy Story (1995)",
        "matrix" to "The Matrix (1999)",
        "casablanca" to "Casablanca (1942)",
        "vertigo" to "Vertigo (1958)",
        "mad max" to "Mad Max: Fury Road (2015)",
        "fury road" to "Mad Max: Fury Road (2015)",
        "la la" to "La La Land (2016)",
        "lost translation" to "Lost in Translation (2003)",
        "forrest" to "Forrest Gump (1994)",
        // One letter wrong, missing, added or two swapped, in a word of five letters or more.
        "gladiater" to "Gladiator (2000)",
        "incepton" to "Inception (2010)",
        "interstelar" to "Interstellar (2014)",
        "casablanka" to "Casablanca (1942)",
        "godfater" to "The Godfather (1972)",
        "pulp fcition" to "Pulp Fiction (1994)",
        "vertgo" to "Vertigo (1958)",
        "arrivla" to "Arrival (2016)",
        "dunkrik" to "Dunkirk (2017)",
        "groundhgo day" to "Groundhog Day (1993)",
        "gostbusters" to "Ghostbusters (1984)",
        "breakin bad" to "Breaking Bad",
        // Another name of the work, stored with its metadata.
        "le fabuleux destin" to "Amélie (2001)",
        "sen to chihiro" to "Spirited Away (2001)",
        "gisaengchung" to "Parasite (2019)",
        "shichinin no samurai" to "Seven Samurai (1954)",
        "casa de papel" to "Money Heist",
        "money heist" to "Money Heist",
        // A surname that is one person's in the library.
        "nolan" to "The Dark Knight (2008)",
        "villeneuve" to "Arrival (2016)",
        "tarantino" to "Jackie Brown (1997)",
        "hitchcock" to "Psycho (1960)",
        "miyazaki" to "Spirited Away (2001)",
        "scott" to "Alien (1979)",
        "murray" to "Ghostbusters (1984)",
        "hanks" to "Cast Away (2000)",
    )

    /** What is found by what it is about, whole, in any order. */
    private val all = listOf(
        "nolan movies" to setOf("Dunkirk (2017)", "Inception (2010)", "Interstellar (2014)", "The Dark Knight (2008)", "The Dark Knight Rises (2012)"),
        "movies with ryan gosling" to setOf("Blade Runner 2049 (2017)", "La La Land (2016)"),
        "90s comedies" to setOf("Groundhog Day (1993)", "Forrest Gump (1994)"),
        "animation" to setOf("Spirited Away (2001)", "Spider-Man: Into the Spider-Verse (2018)", "Toy Story (1995)"),
        "war movies" to setOf("Das Boot (1981)", "Dunkirk (2017)"),
        "tom hanks" to setOf("Cast Away (2000)", "Forrest Gump (1994)", "Toy Story (1995)"),
        // Two people share the surname Coppola: it is nobody's, so it finds nothing; their full names do.
        "coppola" to emptySet(),
        "sofia coppola" to setOf("Lost in Translation (2003)"),
        "zzzz" to emptySet(),
        "xyzzyx" to emptySet(),
    )

    @Test
    fun theFixedListOfQueriesPutsWhatItShouldFirst() {
        assertTrue(first.size + all.size >= 50, "at least fifty queries: ${first.size + all.size}")
        val wrong = first.mapNotNull { (query, expected) ->
            val answer = found(query)
            "$query: ${answer.take(3)}, expected $expected first".takeIf { answer.firstOrNull() != expected || found(query) != answer }
        } + all.mapNotNull { (query, expected) ->
            val answer = found(query)
            "$query: $answer, expected $expected".takeIf { answer.toSet() != expected }
        }
        assertEquals(emptyList(), wrong)
    }

    @Test
    fun aMistakeIsNeverAboveAnExactMatch() {
        // "alien" is a film and "aliens" begins with it: both as typed, in that order.
        assertEquals(listOf("Alien (1979)", "Aliens (1986)"), found("alien"))
        // A letter too many finds both Dunes, and a title typed whole stays above whatever one mistake finds: "dunes" is one letter
        // from "dune", and "dunkirk" is further than that from either.
        assertEquals(listOf("Dune (1984)", "Dune (2021)"), found("dunne"))
        val shows = found("dark")
        assertEquals("Dark", shows.first(), "a title typed whole is first; \"dark knight\" films, found by a word, follow: $shows")
    }

    @Test
    fun aWorkFoundByAnotherNameSaysWhichName() {
        val byOriginal = library.smartSearch("casa de papel")
        assertEquals("Original title: La casa de papel", byOriginal.foundBy[byOriginal.results.first().item.id])
        val byTitle = library.smartSearch("money heist")
        assertNull(byTitle.foundBy[byTitle.results.first().item.id], "found by its title, nothing to say")
        val byPerson = library.smartSearch("villeneuve")
        assertEquals("With Denis Villeneuve", byPerson.foundBy[byPerson.results.first().item.id])
        val byTypo = library.smartSearch("gladiater")
        assertNull(byTypo.foundBy[byTypo.results.first().item.id])
    }

    @Test
    fun aWorkOnThreeSourcesIsOneResult() = runTest {
        val other = Files.createTempDirectory("reflux-queries-b")
        val third = Files.createTempDirectory("reflux-queries-c")
        try {
            other.resolve("Heat.1995.1080p.BluRay.mkv").also { it.parent.createDirectories() }.writeBytes(ByteArray(8))
            third.resolve("Heat (1995) 2160p.mkv").also { it.parent.createDirectories() }.writeBytes(ByteArray(8))
            for (extra in listOf(other, third)) {
                val copy = LocalFolderSource(extra)
                library.addSource(copy, extra.toString())
                library.scan(copy)
            }
            library.refreshMetadata(provider, "en-US")
            assertEquals(listOf("Heat (1995)"), found("heat"))
            assertEquals(listOf("Heat (1995)"), library.search("heat").map(::name))
        } finally {
            other.toFile().deleteRecursively()
            third.toFile().deleteRecursively()
        }
    }
}
