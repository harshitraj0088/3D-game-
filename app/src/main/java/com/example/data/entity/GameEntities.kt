package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 500,
    val activeCarId: String = "sports_coupe",
    val unlockedCarIds: String = "sports_coupe", // Comma-separated IDs
    val totalRacesPlayed: Int = 0,
    val totalDriftDistance: Float = 0f,
    val totalCoinsCollected: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val tiltControls: Boolean = false
)

@Entity(tableName = "car_customization")
data class CarCustomizationEntity(
    @PrimaryKey val carId: String,
    val bodyColorHex: String,
    val accentColorHex: String,
    val underglowColorHex: String,
    val topSpeedLevel: Int = 1,
    val accelerationLevel: Int = 1,
    val handlingLevel: Int = 1,
    val nitroLevel: Int = 1
)

@Entity(tableName = "track_records")
data class TrackRecordEntity(
    @PrimaryKey val trackId: String,
    val bestLapTimeMs: Long = 0L,
    val highScore: Int = 0,
    val starsEarned: Int = 0
)
