package com.example.weatherapp.data

import com.example.weatherapp.BuildConfig
import com.example.weatherapp.network.CityService
import com.example.weatherapp.network.WeatherService
import com.example.weatherapp.network.model.WeatherResponse

class NetworkWeatherRepository(
    private val cityService: CityService,
    private val weatherService: WeatherService
) : WeatherRepository {

    override suspend fun getWeatherForCity(cityName: String): WeatherResponse? {
        return try {
            val cities = cityService.getCityCoordinates(cityName, BuildConfig.NINJA_KEY)
            val city = cities.firstOrNull()

            return if (city != null) {
                weatherService.getForecast(
                    lat = city.latitude ?: 0.0,
                    lon = city.longitude ?: 0.0
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}