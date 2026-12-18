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


private fun monthlyReportText(language: String, value: String): String {
    if (language == "తెలుగు") return mapOf(
        "Monthly reports are not enabled for this age group" to "ఈ వయస్సు వారికి నెలవారీ నివేదికలు అందుబాటులో లేవు",
        "Age-appropriate reporting needs specialist review. Your existing records remain stored locally." to "వయస్సుకు తగిన నివేదికలకు నిపుణుల సమీక్ష అవసరం. మీ ప్రస్తుత రికార్డులు ఈ పరికరంలోనే ఉంటాయి.",
        "Your monthly wellness report" to "మీ నెలవారీ శ్రేయస్సు నివేదిక",
        "A calm review of the check-ins and reflections you chose to save over the last 30 days." to "గత 30 రోజుల్లో మీరు సేవ్ చేసిన చెక్-ఇన్‌లు మరియు పరిశీలనల సమీక్ష.",
        "YOUR MONTH AT A GLANCE" to "ఈ నెల ఒక చూపులో",
        "Sleep duration" to "నిద్ర వ్యవధి",
        "Emotions you recorded" to "మీరు నమోదు చేసిన భావోద్వేగాలు",
        "No emotion labels were saved in this period." to "ఈ కాలంలో భావోద్వేగాలు నమోదు కాలేదు.",
        "Export a private PDF" to "ప్రైవేట్ PDF ఎగుమతి",
        "Create a PDF on your device using Android's save-location picker. Nothing is uploaded." to "Android సేవ్ ఎంపికను ఉపయోగించి మీ పరికరంలో PDF సృష్టించండి. ఏదీ అప్‌లోడ్ చేయబడదు.",
        "Export monthly PDF" to "నెలవారీ PDF ఎగుమతి",
        "PDF report saved." to "PDF నివేదిక సేవ్ అయింది.",
        "PDF export cancelled." to "PDF ఎగుమతి రద్దు చేయబడింది.",
        "Could not save the PDF. Please choose another location and try again." to "PDF సేవ్ కాలేదు. మరో ప్రదేశాన్ని ఎంచుకుని మళ్లీ ప్రయత్నించండి.",
        "Unable to open the selected document location." to "ఎంచుకున్న డాక్యుమెంట్ ప్రదేశాన్ని తెరవలేకపోయాం.",
        "No entries" to "నమోదులు లేవు",
        "No sleep records in this period" to "ఈ కాలంలో నిద్ర రికార్డులు లేవు"
    )[value] ?: value
    if (language == "हिन्दी") return mapOf(
        "Monthly reports are not enabled for this age group" to "इस आयु वर्ग के लिए मासिक रिपोर्ट उपलब्ध नहीं हैं",
        "Age-appropriate reporting needs specialist review. Your existing records remain stored locally." to "आयु-अनुकूल रिपोर्ट के लिए विशेषज्ञ समीक्षा आवश्यक है। आपके मौजूदा रिकॉर्ड इसी डिवाइस पर सुरक्षित रहेंगे।",
        "Your monthly wellness report" to "आपकी मासिक स्वास्थ्य रिपोर्ट",
        "A calm review of the check-ins and reflections you chose to save over the last 30 days." to "पिछले 30 दिनों में आपके द्वारा सहेजे गए चेक-इन और चिंतन का सरल सार।",
        "YOUR MONTH AT A GLANCE" to "एक नज़र में आपका महीना",
        "Sleep duration" to "नींद की अवधि",
        "Emotions you recorded" to "आपके दर्ज किए गए भाव",
        "No emotion labels were saved in this period." to "इस अवधि में कोई भाव दर्ज नहीं किया गया।",
        "Export a private PDF" to "निजी PDF निर्यात करें",
        "Create a PDF on your device using Android's save-location picker. Nothing is uploaded." to "Android के सेव विकल्प से अपने डिवाइस पर PDF बनाएँ। कुछ भी अपलोड नहीं होता।",
        "Export monthly PDF" to "मासिक PDF निर्यात करें",
        "PDF report saved." to "PDF रिपोर्ट सहेजी गई।",
        "PDF export cancelled." to "PDF निर्यात रद्द किया गया।",
        "Could not save the PDF. Please choose another location and try again." to "PDF सहेजी नहीं जा सकी। कृपया दूसरी जगह चुनकर फिर प्रयास करें।",
        "Unable to open the selected document location." to "चुना गया दस्तावेज़ स्थान नहीं खुल सका।",
        "No entries" to "कोई प्रविष्टि नहीं",
        "No sleep records in this period" to "इस अवधि में नींद का कोई रिकॉर्ड नहीं"
    )[value] ?: value
    return value
}

