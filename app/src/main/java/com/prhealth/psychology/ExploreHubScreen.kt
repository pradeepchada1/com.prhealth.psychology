package com.prhealth.psychology

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import com.prhealth.psychology.data.local.SleepLogDao
import com.prhealth.psychology.data.local.ReflectionSessionEntity
import com.prhealth.psychology.data.local.JournalEntryDao
import kotlinx.coroutines.launch

private val ExploreInk = Color(0xFF17243B)
private val ExplorePurple = Color(0xFF7052A3)
private val ExploreMist = Color(0xFFEDE7F6)

private data class TopicPrompt(val id: String, val heading: String, val prompt: String)

private val EiPrompts = listOf(
    TopicPrompt("ei_pause", "Pause and notice", "When an emotion appears, I can usually notice what I am feeling."),
    TopicPrompt("ei_name", "Name the feeling", "I can find words that describe my emotions with some detail."),
    TopicPrompt("ei_cause", "Notice the context", "I can often identify situations that influence my mood."),
    TopicPrompt("ei_listen", "Listen with curiosity", "I try to understand another person's point of view before responding."),
    TopicPrompt("ei_repair", "Reconnect", "After a disagreement, I can consider a constructive next step."),
    TopicPrompt("ei_kindness", "Self-kindness", "When I make a mistake, I try to speak to myself with understanding.")
)

private val ThinkingPrompts = listOf(
    TopicPrompt("think_evidence", "Check the evidence", "Before accepting a first thought, I look for information that supports or challenges it."),
    TopicPrompt("think_alternative", "Consider alternatives", "I can think of more than one explanation for an uncertain situation."),
    TopicPrompt("think_uncertainty", "Make room for uncertainty", "I can pause before treating a worry as a fact."),
    TopicPrompt("think_perspective", "Take another perspective", "I consider how someone else might see the same situation."),
    TopicPrompt("think_balance", "Notice the full picture", "I try to notice both helpful and difficult parts of an experience."),
    TopicPrompt("think_action", "Choose a useful next step", "When I feel stuck, I can identify one small action within my control.")
)

@Composable
fun ExploreHubScreen(dao: ReflectionSessionDao, journalDao: JournalEntryDao, ageGroup: String, growthGoalDao: com.prhealth.psychology.data.local.GrowthGoalDao, stressCheckInDao: com.prhealth.psychology.data.local.StressCheckInDao, moodDao: com.prhealth.psychology.data.local.MoodEntryDao, sleepDao: SleepLogDao, onDeleteAll: () -> Unit, onExportBackup: () -> Unit, onImportBackup: () -> Unit, backupStatus: String, initialSection: String = "Self-discovery") {
    var section by remember(initialSection) { mutableStateOf(initialSection) }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAF9FC))) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Guided assessments", "Reflection history", "Self-discovery", "Emotional intelligence", "Thinking patterns", "Stress & mindfulness", "Personal growth", "Weekly report", "My insights", "Support & safety", "A-Neuro Companion", "Privacy & settings").forEach { item ->
                FilterChip(
                    selected = section == item,
                    onClick = { section = item },
                    label = { Text(item, fontSize = 10.sp) }
                )
            }
        }
        when (section) {
            "Guided assessments" -> GuidedAssessmentScreen(dao, ageGroup)
            "Reflection history" -> ReflectionHistoryScreen(dao)
            "Personal growth" -> PersonalGrowthScreen(growthGoalDao, dao)
            "Weekly report" -> WeeklyGrowthReportScreen(ageGroup, moodDao, stressCheckInDao, sleepDao, dao, growthGoalDao)
            "My insights" -> PersonalInsightsScreen(ageGroup, moodDao, stressCheckInDao, dao, sleepDao)
            "Support & safety" -> SafetySupportScreen()
            "A-Neuro Companion" -> ManoviraCompanionScreen(journalDao, ageGroup)
            "Privacy & settings" -> PrivacySettingsScreen(onDeleteAll, onExportBackup, onImportBackup, backupStatus)
            "Self-discovery" -> PersonalityExploreScreen(dao, ageGroup)
            "Stress & mindfulness" -> StressMindfulnessScreen(ageGroup, stressCheckInDao)
            "Emotional intelligence" -> TopicReflectionScreen(
                dao = dao,
                ageGroup = ageGroup,
                title = "Emotional intelligence",
                subtitle = "Build awareness of feelings, empathy and thoughtful responses.",
                activityId = "emotional-awareness-reflection-v1",
                prompts = EiPrompts,
                note = "Emotional intelligence is a broad topic. This activity is a set of personal reflection prompts, not a measure of emotional intelligence or a judgement of your ability."
            )
            else -> TopicReflectionScreen(
                dao = dao,
                ageGroup = ageGroup,
                title = "Thinking patterns",
                subtitle = "Explore how you interpret situations and consider different perspectives.",
                activityId = "thinking-patterns-reflection-v1",
                prompts = ThinkingPrompts,
                note = "Everyone has different ways of thinking. These prompts are for curiosity and learning; they do not identify cognitive distortions, assess mental health or determine whether a thought is correct."
            )
        }
    }
}

