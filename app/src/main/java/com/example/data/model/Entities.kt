package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "tournaments")
data class Tournament(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val dateText: String, // e.g., "Grand Finals | Day 3" or "Week 1 Day 2"
    val backgroundUri: String? = null, // Custom background image URI chosen by user
    val primaryColorHex: String = "#FF007F", // Neon Pink default
    val lastModified: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "teams",
    foreignKeys = [
        ForeignKey(
            entity = Tournament::class,
            parentColumns = ["id"],
            childColumns = ["tournamentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["tournamentId"])]
)
data class Team(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val tournamentId: Long,
    val name: String,
    val matchesPlayed: Int = 0,
    val booyahCount: Int = 0,
    val placementPoints: Int = 0,
    val killPoints: Int = 0,
    val logoUriString: String? = null, // Custom logo gallery image URI
    val logoPresetIndex: Int = 0, // Out-of-the-box esports vector preset icon index
    val manualRank: Int? = null // For custom manual layout reordering
) {
    val totalPoints: Int
        get() = placementPoints + killPoints
}
