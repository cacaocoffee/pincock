package com.kms.pincock.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Place(
    val id: String,
    val stageId: String,
    val name: String,
    val tag: String,
    val emoji: String,
    val seed: Int,
    val proposedBy: String,
    val kakaoUrl: String? = null,
    val upvotes: Int = 0,
    val downvotes: Int = 0,
)
