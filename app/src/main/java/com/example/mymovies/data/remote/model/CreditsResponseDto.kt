package com.example.mymovies.data.remote.model

import com.squareup.moshi.Json

data class CreditsResponseDto(
    val cast: List<CastMemberDto>?,
    val crew: List<CrewMemberDto>?
)

data class CastMemberDto(
    val id: Long?,
    val name: String?,
    val character: String?
)

data class CrewMemberDto(
    val id: Long?,
    val name: String?,
    val job: String?,
    @Json(name = "department")
    val department: String?
)

