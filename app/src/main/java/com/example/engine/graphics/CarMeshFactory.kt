package com.example.engine.graphics

import androidx.compose.ui.graphics.Color
import com.example.engine.math.Vec3

object CarMeshFactory {

    fun createCarMesh(
        carId: String,
        bodyColor: Color = Color(0xFFE53935), // Red default
        accentColor: Color = Color(0xFFFFD54F), // Yellow default
        underglowColor: Color? = Color(0xFF00E5FF),
        wheelAngleRad: Float = 0f,
        wheelRotationRad: Float = 0f
    ): Mesh3D {
        val mesh = Mesh3D()

        when (carId) {
            "muscle_roadster" -> buildMuscleCar(mesh, bodyColor, accentColor, underglowColor)
            "cyber_hypercar" -> buildCyberHypercar(mesh, bodyColor, accentColor, underglowColor)
            "offroad_buggy" -> buildOffroadBuggy(mesh, bodyColor, accentColor, underglowColor)
            "formula_racer" -> buildFormulaRacer(mesh, bodyColor, accentColor, underglowColor)
            "heavy_truck" -> buildHeavyTruck(mesh, bodyColor, accentColor, underglowColor)
            else -> buildSportsCoupe(mesh, bodyColor, accentColor, underglowColor)
        }

        // Add 4 Wheels
        val wheelRadius = if (carId == "offroad_buggy" || carId == "heavy_truck") 0.45f else 0.32f
        val wheelWidth = 0.22f
        val trackWidth = if (carId == "formula_racer" || carId == "offroad_buggy") 1.1f else 0.92f
        val wheelBaseFront = if (carId == "formula_racer") 1.4f else 1.1f
        val wheelBaseRear = if (carId == "formula_racer") -1.3f else -1.1f
        val wheelY = 0.22f

        // Wheel positions
        val wheelPos = listOf(
            Vec3(-trackWidth, wheelY, wheelBaseFront), // Front Left
            Vec3(trackWidth, wheelY, wheelBaseFront),  // Front Right
            Vec3(-trackWidth, wheelY, wheelBaseRear),  // Rear Left
            Vec3(trackWidth, wheelY, wheelBaseRear)    // Rear Right
        )

        for (i in 0..3) {
            val isFront = i < 2
            val pos = wheelPos[i]
            val wheelMesh = Mesh3D.createCylinder(
                center = pos,
                radius = wheelRadius,
                height = wheelWidth,
                segments = 8,
                color = Color(0xFF1E293B)
            )
            mesh.polygons.addAll(wheelMesh.polygons)

            // Rim detail
            val rimMesh = Mesh3D.createBox(
                center = pos + Vec3(if (pos.x < 0) -0.02f else 0.02f, 0f, 0f),
                size = Vec3(0.04f, wheelRadius * 1.2f, wheelRadius * 0.3f),
                color = accentColor
            )
            mesh.polygons.addAll(rimMesh.polygons)
        }

        // Underglow Neon Quad
        underglowColor?.let { color ->
            val ugWidth = trackWidth * 0.9f
            val ugLength = 2.2f
            val p1 = Vec3(-ugWidth, 0.05f, ugLength)
            val p2 = Vec3(ugWidth, 0.05f, ugLength)
            val p3 = Vec3(ugWidth, 0.05f, -ugLength)
            val p4 = Vec3(-ugWidth, 0.05f, -ugLength)
            mesh.polygons.add(
                Polygon3D(
                    vertices = listOf(p1, p2, p3, p4),
                    baseColor = color.copy(alpha = 0.8f),
                    emissive = true
                )
            )
        }

        return mesh
    }

