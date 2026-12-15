package com.poetry.nia.core.model

data class Poem(
    val id: Long,
    val title: String,
    val author: String,
    val dynasty: String,
    val category: String,
    val paragraphs: List<String>,
    val tags: List<String> = emptyList(),
    val rhythmic: String = "",
    val isFeatured: Boolean = false,
) {
    /** Short preview of the first 1-2 lines for list cards */
    val previewLine: String
        get() = paragraphs.firstOrNull().orEmpty()

    /** Display label such as "唐 · 李白" */
    val dynastyAndAuthor: String
        get() = if (dynasty.isNotBlank()) "$dynasty · $author" else author

    /** Single-character seal text for the cinnabar stamp */
    val sealText: String
        get() = when {
            dynasty.startsWith("唐") -> "唐"
            dynasty.startsWith("宋") -> "宋"
            dynasty.startsWith("明") -> "明"
            dynasty.startsWith("清") -> "清"
            dynasty.startsWith("元") -> "元"
            dynasty.startsWith("汉") -> "汉"
            dynasty.startsWith("魏晋") -> "晋"
            dynasty.startsWith("隋") -> "隋"
            dynasty.startsWith("辽") -> "金"
            dynasty.startsWith("五代") -> "五"
            dynasty.startsWith("先秦") -> "秦"
            dynasty.isNotBlank() -> dynasty.take(1)
            else -> "诗"
        }
}

data class PoemWithBookmark(
    val poem: Poem,
    val isBookmarked: Boolean,
)

data class PoemDetail(
    val poem: Poem,
    val authorInfo: Author?,
    val isBookmarked: Boolean,
)
