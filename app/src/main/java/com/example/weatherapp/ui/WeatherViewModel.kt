package com.example.weatherapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.weatherapp.WeatherApplication
import com.example.weatherapp.data.WeatherRepository
import com.example.weatherapp.network.model.WeatherResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CityWeather(
    val cityName: String,
    val country: String = "",
    val weather: WeatherResponse? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class WeatherUiState(
    val searchQuery: String = "",
    val savedCities: List<CityWeather> = emptyList(),
    val selectedCity: CityWeather? = null,
    val isSearching: Boolean = false,
    val searchError: String? = null
)

class WeatherViewModel(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            searchError = null
        )
    }

    fun searchCity() {
        val cityName = _uiState.value.searchQuery.trim()
        if (cityName.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                searchError = "empty"
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            isSearching = true,
            searchError = null
        )

        viewModelScope.launch {
            try {
                val weather = weatherRepository.getWeatherForCity(cityName)
                if (weather != null) {
                    val newCity = CityWeather(
                        cityName = cityName,
                        weather = weather,
                        isLoading = false
                    )
                    val cityExists = _uiState.value.savedCities.any { it.cityName == cityName }
                    val updatedCities = if (cityExists) {
                        _uiState.value.savedCities.map { 
                            if (it.cityName == cityName) newCity else it 
                        }
                    } else {
                        _uiState.value.savedCities + newCity
                    }
                    _uiState.value = _uiState.value.copy(
                        selectedCity = newCity,
                        savedCities = updatedCities,
                        isSearching = false,
                        searchQuery = "",
                        searchError = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isSearching = false,
                        searchError = "not_found"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSearching = false,
                    searchError = "error"
                )
            }
        }
    }

    fun selectSavedCity(cityWeather: CityWeather) {
        _uiState.value = _uiState.value.copy(
            selectedCity = cityWeather,
            searchError = null
        )
    }

    fun removeCity(cityName: String) {
        _uiState.value = _uiState.value.copy(
            savedCities = _uiState.value.savedCities.filter { it.cityName != cityName }
        )
    }

    fun refreshSavedCities() {
        viewModelScope.launch {
            val updatedCities = _uiState.value.savedCities.map { city ->
                try {
                    val weather = weatherRepository.getWeatherForCity(city.cityName)
                    city.copy(weather = weather, isLoading = false)
                } catch (e: Exception) {
                    city.copy(isLoading = false)
                }
            }
            _uiState.value = _uiState.value.copy(savedCities = updatedCities)
        }
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(
            selectedCity = null,
            searchQuery = ""
        )
    }

    fun refreshWeather() {
        val selectedCity = _uiState.value.selectedCity ?: return
        
        _uiState.value = _uiState.value.copy(
            selectedCity = selectedCity.copy(isLoading = true, error = null)
        )

        viewModelScope.launch {
            try {
                val weather = weatherRepository.getWeatherForCity(selectedCity.cityName)
                _uiState.value = _uiState.value.copy(
                    selectedCity = selectedCity.copy(
                        weather = weather,
                        isLoading = false,
                        error = if (weather == null) "load_error" else null
                    )
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    selectedCity = selectedCity.copy(
                        isLoading = false,
                        error = "error"
                    )
                )
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WeatherApplication)
                WeatherViewModel(application.container.weatherRepository)
            }
        }
    }
}
