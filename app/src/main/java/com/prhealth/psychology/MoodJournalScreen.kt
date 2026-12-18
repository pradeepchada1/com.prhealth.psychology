package com.prhealth.psychology

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prhealth.psychology.data.local.JournalEntryDao
import com.prhealth.psychology.data.local.JournalEntryEntity
import com.prhealth.psychology.data.local.MoodEntryDao
import com.prhealth.psychology.data.local.MoodEntryEntity
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

private val MoodOptions = listOf("Very low", "Low", "Okay", "Good", "Great")
private val EmotionOptions = listOf("Calm", "Happy", "Anxious", "Sad", "Frustrated", "Hopeful", "Lonely", "Grateful", "Overwhelmed")
private val TriggerOptions = listOf("Work or study", "Relationships", "Health", "Money", "Family", "Sleep", "Uncertainty", "Something positive")

@Composable
fun MoodJournalScreen(moodDao: MoodEntryDao, journalDao: JournalEntryDao, language: String = "English") {
    var section by remember { mutableStateOf("Mood") }
    Column(Modifier.fillMaxSize().background(Color(0xFFFAF9FC))) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(uiText(language, "Your reflections", "మీ భావనలు", "आपके विचार"), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF17243B))
            Text(uiText(language, "A private space to notice, understand and express.", "గమనించడానికి, అర్థం చేసుకోవడానికి మరియు వ్యక్తపరచడానికి మీ వ్యక్తిగత స్థలం.", "महसूस करने, समझने और व्यक्त करने के लिए एक निजी जगह।"), color = Color.Gray, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Mood", "Journal").forEach { item ->
                    FilterChip(
                        selected = section == item,
                        onClick = { section = item },
                        label = { Text(item) }
                    )
                }
            }
        }
        if (section == "Mood") MoodEntryContent(moodDao, language)
        else JournalContent(journalDao)
    }
}

