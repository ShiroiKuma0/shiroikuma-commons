package org.fossify.commons.helpers

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes

/**
 * Fork addition (7.1.3-sk7): the app's own file dialog and share dialog, for the places where the commons
 * itself saves, opens or shares something. The app sets them once, in its `Application.onCreate` — not in an
 * activity, so that they are there again when the process is started anew under a waiting result. Where one is
 * null, or declines, Android's picker or share sheet opens as in stock Commons.
 */
object OwnDialogs {
    @Volatile
    var files: OwnFileDialog? = null

    @Volatile
    var share: OwnShareDialog? = null
}

/**
 * What the commons asks a file dialog for. [what] is the line saying what the file is for, [endings] are the
 * endings of its kind in small letters without the dot, [mimes] the same for Android's picker, [name] the full
 * name offered when saving (empty when opening).
 */
class OwnFileRequest(
    @StringRes val what: Int,
    val endings: Set<String>,
    val mimes: List<String>,
    val name: String = "",
)

interface OwnFileDialog {
    /** The intent that opens the dialog for saving a file, started for a result; null: Android's picker. */
    fun save(context: Context, request: OwnFileRequest): Intent?

    /** The intent that opens the dialog for opening one file, started for a result; null: Android's picker. */
    fun open(context: Context, request: OwnFileRequest): Intent?

    /** The file that was chosen, as a "file:" or a "content:" address; null when nothing was. */
    fun picked(resultCode: Int, data: Intent?): Uri?
}

fun interface OwnShareDialog {
    /**
     * Shows the dialog for [send], an ACTION_SEND or ACTION_SEND_MULTIPLE intent with a text or with files.
     * Called on the main thread, with any activity: the About screen, for one, is not a BaseSimpleActivity.
     * False: not shown, and Android's sheet opens instead.
     */
    fun share(activity: Activity, send: Intent): Boolean
}
