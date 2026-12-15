package srijareddy.s3612607.mentalhealthcompanion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import srijareddy.s3612607.mentalhealthcompanion.appdata.WellnessRepository

private enum class PracticeDestination {
    HOME,
    MEDITATION,
    BREATHING,
    MINDFULNESS,
    ACTIVITY_HISTORY
}

@Composable
fun PracticeScreen(repository: WellnessRepository) {
    var destination by rememberSaveable {
        mutableStateOf(PracticeDestination.HOME)
    }

    when (destination) {
        PracticeDestination.HOME -> PracticeHome(
            onMeditation = { destination = PracticeDestination.MEDITATION },
            onBreathing = { destination = PracticeDestination.BREATHING },
            onMindfulness = { destination = PracticeDestination.MINDFULNESS },
            onHistory = {destination= PracticeDestination.ACTIVITY_HISTORY}
        )

        PracticeDestination.MEDITATION -> MeditationScreen(repository)

        PracticeDestination.BREATHING -> BreathingScreen(repository)

        PracticeDestination.MINDFULNESS -> MindfulnessExercisesScreen(
            onBack = { destination = PracticeDestination.HOME }
        )

        PracticeDestination.ACTIVITY_HISTORY -> ActivityHistoryScreen(
            repository = repository,
            onBack = { destination = PracticeDestination.HOME }
        )
    }
}

@Composable
private fun PracticeHome(
    onMeditation: () -> Unit,
    onBreathing: () -> Unit,
    onMindfulness: () -> Unit,
    onHistory: () -> Unit
)
{
    Scaffold(containerColor = Color(0xFFF6F7F3)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Mindful practice",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF25332D)
            )
            Text(
                text = "Choose a practice that feels right for you today.",
                color = Color(0xFF78827C)
            )

            PracticeChoiceCard(
                emoji = "🧘",
                title = "Meditation",
                description = "Guided sessions to help you pause, focus, and unwind.",
                detail = "3–10 minutes",
                onClick = onMeditation
            )

            PracticeChoiceCard(
                emoji = "🌬️",
                title = "Breathing",
                description = "Follow an animated guide through a calming breathing rhythm.",
                detail = "Inhale 4 · Exhale 4",
                onClick = onBreathing
            )

            PracticeChoiceCard(
                emoji = "🌿",
                title = "Mindfulness exercises",
                description = "Try a body scan, a mindful pause, or a gratitude reflection.",
                detail = "Short guided activities",
                onClick = onMindfulness
            )

            PracticeChoiceCard(
                emoji = "📅",
                title = "Activity history",
                description = "Review your completed meditation and breathing sessions.",
                detail = "Your practice timeline",
                onClick = onHistory
            )
        }
    }
}

@Composable
private fun PracticeChoiceCard(
    emoji: String,
    title: String,
    description: String,
    detail: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, style = MaterialTheme.typography.headlineMedium)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF25332D)
                )
                Text(description, color = Color(0xFF78827C))
                Text(
                    detail,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF567562)
                )
            }
            Text("›", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF789786))
        }
    }
}

@Composable
private fun MindfulnessExercisesScreen(onBack: () -> Unit) {
    val exercises = listOf(
        "Body scan" to "Bring your attention gently to each part of your body, from your feet to your face.",
        "Mindful pause" to "Notice five things you can see, four things you can feel, and three things you can hear.",
        "Gratitude reflection" to "Think of one small thing from today that you appreciate."
    )

    Scaffold(containerColor = Color(0xFFF6F7F3)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TextButton(onClick = onBack) {
                Text("← Back", color = Color(0xFF567562))
            }

            Text(
                text = "Mindfulness exercises",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF25332D)
            )
            Text(
                text = "Small guided activities to bring your attention to the present.",
                color = Color(0xFF78827C)
            )

            exercises.forEach { (title, description) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF25332D)
                        )
                        Text(description, color = Color(0xFF78827C))
                    }
                }
            }
        }
    }
}