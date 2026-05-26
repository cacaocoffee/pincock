package com.kms.pincock.core.model

import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

/**
 * One round (차수) of a Session. 1차/2차/3차 …
 */
@Serializable
data class Stage(
    val id: String,
    val sessionId: String,
    val order: Int,
    val category: String,
    val emoji: String,
    val time: LocalTime? = null,
    val status: StageStatus,
    val placeIds: List<String>,
    val winningPlaceId: String? = null,
)

enum class StageStatus { EMPTY, VOTING, CONFIRMED }
