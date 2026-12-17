package com.prhealth.psychology

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.first
import com.prhealth.psychology.data.local.*
import org.json.JSONArray
import org.json.JSONObject
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object LocalBackupManager {
    private const val FORMAT = "MANOVIRA_LOCAL_BACKUP"
    private const val ENCRYPTED_FORMAT = "MANOVIRA_ENCRYPTED_BACKUP"
    private const val ENCRYPTION_VERSION = 1
    private const val KDF_ITERATIONS = 210_000
    private const val MIN_PASSWORD_LENGTH = 8
    private const val KDF_NAME = "PBKDF2WithHmacSHA256"
    private const val CIPHER_NAME = "AES/GCM/NoPadding"
    private const val VERSION = 3
    private const val MAX_FILE_CHARS = 20 * 1024 * 1024
    private const val MAX_ROWS_PER_TABLE = 10000

    suspend fun exportTo(context: Context, database: ManoviraDatabase, uri: Uri, password: String) {
        require(password.length >= MIN_PASSWORD_LENGTH) { "Use a backup password with at least 8 characters." }
        val setupPreferences = dataStorePreferencesToJson(context)
        val root = JSONObject().apply {
            put("format", FORMAT)
            put("schemaVersion", VERSION)
            put("app", "A-Neuro")
            put("exportedAtEpochMillis", System.currentTimeMillis())
            put("moodEntries", JSONArray().apply {
                database.moodEntryDao().getAll().forEach { e -> put(JSONObject().apply {
                    put("id", e.id); put("mood", e.mood); put("intensity", e.intensity)
                    put("emotions", e.emotions); put("triggers", e.triggers); put("note", e.note)
                    put("createdAtEpochMillis", e.createdAtEpochMillis)
                }) }
            })
            put("journalEntries", JSONArray().apply {
                database.journalEntryDao().getAll().forEach { e -> put(JSONObject().apply {
                    put("id", e.id); put("title", e.title); put("body", e.body); put("entryType", e.entryType)
                    put("createdAtEpochMillis", e.createdAtEpochMillis); put("updatedAtEpochMillis", e.updatedAtEpochMillis)
                }) }
            })
            put("reflectionSessions", JSONArray().apply {
                database.reflectionSessionDao().getAll().forEach { e -> put(JSONObject().apply {
                    put("id", e.id); put("activityId", e.activityId); put("responses", e.responses)
                    put("reflectionSummary", e.reflectionSummary); put("ageGroupAtCompletion", e.ageGroupAtCompletion)
                    put("completedAtEpochMillis", e.completedAtEpochMillis)
                    put("contentVersion", e.contentVersion)
                    put("acknowledgementAtEpochMillis", e.acknowledgementAtEpochMillis)
                }) }
            })
            put("sleepLogs", JSONArray().apply {
                database.sleepLogDao().getAll().forEach { e -> put(JSONObject().apply {
                    put("id", e.id); put("sleepDateEpochMillis", e.sleepDateEpochMillis)
                    put("durationMinutes", e.durationMinutes); put("quality", e.quality)
                    put("morningFeeling", e.morningFeeling); put("note", e.note)
                    put("createdAtEpochMillis", e.createdAtEpochMillis)
                }) }
            })
            put("growthGoals", JSONArray().apply {
                database.growthGoalDao().getAll().forEach { e -> put(JSONObject().apply {
                    put("id", e.id); put("title", e.title); put("category", e.category)
                    put("description", e.description); put("targetDate", e.targetDate)
                    put("progressPercent", e.progressPercent); put("createdAtEpochMillis", e.createdAtEpochMillis)
                    put("updatedAtEpochMillis", e.updatedAtEpochMillis)
                }) }
            })
            put("stressCheckIns", JSONArray().apply {
                database.stressCheckInDao().getAll().forEach { e -> put(JSONObject().apply {
                    put("id", e.id); put("level", e.level); put("feeling", e.feeling); put("note", e.note)
                    put("createdAtEpochMillis", e.createdAtEpochMillis)
                }) }
            })
            put("dataStorePreferences", setupPreferences)
            put("localPreferences", JSONObject().apply {
                put("aneuro_habit_checkins", sharedPreferencesToJson(context, "aneuro_habit_checkins"))
                put("aneuro_daily_practice", sharedPreferencesToJson(context, "aneuro_daily_practice"))
                put("aneuro_learning_progress", sharedPreferencesToJson(context, "aneuro_learning_progress"))
            })
        }
        val encrypted = encryptBackup(root, password)
        val output = context.contentResolver.openOutputStream(uri, "w")
            ?: error("Could not open the selected backup destination.")
        output.bufferedWriter(Charsets.UTF_8).use { it.write(encrypted.toString(2)) }
    }

    private fun encryptBackup(root: JSONObject, password: String): JSONObject {
        val encrypted = BackupCrypto.encrypt(root.toString().toByteArray(Charsets.UTF_8), password)
        return JSONObject().apply {
            put("format", ENCRYPTED_FORMAT)
            put("encryptionVersion", ENCRYPTION_VERSION)
            put("kdf", BackupCrypto.KDF_NAME)
            put("iterations", encrypted.iterations)
            put("salt", Base64.encodeToString(encrypted.salt, Base64.NO_WRAP))
            put("cipher", BackupCrypto.CIPHER_NAME)
            put("iv", Base64.encodeToString(encrypted.iv, Base64.NO_WRAP))
            put("ciphertext", Base64.encodeToString(encrypted.ciphertext, Base64.NO_WRAP))
        }
    }

    private fun readBackupRoot(context: Context, uri: Uri, password: String?): JSONObject {
        val input = context.contentResolver.openInputStream(uri)
            ?: error("Could not open the selected backup file.")
        val raw = input.bufferedReader(Charsets.UTF_8).use { reader ->
            val result = StringBuilder()
            val buffer = CharArray(8192)
            while (true) {
                val count = reader.read(buffer)
                if (count < 0) break
                require(result.length + count <= MAX_FILE_CHARS) {
                    "This backup is too large to inspect safely."
                }
                result.append(buffer, 0, count)
            }
            result.toString()
        }
        val wrapper = JSONObject(raw)
        if (wrapper.optString("format") != ENCRYPTED_FORMAT) return wrapper

        require(!password.isNullOrEmpty()) { "This backup is password-protected. Enter its password before continuing." }
        require(wrapper.optInt("encryptionVersion", -1) == ENCRYPTION_VERSION) { "This encrypted backup version is not supported." }
        require(wrapper.optString("kdf") == KDF_NAME && wrapper.optString("cipher") == CIPHER_NAME) { "This encrypted backup uses an unsupported security format." }
        val iterations = wrapper.optInt("iterations", -1)
        require(iterations in 100_000..1_000_000) { "Encrypted backup security parameters are invalid." }
        val salt = runCatching { Base64.decode(wrapper.getString("salt"), Base64.DEFAULT) }.getOrElse { error("Encrypted backup salt is invalid.") }
        val iv = runCatching { Base64.decode(wrapper.getString("iv"), Base64.DEFAULT) }.getOrElse { error("Encrypted backup nonce is invalid.") }
        val ciphertext = runCatching { Base64.decode(wrapper.getString("ciphertext"), Base64.DEFAULT) }.getOrElse { error("Encrypted backup data is invalid.") }
        require(salt.size == 16 && iv.size == 12 && ciphertext.size >= 16) { "Encrypted backup data is incomplete." }
        val plain = try {
            BackupCrypto.decrypt(password, salt, iv, ciphertext, iterations)
        } catch (_: Exception) {
            error("Incorrect password or the encrypted backup has been damaged.")
        }
        return try { JSONObject(String(plain, Charsets.UTF_8)) }
        catch (_: Exception) { error("The decrypted backup content is invalid.") }
    }



    private suspend fun dataStorePreferencesToJson(context: Context): JSONObject {
        val values = context.manoviraStore.data.first().asMap()
        return JSONObject().apply {
            values.forEach { (key, value) ->
                when (value) {
                    is String -> put(key.name, JSONObject().put("type", "string").put("value", value))
                    is Boolean -> put(key.name, JSONObject().put("type", "boolean").put("value", value))
                    is Int -> put(key.name, JSONObject().put("type", "int").put("value", value))
                    is Long -> put(key.name, JSONObject().put("type", "long").put("value", value))
                    is Float -> put(key.name, JSONObject().put("type", "float").put("value", value.toDouble()))
                    is Double -> put(key.name, JSONObject().put("type", "double").put("value", value))
                    is Set<*> -> put(key.name, JSONObject().put("type", "stringSet").put("value", JSONArray().apply {
                        value.filterIsInstance<String>().sorted().forEach { put(it) }
                    }))
                    else -> error("Unsupported setup preference type: ${key.name}")
                }
            }
        }
    }

    private fun validateDataStorePreferences(values: JSONObject) {
        val keys = values.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            require(key.isNotBlank() && key.length <= 200) { "Invalid setup preference key." }
            val item = values.optJSONObject(key) ?: error("Invalid setup preference entry.")
            when (item.optString("type")) {
                "string" -> require(item.opt("value") is String) { "Invalid setup text preference." }
                "boolean" -> require(item.opt("value") is Boolean) { "Invalid setup preference value." }
                "int", "long", "float", "double" -> require(item.opt("value") is Number) { "Invalid setup preference number." }
                "stringSet" -> {
                    val array = item.optJSONArray("value") ?: error("Invalid setup preference list.")
                    require(array.length() <= 10000) { "Setup preference list is too large." }
                    for (index in 0 until array.length()) require(array.opt(index) is String) { "Invalid setup preference list item." }
                }
                else -> error("Unsupported setup preference type in backup.")
            }
        }
    }

    private suspend fun restoreDataStorePreferences(context: Context, values: JSONObject) {
        context.manoviraStore.edit { preferences ->
            preferences.clear()
            val keys = values.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val item = values.getJSONObject(key)
                when (item.getString("type")) {
                    "string" -> preferences[stringPreferencesKey(key)] = item.getString("value")
                    "boolean" -> preferences[booleanPreferencesKey(key)] = item.getBoolean("value")
                    "int" -> preferences[intPreferencesKey(key)] = item.getInt("value")
                    "long" -> preferences[longPreferencesKey(key)] = item.getLong("value")
                    "float" -> preferences[floatPreferencesKey(key)] = item.getDouble("value").toFloat()
                    "double" -> preferences[doublePreferencesKey(key)] = item.getDouble("value")
                    "stringSet" -> {
                        val array = item.getJSONArray("value")
                        preferences[stringSetPreferencesKey(key)] = (0 until array.length()).map { array.getString(it) }.toSet()
                    }
                }
            }
        }
    }

    private fun sharedPreferencesToJson(context: Context, name: String): JSONObject {
        val source = context.getSharedPreferences(name, Context.MODE_PRIVATE).all
        return JSONObject().apply {
            source.forEach { (key, value) ->
                when (value) {
                    is String -> put(key, JSONObject().put("type", "string").put("value", value))
                    is Boolean -> put(key, JSONObject().put("type", "boolean").put("value", value))
                    is Int -> put(key, JSONObject().put("type", "int").put("value", value))
                    is Long -> put(key, JSONObject().put("type", "long").put("value", value))
                    is Float -> put(key, JSONObject().put("type", "float").put("value", value.toDouble()))
                    is Set<*> -> put(key, JSONObject().put("type", "stringSet").put("value", JSONArray().apply {
                        value.filterIsInstance<String>().sorted().forEach { put(it) }
                    }))
                }
            }
        }
    }

    private fun restoreSharedPreferences(context: Context, name: String, values: JSONObject?) {
        if (values == null) return
        val editor = context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear()
        val keys = values.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val item = values.optJSONObject(key) ?: continue
            when (item.optString("type")) {
                "string" -> editor.putString(key, item.optString("value"))
                "boolean" -> editor.putBoolean(key, item.optBoolean("value"))
                "int" -> editor.putInt(key, item.optInt("value"))
                "long" -> editor.putLong(key, item.optLong("value"))
                "float" -> editor.putFloat(key, item.optDouble("value").toFloat())
                "stringSet" -> {
                    val array = item.optJSONArray("value") ?: JSONArray()
                    editor.putStringSet(key, (0 until array.length()).map { array.optString(it) }.toSet())
                }
            }
        }
        check(editor.commit()) { "Could not save restored local settings." }
    }

    private fun validateLocalPreferences(root: JSONObject) {
        if (!root.has("localPreferences")) return
        val preferences = root.optJSONObject("localPreferences")
            ?: error("Backup local preferences section is invalid.")
        listOf("aneuro_habit_checkins", "aneuro_daily_practice", "aneuro_learning_progress").forEach { name ->
            val values = preferences.optJSONObject(name) ?: return@forEach
            val keys = values.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val item = values.optJSONObject(key) ?: error("Invalid local preference entry.")
                when (item.optString("type")) {
                    "string" -> require(item.has("value") && !item.isNull("value")) { "Invalid saved text preference." }
                    "boolean", "int", "long", "float" -> require(item.has("value") && !item.isNull("value")) { "Invalid saved preference value." }
                    "stringSet" -> {
                        val array = item.optJSONArray("value") ?: error("Invalid saved list preference.")
                        require(array.length() <= 10000) { "Saved preference list is too large." }
                        for (index in 0 until array.length()) require(array.opt(index) is String) { "Invalid saved list item." }
                    }
                    else -> error("Unsupported local preference type in backup.")
                }
            }
        }
    }

    data class BackupSummary(
        val exportedAtEpochMillis: Long,
        val schemaVersion: Int,
        val recordCounts: Map<String, Int>,
        val localPreferenceCounts: Map<String, Int>,
        val includesLocalPreferences: Boolean,
        val dataStorePreferenceCount: Int,
        val includesDataStorePreferences: Boolean
    ) {
        val totalRecords: Int get() = recordCounts.values.sum()
        val totalLocalSettings: Int get() = localPreferenceCounts.values.sum() + dataStorePreferenceCount
    }

    private fun validateBackupRoot(root: JSONObject): BackupSummary {
        require(root.optString("format") == FORMAT) { "This is not a compatible A-Neuro backup file." }
        require(BackupCrypto.supportsLegacySchema(root.optInt("schemaVersion", -1))) { "This backup version is not supported by this app version." }
        validateLocalPreferences(root)
        val names = listOf("moodEntries", "journalEntries", "reflectionSessions", "sleepLogs", "growthGoals", "stressCheckIns")
        val counts = names.associateWith { name ->
            val array = root.optJSONArray(name) ?: error("Backup is incomplete: missing $name.")
            require(array.length() <= MAX_ROWS_PER_TABLE) { "Backup contains too many $name records." }
            for (index in 0 until array.length()) {
                require(array.optJSONObject(index) != null) { "Invalid record in $name at item ${index + 1}." }
            }
            array.length()
        }
        val preferenceNames = listOf("aneuro_habit_checkins", "aneuro_daily_practice", "aneuro_learning_progress")
        val localPreferences = root.optJSONObject("localPreferences")
        if (root.optInt("schemaVersion") >= 2) {
            require(localPreferences != null) { "Backup is incomplete: local settings section is missing." }
            preferenceNames.forEach { name ->
                require(localPreferences.has(name) && localPreferences.optJSONObject(name) != null) {
                    "Backup is incomplete: local settings group $name is missing."
                }
            }
        }
        val dataStorePreferences = root.optJSONObject("dataStorePreferences")
        if (root.optInt("schemaVersion") >= 3) {
            require(dataStorePreferences != null) { "Backup is incomplete: setup preferences section is missing." }
            validateDataStorePreferences(dataStorePreferences)
        }
        val preferenceCounts = preferenceNames.associateWith { name ->
            localPreferences?.optJSONObject(name)?.length() ?: 0
        }
        val exportedAt = root.optLong("exportedAtEpochMillis", -1L)
        require(exportedAt > 0L) { "Backup timestamp is missing or invalid." }
        return BackupSummary(
            exportedAt,
            root.optInt("schemaVersion"),
            counts,
            preferenceCounts,
            localPreferences != null,
            dataStorePreferences?.length() ?: 0,
            dataStorePreferences != null
        )
    }

    suspend fun validateBackup(context: Context, uri: Uri, password: String? = null): BackupSummary {
        return validateBackupRoot(readBackupRoot(context, uri, password))
    }

    suspend fun restoreFrom(context: Context, database: ManoviraDatabase, uri: Uri, password: String? = null): Int {
        // Complete structural validation and entity conversion happen before any existing data is deleted.
        val root = readBackupRoot(context, uri, password)
        validateBackupRoot(root)

        fun array(name: String): JSONArray {
            val value = root.optJSONArray(name) ?: error("Backup is incomplete: missing $name.")
            require(value.length() <= MAX_ROWS_PER_TABLE) { "Backup contains too many $name records." }
            return value
        }
        fun text(o: JSONObject, key: String, max: Int = 20000) =
            o.getString(key).also { require(it.length <= max) { "Invalid $key value in backup." } }
        fun id(o: JSONObject) = o.getLong("id").also { require(it > 0) { "Invalid record ID in backup." } }
        fun time(o: JSONObject, key: String) = o.getLong(key).also { require(it >= 0) { "Invalid timestamp in backup." } }

        val moods = array("moodEntries").let { a -> (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            MoodEntryEntity(id(o), text(o, "mood", 100), o.getInt("intensity").also { require(it in 1..5) },
                text(o, "emotions"), text(o, "triggers"), text(o, "note"), time(o, "createdAtEpochMillis"))
        } }
        val journals = array("journalEntries").let { a -> (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            JournalEntryEntity(id(o), text(o, "title", 500), text(o, "body"), text(o, "entryType", 100),
                time(o, "createdAtEpochMillis"), time(o, "updatedAtEpochMillis"))
        } }
        val reflections = array("reflectionSessions").let { a -> (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            ReflectionSessionEntity(id(o), text(o, "activityId", 200), text(o, "responses"),
                text(o, "reflectionSummary"), text(o, "ageGroupAtCompletion", 100), time(o, "completedAtEpochMillis"),
                if (o.has("contentVersion")) text(o, "contentVersion", 50).ifBlank { "legacy" } else "legacy",
                if (o.has("acknowledgementAtEpochMillis")) time(o, "acknowledgementAtEpochMillis") else 0L)
        } }
        val sleeps = array("sleepLogs").let { a -> (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            SleepLogEntity(id(o), time(o, "sleepDateEpochMillis"),
                o.getInt("durationMinutes").also { require(it in 0..1440) },
                o.getInt("quality").also { require(it in 1..5) }, text(o, "morningFeeling", 100),
                text(o, "note"), time(o, "createdAtEpochMillis"))
        } }
        val goals = array("growthGoals").let { a -> (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            GrowthGoalEntity(id(o), text(o, "title", 500), text(o, "category", 100),
                text(o, "description"), text(o, "targetDate", 100),
                o.getInt("progressPercent").also { require(it in 0..100) },
                time(o, "createdAtEpochMillis"), time(o, "updatedAtEpochMillis"))
        } }
        val stress = array("stressCheckIns").let { a -> (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            StressCheckInEntity(id(o), o.getInt("level").also { require(it in 1..5) },
                text(o, "feeling", 100), text(o, "note"), time(o, "createdAtEpochMillis"))
        } }

        val preferenceGroups = listOf("aneuro_habit_checkins", "aneuro_daily_practice", "aneuro_learning_progress")
        val previousLocalPreferences = preferenceGroups.associateWith { sharedPreferencesToJson(context, it) }
        val previousDataStorePreferences = dataStorePreferencesToJson(context)
        try {
            if (root.has("localPreferences")) {
                val preferences = root.getJSONObject("localPreferences")
                restoreSharedPreferences(context, "aneuro_habit_checkins", preferences.optJSONObject("aneuro_habit_checkins"))
                restoreSharedPreferences(context, "aneuro_daily_practice", preferences.optJSONObject("aneuro_daily_practice"))
                restoreSharedPreferences(context, "aneuro_learning_progress", preferences.optJSONObject("aneuro_learning_progress"))
            }
            root.optJSONObject("dataStorePreferences")?.let { restoreDataStorePreferences(context, it) }

            database.withTransaction {
                database.moodEntryDao().deleteAll()
                database.journalEntryDao().deleteAll()
                database.reflectionSessionDao().deleteAll()
                database.sleepLogDao().deleteAll()
                database.growthGoalDao().deleteAll()
                database.stressCheckInDao().deleteAll()
                database.moodEntryDao().insertAll(moods)
                database.journalEntryDao().insertAll(journals)
                database.reflectionSessionDao().insertAll(reflections)
                database.sleepLogDao().insertAll(sleeps)
                database.growthGoalDao().insertAll(goals)
                database.stressCheckInDao().insertAll(stress)
            }
        } catch (failure: Exception) {
            val rollbackResults = mutableListOf<Boolean>()
            rollbackResults += runCatching { restoreDataStorePreferences(context, previousDataStorePreferences); true }.getOrDefault(false)
            previousLocalPreferences.forEach { (name, values) ->
                rollbackResults += runCatching { restoreSharedPreferences(context, name, values); true }.getOrDefault(false)
            }
            if (rollbackResults.any { !it }) {
                throw IllegalStateException("Restore failed and settings rollback could not be confirmed. Keep this app open and contact support.", failure)
            }
            throw failure
        }
        return moods.size + journals.size + reflections.size + sleeps.size + goals.size + stress.size
    }
}
