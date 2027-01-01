# Changelog — 白い熊 Commons

The history of the 白い熊 fork of Fossify Commons, newest on top. A version is `<upstream tag>-sk<N>`:
the upstream release it is built on, and our own counter on that base. Upstream Fossify Commons keeps no
changelog file; its notes are its releases at https://github.com/FossifyOrg/Commons/releases.

## 7.1.3-sk13 — 2027-01-01

### 白い熊 Commons

- **“During the day at hh:mm”**, a reminder's time on an all-day event or task, is chosen in our own time picker instead of Android's clock. It begins at the time already set; Android's clock did not.
- Removed: `getTimePickerDialogTheme` and `getDatePickerDialogTheme`, which nothing uses any more.
- Published as `org.fossify:commons:7.1.3-sk13`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk12 — 2027-01-01

### 白い熊 Commons

- **The screens of the commons follow the app's own language**, where an app has such a setting: the file dialog, the share dialog, About, the blocked numbers, the app lock and the others. The app sets `AppLanguage.tag` once in its `Application.onCreate`; without it nothing changes.
- **A file is never created outside the chosen directory**: `SkFiles.createIn` refuses a name such as `../x`.
- **A name that is taken gets a number** in `SkFiles.createIn`, “name (1).zip”, as in Android's own directories. Until now no file was created. The result carries the name that was given.
- Published as `org.fossify:commons:7.1.3-sk12`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk11 — 2027-01-01

### 白い熊 Commons

- **Only the file dialog and the share dialog of the commons are used.** They always open, also with the pill-shaped dialog buttons switched off. Android's file picker and share sheet no longer come in their place.
- **Without the access to all files** the file dialog asks for it each time something is saved or opened. “Not now” closes it, and nothing is chosen. Below Android 11, which has no such access, no file can be chosen.
- **A sound of one's own** for a ringtone or a reminder is chosen in the file dialog too. The app gets its address in the phone's media list.
- **The Japanese title of the access request** is the short 「全ファイルへのアクセス」.
- Removed: `OwnDialogs` with `OwnFileDialog`, `OwnFileRequest` and `OwnShareDialog`, `ExportSettingsDialog`, `ExportBlockedNumbersDialog`, the string `sk_files_access_no`, and the second argument of `openShare`. An app that used one of them drops it.
- Published as `org.fossify:commons:7.1.3-sk11`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk10 — 2027-01-01

### 白い熊 Commons

- A file out of any mail with a fixed receiver goes to a direct target with its own type. Until now only a mail of the type `message/…` was recognised; one that called itself `text/plain`, for example, passed that on.
- Nothing to do in an app that has moved to `7.1.3-sk8` or `-sk9`: only the pin.
- Published as `org.fossify:commons:7.1.3-sk10`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk9 — 2026-12-31

### 白い熊 Commons

- **Folding, unfolding or turning the phone** also refits the editor of a share pill, the list of installed apps and the colour picker; they stay open with everything entered so far.
- **A picture or a destination being chosen in another app** is awaited under a fixed key. A new destination still arrives when Android had to end the app meanwhile.
- **Spoken names** for the icon tiles, the swatches and the recent colours (“Icon 1”, “Colour 1”), in English and Japanese.
- **Violet is no longer among the swatches**, in the editor of a share pill and in its colour picker: eight stay. A pill that has violet keeps it.
- **A mail with a fixed receiver shows direct targets too**, when it carries a file or a text. The target gets the files alone, or without files the text, never the address; only an empty mail shows none.
- Nothing to do in an app that has moved to `7.1.3-sk8`: only the pin.
- Published as `org.fossify:commons:7.1.3-sk9`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk8 — 2026-12-31

### 白い熊 Commons

#### The file dialog and the share dialog are in the commons

