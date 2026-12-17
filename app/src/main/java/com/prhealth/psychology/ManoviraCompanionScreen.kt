package com.prhealth.psychology

import android.content.Intent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prhealth.psychology.data.local.JournalEntryDao
import com.prhealth.psychology.data.local.JournalEntryEntity
import kotlinx.coroutines.launch

private val CompanionInk = Color(0xFF17243B)
private val CompanionPurple = Color(0xFF7052A3)
private val CompanionMist = Color(0xFFEDE7F6)

private data class CompanionTheme(val name: String, val description: String, val prompts: List<String>)

private val CompanionThemes = listOf(
    CompanionTheme("Daily check-in", "Pause and notice what is present for you today.", listOf(
        "What is taking up most of your attention today?",
        "What is one thing that felt manageable today?",
        "What would make the rest of today feel a little more supportive?"
    )),
    CompanionTheme("Self-kindness", "Make room for a more understanding inner voice.", listOf(
        "What would you say to a friend facing the same situation?",
        "What effort can you acknowledge, even if the result was not what you hoped?",
        "What is one kind and realistic thing you can do for yourself today?"
    )),
    CompanionTheme("Relationships", "Reflect on connection, boundaries and understanding.", listOf(
        "Which conversation would you like to approach with more curiosity?",
        "What helps you feel heard and respected in a relationship?",
        "Is there a boundary or need you would like to express clearly?"
    )),
    CompanionTheme("Personal growth", "Turn a meaningful intention into a small next step.", listOf(
        "What is something you would like to learn about yourself?",
        "Which small action would move one of your goals forward?",
        "What did a recent challenge teach you about what matters to you?"
    )),
    CompanionTheme("Grounding", "Bring your attention gently back to the present moment.", listOf(
        "Name three things you can see, two things you can feel and one sound you can hear.",
        "What is one thing in this moment that feels steady or familiar?",
        "What can you set aside for now, even temporarily?"
    ))
)

