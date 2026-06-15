package com.example.myapplication.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.networking.ApiConnection
import com.example.myapplication.utils.CurrencyUtils
import com.example.myapplication.utils.SettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun SettingsView(modifier: Modifier = Modifier, settingsViewModel: SettingsViewModel) {
    val refreshInterval by settingsViewModel.refreshInterval.collectAsState()
    val baseCurrency by settingsViewModel.baseCurrency.collectAsState()
    var showIntervalDialog by remember { mutableStateOf(false) }
    var showBaseCurrencyDialog by remember { mutableStateOf(false) }
    var showApiKeyDialog by remember { mutableStateOf(false) }

    val intervalOptions = mapOf(
        1000L to "1 sekunda",
        5000L to "5 sekund",
        10000L to "10 sekund",
        900000L to "15 minut",
        1800000L to "30 minut",
        3600000L to "1 godzina",
        -1L to "Nigdy"
    )

    if (showIntervalDialog) {
        AlertDialog(
            onDismissRequest = { showIntervalDialog = false },
            title = { Text("Wybierz interwał odświeżania") },
            text = {
                Column {
                    intervalOptions.forEach { (value, text) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    settingsViewModel.setRefreshInterval(value)
                                    showIntervalDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (refreshInterval == value),
                                onClick = {
                                    settingsViewModel.setRefreshInterval(value)
                                    showIntervalDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(text)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIntervalDialog = false }) {
                    Text("Anuluj")
                }
            }
        )
    }
    if (showBaseCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showBaseCurrencyDialog = false },
            title = { Text("Wybierz podstawową walutę") },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 300.dp)
                ) {
                    items(
                        CurrencyUtils.currencyMap.toList().sortedBy { it.first }) { (key, value) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    settingsViewModel.setBaseCurrency(key)
                                    showBaseCurrencyDialog = false
                                }
                                .padding(vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (baseCurrency == key),
                                onClick = {
                                    settingsViewModel.setBaseCurrency(key)
                                    showBaseCurrencyDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("$key - ${value.name}")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBaseCurrencyDialog = false }) {
                    Text("Anuluj")
                }
            }
        )
    }
    if (showApiKeyDialog) {
        var text by remember{ mutableStateOf(SettingsViewModel.api_key.value)}
        AlertDialog(
            onDismissRequest = { showApiKeyDialog = false },
            title = { Text("Podaj klucz api") },
            text = {
                Column {
                    Text("Aby korzystać z aplikacji, musisz podać klucz API z serwisu ExchangeRate-API. Możesz go uzyskać za darmo na stronie https://www.exchangerate-api.com/.")
                    Spacer(Modifier.height(8.dp))
                    Text("Wprowadź swój klucz API poniżej:")
                    Spacer(Modifier.height(8.dp))
                    TextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text("Twój klucz API") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    settingsViewModel.setApiKey(text)
                    showApiKeyDialog = false
                }) {
                    Text("Zapisz")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApiKeyDialog = false }) {
                    Text("Anuluj")
                }
            }
        )
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Ustawienia",
            style = MaterialTheme.typography.headlineMedium
        )
        SettingItem(
            title = "Interwał automatycznego odświeżania",
            subtitle = intervalOptions[refreshInterval] ?: "Niestandardowy",
            onClick = { showIntervalDialog = true }
        )
        SettingItem(
            title = "Waluta bazowa",
            subtitle = "${settingsViewModel.baseCurrency.collectAsState().value} - ${
                CurrencyUtils.getCurrencyInfo(
                    settingsViewModel.baseCurrency.value
                )?.name ?: "Nieznana waluta"
            }",
            onClick = { showBaseCurrencyDialog = true }
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Odśwież dane teraz",
                style = MaterialTheme.typography.bodyLarge,
            )
            Button(
                onClick = {
                    settingsViewModel.refreshData()
                },
                modifier = Modifier
                    .padding(start = 8.dp)
                    .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small)

            ) {
                Text("Odśwież")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { showApiKeyDialog = true })
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Text(text = "Zmień klucz API", style = MaterialTheme.typography.bodyLarge)
        }
    }

}

@Composable
fun SettingItem(title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
