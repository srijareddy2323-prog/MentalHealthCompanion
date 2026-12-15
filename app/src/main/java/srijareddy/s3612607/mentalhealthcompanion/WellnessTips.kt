package srijareddy.s3612607.mentalhealthcompanion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Calendar

private data class DailyWellnessTip(
    val title: String,
    val tip: String,
    val activity: String
)

private val dailyWellnessTips = listOf(
    DailyWellnessTip(
        title = "Take a mindful pause",
        tip = "A short pause can help you notice what you need before moving on with your day.",
        activity = "Step away for one minute and notice five things around you."
    ),
    DailyWellnessTip(
        title = "Be kind to yourself",
        tip = "Speak to yourself with the same patience you would offer someone you care about.",
        activity = "Replace one self-critical thought with a gentler one."
    ),
    DailyWellnessTip(
        title = "Let your body reset",
        tip = "Gentle movement can help release some of the tension that builds up during the day.",
        activity = "Stretch your shoulders and take three slow breaths."
    ),
    DailyWellnessTip(
        title = "Notice a small good thing",
        tip = "Paying attention to ordinary pleasant moments can help you feel more grounded.",
        activity = "Write down one small thing you appreciated today."
    ),
    DailyWellnessTip(
        title = "Give yourself a quiet moment",
        tip = "You don’t need to solve everything right now. A short rest is a useful step too.",
        activity = "Put your phone aside and sit quietly for two minutes."
    ),
    DailyWellnessTip(
        title = "Name what you feel",
        tip = "Putting a feeling into words can make it easier to understand what might help.",
        activity = "Try completing this sentence: “Right now, I feel…”"
    ),
    DailyWellnessTip(
        title = "Reach out",
        tip = "A small connection with someone you trust can make a difficult day feel less isolating.",
        activity = "Send a quick message to someone you enjoy talking with."
    )
)

@Composable
fun DailyWellnessTipCard() {
    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val tip = dailyWellnessTips[dayOfYear % dailyWellnessTips.size]

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFE7F1E8),
                            Color(0xFFDCEBE0)
                        )
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                text = "🌱  WELLNESS TIP OF THE DAY",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF547B68)
            )

            Text(
                text = tip.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF25332D)
            )

            Text(
                text = tip.tip,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF52645A)
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = "TRY THIS",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF547B68)
            )

            Text(
                text = tip.activity,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF25332D)
            )
        }
    }
}