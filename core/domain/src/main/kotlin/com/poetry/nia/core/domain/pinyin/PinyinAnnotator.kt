package com.poetry.nia.core.domain.pinyin

import android.content.Context
import com.poetry.nia.core.model.PinyinChar
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class PinyinDictPayload(
    val phrases: Map<String, List<String>> = emptyMap(),
    val chars: Map<String, String> = emptyMap(),
)

/**
 * Offline classical Chinese poetry Pinyin annotator.
 *
 * Uses a two-stage lookup inspired by classical poetry readers:
 * 1. Maximum forward matching against a curated classical polyphone phrase lexicon
 *    (e.g., 重阳 -> chóng yáng, 单于 -> chán yú, 将进酒 -> qiāng jìn jiǔ).
 * 2. Character-level tone-marked pinyin dictionary fallback.
 * 3. Punctuation & whitespace are preserved without pinyin annotations.
 */
@Singleton
class PinyinAnnotator internal constructor(
    private val loader: () -> Pair<Map<String, List<String>>, Map<String, String>>,
) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        loader = {
            try {
                val raw = context.assets.open(ASSET_PATH).bufferedReader().use { it.readText() }
                val payload = jsonParser.decodeFromString<PinyinDictPayload>(raw)
                payload.phrases to payload.chars
            } catch (_: Exception) {
                emptyMap<String, List<String>>() to emptyMap()
            }
        },
    )

    private val lexicon: Pair<Map<String, List<String>>, Map<String, String>> by lazy(loader)
    private val maxPhraseLen: Int by lazy {
        lexicon.first.keys.maxOfOrNull { it.length }?.coerceAtLeast(1) ?: 1
    }

    fun annotateLine(line: String): List<PinyinChar> {
        if (line.isEmpty()) return emptyList()
        val (phrases, chars) = lexicon
        val result = ArrayList<PinyinChar>(line.length)
        var i = 0
        val n = line.length

        while (i < n) {
            val ch = line[i]
            if (isPunctuationOrSpace(ch)) {
                result.add(PinyinChar(char = ch, pinyin = null, isPunctuation = true))
                i++
                continue
            }

            // Stage 1: longest phrase match for classical polyphones
            var matched = false
            val maxLen = minOf(maxPhraseLen, n - i)
            for (len in maxLen downTo 2) {
                val sub = line.substring(i, i + len)
                val syllables = phrases[sub]
                if (syllables != null && syllables.size == len) {
                    for (k in 0 until len) {
                        result.add(
                            PinyinChar(
                                char = sub[k],
                                pinyin = syllables[k],
                                isPunctuation = false,
                            ),
                        )
                    }
                    i += len
                    matched = true
                    break
                }
            }

            if (!matched) {
                // Stage 2: single-character dictionary lookup
                val py = chars[ch.toString()]
                result.add(
                    PinyinChar(
                        char = ch,
                        pinyin = py,
                        isPunctuation = py == null && !isCjk(ch),
                    ),
                )
                i++
            }
        }
        return result
    }

    fun annotateParagraphs(paragraphs: List<String>): List<List<PinyinChar>> =
        paragraphs.map { annotateLine(it) }

    companion object {
        private const val ASSET_PATH = "poetry_pinyin_dict.json"
        private val jsonParser = Json { ignoreUnknownKeys = true }

        private val PUNCTUATION_SET = setOf(
            '，', '。', '！', '？', '；', '：', '、', '（', '）', '《', '》',
            '“', '”', '‘', '’', '·', '—', '…', '【', '】', '「', '」',
            ',', '.', '!', '?', ';', ':', '(', ')', ' ', '\t', '-', '·',
        )

        fun isPunctuationOrSpace(ch: Char): Boolean = ch in PUNCTUATION_SET || ch.isWhitespace()

        fun isCjk(ch: Char): Boolean {
            val code = ch.code
            return (code in 0x4E00..0x9FFF) || (code in 0x3400..0x4DBF)
        }

        fun fromMaps(
            phrases: Map<String, List<String>>,
            chars: Map<String, String>,
        ): PinyinAnnotator = PinyinAnnotator { phrases to chars }
    }
}
