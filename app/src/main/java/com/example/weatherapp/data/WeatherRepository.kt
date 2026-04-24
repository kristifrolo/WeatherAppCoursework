package com.example.weatherapp.data

import com.example.weatherapp.network.model.WeatherResponse

interface WeatherRepository {
    suspend fun getWeatherForCity(cityName: String): WeatherResponse?
}