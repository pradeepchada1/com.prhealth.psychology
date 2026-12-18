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


private fun personalityText(language: String, value: String): String {
    if (language == "తెలుగు") return mapOf(
        "A safer path for younger users" to "యువ వినియోగదారుల కోసం మరింత సురక్షితమైన మార్గం",
        "Personality questionnaires are not enabled for this age group in this early build. Youth-specific activities require specialist design, age-appropriate validation, safeguarding and consent review before release." to "ఈ ప్రారంభ సంస్కరణలో ఈ వయస్సు వారికి వ్యక్తిత్వ ప్రశ్నావళులు అందుబాటులో లేవు. యువతకు సంబంధించిన కార్యకలాపాలకు నిపుణుల రూపకల్పన, వయస్సుకు తగిన ధృవీకరణ, భద్రత మరియు సమ్మతి సమీక్ష అవసరం.",
        "Self-discovery" to "ఆత్మాన్వేషణ",
        "Explore everyday preferences and personal patterns." to "రోజువారీ అభిరుచులు మరియు వ్యక్తిగత అలవాట్లను తెలుసుకోండి.",
        "Everyday self-reflection" to "రోజువారీ స్వీయ పరిశీలన",
        "8 prompts · about 3 minutes · saved privately on this device" to "8 ప్రశ్నలు · సుమారు 3 నిమిషాలు · ఈ పరికరంలోనే భద్రంగా నిల్వ",
        "Reflect on curiosity, planning, social energy and adaptability. There are no right or wrong answers." to "ఆసక్తి, ప్రణాళిక, సామాజిక చురుకుదనం మరియు అనుకూలత గురించి ఆలోచించండి. సరైన లేదా తప్పు సమాధానాలు లేవు.",
        "Start reflection" to "పరిశీలన ప్రారంభించండి",
        "What this activity is — and isn't" to "ఈ కార్యకలాపం ఏమిటి — ఏమి కాదు",
        "Previous reflections" to "మునుపటి పరిశీలనలు",
        "Your completed reflections will appear here." to "మీరు పూర్తి చేసిన పరిశీలనలు ఇక్కడ కనిపిస్తాయి.",
        "Delete reflection" to "పరిశీలన తొలగించండి",
        "Your answers are personal information. You can delete individual saved reflections at any time." to "మీ సమాధానాలు వ్యక్తిగత సమాచారం. మీరు ఎప్పుడైనా సేవ్ చేసిన పరిశీలనలను తొలగించవచ్చు.",
        "Complete reflection" to "పరిశీలన పూర్తి చేయండి",
        "Cancel" to "రద్దు చేయండి",
        "Reflection complete" to "పరిశీలన పూర్తయింది",
        "Back to self-discovery" to "ఆత్మాన్వేషణకు తిరిగి వెళ్లండి",
        "Reflection saved" to "పరిశీలన సేవ్ అయింది",
        "Save reflection" to "పరిశీలనను సేవ్ చేయండి"
    )[value] ?: value
    if (language == "हिन्दी") return mapOf(
        "A safer path for younger users" to "कम उम्र के उपयोगकर्ताओं के लिए सुरक्षित विकल्प",
        "Personality questionnaires are not enabled for this age group in this early build. Youth-specific activities require specialist design, age-appropriate validation, safeguarding and consent review before release." to "इस शुरुआती संस्करण में इस आयु वर्ग के लिए व्यक्तित्व प्रश्नावली उपलब्ध नहीं हैं। युवाओं के लिए गतिविधियों को जारी करने से पहले विशेषज्ञ डिज़ाइन, आयु-अनुकूल सत्यापन, सुरक्षा और सहमति की समीक्षा आवश्यक है।",
        "Self-discovery" to "आत्म-खोज",
        "Explore everyday preferences and personal patterns." to "अपनी रोज़मर्रा की पसंद और व्यक्तिगत तरीकों को समझें।",
        "Everyday self-reflection" to "रोज़मर्रा का आत्म-चिंतन",
        "8 prompts · about 3 minutes · saved privately on this device" to "8 प्रश्न · लगभग 3 मिनट · इसी डिवाइस पर निजी रूप से सुरक्षित",
        "Reflect on curiosity, planning, social energy and adaptability. There are no right or wrong answers." to "जिज्ञासा, योजना, सामाजिक ऊर्जा और अनुकूलन पर विचार करें। कोई सही या गलत उत्तर नहीं है।",
        "Start reflection" to "चिंतन शुरू करें",
        "What this activity is — and isn't" to "यह गतिविधि क्या है — और क्या नहीं",
        "Previous reflections" to "पिछले चिंतन",
        "Your completed reflections will appear here." to "आपके पूरे किए गए चिंतन यहाँ दिखाई देंगे।",
        "Delete reflection" to "चिंतन हटाएँ",
        "Your answers are personal information. You can delete individual saved reflections at any time." to "आपके उत्तर निजी जानकारी हैं। आप किसी भी समय सहेजे गए चिंतन हटा सकते हैं।",
        "Complete reflection" to "चिंतन पूरा करें",
        "Cancel" to "रद्द करें",
        "Reflection complete" to "चिंतन पूरा हुआ",
        "Back to self-discovery" to "आत्म-खोज पर वापस जाएँ",
        "Reflection saved" to "चिंतन सहेजा गया",
        "Save reflection" to "चिंतन सहेजें"
    )[value] ?: value
    return value
}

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
fun PersonalityExploreScreen(dao: ReflectionSessionDao, ageGroup: String, language: String = "English") {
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
            Text(personalityText(language, "A safer path for younger users"), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
            Spacer(Modifier.height(10.dp))
            Text(
                "Personality questionnaires are not enabled for this age group in this early build. Youth-specific activities require specialist design, age-appropriate validation, safeguarding and consent review before release.",
                color = Color.Gray, lineHeight = 22.sp
            )
        }
        return
    }

    var selectedActivity by remember { mutableStateOf<SelfDiscoveryActivity?>(null) }

    if (selectedActivity != null) {
        SelfDiscoveryActivityScreen(
            activity = selectedActivity!!,
            dao = dao,
            ageGroup = ageGroup,
            onBack = { selectedActivity = null },
            language = language
        )
        return
    }

    if (showResult) {
        ReflectionResultScreen(
            summary = latestSummary,
            language = language,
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
            language = language,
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
            Text(personalityText(language, "Self-discovery"), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
            Text(personalityText(language, "Explore everyday preferences and personal patterns."), color = Color.Gray, fontSize = 13.sp)
        }
        item {
            Surface(color = ReflectionLavender, shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(personalityText(language, "Everyday self-reflection"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
                    Text(personalityText(language, "8 prompts · about 3 minutes · saved privately on this device"), color = ReflectionInk.copy(alpha = .75f), fontSize = 12.sp)
                    Text(personalityText(language, "Reflect on curiosity, planning, social energy and adaptability. There are no right or wrong answers."), color = ReflectionInk, fontSize = 14.sp, lineHeight = 20.sp)
                    Button(onClick = { started = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Text(personalityText(language, "Start reflection"))
                    }
                }
            }
        }
        item {
            Text(personalityText(language, "What this activity is — and isn't"), fontWeight = FontWeight.Bold, color = ReflectionInk, fontSize = 17.sp)
            Text(
                "This is an original, informal reflection activity created for personal exploration. It is not a validated personality test, clinical assessment, diagnosis or comparison with other people. Its themes are prompts for discussion with yourself, not measured traits.",
                color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp
            )
        }
        item { Text(personalityText(language, "Previous reflections"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ReflectionInk) }
        if (sessions.isEmpty()) {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                    Text(personalityText(language, "Your completed reflections will appear here."), modifier = Modifier.padding(18.dp), color = Color.Gray)
                }
            }
        } else {
            items(sessions, key = { it.id }) { session ->
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(15.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(personalityText(language, "Everyday self-reflection"), modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = ReflectionInk)
                            IconButton(onClick = { scope.launch { dao.deleteById(session.id) } }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete reflection", tint = Color.Gray)
                            }
                        }
                        Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(session.completedAtEpochMillis)), color = Color.Gray, fontSize = 11.sp)
                        Text(personalityText(language, "Content version: ${session.contentVersion} · No acknowledgement step was used"), color = Color.Gray, fontSize = 10.sp)
                        Text(session.reflectionSummary, color = Color(0xFF505867), fontSize = 12.sp, lineHeight = 18.sp, maxLines = 4)
                    }
                }
            }
        }
        item {
            Text(personalityText(language, "Your answers are personal information. You can delete individual saved reflections at any time."), color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ReflectionQuestionnaire(
    answers: Map<String, Int>,
    onAnswer: (String, Int) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    language: String
) {
    val answeredCount = answers.values.count { it in 1..5 }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text(personalityText(language, "Everyday self-reflection"), fontSize = 23.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
            Text(personalityText(language, "$answeredCount of ${ReflectionPrompts.size} answered"), color = Color.Gray, fontSize = 12.sp)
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
                    Text(personalityText(language, prompt.theme).uppercase(), color = ReflectionPurple, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text(personalityText(language, prompt.question), color = ReflectionInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp)
                    ReflectionScale.forEachIndexed { index, label ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = answers[prompt.id] == index + 1,
                                onClick = { onAnswer(prompt.id, index + 1) }
                            )
                            Text(personalityText(language, label), color = ReflectionInk, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        item {
            Text(personalityText(language, "Answer based on what is generally true for you, not just today."), color = Color.Gray, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onSave,
                enabled = answeredCount == ReflectionPrompts.size,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text(personalityText(language, "Complete reflection")) }
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text(personalityText(language, "Cancel")) }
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
private fun ReflectionResultScreen(summary: String, onDone: () -> Unit, language: String) {
    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(personalityText(language, "Reflection complete"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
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
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Text(personalityText(language, "Back to self-discovery")) }
    }
}


private data class SelfDiscoveryActivity(
    val id: String,
    val title: String,
    val description: String,
    val prompts: List<String>
)

private val SelfDiscoveryActivities = listOf(
    SelfDiscoveryActivity(
        "self-discovery-strengths-v1", "Strengths explorer",
        "Notice abilities and qualities you may draw on in everyday life.",
        listOf(
            "I can name something I do well, even if it feels ordinary.",
            "I can recall a time I helped someone or made a useful contribution.",
            "I keep trying when a task matters to me.",
            "I can adapt when my first approach does not work.",
            "I make use of feedback that helps me improve.",
            "I can recognise progress without needing everything to be perfect."
        )
    ),
    SelfDiscoveryActivity(
        "self-discovery-values-v1", "Personal values",
        "Reflect on the principles that guide your choices and priorities.",
        listOf(
            "I can identify what matters most to me at this stage of life.",
            "My daily choices often reflect the things I say are important.",
            "I make time for people and relationships I value.",
            "I can notice when a commitment no longer fits my priorities.",
            "I consider fairness and kindness when making difficult choices.",
            "I can name one small way to live closer to my values this week."
        )
    ),
    SelfDiscoveryActivity(
        "self-discovery-confidence-v1", "Confidence & self-esteem",
        "Explore self-talk, self-respect and confidence in taking manageable steps.",
        listOf(
            "I can try something new even when I feel uncertain.",
            "I can acknowledge a mistake without defining myself by it.",
            "I can accept a compliment without immediately dismissing it.",
            "I can express a preference or need respectfully.",
            "I treat my own needs as worthy of consideration.",
            "I can identify a small step that would help me trust myself more."
        )
    )
)

@Composable
private fun SelfDiscoveryActivityScreen(
    activity: SelfDiscoveryActivity,
    dao: ReflectionSessionDao,
    ageGroup: String,
    onBack: () -> Unit,
    language: String
) {
    val sessions by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var answers by remember(activity.id) { mutableStateOf(activity.prompts.indices.associateWith { 0 }) }
    var saved by remember { mutableStateOf(false) }
    val count = answers.values.count { it in 1..5 }
    if (saved) {
        Column(Modifier.fillMaxSize().background(Color(0xFFFAF9FC)).padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(personalityText(language, "Reflection saved"), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
            Text(personalityText(language, "Your responses are saved locally. You can revisit or delete this reflection in Reflection History."), color = Color.Gray, lineHeight = 21.sp)
            Spacer(Modifier.height(18.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(personalityText(language, "Back to self-discovery")) }
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize().background(Color(0xFFFAF9FC)), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(personalityText(language, activity.title), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ReflectionInk)
            Text(personalityText(language, "$count of 6 answered · There are no right or wrong answers."), color = Color.Gray, fontSize = 12.sp)
            LinearProgressIndicator(progress = count / 6f, modifier = Modifier.fillMaxWidth(), color = ReflectionPurple)
        }
        items(activity.prompts.size) { index ->
            Surface(color = Color.White, shape = RoundedCornerShape(17.dp)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(personalityText(language, "REFLECTION ${index + 1}"), color = ReflectionPurple, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    Text(personalityText(language, activity.prompts[index]), color = ReflectionInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp)
                    ReflectionScale.forEachIndexed { option, label ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = answers[index] == option + 1, onClick = { answers = answers + (index to option + 1) })
                            Text(label, color = ReflectionInk, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        item {
            Text(personalityText(language, "This is a personal reflection exercise, not a psychological test, clinical assessment, diagnosis or measure of self-worth."), color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
            Button(
                onClick = {
                    val summary = activity.prompts.mapIndexed { index, prompt ->
                        "${index + 1}. $prompt — ${ReflectionScale[(answers[index] ?: 1) - 1]}"
                    }.joinToString("\\n")
                    val responses = answers.toSortedMap().entries.joinToString(";") { "item_${it.key + 1}:${it.value}" }
                    scope.launch {
                        dao.insert(ReflectionSessionEntity(
                            activityId = activity.id,
                            responses = responses,
                            reflectionSummary = summary,
                            ageGroupAtCompletion = ageGroup,
                            completedAtEpochMillis = System.currentTimeMillis(),
                            contentVersion = "1.0",
                            acknowledgementAtEpochMillis = 0L
                        ))
                        saved = true
                    }
                },
                enabled = count == 6,
                modifier = Modifier.fillMaxWidth()
            ) { Text(personalityText(language, "Save reflection")) }
            TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(personalityText(language, "Cancel")) }
        }
        item {
            val previous = sessions.filter { it.activityId == activity.id }
            if (previous.isNotEmpty()) Text(personalityText(language, "${previous.size} previous reflection(s) saved"), color = Color.Gray, fontSize = 11.sp)
        }
    }
}
