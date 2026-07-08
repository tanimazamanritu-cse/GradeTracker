package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Ignore

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val mark: Int
) {
    @Ignore
    private val _mark: Int = mark

    val grade: String
        get() = when {
            _mark >= 80 -> "A"
            _mark >= 65 -> "B"
            _mark >= 50 -> "C"
            else -> "F"
        }
}
