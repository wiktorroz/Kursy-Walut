package com.example.myapplication.networking

import android.util.Log
import android.content.Context
import com.example.myapplication.utils.CurrencyUtils
import com.example.myapplication.utils.SettingsViewModel
import com.example.myapplication.views.SettingsView
import com.google.gson.Gson
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import org.json.JSONObject
import java.util.Calendar
import java.util.Date

class ApiConnection {
    companion object {
        private val httpClient = HttpClient()

        suspend fun requestDataObject(baseUrl: String, date: Calendar?): JSONObject {
            var url = baseUrl
            val currency = SettingsViewModel._baseCurrency.value
            url = url.replace("%CURRENCY%", currency)
            if (date != null) {
                val day = date.get(Calendar.DAY_OF_MONTH)
                val month = date.get(Calendar.MONTH) + 1
                val year = date.get(Calendar.YEAR)
                url = url.replace("%DATE%", "$year/$month/$day")
            }
            url = url.replace("%API-KEY%", SettingsViewModel.api_key.value)
            return JSONObject(httpClient.get(url).body() as String)
        }

        suspend fun requestDetailsData(currencyCode: String): JSONObject {
            val url = "https://v6.exchangerate-api.com/v6/%API-KEY%/pair/USD/$currencyCode"
//            return JSONObject(HttpClient().get(url).body() as String)
            return JSONObject("{}")
        }

        suspend fun getCurrentCurrencies(context: Context) {
            if (!InternetConnectionHelper.isConnected.value) {
                Log.w("ApiConnection", "No internet connection, skipping API request")
                return
            }

            if (SettingsViewModel.api_key.value.isBlank()) {
                Log.w("ApiConnection", "API key is not set, skipping API request")
                return
            }

            try {
                val response = requestDataObject(
                    "https://v6.exchangerate-api.com/v6/%API-KEY%/latest/%CURRENCY%",
                    null
                )

                Log.d("ApiConnection", "Received response: $response")
                val conversionRates = response.optJSONObject("conversion_rates")
                if (conversionRates == null) {
                    Log.e("ApiConnection", "Response missing conversion_rates: $response")
                    return
                }
                val map = Gson().fromJson(
                    conversionRates.toString(),
                    HashMap::class.java
                )

                var yesterdaysMap: HashMap<Any, Any>? = null
                try {
                    val yesterdaysResponse = requestDataObject(
                        "https://v6.exchangerate-api.com/v6/%API-KEY%/history/%CURRENCY%/%DATE%",
                        Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) }
                    )
                    val yesterdaysRates = yesterdaysResponse.optJSONObject("conversion_rates")
                    if (yesterdaysRates != null) {
                        yesterdaysMap = Gson().fromJson(
                            yesterdaysRates.toString(),
                            HashMap::class.java
                        )
                    }
                } catch (e: Exception) {
                    Log.w("ApiConnection", "Could not fetch yesterday's rates (may require plan upgrade): ${e.message}")
                }

                val rates = map.mapKeys { it.key as String }.mapValues { v ->
                    val yesterdayRate = yesterdaysMap?.get(v.key) as? Double ?: 0.0
                    CurrencyUtils.CurrencyRate(
                        v.value as Double,
                        (v.value as Double) - yesterdayRate
                    )
                }.toSortedMap()
                CurrencyUtils.updateCurrentRates(rates)

                val sb = StringBuilder()
                //TIMESTAMP
                sb.append("${System.currentTimeMillis()}\n")
                for ((code, rate) in rates) {
                    sb.append(code)
                    sb.append(',')
                    sb.append(rate.rate)
                    sb.append(',')
                    sb.append(rate.difference)
                    sb.append('\n')
                }
                val csv = sb.toString()
                context.openFileOutput("rates.csv", Context.MODE_PRIVATE).use { fos ->
                    fos.write(csv.toByteArray())
                }
                Log.d("ApiConnection", "Saved rates.csv to app internal storage")
            } catch (e: Exception) {
                Log.e("ApiConnection", "Failed to fetch or save currencies: ${e.message}", e)
            }
        }
    }
}