- **The file dialog** (`filedialog/`), the family's one form for saving a file, opening one or several, and choosing a directory: five looks, order, hidden files, the places menu, the search by name, tags and regular expression with its filters, the scroll grip. After 白い熊 電話 +137.
- For apps: the contracts `SaveFile`, `OpenFile`, `OpenFiles` and `ChooseDirectory` in the place of Android's `CreateDocument`, `OpenDocument`, `OpenMultipleDocuments` and `OpenDocumentTree`; `SkFileKind` names a kind of file; `SkFiles` reads and writes what comes back, a `file:` or a `content:` address.
- It needs “All files access” (`MANAGE_EXTERNAL_STORAGE`), **declared by the app**, and Android 11 or later. Where the access is not declared or is refused, Android's picker opens.
- **The access is asked for at the start**: `FilesAccess.askAtStart(this, R.string.…)`, one call in `onCreate` of the app's first screen, with one sentence that says what the app needs it for. “Grant” opens Android's page; “Not now” leaves Android's picker, and the next start asks again. `FilesAccess.granted` and `FilesAccess.openPage(context)` serve the row on the UI page.
- **The share dialog** (`sharedialog/`): every app as an outlined pill, held and moved to its place, hidden, edited; direct targets inside other apps; the floating count, the scroll bar and Cancel over the list. Text goes to a direct target as text where that app says it takes it, otherwise as a file.
- **The editor of a share pill**: name, the 25 glyphs, any app's icon, any picture, colour for the glyph, the frame and the text. Its colour picker (`AlphaColorPickerDialog`) has red, green and blue sliders and the pill as live preview.
- For apps: `Activity.openShare(send, title)` for every share. Files are sent with the app's own `FileProvider`, as before.
- **The commons' own saving, opening and sharing use both**: blocked numbers, `exportSettings`, “Invite friends”, `shareTextIntent`, `sharePathIntent`, `sharePathsIntent`. Order: the app's own dialog from `OwnDialogs`, then the one of the commons under `BaseConfig.pillDialogButtons`, then Android's.
- **New role sections** “Share dialog” and “File dialog” (`UiRoleSection.SHARE`, `FILES`), new roles in the sections that were there, and `UiSize` for the settable measures. English and Japanese throughout.
- Stored under `theme_share_order`, `theme_share_links`, `theme_share_hidden`, `theme_share_edits`, `theme_file_filter_layout`, `theme_tag_list_path`; the keys are those of 白い熊 電話.
- The manifest of the commons brings the `<queries>` both dialogs need, their two activities and a `FileProvider` (`<application id>.sk_share`).
- Not in it: `SelectAlarmSoundDialog` keeps Android's picker, because the sound needs a lasting permission. A shared link goes to a target that takes only files as a `.txt`.
- Published as `org.fossify:commons:7.1.3-sk8`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk7 — 2026-12-31

### 白い熊 Commons

- **An app can hand its own file dialog and share dialog to the commons** (`helpers/OwnDialogs.kt`): it sets `OwnDialogs.files` and `OwnDialogs.share` in its `Application.onCreate`. Without them, or where they decline, Android's picker and share sheet open as before.
- **Blocked numbers** are exported and imported through the app's file dialog. The dialog that asked for the file name first is left out there, since the file dialog has the name field in it.
- **“Invite friends”**, and the commons' own `shareTextIntent`, `sharePathIntent` and `sharePathsIntent`, open the app's share dialog.
- Exporting blocked numbers opens the file only once there is something to write, so replacing a file with an empty list no longer empties it.
- `publish.sh` takes an empty `BUILD_NUMBER=` as “next is 0”: on a new upstream tag the counter starts at `-sk0`.
- Published as `org.fossify:commons:7.1.3-sk7`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk6 — 2026-12-29

### 白い熊 Commons

- **No change to the library’s code** — this version proves the new way of publishing, and an app gains nothing by raising its pin to it.
- **The version is no longer typed on the command line.** The build composes it from the upstream release tag the branch stands on, read from git, and from the counter `BUILD_NUMBER` in the tracked `gradle.properties`.
- **`./publish.sh`** raises the counter by one and publishes to mavenLocal. It, and the build itself, refuse to publish over a version that already exists in `~/.m2`.
- This file is now `CHANGELOG-shiroikuma.md`, in the form shared by all 白い熊 repositories.
- The mirror branch `main` stands at the upstream tag `7.1.3`.
- Published as `org.fossify:commons:7.1.3-sk6`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk5 — 2026-12-03

### 白い熊 Commons

- **The action of a snackbar is a pill of normal height that stands clear inside the bar** — as tall as its text plus the pill’s usual padding (18 dp at the sides, 9 dp above and below), with 6 dp between it and the bar on every side — instead of a pill as tall as the bar that touched the bar’s frame at the top, the bottom and the end. Done once, where the button is inflated, so every `Snackbar` of every app has it without calling anything. Under `BaseConfig.pillDialogButtons` only.
- Published as `org.fossify:commons:7.1.3-sk5`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk4 — 2026-11-26

### 白い熊 Commons

- **The two switch rows of the blocked-numbers screen are as tall as their content** — the switch or the text, with 2 dp above and below — instead of Material’s 56 dp list item. Under `BaseConfig.pillDialogButtons` only.
- Published as `org.fossify:commons:7.1.3-sk4`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk3 — 2026-11-26

### 白い熊 Commons

#### The blocked-numbers screen, in the family's look

