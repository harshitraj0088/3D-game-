package com.example.game.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.example.game.viewmodel.GameScreenState
import com.example.game.viewmodel.GameViewModel

@Composable
fun GameHud(
    viewModel: GameViewModel,
    onSteerInput: (Float) -> Unit,
    onThrottleInput: (Float) -> Unit,
    onBrakeDriftInput: (Float) -> Unit,
    onNitroInput: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val carState = viewModel.physicsEngine.state
    val speedKmh = carState.speedKmh
    val nitroAmount = carState.nitroAmount
    val isDrifting = carState.isDrifting
    val driftScore = carState.currentDriftScore
    val multiplier = carState.currentDriftMultiplier

    Box(modifier = modifier.fillMaxSize()) {

        // Top Header Info Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Coins Counter Badge
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xCC0F172A),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x40F59E0B))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "Coins",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+${viewModel.coinsCollectedInRace}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            // Race Timer
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xCC0F172A),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x4038BDF8))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Timer",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${viewModel.raceTimeSeconds.toInt()}s",
                        color = if (viewModel.raceTimeSeconds < 10f) Color(0xFFEF4444) else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Pause Button
            IconButton(
                onClick = { viewModel.navigateTo(GameScreenState.PAUSED) },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xCC0F172A))
                    .testTag("pause_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "Pause",
                    tint = Color.White
                )
            }
        }

        // Top Center Lap Progress Bar
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 92.dp)
                .width(220.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TRACK PROGRESS",
                color = Color(0xFF94A3B8),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { viewModel.lapProgressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF22C55E),
                trackColor = Color(0x66334155)
            )
        }

        // Center Drift Badge Indicator
        AnimatedVisibility(
            visible = isDrifting || driftScore > 0,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xDD0F172A),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFFFD54F))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "⚡ DRIFT +$driftScore",
                        color = Color(0xFFFFD54F),
                        fontWeight = FontWeight.Black,
                        fontSize = 22.sp
                    )
                    Text(
                        text = "x${"%.1f".format(multiplier)} MULTIPLIER",
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Bottom Dashboard & Driving Touch Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp, start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Left Steering Controls (Left & Right Buttons)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Arrow
                HoldableControl(
                    onStateChange = { active -> onSteerInput(if (active) -1.0f else 0f) },
                    testTag = "steer_left_btn",
                    color = Color(0xDD1E293B)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Steer Left",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Right Arrow
                HoldableControl(
                    onStateChange = { active -> onSteerInput(if (active) 1.0f else 0f) },
                    testTag = "steer_right_btn",
                    color = Color(0xDD1E293B)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Steer Right",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Center Speedometer & Nitro Gauge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Digital Speed Display
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xEE0F172A),
                    border = androidx.compose.foundation.BorderStroke(2.dp, if (carState.isBoosting) Color(0xFF00E5FF) else Color(0x4038BDF8))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$speedKmh",
                            color = Color.White,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "KM/H",
                            color = Color(0xFF38BDF8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Nitro Gauge Bar
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Nitro",
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "NITRO BOOST",
                            color = Color(0xFF00E5FF),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    LinearProgressIndicator(
                        progress = { nitroAmount / 100f },
                        modifier = Modifier
                            .width(130.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFF00E5FF),
                        trackColor = Color(0x660F172A)
                    )
                }
            }

            // Right Pedals (Handbrake/Drift, Nitro, Gas)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Handbrake / Drift Button
                HoldableControl(
                    onStateChange = { active -> onBrakeDriftInput(if (active) 1.0f else 0f) },
                    testTag = "brake_drift_btn",
                    color = if (isDrifting) Color(0xFFDC2626) else Color(0xDD334155),
                    size = 58.dp
                ) {
                    Text(
                        text = "DRIFT",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Nitro Boost Button
                HoldableControl(
                    onStateChange = { active -> onNitroInput(active) },
                    testTag = "nitro_btn",
                    color = if (nitroAmount > 5f) Color(0xFF0284C7) else Color(0x66334155),
                    size = 64.dp
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Nitro Boost",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                // Accelerate Throttle Pedal
                HoldableControl(
                    onStateChange = { active -> onThrottleInput(if (active) 1.0f else 0f) },
                    testTag = "accelerate_btn",
                    color = Color(0xFF166534),
                    size = 72.dp
                ) {
                    Text(
                        text = "GAS",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun HoldableControl(
    onStateChange: (Boolean) -> Unit,
    testTag: String,
    color: Color,
    size: androidx.compose.ui.unit.Dp = 62.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .testTag(testTag)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onStateChange(true)
                        tryAwaitRelease()
                        onStateChange(false)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