    private fun buildSportsCoupe(mesh: Mesh3D, bodyColor: Color, accentColor: Color, underglowColor: Color?) {
        val darkGlass = Color(0xFF1E293B)
        val headlightColor = Color(0xFFFFF176)
        val tailLightColor = Color(0xFFFF1744)

        // Main Body Box
        val body = Mesh3D.createBox(
            center = Vec3(0f, 0.45f, 0f),
            size = Vec3(1.7f, 0.45f, 3.6f),
            color = bodyColor,
            topColor = bodyColor
        )
        mesh.polygons.addAll(body.polygons)

        // Cabin / Roof Slope
        val p1 = Vec3(-0.75f, 0.65f, 0.6f)
        val p2 = Vec3(0.75f, 0.65f, 0.6f)
        val p3 = Vec3(0.65f, 1.05f, -0.2f)
        val p4 = Vec3(-0.65f, 1.05f, -0.2f)
        val p5 = Vec3(-0.72f, 0.65f, -1.2f)
        val p6 = Vec3(0.72f, 0.65f, -1.2f)

        // Windshield
        mesh.polygons.add(Polygon3D(listOf(p1, p2, p3, p4), darkGlass))
        // Roof
        mesh.polygons.add(Polygon3D(listOf(p4, p3, p6, p5), bodyColor))

        // Spoiler
        val spoiler = Mesh3D.createBox(
            center = Vec3(0f, 0.9f, -1.65f),
            size = Vec3(1.6f, 0.08f, 0.35f),
            color = accentColor
        )
        mesh.polygons.addAll(spoiler.polygons)

        // Headlights (Front +Z)
        val hl1 = Mesh3D.createBox(Vec3(-0.6f, 0.48f, 1.81f), Vec3(0.35f, 0.15f, 0.05f), headlightColor, emissive = true)
        val hl2 = Mesh3D.createBox(Vec3(0.6f, 0.48f, 1.81f), Vec3(0.35f, 0.15f, 0.05f), headlightColor, emissive = true)
        mesh.polygons.addAll(hl1.polygons)
        mesh.polygons.addAll(hl2.polygons)

        // Tail lights (Rear -Z)
        val tl1 = Mesh3D.createBox(Vec3(-0.6f, 0.48f, -1.81f), Vec3(0.38f, 0.14f, 0.05f), tailLightColor, emissive = true)
        val tl2 = Mesh3D.createBox(Vec3(0.6f, 0.48f, -1.81f), Vec3(0.38f, 0.14f, 0.05f), tailLightColor, emissive = true)
        mesh.polygons.addAll(tl1.polygons)
        mesh.polygons.addAll(tl2.polygons)
    }

    private fun buildMuscleCar(mesh: Mesh3D, bodyColor: Color, accentColor: Color, underglowColor: Color?) {
        val darkGlass = Color(0xFF0F172A)
        // Wide muscular chassis
        val chassis = Mesh3D.createBox(Vec3(0f, 0.45f, 0f), Vec3(1.85f, 0.5f, 3.8f), bodyColor)
        mesh.polygons.addAll(chassis.polygons)

        // Hood Scoop
        val scoop = Mesh3D.createBox(Vec3(0f, 0.72f, 0.8f), Vec3(0.5f, 0.15f, 0.7f), accentColor)
        mesh.polygons.addAll(scoop.polygons)

        // Cabin
        val cabin = Mesh3D.createBox(Vec3(0f, 0.95f, -0.3f), Vec3(1.5f, 0.48f, 1.6f), darkGlass)
        mesh.polygons.addAll(cabin.polygons)

        // Racing Stripes along hood
        val stripe = Mesh3D.createBox(Vec3(0f, 0.71f, 0.9f), Vec3(0.4f, 0.02f, 1.8f), accentColor)
        mesh.polygons.addAll(stripe.polygons)

        // Lights
        val hl = Mesh3D.createBox(Vec3(0f, 0.48f, 1.91f), Vec3(1.4f, 0.16f, 0.05f), Color(0xFFFFEE58), emissive = true)
        val tl = Mesh3D.createBox(Vec3(0f, 0.48f, -1.91f), Vec3(1.4f, 0.16f, 0.05f), Color(0xFFFF1744), emissive = true)
        mesh.polygons.addAll(hl.polygons)
        mesh.polygons.addAll(tl.polygons)
    }

