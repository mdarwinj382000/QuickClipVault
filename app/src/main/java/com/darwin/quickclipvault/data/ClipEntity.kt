package com.darwin.quickclipvault.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ClipTag(val label: String) {
    LINK("Link"),
    NOTE("Note"),
    CODE("Code");

    companion object {
        fun fromLabel(raw: String): ClipTag =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) } ?: NOTE
    }
}

@Entity(tableName = "clips")
data class ClipEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val content: String,
    val tag: String = ClipTag.NOTE.label,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