private val MonthlyInk = Color(0xFF17243B)
private val MonthlyPurple = Color(0xFF7052A3)
private val MonthlyMist = Color(0xFFEDE7F6)

@Composable
fun MonthlyWellnessReportScreen(
    ageGroup: String,
    moodDao: MoodEntryDao,
    stressDao: StressCheckInDao,
    sleepDao: SleepLogDao,
    reflectionDao: ReflectionSessionDao,
    language: String = "English"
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
                    page.canvas.drawText(monthlyReportText(language, "A-Neuro · Monthly Wellness Report"), margin, y, headingPaint)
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
            Text(monthlyReportText(language, "Monthly reports are not enabled for this age group"), color = MonthlyInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(monthlyReportText(language, "Age-appropriate reporting needs specialist review. Your existing records remain stored locally."), color = Color.Gray, lineHeight = 20.sp)
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text(monthlyReportText(language, "Your monthly wellness report"), color = MonthlyInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(monthlyReportText(language, "A calm review of the check-ins and reflections you chose to save over the last 30 days."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
            Text(monthlyReportText(language, "${currentStartDate.format(DateTimeFormatter.ofPattern(")d MMM"))} – ${today.format(DateTimeFormatter.ofPattern("d MMM yyyy"))}", color = MonthlyPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        item {
            Surface(color = MonthlyMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(monthlyReportText(language, "YOUR MONTH AT A GLANCE"), color = MonthlyPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(monthlyReportText(language, "${currentMoods.size} mood · ${currentStress.size} stress · ${currentSleep.size} sleep check-ins"), color = MonthlyInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(monthlyReportText(language, "${currentReflections.size} saved reflections"), color = MonthlyInk, fontSize = 13.sp)
                }
            }
        }
        item { MonthlyMetricCard("Mood self-ratings", moodAverage, previousMoodAverage, currentMoods.size, "These are your own mood ratings; they are not a judgement.", language) }
        item { MonthlyMetricCard("Stress self-ratings", stressAverage, previousStressAverage, currentStress.size, "Stress is shown separately and is not combined with mood.", language) }
        item { MonthlyMetricCard("Sleep quality", sleepQualityAverage, previousSleepQualityAverage, currentSleep.size, "Quality is self-reported and is not a clinical sleep measure.", language) }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(monthlyReportText(language, "Sleep duration"), color = MonthlyInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(sleepDurationAverage?.let { "${(it / 60).toInt()}h ${(it.toInt() % 60)}m average" } ?: "No sleep records in this period", color = MonthlyPurple, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(monthlyReportText(language, "Emotions you recorded"), color = MonthlyInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (emotionCounts.isEmpty()) Text(monthlyReportText(language, "No emotion labels were saved in this period."), color = Color.Gray, fontSize = 12.sp)
                    emotionCounts.forEach { item -> Text(monthlyReportText(language, "${item.key} · ${item.value} entries"), color = MonthlyInk, fontSize = 13.sp) }
                }
            }
        }
        item {
            Surface(color = MonthlyMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(monthlyReportText(language, "Export a private PDF"), color = MonthlyInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(monthlyReportText(language, "Create a PDF on your device using Android's save-location picker. Nothing is uploaded."), color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                    Button(onClick = {
                        exportLines = reportLines
                        exportLauncher.launch("A-Neuro-Monthly-Wellness-${today}.pdf")
                    }, modifier = Modifier.fillMaxWidth()) { Text(monthlyReportText(language, "Export monthly PDF")) }
                    if (exportStatus.isNotBlank()) Text(exportStatus, color = MonthlyPurple, fontSize = 12.sp)
                }
            }
        }
        item {
            Text(monthlyReportText(language, "The previous-period comparison covers the 30 days immediately before this report. Changes do not establish causes or indicate a diagnosis. Your PDF may contain sensitive information; save it somewhere private."), color = Color.Gray, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun MonthlyMetricCard(title: String, current: Double?, previous: Double?, count: Int, note: String, language: String) {
    val comparison = when {
        current == null -> "No entries in this period"
        previous == null -> "No earlier-period comparison available"
        kotlin.math.abs(current - previous) < 0.05 -> "About the same as the previous 30 days"
        else -> String.format("%+.1f points vs previous 30 days", current - previous)
    }
    Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(monthlyReportText(language, title), color = MonthlyInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(monthlyReportText(language, current?.let { String.format("%.1f / 5", it) } ?: "No entries"), color = MonthlyPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(monthlyReportText(language, "${count} saved record(s) · ${comparison}"), color = Color.Gray, fontSize = 11.sp)
            Text(monthlyReportText(language, note), color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}
