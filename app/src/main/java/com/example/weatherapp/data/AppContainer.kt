package com.example.weatherapp.data

import com.example.weatherapp.network.CityService
import com.example.weatherapp.network.WeatherService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface AppContainer {
    val weatherRepository: WeatherRepository
}

class DefaultAppContainer : AppContainer {
    private val CITY_BASE_URL = "https://api.api-ninjas.com"
    private val WEATHER_BASE_URL = "https://api.open-meteo.com"

    private val cityRetrofit = Retrofit.Builder()
        .addConverterFactory(GsonConverterFactory.create())
        .baseUrl(CITY_BASE_URL)
        .build()

    private val cityApiService: CityService by lazy {
        cityRetrofit.create(CityService::class.java)
    }

    private val weatherRetrofit = Retrofit.Builder()
        .addConverterFactory(GsonConverterFactory.create())
        .baseUrl(WEATHER_BASE_URL)
        .build()

    private val weatherApiService: WeatherService by lazy {
        weatherRetrofit.create(WeatherService::class.java)
    }

    override val weatherRepository: WeatherRepository by lazy {
        NetworkWeatherRepository(cityApiService, weatherApiService)
    }
}