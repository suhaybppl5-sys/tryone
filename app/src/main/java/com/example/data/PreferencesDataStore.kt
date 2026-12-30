package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppPreferences
import com.example.domain.AutoLockTimeout
import com.example.domain.DayTrackerStyle
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.AppAccentColor
import com.example.ui.theme.AppFontFamily
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import android.util.Base64

private val Context.tryOneDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tryone_preferences"
)

object PinHasher {
    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$pin".toByteArray(Charsets.UTF_8)
        val hashed = digest.digest(input)
        return Base64.encodeToString(hashed, Base64.NO_WRAP)
    }

    fun verify(pin: String, salt: String, expectedHash: String): Boolean {
        val computed = hashPin(pin, salt)
        return MessageDigest.isEqual(
            computed.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }
}

class PreferencesDataStore(private val context: Context) {

    private object Keys {
        val TRACKER_STYLE = stringPreferencesKey("tracker_style")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val LANGUAGE = stringPreferencesKey("language")
        val USER_NAME = stringPreferencesKey("user_name")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val AUTO_LOCK_TIMEOUT = stringPreferencesKey("auto_lock_timeout")
    }

    val preferences: Flow<AppPreferences> = context.tryOneDataStore.data.map { prefs ->
        AppPreferences(
            trackerStyle = DayTrackerStyle.fromKey(prefs[Keys.TRACKER_STYLE]),
            fontFamily = AppFontFamily.fromKey(prefs[Keys.FONT_FAMILY]),
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.3f),
            themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            accentColor = AppAccentColor.fromKey(prefs[Keys.ACCENT_COLOR]),
            language = AppLanguage.fromKey(prefs[Keys.LANGUAGE] ?: AppLanguage.SOMALI.key),
            userName = prefs[Keys.USER_NAME].orEmpty(),
            pinHash = prefs[Keys.PIN_HASH],
            pinSalt = prefs[Keys.PIN_SALT],
            autoLockTimeout = AutoLockTimeout.fromKey(prefs[Keys.AUTO_LOCK_TIMEOUT])
        )
    }

    suspend fun setTrackerStyle(style: DayTrackerStyle) {
        context.tryOneDataStore.edit { it[Keys.TRACKER_STYLE] = style.key }
    }

    suspend fun setFontFamily(fontFamily: AppFontFamily) {
        context.tryOneDataStore.edit { it[Keys.FONT_FAMILY] = fontFamily.key }
    }

    suspend fun setFontScale(scale: Float) {
        context.tryOneDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.3f) }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.tryOneDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setAccentColor(accent: AppAccentColor) {
        context.tryOneDataStore.edit { it[Keys.ACCENT_COLOR] = accent.key }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.tryOneDataStore.edit { it[Keys.LANGUAGE] = language.key }
    }

    suspend fun setUserName(name: String) {
        context.tryOneDataStore.edit { it[Keys.USER_NAME] = name.trim() }
    }

    suspend fun setPin(pin: String) {
        val salt = PinHasher.generateSalt()
        val hash = PinHasher.hashPin(pin, salt)
        context.tryOneDataStore.edit {
            it[Keys.PIN_SALT] = salt
            it[Keys.PIN_HASH] = hash
            if (it[Keys.AUTO_LOCK_TIMEOUT] == null || it[Keys.AUTO_LOCK_TIMEOUT] == AutoLockTimeout.OFF.key) {
                it[Keys.AUTO_LOCK_TIMEOUT] = AutoLockTimeout.ONE_MIN.key
            }
        }
    }

    suspend fun clearPin() {
        context.tryOneDataStore.edit {
            it.remove(Keys.PIN_SALT)
            it.remove(Keys.PIN_HASH)
            it[Keys.AUTO_LOCK_TIMEOUT] = AutoLockTimeout.OFF.key
        }
    }

    suspend fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        context.tryOneDataStore.edit { it[Keys.AUTO_LOCK_TIMEOUT] = timeout.key }
    }

    suspend fun resetAppearance() {
        context.tryOneDataStore.edit {
            it[Keys.TRACKER_STYLE] = DayTrackerStyle.RING.key
            it[Keys.FONT_FAMILY] = AppFontFamily.POPPINS.key
            it[Keys.FONT_SCALE] = 1.0f
            it[Keys.THEME_MODE] = AppThemeMode.LIGHT.key
            it[Keys.ACCENT_COLOR] = AppAccentColor.PINK.key
        }
    }
}
