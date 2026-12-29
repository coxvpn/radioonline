package ir.radioonline.app

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** Forces Persian locale and right-to-left layout for the whole app. */
class RadioApp : Application() {

    override fun attachBaseContext(base: Context) {
        val locale = Locale("fa", "IR")
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        super.attachBaseContext(base.createConfigurationContext(config))
    }
}
