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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prhealth.psychology.data.local.ReflectionSessionDao
import com.prhealth.psychology.data.local.SleepLogDao
import com.prhealth.psychology.data.local.ReflectionSessionEntity
import com.prhealth.psychology.data.local.JournalEntryDao
import kotlinx.coroutines.launch
import java.time.LocalDate

private val ExploreInk = Color(0xFF17243B)
private val ExplorePurple = Color(0xFF7052A3)
private val ExploreMist = Color(0xFFEDE7F6)

private fun exploreNavLabel(language: String, value: String): String = when (value) {
    "Guided assessments" -> uiText(language, value, "మార్గదర్శక స్వీయ అంచనాలు", "निर्देशित आत्म-चिंतन")
    "Reflection history" -> uiText(language, value, "ఆలోచనల చరిత్ర", "चिंतन इतिहास")
    "Self-discovery" -> uiText(language, value, "స్వీయ అవగాహన", "आत्म-खोज")
    "Emotional intelligence" -> uiText(language, value, "భావోద్వేగ అవగాహన", "भावनात्मक समझ")
    "Emotion patterns" -> uiText(language, value, "భావోద్వేగ నమూనాలు", "भावनाओं के पैटर्न")
    "My recommendations" -> uiText(language, value, "నా సూచనలు", "मेरे सुझाव")
    "Weekly personal summary" -> uiText(language, value, "వారపు వ్యక్తిగత సారాంశం", "साप्ताहिक व्यक्तिगत सारांश")
    "Monthly wellness report" -> uiText(language, value, "నెలవారీ శ్రేయస్సు నివేదిక", "मासिक कल्याण रिपोर्ट")
    "Wellness goals dashboard" -> uiText(language, value, "శ్రేయస్సు లక్ష్యాలు", "कल्याण लक्ष्य")
    "Personal wellness timeline" -> uiText(language, value, "నా శ్రేయస్సు ప్రయాణం", "मेरी कल्याण यात्रा")
    "Daily practice" -> uiText(language, value, "రోజువారీ అభ్యాసం", "दैनिक अभ्यास")
    "Thinking patterns" -> uiText(language, value, "ఆలోచనా విధానాలు", "सोच के पैटर्न")
    "Stress & mindfulness" -> uiText(language, value, "ఒత్తిడి & మైండ్‌ఫుల్‌నెస్", "तनाव और सजगता")
    "Personal growth" -> uiText(language, value, "వ్యక్తిగత ఎదుగుదల", "व्यक्तिगत विकास")
    "Weekly report" -> uiText(language, value, "వారపు నివేదిక", "साप्ताहिक रिपोर्ट")
    "My insights" -> uiText(language, value, "నా విశ్లేషణలు", "मेरी जानकारी")
    "Support & safety" -> uiText(language, value, "సహాయం & భద్రత", "सहायता और सुरक्षा")
    "A-Neuro Companion" -> uiText(language, value, "A-Neuro సహాయకుడు", "A-Neuro साथी")
    "Privacy & settings" -> uiText(language, value, "గోప్యత & సెట్టింగ్‌లు", "गोपनीयता और सेटिंग")
    else -> value
}

