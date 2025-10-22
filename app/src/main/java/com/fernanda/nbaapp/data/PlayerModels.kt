package com.fernanda.nbaapp.data

import com.google.gson.annotations.SerializedName

data class PlayersResponse(
    @SerializedName("data")
    val data: List<Player>,
    @SerializedName("meta")
    val meta: MetaData
)

data class SinglePlayerResponse(
    @SerializedName("data")
    val data: Player
)
data class Player(
    @SerializedName("id")
    val id: Int,
    @SerializedName("first_name")
    val firstName: String?,
    @SerializedName("last_name")
    val lastName: String?,
    @SerializedName("team")
    val team: PlayerTeam?,
    @SerializedName("position")
    val position: String? = null,
    @SerializedName("height_feet")
    val heightFeet: Int? = null,
    @SerializedName("height_inches")
    val heightInches: Int? = null,
    @SerializedName("weight_pounds")
    val weightPounds: Int? = null
)

data class PlayerTeam(
    @SerializedName("id")
    val id: Int,
    @SerializedName("full_name")
    val fullName: String
)