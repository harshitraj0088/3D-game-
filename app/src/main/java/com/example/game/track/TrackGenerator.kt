package com.example.game.track

import androidx.compose.ui.graphics.Color
import com.example.engine.graphics.EnvironmentMeshFactory
import com.example.engine.graphics.Mesh3D
import com.example.engine.math.Vec3
import com.example.game.physics.TrafficCar

enum class TrackType(
    val id: String,
    val title: String,
    val subtitle: String,
    val difficulty: String,
    val skyTop: Color,
    val skyBottom: Color,
    val asphaltColor: Color
) {
    NEON_CITY(
        id = "neon_city",
        title = "Neon City Highway",
        subtitle = "High-speed night expressway with glowing billboards & traffic",
        difficulty = "Medium",
        skyTop = Color(0xFF0F172A),
        skyBottom = Color(0xFF312E81),
        asphaltColor = Color(0xFF1E1B4B)
    ),
    DESERT_CANYON(
        id = "desert_canyon",
        title = "Desert Canyon Sprint",
        subtitle = "Dusty red rock arches, ramps & high speed drift curves",
        difficulty = "Easy",
        skyTop = Color(0xFF7C2D12),
        skyBottom = Color(0xFFF97316),
        asphaltColor = Color(0xFF451A03)
    ),
    ARCTIC_PASS(
        id = "arctic_pass",
        title = "Arctic Summit Pass",
        subtitle = "Slippery icy mountain pass under aurora lights",
        difficulty = "Hard",
        skyTop = Color(0xFF0284C7),
        skyBottom = Color(0xFF38BDF8),
        asphaltColor = Color(0xFF0F172A)
    ),
    SUNSET_BLVD(
        id = "sunset_blvd",
        title = "Sunset Coast Boulevard",
        subtitle = "Ocean beachfront drive flanked by palm trees",
        difficulty = "Pro",
        skyTop = Color(0xFF881337),
        skyBottom = Color(0xFFE11D48),
        asphaltColor = Color(0xFF334155)
    )
}

data class TrackItem(
    val mesh: Mesh3D,
    val pos: Vec3,
    val radius: Float = 1.0f,
    val isCoin: Boolean = false,
    val isNitro: Boolean = false,
    val isBoostPad: Boolean = false,
    val isRamp: Boolean = false,
    var isCollected: Boolean = false
)

class GeneratedTrack(
    val trackType: TrackType,
    val roadTiles: List<Mesh3D>,
    val sceneryMeshes: List<Mesh3D>,
    val interactiveItems: MutableList<TrackItem>,
    val trafficCars: MutableList<TrafficCar>,
    val trackLength: Float = 400f
)

object TrackGenerator {

