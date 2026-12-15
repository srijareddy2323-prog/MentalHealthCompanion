package srijareddy.s3612607.mentalhealthcompanion


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import kotlinx.coroutines.launch
import srijareddy.s3612607.mentalhealthcompanion.appdata.WellnessRepository
import srijareddy.s3612607.mentalhealthcompanion.reminders.ReminderSettingsScreen

private val Sage = Color(0xFF789786)
private val Ink = Color(0xFF25332D)
private val Canvas = Color(0xFFF6F7F3)
private val Muted = Color(0xFF78827C)

sealed class MainTab(val route: String, val label: String) {
    data object Home : MainTab("home", "Home")
    data object Mood : MainTab("mood", "Mood")
    data object Journal : MainTab("journal", "Journal")
    data object Practice : MainTab("practice", "Practice")
    data object Progress : MainTab("progress", "Progress")
}

@Composable
fun UserHomeScreen(
    navController: NavHostController,
    repository: WellnessRepository,
    onLogout: () -> Unit

) {
    Scaffold(
        containerColor = Canvas,
        bottomBar = { MainBottomBar(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = MainTab.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(MainTab.Home.route) {
                HomeDashboard(
                    navController = navController,
                    repository = repository
                )
            }

            composable(MainTab.Mood.route) {
                val scope = rememberCoroutineScope()

                MoodCheckInScreen(
                    onSave = { entry ->
                        scope.launch {
                            repository.saveMood(entry)
                        }
                    },
                    onShowHistory = {
                        navController.navigate(MOOD_HISTORY_ROUTE)
                    }
                )
            }

            composable(MOOD_HISTORY_ROUTE) {
                MoodHistoryScreen(
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(MainTab.Journal.route) {
                JournalScreen(repository)
            }
//            composable(MainTab.Practice.route) {
//                MeditationScreen(repository = repository)
//            }

            composable(MainTab.Practice.route) {
                PracticeScreen(repository = repository)
            }
            composable(MainTab.Progress.route) {
                ProgressScreen(repository = repository)
            }

            composable("reminder_settings") {
                ReminderSettingsScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(PROFILE_ROUTE) {
                ProfileScreen(
                    onBack = { navController.popBackStack() },
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
private fun MainBottomBar(navController: NavHostController) {
    val tabs = listOf(
        MainTab.Home to Icons.Default.Home,
        MainTab.Mood to Icons.Default.Favorite,
        MainTab.Journal to Icons.Default.EditNote,
        MainTab.Practice to Icons.Default.Spa,
        MainTab.Progress to Icons.Default.BarChart
    )
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    NavigationBar(containerColor = Color.White) {
        tabs.forEach { (tab, icon) ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(MainTab.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Sage,
                    selectedTextColor = Sage,
                    indicatorColor = Sage.copy(alpha = 0.14f)
                )
            )
        }
    }
}

@Composable
private fun HomeDashboard(
    navController: NavHostController,
    repository: WellnessRepository
) {
    val moods by repository.moods.collectAsState(initial = emptyList())
    val sessions by repository.sessions.collectAsState(initial = emptyList())

    val dayStart = dashboardStartOfDay(System.currentTimeMillis())
    val nextDayStart = dayStart + 24L * 60L * 60L * 1000L

    val todaysMoods = moods.filter {
        it.timestampMillis in dayStart..<nextDayStart
    }
    val latestMood = todaysMoods.maxByOrNull { it.timestampMillis }

    val todaysSessions = sessions.filter {
        it.completedAtMillis in dayStart..<nextDayStart
    }
    val meditationMinutes = todaysSessions
        .filter { it.type.equals("Meditation", ignoreCase = true) }
        .sumOf { it.durationSeconds } / 60
    val breathingCount = todaysSessions
        .count { it.type.equals("Breathing", ignoreCase = true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7F4)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        dashboardGreeting(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF789786)
                    )
                    Text(
                        "Take a moment for yourself",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF25332D)
                    )
                }

                IconButton(
                    onClick = { navController.navigate(PROFILE_ROUTE) }
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Open profile",
                        tint = Color(0xFF567562),
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate(MainTab.Mood.route) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = latestMood?.emoji ?: "💭",
                        style = MaterialTheme.typography.displaySmall
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Today's mood",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF25332D)
                        )
                        Text(
                            latestMood?.let { "Feeling ${it.mood.lowercase()}" }
                                ?: "Take a moment to check in",
                            color = Color(0xFF78827C)
                        )
                    }
                    Text(
                        if (latestMood == null) "Check in" else "Update",
                        color = Color(0xFF567562),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF6F927C))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "A thought for today",
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        "“You don’t have to do it all at once. Take one mindful step.”",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }

        item {
            DailyWellnessTipCard()
        }

        item {
            Text(
                "Your wellness today",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF25332D)
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardStatCard(
                    emoji = "🧘",
                    title = "Meditation",
                    value = "$meditationMinutes min",
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    emoji = "🌬️",
                    title = "Breathing",
                    value = "$breathingCount sessions",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                "Take a mindful break",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF25332D)
            )
            Spacer(Modifier.height(10.dp))
            DashboardActionCard(
                emoji = "🌿",
                title = "Explore practices",
                description = "Meditation, breathing, and mindfulness exercises",
                onClick = { navController.navigate(MainTab.Practice.route) }
            )
        }

        item {
            DashboardActionCard(
                emoji = "📖",
                title = "Write in your journal",
                description = "Make space for your thoughts and feelings",
                onClick = { navController.navigate(MainTab.Journal.route) }
            )
        }

        item {
            DashboardActionCard(
                emoji = "⏰",
                title = "Set reminders",
                description = "Choose times for your daily wellness check-ins",
                onClick = { navController.navigate("reminder_settings") }
            )
        }
    }
}

@Composable
private fun DashboardStatCard(
    emoji: String,
    title: String,
    value: String,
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
            Text(title, color = Color(0xFF78827C))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF25332D)
            )
        }
    }
}

