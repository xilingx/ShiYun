package com.poetry.nia.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.poetry.nia.core.model.Poem

@Entity(
    tableName = "poems",
    indices = [
        Index(value = ["dynasty"]),
        Index(value = ["category"]),
        Index(value = ["author"]),
        Index(value = ["title"]),
        Index(value = ["is_featured"]),
    ],
)
data class PoemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val author: String,
    val dynasty: String,
    val category: String,
    val content: String,
    val tags: String,
    val rhythmic: String,
    @ColumnInfo(name = "is_featured")
    val isFeatured: Int,
)

fun PoemEntity.asExternalModel(): Poem = Poem(
    id = id,
    title = title,
    author = author,
    dynasty = dynasty,
    category = category,
    paragraphs = content.split("\n").filter { it.isNotBlank() },
    tags = tags.split(",").map { it.trim() }.filter { it.isNotBlank() },
    rhythmic = rhythmic,
    isFeatured = isFeatured == 1,
)
