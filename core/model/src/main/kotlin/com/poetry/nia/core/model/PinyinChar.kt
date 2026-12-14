package com.poetry.nia.core.model

/**
 * A single character annotated with optional tone-marked pinyin for Ruby layout rendering.
 */
data class PinyinChar(
    val char: Char,
    val pinyin: String? = null,
    val isPunctuation: Boolean = false,
)
