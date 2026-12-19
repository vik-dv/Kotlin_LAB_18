
package com.example.sunmap

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.motion.widget.MotionLayout
import com.example.sunmap.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    // Защита от повторного перехода
    private var isAnimationCompleted = false

    // Признак повторного запуска
    private var replaySplash = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(
            layoutInflater
        )

        setContentView(binding.root)

        // Определяем способ запуска SplashScreen
        replaySplash = intent.getBooleanExtra(
            "replay_splash",
            false
        )

        initializeAnimation()
    }

    // Настройка анимации MotionLayout
    private fun initializeAnimation() {

        binding.motionLayout.setTransitionListener(

            object : MotionLayout.TransitionListener {

                override fun onTransitionStarted(
                    motionLayout: MotionLayout?,
                    startId: Int,
                    endId: Int
                ) {

                    binding.progressSplash.progress = 0
                }

                override fun onTransitionChange(
                    motionLayout: MotionLayout?,
                    startId: Int,
                    endId: Int,
                    progress: Float
                ) {

                    // Обновление ProgressBar
                    binding.progressSplash.progress =
                        (progress * 100).toInt()
                }

                override fun onTransitionCompleted(
                    motionLayout: MotionLayout?,
                    currentId: Int
                ) {

                    if (currentId == R.id.end) {

                        completeSplashScreen()
                    }
                }

                override fun onTransitionTrigger(
                    motionLayout: MotionLayout?,
                    triggerId: Int,
                    positive: Boolean,
                    progress: Float
                ) {
                    // Дополнительные действия не нужны
                }
            }
        )

        // Запуск анимации
        binding.motionLayout.post {

            binding.motionLayout.progress = 0f

            // Продолжительность анимации — 2 секунды
            binding.motionLayout.setTransitionDuration(2000)

            binding.motionLayout.transitionToEnd()
        }
    }

    // Завершение SplashScreen
    private fun completeSplashScreen() {

        if (
            isAnimationCompleted ||
            isFinishing ||
            isDestroyed
        ) {
            return
        }

        isAnimationCompleted = true

        if (replaySplash) {

            // Возвращаемся к существующей MainActivity
            finish()

        } else {

            // Первый запуск приложения
            val intent = Intent(
                this,
                MainActivity::class.java
            )

            startActivity(intent)

            finish()
        }
    }
}
