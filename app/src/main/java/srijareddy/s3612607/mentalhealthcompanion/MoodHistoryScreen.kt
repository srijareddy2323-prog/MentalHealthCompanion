package srijareddy.s3612607.mentalhealthcompanion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import srijareddy.s3612607.mentalhealthcompanion.appdata.MoodEntity
import srijareddy.s3612607.mentalhealthcompanion.appdata.WellnessRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val MOOD_HISTORY_ROUTE = "mood_history"

@Composable
fun MoodHistoryScreen(
    repository: WellnessRepository,
    onBack: () -> Unit
) {
    val moods by repository.moods.collectAsState(initial = emptyList())

    Scaffold(
        containerColor = Color(0xFFF6F7F3),
        topBar = {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TextButton(onClick = onBack) {
                    Text("← Mood check-in", color = Color(0xFF567562))
                }
                Text(
                    text = "Your mood history",
                    modifier = Modifier.padding(start = 12.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF25332D)
                )
            }
        }
    ) { padding ->
        if (moods.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🌱", style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Your check-ins will appear here",
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF25332D)
                )
                Text(
                    "Save a mood check-in to start seeing your history.",
                    color = Color(0xFF78827C)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 12.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "${moods.size} saved check-in${if (moods.size == 1) "" else "s"}",
                        color = Color(0xFF78827C)
                    )
                }

                items(moods, key = { it.id }) { mood ->
                    MoodHistoryCard(mood)
                }
            }
        }
    }
}

@Composable
private fun MoodHistoryCard(mood: MoodEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = mood.emoji,
                style = MaterialTheme.typography.headlineMedium
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        mood.mood,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF25332D)
                    )
                    Text(
                        formatMoodDate(mood.timestampMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF78827C)
                    )
                }

                if (mood.note.isNotBlank()) {
                    Text(mood.note, color = Color(0xFF606B64))
                } else {
                    Text(
                        "No note added",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF9AA39D)
                    )
                }
            }
        }
    }
}

private fun formatMoodDate(timestampMillis: Long): String {
    return SimpleDateFormat("MMM d · h:mm a", Locale.getDefault())
        .format(Date(timestampMillis))
}