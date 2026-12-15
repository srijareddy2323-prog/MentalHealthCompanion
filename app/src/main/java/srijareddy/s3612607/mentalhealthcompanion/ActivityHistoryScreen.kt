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
import srijareddy.s3612607.mentalhealthcompanion.appdata.WellnessRepository
import srijareddy.s3612607.mentalhealthcompanion.appdata.WellnessSessionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActivityHistoryScreen(
    repository: WellnessRepository,
    onBack: () -> Unit
) {
    val sessions by repository.sessions.collectAsState(initial = emptyList())

    Scaffold(
        containerColor = Color(0xFFF5F7F4),
        topBar = {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                TextButton(onClick = onBack) {
                    Text("← Back", color = Color(0xFF567562))
                }
                Text(
                    text = "Activity history",
                    modifier = Modifier.padding(start = 12.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF25332D)
                )
            }
        }
    ) { padding ->
        if (sessions.isEmpty()) {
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
                    "Your completed sessions will appear here",
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF25332D)
                )
                Text(
                    "Finish a meditation or breathing session to start your history.",
                    color = Color(0xFF78827C)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 20.dp,
                    vertical = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "${sessions.size} completed session${if (sessions.size == 1) "" else "s"}",
                        color = Color(0xFF78827C)
                    )
                }

                items(sessions, key = { it.id }) { session ->
                    ActivitySessionCard(session)
                }
            }
        }
    }
}

@Composable
private fun ActivitySessionCard(session: WellnessSessionEntity) {
    val icon = when (session.type.lowercase(Locale.ROOT)) {
        "meditation" -> "🧘"
        "breathing" -> "🌬️"
        else -> "🌿"
    }

    val durationText = if (session.durationSeconds >= 60) {
        val minutes = session.durationSeconds / 60
        val seconds = session.durationSeconds % 60
        if (seconds == 0) "$minutes min" else "$minutes min $seconds sec"
    } else {
        "${session.durationSeconds} sec"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, style = MaterialTheme.typography.headlineMedium)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    session.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF25332D)
                )
                Text(
                    "${session.type} · $durationText",
                    color = Color(0xFF567562)
                )
                Text(
                    formatActivityDate(session.completedAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF78827C)
                )
            }
        }
    }
}

private fun formatActivityDate(timestampMillis: Long): String {
    return SimpleDateFormat(
        "EEE, MMM d · h:mm a",
        Locale.getDefault()
    ).format(Date(timestampMillis))
}