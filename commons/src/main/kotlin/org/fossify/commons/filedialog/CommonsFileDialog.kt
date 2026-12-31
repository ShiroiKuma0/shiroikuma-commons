package org.fossify.commons.filedialog

import android.content.Context
import android.content.Intent
import android.net.Uri
import org.fossify.commons.helpers.OwnFileDialog
import org.fossify.commons.helpers.OwnFileRequest

/** The commons' file dialog for the places where the commons itself saves or opens something. */
internal object CommonsFileDialog : OwnFileDialog {
    override fun save(context: Context, request: OwnFileRequest) = intent(context, SkFileMode.SAVE, request)

    override fun open(context: Context, request: OwnFileRequest) = intent(context, SkFileMode.OPEN, request)

    override fun picked(resultCode: Int, data: Intent?): Uri? = org.fossify.commons.filedialog.picked(resultCode, data)

    // Null where the access to all files cannot be had: the place that asks has Android's picker for that.
    private fun intent(context: Context, mode: SkFileMode, request: OwnFileRequest): Intent? {
        if (!FileDialogActivity.serves(context)) return null
        val kind = SkFileKind(0, request.endings, request.mimes.toTypedArray())
        return FileDialogActivity.intent(context, mode, request.what, null, kind, request.name)
    }
}
