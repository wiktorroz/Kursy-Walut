package com.example.myapplication.views

import android.icu.util.Calendar
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.networking.ApiConnection
import com.example.myapplication.utils.CurrencyUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun CurrencyDetailsView(
    currencyCode: String,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {}
) {
    val info = CurrencyUtils.getCurrencyInfo(currencyCode)
    val currencyRate = CurrencyUtils.getCurrencyRate(currencyCode)
    val isLoading = remember { mutableStateOf(true) }
    val errorMessage = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currencyCode) {
        try {
            isLoading.value = true
            errorMessage.value = null
//            withContext(Dispatchers.Default) {
//                ApiConnection.requestDetailsData(currencyCode)
//            }
            isLoading.value = false
        } catch (e: Exception) {
            errorMessage.value = e.message ?: "Nieznany błąd"
            isLoading.value = false
        }
    }

    Surface(modifier = modifier.fillMaxWidth(), tonalElevation = 8.dp) {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = currencyCode, style = MaterialTheme.typography.headlineSmall)
            Text(text = info?.name ?: "Brak informacji", style = MaterialTheme.typography.bodyLarge)

            if (isLoading.value) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Pobieranie danych...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            else if (errorMessage.value != null) {
                Text(
                    text = "Błąd: ${errorMessage.value}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            else {
                Text(text = "Dzisiejszy kurs: ${String.format(Locale.ENGLISH, "%.4f", currencyRate?.rate)}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Wczorajszy kurs: ${String.format(Locale.ENGLISH, "%.4f", currencyRate?.rate?.plus(currencyRate.difference))}", style = MaterialTheme.typography.bodyMedium)
                val cal = Calendar.getInstance()
                cal.timeInMillis = CurrencyUtils.lastUpdateTimestamp
                Text(text = "Data ostatniej aktualizacji: ${cal.time}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text(text = "Żródło: ExchangeRate-API", style = MaterialTheme.typography.bodySmall)

            }

            Button(onClick = onClose) {
                Text("Zamknij")
            }
        }
    }
}