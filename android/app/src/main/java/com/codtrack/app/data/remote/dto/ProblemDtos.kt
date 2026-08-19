package com.codtrack.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProblemListItemDto(
    val id: Int,
    val title: String,
    val difficulty: String, // Easy, Medium, Hard
    val topic: String,
    val solved: Boolean,
    val bookmarked: Boolean
)

data class UserProblemStatusDto(
    val solved: Boolean,
    val bookmarked: Boolean,
    val notes: String,
    @SerializedName("last_attempted") val lastAttempted: String?,
    @SerializedName("solved_at") val solvedAt: String?
)

data class ProblemDetailDto(
    val id: Int,
    val title: String,
    val difficulty: String,
    val topic: String,
    val description: String,
    val link: String?,
    @SerializedName("user_status") val userStatus: UserProblemStatusDto?,
    @SerializedName("revision_schedule") val revisionSchedule: List<RevisionItemDto>
)

data class NotesUpdateRequest(
    val notes: String
)

data class MessageResponse(
    val message: String
)

data class BookmarkResponse(
    val bookmarked: Boolean
)
