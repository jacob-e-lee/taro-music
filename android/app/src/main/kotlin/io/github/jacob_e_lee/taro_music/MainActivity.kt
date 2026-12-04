package io.github.jacob_e_lee.taro_music

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine

class MainActivity : FlutterActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Start loading the page now instead of when Flutter asks for the view (~0.5 s later).
        prewarmedWebView?.destroy()
        prewarmedWebView = YtmWebView(this)
    }

    // The window asks for 60 Hz by default, which caps scrolling and drags on a 90/120 Hz screen.
    // Ask for the best rate only while touching and for a moment after (flings, the sheet settling);
    // idle, e.g. while music plays, stays at 60 Hz to save battery.
    private var fast = false
    private val slowDown = Runnable { setRefreshRate(false) }

    private fun setRefreshRate(high: Boolean) {
        if (fast == high) return
        fast = high
        val best = display?.supportedModes?.maxOfOrNull { it.refreshRate } ?: return
        window.attributes = window.attributes.also { it.preferredRefreshRate = if (high) best else 60f }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        window.decorView.removeCallbacks(slowDown)
        setRefreshRate(true)
        if (ev.actionMasked == MotionEvent.ACTION_UP || ev.actionMasked == MotionEvent.ACTION_CANCEL) {
            window.decorView.postDelayed(slowDown, 2000)
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        flutterEngine.plugins.add(YtmWebViewPlugin())
        startForegroundService(Intent(this, KeepAliveService::class.java))
    }
}
