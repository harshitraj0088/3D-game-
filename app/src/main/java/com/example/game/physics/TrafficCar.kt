package com.example.game.physics

import androidx.compose.ui.graphics.Color
import com.example.engine.math.Vec3

data class TrafficCar(
    var pos: Vec3,
    val speed: Float,
    val laneX: Float,
    val color: Color,
    val isBus: Boolean = false
) {
    fun update(dt: Float, playerZ: Float, trackLength: Float) {
        pos += Vec3(0f, 0f, speed * dt)

        // Wrap around track relative to player
        if (pos.z < playerZ - 25f) {
            pos = Vec3(laneX, pos.y, playerZ + 120f + Math.random().toFloat() * 60f)
        }
    }
}
