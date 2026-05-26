package com.kms.pincock.core.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

@Serializable
data class Session(
    val id: String,
    val groupId: String,
    val title: String,
    val emoji: String,
    val date: LocalDate,
    val startTime: LocalTime? = null,
    val status: SessionStatus,
    val attendeeCount: Int,
    val totalMembers: Int,
    val stageIds: List<String>,
)

enum class SessionStatus { PLANNING, VOTING, CONFIRMED, COMPLETED }
