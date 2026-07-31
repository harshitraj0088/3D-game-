package com.example.engine.math

class Mat4(val m: FloatArray = FloatArray(16)) {

    companion object {
        fun identity(): Mat4 {
            val res = Mat4()
            res.m[0] = 1f; res.m[5] = 1f; res.m[10] = 1f; res.m[15] = 1f
            return res
        }

        fun translation(tx: Float, ty: Float, tz: Float): Mat4 {
            val res = identity()
            res.m[12] = tx
            res.m[13] = ty
            res.m[14] = tz
            return res
        }

        fun scale(sx: Float, sy: Float, sz: Float): Mat4 {
            val res = identity()
            res.m[0] = sx
            res.m[5] = sy
            res.m[10] = sz
            return res
        }

        fun rotationY(angleRad: Float): Mat4 {
            val res = identity()
            val c = kotlin.math.cos(angleRad)
            val s = kotlin.math.sin(angleRad)
            res.m[0] = c;  res.m[2] = -s
            res.m[8] = s;  res.m[10] = c
            return res
        }

        fun perspective(fovDeg: Float, aspect: Float, near: Float, far: Float): Mat4 {
            val res = Mat4()
            val f = 1.0f / kotlin.math.tan(Math.toRadians(fovDeg.toDouble() / 2.0)).toFloat()
            val rangeRecip = 1.0f / (near - far)

            res.m[0] = f / aspect
            res.m[5] = f
            res.m[10] = (far + near) * rangeRecip
            res.m[11] = -1.0f
            res.m[14] = 2.0f * far * near * rangeRecip
            res.m[15] = 0.0f
            return res
        }

        fun lookAt(eye: Vec3, target: Vec3, up: Vec3): Mat4 {
            val zAxis = (eye - target).normalize()
            val xAxis = up.cross(zAxis).normalize()
            val yAxis = zAxis.cross(xAxis)

            val res = identity()
            res.m[0] = xAxis.x; res.m[4] = xAxis.y; res.m[8] = xAxis.z
            res.m[1] = yAxis.x; res.m[5] = yAxis.y; res.m[9] = yAxis.z
            res.m[2] = zAxis.x; res.m[6] = zAxis.y; res.m[10] = zAxis.z

            res.m[12] = -xAxis.dot(eye)
            res.m[13] = -yAxis.dot(eye)
            res.m[14] = -zAxis.dot(eye)
            return res
        }
    }

    operator fun times(v: Vec3): Vec3 {
        val x = v.x * m[0] + v.y * m[4] + v.z * m[8] + m[12]
        val y = v.x * m[1] + v.y * m[5] + v.z * m[9] + m[13]
        val z = v.x * m[2] + v.y * m[6] + v.z * m[10] + m[14]
        val w = v.x * m[3] + v.y * m[7] + v.z * m[11] + m[15]

        return if (w != 0f && w != 1f) {
            Vec3(x / w, y / w, z / w)
        } else {
            Vec3(x, y, z)
        }
    }
}
