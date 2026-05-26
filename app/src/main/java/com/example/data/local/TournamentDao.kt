package com.example.data.local

import androidx.room.*
import com.example.data.model.Team
import com.example.data.model.Tournament
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY lastModified DESC")
    fun getAllTournaments(): Flow<List<Tournament>>

    @Query("SELECT COUNT(*) FROM tournaments")
    suspend fun getTournamentsCount(): Int

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournamentById(id: Long): Tournament?

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    fun getTournamentByIdFlow(id: Long): Flow<Tournament?>

    @Query("SELECT * FROM teams WHERE tournamentId = :tournamentId")
    fun getTeamsForTournamentFlow(tournamentId: Long): Flow<List<Team>>

    @Query("SELECT * FROM teams WHERE tournamentId = :tournamentId")
    suspend fun getTeamsForTournament(tournamentId: Long): List<Team>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: Tournament): Long

    @Update
    suspend fun updateTournament(tournament: Tournament)

    @Delete
    suspend fun deleteTournament(tournament: Tournament)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeam(team: Team): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeams(teams: List<Team>)

    @Update
    suspend fun updateTeam(team: Team)

    @Delete
    suspend fun deleteTeam(team: Team)

    @Query("DELETE FROM teams WHERE id = :teamId")
    suspend fun deleteTeamById(teamId: Long)

    @Query("DELETE FROM teams WHERE tournamentId = :tournamentId")
    suspend fun clearTeamsForTournament(tournamentId: Long)
}
