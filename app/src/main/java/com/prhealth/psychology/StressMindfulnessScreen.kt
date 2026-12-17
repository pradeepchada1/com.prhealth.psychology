package com.prhealth.psychology

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.prhealth.psychology.data.local.StressCheckInDao
import com.prhealth.psychology.data.local.StressCheckInEntity

private val CalmInk = Color(0xFF17243B)
private val CalmPurple = Color(0xFF7052A3)
private val CalmLavender = Color(0xFFEDE7F6)
private val CalmTeal = Color(0xFF16A6A0)

@Composable
fun StressMindfulnessScreen(ageGroup: String, stressDao: StressCheckInDao) {
    var breathing by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf("Ready when you are") }
    var round by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var groundingDone by remember { mutableStateOf(setOf<Int>()) }
    var windDownDone by remember { mutableStateOf(setOf<Int>()) }

    LaunchedEffect(breathing) {
        if (breathing) {
            finished = false
            round = 0
            repeat(6) { index ->
                phase = "Breathe in gently"
                delay(4000)
                phase = "Breathe out slowly"
                delay(6000)
                round = index + 1
            }
            breathing = false
            finished = true
            phase = "Session complete"
        }
    }

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Text("Stress & mindfulness", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = CalmInk)
            Text("Small, gentle practices to pause and reconnect with the present.", color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item { StressCheckInCard(stressDao) }
        item {
            Surface(color = CalmLavender, shape = RoundedCornerShape(22.dp)) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Gentle breathing", color = CalmInk, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Box(
                        Modifier.size(154.dp).background(if (breathing && phase.contains("in")) CalmTeal.copy(alpha = .18f) else Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (breathing) phase else if (finished) "Well done" else "Take a pause", color = CalmPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(if (breathing) "$round / 6" else "2 minutes", color = CalmInk, fontSize = 12.sp)
                        }
                    }
                    Text("Follow a comfortable rhythm: breathe in gently for 4 seconds, then breathe out for 6. No breath-holding. Keep it natural.", color = CalmInk, fontSize = 13.sp, lineHeight = 19.sp)
                    Button(
                        onClick = {
                            if (breathing) {
                                breathing = false
                                phase = "Paused"
                            } else {
                                finished = false
                                breathing = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(if (breathing) "Stop session" else if (finished) "Start again" else "Start breathing") }
                    Text("Stop if you feel dizzy, uncomfortable or more anxious. Return to normal breathing.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
        item {
            Text("5–4–3–2–1 grounding", color = CalmInk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("A simple attention exercise. You can do it seated, standing or wherever you feel comfortable.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
        }
        item { GroundingStep("5", "things you can see", "Look around and quietly name five things.") }
        item { GroundingStep("4", "things you can feel", "Notice four physical sensations, such as your feet on the floor.") }
        item { GroundingStep("3", "things you can hear", "Listen for three sounds, near or far.") }
        item { GroundingStep("2", "things you can smell", "Notice two scents, or two smells you remember.") }
        item { GroundingStep("1", "thing you can taste", "Notice one taste, or take a sip of water if available.") }
        item {
            ToolkitChecklistCard(
                title = "Interactive grounding practice",
                subtitle = "Move through the senses at your own pace. Skip any step that does not feel comfortable or accessible.",
                steps = listOf(
                    "Notice five things you can see.",
                    "Notice four things you can physically feel.",
                    "Listen for three sounds.",
                    "Notice two scents, or recall two familiar pleasant smells.",
                    "Notice one taste, or simply take a comfortable breath."
                ),
                completed = groundingDone,
                onToggle = { index -> groundingDone = if (index in groundingDone) groundingDone - index else groundingDone + index },
                onReset = { groundingDone = emptySet() }
            )
        }
        item {
            ToolkitChecklistCard(
                title = "Gentle sleep wind-down",
                subtitle = "A flexible evening routine. Choose only the steps that suit your situation; this is not a sleep treatment.",
                steps = listOf(
                    "Dim bright lights and reduce stimulating screen use if practical.",
                    "Set aside tomorrow's top task or write down a thought to revisit later.",
                    "Make your room comfortable, quiet and cool where possible.",
                    "Try a few minutes of relaxed breathing without forcing a rhythm.",
                    "If sleep does not come, rest comfortably and choose a quiet, low-stimulation activity."
                ),
                completed = windDownDone,
                onToggle = { index -> windDownDone = if (index in windDownDone) windDownDone - index else windDownDone + index },
                onReset = { windDownDone = emptySet() }
            )
        }
        item {
            Surface(color = Color(0xFFEAF5F4), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("A gentle reminder", color = CalmInk, fontWeight = FontWeight.Bold)
                    Text("You do not need to feel calm immediately. If an exercise does not feel right, stop and choose something else that feels safe. These tools are educational wellbeing practices, not treatment or emergency support.", color = CalmInk, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun GroundingStep(number: String, title: String, instruction: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = CalmLavender, shape = CircleShape, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(number, color = CalmPurple, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
            Column(Modifier.padding(start = 12.dp)) {
                Text("$number — $title", color = CalmInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(instruction, color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
    }
}


@Composable
private fun StressCheckInCard(dao: StressCheckInDao) {
    val entries by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var level by remember { mutableIntStateOf(3) }
    var feeling by remember { mutableStateOf("Tense") }
    var note by remember { mutableStateOf("") }
    val labels = listOf("Very low", "Low", "Moderate", "High", "Very high")

    Surface(color = Color.White, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Stress check-in", color = CalmInk, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("How intense does your stress feel right now?", color = Color.Gray, fontSize = 13.sp)
            Text("$level / 5 · ${labels[level - 1]}", color = CalmPurple, fontWeight = FontWeight.SemiBold)
            Slider(value = level.toFloat(), onValueChange = { level = it.toInt().coerceIn(1, 5) }, valueRange = 1f..5f, steps = 3)
            Text("What best describes how you feel?", color = CalmInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf("Overwhelmed", "Tense", "Restless", "Managing", "At ease").forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = feeling == option, onClick = { feeling = option })
                        Text(option, color = CalmInk, fontSize = 13.sp)
                    }
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(500) },
                label = { Text("Optional note") },
                placeholder = { Text("Anything you want to remember?") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(14.dp)
            )
            Button(
                onClick = {
                    scope.launch {
                        dao.insert(StressCheckInEntity(level = level, feeling = feeling, note = note.trim(), createdAtEpochMillis = System.currentTimeMillis()))
                        note = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save private check-in") }
            Text("Your rating is a personal snapshot, not a clinical stress test or diagnosis.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
            if (entries.isNotEmpty()) {
                Divider()
                Text("Recent check-ins", color = CalmInk, fontWeight = FontWeight.Bold)
                entries.take(5).forEach { entry ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${java.text.DateFormat.getDateTimeInstance().format(java.util.Date(entry.createdAtEpochMillis))} · ${entry.level}/5", color = CalmInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(entry.feeling + if (entry.note.isBlank()) "" else " — ${entry.note}", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                        TextButton(onClick = { scope.launch { dao.deleteById(entry.id) } }) { Text("Delete") }
                    }
                }
            }
        }
    }
}


@Composable
private fun ToolkitChecklistCard(
    title: String,
    subtitle: String,
    steps: List<String>,
    completed: Set<Int>,
    onToggle: (Int) -> Unit,
    onReset: () -> Unit
) {
    Surface(color = Color.White, shape = RoundedCornerShape(20.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, color = CalmInk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
            Text("${completed.size} of ${steps.size} steps completed", color = CalmPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            LinearProgressIndicator(
                progress = { completed.size.toFloat() / steps.size },
                modifier = Modifier.fillMaxWidth(),
                color = CalmTeal
            )
            steps.forEachIndexed { index, step ->
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = index in completed,
                        onCheckedChange = { onToggle(index) }
                    )
                    Text(
                        step,
                        modifier = Modifier.weight(1f),
                        color = CalmInk,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
            if (completed.isNotEmpty()) {
                TextButton(onClick = onReset, modifier = Modifier.align(Alignment.End)) {
                    Text("Reset practice")
                }
            }
        }
    }
}
