package com.poetry.nia.core.domain.pinyin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PinyinAnnotatorTest {

    private val annotator = PinyinAnnotator.fromMaps(
        phrases = mapOf(
            "重阳" to listOf("chóng", "yáng"),
            "将进酒" to listOf("qiāng", "jìn", "jiǔ"),
            "单于" to listOf("chán", "yú"),
        ),
        chars = mapOf(
            "重" to "zhòng",
            "阳" to "yáng",
            "将" to "jiāng",
            "进" to "jìn",
            "酒" to "jiǔ",
            "床" to "chuáng",
            "前" to "qián",
            "明" to "míng",
            "月" to "yuè",
            "光" to "guāng",
            "独" to "dú",
            "在" to "zài",
            "异" to "yì",
            "乡" to "xiāng",
        ),
    )

    @Test
    fun annotatesStandardPoemLineAndSkipsPunctuation() {
        val tokens = annotator.annotateLine("床前明月光，")
        assertEquals(6, tokens.size)
        assertEquals("chuáng", tokens[0].pinyin)
        assertEquals("qián", tokens[1].pinyin)
        assertEquals("míng", tokens[2].pinyin)
        assertEquals("yuè", tokens[3].pinyin)
        assertEquals("guāng", tokens[4].pinyin)
        assertNull(tokens[5].pinyin)
        assertTrue(tokens[5].isPunctuation)
    }

    @Test
    fun prefersClassicalPolyphonePhrasesOverSingleCharFallback() {
        val tokens = annotator.annotateLine("重阳将进酒")
        assertEquals(
            listOf("chóng", "yáng", "qiāng", "jìn", "jiǔ"),
            tokens.map { it.pinyin },
        )
    }

    @Test
    fun handlesEmptyInputGracefully() {
        assertTrue(annotator.annotateLine("").isEmpty())
    }
}
