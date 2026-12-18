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
import com.prhealth.psychology.data.local.GrowthGoalDao
import com.prhealth.psychology.data.local.GrowthGoalEntity
import com.prhealth.psychology.data.local.ReflectionSessionDao
import kotlinx.coroutines.launch
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import java.time.LocalDate

private val GrowthInk = Color(0xFF17243B)
private val GrowthPurple = Color(0xFF7052A3)
private val GrowthMist = Color(0xFFEDE7F6)
private val GrowthCategories = listOf("Wellbeing", "Learning", "Relationships", "Habits", "Confidence", "Other")


private fun growthText(language: String, value: String): String {
    if (language == "తెలుగు" || language == "Telugu") return when (value) {
        "Delete this growth goal?" -> "ఈ అభివృద్ధి లక్ష్యాన్ని తొలగించాలా?"
        "Delete goal" -> "లక్ష్యాన్ని తొలగించు"
        "Keep goal" -> "లక్ష్యాన్ని ఉంచు"
        "Edit your growth goal" -> "మీ అభివృద్ధి లక్ష్యాన్ని సవరించండి"
        "Goal title" -> "లక్ష్యం పేరు"
        "Why is this important? (Optional)" -> "ఇది ఎందుకు ముఖ్యం? (ఐచ్ఛికం)"
        "Focus area" -> "దృష్టి ప్రాంతం"
        "Target date (optional)" -> "లక్ష్య తేదీ (ఐచ్ఛికం)"
        "Save changes" -> "మార్పులను సేవ్ చేయండి"
        "Cancel" -> "రద్దు చేయండి"
        "Personal growth" -> "వ్యక్తిగత అభివృద్ధి"
        "Turn meaningful intentions into small, trackable steps." -> "ముఖ్యమైన సంకల్పాలను చిన్న, అనుసరించగల చర్యలుగా మార్చండి."
        "YOUR JOURNEY" -> "మీ ప్రయాణం"
        "Progress is a personal tracking aid, not a psychological score." -> "ప్రగతి మీ స్వీయ అనుసరణ కోసం మాత్రమే; ఇది మానసిక స్కోరు కాదు."
        "FOCUS AREAS" -> "దృష్టి ప్రాంతాలు"
        "TODAY'S HABITS" -> "ఈరోజు అలవాట్లు"
        "Small actions, one day at a time" -> "రోజుకు ఒక చిన్న చర్య"
        "Create a growth goal and choose the Habits focus area. It will appear here as a daily check-in." -> "ఒక అభివృద్ధి లక్ష్యాన్ని సృష్టించి, అలవాట్లు అనే దృష్టి ప్రాంతాన్ని ఎంచుకోండి. అది ఇక్కడ రోజువారీ నమోదు రూపంలో కనిపిస్తుంది."
        "Daily check-ins are stored locally on this device. A missed day simply starts a new streak." -> "రోజువారీ నమోదులు ఈ పరికరంలోనే నిల్వ ఉంటాయి. ఒక రోజు మిస్ అయితే కొత్త క్రమం ప్రారంభమవుతుంది."
        "LAST 7 DAYS" -> "గత 7 రోజులు"
        else -> value
    }
    if (language == "हिन्दी" || language == "Hindi") return when (value) {
        "Delete this growth goal?" -> "क्या यह विकास लक्ष्य हटाना है?"
        "Delete goal" -> "लक्ष्य हटाएँ"
        "Keep goal" -> "लक्ष्य रखें"
        "Edit your growth goal" -> "अपना विकास लक्ष्य संपादित करें"
        "Goal title" -> "लक्ष्य का शीर्षक"
        "Why is this important? (Optional)" -> "यह क्यों महत्वपूर्ण है? (वैकल्पिक)"
        "Focus area" -> "ध्यान का क्षेत्र"
        "Target date (optional)" -> "लक्ष्य तिथि (वैकल्पिक)"
        "Save changes" -> "परिवर्तन सहेजें"
        "Cancel" -> "रद्द करें"
        "Personal growth" -> "व्यक्तिगत विकास"
        "Turn meaningful intentions into small, trackable steps." -> "महत्वपूर्ण इरादों को छोटे, ट्रैक किए जा सकने वाले कदमों में बदलें।"
        "YOUR JOURNEY" -> "आपकी यात्रा"
        "Progress is a personal tracking aid, not a psychological score." -> "प्रगति केवल व्यक्तिगत ट्रैकिंग के लिए है, मनोवैज्ञानिक स्कोर नहीं।"
        "FOCUS AREAS" -> "ध्यान के क्षेत्र"
        "TODAY'S HABITS" -> "आज की आदतें"
        "Small actions, one day at a time" -> "हर दिन एक छोटा कदम"
        "Create a growth goal and choose the Habits focus area. It will appear here as a daily check-in." -> "एक विकास लक्ष्य बनाएँ और आदतें क्षेत्र चुनें। यह यहाँ दैनिक चेक-इन के रूप में दिखाई देगा।"
        "Daily check-ins are stored locally on this device. A missed day simply starts a new streak." -> "दैनिक चेक-इन इसी डिवाइस पर सहेजे जाते हैं। एक दिन छूटने पर नई श्रृंखला शुरू होती है।"
        "LAST 7 DAYS" -> "पिछले 7 दिन"
        else -> value
    }
    return value
}

