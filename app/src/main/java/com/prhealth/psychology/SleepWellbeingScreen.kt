package com.prhealth.psychology

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prhealth.psychology.data.local.SleepLogDao
import com.prhealth.psychology.data.local.SleepLogEntity
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

private val SleepInk = Color(0xFF17243B)
private val SleepPurple = Color(0xFF7052A3)
private val SleepMist = Color(0xFFEDE7F6)

@Composable
fun SleepWellbeingScreen(dao: SleepLogDao, language: String = "English") {
    val logs by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var hoursText by remember { mutableStateOf("7") }
    var minutesText by remember { mutableStateOf("0") }
    var quality by remember { mutableFloatStateOf(3f) }
    var morningFeeling by remember { mutableStateOf("Okay") }
    var note by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val todayStart = remember {
        LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    val weekLogs = logs.filter { it.sleepDateEpochMillis >= todayStart - 6L * 24 * 60 * 60 * 1000 }
    val averageMinutes = weekLogs.take(7).map { it.durationMinutes }.takeIf { it.isNotEmpty() }?.average()
    val dateFormatter = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(uiText(language, "Sleep & wellbeing", "నిద్ర & శ్రేయస్సు", "नींद और कल्याण"), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = SleepInk)
            Text(uiText(language, "Record your rest and notice personal patterns over time. Your entries stay on this device.", "మీ విశ్రాంతిని నమోదు చేసి కాలక్రమేణా మీ అలవాట్లను గమనించండి. మీ నమోదులు ఈ పరికరంలోనే ఉంటాయి.", "अपनी नींद दर्ज करें और समय के साथ अपने पैटर्न देखें। आपकी प्रविष्टियाँ इसी डिवाइस पर रहती हैं।"), color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item {
            Surface(color = SleepMist, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(uiText(language, "Your recent overview", "ఇటీవలి సమీక్ష", "आपकी हाल की झलक"), color = SleepInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(if (averageMinutes == null) "Add a sleep log to begin seeing your recent pattern." else "Average in recent 7-day window: ${(averageMinutes / 60).toInt()}h ${(averageMinutes % 60).toInt()}m", color = SleepPurple, fontWeight = FontWeight.SemiBold)
                    Text("${weekLogs.size} entr${if (weekLogs.size == 1) "y" else "ies"} recorded in the recent 7-day window.", color = Color.Gray, fontSize = 12.sp)
                    Text("This is a personal diary summary, not a sleep-quality score or medical interpretation.", color = SleepInk, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(uiText(language, "Log last night's sleep", "నిన్నటి రాత్రి నిద్రను నమోదు చేయండి", "पिछली रात की नींद दर्ज करें"), color = SleepInk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(uiText(language, "Sleep duration", "నిద్ర వ్యవధి", "नींद की अवधि"), color = SleepInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = hoursText,
                            onValueChange = { hoursText = it.filter(Char::isDigit).take(2) },
                            label = { Text(uiText(language, "Hours", "గంటలు", "घंटे")) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        OutlinedTextField(
                            value = minutesText,
                            onValueChange = { minutesText = it.filter(Char::isDigit).take(2) },
                            label = { Text(uiText(language, "Minutes", "నిమిషాలు", "मिनट")) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                    Text("How did your sleep feel?  ${quality.toInt()} / 5", color = SleepInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Slider(value = quality, onValueChange = { quality = it }, valueRange = 1f..5f, steps = 3)
                    Text(uiText(language, "How did you feel on waking?", "నిద్రలేచినప్పుడు ఎలా అనిపించింది?", "जागने पर कैसा महसूस हुआ?"), color = SleepInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    listOf("Tired", "A little tired", "Okay", "Refreshed", "Energised").chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            row.forEach { feeling ->
                                FilterChip(
                                    selected = morningFeeling == feeling,
                                    onClick = { morningFeeling = feeling },
                                    label = { Text(feeling, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(300) },
                        label = { Text("Optional note") },
                        placeholder = { Text("What may have affected your rest?") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3
                    )
                    Button(
                        onClick = {
                            val hours = hoursText.toIntOrNull()
                            val minutes = minutesText.toIntOrNull()
                            val total = if (hours != null && minutes != null) hours * 60 + minutes else 0
                            if (hours == null || minutes == null || hours !in 0..24 || minutes !in 0..59 || total !in 1..1440) {
                                message = "Enter a valid duration (up to 24 hours)."
                            } else {
                                val now = System.currentTimeMillis()
                                val date = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                                scope.launch {
                                    dao.insert(SleepLogEntity(
                                        sleepDateEpochMillis = date,
                                        durationMinutes = total,
                                        quality = quality.toInt(),
                                        morningFeeling = morningFeeling,
                                        note = note.trim(),
                                        createdAtEpochMillis = now
                                    ))
                                    hoursText = "7"
                                    minutesText = "0"
                                    quality = 3f
                                    morningFeeling = "Okay"
                                    note = ""
                                    message = "Sleep log saved on this device."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(uiText(language, "Save sleep log", "నిద్ర నమోదు సేవ్ చేయండి", "नींद लॉग सेव करें")) }
                    if (message.isNotBlank()) Text(message, color = SleepPurple, fontSize = 12.sp)
                }
            }
        }
        item { Text(uiText(language, "Sleep history", "నిద్ర చరిత్ర", "नींद का इतिहास"), color = SleepInk, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        if (logs.isEmpty()) {
            item { Text("Your saved entries will appear here.", color = Color.Gray, fontSize = 13.sp) }
        }
        items(logs, key = { it.id }) { log ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(dateFormatter.format(Date(log.sleepDateEpochMillis)), color = SleepPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("${log.durationMinutes / 60}h ${log.durationMinutes % 60}m · Feeling: ${log.morningFeeling}", color = SleepInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("Personal sleep rating: ${log.quality}/5", color = Color.Gray, fontSize = 12.sp)
                    if (log.note.isNotBlank()) Text(log.note, color = Color.Gray, fontSize = 12.sp)
                    TextButton(onClick = { scope.launch { dao.deleteById(log.id) } }) { Text(uiText(language, "Delete entry", "నమోదును తొలగించండి", "प्रविष्टि हटाएँ")) }
                }
            }
        }
        item {
            Surface(color = SleepMist, shape = RoundedCornerShape(16.dp)) {
                Text("Sleep needs differ across people and age groups. This diary does not diagnose sleep disorders or recommend treatment. If sleep difficulties persist or affect daily life, consider speaking with a qualified healthcare professional.", Modifier.padding(15.dp), color = SleepInk, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}
