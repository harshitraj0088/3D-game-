package com.example.engine.graphics

import androidx.compose.ui.graphics.Color
import com.example.engine.math.Vec3

class Mesh3D(val polygons: MutableList<Polygon3D> = mutableListOf()) {

    fun transform(translation: Vec3, rotationY: Float, scale: Float = 1f): Mesh3D {
        val result = Mesh3D()
        for (poly in polygons) {
            val newVerts = poly.vertices.map { v ->
                val scaled = v * scale
                val rotated = scaled.rotateY(rotationY)
                rotated + translation
            }
            result.polygons.add(poly.copy(vertices = newVerts))
        }
        return result
    }

    fun transformFull(translation: Vec3, rotationX: Float, rotationY: Float, rotationZ: Float, scale: Float = 1f): Mesh3D {
        val result = Mesh3D()
        for (poly in polygons) {
            val newVerts = poly.vertices.map { v ->
                var curr = v * scale
                if (rotationZ != 0f) curr = curr.rotateZ(rotationZ)
                if (rotationX != 0f) curr = curr.rotateX(rotationX)
                if (rotationY != 0f) curr = curr.rotateY(rotationY)
                curr + translation
            }
            result.polygons.add(poly.copy(vertices = newVerts))
        }
        return result
    }

    companion object {
        // Helper to construct a 3D box/cuboid mesh
        fun createBox(
            center: Vec3,
            size: Vec3,
            color: Color,
            topColor: Color = color,
            sideColor: Color = color,
            emissive: Boolean = false
        ): Mesh3D {
            val mesh = Mesh3D()
            val hx = size.x / 2f
            val hy = size.y / 2f
            val hz = size.z / 2f

            val p000 = center + Vec3(-hx, -hy, -hz)
            val p100 = center + Vec3(hx, -hy, -hz)
            val p110 = center + Vec3(hx, hy, -hz)
            val p010 = center + Vec3(-hx, hy, -hz)

            val p001 = center + Vec3(-hx, -hy, hz)
            val p101 = center + Vec3(hx, -hy, hz)
            val p111 = center + Vec3(hx, hy, hz)
            val p011 = center + Vec3(-hx, hy, hz)

            // Front (+Z)
            mesh.polygons.add(Polygon3D(listOf(p001, p101, p111, p011), sideColor, emissive = emissive))
            // Back (-Z)
            mesh.polygons.add(Polygon3D(listOf(p100, p000, p010, p110), sideColor, emissive = emissive))
            // Top (+Y)
            mesh.polygons.add(Polygon3D(listOf(p011, p111, p110, p010), topColor, emissive = emissive))
            // Bottom (-Y)
            mesh.polygons.add(Polygon3D(listOf(p000, p100, p101, p001), sideColor, emissive = emissive))
            // Left (-X)
            mesh.polygons.add(Polygon3D(listOf(p000, p001, p011, p010), sideColor, emissive = emissive))
            // Right (+X)
            mesh.polygons.add(Polygon3D(listOf(p101, p100, p110, p111), sideColor, emissive = emissive))

            return mesh
        }

        // Helper to construct a low-poly cylinder (for wheels, tree trunks, poles)
        fun createCylinder(
            center: Vec3,
            radius: Float,
            height: Float,
            segments: Int = 8,
            color: Color
        ): Mesh3D {
            val mesh = Mesh3D()
            val hy = height / 2f
            val topVerts = mutableListOf<Vec3>()
            val botVerts = mutableListOf<Vec3>()

            for (i in 0 until segments) {
                val angle = (i.toFloat() / segments) * Math.PI.toFloat() * 2f
                val dx = kotlin.math.cos(angle) * radius
                val dz = kotlin.math.sin(angle) * radius
                topVerts.add(center + Vec3(dx, hy, dz))
                botVerts.add(center + Vec3(dx, -hy, dz))
            }

            // Top Cap
            mesh.polygons.add(Polygon3D(topVerts, color))
            // Bottom Cap
            mesh.polygons.add(Polygon3D(botVerts.reversed(), color))

            // Sides
            for (i in 0 until segments) {
                val next = (i + 1) % segments
                mesh.polygons.add(
                    Polygon3D(
                        listOf(botVerts[i], botVerts[next], topVerts[next], topVerts[i]),
                        color
                    )
                )
            }
            return mesh
        }
    }
}