@Composable
private fun MoodEntryContent(dao: MoodEntryDao, language: String) {
    val entries by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var mood by remember { mutableStateOf("Good") }
    var intensity by remember { mutableFloatStateOf(3f) }
    var emotions by remember { mutableStateOf(setOf("Calm")) }
    var triggers by remember { mutableStateOf(setOf<String>()) }
    var note by remember { mutableStateOf("") }
    var savedMessage by remember { mutableStateOf("") }
    var quickMood by remember { mutableStateOf<String?>(null) }
    var quickSaved by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(color = Color(0xFFEDE7F6), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(uiText(language, "A quick check-in", "చిన్న భావ నమోదు", "एक छोटा चेक-इन"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF17243B))
                    Text(uiText(language, "No writing or explanation needed. Just choose what feels closest.", "ఏమీ రాయాల్సిన లేదా వివరించాల్సిన అవసరం లేదు. మీకు దగ్గరగా అనిపించేదాన్ని ఎంచుకోండి.", "कुछ लिखने या समझाने की ज़रूरत नहीं। बस जो सबसे करीब लगे उसे चुनें।"), color = Color.Gray, fontSize = 12.sp)
                    MoodOptions.chunked(3).forEach { rowOptions ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowOptions.forEach { option ->
                                FilterChip(
                                    selected = quickMood == option,
                                    onClick = { quickMood = option; quickSaved = false },
                                    label = { Text(uiText(language, option, when (option) { "Very low" -> "చాలా బాధగా"; "Low" -> "బాధగా"; "Okay" -> "పర్వాలేదు"; "Good" -> "బాగుంది"; else -> "చాలా బాగుంది" }, when (option) { "Very low" -> "बहुत उदास"; "Low" -> "उदास"; "Okay" -> "ठीक"; "Good" -> "अच्छा"; else -> "बहुत अच्छा" }), fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val selectedMood = quickMood ?: return@Button
                            scope.launch {
                                dao.insert(MoodEntryEntity(
                                    mood = selectedMood,
                                    intensity = when (selectedMood) { "Very low" -> 1; "Low" -> 2; "Okay" -> 3; "Good" -> 4; else -> 5 },
                                    emotions = "",
                                    triggers = "",
                                    note = "",
                                    createdAtEpochMillis = System.currentTimeMillis()
                                ))
                                quickSaved = true
                            }
                        },
                        enabled = quickMood != null && !quickSaved,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (quickSaved) uiText(language, "Saved", "సేవ్ అయింది", "सेव हो गया") else uiText(language, "Save quick check-in", "త్వరిత నమోదు సేవ్ చేయండి", "क्विक चेक-इन सेव करें")) }
                    if (quickSaved) Text(uiText(language, "Saved. That is enough for today.", "సేవ్ అయింది. ఈరోజుకు ఇది చాలు.", "सेव हो गया। आज के लिए इतना काफ़ी है।"), color = Color(0xFF168477), fontSize = 12.sp)
                    TextButton(onClick = { showDetails = !showDetails }) {
                        Text(if (showDetails) uiText(language, "Hide optional details", "ఐచ్ఛిక వివరాలను దాచండి", "वैकल्पिक विवरण छिपाएँ") else uiText(language, "Add details (optional)", "వివరాలు జోడించండి (ఐచ్ఛికం)", "विवरण जोड़ें (वैकल्पिक)"))
                    }
                }
            }
        }
        if (showDetails) item {
            Surface(color = Color.White, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(uiText(language, "How are you feeling today?", "ఈరోజు మీకు ఎలా అనిపిస్తోంది?", "आज आप कैसा महसूस कर रहे हैं?"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF17243B))
                    MoodOptions.forEach { option ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = mood == option, onClick = { mood = option })
                            Text(option, color = Color(0xFF17243B))
                        }
                    }
                    Text("How strong does this feeling feel?  ${intensity.toInt()}/5", fontWeight = FontWeight.SemiBold, color = Color(0xFF17243B))
                    Slider(value = intensity, onValueChange = { intensity = it }, valueRange = 1f..5f, steps = 3)
                    Text(uiText(language, "Emotions you notice", "మీరు గమనించిన భావాలు", "आपने जो भावनाएँ महसूस कीं"), fontWeight = FontWeight.SemiBold, color = Color(0xFF17243B))
                    ChoiceChips(EmotionOptions, emotions) { value ->
                        emotions = if (value in emotions) emotions - value else emotions + value
                    }
                    Text(uiText(language, "Anything that may have influenced your mood?", "మీ మానసిక స్థితిపై ప్రభావం చూపిన విషయం ఏదైనా ఉందా?", "क्या किसी बात ने आपके मूड को प्रभावित किया?"), fontWeight = FontWeight.SemiBold, color = Color(0xFF17243B))
                    ChoiceChips(TriggerOptions, triggers) { value ->
                        triggers = if (value in triggers) triggers - value else triggers + value
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(1000) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(uiText(language, "Add a note (optional)", "గమనిక జోడించండి (ఐచ్ఛికం)", "नोट जोड़ें (वैकल्पिक)")) },
                        placeholder = { Text(uiText(language, "What would you like to remember about today?", "ఈరోజు గురించి ఏమి గుర్తుంచుకోవాలనుకుంటున్నారు?", "आज के बारे में आप क्या याद रखना चाहेंगे?")) },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                dao.insert(
                                    MoodEntryEntity(
                                        mood = mood,
                                        intensity = intensity.toInt(),
                                        emotions = emotions.joinToString("|"),
                                        triggers = triggers.joinToString("|"),
                                        note = note.trim(),
                                        createdAtEpochMillis = System.currentTimeMillis()
                                    )
                                )
                                note = ""
                                savedMessage = "Your check-in was saved on this device."
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(uiText(language, "Save mood check-in", "భావ నమోదు సేవ్ చేయండి", "मूड चेक-इन सेव करें")) }
                    if (savedMessage.isNotBlank()) Text(savedMessage, color = Color(0xFF168477), fontSize = 12.sp)
                }
            }
        }
        item { Text(uiText(language, "Recent check-ins", "ఇటీవలి నమోదులు", "हाल के चेक-इन"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF17243B)) }
        if (entries.isEmpty()) {
            item { EmptyMessage("No mood entries yet. Your check-ins will appear here.") }
        } else {
            items(entries, key = { it.id }) { entry ->
                MoodHistoryCard(entry = entry, onDelete = { scope.launch { dao.deleteById(entry.id) } })
            }
        }
        item {
            Text("Mood entries are personal reflections, not clinical measurements or a diagnosis.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun ChoiceChips(options: List<String>, selected: Set<String>, onToggle: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        options.chunked(3).forEach { rowOptions ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowOptions.forEach { option ->
                    FilterChip(
                        selected = option in selected,
                        onClick = { onToggle(option) },
                        label = { Text(option, fontSize = 11.sp) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MoodHistoryCard(entry: MoodEntryEntity, onDelete: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(entry.mood, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Color(0xFF7052A3))
                Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(entry.createdAtEpochMillis)), color = Color.Gray, fontSize = 10.sp)
                IconButton(onClick = onDelete) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete check-in", tint = Color.Gray) }
            }
            Text("Feeling intensity: ${entry.intensity}/5", color = Color(0xFF17243B), fontSize = 12.sp)
            if (entry.emotions.isNotBlank()) Text("Emotions: ${entry.emotions.replace("|", ", ")}", color = Color.Gray, fontSize = 12.sp)
            if (entry.triggers.isNotBlank()) Text("Possible influences: ${entry.triggers.replace("|", ", ")}", color = Color.Gray, fontSize = 12.sp)
            if (entry.note.isNotBlank()) Text(entry.note, color = Color(0xFF17243B), fontSize = 13.sp)
        }
    }
}

