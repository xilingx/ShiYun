package com.poetry.nia.core.model

enum class PaperTheme(val displayName: String) {
    XUAN_WHITE("宣纸白"),
    ANTIQUE_YELLOW("复古黄"),
    BAMBOO_GREEN("青竹绿"),
    INK_NIGHT("墨韵夜"),
}

enum class AccentColorTheme(val displayName: String) {
    CINNABAR("朱砂红"),
    AZURE_INK("黛蓝青"),
    BAMBOO_JADE("竹影绿"),
    AUTUMN_GOLD("琥珀金"),
    PLUM_PURPLE("绛梅紫"),
    INK_CHARCOAL("松烟墨"),
}

enum class PoemFontStyle(val displayName: String) {
    SERIF("典雅宋体"),
    KAI("温润楷韵"),
    SYSTEM("清朗无衬线"),
}

data class ReadingPreferences(
    val showPinyin: Boolean = true,
    val paperTheme: PaperTheme = PaperTheme.XUAN_WHITE,
    val accentTheme: AccentColorTheme = AccentColorTheme.CINNABAR,
    val fontStyle: PoemFontStyle = PoemFontStyle.SERIF,
    val fontScale: Float = 1.0f,
    val isVerticalLayout: Boolean = false,
)
