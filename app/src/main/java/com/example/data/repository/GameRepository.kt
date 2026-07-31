package com.example.data.repository

import com.example.data.dao.GameDao
import com.example.data.entity.CarCustomizationEntity
import com.example.data.entity.PlayerProfileEntity
import com.example.data.entity.TrackRecordEntity
import kotlinx.coroutines.flow.Flow

class GameRepository(private val gameDao: GameDao) {

    val playerProfile: Flow<PlayerProfileEntity?> = gameDao.getPlayerProfile()
    val allCarCustomizations: Flow<List<CarCustomizationEntity>> = gameDao.getAllCarCustomizations()
    val allTrackRecords: Flow<List<TrackRecordEntity>> = gameDao.getAllTrackRecords()

    suspend fun savePlayerProfile(profile: PlayerProfileEntity) {
        gameDao.savePlayerProfile(profile)
    }

    suspend fun saveCarCustomization(customization: CarCustomizationEntity) {
        gameDao.saveCarCustomization(customization)
    }

    suspend fun saveTrackRecord(record: TrackRecordEntity) {
        gameDao.saveTrackRecord(record)
    }

    suspend fun addCoins(amount: Int, currentProfile: PlayerProfileEntity?) {
        val profile = currentProfile ?: PlayerProfileEntity()
        val updated = profile.copy(
            coins = profile.coins + amount,
            totalCoinsCollected = profile.totalCoinsCollected + amount
        )
        gameDao.savePlayerProfile(updated)
    }

    suspend fun unlockCar(carId: String, currentProfile: PlayerProfileEntity?) {
        val profile = currentProfile ?: PlayerProfileEntity()
        val currentIds = profile.unlockedCarIds.split(",").filter { it.isNotBlank() }.toSet()
        if (!currentIds.contains(carId)) {
            val newIds = (currentIds + carId).joinToString(",")
            val updated = profile.copy(unlockedCarIds = newIds, activeCarId = carId)
            gameDao.savePlayerProfile(updated)
        }
    }
}
