package com.example.game.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import com.example.game.viewmodel.GameScreenState
import com.example.game.viewmodel.GameViewModel

@Composable
fun GameApp(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val screenState by viewModel.screenState.collectAsState()

    // Real-Time Control State Inputs
    var throttleInput by remember { mutableFloatStateOf(0f) }
    var brakeDriftInput by remember { mutableFloatStateOf(0f) }
    var steeringInput by remember { mutableFloatStateOf(0f) }
    var nitroInput by remember { mutableStateOf(false) }

    // 60 FPS Game Loop
    LaunchedEffect(screenState) {
        if (screenState == GameScreenState.PLAYING) {
            var lastTimeNanos = System.nanoTime()
            while (true) {
                withFrameNanos { frameTimeNanos ->
                    val dt = ((frameTimeNanos - lastTimeNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                    lastTimeNanos = frameTimeNanos

                    viewModel.updateGameLoop(
                        dt = dt,
                        throttle = throttleInput,
                        brakeDrift = brakeDriftInput,
                        steering = steeringInput,
                        nitro = nitroInput
                    )
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = screenState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen_transition"
        ) { targetScreen ->
            when (targetScreen) {
                GameScreenState.MAIN_MENU -> {
                    MainMenuScreen(viewModel = viewModel)
                }
                GameScreenState.GARAGE -> {
                    GarageScreen(viewModel = viewModel)
                }
                GameScreenState.TRACK_SELECT -> {
                    TrackSelectScreen(viewModel = viewModel)
                }
                GameScreenState.PLAYING -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        GameCanvasView(viewModel = viewModel)
                        GameHud(
                            viewModel = viewModel,
                            onSteerInput = { steeringInput = it },
                            onThrottleInput = { throttleInput = it },
                            onBrakeDriftInput = { brakeDriftInput = it },
                            onNitroInput = { nitroInput = it }
                        )
                    }
                }
                GameScreenState.PAUSED -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        GameCanvasView(viewModel = viewModel)
                        PauseDialog(viewModel = viewModel)
                    }
                }
                GameScreenState.VICTORY -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        GameCanvasView(viewModel = viewModel)
                        VictoryDialog(viewModel = viewModel)
                    }
                }
                GameScreenState.GAME_OVER -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        GameCanvasView(viewModel = viewModel)
                        GameOverDialog(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
