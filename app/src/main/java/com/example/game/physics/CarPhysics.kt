package com.example.game.physics

import com.example.engine.math.Vec3
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class CarPhysicsState(
    var pos: Vec3 = Vec3(0f, 0f, 0f),
    var speed: Float = 0f, // current forward speed
    var headingRad: Float = 0f, // Yaw angle
    var pitchRad: Float = 0f, // Ramps / Jumps
    var rollRad: Float = 0f, // Body tilt in sharp turns
    var driftAngleRad: Float = 0f, // Angle relative to movement
    var isDrifting: Boolean = false,
    var nitroAmount: Float = 100f, // 0..100
    var isBoosting: Boolean = false,
    var isAirborne: Boolean = false,
    var vertVel: Float = 0f, // Gravity / airtime vertical velocity
    var totalDriftScore: Int = 0,
    var currentDriftScore: Int = 0,
    var currentDriftMultiplier: Float = 1.0f
) {
    val speedKmh: Int get() = (speed * 12f).toInt()
}

class CarPhysicsEngine(
    val baseTopSpeed: Float = 22f,
    val acceleration: Float = 14f,
    val brakePower: Float = 24f,
    val turnSpeed: Float = 2.2f,
    val driftGrip: Float = 0.88f
) {
    val state = CarPhysicsState()

    fun update(
        dt: Float,
        throttleInput: Float, // 0..1
        brakeDriftInput: Float, // 0..1
        steeringInput: Float, // -1 (left) .. +1 (right)
        nitroInput: Boolean,
        particleSystem: ParticleSystem3D
    ) {
        // Nitro Boost handling
        val maxSpeed = if (nitroInput && state.nitroAmount > 5f) {
            state.isBoosting = true
            state.nitroAmount = (state.nitroAmount - dt * 25f).coerceAtLeast(0f)
            baseTopSpeed * 1.55f
        } else {
            state.isBoosting = false
            if (state.nitroAmount < 100f) {
                state.nitroAmount = (state.nitroAmount + dt * 4f).coerceAtMost(100f)
            }
            baseTopSpeed
        }

        // Acceleration & Braking
        if (state.isBoosting) {
            state.speed = (state.speed + acceleration * 2.2f * dt).coerceAtMost(maxSpeed)
        } else if (throttleInput > 0f) {
            state.speed = (state.speed + acceleration * throttleInput * dt).coerceAtMost(maxSpeed)
        } else if (brakeDriftInput > 0f) {
            state.speed = (state.speed - brakePower * brakeDriftInput * dt).coerceAtLeast(0f)
        } else {
            // Natural friction drag
            state.speed = (state.speed - 3.5f * dt).coerceAtLeast(0f)
        }

        // Turning & Drift Logic
        if (state.speed > 2f) {
            val steerAmt = steeringInput * turnSpeed * dt * (1.2f - (state.speed / maxSpeed) * 0.4f)
            state.headingRad -= steerAmt

            // Drift Trigger Condition: High speed + sharp steer + handbrake/brake held
            val dynamicDriftCheck = brakeDriftInput > 0.3f && abs(steeringInput) > 0.4f && state.speed > 8f
            if (dynamicDriftCheck) {
                state.isDrifting = true
                state.driftAngleRad = (state.driftAngleRad - steeringInput * 1.5f * dt).coerceIn(-0.85f, 0.85f)
                state.currentDriftMultiplier = (state.currentDriftMultiplier + dt * 0.8f).coerceAtMost(5.0f)
                val addScore = (abs(state.driftAngleRad) * 400f * state.currentDriftMultiplier * dt).toInt()
                state.currentDriftScore += addScore

                // Spawn smoke particles at rear tire positions
                val rearLeft = state.pos + Vec3(-0.8f, 0.2f, -1.1f).rotateY(state.headingRad)
                val rearRight = state.pos + Vec3(0.8f, 0.2f, -1.1f).rotateY(state.headingRad)
                particleSystem.spawnSmoke(rearLeft)
                particleSystem.spawnSmoke(rearRight)

            } else if (state.isDrifting) {
                // Recovering from drift
                state.driftAngleRad *= driftGrip
                if (abs(state.driftAngleRad) < 0.05f) {
                    state.isDrifting = false
                    state.totalDriftScore += state.currentDriftScore
                    state.currentDriftScore = 0
                    state.currentDriftMultiplier = 1.0f
                }
            } else {
                state.driftAngleRad *= 0.8f
            }

            // Body Roll in turns
            state.rollRad = (-steeringInput * 0.15f * (state.speed / baseTopSpeed)).coerceIn(-0.25f, 0.25f)
        } else {
            state.isDrifting = false
            state.rollRad = 0f
        }

        // Particle generation for Nitro Boost
        if (state.isBoosting) {
            val exhaustPos = state.pos + Vec3(0f, 0.3f, -1.8f).rotateY(state.headingRad)
            particleSystem.spawnNitroFlames(exhaustPos)
        }

        // Movement Vector calculation (combining Heading + Drift angle)
        val moveAngle = state.headingRad + state.driftAngleRad
        val dx = sin(moveAngle) * state.speed * dt
        val dz = cos(moveAngle) * state.speed * dt

        state.pos += Vec3(dx, 0f, dz)

        // Ramps / Gravity Jump Airtime
        if (state.isAirborne) {
            state.pos += Vec3(0f, state.vertVel * dt, 0f)
            state.vertVel -= 18f * dt // Gravity acceleration
            state.pitchRad = (state.pitchRad + dt * 0.8f).coerceAtMost(0.3f)

            if (state.pos.y <= 0f) {
                // Landed on ground!
                state.pos = Vec3(state.pos.x, 0f, state.pos.z)
                state.isAirborne = false
                state.vertVel = 0f
                state.pitchRad = 0f
            }
        }
    }

    fun launchRampJump(upwardVelocity: Float = 8f) {
        if (!state.isAirborne) {
            state.isAirborne = true
            state.vertVel = upwardVelocity
            state.pitchRad = -0.2f
        }
    }
}
