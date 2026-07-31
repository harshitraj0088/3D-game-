package com.example.engine.graphics

import androidx.compose.ui.graphics.Color
import com.example.engine.math.Vec3

object EnvironmentMeshFactory {

    fun createRoadTile(
        length: Float = 12f,
        width: Float = 8f,
        asphaltColor: Color = Color(0xFF1E293B),
        shoulderColor: Color = Color(0xFF334155),
        hasKerbs: Boolean = true
    ): Mesh3D {
        val mesh = Mesh3D()
        val hw = width / 2f
        val hl = length / 2f

        // Main Asphalt Plane
        val p1 = Vec3(-hw, 0f, hl)
        val p2 = Vec3(hw, 0f, hl)
        val p3 = Vec3(hw, 0f, -hl)
        val p4 = Vec3(-hw, 0f, -hl)
        mesh.polygons.add(Polygon3D(listOf(p1, p2, p3, p4), asphaltColor))

        // Center White Dashed Lane Divider
        val stripeW = 0.25f
        val stripeL = 3.0f
        val stripeMesh = Mesh3D.createBox(
            center = Vec3(0f, 0.02f, 0f),
            size = Vec3(stripeW, 0.01f, stripeL),
            color = Color(0xFFF8FAFC)
        )
        mesh.polygons.addAll(stripeMesh.polygons)

        // Left & Right Shoulder Strips
        val shoulderW = 1.2f
        val leftShoulder = Mesh3D.createBox(Vec3(-hw - shoulderW / 2f, 0f, 0f), Vec3(shoulderW, 0.02f, length), shoulderColor)
        val rightShoulder = Mesh3D.createBox(Vec3(hw + shoulderW / 2f, 0f, 0f), Vec3(shoulderW, 0.02f, length), shoulderColor)
        mesh.polygons.addAll(leftShoulder.polygons)
        mesh.polygons.addAll(rightShoulder.polygons)

        // Red & White Racing Kerbs
        if (hasKerbs) {
            val kerbW = 0.5f
            val kerbSegs = 4
            val kerbL = length / kerbSegs
            for (i in 0 until kerbSegs) {
                val zPos = -hl + kerbL * i + kerbL / 2f
                val kerbColor = if (i % 2 == 0) Color(0xFFDC2626) else Color(0xFFF8FAFC)
                val leftKerb = Mesh3D.createBox(Vec3(-hw - kerbW / 2f, 0.08f, zPos), Vec3(kerbW, 0.15f, kerbL), kerbColor)
                val rightKerb = Mesh3D.createBox(Vec3(hw + kerbW / 2f, 0.08f, zPos), Vec3(kerbW, 0.15f, kerbL), kerbColor)
                mesh.polygons.addAll(leftKerb.polygons)
                mesh.polygons.addAll(rightKerb.polygons)
            }
        }

        return mesh
    }

    fun createPalmTree(): Mesh3D {
        val mesh = Mesh3D()
        val trunkColor = Color(0xFF78350F)
        val leafColor = Color(0xFF15803D)

        // Curved Trunk
        val trunk1 = Mesh3D.createCylinder(Vec3(0f, 1.5f, 0f), 0.35f, 3.0f, 6, trunkColor)
        val trunk2 = Mesh3D.createCylinder(Vec3(0.3f, 4.0f, 0.2f), 0.28f, 2.5f, 6, trunkColor)
        mesh.polygons.addAll(trunk1.polygons)
        mesh.polygons.addAll(trunk2.polygons)

        // Palm Leaves
        val leafCenter = Vec3(0.5f, 5.2f, 0.3f)
        for (i in 0 until 5) {
            val angle = (i.toFloat() / 5f) * Math.PI.toFloat() * 2f
            val dx = kotlin.math.cos(angle) * 1.8f
            val dz = kotlin.math.sin(angle) * 1.8f
            val leafBox = Mesh3D.createBox(
                center = leafCenter + Vec3(dx / 2f, -0.3f, dz / 2f),
                size = Vec3(dx.coerceAtLeast(0.4f), 0.1f, dz.coerceAtLeast(0.4f)),
                color = leafColor
            )
            mesh.polygons.addAll(leafBox.polygons)
        }
        return mesh
    }

    fun createPineTree(): Mesh3D {
        val mesh = Mesh3D()
        val trunk = Mesh3D.createCylinder(Vec3(0f, 1.0f, 0f), 0.35f, 2.0f, 6, Color(0xFF451A03))
        mesh.polygons.addAll(trunk.polygons)

        // 3 Cone Layers
        val snowGreen1 = Color(0xFF166534)
        val snowGreen2 = Color(0xFF15803D)
        val snowGreen3 = Color(0xFF22C55E)

        val cone1 = Mesh3D.createBox(Vec3(0f, 2.2f, 0f), Vec3(2.8f, 1.2f, 2.8f), snowGreen1)
        val cone2 = Mesh3D.createBox(Vec3(0f, 3.4f, 0f), Vec3(2.0f, 1.2f, 2.0f), snowGreen2)
        val cone3 = Mesh3D.createBox(Vec3(0f, 4.5f, 0f), Vec3(1.1f, 1.0f, 1.1f), snowGreen3)
        mesh.polygons.addAll(cone1.polygons)
        mesh.polygons.addAll(cone2.polygons)
        mesh.polygons.addAll(cone3.polygons)
        return mesh
    }

