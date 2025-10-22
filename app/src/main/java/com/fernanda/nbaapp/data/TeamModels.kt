package com.fernanda.nbaapp.data

import com.google.gson.annotations.SerializedName

data class TeamsResponse(
    @SerializedName("data")
    val data: List<Team>,
    @SerializedName("meta")
    val meta: MetaData
)

data class Team(
    @SerializedName("id")
    val id: Int,
    @SerializedName("full_name")
    val fullName: String,
    @SerializedName("abbreviation")
    val abbreviation: String,
    @SerializedName("city")
    val city: String,
    @SerializedName("conference")
    val conference: String
)