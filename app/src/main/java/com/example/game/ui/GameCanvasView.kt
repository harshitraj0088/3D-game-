package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.engine.graphics.Camera3D
import com.example.engine.graphics.CarMeshFactory
import com.example.engine.graphics.Mesh3D
import com.example.engine.graphics.Renderer3D
import com.example.engine.math.Vec3
import com.example.engine.graphics.EnvironmentMeshFactory
import com.example.game.viewmodel.ALL_CAR_DEFS
import com.example.game.viewmodel.GameViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GameCanvasView(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val track = viewModel.activeTrack
    val carState = viewModel.physicsEngine.state
    val particleSystem = viewModel.particleSystem

    // Resolve Active Car Colors
    val carId = viewModel.selectedCarId.value
    val carDef = ALL_CAR_DEFS.firstOrNull { it.id == carId } ?: ALL_CAR_DEFS[0]
    val customization = viewModel.customizations.value[carId]

    val bodyColor = customization?.bodyColorHex?.let { try { Color(android.graphics.Color.parseColor(it)) } catch (_: Exception) { null } }
        ?: Color(android.graphics.Color.parseColor("#" + carDef.defaultBodyHex))

    val accentColor = customization?.accentColorHex?.let { try { Color(android.graphics.Color.parseColor(it)) } catch (_: Exception) { null } }
        ?: Color(android.graphics.Color.parseColor("#" + carDef.defaultAccentHex))

    // Calculate Smooth Camera Positioning behind player
    val camDistance = if (carState.isBoosting) 9.5f else 8.2f
    val camHeight = 3.6f
    val camTargetY = carState.pos.y + 1.1f

    val moveAngle = carState.headingRad
    val camEye = carState.pos + Vec3(
        x = -sin(moveAngle) * camDistance,
        y = camHeight,
        z = -cos(moveAngle) * camDistance
    )
    val camTarget = carState.pos + Vec3(
        x = sin(moveAngle) * 4f,
        y = camTargetY,
        z = cos(moveAngle) * 4f
    )

    val camera = Camera3D(
        eye = camEye,
        target = camTarget,
        fovDeg = if (carState.isBoosting) 72f else 62f
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val sceneMeshes = mutableListOf<Mesh3D>()

        if (track != null) {
            // Filter nearby road tiles for high performance
            for (road in track.roadTiles) {
                val polyCenterZ = road.polygons.firstOrNull()?.calculateCenter()?.z ?: 0f
                if (polyCenterZ > carState.pos.z - 30f && polyCenterZ < carState.pos.z + 180f) {
                    sceneMeshes.add(road)
                }
            }

            // Filter nearby scenery meshes
            for (scenery in track.sceneryMeshes) {
                val polyCenterZ = scenery.polygons.firstOrNull()?.calculateCenter()?.z ?: 0f
                if (polyCenterZ > carState.pos.z - 30f && polyCenterZ < carState.pos.z + 180f) {
                    sceneMeshes.add(scenery)
                }
            }

            // Interactive Items
            for (item in track.interactiveItems) {
                if (!item.isCollected && item.pos.z > carState.pos.z - 20f && item.pos.z < carState.pos.z + 160f) {
                    sceneMeshes.add(item.mesh.transform(item.pos, 0f))
                }
            }

            // Traffic Cars
            for (tc in track.trafficCars) {
                if (tc.pos.z > carState.pos.z - 25f && tc.pos.z < carState.pos.z + 160f) {
                    val trafficMesh = EnvironmentMeshFactory.createTrafficCar(tc.color)
                    sceneMeshes.add(trafficMesh.transform(tc.pos, 0f))
                }
            }
        }

        // Render Player 3D Car Model with Pitch, Roll, Yaw
        val playerCarMesh = CarMeshFactory.createCarMesh(
            carId = carDef.id,
            bodyColor = bodyColor,
            accentColor = accentColor,
            underglowColor = if (carState.isBoosting) Color(0xFF00E5FF) else Color(0x8000E5FF)
        )

        val transformedPlayerCar = playerCarMesh.transformFull(
            translation = carState.pos,
            rotationX = carState.pitchRad,
            rotationY = carState.headingRad + carState.driftAngleRad,
            rotationZ = carState.rollRad
        )
        sceneMeshes.add(transformedPlayerCar)

        // Render Particle Effects as small 3D cubes/voxels
        for (p in particleSystem.particles) {
            val particleMesh = Mesh3D.createBox(
                center = p.pos,
                size = Vec3(p.size, p.size, p.size),
                color = p.color,
                emissive = true
            )
            sceneMeshes.add(particleMesh)
        }

        // Skybox colors based on track selection
        val skyTop = track?.trackType?.skyTop ?: Color(0xFF0F172A)
        val skyBottom = track?.trackType?.skyBottom ?: Color(0xFF312E81)

        // Draw Full 3D Scene
        Renderer3D.renderScene(
            drawScope = this,
            camera = camera,
            meshes = sceneMeshes,
            skyGradientTop = skyTop,
            skyGradientBottom = skyBottom
        )
    }
}
