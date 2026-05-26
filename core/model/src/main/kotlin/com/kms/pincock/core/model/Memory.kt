package com.kms.pincock.core.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

/**
 * A completed session, stored as a viewable archive card.
 */
@Serializable
data class Memory(
    val id: String,
    val sessionId: String,
    val groupId: String,
    val groupName: String,
    val groupSeed: Int,
    val date: LocalDate,
    val time: LocalTime,
    val placeName: String,
    val placeEmoji: String,
    val placeSeed: Int,
    val attendeeCount: Int,
    val photoCount: Int,
    val note: String,
    /** 1..5 stars */
    val moodRating: Int,
)
