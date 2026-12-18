package com.prhealth.psychology

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.prhealth.psychology.data.local.ManoviraDatabase

internal val Context.manoviraStore by preferencesDataStore(name = "manovira_preferences")
private val KEY_SETUP_COMPLETE = booleanPreferencesKey("setup_complete")
private val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
private val KEY_AGE_GROUP = stringPreferencesKey("age_group")
private val KEY_LANGUAGE = stringPreferencesKey("language")
private val KEY_PRIVACY_ACK = booleanPreferencesKey("privacy_acknowledged")
private val KEY_WELLNESS_ACK = booleanPreferencesKey("wellness_limits_acknowledged")
private val KEY_GUARDIAN_ACK = booleanPreferencesKey("guardian_acknowledged")

private data class UserSetup(
    val complete: Boolean = false,
    val displayName: String = "",
    val ageGroup: String = "",
    val language: String = "English",
    val privacyAcknowledged: Boolean = false,
    val wellnessLimitsAcknowledged: Boolean = false,
    val guardianAcknowledged: Boolean = false
)

private val BrandPurple = Color(0xFF62439A)
private val Lavender = Color(0xFFECE4F7)
private val GrowthTeal = Color(0xFF168F88)
private val Ink = Color(0xFF211A32)
private val Page = Color(0xFFF7F4FA)
private val PremiumNavy = Color(0xFF29213D)
internal fun uiText(language: String, english: String, telugu: String, hindi: String): String =
    when (language) { "తెలుగు", "Telugu" -> telugu; "हिन्दी", "Hindi" -> hindi; else -> english }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = ManoviraDatabase.getInstance(applicationContext)
        setContent {
            ManoviraTheme {
                ManoviraApp(database, database.moodEntryDao(), database.journalEntryDao(), database.reflectionSessionDao(), database.sleepLogDao(), database.growthGoalDao(), database.stressCheckInDao())
            }
        }
    }
}

@Composable
private fun ManoviraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = BrandPurple,
            secondary = GrowthTeal,
            background = Page,
            surface = Color.White,
            onBackground = Ink,
            onSurface = Ink
        ),
        content = content
    )
}