    fun generateTrack(type: TrackType): GeneratedTrack {
        val roadTiles = mutableListOf<Mesh3D>()
        val sceneryMeshes = mutableListOf<Mesh3D>()
        val items = mutableListOf<TrackItem>()
        val traffic = mutableListOf<TrafficCar>()

        val tileLength = 12f
        val numTiles = 35 // Total road length ~ 420m
        val roadWidth = 9.5f

        for (i in 0 until numTiles) {
            val zPos = i * tileLength
            val road = EnvironmentMeshFactory.createRoadTile(
                length = tileLength,
                width = roadWidth,
                asphaltColor = type.asphaltColor
            ).transform(Vec3(0f, 0f, zPos), 0f)

            roadTiles.add(road)

            // Spawn Environment Scenery along sides
            if (i % 2 == 0) {
                val sideX = roadWidth / 2f + 3.5f + (Math.random().toFloat() * 2f)
                val zOffset = zPos + (Math.random().toFloat() - 0.5f) * 4f

                when (type) {
                    TrackType.NEON_CITY -> {
                        val towerL = EnvironmentMeshFactory.createSkyscraper(
                            height = 14f + Math.random().toFloat() * 10f,
                            color = Color(0xFF1E1B4B)
                        ).transform(Vec3(-sideX - 4f, 0f, zOffset), 0f)
                        val towerR = EnvironmentMeshFactory.createSkyscraper(
                            height = 12f + Math.random().toFloat() * 12f,
                            color = Color(0xFF0F172A)
                        ).transform(Vec3(sideX + 4f, 0f, zOffset), 0f)
                        sceneryMeshes.add(towerL)
                        sceneryMeshes.add(towerR)
                    }
                    TrackType.DESERT_CANYON -> {
                        val cactusL = EnvironmentMeshFactory.createCactus().transform(Vec3(-sideX, 0f, zOffset), 0f)
                        val cactusR = EnvironmentMeshFactory.createCactus().transform(Vec3(sideX, 0f, zOffset), 0f)
                        sceneryMeshes.add(cactusL)
                        sceneryMeshes.add(cactusR)
                    }
                    TrackType.ARCTIC_PASS -> {
                        val treeL = EnvironmentMeshFactory.createPineTree().transform(Vec3(-sideX, 0f, zOffset), 0f)
                        val treeR = EnvironmentMeshFactory.createPineTree().transform(Vec3(sideX, 0f, zOffset), 0f)
                        sceneryMeshes.add(treeL)
                        sceneryMeshes.add(treeR)
                    }
                    TrackType.SUNSET_BLVD -> {
                        val palmL = EnvironmentMeshFactory.createPalmTree().transform(Vec3(-sideX, 0f, zOffset), 0f)
                        val palmR = EnvironmentMeshFactory.createPalmTree().transform(Vec3(sideX, 0f, zOffset), 0f)
                        sceneryMeshes.add(palmL)
                        sceneryMeshes.add(palmR)
                    }
                }
            }

            // Spawn Interactive Coins, Nitro, Boost Pads, Ramps
            if (i > 2 && i % 3 == 0) {
                val laneX = (Math.random().toFloat() - 0.5f) * (roadWidth - 2.5f)
                val itemZ = zPos + (Math.random().toFloat() - 0.5f) * 4f

                val randVal = Math.random()
                if (randVal < 0.5) {
                    // Coins
                    val coinMesh = EnvironmentMeshFactory.createCoin()
                    items.add(
                        TrackItem(
                            mesh = coinMesh,
                            pos = Vec3(laneX, 0f, itemZ),
                            radius = 1.2f,
                            isCoin = true
                        )
                    )
                } else if (randVal < 0.75) {
                    // Nitro
                    val nitroMesh = EnvironmentMeshFactory.createNitroBottle()
                    items.add(
                        TrackItem(
                            mesh = nitroMesh,
                            pos = Vec3(laneX, 0f, itemZ),
                            radius = 1.5f,
                            isNitro = true
                        )
                    )
                } else if (randVal < 0.9) {
                    // Boost Pad
                    val boostMesh = EnvironmentMeshFactory.createBoostPad()
                    items.add(
                        TrackItem(
                            mesh = boostMesh,
                            pos = Vec3(laneX, 0f, itemZ),
                            radius = 1.8f,
                            isBoostPad = true
                        )
                    )
                } else if (i % 6 == 0) {
                    // Ramp Jump!
                    val rampMesh = EnvironmentMeshFactory.createRamp()
                    items.add(
                        TrackItem(
                            mesh = rampMesh,
                            pos = Vec3(0f, 0f, itemZ),
                            radius = 2.2f,
                            isRamp = true
                        )
                    )
                }
            }
        }

        // Spawn Traffic Vehicles
        val trafficColors = listOf(
            Color(0xFF3B82F6), Color(0xFFEF4444), Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFF8B5CF6)
        )
        val lanes = listOf(-2.5f, 0f, 2.5f)

        for (t in 0..12) {
            val lane = lanes[t % lanes.size]
            val speed = 8f + Math.random().toFloat() * 6f
            val startZ = 40f + t * 28f + (Math.random().toFloat() * 10f)
            val trafficCar = TrafficCar(
                pos = Vec3(lane, 0f, startZ),
                speed = speed,
                laneX = lane,
                color = trafficColors[t % trafficColors.size]
            )
            traffic.add(trafficCar)
        }

        return GeneratedTrack(
            trackType = type,
            roadTiles = roadTiles,
            sceneryMeshes = sceneryMeshes,
            interactiveItems = items,
            trafficCars = traffic,
            trackLength = numTiles * tileLength
        )
    }
}
