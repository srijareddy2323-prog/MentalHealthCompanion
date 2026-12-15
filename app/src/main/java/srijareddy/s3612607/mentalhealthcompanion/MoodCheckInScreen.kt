package srijareddy.s3612607.mentalhealthcompanion

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class MoodOption(
    val name: String,
    val emoji: String,
    val color: Color
)

data class MoodCheckIn(
    val mood: String,
    val emoji: String,
    val note: String,
    val timestampMillis: Long
)

private val moodOptions = listOf(
    MoodOption("Happy", "😊", Color(0xFFFFC857)),
    MoodOption("Calm", "😌", Color(0xFF78C6A3)),
    MoodOption("Okay", "😐", Color(0xFF82B4E8)),
    MoodOption("Sad", "😔", Color(0xFF9A9BE7)),
    MoodOption("Stressed", "😣", Color(0xFFFF9278))
)

@Composable
fun MoodCheckInScreen(
    onSave: (MoodCheckIn) -> Unit,
    onShowHistory: () -> Unit
) {
    var selectedMood by rememberSaveable { mutableStateOf<String?>(null) }
    var note by rememberSaveable { mutableStateOf("") }
    var savedMessageVisible by rememberSaveable { mutableStateOf(false) }

    val selectedOption = moodOptions.find { it.name == selectedMood }

    Scaffold(
        containerColor = Color(0xFFF5F7F4)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Colorful welcome header
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF789F89),
                                    Color(0xFF547B68)
                                )
                            )
                        )
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "A moment for you",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "How are you feeling?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Check in with yourself. Every feeling deserves space.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Text(
                        text = SimpleDateFormat(
                            "EEEE, MMMM d",
                            Locale.getDefault()
                        ).format(Date()),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Mood choices
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Choose your mood",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF25332D)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        moodOptions.forEach { option ->
                            MoodChoice(
                                option = option,
                                selected = option.name == selectedMood,
                                onClick = {
                                    selectedMood = option.name
                                    savedMessageVisible = false
                                }
                            )
                        }
                    }

                    selectedOption?.let { mood ->
                        Text(
                            text = "You’re feeling ${mood.name.lowercase()}.",
                            color = mood.color,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Optional note
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Add a note",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF25332D)
                )
                Text(
                    text = "Anything you’d like to remember about this moment?",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF78827C)
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        note = it
                        savedMessageVisible = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    placeholder = { Text("Write a few thoughts…") },
                    shape = RoundedCornerShape(20.dp),
                    maxLines = 5
                )
            }

            if (savedMessageVisible) {
                Text(
                    text = "Your check-in was saved. Take a gentle breath.",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Color(0xFF547B68),
                    fontWeight = FontWeight.Medium
                )
            }

            Button(
                onClick = {
                    val mood = selectedOption ?: return@Button

                    onSave(
                        MoodCheckIn(
                            mood = mood.name,
                            emoji = mood.emoji,
                            note = note.trim(),
                            timestampMillis = System.currentTimeMillis()
                        )
                    )

                    // Clear the form after sending the entry to the save callback.
                    selectedMood = null
                    note = ""
                    savedMessageVisible = true
                },
                enabled = selectedOption != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF547B68),
                    disabledContainerColor = Color(0xFFD4DDD6)
                )
            ) {
                Text(
                    "Save mood",
                    fontWeight = FontWeight.SemiBold
                )
            }

            TextButton(
                onClick = onShowHistory,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    "View mood history",
                    color = Color(0xFF547B68),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MoodChoice(
    option: MoodOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) option.color.copy(alpha = 0.22f)
        else Color(0xFFF5F7F4),
        label = "moodChoiceBackground"
    )
    val circleSize by animateDpAsState(
        targetValue = if (selected) 58.dp else 52.dp,
        label = "moodChoiceSize"
    )

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(circleSize)
                    .clip(CircleShape)
                    .background(option.color.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.emoji,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
        }

        Text(
            text = option.name,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) option.color else Color(0xFF78827C)
        )
    }
}