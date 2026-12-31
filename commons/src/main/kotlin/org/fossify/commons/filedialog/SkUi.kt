package org.fossify.commons.filedialog

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.fossify.commons.extensions.baseConfig
import org.fossify.commons.helpers.UiRole
import org.fossify.commons.helpers.UiSize
import org.fossify.commons.helpers.uiColor
import org.fossify.commons.helpers.uiSize

/**
 * What the file dialog calls its colours, and which [UiRole] each one is. No colour is written here. The names are those of the sister apps' dialogs, so that a change made in
 * one can be carried over.
 */
enum class SkRole(private val role: UiRole) {
    ACCENT(UiRole.ACCENT),
    GROUND(UiRole.BACKGROUND),
    WARNING(UiRole.TEXT_WARNING),
    PROGRESS(UiRole.ACCENT),
    TEXT_NOTE(UiRole.TEXT_NOTE),
    TEXT_UNSET(UiRole.TEXT_WARNING),
    FIELD_FRAME(UiRole.FIELD_LINE),
    FIELD_TEXT(UiRole.FIELD_TEXT),
    FIELD_CURSOR(UiRole.FIELD_CURSOR),
    SELECTED_GROUND(UiRole.FIELD_SELECTION),
    PILL_FRAME(UiRole.BUTTON_FRAME),
    PILL_TEXT(UiRole.BUTTON_TEXT),
    PILL_GROUND(UiRole.BUTTON_GROUND),
    PILL_DESTRUCTIVE(UiRole.BUTTON_DESTRUCTIVE),
    SLIDER_TRACK(UiRole.SWITCH_OFF_OUTLINE),
    DIALOG_GROUND(UiRole.DIALOG_GROUND),
    DIALOG_FRAME(UiRole.DIALOG_FRAME),
    DIALOG_TITLE(UiRole.DIALOG_TITLE),
    DIALOG_TEXT(UiRole.DIALOG_TEXT),
    MENU_GROUND(UiRole.MENU_GROUND),
    MENU_FRAME(UiRole.MENU_FRAME),
    MENU_LABEL(UiRole.MENU_LABEL),
    LIST_PRIMARY(UiRole.LIST_TEXT),
    LIST_SECONDARY(UiRole.LIST_TEXT_SECONDARY),
    LIST_DIVIDER(UiRole.LIST_DIVIDER),
    FILTER_ON(UiRole.FILTER_ON),
    FILTER_OFF(UiRole.FILTER_OFF),
    FILTER_GLOW(UiRole.FILTER_GLOW),
    FILTER_BADGE(UiRole.FILTER_BADGE),
    FILTER_COUNT(UiRole.FILTER_COUNT),
    FILE_SURROUND(UiRole.FILE_SURROUND),
    FILE_SAVE(UiRole.FILE_SAVE),
    FILE_OPEN(UiRole.FILE_OPEN),
    FILE_DIRECTORY(UiRole.FILE_DIRECTORY),
    FILE_NAME(UiRole.FILE_NAME),
    FILE_BOX_FRAME(UiRole.FILE_BOX_FRAME),
    FILE_MARK(UiRole.FILE_MARK),
    FILE_BACK(UiRole.FILE_BACK),
    FILE_TOOL(UiRole.FILE_TOOL),
    FILE_ROW_LINE(UiRole.FILE_ROW_LINE),
    FILE_GRIP(UiRole.FILE_GRIP),
    SEARCH_NAME(UiRole.FILE_SEARCH_NAME),
    SEARCH_TAGS(UiRole.FILE_SEARCH_TAGS),
    SEARCH_REGEX(UiRole.FILE_SEARCH_REGEX),
    SEARCH_HOW(UiRole.FILE_SEARCH_HOW),
    FOUND_KINDS(UiRole.FOUND_KINDS),
    FOUND_CODES(UiRole.FOUND_CODES),
    FOUND_YEARS(UiRole.FOUND_YEARS),
    FOUND_DIRECTORIES(UiRole.FOUND_DIRECTORIES),
    FOUND_PICTURES(UiRole.FOUND_PICTURES),
    FOUND_VIDEOS(UiRole.FOUND_VIDEOS),
    FOUND_AUDIO(UiRole.FOUND_AUDIO),
    FOUND_DOCUMENTS(UiRole.FOUND_DOCUMENTS),
    FOUND_ARCHIVES(UiRole.FOUND_ARCHIVES),
    FOUND_APPS(UiRole.FOUND_APPS),
    FOUND_OTHER(UiRole.FOUND_OTHER);

    internal fun read(context: Context): Int = context.uiColor(role)
}

/** The measures of the dialog: in dp, hundredths of a dp, sp or per cent as said. The four with a [dimen] are set on the UI page. */
enum class SkSize(internal val default: Int, internal val hundredths: Boolean = false, internal val dimen: UiSize? = null) {
    HEADING_SIZE(20),
    HEADING_WEIGHT(700),
    LABEL_SIZE(16),
    NOTE_SIZE(13),
    PILL_MAIN(300, hundredths = true),
    PILL_REGULAR(125, hundredths = true),
    PILL_ROUNDNESS(100),
    DIALOG_FRAME(200, hundredths = true),
    DIALOG_RADIUS(20),
    FILTER_ON_FRAME(300, hundredths = true),
    FILTER_OFF_FRAME(125, hundredths = true),
    FILTER_GLOW(100),
    FILTER_DIM(38),
    FILTER_BAR(0, dimen = UiSize.FILTER_BAR),
    FILTER_BAR_CHOSEN(0, dimen = UiSize.FILTER_BAR_CHOSEN),
    FILTER_BADGE(0, dimen = UiSize.FILTER_BADGE),
    FILTER_CHIP(0, dimen = UiSize.FILTER_CHIP),
}

/** The colours and measures as they stand when the dialog opens, read once: the dialog asks for them on every frame. */
object SkUi {
    /** What the dialog itself remembers: the order, the looks, the directories used last. */
    const val DIALOG_PREFS = "file_dialog"

    private var colors: Map<SkRole, Color> = emptyMap()
    private var dimens: Map<SkSize, Int> = emptyMap()
    private var write: ((String) -> Unit)? = null

    /** How the filters of the search are arranged; kept with the UI page's settings, so that it travels in their export. */
    var filterLayout by mutableStateOf("")
        private set

    fun load(context: Context) {
        val app = context.applicationContext
        colors = SkRole.entries.associateWith { Color(it.read(context)) }
        dimens = SkSize.entries.mapNotNull { size -> size.dimen?.let { size to context.uiSize(it) } }.toMap()
        filterLayout = app.baseConfig.fileFilterLayout
        write = { app.baseConfig.fileFilterLayout = it }
        SkTagStore.path = app.baseConfig.tagListPath
    }

    fun color(role: SkRole): Color = colors.getValue(role)
    fun size(size: SkSize): Int = dimens[size] ?: size.default
    fun dp(size: SkSize): Dp = if (size.hundredths) (size.default / 100f).dp else size(size).dp

    fun storeFilterLayout(layout: String) {
        filterLayout = layout
        write?.invoke(layout)
    }
}

