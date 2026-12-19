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


private fun weeklyReportText(language: String, value: String): String {
    if (language == "తెలుగు") return mapOf(
        "Weekly reports are not enabled for this age group" to "ఈ వయస్సు వారికి వారపు నివేదికలు అందుబాటులో లేవు",
        "Age-appropriate reporting needs specialist review. Your existing records remain stored locally." to "వయస్సుకు తగిన నివేదికలకు నిపుణుల సమీక్ష అవసరం. మీ ప్రస్తుత రికార్డులు ఈ పరికరంలోనే ఉంటాయి.",
        "Your weekly growth report" to "మీ వారపు అభివృద్ధి నివేదిక",
        "A simple look at the entries and steps you chose to record." to "మీరు నమోదు చేసిన వివరాలు మరియు చిన్న అడుగుల సమీక్ష.",
        "YOUR WEEK AT A GLANCE" to "మీ వారం ఒక చూపులో",
        "Mood" to "మూడ్", "Stress" to "ఒత్తిడి", "Sleep" to "నిద్ర", "Reflections" to "ఆత్మపరిశీలనలు",
        "Mood check-ins" to "మూడ్ చెక్-ఇన్‌లు",
        "Add a mood check-in whenever you want to record how you feel." to "మీ భావాలను నమోదు చేయాలనుకున్నప్పుడు మూడ్ చెక్-ఇన్ జోడించండి.",
        "Stress check-ins" to "ఒత్తిడి చెక్-ఇన్‌లు",
        "You have no stress ratings recorded for this week." to "ఈ వారానికి ఒత్తిడి రేటింగ్‌లు నమోదు కాలేదు.",
        "Sleep records" to "నిద్ర రికార్డులు",
        "Sleep summaries appear when you choose to log your sleep." to "మీరు నిద్రను నమోదు చేసినప్పుడు నిద్ర సారాంశం కనిపిస్తుంది.",
        "Emotions you chose to record" to "మీరు నమోదు చేయాలని ఎంచుకున్న భావోద్వేగాలు",
        "No emotion labels were saved in this week's mood check-ins." to "ఈ వారం మూడ్ చెక్-ఇన్‌లలో భావోద్వేగాలు సేవ్ కాలేదు.",
        "Your reflections" to "మీ ఆత్మపరిశీలనలు",
        "No saved reflections this week. You can explore a guided reflection whenever it feels useful." to "ఈ వారం సేవ్ చేసిన ఆత్మపరిశీలనలు లేవు. అవసరమనిపించినప్పుడు మార్గదర్శక ఆత్మపరిశీలనను ప్రయత్నించండి.",
        "Personal growth goals" to "వ్యక్తిగత అభివృద్ధి లక్ష్యాలు",
        "No goals were updated in this seven-day period. Small steps count, and you can update progress whenever you choose." to "ఈ ఏడు రోజుల్లో లక్ష్యాలు నవీకరించబడలేదు. చిన్న అడుగులూ ముఖ్యమే; మీకు నచ్చినప్పుడు పురోగతిని నవీకరించండి.",
        "A moment to reflect" to "ఆలోచించడానికి ఒక క్షణం",
        "You can write about it in your journal or turn it into a personal growth goal." to "దాని గురించి మీ జర్నల్‌లో రాయండి లేదా వ్యక్తిగత అభివృద్ధి లక్ష్యంగా మార్చండి.",
        "Which small action, experience or moment from this week would you like to carry into next week?" to "ఈ వారం నుంచి వచ్చే వారంలో కొనసాగించాలనుకునే చిన్న చర్య, అనుభవం లేదా క్షణం ఏది?",
        "This report describes only the records saved on this device during the selected week. It does not explain causes, predict outcomes, diagnose conditions or replace professional care." to "ఈ నివేదిక ఈ వారంలో ఈ పరికరంలో సేవ్ చేసిన నమోదులను మాత్రమే వివరిస్తుంది. ఇది కారణాలను వివరించదు, ఫలితాలను అంచనా వేయదు, నిర్ధారణ చేయదు లేదా వృత్తిపరమైన సహాయానికి ప్రత్యామ్నాయం కాదు."
    )[value] ?: value
    if (language == "हिन्दी") return mapOf(
        "Weekly reports are not enabled for this age group" to "इस आयु वर्ग के लिए साप्ताहिक रिपोर्ट उपलब्ध नहीं हैं",
        "Age-appropriate reporting needs specialist review. Your existing records remain stored locally." to "आयु-अनुकूल रिपोर्ट के लिए विशेषज्ञ समीक्षा आवश्यक है। आपके मौजूदा रिकॉर्ड इसी डिवाइस पर सुरक्षित रहेंगे।",
        "Your weekly growth report" to "आपकी साप्ताहिक विकास रिपोर्ट",
        "A simple look at the entries and steps you chose to record." to "आपके द्वारा दर्ज की गई प्रविष्टियों और छोटे कदमों का सरल सार।",
        "YOUR WEEK AT A GLANCE" to "एक नज़र में आपका सप्ताह",
        "Mood" to "मूड", "Stress" to "तनाव", "Sleep" to "नींद", "Reflections" to "चिंतन",
        "Mood check-ins" to "मूड चेक-इन",
        "Add a mood check-in whenever you want to record how you feel." to "जब भी आप अपनी भावना दर्ज करना चाहें, मूड चेक-इन जोड़ें।",
        "Stress check-ins" to "तनाव चेक-इन",
        "You have no stress ratings recorded for this week." to "इस सप्ताह तनाव की कोई रेटिंग दर्ज नहीं है।",
        "Sleep records" to "नींद के रिकॉर्ड",
        "Sleep summaries appear when you choose to log your sleep." to "जब आप अपनी नींद दर्ज करेंगे, तब सारांश दिखाई देगा।",
        "Emotions you chose to record" to "आपके द्वारा दर्ज की गई भावनाएँ",
        "No emotion labels were saved in this week's mood check-ins." to "इस सप्ताह के मूड चेक-इन में कोई भावना दर्ज नहीं हुई।",
        "Your reflections" to "आपके चिंतन",
        "No saved reflections this week. You can explore a guided reflection whenever it feels useful." to "इस सप्ताह कोई चिंतन सहेजा नहीं गया। उपयोगी लगे तो निर्देशित चिंतन आज़माएँ।",
        "Personal growth goals" to "व्यक्तिगत विकास लक्ष्य",
        "No goals were updated in this seven-day period. Small steps count, and you can update progress whenever you choose." to "इन सात दिनों में कोई लक्ष्य अपडेट नहीं हुआ। छोटे कदम भी मायने रखते हैं; जब चाहें प्रगति अपडेट करें।",
        "A moment to reflect" to "चिंतन का एक पल",
        "You can write about it in your journal or turn it into a personal growth goal." to "आप इसे अपनी डायरी में लिख सकते हैं या व्यक्तिगत विकास लक्ष्य बना सकते हैं।",
        "Which small action, experience or moment from this week would you like to carry into next week?" to "इस सप्ताह की कौन-सी छोटी गतिविधि, अनुभव या पल आप अगले सप्ताह भी जारी रखना चाहेंगे?",
        "This report describes only the records saved on this device during the selected week. It does not explain causes, predict outcomes, diagnose conditions or replace professional care." to "यह रिपोर्ट केवल इस सप्ताह इस डिवाइस पर सहेजे गए रिकॉर्ड बताती है। यह कारण नहीं बताती, परिणामों की भविष्यवाणी नहीं करती, निदान नहीं करती और पेशेवर सहायता का विकल्प नहीं है।"
    )[value] ?: value
    return value
}

