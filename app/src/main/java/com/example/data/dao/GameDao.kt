package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.entity.CarCustomizationEntity
import com.example.data.entity.PlayerProfileEntity
import com.example.data.entity.TrackRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun getPlayerProfile(): Flow<PlayerProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlayerProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM car_customization WHERE carId = :carId")
    fun getCarCustomization(carId: String): Flow<CarCustomizationEntity?>

    @Query("SELECT * FROM car_customization")
    fun getAllCarCustomizations(): Flow<List<CarCustomizationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCarCustomization(customization: CarCustomizationEntity)

    @Query("SELECT * FROM track_records WHERE trackId = :trackId")
    fun getTrackRecord(trackId: String): Flow<TrackRecordEntity?>

    @Query("SELECT * FROM track_records")
    fun getAllTrackRecords(): Flow<List<TrackRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTrackRecord(record: TrackRecordEntity)
}
