package com.example.data.repository

import com.example.data.local.TournamentDao
import com.example.data.model.Team
import com.example.data.model.Tournament
import kotlinx.coroutines.flow.Flow

class TournamentRepository(private val dao: TournamentDao) {

    val allTournaments: Flow<List<Tournament>> = dao.getAllTournaments()

    suspend fun getTournamentsCount(): Int {
        return dao.getTournamentsCount()
    }

    fun getTournamentFlow(id: Long): Flow<Tournament?> {
        return dao.getTournamentByIdFlow(id)
    }

    suspend fun getTournament(id: Long): Tournament? {
        return dao.getTournamentById(id)
    }

    fun getTeamsFlow(tournamentId: Long): Flow<List<Team>> {
        return dao.getTeamsForTournamentFlow(tournamentId)
    }

    suspend fun getTeams(tournamentId: Long): List<Team> {
        return dao.getTeamsForTournament(tournamentId)
    }

    suspend fun saveTournament(tournament: Tournament): Long {
        return if (tournament.id == 0L) {
            dao.insertTournament(tournament)
        } else {
            dao.updateTournament(tournament)
            tournament.id
        }
    }

    suspend fun deleteTournament(tournament: Tournament) {
        dao.deleteTournament(tournament)
    }

    suspend fun saveTeam(team: Team): Long {
        return if (team.id == 0L) {
            dao.insertTeam(team)
        } else {
            dao.updateTeam(team)
            team.id
        }
    }

    suspend fun saveTeams(teams: List<Team>) {
        dao.insertTeams(teams)
    }

    suspend fun deleteTeam(team: Team) {
        dao.deleteTeam(team)
    }

    suspend fun deleteTeamById(teamId: Long) {
        dao.deleteTeamById(teamId)
    }

    suspend fun clearTeams(tournamentId: Long) {
        dao.clearTeamsForTournament(tournamentId)
    }
}
