package com.kms.pincock.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Group(
    val id: String,
    val name: String,
    val emoji: String,
    /** Illustration palette index for GroupBlob / GroupCover. */
    val seed: Int,
    val memberCount: Int,
    val status: GroupStatus,
    val unread: Int = 0,
    val nextSessionId: String? = null,
)

enum class GroupStatus { ACTIVE, CONFIRMED, IDLE }
