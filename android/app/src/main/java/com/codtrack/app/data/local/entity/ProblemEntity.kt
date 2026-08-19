package com.codtrack.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "problems_cache")
data class ProblemEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val difficulty: String,
    val topic: String,
    val solved: Boolean,
    val bookmarked: Boolean
)