@Composable
private fun JournalContent(dao: JournalEntryDao) {
    val entries by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editorOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<JournalEntryEntity?>(null) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(color = Color(0xFFEDE7F6), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("A page that belongs to you", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF17243B))
                    Spacer(Modifier.height(5.dp))
                    Text("Write freely. Your journal is stored locally on this device.", color = Color(0xFF4F5360), fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            editing = null
                            title = ""
                            body = ""
                            editorOpen = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("＋  Write a journal entry") }
                }
            }
        }
        item { Text("Your journal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF17243B)) }
        if (entries.isEmpty()) item { EmptyMessage("Your journal is empty. Start with one thought, moment or gratitude.") }
        items(entries, key = { it.id }) { entry ->
            JournalCard(
                entry = entry,
                onEdit = {
                    editing = entry
                    title = entry.title
                    body = entry.body
                    editorOpen = true
                },
                onDelete = { scope.launch { dao.deleteById(entry.id) } }
            )
        }
        item { Text("Avoid storing passwords or information you would not want someone with access to your unlocked device to see.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp) }
    }

    if (editorOpen) {
        AlertDialog(
            onDismissRequest = { editorOpen = false },
            title = { Text(if (editing == null) "New journal entry" else "Edit journal entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it.take(80) }, label = { Text("Title (optional)") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it.take(8000) }, label = { Text("Your thoughts") }, minLines = 5, maxLines = 8)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = body.isNotBlank(),
                    onClick = {
                        val now = System.currentTimeMillis()
                        scope.launch {
                            val old = editing
                            if (old == null) {
                                dao.insert(JournalEntryEntity(title = title.trim(), body = body.trim(), createdAtEpochMillis = now, updatedAtEpochMillis = now))
                            } else {
                                dao.update(old.copy(title = title.trim(), body = body.trim(), updatedAtEpochMillis = now))
                            }
                            editorOpen = false
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editorOpen = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun JournalCard(entry: JournalEntryEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(entry.title.ifBlank { "Untitled reflection" }, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = Color(0xFF17243B))
                IconButton(onClick = onEdit) { Icon(Icons.Outlined.Edit, contentDescription = "Edit entry", tint = Color(0xFF7052A3)) }
                IconButton(onClick = onDelete) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete entry", tint = Color.Gray) }
            }
            Text(entry.body, color = Color(0xFF555B66), fontSize = 13.sp, maxLines = 5)
            Spacer(Modifier.height(7.dp))
            Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(entry.updatedAtEpochMillis)), color = Color.Gray, fontSize = 10.sp)
        }
    }
}

@Composable
private fun EmptyMessage(message: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
        Text(message, modifier = Modifier.fillMaxWidth().padding(18.dp), color = Color.Gray, fontSize = 13.sp)
    }
}
