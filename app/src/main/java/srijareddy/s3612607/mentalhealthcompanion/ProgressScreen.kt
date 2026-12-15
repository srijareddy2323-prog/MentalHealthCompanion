package srijareddy.s3612607.mentalhealthcompanion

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import srijareddy.s3612607.mentalhealthcompanion.appdata.MoodEntity
import srijareddy.s3612607.mentalhealthcompanion.appdata.WellnessRepository
import java.util.Calendar
import java.util.Locale
import kotlin.collections.filter

private enum class ReportRange {
    WEEK,
    MONTH
}

private data class MoodChartPoint(
    val label: String,
    val average: Float,
    val count: Int
)

@Composable
fun ProgressScreen(repository: WellnessRepository) {
    val moods by repository.moods.collectAsState(initial = emptyList())
    val sessions by repository.sessions.collectAsState(initial = emptyList())
    var selectedRange by rememberSaveable { mutableStateOf(ReportRange.WEEK) }

    val now = System.currentTimeMillis()
    val periodStart = when (selectedRange) {
        ReportRange.WEEK -> startOfWeek(now)
        ReportRange.MONTH -> startOfMonth(now)
    }
    val periodEnd = when (selectedRange) {
        ReportRange.WEEK -> addDays(periodStart, 7)
        ReportRange.MONTH -> addMonths(periodStart, 1)
    }

    val periodMoods = moods.filter {
        it.timestampMillis >= periodStart && it.timestampMillis < periodEnd
    }
    val periodSessions = sessions.filter {
        it.completedAtMillis >= periodStart && it.completedAtMillis < periodEnd
    }

    val chartPoints = when (selectedRange) {
        ReportRange.WEEK -> buildWeeklyPoints(periodMoods, periodStart)
        ReportRange.MONTH -> buildMonthlyPoints(periodMoods, periodStart, periodEnd)
    }

    val averageMood = periodMoods
        .map { moodScore(it.mood) }
        .takeIf { it.isNotEmpty() }
        ?.average()
        ?.toFloat()

    val meditationSessions = periodSessions.filter { it.type.equals("Meditation", true) }
    val breathingSessions = periodSessions.filter { it.type.equals("Breathing", true) }
    val meditationMinutes = meditationSessions.sumOf { it.durationSeconds } / 60

    Scaffold(containerColor = Color(0xFFF5F7F4)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    "Your progress",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF25332D)
                )
                Text(
                    "Notice your patterns and celebrate the time you’ve made for yourself.",
                    color = Color(0xFF78827C)
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ReportRange.values().forEachIndexed { index, range ->
                    SegmentedButton(
                        selected = selectedRange == range,
                        onClick = { selectedRange = range },
                        shape = androidx.compose.material3.SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ReportRange.values().size
                        )
                    ) {
                        Text(if (range == ReportRange.WEEK) "This week" else "This month")
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Mood patterns",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF25332D)
                        )
                        Text(
                            if (periodMoods.isEmpty()) {
                                "Save mood check-ins to see your pattern here."
                            } else {
                                "${periodMoods.size} check-in${if (periodMoods.size == 1) "" else "s"} in this period"
                            },
                            color = Color(0xFF78827C)
                        )
                    }

                    MoodBarChart(points = chartPoints)

                    if (averageMood != null) {
                        Text(
                            "Average mood: ${moodDescription(averageMood)}",
                            color = Color(0xFF567562),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Text(
                "Practice this period",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF25332D)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReportStatCard(
                    emoji = "🧘",
                    title = "Meditation",
                    value = "${meditationSessions.size} sessions",
                    detail = "$meditationMinutes min",
                    modifier = Modifier.weight(1f)
                )
                ReportStatCard(
                    emoji = "🌬️",
                    title = "Breathing",
                    value = "${breathingSessions.size} sessions",
                    detail = "${breathingSessions.sumOf { it.durationSeconds } / 60} min",
                    modifier = Modifier.weight(1f)
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F0E9))
            ) {
                Text(
                    text = "Every check-in and mindful pause is a step toward understanding what helps you feel well.",
                    modifier = Modifier.padding(18.dp),
                    color = Color(0xFF456451)
                )
            }
        }
    }
}

