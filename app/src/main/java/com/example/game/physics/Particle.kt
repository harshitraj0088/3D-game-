package com.example.game.physics

import androidx.compose.ui.graphics.Color
import com.example.engine.math.Vec3

data class Particle3D(
    var pos: Vec3,
    var vel: Vec3,
    val color: Color,
    val size: Float,
    val maxLife: Float,
    var life: Float = maxLife
) {
    val isDead: Boolean get() = life <= 0f

    fun update(dt: Float) {
        pos += vel * dt
        life -= dt
    }
}

class ParticleSystem3D {
    val particles = mutableListOf<Particle3D>()

    fun update(dt: Float) {
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.update(dt)
            if (p.isDead) {
                iterator.remove()
            }
        }
    }

    fun spawnSmoke(pos: Vec3) {
        particles.add(
            Particle3D(
                pos = pos + Vec3((Math.random().toFloat() - 0.5f) * 0.4f, 0.1f, (Math.random().toFloat() - 0.5f) * 0.4f),
                vel = Vec3((Math.random().toFloat() - 0.5f) * 0.8f, 0.5f + Math.random().toFloat() * 0.5f, -1f),
                color = Color(0x99CBD5E1),
                size = 0.35f + Math.random().toFloat() * 0.25f,
                maxLife = 0.5f
            )
        )
    }

    fun spawnNitroFlames(pos: Vec3) {
        for (i in 0..2) {
            particles.add(
                Particle3D(
                    pos = pos + Vec3((Math.random().toFloat() - 0.5f) * 0.2f, 0.2f, -0.2f),
                    vel = Vec3((Math.random().toFloat() - 0.5f) * 0.5f, 0.2f, -6f - Math.random().toFloat() * 4f),
                    color = if (Math.random() > 0.3) Color(0xFF00E5FF) else Color(0xFFFFD54F),
                    size = 0.25f,
                    maxLife = 0.35f
                )
            )
        }
    }

    fun spawnSparks(pos: Vec3) {
        for (i in 0..8) {
            particles.add(
                Particle3D(
                    pos = pos,
                    vel = Vec3((Math.random().toFloat() - 0.5f) * 4f, 1f + Math.random().toFloat() * 3f, (Math.random().toFloat() - 0.5f) * 4f),
                    color = Color(0xFFFFAB00),
                    size = 0.18f,
                    maxLife = 0.4f
                )
            )
        }
    }

    fun spawnCoinSparkles(pos: Vec3) {
        for (i in 0..10) {
            particles.add(
                Particle3D(
                    pos = pos,
                    vel = Vec3((Math.random().toFloat() - 0.5f) * 3f, 2f + Math.random().toFloat() * 2f, (Math.random().toFloat() - 0.5f) * 3f),
                    color = Color(0xFFFFD54F),
                    size = 0.2f,
                    maxLife = 0.6f
                )
            )
        }
    }
}
