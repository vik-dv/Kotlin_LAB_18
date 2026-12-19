
package com.example.sunmap

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object WeatherApi {

    private const val BASE_URL =
        "https://api.open-meteo.com/v1/forecast"

    // Получение текущей погоды
    suspend fun getWeather(
        latitude: Double,
        longitude: Double
    ): WeatherData = withContext(Dispatchers.IO) {

        // Формирование адреса запроса
        val urlString = "$BASE_URL" +
                "?latitude=$latitude" +
                "&longitude=$longitude" +
                "&current=temperature_2m," +
                "relative_humidity_2m," +
                "apparent_temperature," +
                "weather_code," +
                "wind_speed_10m" +
                "&temperature_unit=celsius" +
                "&wind_speed_unit=ms" +
                "&timezone=auto"

        val url = URL(urlString)

        // Создание HTTP-соединения
        val connection =
            url.openConnection() as HttpURLConnection

        try {

            connection.requestMethod = "GET"

            connection.connectTimeout = 15000

            connection.readTimeout = 15000

            connection.setRequestProperty(
                "Accept",
                "application/json"
            )

            // Проверка ответа сервера
            val responseCode = connection.responseCode

            if (responseCode != HttpURLConnection.HTTP_OK) {

                throw IllegalStateException(
                    "Ошибка HTTP: $responseCode"
                )
            }

            // Чтение ответа сервера
            val response = connection.inputStream
                .bufferedReader(Charsets.UTF_8)
                .use { reader ->

                    reader.readText()
                }

            // Преобразование строки в JSON
            val json = JSONObject(response)

            // Получение текущей погоды
            val current = json.getJSONObject("current")

            // Создание объекта WeatherData
            WeatherData(

                temperature = current.getDouble(
                    "temperature_2m"
                ),

                feelsLike = current.getDouble(
                    "apparent_temperature"
                ),

                humidity = current.getInt(
                    "relative_humidity_2m"
                ),

                windSpeed = current.getDouble(
                    "wind_speed_10m"
                ),

                weatherCode = current.getInt(
                    "weather_code"
                )
            )

        } finally {

            // Закрытие соединения
            connection.disconnect()
        }
    }
}
