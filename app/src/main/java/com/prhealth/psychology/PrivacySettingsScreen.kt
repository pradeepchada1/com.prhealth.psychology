package com.prhealth.psychology

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PrivacyInk = Color(0xFF17243B)
private val PrivacyPurple = Color(0xFF7052A3)
private val PrivacyLavender = Color(0xFFEDE7F6)

@Composable
fun PrivacySettingsScreen(onDeleteAll: () -> Unit, onExportBackup: (String) -> Unit, onImportBackup: (String) -> Unit, onValidateBackup: (String) -> Unit, backupStatus: String, backupHistoryJson: String, currentLanguage: String = "English", onLanguageChange: (String) -> Unit = {}) {
    var showExportPasswordDialog by remember { mutableStateOf(false) }
    var showValidatePasswordDialog by remember { mutableStateOf(false) }
    var showRestorePasswordDialog by remember { mutableStateOf(false) }
    var exportPassword by remember { mutableStateOf("") }
    var confirmExportPassword by remember { mutableStateOf("") }
    var validationPassword by remember { mutableStateOf("") }
    var restorePassword by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var restoreSafetyAcknowledged by remember { mutableStateOf(false) }
    var confirmation by remember { mutableStateOf("") }
    val backupEvents = remember(backupHistoryJson) {
        runCatching {
            val array = org.json.JSONArray(backupHistoryJson)
            (0 until array.length()).mapNotNull { index ->
                array.optJSONObject(index)?.let { event ->
                    Triple(event.optString("action"), event.optString("detail"), event.optLong("at"))
                }
            }
        }.getOrDefault(emptyList())
    }
    val context = LocalContext.current
    val reminderPrefs = remember(context) { context.getSharedPreferences("aneuro_backup_reminders", android.content.Context.MODE_PRIVATE) }
    var weeklyReminderEnabled by remember { mutableStateOf(reminderPrefs.getBoolean("weekly_enabled", false)) }
    val lastSuccessfulBackup = backupEvents.filter { it.first == "Backup created" }.maxOfOrNull { it.third }
    val backupReminderDue = weeklyReminderEnabled && (lastSuccessfulBackup == null || System.currentTimeMillis() - lastSuccessfulBackup >= 7L * 24 * 60 * 60 * 1000)


    Column(
        Modifier.fillMaxSize().background(Color(0xFFFAF9FC)).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Privacy & settings", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = PrivacyInk)
        Text("Understand how your information is handled on this device.", color = Color.Gray, fontSize = 13.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("App language", color = PrivacyInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Change your preferred language anytime. Your setup and saved reflections will be kept.", color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("English", "తెలుగు", "हिन्दी").forEach { option ->
                        FilterChip(selected = currentLanguage == option, onClick = { if (currentLanguage != option) onLanguageChange(option) }, label = { Text(option) })
                    }
                }
                Text("Selected: $currentLanguage", color = PrivacyPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Designed for offline use", color = PrivacyPurple, fontWeight = FontWeight.Bold)
                Text("A-Neuro's current features save mood entries, journal notes, reflections, sleep logs, stress check-ins and growth goals in the app's local Room database. The app does not require an account or cloud sync.", color = PrivacyInk, fontSize = 13.sp, lineHeight = 19.sp)
                HorizontalDivider()
                Text("Your device matters", color = PrivacyPurple, fontWeight = FontWeight.Bold)
                Text("Anyone who can unlock your device or access an unprotected backup may be able to view your information. Use a secure screen lock and do not share your device or backup files with people you do not trust.", color = PrivacyInk, fontSize = 13.sp, lineHeight = 19.sp)
                HorizontalDivider()
                Text("Backups", color = PrivacyPurple, fontWeight = FontWeight.Bold)
                Text("Create a portable, password-encrypted JSON copy of your personal entries and local settings. Encryption happens on this device before the file is written; A-Neuro does not upload your backup.", color = PrivacyInk, fontSize = 13.sp, lineHeight = 19.sp)
                HorizontalDivider()
                Text("Wellbeing limits", color = PrivacyPurple, fontWeight = FontWeight.Bold)
                Text("A-Neuro is an educational self-reflection tool. It does not diagnose, treat, monitor emergencies or replace a qualified professional.", color = PrivacyInk, fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Local backup & restore", color = PrivacyInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("New backups use AES-256-GCM encryption with a password-derived key. Your password is never saved by A-Neuro. Remember it: a forgotten password cannot be recovered. Existing unencrypted Version 1 and Version 2 backups remain supported; Version 3 also includes your onboarding and language preferences.", color = PrivacyInk, fontSize = 13.sp, lineHeight = 19.sp)
                Button(onClick = { exportPassword = ""; confirmExportPassword = ""; showExportPasswordDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Create encrypted backup") }
                OutlinedButton(onClick = { validationPassword = ""; showValidatePasswordDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Validate existing backup") }
                Text("The contents report checks six record groups: mood entries, journal entries, reflection sessions, sleep logs, growth goals and stress check-ins. Version 2 backups include three local settings groups: habit check-ins, daily practice progress and learning progress. Version 3 also includes onboarding, display-name, age-group, language and consent preferences. Use validation on the exact file you plan to restore to see its recorded counts and export date. Older version 1 backups remain supported but do not contain these local settings.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                OutlinedButton(onClick = { restoreSafetyAcknowledged = false; showRestoreDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Restore from backup") }
                Text("Encrypted backups require their password before content is decrypted or validated. Unencrypted Version 1 and Version 2 backups can still be validated without a password. Validation never modifies app data.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                if (backupStatus.isNotBlank()) {
                    Text(backupStatus, color = if (backupStatus.contains("failed", true)) Color(0xFFB3261E) else PrivacyPurple, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = if (backupReminderDue) PrivacyLavender else Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Weekly backup reminder", color = PrivacyInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Remind me to create a backup", color = PrivacyInk, fontSize = 13.sp)
                        Text("A reminder appears here when you open Privacy & settings and a week has passed since your last recorded successful backup.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                    Switch(checked = weeklyReminderEnabled, onCheckedChange = { enabled ->
                        weeklyReminderEnabled = enabled
                        reminderPrefs.edit().putBoolean("weekly_enabled", enabled).apply()
                    })
                }
                if (weeklyReminderEnabled) {
                    val backupDate = lastSuccessfulBackup?.let { java.text.DateFormat.getDateInstance().format(java.util.Date(it)) } ?: "No backup recorded yet"
                    Text("Last successful backup: $backupDate", color = PrivacyInk, fontSize = 12.sp)
                    if (backupReminderDue) {
                        Text("It may be time to create a fresh backup. Your existing records have not been changed.", color = PrivacyPurple, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Button(onClick = { exportPassword = ""; confirmExportPassword = ""; showExportPasswordDialog = true }, modifier = Modifier.fillMaxWidth()) { Text("Create encrypted backup now") }
                    } else {
                        Text("Your weekly backup reminder is enabled.", color = PrivacyPurple, fontSize = 12.sp)
                    }
                } else {
                    Text("Off by default. This is an in-app reminder only: no notifications, alarms, network access or background tracking are used.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Backup activity history", color = PrivacyInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Recent backup, validation and restore actions are recorded on this device. No backup file paths or personal entry contents are stored here.", color = Color.Gray, fontSize = 12.sp, lineHeight = 17.sp)
                if (backupEvents.isEmpty()) {
                    Text("No backup activity recorded yet.", color = Color.Gray, fontSize = 13.sp)
                } else {
                    backupEvents.take(10).forEachIndexed { index, event ->
                        if (index > 0) HorizontalDivider(color = PrivacyLavender)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(event.first, color = PrivacyPurple, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(event.second, color = PrivacyInk, fontSize = 12.sp)
                            Text(java.text.DateFormat.getDateTimeInstance().format(java.util.Date(event.third)), color = Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = PrivacyLavender), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Delete all app data", color = PrivacyInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Permanently removes all locally saved mood entries, journal notes, reflections, sleep logs, stress check-ins, growth goals and your setup preferences from this app. This cannot be undone.", color = PrivacyInk, fontSize = 13.sp, lineHeight = 19.sp)
                Button(
                    onClick = { confirmation = ""; showDeleteDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E)),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Delete all data") }
            }
        }
        Text("A-Neuro does not send your journal or reflection content to a A-Neuro server. This statement describes the current app build and should be reviewed again before any future online feature is added.", color = Color.Gray, fontSize = 11.sp, lineHeight = 16.sp)
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text("Replace current A-Neuro records?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Restoring replaces your current saved records with the selected backup. This cannot be undone. Create a fresh backup first if you may want to recover the records currently on this device.")
                    Text("After you select a file, A-Neuro checks its format and record structure again immediately before making changes. If validation fails, your current records are kept.")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Checkbox(checked = restoreSafetyAcknowledged, onCheckedChange = { restoreSafetyAcknowledged = it })
                        Text("I have made a separate backup, or I understand that my current records may be replaced without a recovery copy.", modifier = Modifier.weight(1f), color = PrivacyInk, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRestoreDialog = false; restorePassword = ""; showRestorePasswordDialog = true }, enabled = restoreSafetyAcknowledged) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) { Text("Cancel") }
            }
        )
    }


    if (showExportPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showExportPasswordDialog = false; exportPassword = ""; confirmExportPassword = "" },
            title = { Text("Protect your backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose a password to encrypt this backup. Use at least 8 characters and keep it somewhere safe. A-Neuro cannot recover a forgotten password.")
                    OutlinedTextField(value = exportPassword, onValueChange = { exportPassword = it }, label = { Text("Backup password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = confirmExportPassword, onValueChange = { confirmExportPassword = it }, label = { Text("Confirm password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (exportPassword.isNotEmpty() && confirmExportPassword.isNotEmpty() && exportPassword != confirmExportPassword) {
                        Text("Passwords do not match.", color = Color(0xFFB3261E), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExportPasswordDialog = false; onExportBackup(exportPassword); exportPassword = ""; confirmExportPassword = "" },
                    enabled = exportPassword.length >= 8 && exportPassword == confirmExportPassword) { Text("Continue") }
            },
            dismissButton = { TextButton(onClick = { showExportPasswordDialog = false; exportPassword = ""; confirmExportPassword = "" }) { Text("Cancel") } }
        )
    }

    if (showValidatePasswordDialog) {
        AlertDialog(
            onDismissRequest = { showValidatePasswordDialog = false; validationPassword = "" },
            title = { Text("Validate backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter the password for an encrypted backup. Leave blank only for an older unencrypted Version 1 or Version 2 backup.")
                    OutlinedTextField(value = validationPassword, onValueChange = { validationPassword = it }, label = { Text("Backup password (if encrypted)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { TextButton(onClick = { showValidatePasswordDialog = false; onValidateBackup(validationPassword); validationPassword = "" }) { Text("Choose backup") } },
            dismissButton = { TextButton(onClick = { showValidatePasswordDialog = false; validationPassword = "" }) { Text("Cancel") } }
        )
    }

    if (showRestorePasswordDialog) {
        AlertDialog(
            onDismissRequest = { showRestorePasswordDialog = false; restorePassword = "" },
            title = { Text("Unlock backup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter the password before A-Neuro decrypts or validates an encrypted backup. Leave blank only for an older unencrypted Version 1 or Version 2 backup.")
                    OutlinedTextField(value = restorePassword, onValueChange = { restorePassword = it }, label = { Text("Backup password (if encrypted)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { TextButton(onClick = { showRestorePasswordDialog = false; onImportBackup(restorePassword); restorePassword = "" }) { Text("Choose backup") } },
            dismissButton = { TextButton(onClick = { showRestorePasswordDialog = false; restorePassword = "" }) { Text("Cancel") } }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Permanently delete all data?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("This removes every locally saved A-Neuro record and resets onboarding. There is no undo. Create a backup first if you may need these records later.")
                    OutlinedTextField(
                        value = confirmation,
                        onValueChange = { confirmation = it.take(10) },
                        label = { Text("Type DELETE to confirm") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showDeleteDialog = false; onDeleteAll() },
                    enabled = confirmation.trim() == "DELETE"
                ) { Text("Delete permanently", color = Color(0xFFB3261E)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}
