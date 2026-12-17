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

private val GrowthInk = Color(0xFF17243B)
private val GrowthPurple = Color(0xFF7052A3)
private val GrowthMist = Color(0xFFEDE7F6)
private val GrowthCategories = listOf("Wellbeing", "Learning", "Relationships", "Habits", "Confidence", "Other")

@Composable
fun PersonalGrowthScreen(dao: GrowthGoalDao, reflectionDao: ReflectionSessionDao) {
    val reflections by reflectionDao.observeAll().collectAsState(initial = emptyList())
    val goals by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var targetDate by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(GrowthCategories.first()) }
    var showForm by remember { mutableStateOf(false) }
    val completed = goals.count { it.progressPercent >= 100 }
    val average = if (goals.isEmpty()) 0 else goals.map { it.progressPercent }.average().toInt()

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
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("YOUR JOURNEY", color = GrowthPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        GrowthStat("Goals", goals.size.toString())
                        GrowthStat("Completed", completed.toString())
                        GrowthStat("Average progress", "$average%")
                    }
                    LinearProgressIndicator(progress = average / 100f, modifier = Modifier.fillMaxWidth(), color = GrowthPurple)
                    Text("Progress is a personal tracking aid, not a psychological score.", color = GrowthInk, fontSize = 11.sp)
                }
            }
        }
        item {
            Button(onClick = { showForm = !showForm }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showForm) "Close goal form" else "＋ Create a growth goal")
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
                item {
                    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(idea.third.uppercase(), color = GrowthPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(idea.second, color = GrowthInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text("Inspired by your saved reflection · " + java.text.DateFormat.getDateInstance().format(java.util.Date(latest.completedAtEpochMillis)), color = Color.Gray, fontSize = 10.sp)
                            Button(onClick = {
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
                            }, modifier = Modifier.fillMaxWidth()) { Text("Add as a growth goal") }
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
                        OutlinedTextField(title, { title = it.take(70) }, label = { Text("Goal title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(description, { description = it.take(240) }, label = { Text("Why is this important? (Optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        Text("Choose a focus area", color = GrowthInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        GrowthCategories.chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                row.forEach { item ->
                                    FilterChip(selected = category == item, onClick = { category = item }, label = { Text(item, fontSize = 11.sp) })
                                }
                            }
                        }
                        OutlinedTextField(targetDate, { targetDate = it.take(20) }, label = { Text("Target date (optional, e.g. 30 Jun 2027)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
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
                        ) { Text("Save goal on this device") }
                    }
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
        }
        items(goals, key = { it.id }) { goal ->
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
                    Slider(value = sliderValue, onValueChange = { sliderValue = it }, valueRange = 0f..100f, steps = 19)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${sliderValue.toInt()}% progress", color = GrowthInk, fontSize = 12.sp)
                        TextButton(onClick = {
                            scope.launch { dao.update(goal.copy(progressPercent = sliderValue.toInt(), updatedAtEpochMillis = System.currentTimeMillis())) }
                        }) { Text("Save progress") }
                    }
                    TextButton(onClick = { scope.launch { dao.delete(goal) } }, modifier = Modifier.align(androidx.compose.ui.Alignment.End)) { Text("Delete goal", color = Color(0xFFB44B5A)) }
                }
            }
        }
        item {
            Text("Try choosing goals that are specific, kind to yourself and flexible. Missing a day does not erase your progress.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
            Text("MANOVIRA is an educational self-reflection tool, not a diagnosis or treatment service.", color = Color.Gray, fontSize = 11.sp)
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
