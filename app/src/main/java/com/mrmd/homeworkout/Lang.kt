package com.mrmd.homeworkout

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

/** Language handling: the app supports English and Arabic (RTL). */
object Lang {
    @Volatile
    var ar: Boolean = false
        private set

    fun resolve(context: Context): Locale {
        val pref = Prefs(context).lang
        val locale = when (pref) {
            "ar" -> Locale.forLanguageTag("ar")
            "en" -> Locale.ENGLISH
            else -> {
                val sys = Resources.getSystem().configuration.locales[0]
                if (sys.language == "ar") Locale.forLanguageTag("ar") else Locale.ENGLISH
            }
        }
        ar = locale.language == "ar"
        return locale
    }

    fun wrap(context: Context): Context {
        val locale = resolve(context)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}

/** Returns the English or Arabic text depending on the current app language. */
fun tr(en: String, ar: String): String = if (Lang.ar) ar else en
