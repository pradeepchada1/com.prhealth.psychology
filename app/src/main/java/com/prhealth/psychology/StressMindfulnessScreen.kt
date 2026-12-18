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
fun StressMindfulnessScreen(ageGroup: String, stressDao: StressCheckInDao, language: String = "English") {
    var breathing by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf(uiText(language, "Ready when you are", "మీరు సిద్ధంగా ఉన్నప్పుడు ప్రారంభించండి", "जब आप तैयार हों, शुरू करें")) }
    var round by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var groundingDone by remember { mutableStateOf(setOf<Int>()) }
    var windDownDone by remember { mutableStateOf(setOf<Int>()) }

    LaunchedEffect(breathing) {
        if (breathing) {
            finished = false
            round = 0
            repeat(6) { index ->
                phase = uiText(language, "Breathe in gently", "నెమ్మదిగా శ్వాస లోపలికి తీసుకోండి", "धीरे से साँस अंदर लें")
                delay(4000)
                phase = uiText(language, "Breathe out slowly", "నెమ్మదిగా శ్వాస బయటకు వదలండి", "धीरे से साँस बाहर छोड़ें")
                delay(6000)
                round = index + 1
            }
            breathing = false
            finished = true
            phase = uiText(language, "Session complete", "సెషన్ పూర్తయింది", "सत्र पूरा हुआ")
        }
    }

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Text(uiText(language, "Stress & mindfulness", "ఒత్తిడి మరియు మైండ్‌ఫుల్‌నెస్", "तनाव और माइंडफुलनेस"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = CalmInk)
            Text(uiText(language, "Small, gentle practices to pause and reconnect with the present.", "కొద్దిసేపు ఆగి ప్రస్తుత క్షణంపై దృష్టి పెట్టేందుకు సులభమైన అభ్యాసాలు.", "रुकने और वर्तमान पर ध्यान देने के लिए छोटे, सरल अभ्यास।"), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item { StressCheckInCard(stressDao, language) }
        item {
            Surface(color = CalmLavender, shape = RoundedCornerShape(22.dp)) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(uiText(language, "Gentle breathing", "సున్నితమైన శ్వాసాభ్యాసం", "सहज श्वास अभ्यास"), color = CalmInk, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Box(
                        Modifier.size(154.dp).background(if (breathing && phase.contains("in")) CalmTeal.copy(alpha = .18f) else Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (breathing) phase else if (finished) uiText(language, "Well done", "బాగా చేశారు", "बहुत अच्छा") else uiText(language, "Take a pause", "కొద్దిసేపు విరామం తీసుకోండి", "थोड़ा विराम लें"), color = CalmPurple, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(if (breathing) "$round / 6" else uiText(language, "2 minutes", "2 నిమిషాలు", "2 मिनट"), color = CalmInk, fontSize = 12.sp)
                        }
                    }
                    Text(uiText(language, "Follow a comfortable rhythm: breathe in gently for 4 seconds, then breathe out for 6. No breath-holding. Keep it natural.", "సౌకర్యంగా ఉండేలా 4 సెకన్లు శ్వాస లోపలికి తీసుకుని, 6 సెకన్లు బయటకు వదలండి. శ్వాసను ఆపకండి; సహజంగా చేయండి.", "आरामदायक गति रखें: 4 सेकंड साँस अंदर लें और 6 सेकंड बाहर छोड़ें। साँस न रोकें; सहज रहें।"), color = CalmInk, fontSize = 13.sp, lineHeight = 19.sp)
                    Button(
                        onClick = {
                            if (breathing) {
                                breathing = false
                                phase = uiText(language, "Paused", "విరామంలో ఉంది", "रुका हुआ")
                            } else {
                                finished = false
                                breathing = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(if (breathing) uiText(language, "Stop session", "సెషన్ ఆపండి", "सत्र रोकें") else if (finished) uiText(language, "Start again", "మళ్లీ ప్రారంభించండి", "फिर से शुरू करें") else uiText(language, "Start breathing", "శ్వాసాభ్యాసం ప్రారంభించండి", "श्वास अभ्यास शुरू करें")) }
                    Text(uiText(language, "Stop if you feel dizzy, uncomfortable or more anxious. Return to normal breathing.", "తల తిరిగినా, అసౌకర్యంగా లేదా ఆందోళనగా అనిపించినా ఆపి, సాధారణంగా శ్వాస తీసుకోండి.", "चक्कर, असहजता या अधिक घबराहट हो तो रोकें और सामान्य रूप से साँस लें।"), color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
        item {
            Text(uiText(language, "5–4–3–2–1 grounding", "5–4–3–2–1 గ్రౌండింగ్ అభ్యాసం", "5–4–3–2–1 ग्राउंडिंग अभ्यास"), color = CalmInk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(uiText(language, "A simple attention exercise. You can do it seated, standing or wherever you feel comfortable.", "దృష్టిని ప్రస్తుత క్షణంపైకి తీసుకువచ్చే సులభమైన అభ్యాసం. మీకు సౌకర్యంగా ఉన్న చోట కూర్చుని లేదా నిలబడి చేయండి.", "ध्यान को वर्तमान में लाने का सरल अभ्यास। इसे आरामदायक जगह पर बैठकर या खड़े होकर करें।"), color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
        }
        item { GroundingStep("5", uiText(language, "things you can see", "మీరు చూడగలిగేవి", "जो चीज़ें आप देख सकते हैं"), uiText(language, "Look around and quietly name five things.", "చుట్టూ చూసి ఐదు విషయాలను మనసులో పేరుపెట్టండి.", "आसपास देखकर पाँच चीज़ों के नाम मन में लें।")) }
        item { GroundingStep("4", uiText(language, "things you can feel", "మీరు అనుభవించగలిగేవి", "जिन्हें आप महसूस कर सकते हैं"), uiText(language, "Notice four physical sensations, such as your feet on the floor.", "నేలపై పాదాల స్పర్శ వంటి నాలుగు శారీరక అనుభూతులను గమనించండి.", "फर्श पर पैरों के स्पर्श जैसी चार शारीरिक अनुभूतियों पर ध्यान दें।")) }
        item { GroundingStep("3", uiText(language, "things you can hear", "మీరు వినగలిగేవి", "जो आवाज़ें आप सुन सकते हैं"), uiText(language, "Listen for three sounds, near or far.", "దగ్గరగా లేదా దూరంగా వినిపించే మూడు శబ్దాలను గమనించండి.", "पास या दूर से आने वाली तीन आवाज़ों को सुनें।")) }
        item { GroundingStep("2", uiText(language, "things you can smell", "మీరు వాసన చూడగలిగేవి", "जिनकी खुशबू आप महसूस कर सकते हैं"), uiText(language, "Notice two scents, or two smells you remember.", "రెండు వాసనలను లేదా మీకు గుర్తున్న రెండు వాసనలను గమనించండి.", "दो खुशबुओं या याद आने वाली दो गंधों पर ध्यान दें।")) }
        item { GroundingStep("1", uiText(language, "thing you can taste", "మీరు రుచి చూడగలిగేది", "जिसका स्वाद आप महसूस कर सकते हैं"), uiText(language, "Notice one taste, or take a sip of water if available.", "ఒక రుచిని గమనించండి లేదా నీరు ఉంటే ఒక గుటక తాగండి.", "एक स्वाद पर ध्यान दें या पानी उपलब्ध हो तो एक घूँट लें।")) }
        item {
            ToolkitChecklistCard(
                title = uiText(language, "Interactive grounding practice", "గ్రౌండింగ్ సాధన", "ग्राउंडिंग अभ्यास"),
                subtitle = uiText(language, "Move through the senses at your own pace. Skip any step that does not feel comfortable or accessible.", "మీ వేగంతో ఇంద్రియాలపై దృష్టి పెట్టండి. అసౌకర్యంగా ఉన్న దశను వదిలేయండి.", "अपनी गति से इंद्रियों पर ध्यान दें। जो चरण सहज न लगे, उसे छोड़ दें।"),
                steps = listOf(
                    uiText(language, "Notice five things you can see.", "మీరు చూడగలిగే ఐదు విషయాలను గమనించండి.", "पाँच चीज़ें देखें जिन्हें आप देख सकते हैं।"),
                    uiText(language, "Notice four things you can physically feel.", "శారీరకంగా అనుభవించగల నాలుగు విషయాలను గమనించండి.", "चार चीज़ें महसूस करें जिन्हें आप शारीरिक रूप से महसूस कर सकते हैं।"),
                    uiText(language, "Listen for three sounds.", "మూడు శబ్దాలను వినండి.", "तीन आवाज़ें सुनें।"),
                    uiText(language, "Notice two scents, or recall two familiar pleasant smells.", "రెండు వాసనలను లేదా మీకు తెలిసిన రెండు ఆహ్లాదకరమైన వాసనలను గుర్తు చేసుకోండి.", "दो खुशबुओं पर ध्यान दें या दो परिचित सुखद खुशबुओं को याद करें।"),
                    uiText(language, "Notice one taste, or simply take a comfortable breath.", "ఒక రుచిని గమనించండి లేదా సౌకర్యంగా శ్వాస తీసుకోండి.", "एक स्वाद पर ध्यान दें या सहज साँस लें।")
                ),
                completed = groundingDone,
                onToggle = { index -> groundingDone = if (index in groundingDone) groundingDone - index else groundingDone + index },
                onReset = { groundingDone = emptySet() },\n                language = language
            )
        }
        item {
            ToolkitChecklistCard(
                title = uiText(language, "Gentle sleep wind-down", "నిద్రకు ముందు ప్రశాంతమైన అలవాట్లు", "सोने से पहले शांत दिनचर्या"),
                subtitle = uiText(language, "A flexible evening routine. Choose only the steps that suit your situation; this is not a sleep treatment.", "మీ పరిస్థితికి సరిపోయే సాయంత్రపు అలవాట్లను మాత్రమే ఎంచుకోండి. ఇది నిద్రకు వైద్య చికిత్స కాదు.", "यह एक लचीली शाम की दिनचर्या है। अपने अनुसार चरण चुनें; यह नींद का उपचार नहीं है।"),
                steps = listOf(
                    uiText(language, "Dim bright lights and reduce stimulating screen use if practical.", "సాధ్యమైతే ప్రకాశవంతమైన లైట్లను తగ్గించి, ఎక్కువ ఉత్సాహపరిచే స్క్రీన్ వినియోగాన్ని తగ్గించండి.", "संभव हो तो तेज़ रोशनी कम करें और उत्तेजक स्क्रीन उपयोग घटाएँ।"),
                    uiText(language, "Set aside tomorrow's top task or write down a thought to revisit later.", "రేపటి ముఖ్యమైన పనిని సిద్ధం చేసుకోండి లేదా తర్వాత ఆలోచించాల్సిన విషయాన్ని రాసుకోండి.", "कल का मुख्य काम तय करें या बाद में सोचने वाली बात लिख लें।"),
                    uiText(language, "Make your room comfortable, quiet and cool where possible.", "సాధ్యమైనంతవరకు గదిని సౌకర్యంగా, నిశ్శబ్దంగా, చల్లగా ఉంచండి.", "जहाँ संभव हो, कमरे को आरामदायक, शांत और ठंडा रखें।"),
                    uiText(language, "Try a few minutes of relaxed breathing without forcing a rhythm.", "బలవంతంగా లయను పాటించకుండా కొన్ని నిమిషాలు ప్రశాంతంగా శ్వాస తీసుకోండి.", "किसी तय लय को मजबूर किए बिना कुछ मिनट सहज साँस लें।"),
                    uiText(language, "If sleep does not come, rest comfortably and choose a quiet, low-stimulation activity.", "నిద్ర రాకపోతే సౌకర్యంగా విశ్రాంతి తీసుకుని, ప్రశాంతమైన తక్కువ ఉద్దీపన కలిగించే పనిని ఎంచుకోండి.", "नींद न आए तो आराम से विश्राम करें और शांत, कम उत्तेजना वाली गतिविधि चुनें।")
                ),
                completed = windDownDone,
                onToggle = { index -> windDownDone = if (index in windDownDone) windDownDone - index else windDownDone + index },
                onReset = { windDownDone = emptySet() },\n                language = language
            )
        }
        item {
            Surface(color = Color(0xFFEAF5F4), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(uiText(language, "A gentle reminder", "ఒక చిన్న గుర్తు", "एक कोमल याद दिलाना"), color = CalmInk, fontWeight = FontWeight.Bold)
                    Text(uiText(language, "You do not need to feel calm immediately. If an exercise does not feel right, stop and choose something else that feels safe. These tools are educational wellbeing practices, not treatment or emergency support.", "మీరు వెంటనే ప్రశాంతంగా అనిపించుకోవాల్సిన అవసరం లేదు. ఏదైనా అభ్యాసం సరిపోకపోతే ఆపి, మీకు సురక్షితంగా అనిపించే మరో మార్గాన్ని ఎంచుకోండి. ఇవి అవగాహన కోసం మాత్రమే; చికిత్స లేదా అత్యవసర సహాయం కావు.", "आपको तुरंत शांत महसूस करना ज़रूरी नहीं है। कोई अभ्यास सही न लगे तो रोकें और सुरक्षित लगने वाला दूसरा तरीका चुनें। ये केवल जानकारी और कल्याण के अभ्यास हैं, उपचार या आपातकालीन सहायता नहीं।"), color = CalmInk, fontSize = 12.sp, lineHeight = 18.sp)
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
private fun StressCheckInCard(dao: StressCheckInDao, language: String) {
    val entries by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var level by remember { mutableIntStateOf(3) }
    var feeling by remember { mutableStateOf("Tense") }
    var note by remember { mutableStateOf("") }
    val labels = listOf(uiText(language, "Very low", "చాలా తక్కువ", "बहुत कम"), uiText(language, "Low", "తక్కువ", "कम"), uiText(language, "Moderate", "మధ్యస్థం", "मध्यम"), uiText(language, "High", "ఎక్కువ", "अधिक"), uiText(language, "Very high", "చాలా ఎక్కువ", "बहुत अधिक"))

    Surface(color = Color.White, shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(uiText(language, "Stress check-in", "ఒత్తిడి నమోదు", "तनाव दर्ज करें"), color = CalmInk, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text(uiText(language, "How intense does your stress feel right now?", "ఇప్పుడు మీకు ఒత్తిడి ఎంత తీవ్రంగా అనిపిస్తోంది?", "इस समय आपको तनाव कितना तीव्र महसूस हो रहा है?"), color = Color.Gray, fontSize = 13.sp)
            Text("$level / 5 · ${labels[level - 1]}", color = CalmPurple, fontWeight = FontWeight.SemiBold)
            Slider(value = level.toFloat(), onValueChange = { level = it.toInt().coerceIn(1, 5) }, valueRange = 1f..5f, steps = 3)
            Text(uiText(language, "What best describes how you feel?", "మీ ప్రస్తుత భావనను ఏది బాగా వివరిస్తుంది?", "आपकी वर्तमान भावना का सबसे अच्छा वर्णन क्या है?"), color = CalmInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                listOf(uiText(language, "Overwhelmed", "తట్టుకోలేనంతగా అనిపిస్తోంది", "बहुत अधिक दबाव महसूस हो रहा है"), uiText(language, "Tense", "బిగుతుగా ఉంది", "तनावग्रस्त"), uiText(language, "Restless", "అశాంతిగా ఉంది", "बेचैन"), uiText(language, "Managing", "నిర్వహించగలుగుతున్నాను", "संभाल पा रहा/रही हूँ"), uiText(language, "At ease", "ప్రశాంతంగా ఉంది", "सहज महसूस हो रहा है")).forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = feeling == option, onClick = { feeling = option })
                        Text(option, color = CalmInk, fontSize = 13.sp)
                    }
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(500) },
                label = { Text(uiText(language, "Optional note", "ఐచ్ఛిక గమనిక", "वैकल्पिक नोट")) },
                placeholder = { Text(uiText(language, "Anything you want to remember?", "మీరు గుర్తుంచుకోవాలనుకునేది ఏదైనా ఉందా?", "क्या आप कुछ याद रखना चाहते हैं?")) },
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
            ) { Text(uiText(language, "Save private check-in", "వ్యక్తిగత నమోదును భద్రపరచండి", "निजी चेक-इन सहेजें")) }
            Text(uiText(language, "Your rating is a personal snapshot, not a clinical stress test or diagnosis.", "మీ రేటింగ్ వ్యక్తిగత గమనిక మాత్రమే; ఇది వైద్యపరమైన ఒత్తిడి పరీక్ష లేదా నిర్ధారణ కాదు.", "आपकी रेटिंग केवल व्यक्तिगत जानकारी है; यह चिकित्सकीय तनाव परीक्षण या निदान नहीं है।"), color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
            if (entries.isNotEmpty()) {
                Divider()
                Text(uiText(language, "Recent check-ins", "ఇటీవలి నమోదులు", "हाल के चेक-इन"), color = CalmInk, fontWeight = FontWeight.Bold)
                entries.take(5).forEach { entry ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${java.text.DateFormat.getDateTimeInstance().format(java.util.Date(entry.createdAtEpochMillis))} · ${entry.level}/5", color = CalmInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(entry.feeling + if (entry.note.isBlank()) "" else " — ${entry.note}", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                        }
                        TextButton(onClick = { scope.launch { dao.deleteById(entry.id) } }) { Text(uiText(language, "Delete", "తొలగించండి", "हटाएँ")) }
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
    onReset: () -> Unit,
    language: String = "English"
) {
    Surface(color = Color.White, shape = RoundedCornerShape(20.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, color = CalmInk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
            Text(uiText(language, "${completed.size} of ${steps.size} steps completed", "${steps.size} దశల్లో ${completed.size} పూర్తయ్యాయి", "${steps.size} में से ${completed.size} चरण पूरे हुए"), color = CalmPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
                    Text(uiText(language, "Reset practice", "అభ్యాసాన్ని మళ్లీ ప్రారంభించండి", "अभ्यास रीसेट करें"))
                }
            }
        }
    }
}
