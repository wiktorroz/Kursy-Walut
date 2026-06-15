package com.example.myapplication.utils

import android.app.Application
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.networking.ApiConnection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        var _baseCurrency = MutableStateFlow("USD")
        var api_key = MutableStateFlow("")
    }

    private val sharedPreferences =
        application.getSharedPreferences("currency_app_prefs", Context.MODE_PRIVATE)


    private val _refreshInterval = MutableStateFlow(900000L)
    val refreshInterval = _refreshInterval.asStateFlow()

    val baseCurrency = _baseCurrency.asStateFlow()


    init {
        _refreshInterval.value = sharedPreferences.getLong("refresh_interval", 900000L)
        _baseCurrency.value = sharedPreferences.getString("base_currency", "USD") ?: "USD"
        api_key.value = sharedPreferences.getString("api_key", "") ?: ""
    }

    fun setRefreshInterval(interval: Long) {
        viewModelScope.launch {
            sharedPreferences.edit().putLong("refresh_interval", interval).apply()
            _refreshInterval.value = interval
            Log.d("SettingsViewModel", "Refresh interval updated to $interval ms")
        }
    }

    fun setBaseCurrency(currency: String) {
        viewModelScope.launch {
            sharedPreferences.edit().putString("base_currency", currency).apply()
            _baseCurrency.value = currency
            Log.d("SettingsViewModel", "Base currency updated to $currency")
            Toast.makeText(
                getApplication(),
                "Zmiana waluty zostanie wyświetlona po aktualizacji",
                Toast.LENGTH_SHORT
            ).show()
            ApiConnection.getCurrentCurrencies(getApplication())
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            ApiConnection.getCurrentCurrencies(getApplication())
        }
    }

    fun setApiKey(key: String) {
        viewModelScope.launch {
            // Używamy commit(), aby mieć pewność, że dane są na dysku przed wywołaniem API
            val success = sharedPreferences.edit().putString("api_key", key).commit()
            if (success) {
                api_key.value = key
                Log.d("SettingsViewModel", "API key updated and committed")
                Toast.makeText(getApplication(), "Klucz API został zaktualizowany", Toast.LENGTH_SHORT)
                    .show()
                ApiConnection.getCurrentCurrencies(getApplication())
            } else {
                Log.e("SettingsViewModel", "Failed to commit API key to SharedPreferences")
            }
        }
    }
}