private data class TopicPrompt(val id: String, val heading: String, val prompt: String)
private data class DailyPractice(val title: String, val duration: String, val description: String, val steps: List<String>, val reflection: String)
private val dailyPractices = listOf(
 DailyPractice("Name what is here", "3 minutes", "Pause and gently name the feeling you notice right now.", listOf("Take one comfortable breath.", "Notice the strongest feeling present, if any.", "Choose a word that describes it.", "Ask what might help in this moment."), "What did you notice when you named the feeling?"),
 DailyPractice("A balanced thought", "5 minutes", "Explore one thought with curiosity rather than assuming it is the whole story.", listOf("Write down one thought on your mind.", "Separate what you know from what you predict.", "Consider another possible explanation.", "Choose a fair and realistic next step."), "What is one balanced way to describe the situation?"),
 DailyPractice("Notice a small good thing", "2 minutes", "Bring attention to one ordinary moment or experience you appreciate.", listOf("Recall one small thing that went okay today.", "Notice why it mattered.", "Let the moment be enough without comparison."), "What small moment would you like to remember?"),
 DailyPractice("Ground in the present", "3 minutes", "Use your senses to reconnect with your surroundings.", listOf("Notice five things you can see.", "Notice four things you can physically feel.", "Notice three sounds.", "Notice two scents and one taste, if comfortable."), "Which sense helped you feel most present?"),
 DailyPractice("Act in line with a value", "4 minutes", "Choose one small action that reflects something important to you.", listOf("Think of a value that matters today.", "Choose one action small enough to do today.", "Decide when or where you might do it.", "Let it be meaningful without needing to be perfect."), "What value did you choose, and what action could express it?"),
 DailyPractice("A kinder inner voice", "3 minutes", "Respond to yourself with the respect you would offer someone you care about.", listOf("Notice one self-critical sentence.", "Remember that difficult moments happen to people.", "Rewrite the sentence in a kinder but honest way.", "Choose one supportive next step."), "What would a respectful and realistic response sound like?"),
 DailyPractice("Listen with curiosity", "4 minutes", "Reflect on listening carefully while respecting your own needs.", listOf("Think of a recent conversation.", "Recall what the other person may have been expressing.", "Consider one open question you could ask.", "Notice one boundary or need of your own."), "How could curiosity and clear boundaries work together?")
)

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
fun ExploreHubScreen(dao: ReflectionSessionDao, journalDao: JournalEntryDao, ageGroup: String, growthGoalDao: com.prhealth.psychology.data.local.GrowthGoalDao, stressCheckInDao: com.prhealth.psychology.data.local.StressCheckInDao, moodDao: com.prhealth.psychology.data.local.MoodEntryDao, sleepDao: SleepLogDao, onDeleteAll: () -> Unit, onExportBackup: (String) -> Unit, onImportBackup: (String) -> Unit, onValidateBackup: (String) -> Unit, backupStatus: String, backupHistoryJson: String, initialSection: String = "Self-discovery", currentLanguage: String = "English", onLanguageChange: (String) -> Unit = {}, onSectionChange: (String) -> Unit = {}) {
    var section by remember(initialSection) { mutableStateOf(initialSection) }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAF9FC))) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Guided assessments", "Reflection history", "Self-discovery", "Emotional intelligence", "Emotion patterns", "My recommendations", "Weekly personal summary", "Monthly wellness report", "Wellness goals dashboard", "Personal wellness timeline", "Daily practice", "Thinking patterns", "Stress & mindfulness", "Personal growth", "Weekly report", "My insights", "Support & safety", "A-Neuro Companion", "Privacy & settings").forEach { item ->
                FilterChip(
                    selected = section == item,
                    onClick = { section = item; onSectionChange(item) },
                    label = { Text(exploreNavLabel(currentLanguage, item), fontSize = 10.sp) }
                )
            }
        }
        when (section) {
            "Guided assessments" -> GuidedAssessmentScreen(dao, ageGroup, currentLanguage)
            "Reflection history" -> ReflectionHistoryScreen(dao, currentLanguage)
            "Personal growth" -> PersonalGrowthScreen(growthGoalDao, dao, currentLanguage)
            "Weekly report" -> WeeklyGrowthReportScreen(ageGroup, moodDao, stressCheckInDao, sleepDao, dao, growthGoalDao, currentLanguage)
            "My insights" -> PersonalInsightsScreen(ageGroup, moodDao, stressCheckInDao, dao, sleepDao, currentLanguage)
            "Support & safety" -> SafetySupportScreen(currentLanguage)
            "A-Neuro Companion" -> ManoviraCompanionScreen(journalDao, ageGroup, currentLanguage)
            "Privacy & settings" -> PrivacySettingsScreen(onDeleteAll, onExportBackup, onImportBackup, onValidateBackup, backupStatus, backupHistoryJson, currentLanguage, onLanguageChange)
            "Self-discovery" -> PersonalityExploreScreen(dao, ageGroup, currentLanguage)
            "Stress & mindfulness" -> StressMindfulnessScreen(ageGroup, stressCheckInDao, currentLanguage)
            "Emotion patterns" -> EmotionPatternsDashboard(moodDao, currentLanguage)
            "My recommendations" -> PersonalizedWellnessRecommendationsScreen(ageGroup, moodDao, stressCheckInDao, sleepDao, { section = it; onSectionChange(it) }, currentLanguage)
            "Weekly personal summary" -> PersonalizedWeeklySummaryScreen(ageGroup, moodDao, stressCheckInDao, sleepDao, dao)
            "Monthly wellness report" -> MonthlyWellnessReportScreen(ageGroup, moodDao, stressCheckInDao, sleepDao, dao, currentLanguage)
            "Wellness goals dashboard" -> WellnessGoalsDashboardScreen(ageGroup, growthGoalDao, moodDao, stressCheckInDao, sleepDao, currentLanguage)
            "Personal wellness timeline" -> PersonalWellnessTimelineScreen(moodDao, stressCheckInDao, sleepDao, dao, journalDao, growthGoalDao)
            "Daily practice" -> DailyPsychologyPracticeScreen(ageGroup, currentLanguage)
            "Emotional intelligence" -> TopicReflectionScreen(
                dao = dao,
                ageGroup = ageGroup,
                title = "Emotional intelligence",
                subtitle = "Build awareness of feelings, empathy and thoughtful responses.",
                activityId = "emotional-awareness-reflection-v1",
                prompts = EiPrompts,
                note = "Emotional intelligence is a broad topic. This activity is a set of personal reflection prompts, not a measure of emotional intelligence or a judgement of your ability.",
                language = currentLanguage
            )
            else -> TopicReflectionScreen(
                dao = dao,
                ageGroup = ageGroup,
                title = "Thinking patterns",
                subtitle = "Explore how you interpret situations and consider different perspectives.",
                activityId = "thinking-patterns-reflection-v1",
                prompts = ThinkingPrompts,
                note = "Everyone has different ways of thinking. These prompts are for curiosity and learning; they do not identify cognitive distortions, assess mental health or determine whether a thought is correct.",
                language = currentLanguage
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
    note: String,
    language: String = "English"
) {
    val sessions by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var active by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }
    var answers by remember(activityId) { mutableStateOf(prompts.associate { it.id to 0 }) }
    val adult = ageGroup == "18 years or older"

    if (!adult) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(uiText(language, "Youth-specific content is in development", "యువత కోసం ప్రత్యేక కంటెంట్ అభివృద్ధిలో ఉంది", "युवाओं के लिए विशेष सामग्री तैयार की जा रही है"), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
            Spacer(Modifier.height(10.dp))
            Text(uiText(language, "This reflection is not enabled for your age group yet. Youth activities need specialist safeguarding, age-appropriate content and review before activation.", "మీ వయస్సు వర్గానికి ఈ అభ్యాసం ఇంకా అందుబాటులో లేదు. యువత కోసం కార్యకలాపాలు ప్రారంభించే ముందు నిపుణుల భద్రతా సమీక్ష మరియు వయస్సుకు తగిన కంటెంట్ అవసరం.", "यह चिंतन अभी आपके आयु वर्ग के लिए उपलब्ध नहीं है। युवाओं की गतिविधियों के लिए विशेषज्ञ सुरक्षा समीक्षा और आयु-अनुकूल सामग्री आवश्यक है।"), color = Color.Gray, lineHeight = 21.sp)
        }
        return
    }

    if (result.isNotBlank()) {
        Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.Center) {
            Text(uiText(language, "Your reflection", "మీ ఆలోచన", "आपका चिंतन"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
            Spacer(Modifier.height(14.dp))
            Surface(color = ExploreMist, shape = RoundedCornerShape(20.dp)) {
                Text(result, Modifier.padding(18.dp), color = ExploreInk, lineHeight = 22.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text(uiText(language, "This summary describes your selections in this activity only. It is not a score, diagnosis or validated assessment.", "ఈ సారాంశం ఈ కార్యకలాపంలో మీరు ఎంచుకున్న సమాధానాలను మాత్రమే వివరిస్తుంది. ఇది స్కోరు, నిర్ధారణ లేదా ధృవీకరించిన అంచనా కాదు.", "यह सारांश केवल इस गतिविधि में आपके चुने गए उत्तरों का वर्णन है। यह कोई स्कोर, निदान या मान्य परीक्षण नहीं है।"), color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(18.dp))
            Button(onClick = { result = ""; active = false; answers = prompts.associate { it.id to 0 } }, modifier = Modifier.fillMaxWidth()) { Text(uiText(language, "Done", "పూర్తయింది", "हो गया")) }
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
                Text(uiText(language, "$count of ${prompts.size} answered", "$count / ${prompts.size} సమాధానాలు", "$count / ${prompts.size} उत्तर दिए"), color = Color.Gray, fontSize = 12.sp)
                LinearProgressIndicator(progress = count.toFloat() / prompts.size, modifier = Modifier.fillMaxWidth())
            }
            items(prompts, key = { it.id }) { prompt ->
                Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(prompt.heading.uppercase(), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(prompt.prompt, color = ExploreInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp)
                        listOf(uiText(language, "Not like me", "నాకు సరిపోదు", "मेरे जैसा नहीं"), uiText(language, "A little like me", "కొంతవరకు", "थोड़ा-बहुत"), uiText(language, "Sometimes", "కొన్నిసార్లు", "कभी-कभी"), uiText(language, "Mostly like me", "చాలావరకు", "अधिकतर"), uiText(language, "Very much like me", "చాలా వరకు సరిపోతుంది", "बहुत हद तक")).forEachIndexed { index, label ->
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
                ) { Text(uiText(language, "Save reflection", "ఆలోచనను భద్రపరచండి", "चिंतन सहेजें")) }
                TextButton(onClick = { active = false }, modifier = Modifier.fillMaxWidth()) { Text(uiText(language, "Cancel", "రద్దు చేయండి", "रद्द करें")) }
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
                    Button(onClick = { active = true }, modifier = Modifier.fillMaxWidth()) { Text(uiText(language, "Start reflection", "ప్రారంభించండి", "चिंतन शुरू करें")) }
                }
            }
        }
        item { Text(uiText(language, "Saved reflections", "భద్రపరిచిన ఆలోచనలు", "सहेजे गए चिंतन"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ExploreInk) }
        items(sessions.filter { it.activityId == activityId }, key = { it.id }) { session ->
            Surface(color = Color.White, shape = RoundedCornerShape(15.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text(java.text.DateFormat.getDateTimeInstance().format(java.util.Date(session.completedAtEpochMillis)), color = Color.Gray, fontSize = 11.sp)
                    Text("Content version: ${session.contentVersion} · No acknowledgement step was used", color = Color.Gray, fontSize = 10.sp)
                    Text(session.reflectionSummary, color = ExploreInk, fontSize = 12.sp, lineHeight = 18.sp)
                    TextButton(onClick = { scope.launch { dao.deleteById(session.id) } }) { Text(uiText(language, "Delete reflection", "ఆలోచనను తొలగించండి", "चिंतन हटाएँ")) }
                }
            }
        }
    }
}



private fun emotionPatternsText(language: String, value: String): String = when (value) {
    "Your emotional patterns" -> uiText(language, value, "మీ భావోద్వేగ నమూనాలు", "आपके भावनात्मक पैटर्न")
    "A gentle overview of the emotions and possible influences you have chosen to record." -> uiText(language, value, "మీరు నమోదు చేసిన భావోద్వేగాలు మరియు సాధ్యమైన ప్రభావాల యొక్క సరళమైన సమీక్ష.", "आपके द्वारा दर्ज की गई भावनाओं और संभावित प्रभावों का एक सरल अवलोकन।")
    "TIME PERIOD" -> uiText(language, value, "కాల వ్యవధి", "समय अवधि")
    "EMOTIONS YOU RECORDED MOST" -> uiText(language, value, "మీరు ఎక్కువగా నమోదు చేసిన భావాలు", "आपके द्वारा सबसे अधिक दर्ज की गई भावनाएँ")
    "No emotion tags recorded in this period yet." -> uiText(language, value, "ఈ వ్యవధిలో ఇంకా భావోద్వేగ ట్యాగ్‌లు నమోదు కాలేదు.", "इस अवधि में अभी तक कोई भावना टैग दर्ज नहीं है।")
    "POSSIBLE INFLUENCES YOU NOTED" -> uiText(language, value, "మీరు గమనించిన సాధ్యమైన ప్రభావాలు", "आपके द्वारा नोट किए गए संभावित प्रभाव")
    "No possible influences recorded in this period yet." -> uiText(language, value, "ఈ వ్యవధిలో ఇంకా సాధ్యమైన ప్రభావాలు నమోదు కాలేదు.", "इस अवधि में अभी तक कोई संभावित प्रभाव दर्ज नहीं है।")
    "TAGS YOU RECORDED TOGETHER" -> uiText(language, value, "మీరు కలిసి నమోదు చేసిన ట్యాగ్‌లు", "आपके द्वारा साथ में दर्ज टैग")
    "These pairs appeared in the same mood check-in. They are patterns in your selections, not proof that one thing caused another." -> uiText(language, value, "ఈ జంటలు ఒకే మూడ్ చెక్-ఇన్‌లో కనిపించాయి. ఇవి మీ ఎంపికల్లోని నమూనాలు మాత్రమే; ఒకటి మరొకదానికి కారణమని నిరూపించవు.", "ये जोड़े एक ही मूड चेक-इन में दिखाई दिए। ये आपकी पसंद के पैटर्न हैं, कारण-परिणाम का प्रमाण नहीं।")
    "When you record both an emotion and a possible influence in a check-in, their shared appearances will be summarised here." -> uiText(language, value, "మీరు ఒక చెక్-ఇన్‌లో భావోద్వేగం మరియు సాధ్యమైన ప్రభావం రెండింటినీ నమోదు చేసినప్పుడు, వాటి ఉమ్మడి ప్రదర్శనలు ఇక్కడ చూపబడతాయి.", "जब आप एक चेक-इन में भावना और संभावित प्रभाव दोनों दर्ज करते हैं, तो उनकी साझा उपस्थिति यहाँ दिखाई जाएगी।")
    "A useful question: what else was happening in those moments, and does the pattern feel meaningful to you?" -> uiText(language, value, "ఒక ఉపయోగకరమైన ప్రశ్న: ఆ క్షణాల్లో ఇంకేం జరుగుతోంది? ఈ నమూనా మీకు అర్థవంతంగా అనిపిస్తుందా?", "एक उपयोगी प्रश्न: उन क्षणों में और क्या हो रहा था, और क्या यह पैटर्न आपको अर्थपूर्ण लगता है?")
    "YOUR LAST SEVEN DAYS" -> uiText(language, value, "మీ గత ఏడు రోజులు", "आपके पिछले सात दिन")
    "Bars show the number of check-ins per day (scaled to five); they do not represent emotional intensity." -> uiText(language, value, "బార్లు రోజుకు ఎన్ని చెక్-ఇన్‌లు చేశారో చూపిస్తాయి (ఐదుకు అనుగుణంగా); అవి భావోద్వేగ తీవ్రతను సూచించవు.", "बार प्रतिदिन चेक-इन की संख्या दिखाते हैं (पाँच के पैमाने पर); वे भावनात्मक तीव्रता नहीं दर्शाते।")
    "A MOMENT TO REFLECT" -> uiText(language, value, "ఆలోచించడానికి ఒక క్షణం", "चिंतन का एक पल")
    "When this emotion or influence appears, what do you notice in your thoughts, body or surroundings? What small, supportive response might help?" -> uiText(language, value, "ఈ భావం లేదా ప్రభావం కనిపించినప్పుడు, మీ ఆలోచనలు, శరీరం లేదా పరిసరాల్లో ఏమి గమనిస్తారు? ఏ చిన్న సహాయక చర్య ఉపయోగపడవచ్చు?", "जब यह भावना या प्रभाव दिखाई देता है, तो आप अपने विचारों, शरीर या आसपास क्या देखते हैं? कौन-सा छोटा सहायक कदम मदद कर सकता है?")
    "These summaries count only the tags you chose to save. They do not identify causes, measure emotional intelligence or provide a diagnosis." -> uiText(language, value, "ఈ సారాంశాలు మీరు సేవ్ చేయాలని ఎంచుకున్న ట్యాగ్‌లను మాత్రమే లెక్కిస్తాయి. ఇవి కారణాలను గుర్తించవు, భావోద్వేగ మేధస్సును కొలవవు లేదా నిర్ధారణ ఇవ్వవు.", "ये सारांश केवल आपके सहेजे गए टैग गिनते हैं। ये कारणों की पहचान, भावनात्मक बुद्धिमत्ता का मापन या निदान नहीं करते।")
    else -> value
}

@Composable
private fun EmotionPatternsDashboard(moodDao: com.prhealth.psychology.data.local.MoodEntryDao, language: String = "English") {
    val entries by moodDao.observeAll().collectAsState(initial = emptyList())
    var range by remember { mutableIntStateOf(30) }
    val now = System.currentTimeMillis()
    val cutoff = now - range.toLong() * 24L * 60L * 60L * 1000L
    val recent = entries.filter { it.createdAtEpochMillis in cutoff..now }
    val emotionCounts = recent.flatMap { it.emotions.split("|").map(String::trim).filter(String::isNotBlank) }
        .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(6)
    val triggerCounts = recent.flatMap { it.triggers.split("|").map(String::trim).filter(String::isNotBlank) }
        .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(6)
    // Co-occurrence means tags were selected in the same saved check-in; it does not imply causation.
    val recordedTogether = recent.flatMap { entry ->
        val emotions = entry.emotions.split("|").map(String::trim).filter(String::isNotBlank).distinct()
        val influences = entry.triggers.split("|").map(String::trim).filter(String::isNotBlank).distinct()
        emotions.flatMap { emotion -> influences.map { influence -> emotion to influence } }
    }.groupingBy { it }.eachCount().entries
        .sortedWith(compareByDescending<Map.Entry<Pair<String, String>, Int>> { it.value }.thenBy { it.key.first }.thenBy { it.key.second })
        .take(5)
    val days = (6 downTo 0).map { offset ->
        val day = java.time.LocalDate.now().minusDays(offset.toLong())
        val count = recent.count {
            java.time.Instant.ofEpochMilli(it.createdAtEpochMillis).atZone(java.time.ZoneId.systemDefault()).toLocalDate() == day
        }
        day to count
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(emotionPatternsText(language, "Your emotional patterns"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
            Text(emotionPatternsText(language, "A gentle overview of the emotions and possible influences you have chosen to record."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item {
            Surface(color = ExploreMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(emotionPatternsText(language, "TIME PERIOD"), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(7, 30, 90).forEach { days ->
                            FilterChip(selected = range == days, onClick = { range = days }, label = { Text("$days days") })
                        }
                    }
                    Text("${recent.size} mood check-ins in this period", color = ExploreInk, fontSize = 12.sp)
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(emotionPatternsText(language, "EMOTIONS YOU RECORDED MOST"), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    if (emotionCounts.isEmpty()) Text(emotionPatternsText(language, "No emotion tags recorded in this period yet."), color = Color.Gray, fontSize = 13.sp)
                    emotionCounts.forEach { item ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item.key, color = ExploreInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("${item.value}", color = ExplorePurple, fontSize = 12.sp)
                            }
                            LinearProgressIndicator(
                                progress = { (item.value.toFloat() / (emotionCounts.first().value.coerceAtLeast(1))).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                                color = ExplorePurple
                            )
                        }
                    }
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(emotionPatternsText(language, "POSSIBLE INFLUENCES YOU NOTED"), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    if (triggerCounts.isEmpty()) Text(emotionPatternsText(language, "No possible influences recorded in this period yet."), color = Color.Gray, fontSize = 13.sp)
                    triggerCounts.forEach { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.key, color = ExploreInk, fontSize = 13.sp)
                            Text("${item.value} check-ins", color = ExplorePurple, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(emotionPatternsText(language, "TAGS YOU RECORDED TOGETHER"), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(emotionPatternsText(language, "These pairs appeared in the same mood check-in. They are patterns in your selections, not proof that one thing caused another."), color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                    if (recordedTogether.isEmpty()) {
                        Text(emotionPatternsText(language, "When you record both an emotion and a possible influence in a check-in, their shared appearances will be summarised here."), color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                    } else {
                        recordedTogether.forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(pair.key.first, color = ExploreInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text("with " + pair.key.second, color = Color.Gray, fontSize = 11.sp)
                                }
                                Text(pair.value.toString() + if (pair.value == 1) " check-in" else " check-ins", color = ExplorePurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Text(emotionPatternsText(language, "A useful question: what else was happening in those moments, and does the pattern feel meaningful to you?"), color = ExploreInk, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(emotionPatternsText(language, "YOUR LAST SEVEN DAYS"), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    days.forEach { (date, count) ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text(date.format(java.time.format.DateTimeFormatter.ofPattern("EEE")), color = ExploreInk, fontSize = 12.sp, modifier = Modifier.width(42.dp))
                            LinearProgressIndicator(
                                progress = { (count / 5f).coerceIn(0f, 1f) },
                                modifier = Modifier.weight(1f).height(7.dp),
                                color = ExploreTeal
                            )
                            Text("$count", color = ExploreInk, fontSize = 11.sp, modifier = Modifier.width(24.dp))
                        }
                    }
                    Text(emotionPatternsText(language, "Bars show the number of check-ins per day (scaled to five); they do not represent emotional intensity."), color = Color.Gray, fontSize = 10.sp)
                }
            }
        }
        item {
            Surface(color = ExploreMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(emotionPatternsText(language, "A MOMENT TO REFLECT"), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(emotionPatternsText(language, "When this emotion or influence appears, what do you notice in your thoughts, body or surroundings? What small, supportive response might help?"), color = ExploreInk, fontSize = 13.sp, lineHeight = 19.sp)
                    Text(emotionPatternsText(language, "These summaries count only the tags you chose to save. They do not identify causes, measure emotional intelligence or provide a diagnosis."), color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

private val ExploreTeal = Color(0xFF168F88)


private fun practiceUiText(language: String, value: String): String = when (value) {
    "Daily practice is being prepared for younger users" -> uiText(language, value, "యువ వినియోగదారుల కోసం రోజువారీ అభ్యాసం సిద్ధమవుతోంది", "कम उम्र के उपयोगकर्ताओं के लिए दैनिक अभ्यास तैयार किया जा रहा है")
    "These reflective exercises are currently available only in the adult experience while age-appropriate content and safeguarding are reviewed." -> uiText(language, value, "వయస్సుకు తగిన కంటెంట్ మరియు భద్రతా అంశాల సమీక్ష పూర్తయ్యే వరకు ఈ ఆత్మపరిశీలన అభ్యాసాలు పెద్దల విభాగంలో మాత్రమే అందుబాటులో ఉంటాయి.", "आयु-अनुकूल सामग्री और सुरक्षा समीक्षा पूरी होने तक ये चिंतन अभ्यास केवल वयस्क अनुभव में उपलब्ध हैं।")
    "Name what is here" -> uiText(language, value, "ఇప్పుడు ఉన్న భావాన్ని గుర్తించండి", "इस पल की भावना को पहचानें")
    "A balanced thought" -> uiText(language, value, "సమతుల్య ఆలోచన", "संतुलित विचार")
    "Notice a small good thing" -> uiText(language, value, "చిన్న మంచి విషయాన్ని గమనించండి", "एक छोटी अच्छी बात पर ध्यान दें")
    "Ground in the present" -> uiText(language, value, "ప్రస్తుత క్షణంలో నిలకడ పొందండి", "वर्तमान में लौटें")
    "Act in line with a value" -> uiText(language, value, "మీ విలువకు అనుగుణంగా ఒక పని చేయండి", "अपने मूल्य के अनुसार एक कदम उठाएँ")
    "A kinder inner voice" -> uiText(language, value, "మీతో దయగా మాట్లాడుకోండి", "अपने भीतर दयालु आवाज़ अपनाएँ")
    "Listen with curiosity" -> uiText(language, value, "ఆసక్తితో వినండి", "जिज्ञासा से सुनें")
    "3 minutes" -> uiText(language, value, "3 నిమిషాలు", "3 मिनट")
    "5 minutes" -> uiText(language, value, "5 నిమిషాలు", "5 मिनट")
    "2 minutes" -> uiText(language, value, "2 నిమిషాలు", "2 मिनट")
    "4 minutes" -> uiText(language, value, "4 నిమిషాలు", "4 मिनट")
    "Pause and gently name the feeling you notice right now." -> uiText(language, value, "ఇప్పుడు మీరు గమనిస్తున్న భావానికి మెల్లగా ఒక పేరు పెట్టండి.", "रुकें और अभी महसूस हो रही भावना को धीरे से नाम दें।")
    "Take one comfortable breath." -> uiText(language, value, "మీకు సౌకర్యంగా ఒకసారి శ్వాస తీసుకోండి.", "आराम से एक साँस लें।")
    "Notice the strongest feeling present, if any." -> uiText(language, value, "ఏదైనా బలమైన భావం ఉంటే దాన్ని గమనించండి.", "अगर कोई भावना सबसे अधिक महसूस हो रही है, तो उसे पहचानें।")
    "Choose a word that describes it." -> uiText(language, value, "దాన్ని వివరించే ఒక పదాన్ని ఎంచుకోండి.", "उसे बताने वाला एक शब्द चुनें।")
    "Ask what might help in this moment." -> uiText(language, value, "ఈ క్షణంలో మీకు ఏది సహాయపడవచ్చో ఆలోచించండి.", "सोचें कि इस पल क्या मददगार हो सकता है।")
    "What did you notice when you named the feeling?" -> uiText(language, value, "ఆ భావానికి పేరు పెట్టినప్పుడు మీరు ఏమి గమనించారు?", "भावना को नाम देने पर आपने क्या महसूस किया?")
    "Explore one thought with curiosity rather than assuming it is the whole story." -> uiText(language, value, "ఒక ఆలోచననే మొత్తం నిజమని అనుకోకుండా ఆసక్తితో పరిశీలించండి.", "किसी एक विचार को पूरी सच्चाई मानने के बजाय जिज्ञासा से देखें।")
    "Write down one thought on your mind." -> uiText(language, value, "మీ మనసులో ఉన్న ఒక ఆలోచనను రాయండి.", "मन में चल रहे एक विचार को लिखें।")
    "Separate what you know from what you predict." -> uiText(language, value, "మీకు తెలిసిన విషయాలను మీరు ఊహిస్తున్న వాటి నుంచి వేరు చేయండి.", "जो आप जानते हैं उसे अपनी आशंकाओं से अलग करें।")
    "Consider another possible explanation." -> uiText(language, value, "మరో సాధ్యమైన వివరణను ఆలోచించండి.", "एक और संभावित व्याख्या पर विचार करें।")
    "Choose a fair and realistic next step." -> uiText(language, value, "న్యాయమైన, వాస్తవికమైన తదుపరి అడుగును ఎంచుకోండి.", "एक निष्पक्ष और व्यावहारिक अगला कदम चुनें।")
    "What is one balanced way to describe the situation?" -> uiText(language, value, "ఈ పరిస్థితిని సమతుల్యంగా వివరించే ఒక విధానం ఏమిటి?", "इस स्थिति को संतुलित ढंग से बताने का एक तरीका क्या है?")
    "Bring attention to one ordinary moment or experience you appreciate." -> uiText(language, value, "మీకు నచ్చిన ఒక సాధారణ క్షణం లేదా అనుభవంపై దృష్టి పెట్టండి.", "किसी साधारण पल या अनुभव पर ध्यान दें जिसकी आप सराहना करते हैं।")
    "Recall one small thing that went okay today." -> uiText(language, value, "ఈరోజు సరిగ్గా జరిగిన ఒక చిన్న విషయాన్ని గుర్తు చేసుకోండి.", "आज हुई एक छोटी-सी अच्छी बात याद करें।")
    "Notice why it mattered." -> uiText(language, value, "అది మీకు ఎందుకు ముఖ్యమో గమనించండి.", "ध्यान दें कि वह आपके लिए क्यों मायने रखती थी।")
    "Let the moment be enough without comparison." -> uiText(language, value, "పోల్చకుండా ఆ క్షణాన్ని అలాగే స్వీకరించండి.", "तुलना किए बिना उस पल को पर्याप्त मानें।")
    "What small moment would you like to remember?" -> uiText(language, value, "మీరు గుర్తుంచుకోవాలనుకునే చిన్న క్షణం ఏది?", "आप कौन-सा छोटा पल याद रखना चाहेंगे?")
    "Use your senses to reconnect with your surroundings." -> uiText(language, value, "మీ పరిసరాలతో మళ్లీ అనుసంధానమవడానికి ఇంద్రియాలను ఉపయోగించండి.", "अपने आसपास से जुड़ने के लिए अपनी इंद्रियों का उपयोग करें।")
    "Notice five things you can see." -> uiText(language, value, "మీరు చూడగలిగే ఐదు విషయాలను గమనించండి.", "ऐसी पाँच चीज़ें देखें जिन्हें आप देख सकते हैं।")
    "Notice four things you can physically feel." -> uiText(language, value, "శరీరంతో స్పృశించగల నాలుగు విషయాలను గమనించండి.", "ऐसी चार चीज़ें महसूस करें जिन्हें आप छू सकते हैं।")
    "Notice three sounds." -> uiText(language, value, "మూడు శబ్దాలను గమనించండి.", "तीन आवाज़ों पर ध्यान दें।")
    "Notice two scents and one taste, if comfortable." -> uiText(language, value, "సౌకర్యంగా ఉంటే రెండు వాసనలు, ఒక రుచిని గమనించండి.", "सहज लगे तो दो गंध और एक स्वाद पहचानें।")
    "Which sense helped you feel most present?" -> uiText(language, value, "ప్రస్తుత క్షణంలో ఉండటానికి ఏ ఇంద్రియం ఎక్కువగా సహాయపడింది?", "वर्तमान में रहने में किस इंद्रिय ने सबसे अधिक मदद की?")
    "Choose one small action that reflects something important to you." -> uiText(language, value, "మీకు ముఖ్యమైన విలువను ప్రతిబింబించే ఒక చిన్న పనిని ఎంచుకోండి.", "ऐसा एक छोटा कदम चुनें जो आपके लिए महत्वपूर्ण मूल्य दर्शाए।")
    "Think of a value that matters today." -> uiText(language, value, "ఈరోజు మీకు ముఖ్యమైన ఒక విలువను ఆలోచించండి.", "आज आपके लिए महत्वपूर्ण किसी मूल्य के बारे में सोचें।")
    "Choose one action small enough to do today." -> uiText(language, value, "ఈరోజే చేయగలిగే చిన్న పనిని ఎంచుకోండి.", "ऐसा छोटा कदम चुनें जिसे आज कर सकें।")
    "Decide when or where you might do it." -> uiText(language, value, "దాన్ని ఎప్పుడు లేదా ఎక్కడ చేయగలరో నిర్ణయించండి.", "तय करें कि आप इसे कब या कहाँ कर सकते हैं।")
    "Let it be meaningful without needing to be perfect." -> uiText(language, value, "పరిపూర్ణంగా చేయాల్సిన అవసరం లేకుండా దానికి అర్థం ఉండనివ్వండి.", "इसे पूर्ण बनाने की ज़रूरत के बिना अर्थपूर्ण होने दें।")
    "What value did you choose, and what action could express it?" -> uiText(language, value, "మీరు ఎంచుకున్న విలువ ఏమిటి? దాన్ని చూపించే పని ఏది?", "आपने कौन-सा मूल्य चुना और कौन-सा कदम उसे दर्शा सकता है?")
    "Respond to yourself with the respect you would offer someone you care about." -> uiText(language, value, "మీకు ఇష్టమైన వ్యక్తికి ఇచ్చే గౌరవంతో మీతో మీరు మాట్లాడుకోండి.", "अपने साथ वैसा ही सम्मान रखें जैसा किसी प्रिय व्यक्ति के साथ रखते हैं।")
    "Notice one self-critical sentence." -> uiText(language, value, "మిమ్మల్ని మీరు విమర్శించుకునే ఒక వాక్యాన్ని గమనించండి.", "अपने बारे में कही गई एक आलोचनात्मक बात पहचानें।")
    "Remember that difficult moments happen to people." -> uiText(language, value, "కష్టమైన క్షణాలు ప్రతి ఒక్కరికీ వస్తాయని గుర్తుంచుకోండి.", "याद रखें कि कठिन पल हर किसी के जीवन में आते हैं।")
    "Rewrite the sentence in a kinder but honest way." -> uiText(language, value, "ఆ వాక్యాన్ని దయగా, నిజాయితీగా మళ్లీ రాయండి.", "उस वाक्य को अधिक दयालु लेकिन ईमानदार तरीके से लिखें।")
    "Choose one supportive next step." -> uiText(language, value, "మీకు తోడ్పడే ఒక తదుపరి అడుగును ఎంచుకోండి.", "अपने लिए सहायक एक अगला कदम चुनें।")
    "What would a respectful and realistic response sound like?" -> uiText(language, value, "గౌరవప్రదమైన, వాస్తవికమైన స్పందన ఎలా ఉంటుంది?", "सम्मानजनक और व्यावहारिक जवाब कैसा होगा?")
    "Reflect on listening carefully while respecting your own needs." -> uiText(language, value, "మీ అవసరాలను గౌరవిస్తూ శ్రద్ధగా వినడం గురించి ఆలోచించండి.", "अपनी ज़रूरतों का सम्मान करते हुए ध्यान से सुनने पर विचार करें।")
    "Think of a recent conversation." -> uiText(language, value, "ఇటీవల జరిగిన ఒక సంభాషణను గుర్తు చేసుకోండి.", "हाल की किसी बातचीत को याद करें।")
    "Recall what the other person may have been expressing." -> uiText(language, value, "ఎదుటి వ్యక్తి ఏమి చెప్పాలనుకున్నారో గుర్తు చేసుకోండి.", "याद करें कि दूसरा व्यक्ति क्या व्यक्त करना चाह रहा था।")
    "Consider one open question you could ask." -> uiText(language, value, "మీరు అడగగల ఒక తెరిచి ఉన్న ప్రశ్నను ఆలోచించండి.", "एक खुला सवाल सोचें जो आप पूछ सकते हैं।")
    "Notice one boundary or need of your own." -> uiText(language, value, "మీ స్వంత హద్దు లేదా అవసరాన్ని గమనించండి.", "अपनी किसी सीमा या ज़रूरत पर ध्यान दें।")
    "How could curiosity and clear boundaries work together?" -> uiText(language, value, "ఆసక్తిగా వినడం, స్పష్టమైన హద్దులు కలిసి ఎలా పనిచేయగలవు?", "जिज्ञासा और स्पष्ट सीमाएँ साथ कैसे काम कर सकती हैं?")
    "TODAY" -> uiText(language, value, "ఈరోజు", "आज")
    "Daily psychology practice" -> uiText(language, value, "రోజువారీ మనోవిజ్ఞాన అభ్యాసం", "दैनिक मनोविज्ञान अभ्यास")
    "One small, practical pause for awareness and personal growth. Your practice changes each day." -> uiText(language, value, "అవగాహన మరియు వ్యక్తిగత ఎదుగుదల కోసం ఒక చిన్న ఆచరణాత్మక విరామం. మీ అభ్యాసం ప్రతిరోజూ మారుతుంది.", "जागरूकता और व्यक्तिगत विकास के लिए एक छोटा व्यावहारिक विराम। आपका अभ्यास हर दिन बदलता है।")
    "CURRENT STREAK" -> uiText(language, value, "ప్రస్తుత వరుస", "वर्तमान क्रम")
    "TOTAL PRACTICES" -> uiText(language, value, "మొత్తం అభ్యాసాలు", "कुल अभ्यास")
    "day" -> uiText(language, value, "రోజు", "दिन")
    "days" -> uiText(language, value, "రోజులు", "दिन")
    "A moment to reflect" -> uiText(language, value, "ఆలోచించడానికి ఒక క్షణం", "चिंतन का एक पल")
    "Completed today · Undo" -> uiText(language, value, "ఈరోజు పూర్తయింది · రద్దు", "आज पूरा हुआ · पूर्ववत करें")
    "Mark today's practice complete" -> uiText(language, value, "ఈరోజు అభ్యాసాన్ని పూర్తయినట్లు గుర్తించండి", "आज का अभ्यास पूरा चिह्नित करें")
    "Nice work making space for yourself today. You can return tomorrow; there is no need to keep a perfect streak." -> uiText(language, value, "ఈరోజు మీ కోసం సమయం కేటాయించడం మంచి విషయం. రేపు మళ్లీ కొనసాగించవచ్చు; వరుసను పరిపూర్ణంగా ఉంచాల్సిన అవసరం లేదు.", "आज अपने लिए समय निकालना अच्छी बात है। आप कल फिर लौट सकते हैं; लगातार क्रम बनाए रखना ज़रूरी नहीं है।")
    "Practices are optional educational self-reflection activities, not therapy, diagnosis or treatment. Skip or stop any exercise that feels uncomfortable. A missed day is okay; your wellbeing matters more than a streak." -> uiText(language, value, "ఈ అభ్యాసాలు ఐచ్ఛిక విద్యా ఆత్మపరిశీలన కార్యకలాపాలు మాత్రమే; చికిత్స, నిర్ధారణ లేదా థెరపీ కావు. అసౌకర్యంగా అనిపిస్తే ఆపండి. ఒక రోజు మిస్ అయినా పరవాలేదు; వరుస కంటే మీ శ్రేయస్సే ముఖ్యం.", "ये वैकल्पिक शैक्षिक आत्म-चिंतन गतिविधियाँ हैं, थेरेपी, निदान या उपचार नहीं। असहज लगे तो छोड़ दें या रोक दें। एक दिन छूटना ठीक है; क्रम से अधिक आपका कल्याण महत्वपूर्ण है।")
    else -> value
}

@Composable
private fun DailyPsychologyPracticeScreen(ageGroup: String, language: String = "English") {
 val context = LocalContext.current
 val preferences = remember(context) { context.getSharedPreferences("aneuro_daily_practice", android.content.Context.MODE_PRIVATE) }
 val today = LocalDate.now()
 val todayKey = today.toString()
 val practice = dailyPractices[(today.toEpochDay().mod(dailyPractices.size.toLong())).toInt()]
 var completedDates by remember(preferences) { mutableStateOf(preferences.getStringSet("completed_dates", emptySet())?.toSet() ?: emptySet()) }
 val completedToday = todayKey in completedDates
 val completedSet = completedDates.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet()
 var streak = 0
 var cursor = if (today in completedSet) today else today.minusDays(1)
 while (cursor in completedSet) { streak++; cursor = cursor.minusDays(1) }
 if (ageGroup != "18 years or older") {
  Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
   Text(practiceUiText(language, "Daily practice is being prepared for younger users"), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
   Spacer(Modifier.height(10.dp))
   Text(practiceUiText(language, "These reflective exercises are currently available only in the adult experience while age-appropriate content and safeguarding are reviewed."), color = Color.Gray, lineHeight = 21.sp)
  }
  return
 }
 LazyColumn(Modifier.fillMaxSize().background(Color(0xFFFAF9FC)), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
  item {
   Text(practiceUiText(language, "Daily psychology practice"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
   Spacer(Modifier.height(5.dp))
   Text(practiceUiText(language, "One small, practical pause for awareness and personal growth. Your practice changes each day."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
  }
  item {
   Surface(color = ExploreMist, shape = RoundedCornerShape(18.dp)) {
    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
     Column { Text(practiceUiText(language, "CURRENT STREAK"), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text("$streak ${if (streak == 1) "day" else "days"}", color = ExploreInk, fontSize = 23.sp, fontWeight = FontWeight.Bold) }
     Column(horizontalAlignment = androidx.compose.ui.Alignment.End) { Text(practiceUiText(language, "TOTAL PRACTICES"), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold); Text("${completedDates.size}", color = ExploreInk, fontSize = 23.sp, fontWeight = FontWeight.Bold) }
    }
   }
  }
  item {
   Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
     Text("${practiceUiText(language, "TODAY")} · ${practiceUiText(language, practice.duration).uppercase()}", color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
     Text(practiceUiText(language, practice.title), color = ExploreInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
     Text(practiceUiText(language, practice.description), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
     HorizontalDivider(color = ExploreMist)
     practice.steps.forEachIndexed { index, step ->
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
       Surface(color = ExploreMist, shape = RoundedCornerShape(10.dp)) { Text("${index + 1}", color = ExplorePurple, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
       Text(practiceUiText(language, step), modifier = Modifier.weight(1f), color = ExploreInk, fontSize = 13.sp, lineHeight = 19.sp)
      }
     }
     HorizontalDivider(color = ExploreMist)
     Text(practiceUiText(language, "A moment to reflect"), color = ExploreInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
     Text(practiceUiText(language, practice.reflection), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
     Button(onClick = {
      completedDates = if (completedToday) completedDates - todayKey else completedDates + todayKey
      preferences.edit().putStringSet("completed_dates", completedDates.toSet()).apply()
     }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
      Text(if (completedToday) practiceUiText(language, "Completed today · Undo") else practiceUiText(language, "Mark today's practice complete"))
     }
     if (completedToday) Text(practiceUiText(language, "Nice work making space for yourself today. You can return tomorrow; there is no need to keep a perfect streak."), color = ExplorePurple, fontSize = 12.sp, lineHeight = 18.sp)
    }
   }
  }
  item {
   Surface(color = ExploreMist, shape = RoundedCornerShape(16.dp)) {
    Text(practiceUiText(language, "Practices are optional educational self-reflection activities, not therapy, diagnosis or treatment. Skip or stop any exercise that feels uncomfortable. A missed day is okay; your wellbeing matters more than a streak."), modifier = Modifier.padding(15.dp), color = ExploreInk, fontSize = 12.sp, lineHeight = 18.sp)
   }
  }
 }
}


private data class WellnessRecommendation(
    val title: String,
    val reason: String,
    val action: String,
    val destination: String,
    val detail: String
)


private fun recommendationText(language: String, value: String): String = when (value) {
    "Personal recommendations are not enabled for this age group yet" -> uiText(language, value, "ఈ వయస్సు వర్గానికి వ్యక్తిగత సూచనలు ఇంకా అందుబాటులో లేవు", "इस आयु वर्ग के लिए व्यक्तिगत सुझाव अभी उपलब्ध नहीं हैं")
    "Age-appropriate recommendation experiences need specialist review. Your existing entries remain stored locally." -> uiText(language, value, "వయస్సుకు తగిన సూచనల అనుభవానికి నిపుణుల సమీక్ష అవసరం. మీ ప్రస్తుత నమోదులు ఈ పరికరంలోనే ఉంటాయి.", "आयु-अनुकूल सुझाव अनुभव के लिए विशेषज्ञ समीक्षा आवश्यक है। आपकी मौजूदा प्रविष्टियाँ इसी डिवाइस पर रहेंगी।")
    "Your wellness recommendations" -> uiText(language, value, "మీ శ్రేయస్సు సూచనలు", "आपके कल्याण सुझाव")
    "Gentle suggestions based only on the check-ins you chose to save in the last 14 days." -> uiText(language, value, "గత 14 రోజుల్లో మీరు సేవ్ చేసిన చెక్-ఇన్‌ల ఆధారంగా మాత్రమే సరళమైన సూచనలు.", "पिछले 14 दिनों में आपके द्वारा सहेजे गए चेक-इन पर आधारित सरल सुझाव।")
    "RECENT RECORDS" -> uiText(language, value, "ఇటీవలి నమోదులు", "हाल के रिकॉर्ड")
    "These are simple prompts, not predictions. Missing records are not treated as negative results." -> uiText(language, value, "ఇవి సాధారణ సూచనలు మాత్రమే, అంచనాలు కావు. లేని నమోదులను ప్రతికూల ఫలితాలుగా పరిగణించము.", "ये सरल संकेत हैं, भविष्यवाणियाँ नहीं। अनुपस्थित रिकॉर्ड को नकारात्मक परिणाम नहीं माना जाता।")
    "Make room for a calming pause" -> uiText(language, value, "ప్రశాంతమైన విరామానికి సమయం కేటాయించండి", "शांत विराम के लिए समय निकालें")
    "Try a grounding exercise" -> uiText(language, value, "గ్రౌండింగ్ అభ్యాసాన్ని ప్రయత్నించండి", "ग्राउंडिंग अभ्यास आज़माएँ")
    "Choose the 5–4–3–2–1 grounding practice or gentle breathing. Stop if it feels uncomfortable." -> uiText(language, value, "5–4–3–2–1 గ్రౌండింగ్ అభ్యాసం లేదా మృదువైన శ్వాసాభ్యాసాన్ని ఎంచుకోండి. అసౌకర్యంగా అనిపిస్తే ఆపండి.", "5–4–3–2–1 ग्राउंडिंग अभ्यास या धीमी साँस का अभ्यास चुनें। असहज लगे तो रुक जाएँ।")
    "Try a gentle evening wind-down" -> uiText(language, value, "సాయంత్రం ప్రశాంతంగా విశ్రాంతి తీసుకోండి", "शाम को धीरे-धीरे शांत होने का प्रयास करें")
    "Open sleep wind-down" -> uiText(language, value, "నిద్రకు ముందు విశ్రాంతి తెరవండి", "सोने से पहले शांत दिनचर्या खोलें")
    "Explore the flexible wind-down checklist. It is an educational routine, not a sleep treatment." -> uiText(language, value, "సౌకర్యవంతమైన విశ్రాంతి చెక్‌లిస్ట్‌ను చూడండి. ఇది విద్యాపరమైన అలవాటు మాత్రమే; నిద్ర చికిత్స కాదు.", "लचीली शांत दिनचर्या सूची देखें। यह शैक्षिक दिनचर्या है, नींद का उपचार नहीं।")
    "Give your feelings a little space" -> uiText(language, value, "మీ భావాలకు కొంత సమయం ఇవ్వండి", "अपनी भावनाओं को थोड़ा समय दें")
    "Try a daily reflection" -> uiText(language, value, "రోజువారీ ఆత్మపరిశీలన ప్రయత్నించండి", "दैनिक चिंतन आज़माएँ")
    "Use today's short reflection to name what is present and consider one supportive next step." -> uiText(language, value, "ప్రస్తుత భావాన్ని గుర్తించి, సహాయకరమైన ఒక తదుపరి అడుగును ఆలోచించడానికి నేటి చిన్న ఆత్మపరిశీలనను ఉపయోగించండి.", "मौजूदा भावना को पहचानने और एक सहायक अगले कदम पर विचार करने के लिए आज का छोटा चिंतन करें।")
    "Build a gentle check-in habit" -> uiText(language, value, "సరళమైన చెక్-ఇన్ అలవాటు పెంచుకోండి", "एक सरल चेक-इन आदत बनाएँ")
    "Explore your patterns" -> uiText(language, value, "మీ నమూనాలను పరిశీలించండి", "अपने पैटर्न देखें")
    "A few optional check-ins over time can help you review your own notes. You do not need to track everything." -> uiText(language, value, "కాలక్రమంలో కొన్ని ఐచ్ఛిక చెక్-ఇన్‌లు మీ నమోదులను సమీక్షించడంలో సహాయపడతాయి. ప్రతిదీ నమోదు చేయాల్సిన అవసరం లేదు.", "समय-समय पर कुछ वैकल्पिक चेक-इन आपके नोट्स की समीक्षा में मदद कर सकते हैं। सब कुछ ट्रैक करना ज़रूरी नहीं है।")
    "Continue what feels supportive" -> uiText(language, value, "మీకు సహాయకరంగా అనిపించేదాన్ని కొనసాగించండి", "जो सहायक लगे उसे जारी रखें")
    "Explore your strengths" -> uiText(language, value, "మీ బలాలను తెలుసుకోండి", "अपनी खूबियाँ जानें")
    "Try a strengths or values reflection, or revisit a practice you already find helpful." -> uiText(language, value, "మీ బలాలు లేదా విలువలపై ఆలోచించండి, లేదా మీకు ఉపయోగపడిన అభ్యాసాన్ని మళ్లీ ప్రయత్నించండి.", "अपनी खूबियों या मूल्यों पर चिंतन करें, या किसी उपयोगी अभ्यास को फिर से आज़माएँ।")
    "A-Neuro does not diagnose, predict mental health conditions or determine causes from these ratings. The thresholds are simple wellness prompts, not clinical cut-offs. You remain in control: skip any suggestion that does not feel right. If you are struggling or feel unsafe, reach out to a trusted person or qualified professional." -> uiText(language, value, "A-Neuro ఈ రేటింగ్‌ల ఆధారంగా మానసిక ఆరోగ్య పరిస్థితులను నిర్ధారించదు, అంచనా వేయదు లేదా కారణాలను నిర్ణయించదు. ఈ పరిమితులు సాధారణ శ్రేయస్సు సూచనలు మాత్రమే; వైద్య ప్రమాణాలు కావు. మీకు సరిపోని సూచనలను వదిలేయవచ్చు. ఇబ్బందిగా లేదా అసురక్షితంగా అనిపిస్తే నమ్మకమైన వ్యక్తిని లేదా అర్హత కలిగిన నిపుణుడిని సంప్రదించండి.", "A-Neuro इन रेटिंग के आधार पर मानसिक स्वास्थ्य स्थितियों का निदान, भविष्यवाणी या कारण निर्धारित नहीं करता। ये सीमाएँ केवल सामान्य कल्याण संकेत हैं, चिकित्सीय मानदंड नहीं। जो सुझाव सही न लगे उसे छोड़ सकते हैं। कठिनाई या असुरक्षा महसूस हो तो किसी भरोसेमंद व्यक्ति या योग्य पेशेवर से संपर्क करें।")
    else -> value
}

private fun recommendationReasonText(language: String, reason: String): String {
    val stress = Regex("""Your average self-rated stress was ([0-9.]+) / 5 across (\\d+) recent check-ins\\.""").matchEntire(reason)
    if (stress != null) {
        val score = stress.groupValues[1]
        val count = stress.groupValues[2]
        return when (language) {
            "Telugu" -> "ఇటీవలి $count చెక్-ఇన్‌లలో మీ స్వీయ-రేటింగ్ ఒత్తిడి సగటు $score / 5."
            "Hindi" -> "हाल के $count चेक-इन में आपका औसत स्वयं-रेटेड तनाव $score / 5 था।"
            else -> reason
        }
    }
    val sleep = Regex("""Your average recorded sleep quality was ([0-9.]+) / 5 across (\\d+) sleep logs\\.""").matchEntire(reason)
    if (sleep != null) {
        val score = sleep.groupValues[1]
        val count = sleep.groupValues[2]
        return when (language) {
            "Telugu" -> "ఇటీవలి $count నిద్ర నమోదుల్లో మీ సగటు నిద్ర నాణ్యత $score / 5."
            "Hindi" -> "हाल की $count नींद प्रविष्टियों में आपकी औसत नींद गुणवत्ता $score / 5 थी।"
            else -> reason
        }
    }
    val mood = Regex("""Your average mood intensity rating was ([0-9.]+) / 5 across (\\d+) recent mood check-ins\\.""").matchEntire(reason)
    if (mood != null) {
        val score = mood.groupValues[1]
        val count = mood.groupValues[2]
        return when (language) {
            "Telugu" -> "ఇటీవలి $count మూడ్ చెక్-ఇన్‌లలో మీ సగటు మూడ్ తీవ్రత రేటింగ్ $score / 5."
            "Hindi" -> "हाल के $count मूड चेक-इन में आपकी औसत मूड तीव्रता रेटिंग $score / 5 थी।"
            else -> reason
        }
    }
    return recommendationText(language, reason)
}

@Composable
private fun PersonalizedWellnessRecommendationsScreen(
    ageGroup: String,
    moodDao: com.prhealth.psychology.data.local.MoodEntryDao,
    stressDao: com.prhealth.psychology.data.local.StressCheckInDao,
    sleepDao: SleepLogDao,
    onNavigate: (String) -> Unit,
    language: String = "English"
) {
    val moods by moodDao.observeAll().collectAsState(initial = emptyList())
    val stresses by stressDao.observeAll().collectAsState(initial = emptyList())
    val sleeps by sleepDao.observeAll().collectAsState(initial = emptyList())
    val now = System.currentTimeMillis()
    val start = now - 14L * 24L * 60L * 60L * 1000L
    val recentMoods = moods.filter { it.createdAtEpochMillis in start..now }
    val recentStress = stresses.filter { it.createdAtEpochMillis in start..now }
    val recentSleep = sleeps.filter { it.createdAtEpochMillis in start..now }
    val moodAverage = recentMoods.takeIf { it.isNotEmpty() }?.map { it.intensity }?.average()
    val stressAverage = recentStress.takeIf { it.isNotEmpty() }?.map { it.level }?.average()
    val sleepQualityAverage = recentSleep.takeIf { it.isNotEmpty() }?.map { it.quality }?.average()
    val recommendations = buildList {
        if (stressAverage != null && stressAverage >= 4.0) {
            add(WellnessRecommendation(
                "Make room for a calming pause",
                "Your average self-rated stress was ${String.format("%.1f", stressAverage)} / 5 across ${recentStress.size} recent check-ins.",
                "Try a grounding exercise",
                "Stress & mindfulness",
                "Choose the 5–4–3–2–1 grounding practice or gentle breathing. Stop if it feels uncomfortable."
            ))
        }
        if (sleepQualityAverage != null && sleepQualityAverage <= 2.5) {
            add(WellnessRecommendation(
                "Try a gentle evening wind-down",
                "Your average recorded sleep quality was ${String.format("%.1f", sleepQualityAverage)} / 5 across ${recentSleep.size} sleep logs.",
                "Open sleep wind-down",
                "Stress & mindfulness",
                "Explore the flexible wind-down checklist. It is an educational routine, not a sleep treatment."
            ))
        }
        if (moodAverage != null && moodAverage <= 2.5) {
            add(WellnessRecommendation(
                "Give your feelings a little space",
                "Your average mood intensity rating was ${String.format("%.1f", moodAverage)} / 5 across ${recentMoods.size} recent mood check-ins.",
                "Try a daily reflection",
                "Daily practice",
                "Use today's short reflection to name what is present and consider one supportive next step."
            ))
        }
        if (recentMoods.isEmpty() || recentStress.isEmpty() || recentSleep.isEmpty()) {
            add(WellnessRecommendation(
                "Build a gentle check-in habit",
                "Some areas have no recent entries, so recommendations are limited to the information you chose to record.",
                "Explore your patterns",
                "Emotion patterns",
                "A few optional check-ins over time can help you review your own notes. You do not need to track everything."
            ))
        }
        if (isEmpty()) {
            add(WellnessRecommendation(
                "Continue what feels supportive",
                "Your recent self-ratings do not currently point to one of the simple prompts used here.",
                "Explore your strengths",
                "Self-discovery",
                "Try a strengths or values reflection, or revisit a practice you already find helpful."
            ))
        }
    }
    val adult = ageGroup == "18 years or older"

    if (!adult) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(recommendationText(language, "Personal recommendations are not enabled for this age group yet"), fontSize = 21.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
            Spacer(Modifier.height(8.dp))
            Text(recommendationText(language, "Age-appropriate recommendation experiences need specialist review. Your existing entries remain stored locally."), color = Color.Gray, lineHeight = 20.sp)
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text(recommendationText(language, "Your wellness recommendations"), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
            Text(recommendationText(language, "Gentle suggestions based only on the check-ins you chose to save in the last 14 days."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item {
            Surface(color = ExploreMist, shape = RoundedCornerShape(17.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(recommendationText(language, "RECENT RECORDS"), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("${recentMoods.size} mood · ${recentStress.size} stress · ${recentSleep.size} sleep", color = ExploreInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(recommendationText(language, "These are simple prompts, not predictions. Missing records are not treated as negative results."), color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
        items(recommendations) { recommendation ->
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(recommendationText(language, recommendation.title), color = ExploreInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(recommendationReasonText(language, recommendation.reason), color = ExplorePurple, fontSize = 12.sp, lineHeight = 17.sp)
                    Text(recommendationText(language, recommendation.detail), color = ExploreInk, fontSize = 13.sp, lineHeight = 19.sp)
                    Button(onClick = { onNavigate(recommendation.destination) }, modifier = Modifier.fillMaxWidth()) {
                        Text(recommendationText(language, recommendation.action))
                    }
                }
            }
        }
        item {
            Surface(color = Color(0xFFEAF5F4), shape = RoundedCornerShape(16.dp)) {
                Text(
                    "A-Neuro does not diagnose, predict mental health conditions or determine causes from these ratings. The thresholds are simple wellness prompts, not clinical cut-offs. You remain in control: skip any suggestion that does not feel right. If you are struggling or feel unsafe, reach out to a trusted person or qualified professional.",
                    Modifier.padding(15.dp), color = ExploreInk, fontSize = 11.sp, lineHeight = 17.sp
                )
            }
        }
    }
}

private fun weeklySummaryText(language: String, value: String): String = when (value) {
    "Weekly personal summaries are not enabled for this age group" -> uiText(language, value, "ఈ వయస్సు వర్గానికి వారపు వ్యక్తిగత సారాంశాలు అందుబాటులో లేవు", "इस आयु वर्ग के लिए साप्ताहिक व्यक्तिगत सारांश उपलब्ध नहीं हैं")
    "Age-appropriate reporting needs specialist review. Your saved records remain on this device." -> uiText(language, value, "వయస్సుకు తగిన నివేదికలకు నిపుణుల సమీక్ష అవసరం. మీ నమోదులు ఈ పరికరంలోనే ఉంటాయి.", "आयु-अनुकूल रिपोर्ट के लिए विशेषज्ञ समीक्षा आवश्यक है। आपके रिकॉर्ड इसी डिवाइस पर रहते हैं।")
    "Your week, in perspective" -> uiText(language, value, "మీ వారం ఒక చూపులో", "आपका सप्ताह एक नज़र में")
    "A personal summary of the check-ins and small steps you chose to record." -> uiText(language, value, "మీరు నమోదు చేసిన చెక్-ఇన్‌లు మరియు చిన్న అడుగుల వ్యక్తిగత సారాంశం.", "आपके दर्ज किए गए चेक-इन और छोटे कदमों का व्यक्तिगत सारांश।")
    "SMALL STEPS YOU TOOK" -> uiText(language, value, "మీరు వేసిన చిన్న అడుగులు", "आपके छोटे कदम")
    "Daily practices" -> uiText(language, value, "రోజువారీ అభ్యాసాలు", "दैनिक अभ्यास")
    "Reflections" -> uiText(language, value, "ఆత్మపరిశీలనలు", "चिंतन")
    "A gentle look back" -> uiText(language, value, "గత వారాన్ని ప్రశాంతంగా పరిశీలించండి", "पिछले सप्ताह पर सहज नज़र")
    "What is one small thing you would like to carry into next week?" -> uiText(language, value, "వచ్చే వారంలో కొనసాగించాలనుకునే ఒక చిన్న విషయం ఏమిటి?", "अगले सप्ताह आप कौन-सी एक छोटी अच्छी बात जारी रखना चाहेंगे?")
    "This summary compares this seven-day period with the previous seven days where records exist. Changes do not establish causes or indicate a diagnosis. Practice counts are read from your existing on-device daily-practice history." -> uiText(language, value, "ఈ సారాంశం గత ఏడు రోజులను, అందుబాటులో ఉన్నప్పుడు అంతకుముందు ఏడు రోజులతో పోలుస్తుంది. మార్పులు కారణాలను నిర్ధారించవు లేదా రోగనిర్ధారణను సూచించవు. అభ్యాసాల సంఖ్య మీ పరికరంలోని రోజువారీ అభ్యాస చరిత్ర నుంచి తీసుకోబడుతుంది.", "यह सारांश पिछले सात दिनों की तुलना उपलब्ध होने पर उससे पहले के सात दिनों से करता है। बदलाव कारण या निदान सिद्ध नहीं करते। अभ्यासों की संख्या आपके डिवाइस के दैनिक अभ्यास इतिहास से ली जाती है।")
    "No entries this week" -> uiText(language, value, "ఈ వారం నమోదులు లేవు", "इस सप्ताह कोई प्रविष्टि नहीं")
    "No previous-week data to compare" -> uiText(language, value, "పోల్చడానికి గత వారం డేటా లేదు", "तुलना के लिए पिछले सप्ताह का डेटा नहीं")
    "About the same as last week" -> uiText(language, value, "గత వారంతో దాదాపు సమానం", "पिछले सप्ताह जैसा ही")
    else -> value
}

private fun weeklySummaryDynamicText(language: String, value: String): String {
    val summary = Regex("""You recorded (\\d+) check-in\\(s\\), saved (\\d+) reflection\\(s\\), and completed (\\d+) daily practice\\(s\\) this week\\. Notice what felt useful, without needing to meet a target\\.""").matchEntire(value)
    if (summary != null) {
        val checkins = summary.groupValues[1]
        val reflections = summary.groupValues[2]
        val practices = summary.groupValues[3]
        return when (language) {
            "Telugu" -> "ఈ వారం మీరు $checkins చెక్-ఇన్‌లు నమోదు చేశారు, $reflections ఆత్మపరిశీలనలు సేవ్ చేశారు, $practices రోజువారీ అభ్యాసాలు పూర్తి చేశారు. లక్ష్యాన్ని చేరుకోవాల్సిన అవసరం లేకుండా, మీకు ఉపయోగపడిన విషయాన్ని గమనించండి."
            "Hindi" -> "इस सप्ताह आपने $checkins चेक-इन दर्ज किए, $reflections चिंतन सहेजे और $practices दैनिक अभ्यास पूरे किए। किसी लक्ष्य को पूरा करने का दबाव रखे बिना, जो उपयोगी लगा उस पर ध्यान दें।"
            else -> value
        }
    }
    val comparison = Regex("""([0-9]+) saved record\\(s\\) · (.+)""").matchEntire(value)
    if (comparison != null) {
        val count = comparison.groupValues[1]
        val phrase = weeklySummaryText(language, comparison.groupValues[2])
        return when (language) {
            "Telugu" -> "$count సేవ్ చేసిన నమోదు(లు) · $phrase"
            "Hindi" -> "$count सहेजे गए रिकॉर्ड · $phrase"
            else -> value
        }
    }
    val points = Regex("""([+-][0-9.]+) points vs last week""").matchEntire(value)
    if (points != null) return when (language) {
        "Telugu" -> "గత వారంతో పోలిస్తే ${points.groupValues[1]} పాయింట్లు"
        "Hindi" -> "पिछले सप्ताह की तुलना में ${points.groupValues[1]} अंक"
        else -> value
    }
    return weeklySummaryText(language, value)
}

@Composable
private fun PersonalizedWeeklySummaryScreen(
    ageGroup: String,
    moodDao: com.prhealth.psychology.data.local.MoodEntryDao,
    stressDao: com.prhealth.psychology.data.local.StressCheckInDao,
    sleepDao: SleepLogDao,
    reflectionDao: ReflectionSessionDao,
    language: String = "English"
) {
    val moods by moodDao.observeAll().collectAsState(initial = emptyList())
    val stresses by stressDao.observeAll().collectAsState(initial = emptyList())
    val sleeps by sleepDao.observeAll().collectAsState(initial = emptyList())
    val reflections by reflectionDao.observeAll().collectAsState(initial = emptyList())
    val context = LocalContext.current
    val practicePrefs = remember(context) { context.getSharedPreferences("aneuro_daily_practice", android.content.Context.MODE_PRIVATE) }
    val completedPracticeDates = remember(practicePrefs) { practicePrefs.getStringSet("completed_dates", emptySet())?.toSet().orEmpty() }
    val today = LocalDate.now()
    val zone = java.time.ZoneId.systemDefault()
    val thisStart = today.minusDays(6).atStartOfDay(zone).toInstant().toEpochMilli()
    val thisEnd = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val previousStart = today.minusDays(13).atStartOfDay(zone).toInstant().toEpochMilli()
    val previousEnd = today.minusDays(6).atStartOfDay(zone).toInstant().toEpochMilli()
    val thisMoods = moods.filter { it.createdAtEpochMillis in thisStart until thisEnd }
    val previousMoods = moods.filter { it.createdAtEpochMillis in previousStart until previousEnd }
    val thisStress = stresses.filter { it.createdAtEpochMillis in thisStart until thisEnd }
    val previousStress = stresses.filter { it.createdAtEpochMillis in previousStart until previousEnd }
    val thisSleep = sleeps.filter { it.sleepDateEpochMillis in thisStart until thisEnd }
    val previousSleep = sleeps.filter { it.sleepDateEpochMillis in previousStart until previousEnd }
    val thisReflections = reflections.count { it.completedAtEpochMillis in thisStart until thisEnd }
    val practiceCount = completedPracticeDates.count { value ->
        runCatching { LocalDate.parse(value) }.getOrNull()?.let { !it.isBefore(today.minusDays(6)) && !it.isAfter(today) } == true
    }
    fun average(values: List<Int>): Double? = values.takeIf { it.isNotEmpty() }?.average()
    val moodNow = average(thisMoods.map { it.intensity })
    val moodBefore = average(previousMoods.map { it.intensity })
    val stressNow = average(thisStress.map { it.level })
    val stressBefore = average(previousStress.map { it.level })
    val sleepNow = average(thisSleep.map { it.quality })
    val sleepBefore = average(previousSleep.map { it.quality })
    if (ageGroup != "18 years or older") {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(weeklySummaryText(language, "Weekly personal summaries are not enabled for this age group"), color = ExploreInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(weeklySummaryText(language, "Age-appropriate reporting needs specialist review. Your saved records remain on this device."), color = Color.Gray, lineHeight = 20.sp)
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize().background(Color(0xFFFAF9FC)), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item {
            Text(weeklySummaryText(language, "Your week, in perspective"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ExploreInk)
            Text(weeklySummaryText(language, "A personal summary of the check-ins and small steps you chose to record."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
            Text(
                when (language) {
                    "Telugu" -> "గత 7 రోజులు · " + today.format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", java.util.Locale("te", "IN")))
                    "Hindi" -> "पिछले 7 दिन · " + today.format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", java.util.Locale("hi", "IN")))
                    else -> "Last 7 days · " + today.format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy"))
                },
                color = ExplorePurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
            )
        }
        item {
            Surface(color = ExploreMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(weeklySummaryText(language, "SMALL STEPS YOU TOOK"), color = ExplorePurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text(practiceCount.toString(), color = ExploreInk, fontSize = 22.sp, fontWeight = FontWeight.Bold); Text(weeklySummaryText(language, "Daily practices"), color = ExploreInk, fontSize = 10.sp) }
                        Column { Text(thisReflections.toString(), color = ExploreInk, fontSize = 22.sp, fontWeight = FontWeight.Bold); Text(weeklySummaryText(language, "Reflections"), color = ExploreInk, fontSize = 10.sp) }
                    }
                    Text(
                        when (language) {
                            "Telugu" -> "${thisMoods.size} మూడ్ · ${thisStress.size} ఒత్తిడి · ${thisSleep.size} నిద్ర చెక్-ఇన్‌లు"
                            "Hindi" -> "${thisMoods.size} मूड · ${thisStress.size} तनाव · ${thisSleep.size} नींद चेक-इन"
                            else -> thisMoods.size.toString() + " mood · " + thisStress.size + " stress · " + thisSleep.size + " sleep check-ins"
                        },
                        color = ExploreInk, fontSize = 12.sp
                    )
                }
            }
        }
        item { WeeklyPersonalMetric("Mood self-ratings", moodNow, moodBefore, thisMoods.size, "These ratings describe only the scale you selected.", language) }
        item { WeeklyPersonalMetric("Stress self-ratings", stressNow, stressBefore, thisStress.size, "Stress is shown separately; it is not combined with mood.", language) }
        item { WeeklyPersonalMetric("Sleep quality ratings", sleepNow, sleepBefore, thisSleep.size, "This compares your recorded ratings, not a clinical sleep measure.", language) }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(weeklySummaryText(language, "A gentle look back"), color = ExploreInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(weeklySummaryDynamicText(language, "You recorded " + (thisMoods.size + thisStress.size + thisSleep.size) + " check-in(s), saved " + thisReflections + " reflection(s), and completed " + practiceCount + " daily practice(s) this week. Notice what felt useful, without needing to meet a target."), color = ExploreInk, fontSize = 13.sp, lineHeight = 19.sp)
                    Text(weeklySummaryText(language, "What is one small thing you would like to carry into next week?"), color = ExplorePurple, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
        item {
            Surface(color = ExploreMist, shape = RoundedCornerShape(16.dp)) {
                Text(weeklySummaryText(language, "This summary compares this seven-day period with the previous seven days where records exist. Changes do not establish causes or indicate a diagnosis. Practice counts are read from your existing on-device daily-practice history."), Modifier.padding(15.dp), color = ExploreInk, fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
    }
}

@Composable
private fun WeeklyPersonalMetric(title: String, current: Double?, previous: Double?, count: Int, detail: String, language: String) {
    val comparison = when {
        current == null -> "No entries this week"
        previous == null -> "No previous-week data to compare"
        kotlin.math.abs(current - previous) < 0.05 -> "About the same as last week"
        else -> String.format("%+.1f points vs last week", current - previous)
    }
    Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(weeklySummaryText(language, title), color = ExploreInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(current?.let { String.format("%.1f / 5", it) } ?: weeklySummaryText(language, "No entries this week"), color = ExplorePurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(weeklySummaryDynamicText(language, count.toString() + " saved record(s) · " + comparison), color = Color.Gray, fontSize = 11.sp)
            Text(weeklySummaryText(language, detail), color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}
