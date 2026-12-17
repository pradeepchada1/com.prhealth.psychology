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
import com.prhealth.psychology.data.local.ReflectionSessionDao
import com.prhealth.psychology.data.local.ReflectionSessionEntity
import kotlinx.coroutines.launch

private val AssessmentInk = Color(0xFF17243B)
private val AssessmentPurple = Color(0xFF7052A3)
private val AssessmentMist = Color(0xFFEDE7F6)

private data class GuidedPrompt(val id: String, val text: String)
private data class GuidedAssessmentDefinition(
    val id: String,
    val title: String,
    val description: String,
    val prompts: List<GuidedPrompt>,
    val reflectionQuestion: String
)

private val GuidedAssessments = listOf(
    GuidedAssessmentDefinition(
        id = "values-priorities-reflection-v1",
        title = "Values & priorities",
        description = "Explore what feels important to you when making everyday choices.",
        prompts = listOf(
            GuidedPrompt("values_meaning", "I make time for activities that feel meaningful to me."),
            GuidedPrompt("values_choices", "My everyday choices generally reflect what matters to me."),
            GuidedPrompt("values_relationships", "I give attention to relationships that I value."),
            GuidedPrompt("values_growth", "I make room for learning and personal growth."),
            GuidedPrompt("values_boundaries", "I can recognise when I need to protect time for my priorities.")
        ),
        reflectionQuestion = "What is one value you would like to give a little more space to this week?"
    ),
    GuidedAssessmentDefinition(
        id = "strengths-reflection-v1",
        title = "Personal strengths",
        description = "Notice abilities and qualities you may draw on in different situations.",
        prompts = listOf(
            GuidedPrompt("strength_persistence", "I can keep going when a task becomes challenging."),
            GuidedPrompt("strength_curiosity", "I enjoy learning about ideas or experiences that are new to me."),
            GuidedPrompt("strength_kindness", "I try to treat people with care and respect."),
            GuidedPrompt("strength_problem_solving", "I can break a difficult task into smaller steps."),
            GuidedPrompt("strength_adaptability", "I can adjust my approach when circumstances change.")
        ),
        reflectionQuestion = "Which quality has helped you recently, and how might you use it again?"
    ),
    GuidedAssessmentDefinition(
        id = "coping-preferences-reflection-v1",
        title = "Coping preferences",
        description = "Reflect on the kinds of support and everyday actions that may help during demanding moments.",
        prompts = listOf(
            GuidedPrompt("coping_pause", "Taking a short pause helps me respond more thoughtfully."),
            GuidedPrompt("coping_support", "I can identify someone I may feel comfortable talking with."),
            GuidedPrompt("coping_steps", "Breaking a problem into smaller steps feels useful to me."),
            GuidedPrompt("coping_body", "Gentle movement or a calming activity can help me reset."),
            GuidedPrompt("coping_needs", "I can notice when I need rest, space or practical support.")
        ),
        reflectionQuestion = "What is one healthy, realistic action you could try the next time things feel demanding?"
    )
)

private val AgreementChoices = listOf(
    "Not at all",
    "A little",
    "Somewhat",
    "Quite a bit",
    "Very much"
)

/**
 * Original guided self-reflection activities. They are not validated psychological tests
 * and intentionally produce no diagnostic labels, norms, clinical scores or rankings.
 */
