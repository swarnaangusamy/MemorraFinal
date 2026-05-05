package com.memorra.app.data.service

import android.content.SharedPreferences
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class PinManager @Inject constructor(
    @Named("encrypted") private val prefs: SharedPreferences
) {
    companion object {
        private const val KEY_PIN = "user_pin"
        private const val KEY_PIN_SET = "pin_is_set"
    }

    fun isPinSet(): Boolean {
        return prefs.getBoolean(KEY_PIN_SET, false)
    }

    fun setPin(pin: String): Boolean {
        return try {
            prefs.edit()
                .putString(KEY_PIN, pin)
                .putBoolean(KEY_PIN_SET, true)
                .apply()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun validatePin(pin: String): Boolean {
        val storedPin = prefs.getString(KEY_PIN, null)
        return storedPin == pin
    }

    fun changePin(oldPin: String, newPin: String): Boolean {
        if (!validatePin(oldPin)) return false
        return setPin(newPin)
    }

    fun resetPin() {
        prefs.edit()
            .remove(KEY_PIN)
            .putBoolean(KEY_PIN_SET, false)
            .apply()
    }
}
