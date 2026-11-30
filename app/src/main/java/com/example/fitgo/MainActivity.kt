// FitGo main screen activity
package com.example.fitgo

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.view.View
import android.view.Window
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.ImageView
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var screenImage: ImageView
    private lateinit var root: FrameLayout
    private val handler = Handler(Looper.getMainLooper())

    private enum class Screen {
        SPLASH, LOGIN, REGISTER, MENU, EXERCISES, STATISTICS, TRAINER, TRAINING_STARTED, CONNECTION
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        hideSystemBars()

        root = findViewById(R.id.root)
        screenImage = findViewById(R.id.screenImage)

        show(Screen.SPLASH)
        handler.postDelayed({ show(Screen.LOGIN) }, 1400)
    }

    private fun hideSystemBars() {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
    }

    private fun show(screen: Screen) {
        val res = when (screen) {
            Screen.SPLASH -> R.drawable.screen_splash
            Screen.LOGIN -> R.drawable.screen_login
            Screen.REGISTER -> R.drawable.screen_register
            Screen.MENU -> R.drawable.screen_menu
            Screen.EXERCISES -> R.drawable.screen_exercises
            Screen.STATISTICS -> R.drawable.screen_statistics
            Screen.TRAINER -> R.drawable.screen_trainer
            Screen.TRAINING_STARTED -> R.drawable.screen_training_started
            Screen.CONNECTION -> R.drawable.screen_connection
        }
        screenImage.setImageResource(res)
        installHotspots(screen)
    }

    private fun installHotspots(screen: Screen) {
        // Remove old transparent controls.
        while (root.childCount > 1) root.removeViewAt(1)

        fun hotspot(left: Float, top: Float, right: Float, bottom: Float, action: () -> Unit) {
            val v = View(this)
            val lp = FrameLayout.LayoutParams(0, 0)
            lp.leftMargin = dp(left)
            lp.topMargin = dp(top)
            lp.width = dp(right - left)
            lp.height = dp(bottom - top)
            v.layoutParams = lp
            v.setBackgroundColor(Color.TRANSPARENT)
            v.setOnClickListener { action() }
            root.addView(v)
        }

        // Coordinates correspond to the supplied 412x892 Figma exports.
        // Scaling is proportional because the background is fitXY.
        fun h(x1: Float, y1: Float, x2: Float, y2: Float, action: () -> Unit) {
            val sx = resources.displayMetrics.widthPixels / 412f
            val sy = resources.displayMetrics.heightPixels / 892f
            val v = View(this)
            val lp = FrameLayout.LayoutParams((x2-x1)*sx.toInt().coerceAtLeast(1), (y2-y1)*sy.toInt().coerceAtLeast(1))
            lp.leftMargin = (x1*sx).toInt()
            lp.topMargin = (y1*sy).toInt()
            v.layoutParams = lp
            v.setBackgroundColor(Color.TRANSPARENT)
            v.setOnClickListener { action() }
            root.addView(v)
        }

        when (screen) {
            Screen.LOGIN -> {
                h(215, 760, 400, 805) { show(Screen.MENU) }
                h(270, 805, 390, 835) { show(Screen.REGISTER) }
            }
            Screen.REGISTER -> {
                h(215, 770, 400, 815) { show(Screen.MENU) }
                h(265, 815, 410, 850) { show(Screen.LOGIN) }
            }
            Screen.MENU -> {
                h(15, 105, 397, 170) { show(Screen.EXERCISES) }
                h(15, 178, 397, 240) { show(Screen.STATISTICS) }
                h(15, 248, 397, 315) { show(Screen.TRAINER) }
                h(15, 325, 397, 390) { show(Screen.CONNECTION) }
                // Bottom navigation
                h(0, 835, 103, 892) { show(Screen.MENU) }
                h(103, 835, 206, 892) { show(Screen.EXERCISES) }
                h(206, 835, 309, 892) { show(Screen.STATISTICS) }
                h(309, 835, 412, 892) { show(Screen.TRAINER) }
            }
            Screen.EXERCISES -> {
                h(0, 835, 103, 892) { show(Screen.MENU) }
                h(103, 835, 206, 892) { show(Screen.EXERCISES) }
                h(206, 835, 309, 892) { show(Screen.STATISTICS) }
                h(309, 835, 412, 892) { show(Screen.TRAINER) }
                h(20, 530, 400, 585) { show(Screen.TRAINING_STARTED) }
            }
            Screen.STATISTICS -> {
                h(0, 835, 103, 892) { show(Screen.MENU) }
                h(103, 835, 206, 892) { show(Screen.EXERCISES) }
                h(206, 835, 309, 892) { show(Screen.STATISTICS) }
                h(309, 835, 412, 892) { show(Screen.TRAINER) }
            }
            Screen.TRAINER -> {
                h(0, 835, 103, 892) { show(Screen.MENU) }
                h(103, 835, 206, 892) { show(Screen.EXERCISES) }
                h(206, 835, 309, 892) { show(Screen.STATISTICS) }
                h(309, 835, 412, 892) { show(Screen.TRAINER) }
            }
            Screen.TRAINING_STARTED, Screen.CONNECTION -> {
                h(225, 665, 400, 735) { show(Screen.EXERCISES) }
                h(0, 0, 412, 120) { show(Screen.MENU) }
            }
            Screen.SPLASH -> Unit
        }
    }

    private fun dp(value: Float): Int =
        (value * resources.displayMetrics.density).toInt()
}
