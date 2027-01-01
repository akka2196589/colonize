package com.example.colonize

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.media.MediaPlayer
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView
import kotlinx.coroutines.*
import kotlin.random.Random

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var mp: MediaPlayer
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val views = mutableListOf<ImageView>()

    private val cats = listOf(
        R.drawable.cat1, R.drawable.cat2, R.drawable.cat3, R.drawable.cat4,
        R.drawable.cat5, R.drawable.cat6, R.drawable.cat7, R.drawable.cat8
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        mp = MediaPlayer.create(this, R.raw.audio)
        mp.isLooping = true
        mp.start()

        val ch = NotificationChannel("c", "Colonize", NotificationManager.IMPORTANCE_LOW)
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(ch)
        val notif = Notification.Builder(this, "c")
            .setContentTitle("Колонизация идёт")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build()
        startForeground(1, notif)

        spawnLoop()
    }

    private fun spawnLoop() {
        scope.launch {
            while (isActive) {
                spawnCat()
                delay(Random.nextLong(500, 2000))
            }
        }
    }

    private fun spawnCat() {
        val dm = resources.displayMetrics
        val img = ImageView(this)
        img.setImageResource(cats.random())

        val size = Random.nextInt(
            (dm.widthPixels * 0.65).toInt(),
            (dm.widthPixels * 0.9).toInt()
        )

        val lp = WindowManager.LayoutParams(
            size, size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP or Gravity.START
        lp.x = Random.nextInt(0, (dm.widthPixels - size).coerceAtLeast(1))
        lp.y = Random.nextInt(0, (dm.heightPixels - size).coerceAtLeast(1))

        wm.addView(img, lp)
        views.add(img)

        scope.launch {
            delay(8000)
            runCatching { wm.removeView(img) }
            views.remove(img)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        views.forEach { runCatching { wm.removeView(it) } }
        mp.stop(); mp.release()
        super.onDestroy()
    }
}
