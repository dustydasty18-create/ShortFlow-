package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Flip
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VideoProject
import com.example.ui.theme.AcidLime
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.StudioOutline

@Composable
fun TeleprompterOverlay(
    project: VideoProject,
    initialSpeed: Float,
    initialFontSp: Float,
    initialMirror: Boolean,
    onSettingsChanged: (Float, Float, Boolean) -> Unit,
    onClose: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(initialSpeed.coerceIn(0.5f, 3.0f)) }
    var fontSp by remember { mutableFloatStateOf(initialFontSp.coerceIn(22f, 54f)) }
    var mirror by remember { mutableStateOf(initialMirror) }
    val scrollState = rememberScrollState()

    LaunchedEffect(isPlaying, speed) {
        if (isPlaying) {
            var lastTime = withFrameNanos { it }
            while (isPlaying) {
                val now = withFrameNanos { it }
                val dt = (now - lastTime) / 1_000_000_000f
                lastTime = now
                val pxPerSec = 58f * speed
                val next = (scrollState.value + pxPerSec * dt).toInt()
                scrollState.scrollTo(next.coerceAtMost(scrollState.maxValue))
                if (scrollState.value >= scrollState.maxValue && scrollState.maxValue > 0) {
                    isPlaying = false
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianCanvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("teleprompter_overlay")
    ) {
        // Scrolling high-contrast script surface
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable { isPlaying = !isPlaying }
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp)
                .padding(top = 84.dp, bottom = 220.dp)
                .graphicsLayer { scaleX = if (mirror) -1f else 1f },
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            if (project.videoPackage.scriptBeats.isEmpty()) {
                Text(
                    text = "No script beats yet. Generate a package in Studio first.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                project.videoPackage.scriptBeats.forEach { beat ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${beat.timeRange} · ${beat.beatLabel.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (beat.isSeamlessLoop) AcidLime else SoftViolet
                        )
                        Text(
                            text = beat.spokenLine,
                            color = Color.White,
                            fontSize = fontSp.sp,
                            lineHeight = (fontSp * 1.32f).sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(40.dp))
                Text(
                    text = "— END · LOOP TO WORD 1 —",
                    style = MaterialTheme.typography.labelMedium,
                    color = AcidLime,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Reading focal guide line
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 120.dp)
                .fillMaxWidth()
                .height(2.dp)
                .background(AcidLime.copy(alpha = 0.25f))
        )

        // Top Bar
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(ObsidianCanvas.copy(alpha = 0.9f))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(
                    text = "TELEPROMPTER",
                    style = MaterialTheme.typography.labelSmall,
                    color = AcidLime
                )
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 1
                )
            }
            IconButton(
                onClick = {
                    mirror = !mirror
                    onSettingsChanged(speed, fontSp, mirror)
                },
                modifier = Modifier.testTag("teleprompter_mirror_toggle")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Flip,
                    contentDescription = "Mirror text",
                    tint = if (mirror) AcidLime else Color.White
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("teleprompter_close_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Close teleprompter",
                    tint = Color.White
                )
            }
        }

        // Bottom controls
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            color = CarbonSurface.copy(alpha = 0.96f),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, StudioOutline)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    var resetting by remember { mutableStateOf(false) }
                    LaunchedEffect(resetting) {
                        if (resetting) {
                            isPlaying = false
                            scrollState.animateScrollTo(0)
                            resetting = false
                        }
                    }
                    IconButton(
                        onClick = { resetting = true },
                        modifier = Modifier.testTag("teleprompter_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Replay,
                            contentDescription = "Reset scroll",
                            tint = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) ElectricViolet else AcidLime)
                            .clickable { isPlaying = !isPlaying }
                            .testTag("teleprompter_play_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = if (isPlaying) Color.White else ObsidianCanvas,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = if (mirror) "MIRROR" else "NORMAL",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (mirror) AcidLime else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "SPD ${String.format("%.1f×", speed)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftViolet
                    )
                    Slider(
                        value = speed,
                        onValueChange = { speed = it },
                        onValueChangeFinished = { onSettingsChanged(speed, fontSp, mirror) },
                        valueRange = 0.5f..3.0f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = AcidLime,
                            activeTrackColor = ElectricViolet
                        )
                    )
                    Text(
                        text = "${fontSp.toInt()}sp",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftViolet
                    )
                    Slider(
                        value = fontSp,
                        onValueChange = { fontSp = it },
                        onValueChangeFinished = { onSettingsChanged(speed, fontSp, mirror) },
                        valueRange = 22f..54f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = AcidLime,
                            activeTrackColor = ElectricViolet
                        )
                    )
                }
            }
        }
    }
}