@Composable
private fun ManoviraApp(
    database: ManoviraDatabase,
    moodDao: com.prhealth.psychology.data.local.MoodEntryDao,
    journalDao: com.prhealth.psychology.data.local.JournalEntryDao,
    reflectionDao: com.prhealth.psychology.data.local.ReflectionSessionDao,
    sleepDao: com.prhealth.psychology.data.local.SleepLogDao,
    growthGoalDao: com.prhealth.psychology.data.local.GrowthGoalDao,
    stressCheckInDao: com.prhealth.psychology.data.local.StressCheckInDao
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var backupStatus by remember { mutableStateOf("") }
    var pendingExportPassword by remember { mutableStateOf("") }
    var pendingImportPassword by remember { mutableStateOf("") }
    var pendingValidationPassword by remember { mutableStateOf("") }
    val backupHistoryPrefs = remember(context) { context.getSharedPreferences("aneuro_backup_history", Context.MODE_PRIVATE) }
    var backupHistoryJson by remember { mutableStateOf(backupHistoryPrefs.getString("events", "[]") ?: "[]") }
    fun recordBackupEvent(action: String, detail: String) {
        val events = runCatching { org.json.JSONArray(backupHistoryJson) }.getOrElse { org.json.JSONArray() }
        val updated = org.json.JSONArray().apply {
            put(org.json.JSONObject().put("action", action).put("detail", detail).put("at", System.currentTimeMillis()))
            for (index in 0 until minOf(events.length(), 19)) events.optJSONObject(index)?.let { put(it) }
        }
        backupHistoryJson = updated.toString()
        backupHistoryPrefs.edit().putString("events", backupHistoryJson).apply()
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            backupStatus = "Creating backup…"
            try {
                val password = pendingExportPassword
                pendingExportPassword = ""
                LocalBackupManager.exportTo(context, database, uri, password)
                backupStatus = "Backup created successfully. Keep the JSON file somewhere safe."
                recordBackupEvent("Backup created", "Export completed")
            } catch (error: Exception) {
                backupStatus = "Backup failed: ${error.message ?: "Unable to write the file."}"
                recordBackupEvent("Backup failed", "Export did not complete")
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            backupStatus = "Checking backup…"
            try {
                val password = pendingImportPassword
                pendingImportPassword = ""
                val verified = LocalBackupManager.validateBackup(context, uri, password)
                backupStatus = "Backup verified again: ${verified.totalRecords} records. Restoring…"
                val count = LocalBackupManager.restoreFrom(context, database, uri, password)
                backupStatus = "Restore complete. $count records were restored. Existing app records were replaced."
                recordBackupEvent("Restore completed", "$count records restored")
            } catch (error: Exception) {
                backupStatus = "Restore failed. No records were changed. ${error.message ?: "The file could not be read."}"
                recordBackupEvent("Restore failed", "No records were changed")
            }
        }
    }
    val validateLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            backupStatus = "Validating backup…"
            try {
                val password = pendingValidationPassword
                pendingValidationPassword = ""
                val summary = LocalBackupManager.validateBackup(context, uri, password)
                val date = java.text.DateFormat.getDateTimeInstance().format(java.util.Date(summary.exportedAtEpochMillis))
                val recordLines = summary.recordCounts.entries.joinToString(" · ") { "${it.key}: ${it.value}" }
                val preferenceLines = summary.localPreferenceCounts.entries.joinToString(" · ") { "${it.key.removePrefix("aneuro_")}: ${it.value} settings" }
                val preferenceNote = if (summary.includesLocalPreferences) preferenceLines else "Not included (legacy backup)"
                val setupNote = if (summary.includesDataStorePreferences) "Setup preferences: ${summary.dataStorePreferenceCount}" else "Setup preferences: not included (Version 1/2 backup)"
                backupStatus = "Backup verified · Version ${summary.schemaVersion} · Exported $date\nRecords: $recordLines\nLocal settings: $preferenceNote\n$setupNote\nTotal: ${summary.totalRecords} records and ${summary.totalLocalSettings} settings. No app data was changed."
                recordBackupEvent("Backup validated", "Version ${summary.schemaVersion} · ${summary.totalRecords} records · ${summary.totalLocalSettings} settings · $date")
            } catch (error: Exception) {
                backupStatus = "Validation failed: ${error.message ?: "The file could not be checked."} No app data was changed."
                recordBackupEvent("Validation failed", "Backup was not accepted")
            }
        }
    }
    val setup by context.manoviraStore.data.map { prefs ->
        UserSetup(
            complete = prefs[KEY_SETUP_COMPLETE] ?: false,
            displayName = prefs[KEY_DISPLAY_NAME] ?: "",
            ageGroup = prefs[KEY_AGE_GROUP] ?: "",
            language = prefs[KEY_LANGUAGE] ?: "English",
            privacyAcknowledged = prefs[KEY_PRIVACY_ACK] ?: false,
            wellnessLimitsAcknowledged = prefs[KEY_WELLNESS_ACK] ?: false,
            guardianAcknowledged = prefs[KEY_GUARDIAN_ACK] ?: false
        )
    }.collectAsState(initial = null)

    if (setup == null) {
        Box(Modifier.fillMaxSize().background(Page), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BrandPurple)
        }
        return
    }

    if (setup?.complete != true) {
        OnboardingScreen(
            initial = setup ?: UserSetup(),
            onComplete = { name, age, language, privacy, limits, guardian ->
                scope.launch {
                    context.manoviraStore.edit { prefs ->
                        prefs[KEY_DISPLAY_NAME] = name.trim()
                        prefs[KEY_AGE_GROUP] = age
                        prefs[KEY_LANGUAGE] = language
                        prefs[KEY_PRIVACY_ACK] = privacy
                        prefs[KEY_WELLNESS_ACK] = limits
                        prefs[KEY_GUARDIAN_ACK] = guardian
                        prefs[KEY_SETUP_COMPLETE] = true
                    }
                }
            }
        )
        return
    }

    var tab by remember { mutableIntStateOf(0) }
    var exploreSection by remember { mutableStateOf("Self-discovery") }
    var lastHomeBackPress by remember { mutableLongStateOf(0L) }
    BackHandler(enabled = true) {
        when {
            tab == 2 && exploreSection != "Self-discovery" -> {
                lastHomeBackPress = 0L
                exploreSection = "Self-discovery"
            }
            tab != 0 -> {
                lastHomeBackPress = 0L
                tab = 0
                exploreSection = "Self-discovery"
            }
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastHomeBackPress <= 2_000L) {
                    (context as? ComponentActivity)?.finish()
                } else {
                    lastHomeBackPress = now
                    Toast.makeText(context, "Press Back again to exit A-Neuro", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    Scaffold(
        containerColor = Page,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(tab == 0, { tab = 0 }, icon = { Icon(Icons.Outlined.Insights, null) }, label = { Text(uiText(setup?.language.orEmpty(), "Home", "హోమ్", "होम")) })
                NavigationBarItem(tab == 1, { tab = 1 }, icon = { Icon(Icons.Outlined.FavoriteBorder, null) }, label = { Text(uiText(setup?.language.orEmpty(), "Mood", "భావం", "मूड")) })
                NavigationBarItem(tab == 2, { tab = 2 }, icon = { Icon(Icons.Outlined.SelfImprovement, null) }, label = { Text(uiText(setup?.language.orEmpty(), "Explore", "అన్వేషణ", "खोज")) })
                NavigationBarItem(tab == 3, { tab = 3 }, icon = { Icon(Icons.Outlined.MenuBook, null) }, label = { Text(uiText(setup?.language.orEmpty(), "Learn", "నేర్చుకోండి", "सीखें")) })
                NavigationBarItem(tab == 4, { tab = 4 }, icon = { Icon(Icons.Outlined.FavoriteBorder, null) }, label = { Text(uiText(setup?.language.orEmpty(), "Sleep", "నిద్ర", "नींद")) })
            }
        }
    ) { padding ->
        when (tab) {
            0 -> HomeScreen(padding, setup?.displayName.orEmpty(), setup?.ageGroup.orEmpty(), setup?.language.orEmpty(), moodDao, sleepDao, growthGoalDao, stressCheckInDao, onMood = { tab = 1 }, onSelfDiscovery = { exploreSection = "Self-discovery"; tab = 2 }, onEmotionalWellbeing = { exploreSection = "Stress & mindfulness"; tab = 2 }, onSupport = { exploreSection = "Support & safety"; tab = 2 }, onLibrary = { tab = 3 })
            1 -> MoodJournalScreen(moodDao, journalDao, setup?.language.orEmpty())
            2 -> ExploreHubScreen(reflectionDao, journalDao, setup?.ageGroup.orEmpty(), growthGoalDao, stressCheckInDao, moodDao, sleepDao, initialSection = exploreSection, onDeleteAll = {
                scope.launch {
                    moodDao.deleteAll()
                    journalDao.deleteAll()
                    reflectionDao.deleteAll()
                    sleepDao.deleteAll()
                    growthGoalDao.deleteAll()
                    stressCheckInDao.deleteAll()
                    context.manoviraStore.edit { it.clear() }
                }
            }, onExportBackup = { password ->
                pendingExportPassword = password
                backupStatus = ""
                exportLauncher.launch("A-Neuro-Encrypted-Backup.json")
            }, onImportBackup = { password ->
                pendingImportPassword = password
                backupStatus = ""
                importLauncher.launch(arrayOf("application/json", "text/*", "application/octet-stream"))
            }, onValidateBackup = { password ->
                pendingValidationPassword = password
                backupStatus = ""
                validateLauncher.launch(arrayOf("application/json", "text/*", "application/octet-stream"))
            }, backupStatus = backupStatus, backupHistoryJson = backupHistoryJson, currentLanguage = setup?.language.orEmpty(), onLanguageChange = { selected -> scope.launch { context.manoviraStore.edit { it[KEY_LANGUAGE] = selected } } }, onSectionChange = { exploreSection = it })
            3 -> LearningLibraryScreen(padding, setup?.language.orEmpty())
            else -> SleepWellbeingScreen(sleepDao, setup?.language.orEmpty())
        }
    }
}

