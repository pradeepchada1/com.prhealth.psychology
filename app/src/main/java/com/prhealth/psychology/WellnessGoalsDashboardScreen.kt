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
import com.prhealth.psychology.data.local.GrowthGoalEntity
import com.prhealth.psychology.data.local.MoodEntryDao
import com.prhealth.psychology.data.local.SleepLogDao
import com.prhealth.psychology.data.local.StressCheckInDao
import kotlinx.coroutines.launch

private fun goalsDashText(language: String, value: String): String = when (value) {
    "Wellness goals" -> uiText(language, value, "శ్రేయస్సు లక్ష్యాలు", "कल्याण लक्ष्य")
    "This personalised dashboard is currently available for adults. Age-appropriate goal guidance for younger users needs additional specialist review." -> uiText(language, value, "ఈ వ్యక్తిగత డ్యాష్‌బోర్డ్ ప్రస్తుతం పెద్దల కోసం మాత్రమే అందుబాటులో ఉంది. చిన్నవారి కోసం వయస్సుకు తగిన మార్గదర్శకత్వానికి నిపుణుల సమీక్ష అవసరం.", "यह व्यक्तिगत डैशबोर्ड अभी वयस्कों के लिए उपलब्ध है। कम उम्र के उपयोगकर्ताओं के लिए आयु-अनुकूल मार्गदर्शन की विशेषज्ञ समीक्षा आवश्यक है।")
    "Wellness goals & progress" -> uiText(language, value, "శ్రేయస్సు లక్ష్యాలు & పురోగతి", "कल्याण लक्ष्य और प्रगति")
    "Turn your recent check-ins into small, achievable actions. Your information stays on this device." -> uiText(language, value, "మీ ఇటీవలి చెక్-ఇన్‌లను చిన్న, సాధించగల చర్యలుగా మార్చుకోండి. మీ సమాచారం ఈ పరికరంలోనే ఉంటుంది.", "अपने हाल के चेक-इन को छोटे, हासिल किए जा सकने वाले कदमों में बदलें। आपकी जानकारी इसी डिवाइस पर रहती है।")
    "YOUR GOAL JOURNEY" -> uiText(language, value, "మీ లక్ష్య ప్రయాణం", "आपकी लक्ष्य यात्रा")
    "Active" -> uiText(language, value, "క్రియాశీలం", "सक्रिय")
    "Completed" -> uiText(language, value, "పూర్తయ్యాయి", "पूरे")
    "Total" -> uiText(language, value, "మొత్తం", "कुल")
    "Average goal progress" -> uiText(language, value, "లక్ష్యాల సగటు పురోగతి", "लक्ष्यों की औसत प्रगति")
    "complete" -> uiText(language, value, "పూర్తి", "पूर्ण")
    "This tracks goals you chose; it is not a psychological or clinical score." -> uiText(language, value, "ఇది మీరు ఎంచుకున్న లక్ష్యాల పురోగతిని మాత్రమే చూపిస్తుంది; ఇది మానసిక లేదా వైద్య స్కోరు కాదు.", "यह आपके चुने हुए लक्ष्यों की प्रगति दिखाता है; यह मनोवैज्ञानिक या चिकित्सकीय स्कोर नहीं है।")
    "LAST 30 DAYS · YOUR CHECK-INS" -> uiText(language, value, "గత 30 రోజులు · మీ చెక్-ఇన్‌లు", "पिछले 30 दिन · आपके चेक-इन")
    "Mood intensity" -> uiText(language, value, "మూడ్ తీవ్రత", "मूड की तीव्रता")
    "Stress level" -> uiText(language, value, "ఒత్తిడి స్థాయి", "तनाव का स्तर")
    "Sleep quality" -> uiText(language, value, "నిద్ర నాణ్యత", "नींद की गुणवत्ता")
    "These are averages of your own recorded ratings (out of 5). They describe entries only and do not explain causes or diagnose a condition." -> uiText(language, value, "ఇవి మీరు నమోదు చేసిన 5లో రేటింగ్‌ల సగటులు మాత్రమే. ఇవి కారణాలను వివరించవు లేదా ఏ పరిస్థితినీ నిర్ధారించవు.", "ये आपके दर्ज किए गए 5 में से अंकों के औसत हैं। ये केवल प्रविष्टियों का वर्णन करते हैं, कारण नहीं बताते और निदान नहीं करते।")
    "POSSIBLE NEXT STEPS" -> uiText(language, value, "సాధ్యమైన తదుపరి అడుగులు", "संभावित अगले कदम")
    "Optional ideas based on your recent self-reported check-ins. Choose only what feels useful." -> uiText(language, value, "మీరు ఇటీవల నమోదు చేసిన చెక్-ఇన్‌ల ఆధారంగా ఐచ్ఛిక సూచనలు. ఉపయోగకరంగా అనిపించినవే ఎంచుకోండి.", "आपके हाल के स्वयं-रिपोर्ट किए गए चेक-इन पर आधारित वैकल्पिक सुझाव। केवल वही चुनें जो उपयोगी लगें।")
    "Make space for a daily pause" -> uiText(language, value, "రోజువారీ విరామానికి సమయం కేటాయించండి", "रोज़ाना एक शांत विराम लें")
    "Create a gentle wind-down routine" -> uiText(language, value, "సున్నితమైన నిద్రకు ముందు అలవాటు ఏర్పరచుకోండి", "सोने से पहले एक शांत दिनचर्या बनाएँ")
    "Build a supportive daily check-in" -> uiText(language, value, "సహాయక రోజువారీ చెక్-ఇన్ అలవాటు చేసుకోండి", "सहायक दैनिक चेक-इन की आदत बनाएँ")
    "Choose one small personal-growth action" -> uiText(language, value, "వ్యక్తిగత ఎదుగుదలకు ఒక చిన్న చర్య ఎంచుకోండి", "व्यक्तिगत विकास के लिए एक छोटा कदम चुनें")
    "Wellbeing" -> uiText(language, value, "శ్రేయస్సు", "कल्याण")
    "Habits" -> uiText(language, value, "అలవాట్లు", "आदतें")
    "Confidence" -> uiText(language, value, "ఆత్మవిశ్వాసం", "आत्मविश्वास")
    "Try a short grounding or breathing practice on a few days this week." -> uiText(language, value, "ఈ వారం కొన్ని రోజులు చిన్న గ్రౌండింగ్ లేదా శ్వాసాభ్యాసం ప్రయత్నించండి.", "इस सप्ताह कुछ दिनों में छोटा ग्राउंडिंग या साँस का अभ्यास करें।")
    "Choose one relaxing step to repeat before bedtime when practical." -> uiText(language, value, "సాధ్యమైనప్పుడు నిద్రకు ముందు ఒక విశ్రాంతి చర్యను పునరావృతం చేయండి.", "जब संभव हो, सोने से पहले आराम देने वाला एक कदम दोहराएँ।")
    "Set aside a few minutes to name what you feel and identify one supportive next step." -> uiText(language, value, "మీ భావానికి పేరు పెట్టి, సహాయక తదుపరి అడుగును గుర్తించడానికి కొన్ని నిమిషాలు కేటాయించండి.", "अपनी भावना को पहचानने और एक सहायक अगले कदम को चुनने के लिए कुछ मिनट निकालें।")
    "Pick a realistic action connected to a value, strength or interest that matters to you." -> uiText(language, value, "మీకు ముఖ్యమైన విలువ, బలం లేదా ఆసక్తికి సంబంధించిన వాస్తవిక చర్యను ఎంచుకోండి.", "अपने लिए महत्वपूर्ण मूल्य, ताकत या रुचि से जुड़ा एक व्यावहारिक कदम चुनें।")
    "Already in your active goals" -> uiText(language, value, "ఇది ఇప్పటికే మీ క్రియాశీల లక్ష్యాల్లో ఉంది", "यह आपके सक्रिय लक्ष्यों में पहले से है")
    "Add this goal" -> uiText(language, value, "ఈ లక్ష్యాన్ని జోడించండి", "यह लक्ष्य जोड़ें")
    "YOUR ACTIVE GOALS" -> uiText(language, value, "మీ క్రియాశీల లక్ష్యాలు", "आपके सक्रिय लक्ष्य")
    "No active goals yet. Add one of the optional ideas above, or create a goal in Personal Growth." -> uiText(language, value, "ఇంకా క్రియాశీల లక్ష్యాలు లేవు. పై సూచనల్లో ఒకదాన్ని జోడించండి లేదా వ్యక్తిగత ఎదుగుదలలో లక్ష్యాన్ని సృష్టించండి.", "अभी कोई सक्रिय लक्ष्य नहीं है। ऊपर दिए गए वैकल्पिक सुझावों में से एक जोड़ें या व्यक्तिगत विकास में लक्ष्य बनाएँ।")
    "Save progress" -> uiText(language, value, "పురోగతిని సేవ్ చేయండి", "प्रगति सहेजें")
    "No entries" -> uiText(language, value, "నమోదులు లేవు", "कोई प्रविष्टि नहीं")
    "A gentle reminder: progress can be gradual. These suggestions are not treatment plans, predictions or clinical recommendations. If you are struggling, consider talking with someone you trust or a qualified professional." -> uiText(language, value, "ఒక చిన్న గుర్తుచేసింపు: పురోగతి క్రమంగా ఉండవచ్చు. ఇవి చికిత్స ప్రణాళికలు, అంచనాలు లేదా వైద్య సూచనలు కావు. ఇబ్బందిగా ఉంటే, నమ్మకమైన వ్యక్తితో లేదా అర్హత కలిగిన నిపుణుడితో మాట్లాడండి.", "एक कोमल याद: प्रगति धीरे-धीरे हो सकती है। ये उपचार योजनाएँ, भविष्यवाणियाँ या चिकित्सकीय सलाह नहीं हैं। कठिनाई होने पर किसी भरोसेमंद व्यक्ति या योग्य पेशेवर से बात करें।")
    else -> value
}

