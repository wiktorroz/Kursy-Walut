package com.example.myapplication.networking

import android.util.Log
import android.content.Context
import android.widget.Toast
import com.example.myapplication.utils.CurrencyUtils
import com.example.myapplication.utils.SettingsViewModel
import com.google.gson.Gson
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.plugins.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.InetAddress
import java.util.Calendar

class ApiConnection {
    companion object {
        private val httpClient = HttpClient(OkHttp) {
            install(HttpRequestRetry) {
                retryOnExceptionOrServerErrors(maxRetries = 3)
                exponentialDelay()
            }
            engine {
                config {
                    retryOnConnectionFailure(true)
                }
            }
        }

        suspend fun requestDataObject(baseUrl: String, date: Calendar?, apiKey: String): JSONObject {
            var url = baseUrl
            val currency = SettingsViewModel._baseCurrency.value
            
            url = url.replace("%CURRENCY%", currency)
            if (date != null) {
                val day = date.get(Calendar.DAY_OF_MONTH)
                val month = date.get(Calendar.MONTH) + 1
                val year = date.get(Calendar.YEAR)
                url = url.replace("%DATE%", "$year/$month/$day")
            }
            url = url.replace("%API-KEY%", apiKey)
            
            Log.d("ApiConnection", "Requesting URL: ${url.replace(apiKey, "MASKED_KEY")}")
            
            val responseBody: String = httpClient.get(url).body()
            return JSONObject(responseBody)
        }

        suspend fun getCurrentCurrencies(context: Context) {
            // Pobieramy klucz z Flow lub bezpośrednio z SharedPreferences jako backup
            var apiKey = SettingsViewModel.api_key.value.trim()
            if (apiKey.isBlank()) {
                val sharedPreferences = context.getSharedPreferences("currency_app_prefs", Context.MODE_PRIVATE)
                apiKey = sharedPreferences.getString("api_key", "")?.trim() ?: ""
            }
            
            if (apiKey.isBlank()) {
                Log.w("ApiConnection", "API key is not set, skipping request.")
                return
            }

            try {
                // Test DNS - jeśli to zawiedzie, wiemy że problem jest w telefonie
                withContext(Dispatchers.IO) {
                    try {
                        val address = InetAddress.getByName("v6.exchangerate-api.com")
                        Log.d("ApiConnection", "DNS check OK: ${address.hostAddress}")
                    } catch (e: Exception) {
                        Log.e("ApiConnection", "DNS check FAILED: ${e.message}")
                    }
                }

                val response = requestDataObject(
                    "https://v6.exchangerate-api.com/v6/%API-KEY%/latest/%CURRENCY%",
                    null,
                    apiKey
                )

                if (response.optString("result") == "error") {
                    val errorType = response.optString("error-type")
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "API Error: $errorType", Toast.LENGTH_LONG).show()
                    }
                    return
                }

                val conversionRates = response.optJSONObject("conversion_rates") ?: return
                val map = Gson().fromJson(conversionRates.toString(), HashMap::class.java)

                var yesterdaysMap: HashMap<*, *>? = null
                try {
                    val yesterdaysResponse = requestDataObject(
                        "https://v6.exchangerate-api.com/v6/%API-KEY%/history/%CURRENCY%/%DATE%",
                        Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) },
                        apiKey
                    )
                    
                    if (yesterdaysResponse.optString("result") != "error") {
                        val yesterdaysRates = yesterdaysResponse.optJSONObject("conversion_rates")
                        if (yesterdaysRates != null) {
                            yesterdaysMap = Gson().fromJson(yesterdaysRates.toString(), HashMap::class.java)
                        }
                    }
                } catch (e: Exception) {
                    Log.w("ApiConnection", "Yesterday's rates unavailable.")
                }

                val rates = map.mapKeys { it.key as String }.mapValues { v ->
                    val currentRate = (v.value as? Number)?.toDouble() ?: 0.0
                    val yesterdayRate = (yesterdaysMap?.get(v.key) as? Number)?.toDouble() ?: currentRate
                    CurrencyUtils.CurrencyRate(currentRate, currentRate - yesterdayRate)
                }.toSortedMap()
                
                CurrencyUtils.updateCurrentRates(rates)
                
                withContext(Dispatchers.IO) {
                    val sb = StringBuilder().append("${System.currentTimeMillis()}\n")
                    rates.forEach { (c, r) -> sb.append("$c,${r.rate},${r.difference}\n") }
                    context.openFileOutput("rates.csv", Context.MODE_PRIVATE).use { it.write(sb.toString().toByteArray()) }
                }
                
                InternetConnectionHelper.isConnected.value = true
                Log.d("ApiConnection", "Rates updated successfully.")
                
            } catch (e: Exception) {
                Log.e("ApiConnection", "Fetch error: ${e.message}")
                withContext(Dispatchers.Main) {
                    val msg = if (e.message?.contains("resolve host") == true)
                        "Błąd sieci: DNS nie odpowiada. Spróbuj wyłączyć i włączyć Wi-Fi."
                    else "Błąd: ${e.message}"
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
                if (e.message?.contains("resolve host") == true) {
                    InternetConnectionHelper.isConnected.value = false
                }
            }
        }
    }
}