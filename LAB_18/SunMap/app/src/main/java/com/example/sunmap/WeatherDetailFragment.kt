
package com.example.sunmap

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.sunmap.databinding.FragmentWeatherDetailBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import android.content.Intent

class WeatherDetailFragment : Fragment() {

    private var _binding: FragmentWeatherDetailBinding? = null

    private val binding get() = _binding!!

    // Название города
    private var city = ""

    // Координаты города
    private var latitude = 0.0
    private var longitude = 0.0

    // Объект погодной анимации
    private var weatherAnimator: ObjectAnimator? = null

    // Последний полученный код погоды
    private var currentWeatherCode: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Получаем данные из MainActivity
        arguments?.let {

            city = it.getString("city", "Санкт-Петербург")

            latitude = it.getDouble("latitude", 59.9343)

            longitude = it.getDouble("longitude", 30.3351)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentWeatherDetailBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Отображение названия города
        binding.tvCityName.text = city

        // Возвращение на карту
        binding.btnBack.setOnClickListener {

            parentFragmentManager.popBackStack()
        }

        // Обновление погоды
        binding.btnRefresh.setOnClickListener {

            loadWeather()
        }

        // Повторный запуск SplashScreen
        binding.btnSplash.setOnClickListener {

            openSplashScreen()
        }

        // Первоначальная загрузка погоды
        loadWeather()
    }

    //
    // Повторный запуск экрана загрузки
    private fun openSplashScreen() {

        val intent = Intent(
            requireContext(),
            SplashActivity::class.java
        )

        // Признак повторного запуска SplashScreen
        intent.putExtra("replay_splash", true)

        startActivity(intent)
    }

    // Загрузка погодных данных
    private fun loadWeather() {

        stopWeatherAnimation()

        currentWeatherCode = null

        binding.progressWeather.visibility = View.VISIBLE

        binding.btnRefresh.isEnabled = false

        binding.ivWeather.visibility = View.INVISIBLE

        binding.tvTemperature.text = "— °C"

        binding.tvWeatherDescription.text = "Загрузка погоды..."

        binding.tvFeelsLike.text = "Ощущается: —"

        binding.tvHumidity.text = "Влажность: —"

        binding.tvWind.text = "Скорость ветра: —"

        viewLifecycleOwner.lifecycleScope.launch {

            try {

                // Получаем данные через Open-Meteo API
                val weather = WeatherApi.getWeather(
                    latitude,
                    longitude
                )

                // Отображаем полученные данные
                showWeather(weather)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                binding.tvWeatherDescription.text =
                    "Не удалось загрузить погоду"

                Toast.makeText(
                    requireContext(),
                    "Ошибка: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                _binding?.let {

                    it.progressWeather.visibility = View.GONE

                    it.btnRefresh.isEnabled = true
                }
            }
        }
    }

    // Отображение погодных данных
    private fun showWeather(weather: WeatherData) {

        binding.tvCityName.text = city

        binding.tvTemperature.text =
            "${weather.temperature} °C"

        binding.tvFeelsLike.text =
            "Ощущается: ${weather.feelsLike} °C"

        binding.tvHumidity.text =
            "Влажность: ${weather.humidity}%"

        binding.tvWind.text =
            "Скорость ветра: ${weather.windSpeed} м/с"

        // Получаем описание погоды
        val description = getWeatherDescription(
            weather.weatherCode
        )

        binding.tvWeatherDescription.text = description

        // Устанавливаем изображение погоды
        binding.ivWeather.setImageResource(
            getWeatherImage(weather.weatherCode)
        )

        binding.ivWeather.contentDescription = description

        binding.ivWeather.visibility = View.VISIBLE

        // Запоминаем код погоды
        currentWeatherCode = weather.weatherCode

        // Запускаем соответствующую анимацию
        if (isResumed) {
            animateWeather(weather.weatherCode)
        }
    }

    // Получение текстового описания погоды
    private fun getWeatherDescription(code: Int): String {

        return when (code) {

            0 -> "Ясно"

            1 -> "Преимущественно ясно"

            2 -> "Переменная облачность"

            3 -> "Пасмурно"

            45, 48 -> "Туман"

            51 -> "Слабая морось"

            53 -> "Умеренная морось"

            55 -> "Сильная морось"

            56, 57 -> "Ледяная морось"

            61 -> "Слабый дождь"

            63 -> "Умеренный дождь"

            65 -> "Сильный дождь"

            66, 67 -> "Ледяной дождь"

            71 -> "Слабый снег"

            73 -> "Умеренный снег"

            75 -> "Сильный снег"

            77 -> "Снежные зёрна"

            80 -> "Слабый ливень"

            81 -> "Умеренный ливень"

            82 -> "Сильный ливень"

            85, 86 -> "Снегопад"

            95 -> "Гроза"

            96, 99 -> "Гроза с градом"

            else -> "Неизвестная погода"
        }
    }