    fun createCactus(): Mesh3D {
        val mesh = Mesh3D()
        val green = Color(0xFF15803D)
        val trunk = Mesh3D.createCylinder(Vec3(0f, 2.0f, 0f), 0.45f, 4.0f, 6, green)
        val arm1 = Mesh3D.createBox(Vec3(-0.8f, 2.5f, 0f), Vec3(1.2f, 0.4f, 0.4f), green)
        val arm1Up = Mesh3D.createCylinder(Vec3(-1.3f, 3.2f, 0f), 0.35f, 1.5f, 6, green)
        mesh.polygons.addAll(trunk.polygons)
        mesh.polygons.addAll(arm1.polygons)
        mesh.polygons.addAll(arm1Up.polygons)
        return mesh
    }

    fun createSkyscraper(height: Float = 16f, width: Float = 6f, color: Color = Color(0xFF0284C7)): Mesh3D {
        val mesh = Mesh3D()
        val building = Mesh3D.createBox(Vec3(0f, height / 2f, 0f), Vec3(width, height, width), color)
        mesh.polygons.addAll(building.polygons)

        // Neon Windows Grid
        val windowColor = Color(0xFF38BDF8)
        val winMesh = Mesh3D.createBox(Vec3(0f, height * 0.7f, 0f), Vec3(width + 0.1f, 0.6f, width + 0.1f), windowColor, emissive = true)
        mesh.polygons.addAll(winMesh.polygons)

        return mesh
    }

    fun createCoin(rotationRad: Float = 0f): Mesh3D {
        val gold = Color(0xFFF59E0B)
        val coinMesh = Mesh3D.createCylinder(Vec3(0f, 0.8f, 0f), 0.5f, 0.12f, 8, gold)
        return coinMesh.transformFull(Vec3(0f, 0.8f, 0f), rotationX = Math.PI.toFloat() / 2f, rotationY = rotationRad, rotationZ = 0f)
    }

    fun createNitroBottle(rotationRad: Float = 0f): Mesh3D {
        val cyan = Color(0xFF00E5FF)
        val bottle = Mesh3D.createCylinder(Vec3(0f, 0.8f, 0f), 0.35f, 1.2f, 8, cyan)
        val top = Mesh3D.createBox(Vec3(0f, 1.5f, 0f), Vec3(0.2f, 0.3f, 0.2f), Color(0xFFF8FAFC), emissive = true)
        bottle.polygons.addAll(top.polygons)
        return bottle.transform(Vec3(0f, 0f, 0f), rotationY = rotationRad)
    }

    fun createBoostPad(): Mesh3D {
        val mesh = Mesh3D()
        val greenNeon = Color(0xFF22C55E)
        val pad = Mesh3D.createBox(Vec3(0f, 0.05f, 0f), Vec3(2.5f, 0.08f, 3.5f), greenNeon, emissive = true)
        mesh.polygons.addAll(pad.polygons)
        return mesh
    }

    fun createRamp(): Mesh3D {
        val mesh = Mesh3D()
        val yellow = Color(0xFFEAB308)
        val p1 = Vec3(-1.8f, 0f, 2.0f)
        val p2 = Vec3(1.8f, 0f, 2.0f)
        val p3 = Vec3(1.8f, 1.2f, -2.0f)
        val p4 = Vec3(-1.8f, 1.2f, -2.0f)
        mesh.polygons.add(Polygon3D(listOf(p1, p2, p3, p4), yellow))
        return mesh
    }

    fun createTrafficCar(color: Color): Mesh3D {
        val mesh = Mesh3D()
        val body = Mesh3D.createBox(Vec3(0f, 0.45f, 0f), Vec3(1.6f, 0.5f, 3.2f), color)
        val roof = Mesh3D.createBox(Vec3(0f, 0.85f, -0.2f), Vec3(1.3f, 0.4f, 1.4f), Color(0xFF334155))
        val hl = Mesh3D.createBox(Vec3(0f, 0.48f, 1.61f), Vec3(1.2f, 0.12f, 0.05f), Color(0xFFFEF08A), emissive = true)
        val tl = Mesh3D.createBox(Vec3(0f, 0.48f, -1.61f), Vec3(1.2f, 0.12f, 0.05f), Color(0xFFEF4444), emissive = true)
        mesh.polygons.addAll(body.polygons)
        mesh.polygons.addAll(roof.polygons)
        mesh.polygons.addAll(hl.polygons)
        mesh.polygons.addAll(tl.polygons)
        return mesh
    }
}
