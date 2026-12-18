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
import com.prhealth.psychology.data.local.MoodEntryDao
import com.prhealth.psychology.data.local.StressCheckInDao
import com.prhealth.psychology.data.local.ReflectionSessionDao
import com.prhealth.psychology.data.local.SleepLogDao
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val InsightInk = Color(0xFF17243B)
private val InsightPurple = Color(0xFF7052A3)
private val InsightMist = Color(0xFFEDE7F6)
private val InsightTeal = Color(0xFF16A6A0)

@Composable
fun PersonalInsightsScreen(
    ageGroup: String,
    moodDao: MoodEntryDao,
    stressDao: StressCheckInDao,
    reflectionDao: ReflectionSessionDao,
    sleepDao: SleepLogDao,
    language: String = "English"
) {
    val moods by moodDao.observeAll().collectAsState(initial = emptyList())
    val stresses by stressDao.observeAll().collectAsState(initial = emptyList())
    val reflections by reflectionDao.observeAll().collectAsState(initial = emptyList())
    val sleepLogs by sleepDao.observeAll().collectAsState(initial = emptyList())
    val adult = ageGroup == "18 years or older"
    var selectedRange by remember { mutableIntStateOf(30) }
    val now = System.currentTimeMillis()
    val rangeMillis = selectedRange.toLong() * 24L * 60L * 60L * 1000L
    val cutoff = now - rangeMillis
    val previousStart = cutoff - rangeMillis
    val recentMoods = moods.filter { it.createdAtEpochMillis in cutoff..now }
    val recentStress = stresses.filter { it.createdAtEpochMillis in cutoff..now }
    val recentSleep = sleepLogs.filter { it.createdAtEpochMillis in cutoff..now }
    val recentReflections = reflections.filter { it.completedAtEpochMillis in cutoff..now }
    val reflectionActivityCounts = recentReflections.groupingBy { insightReflectionTitle(it.activityId) }.eachCount().entries.sortedByDescending { it.value }
    val lastReflection = recentReflections.maxByOrNull { it.completedAtEpochMillis }
    val previousMoods = moods.filter { it.createdAtEpochMillis >= previousStart && it.createdAtEpochMillis < cutoff }
    val previousStress = stresses.filter { it.createdAtEpochMillis >= previousStart && it.createdAtEpochMillis < cutoff }
    val previousSleep = sleepLogs.filter { it.createdAtEpochMillis >= previousStart && it.createdAtEpochMillis < cutoff }
    val moodAverage = recentMoods.takeIf { it.isNotEmpty() }?.map { it.intensity }?.average()
    val stressAverage = recentStress.takeIf { it.isNotEmpty() }?.map { it.level }?.average()
    val previousMoodAverage = previousMoods.takeIf { it.isNotEmpty() }?.map { it.intensity }?.average()
    val previousStressAverage = previousStress.takeIf { it.isNotEmpty() }?.map { it.level }?.average()
    val sleepQualityAverage = recentSleep.takeIf { it.isNotEmpty() }?.map { it.quality }?.average()
    val sleepDurationAverage = recentSleep.takeIf { it.isNotEmpty() }?.map { it.durationMinutes }?.average()
    val previousSleepQualityAverage = previousSleep.takeIf { it.isNotEmpty() }?.map { it.quality }?.average()
    val moodChange = comparisonText(moodAverage, previousMoodAverage)
    val stressChange = comparisonText(stressAverage, previousStressAverage)
    val sleepQualityChange = comparisonText(sleepQualityAverage, previousSleepQualityAverage)
    val emotionCounts = recentMoods.flatMap { it.emotions.split("|").filter(String::isNotBlank) }
        .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(5)
    val today = LocalDate.now()
    val zone = ZoneId.systemDefault()
    val sevenDaySummaries = (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        val dayMoods = recentMoods.filter {
            java.time.Instant.ofEpochMilli(it.createdAtEpochMillis).atZone(zone).toLocalDate() == date
        }
        val dayStress = recentStress.filter {
            java.time.Instant.ofEpochMilli(it.createdAtEpochMillis).atZone(zone).toLocalDate() == date
        }
        val daySleep = recentSleep.filter {
            java.time.Instant.ofEpochMilli(it.createdAtEpochMillis).atZone(zone).toLocalDate() == date
        }
        DailyInsight(
            label = date.format(DateTimeFormatter.ofPattern("EEE d")),
            moodAverage = dayMoods.takeIf { it.isNotEmpty() }?.map { it.intensity }?.average(),
            stressAverage = dayStress.takeIf { it.isNotEmpty() }?.map { it.level }?.average(),
            moodCount = dayMoods.size,
            stressCount = dayStress.size,
            sleepQualityAverage = daySleep.takeIf { it.isNotEmpty() }?.map { it.quality }?.average(),
            sleepCount = daySleep.size
        )
    }

    val weeklySummaries = (3 downTo 0).map { offset ->
        val weekStart = today.minusWeeks(offset.toLong()).with(java.time.DayOfWeek.MONDAY)
        val weekEnd = weekStart.plusDays(7)
        val weekMoods = moods.filter {
            val date = Instant.ofEpochMilli(it.createdAtEpochMillis).atZone(zone).toLocalDate()
            !date.isBefore(weekStart) && date.isBefore(weekEnd) && it.createdAtEpochMillis <= now
        }
        val weekStress = stresses.filter {
            val date = Instant.ofEpochMilli(it.createdAtEpochMillis).atZone(zone).toLocalDate()
            !date.isBefore(weekStart) && date.isBefore(weekEnd) && it.createdAtEpochMillis <= now
        }
        val weekSleep = sleepLogs.filter {
            val date = Instant.ofEpochMilli(it.createdAtEpochMillis).atZone(zone).toLocalDate()
            !date.isBefore(weekStart) && date.isBefore(weekEnd) && it.createdAtEpochMillis <= now
        }
        PeriodInsight(
            label = "Week of " + weekStart.format(DateTimeFormatter.ofPattern("d MMM")),
            moodAverage = weekMoods.takeIf { it.isNotEmpty() }?.map { it.intensity }?.average(),
            stressAverage = weekStress.takeIf { it.isNotEmpty() }?.map { it.level }?.average(),
            sleepAverage = weekSleep.takeIf { it.isNotEmpty() }?.map { it.quality }?.average(),
            entryCount = weekMoods.size + weekStress.size + weekSleep.size
        )
    }
    val monthlySummaries = (2 downTo 0).map { offset ->
        val monthStart = today.withDayOfMonth(1).minusMonths(offset.toLong())
        val monthEnd = monthStart.plusMonths(1)
        val monthMoods = moods.filter {
            val date = Instant.ofEpochMilli(it.createdAtEpochMillis).atZone(zone).toLocalDate()
            !date.isBefore(monthStart) && date.isBefore(monthEnd) && it.createdAtEpochMillis <= now
        }
        val monthStress = stresses.filter {
            val date = Instant.ofEpochMilli(it.createdAtEpochMillis).atZone(zone).toLocalDate()
            !date.isBefore(monthStart) && date.isBefore(monthEnd) && it.createdAtEpochMillis <= now
        }
        val monthSleep = sleepLogs.filter {
            val date = Instant.ofEpochMilli(it.createdAtEpochMillis).atZone(zone).toLocalDate()
            !date.isBefore(monthStart) && date.isBefore(monthEnd) && it.createdAtEpochMillis <= now
        }
        PeriodInsight(
            label = monthStart.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
            moodAverage = monthMoods.takeIf { it.isNotEmpty() }?.map { it.intensity }?.average(),
            stressAverage = monthStress.takeIf { it.isNotEmpty() }?.map { it.level }?.average(),
            sleepAverage = monthSleep.takeIf { it.isNotEmpty() }?.map { it.quality }?.average(),
            entryCount = monthMoods.size + monthStress.size + monthSleep.size
        )
    }

    if (!adult) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(insightsText(language, "Personal insights are not enabled for this age group yet"), color = InsightInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(insightsText(language, "Age-appropriate insight experiences need specialist review before activation. Your existing entries remain stored locally."), color = Color.Gray, lineHeight = 20.sp)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text(insightsText(language, "Your personal insights"), color = InsightInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(insightsText(language, "Explore the check-ins you chose to save. Select a period to review your own records."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(insightsText(language, "Your reflection journey"), color = InsightInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(insightsText(language, "A simple record of the self-reflection activities you completed during this period."), color = Color.Gray, fontSize = 11.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InsightMetric("Saved reflections", recentReflections.size.toString(), Modifier.weight(1f))
                        InsightMetric("Activities explored", reflectionActivityCounts.size.toString(), Modifier.weight(1f))
                    }
                    if (lastReflection != null) {
                        Text(insightsText(language, "Most recent: ${insightReflectionTitle(lastReflection.activityId)}"), color = InsightInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(insightsText(language, "Saved ${DateTimeFormatter.ofPattern(")d MMM yyyy").withZone(zone).format(Instant.ofEpochMilli(lastReflection.completedAtEpochMillis))}", color = Color.Gray, fontSize = 11.sp)
                    } else {
                        Text(insightsText(language, "Your completed reflections will appear here when you save an activity."), color = Color.Gray, fontSize = 12.sp)
                    }
                    if (reflectionActivityCounts.isNotEmpty()) {
                        Divider(color = InsightMist)
                        Text(insightsText(language, "Activities revisited"), color = InsightInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        reflectionActivityCounts.forEach { entry ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(entry.key, color = InsightInk, fontSize = 12.sp)
                                Text(insightsText(language, "${entry.value} saved"), color = InsightPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Text(insightsText(language, "This section counts saved activities only. It does not interpret your answers, assign personality types or generate psychological scores."), color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
        item {
            Surface(color = InsightMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(insightsText(language, "INSIGHT PERIOD"), color = InsightPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf(7, 30, 90).forEach { days ->
                            FilterChip(selected = selectedRange == days, onClick = { selectedRange = days }, label = { Text(insightsText(language, "$days days")) })
                        }
                    }
                    Text(insightsText(language, "Compared with the preceding $selectedRange days. Only saved entries are included."), color = InsightInk, fontSize = 11.sp)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InsightMetric("Mood check-ins", recentMoods.size.toString(), Modifier.weight(1f))
                InsightMetric("Stress check-ins", recentStress.size.toString(), Modifier.weight(1f))
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(insightsText(language, "YOUR SELF-RATINGS"), color = InsightPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(insightsText(language, "Average mood intensity"), color = InsightInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(moodAverage?.let { "${String.format("%.1f", it)} / 5" } ?: "No mood ratings yet", color = InsightInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    if (moodAverage != null) LinearProgressIndicator(progress = { (moodAverage / 5.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = InsightTeal)
                    Text(insightsText(language, "Compared with previous period: $moodChange"), color = Color.Gray, fontSize = 11.sp)
                    Divider()
                    Text(insightsText(language, "Average stress intensity"), color = InsightInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(stressAverage?.let { "${String.format("%.1f", it)} / 5" } ?: "No stress ratings yet", color = InsightInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    if (stressAverage != null) LinearProgressIndicator(progress = { (stressAverage / 5.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = InsightPurple)
                    Text(insightsText(language, "Compared with previous period: $stressChange"), color = Color.Gray, fontSize = 11.sp)
                    Text(insightsText(language, "A difference describes your recorded ratings only; it is not a clinical interpretation."), color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(insightsText(language, "Sleep records"), color = InsightInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(insightsText(language, "Based on the sleep logs you saved during the selected period."), color = Color.Gray, fontSize = 11.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InsightMetric("Sleep check-ins", recentSleep.size.toString(), Modifier.weight(1f))
                        InsightMetric("Average duration", sleepDurationAverage?.let { formatSleepDuration(it) } ?: "No data", Modifier.weight(1f))
                    }
                    Text(insightsText(language, "Average sleep quality"), color = InsightInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(sleepQualityAverage?.let { "${String.format("%.1f", it)} / 5" } ?: "No sleep quality ratings yet", color = InsightInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    if (sleepQualityAverage != null) LinearProgressIndicator(progress = { (sleepQualityAverage / 5.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = InsightTeal)
                    Text(insightsText(language, "Compared with previous period: $sleepQualityChange"), color = Color.Gray, fontSize = 11.sp)
                    Text(insightsText(language, "Sleep duration and quality are shown as separate self-recorded measures; this is not a sleep assessment."), color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(insightsText(language, "Your last 7 days"), color = InsightInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(insightsText(language, "Daily averages from the check-ins you saved. Empty days are left blank."), color = Color.Gray, fontSize = 11.sp)
                    sevenDaySummaries.forEach { day ->
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(day.label, color = InsightInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                Text(insightsText(language, "${day.moodCount} mood · ${day.stressCount} stress · ${day.sleepCount} sleep"), color = Color.Gray, fontSize = 10.sp)
                            }
                            if (day.moodAverage != null) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(insightsText(language, "Mood"), color = InsightTeal, fontSize = 10.sp, modifier = Modifier.width(42.dp))
                                    LinearProgressIndicator(
                                        progress = { (day.moodAverage / 5.0).toFloat().coerceIn(0f, 1f) },
                                        modifier = Modifier.weight(1f).height(7.dp),
                                        color = InsightTeal
                                    )
                                    Text(String.format("%.1f", day.moodAverage), color = InsightInk, fontSize = 10.sp)
                                }
                            }
                            if (day.stressAverage != null) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(insightsText(language, "Stress"), color = InsightPurple, fontSize = 10.sp, modifier = Modifier.width(42.dp))
                                    LinearProgressIndicator(
                                        progress = { (day.stressAverage / 5.0).toFloat().coerceIn(0f, 1f) },
                                        modifier = Modifier.weight(1f).height(7.dp),
                                        color = InsightPurple
                                    )
                                    Text(String.format("%.1f", day.stressAverage), color = InsightInk, fontSize = 10.sp)
                                }
                            }
                            if (day.sleepQualityAverage != null) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(insightsText(language, "Sleep"), color = InsightPurple, fontSize = 10.sp, modifier = Modifier.width(42.dp))
                                    LinearProgressIndicator(
                                        progress = { (day.sleepQualityAverage / 5.0).toFloat().coerceIn(0f, 1f) },
                                        modifier = Modifier.weight(1f).height(7.dp),
                                        color = InsightPurple
                                    )
                                    Text(String.format("%.1f", day.sleepQualityAverage), color = InsightInk, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(insightsText(language, "Weekly review"), color = InsightInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(insightsText(language, "A week-by-week view of the ratings you saved. Weeks begin on Monday."), color = Color.Gray, fontSize = 11.sp)
                    weeklySummaries.forEach { period ->
                        PeriodInsightRow(period)
                    }
                    Divider(color = InsightMist)
                    Text(insightsText(language, "Monthly review"), color = InsightInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(insightsText(language, "A month-by-month view of your saved check-ins."), color = Color.Gray, fontSize = 11.sp)
                    monthlySummaries.forEach { period ->
                        PeriodInsightRow(period)
                    }
                    Text(insightsText(language, "Averages are shown only when you have entries for that measure. Entry totals combine check-ins, not scores."), color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(insightsText(language, "Emotions you recorded most"), color = InsightInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (emotionCounts.isEmpty()) {
                        Text(insightsText(language, "Emotion patterns will appear after you save mood check-ins with emotions selected."), color = Color.Gray, fontSize = 12.sp)
                    } else {
                        emotionCounts.forEach { entry ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(entry.key, color = InsightInk, fontSize = 13.sp)
                                Text(insightsText(language, "${entry.value} entries"), color = InsightPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            LinearProgressIndicator(
                                progress = { entry.value.toFloat() / emotionCounts.first().value.coerceAtLeast(1) },
                                modifier = Modifier.fillMaxWidth(),
                                color = InsightTeal
                            )
                        }
                    }
                }
            }
        }
        item {
            Surface(color = InsightMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(insightsText(language, "How to read these insights"), color = InsightInk, fontWeight = FontWeight.Bold)
                    Text(insightsText(language, "These summaries count and average only the entries you recorded. They do not explain why you felt a certain way, predict future feelings, compare you with other people or measure a mental-health condition. Mood and stress ratings are separate and are not treated as equivalent."), color = InsightInk, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
    }
}


private fun insightsText(language: String, value: String): String {
    if (language == "English") return value
    val te = mapOf(
        "Your personal insights" to "మీ వ్యక్తిగత అవగాహనలు",
        "Explore the check-ins you chose to save. Select a period to review your own records." to "మీరు సేవ్ చేసిన చెక్-ఇన్‌లను చూడండి. మీ రికార్డులను సమీక్షించడానికి కాలవ్యవధిని ఎంచుకోండి.",
        "Your reflection journey" to "మీ ఆత్మపరిశీలన ప్రయాణం",
        "A simple record of the self-reflection activities you completed during this period." to "ఈ కాలంలో మీరు పూర్తి చేసిన ఆత్మపరిశీలన కార్యకలాపాల సరళమైన రికార్డు.",
        "Saved reflections" to "సేవ్ చేసిన ఆత్మపరిశీలనలు",
        "Activities explored" to "పరిశీలించిన కార్యకలాపాలు",
        "Most recent: ${insightReflectionTitle(lastReflection.activityId)}" to "ఇటీవలి: ${insightReflectionTitle(lastReflection.activityId)}",
        "Saved ${DateTimeFormatter.ofPattern(\"d MMM yyyy\").withZone(zone).format(Instant.ofEpochMilli(lastReflection.completedAtEpochMillis))}" to "${DateTimeFormatter.ofPattern(\"d MMM yyyy\").withZone(zone).format(Instant.ofEpochMilli(lastReflection.completedAtEpochMillis))}న సేవ్ చేశారు",
        "Your completed reflections will appear here when you save an activity." to "మీరు కార్యకలాపాన్ని సేవ్ చేసినప్పుడు పూర్తి చేసిన ఆత్మపరిశీలనలు ఇక్కడ కనిపిస్తాయి.",
        "Activities revisited" to "మళ్లీ చూసిన కార్యకలాపాలు",
        "${entry.value} saved" to "${entry.value} సేవ్",
        "This section counts saved activities only. It does not interpret your answers, assign personality types or generate psychological scores." to "ఈ విభాగం సేవ్ చేసిన కార్యకలాపాలను మాత్రమే లెక్కిస్తుంది. మీ సమాధానాలను అర్థం చేసుకోదు, వ్యక్తిత్వ రకాలను కేటాయించదు లేదా మానసిక స్కోర్లను రూపొందించదు.",
        "INSIGHT PERIOD" to "అవగాహన కాలం",
        "$days days" to "$days రోజులు",
        "Compared with the preceding $selectedRange days. Only saved entries are included." to "ముందున్న $selectedRange రోజులుతో పోలిక. సేవ్ చేసిన నమోదులే చేర్చబడ్డాయి.",
        "Mood check-ins" to "మూడ్ చెక్-ఇన్‌లు",
        "Stress check-ins" to "ఒత్తిడి చెక్-ఇన్‌లు",
        "YOUR SELF-RATINGS" to "మీ స్వీయ రేటింగ్‌లు",
        "Average mood intensity" to "సగటు మూడ్ తీవ్రత",
        "No mood ratings yet" to "ఇంకా మూడ్ రేటింగ్‌లు లేవు",
        "Compared with previous period: $moodChange" to "మునుపటి కాలంతో పోలిస్తే: $moodChange",
        "Average stress intensity" to "సగటు ఒత్తిడి తీవ్రత",
        "No stress ratings yet" to "ఇంకా ఒత్తిడి రేటింగ్‌లు లేవు",
        "Compared with previous period: $stressChange" to "మునుపటి కాలంతో పోలిస్తే: $stressChange",
        "A difference describes your recorded ratings only; it is not a clinical interpretation." to "ఈ తేడా మీరు నమోదు చేసిన రేటింగ్‌లను మాత్రమే వివరిస్తుంది; ఇది వైద్యపరమైన విశ్లేషణ కాదు.",
        "Sleep records" to "నిద్ర రికార్డులు",
        "Based on the sleep logs you saved during the selected period." to "ఎంచుకున్న కాలంలో మీరు సేవ్ చేసిన నిద్ర నమోదుల ఆధారంగా.",
        "Sleep check-ins" to "నిద్ర చెక్-ఇన్‌లు",
        "Average duration" to "సగటు వ్యవధి",
        "No data" to "డేటా లేదు",
        "Average sleep quality" to "సగటు నిద్ర నాణ్యత",
        "No sleep quality ratings yet" to "ఇంకా నిద్ర నాణ్యత రేటింగ్‌లు లేవు",
        "Compared with previous period: $sleepQualityChange" to "మునుపటి కాలంతో పోలిస్తే: $sleepQualityChange",
        "Sleep duration and quality are shown as separate self-recorded measures; this is not a sleep assessment." to "నిద్ర వ్యవధి, నాణ్యత వేర్వేరు స్వీయ నమోదులుగా చూపబడతాయి; ఇది నిద్ర అంచనా కాదు.",
        "Your last 7 days" to "మీ గత 7 రోజులు",
        "Daily averages from the check-ins you saved. Empty days are left blank." to "మీరు సేవ్ చేసిన చెక్-ఇన్‌ల రోజువారీ సగటులు. నమోదు లేని రోజులు ఖాళీగా ఉంటాయి.",
        "${day.moodCount} mood · ${day.stressCount} stress · ${day.sleepCount} sleep" to "${day.moodCount} మూడ్ · ${day.stressCount} ఒత్తిడి · ${day.sleepCount} నిద్ర",
        "Mood" to "మూడ్",
        "Stress" to "ఒత్తిడి",
        "Sleep" to "నిద్ర",
        "Weekly review" to "వారపు సమీక్ష",
        "A week-by-week view of the ratings you saved. Weeks begin on Monday." to "మీరు సేవ్ చేసిన రేటింగ్‌ల వారాల వారీ వీక్షణ. వారం సోమవారం ప్రారంభమవుతుంది.",
        "Monthly review" to "నెలవారీ సమీక్ష",
        "A month-by-month view of your saved check-ins." to "మీ సేవ్ చేసిన చెక్-ఇన్‌ల నెలవారీ వీక్షణ.",
        "Averages are shown only when you have entries for that measure. Entry totals combine check-ins, not scores." to "ఆ కొలతకు నమోదులు ఉన్నప్పుడే సగటులు చూపబడతాయి. మొత్తం సంఖ్య చెక్-ఇన్‌లను కలుపుతుంది, స్కోర్లను కాదు.",
        "Emotions you recorded most" to "మీరు ఎక్కువగా నమోదు చేసిన భావోద్వేగాలు",
        "Emotion patterns will appear after you save mood check-ins with emotions selected." to "భావోద్వేగాలను ఎంచుకుని మూడ్ చెక్-ఇన్‌లను సేవ్ చేసిన తర్వాత నమూనాలు కనిపిస్తాయి.",
        "${entry.value} entries" to "${entry.value} నమోదులు",
        "How to read these insights" to "ఈ అవగాహనలను ఎలా అర్థం చేసుకోవాలి",
        "These summaries count and average only the entries you recorded. They do not explain why you felt a certain way, predict future feelings, compare you with other people or measure a mental-health condition. Mood and stress ratings are separate and are not treated as equivalent." to "ఈ సారాంశాలు మీరు నమోదు చేసిన అంశాలనే లెక్కించి సగటు చూపుతాయి. మీరు అలా ఎందుకు భావించారో వివరించవు, భవిష్యత్తు భావాలను అంచనా వేయవు, ఇతరులతో పోల్చవు లేదా మానసిక ఆరోగ్య పరిస్థితిని కొలవవు. మూడ్, ఒత్తిడి రేటింగ్‌లు వేర్వేరుగా పరిగణించబడతాయి.",
        "No saved check-ins" to "సేవ్ చేసిన చెక్-ఇన్‌లు లేవు",
        "not enough current-period entries" to "ప్రస్తుత కాలానికి సరిపడ నమోదులు లేవు",
        "no previous-period data" to "మునుపటి కాలానికి డేటా లేదు"
    )
    val hi = mapOf(
        "Your personal insights" to "आपकी व्यक्तिगत जानकारी",
        "Your reflection journey" to "आपकी आत्मचिंतन यात्रा",
        "Saved reflections" to "सहेजे गए आत्मचिंतन",
        "Activities explored" to "देखी गई गतिविधियाँ",
        "Activities revisited" to "दोबारा देखी गई गतिविधियाँ",
        "INSIGHT PERIOD" to "अवलोकन अवधि",
        "Mood check-ins" to "मूड चेक-इन",
        "Stress check-ins" to "तनाव चेक-इन",
        "YOUR SELF-RATINGS" to "आपकी स्वयं की रेटिंग",
        "Average mood intensity" to "औसत मूड तीव्रता",
        "Average stress intensity" to "औसत तनाव तीव्रता",
        "Sleep records" to "नींद के रिकॉर्ड",
        "Sleep check-ins" to "नींद चेक-इन",
        "Average duration" to "औसत अवधि",
        "Average sleep quality" to "औसत नींद गुणवत्ता",
        "Your last 7 days" to "आपके पिछले 7 दिन",
        "Weekly review" to "साप्ताहिक समीक्षा",
        "Monthly review" to "मासिक समीक्षा",
        "Emotions you recorded most" to "आपके द्वारा सबसे अधिक दर्ज भावनाएँ",
        "How to read these insights" to "इन जानकारियों को कैसे समझें",
        "No data" to "कोई डेटा नहीं",
        "No saved check-ins" to "कोई सहेजा गया चेक-इन नहीं",
        "Mood" to "मूड",
        "Stress" to "तनाव",
        "Sleep" to "नींद",
        "No mood ratings yet" to "अभी तक मूड रेटिंग नहीं",
        "No stress ratings yet" to "अभी तक तनाव रेटिंग नहीं",
        "No sleep quality ratings yet" to "अभी तक नींद गुणवत्ता रेटिंग नहीं"
    )
    return when (language) {
        "తెలుగు" -> te[value] ?: value
        "हिन्दी" -> hi[value] ?: value
        else -> value
    }
}

private fun formatSleepDuration(minutes: Double): String {
    val totalMinutes = minutes.toInt().coerceAtLeast(0)
    val hours = totalMinutes / 60
    val remainingMinutes = totalMinutes % 60
    return if (hours > 0) "${hours}h ${remainingMinutes}m" else "${remainingMinutes}m"
}

private fun comparisonText(current: Double?, previous: Double?): String {
    if (current == null) return "not enough current-period entries"
    if (previous == null) return "no previous-period data"
    val difference = current - previous
    val prefix = if (difference > 0) "+" else ""
    return "$prefix${String.format("%.1f", difference)} points"
}

private data class DailyInsight(
    val label: String,
    val moodAverage: Double?,
    val stressAverage: Double?,
    val moodCount: Int,
    val stressCount: Int,
    val sleepQualityAverage: Double?,
    val sleepCount: Int
)

private data class PeriodInsight(
    val label: String,
    val moodAverage: Double?,
    val stressAverage: Double?,
    val sleepAverage: Double?,
    val entryCount: Int
)

@Composable
private fun PeriodInsightRow(period: PeriodInsight) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(period.label, color = InsightInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(insightsText(language, "${period.entryCount} entries"), color = Color.Gray, fontSize = 10.sp)
        }
        val values = listOf(
            "Mood" to period.moodAverage,
            "Stress" to period.stressAverage,
            "Sleep" to period.sleepAverage
        )
        values.forEach { (label, average) ->
            if (average != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, color = InsightPurple, fontSize = 10.sp)
                    Text(String.format("%.1f / 5", average), color = InsightInk, fontSize = 10.sp)
                }
            }
        }
        if (period.entryCount == 0) {
            Text(insightsText(language, "No saved check-ins"), color = Color.Gray, fontSize = 10.sp)
        }
    }
}

@Composable
private fun InsightMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = InsightMist, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(value, color = InsightPurple, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(label, color = InsightInk, fontSize = 11.sp)
        }
    }
}

private fun insightReflectionTitle(activityId: String): String = when {
    activityId.startsWith("values-priorities") -> "Values & priorities"
    activityId.startsWith("strengths-reflection") -> "Personal strengths"
    activityId.startsWith("coping-preferences") -> "Coping preferences"
    activityId.startsWith("emotional-awareness") -> "Emotional intelligence"
    activityId.startsWith("thinking-patterns") -> "Thinking patterns"
    activityId.startsWith("everyday-self-reflection") -> "Everyday self-reflection"
    else -> "Personal reflection"
}
