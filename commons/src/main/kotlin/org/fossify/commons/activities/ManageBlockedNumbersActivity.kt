package org.fossify.commons.activities

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.fossify.commons.R
import org.fossify.commons.compose.alert_dialog.rememberAlertDialogState
import org.fossify.commons.compose.extensions.enableEdgeToEdgeSimple
import org.fossify.commons.compose.extensions.onEventValue
import org.fossify.commons.compose.screens.ManageBlockedNumbersScreen
import org.fossify.commons.compose.theme.AppThemeSurface
import org.fossify.commons.dialogs.AddOrEditBlockedNumberAlertDialog
import org.fossify.commons.dialogs.ExportBlockedNumbersDialog
import org.fossify.commons.extensions.*
import org.fossify.commons.helpers.*
import org.fossify.commons.models.BlockedNumber
import java.io.FileOutputStream

class ManageBlockedNumbersActivity : BaseSimpleActivity() {

    private val config by lazy { baseConfig }

    private val blockedNumberMimeTypes = buildList {
        add("text/plain")
        if (!isQPlus()) {
            add("application/octet-stream")
        }
    }.toTypedArray()

    private val blockedNumberEndings = setOf(BLOCKED_NUMBERS_EXPORT_EXTENSION.removePrefix("."))

    private val openDocument = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            tryImportBlockedNumbersFromFile(uri)
        }
    }

    private val createDocument = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            exportBlockedNumbersTo(uri)
        }
    }

    // Fork (sk7): the app's own file dialog, where it gave one (OwnDialogs)
    private val ownOpen = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        OwnDialogs.filesFor(this)?.picked(result.resultCode, result.data)?.let(::tryImportBlockedNumbersFromFile)
    }

    private val ownSave = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        OwnDialogs.filesFor(this)?.picked(result.resultCode, result.data)?.let(::exportBlockedNumbersTo)
    }

    /** Opens the app's own dialog; false where there is none, or it declined, or it could not be started. */
    private fun launchOwn(launcher: ActivityResultLauncher<Intent>, dialog: OwnFileDialog.() -> Intent?): Boolean = try {
        OwnDialogs.filesFor(this)?.dialog()?.let { launcher.launch(it) } != null
    } catch (_: Exception) {
        false
    }

    override fun getAppIconIDs() = intent.getIntegerArrayListExtra(APP_ICON_IDS) ?: ArrayList()

    override fun getAppLauncherName() = intent.getStringExtra(APP_LAUNCHER_NAME) ?: ""

    override fun getRepositoryName() = null

    private val manageBlockedNumbersViewModel by viewModels<ManageBlockedNumbersViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdgeSimple()
        setContent {
            val context = LocalContext.current
            val blockedNumbers by manageBlockedNumbersViewModel.blockedNumbers.collectAsStateWithLifecycle()
            LaunchedEffect(blockedNumbers) {
                if (blockedNumbers?.any { blockedNumber -> blockedNumber.number.isBlockedNumberPattern() } == true) {
                    maybeSetDefaultCallerIdApp()
                }
            }
            val isBlockingHiddenNumbers by config.isBlockingHiddenNumbers.collectAsStateWithLifecycle(initialValue = config.blockHiddenNumbers)
            val isBlockingUnknownNumbers by config.isBlockingUnknownNumbers.collectAsStateWithLifecycle(initialValue = config.blockUnknownNumbers)
            val showCheckmarksOnSwitches by config.showCheckmarksOnSwitchesFlow.collectAsStateWithLifecycle(initialValue = config.showCheckmarksOnSwitches)
            val isDialer = remember {
                // shiroikuma: our Phone fork's app id is shiroikuma.denwa (not org.fossify.phone), so the
                // upstream startsWith check was false — mislabelling the block switches as "messages".
                val appId = config.appId.removeSuffix(".debug")
                appId == "org.fossify.phone" || appId == "shiroikuma.denwa"
            }
            val isDefaultDialer: Boolean = onEventValue {
                context.isDefaultDialer()
            }

            AppThemeSurface {
                var clickedBlockedNumber by remember { mutableStateOf<BlockedNumber?>(null) }
                val addBlockedNumberDialogState = rememberAlertDialogState()

                addBlockedNumberDialogState.DialogMember {
                    AddOrEditBlockedNumberAlertDialog(
                        alertDialogState = addBlockedNumberDialogState,
                        blockedNumber = clickedBlockedNumber,
                        deleteBlockedNumber = { blockedNumber ->
                            deleteBlockedNumber(blockedNumber)
                            updateBlockedNumbers()
                        }
                    ) { blockedNumber ->
                        addBlockedNumber(blockedNumber)
                        clickedBlockedNumber = null
                        updateBlockedNumbers()
                    }
                }

                ManageBlockedNumbersScreen(
                    goBack = ::finish,
                    onAdd = {
                        clickedBlockedNumber = null
                        addBlockedNumberDialogState.show()
                    },
                    onImportBlockedNumbers = ::tryImportBlockedNumbers,
                    onExportBlockedNumbers = ::tryExportBlockedNumbers,
                    setAsDefault = ::maybeSetDefaultCallerIdApp,
                    isDialer = isDialer,
                    hasGivenPermissionToBlock = isDefaultDialer,
                    isBlockUnknownSelected = isBlockingUnknownNumbers,
                    showCheckmarksOnSwitches = showCheckmarksOnSwitches,
                    onBlockUnknownSelectedChange = { isChecked ->
                        config.blockUnknownNumbers = isChecked
                        onCheckedSetCallerIdAsDefault(isChecked)
                    },
                    isHiddenSelected = isBlockingHiddenNumbers,
                    onHiddenSelectedChange = { isChecked ->
                        config.blockHiddenNumbers = isChecked
                        onCheckedSetCallerIdAsDefault(isChecked)
                    },
                    blockedNumbers = blockedNumbers,
                    onDelete = { selectedKeys ->
                        deleteBlockedNumbers(blockedNumbers, selectedKeys)
                    },
                    onEdit = { blockedNumber ->
                        clickedBlockedNumber = blockedNumber
                        addBlockedNumberDialogState.show()
                    },
                    onCopy = { blockedNumber ->
                        copyToClipboard(blockedNumber.number)
                    }
                )
            }
        }
    }

    private fun deleteBlockedNumbers(
        blockedNumbers: ImmutableList<BlockedNumber>?,
        selectedKeys: Set<Long>
    ) {
        if (blockedNumbers.isNullOrEmpty()) return
        blockedNumbers.filter { blockedNumber -> selectedKeys.contains(blockedNumber.id) }
            .forEach { blockedNumber ->
                deleteBlockedNumber(blockedNumber.number)
            }
        manageBlockedNumbersViewModel.updateBlockedNumbers()
    }

    private fun tryImportBlockedNumbers() {
        val request = OwnFileRequest(R.string.import_blocked_numbers, blockedNumberEndings, blockedNumberMimeTypes.toList())
        if (launchOwn(ownOpen) { open(this@ManageBlockedNumbersActivity, request) }) return
        try {
            openDocument.launch(blockedNumberMimeTypes)
        } catch (_: ActivityNotFoundException) {
            toast(R.string.system_service_disabled, Toast.LENGTH_LONG)
        } catch (e: Exception) {
            showErrorToast(e)
        }
    }

    private fun tryImportBlockedNumbersFromFile(uri: Uri) {
        when (uri.scheme) {
            "file" -> importBlockedNumbers(uri.path!!)
            "content" -> {
                val tempFile = getTempFile("blocked", "blocked_numbers.txt")
                if (tempFile == null) {
                    toast(R.string.unknown_error_occurred)
                    return
                }

                try {
                    val inputStream = contentResolver.openInputStream(uri)
                    val out = FileOutputStream(tempFile)
                    inputStream!!.copyTo(out)
                    importBlockedNumbers(tempFile.absolutePath)
                } catch (e: Exception) {
                    showErrorToast(e)
                }
            }

            else -> toast(R.string.invalid_file_format)
        }
    }

    private fun importBlockedNumbers(path: String) {
        ensureBackgroundThread {
            val result = BlockedNumbersImporter(this).importBlockedNumbers(path)
            toast(
                when (result) {
                    BlockedNumbersImporter.ImportResult.IMPORT_OK -> R.string.importing_successful
                    BlockedNumbersImporter.ImportResult.IMPORT_FAIL -> R.string.no_items_found
                }
            )
            updateBlockedNumbers()
        }
    }

    private fun updateBlockedNumbers() {
        manageBlockedNumbersViewModel.updateBlockedNumbers()
    }

    private fun onCheckedSetCallerIdAsDefault(isChecked: Boolean) {
        if (isChecked) {
            maybeSetDefaultCallerIdApp()
            handlePermission(PERMISSION_READ_CONTACTS) {
                if (!it) toast(R.string.no_contacts_permission)
            }
        }
    }

    private fun maybeSetDefaultCallerIdApp() {
        // shiroikuma: recognise our Phone fork's app id (shiroikuma.denwa) too, so it actually requests
        // the call-screening role from this screen instead of being gated out by the upstream id check.
        val appId = baseConfig.appId.removeSuffix(".debug")
        if (isQPlus() && (appId == "org.fossify.phone" || appId == "shiroikuma.denwa")) {
            setDefaultCallerIdApp()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, resultData: Intent?) {
        super.onActivityResult(requestCode, resultCode, resultData)
        when {
            requestCode == REQUEST_CODE_SET_DEFAULT_DIALER && isDefaultDialer() -> {
                updateBlockedNumbers()
            }

            requestCode == REQUEST_CODE_SET_DEFAULT_CALLER_ID && resultCode != RESULT_OK -> {
                toast(R.string.must_make_default_caller_id_app, length = Toast.LENGTH_LONG)
                baseConfig.blockUnknownNumbers = false
                baseConfig.blockHiddenNumbers = false
            }
        }
    }

    private fun exportBlockedNumbersTo(uri: Uri) {
        ensureBackgroundThread {
            val blockedNumbers = getBlockedNumbers()
            if (blockedNumbers.isEmpty()) {
                toast(R.string.no_entries_for_exporting)
            } else {
                // Opened only now, so that a file being replaced is not emptied for nothing. A real path is opened
                // as a file: the resolver does not cut the old one off, and a longer one would keep its end.
                val outputStream = try {
                    if (uri.scheme == "file") FileOutputStream(uri.path!!) else contentResolver.openOutputStream(uri)
                } catch (e: Exception) {
                    showErrorToast(e)
                    return@ensureBackgroundThread
                }
                BlockedNumbersExporter.exportBlockedNumbers(blockedNumbers, outputStream) {
                    toast(
                        when (it) {
                            ExportResult.EXPORT_OK -> R.string.exporting_successful
                            else -> R.string.exporting_failed
                        }
                    )
                }
            }
        }
    }

    private fun tryExportBlockedNumbers() {
        // Our own dialog has the name field in it, so the dialog that asks for the name is left out.
        val name = "${getString(R.string.blocked_numbers)}_${getCurrentFormattedDateTime()}$BLOCKED_NUMBERS_EXPORT_EXTENSION"
        val request = OwnFileRequest(R.string.export_blocked_numbers, blockedNumberEndings, listOf("text/plain"), name)
        if (launchOwn(ownSave) { save(this@ManageBlockedNumbersActivity, request) }) return

        ExportBlockedNumbersDialog(
            activity = this,
            path = baseConfig.lastBlockedNumbersExportPath,
            hidePath = true
        ) { file ->
            try {
                createDocument.launch(file.name)
            } catch (_: ActivityNotFoundException) {
                toast(R.string.system_service_disabled, Toast.LENGTH_LONG)
            } catch (e: Exception) {
                showErrorToast(e)
            }
        }
    }

    internal class ManageBlockedNumbersViewModel(
        private val application: Application
    ) : AndroidViewModel(application) {


        private val _blockedNumbers: MutableStateFlow<ImmutableList<BlockedNumber>?> = MutableStateFlow(null)
        val blockedNumbers = _blockedNumbers.asStateFlow()

        init {
            updateBlockedNumbers()
        }

        fun updateBlockedNumbers() {
            viewModelScope.launch {
                withContext(Dispatchers.IO) {
                    application.getBlockedNumbersWithContact { list ->
                        _blockedNumbers.update { list.toImmutableList() }
                    }
                }
            }
        }
    }
}
