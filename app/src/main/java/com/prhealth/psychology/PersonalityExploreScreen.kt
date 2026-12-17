package com.prhealth.psychology

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prhealth.psychology.data.local.ReflectionSessionDao
import com.prhealth.psychology.data.local.ReflectionSessionEntity
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

private data class ReflectionPrompt(
    val id: String,
    val theme: String,
    val question: String,
    val reverse: Boolean = false
)

private val ReflectionPrompts = listOf(
    ReflectionPrompt("curiosity_1", "Curiosity", "I enjoy exploring unfamiliar ideas, topics or experiences."),
    ReflectionPrompt("curiosity_2", "Curiosity", "I often ask questions to understand how things work."),
    ReflectionPrompt("planning_1", "Planning", "I usually break a large task into smaller steps."),
    ReflectionPrompt("planning_2", "Planning", "I make time to review priorities before starting my day."),
    ReflectionPrompt("social_1", "Social energy", "Spending time with people usually leaves me feeling energised."),
    ReflectionPrompt("social_2", "Social energy", "I feel comfortable starting a conversation in a new group."),
    ReflectionPrompt("adaptability_1", "Adaptability", "I can adjust my approach when plans change."),
    ReflectionPrompt("adaptability_2", "Adaptability", "When something goes wrong, I can usually consider another way forward.")
)

private val ReflectionScale = listOf(
    "Not like me",
    "A little like me",
    "Sometimes like me",
    "Mostly like me",
    "Very much like me"
)

private val ReflectionPurple = Color(0xFF7052A3)
private val ReflectionLavender = Color(0xFFEDE7F6)
private val ReflectionInk = Color(0xFF17243B)

