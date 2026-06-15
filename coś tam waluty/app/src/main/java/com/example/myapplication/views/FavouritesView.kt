package com.example.myapplication.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.networking.ApiConnection
import com.example.myapplication.networking.InternetConnectionHelper
import com.example.myapplication.utils.CurrencyUtils
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun FavouritesView(modifier: Modifier = Modifier, onCurrencyClick: (String) -> Unit = {}) {
    val rates by CurrencyUtils.currentRates.collectAsState()
    val favouriteCodes by CurrencyUtils.favouriteCodes.collectAsState()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isRefreshing = remember { mutableStateOf(false) }

    val refreshState = rememberPullRefreshState(
        isRefreshing.value, onRefresh =
            {
                coroutineScope.launch {
                    isRefreshing.value = true
                    try {
                        ApiConnection.getCurrentCurrencies(context)
                    } finally {
                        isRefreshing.value = false
                    }
                }
            }
    )

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = if (favouriteCodes.size == 0) Arrangement.Center else Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {
        val listState = rememberLazyListState()
        val baseList = remember(rates, favouriteCodes) {
            rates.entries.toList().filter { it.key in favouriteCodes }.sortedBy { it.key }
        }

        var text by rememberSaveable { mutableStateOf("") }
        var filterQuery by remember { mutableStateOf("") }

        LaunchedEffect(Unit) {
            snapshotFlow { text }
                .debounce(300)
                .collectLatest { filterQuery = it }
        }

        val ratesList = remember(baseList, filterQuery) {
            if (filterQuery.isBlank()) baseList else baseList.filter {
                it.key.contains(
                    filterQuery,
                    ignoreCase = true
                )
            }
        }

        if (ratesList.isEmpty() && text.isBlank()) {
            Column(
                Modifier
                    .pullRefresh(refreshState)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_favorite),
                    contentDescription = "No favourites",
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = "Ulubione waluty",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Tutaj pojawia się lista ulubionych walut. Kliknij dwukrotnie na walutę, aby dodać ją do ulubionych.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                )
            }
        } else {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Wyszukaj walutę") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
            )
            Box(
                Modifier
                    .pullRefresh(refreshState)
                    .fillMaxSize()
            ) {
                LazyColumn(state = listState) {
                    items(items = ratesList, key = { it.key }) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp, horizontal = 4.dp)
                                .border(
                                    2.dp,
                                    MaterialTheme.colorScheme.error,
                                    MaterialTheme.shapes.small
                                )
                                .padding(10.dp)
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onTap = {
                                            onCurrencyClick(entry.key)
                                        },
                                        onDoubleTap = {
                                            CurrencyUtils.toggleFavourite(entry.key)
                                        }
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = entry.key,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = CurrencyUtils.getCurrencyInfo(entry.key)?.name
                                            ?: "Unknown Currency",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = String.format(Locale.ENGLISH, "%.4f", entry.value.rate),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "24h zmiana: ${String.format(Locale.ENGLISH, "%.4f", entry.value.difference)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (entry.value.difference > 0) Color(0x00,0x99,0x00) else MaterialTheme.colorScheme.error,
                                        textAlign = TextAlign.End
                                    )
                                }

                            }
                        }
                    }
                }
                PullRefreshIndicator(false, refreshState, Modifier.align(Alignment.TopCenter))
            }
        }

    }
}