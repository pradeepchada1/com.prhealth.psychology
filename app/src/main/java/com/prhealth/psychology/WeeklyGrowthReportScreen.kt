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
import com.prhealth.psychology.data.local.MoodEntryDao
import com.prhealth.psychology.data.local.ReflectionSessionDao
import com.prhealth.psychology.data.local.SleepLogDao
import com.prhealth.psychology.data.local.StressCheckInDao
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val ReportInk = Color(0xFF17243B)
private val ReportPurple = Color(0xFF7052A3)
private val ReportMist = Color(0xFFEDE7F6)
private val ReportTeal = Color(0xFF16A6A0)

@Composable
fun WeeklyGrowthReportScreen(
    ageGroup: String,
    moodDao: MoodEntryDao,
    stressDao: StressCheckInDao,
    sleepDao: SleepLogDao,
    reflectionDao: ReflectionSessionDao,
    goalDao: GrowthGoalDao
) {
    val moods by moodDao.observeAll().collectAsState(initial = emptyList())
    val stresses by stressDao.observeAll().collectAsState(initial = emptyList())
    val sleeps by sleepDao.observeAll().collectAsState(initial = emptyList())
    val reflections by reflectionDao.observeAll().collectAsState(initial = emptyList())
    val goals by goalDao.observeAll().collectAsState(initial = emptyList())
    val adult = ageGroup == "18 years or older"
    val zone = remember { ZoneId.systemDefault() }
    val today = LocalDate.now()
    val start = today.minusDays(6).atStartOfDay(zone).toInstant().toEpochMilli()
    val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val weekMoods = moods.filter { it.createdAtEpochMillis in start until end }
    val weekStress = stresses.filter { it.createdAtEpochMillis in start until end }
    val weekSleep = sleeps.filter { it.sleepDateEpochMillis in start until end }
    val weekReflections = reflections.filter { it.completedAtEpochMillis in start until end }
    val updatedGoals = goals.filter { it.updatedAtEpochMillis in start until end }
    val moodAverage = weekMoods.takeIf { it.isNotEmpty() }?.map { it.intensity }?.average()
    val stressAverage = weekStress.takeIf { it.isNotEmpty() }?.map { it.level }?.average()
    val sleepAverage = weekSleep.takeIf { it.isNotEmpty() }?.map { it.durationMinutes }?.average()
    val sleepQualityAverage = weekSleep.takeIf { it.isNotEmpty() }?.map { it.quality }?.average()
    val emotionCounts = weekMoods.flatMap { it.emotions.split("|").filter(String::isNotBlank) }
        .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(3)
    val dateLabel = today.format(DateTimeFormatter.ofPattern("d MMM yyyy"))

    if (!adult) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Weekly reports are not enabled for this age group", color = ReportInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Age-appropriate reporting needs specialist review. Your existing records remain stored locally.", color = Color.Gray, lineHeight = 20.sp)
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text("Your weekly growth report", color = ReportInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("A simple look at the entries and steps you chose to record.", color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
            Text("Last 7 days · Ending ${dateLabel}", color = ReportPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        item {
            Surface(color = ReportMist, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("YOUR WEEK AT A GLANCE", color = ReportPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ReportStat("Mood", weekMoods.size.toString())
                        ReportStat("Stress", weekStress.size.toString())
                        ReportStat("Sleep", weekSleep.size.toString())
                        ReportStat("Reflections", weekReflections.size.toString())
                    }
                }
            }
        }
        item {
            ReportCard("Mood check-ins", moodAverage?.let { String.format("%.1f / 5", it) } ?: "No entries this week",
                if (moodAverage == null) "Add a mood check-in whenever you want to record how you feel." else "Average of ${weekMoods.size} self-ratings you saved. This is a summary of your entries, not a judgement.")
        }
        item {
            ReportCard("Stress check-ins", stressAverage?.let { String.format("%.1f / 5", it) } ?: "No entries this week",
                if (stressAverage == null) "You have no stress ratings recorded for this week." else "Average of ${weekStress.size} self-ratings. Stress and mood are shown separately and are not treated as equivalent.")
        }
        item {
            ReportCard("Sleep records", sleepAverage?.let { "${(it / 60).toInt()}h ${(it.toInt() % 60)}m average" } ?: "No entries this week",
                if (sleepAverage == null) "Sleep summaries appear when you choose to log your sleep." else "Average duration from ${weekSleep.size} saved sleep record(s). Average self-rated sleep quality: ${String.format("%.1f", sleepQualityAverage)} / 5.")
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Emotions you chose to record", color = ReportInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (emotionCounts.isEmpty()) Text("No emotion labels were saved in this week's mood check-ins.", color = Color.Gray, fontSize = 12.sp)
                    emotionCounts.forEach { entry ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(entry.key, color = ReportInk, fontSize = 13.sp)
                            Text("${entry.value} entries", color = ReportPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        LinearProgressIndicator(progress = { entry.value.toFloat() / emotionCounts.first().value.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth(), color = ReportTeal)
                    }
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your reflections", color = ReportInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(if (weekReflections.isEmpty()) "No saved reflections this week. You can explore a guided reflection whenever it feels useful." else "You saved ${weekReflections.size} reflection(s) this week.", color = ReportInk, fontSize = 13.sp)
                    weekReflections.take(4).forEach { reflection ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(reflection.activityId.replace("-", " ").replace("_", " "), color = ReportPurple, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text(java.text.DateFormat.getDateInstance().format(java.util.Date(reflection.completedAtEpochMillis)), color = Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Personal growth goals", color = ReportInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    val completed = goals.count { it.progressPercent >= 100 }
                    Text("${goals.size} saved goals · ${completed} marked complete", color = ReportInk, fontSize = 13.sp)
                    if (updatedGoals.isEmpty()) Text("No goals were updated in this seven-day period. Small steps count, and you can update progress whenever you choose.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                    updatedGoals.take(5).forEach { goal ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(goal.title, color = ReportInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Text("${goal.progressPercent}%", color = ReportPurple, fontSize = 12.sp)
                            }
                            LinearProgressIndicator(progress = { goal.progressPercent.coerceIn(0, 100) / 100f }, modifier = Modifier.fillMaxWidth(), color = ReportTeal)
                        }
                    }
                }
            }
        }
        item {
            Surface(color = ReportMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("A moment to reflect", color = ReportInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Which small action, experience or moment from this week would you like to carry into next week?", color = ReportInk, fontSize = 13.sp, lineHeight = 19.sp)
                    Text("You can write about it in your journal or turn it into a personal growth goal.", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
        item {
            Text("This report describes only the records saved on this device during the selected week. It does not explain causes, predict outcomes, diagnose conditions or replace professional care.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun ReportStat(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, color = ReportPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(label, color = ReportInk, fontSize = 9.sp)
    }
}

@Composable
private fun ReportCard(title: String, value: String, detail: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = ReportInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(value, color = ReportPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}