@Composable
fun PersonalityExploreScreen(dao: ReflectionSessionDao, ageGroup: String) {
    val sessions by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var started by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(false) }
    var answers by remember { mutableStateOf(ReflectionPrompts.associate { it.id to 0 }) }
    var latestSummary by remember { mutableStateOf("") }
    val adultAccess = ageGroup == "18 years or older"

    if (!adultAccess) {
        Column(
            Modifier.fillMaxSize().background(Color(0xFFFAF9FC)).padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("A safer path for younger users", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
            Spacer(Modifier.height(10.dp))
            Text(
                "Personality questionnaires are not enabled for this age group in this early build. Youth-specific activities require specialist design, age-appropriate validation, safeguarding and consent review before release.",
                color = Color.Gray, lineHeight = 22.sp
            )
        }
        return
    }

    if (showResult) {
        ReflectionResultScreen(
            summary = latestSummary,
            onDone = {
                showResult = false
                started = false
                answers = ReflectionPrompts.associate { it.id to 0 }
            }
        )
        return
    }

    if (started) {
        ReflectionQuestionnaire(
            answers = answers,
            onAnswer = { id, value -> answers = answers + (id to value) },
            onCancel = { started = false },
            onSave = {
                val summary = buildReflectionSummary(answers)
                val serialized = ReflectionPrompts.joinToString(";") { prompt -> "${prompt.id}:${answers[prompt.id] ?: 0}" }
                scope.launch {
                    dao.insert(
                        ReflectionSessionEntity(
                            activityId = "everyday-self-reflection-v1",
                            responses = serialized,
                            reflectionSummary = summary,
                            ageGroupAtCompletion = ageGroup,
                            completedAtEpochMillis = System.currentTimeMillis(),
                            contentVersion = "1.0",
                            acknowledgementAtEpochMillis = 0L
                        )
                    )
                    latestSummary = summary
                    showResult = true
                }
            }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Self-discovery", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
            Text("Explore everyday preferences and personal patterns.", color = Color.Gray, fontSize = 13.sp)
        }
        item {
            Surface(color = ReflectionLavender, shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Everyday self-reflection", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
                    Text("8 prompts · about 3 minutes · saved privately on this device", color = ReflectionInk.copy(alpha = .75f), fontSize = 12.sp)
                    Text("Reflect on curiosity, planning, social energy and adaptability. There are no right or wrong answers.", color = ReflectionInk, fontSize = 14.sp, lineHeight = 20.sp)
                    Button(onClick = { started = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Text("Start reflection")
                    }
                }
            }
        }
        item {
            Text("What this activity is — and isn't", fontWeight = FontWeight.Bold, color = ReflectionInk, fontSize = 17.sp)
            Text(
                "This is an original, informal reflection activity created for personal exploration. It is not a validated personality test, clinical assessment, diagnosis or comparison with other people. Its themes are prompts for discussion with yourself, not measured traits.",
                color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp
            )
        }
        item { Text("Previous reflections", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ReflectionInk) }
        if (sessions.isEmpty()) {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                    Text("Your completed reflections will appear here.", modifier = Modifier.padding(18.dp), color = Color.Gray)
                }
            }
        } else {
            items(sessions, key = { it.id }) { session ->
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(15.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Everyday self-reflection", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = ReflectionInk)
                            IconButton(onClick = { scope.launch { dao.deleteById(session.id) } }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete reflection", tint = Color.Gray)
                            }
                        }
                        Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(session.completedAtEpochMillis)), color = Color.Gray, fontSize = 11.sp)
                        Text("Content version: ${session.contentVersion} · No acknowledgement step was used", color = Color.Gray, fontSize = 10.sp)
                        Text(session.reflectionSummary, color = Color(0xFF505867), fontSize = 12.sp, lineHeight = 18.sp, maxLines = 4)
                    }
                }
            }
        }
        item {
            Text("Your answers are personal information. You can delete individual saved reflections at any time.", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ReflectionQuestionnaire(
    answers: Map<String, Int>,
    onAnswer: (String, Int) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    val answeredCount = answers.values.count { it in 1..5 }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text("Everyday self-reflection", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
            Text("$answeredCount of ${ReflectionPrompts.size} answered", color = Color.Gray, fontSize = 12.sp)
            LinearProgressIndicator(
                progress = answeredCount.toFloat() / ReflectionPrompts.size,
                modifier = Modifier.fillMaxWidth(),
                color = ReflectionPurple,
                trackColor = ReflectionLavender
            )
        }
        items(ReflectionPrompts, key = { it.id }) { prompt ->
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(prompt.theme.uppercase(), color = ReflectionPurple, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text(prompt.question, color = ReflectionInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp)
                    ReflectionScale.forEachIndexed { index, label ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = answers[prompt.id] == index + 1,
                                onClick = { onAnswer(prompt.id, index + 1) }
                            )
                            Text(label, color = ReflectionInk, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        item {
            Text("Answer based on what is generally true for you, not just today.", color = Color.Gray, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onSave,
                enabled = answeredCount == ReflectionPrompts.size,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Complete reflection") }
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
        }
    }
}

private fun buildReflectionSummary(answers: Map<String, Int>): String {
    val themes = listOf("Curiosity", "Planning", "Social energy", "Adaptability")
    return themes.joinToString(". ") { theme ->
        val values = ReflectionPrompts.filter { it.theme == theme }.map { answers[it.id] ?: 0 }
        val average = values.average()
        val description = when {
            average >= 4.0 -> "You selected responses that lean towards this being important or familiar for you"
            average >= 2.5 -> "Your responses suggest this may vary with the situation"
            else -> "Your responses suggest this may be less central to your everyday preferences"
        }
        "$theme: $description"
    } + "."
}

@Composable
private fun ReflectionResultScreen(summary: String, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Reflection complete", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
        Spacer(Modifier.height(12.dp))
        Surface(color = ReflectionLavender, shape = RoundedCornerShape(20.dp)) {
            Text(summary, modifier = Modifier.padding(18.dp), color = ReflectionInk, fontSize = 14.sp, lineHeight = 22.sp)
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "These descriptions simply summarise your choices in this activity. They are not personality scores, diagnoses, fixed labels or scientifically normed results. People and preferences can change across settings and over time.",
            color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text("Back to self-discovery") }
    }
}
