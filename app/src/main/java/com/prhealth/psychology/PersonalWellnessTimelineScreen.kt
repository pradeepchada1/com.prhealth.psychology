package com.prhealth.psychology

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prhealth.psychology.data.local.*
import java.text.DateFormat
import java.util.Date
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.combine

private data class WellnessTimelineEvent(
    val timestamp: Long,
    val category: String,
    val title: String,
    val detail: String
)

private fun timelineText(language: String, value: String): String = when (value) {
    "Your wellness timeline" -> uiText(language, value, "మీ శ్రేయస్సు కాలక్రమం", "आपकी कल्याण समयरेखा")
    "A chronological view of the moments and progress you chose to record." -> uiText(language, value, "మీరు నమోదు చేసిన అనుభవాలు మరియు పురోగతిని కాలక్రమంలో చూడండి.", "आपके दर्ज किए गए अनुभवों और प्रगति का क्रमवार दृश्य।")
    "TIME PERIOD" -> uiText(language, value, "కాల వ్యవధి", "समय अवधि")
    "7 days" -> uiText(language, value, "7 రోజులు", "7 दिन")
    "30 days" -> uiText(language, value, "30 రోజులు", "30 दिन")
    "All time" -> uiText(language, value, "మొత్తం కాలం", "पूरा समय")
    "recorded moments" -> uiText(language, value, "నమోదైన సందర్భాలు", "दर्ज किए गए पल")
    "Your timeline will grow with you" -> uiText(language, value, "మీ నమోదులతో మీ కాలక్రమం పెరుగుతుంది", "आपकी समयरेखा आपके साथ बढ़ेगी")
    "When you save mood or stress check-ins, sleep logs, reflections, journal entries, goals or daily practices, they will appear here." -> uiText(language, value, "మూడ్ లేదా ఒత్తిడి నమోదు, నిద్ర వివరాలు, ఆలోచనలు, జర్నల్, లక్ష్యాలు లేదా రోజువారీ అభ్యాసాలను సేవ్ చేస్తే అవి ఇక్కడ కనిపిస్తాయి.", "मूड या तनाव चेक-इन, नींद लॉग, चिंतन, जर्नल, लक्ष्य या दैनिक अभ्यास सहेजने पर वे यहाँ दिखाई देंगे।")
    "This timeline brings together existing on-device records. It does not interpret events, infer causes or provide a mental-health assessment. Your entries remain on this device." -> uiText(language, value, "ఈ కాలక్రమం పరికరంలో ఉన్న నమోదులను మాత్రమే చూపిస్తుంది. ఇది సంఘటనలకు అర్థం చెప్పదు, కారణాలను ఊహించదు లేదా మానసిక ఆరోగ్య అంచనా ఇవ్వదు. మీ నమోదులు ఈ పరికరంలోనే ఉంటాయి.", "यह समयरेखा डिवाइस पर मौजूद रिकॉर्ड को एक साथ दिखाती है। यह घटनाओं की व्याख्या, कारणों का अनुमान या मानसिक स्वास्थ्य आकलन नहीं करती। आपकी प्रविष्टियाँ इसी डिवाइस पर रहती हैं।")
    "Mood" -> uiText(language, value, "మూడ్", "मूड")
    "Stress" -> uiText(language, value, "ఒత్తిడి", "तनाव")
    "Sleep" -> uiText(language, value, "నిద్ర", "नींद")
    "Reflection" -> uiText(language, value, "ఆత్మపరిశీలన", "चिंतन")
    "Journal" -> uiText(language, value, "జర్నల్", "जर्नल")
    "Growth" -> uiText(language, value, "ఎదుగుదల", "विकास")
    "Milestone" -> uiText(language, value, "మైలురాయి", "उपलब्धि")
    "Practice" -> uiText(language, value, "అభ్యాసం", "अभ्यास")
    "Mood check-in" -> uiText(language, value, "మూడ్ నమోదు", "मूड चेक-इन")
    "Stress check-in" -> uiText(language, value, "ఒత్తిడి నమోదు", "तनाव चेक-इन")
    "Sleep log" -> uiText(language, value, "నిద్ర నమోదు", "नींद लॉग")
    "Strengths Explorer" -> uiText(language, value, "బలాల అన్వేషణ", "ताकत की खोज")
    "Personal Values" -> uiText(language, value, "వ్యక్తిగత విలువలు", "व्यक्तिगत मूल्य")
    "Confidence & Self-esteem" -> uiText(language, value, "ఆత్మవిశ్వాసం & ఆత్మగౌరవం", "आत्मविश्वास और आत्मसम्मान")
    "Emotional intelligence reflection" -> uiText(language, value, "భావోద్వేగ అవగాహన ఆత్మపరిశీలన", "भावनात्मक समझ चिंतन")
    "Thinking patterns reflection" -> uiText(language, value, "ఆలోచనా విధానాల ఆత్మపరిశీలన", "सोच के पैटर्न पर चिंतन")
    "Guided reflection" -> uiText(language, value, "మార్గదర్శక ఆత్మపరిశీలన", "निर्देशित चिंतन")
    "Daily psychology practice" -> uiText(language, value, "రోజువారీ మనోవిజ్ఞాన అభ్యాసం", "दैनिक मनोविज्ञान अभ्यास")
    "Journal entry" -> uiText(language, value, "జర్నల్ నమోదు", "जर्नल प्रविष्टि")
    else -> value
}

