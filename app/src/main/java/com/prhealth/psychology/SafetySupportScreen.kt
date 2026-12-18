package com.prhealth.psychology

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SafetyInk = Color(0xFF17243B)
private val SafetyPurple = Color(0xFF7052A3)
private val SafetyLavender = Color(0xFFEDE7F6)
private val SafetyTeal = Color(0xFF16A6A0)

@Composable
fun SafetySupportScreen(language: String = "English") {
    val context = LocalContext.current

    fun openDialer(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        context.startActivity(intent)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(uiText(language, "Support & safety", "మద్దతు మరియు భద్రత", "सहायता और सुरक्षा"), color = SafetyInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(
                uiText(language, "A place to find support options and simple steps when things feel difficult.", "కష్టంగా అనిపించినప్పుడు సహాయం పొందడానికి మార్గాలు, సులభమైన సూచనలు ఇక్కడ ఉన్నాయి.", "मुश्किल समय में सहायता के विकल्प और आसान कदम यहाँ मिलेंगे।"),
                color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp
            )
        }
        item {
            Surface(color = Color(0xFFFFF0EE), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(uiText(language, "If someone may be in immediate danger", "ఎవరైనా తక్షణ ప్రమాదంలో ఉంటే", "यदि कोई तत्काल खतरे में हो"), color = SafetyInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(
                        uiText(language, "Contact emergency services now or go to the nearest hospital emergency department. In India, call 112. If possible, stay with the person and involve a trusted adult or someone nearby. Do not wait for an app response.", "వెంటనే అత్యవసర సేవలను సంప్రదించండి లేదా సమీప ఆసుపత్రి అత్యవసర విభాగానికి వెళ్లండి. భారతదేశంలో 112కు కాల్ చేయండి. సాధ్యమైతే ఆ వ్యక్తితో ఉండి, నమ్మకమైన పెద్దవారిని లేదా సమీపంలోని వారిని సహాయానికి పిలవండి. యాప్ స్పందన కోసం వేచి ఉండకండి.", "तुरंत आपातकालीन सेवाओं से संपर्क करें या नज़दीकी अस्पताल के आपातकालीन विभाग जाएँ। भारत में 112 पर कॉल करें। संभव हो तो उस व्यक्ति के साथ रहें और किसी भरोसेमंद वयस्क या पास के व्यक्ति को शामिल करें। ऐप के जवाब का इंतज़ार न करें।"),
                        color = SafetyInk, fontSize = 13.sp, lineHeight = 19.sp
                    )
                    Button(onClick = { openDialer("112") }, modifier = Modifier.fillMaxWidth()) {
                        Text(uiText(language, "Open dialler for 112", "112కు కాల్ చేయండి", "112 पर कॉल करें"))
                    }
                }
            }
        }
        item {
            Surface(color = SafetyLavender, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(uiText(language, "Tele-MANAS · India", "టెలి-మానస్ · భారతదేశం", "टेली-मानस · भारत"), color = SafetyInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(
                        uiText(language, "India's national tele-mental-health support service. You can try calling 14416 or 1-800-891-4416 to seek mental-health support.", "ఇది భారతదేశ జాతీయ టెలి-మానసిక ఆరోగ్య సహాయ సేవ. మానసిక ఆరోగ్య సహాయం కోసం 14416 లేదా 1-800-891-4416కు కాల్ చేయవచ్చు.", "यह भारत की राष्ट्रीय टेली-मानसिक स्वास्थ्य सहायता सेवा है। मानसिक स्वास्थ्य सहायता के लिए 14416 या 1-800-891-4416 पर कॉल कर सकते हैं।"),
                        color = SafetyInk, fontSize = 13.sp, lineHeight = 19.sp
                    )
                    Text(uiText(language, "Calling requires a working phone connection. If a call does not connect, try again later or contact local emergency services if there is immediate danger.", "కాల్ చేయడానికి పనిచేసే ఫోన్ కనెక్షన్ అవసరం. కాల్ కలవకపోతే తర్వాత మళ్లీ ప్రయత్నించండి. తక్షణ ప్రమాదం ఉంటే స్థానిక అత్యవసర సేవలను సంప్రదించండి.", "कॉल करने के लिए सक्रिय फ़ोन कनेक्शन ज़रूरी है। कॉल न लगे तो बाद में फिर कोशिश करें। तत्काल खतरे में स्थानीय आपातकालीन सेवाओं से संपर्क करें।"), color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                    OutlinedButton(onClick = { openDialer("14416") }, modifier = Modifier.fillMaxWidth()) {
                        Text(uiText(language, "Open dialler for 14416", "14416కు కాల్ చేయండి", "14416 पर कॉल करें"))
                    }
                    TextButton(onClick = { openDialer("18008914416") }, modifier = Modifier.fillMaxWidth()) {
                        Text(uiText(language, "Try alternate number: 1-800-891-4416", "ప్రత్యామ్నాయ నంబర్: 1-800-891-4416", "वैकल्पिक नंबर: 1-800-891-4416"))
                    }
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(uiText(language, "A few steps that may help right now", "ఇప్పుడే ఉపయోగపడే కొన్ని సూచనలు", "अभी मददगार हो सकने वाले कुछ कदम"), color = SafetyInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    SupportStep("1", uiText(language, "Move towards support", "సహాయం పొందండి", "सहायता के पास जाएँ"), uiText(language, "If you can, go somewhere you feel safer and reach out to a trusted person.", "సాధ్యమైతే మీకు సురక్షితంగా అనిపించే చోటుకు వెళ్లి, నమ్మకమైన వ్యక్తిని సంప్రదించండి.", "यदि संभव हो, सुरक्षित महसूस होने वाली जगह जाएँ और किसी भरोसेमंद व्यक्ति से संपर्क करें।"))
                    SupportStep("2", uiText(language, "Use simple words", "సరళమైన మాటల్లో చెప్పండి", "सरल शब्दों में कहें"), "You could say: “I'm having a difficult time and I'd like you to stay with me.”")
                    SupportStep("3", uiText(language, "Reduce immediate pressure", "తక్షణ ఒత్తిడిని తగ్గించండి", "तत्काल दबाव कम करें"), uiText(language, "Pause non-urgent tasks. Focus on one small, manageable next step.", "అత్యవసరం కాని పనులను కొద్దిసేపు ఆపండి. చేయగలిగే ఒక చిన్న తదుపరి అడుగుపై దృష్టి పెట్టండి.", "गैर-ज़रूरी काम थोड़ी देर रोकें। अगले एक छोटे और आसान कदम पर ध्यान दें।"))
                    SupportStep("4", uiText(language, "Seek professional help", "నిపుణుల సహాయం పొందండి", "पेशेवर सहायता लें"), uiText(language, "A qualified mental-health professional can help you explore ongoing distress and support options.", "కొనసాగుతున్న ఇబ్బందులను అర్థం చేసుకోవడంలో, సహాయ మార్గాలను కనుగొనడంలో అర్హత కలిగిన మానసిక ఆరోగ్య నిపుణుడు తోడ్పడగలరు.", "मानसिक स्वास्थ्य विशेषज्ञ लगातार बनी परेशानी को समझने और सहायता के विकल्प खोजने में मदद कर सकते हैं।"))
                }
            }
        }
        item {
            Surface(color = Color(0xFFEAF5F4), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(uiText(language, "Important limits", "ముఖ్యమైన పరిమితులు", "ज़रूरी सीमाएँ"), color = SafetyInk, fontWeight = FontWeight.Bold)
                    Text(
                        "A-Neuro does not monitor you, detect crises, contact emergency services or provide clinical care. This information is stored in the app and may be outdated. Phone calls require connectivity and service availability. If you are outside India, use your local emergency number and local crisis-support service.",
                        color = SafetyInk, fontSize = 12.sp, lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportStep(number: String, title: String, description: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = SafetyLavender, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(30.dp)) {
            Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text(number, color = SafetyPurple, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = SafetyInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(description, color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}
