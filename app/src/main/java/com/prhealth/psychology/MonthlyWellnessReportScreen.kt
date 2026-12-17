package com.prhealth.psychology

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prhealth.psychology.data.local.MoodEntryDao
import com.prhealth.psychology.data.local.ReflectionSessionDao
import com.prhealth.psychology.data.local.SleepLogDao
import com.prhealth.psychology.data.local.StressCheckInDao
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val MonthlyInk = Color(0xFF17243B)
private val MonthlyPurple = Color(0xFF7052A3)
private val MonthlyMist = Color(0xFFEDE7F6)

@Composable
fun MonthlyWellnessReportScreen(
    ageGroup: String,
    moodDao: MoodEntryDao,
    stressDao: StressCheckInDao,
    sleepDao: SleepLogDao,
    reflectionDao: ReflectionSessionDao
) {
    val moods by moodDao.observeAll().collectAsState(initial = emptyList())
    val stresses by stressDao.observeAll().collectAsState(initial = emptyList())
    val sleeps by sleepDao.observeAll().collectAsState(initial = emptyList())
    val reflections by reflectionDao.observeAll().collectAsState(initial = emptyList())
    val context = LocalContext.current
    var exportLines by remember { mutableStateOf<List<String>>(emptyList()) }
    var exportStatus by remember { mutableStateOf("") }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri: Uri? ->
        if (uri != null) {
            exportStatus = try {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    val document = PdfDocument()
                    val pageWidth = 595
                    val pageHeight = 842
                    val margin = 48f
                    val lineHeight = 22f
                    val paint = Paint().apply { textSize = 11f; color = android.graphics.Color.DKGRAY; isAntiAlias = true }
                    val headingPaint = Paint().apply { textSize = 19f; color = android.graphics.Color.rgb(65, 48, 100); isFakeBoldText = true; isAntiAlias = true }
                    var pageNumber = 1
                    var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    var y = 58f
                    page.canvas.drawText("A-Neuro · Monthly Wellness Report", margin, y, headingPaint)
                    y += 34f
                    exportLines.forEachIndexed { index, line ->
                        if (y > pageHeight - 55f) {
                            document.finishPage(page)
                            pageNumber++
                            page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                            y = 58f
                        }
                        val linePaint = if (index == 0) headingPaint else paint
                        val maxChars = if (index == 0) 48 else 88
                        line.chunked(maxChars).forEach { part ->
                            if (y > pageHeight - 55f) {
                                document.finishPage(page)
                                pageNumber++
                                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                                y = 58f
                            }
                            page.canvas.drawText(part, margin, y, linePaint)
                            y += lineHeight
                        }
                    }
                    document.finishPage(page)
                    document.writeTo(output)
                    document.close()
                } ?: error("Unable to open the selected document location.")
                "PDF report saved."
            } catch (error: Exception) {
                "Could not save the PDF. Please choose another location and try again."
            }
        } else {
            exportStatus = "PDF export cancelled."
        }
    }

    val adult = ageGroup == "18 years or older"
    val today = LocalDate.now()
    val zone = remember { ZoneId.systemDefault() }
    val currentStartDate = today.minusDays(29)
    val previousStartDate = today.minusDays(59)
    val currentStart = currentStartDate.atStartOfDay(zone).toInstant().toEpochMilli()
    val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val previousStart = previousStartDate.atStartOfDay(zone).toInstant().toEpochMilli()
    val currentMoods = moods.filter { it.createdAtEpochMillis in currentStart until end }
    val previousMoods = moods.filter { it.createdAtEpochMillis in previousStart until currentStart }
    val currentStress = stresses.filter { it.createdAtEpochMillis in currentStart until end }
    val previousStress = stresses.filter { it.createdAtEpochMillis in previousStart until currentStart }
    val currentSleep = sleeps.filter { it.sleepDateEpochMillis in currentStart until end }
    val previousSleep = sleeps.filter { it.sleepDateEpochMillis in previousStart until currentStart }
    val currentReflections = reflections.filter { it.completedAtEpochMillis in currentStart until end }
    val moodAverage = currentMoods.takeIf { it.isNotEmpty() }?.map { it.intensity }?.average()
    val previousMoodAverage = previousMoods.takeIf { it.isNotEmpty() }?.map { it.intensity }?.average()
    val stressAverage = currentStress.takeIf { it.isNotEmpty() }?.map { it.level }?.average()
    val previousStressAverage = previousStress.takeIf { it.isNotEmpty() }?.map { it.level }?.average()
    val sleepQualityAverage = currentSleep.takeIf { it.isNotEmpty() }?.map { it.quality }?.average()
    val previousSleepQualityAverage = previousSleep.takeIf { it.isNotEmpty() }?.map { it.quality }?.average()
    val sleepDurationAverage = currentSleep.takeIf { it.isNotEmpty() }?.map { it.durationMinutes }?.average()
    val emotionCounts = currentMoods.flatMap { it.emotions.split("|").map(String::trim).filter(String::isNotBlank) }
        .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(5)

    fun rating(value: Double?): String = value?.let { String.format("%.1f / 5", it) } ?: "No entries"
    fun change(current: Double?, previous: Double?): String = when {
        current == null -> "No current-period entries"
        previous == null -> "No earlier-period comparison"
        kotlin.math.abs(current - previous) < 0.05 -> "About the same as the previous 30 days"
        else -> String.format("%+.1f points vs previous 30 days", current - previous)
    }

    val reportLines = remember(today, currentMoods, previousMoods, currentStress, previousStress, currentSleep, previousSleep, currentReflections, moodAverage, previousMoodAverage, stressAverage, previousStressAverage, sleepQualityAverage, previousSleepQualityAverage, sleepDurationAverage, emotionCounts) {
        buildList {
            add("Period: ${currentStartDate.format(DateTimeFormatter.ofPattern("d MMM yyyy"))} – ${today.format(DateTimeFormatter.ofPattern("d MMM yyyy"))}")
            add("")
            add("YOUR CHECK-INS")
            add("Mood: ${currentMoods.size} entries · Average: ${rating(moodAverage)} · ${change(moodAverage, previousMoodAverage)}")
            add("Stress: ${currentStress.size} entries · Average: ${rating(stressAverage)} · ${change(stressAverage, previousStressAverage)}")
            add("Sleep: ${currentSleep.size} records · Quality: ${rating(sleepQualityAverage)} · ${change(sleepQualityAverage, previousSleepQualityAverage)}")
            add("Average sleep duration: ${sleepDurationAverage?.let { "${(it / 60).toInt()}h ${(it.toInt() % 60)}m" } ?: "No entries"}")
            add("Saved reflections: ${currentReflections.size}")
            add("")
            add("EMOTIONS YOU CHOSE TO RECORD")
            if (emotionCounts.isEmpty()) add("No emotion labels recorded in this period.")
            emotionCounts.forEach { add("${it.key}: ${it.value} entries") }
            add("")
            add("ABOUT THIS REPORT")
            add("This report summarises self-reported records saved in A-Neuro on this device.")
            add("It does not diagnose, predict conditions, establish causes or replace professional care.")
            add("Comparisons are descriptive only. Missing records are not treated as negative results.")
            add("Keep this PDF private: it may contain sensitive personal wellness information.")
        }
    }

    if (!adult) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Monthly reports are not enabled for this age group", color = MonthlyInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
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
            Text("Your monthly wellness report", color = MonthlyInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("A calm review of the check-ins and reflections you chose to save over the last 30 days.", color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
            Text("${currentStartDate.format(DateTimeFormatter.ofPattern("d MMM"))} – ${today.format(DateTimeFormatter.ofPattern("d MMM yyyy"))}", color = MonthlyPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        item {
            Surface(color = MonthlyMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("YOUR MONTH AT A GLANCE", color = MonthlyPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("${currentMoods.size} mood · ${currentStress.size} stress · ${currentSleep.size} sleep check-ins", color = MonthlyInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("${currentReflections.size} saved reflections", color = MonthlyInk, fontSize = 13.sp)
                }
            }
        }
        item { MonthlyMetricCard("Mood self-ratings", moodAverage, previousMoodAverage, currentMoods.size, "These are your own mood ratings; they are not a judgement.") }
        item { MonthlyMetricCard("Stress self-ratings", stressAverage, previousStressAverage, currentStress.size, "Stress is shown separately and is not combined with mood.") }
        item { MonthlyMetricCard("Sleep quality", sleepQualityAverage, previousSleepQualityAverage, currentSleep.size, "Quality is self-reported and is not a clinical sleep measure.") }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sleep duration", color = MonthlyInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(sleepDurationAverage?.let { "${(it / 60).toInt()}h ${(it.toInt() % 60)}m average" } ?: "No sleep records in this period", color = MonthlyPurple, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Emotions you recorded", color = MonthlyInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (emotionCounts.isEmpty()) Text("No emotion labels were saved in this period.", color = Color.Gray, fontSize = 12.sp)
                    emotionCounts.forEach { item -> Text("${item.key} · ${item.value} entries", color = MonthlyInk, fontSize = 13.sp) }
                }
            }
        }
        item {
            Surface(color = MonthlyMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Export a private PDF", color = MonthlyInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Create a PDF on your device using Android's save-location picker. Nothing is uploaded.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                    Button(onClick = {
                        exportLines = reportLines
                        exportLauncher.launch("A-Neuro-Monthly-Wellness-${today}.pdf")
                    }, modifier = Modifier.fillMaxWidth()) { Text("Export monthly PDF") }
                    if (exportStatus.isNotBlank()) Text(exportStatus, color = MonthlyPurple, fontSize = 12.sp)
                }
            }
        }
        item {
            Text("The previous-period comparison covers the 30 days immediately before this report. Changes do not establish causes or indicate a diagnosis. Your PDF may contain sensitive information; save it somewhere private.", color = Color.Gray, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun MonthlyMetricCard(title: String, current: Double?, previous: Double?, count: Int, note: String) {
    val comparison = when {
        current == null -> "No entries in this period"
        previous == null -> "No earlier-period comparison available"
        kotlin.math.abs(current - previous) < 0.05 -> "About the same as the previous 30 days"
        else -> String.format("%+.1f points vs previous 30 days", current - previous)
    }
    Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = MonthlyInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(current?.let { String.format("%.1f / 5", it) } ?: "No entries", color = MonthlyPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text("${count} saved record(s) · ${comparison}", color = Color.Gray, fontSize = 11.sp)
            Text(note, color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}