@Composable
private fun DashboardActionCard(
    emoji: String,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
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
            }
            Text("›", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF789786))
        }
    }
}

private fun dashboardStartOfDay(timestamp: Long): Long {
    return java.util.Calendar.getInstance().apply {
        timeInMillis = timestamp
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun dashboardGreeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
private fun HomeDashboardOld(navController: NavHostController) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text("Good morning", style = MaterialTheme.typography.titleMedium, color = Muted)
            Text(
                "Take a moment for yourself",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Today's mood", color = Muted)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🙂", style = MaterialTheme.typography.displaySmall)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "How are you feeling?",
                                fontWeight = FontWeight.SemiBold,
                                color = Ink
                            )
                            Text("Check in with yourself", color = Muted)
                        }
                        TextButton(onClick = { navController.navigate(MainTab.Mood.route) }) {
                            Text("Check in", color = Sage)
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Sage)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("A thought for today", color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "“You don’t have to do it all at once. Take one mindful step.”",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            Text(
                "Your wellness",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard("Meditation", "0 min", Modifier.weight(1f))
                SummaryCard("Breathing", "0 sessions", Modifier.weight(1f))
            }
        }

        item {
            Text(
                "Take a mindful break",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActivityCard("Meditate", "Find a little calm", "🧘", Modifier.weight(1f)) {
                    navController.navigate(MainTab.Practice.route)
                }
                ActivityCard("Breathe", "Reset your mind", "🌿", Modifier.weight(1f)) {
                    navController.navigate(MainTab.Practice.route)
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE9EFE8))
            ) {
                Row(
                    Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🌱", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Small steps matter", fontWeight = FontWeight.SemiBold, color = Ink)
                        Text("Try a short walk or step away for a mindful minute.", color = Muted)
                    }
                }
            }
        }
    }
}


@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Muted)
            Spacer(Modifier.height(8.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
        }
    }
}

@Composable
private fun ActivityCard(
    title: String,
    subtitle: String,
    emoji: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(Color(0xFFE9EFE8), CircleShape),
                contentAlignment = Alignment.Center
            ) { Text(emoji) }
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.SemiBold, color = Ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
    }
}