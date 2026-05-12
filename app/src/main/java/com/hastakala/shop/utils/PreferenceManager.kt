package com.hastakala.shop.utils

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("hastakala_prefs", Context.MODE_PRIVATE)

    private val _showProfit = MutableStateFlow(prefs.getBoolean(KEY_SHOW_PROFIT, true))
    val showProfit: StateFlow<Boolean> = _showProfit

    private val _showIncomeAmount = MutableStateFlow(prefs.getBoolean(KEY_SHOW_INCOME, false))
    val showIncomeAmount: StateFlow<Boolean> = _showIncomeAmount

    private val _showTodayIncome = MutableStateFlow(prefs.getBoolean(KEY_SHOW_TODAY_INCOME, false))
    val showTodayIncome: StateFlow<Boolean> = _showTodayIncome

    private val _showWeeklyIncome = MutableStateFlow(prefs.getBoolean(KEY_SHOW_WEEKLY_INCOME, false))
    val showWeeklyIncome: StateFlow<Boolean> = _showWeeklyIncome

    private val _showNetProfit = MutableStateFlow(prefs.getBoolean(KEY_SHOW_NET_PROFIT, false))
    val showNetProfit: StateFlow<Boolean> = _showNetProfit
    
    private val _isBiometricEnabled = MutableStateFlow(prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false))
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled

    private val _themeMode = MutableStateFlow(prefs.getInt(KEY_THEME_MODE, 0)) // 0: System, 1: Light, 2: Dark
    val themeMode: StateFlow<Int> = _themeMode

    private val _language = MutableStateFlow(prefs.getString(KEY_LANGUAGE, "en") ?: "en")
    val language: StateFlow<String> = _language

    fun setShowProfit(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_PROFIT, show).apply()
        _showProfit.value = show
    }

    fun setShowIncomeAmount(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_INCOME, show).apply()
        _showIncomeAmount.value = show
    }

    fun setShowTodayIncome(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_TODAY_INCOME, show).apply()
        _showTodayIncome.value = show
    }

    fun setShowWeeklyIncome(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_WEEKLY_INCOME, show).apply()
        _showWeeklyIncome.value = show
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
        _isBiometricEnabled.value = enabled
    }

    fun setShowNetProfit(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_NET_PROFIT, show).apply()
        _showNetProfit.value = show
    }

    fun setThemeMode(mode: Int) {
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply()
        _themeMode.value = mode
    }

    fun setLanguage(lang: String) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
        _language.value = lang
    }

    companion object {
        private const val KEY_SHOW_PROFIT = "show_profit"
        private const val KEY_SHOW_INCOME = "show_income"
        private const val KEY_SHOW_TODAY_INCOME = "show_today_income"
        private const val KEY_SHOW_WEEKLY_INCOME = "show_weekly_income"
        private const val KEY_SHOW_NET_PROFIT = "show_net_profit"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LANGUAGE = "language"
        
        @Volatile
        private var INSTANCE: PreferenceManager? = null

        fun getInstance(context: Context): PreferenceManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PreferenceManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
