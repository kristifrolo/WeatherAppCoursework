package com.example.weatherapp

import com.example.weatherapp.network.model.Current
import com.example.weatherapp.network.model.CurrentUnits
import com.example.weatherapp.network.model.Hourly
import com.example.weatherapp.network.model.HourlyUnits
import com.google.gson.annotations.SerializedName


data class WeatherResponse (

    @SerializedName("latitude"              ) var latitude             : Double?       = null,
    @SerializedName("longitude"             ) var longitude            : Double?       = null,
    @SerializedName("generationtime_ms"     ) var generationtimeMs     : Double?       = null,
    @SerializedName("utc_offset_seconds"    ) var utcOffsetSeconds     : Int?          = null,
    @SerializedName("timezone"              ) var timezone             : String?       = null,
    @SerializedName("timezone_abbreviation" ) var timezoneAbbreviation : String?       = null,
    @SerializedName("elevation"             ) var elevation            : Int?          = null,
    @SerializedName("current_units"         ) var currentUnits         : CurrentUnits? = CurrentUnits(),
    @SerializedName("current"               ) var current              : Current?      = Current(),
    @SerializedName("hourly_units"          ) var hourlyUnits          : HourlyUnits?  = HourlyUnits(),
    @SerializedName("hourly"                ) var hourly               : Hourly?       = Hourly()

)