private fun weeklyReportDynamicText(language: String, value: String): String {
    val reflectionCount = Regex("""You saved (\\d+) reflection\\(s\\) this week\\.""").matchEntire(value)
    if (reflectionCount != null) return when (language) {
        "తెలుగు" -> "ఈ వారం మీరు ${reflectionCount.groupValues[1]} ఆత్మపరిశీలనలు సేవ్ చేశారు."
        "हिन्दी" -> "इस सप्ताह आपने ${reflectionCount.groupValues[1]} चिंतन सहेजे।"
        else -> value
    }
    val goalCount = Regex("""(\\d+) saved goals · (\\d+) marked complete""").matchEntire(value)
    if (goalCount != null) return when (language) {
        "తెలుగు" -> "${goalCount.groupValues[1]} సేవ్ చేసిన లక్ష్యాలు · ${goalCount.groupValues[2]} పూర్తయ్యాయి"
        "हिन्दी" -> "${goalCount.groupValues[1]} सहेजे गए लक्ष्य · ${goalCount.groupValues[2]} पूरे हुए"
        else -> value
    }
    val entryCount = Regex("""(\\d+) entries""").matchEntire(value)
    if (entryCount != null) return when (language) {
        "తెలుగు" -> "${entryCount.groupValues[1]} నమోదులు"
        "हिन्दी" -> "${entryCount.groupValues[1]} प्रविष्टियाँ"
        else -> value
    }
    val moodAverage = Regex("""Average of (\\d+) self-ratings you saved\\. This is a summary of your entries, not a judgement\\.""").matchEntire(value)
    if (moodAverage != null) return when (language) {
        "తెలుగు" -> "మీరు సేవ్ చేసిన ${moodAverage.groupValues[1]} స్వీయ-రేటింగ్‌ల సగటు. ఇది మీ నమోదుల సారాంశం మాత్రమే; తీర్పు కాదు."
        "हिन्दी" -> "आपके सहेजे गए ${moodAverage.groupValues[1]} स्वयं-रेटिंग का औसत। यह केवल आपकी प्रविष्टियों का सार है, कोई निर्णय नहीं।"
        else -> value
    }
    val stressAverage = Regex("""Average of (\\d+) self-ratings\\. Stress and mood are shown separately and are not treated as equivalent\\.""").matchEntire(value)
    if (stressAverage != null) return when (language) {
        "తెలుగు" -> "${stressAverage.groupValues[1]} స్వీయ-రేటింగ్‌ల సగటు. ఒత్తిడి మరియు మూడ్ వేర్వేరుగా చూపబడతాయి."
        "हिन्दी" -> "${stressAverage.groupValues[1]} स्वयं-रेटिंग का औसत। तनाव और मूड अलग-अलग दिखाए जाते हैं।"
        else -> value
    }
    val sleepAverage = Regex("""Average duration from (\\d+) saved sleep record\\(s\\)\\. Average self-rated sleep quality: ([0-9.]+) / 5\\.""").matchEntire(value)
    if (sleepAverage != null) return when (language) {
        "తెలుగు" -> "${sleepAverage.groupValues[1]} సేవ్ చేసిన నిద్ర నమోదుల సగటు వ్యవధి. స్వీయ-రేటింగ్ నిద్ర నాణ్యత సగటు: ${sleepAverage.groupValues[2]} / 5."
        "हिन्दी" -> "${sleepAverage.groupValues[1]} सहेजे गए नींद रिकॉर्ड की औसत अवधि। स्वयं-रेटेड नींद गुणवत्ता का औसत: ${sleepAverage.groupValues[2]} / 5।"
        else -> value
    }
    return value
}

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
    goalDao: GrowthGoalDao,
    language: String = "English"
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
    val dateLocale = when (language) { "తెలుగు" -> java.util.Locale("te", "IN"); "हिन्दी" -> java.util.Locale("hi", "IN"); else -> java.util.Locale.getDefault() }\n    val dateLabel = today.format(DateTimeFormatter.ofPattern("d MMM yyyy", dateLocale))

    if (!adult) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(weeklyReportText(language, "Weekly reports are not enabled for this age group"), color = ReportInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(weeklyReportText(language, "Age-appropriate reporting needs specialist review. Your existing records remain stored locally."), color = Color.Gray, lineHeight = 20.sp)
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text(weeklyReportText(language, "Your weekly growth report"), color = ReportInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(weeklyReportText(language, "A simple look at the entries and steps you chose to record."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
            Text(when (language) { "తెలుగు" -> "గత 7 రోజులు · ముగింపు ${dateLabel}"; "हिन्दी" -> "पिछले 7 दिन · समाप्ति ${dateLabel}"; else -> "Last 7 days · Ending ${dateLabel}" }, color = ReportPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        item {
            Surface(color = ReportMist, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(weeklyReportText(language, "YOUR WEEK AT A GLANCE"), color = ReportPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ReportStat("Mood", weekMoods.size.toString(), language)
                        ReportStat("Stress", weekStress.size.toString(), language)
                        ReportStat("Sleep", weekSleep.size.toString(), language)
                        ReportStat("Reflections", weekReflections.size.toString(), language)
                    }
                }
            }
        }
        item {
            ReportCard("Mood check-ins", moodAverage?.let { String.format("%.1f / 5", it) } ?: "No entries this week",
                if (moodAverage == null) "Add a mood check-in whenever you want to record how you feel." else weeklyReportDynamicText(language, "Average of ${weekMoods.size} self-ratings you saved. This is a summary of your entries, not a judgement."), language)
        }
        item {
            ReportCard("Stress check-ins", stressAverage?.let { String.format("%.1f / 5", it) } ?: "No entries this week",
                if (stressAverage == null) "You have no stress ratings recorded for this week." else weeklyReportDynamicText(language, "Average of ${weekStress.size} self-ratings. Stress and mood are shown separately and are not treated as equivalent."), language)
        }
        item {
            ReportCard("Sleep records", sleepAverage?.let { "${(it / 60).toInt()}h ${(it.toInt() % 60)}m average" } ?: "No entries this week",
                if (sleepAverage == null) "Sleep summaries appear when you choose to log your sleep." else weeklyReportDynamicText(language, "Average duration from ${weekSleep.size} saved sleep record(s). Average self-rated sleep quality: ${String.format("%.1f", sleepQualityAverage)} / 5."), language)
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(weeklyReportText(language, "Emotions you chose to record"), color = ReportInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (emotionCounts.isEmpty()) Text(weeklyReportText(language, "No emotion labels were saved in this week's mood check-ins."), color = Color.Gray, fontSize = 12.sp)
                    emotionCounts.forEach { entry ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(entry.key, color = ReportInk, fontSize = 13.sp)
                            Text(weeklyReportDynamicText(language, "${entry.value} entries"), color = ReportPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        LinearProgressIndicator(progress = { entry.value.toFloat() / emotionCounts.first().value.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth(), color = ReportTeal)
                    }
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(weeklyReportText(language, "Your reflections"), color = ReportInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(if (weekReflections.isEmpty()) weeklyReportText(language, "No saved reflections this week. You can explore a guided reflection whenever it feels useful.") else weeklyReportDynamicText(language, "You saved ${weekReflections.size} reflection(s) this week."), color = ReportInk, fontSize = 13.sp)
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
                    Text(weeklyReportText(language, "Personal growth goals"), color = ReportInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    val completed = goals.count { it.progressPercent >= 100 }
                    Text(weeklyReportDynamicText(language, "${goals.size} saved goals · ${completed} marked complete"), color = ReportInk, fontSize = 13.sp)
                    if (updatedGoals.isEmpty()) Text(weeklyReportText(language, "No goals were updated in this seven-day period. Small steps count, and you can update progress whenever you choose."), color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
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
                    Text(weeklyReportText(language, "A moment to reflect"), color = ReportInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(weeklyReportText(language, "Which small action, experience or moment from this week would you like to carry into next week?"), color = ReportInk, fontSize = 13.sp, lineHeight = 19.sp)
                    Text(weeklyReportText(language, "You can write about it in your journal or turn it into a personal growth goal."), color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
        item {
            Text(weeklyReportText(language, "This report describes only the records saved on this device during the selected week. It does not explain causes, predict outcomes, diagnose conditions or replace professional care."), color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun ReportStat(label: String, value: String, language: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, color = ReportPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(weeklyReportText(language, label), color = ReportInk, fontSize = 9.sp)
    }
}

@Composable
private fun ReportCard(title: String, value: String, detail: String, language: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(weeklyReportText(language, title), color = ReportInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(value, color = ReportPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(weeklyReportText(language, detail), color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}