@Composable
fun GuidedAssessmentScreen(dao: ReflectionSessionDao, ageGroup: String) {
    val sessions by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var selectedId by remember { mutableStateOf<String?>(null) }
    var started by remember { mutableStateOf(false) }
    var currentPromptIndex by remember(selectedId) { mutableIntStateOf(0) }
    var acknowledged by remember { mutableStateOf(false) }
    var acknowledgementAt by remember { mutableLongStateOf(0L) }
    var answers by remember(selectedId) { mutableStateOf(emptyMap<String, String>()) }
    var reflectionNote by remember(selectedId) { mutableStateOf("") }
    var savedSummary by remember { mutableStateOf("") }
    var historyDetail by remember { mutableStateOf<String?>(null) }
    var pendingHistoryDelete by remember { mutableStateOf<ReflectionSessionEntity?>(null) }
    val selected = GuidedAssessments.firstOrNull { it.id == selectedId }

    if (ageGroup != "18 years or older") {
        Column(
            Modifier.fillMaxSize().background(Color(0xFFFAF9FC)).padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Age-specific assessments are not available yet", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AssessmentInk)
            Spacer(Modifier.height(10.dp))
            Text(
                "These original reflection activities are currently limited to adults. Child and teen experiences will remain unavailable until specialist content review, safeguarding, consent and legal requirements are completed. Please use the general learning library instead.",
                color = Color.Gray, lineHeight = 22.sp
            )
        }
        return
    }

    if (savedSummary.isNotBlank()) {
        Column(
            Modifier.fillMaxSize().background(Color(0xFFFAF9FC)).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Reflection saved", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = AssessmentInk)
            Surface(color = AssessmentMist, shape = RoundedCornerShape(18.dp)) {
                Text(savedSummary, Modifier.padding(16.dp), color = AssessmentInk, lineHeight = 21.sp)
            }
            Text("This is a record of your own selections, not a psychological score, diagnosis, prediction or comparison with other people.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
            Button(onClick = { savedSummary = ""; selectedId = null; started = false; acknowledged = false }, modifier = Modifier.fillMaxWidth()) {
                Text("Back to assessments")
            }
        }
        return
    }

    if (selected != null && started) {
        val answered = selected.prompts.count { answers[it.id] != null }
        LazyColumn(
            Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(selected.title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AssessmentInk)
                Text("$answered of ${selected.prompts.size} responses selected", color = Color.Gray, fontSize = 12.sp)
                LinearProgressIndicator(progress = answered.toFloat() / selected.prompts.size, modifier = Modifier.fillMaxWidth(), color = AssessmentPurple)
                Text("Choose the response that best reflects your experience. There are no right or wrong answers.", color = Color.Gray, fontSize = 12.sp)
            }
            item {
                val prompt = selected.prompts[currentPromptIndex]
                Surface(color = Color.White, shape = RoundedCornerShape(19.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("QUESTION ${currentPromptIndex + 1} OF ${selected.prompts.size}", color = AssessmentPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text(prompt.text, color = AssessmentInk, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 25.sp)
                        AgreementChoices.forEach { choice ->
                            Surface(
                                color = if (answers[prompt.id] == choice) AssessmentMist else Color(0xFFF8F7FA),
                                shape = RoundedCornerShape(13.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    RadioButton(selected = answers[prompt.id] == choice, onClick = { answers = answers + (prompt.id to choice) })
                                    Text(choice, color = AssessmentInk, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    OutlinedButton(
                        onClick = { if (currentPromptIndex > 0) currentPromptIndex-- else started = false },
                        modifier = Modifier.weight(1f)
                    ) { Text(if (currentPromptIndex == 0) "Exit" else "Previous") }
                    Button(
                        onClick = { if (currentPromptIndex < selected.prompts.lastIndex) currentPromptIndex++ },
                        enabled = answers[prompt.id] != null && currentPromptIndex < selected.prompts.lastIndex,
                        modifier = Modifier.weight(1f)
                    ) { Text("Next") }
                }
                if (currentPromptIndex == selected.prompts.lastIndex) {
                    Text("Your reflection", fontWeight = FontWeight.Bold, color = AssessmentInk, fontSize = 16.sp)
                    Text(selected.reflectionQuestion, fontWeight = FontWeight.SemiBold, color = AssessmentInk)
                    OutlinedTextField(
                        value = reflectionNote,
                        onValueChange = { reflectionNote = it.take(500) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        placeholder = { Text("Optional personal note (up to 500 characters)") }
                    )
                    Button(
                        onClick = {
                            if (ageGroup != "18 years or older" || answers.size != selected.prompts.size) return@Button
                            val responseText = selected.prompts.joinToString(";") { p ->
                                "${p.id}=${answers[p.id].orEmpty()}"
                            }
                            val summary = buildString {
                                append(selected.title)
                                append("\n")
                                selected.prompts.forEach { p ->
                                    append("• ")
                                    append(p.text)
                                    append("\n  ")
                                    append(answers[p.id].orEmpty())
                                    append("\n")
                                }
                                if (reflectionNote.isNotBlank()) {
                                    append("\nYour note: ")
                                    append(reflectionNote.trim())
                                }
                            }
                            scope.launch {
                                dao.insert(
                                    ReflectionSessionEntity(
                                        activityId = selected.id,
                                        responses = responseText,
                                        reflectionSummary = summary,
                                        ageGroupAtCompletion = ageGroup,
                                        completedAtEpochMillis = System.currentTimeMillis(),
                                        contentVersion = "1.0",
                                        acknowledgementAtEpochMillis = acknowledgementAt
                                    )
                                )
                                savedSummary = summary
                            }
                        },
                        enabled = answered == selected.prompts.size && ageGroup == "18 years or older",
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save my reflection") }
                    Text("Your answers are stored locally on this device. No score or diagnosis is generated.", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Guided assessments", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = AssessmentInk)
            Text("Structured activities for self-discovery and personal reflection.", color = Color.Gray, fontSize = 13.sp)
        }
        item {
            Surface(color = AssessmentMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Before you begin", color = AssessmentInk, fontWeight = FontWeight.Bold)
                    Text(
                        "These A-Neuro-created activities are educational reflections, not standardised or clinically validated psychological instruments. They do not diagnose, measure a mental health condition or replace a qualified professional. Participation is optional; you may stop at any time.",
                        color = AssessmentInk, fontSize = 12.sp, lineHeight = 18.sp
                    )
                }
            }
        }
        items(GuidedAssessments, key = { it.id }) { assessment ->
            val history = sessions.filter { it.activityId == assessment.id }
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(assessment.title, color = AssessmentInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(assessment.description, color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                    Text("5 prompts · about 3 minutes · no score", color = AssessmentPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Button(onClick = {
                        selectedId = assessment.id
                        currentPromptIndex = 0
                        started = false
                        acknowledged = false
                        answers = emptyMap()
                        reflectionNote = ""
                    }, modifier = Modifier.fillMaxWidth()) { Text("View activity") }
                    if (history.isNotEmpty()) {
                        Text("${history.size} saved reflection(s)", color = Color.Gray, fontSize = 11.sp)
                        history.take(3).forEach { entry ->
                            Text(java.text.DateFormat.getDateTimeInstance().format(java.util.Date(entry.completedAtEpochMillis)), color = Color.Gray, fontSize = 10.sp)
                            Text("Content version: ${entry.contentVersion}", color = Color.Gray, fontSize = 10.sp)
                        Text(if (entry.acknowledgementAtEpochMillis > 0L) "Activity notice acknowledged" else "Acknowledgement not recorded for this entry", color = Color.Gray, fontSize = 10.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { historyDetail = entry.reflectionSummary }) { Text("View reflection") }
                            TextButton(onClick = { pendingHistoryDelete = entry }) { Text("Delete") }
                        }
                        }
                    }
                }
            }
        }
    }

    pendingHistoryDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingHistoryDelete = null },
            title = { Text("Delete saved reflection?") },
            text = { Text("This entry will be permanently deleted from this device. Your other reflections will remain unchanged.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { dao.deleteById(entry.id) }
                    pendingHistoryDelete = null
                }) { Text("Delete reflection") }
            },
            dismissButton = { TextButton(onClick = { pendingHistoryDelete = null }) { Text("Keep reflection") } }
        )
    }

    if (selected != null && !started) {
        AlertDialog(
            onDismissRequest = { selectedId = null },
            title = { Text("Begin ${selected.title}?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("This optional activity contains five original reflection prompts. Your answers stay on this device.")
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(checked = acknowledged, onCheckedChange = { checked ->
                            acknowledged = checked
                            acknowledgementAt = if (checked) System.currentTimeMillis() else 0L
                        })
                        Text("I understand this is not a validated psychological test or diagnosis.", fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { started = true },
                    enabled = acknowledged
                ) { Text("Begin") }
            },
            dismissButton = { TextButton(onClick = { selectedId = null }) { Text("Not now") }
            }
        )
    }
}