@Composable
private fun MoodBarChart(points: List<MoodChartPoint>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        points.forEach { point ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (point.count > 0) {
                    Text(
                        "${point.count}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF78827C)
                    )
                } else {
                    Spacer(Modifier.height(16.dp))
                }

                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(
                            if (point.count == 0) 8.dp
                            else (point.average / 5f * 90f).dp.coerceAtLeast(12.dp)
                        )
                        .background(
                            color = if (point.count == 0) Color(0xFFE4EAE5)
                            else moodColor(point.average),
                            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                        )
                )

                Spacer(Modifier.height(7.dp))
                Text(
                    point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF78827C)
                )
            }
        }
    }
}

@Composable
private fun ReportStatCard(
    emoji: String,
    title: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(emoji, style = MaterialTheme.typography.headlineSmall)
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF25332D)
            )
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF567562)
            )
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF78827C)
            )
        }
    }
}

private fun buildWeeklyPoints(
    moods: List<MoodEntity>,
    weekStart: Long
): List<MoodChartPoint> {
    val labels = listOf("M", "T", "W", "T", "F", "S", "S")

    return (0..6).map { dayOffset ->
        val dayStart = addDays(weekStart, dayOffset)
        val dayEnd = addDays(dayStart, 1)
        val dayMoods = moods.filter {
            it.timestampMillis >= dayStart && it.timestampMillis < dayEnd
        }

        MoodChartPoint(
            label = labels[dayOffset],
            average = dayMoods.map { moodScore(it.mood) }
                .average().takeIf { dayMoods.isNotEmpty() }?.toFloat() ?: 0f,
            count = dayMoods.size
        )
    }
}

private fun buildMonthlyPoints(
    moods: List<MoodEntity>,
    monthStart: Long,
    monthEnd: Long
): List<MoodChartPoint> {
    val monthStartCalendar = Calendar.getInstance().apply { timeInMillis = monthStart }
    val daysInMonth = monthStartCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val bucketCount = (daysInMonth + 6) / 7

    return (0 until bucketCount).map { bucket ->
        val bucketStart = addDays(monthStart, bucket * 7)
        val bucketEnd = minOf(addDays(bucketStart, 7), monthEnd)
        val bucketMoods = moods.filter {
            it.timestampMillis >= bucketStart && it.timestampMillis < bucketEnd
        }

        MoodChartPoint(
            label = "W${bucket + 1}",
            average = bucketMoods.map { moodScore(it.mood) }
                .average().takeIf { bucketMoods.isNotEmpty() }?.toFloat() ?: 0f,
            count = bucketMoods.size
        )
    }
}

private fun moodScore(mood: String): Float = when (mood.lowercase(Locale.ROOT)) {
    "happy" -> 5f
    "calm" -> 4f
    "okay" -> 3f
    "sad" -> 2f
    "stressed" -> 1f
    else -> 3f
}

private fun moodDescription(average: Float): String = when {
    average >= 4.5f -> "mostly happy"
    average >= 3.5f -> "mostly calm"
    average >= 2.5f -> "mostly okay"
    average >= 1.5f -> "some low moments"
    else -> "a difficult stretch"
}

private fun moodColor(score: Float): Color = when {
    score >= 4.5f -> Color(0xFFF2B84B)
    score >= 3.5f -> Color(0xFF70B58D)
    score >= 2.5f -> Color(0xFF78A9D4)
    score >= 1.5f -> Color(0xFF9293D6)
    else -> Color(0xFFE98270)
}

private fun startOfWeek(timestamp: Long): Long {
    return Calendar.getInstance().apply {
        timeInMillis = timestamp
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun startOfMonth(timestamp: Long): Long {
    return Calendar.getInstance().apply {
        timeInMillis = timestamp
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun addDays(timestamp: Long, days: Int): Long {
    return Calendar.getInstance().apply {
        timeInMillis = timestamp
        add(Calendar.DAY_OF_YEAR, days)
    }.timeInMillis
}

private fun addMonths(timestamp: Long, months: Int): Long {
    return Calendar.getInstance().apply {
        timeInMillis = timestamp
        add(Calendar.MONTH, months)
    }.timeInMillis
}