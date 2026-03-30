package com.viamatica.climaapp.modules.home.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.viamatica.climaapp.modules.home.HomeUiState
import com.viamatica.climaapp.modules.home.HomeViewModel
import com.viamatica.climaapp.shared.models.WeatherResponse
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState = viewModel.uiState
    var showSearchDialog by remember { mutableStateOf(false) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF4FAAFF),
            Color(0xFF2196F3)
        )
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    val cityName = (uiState as? HomeUiState.Success)?.city?.name ?: "Clima"
                    Text(cityName, color = Color.White)
                },
                actions = {
                    IconButton(onClick = { showSearchDialog = true }) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(paddingValues)
        ) {
            when (uiState) {
                is HomeUiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.White
                    )
                }
                is HomeUiState.Success -> {
                    HomeContent(weather = uiState.weather)
                }
                is HomeUiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(uiState.message, color = Color.White)
                        Button(onClick = { viewModel.searchCity() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }

    if (showSearchDialog) {
        SearchCityDialog(
            query = viewModel.searchQuery,
            onQueryChange = viewModel::onSearchQueryChange,
            onSearch = {
                viewModel.searchCity()
                showSearchDialog = false
            },
            onDismiss = { showSearchDialog = false }
        )
    }
}

@Composable
fun HomeContent(weather: WeatherResponse) {
    val current = weather.current ?: return
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Hoy, ${formatDate(current.time)}",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.White.copy(alpha = 0.8f)
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = getWeatherIcon(current.weatherCode),
            fontSize = 80.sp
        )

        Text(
            text = "${current.temperature.toInt()}°C",
            style = MaterialTheme.typography.displayLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )

        Text(
            text = getWeatherDescription(current.weatherCode),
            style = MaterialTheme.typography.headlineMedium.copy(
                color = Color.White.copy(alpha = 0.9f)
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.2f)
            ),
            shape = MaterialTheme.shapes.medium
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WeatherDetailItem(label = "Humedad", value = "${current.humidity}%")
                WeatherDetailItem(label = "Viento", value = "${current.windSpeed} km/h")
                WeatherDetailItem(label = "Precip.", value = "${current.precipitation}mm")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "Pronóstico por Horas",
            modifier = Modifier.align(Alignment.Start),
            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            weather.hourly?.let { hourly ->
                items(hourly.time.take(24).indices.toList()) { index ->
                    HourlyItem(
                        time = hourly.time[index],
                        temp = hourly.temperatures[index],
                        code = hourly.weatherCodes[index]
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "Próximos 7 días",
            modifier = Modifier.align(Alignment.Start),
            style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
        )

        Spacer(modifier = Modifier.height(8.dp))

        weather.daily?.let { daily ->
            daily.time.indices.forEach { index ->
                DailyItem(
                    date = daily.time[index],
                    maxTemp = daily.maxTemperatures[index],
                    minTemp = daily.minTemperatures[index],
                    code = daily.weatherCodes[index]
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun HourlyItem(time: String, temp: Double, code: Int) {
    val formattedTime = try {
        val ldt = LocalDateTime.parse(time)
        ldt.format(DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e: Exception) { time }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Text(formattedTime, color = Color.White, style = MaterialTheme.typography.bodySmall)
        Text(getWeatherIcon(code), fontSize = 24.sp)
        Text("${temp.toInt()}°", color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DailyItem(date: String, maxTemp: Double, minTemp: Double, code: Int) {
    val formattedDate = try {
        val ldt = LocalDateTime.parse("${date}T00:00:00")
        ldt.format(DateTimeFormatter.ofPattern("EEEE", Locale("es", "ES")))
            .replaceFirstChar { it.uppercase() }
    } catch (e: Exception) { date }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formattedDate, modifier = Modifier.weight(1f), color = Color.White)
            Text(getWeatherIcon(code), fontSize = 24.sp, modifier = Modifier.weight(1f))
            Text(
                "${maxTemp.toInt()}° / ${minTemp.toInt()}°",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WeatherDetailItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = Color.White.copy(alpha = 0.7f)
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun SearchCityDialog(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buscar Ciudad") },
        text = {
            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Ej: Quito, Madrid...") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = onSearch) { Text("Buscar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

fun getWeatherIcon(code: Int): String {
    return when (code) {
        0 -> "☀️"
        1, 2, 3 -> "🌤️"
        45, 48 -> "🌫️"
        51, 53, 55 -> "🌦️"
        61, 63, 65 -> "🌧️"
        71, 73, 75 -> "❄️"
        77 -> "🌨️"
        80, 81, 82 -> "🌦️"
        85, 86 -> "🌨️"
        95, 96, 99 -> "⛈️"
        else -> "❓"
    }
}

fun getWeatherDescription(code: Int): String {
    return when (code) {
        0 -> "Despejado"
        1, 2, 3 -> "Parcialmente nublado"
        45, 48 -> "Niebla"
        51, 53, 55 -> "Llovizna"
        61, 63, 65 -> "Lluvia"
        71, 73, 75 -> "Nieve"
        77 -> "Granizo"
        80, 81, 82 -> "Chubascos"
        85, 86 -> "Chubascos de nieve"
        95, 96, 99 -> "Tormenta"
        else -> "Desconocido"
    }
}

fun formatDate(time: String): String {
    return try {
        val ldt = LocalDateTime.parse(time)
        ldt.format(DateTimeFormatter.ofPattern("d 'de' MMMM", Locale("es", "ES")))
    } catch (e: Exception) { time }
}
