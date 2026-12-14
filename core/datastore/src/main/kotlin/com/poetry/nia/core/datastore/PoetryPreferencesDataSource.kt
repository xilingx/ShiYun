package com.poetry.nia.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.poetry.nia.core.model.AccentColorTheme
import com.poetry.nia.core.model.PaperTheme
import com.poetry.nia.core.model.PoemFontStyle
import com.poetry.nia.core.model.ReadingPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.readingPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "reading_preferences",
)

@Singleton
class PoetryPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val SHOW_PINYIN = booleanPreferencesKey("show_pinyin")
        val PAPER_THEME = stringPreferencesKey("paper_theme")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val IS_VERTICAL = booleanPreferencesKey("is_vertical_layout")
    }

    val readingPreferences: Flow<ReadingPreferences> = dataStore.data.map { prefs ->
        ReadingPreferences(
            showPinyin = prefs[Keys.SHOW_PINYIN] ?: true,
            paperTheme = prefs[Keys.PAPER_THEME]?.let { name ->
                PaperTheme.entries.firstOrNull { it.name == name }
            } ?: PaperTheme.XUAN_WHITE,
            accentTheme = prefs[Keys.ACCENT_THEME]?.let { name ->
                AccentColorTheme.entries.firstOrNull { it.name == name }
            } ?: AccentColorTheme.CINNABAR,
            fontStyle = prefs[Keys.FONT_STYLE]?.let { name ->
                PoemFontStyle.entries.firstOrNull { it.name == name }
            } ?: PoemFontStyle.SERIF,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.8f, 1.5f),
            isVerticalLayout = prefs[Keys.IS_VERTICAL] ?: false,
        )
    }

    suspend fun setShowPinyin(show: Boolean) {
        dataStore.edit { it[Keys.SHOW_PINYIN] = show }
    }

    suspend fun setPaperTheme(theme: PaperTheme) {
        dataStore.edit { it[Keys.PAPER_THEME] = theme.name }
    }

    suspend fun setAccentTheme(accent: AccentColorTheme) {
        dataStore.edit { it[Keys.ACCENT_THEME] = accent.name }
    }

    suspend fun setFontStyle(fontStyle: PoemFontStyle) {
        dataStore.edit { it[Keys.FONT_STYLE] = fontStyle.name }
    }

    suspend fun setFontScale(scale: Float) {
        dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.8f, 1.5f) }
    }

    suspend fun setVerticalLayout(vertical: Boolean) {
        dataStore.edit { it[Keys.IS_VERTICAL] = vertical }
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.readingPrefsDataStore
}
