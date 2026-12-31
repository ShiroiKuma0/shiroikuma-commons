package org.fossify.commons.filedialog

import android.Manifest
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.fossify.commons.R
import org.fossify.commons.databinding.DialogMessageBinding
import org.fossify.commons.extensions.getAlertDialogBuilder
import org.fossify.commons.extensions.setupDialogStuff
import org.fossify.commons.helpers.isRPlus

private const val SETTLED_MS = 600L

/** “All files access” (MANAGE_EXTERNAL_STORAGE), which the file dialog needs and only the app itself can declare. */
object FilesAccess {
    private const val KEY_REFUSED = "access_refused"

    val granted: Boolean get() = SkFiles.allowed

    /**
     * Asks for the access when the app is started and does not have it (black-yellow-theme skill, “All files access is
     * requested at the start”). One call, in `onCreate` of the app's first screen. [why] is one sentence that says what this
     * app needs the access for.
     *
     * Once for each start, also when the phone is folded or turned meanwhile. It waits until the screen has been in front by
     * itself for a moment: after a first-run page, another dialog or a permission request, never over a call or the lock
     * screen. It does not ask when another app opened the screen to share or to show something.
     */
    fun askAtStart(activity: ComponentActivity, @StringRes why: Int = R.string.sk_files_access_start) {
        val action = activity.intent?.action
        val byHand = action == null || action == Intent.ACTION_MAIN
        if (granted || !byHand || !declared(activity)) return
        val start = ViewModelProvider(activity)[Start::class.java]
        if (!start.asked) activity.lifecycle.addObserver(Asking(activity, why, start))
    }

    /** Opens Android's page for this access: the app's own, else the list of all apps. False where there is neither. */
    fun openPage(context: Context): Boolean = isRPlus() && listOf(
        Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.fromParts("package", context.packageName, null)),
        Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION),
    ).any { page -> runCatching { context.startActivity(page) }.isSuccess }

    internal fun declared(context: Context): Boolean = isRPlus() && runCatching {
        context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions
    }.getOrNull().orEmpty().contains(Manifest.permission.MANAGE_EXTERNAL_STORAGE)

    private fun prefs(context: Context) = context.getSharedPreferences(SkUi.DIALOG_PREFS, Context.MODE_PRIVATE)

    /** Asked and not given: Android's picker comes from then on, until the access is there. */
    internal fun refused(context: Context) = prefs(context).getBoolean(KEY_REFUSED, false)

    internal fun keepRefused(context: Context) = prefs(context).edit().putBoolean(KEY_REFUSED, true).apply()

    /** Lives as long as one start of the screen: through a fold or a turn, not longer. */
    internal class Start : ViewModel() {
        var asked = false
    }

    private class Asking(
        private val activity: ComponentActivity,
        @StringRes private val why: Int,
        private val start: Start,
    ) : DefaultLifecycleObserver, ViewTreeObserver.OnWindowFocusChangeListener {
        private val screen get() = activity.window.decorView
        private val ask = Runnable { askNow() }
        private var dialog: AlertDialog? = null

        override fun onResume(owner: LifecycleOwner) {
            screen.viewTreeObserver.addOnWindowFocusChangeListener(this)
            soon()
        }

        override fun onPause(owner: LifecycleOwner) {
            screen.viewTreeObserver.removeOnWindowFocusChangeListener(this)
            screen.removeCallbacks(ask)
        }

        // Folded or turned while it is open: the rebuilt screen asks anew.
        override fun onDestroy(owner: LifecycleOwner) {
            dialog?.setOnDismissListener(null)
            dialog?.dismiss()
        }

        override fun onWindowFocusChanged(hasFocus: Boolean) = soon()

        private fun soon() {
            screen.removeCallbacks(ask)
            screen.postDelayed(ask, SETTLED_MS)
        }

        private fun askNow() {
            if (start.asked || dialog != null || !activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return
            if (granted) {
                start.asked = true
                return
            }
            if (!screen.hasWindowFocus() || isBusy()) return
            val view = DialogMessageBinding.inflate(activity.layoutInflater, null, false)
            view.message.setText(why)
            val builder = activity.getAlertDialogBuilder()
                .setPositiveButton(R.string.sk_files_access_yes) { _, _ -> openPage(activity) }
                .setNegativeButton(R.string.sk_files_access_later, null)
            activity.setupDialogStuff(
                view.root, builder, titleText = activity.getString(R.string.sk_files_access), cancelOnTouchOutside = false
            ) { opened ->
                dialog = opened
                opened.setOnDismissListener {
                    start.asked = true
                    keepRefused(activity)
                }
            }
        }

        private fun isBusy(): Boolean {
            val locked = activity.getSystemService(KeyguardManager::class.java)?.isKeyguardLocked == true
            val sound = activity.getSystemService(AudioManager::class.java)?.mode ?: AudioManager.MODE_NORMAL
            return locked || sound != AudioManager.MODE_NORMAL
        }
    }
}
