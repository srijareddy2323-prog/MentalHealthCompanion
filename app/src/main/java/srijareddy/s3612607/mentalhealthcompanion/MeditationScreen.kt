package srijareddy.s3612607.mentalhealthcompanion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import srijareddy.s3612607.mentalhealthcompanion.appdata.WellnessRepository

private data class MeditationSession(
    val title: String,
    val description: String,
    val durationMinutes: Int,
    val guidance: String
)

private val meditationSessions = listOf(
    MeditationSession(
        "Mindful pause",
        "A gentle reset for your day",
        3,
        "Sit comfortably. Let your shoulders soften. Notice your breath as it moves in and out."
    ),
    MeditationSession(
        "Calm and focus",
        "Settle your attention",
        5,
        "Close your eyes if that feels comfortable. When your mind wanders, gently return to your breath."
    ),
    MeditationSession(
        "Deep relaxation",
        "Release tension at your own pace",
        10,
        "Notice the parts of your body touching the chair or floor. Allow each exhale to soften your body."
    )
)

@Composable
fun MeditationScreen(repository: WellnessRepository) {
    var activeSession by remember { mutableStateOf<MeditationSession?>(null) }

    if (activeSession == null) {
        MeditationLibrary(onSelect = { activeSession = it })
    } else {
        MeditationPlayer(
            session = activeSession!!,
            repository = repository,
            onFinish = { activeSession = null },
            onExit = { activeSession = null }
        )
    }
}

@Composable
private fun MeditationLibrary(onSelect: (MeditationSession) -> Unit) {
    Scaffold(containerColor = Color(0xFFF6F7F3)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Meditation",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF25332D)
            )
            Text(
                "Choose a guided session and take a mindful pause.",
                color = Color(0xFF78827C)
            )

            meditationSessions.forEach { session ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(session) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                session.title,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF25332D)
                            )
                            Text(session.description, color = Color(0xFF78827C))
                        }
                        Text(
                            "${session.durationMinutes} min",
                            color = Color(0xFF567562),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MeditationPlayer(
    session: MeditationSession,
    repository: WellnessRepository,
    onFinish: () -> Unit,
    onExit: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val totalSeconds = session.durationMinutes * 60

    var remainingSeconds by rememberSaveable(session.title) {
        mutableIntStateOf(totalSeconds)
    }
    var isRunning by rememberSaveable(session.title) {
        mutableStateOf(false)
    }
    var completionSaved by rememberSaveable(session.title) {
        mutableStateOf(false)
    }

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1_000)
            remainingSeconds--
        }

        if (remainingSeconds == 0 && !completionSaved) {
            isRunning = false
            completionSaved = true
            scope.launch {
                repository.saveSession(
                    type = "Meditation",
                    title = session.title,
                    durationSeconds = totalSeconds
                )
            }
        }
    }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60

    Scaffold(containerColor = Color(0xFFF6F7F3)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            TextButton(onClick = onExit) {
                Text("← Back", color = Color(0xFF567562))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                session.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF25332D)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                session.guidance,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF606B64)
            )
            Spacer(Modifier.height(36.dp))
            Text(
                "%02d:%02d".format(minutes, seconds),
                style = MaterialTheme.typography.displayMedium,
                color = Color(0xFF567562),
                fontWeight = FontWeight.Light
            )
            Spacer(Modifier.height(24.dp))

            if (remainingSeconds == 0) {
                Text(
                    "Session complete. Well done for making time for yourself.",
                    color = Color(0xFF567562)
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onFinish) {
                    Text("Done")
                }
            } else {
                Button(
                    onClick = { isRunning = !isRunning },
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(if (isRunning) "Pause" else "Start session")
                }
            }
        }
    }
}