package com.example.engine.graphics

import androidx.compose.ui.graphics.Color
import com.example.engine.math.Vec3

data class Vertex3D(
    val pos: Vec3,
    val color: Color? = null
)

data class Polygon3D(
    val vertices: List<Vec3>,
    val baseColor: Color,
    val isDoubleSided: Boolean = false,
    val emissive: Boolean = false, // Lights / glowing headlights
    val showEdges: Boolean = true
) {
    fun calculateNormal(): Vec3 {
        if (vertices.size < 3) return Vec3(0f, 1f, 0f)
        val v0 = vertices[0]
        val v1 = vertices[1]
        val v2 = vertices[2]
        return (v1 - v0).cross(v2 - v0).normalize()
    }

    fun calculateCenter(): Vec3 {
        var sum = Vec3(0f, 0f, 0f)
        for (v in vertices) {
            sum += v
        }
        return sum / vertices.size.toFloat()
    }
}
