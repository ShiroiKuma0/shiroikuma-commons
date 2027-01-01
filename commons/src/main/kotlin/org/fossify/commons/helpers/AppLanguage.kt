package org.fossify.commons.helpers

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import org.fossify.commons.extensions.baseConfig
import java.util.Locale

/**
 * Fork addition (7.1.3-sk12): the language an app lets its user choose, for the screens that stand in the commons: the file
 * dialog, the share dialog, About, the blocked numbers and the others. An app with such a setting gives [tag] once, in its
 * `Application.onCreate`; without it every screen speaks the language of the phone, as before.
 */
object AppLanguage {
    /**
     * The chosen language as a BCP 47 tag ("ja", "cs"); null or empty: the language of the phone. Asked for each time a screen
     * opens, with a context that has no application context yet: read the preferences straight from it.
     */
    @Volatile
    var tag: ((Context) -> String?)? = null
}

/** For an activity's attachBaseContext: this context in the app's own language, or in English where that switch is on. */
internal fun Context.inAppLanguage(): Context {
    val tag = AppLanguage.tag?.invoke(this)
    if (!tag.isNullOrEmpty()) {
        // the language alone: everything else goes on following the phone when it is folded or turned
        val language = Configuration().apply {
            fontScale = 0f
            setLocales(LocaleList(Locale.forLanguageTag(tag)))
        }
        return createConfigurationContext(language)
    }
    return if (baseConfig.useEnglish && !isTiramisuPlus()) MyContextWrapper(this).wrap(this, "en") else this
}