@Composable
fun PersonalWellnessTimelineScreen(
    moodDao: MoodEntryDao,
    stressDao: StressCheckInDao,
    sleepDao: SleepLogDao,
    reflectionDao: ReflectionSessionDao,
    journalDao: JournalEntryDao,
    growthGoalDao: GrowthGoalDao,
    language: String = "English"
) {
    val moods by moodDao.observeAll().collectAsState(initial = emptyList())
    val stresses by stressDao.observeAll().collectAsState(initial = emptyList())
    val sleeps by sleepDao.observeAll().collectAsState(initial = emptyList())
    val reflections by reflectionDao.observeAll().collectAsState(initial = emptyList())
    val journalEntries by journalDao.observeAll().collectAsState(initial = emptyList())
    val goals by growthGoalDao.observeAll().collectAsState(initial = emptyList())
    val context = androidx.compose.ui.platform.LocalContext.current
    val practicePrefs = remember(context) {
        context.getSharedPreferences("aneuro_daily_practice", android.content.Context.MODE_PRIVATE)
    }
    var practiceDates by remember(practicePrefs) {
        mutableStateOf(practicePrefs.getStringSet("completed_dates", emptySet())?.toSet().orEmpty())
    }
    DisposableEffect(practicePrefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == "completed_dates") {
                practiceDates = practicePrefs.getStringSet("completed_dates", emptySet())?.toSet().orEmpty()
            }
        }
        practicePrefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { practicePrefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    var range by remember { mutableStateOf("30 days") }
    val now = System.currentTimeMillis()
    val zone = ZoneId.systemDefault()
    val start = when (range) {
        "7 days" -> now - 7L * 24 * 60 * 60 * 1000
        "30 days" -> now - 30L * 24 * 60 * 60 * 1000
        else -> 0L
    }
    val events = buildList {
        moods.forEach { add(WellnessTimelineEvent(it.createdAtEpochMillis, "Mood", "Mood check-in: ${it.mood}", "Intensity ${it.intensity}/5" + it.emotions.takeIf(String::isNotBlank)?.let { value -> " · ${value.replace("|", ", ")}" }.orEmpty())) }
        stresses.forEach { add(WellnessTimelineEvent(it.createdAtEpochMillis, "Stress", "Stress check-in", "Self-rating ${it.level}/5 · ${it.feeling}")) }
        sleeps.forEach { add(WellnessTimelineEvent(it.createdAtEpochMillis, "Sleep", "Sleep log", "${it.durationMinutes / 60}h ${it.durationMinutes % 60}m · Quality ${it.quality}/5 · ${it.morningFeeling}")) }
        reflections.forEach {
            val label = when {
                it.activityId.startsWith("self-discovery-strengths") -> "Strengths Explorer"
                it.activityId.startsWith("self-discovery-values") -> "Personal Values"
                it.activityId.startsWith("self-discovery-confidence") -> "Confidence & Self-esteem"
                it.activityId.startsWith("emotional-awareness") -> "Emotional intelligence reflection"
                it.activityId.startsWith("thinking-patterns") -> "Thinking patterns reflection"
                else -> "Guided reflection"
            }
            add(WellnessTimelineEvent(it.completedAtEpochMillis, "Reflection", label, "A reflection was saved to your history."))
        }
        journalEntries.forEach { add(WellnessTimelineEvent(it.updatedAtEpochMillis, "Journal", it.title.ifBlank { "Journal entry" }, "Your ${it.entryType.lowercase().replace('_', ' ')} entry was saved or updated.")) }
        goals.forEach { goal ->
            add(WellnessTimelineEvent(goal.createdAtEpochMillis, "Growth", "Goal added: ${goal.title}", "${goal.category} · Current progress ${goal.progressPercent}%"))
            if (goal.progressPercent >= 100 && goal.updatedAtEpochMillis >= goal.createdAtEpochMillis) {
                add(WellnessTimelineEvent(goal.updatedAtEpochMillis, "Milestone", "Goal completed: ${goal.title}", "Marked complete in your growth planner."))
            }
        }
        practiceDates.forEach { value ->
            val date = runCatching { LocalDate.parse(value) }.getOrNull()
            if (date != null) {
                val timestamp = date.atStartOfDay(zone).toInstant().toEpochMilli()
                add(WellnessTimelineEvent(timestamp, "Practice", "Daily psychology practice", "You marked a daily practice as completed."))
            }
        }
    }.filter { it.timestamp in start..now }.sortedByDescending { it.timestamp }

    Column(Modifier.fillMaxSize().background(Color(0xFFFAF9FC))) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            item {
                Text(timelineText(language, "Your wellness timeline"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Color(0xFF17243B))
                Text(timelineText(language, "A chronological view of the moments and progress you chose to record."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
            }
            item {
                Surface(color = Color(0xFFEDE7F6), shape = RoundedCornerShape(17.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(timelineText(language, "TIME PERIOD"), color = Color(0xFF7052A3), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            listOf("7 days", "30 days", "All time").forEach { option ->
                                FilterChip(selected = range == option, onClick = { range = option }, label = { Text(timelineText(language, option), fontSize = 11.sp) })
                            }
                        }
                        Text("${events.size} ${timelineText(language, "recorded moments")}", color = Color(0xFF17243B), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }
            if (events.isEmpty()) {
                item {
                    Surface(color = Color.White, shape = RoundedCornerShape(17.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(timelineText(language, "Your timeline will grow with you"), color = Color(0xFF17243B), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(timelineText(language, "When you save mood or stress check-ins, sleep logs, reflections, journal entries, goals or daily practices, they will appear here."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                    }
                }
            }
            items(events, key = { "${it.category}-${it.timestamp}-${it.title}" }) { event ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(color = Color(0xFFEDE7F6), shape = RoundedCornerShape(12.dp), modifier = Modifier.width(5.dp).height(78.dp)) {}
                    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(event.category.uppercase(), color = Color(0xFF7052A3), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(event.timestamp)), color = Color.Gray, fontSize = 9.sp)
                            }
                            Text(event.title, color = Color(0xFF17243B), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(event.detail, color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
            item {
                Surface(color = Color(0xFFEAF5F4), shape = RoundedCornerShape(15.dp)) {
                    Text(timelineText(language, "This timeline brings together existing on-device records. It does not interpret events, infer causes or provide a mental-health assessment. Your entries remain on this device."), Modifier.padding(14.dp), color = Color(0xFF17243B), fontSize = 11.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}
