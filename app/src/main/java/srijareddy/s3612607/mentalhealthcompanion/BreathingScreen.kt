package srijareddy.s3612607.mentalhealthcompanion

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import srijareddy.s3612607.mentalhealthcompanion.appdata.WellnessRepository

private val BreathingBackground = Color(0xFFF2F6F2)
private val BreathingGreen = Color(0xFF6F9B82)
private val BreathingDark = Color(0xFF263B32)
private val BreathingMuted = Color(0xFF77867D)

@Composable
fun BreathingScreen(repository: WellnessRepository) {
    var sessionMinutes by rememberSaveable { mutableIntStateOf(2) }
    var sessionStarted by rememberSaveable { mutableStateOf(false) }

    if (sessionStarted) {
        BreathingSession(
            repository = repository,
            durationMinutes = sessionMinutes,
            onExit = { sessionStarted = false }
        )
    } else {
        BreathingIntro(
            durationMinutes = sessionMinutes,
            onDurationChange = { sessionMinutes = it },
            onStart = { sessionStarted = true }
        )
    }
}

@Composable
private fun BreathingIntro(
    durationMinutes: Int,
    onDurationChange: (Int) -> Unit,
    onStart: () -> Unit
) {
    Scaffold(containerColor = BreathingBackground) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Breathing space",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = BreathingDark
                )
                Text(
                    "Slow down, follow the circle, and give yourself a quiet moment.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = BreathingMuted
                )
            }

            BreathingPreviewOrb()

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Your session",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = BreathingDark
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Duration", color = BreathingMuted)
                        Text(
                            "$durationMinutes minutes",
                            color = BreathingGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Slider(
                        value = durationMinutes.toFloat(),
                        onValueChange = { onDurationChange(it.toInt()) },
                        valueRange = 1f..10f,
                        steps = 8
                    )
                    Text(
                        "Pattern: inhale for 4 seconds, exhale for 4 seconds",
                        style = MaterialTheme.typography.bodySmall,
                        color = BreathingMuted
                    )
                }
            }

            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BreathingGreen)
            ) {
                Text(
                    "Begin breathing",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun BreathingPreviewOrb() {
    val transition = rememberInfiniteTransition(label = "breathingPreview")
    val scale by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "previewScale"
    )

    Box(
        modifier = Modifier.size(260.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(230.dp)
                .scale(scale)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFCDE4D2),
                            Color(0xFFB4D3BE),
                            Color(0x667FAD8E)
                        )
                    ),
                    CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(150.dp)
                .scale(scale)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF8EB99A), Color(0xFF5F8F73))
                    ),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Breathe",
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun BreathingSession(
    repository: WellnessRepository,
    durationMinutes: Int,
    onExit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val totalSeconds = durationMinutes * 60

    var remainingSeconds by rememberSaveable(durationMinutes) {
        mutableIntStateOf(totalSeconds)
    }
    var isRunning by rememberSaveable(durationMinutes) {
        mutableStateOf(false)
    }
    var completionSaved by rememberSaveable(durationMinutes) {
        mutableStateOf(false)
    }
    var phase by rememberSaveable(durationMinutes) {
        mutableStateOf("Ready")
    }

    // Four-second inhale, followed by four-second exhale.
    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            phase = if ((remainingSeconds / 4) % 2 == 0) "Inhale" else "Exhale"
            delay(1_000)
            remainingSeconds--
        }

        if (remainingSeconds == 0 && !completionSaved) {
            isRunning = false
            phase = "Complete"
            completionSaved = true

            scope.launch {
                repository.saveSession(
                    type = "Breathing",
                    title = "4–4 Calm Breathing",
                    durationSeconds = totalSeconds
                )
            }
        }
    }

    val transition = rememberInfiniteTransition(label = "breathingSession")
    val targetScale = if (phase == "Inhale") 1f else 0.76f
    val orbScale by transition.animateFloat(
        initialValue = 0.76f,
        targetValue = targetScale,
        animationSpec = infiniteRepeatable(
            animation = tween(4_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sessionOrbScale"
    )

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60

    Scaffold(containerColor = BreathingBackground) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onExit) {
                    Text("Close", color = BreathingMuted)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White
                ) {
                    Text(
                        "4 in · 4 out",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        color = BreathingGreen,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when (phase) {
                        "Complete" -> "Beautifully done"
                        "Ready" -> "Find a comfortable position"
                        else -> "Follow your breath"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = BreathingMuted
                )

                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier.size(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(270.dp)
                            .scale(orbScale)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFD8EBDD),
                                        Color(0xFFB9D8C2),
                                        Color(0x6686B394)
                                    )
                                ),
                                CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .scale(orbScale)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF91B99B),
                                        Color(0xFF5C8C70)
                                    )
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (phase) {
                                "Complete" -> "Well done"
                                "Ready" -> "Ready"
                                else -> phase
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = "%02d:%02d".format(minutes, seconds),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = BreathingDark
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (phase == "Complete") {
                    Text(
                        "Your breathing session has been saved.",
                        color = BreathingGreen
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onExit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BreathingGreen
                        )
                    ) {
                        Text("Done")
                    }
                } else {
                    Button(
                        onClick = { isRunning = !isRunning },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BreathingGreen
                        )
                    ) {
                        Text(
                            when {
                                !isRunning && remainingSeconds == totalSeconds -> "Start session"
                                isRunning -> "Pause session"
                                else -> "Resume session"
                            }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Let your shoulders soften. There is nowhere else you need to be.",
                    style = MaterialTheme.typography.bodySmall,
                    color = BreathingMuted
                )
            }
        }
    }
}