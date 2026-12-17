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
import java.text.DateFormat
import java.util.Date

private val HistoryInk = Color(0xFF17243B)
private val HistoryPurple = Color(0xFF7052A3)
private val HistoryMist = Color(0xFFEDE7F6)

private fun parseReflectionAnswers(raw: String): Map<String, String> =
    raw.split(';').mapNotNull { item ->
        val separator = item.indexOf('=').takeIf { it > 0 } ?: item.indexOf(':').takeIf { it > 0 }
        if (separator == null) null else item.substring(0, separator).trim() to item.substring(separator + 1).trim()
    }.toMap()

private fun reflectionActivityTitle(activityId: String): String = when {
    activityId.startsWith("values-priorities") -> "Values & priorities"
    activityId.startsWith("strengths-reflection") -> "Personal strengths"
    activityId.startsWith("coping-preferences") -> "Coping preferences"
    activityId.startsWith("everyday-self-reflection") -> "Everyday self-reflection"
    activityId.startsWith("emotional-awareness") -> "Emotional intelligence"
    activityId.startsWith("thinking-patterns") -> "Thinking patterns"
    else -> "Personal reflection"
}

@Composable
fun ReflectionHistoryScreen(dao: ReflectionSessionDao) {
    val sessions by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf<ReflectionSessionEntity?>(null) }
    var comparison by remember { mutableStateOf<Pair<ReflectionSessionEntity, ReflectionSessionEntity>?>(null) }
    var pendingDelete by remember { mutableStateOf<ReflectionSessionEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val filteredSessions = remember(sessions, searchQuery) {
        val query = searchQuery.trim().lowercase()
        if (query.isEmpty()) sessions else sessions.filter { session ->
            reflectionActivityTitle(session.activityId).lowercase().contains(query) ||
                session.reflectionSummary.lowercase().contains(query) ||
                session.contentVersion.lowercase().contains(query)
        }
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Reflection history", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = HistoryInk)
            Text("A private timeline of your saved self-reflection activities.", color = Color.Gray, fontSize = 13.sp)
        }
        item {
            Surface(color = HistoryMist, shape = RoundedCornerShape(16.dp)) {
                Text(
                    "These entries record your responses at the time. They are not validated psychological test results, clinical scores, diagnoses or predictions. Content versions help identify which activity wording was used.",
                    Modifier.padding(15.dp), color = HistoryInk, fontSize = 12.sp, lineHeight = 18.sp
                )
            }
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search reflections") },
                placeholder = { Text("Activity, summary or version") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }
        item {
            Text(
                if (searchQuery.isBlank()) "${sessions.size} saved entr${if (sessions.size == 1) "y" else "ies"}"
                else "Showing ${filteredSessions.size} of ${sessions.size} entries",
                color = HistoryPurple, fontWeight = FontWeight.SemiBold, fontSize = 13.sp
            )
        }
        if (sessions.isEmpty()) {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                    Text("Your completed reflections will appear here.", Modifier.padding(18.dp), color = Color.Gray)
                }
            }
        } else if (filteredSessions.isEmpty()) {
            item {
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                    Text("No reflections match your search. Try another activity name or keyword.", Modifier.padding(18.dp), color = Color.Gray)
                }
            }
        } else {
            items(filteredSessions, key = { it.id }) { session ->
                Surface(color = Color.White, shape = RoundedCornerShape(17.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(reflectionActivityTitle(session.activityId), color = HistoryInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(session.completedAtEpochMillis)),
                            color = Color.Gray, fontSize = 11.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = HistoryMist, shape = RoundedCornerShape(8.dp)) {
                                Text("Version ${session.contentVersion}", Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = HistoryPurple, fontSize = 10.sp)
                            }
                            Text(
                                if (session.acknowledgementAtEpochMillis > 0L) "Notice acknowledged" else "No acknowledgement recorded",
                                color = Color.Gray, fontSize = 10.sp
                            )
                        }
                        Text(session.reflectionSummary, color = Color(0xFF505867), fontSize = 12.sp, lineHeight = 18.sp, maxLines = 3)
                        val previousEntry = sessions
                            .filter { it.activityId == session.activityId && it.completedAtEpochMillis < session.completedAtEpochMillis }
                            .maxByOrNull { it.completedAtEpochMillis }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { selected = session }) { Text("View details") }
                            if (previousEntry != null) {
                                TextButton(onClick = { comparison = previousEntry to session }) { Text("Compare") }
                            }
                            TextButton(onClick = { pendingDelete = session }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }

    comparison?.let { (earlier, later) ->
        AlertDialog(
            onDismissRequest = { comparison = null },
            title = { Text("Your reflection comparison") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Earlier · ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(earlier.completedAtEpochMillis))}", color = HistoryPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Later · ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(later.completedAtEpochMillis))}", color = HistoryPurple, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val earlierAnswers = parseReflectionAnswers(earlier.responses)
                    val laterAnswers = parseReflectionAnswers(later.responses)
                    val sharedKeys = earlierAnswers.keys.intersect(laterAnswers.keys)
                    if (sharedKeys.isNotEmpty()) {
                        sharedKeys.forEach { key ->
                            Surface(color = HistoryMist, shape = RoundedCornerShape(10.dp)) {
                                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(key.replace('_', ' ').replaceFirstChar { it.uppercase() }, color = HistoryInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text("Earlier: ${earlierAnswers[key]}", color = Color.Gray, fontSize = 11.sp)
                                    Text("Later: ${laterAnswers[key]}", color = HistoryInk, fontSize = 11.sp)
                                }
                            }
                        }
                    } else {
                        Text("Earlier response", color = HistoryInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text(earlier.reflectionSummary, color = HistoryInk, fontSize = 11.sp, lineHeight = 16.sp)
                        Text("Later response", color = HistoryInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text(later.reflectionSummary, color = HistoryInk, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                    Text("This is a side-by-side view of your saved responses only. It does not score, interpret or label changes as improvement or decline.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                }
            },
            confirmButton = { TextButton(onClick = { comparison = null }) { Text("Close") } }
        )
    }

    selected?.let { entry ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(reflectionActivityTitle(entry.activityId)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(DateFormat.getDateTimeInstance().format(Date(entry.completedAtEpochMillis)), color = Color.Gray, fontSize = 11.sp)
                    Text("Content version: ${entry.contentVersion}", color = HistoryPurple, fontSize = 11.sp)
                    Text(if (entry.acknowledgementAtEpochMillis > 0L) "Activity notice acknowledged on ${DateFormat.getDateTimeInstance().format(Date(entry.acknowledgementAtEpochMillis))}." else "No separate acknowledgement was recorded for this entry.", color = Color.Gray, fontSize = 11.sp)
                    Text(entry.reflectionSummary, color = HistoryInk, fontSize = 13.sp, lineHeight = 20.sp)
                }
            },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("Close") } }
        )
    }

    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this reflection?") },
            text = { Text("This saved entry will be permanently deleted from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { dao.deleteById(entry.id) }
                    pendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }
}
