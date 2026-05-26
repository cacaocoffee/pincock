package com.kms.pincock.core.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val name: String,
    /** Avatar background palette seed (index into illustration palettes). */
    val avatarSeed: Int = 0,
)

enum class AuthProvider { KAKAO, NAVER, APPLE }
