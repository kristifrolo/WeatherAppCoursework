package com.example.weatherapp.network

import com.example.weatherapp.network.model.CityResponseItem
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface CityService {

    @GET("v1/city")
    suspend fun getCityCoordinates(
        @Query("name") cityName: String,
        @Header("X-Api-Key") apiKey: String
    ): List<CityResponseItem>
}