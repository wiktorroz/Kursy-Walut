package com.example.myapplication.utils

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.collections.emptyMap

class CurrencyUtils {
    data class CurrencyInfo(val name: String, val favourite: Boolean = false)
    data class CurrencyRate(val rate: Double, val difference: Double = 0.0)
    companion object {
        private const val FAVOURITES_FILE = "favourites.csv"
        private const val FAVOURITES_FILE_HEADER = "code"

        val currencyMap = mutableMapOf(
            "AED" to CurrencyInfo("UAE Dirham"),
            "AFN" to CurrencyInfo("Afghan Afghani"),
            "ALL" to CurrencyInfo("Albanian Lek"),
            "AMD" to CurrencyInfo("Armenian Dram"),
            "ANG" to CurrencyInfo("Netherlands Antillian Guilder"),
            "AOA" to CurrencyInfo("Angolan Kwanza"),
            "ARS" to CurrencyInfo("Argentine Peso"),
            "AUD" to CurrencyInfo("Australian Dollar"),
            "AWG" to CurrencyInfo("Aruban Florin"),
            "AZN" to CurrencyInfo("Azerbaijani Manat"),
            "BAM" to CurrencyInfo("Bosnia and Herzegovina Mark"),
            "BBD" to CurrencyInfo("Barbados Dollar"),
            "BDT" to CurrencyInfo("Bangladeshi Taka"),
            "BGN" to CurrencyInfo("Bulgarian Lev"),
            "BHD" to CurrencyInfo("Bahraini Dinar"),
            "BIF" to CurrencyInfo("Burundian Franc"),
            "BMD" to CurrencyInfo("Bermudian Dollar"),
            "BND" to CurrencyInfo("Brunei Dollar"),
            "BOB" to CurrencyInfo("Bolivian Boliviano"),
            "BRL" to CurrencyInfo("Brazilian Real"),
            "BSD" to CurrencyInfo("Bahamian Dollar"),
            "BTN" to CurrencyInfo("Bhutanese Ngultrum"),
            "BWP" to CurrencyInfo("Botswana Pula"),
            "BYN" to CurrencyInfo("Belarusian Ruble"),
            "BZD" to CurrencyInfo("Belize Dollar"),
            "CAD" to CurrencyInfo("Canadian Dollar"),
            "CDF" to CurrencyInfo("Congolese Franc"),
            "CHF" to CurrencyInfo("Swiss Franc"),
            "CLF" to CurrencyInfo("Chilean Unidad de Fomento"),
            "CLP" to CurrencyInfo("Chilean Peso"),
            "CNH" to CurrencyInfo("Offshore Chinese Renminbi"),
            "CNY" to CurrencyInfo("Chinese Renminbi"),
            "COP" to CurrencyInfo("Colombian Peso"),
            "CRC" to CurrencyInfo("Costa Rican Colon"),
            "CUP" to CurrencyInfo("Cuban Peso"),
            "CVE" to CurrencyInfo("Cape Verdean Escudo"),
            "CZK" to CurrencyInfo("Czech Koruna"),
            "DJF" to CurrencyInfo("Djiboutian Franc"),
            "DKK" to CurrencyInfo("Danish Krone"),
            "DOP" to CurrencyInfo("Dominican Peso"),
            "DZD" to CurrencyInfo("Algerian Dinar"),
            "EGP" to CurrencyInfo("Egyptian Pound"),
            "ERN" to CurrencyInfo("Eritrean Nakfa"),
            "ETB" to CurrencyInfo("Ethiopian Birr"),
            "EUR" to CurrencyInfo("Euro"),
            "FJD" to CurrencyInfo("Fiji Dollar"),
            "FKP" to CurrencyInfo("Falkland Islands Pound"),
            "FOK" to CurrencyInfo("Faroese Króna"),
            "GBP" to CurrencyInfo("Pound Sterling"),
            "GEL" to CurrencyInfo("Georgian Lari"),
            "GGP" to CurrencyInfo("Guernsey Pound"),
            "GHS" to CurrencyInfo("Ghanaian Cedi"),
            "GIP" to CurrencyInfo("Gibraltar Pound"),
            "GMD" to CurrencyInfo("Gambian Dalasi"),
            "GNF" to CurrencyInfo("Guinean Franc"),
            "GTQ" to CurrencyInfo("Guatemalan Quetzal"),
            "GYD" to CurrencyInfo("Guyanese Dollar"),
            "HKD" to CurrencyInfo("Hong Kong Dollar"),
            "HNL" to CurrencyInfo("Honduran Lempira"),
            "HRK" to CurrencyInfo("Croatian Kuna"),
            "HTG" to CurrencyInfo("Haitian Gourde"),
            "HUF" to CurrencyInfo("Hungarian Forint"),
            "IDR" to CurrencyInfo("Indonesian Rupiah"),
            "ILS" to CurrencyInfo("Israeli New Shekel"),
            "IMP" to CurrencyInfo("Manx Pound"),
            "INR" to CurrencyInfo("Indian Rupee"),
            "IQD" to CurrencyInfo("Iraqi Dinar"),
            "ISK" to CurrencyInfo("Icelandic Króna"),
            "JEP" to CurrencyInfo("Jersey Pound"),
            "JMD" to CurrencyInfo("Jamaican Dollar"),
            "JOD" to CurrencyInfo("Jordanian Dinar"),
            "JPY" to CurrencyInfo("Japanese Yen"),
            "KES" to CurrencyInfo("Kenyan Shilling"),
            "KGS" to CurrencyInfo("Kyrgyzstani Som"),
            "KHR" to CurrencyInfo("Cambodian Riel"),
            "KID" to CurrencyInfo("Kiribati Dollar"),
            "KMF" to CurrencyInfo("Comorian Franc"),
            "KRW" to CurrencyInfo("South Korean Won"),
            "KWD" to CurrencyInfo("Kuwaiti Dinar"),
            "KYD" to CurrencyInfo("Cayman Islands Dollar"),
            "KZT" to CurrencyInfo("Kazakhstani Tenge"),
            "LAK" to CurrencyInfo("Lao Kip"),
            "LBP" to CurrencyInfo("Lebanese Pound"),
            "LKR" to CurrencyInfo("Sri Lanka Rupee"),
            "LRD" to CurrencyInfo("Liberian Dollar"),
            "LSL" to CurrencyInfo("Lesotho Loti"),
            "LYD" to CurrencyInfo("Libyan Dinar"),
            "MAD" to CurrencyInfo("Moroccan Dirham"),
            "MDL" to CurrencyInfo("Moldovan Leu"),
            "MGA" to CurrencyInfo("Malagasy Ariary"),
            "MKD" to CurrencyInfo("Macedonian Denar"),
            "MMK" to CurrencyInfo("Burmese Kyat"),
            "MNT" to CurrencyInfo("Mongolian Tögrög"),
            "MOP" to CurrencyInfo("Macanese Pataca"),
            "MRU" to CurrencyInfo("Mauritanian Ouguiya"),
            "MUR" to CurrencyInfo("Mauritian Rupee"),
            "MVR" to CurrencyInfo("Maldivian Rufiyaa"),
            "MWK" to CurrencyInfo("Malawian Kwacha"),
            "MXN" to CurrencyInfo("Mexican Peso"),
            "MYR" to CurrencyInfo("Malaysian Ringgit"),
            "MZN" to CurrencyInfo("Mozambican Metical"),
            "NAD" to CurrencyInfo("Namibian Dollar"),
            "NGN" to CurrencyInfo("Nigerian Naira"),
            "NIO" to CurrencyInfo("Nicaraguan Córdoba"),
            "NOK" to CurrencyInfo("Norwegian Krone"),
            "NPR" to CurrencyInfo("Nepalese Rupee"),
            "NZD" to CurrencyInfo("New Zealand Dollar"),
            "OMR" to CurrencyInfo("Omani Rial"),
            "PAB" to CurrencyInfo("Panamanian Balboa"),
            "PEN" to CurrencyInfo("Peruvian Sol"),
            "PGK" to CurrencyInfo("Papua New Guinean Kina"),
            "PHP" to CurrencyInfo("Philippine Peso"),
            "PKR" to CurrencyInfo("Pakistani Rupee"),
            "PLN" to CurrencyInfo("Polish Złoty"),
            "PYG" to CurrencyInfo("Paraguayan Guaraní"),
            "QAR" to CurrencyInfo("Qatari Riyal"),
            "RON" to CurrencyInfo("Romanian Leu"),
            "RSD" to CurrencyInfo("Serbian Dinar"),
            "RUB" to CurrencyInfo("Russian Ruble"),
            "RWF" to CurrencyInfo("Rwandan Franc"),
            "SAR" to CurrencyInfo("Saudi Riyal"),
            "SBD" to CurrencyInfo("Solomon Islands Dollar"),
            "SCR" to CurrencyInfo("Seychellois Rupee"),
            "SDG" to CurrencyInfo("Sudanese Pound"),
            "SEK" to CurrencyInfo("Swedish Krona"),
            "SGD" to CurrencyInfo("Singapore Dollar"),
            "SHP" to CurrencyInfo("Saint Helena Pound"),
            "SLE" to CurrencyInfo("Sierra Leonean Leone"),
            "SOS" to CurrencyInfo("Somali Shilling"),
            "SRD" to CurrencyInfo("Surinamese Dollar"),
            "SSP" to CurrencyInfo("South Sudanese Pound"),
            "STN" to CurrencyInfo("São Tomé and Príncipe Dobra"),
            "SYP" to CurrencyInfo("Syrian Pound"),
            "SZL" to CurrencyInfo("Eswatini Lilangeni"),
            "THB" to CurrencyInfo("Thai Baht"),
            "TJS" to CurrencyInfo("Tajikistani Somoni"),
            "TMT" to CurrencyInfo("Turkmenistan Manat"),
            "TND" to CurrencyInfo("Tunisian Dinar"),
            "TOP" to CurrencyInfo("Tongan Paʻanga"),
            "TRY" to CurrencyInfo("Turkish Lira"),
            "TTD" to CurrencyInfo("Trinidad and Tobago Dollar"),
            "TVD" to CurrencyInfo("Tuvaluan Dollar"),
            "TWD" to CurrencyInfo("New Taiwan Dollar"),
            "TZS" to CurrencyInfo("Tanzanian Shilling"),
            "UAH" to CurrencyInfo("Ukrainian Hryvnia"),
            "UGX" to CurrencyInfo("Ugandan Shilling"),
            "USD" to CurrencyInfo("United States Dollar"),
            "UYU" to CurrencyInfo("Uruguayan Peso"),
            "UZS" to CurrencyInfo("Uzbekistani So'm"),
            "VES" to CurrencyInfo("Venezuelan Bolívar Soberano"),
            "VND" to CurrencyInfo("Vietnamese Đồng"),
            "VUV" to CurrencyInfo("Vanuatu Vatu"),
            "WST" to CurrencyInfo("Samoan Tālā"),
            "XAF" to CurrencyInfo("Central African CFA Franc"),
            "XCD" to CurrencyInfo("East Caribbean Dollar"),
            "XDR" to CurrencyInfo("Special Drawing Rights"),
            "XOF" to CurrencyInfo("West African CFA franc"),
            "XPF" to CurrencyInfo("CFP Franc"),
            "YER" to CurrencyInfo("Yemeni Rial"),
            "ZAR" to CurrencyInfo("South African Rand"),
            "ZMW" to CurrencyInfo("Zambian Kwacha"),
            "ZWL" to CurrencyInfo("Zimbabwean Dollar")
        )
        var lastUpdateTimestamp: Long = 0L
        var currentRates = MutableStateFlow(emptyMap<String, CurrencyRate>())
        private var applicationContext: Context? = null

        fun updateCurrentRates(newRates: Map<String, CurrencyRate>) {
            currentRates.value = newRates
            lastUpdateTimestamp = System.currentTimeMillis()

            Log.d("CurrencyUtils", "Updated current rates at $lastUpdateTimestamp")
        }

        fun loadSavedRates(context: Context) {
            try {
                val text = context.openFileInput("rates.csv").bufferedReader().use { it.readText() }
                val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
                if (lines.isEmpty()) {
                    Log.d("CurrencyUtils", "rates.csv is empty")
                    return
                }
                //TIMESTAMP
                lastUpdateTimestamp = lines.first().toLongOrNull() ?: 0L
                val dataLines = lines.drop(1)
                val parsed = mutableMapOf<String, CurrencyRate>()
                for (line in dataLines) {
                    val parts = line.split(',', limit = 3).map { it.trim() }
                    if (parts.size < 3) continue
                    val code = parts[0]
                    val rate = parts[1].toDoubleOrNull() ?: continue
                    val diff = parts[2].toDoubleOrNull() ?: 0.0
                    parsed[code] = CurrencyRate(rate, diff)
                }
                if (parsed.isNotEmpty()) {
                    updateCurrentRates(parsed.toSortedMap())
                    Log.d("CurrencyUtils", "Loaded saved rates from rates.csv")
                }
                else {
                    Log.d("CurrencyUtils", "No valid entries found in rates.csv")
                }
            } catch (e: Exception) {
                Log.d(
                    "CurrencyUtils",
                    "No saved rates to load or failed to parse rates.csv: ${e.message}"
                )
            }
        }

        fun loadSavedFavourites(context: Context) {
            applicationContext = context.applicationContext
            val savedCodes = loadFavouriteCodesFromCsv(context)
                ?: emptySet()

            val normalizedCodes = savedCodes.filterTo(linkedSetOf()) { currencyMap.containsKey(it) }

            currencyMap.keys.toList().forEach { currencyCode ->
                val info = currencyMap[currencyCode] ?: return@forEach
                val isFavourite = currencyCode in normalizedCodes
                if (info.favourite != isFavourite) {
                    currencyMap[currencyCode] = info.copy(favourite = isFavourite)
                }
            }

            _favouriteCodes.value = normalizedCodes
            Log.d("CurrencyUtils", "Loaded ${savedCodes.size} favourite currencies")
        }

        private fun saveFavourite() {
            val context = applicationContext ?: return
            try {
                context.openFileOutput(FAVOURITES_FILE, Context.MODE_PRIVATE).bufferedWriter()
                    .use { writer ->
                        writer.appendLine(FAVOURITES_FILE_HEADER)
                        _favouriteCodes.value.sorted().forEach { code ->
                            writer.appendLine(code)
                        }
                    }
                Log.d(
                    "CurrencyUtils",
                    "Saved ${_favouriteCodes.value.size} favourite currencies to $FAVOURITES_FILE"
                )
            } catch (e: Exception) {
                Log.d(
                    "CurrencyUtils",
                    "Failed to save favourites to $FAVOURITES_FILE: ${e.message}"
                )
            }
        }


        private fun loadFavouriteCodesFromCsv(context: Context): Set<String>? {
            return try {
                val text =
                    context.openFileInput(FAVOURITES_FILE).bufferedReader().use { it.readText() }
                val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
                if (lines.isEmpty()) { emptySet() }
                else {
                    val dataLines =
                        if (lines.first().equals(FAVOURITES_FILE_HEADER, ignoreCase = true)) {
                            lines.drop(1)
                        }
                        else {
                            lines
                        }
                    dataLines.filterTo(linkedSetOf()) { currencyMap.containsKey(it) }
                }
            } catch (e: Exception) {
                Log.d(
                    "CurrencyUtils",
                    "No saved favourites to load from CSV or failed to parse: ${e.message}"
                )
                null
            }
        }

        private val _favouriteCodes = MutableStateFlow(
            currencyMap.filterValues { it.favourite }.keys
        )
        val favouriteCodes: StateFlow<Set<String>> = _favouriteCodes

        fun toggleFavourite(currencyCode: String) {
            val info = currencyMap[currencyCode] ?: return
            val newFavouriteValue = !info.favourite
            currencyMap[currencyCode] = info.copy(favourite = newFavouriteValue)
            _favouriteCodes.value = if (newFavouriteValue) {
                _favouriteCodes.value + currencyCode
            }
            else {
                _favouriteCodes.value - currencyCode
            }
            saveFavourite()
            Log.d("CurrencyUtils", "Toggled favourite for $currencyCode: now $newFavouriteValue")
        }

        fun getCurrencyInfo(currencyCode: String): CurrencyInfo? = currencyMap[currencyCode]

        fun getCurrencyRate(currencyCode: String): CurrencyRate? = currentRates.value[currencyCode]

    }
}