@Composable
private fun OnboardingScreen(
    initial: UserSetup,
    onComplete: (String, String, String, Boolean, Boolean, Boolean) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var displayName by remember { mutableStateOf(initial.displayName) }
    var ageGroup by remember { mutableStateOf(initial.ageGroup) }
    var language by remember { mutableStateOf(initial.language) }
    var privacy by remember { mutableStateOf(initial.privacyAcknowledged) }
    var limits by remember { mutableStateOf(initial.wellnessLimitsAcknowledged) }
    var guardian by remember { mutableStateOf(initial.guardianAcknowledged) }
    val isMinor = ageGroup == "13–17 years" || ageGroup == "Under 13"

    Column(
        Modifier.fillMaxSize().background(Page).padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.aneuro_logo),
                contentDescription = "A-Neuro neural bulb logo",
                modifier = Modifier.size(48.dp).clip(CircleShape).background(PremiumNavy)
            )
            Column(Modifier.padding(start = 12.dp)) {
                Text("A-Neuro", color = BrandPurple, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Psychological Wellness Tracker", color = Color.Gray, fontSize = 11.sp)
            }
        }
        LinearProgressIndicator(
            progress = if (step == 0) 0.5f else 1f,
            modifier = Modifier.fillMaxWidth(),
            color = BrandPurple,
            trackColor = Lavender
        )
        if (step == 0) {
            Text("Let’s make this space yours", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("A few preferences help us shape your self-reflection experience. You can use a nickname or leave it blank.", color = Color.Gray)
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(40) },
                label = { Text("What should we call you? (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            Text("Choose your age group", fontWeight = FontWeight.SemiBold, color = Ink)
            listOf("Under 13", "13–17 years", "18 years or older").forEach { option ->
                Card(
                    onClick = { ageGroup = option },
                    colors = CardDefaults.cardColors(containerColor = if (ageGroup == option) Lavender else Color.White),
                    border = if (ageGroup == option) androidx.compose.foundation.BorderStroke(1.dp, BrandPurple) else null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = ageGroup == option, onClick = { ageGroup = option })
                        Text(option, color = Ink, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
            Text("Preferred language", fontWeight = FontWeight.SemiBold, color = Ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("English", "తెలుగు", "हिन्दी").forEach { option ->
                    FilterChip(
                        selected = language == option,
                        onClick = { language = option },
                        label = { Text(option) }
                    )
                }
            }
            if (isMinor) {
                Text(
                    "Age-aware setup: a parent or guardian must be involved. This early app build does not yet enable child-specific assessments or unsupervised companion features.",
                    color = BrandPurple, fontSize = 12.sp, lineHeight = 18.sp
                )
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { step = 1 },
                enabled = ageGroup.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("Continue") }
        } else {
            Text("Your privacy and wellbeing", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Please review these important points before entering A-Neuro.", color = Color.Gray)
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Private by design", fontWeight = FontWeight.Bold, color = Ink)
                    Text("This app is designed for on-device use. Your journal and reflections are intended to stay on this device. Protect your phone and any backups you create.", color = Color.Gray, fontSize = 13.sp)
                    Divider()
                    Text("Not a diagnosis or treatment", fontWeight = FontWeight.Bold, color = Ink)
                    Text("A-Neuro provides educational information and self-reflection tools. It cannot diagnose, treat, monitor emergencies or replace a qualified mental health professional.", color = Color.Gray, fontSize = 13.sp)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = privacy, onCheckedChange = { privacy = it })
                Text("I have read the privacy information and understand that my entries may be sensitive.", color = Ink, fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = limits, onCheckedChange = { limits = it })
                Text("I understand A-Neuro is for education and self-reflection, not diagnosis or emergency care.", color = Ink, fontSize = 13.sp)
            }
            if (isMinor) {
                Card(colors = CardDefaults.cardColors(containerColor = Lavender), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = guardian, onCheckedChange = { guardian = it })
                        Text("A parent or legal guardian is present and acknowledges this early access setup. This checkbox is not a substitute for formal consent or legal review.", color = Ink, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { onComplete(displayName, ageGroup, language, privacy, limits, guardian) },
                enabled = privacy && limits && (!isMinor || guardian),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("Agree & enter A-Neuro") }
            TextButton(onClick = { step = 0 }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Back") }
        }
    }
}

@Composable
private fun HomeScreen(
    padding: PaddingValues,
    displayName: String,
    ageGroup: String,
    language: String,
    moodDao: com.prhealth.psychology.data.local.MoodEntryDao,
    sleepDao: com.prhealth.psychology.data.local.SleepLogDao,
    growthGoalDao: com.prhealth.psychology.data.local.GrowthGoalDao,
    stressDao: com.prhealth.psychology.data.local.StressCheckInDao,
    onMood: () -> Unit, onSelfDiscovery: () -> Unit,
    onEmotionalWellbeing: () -> Unit, onSupport: () -> Unit, onLibrary: () -> Unit
) {
    val moodEntries by moodDao.observeAll().collectAsState(initial = emptyList())
    var gentleOpen by remember { mutableStateOf(false) }
    var gentleChoice by remember { mutableIntStateOf(-1) }
    val sleepEntries by sleepDao.observeAll().collectAsState(initial = emptyList())
    val stressEntries by stressDao.observeAll().collectAsState(initial = emptyList())
    val growthGoals by growthGoalDao.observeAll().collectAsState(initial = emptyList())
    val weekStart = remember {
        java.time.LocalDate.now().minusDays(6).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    val recentMoods = moodEntries.filter { it.createdAtEpochMillis >= weekStart }
    val recentSleep = sleepEntries.filter { it.sleepDateEpochMillis >= weekStart }
    val recentStress = stressEntries.filter { it.createdAtEpochMillis >= weekStart }
    val moodAverage = if (recentMoods.isEmpty()) null else recentMoods.map { it.intensity }.average()
    val sleepAverage = if (recentSleep.isEmpty()) null else recentSleep.map { it.durationMinutes }.average()
    val completedGoals = growthGoals.count { it.progressPercent >= 100 }
    val moodWellbeing = recentMoods.mapNotNull { entry ->
        when (entry.mood) { "Very low" -> 0.0; "Low" -> 25.0; "Okay" -> 50.0; "Good" -> 75.0; "Great" -> 100.0; else -> null }
    }.takeIf { it.isNotEmpty() }?.average()
    val stressWellbeing = recentStress.map { (6 - it.level.coerceIn(1, 5)) * 25.0 }.average().takeIf { recentStress.isNotEmpty() }
    val sleepWellbeing = recentSleep.map { (it.quality.coerceIn(1, 5) - 1) * 25.0 }.average().takeIf { recentSleep.isNotEmpty() }
    val availableAreas = listOfNotNull(moodWellbeing, stressWellbeing, sleepWellbeing)
    val totalCheckIns = recentMoods.size + recentStress.size + recentSleep.size
    val wellnessIndex = if (totalCheckIns >= 3 && availableAreas.size >= 2) availableAreas.average().toInt() else null
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.aneuro_logo),
                    contentDescription = "A-Neuro neural bulb logo",
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(PremiumNavy)
                )
                Column(Modifier.padding(start = 12.dp)) {
                    Text("A-Neuro", color = BrandPurple, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("Psychology, Self-Discovery & Wellness", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
        item {
            Card(onClick = { gentleChoice = -1; gentleOpen = true }, colors = CardDefaults.cardColors(containerColor = Color(0xFFF0EAF8)), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(uiText(language, "A GENTLER WAY TO BEGIN", "సున్నితంగా ప్రారంభిద్దాం", "एक आसान शुरुआत"), color = BrandPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(uiText(language, "What would feel helpful today?", "ఈ రోజు మీకు ఏది సహాయకరంగా ఉంటుంది?", "आज आपको किस चीज़ से मदद मिलेगी?"), color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(uiText(language, "No forms, no pressure and no need to explain. Choose one small step, or simply leave.", "ఫారమ్‌లు అవసరం లేదు, ఒత్తిడి లేదు, వివరించాల్సిన అవసరం లేదు. ఒక చిన్న అడుగు ఎంచుకోండి లేదా అలాగే వదిలేయండి.", "कोई फ़ॉर्म नहीं, कोई दबाव नहीं और कुछ समझाने की ज़रूरत नहीं। एक छोटा कदम चुनें या बस छोड़ दें।"), color = Color.Gray, fontSize = 12.sp)
                    Text(uiText(language, "Start gently  →", "సున్నితంగా ప్రారంభించండి  →", "आसानी से शुरू करें  →"), color = BrandPurple, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            WellnessIndexCard(
                score = if (ageGroup == "18 years or older") wellnessIndex else null,
                moodScore = if (ageGroup == "18 years or older") moodWellbeing?.toInt() else null,
                stressScore = if (ageGroup == "18 years or older") stressWellbeing?.toInt() else null,
                sleepScore = if (ageGroup == "18 years or older") sleepWellbeing?.toInt() else null,
                checkIns = totalCheckIns,
                areaCount = availableAreas.size,
                ageEligible = ageGroup == "18 years or older"
            )
        }
        item {
            Column(Modifier.fillMaxWidth().background(PremiumNavy, RoundedCornerShape(24.dp)).padding(22.dp)) {
                Text(if (displayName.isBlank()) uiText(language, "Welcome to your space", "మీ స్వంత స్థలానికి స్వాగతం", "आपकी अपनी जगह में स्वागत है") else uiText(language, "Welcome, $displayName", "స్వాగతం, $displayName", "स्वागत है, $displayName"), color = Color(0xFFD7C4F4), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(uiText(language, "Psychological Wellness Tracker", "మానసిక శ్రేయస్సు ట్రాకర్", "मनोवैज्ञानिक स्वास्थ्य ट्रैकर"), color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold, lineHeight = 29.sp)
                Spacer(Modifier.height(8.dp))
                Text(uiText(language, "A private space for reflection, awareness and personal growth.", "ఆత్మపరిశీలన, అవగాహన మరియు వ్యక్తిగత అభివృద్ధి కోసం మీ వ్యక్తిగత స్థలం.", "आत्मचिंतन, जागरूकता और व्यक्तिगत विकास के लिए आपका निजी स्थान।"), color = Color.White.copy(alpha = .82f))
                Spacer(Modifier.height(18.dp))
                Text(uiText(language, "YOUR JOURNEY STARTS HERE", "మీ ప్రయాణం ఇక్కడ ప్రారంభమవుతుంది", "आपकी यात्रा यहाँ से शुरू होती है"), color = Color(0xFFD7C4F4), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
        if (ageGroup == "Under 13" || ageGroup == "13–17 years") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF5F4)), shape = RoundedCornerShape(16.dp)) {
                    Text("Youth-safe experience is being developed. Advanced assessments and the psychology companion remain unavailable in this early build. Please use with a parent or trusted adult.", modifier = Modifier.padding(16.dp), color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
        item { Text(uiText(language, "Your weekly reflection", "మీ వారపు సమీక్ష", "आपकी साप्ताहिक समीक्षा"), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("THE LAST 7 DAYS", color = BrandPurple, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(recentMoods.size.toString(), fontSize = 22.sp, color = Ink, fontWeight = FontWeight.Bold)
                            Text("Mood check-ins", fontSize = 10.sp, color = Color.Gray)
                        }
                        Column {
                            Text(sleepAverage?.let { "${(it / 60).toInt()}h ${(it.toInt() % 60)}m" } ?: "—", fontSize = 22.sp, color = Ink, fontWeight = FontWeight.Bold)
                            Text("Avg. sleep logged", fontSize = 10.sp, color = Color.Gray)
                        }
                        Column {
                            Text(completedGoals.toString(), fontSize = 22.sp, color = Ink, fontWeight = FontWeight.Bold)
                            Text("Goals completed", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                    Text(
                        when {
                            recentMoods.isEmpty() && recentSleep.isEmpty() -> "Your weekly reflection will appear as you record mood check-ins and sleep. Small entries can help you notice your own patterns."
                            recentMoods.isNotEmpty() && recentSleep.isNotEmpty() -> "You recorded ${recentMoods.size} mood check-ins. Your average self-rated mood intensity was ${String.format("%.1f", moodAverage)} out of 5, and your average logged sleep was ${(sleepAverage!! / 60).toInt()}h ${(sleepAverage.toInt() % 60)}m."
                            recentMoods.isNotEmpty() -> "You recorded ${recentMoods.size} mood check-ins this week. Average self-rated intensity: ${String.format("%.1f", moodAverage)} out of 5."
                            else -> "You recorded ${recentSleep.size} sleep entries this week. Your average logged sleep was ${(sleepAverage!! / 60).toInt()}h ${(sleepAverage.toInt() % 60)}m."
                        },
                        color = Ink, fontSize = 12.sp, lineHeight = 18.sp
                    )
                    Text("These are summaries of your own entries, not clinical interpretations or predictions. Sleep and mood records are not used to infer a cause-and-effect relationship.", color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
        item { Text(uiText(language, "Your daily space", "మీ రోజువారీ స్థలం", "आपका दैनिक स्थान"), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item { FeatureCard(uiText(language, "Mood check-in", "మూడ్ చెక్-ఇన్", "मूड चेक-इन"), uiText(language, "Notice and record how you feel.", "మీ భావాలను గమనించి నమోదు చేయండి.", "आप कैसा महसूस कर रहे हैं, इसे पहचानें और दर्ज करें।"), uiText(language, "A gentle daily reflection", "రోజువారీ ఆత్మపరిశీలన", "एक सरल दैनिक आत्मचिंतन"), onMood) }
        item { FeatureCard(uiText(language, "Self-discovery", "ఆత్మ అన్వేషణ", "आत्म-खोज"), uiText(language, "Explore your strengths and patterns.", "మీ బలాలు మరియు అలవాట్లను తెలుసుకోండి.", "अपनी खूबियों और व्यवहार के पैटर्न जानें।"), uiText(language, "Learn about yourself", "మీ గురించి తెలుసుకోండి", "अपने बारे में जानें"), onSelfDiscovery) }
        item { FeatureCard(uiText(language, "Emotional wellbeing", "భావోద్వేగ శ్రేయస్సు", "भावनात्मक स्वास्थ्य"), uiText(language, "Try practical, guided exercises.", "మార్గదర్శక వ్యాయామాలను ప్రయత్నించండి.", "निर्देशित अभ्यास आज़माएँ।"), uiText(language, "Small steps, at your pace", "మీ వేగంతో చిన్న అడుగులు", "अपनी गति से छोटे कदम"), onEmotionalWellbeing) }
        item { FeatureCard(uiText(language, "Psychology library", "మనోవిజ్ఞాన గ్రంథాలయం", "मनोविज्ञान पुस्तकालय"), uiText(language, "Learn about thoughts, feelings and behaviour.", "ఆలోచనలు, భావాలు మరియు ప్రవర్తన గురించి తెలుసుకోండి.", "विचारों, भावनाओं और व्यवहार के बारे में जानें।"), uiText(language, "Knowledge for everyday life", "రోజువారీ జీవితానికి జ్ఞానం", "रोज़मर्रा के जीवन के लिए ज्ञान"), onLibrary) }
        item { Text(uiText(language, "Language: $language", "భాష: $language", "भाषा: $language"), color = Color.Gray, fontSize = 12.sp) }
        item {
            Text(
                "A-Neuro supports education and self-reflection. It does not diagnose conditions or replace professional care.",
                color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
    if (gentleOpen) {
        val choices = listOf(
            uiText(language, "I just want to check how I feel.", "నేను ఇప్పుడు ఎలా ఉన్నానో తెలుసుకోవాలి.", "मैं बस जानना चाहता/चाहती हूँ कि मैं कैसा महसूस कर रहा/रही हूँ।"),
            uiText(language, "I need some emotional support.", "నాకు కొంత భావోద్వేగ సహాయం కావాలి.", "मुझे थोड़े भावनात्मक सहारे की ज़रूरत है।"),
            uiText(language, "I want to understand myself better.", "నేను నన్ను మరింత బాగా అర్థం చేసుకోవాలనుకుంటున్నాను.", "मैं खुद को बेहतर समझना चाहता/चाहती हूँ।"),
            uiText(language, "I want to explore my mental wellbeing.", "నా మానసిక శ్రేయస్సు గురించి తెలుసుకోవాలనుకుంటున్నాను.", "मैं अपने मानसिक स्वास्थ्य को समझना चाहता/चाहती हूँ।"),
            uiText(language, "I have very little energy today.", "ఈ రోజు నాకు చాలా తక్కువ శక్తి ఉంది.", "आज मुझमें बहुत कम ऊर्जा है।")
        )
        AlertDialog(
            onDismissRequest = { gentleOpen = false },
            title = { Text(uiText(language, "What would feel helpful today?", "ఈ రోజు మీకు ఏది సహాయకరంగా ఉంటుంది?", "आज आपको किस चीज़ से मदद मिलेगी?")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(uiText(language, "Choose only what feels right. You can stop at any time. No details are required.", "మీకు సరైనదనిపించినదే ఎంచుకోండి. ఎప్పుడైనా ఆపవచ్చు. వివరాలు అవసరం లేదు.", "जो सही लगे वही चुनें। आप कभी भी रुक सकते हैं। कोई विवरण ज़रूरी नहीं है।"), color = Color.Gray, fontSize = 12.sp)
                    choices.forEachIndexed { index, choice ->
                        OutlinedButton(
                            onClick = { gentleChoice = index },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (gentleChoice == index) BrandPurple.copy(alpha = 0.10f) else Color.White,
                                contentColor = if (gentleChoice == index) BrandPurple else Ink
                            )
                        ) {
                            Text(
                                text = if (gentleChoice == index) "✓  $choice" else choice,
                                fontSize = 12.sp
                            )
                        }
                    }
                    if (gentleChoice == 4) {
                        Text(uiText(language, "That is okay. Choose the one-tap mood check-in if you want. No streaks to maintain, no missed days to catch up, and no need to write anything.", "అది సరే. మీకు ఇష్టమైతే ఒక్క ట్యాప్‌తో భావ నమోదు చేయండి. కొనసాగించాల్సిన స్ట్రీక్‌లు లేవు, మిస్ అయిన రోజులను భర్తీ చేయాల్సిన అవసరం లేదు, ఏమీ రాయాల్సిన పనిలేదు.", "यह बिल्कुल ठीक है। चाहें तो एक-टैप मूड चेक-इन करें। कोई स्ट्रीक बनाए रखने या छूटे हुए दिन पूरे करने का दबाव नहीं, और कुछ लिखना भी ज़रूरी नहीं।"), color = BrandPurple, fontSize = 12.sp)
                    } else if (gentleChoice >= 0) {
                        Text(uiText(language, "You do not have to complete anything today. One breath, a little rest, or talking with someone you trust can be enough.", "ఈ రోజు ఏదీ పూర్తి చేయాల్సిన అవసరం లేదు. ఒకసారి నెమ్మదిగా శ్వాస తీసుకోవడం, కొంత విశ్రాంతి లేదా నమ్మకమైన వ్యక్తితో మాట్లాడటం సరిపోవచ్చు.", "आज कुछ भी पूरा करना ज़रूरी नहीं। एक साँस, थोड़ा आराम या किसी भरोसेमंद व्यक्ति से बात करना भी काफ़ी हो सकता है।"), color = BrandPurple, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = { if (gentleChoice >= 0) TextButton(onClick = { gentleOpen = false; when (gentleChoice) { 0, 4 -> onMood(); 1 -> onSupport(); 2 -> onSelfDiscovery(); else -> onEmotionalWellbeing() } }) { Text(uiText(language, "Continue", "కొనసాగించండి", "आगे बढ़ें")) } },
            dismissButton = { TextButton(onClick = { gentleOpen = false }) { Text(uiText(language, "Not now", "ఇప్పుడు వద్దు", "अभी नहीं")) } },
            containerColor = Color.White
        )
    }
}


@Composable
private fun WellnessIndexCard(
    score: Int?,
    moodScore: Int?,
    stressScore: Int?,
    sleepScore: Int?,
    checkIns: Int,
    areaCount: Int,
    ageEligible: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text("PERSONAL WELLNESS INDEX", color = BrandPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            if (!ageEligible) {
                Text("Adult-only index", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("This early self-tracking index is not enabled for children or teens. Age-specific review is required before it can be offered.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
            } else if (score == null) {
                Text("Your personal snapshot is building", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Record at least 3 check-ins across at least 2 areas (mood, stress and sleep) in the last 7 days to see a provisional index.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp)
                Text("$checkIns check-ins · $areaCount of 3 areas recorded", color = BrandPurple, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(color = Lavender, shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(score.toString(), color = BrandPurple, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                            Text("OUT OF 100", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Your 7-day snapshot", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("$checkIns check-ins · $areaCount of 3 areas recorded", color = Color.Gray, fontSize = 11.sp)
                        Text("Based only on your recorded self-ratings", color = BrandPurple, fontSize = 10.sp)
                    }
                }
                Divider(color = Color(0xFFECE8F2))
                listOf("Mood" to moodScore, "Stress" to stressScore, "Sleep quality" to sleepScore).forEach { (label, value) ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, color = Ink, fontSize = 12.sp)
                        Text(value?.let { "$it/100" } ?: "Not enough data", color = if (value == null) Color.Gray else BrandPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Text("A personal tracking summary, not a clinical test, diagnosis, prediction or measure of mental health. Scores reflect self-ratings and are not comparable between people. The index is shown only when there are at least 3 recent check-ins across 2 or more areas.", color = Color.Gray, fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun PlaceholderScreen(padding: PaddingValues, title: String, description: String) {
    Column(
        Modifier.fillMaxSize().padding(padding).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Color.Gray)
    }
}

@Composable
private fun FeatureCard(title: String, description: String, footer: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = Ink)
            Spacer(Modifier.height(5.dp))
            Text(description, color = Color.Gray, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            Text(footer, color = BrandPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
