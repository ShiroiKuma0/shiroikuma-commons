package org.fossify.commons.filedialog

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContract
import androidx.annotation.StringRes
import org.fossify.commons.R

// The three ways the app asks for a place on the disk: a file to save, a file to open, a directory. They stand in the place of
// Android's own contracts in registerForActivityResult, and always open our own dialog (FileDialogActivity), which asks for the
// access to all files where it is missing. What comes back is a "file:" address; SkFiles also takes the "content:" ones stored
// earlier. Nothing else in the app may open a picker.

/**
 * A kind of file the app opens and saves: the name shown for it ([label]; 0 shows the endings), its [endings] in small letters
 * without the dot (none: every file), and the [mimes], by which a kind of pictures is known. An app makes its own beside the ones here.
 */
class SkFileKind(@StringRes val label: Int, val endings: Set<String>, val mimes: Array<String>) {
    /** Asks for pictures or videos only: the list begins with tiles then. */
    val isPictures: Boolean get() = mimes.isNotEmpty() && mimes.all { it.startsWith("image/") || it.startsWith("video/") }

    fun takes(name: String): Boolean = endings.isEmpty() || SkFiles.ending(name) in endings

    /** [name] with this kind's ending, added where it was left out: without it the file could not be opened again. */
    fun named(name: String): String = if (takes(name)) name else name.trimEnd('.') + "." + endings.first()

    fun shown(context: Context): String = if (label != 0) context.getString(label) else endings.joinToString(", ") { ".$it" }

    companion object {
        val ORG = SkFileKind(R.string.sk_files_kind_org, setOf("org"), arrayOf("*/*"))
        val FONT = SkFileKind(R.string.sk_files_kind_font, setOf("ttf", "otf", "ttc"), arrayOf("*/*"))
        val PICTURE = SkFileKind(
            R.string.sk_files_kind_picture, setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "avif"), arrayOf("image/*")
        )
        val SOUND = SkFileKind(
            R.string.sk_files_kind_sound,
            setOf("mp3", "ogg", "oga", "opus", "m4a", "aac", "wav", "flac", "amr", "mid", "midi", "3gp", "mka"), arrayOf("audio/*")
        )
    }
}

/** A file to be saved: what it is ([what]), the [name] offered, and where to begin — null: where the dialog was used last. */
class SaveRequest(@StringRes val what: Int, val kind: SkFileKind, val name: String, val start: Uri? = null)

/** A file to be opened, of one [kind]. */
class OpenRequest(@StringRes val what: Int, val kind: SkFileKind, val start: Uri? = null)

/** A directory to be chosen. */
class DirectoryRequest(@StringRes val what: Int, val start: Uri? = null)

/** The file or directory the dialog answered with. */
internal fun picked(resultCode: Int, intent: Intent?): Uri? = allPicked(resultCode, intent).firstOrNull()

internal fun allPicked(resultCode: Int, intent: Intent?): List<Uri> {
    if (resultCode != Activity.RESULT_OK || intent == null) return emptyList()
    intent.getStringArrayExtra(FileDialogActivity.EXTRA_PICKED)?.let { return it.map(Uri::parse) }
    val clip = intent.clipData
    val several = if (clip == null) emptyList() else (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).uri }
    return several.ifEmpty { listOfNotNull(intent.data) }
}

/** Where the file is saved; a file that was there may be written over, which was asked. */
class SaveFile : ActivityResultContract<SaveRequest, Uri?>() {
    override fun createIntent(context: Context, input: SaveRequest) =
        FileDialogActivity.intent(context, SkFileMode.SAVE, input.what, input.start, input.kind, input.name)

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? = picked(resultCode, intent)
}

class OpenFile : ActivityResultContract<OpenRequest, Uri?>() {
    override fun createIntent(context: Context, input: OpenRequest) =
        FileDialogActivity.intent(context, SkFileMode.OPEN, input.what, input.start, input.kind)

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? = picked(resultCode, intent)
}

/** Several files of one kind at once; empty when nothing was chosen. */
class OpenFiles : ActivityResultContract<OpenRequest, List<Uri>>() {
    override fun createIntent(context: Context, input: OpenRequest) =
        FileDialogActivity.intent(context, SkFileMode.OPEN, input.what, input.start, input.kind, several = true)

    override fun parseResult(resultCode: Int, intent: Intent?): List<Uri> = allPicked(resultCode, intent)
}

class ChooseDirectory : ActivityResultContract<DirectoryRequest, Uri?>() {
    override fun createIntent(context: Context, input: DirectoryRequest) =
        FileDialogActivity.intent(context, SkFileMode.DIRECTORY, input.what, input.start)

    override fun parseResult(resultCode: Int, intent: Intent?): Uri? = picked(resultCode, intent)
}
