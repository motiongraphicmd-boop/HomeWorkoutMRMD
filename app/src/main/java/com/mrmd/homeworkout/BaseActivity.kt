package com.mrmd.homeworkout

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.widget.FrameLayout
import android.window.OnBackInvokedDispatcher
import com.google.android.gms.ads.AdView

/** Base screen: applies the chosen language, handles edge-to-edge insets, back button and banner lifecycle. */
abstract class BaseActivity : Activity() {
    private var banner: AdView? = null
    private var backCallback: Any? = null

    val prefs: Prefs by lazy { Prefs(this) }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(Lang.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Lang.resolve(this)
        window.statusBarColor = C.BG
        window.navigationBarColor = C.WHITE
        if (Build.VERSION.SDK_INT >= 33) {
            val cb = android.window.OnBackInvokedCallback {
                if (!handleBack()) finish()
            }
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb)
            backCallback = cb
        }
    }

    /** Return true if the back press was handled by the screen. */
    open fun handleBack(): Boolean = false

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (!handleBack()) {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    /** Sets the root view and pads it for system bars on Android 15+ (edge-to-edge). */
    fun setRoot(root: View) {
        setContentView(root)
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener { v, insets ->
                val b = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                v.setPadding(b.left, b.top, b.right, b.bottom)
                insets
            }
            root.requestApplyInsets()
        }
    }

    fun attachBanner(container: FrameLayout) {
        AdsManager.loadBanner(this, container) { banner = it }
    }

    override fun onPause() {
        banner?.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        banner?.resume()
    }

    override fun onDestroy() {
        banner?.destroy()
        banner = null
        if (Build.VERSION.SDK_INT >= 33) {
            val cb = backCallback
            if (cb is android.window.OnBackInvokedCallback) {
                onBackInvokedDispatcher.unregisterOnBackInvokedCallback(cb)
            }
        }
        super.onDestroy()
    }

    fun dialog(): AlertDialog.Builder =
        AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog_Alert)

    fun confirm(title: String, message: String, yes: String, onYes: () -> Unit) {
        dialog()
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(yes) { _, _ -> onYes() }
            .setNegativeButton(tr("Cancel", "إلغاء"), null)
            .show()
    }
}