private val GoalsDashInk = Color(0xFF17243B)
private val GoalsDashPurple = Color(0xFF7052A3)
private val GoalsDashMist = Color(0xFFEDE7F6)

@Composable
fun WellnessGoalsDashboardScreen(
    ageGroup: String,
    goalDao: GrowthGoalDao,
    moodDao: MoodEntryDao,
    stressDao: StressCheckInDao,
    sleepDao: SleepLogDao,
    language: String = "English"
) {
    val goals by goalDao.observeAll().collectAsState(initial = emptyList())
    val moods by moodDao.observeAll().collectAsState(initial = emptyList())
    val stresses by stressDao.observeAll().collectAsState(initial = emptyList())
    val sleeps by sleepDao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val now = System.currentTimeMillis()
    val cutoff = now - 30L * 24L * 60L * 60L * 1000L
    val recentMoods = moods.filter { it.createdAtEpochMillis in cutoff..now }
    val recentStress = stresses.filter { it.createdAtEpochMillis in cutoff..now }
    val recentSleep = sleeps.filter { it.sleepDateEpochMillis in cutoff..now }
    val moodAverage = recentMoods.takeIf { it.isNotEmpty() }?.map { it.intensity.toDouble() }?.average()
    val stressAverage = recentStress.takeIf { it.isNotEmpty() }?.map { it.level.toDouble() }?.average()
    val sleepAverage = recentSleep.takeIf { it.isNotEmpty() }?.map { it.quality.toDouble() }?.average()
    val activeGoals = goals.filter { it.progressPercent < 100 }
    val completedGoals = goals.count { it.progressPercent >= 100 }
    val overallProgress = if (goals.isEmpty()) 0 else goals.map { it.progressPercent.coerceIn(0, 100) }.average().toInt()
    var refresh by remember { mutableIntStateOf(0) }

    if (ageGroup != "18 years or older") {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(goalsDashText(language, "Wellness goals"), color = GoalsDashInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(goalsDashText(language, "This personalised dashboard is currently available for adults. Age-appropriate goal guidance for younger users needs additional specialist review."), color = Color.Gray, lineHeight = 21.sp)
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text(goalsDashText(language, "Wellness goals & progress"), color = GoalsDashInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(goalsDashText(language, "Turn your recent check-ins into small, achievable actions. Your information stays on this device."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item {
            Surface(color = GoalsDashMist, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(goalsDashText(language, "YOUR GOAL JOURNEY"), color = GoalsDashPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        GoalsDashStat(language, "Active", activeGoals.size.toString())
                        GoalsDashStat(language, "Completed", completedGoals.toString())
                        GoalsDashStat(language, "Total", goals.size.toString())
                    }
                    LinearProgressIndicator(progress = overallProgress / 100f, modifier = Modifier.fillMaxWidth(), color = GoalsDashPurple)
                    Text(goalsDashText(language, "Average goal progress") + " · $overallProgress%", color = GoalsDashInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text(goalsDashText(language, "This tracks goals you chose; it is not a psychological or clinical score."), color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(goalsDashText(language, "LAST 30 DAYS · YOUR CHECK-INS"), color = GoalsDashPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp)
                    GoalsDashMetric(language, "Mood intensity", moodAverage, recentMoods.size)
                    GoalsDashMetric(language, "Stress level", stressAverage, recentStress.size)
                    GoalsDashMetric(language, "Sleep quality", sleepAverage, recentSleep.size)
                    Text(goalsDashText(language, "These are averages of your own recorded ratings (out of 5). They describe entries only and do not explain causes or diagnose a condition."), color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
        item {
            Text(goalsDashText(language, "POSSIBLE NEXT STEPS"), color = GoalsDashPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.6.sp)
            Text(goalsDashText(language, "Optional ideas based on your recent self-reported check-ins. Choose only what feels useful."), color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
        }
        val suggestions = buildList {
            if (stressAverage != null && stressAverage >= 4.0) add(Triple("Make space for a daily pause", "Wellbeing", "Try a short grounding or breathing practice on a few days this week."))
            if (sleepAverage != null && sleepAverage <= 2.5) add(Triple("Create a gentle wind-down routine", "Habits", "Choose one relaxing step to repeat before bedtime when practical."))
            if (moodAverage != null && moodAverage <= 2.5) add(Triple("Build a supportive daily check-in", "Wellbeing", "Set aside a few minutes to name what you feel and identify one supportive next step."))
            if (isEmpty()) add(Triple("Choose one small personal-growth action", "Confidence", "Pick a realistic action connected to a value, strength or interest that matters to you."))
        }
        items(suggestions.size) { index ->
            val suggestion = suggestions[index]
            val alreadyExists = goals.any { it.title == suggestion.first && it.progressPercent < 100 }
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(goalsDashText(language, suggestion.second).uppercase(), color = GoalsDashPurple, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    Text(goalsDashText(language, suggestion.first), color = GoalsDashInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(goalsDashText(language, suggestion.third), color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
                    Button(
                        onClick = {
                            val timestamp = System.currentTimeMillis()
                            scope.launch {
                                goalDao.insert(GrowthGoalEntity(
                                    title = suggestion.first,
                                    category = suggestion.second,
                                    description = suggestion.third,
                                    targetDate = "",
                                    createdAtEpochMillis = timestamp,
                                    updatedAtEpochMillis = timestamp
                                ))
                                refresh++
                            }
                        },
                        enabled = !alreadyExists,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (alreadyExists) "Already in your active goals" else "Add this goal") }
                }
            }
        }
        item {
            Text(goalsDashText(language, "YOUR ACTIVE GOALS"), color = GoalsDashPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.6.sp)
        }
        if (activeGoals.isEmpty()) {
            item {
                Text(goalsDashText(language, "No active goals yet. Add one of the optional ideas above, or create a goal in Personal Growth."), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
        items(activeGoals.size, key = { activeGoals[it].id }) { index ->
            val goal = activeGoals[index]
            var slider by remember(goal.id, goal.progressPercent) { mutableFloatStateOf(goal.progressPercent.toFloat()) }
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(goalsDashText(language, goal.category).uppercase(), color = GoalsDashPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(goalsDashText(language, goal.title), color = GoalsDashInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (goal.description.isNotBlank()) Text(goalsDashText(language, goal.description), color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
                    Slider(value = slider, onValueChange = { slider = it }, valueRange = 0f..100f, steps = 19)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${slider.toInt()}% " + goalsDashText(language, "complete"), color = GoalsDashInk, fontSize = 12.sp)
                        TextButton(onClick = {
                            scope.launch {
                                goalDao.update(goal.copy(progressPercent = slider.toInt(), updatedAtEpochMillis = System.currentTimeMillis()))
                                refresh++
                            }
                        }) { Text(goalsDashText(language, "Save progress")) }
                    }
                }
            }
        }
        item {
            Text(goalsDashText(language, "A gentle reminder: progress can be gradual. These suggestions are not treatment plans, predictions or clinical recommendations. If you are struggling, consider talking with someone you trust or a qualified professional."), color = Color.Gray, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun GoalsDashStat(language: String, label: String, value: String) {
    Column {
        Text(value, color = GoalsDashInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(goalsDashText(language, label), color = Color.Gray, fontSize = 10.sp)
    }
}

@Composable
private fun GoalsDashMetric(language: String, label: String, average: Double?, count: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(goalsDashText(language, label), color = GoalsDashInk, fontSize = 12.sp)
        Text(if (average == null) goalsDashText(language, "No entries") else String.format("%.1f / 5 · %d", average, count), color = GoalsDashPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
