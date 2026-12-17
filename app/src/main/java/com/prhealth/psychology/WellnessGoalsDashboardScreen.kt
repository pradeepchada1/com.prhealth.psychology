package com.prhealth.psychology

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prhealth.psychology.data.local.GrowthGoalDao
import com.prhealth.psychology.data.local.GrowthGoalEntity
import com.prhealth.psychology.data.local.MoodEntryDao
import com.prhealth.psychology.data.local.SleepLogDao
import com.prhealth.psychology.data.local.StressCheckInDao
import kotlinx.coroutines.launch

private val GoalsDashInk = Color(0xFF17243B)
private val GoalsDashPurple = Color(0xFF7052A3)
private val GoalsDashMist = Color(0xFFEDE7F6)

@Composable
fun WellnessGoalsDashboardScreen(
    ageGroup: String,
    goalDao: GrowthGoalDao,
    moodDao: MoodEntryDao,
    stressDao: StressCheckInDao,
    sleepDao: SleepLogDao
) {
    val goals by goalDao.observeAll().collectAsState(initial = emptyList())
    val moods by moodDao.observeAll().collectAsState(initial = emptyList())
    val stresses by stressDao.observeAll().collectAsState(initial = emptyList())
    val sleeps by sleepDao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val now = System.currentTimeMillis()
    val cutoff = now - 30L * 24L * 60L * 60L * 1000L
    val recentMoods = moods.filter { it.createdAtEpochMillis in cutoff..now }
    val recentStress = stresses.filter { it.createdAtEpochMillis in cutoff..now }
    val recentSleep = sleeps.filter { it.sleepDateEpochMillis in cutoff..now }
    val moodAverage = recentMoods.takeIf { it.isNotEmpty() }?.map { it.intensity.toDouble() }?.average()
    val stressAverage = recentStress.takeIf { it.isNotEmpty() }?.map { it.level.toDouble() }?.average()
    val sleepAverage = recentSleep.takeIf { it.isNotEmpty() }?.map { it.quality.toDouble() }?.average()
    val activeGoals = goals.filter { it.progressPercent < 100 }
    val completedGoals = goals.count { it.progressPercent >= 100 }
    val overallProgress = if (goals.isEmpty()) 0 else goals.map { it.progressPercent.coerceIn(0, 100) }.average().toInt()
    var refresh by remember { mutableIntStateOf(0) }

    if (ageGroup != "18 years or older") {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Wellness goals", color = GoalsDashInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text("This personalised dashboard is currently available for adults. Age-appropriate goal guidance for younger users needs additional specialist review.", color = Color.Gray, lineHeight = 21.sp)
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text("Wellness goals & progress", color = GoalsDashInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Turn your recent check-ins into small, achievable actions. Your information stays on this device.", color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item {
            Surface(color = GoalsDashMist, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("YOUR GOAL JOURNEY", color = GoalsDashPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        GoalsDashStat("Active", activeGoals.size.toString())
                        GoalsDashStat("Completed", completedGoals.toString())
                        GoalsDashStat("Total", goals.size.toString())
                    }
                    LinearProgressIndicator(progress = overallProgress / 100f, modifier = Modifier.fillMaxWidth(), color = GoalsDashPurple)
                    Text("Average goal progress · $overallProgress%", color = GoalsDashInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text("This tracks goals you chose; it is not a psychological or clinical score.", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("LAST 30 DAYS · YOUR CHECK-INS", color = GoalsDashPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp)
                    GoalsDashMetric("Mood intensity", moodAverage, recentMoods.size)
                    GoalsDashMetric("Stress level", stressAverage, recentStress.size)
                    GoalsDashMetric("Sleep quality", sleepAverage, recentSleep.size)
                    Text("These are averages of your own recorded ratings (out of 5). They describe entries only and do not explain causes or diagnose a condition.", color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
        item {
            Text("POSSIBLE NEXT STEPS", color = GoalsDashPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.6.sp)
            Text("Optional ideas based on your recent self-reported check-ins. Choose only what feels useful.", color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
        }
        val suggestions = buildList {
            if (stressAverage != null && stressAverage >= 4.0) add(Triple("Make space for a daily pause", "Wellbeing", "Try a short grounding or breathing practice on a few days this week."))
            if (sleepAverage != null && sleepAverage <= 2.5) add(Triple("Create a gentle wind-down routine", "Habits", "Choose one relaxing step to repeat before bedtime when practical."))
            if (moodAverage != null && moodAverage <= 2.5) add(Triple("Build a supportive daily check-in", "Wellbeing", "Set aside a few minutes to name what you feel and identify one supportive next step."))
            if (isEmpty()) add(Triple("Choose one small personal-growth action", "Confidence", "Pick a realistic action connected to a value, strength or interest that matters to you."))
        }
        items(suggestions.size) { index ->
            val suggestion = suggestions[index]
            val alreadyExists = goals.any { it.title == suggestion.first && it.progressPercent < 100 }
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(suggestion.second.uppercase(), color = GoalsDashPurple, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    Text(suggestion.first, color = GoalsDashInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(suggestion.third, color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
                    Button(
                        onClick = {
                            val timestamp = System.currentTimeMillis()
                            scope.launch {
                                goalDao.insert(GrowthGoalEntity(
                                    title = suggestion.first,
                                    category = suggestion.second,
                                    description = suggestion.third,
                                    targetDate = "",
                                    createdAtEpochMillis = timestamp,
                                    updatedAtEpochMillis = timestamp
                                ))
                                refresh++
                            }
                        },
                        enabled = !alreadyExists,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (alreadyExists) "Already in your active goals" else "Add this goal") }
                }
            }
        }
        item {
            Text("YOUR ACTIVE GOALS", color = GoalsDashPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.6.sp)
        }
        if (activeGoals.isEmpty()) {
            item {
                Text("No active goals yet. Add one of the optional ideas above, or create a goal in Personal Growth.", color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
        items(activeGoals.size, key = { activeGoals[it].id }) { index ->
            val goal = activeGoals[index]
            var slider by remember(goal.id, goal.progressPercent) { mutableFloatStateOf(goal.progressPercent.toFloat()) }
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(goal.category.uppercase(), color = GoalsDashPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(goal.title, color = GoalsDashInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (goal.description.isNotBlank()) Text(goal.description, color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
                    Slider(value = slider, onValueChange = { slider = it }, valueRange = 0f..100f, steps = 19)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${slider.toInt()}% complete", color = GoalsDashInk, fontSize = 12.sp)
                        TextButton(onClick = {
                            scope.launch {
                                goalDao.update(goal.copy(progressPercent = slider.toInt(), updatedAtEpochMillis = System.currentTimeMillis()))
                                refresh++
                            }
                        }) { Text("Save progress") }
                    }
                }
            }
        }
        item {
            Text("A gentle reminder: progress can be gradual. These suggestions are not treatment plans, predictions or clinical recommendations. If you are struggling, consider talking with someone you trust or a qualified professional.", color = Color.Gray, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun GoalsDashStat(label: String, value: String) {
    Column {
        Text(value, color = GoalsDashInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.Gray, fontSize = 10.sp)
    }
}

@Composable
private fun GoalsDashMetric(label: String, average: Double?, count: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = GoalsDashInk, fontSize = 12.sp)
        Text(if (average == null) "No entries" else String.format("%.1f / 5 · %d", average, count), color = GoalsDashPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