    // Выбор изображения в зависимости от погоды
    private fun getWeatherImage(code: Int): Int {

        return when (code) {

            0, 1 ->
                R.drawable.ic_weather_clear

            2, 3 ->
                R.drawable.ic_weather_cloudy

            45, 48 ->
                R.drawable.ic_weather_fog

            51, 53, 55, 56, 57,
            61, 63, 65, 66, 67,
            80, 81, 82 ->
                R.drawable.ic_weather_rain

            71, 73, 75, 77,
            85, 86 ->
                R.drawable.ic_weather_snow

            95, 96, 99 ->
                R.drawable.ic_weather_storm

            else ->
                R.drawable.ic_weather_cloudy
        }
    }

    // Анимация погодного изображения
    private fun animateWeather(weatherCode: Int) {

        // Останавливаем предыдущую анимацию
        stopWeatherAnimation()

        val image = binding.ivWeather

        // Коэффициент плотности экрана
        val density = resources.displayMetrics.density

        weatherAnimator = when (weatherCode) {

            // Ясно — вращение солнца
            0, 1 -> {

                ObjectAnimator.ofFloat(
                    image,
                    "rotation",
                    0f,
                    360f
                ).apply {

                    duration = 8000L

                    repeatCount = ValueAnimator.INFINITE

                    repeatMode = ValueAnimator.RESTART

                    interpolator = LinearInterpolator()
                }
            }

            // Облачно — движение влево и вправо
            2, 3 -> {

                ObjectAnimator.ofFloat(
                    image,
                    "translationX",
                    -20f * density,
                    20f * density
                ).apply {

                    duration = 2500L

                    repeatCount = ValueAnimator.INFINITE

                    repeatMode = ValueAnimator.REVERSE
                }
            }

            // Туман — изменение прозрачности
            45, 48 -> {

                ObjectAnimator.ofFloat(
                    image,
                    "alpha",
                    0.4f,
                    1f
                ).apply {

                    duration = 2000L

                    repeatCount = ValueAnimator.INFINITE

                    repeatMode = ValueAnimator.REVERSE
                }
            }

            // Дождь — вертикальное движение
            51, 53, 55, 56, 57,
            61, 63, 65, 66, 67,
            80, 81, 82 -> {

                ObjectAnimator.ofFloat(
                    image,
                    "translationY",
                    -8f * density,
                    12f * density
                ).apply {

                    duration = 700L

                    repeatCount = ValueAnimator.INFINITE

                    repeatMode = ValueAnimator.REVERSE
                }
            }

            // Снег — плавное покачивание
            71, 73, 75, 77,
            85, 86 -> {

                ObjectAnimator.ofFloat(
                    image,
                    "rotation",
                    -15f,
                    15f
                ).apply {

                    duration = 2000L

                    repeatCount = ValueAnimator.INFINITE

                    repeatMode = ValueAnimator.REVERSE
                }
            }

            // Гроза — плавное изменение прозрачности
            95, 96, 99 -> {

                ObjectAnimator.ofFloat(
                    image,
                    "alpha",
                    1f,
                    0.6f,
                    1f
                ).apply {

                    duration = 1500L

                    repeatCount = ValueAnimator.INFINITE

                    repeatMode = ValueAnimator.RESTART
                }
            }

            else -> null
        }

        // Запуск выбранной анимации
        weatherAnimator?.start()
    }

    // Остановка анимации и сброс параметров
    private fun stopWeatherAnimation() {

        weatherAnimator?.cancel()

        weatherAnimator = null

        _binding?.ivWeather?.apply {

            rotation = 0f

            translationX = 0f

            translationY = 0f

            alpha = 1f

            scaleX = 1f

            scaleY = 1f
        }
    }

    // Возобновление работы фрагмента
    override fun onResume() {

        super.onResume()

        currentWeatherCode?.let {

            animateWeather(it)
        }
    }

    // Остановка анимации при сворачивании приложения
    override fun onPause() {

        stopWeatherAnimation()

        super.onPause()
    }

    // Освобождение ресурсов фрагмента
    override fun onDestroyView() {

        stopWeatherAnimation()

        currentWeatherCode = null

        super.onDestroyView()

        _binding = null
    }

    companion object {

        // Создание фрагмента с передачей данных
        fun newInstance(
            city: String,
            latitude: Double,
            longitude: Double
        ): WeatherDetailFragment {

            val fragment = WeatherDetailFragment()

            val bundle = Bundle()

            bundle.putString("city", city)

            bundle.putDouble("latitude", latitude)

            bundle.putDouble("longitude", longitude)

            fragment.arguments = bundle

            return fragment
        }
    }
}