@Composable
fun ManoviraCompanionScreen(journalDao: JournalEntryDao, ageGroup: String) {
    val entries by journalDao.observeAll().collectAsState(initial = emptyList())
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var themeName by remember { mutableStateOf(CompanionThemes.first().name) }
    var promptIndex by remember { mutableIntStateOf(0) }
    var response by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }
    var isUpdating by remember { mutableStateOf(false) }
    var deletingEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }
    var editBody by remember { mutableStateOf("") }
    var historyQuery by remember { mutableStateOf("") }
    var historyRange by remember { mutableStateOf("All") }
    var historySort by remember { mutableStateOf("Newest first") }
    val theme = CompanionThemes.first { it.name == themeName }
    val prompt = theme.prompts[promptIndex % theme.prompts.size]

    if (ageGroup != "18 years or older") {
        Column(
            Modifier.fillMaxSize().background(Color(0xFFFAF9FC)).padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Companion activities are not enabled for this age group", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = CompanionInk)
            Spacer(Modifier.height(10.dp))
            Text("This guided reflection space is currently available only to adults. Youth-specific content requires separate age-appropriate design, safeguarding and specialist review.", color = Color.Gray, lineHeight = 21.sp)
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("MANOVIRA Companion", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = CompanionInk)
            Text("A quiet space to pause, reflect and choose a small next step.", color = Color.Gray, fontSize = 13.sp, lineHeight = 19.sp)
        }
        item {
            Surface(color = CompanionMist, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Your space, your pace", color = CompanionPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("This companion uses prepared reflection prompts. It does not generate clinical advice, diagnose, monitor you or replace a qualified professional. Your entries are saved locally on this device.", color = CompanionInk, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
        item {
            Text("What would you like to explore?", color = CompanionInk, fontWeight = FontWeight.SemiBold)
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                CompanionThemes.forEach { option ->
                    FilterChip(
                        selected = themeName == option.name,
                        onClick = { themeName = option.name; promptIndex = 0; response = ""; status = "" },
                        label = { Text(option.name) }
                    )
                }
            }
            Text(theme.description, color = Color.Gray, fontSize = 12.sp)
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("A moment to reflect", color = CompanionPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("Prompt ${(promptIndex % theme.prompts.size) + 1} of ${theme.prompts.size}", color = Color.Gray, fontSize = 11.sp)
                    Text(prompt, color = CompanionInk, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp)
                    OutlinedTextField(
                        value = response,
                        onValueChange = { response = it.take(4000); status = "" },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp),
                        placeholder = { Text("Write whatever feels useful. You can leave this blank and simply reflect.") },
                        shape = RoundedCornerShape(14.dp)
                    )
                    Text("${response.length}/4000 characters", color = Color.Gray, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { promptIndex = (promptIndex - 1 + theme.prompts.size) % theme.prompts.size; response = ""; status = "" },
                            modifier = Modifier.weight(1f)
                        ) { Text("Previous") }
                        OutlinedButton(
                            onClick = { promptIndex = (promptIndex + 1) % theme.prompts.size; response = ""; status = "" },
                            modifier = Modifier.weight(1f)
                        ) { Text("Next prompt") }
                        Button(
                            onClick = {
                                val now = System.currentTimeMillis()
                                isSaving = true
                                scope.launch {
                                    try {
                                        journalDao.insert(
                                            JournalEntryEntity(
                                                title = "Companion · ${theme.name}",
                                                body = "${prompt}\n\n${response.trim()}",
                                                entryType = "COMPANION",
                                                createdAtEpochMillis = now,
                                                updatedAtEpochMillis = now
                                            )
                                        )
                                        response = ""
                                        status = "Reflection saved on this device."
                                    } catch (_: Exception) {
                                        status = "Could not save this reflection. Please try again."
                                    } finally {
                                        isSaving = false
                                    }
                                }
                            },
                            enabled = response.isNotBlank() && !isSaving,
                            modifier = Modifier.weight(1f)
                        ) { Text(if (isSaving) "Saving…" else "Save reflection") }
                    }
                    if (status.isNotBlank()) Text(status, color = CompanionPurple, fontSize = 12.sp)
                }
            }
        }
        item { Text("Your saved companion reflections", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CompanionInk) }
        item {
            OutlinedTextField(
                value = historyQuery,
                onValueChange = { historyQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search reflections") },
                placeholder = { Text("Search title or reflection text") },
                shape = RoundedCornerShape(14.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("All", "Today", "7 days", "30 days").forEach { range ->
                    FilterChip(
                        selected = historyRange == range,
                        onClick = { historyRange = range },
                        label = { Text(range) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Newest first", "Oldest first").forEach { sort ->
                    FilterChip(
                        selected = historySort == sort,
                        onClick = { historySort = sort },
                        label = { Text(sort) }
                    )
                }
            }
        }
        val now = System.currentTimeMillis()
        val todayStart = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        val cutoff = when (historyRange) {
            "Today" -> todayStart
            "7 days" -> now - 7L * 24 * 60 * 60 * 1000
            "30 days" -> now - 30L * 24 * 60 * 60 * 1000
            else -> Long.MIN_VALUE
        }
        val allSaved = entries.filter { it.entryType == "COMPANION" }
        val sevenDayCutoff = todayStart - 6L * 24 * 60 * 60 * 1000
        val recentReflections = allSaved.filter { it.createdAtEpochMillis >= sevenDayCutoff }
        val reflectionDays = recentReflections.map { entry ->
            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                .format(java.util.Date(entry.createdAtEpochMillis))
        }.distinct().size
        val mostExploredTheme = recentReflections
            .map { it.title.substringAfter("Companion · ", "Other") }
            .groupingBy { it }.eachCount()
            .maxByOrNull { it.value }?.key
        val filteredSaved = allSaved.filter { entry ->
            val matchesText = historyQuery.isBlank() ||
                entry.title.contains(historyQuery.trim(), ignoreCase = true) ||
                entry.body.contains(historyQuery.trim(), ignoreCase = true)
            matchesText && entry.updatedAtEpochMillis >= cutoff
        }
        val saved = if (historySort == "Newest first") {
            filteredSaved.sortedByDescending { it.updatedAtEpochMillis }
        } else {
            filteredSaved.sortedBy { it.updatedAtEpochMillis }
        }
        item {
            Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your reflection rhythm · last 7 days", color = CompanionInk, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(recentReflections.size.toString(), color = CompanionPurple, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Reflections", color = Color.Gray, fontSize = 11.sp)
                        }
                        Column {
                            Text("$reflectionDays / 7", color = CompanionPurple, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Days you reflected", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                    if (mostExploredTheme != null) {
                        Text("Most explored: $mostExploredTheme", color = Color.Gray, fontSize = 11.sp)
                    }
                    Text("A gentle overview, not a target or a measure of wellbeing.", color = Color.Gray, fontSize = 10.sp)
                }
            }
        }
        item {
            Text(
                "${saved.size} of ${allSaved.size} saved reflections",
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
        if (allSaved.isEmpty()) {
            item { Text("Your saved reflections will appear here. Nothing is shared or uploaded.", color = Color.Gray, fontSize = 12.sp) }
        } else if (saved.isEmpty()) {
            item { Text("No reflections match this search or date filter. Try a different word or range.", color = Color.Gray, fontSize = 12.sp) }
        } else {
            items(saved, key = { it.id }) { entry ->
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(entry.title, color = CompanionInk, fontWeight = FontWeight.SemiBold)
                        Text(java.text.DateFormat.getDateTimeInstance().format(java.util.Date(entry.updatedAtEpochMillis)), color = Color.Gray, fontSize = 10.sp)
                        Text(entry.body, color = CompanionInk, fontSize = 12.sp, lineHeight = 18.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = {
                                val shareText = entry.title + "\n\n" + entry.body + "\n\nShared from MANOVIRA Companion"
                                try {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, entry.title)
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share reflection"))
                                } catch (_: Exception) {
                                    status = "Could not open the sharing options. Please try again."
                                }
                            }) { Text("Share") }
                            TextButton(onClick = { editingEntry = entry; editBody = entry.body }) { Text("Edit") }
                            TextButton(onClick = { deletingEntry = entry }) { Text("Delete") }
                        }
                    }
                }
            }
        }
        item {
            Text("If you feel unsafe or need urgent help, use Support & safety for appropriate support resources. This screen is not monitored for emergencies.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }

    deletingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { deletingEntry = null },
            title = { Text("Delete this reflection?") },
            text = { Text("This permanently removes this saved reflection from this device. This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        isDeleting = true
                        scope.launch {
                            try {
                                journalDao.deleteById(entry.id)
                                status = "Reflection deleted from this device."
                                deletingEntry = null
                            } catch (_: Exception) {
                                status = "Could not delete this reflection. Please try again."
                            } finally {
                                isDeleting = false
                            }
                        }
                    },
                    enabled = !isDeleting
                ) { Text(if (isDeleting) "Deleting…" else "Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingEntry = null }) { Text("Cancel") }
            }
        )
    }

    editingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text("Edit reflection") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(entry.title, color = CompanionPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = editBody,
                        onValueChange = { editBody = it.take(4000) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isUpdating = true
                        scope.launch {
                            try {
                                journalDao.update(entry.copy(body = editBody, updatedAtEpochMillis = System.currentTimeMillis()))
                                editingEntry = null
                                status = "Your reflection was updated on this device."
                            } catch (_: Exception) {
                                status = "Could not update this reflection. Please try again."
                            } finally {
                                isUpdating = false
                            }
                        }
                    },
                    enabled = editBody.isNotBlank() && !isUpdating
                ) { Text(if (isUpdating) "Saving…" else "Save changes") }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) { Text("Cancel") }
            }
        )
    }
}
