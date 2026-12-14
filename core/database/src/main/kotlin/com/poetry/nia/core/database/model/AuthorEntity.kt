package com.poetry.nia.core.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.poetry.nia.core.model.Author

@Entity(tableName = "authors")
data class AuthorEntity(
    @PrimaryKey
    val name: String,
    val dynasty: String,
    val description: String,
)

fun AuthorEntity.asExternalModel(): Author = Author(
    name = name,
    dynasty = dynasty,
    description = description,
)
