package com.codtrack.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RevisionItemDto(
    val id: Int,
    @SerializedName("problem_id") val problemId: Int,
    @SerializedName("problem_title") val problemTitle: String,
    @SerializedName("problem_topic") val problemTopic: String,
    @SerializedName("problem_difficulty") val problemDifficulty: String,
    @SerializedName("revision_date") val revisionDate: String,
    val completed: Boolean
)

data class RevisionTodayDto(
    val total: Int,
    val completed: Int,
    val revisions: List<RevisionItemDto>
)
