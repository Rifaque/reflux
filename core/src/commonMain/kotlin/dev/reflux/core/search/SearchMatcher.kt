package dev.reflux.core.search

import dev.reflux.core.identify.TitleText
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaKind

/** Something that can be found by search. */
data class SearchDocument(
    val id: MediaId,
    val kind: MediaKind,
    val title: String,
    val year: Int? = null,
    /** Alternative titles (original-language titles, show title for an episode). */
    val aliases: List<String> = emptyList(),
    /**
     * What each of [aliases] is, in words, for saying by what a work was found: "Original title", "Also known as". Parallel to
     * [aliases], shorter or empty where none is said (an episode's show title: the card says its show already).
     */
    val aliasNotes: List<String?> = emptyList(),
) {
    /** The comparison key of the title and of each alias, with its words: made once, for every search of a kept document. */
    internal val keys: List<Pair<String, List<String>>> by lazy {
        (listOf(title) + aliases).map { name -> TitleText.key(name).let { key -> key to key.split(' ').filter { it.isNotEmpty() } } }
    }
    internal val sortKey: String by lazy { TitleText.sortKey(title) }
}

/**
 * One find. [via] is the name it matched, 0 for the title and n for the n-th of the document's aliases; [typo] says that a word
 * of the query was one mistake away from the word it matched. Typos rank after everything found as typed.
 */
data class SearchHit(val document: SearchDocument, val score: Int, val via: Int = 0, val typo: Boolean = false) {
    /** What the work was found by when it was not its title ("Original title: Dark"), else null. */
    val foundBy: String?
        get() = if (via <= 0) null else document.aliasNotes.getOrNull(via - 1)?.let { note -> "$note: ${document.aliases[via - 1]}" }
}

/**
 * Deterministic title search: accent-, case-, and punctuation-insensitive, prefix-matching, and ranked.
 *
 * Every query word must match a title word by prefix or match the year. Exact titles rank above prefixes,
 * prefixes above in-order matches, and works above episodes. A word of five letters or more that matches nothing
 * as typed also matches a word one mistake away (a letter wrong, missing, added or swapped; the first one right):
 * what is found that way comes after everything found as typed, never among it. Natural-language search builds on this later.
 */
object SearchMatcher {
    /** The shortest word that is forgiven a mistake: shorter ones are too near to too many others. */
    const val MIN_TYPO_LENGTH = 5

    fun search(query: String, documents: Iterable<SearchDocument>, limit: Int = 50): List<SearchHit> {
        val queryKey = TitleText.key(query)
        val queryTokens = queryKey.split(' ').filter { it.isNotEmpty() }
        if (queryTokens.isEmpty()) return emptyList()
        return documents
            .mapNotNull { doc -> score(doc, queryKey, queryTokens) }
            .sortedWith(
                compareBy<SearchHit> { it.typo }
                    .thenByDescending { it.score }
                    .thenBy { it.document.sortKey }
                    .thenBy { it.document.year ?: Int.MAX_VALUE }
                    .thenBy { it.document.id.value },
            )
            .take(limit)
    }

    private fun score(doc: SearchDocument, queryKey: String, queryTokens: List<String>): SearchHit? {
        val kindBonus = when (doc.kind) {
            MediaKind.MOVIE, MediaKind.SHOW -> 10
            MediaKind.SEASON -> 5
            MediaKind.EPISODE -> 0
        }
        var best: SearchHit? = null
        for ((index, key) in doc.keys.withIndex()) {
            val (titleKey, words) = key
            val asTyped = scoreTitle(titleKey, words, doc.year, queryKey, queryTokens, forgiving = false)
            val found = asTyped?.let { SearchHit(doc, it - (if (index > 0) 5 else 0) + kindBonus, index, typo = false) }
                ?: if (queryTokens.any { it.length >= MIN_TYPO_LENGTH }) {
                    scoreTitle(titleKey, words, doc.year, queryKey, queryTokens, forgiving = true)
                        ?.let { SearchHit(doc, it - (if (index > 0) 5 else 0) + kindBonus, index, typo = true) }
                } else null
            if (found != null && (best == null || (best.typo && !found.typo) || (best.typo == found.typo && found.score > best.score))) best = found
        }
        return best
    }

    private fun scoreTitle(titleKey: String, titleTokens: List<String>, year: Int?, queryKey: String, queryTokens: List<String>, forgiving: Boolean): Int? {
        val yearText = year?.toString()
        var yearMatched = false
        val positions = mutableListOf<Int>()
        for (token in queryTokens) {
            var position = titleTokens.indexOfFirst { it.startsWith(token) }
            if (position < 0 && forgiving) position = titleTokens.indexOfFirst { nearPrefix(token, it) }
            when {
                position >= 0 -> positions += position
                token == yearText -> yearMatched = true
                else -> return null
            }
        }
        val yearBonus = if (yearMatched) 5 else 0
        val base = when {
            titleKey == queryKey -> 100
            titleKey.startsWith(queryKey) -> 80
            positions.isNotEmpty() && positions == positions.sorted() && positions.first() == 0 -> 70
            positions == positions.sorted() -> 60
            else -> 40
        }
        return base + yearBonus
    }

    /** Whether [word] begins with [token] but for one mistake, so that typing on would be right. */
    internal fun nearPrefix(token: String, word: String): Boolean {
        val n = token.length
        if (n < MIN_TYPO_LENGTH || word.isEmpty() || word[0] != token[0]) return false
        for (m in n - 1..n + 1) if (word.length >= m && oneMistake(token, word, m)) return true
        return false
    }

    /** Whether [a] and the first [m] letters of [b] differ by one letter wrong, one missing, one added, or two neighbours swapped. */
    private fun oneMistake(a: String, b: String, m: Int): Boolean {
        val n = a.length
        var i = 0
        val common = minOf(n, m)
        while (i < common && a[i] == b[i]) i++
        if (i == common) return n != m // one more or one fewer letter at the end
        return when {
            n == m -> same(a, i + 1, b, i + 1, n) || (i + 1 < n && a[i] == b[i + 1] && a[i + 1] == b[i] && same(a, i + 2, b, i + 2, n))
            n == m + 1 -> same(a, i + 1, b, i, n)
            else -> same(a, i, b, i + 1, n) // n == m - 1
        }
    }

    /** Whether a[from until aEnd] equals b starting at bFrom, for as long as a does. */
    private fun same(a: String, aFrom: Int, b: String, bFrom: Int, aEnd: Int): Boolean {
        var j = 0
        while (aFrom + j < aEnd) {
            if (a[aFrom + j] != b[bFrom + j]) return false
            j++
        }
        return true
    }
}