- **The list sits in an outlined box** that fills the rest of the screen, with “Blocked numbers (N)” on its top edge; the numbers scroll inside it.
- **Rows are as tall as their text** — no 56 dp list item, no 48 dp touch box round the ⋮ — with a hairline between them and every second row faintly tinted.
- **Numbers are spaced for reading**, the groups joined by hyphens: `+420-222-292-055`. A pattern or a name is shown as stored, and copying still copies the stored number.
- **Two columns from 520 dp of width**, so an unfolded screen is not one long thin list. Long-press drag selection works across both columns.
- **Both menus are pill menus**: the ⋮ of a number (copy, unblock) and the toolbar ⋮ (add, import, export) — full-width outlined pills with the icon inside at the left, the icon coloured by what the row does, a › where the row opens something, the panel in the menu ground and frame.
- The two switch rows carry an icon each.
- **Nine new colour roles**, all settable: the menu icon roles (view, share, block), the destructive menu row, list text and its second line, every second row, the list box frame and its heading. English and Japanese labels.
- For other Compose screens: `FamilyDropdownMenu`, `FamilyMenuRow`, and `ActionItem(role, opens, destructive, overflowIcon)` for the overflow of `ActionMenu`.
- All of it only under `BaseConfig.pillDialogButtons`; with it off the screen is stock.
- Published as `org.fossify:commons:7.1.3-sk3`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk2 — 2026-11-23

### 白い熊 Commons

#### Japanese, complete

- **The 16 strings that Commons 7 added without a Japanese entry are translated** — the rating and donation prompts, “Other help” and the introduction on the contributors screen, five language names (Breton, Chuvash, Gujarati, Kabyle, Latvian) and six third-party library titles. An app set to 日本語 no longer shows English lines between Japanese ones.
- The key sets of `values` and `values-ja` now match, strings that are not translatable excepted.
- Published as `org.fossify:commons:7.1.3-sk2`.

### Upstream Fossify Commons 7.1.3

Unchanged — the base is still `7.1.3`.

## 7.1.3-sk1 — 2026-11-22

### 白い熊 Commons

Built on Fossify Commons `7.1.3`. Everything since `6.1.6-sk19`; the `-skN` counter restarts with the new base.

#### The new base

- **Every patch of `6.1.6-sk1`–`sk19` replayed onto the upstream `7.1.3` tag** — the anti-tamper removal, the fork-package fixes, the colour roles and the single theme, the date and time pickers, the pills, switches and floating button, swipe to call and the call formats, `Contact.extra`, private contacts from the 白い熊 連絡先 provider, the themed toasts. Nothing of the fork’s own behaviour changes.
- Published as `org.fossify:commons:7.1.3-sk1`. First consumer: 白い熊 メッセージ, for its move to upstream Messages 1.10.3.
- The `6.1.6` line stays alive as the branch `custom-6.1.6`, frozen at `6.1.6-sk19`, for the apps whose upstream has not moved to Commons 7. Their AARs stay in `~/.m2`, and an app pinned to `6.1.6-skN` is unaffected until it moves its pin.

#### No timed support prompt

- Commons 7 added `extensions/SupportPrompt.kt`: a rating prompt after 5 days on Play builds, a donation prompt after 10 days elsewhere. **`showAutomaticSupportPromptIfEligible()` is a no-op in this fork** — both call sites (`Activity.kt`, the Compose `ActivityExtensions.kt`) still call it and nothing is shown.

#### Removed again after the rebase

- `CustomizationActivity` (*Customize colors*), which came back modified upstream — the colour roles replace it.
- `.github/` (workflows and dependabot), which every upstream tag reintroduces — this fork is built locally and runs no CI.

### Upstream Fossify Commons 7.1.3 (everything after 6.1.6)

- **The “thank you” feature locks are gone upstream**: `FeatureLockedDialog`, `UpgradeToProDialog`, `dialog_feature_locked.xml`, `isOrWasThankYouInstalled`, `addLockedLabelIfNeeded`. The fork’s edits to those files (the pill buttons and roles of sk12–sk18 there) are dropped with them. **An app that still calls them must follow its own upstream’s “migrate to commons 7” change before moving its pin.**
- The `hide_google_relations` bool is replaced by `is_google_play_build`, with the opposite meaning.
- Upstream’s simplified support prompts and app flags, the Compose “thank you” row, the storage-unit customization, more library licence metadata, the purchase and translation help links corrected, an unsafe `List`-to-`ArrayList` cast removed, the Glide Compose library dropped, and the translations of 6.1.6 → 7.1.3.

## 6.1.6-sk19 — 2026-11-21

### 白い熊 Commons

Built on Fossify Commons `6.1.6`. Everything since `6.1.6-sk6`.

#### Colours (sk18)

