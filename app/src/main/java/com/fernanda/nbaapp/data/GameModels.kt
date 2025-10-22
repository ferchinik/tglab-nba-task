package com.fernanda.nbaapp.data

import com.google.gson.annotations.SerializedName

data class MetaData(
    @SerializedName("next_page")
    val nextPage: Int?
)

data class GamesResponse(
    @SerializedName("data")
    val data: List<Game>,
    @SerializedName("meta")
    val meta: MetaData
)

data class Game(
    @SerializedName("id")
    val id: Int,
    @SerializedName("home_team")
    val homeTeam: GameTeam,
    @SerializedName("visitor_team")
    val visitorTeam: GameTeam,
    @SerializedName("home_team_score")
    val homeTeamScore: Int,
    @SerializedName("visitor_team_score")
    val visitorTeamScore: Int
)

data class GameTeam(
    @SerializedName("id")
    val id: Int,
    @SerializedName("full_name")
    val fullName: String
)