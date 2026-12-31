package org.fossify.commons.sharedialog

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.WindowCompat
import org.fossify.commons.R
import org.fossify.commons.extensions.baseConfig
import org.fossify.commons.extensions.toast
import org.fossify.commons.filedialog.OpenFile
import org.fossify.commons.filedialog.OpenRequest
import org.fossify.commons.filedialog.SkFileKind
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

    // The windows that take their size from the screen, the share dialog's own excepted.
    private val fitted = mutableSetOf<AlertDialog>()

    // Registered here, under keys that stay the same: an answer still arrives when this activity had to be made anew
    // while the other app was in front.
    private var pickingFrom = ""
    private var isAdding = false
    private var onDestination: ((ShareDestination.Picked) -> Unit)? = null
    private var onPicture: ((Uri) -> Unit)? = null

    /** A destination that was to be added, and came before the dialog was there again. */
    internal var early: ShareDestination.Picked? = null

    private val destinations = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val waiting = onDestination
        onDestination = null
        val picked = ShareDestination.read(this, pickingFrom, result.resultCode, result.data)
        if (picked == null) return@registerForActivityResult
        if (waiting != null) waiting(picked) else if (isAdding) early = picked
    }

    private val pictures = registerForActivityResult(OpenFile()) { file ->
        val waiting = onPicture
        onPicture = null
        if (file != null) waiting?.invoke(file)
    }

    /**
     * Opens the chooser of [app]; [chosen] is called only when something was chosen. [current] is marked there as the present
     * choice; without one the destination is a new one.
     */
    internal fun pickDestination(app: String, current: String?, chosen: (ShareDestination.Picked) -> Unit) {
        pickingFrom = app
        isAdding = current == null
        onDestination = chosen
        // the app may have gone away, or not let us in
        runCatching { destinations.launch(ShareDestination.picking(app, current)) }.onFailure {
            onDestination = null
            toast(R.string.sk_share_app_gone)
        }
    }

    internal fun pickPicture(chosen: (Uri) -> Unit) {
        onPicture = chosen
        pictures.launch(OpenRequest(R.string.sk_files_share_icon, SkFileKind.PICTURE))
    }

    internal fun fit(dialog: AlertDialog) {
        fitted += dialog
        fitShareWindow(this, dialog)
    }

    override fun attachBaseContext(newBase: Context) {
        // as BaseSimpleActivity does for every other screen
        val english = newBase.baseConfig.useEnglish && !isTiramisuPlus()
        super.attachBaseContext(if (english) MyContextWrapper(newBase).wrap(newBase, "en") else newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pickingFrom = savedInstanceState?.getString(KEY_APP).orEmpty()
        isAdding = savedInstanceState?.getBoolean(KEY_ADDING) == true
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        val send = IntentCompat.getParcelableExtra(intent, EXTRA_SEND, Intent::class.java)
        if (send == null) finish() else ShareDialog.show(this, send)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // measured by the new screen once it is laid out
        window.decorView.post {
            shown?.refit()
            fitted.retainAll { it.isShowing }
            fitted.forEach { fitShareWindow(this, it) }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_APP, pickingFrom)
        outState.putBoolean(KEY_ADDING, isAdding)
    }

    override fun onDestroy() {
        shown?.drop()
        super.onDestroy()
    }

    internal companion object : OwnShareDialog {
        private const val EXTRA_SEND = "send"
        private const val KEY_APP = "picking_from"
        private const val KEY_ADDING = "adding"

        override fun share(activity: Activity, send: Intent): Boolean {
            activity.startActivity(Intent(activity, ShareDialogActivity::class.java).putExtra(EXTRA_SEND, send))
            return true
        }
    }
}
