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
fun SafetySupportScreen() {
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
            Text("Support & safety", color = SafetyInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(
                "A place to find support options and simple steps when things feel difficult.",
                color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp
            )
        }
        item {
            Surface(color = Color(0xFFFFF0EE), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("If someone may be in immediate danger", color = SafetyInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Contact emergency services now or go to the nearest hospital emergency department. In India, call 112. If possible, stay with the person and involve a trusted adult or someone nearby. Do not wait for an app response.",
                        color = SafetyInk, fontSize = 13.sp, lineHeight = 19.sp
                    )
                    Button(onClick = { openDialer("112") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Open dialler for 112")
                    }
                }
            }
        }
        item {
            Surface(color = SafetyLavender, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tele-MANAS · India", color = SafetyInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "India's national tele-mental-health support service. You can try calling 14416 or 1-800-891-4416 to seek mental-health support.",
                        color = SafetyInk, fontSize = 13.sp, lineHeight = 19.sp
                    )
                    Text("Calling requires a working phone connection. If a call does not connect, try again later or contact local emergency services if there is immediate danger.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                    OutlinedButton(onClick = { openDialer("14416") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Open dialler for 14416")
                    }
                    TextButton(onClick = { openDialer("18008914416") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Try alternate number: 1-800-891-4416")
                    }
                }
            }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("A few steps that may help right now", color = SafetyInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    SupportStep("1", "Move towards support", "If you can, go somewhere you feel safer and reach out to a trusted person.")
                    SupportStep("2", "Use simple words", "You could say: “I'm having a difficult time and I'd like you to stay with me.”")
                    SupportStep("3", "Reduce immediate pressure", "Pause non-urgent tasks. Focus on one small, manageable next step.")
                    SupportStep("4", "Seek professional help", "A qualified mental-health professional can help you explore ongoing distress and support options.")
                }
            }
        }
        item {
            Surface(color = Color(0xFFEAF5F4), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Important limits", color = SafetyInk, fontWeight = FontWeight.Bold)
                    Text(
                        "MANOVIRA does not monitor you, detect crises, contact emergency services or provide clinical care. This information is stored in the app and may be outdated. Phone calls require connectivity and service availability. If you are outside India, use your local emergency number and local crisis-support service.",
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
