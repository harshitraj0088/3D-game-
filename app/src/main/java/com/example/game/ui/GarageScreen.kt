package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.graphics.Camera3D
import com.example.engine.graphics.CarMeshFactory
import com.example.engine.graphics.Mesh3D
import com.example.engine.graphics.Renderer3D
import com.example.engine.math.Vec3
import com.example.game.viewmodel.ALL_CAR_DEFS
import com.example.game.viewmodel.CarDef
import com.example.game.viewmodel.GameScreenState
import com.example.game.viewmodel.GameViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GarageScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val profile = viewModel.playerProfile.value
    val unlockedIds = profile?.unlockedCarIds?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: setOf("sports_coupe")
    val selectedCarId = viewModel.selectedCarId.value
    val carDef = ALL_CAR_DEFS.firstOrNull { it.id == selectedCarId } ?: ALL_CAR_DEFS[0]

    var userRotationAngle by remember { mutableFloatStateOf(0.8f) }

    val paintColors = listOf(
        "#FFE53935", "#FF0284C7", "#FF166534", "#FFF59E0B", "#FF8B5CF6", "#FF0F172A", "#FFF8FAFC", "#FF00E5FF"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                )
            )
    ) {
        // 3D Car Turntable Display with Drag Gesture Rotation
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        userRotationAngle -= dragAmount.x * 0.008f
                    }
                }
        ) {
            val camera = Camera3D(
                eye = Vec3(
                    x = sin(userRotationAngle) * 6.2f,
                    y = 2.6f,
                    z = cos(userRotationAngle) * 6.2f
                ),
                target = Vec3(0f, 0.5f, 0f),
                fovDeg = 55f
            )

            val cust = viewModel.customizations.value[carDef.id]
            val bColor = cust?.bodyColorHex?.let { try { Color(android.graphics.Color.parseColor(it)) } catch (_: Exception) { null } }
                ?: Color(android.graphics.Color.parseColor("#" + carDef.defaultBodyHex))

            val aColor = cust?.accentColorHex?.let { try { Color(android.graphics.Color.parseColor(it)) } catch (_: Exception) { null } }
                ?: Color(android.graphics.Color.parseColor("#" + carDef.defaultAccentHex))

            val carMesh = CarMeshFactory.createCarMesh(
                carId = carDef.id,
                bodyColor = bColor,
                accentColor = aColor,
                underglowColor = Color(0xFF00E5FF)
            )

            val podium = Mesh3D.createCylinder(
                center = Vec3(0f, -0.2f, 0f),
                radius = 3.2f,
                height = 0.4f,
                segments = 12,
                color = Color(0xFF334155)
            )

            Renderer3D.renderScene(
                drawScope = this,
                camera = camera,
                meshes = listOf(podium, carMesh),
                skyGradientTop = Color(0xFF0F172A),
                skyGradientBottom = Color(0xFF1E293B)
            )
        }

        // Top Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 44.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(GameScreenState.MAIN_MENU) },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xCC0F172A))
                    .testTag("garage_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Text(
                text = "3D GARAGE",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xCC0F172A),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x40F59E0B))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "Coins",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${profile?.coins ?: 0}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Bottom Dashboard Panel (Vehicle Selection & Specs & Paint)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Color(0xEE0F172A),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x40334155))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Vehicle Horizontal Carousel
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(ALL_CAR_DEFS) { car ->
                        val isUnlocked = unlockedIds.contains(car.id)
                        val isSelected = selectedCarId == car.id

                        Surface(
                            onClick = { viewModel.selectCar(car.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) Color(0xFF0284C7) else Color(0x401E293B),
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (isSelected) Color(0xFF38BDF8) else Color(0x20334155)
                            ),
                            modifier = Modifier
                                .width(130.dp)
                                .testTag("car_item_${car.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = car.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = car.category,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 10.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                if (isUnlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Unlocked",
                                        tint = Color(0xFF22C55E),
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Locked",
                                            tint = Color(0xFFF59E0B),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${car.price}",
                                            color = Color(0xFFF59E0B),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Active Specs Meters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SpecBar(label = "SPEED", value = carDef.baseSpeed / 35f, color = Color(0xFFEF4444), modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(12.dp))
                    SpecBar(label = "ACCEL", value = carDef.baseAccel / 25f, color = Color(0xFFF59E0B), modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(12.dp))
                    SpecBar(label = "HANDLING", value = carDef.baseHandling / 3.5f, color = Color(0xFF22C55E), modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Paint Color Picker Swatches
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Paint",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PAINT COLOR:",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(paintColors) { hex ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(hex)))
                                    .border(1.dp, Color.White, CircleShape)
                                    .clickable {
                                        viewModel.updateCarPaint(carDef.id, hex, "#FFFFD54F")
                                    }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Button: Select or Buy
                val isUnlocked = unlockedIds.contains(carDef.id)
                if (isUnlocked) {
                    Button(
                        onClick = { viewModel.navigateTo(GameScreenState.MAIN_MENU) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("equip_car_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E))
                    ) {
                        Text("EQUIP & DRIVE", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                } else {
                    val canAfford = (profile?.coins ?: 0) >= carDef.price
                    Button(
                        onClick = { viewModel.buyCar(carDef) },
                        enabled = canAfford,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("buy_car_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF59E0B),
                            disabledContainerColor = Color(0x40F59E0B)
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.MonetizationOn, contentDescription = "Buy")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "UNLOCK FOR ${carDef.price} COINS",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecBar(
    label: String,
    value: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { value.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = Color(0x40334155)
        )
    }
}
