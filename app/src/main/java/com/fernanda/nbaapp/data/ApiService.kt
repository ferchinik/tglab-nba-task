package com.fernanda.nbaapp.data

import retrofit2.http.GET
import retrofit2.http.Path // Importe o @Path
import retrofit2.http.Query

interface ApiService {
    @GET("teams")
    suspend fun getAllTeams(): TeamsResponse

    @GET("games")
    suspend fun getGamesForTeam(
        @Query("team_ids[]") teamId: Int,
        @Query("page") page: Int
    ): GamesResponse

    @GET("players")
    suspend fun searchPlayers(
        @Query("search") playerName: String
    ): PlayersResponse

    @GET("players/{id}")
    suspend fun getPlayerById(
        @Path("id") playerId: Int
    ): SinglePlayerResponse
}