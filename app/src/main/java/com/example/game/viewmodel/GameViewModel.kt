package com.example.game.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.entity.CarCustomizationEntity
import com.example.data.entity.PlayerProfileEntity
import com.example.data.entity.TrackRecordEntity
import com.example.data.repository.GameRepository
import com.example.engine.graphics.CarMeshFactory
import com.example.engine.graphics.EnvironmentMeshFactory
import com.example.engine.graphics.Mesh3D
import com.example.engine.math.Vec3
import com.example.game.audio.SoundManager
import com.example.game.physics.CarPhysicsEngine
import com.example.game.physics.ParticleSystem3D
import com.example.game.track.GeneratedTrack
import com.example.game.track.TrackGenerator
import com.example.game.track.TrackType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class GameScreenState {
    MAIN_MENU,
    GARAGE,
    TRACK_SELECT,
    PLAYING,
    PAUSED,
    GAME_OVER,
    VICTORY
}

data class CarDef(
    val id: String,
    val name: String,
    val category: String,
    val price: Int,
    val defaultBodyHex: String,
    val defaultAccentHex: String,
    val baseSpeed: Float,
    val baseHandling: Float,
    val baseNitro: Float,
    val baseAccel: Float
)

val ALL_CAR_DEFS = listOf(
    CarDef("sports_coupe", "Apex GT", "Sports Coupe", 0, "FFE53935", "FFFFD54F", 22f, 2.2f, 100f, 14f),
    CarDef("muscle_roadster", "V8 Bandit", "Muscle Roadster", 800, "FF0F172A", "FFF59E0B", 25f, 1.8f, 110f, 16f),
    CarDef("cyber_hypercar", "Neon Pulse", "Cyber Hypercar", 1800, "FF0284C7", "FF00E5FF", 29f, 2.6f, 140f, 18f),
    CarDef("offroad_buggy", "Dune Crusher", "Offroad Buggy", 1200, "FF166534", "FF86EFAC", 23f, 2.8f, 120f, 15f),
    CarDef("formula_racer", "Monaco F1", "Formula Racer", 3000, "FFDC2626", "FFF8FAFC", 33f, 3.2f, 150f, 22f),
    CarDef("heavy_truck", "Titan Brawler", "Heavy Truck", 1500, "FF7C2D12", "FFCBD5E1", 24f, 1.6f, 100f, 12f)
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository
    val soundManager = SoundManager(application)

    private val _screenState = MutableStateFlow(GameScreenState.MAIN_MENU)
    val screenState: StateFlow<GameScreenState> = _screenState.asStateFlow()

    private val _playerProfile = MutableStateFlow<PlayerProfileEntity?>(null)
    val playerProfile: StateFlow<PlayerProfileEntity?> = _playerProfile.asStateFlow()

    private val _customizations = MutableStateFlow<Map<String, CarCustomizationEntity>>(emptyMap())
    val customizations: StateFlow<Map<String, CarCustomizationEntity>> = _customizations.asStateFlow()

    private val _selectedCarId = MutableStateFlow("sports_coupe")
    val selectedCarId: StateFlow<String> = _selectedCarId.asStateFlow()

    private val _selectedTrack = MutableStateFlow(TrackType.NEON_CITY)
    val selectedTrack: StateFlow<TrackType> = _selectedTrack.asStateFlow()

    // Active Physics Engine & Track
    var physicsEngine = CarPhysicsEngine()
    var particleSystem = ParticleSystem3D()
    var activeTrack: GeneratedTrack? = null

    // Gameplay Stats
    var coinsCollectedInRace = 0
    var raceTimeSeconds = 60f
    var lapProgressFraction = 0f
    var totalScore = 0
    var isScreenShake = false
    var screenShakeIntensity = 0f

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GameRepository(database.gameDao())

        viewModelScope.launch {
            repository.playerProfile.collect { profile ->
                if (profile == null) {
                    repository.savePlayerProfile(PlayerProfileEntity())
                } else {
                    _playerProfile.value = profile
                    _selectedCarId.value = profile.activeCarId
                    soundManager.isEnabled = profile.soundEnabled
                }
            }
        }

        viewModelScope.launch {
            repository.allCarCustomizations.collect { list ->
                _customizations.value = list.associateBy { it.carId }
            }
        }
    }

    fun navigateTo(state: GameScreenState) {
        _screenState.value = state
    }

    fun selectCar(carId: String) {
        _selectedCarId.value = carId
        viewModelScope.launch {
            _playerProfile.value?.let { profile ->
                repository.savePlayerProfile(profile.copy(activeCarId = carId))
            }
        }
    }

    fun selectTrack(track: TrackType) {
        _selectedTrack.value = track
    }

    fun toggleSound() {
        val current = soundManager.isEnabled
        viewModelScope.launch {
            _playerProfile.value?.let { profile ->
                val updated = profile.copy(soundEnabled = !current)
                repository.savePlayerProfile(updated)
            }
        }
    }

    fun buyCar(car: CarDef) {
        val profile = _playerProfile.value ?: return
        if (profile.coins >= car.price) {
            viewModelScope.launch {
                repository.addCoins(-car.price, profile)
                repository.unlockCar(car.id, profile)
                selectCar(car.id)
            }
        }
    }

    fun updateCarPaint(carId: String, bodyColorHex: String, accentColorHex: String) {
        viewModelScope.launch {
            val existing = _customizations.value[carId] ?: CarCustomizationEntity(carId, bodyColorHex, accentColorHex, "#00E5FF")
            val updated = existing.copy(bodyColorHex = bodyColorHex, accentColorHex = accentColorHex)
            repository.saveCarCustomization(updated)
        }
    }

    fun startRace() {
        val carDef = ALL_CAR_DEFS.firstOrNull { it.id == _selectedCarId.value } ?: ALL_CAR_DEFS[0]
        val cust = _customizations.value[carDef.id]

        val speed = carDef.baseSpeed + (cust?.topSpeedLevel ?: 1) * 1.5f
        val accel = carDef.baseAccel + (cust?.accelerationLevel ?: 1) * 1.2f
        val handling = carDef.baseHandling + (cust?.handlingLevel ?: 1) * 0.2f

        physicsEngine = CarPhysicsEngine(
            baseTopSpeed = speed,
            acceleration = accel,
            turnSpeed = handling
        )
        particleSystem = ParticleSystem3D()

        // Generate Track
        activeTrack = TrackGenerator.generateTrack(_selectedTrack.value)

        coinsCollectedInRace = 0
        raceTimeSeconds = 60f
        lapProgressFraction = 0f
        totalScore = 0

        _screenState.value = GameScreenState.PLAYING
    }

    fun updateGameLoop(dt: Float, throttle: Float, brakeDrift: Float, steering: Float, nitro: Boolean) {
        if (_screenState.value != GameScreenState.PLAYING) return

        val track = activeTrack ?: return

        // Update Physics
        physicsEngine.update(dt, throttle, brakeDrift, steering, nitro, particleSystem)
        particleSystem.update(dt)

        val playerPos = physicsEngine.state.pos

        // Track Lap Progress & Timer
        raceTimeSeconds -= dt
        if (raceTimeSeconds <= 0f) {
            raceTimeSeconds = 0f
            finishRace(victory = false)
            return
        }

        lapProgressFraction = (playerPos.z / track.trackLength).coerceIn(0f, 1f)
        if (lapProgressFraction >= 0.98f) {
            finishRace(victory = true)
            return
        }

        // Screen Shake decay
        if (screenShakeIntensity > 0f) {
            screenShakeIntensity = (screenShakeIntensity - dt * 3f).coerceAtLeast(0f)
            isScreenShake = screenShakeIntensity > 0f
        }

        // Check Items Collisions (Coins, Nitro, Boost Pads, Ramps)
        val iterator = track.interactiveItems.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next()
            if (item.isCollected) continue

            val distZ = Math.abs(item.pos.z - playerPos.z)
            val distX = Math.abs(item.pos.x - playerPos.x)

            if (distZ < item.radius && distX < item.radius) {
                if (item.isCoin) {
                    item.isCollected = true
                    coinsCollectedInRace += 25
                    totalScore += 250
                    soundManager.playCoinSound()
                    particleSystem.spawnCoinSparkles(item.pos)
                } else if (item.isNitro) {
                    item.isCollected = true
                    physicsEngine.state.nitroAmount = (physicsEngine.state.nitroAmount + 40f).coerceAtMost(100f)
                    soundManager.playNitroSound()
                } else if (item.isBoostPad) {
                    physicsEngine.state.speed = physicsEngine.baseTopSpeed * 1.6f
                    physicsEngine.state.isBoosting = true
                    soundManager.playNitroSound()
                } else if (item.isRamp) {
                    physicsEngine.launchRampJump(10f)
                    soundManager.playCheckpointSound()
                }
            }
        }

        // Update Traffic Cars & Collisions
        for (tc in track.trafficCars) {
            tc.update(dt, playerPos.z, track.trackLength)

            val distZ = Math.abs(tc.pos.z - playerPos.z)
            val distX = Math.abs(tc.pos.x - playerPos.x)

            if (distZ < 2.8f && distX < 1.6f) {
                // Crash Collision!
                physicsEngine.state.speed *= 0.4f
                screenShakeIntensity = 1.0f
                isScreenShake = true
                soundManager.playCrashSound()
                particleSystem.spawnSparks(playerPos + Vec3(0f, 0.5f, 1.0f))
            }
        }
    }

    private fun finishRace(victory: Boolean) {
        val totalEarned = coinsCollectedInRace + (physicsEngine.state.totalDriftScore / 10) + if (victory) 300 else 50
        totalScore += physicsEngine.state.totalDriftScore + (raceTimeSeconds * 100).toInt()

        viewModelScope.launch {
            repository.addCoins(totalEarned, _playerProfile.value)
            repository.saveTrackRecord(
                TrackRecordEntity(
                    trackId = _selectedTrack.value.id,
                    highScore = totalScore,
                    starsEarned = if (victory) 3 else 1
                )
            )
        }

        _screenState.value = if (victory) GameScreenState.VICTORY else GameScreenState.GAME_OVER
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}