@Composable
fun PersonalGrowthScreen(dao: GrowthGoalDao, reflectionDao: ReflectionSessionDao, language: String = "English") {(dao: GrowthGoalDao, reflectionDao: ReflectionSessionDao) {
    val reflections by reflectionDao.observeAll().collectAsState(initial = emptyList())
    val goals by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val habitPrefs = remember(context) { context.getSharedPreferences("aneuro_habit_checkins", Context.MODE_PRIVATE) }
    var habitRefresh by remember { mutableIntStateOf(0) }
    val todayKey = LocalDate.now().toString()
    val habitGoals = goals.filter { it.category == "Habits" && it.progressPercent < 100 }
    val completedHabitIds = remember(goals, habitRefresh, todayKey) {
        habitGoals.filter { habitPrefs.getBoolean("habit_${it.id}_$todayKey", false) }.map { it.id }.toSet()
    }
    val weeklyHabitStats = remember(goals, habitRefresh, todayKey) {
        (6 downTo 0).map { daysAgo ->
            val day = LocalDate.now().minusDays(daysAgo.toLong())
            val checked = habitGoals.count { habitPrefs.getBoolean("habit_${it.id}_$day", false) }
            Triple(day, checked, habitGoals.size)
        }
    }
    val weeklyHabitRate = if (habitGoals.isEmpty()) 0 else {
        val possible = weeklyHabitStats.sumOf { it.third }
        if (possible == 0) 0 else (weeklyHabitStats.sumOf { it.second } * 100 / possible)
    }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var targetDate by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(GrowthCategories.first()) }
    var showForm by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<GrowthGoalEntity?>(null) }
    var deletingGoal by remember { mutableStateOf<GrowthGoalEntity?>(null) }
    var selectedFilter by remember { mutableStateOf("Active") }

    val completed = goals.count { it.progressPercent >= 100 }
    val active = goals.size - completed
    val average = if (goals.isEmpty()) 0 else goals.map { it.progressPercent.coerceIn(0, 100) }.average().toInt()
    val visibleGoals = when (selectedFilter) {
        "Completed" -> goals.filter { it.progressPercent >= 100 }
        "Active" -> goals.filter { it.progressPercent < 100 }
        else -> goals
    }.sortedWith(compareBy<GrowthGoalEntity> { it.progressPercent >= 100 }.thenByDescending { it.updatedAtEpochMillis })

    if (deletingGoal != null) {
        val target = deletingGoal!!
        AlertDialog(
            onDismissRequest = { deletingGoal = null },
            title = { Text("Delete this growth goal?", color = GrowthInk, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "\"${target.title}\" will be removed from your goals on this device. This action cannot be undone.",
                    color = Color.Gray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        dao.delete(target)
                        deletingGoal = null
                    }
                }) { Text("Delete goal", color = Color(0xFFB44B5A)) }
            },
            dismissButton = {
                TextButton(onClick = { deletingGoal = null }) { Text(growthText(language, "Keep goal")) }
            }
        )
    }

    if (editingGoal != null) {
        val current = editingGoal!!
        AlertDialog(
            onDismissRequest = { editingGoal = null },
            title = { Text("Edit your growth goal", color = GrowthInk, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    OutlinedTextField(
                        value = current.title,
                        onValueChange = { editingGoal = current.copy(title = it.take(70)) },
                        label = { Text(growthText(language, "Goal title")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = current.description,
                        onValueChange = { editingGoal = current.copy(description = it.take(240)) },
                        label = { Text(growthText(language, "Why is this important? (Optional)")) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Text("Focus area", color = GrowthInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    GrowthCategories.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            row.forEach { option ->
                                FilterChip(
                                    selected = current.category == option,
                                    onClick = { editingGoal = current.copy(category = option) },
                                    label = { Text(option, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = current.targetDate,
                        onValueChange = { editingGoal = current.copy(targetDate = it.take(40)) },
                        label = { Text(growthText(language, "Target date (optional)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updated = editingGoal!!
                        scope.launch {
                            dao.update(updated.copy(title = updated.title.trim(), description = updated.description.trim(), targetDate = updated.targetDate.trim(), updatedAtEpochMillis = System.currentTimeMillis()))
                            editingGoal = null
                        }
                    },
                    enabled = current.title.isNotBlank()
                ) { Text(growthText(language, "Save changes")) }
            },
            dismissButton = { TextButton(onClick = { editingGoal = null }) { Text(growthText(language, "Cancel")) } }
        )
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Personal growth", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = GrowthInk)
            Text("Turn meaningful intentions into small, trackable steps.", color = Color.Gray, fontSize = 13.sp)
        }
        item {
            Surface(color = GrowthMist, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("YOUR JOURNEY", color = GrowthPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        GrowthStat("Goals", goals.size.toString())
                        GrowthStat("In progress", active.toString())
                        GrowthStat("Completed", completed.toString())
                    }
                    LinearProgressIndicator(progress = average / 100f, modifier = Modifier.fillMaxWidth(), color = GrowthPurple)
                    Text("Average progress · $average%", color = GrowthInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Progress is a personal tracking aid, not a psychological score.", color = GrowthInk, fontSize = 11.sp)
                }
            }
        }
        if (goals.isNotEmpty()) {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("FOCUS AREAS", color = GrowthPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        GrowthCategories.forEach { focus ->
                            val categoryGoals = goals.filter { it.category == focus }
                            if (categoryGoals.isNotEmpty()) {
                                val categoryAverage = categoryGoals.map { it.progressPercent.coerceIn(0, 100) }.average().toInt()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(focus, color = GrowthInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Text("${categoryGoals.size} goal(s) · $categoryAverage%", color = Color.Gray, fontSize = 11.sp)
                                    }
                                    LinearProgressIndicator(progress = categoryAverage / 100f, modifier = Modifier.fillMaxWidth(), color = GrowthPurple)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Button(onClick = { showForm = !showForm }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showForm) "Close goal form" else "＋ Create a growth goal")
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("TODAY'S HABITS", color = GrowthPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Small actions, one day at a time", color = GrowthInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("${completedHabitIds.size}/${habitGoals.size}", color = GrowthPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    if (habitGoals.isEmpty()) {
                        Text("Create a growth goal and choose the Habits focus area. It will appear here as a daily check-in.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                    } else {
                        habitGoals.forEach { habit ->
                            val checked = habit.id in completedHabitIds
                            val streakStart = if (habitPrefs.getBoolean("habit_${habit.id}_$todayKey", false)) 0L else 1L
                            var streak = 0
                            for (offset in streakStart..364L) {
                                val day = LocalDate.now().minusDays(offset).toString()
                                if (habitPrefs.getBoolean("habit_${habit.id}_$day", false)) streak++ else break
                            }
                            Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { value ->
                                        habitPrefs.edit().putBoolean("habit_${habit.id}_$todayKey", value).apply()
                                        habitRefresh++
                                    }
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(habit.title, color = GrowthInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text(if (streak > 0) "$streak-day streak" else "Start a gentle streak today", color = Color.Gray, fontSize = 10.sp)
                                }
                            }
                        }
                        Text("Daily check-ins are stored locally on this device. A missed day simply starts a new streak.", color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
                        Spacer(Modifier.height(4.dp))
                        Divider(color = GrowthMist)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("LAST 7 DAYS", color = GrowthPurple, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                            Text("Consistency · $weeklyHabitRate%", color = GrowthInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            weeklyHabitStats.forEach { (day, checkedCount, total) ->
                                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Surface(
                                        color = if (total > 0 && checkedCount == total) Color(0xFFE2F3ED) else if (checkedCount > 0) GrowthMist else Color(0xFFF3F1F5),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            if (total == 0) "–" else "$checkedCount/$total",
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 6.dp),
                                            color = GrowthInk,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(day.dayOfWeek.name.take(1), color = Color.Gray, fontSize = 9.sp)
                                }
                            }
                        }
                        Text("Consistency is the share of habit check-ins completed across the last seven days. It is a progress indicator, not a rating of you.", color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
                    }
                }
            }
        }
        item {
            Surface(color = GrowthMist, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("TURN REFLECTION INTO ACTION", color = GrowthPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Choose one small next step from something you explored.", color = GrowthInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("Suggestions are optional prompts based on the activity you completed. They are not interpretations of your answers.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
        val reflectionIdeas = listOf(
            Triple("values-priorities-reflection-v1", "Give a personal value more space", "Wellbeing"),
            Triple("strengths-reflection-v1", "Use a personal strength in a new way", "Confidence"),
            Triple("coping-preferences-reflection-v1", "Try one supportive coping action", "Wellbeing")
        )
        reflectionIdeas.forEach { idea ->
            val latest = reflections.firstOrNull { it.activityId == idea.first }
            if (latest != null) {
                val alreadyActive = goals.any { it.title == idea.second && it.progressPercent < 100 }
                item {
                    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(idea.third.uppercase(), color = GrowthPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(idea.second, color = GrowthInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text("Inspired by your saved reflection · " + java.text.DateFormat.getDateInstance().format(java.util.Date(latest.completedAtEpochMillis)), color = Color.Gray, fontSize = 10.sp)
                            Button(
                                onClick = {
                                    val now = System.currentTimeMillis()
                                    scope.launch {
                                        dao.insert(GrowthGoalEntity(
                                            title = idea.second,
                                            category = idea.third,
                                            description = "A small action inspired by your own reflection. Choose a realistic step that feels useful to you; you can adjust this goal at any time.",
                                            targetDate = "",
                                            createdAtEpochMillis = now,
                                            updatedAtEpochMillis = now
                                        ))
                                    }
                                },
                                enabled = !alreadyActive,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text(if (alreadyActive) "Already in your active goals" else "Add as a growth goal") }
                        }
                    }
                }
            }
        }
        if (showForm) {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("A goal that matters to you", color = GrowthInk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        OutlinedTextField(title, { title = it.take(70) }, label = { Text(growthText(language, "Goal title")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(description, { description = it.take(240) }, label = { Text(growthText(language, "Why is this important? (Optional)")) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        Text("Choose a focus area", color = GrowthInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        GrowthCategories.chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                row.forEach { item ->
                                    FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item, fontSize = 11.sp) })
                                }
                            }
                        }
                        OutlinedTextField(targetDate, { targetDate = it.take(40) }, label = { Text(growthText(language, "Target date (optional)")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Button(
                            onClick = {
                                val now = System.currentTimeMillis()
                                scope.launch {
                                    dao.insert(GrowthGoalEntity(title = title.trim(), category = category, description = description.trim(), targetDate = targetDate.trim(), createdAtEpochMillis = now, updatedAtEpochMillis = now))
                                    title = ""; description = ""; targetDate = ""; category = GrowthCategories.first(); showForm = false
                                }
                            },
                            enabled = title.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(growthText(language, "Save goal on this device")) }
                    }
                }
            }
        }
        item {
            Text("YOUR GOALS", color = GrowthPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Active", "Completed", "All").forEach { filter ->
                    FilterChip(selected = selectedFilter == filter, onClick = { selectedFilter = filter }, label = { Text(filter) })
                }
            }
        }
        if (goals.isEmpty()) {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(22.dp)) {
                        Text("Your next chapter starts small", fontWeight = FontWeight.Bold, color = GrowthInk, fontSize = 17.sp)
                        Text("Create one realistic goal. You can update its progress whenever you take a step.", color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }
        } else if (visibleGoals.isEmpty()) {
            item {
                Text(if (selectedFilter == "Active") "No active goals right now. You can create a new one whenever you are ready." else "No completed goals yet. Progress happens at your own pace.", color = Color.Gray, fontSize = 13.sp)
            }
        }
        items(visibleGoals, key = { it.id }) { goal ->
            var sliderValue by remember(goal.id, goal.progressPercent) { mutableFloatStateOf(goal.progressPercent.toFloat()) }
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(goal.category.uppercase(), color = GrowthPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(if (goal.progressPercent >= 100) "Completed" else "${goal.progressPercent}% complete", color = if (goal.progressPercent >= 100) Color(0xFF16856F) else Color.Gray, fontSize = 11.sp)
                    }
                    Text(goal.title, color = GrowthInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    if (goal.description.isNotBlank()) Text(goal.description, color = Color.Gray, fontSize = 13.sp, lineHeight = 18.sp)
                    if (goal.targetDate.isNotBlank()) Text("Target: ${goal.targetDate}", color = Color.Gray, fontSize = 11.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(25, 50, 75, 100).forEach { milestone ->
                            Surface(
                                color = if (goal.progressPercent >= milestone) Color(0xFFE2F3ED) else GrowthMist,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    if (goal.progressPercent >= milestone) "✓ $milestone%" else "$milestone%",
                                    modifier = Modifier.padding(vertical = 7.dp),
                                    color = if (goal.progressPercent >= milestone) Color(0xFF16856F) else GrowthPurple,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                    Slider(value = sliderValue, onValueChange = { sliderValue = it }, valueRange = 0f..100f, steps = 19)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${sliderValue.toInt()}% progress", color = GrowthInk, fontSize = 12.sp)
                        TextButton(onClick = {
                            scope.launch { dao.update(goal.copy(progressPercent = sliderValue.toInt(), updatedAtEpochMillis = System.currentTimeMillis())) }
                        }) { Text(growthText(language, "Save progress")) }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { editingGoal = goal }) { Text(growthText(language, "Edit goal")) }
                        TextButton(onClick = { deletingGoal = goal }) { Text("Delete", color = Color(0xFFB44B5A)) }
                    }
                }
            }
        }
        item {
            Text("Try choosing goals that are specific, kind to yourself and flexible. Missing a day does not erase your progress.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
            Text("A-Neuro is an educational self-reflection tool, not a diagnosis or treatment service.", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
private fun GrowthStat(label: String, value: String) {
    Column {
        Text(value, color = GrowthInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.Gray, fontSize = 10.sp)
    }
}
