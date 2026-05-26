package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Team
import com.example.data.model.Tournament
import com.example.data.repository.TournamentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ScoreboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TournamentRepository
    val allTournaments: StateFlow<List<Tournament>>

    private val _currentTournamentId = MutableStateFlow<Long?>(null)
    val currentTournamentId: StateFlow<Long?> = _currentTournamentId.asStateFlow()

    val currentTournament: StateFlow<Tournament?> = _currentTournamentId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else repository.getTournamentFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentTeams: StateFlow<List<Team>> = _currentTournamentId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else repository.getTeamsFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TournamentRepository(database.tournamentDao)
        allTournaments = repository.allTournaments
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Pre-populate if database is totally empty
        viewModelScope.launch {
            val count = repository.getTournamentsCount()
            if (count == 0) {
                prepopulateDefaultProject()
            } else {
                // Wait for the first actual non-empty list of tournaments from our flow
                allTournaments.filter { it.isNotEmpty() }.firstOrNull()?.let { tournaments ->
                    _currentTournamentId.value = tournaments.first().id
                }
            }
        }
    }

    fun selectTournament(id: Long) {
        _currentTournamentId.value = id
    }

    fun createNewTournament(title: String, dateText: String, primaryColorHex: String = "#FF005F") {
        viewModelScope.launch {
            val tournament = Tournament(
                title = title,
                dateText = dateText,
                primaryColorHex = primaryColorHex,
                lastModified = System.currentTimeMillis()
            )
            val newId = repository.saveTournament(tournament)
            
            // Prefill with 6 default empty teams to start custom editing easily
            val defaultTeams = listOf(
                Team(tournamentId = newId, name = "Viper Esports", matchesPlayed = 1, booyahCount = 1, placementPoints = 12, killPoints = 9, logoPresetIndex = 0),
                Team(tournamentId = newId, name = "Alpha Wolves", matchesPlayed = 1, booyahCount = 0, placementPoints = 9, killPoints = 6, logoPresetIndex = 1),
                Team(tournamentId = newId, name = "Cyber Ronin", matchesPlayed = 1, booyahCount = 0, placementPoints = 8, killPoints = 5, logoPresetIndex = 2),
                Team(tournamentId = newId, name = "Lightning Clan", matchesPlayed = 1, booyahCount = 0, placementPoints = 7, killPoints = 4, logoPresetIndex = 3),
                Team(tournamentId = newId, name = "Phoenix Fire", matchesPlayed = 1, booyahCount = 0, placementPoints = 6, killPoints = 3, logoPresetIndex = 4),
                Team(tournamentId = newId, name = "Shadow Clan", matchesPlayed = 1, booyahCount = 0, placementPoints = 5, killPoints = 2, logoPresetIndex = 5)
            )
            repository.saveTeams(defaultTeams)
            _currentTournamentId.value = newId
        }
    }

    fun deleteTournament(tournament: Tournament) {
        viewModelScope.launch {
            repository.deleteTournament(tournament)
            if (_currentTournamentId.value == tournament.id) {
                // Return fallback: select another, or set null
                val remaining = allTournaments.value.filter { it.id != tournament.id }
                if (remaining.isNotEmpty()) {
                    _currentTournamentId.value = remaining.first().id
                } else {
                    _currentTournamentId.value = null
                }
            }
        }
    }

    fun updateTournamentTitleAndDate(title: String, dateText: String, primaryColorHex: String, bgUri: String?) {
        val current = currentTournament.value ?: return
        viewModelScope.launch {
            val updated = current.copy(
                title = title,
                dateText = dateText,
                primaryColorHex = primaryColorHex,
                backgroundUri = bgUri,
                lastModified = System.currentTimeMillis()
            )
            repository.saveTournament(updated)
        }
    }

    fun addOrUpdateTeam(
        id: Long = 0L,
        name: String,
        matchesPlayed: Int,
        booyahCount: Int,
        placementPoints: Int,
        killPoints: Int,
        logoPresetIndex: Int,
        logoUriString: String?,
        manualRank: Int? = null
    ) {
        val tId = _currentTournamentId.value ?: return
        viewModelScope.launch {
            val team = Team(
                id = id,
                tournamentId = tId,
                name = name,
                matchesPlayed = matchesPlayed,
                booyahCount = booyahCount,
                placementPoints = placementPoints,
                killPoints = killPoints,
                logoPresetIndex = logoPresetIndex,
                logoUriString = logoUriString,
                manualRank = manualRank
            )
            repository.saveTeam(team)
            touchTournamentTimestamp()
        }
    }

    fun deleteTeam(team: Team) {
        viewModelScope.launch {
            repository.deleteTeam(team)
            touchTournamentTimestamp()
        }
    }

    fun resetTournamentPoints() {
        val tId = _currentTournamentId.value ?: return
        viewModelScope.launch {
            val teams = repository.getTeams(tId)
            val updatedTeams = teams.map {
                it.copy(
                    matchesPlayed = 0,
                    booyahCount = 0,
                    placementPoints = 0,
                    killPoints = 0,
                    manualRank = null
                )
            }
            repository.saveTeams(updatedTeams)
            touchTournamentTimestamp()
        }
    }

    fun swapTeamSortOrder(teamA: Team, teamB: Team) {
        // Swap manual rank offsets to satisfy "manual drag and reorder" intent
        viewModelScope.launch {
            val currentRankA = teamA.manualRank ?: 0
            val currentRankB = teamB.manualRank ?: 0
            
            // Set contrasting explicit manual ranks
            val tA = teamA.copy(manualRank = if (currentRankB == 0) 1 else currentRankB)
            val tB = teamB.copy(manualRank = if (currentRankA == 0) 2 else currentRankA)
            
            repository.saveTeam(tA)
            repository.saveTeam(tB)
            touchTournamentTimestamp()
        }
    }

    fun reorderTeamRankManual(team: Team, direction: Int) {
        // direction -1 = Move Up in placement list (higher manual rank or swap points)
        // direction 1 = Move Down in placement list
        // Let's resolve ordering based on point hierarchies or explicitly assign consecutive manual ranks index swap!
        viewModelScope.launch {
            val teamsFlowList = currentTeams.value.sortedWith(
                compareByDescending<Team> { it.totalPoints }
                    .thenByDescending { it.booyahCount }
                    .thenByDescending { it.killPoints }
            )
            val index = teamsFlowList.indexOfFirst { it.id == team.id }
            if (index == -1) return@launch
            
            val targetIndex = index + direction
            if (targetIndex in 0..teamsFlowList.lastIndex) {
                val otherTeam = teamsFlowList[targetIndex]
                
                // Swap stats or swap manual ranks. Swap stats makes auto sorting robust, swap manualRanks forces rank drawing override.
                // Swapping stats is incredibly clean if they want manual ordering, but swapping manual ranking offsets is also awesome.
                // Let's implement a manualRank override list for all of them!
                // We assign sequence numbers 1..N to all teams based on current list, then swap indices, and resave!
                val reorderedList = teamsFlowList.toMutableList()
                reorderedList.removeAt(index)
                reorderedList.add(targetIndex, team)
                
                val updatedOrdered = reorderedList.mapIndexed { rankIdx, t ->
                    t.copy(manualRank = rankIdx + 1)
                }
                repository.saveTeams(updatedOrdered)
                touchTournamentTimestamp()
            }
        }
    }

    fun autoRankAllTeamsByStats() {
        viewModelScope.launch {
            val tId = _currentTournamentId.value ?: return@launch
            val teams = repository.getTeams(tId)
            val sorted = teams.sortedWith(
                compareByDescending<Team> { it.totalPoints }
                    .thenByDescending { it.booyahCount }
                    .thenByDescending { it.killPoints }
            )
            val updated = sorted.mapIndexed { index, team ->
                team.copy(manualRank = index + 1)
            }
            repository.saveTeams(updated)
            touchTournamentTimestamp()
        }
    }

    fun clearAllManualRanks() {
        viewModelScope.launch {
            val tId = _currentTournamentId.value ?: return@launch
            val teams = repository.getTeams(tId)
            val updated = teams.map {
                it.copy(manualRank = null)
            }
            repository.saveTeams(updated)
            touchTournamentTimestamp()
        }
    }

    private suspend fun touchTournamentTimestamp() {
        currentTournament.value?.let {
            repository.saveTournament(it.copy(lastModified = System.currentTimeMillis()))
        }
    }

    private suspend fun prepopulateDefaultProject() {
        val defaultTournament = Tournament(
            title = "FFWS Grand Finals",
            dateText = "Championship | Day 3",
            primaryColorHex = "#FF005F",
            lastModified = System.currentTimeMillis()
        )
        val tId = repository.saveTournament(defaultTournament)

        // 12 professional tournament teams
        val initialTeams = listOf(
            Team(tournamentId = tId, name = "Viper Squad", matchesPlayed = 6, booyahCount = 2, placementPoints = 64, killPoints = 48, logoPresetIndex = 0),
            Team(tournamentId = tId, name = "Alpha Wolves", matchesPlayed = 6, booyahCount = 1, placementPoints = 52, killPoints = 42, logoPresetIndex = 1),
            Team(tournamentId = tId, name = "Cyber Ronin", matchesPlayed = 6, booyahCount = 1, placementPoints = 44, killPoints = 39, logoPresetIndex = 2),
            Team(tournamentId = tId, name = "Lightning Clan", matchesPlayed = 6, booyahCount = 1, placementPoints = 38, killPoints = 32, logoPresetIndex = 3),
            Team(tournamentId = tId, name = "Phoenix Fire", matchesPlayed = 6, booyahCount = 1, placementPoints = 36, killPoints = 28, logoPresetIndex = 4),
            Team(tournamentId = tId, name = "Shadow Assassins", matchesPlayed = 6, booyahCount = 0, placementPoints = 30, killPoints = 26, logoPresetIndex = 5),
            Team(tournamentId = tId, name = "Glacier Sea", matchesPlayed = 6, booyahCount = 0, placementPoints = 24, killPoints = 22, logoPresetIndex = 6),
            Team(tournamentId = tId, name = "Team Champion", matchesPlayed = 6, booyahCount = 0, placementPoints = 18, killPoints = 25, logoPresetIndex = 7),
            Team(tournamentId = tId, name = "Apex Racers", matchesPlayed = 6, booyahCount = 0, placementPoints = 16, killPoints = 18, logoPresetIndex = 8),
            Team(tournamentId = tId, name = "Pulse Esports", matchesPlayed = 6, booyahCount = 0, placementPoints = 12, killPoints = 15, logoPresetIndex = 9),
            Team(tournamentId = tId, name = "Aero Strike", matchesPlayed = 6, booyahCount = 0, placementPoints = 10, killPoints = 11, logoPresetIndex = 10),
            Team(tournamentId = tId, name = "Sentry Squad", matchesPlayed = 6, booyahCount = 0, placementPoints = 8, killPoints = 9, logoPresetIndex = 11)
        )
        repository.saveTeams(initialTeams)
        _currentTournamentId.value = tId
    }
}
