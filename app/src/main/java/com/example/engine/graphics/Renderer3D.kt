package com.example.engine.graphics

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.engine.math.Mat4
import com.example.engine.math.Vec3
import kotlin.math.max

data class Camera3D(
    val eye: Vec3 = Vec3(0f, 4f, -8f),
    val target: Vec3 = Vec3(0f, 1f, 0f),
    val up: Vec3 = Vec3(0f, 1f, 0f),
    val fovDeg: Float = 60f
)

object Renderer3D {

    private val lightDir = Vec3(0.4f, 1.0f, 0.6f).normalize()

    private data class ProjectedPoly(
        val points: List<Offset>,
        val color: Color,
        val avgZ: Float,
        val emissive: Boolean,
        val showEdges: Boolean
    )

    fun renderScene(
        drawScope: DrawScope,
        camera: Camera3D,
        meshes: List<Mesh3D>,
        skyGradientTop: Color = Color(0xFF0F172A),
        skyGradientBottom: Color = Color(0xFF1E1B4B)
    ) {
        val width = drawScope.size.width
        val height = drawScope.size.height
        if (width <= 0f || height <= 0f) return

        val aspect = width / height
        val viewMat = Mat4.lookAt(camera.eye, camera.target, camera.up)
        val projMat = Mat4.perspective(camera.fovDeg, aspect, 0.1f, 500f)

        val projectedPolys = mutableListOf<ProjectedPoly>()

        for (mesh in meshes) {
            for (poly in mesh.polygons) {
                if (poly.vertices.size < 3) continue

                // Transform vertices to View Space
                val viewVerts = poly.vertices.map { viewMat * it }

                // Check near clipping
                if (viewVerts.any { it.z >= -0.1f }) continue

                // Calculate Normal in World/View Space for culling and lighting
                val normal = poly.calculateNormal()
                val centerWorld = poly.calculateCenter()
                val viewVector = (camera.eye - centerWorld).normalize()

                val dotProduct = normal.dot(viewVector)
                // Backface culling
                if (!poly.isDoubleSided && dotProduct <= 0f && !poly.emissive) continue

                // Directional Light Shading
                val shadeFactor = if (poly.emissive) 1.0f else {
                    val lightIntensity = max(0.25f, normal.dot(lightDir))
                    0.35f + lightIntensity * 0.65f
                }

                val shadedColor = if (poly.emissive) poly.baseColor else Color(
                    red = (poly.baseColor.red * shadeFactor).coerceIn(0f, 1f),
                    green = (poly.baseColor.green * shadeFactor).coerceIn(0f, 1f),
                    blue = (poly.baseColor.blue * shadeFactor).coerceIn(0f, 1f),
                    alpha = poly.baseColor.alpha
                )

                // Project Vertices to Screen Space
                val screenPoints = mutableListOf<Offset>()
                var avgZ = 0f

                for (vv in viewVerts) {
                    val clipVert = projMat * vv
                    avgZ += vv.z

                    // Map NDC (-1..1) to Canvas Pixels (0..Width, 0..Height)
                    val screenX = (clipVert.x + 1f) * 0.5f * width
                    val screenY = (1f - clipVert.y) * 0.5f * height
                    screenPoints.add(Offset(screenX, screenY))
                }
                avgZ /= viewVerts.size.toFloat()

                projectedPolys.add(
                    ProjectedPoly(
                        points = screenPoints,
                        color = shadedColor,
                        avgZ = avgZ,
                        emissive = poly.emissive,
                        showEdges = poly.showEdges
                    )
                )
            }
        }

        // Painters Algorithm: Sort back to front (farthest Z to nearest Z)
        projectedPolys.sortBy { it.avgZ }

        // Render Polygons onto Canvas
        val polyPath = Path()
        val edgeColor = Color(0x33000000)

        for (proj in projectedPolys) {
            if (proj.points.size < 3) continue
            polyPath.reset()
            polyPath.moveTo(proj.points[0].x, proj.points[0].y)
            for (i in 1 until proj.points.size) {
                polyPath.lineTo(proj.points[i].x, proj.points[i].y)
            }
            polyPath.close()

            // Draw Filled Polygon
            drawScope.drawPath(path = polyPath, color = proj.color)

            // Draw Wireframe Edge Outline for Low-Poly Aesthetic
            if (proj.showEdges && !proj.emissive) {
                drawScope.drawPath(
                    path = polyPath,
                    color = edgeColor,
                    style = Stroke(width = 1.2f)
                )
            }
        }
    }
}
