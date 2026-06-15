package com.example.myapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.networking.ApiConnection
import com.example.myapplication.networking.InternetConnectionHelper
import com.example.myapplication.utils.CurrencyUtils
import com.example.myapplication.utils.SettingsViewModel
import com.example.myapplication.views.CurrenciesView
import com.example.myapplication.views.CurrencyDetailsView
import com.example.myapplication.views.FavouritesView
import com.example.myapplication.views.SettingsView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    val settingsViewModel: SettingsViewModel by viewModels()
    var refreshJob: Job? = null
    var internetStatusJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        CurrencyUtils.loadSavedRates(this)
        CurrencyUtils.loadSavedFavourites(this)

        internetStatusJob = lifecycleScope.launch(Dispatchers.IO) {
            while (true) {
                InternetConnectionHelper.checkConnection()
                delay(10000) 
            }
        }

        refreshJob = lifecycleScope.launch(Dispatchers.IO) {
            // Czekamy aż klucz API zostanie wczytany z SharedPreferences
            while (SettingsViewModel.api_key.value.isBlank()) {
                val savedKey = getSharedPreferences("currency_app_prefs", MODE_PRIVATE).getString("api_key", "")
                if (!savedKey.isNullOrBlank()) {
                    SettingsViewModel.api_key.value = savedKey
                    break
                }
                delay(500)
                Log.d("MainActivity", "Waiting for API key to be initialized...")
            }
            
            Log.d("MainActivity", "Initial fetch start...")
            ApiConnection.getCurrentCurrencies(this@MainActivity)
            
            var lastUpdate = System.currentTimeMillis()
            while (true) {
                val refreshInterval = settingsViewModel.refreshInterval.value
                if (refreshInterval > 0 && System.currentTimeMillis() - lastUpdate >= refreshInterval) {
                    ApiConnection.getCurrentCurrencies(this@MainActivity)
                    lastUpdate = System.currentTimeMillis()
                }
                delay(5000)
            }
        }

        setContent {
            MyApplicationApp()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        refreshJob?.cancel()
        internetStatusJob?.cancel()
    }

    @Composable
    fun MyApplicationApp() {
        val configuration = LocalConfiguration.current
        val screenWidthDp = configuration.screenWidthDp
        val screenHeightDp = configuration.screenHeightDp
        val isTablet = screenWidthDp >= 600
        val isPortrait = screenHeightDp > screenWidthDp
        var selectedCurrency by rememberSaveable { mutableStateOf<String?>(null) }

        val closeDetails: () -> Unit = { selectedCurrency = null }

        if (isTablet) {
            if (isPortrait) {
                TabletPortraitPanels(
                    selectedCurrency = selectedCurrency,
                    onDismissDetails = closeDetails,
                    onCurrencyClick = { selectedCurrency = it })
            }
            else {
                TabletLandscapePanels(
                    selectedCurrency = selectedCurrency,
                    onDismissDetails = closeDetails,
                    onCurrencyClick = { selectedCurrency = it })
            }
        }
        else {
            PhonePanel(
                selectedCurrency = selectedCurrency,
                onDismissDetails = closeDetails,
                onCurrencyClick = { selectedCurrency = it })
        }
    }

    @Composable
    fun TabletLandscapePanels(
        selectedCurrency: String?,
        onDismissDetails: () -> Unit,
        onCurrencyClick: (String) -> Unit
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            val configuration = LocalConfiguration.current
            val panelWidth = (configuration.screenWidthDp.dp - 32.dp) / 3

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AppDestinations.entries.forEach { destination ->
                    Surface(
                        modifier = Modifier
                            .width(panelWidth)
                            .fillMaxSize(),
                        tonalElevation = 2.dp,
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            DestinationPanel(
                                destination = destination,
                                modifier = Modifier,
                                onCurrencyClick = onCurrencyClick
                            )

                            if (destination == AppDestinations.SETTINGS && selectedCurrency != null) {
                                DetailsSheet(
                                    currencyCode = selectedCurrency,
                                    onDismiss = onDismissDetails,
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                    fullScreen = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun TabletPortraitPanels(
        selectedCurrency: String?,
        onDismissDetails: () -> Unit,
        onCurrencyClick: (String) -> Unit
    ) {
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val coroutineScope = rememberCoroutineScope()

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                Surface(
                    modifier = Modifier
                        .width(300.dp)
                        .fillMaxSize(),
                    tonalElevation = 2.dp
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        DestinationPanel(
                            destination = AppDestinations.SETTINGS,
                            modifier = Modifier
                        )
                    }
                }
            }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        val configuration = LocalConfiguration.current
                        val panelWidth = (configuration.screenWidthDp.dp - 16.dp) / 2

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Surface(
                                modifier = Modifier
                                    .width(panelWidth)
                                    .fillMaxSize(),
                                tonalElevation = 2.dp,
                                shape = MaterialTheme.shapes.extraLarge
                            ) {
                                DestinationPanel(
                                    destination = AppDestinations.CURRENCIES,
                                    modifier = Modifier.padding(16.dp),
                                    onCurrencyClick = onCurrencyClick
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .width(panelWidth)
                                    .fillMaxSize(),
                                tonalElevation = 2.dp,
                                shape = MaterialTheme.shapes.extraLarge
                            ) {
                                Box(modifier = Modifier.padding(16.dp)) {
                                    DestinationPanel(
                                        destination = AppDestinations.FAVORITES,
                                        modifier = Modifier,
                                        onCurrencyClick = onCurrencyClick
                                    )

                                    if (selectedCurrency != null) {
                                        DetailsSheet(
                                            currencyCode = selectedCurrency,
                                            onDismiss = onDismissDetails,
                                            modifier = Modifier.align(Alignment.BottomCenter),
                                            fullScreen = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                FloatingActionButton(
                    onClick = {
                        coroutineScope.launch { drawerState.open() }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Icon(
                        painter = painterResource(AppDestinations.SETTINGS.icon),
                        contentDescription = "Otwórz ustawienia"
                    )
                }
            }
        }
    }

    @Composable
    fun PhonePanel(
        selectedCurrency: String?,
        onDismissDetails: () -> Unit,
        onCurrencyClick: (String) -> Unit
    ) {
        var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.CURRENCIES) }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar {
                    AppDestinations.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = destination == currentDestination,
                            onClick = { currentDestination = destination },
                            icon = {
                                Icon(
                                    painter = painterResource(destination.icon),
                                    contentDescription = destination.label
                                )
                            },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                DestinationPanel(
                    destination = currentDestination,
                    onCurrencyClick = onCurrencyClick
                )

                if (selectedCurrency != null) {
                    DetailsSheet(
                        currencyCode = selectedCurrency,
                        onDismiss = onDismissDetails,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        fullScreen = true
                    )
                }
            }
        }
    }

    @Composable
    fun DestinationPanel(
        destination: AppDestinations,
        modifier: Modifier = Modifier,
        onCurrencyClick: (String) -> Unit = {}
    ) {
        when (destination) {
            AppDestinations.CURRENCIES -> CurrenciesView(
                modifier,
                onCurrencyClick = onCurrencyClick
            )

            AppDestinations.FAVORITES -> FavouritesView(modifier, onCurrencyClick = onCurrencyClick)
            AppDestinations.SETTINGS -> SettingsView(modifier, settingsViewModel)
        }
    }

    @Composable
    fun DetailsSheet(
        currencyCode: String?,
        onDismiss: () -> Unit,
        modifier: Modifier = Modifier,
        fullScreen: Boolean = false
    ) {
        if (currencyCode == null) return


        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000))
                    .clickable {
                        onDismiss()
                    }
            ) {}

            val sheetHeight =
                if (fullScreen) Modifier.fillMaxHeight(0.9f) else Modifier.fillMaxHeight()
            Box(
                modifier = modifier
                    .then(sheetHeight)
                    .fillMaxWidth(0.95f),
                contentAlignment = Alignment.Center
            ) {
                CurrencyDetailsView(
                    currencyCode = currencyCode,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    onDismiss()
                }
            }

        }
    }

    enum class AppDestinations(
        val label: String,
        val icon: Int,
    ) {
        CURRENCIES("Waluty", R.drawable.ic_home),
        FAVORITES("Ulubione", R.drawable.ic_favorite),
        SETTINGS("Ustawienia", R.drawable.ic_account_box)
    }
}
