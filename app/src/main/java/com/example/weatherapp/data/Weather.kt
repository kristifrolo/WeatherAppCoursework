package com.example.weatherapp.data

data class Weather(
    val cityName: String,
    val currentTemperature: String,
    val currentWindSpeed: String,
    val hourlyForecast: List<HourForecastItem>
)

data class HourForecastItem(
    val time: String,
    val temperature: String
)
