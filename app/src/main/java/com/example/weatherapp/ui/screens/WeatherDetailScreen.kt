package com.example.weatherapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.weatherapp.R
import com.example.weatherapp.network.model.WeatherResponse
import com.example.weatherapp.ui.CityWeather
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailScreen(
    cityWeather: CityWeather,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(cityWeather.cityName) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.refresh)
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                cityWeather.isLoading -> {
                    LoadingContent()
                }
                cityWeather.error != null -> {
                    ErrorContent(
                        error = cityWeather.error,
                        onRetry = onRefresh
                    )
                }
                cityWeather.weather != null -> {
                    WeatherContent(
                        cityName = cityWeather.cityName,
                        weather = cityWeather.weather
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = stringResource(R.string.loading_weather))
        }
    }
}

@Composable
fun ErrorContent(
    error: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = when (error) {
                    "load_error" -> stringResource(R.string.load_error)
                    else -> stringResource(R.string.load_error)
                },
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}

@Composable
fun WeatherContent(
    cityName: String,
    weather: WeatherResponse
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CurrentWeatherCard(
                cityName = cityName,
                temperature = weather.current?.temperature2m,
                windSpeed = weather.current?.windSpeed10m,
                time = weather.current?.time
            )
        }
        
        item {
            Text(
                text = stringResource(R.string.hourly_forecast),
                style = MaterialTheme.typography.titleMedium
            )
        }
        
        item {
            HourlyForecastRow(weather = weather)
        }
        
        item {
            Text(
                text = stringResource(R.string.daily_forecast),
                style = MaterialTheme.typography.titleMedium
            )
        }
        
        item {
            DailyForecastList(weather = weather)
        }
    }
}

@Composable
fun CurrentWeatherCard(
    cityName: String,
    temperature: Double?,
    windSpeed: Double?,
    time: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = cityName,
                style = MaterialTheme.typography.titleLarge
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "${temperature?.toInt() ?: "--"}${stringResource(R.string.temperature_unit)}",
                style = MaterialTheme.typography.displayMedium
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "${stringResource(R.string.wind_speed)}: ${windSpeed?.toInt() ?: "--"} ${stringResource(R.string.wind_unit)}"
            )
            
            if (time != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${stringResource(R.string.updated)} ${formatTime(time)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun HourlyForecastRow(weather: WeatherResponse) {
    val hourly = weather.hourly ?: return
    val times = hourly.time.take(24)
    val temps = hourly.temperature2m.take(24)
    val humidity = hourly.relativeHumidity2m.take(24)
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        LazyRow(
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(times.size) { index ->
                HourlyItem(
                    time = times.getOrNull(index) ?: "",
                    temperature = temps.getOrNull(index),
                    humidity = humidity.getOrNull(index)
                )
            }
        }
    }
}

@Composable
fun HourlyItem(
    time: String,
    temperature: Double?,
    humidity: Int?
) {
    Card {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = formatHour(time),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${temperature?.toInt() ?: "--"}°",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "${humidity ?: "--"}%",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun DailyForecastList(weather: WeatherResponse) {
    val hourly = weather.hourly ?: return
    val dailyData = extractDailyData(hourly.time, hourly.temperature2m)
    
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            dailyData.forEach { (date, minTemp, maxTemp) ->
                DailyForecastItem(
                    date = date,
                    minTemp = minTemp,
                    maxTemp = maxTemp
                )
            }
        }
    }
}

@Composable
fun DailyForecastItem(
    date: String,
    minTemp: Double,
    maxTemp: Double
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = date)
        Text(text = "${minTemp.toInt()}° / ${maxTemp.toInt()}°")
    }
    HorizontalDivider()
}

private fun formatTime(isoTime: String): String {
    return try {
        val dateTime = LocalDateTime.parse(isoTime)
        dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
    } catch (e: Exception) {
        isoTime
    }
}

private fun formatHour(isoTime: String): String {
    return try {
        val dateTime = LocalDateTime.parse(isoTime)
        dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e: Exception) {
        isoTime.takeLast(5)
    }
}

private fun extractDailyData(
    times: List<String>,
    temps: List<Double>
): List<Triple<String, Double, Double>> {
    val dailyMap = mutableMapOf<String, MutableList<Double>>()
    
    times.forEachIndexed { index, time ->
        try {
            val date = time.substring(0, 10)
            val temp = temps.getOrNull(index) ?: return@forEachIndexed
            dailyMap.getOrPut(date) { mutableListOf() }.add(temp)
        } catch (e: Exception) {
        }
    }
    
    return dailyMap.map { (date, tempList) ->
        val formattedDate = try {
            val localDate = java.time.LocalDate.parse(date)
            localDate.format(DateTimeFormatter.ofPattern("dd.MM EEE", Locale.getDefault()))
        } catch (e: Exception) {
            date
        }
        Triple(formattedDate, tempList.minOrNull() ?: 0.0, tempList.maxOrNull() ?: 0.0)
    }.take(16)
}