    private fun buildCyberHypercar(mesh: Mesh3D, bodyColor: Color, accentColor: Color, underglowColor: Color?) {
        val neonCyan = Color(0xFF00E5FF)
        val darkGlass = Color(0xFF0284C7)

        // Wedge Low Body
        val wedgeFront = Mesh3D.createBox(Vec3(0f, 0.32f, 1.0f), Vec3(1.8f, 0.3f, 1.8f), bodyColor)
        val wedgeRear = Mesh3D.createBox(Vec3(0f, 0.45f, -0.8f), Vec3(1.8f, 0.45f, 1.8f), bodyColor)
        mesh.polygons.addAll(wedgeFront.polygons)
        mesh.polygons.addAll(wedgeRear.polygons)

        // Low Slung Glass Canopy
        val canopy = Mesh3D.createBox(Vec3(0f, 0.75f, 0.1f), Vec3(1.3f, 0.38f, 1.8f), darkGlass)
        mesh.polygons.addAll(canopy.polygons)

        // Dual Cyber Fins
        val finL = Mesh3D.createBox(Vec3(-0.75f, 0.85f, -1.4f), Vec3(0.1f, 0.4f, 0.8f), accentColor)
        val finR = Mesh3D.createBox(Vec3(0.75f, 0.85f, -1.4f), Vec3(0.1f, 0.4f, 0.8f), accentColor)
        mesh.polygons.addAll(finL.polygons)
        mesh.polygons.addAll(finR.polygons)

        // Neon Light Bar
        val lightBar = Mesh3D.createBox(Vec3(0f, 0.4f, 1.91f), Vec3(1.6f, 0.08f, 0.05f), neonCyan, emissive = true)
        val rearBar = Mesh3D.createBox(Vec3(0f, 0.5f, -1.71f), Vec3(1.6f, 0.12f, 0.05f), Color(0xFFFF0055), emissive = true)
        mesh.polygons.addAll(lightBar.polygons)
        mesh.polygons.addAll(rearBar.polygons)
    }

    private fun buildOffroadBuggy(mesh: Mesh3D, bodyColor: Color, accentColor: Color, underglowColor: Color?) {
        val metal = Color(0xFF475569)
        // Tub Frame
        val tub = Mesh3D.createBox(Vec3(0f, 0.5f, 0f), Vec3(1.5f, 0.4f, 3.0f), bodyColor)
        mesh.polygons.addAll(tub.polygons)

        // Roll Cage Pillars
        val cage = Mesh3D.createBox(Vec3(0f, 1.1f, -0.1f), Vec3(1.3f, 0.7f, 1.5f), metal)
        mesh.polygons.addAll(cage.polygons)

        // Rooftop Spotlights
        val spots = Mesh3D.createBox(Vec3(0f, 1.5f, 0.4f), Vec3(1.1f, 0.18f, 0.2f), Color(0xFFFFF59D), emissive = true)
        mesh.polygons.addAll(spots.polygons)
    }

    private fun buildFormulaRacer(mesh: Mesh3D, bodyColor: Color, accentColor: Color, underglowColor: Color?) {
        // Nose Cone
        val nose = Mesh3D.createBox(Vec3(0f, 0.35f, 1.2f), Vec3(0.7f, 0.3f, 1.8f), bodyColor)
        mesh.polygons.addAll(nose.polygons)

        // Cockpit
        val cockpit = Mesh3D.createBox(Vec3(0f, 0.42f, -0.2f), Vec3(0.9f, 0.4f, 1.4f), accentColor)
        mesh.polygons.addAll(cockpit.polygons)

        // Giant Front Wing
        val frontWing = Mesh3D.createBox(Vec3(0f, 0.2f, 2.0f), Vec3(2.1f, 0.06f, 0.4f), bodyColor)
        mesh.polygons.addAll(frontWing.polygons)

        // Giant Rear Wing
        val rearWing = Mesh3D.createBox(Vec3(0f, 0.95f, -1.7f), Vec3(1.9f, 0.12f, 0.5f), bodyColor)
        mesh.polygons.addAll(rearWing.polygons)
    }

    private fun buildHeavyTruck(mesh: Mesh3D, bodyColor: Color, accentColor: Color, underglowColor: Color?) {
        // Truck Cab
        val cab = Mesh3D.createBox(Vec3(0f, 0.85f, 0.6f), Vec3(1.8f, 0.9f, 1.6f), bodyColor)
        mesh.polygons.addAll(cab.polygons)

        // Truck Bed
        val bed = Mesh3D.createBox(Vec3(0f, 0.6f, -1.0f), Vec3(1.8f, 0.5f, 1.8f), accentColor)
        mesh.polygons.addAll(bed.polygons)

        // High Grille
        val grille = Mesh3D.createBox(Vec3(0f, 0.75f, 1.41f), Vec3(1.4f, 0.5f, 0.05f), Color(0xFFCBD5E1), emissive = true)
        mesh.polygons.addAll(grille.polygons)
    }
}