@Composable
private fun TopicReflectionScreen(
    dao: ReflectionSessionDao,
    ageGroup: String,
    title: String,
    subtitle: String,
    activityId: String,
    prompts: List<TopicPrompt>,
    note: String
) {
    val sessions by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var active by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }
    var answers by remember(activityId) { mutableStateOf(prompts.associate { it.id to 0 }) }
    val adult = ageGroup == "18 years or older"

    if (!adult) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text("Youth-specific content is in development", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
            Spacer(Modifier.height(10.dp))
            Text("This reflection is not enabled for your age group yet. Youth activities need specialist safeguarding, age-appropriate content and review before activation.", color = Color.Gray, lineHeight = 21.sp)
        }
        return
    }

    if (result.isNotBlank()) {
        Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.Center) {
            Text("Your reflection", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
            Spacer(Modifier.height(14.dp))
            Surface(color = ExploreMist, shape = RoundedCornerShape(20.dp)) {
                Text(result, Modifier.padding(18.dp), color = ExploreInk, lineHeight = 22.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text("This summary describes your selections in this activity only. It is not a score, diagnosis or validated assessment.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(18.dp))
            Button(onClick = { result = ""; active = false; answers = prompts.associate { it.id to 0 } }, modifier = Modifier.fillMaxWidth()) { Text("Done") }
        }
        return
    }

    if (active) {
        val count = answers.values.count { it in 1..5 }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
                Text("$count of ${prompts.size} answered", color = Color.Gray, fontSize = 12.sp)
                LinearProgressIndicator(progress = count.toFloat() / prompts.size, modifier = Modifier.fillMaxWidth())
            }
            items(prompts, key = { it.id }) { prompt ->
                Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(prompt.heading.uppercase(), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(prompt.prompt, color = ExploreInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp)
                        listOf("Not like me", "A little like me", "Sometimes", "Mostly like me", "Very much like me").forEachIndexed { index, label ->
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                RadioButton(selected = answers[prompt.id] == index + 1, onClick = { answers = answers + (prompt.id to index + 1) })
                                Text(label, color = ExploreInk, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        val summary = prompts.joinToString(". ") { p ->
                            val choice = answers[p.id] ?: 0
                            "${p.heading}: ${when (choice) { 1 -> "You selected not like me"; 2 -> "You selected a little like me"; 3 -> "You selected sometimes"; 4 -> "You selected mostly like me"; else -> "You selected very much like me" }}"
                        } + "."
                        val serialized = prompts.joinToString(";") { "${it.id}:${answers[it.id] ?: 0}" }
                        scope.launch {
                            dao.insert(ReflectionSessionEntity(activityId = activityId, responses = serialized, reflectionSummary = summary, ageGroupAtCompletion = ageGroup, completedAtEpochMillis = System.currentTimeMillis(), contentVersion = "1.0", acknowledgementAtEpochMillis = 0L))
                            result = summary
                        }
                    },
                    enabled = count == prompts.size,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save reflection") }
                TextButton(onClick = { active = false }, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
            }
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
            Text(subtitle, color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item {
            Surface(color = ExploreMist, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${prompts.size} guided prompts · around 3 minutes", color = ExploreInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(note, color = ExploreInk, fontSize = 13.sp, lineHeight = 19.sp)
                    Button(onClick = { active = true }, modifier = Modifier.fillMaxWidth()) { Text("Start reflection") }
                }
            }
        }
        item { Text("Saved reflections", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ExploreInk) }
        items(sessions.filter { it.activityId == activityId }, key = { it.id }) { session ->
            Surface(color = Color.White, shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text(java.text.DateFormat.getDateTimeInstance().format(java.util.Date(session.completedAtEpochMillis)), color = Color.Gray, fontSize = 11.sp)
                    Text("Content version: ${session.contentVersion} · No acknowledgement step was used", color = Color.Gray, fontSize = 10.sp)
                    Text(session.reflectionSummary, color = ExploreInk, fontSize = 12.sp, lineHeight = 18.sp)
                    TextButton(onClick = { scope.launch { dao.deleteById(session.id) } }) { Text("Delete reflection") }
                }
            }
        }
    }
}
