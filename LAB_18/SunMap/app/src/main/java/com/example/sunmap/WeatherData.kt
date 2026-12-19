
package com.example.sunmap

data class WeatherData(

    // Температура воздуха
    val temperature: Double,

    // Ощущаемая температура
    val feelsLike: Double,

    // Влажность воздуха
    val humidity: Int,

    // Скорость ветра
    val windSpeed: Double,

    // Код погодных условий
    val weatherCode: Int
)
