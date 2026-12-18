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


private fun assessmentText(language: String, value: String): String {
    val translations = mapOf(
        "Values & priorities" to ("విలువలు మరియు ప్రాధాన్యతలు" to "मूल्य और प्राथमिकताएँ"),
        "Explore what feels important to you when making everyday choices." to ("రోజువారీ నిర్ణయాల్లో మీకు ముఖ్యమైన విషయాలను తెలుసుకోండి." to "रोज़मर्रा के फैसलों में आपके लिए क्या महत्वपूर्ण है, जानें।"),
        "I make time for activities that feel meaningful to me." to ("నాకు అర్థవంతంగా అనిపించే పనులకు సమయం కేటాయిస్తాను." to "मैं अपने लिए अर्थपूर्ण गतिविधियों के लिए समय निकालता/निकालती हूँ।"),
        "My everyday choices generally reflect what matters to me." to ("నా రోజువారీ ఎంపికలు నాకు ముఖ్యమైన విషయాలను ప్రతిబింబిస్తాయి." to "मेरे रोज़मर्रा के चुनाव आमतौर पर मेरी प्राथमिकताओं को दर्शाते हैं।"),
        "I give attention to relationships that I value." to ("నేను విలువైనవిగా భావించే సంబంధాలకు శ్రద్ధ ఇస్తాను." to "मैं उन रिश्तों को समय देता/देती हूँ जिन्हें मैं महत्व देता/देती हूँ।"),
        "I make room for learning and personal growth." to ("నేర్చుకోవడానికి, వ్యక్తిగతంగా ఎదగడానికి సమయం కేటాయిస్తాను." to "मैं सीखने और व्यक्तिगत विकास के लिए समय निकालता/निकालती हूँ।"),
        "I can recognise when I need to protect time for my priorities." to ("నా ప్రాధాన్యతల కోసం సమయాన్ని కేటాయించాల్సిన అవసరాన్ని గుర్తించగలను." to "मैं पहचान सकता/सकती हूँ कि अपनी प्राथमिकताओं के लिए समय बचाना कब ज़रूरी है।"),
        "What is one value you would like to give a little more space to this week?" to ("ఈ వారం మీరు మరింత ప్రాధాన్యత ఇవ్వాలనుకునే ఒక విలువ ఏది?" to "इस सप्ताह आप किस एक मूल्य को थोड़ा अधिक महत्व देना चाहेंगे?"),
        "Personal strengths" to ("వ్యక్తిగత బలాలు" to "व्यक्तिगत खूबियाँ"),
        "Notice abilities and qualities you may draw on in different situations." to ("వివిధ పరిస్థితుల్లో మీకు తోడ్పడే సామర్థ్యాలు, లక్షణాలను గుర్తించండి." to "अलग-अलग परिस्थितियों में काम आने वाली अपनी क्षमताओं और गुणों को पहचानें।"),
        "I can keep going when a task becomes challenging." to ("పని కష్టంగా మారినప్పుడు కూడా కొనసాగగలను." to "काम कठिन होने पर भी मैं प्रयास जारी रख सकता/सकती हूँ।"),
        "I enjoy learning about ideas or experiences that are new to me." to ("నాకు కొత్తగా ఉన్న ఆలోచనలు లేదా అనుభవాల గురించి తెలుసుకోవడం ఇష్టం." to "मुझे नए विचारों और अनुभवों के बारे में सीखना अच्छा लगता है।"),
        "I try to treat people with care and respect." to ("ఇతరులతో శ్రద్ధగా, గౌరవంగా ప్రవర్తించడానికి ప్రయత్నిస్తాను." to "मैं लोगों के साथ सम्मान और संवेदनशीलता से पेश आने की कोशिश करता/करती हूँ।"),
        "I can break a difficult task into smaller steps." to ("కష్టమైన పనిని చిన్న దశలుగా విభజించగలను." to "मैं कठिन काम को छोटे चरणों में बाँट सकता/सकती हूँ।"),
        "I can adjust my approach when circumstances change." to ("పరిస్థితులు మారినప్పుడు నా విధానాన్ని మార్చుకోగలను." to "परिस्थितियाँ बदलने पर मैं अपना तरीका बदल सकता/सकती हूँ।"),
        "Which quality has helped you recently, and how might you use it again?" to ("ఇటీవల మీకు తోడ్పడిన లక్షణం ఏది? దాన్ని మళ్లీ ఎలా ఉపయోగించవచ్చు?" to "हाल में किस गुण ने आपकी मदद की, और आप उसे फिर कैसे इस्तेमाल कर सकते हैं?"),
        "Coping preferences" to ("ఒత్తిడిని ఎదుర్కొనే ప్రాధాన్యతలు" to "तनाव से निपटने की पसंद"),
        "Reflect on the kinds of support and everyday actions that may help during demanding moments." to ("కష్టమైన సమయంలో మీకు తోడ్పడే సహాయం, రోజువారీ చర్యల గురించి ఆలోచించండి." to "कठिन समय में मददगार सहारे और रोज़मर्रा के कदमों पर विचार करें।"),
        "Taking a short pause helps me respond more thoughtfully." to ("కొద్దిసేపు ఆగడం వల్ల ఆలోచించి స్పందించగలుగుతాను." to "थोड़ा रुकने से मैं सोच-समझकर प्रतिक्रिया दे पाता/पाती हूँ।"),
        "I can identify someone I may feel comfortable talking with." to ("సౌకర్యంగా మాట్లాడగల వ్యక్తిని గుర్తించగలను." to "मैं ऐसे व्यक्ति को पहचान सकता/सकती हूँ जिससे बात करना सहज लगे।"),
        "Breaking a problem into smaller steps feels useful to me." to ("సమస్యను చిన్న దశలుగా విభజించడం నాకు ఉపయోగకరంగా అనిపిస్తుంది." to "किसी समस्या को छोटे चरणों में बाँटना मुझे उपयोगी लगता है।"),
        "Gentle movement or a calming activity can help me reset." to ("సున్నితమైన కదలికలు లేదా ప్రశాంతమైన పని మళ్లీ సమతుల్యంగా ఉండటానికి సహాయపడవచ్చు." to "हल्की गतिविधि या शांत करने वाला काम मुझे फिर से संतुलित होने में मदद कर सकता है।"),
        "I can notice when I need rest, space or practical support." to ("నాకు విశ్రాంతి, వ్యక్తిగత సమయం లేదా ఆచరణాత్మక సహాయం అవసరమైనప్పుడు గుర్తించగలను." to "मैं पहचान सकता/सकती हूँ कि मुझे आराम, निजी समय या व्यावहारिक मदद कब चाहिए।"),
        "What is one healthy, realistic action you could try the next time things feel demanding?" to ("తదుపరి సారి పరిస్థితి కష్టంగా అనిపించినప్పుడు మీరు ప్రయత్నించగల ఆరోగ్యకరమైన, సాధ్యమైన చర్య ఏది?" to "अगली बार कठिन समय में आप कौन-सा स्वस्थ और व्यावहारिक कदम आज़मा सकते हैं?"),
        "Not at all" to ("అస్సలు కాదు" to "बिल्कुल नहीं"),
        "A little" to ("కొంచెం" to "थोड़ा"),
        "Somewhat" to ("కొంతవరకు" to "कुछ हद तक"),
        "Quite a bit" to ("చాలావరకు" to "काफी हद तक"),
        "Very much" to ("చాలా ఎక్కువగా" to "बहुत अधिक"),
        "Age-specific assessments are not available yet" to ("వయస్సుకు అనుగుణమైన అంచనాలు ఇంకా అందుబాటులో లేవు" to "आयु-विशिष्ट आकलन अभी उपलब्ध नहीं हैं"),
        "Reflection saved" to ("ఆత్మపరిశీలన భద్రపరచబడింది" to "आत्मचिंतन सहेजा गया"),
        "This is a record of your own selections, not a psychological score, diagnosis, prediction or comparison with other people." to ("ఇది మీరు ఎంచుకున్న సమాధానాల నమోదు మాత్రమే; మానసిక స్కోరు, నిర్ధారణ, అంచనా లేదా ఇతరులతో పోలిక కాదు." to "यह आपके चुने हुए जवाबों का रिकॉर्ड है, कोई मनोवैज्ञानिक स्कोर, निदान, भविष्यवाणी या दूसरों से तुलना नहीं।"),
        "Back to assessments" to ("అంచనాలకు తిరిగి వెళ్లండి" to "आकलन पर वापस जाएँ"),
        "Choose the response that best reflects your experience. There are no right or wrong answers." to ("మీ అనుభవానికి సరిపోయే సమాధానాన్ని ఎంచుకోండి. సరైన లేదా తప్పు సమాధానాలు లేవు." to "अपने अनुभव से मेल खाने वाला जवाब चुनें। कोई सही या गलत जवाब नहीं है।"),
        "Your reflection" to ("మీ ఆత్మపరిశీలన" to "आपका आत्मचिंतन"),
        "Optional personal note (up to 500 characters)" to ("ఐచ్ఛిక వ్యక్తిగత గమనిక (గరిష్ఠంగా 500 అక్షరాలు)" to "वैकल्पिक निजी नोट (अधिकतम 500 अक्षर)"),
        "Save my reflection" to ("నా ఆత్మపరిశీలనను భద్రపరచండి" to "मेरा आत्मचिंतन सहेजें"),
        "Your answers are stored locally on this device. No score or diagnosis is generated." to ("మీ సమాధానాలు ఈ పరికరంలోనే నిల్వ ఉంటాయి. ఎలాంటి స్కోరు లేదా నిర్ధారణ రూపొందించబడదు." to "आपके जवाब इसी डिवाइस पर रहते हैं। कोई स्कोर या निदान नहीं बनाया जाता।"),
        "Guided assessments" to ("మార్గదర్శక ఆత్మపరిశీలన" to "निर्देशित आत्मचिंतन"),
        "Structured activities for self-discovery and personal reflection." to ("ఆత్మ అన్వేషణ, వ్యక్తిగత ఆలోచన కోసం రూపొందించిన అభ్యాసాలు." to "आत्म-खोज और व्यक्तिगत चिंतन के लिए व्यवस्थित गतिविधियाँ।"),
        "Before you begin" to ("ప్రారంభించే ముందు" to "शुरू करने से पहले"),
        "5 prompts · about 3 minutes · no score" to ("5 ప్రశ్నలు · సుమారు 3 నిమిషాలు · స్కోరు లేదు" to "5 प्रश्न · लगभग 3 मिनट · कोई स्कोर नहीं"),
        "View activity" to ("అభ్యాసాన్ని చూడండి" to "गतिविधि देखें"),
        "View reflection" to ("ఆత్మపరిశీలనను చూడండి" to "आत्मचिंतन देखें"),
        "Delete" to ("తొలగించండి" to "हटाएँ"),
        "Delete saved reflection?" to ("భద్రపరిచిన ఆత్మపరిశీలనను తొలగించాలా?" to "सहेजा गया आत्मचिंतन हटाएँ?"),
        "This entry will be permanently deleted from this device. Your other reflections will remain unchanged." to ("ఈ నమోదు పరికరం నుంచి శాశ్వతంగా తొలగించబడుతుంది. ఇతర నమోదులు మారవు." to "यह प्रविष्टि इस डिवाइस से हमेशा के लिए हट जाएगी। आपके अन्य रिकॉर्ड नहीं बदलेंगे।"),
        "Delete reflection" to ("ఆత్మపరిశీలనను తొలగించండి" to "आत्मचिंतन हटाएँ"),
        "Keep reflection" to ("ఆత్మపరిశీలనను ఉంచండి" to "आत्मचिंतन रखें"),
        "This optional activity contains five original reflection prompts. Your answers stay on this device." to ("ఈ ఐచ్ఛిక అభ్యాసంలో ఐదు స్వీయ ఆలోచనా ప్రశ్నలు ఉన్నాయి. మీ సమాధానాలు ఈ పరికరంలోనే ఉంటాయి." to "इस वैकल्पिक गतिविधि में आत्मचिंतन के पाँच मूल प्रश्न हैं। आपके जवाब इसी डिवाइस पर रहेंगे।"),
        "I understand this is not a validated psychological test or diagnosis." to ("ఇది ధృవీకరించబడిన మానసిక పరీక్ష లేదా నిర్ధారణ కాదని అర్థం చేసుకున్నాను." to "मैं समझता/समझती हूँ कि यह प्रमाणित मनोवैज्ञानिक परीक्षण या निदान नहीं है।"),
        "Begin" to ("ప్రారంభించండి" to "शुरू करें"),
        "Not now" to ("ఇప్పుడు వద్దు" to "अभी नहीं"),
        "Next" to ("తదుపరి" to "आगे")
    )
    val translated = translations[value] ?: return value
    return uiText(language, value, translated.first, translated.second)
}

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
fun GuidedAssessmentScreen(dao: ReflectionSessionDao, ageGroup: String, language: String = "English") {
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
            Text(assessmentText(language, "Age-specific assessments are not available yet"), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AssessmentInk)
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
            Text(assessmentText(language, "Reflection saved"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = AssessmentInk)
            Surface(color = AssessmentMist, shape = RoundedCornerShape(18.dp)) {
                Text(savedSummary, Modifier.padding(16.dp), color = AssessmentInk, lineHeight = 21.sp)
            }
            Text(assessmentText(language, "This is a record of your own selections, not a psychological score, diagnosis, prediction or comparison with other people."), color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
            Button(onClick = { savedSummary = ""; selectedId = null; started = false; acknowledged = false }, modifier = Modifier.fillMaxWidth()) {
                Text(assessmentText(language, "Back to assessments"))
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
                Text(assessmentText(language, selected.title), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AssessmentInk)
                Text("$answered of ${selected.prompts.size} responses selected", color = Color.Gray, fontSize = 12.sp)
                LinearProgressIndicator(progress = answered.toFloat() / selected.prompts.size, modifier = Modifier.fillMaxWidth(), color = AssessmentPurple)
                Text(assessmentText(language, "Choose the response that best reflects your experience. There are no right or wrong answers."), color = Color.Gray, fontSize = 12.sp)
            }
            item {
                val prompt = selected.prompts[currentPromptIndex]
                Surface(color = Color.White, shape = RoundedCornerShape(19.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(assessmentText(language, "QUESTION ${currentPromptIndex + 1} OF ${selected.prompts.size}"), color = AssessmentPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text(assessmentText(language, prompt.text), color = AssessmentInk, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 25.sp)
                        AgreementChoices.forEach { choice ->
                            Surface(
                                color = if (answers[prompt.id] == choice) AssessmentMist else Color(0xFFF8F7FA),
                                shape = RoundedCornerShape(13.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    RadioButton(selected = answers[prompt.id] == choice, onClick = { answers = answers + (prompt.id to choice) })
                                    Text(assessmentText(language, choice), color = AssessmentInk, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    OutlinedButton(
                        onClick = { if (currentPromptIndex > 0) currentPromptIndex-- else started = false },
                        modifier = Modifier.weight(1f)
                    ) { Text(if (currentPromptIndex == 0) assessmentText(language, "Exit") else assessmentText(language, "Previous")) }
                    Button(
                        onClick = { if (currentPromptIndex < selected.prompts.lastIndex) currentPromptIndex++ },
                        enabled = answers[prompt.id] != null && currentPromptIndex < selected.prompts.lastIndex,
                        modifier = Modifier.weight(1f)
                    ) { Text(assessmentText(language, "Next")) }
                }
                if (currentPromptIndex == selected.prompts.lastIndex) {
                    Text(assessmentText(language, "Your reflection"), fontWeight = FontWeight.Bold, color = AssessmentInk, fontSize = 16.sp)
                    Text(assessmentText(language, selected.reflectionQuestion), fontWeight = FontWeight.SemiBold, color = AssessmentInk)
                    OutlinedTextField(
                        value = reflectionNote,
                        onValueChange = { reflectionNote = it.take(500) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 4,
                        placeholder = { Text(assessmentText(language, "Optional personal note (up to 500 characters)")) }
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
                    ) { Text(assessmentText(language, "Save my reflection")) }
                    Text(assessmentText(language, "Your answers are stored locally on this device. No score or diagnosis is generated."), color = Color.Gray, fontSize = 11.sp)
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
            Text(assessmentText(language, "Guided assessments"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = AssessmentInk)
            Text(assessmentText(language, "Structured activities for self-discovery and personal reflection."), color = Color.Gray, fontSize = 13.sp)
        }
        item {
            Surface(color = AssessmentMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(assessmentText(language, "Before you begin"), color = AssessmentInk, fontWeight = FontWeight.Bold)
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
                    Text(assessmentText(language, assessment.title), color = AssessmentInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(assessmentText(language, assessment.description), color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                    Text(assessmentText(language, "5 prompts · about 3 minutes · no score"), color = AssessmentPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Button(onClick = {
                        selectedId = assessment.id
                        currentPromptIndex = 0
                        started = false
                        acknowledged = false
                        answers = emptyMap()
                        reflectionNote = ""
                    }, modifier = Modifier.fillMaxWidth()) { Text(assessmentText(language, "View activity")) }
                    if (history.isNotEmpty()) {
                        Text("${history.size} saved reflection(s)", color = Color.Gray, fontSize = 11.sp)
                        history.take(3).forEach { entry ->
                            Text(java.text.DateFormat.getDateTimeInstance().format(java.util.Date(entry.completedAtEpochMillis)), color = Color.Gray, fontSize = 10.sp)
                            Text("Content version: ${entry.contentVersion}", color = Color.Gray, fontSize = 10.sp)
                        Text(if (entry.acknowledgementAtEpochMillis > 0L) "Activity notice acknowledged" else "Acknowledgement not recorded for this entry", color = Color.Gray, fontSize = 10.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { historyDetail = entry.reflectionSummary }) { Text("View reflection") }
                            TextButton(onClick = { pendingHistoryDelete = entry }) { Text(assessmentText(language, "Delete")) }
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
            title = { Text(assessmentText(language, "Delete saved reflection?")) },
            text = { Text(assessmentText(language, "This entry will be permanently deleted from this device. Your other reflections will remain unchanged.")) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { dao.deleteById(entry.id) }
                    pendingHistoryDelete = null
                }) { Text(assessmentText(language, "Delete reflection")) }
            },
            dismissButton = { TextButton(onClick = { pendingHistoryDelete = null }) { Text(assessmentText(language, "Keep reflection")) } }
        )
    }

    if (selected != null && !started) {
        AlertDialog(
            onDismissRequest = { selectedId = null },
            title = { Text("Begin ${assessmentText(language, selected.title)}?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(assessmentText(language, "This optional activity contains five original reflection prompts. Your answers stay on this device."))
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(checked = acknowledged, onCheckedChange = { checked ->
                            acknowledged = checked
                            acknowledgementAt = if (checked) System.currentTimeMillis() else 0L
                        })
                        Text(assessmentText(language, "I understand this is not a validated psychological test or diagnosis."), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { started = true },
                    enabled = acknowledged
                ) { Text(assessmentText(language, "Begin")) }
            },
            dismissButton = { TextButton(onClick = { selectedId = null }) { Text(assessmentText(language, "Not now")) }
            }
        )
    }
}