- **Every colour is a role, and none is written in XML.** `helpers/UiRoles.kt` holds `UiRole` — foundation (background, accent, text), text and links, text fields, spinners and sliders, buttons and the floating button, dialogs, pickers, switches, check boxes and radio buttons, menus, lists and the scroll thumb, system bars, toolbar, action bar, bottom bar, search bar, toasts. Black `#000000` and yellow `#FFFF00` are written once as the defaults; every other default is derived from the three foundation roles. API: `uiColor`, `uiDefaultColor`, `isUiColorSet`, `setUiColor`, `resetUiColor`, `resetAllUiColors`; stored under `ui_role_<key>`; labels in English and Japanese.
- Removed: `colors.xml`, the `md_` palette arrays, the per-colour, white and system-dynamic themes (about 200 styles), 34 coloured shape drawables, `CustomizationActivity` (*Customize colors*), the line colour picker, the app-icon colour switching. One theme remains, `AppTheme.Base`; its only colour is the black window background the platform draws before any code runs.
- Shapes are built in code (`extensions/UiRoleViews.kt`): row selector, ripples, circles, list divider, menu panel, section frame, colour-picker ring. `MyDivider` paints `@layout/divider`.
- `views/FamilyViewInflater`, the theme’s view inflater, gives stock widgets their roles as they are inflated and tints single-colour vector icons on the drawable. Every `My*` view has `applyRoles()`, called by `updateTextColors(viewGroup, inDialog)`.
- Dialogs (`setupDialogStuff`) take ground, frame, title, text and button colours from the dialog roles; toasts, the contextual action bar, the search bar, breadcrumbs, the bottom sheet, the file picker and the security tabs from theirs. The status and navigation bars are painted once their role is set.
- The Compose theme is a single scheme built from the roles.
- `dialogBorderColor`, `switchOffColor` and `dialogWarningColor` are aliases of their roles; the old theme predicates always answer false.

#### Pickers (sk18–sk19)

- `views/FamilyDatePicker`: a month grid drawn in code — a ring on the chosen day, a short line under today, arrow pills, the year stepping by 1 and by 10 — each part from its own `PICKER_*` role. sk19: `firstDayOfWeek`, and `showDays` / `showMonth` for month-only and year-only forms.
- `views/FamilyTimePicker` (sk19): hour and minute columns with arrow pills that keep stepping while held (minutes by five), a tap on the minutes rounds to the next five, an AM / PM pill in the 12-hour form; roles for digits, separator and AM / PM.

#### The family’s look (sk12, sk15–sk17)

- Pill-shaped dialog buttons, opt-in through `pillDialogButtons` (sk12).
- Destructive confirmations drawn in their own colour; the pill look on the library’s own Compose screens (sk15) and tight rows with bold underlined headings (sk16).
- The outlined switch (`FamilySwitchDrawable`: a round outline with a solid dot) and the outlined floating button (sk17).

#### Swipe to call and call formats (sk13–sk14, sk17)

- `SwipeToCallCallback`, `RecyclerView.setupSwipeToCall` / `removeSwipeToCall`, and the call-log formats (`CallFormats.kt`: time, duration, imperial date, kanji numerals), shared by the dialer and Contacts (sk13).
- Each side can be switched off and given its own mark, colour, glyph and label (sk14).
- A grid tile swipes inside its own cell (sk17).

#### Contacts (sk7, sk10–sk11)

- A contact with a stale source is imported into local storage (sk7).
- `getMyContactsCursor()` reads private contacts from the 白い熊 連絡先 provider before the stock authority (sk10).
- `Contact.extra`: reading, relations, SIP addresses, organization details, event labels, send-to-voicemail and every unknown data row, kept in the contact itself in both stores; private database migration 3 → 4 (sk11).

#### Chrome (sk8–sk9)

- The black / yellow contextual action bar for the list adapter too (sk8).
- Theme-styled toasts from receivers and services while the app is on screen (sk9).

#### Packaging

- Published to mavenLocal as `org.fossify:commons:6.1.6-sk19`. Consumers: 連絡先 and 電話 (sk18), 予定表 and メッセージ (sk19).

### Upstream Fossify Commons 6.1.6

Unchanged — the base is still `6.1.6`.

## 6.1.6-sk6 — 2026-07-16

### 白い熊 Commons

First published release, built on Fossify Commons `6.1.6`.

- **sk1** — the anti-tamper “fake version” / sideloading machinery removed entirely.
- **sk2** — fork-package fixes: `MyContactsContentProvider` no longer returns an empty list to renamed app ids; `ManageBlockedNumbersActivity` recognizes `shiroikuma.denwa` as a dialer.
- **sk3** — opt-in dialog accent border and boxed dialog buttons.
- **sk4–sk5** — the contextual action bar and popup menus in black with the accent.
- **sk6** — theme-styled toasts.
- Upstream GitHub Actions and Dependabot removed.

### Upstream Fossify Commons 6.1.6

The base of the first release of this fork.
