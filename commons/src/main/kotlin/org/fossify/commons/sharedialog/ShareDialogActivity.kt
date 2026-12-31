package org.fossify.commons.sharedialog

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.WindowCompat
import org.fossify.commons.extensions.baseConfig
import org.fossify.commons.helpers.MyContextWrapper
import org.fossify.commons.helpers.OwnShareDialog
import org.fossify.commons.helpers.isTiramisuPlus

/**
 * The see-through activity the share dialog stands in, over whatever screen shares something: a Compose screen can open it as
 * well as one of Views, and the answer of another app that was asked for a destination arrives here. Like the file dialog's it is
 * never rebuilt for a change of the screen (its configChanges), and it goes when the dialog goes.
 */
class ShareDialogActivity : AppCompatActivity() {
    internal var shown: ShareDialog? = null

    override fun attachBaseContext(newBase: Context) {
        // as BaseSimpleActivity does for every other screen
        val english = newBase.baseConfig.useEnglish && !isTiramisuPlus()
        super.attachBaseContext(if (english) MyContextWrapper(newBase).wrap(newBase, "en") else newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        val send = IntentCompat.getParcelableExtra(intent, EXTRA_SEND, Intent::class.java)
        if (send == null) finish() else ShareDialog.show(this, send)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // measured by the new screen once it is laid out
        window.decorView.post { shown?.refit() }
    }

    override fun onDestroy() {
        shown?.drop()
        super.onDestroy()
    }

    internal companion object : OwnShareDialog {
        private const val EXTRA_SEND = "send"

        override fun share(activity: Activity, send: Intent): Boolean {
            activity.startActivity(Intent(activity, ShareDialogActivity::class.java).putExtra(EXTRA_SEND, send))
            return true
        }
    }
}
