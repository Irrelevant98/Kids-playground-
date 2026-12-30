package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.playgroundDataStore by preferencesDataStore(name = "playground_prefs")

data class PlaygroundPrefs(
    val nickname: String = "Alex",
    val avatarColorHex: Long = 0xFF3762FE,
    val avatarShape: String = "ROUNDED", // "CIRCLE", "ROUNDED", "HEX"
    val avatarIcon: String = "rocket",
    val avatarBadge: String = "Explorer",
    val themeId: AppThemeId = AppThemeId.ELECTRIC_SKY,
    val friendsEnabled: Boolean = true,
    val sharingAllowed: Boolean = true,
    val autoShareDisabledLock: Boolean = true,
    val dailyLimitMinutes: Int = 60, // 0 = no limit
    val minutesUsedToday: Int = 0,
    val lastUsageDay: String = currentDayKey(),
    val pinHash: String = sha256("1234"),
    val isDefaultPin: Boolean = true,
    val totalListeningSeconds: Long = 0L,
)

private fun currentDayKey(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun sha256(value: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}

class UserPrefsStore(private val context: Context) {
    private object Keys {
        val NICKNAME = stringPreferencesKey("nickname")
        val AVATAR_COLOR = longPreferencesKey("avatar_color")
        val AVATAR_SHAPE = stringPreferencesKey("avatar_shape")
        val AVATAR_ICON = stringPreferencesKey("avatar_icon")
        val AVATAR_BADGE = stringPreferencesKey("avatar_badge")
        val THEME_ID = stringPreferencesKey("theme_id")
        val FRIENDS_ENABLED = booleanPreferencesKey("friends_enabled")
        val SHARING_ALLOWED = booleanPreferencesKey("sharing_allowed")
        val DAILY_LIMIT_MINS = intPreferencesKey("daily_limit_mins")
        val MINUTES_USED = intPreferencesKey("minutes_used_today")
        val LAST_DAY = stringPreferencesKey("last_usage_day")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val IS_DEFAULT_PIN = booleanPreferencesKey("is_default_pin")
        val LISTENING_SECS = longPreferencesKey("listening_secs")
    }

    val prefs: Flow<PlaygroundPrefs> = context.playgroundDataStore.data.map { p ->
        val today = currentDayKey()
        val storedDay = p[Keys.LAST_DAY] ?: today
        val used = if (storedDay == today) (p[Keys.MINUTES_USED] ?: 0) else 0
        PlaygroundPrefs(
            nickname = p[Keys.NICKNAME] ?: "Alex",
            avatarColorHex = p[Keys.AVATAR_COLOR] ?: 0xFF3762FE,
            avatarShape = p[Keys.AVATAR_SHAPE] ?: "ROUNDED",
            avatarIcon = p[Keys.AVATAR_ICON] ?: "rocket",
            avatarBadge = p[Keys.AVATAR_BADGE] ?: "Explorer",
            themeId = AppThemeId.fromName(p[Keys.THEME_ID]),
            friendsEnabled = p[Keys.FRIENDS_ENABLED] ?: true,
            sharingAllowed = p[Keys.SHARING_ALLOWED] ?: true,
            dailyLimitMinutes = p[Keys.DAILY_LIMIT_MINS] ?: 60,
            minutesUsedToday = used,
            lastUsageDay = today,
            pinHash = p[Keys.PIN_HASH] ?: sha256("1234"),
            isDefaultPin = p[Keys.IS_DEFAULT_PIN] ?: true,
            totalListeningSeconds = p[Keys.LISTENING_SECS] ?: 0L,
        )
    }

    suspend fun updateProfile(
        nickname: String,
        colorHex: Long,
        shape: String,
        icon: String,
        badge: String,
    ) {
        context.playgroundDataStore.edit { p ->
            p[Keys.NICKNAME] = nickname.trim().ifEmpty { "Explorer" }.take(18)
            p[Keys.AVATAR_COLOR] = colorHex
            p[Keys.AVATAR_SHAPE] = shape
            p[Keys.AVATAR_ICON] = icon
            p[Keys.AVATAR_BADGE] = badge
        }
    }

    suspend fun setTheme(themeId: AppThemeId) {
        context.playgroundDataStore.edit { it[Keys.THEME_ID] = themeId.name }
    }

    suspend fun setFriendsEnabled(enabled: Boolean) {
        context.playgroundDataStore.edit { it[Keys.FRIENDS_ENABLED] = enabled }
    }

    suspend fun setSharingAllowed(allowed: Boolean) {
        context.playgroundDataStore.edit { it[Keys.SHARING_ALLOWED] = allowed }
    }

    suspend fun setDailyLimit(minutes: Int) {
        context.playgroundDataStore.edit { it[Keys.DAILY_LIMIT_MINS] = minutes.coerceIn(0, 240) }
    }

    suspend fun incrementUsageMinute() {
        val today = currentDayKey()
        context.playgroundDataStore.edit { p ->
            val storedDay = p[Keys.LAST_DAY] ?: today
            val current = if (storedDay == today) (p[Keys.MINUTES_USED] ?: 0) else 0
            p[Keys.LAST_DAY] = today
            p[Keys.MINUTES_USED] = current + 1
        }
    }

    suspend fun resetUsageToday() {
        context.playgroundDataStore.edit { p ->
            p[Keys.LAST_DAY] = currentDayKey()
            p[Keys.MINUTES_USED] = 0
        }
    }

    suspend fun setPin(newPin: String) {
        context.playgroundDataStore.edit { p ->
            p[Keys.PIN_HASH] = sha256(newPin)
            p[Keys.IS_DEFAULT_PIN] = false
        }
    }

    suspend fun addListeningSeconds(seconds: Long) {
        context.playgroundDataStore.edit { p ->
            p[Keys.LISTENING_SECS] = (p[Keys.LISTENING_SECS] ?: 0L) + seconds
        }
    }
}
