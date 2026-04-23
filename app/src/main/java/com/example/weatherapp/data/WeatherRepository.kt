package com.example.weatherapp.data

import com.example.weatherapp.WeatherResponse

interface WeatherRepository {
    suspend fun getWeatherForCity(cityName: String): WeatherResponse?
}