package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.ui.WeatherViewModel
import com.example.weatherapp.ui.screens.CitySearchScreen
import com.example.weatherapp.ui.screens.WeatherDetailScreen
import com.example.weatherapp.ui.theme.WeatherAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WeatherApp()
                }
            }
        }
    }
}

@Composable
fun WeatherApp(
    viewModel: WeatherViewModel = viewModel(factory = WeatherViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    
    if (uiState.selectedCity != null) {
        WeatherDetailScreen(
            cityWeather = uiState.selectedCity!!,
            onBackClick = { viewModel.clearSelection() },
            onRefresh = { viewModel.refreshWeather() }
        )
    } else {
        CitySearchScreen(
            searchQuery = uiState.searchQuery,
            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
            onSearch = { viewModel.searchCity() },
            isSearching = uiState.isSearching,
            error = uiState.searchError,
            savedCities = uiState.savedCities,
            onCityClick = { city -> viewModel.selectSavedCity(city) },
            onRemoveCity = { cityName -> viewModel.removeCity(cityName) }
        )
    }
}