# Changelog

## 1.0.2 — 2026-12-10

### Changed
- The sheet for adding a gesture shows a blank drawing area with margins instead of a keyboard. The Teach the launcher tip draws it the same way.
- The add folder / add app row shows only in edit mode, also in an empty space.
- Holding an empty spot on the home screen turns on edit mode.

### Fixed
- Icons in the Tips animations are sharp instead of blurry.

## 1.0.1 — 2026-12-09

### Changed
- The animations in Settings → Tips and in the first-run tour now draw the home screen as it looks today: rows as rounded tiles, the drag handle and the add tile with folder and plus, the red remove tile, the bottom bar and edit tools with the real icons, the keyboard with EN, backspace and space keys, and the Gesture input switch before adding a gesture. The tip texts name the Aa and + buttons.
- The APK carries only the seven languages of the app, which makes it about 150 KB smaller.

### Fixed
- Over a background image the bottom bar now has the same backing as the list tiles, so the space name stays readable.

## 1.0.0 — 2026-12-08

### Added
- Link widget: pick Link in the widget list, type a name and a web address, and a rounded tile with that name opens the address in your browser. Only http and https addresses are accepted.
- A newly installed app appears first in search, as if you had just opened it.

### Changed
- The Keep the drawing switch is gone: the shape drawn on the keyboard always fades out after you lift your finger.
- Back closes an open dialog first instead of the whole settings screen.

### Fixed
- The PIN screen of the private space takes every touch, so nothing underneath starts by accident; Back cancels it, and a hardware keyboard no longer opens search behind it.
- The search caret no longer blinks while search is closed, so the idle home screen draws no frames.
- TalkBack: icon buttons read their name and press as one item, search keyboard keys can be pressed, switches say whether they are on, and messages at the bottom are announced.
- Switching spaces finishes within two seconds even if the new space is slow to load.

## 0.17.1 — 2026-12-07

### Added
- Keep the drawing switch in Settings → Keyboard, off by default, for those who want the shape to stay on the keyboard after a swipe.

### Changed
- Settings → System has no sections left, only buttons that open their own pages, plus the red Reset app.
- Stored data opens its own page with gesture memory, launch memory and delete memory.
- About opens its own page with the version and a Licenses button; the license text moved to its own page.
- After you lift your finger, the shape drawn on the keyboard fades out instead of staying.

## 0.17.0 — 2026-12-06

### Added
- Space schedule in Settings → System: pick a space, hours, weekdays and optionally a date range, and after a set pause without touching the launcher (10 minutes by default) the home screen returns to that space.
- Launch memory in Settings → System: every app you launched opens a page with its total launches, launches per space and the hour you open it most often.

### Changed
- Privacy has its own page instead of a block of text on the System screen.
- Stored data is three buttons: gesture memory, launch memory and delete memory, where checkboxes choose whether to delete the learned gestures, the launch history or both.
- In edit mode, holding an app or folder anywhere on its row picks it up for reordering, just like the drag handle.
- Widgets lose the bin in their corner: while a widget is dragged, the strip above the panel turns into a red bin, and dropping the widget with more than half of it there removes it.
- While a widget is moved or resized, the free grid cells are bare dots without a dark backdrop, and the app list fades almost completely out of the way.
- The add folder and add app icons under the list are brighter.

### Fixed
- Gesture typing finds apps by the start of their name: drawing x-i-a now searches for “xia” and shows Xiaomi, and drawing j-e shows Jet instead of Jira.
- Icons no longer have a blurred shadow, including the done check and the edit tools at the bottom in edit mode.

## 0.16.1 — 2026-12-03

### Changed
- Swiping a home row to remove it no longer slides the whole row away: its tile shrinks in place and a solid red tile with a white bin grows beside it.

### Fixed
- Icons on the home screen tiles, such as the add buttons in edit mode, are no longer blurred over a background image.

## 0.16.0 — 2026-12-03

### Changed
- Apps and folders on the home screen are tiles grouped together, like the settings rows, so each one clearly looks like a button. Over a background image the tiles keep the row opacity of the space.
- Every settings screen starts at the same distance below its title.

## 0.15.0 — 2026-12-02

### Changed
- A space's background now changes in 0.8 seconds instead of two.
- Delete is a key at the right end of the third keyboard row, like on a phone keyboard, instead of a button next to the query.
- The bottom keyboard row with the space bar is as tall as the letter rows.
- Settings rows are tiles grouped together, so every row looks like something you can tap; rows that open another screen end with an arrow.
- Text buttons in dialogs, hints, onboarding, the PIN screen and editors are filled pill buttons instead of plain coloured text.

## 0.14.3 — 2026-11-29

### Changed
- Keyboard keys are sized like a familiar phone keyboard: shorter keys with clear gaps between rows, and a bit more room between the search line and the keys. The delete button no longer touches the line under the query, and the resize icon sits in its key with room around it.
- Search results fade out softly at the edge next to the keyboard instead of being cut off.
- Settings are back on the home screen: a settings button sits next to the edit button.
- The add buttons under the list sit on the right.
- Keyboard layouts are chosen in a multi-select menu.
- Hidden and renamed apps are editable lists: hide, show again, rename, change or restore the name.

### Removed
- The "Dots on the line" option; the gesture line is always solid.

### Fixed
- The background of a space now really fades in over two seconds: the curve no longer shows most of the image in the first fraction of a second, and returning to the first space also fades.
- A drawing on the search keyboard no longer stays visible after closing and reopening search.
- The app list no longer jumps up and down when edit mode turns on or off; free widget rows appear only while a widget is dragged.

## 0.14.2 — 2026-11-28

### Changed
- New thin line icons without circles or outlines everywhere; over a background image they get a soft shadow instead. Delete is a plain red bin, Done is an accent check mark.
- Edit mode uses icons instead of words at the bottom (background, text, theme, motion), so it fits in every language.

## 0.14.1 — 2026-11-28

### Changed
- Switching spaces is gentler: the page slides in with the space colour and the new background image fades in over two seconds instead of arriving with the page.

### Fixed
- Dragging or stretching a widget over another no longer shrinks the other one to a single cell; if it has no room of its size, both stay where they were.

## 0.14.0 — 2026-11-28

### Changed
- A quieter look: the Graphite palette is darker with softer text, list rows no longer alternate shades, and the clock digits are thinner.
- New installs start with Inter Light and without app icons.
- The home bar shows the space name with one dot per space; the settings gear moved off the home screen and is in the search header.
- Edit mode is calmer: the widget grid is drawn as dots, rows have a dotted grip, Add app and Add folder are plain text, and the bottom bar has text tabs (Background, Text, Theme, Motion) with a Done button. The editing tips button is gone; tips stay in Settings.
- Search and the app picker sit directly on the background without panels or alternating rows; the query line is underlined and the typed letters are bold in each result.
- The space menu and the app actions open as a sheet from the bottom with plain text rows instead of a popup with icon buttons.
- Text, Clock and Motion options with three choices are segmented buttons instead of drop-down lists, and settings rows no longer sit on cards.
- Settings are shorter: the main list shows only section names, Privacy and Reset app live on the System page, and keyboard layouts are a plain list with their switching order.
- First-run onboarding is four slides with a progress bar; the other tips stay in Settings → Tips.

## 0.13.3 — 2026-11-28

### Changed
- A space's background fades in over a second instead of appearing at once.
- The list handle is back: in edit mode, drag it to move the app list up or down. The list keeps that distance below the widgets as they change.
- Keyboard settings are compact: layouts are picked in one multi-select list, digit hints are always on, and the swipe-typing tuning with its Restore defaults button moved to Advanced.

### Fixed
- The clock no longer flickers when switching spaces: its colour changes together with the fading background.
- Opening Settings from the search gear fades Settings in over the search instead of flashing the home screen.
- Hidden apps no longer show up in search when you type their name; they appear only while the Show hidden eye is on.

## 0.13.2 — 2026-11-27

### Changed
- The keyboard's bottom row (resize and space) is a third shorter than the letter rows, and the resize key shows a standard resize icon.
- Edit mode shows the widget grid.
- The app list sits right under the widgets and moves up or down as soon as the widgets change; the list handle and the manual list position are gone.
- A new widget takes the largest free spot, up to a quarter of the panel, instead of a single cell.

## 0.13.1 — 2026-11-27

### Changed
- Spaces have their own screen at the top of Settings: a plain list with rename and delete buttons on every space and a New space row. The space chips above the settings are gone.
- Entering edit mode hints removal on the first row only, with a slower pull that shows the delete button and slides back.
- All four keyboard rows have the same height.
- In edit mode the Add widget button sits above the widgets instead of inside the grid.

### Fixed
- The app list no longer animates its height or flashes a scroll bar at the end of a space switch.

## 0.13.0 — 2026-11-27

### Changed
- Swiping the bottom bar shows the real next space next to your finger — its own palette, wallpaper, clock, widgets and apps — instead of a blurred preview, and nothing swaps when the space changes.
- Edit mode shows a single Add widget button at the first free place.
- Widgets move as soon as you drag them in edit mode, without holding first. A tall widget dropped too low becomes shorter to fit the panel.
- The widget picker groups widgets by app and shows a preview of each one.
- In keyboard resize mode you can drag the keyboard up: the result list gets shorter and the space below the keyboard stays empty.

## 0.12.0 — 2026-11-27

### Added
- One theme for all spaces: a switch in the Theme sheet gives every space except the private one the same palette and color icons.
- A Motion button in edit mode opens a sheet that chooses how the home screen changes space from the menu: slide, fade or no animation.

### Changed
- Swiping the bottom bar moves the page with your finger. The next space peeks in from the edge as a blurred preview with its name; a short drag springs back.
- The private space introduction is a full-screen page with an animation, like the tips.

### Fixed
- The clock no longer flashes when the space changes.

## 0.11.0 — 2026-11-22

### Added
- Swipe left or right on the bottom bar to move to the next or previous space. Both pages slide with their own palette, wallpaper and widgets in 200 ms; the edit button stays in place.
- The widget panel is now an 8×8 grid: widgets can sit and resize at 1/8 steps, the panel holds at most four widgets including the clock, and the app list moves up under the lowest occupied row.
- Choose the clock text color in the clock sheet: automatic, light or dark.
- A private space hidden behind a 4-digit PIN: tap the bottom bar, swipe up on the opened menu and enter the PIN. Apps in it disappear from every other space and from search; after two minutes without touching the screen the launcher returns to Default.
- The first launch after onboarding explains how to open the private space; a checkbox must be ticked to dismiss it.
- Settings → System → Advanced → Reset app deletes all spaces, their apps, settings and the private PIN, then starts fresh.

### Changed
- Widget layouts are stored in format v5. Existing layouts keep their places by scaling their coordinates to the finer grid.

## 0.10.2 — 2026-11-17

### Fixed
- Swiping up from the bottom bar opens search again; tapping the bar opens the space menu, and its buttons stay separate nodes for TalkBack.
- The clock no longer flashes the palette colour while a wallpaper is being measured, and ignores blur until it knows where its text is.
- A second tap on an open edit-mode row no longer starts a competing animation that could close the row mid-swipe.

## 0.10.1 — 2026-11-16

### Changed
- New installations name the initial space “Default” in every language; existing names are kept.
- Holding a space in Settings shows Rename and Delete as icons in a row. The default space can be renamed but cannot be deleted.
- Tap the bottom home bar to choose a space. Holding an empty area no longer opens the space menu.
- The built-in clock and date automatically choose white or black to contrast with the background behind them, including wallpaper brightness and their position.
- The privacy text in Settings → System → Privacy and the privacy policy say that the launcher also reads the list of widgets other apps offer.
- App bundle builds carry all seven languages, so choosing a language in Settings works without downloading anything.
- Edit mode rows have no buttons: swipe a row to the left until it clicks, release, then tap the bin to remove it. Rows peek to the side when edit mode opens. Folders keep the pencil that opens their editor.

### Removed
- Replacing an app from its row in edit mode.

### Fixed
- Widgets get the exact size of their area. Before, a widget could shrink to its smallest content and draw its parts over each other.

## 0.10.0 — 2026-11-16

### Added
- Reorder apps and folders right on the home screen: in edit mode, drag a row by the handle on its left. The row lifts and follows your finger, the others slide out of the way, and the new order is saved for the space. TalkBack gets Move earlier/Move later actions.
- The name of the current space at the bottom of the home screen, on a translucent panel shared with the buttons so they stay readable over a wallpaper.
- An empty home list shows Add folder and Add app right away, without entering edit mode.
- A Save button at the top right of the app picker once the selection has changed.
- Two new tips: Find any app and Arrange the list.

### Changed
- Edit mode rows carry their controls: a drag handle on the left, Replace and Remove from list on the right. Tapping a row no longer opens a sheet.
- Search opens with a swipe up (or whichever swipe is set to Search). Double tap on the background no longer opens it.
- Keyboard: no empty strip below it, inner padding around the keys, and a softly blinking caret. The resize mode keeps only the side handles.
- Tips and onboarding are redrawn for the current interface.
- The app menu on the home screen has Remove from space again, as an icon; Uninstall is red and comes first.
- The app menu in search is a row of icons: Uninstall, App info, Rename and Hide. Adding to or removing from a space is done on the home screen.
- Search header: an eye button shows hidden apps and the gear opens Settings directly.
- The widget picker offers every widget that fits the 2×2 panel, not only the ones that fit a single cell. A larger widget is added over the cells it needs.

### Fixed
- Widgets of apps without a launcher icon, such as system services, were missing from the widget picker.

### Removed
- Search switches for typo fixing, keyboard layout fixing, transliteration and color icons: all four are always on.
- The Widgets button in edit mode: add, set up and remove widgets in the grid itself.

## 0.9.2 — 2026-11-11

### Changed
- The app menu on the home screen shows App info, Rename and Uninstall as a row of icons. Hide and Remove from space are no longer in this menu: hide apps from search and remove them from a space in edit mode.
- More room between the end of the app list and the buttons at the bottom of the home screen.
- App rows follow the text size: smaller text gives shorter rows, larger text taller ones. The default size keeps its height.

## 0.9.1 — 2026-11-09

### Changed
- The widget panel is a 2 × 2 grid. A widget or the clock can cover one cell, a full row, a full column or the whole grid: in edit mode drag the bars on its edges to stretch or shrink it, and hold it to move it. Widgets in the way move to free cells; dropping on another widget swaps them. The Standard/Expanded and Row/Column options are gone.
- Every free cell in edit mode is an “Add widget” cell, and the new widget goes into that cell. Empty rows still take no space outside edit mode.
- Widget storage moves to format v4 with each widget's cell and size. Earlier layouts are laid out row by row; a Standard column stays a column. If an old layout holds more than four entries, the built-in clock goes first, then widgets beyond four are dropped.
- With gesture input on, a home-screen drawing that matches the learned gesture of exactly one app opens that app right away. Several matching apps still open search with them as suggestions.

## 0.9.0 — 2026-11-08

### Changed
- Replaced the two scrolling widget shelves with one compact top panel: Standard holds up to two small widgets in a row or column; Expanded holds four in a 2×2 grid. Hold and drag in edit mode to reorder.
- The clock is a regular panel slot: drag it, remove it, or add it back as the first picker entry; its pencil opens the clock settings. The picker shows each widget's app and lists only widgets that fit a small cell without shrinking their contents. Existing widget storage migrates locally without discarding bound instances.
- The clock and widgets smaller than their cell are centred in it. In edit mode the clock's pencil sits in the middle of its cell and the remove button in the corner.

### Fixed
- An Expanded panel with three widgets lets you add a fourth: widgets that did not fit their cell no longer hide while still taking a slot.

## 0.8.0 — 2026-11-07

### Added
- Two independent widget panels per space, above and below apps. Empty panels take no space; edit mode keeps an “Add widget” button in each position.
- Small, medium and large panel heights, horizontal widget shelves and a scrollable app list when needed. The widget button next to the palette opens panel controls.
- Android’s system widget picker includes the built-in time entry and installed apps’ widgets, with provider configuration and cleanup on cancellation or removal. Panel layouts persist locally and are included in home snapshot v6.

### Changed
- In edit mode, tapping an app or folder opens a mini-sheet with “Remove from list” above “Replace”. Per-row edit and delete buttons are removed.
- The edit toolbar has a question-mark button with tips about apps and folders, widgets, fonts and themes.
- Buttons use a gradient touch wave instead of the five selectable press styles. Icon buttons have opaque tonal containers; the active edit action uses a filled rounded square.
- Gesture input options remain visible and disabled while gesture input is off; its switch shares the title row.
- The gesture training mini-sheet fits its content without the large gap above the drawing keyboard.
- Live gesture trails use a continuous brush silhouette that quickly tapers with age; recognition still receives the original samples.

### Fixed
- Creating a folder waits until its data reaches the settings state before opening the mini-sheet, avoiding an immediate close caused by a stale empty state.

## 0.7.0 — 2026-11-01

### Added
- Clock mini-sheet (ADR-0036): “Show time” turns the clock and date off; “Clock size” has small, medium and large. With the time off, edit mode shows a low “Add time +” bar in its place.

### Changed
- In edit mode a long home list scrolls instead of being cut after five rows: five and a half rows and a scroll bar show that there is more, so every row can be edited. “Add folder” and “Add app” stay right under the list.
- Centred labels are centred together with their icon.
- Picking apps (for a space, for a folder, and replacing a row with ✎) works like search: our keyboard at the bottom, the query just above it, and the list grows upwards from the keyboard so the nearest apps are under your thumb. The keyboard has no resize key here; its size is set in search.
- The “Set up your first space” tip shows the “Add folder” and “Add app” buttons in edit mode and the new app picker.

## 0.6.0 — 2026-10-30

### Added
- Folders on the home screen (ADR-0035). In edit mode, “Add folder” creates a folder at the end of the list and opens its mini-sheet: the name field is focused with the hint “Folder name”, below it are the folder's apps (✕ takes one out) and “Add apps”. A folder is a normal row with a folder icon; tapping it opens a panel of its apps whose first row sits right under your finger. A folder that was closed without a name and without apps is removed.
- In edit mode every visible row has two round buttons on the right: ✎ and 🗑. For an app, ✎ picks another app to take its place and 🗑 removes it from the space; for a folder, ✎ opens the folder's mini-sheet and 🗑 deletes the folder (the apps stay installed).
- A settings button at the bottom of the home screen, left of the edit button.

### Changed
- The “+ Add apps” row is gone outside edit mode. In edit mode, a row with two buttons, “Add folder” and “Add app”, sits under the last visible row; each button has its icon above a smaller label.
- “Settings” is no longer in the long-press panel.
- The database moves to version 11 (new `folder` and `folder_item` tables); the update keeps all data.

## 0.5.1 — 2026-10-25

### Changed
- The APK no longer carries the dependency info block that only Google can read, so F-Droid can build it and check it against the APK on GitHub.
- F-Droid metadata: descriptions in English and Russian, icon, feature graphic and new screenshots in `fastlane/metadata/android/`.
- README: how to install and update with Obtainium.

## 0.5.0 — 2026-10-25

### Added
- Built-in backgrounds (ADR-0032). The new “Choose background” page has the folders Solid color (eight calm colours), Japanese (ten ink-style pictures, five light and five dark), Cosmos (empty for now) and From gallery, which opens the system photo picker. A chosen picture or colour opens in the background editor. The Background button in edit mode opens this page when the space has no image yet.
- Settings → System → Privacy (ADR-0033): a red “Delete memory” at the top erases the launch history and all learned gestures after a system confirmation; “Stored data” below is folded by default and shows the launch history and how useful each app is in the current space.
- The learning card on the home screen has a ✕ that shows “Hide” and “Never suggest”; the latter turns off learning hints.

### Changed
- Gesture input is off by default (ADR-0033). Only swipe typing on the keyboard works until you turn on Settings → Gestures → Gesture input; then drawings on the home screen are recognised, gestures are learned, and “Learning hints” and “Learned gestures” appear under the switch. While it is off nothing is learned and learned gestures are not used.
- Settings → System → Advanced is gone: learned gestures moved to Settings → Gestures, the launch history to Privacy, and “Press animation” to the Theme sheet of the home edit mode.
- Home rows (ADR-0030): the app icon now follows the label instead of sitting at the right edge. With centre alignment the label is centred on the screen's centre line; with right alignment the label and icon sit at the right edge. The “Add apps” row follows the same rule.
- In edit mode the check mark button is twice as large (80 dp instead of 40 dp) and grows and shrinks in 200 ms.
- The Clock, Text and Theme sheets have a shadow instead of an outline and slide up from the bottom when they open and down when they close.
- Background editor: under the sliders, two buttons with an icon and a label: “Remove background”, which asks for confirmation first, and “Replace image”, which opens “Choose background”. “Other image” at the top is gone.
- The privacy policy (effective 2026-10-24) mentions built-in backgrounds.
- In edit mode only the first five rows of the home list are shown (ADR-0031); the whole list fades in while the line above it is dragged and fades out again on release.
- The built-in Japanese backgrounds (ADR-0034) are now five drawings; the light and dark versions are put together on the device, so the APK is about 280 KB smaller. Dark versions look slightly different from before.
- README: a banner at the top and a shorter “Why Mushin”.
- Security and architecture review (`docs/release/security-audit-2026-10-25.md`):
  - the notification counter reads nothing until settings are loaded and lets go of notification access as soon as counts are turned off;
  - “Delete memory” also erases the time of the last “?” hint, as the privacy policy says;
  - holding a key for its digit and holding the reorder handle follow the system long-press time;
  - the exit log keeps only reason and memory codes.

## 0.4.0 — 2026-10-21

### Added
- Home edit mode (ADR-0028). The pencil at the bottom of the home screen now switches edit mode on and off (it turns into a check mark).
  - In edit mode the clock shows its three positions and can be dragged right away, and the line above the list appears and moves the list.
  - Three buttons appear at the bottom left:
    - **Background** opens the photo picker or, if the space already has an image, the background editor;
    - **Text** opens a sheet with font, weight, text size and the new text alignment (left, centre, right);
    - **Theme** opens a sheet with the palette, “Icons” and “Color icons”.
  - The sheets look like the drawing sheet in Memory and dim the home screen only slightly, so changes are visible behind them.
  - In edit mode apps do not start from the list and home gestures are off. The check mark, Back or Home leave edit mode.
- Search: the top of the result list fades out when more results are above it.
- Clock settings on the home screen (ADR-0029): in edit mode a pencil button next to the clock opens a “Clock” sheet with the clock format and “Show date”.

### Changed
- Outside edit mode the clock and the list stay in place. Holding the clock opens the home menu, and the line above the list is hidden; its space is kept.
- App icons on the home screen and in search always sit at the right end of the row; the left/right choice is gone, and icons saved on the left move to the right. Labels follow the new text alignment within the rest of the row.
- Background editor (ADR-0028):
  - “Cancel” and “Other image” are in a row above the preview.
  - The three sliders take one line each, with the name next to the slider.
  - “Remove background” (left) and “Save” (right) are at the bottom. Removing closes the editor.
  - The mock home screen follows the text alignment.
- The background of a space is no longer in the space settings; it is set from the home edit mode for the current space.
- Settings → Style is gone (ADR-0029). The clock format and date are in the clock sheet, “Notification count” is in the Theme sheet, and the drawing line (thickness, colour, dots) is in Settings → Gestures.
- Every icon button (pencil, “?”, the edit buttons, Back in settings, “+” next to the spaces, search options) and the clock now show the press feedback chosen in Settings → System → Advanced → Press animation.
- The gap between the list handle and the first home row is three times larger (12 dp instead of 4 dp); the handle stays in place and the list starts 8 dp lower.
- The tips “Set up your first space” and “Customize the launcher” (also onboarding slides 1 and 2) show the new home edit mode: the pencil turns into a check, the palette and text buttons open their sheets, “Add apps” opens the app picker, and the clock and the list handle are dragged directly. Their texts are updated in all seven languages.

## 0.3.1 — 2026-10-18

### Added
- Background editor: a third slider, “Row background” (ADR-0026), after “Brightness” and “Blur”, sets how opaque the home rows (including “Add apps”) are over the space's image, from 20 % to 100 % in 5 % steps; the default 90 % keeps the previous look. The mock home screen shows it live, “Save” stores it with the other values, “Cancel” discards it, and “Remove background” resets it to 90 %. Spaces without an image keep opaque rows. Database v10 adds `environment.bg_row_alpha` (default 0.9) by an automatic migration; existing spaces keep 90 %.

### Fixed
- Memory → “Erase launch history” (was “Clear usage”) also erases the recent apps of every space; since 0.3.0 removed “Clear space history” from search, recents could only be removed by clearing the app's storage. The confirmation lists what is erased.
- If the system has neither the per-app nor the general notification access screen, the notification-count switch shows a notice instead of crashing.
- The home snapshot ignores a file with an implausible row count instead of allocating for it.
- Settings dropdowns remove the dim and blur flags from their window when they close.

### Security
- Incremental security and code-quality audit of v0.1.0..0.3.0 with an independent review by Muse: `docs/release/security-audit-2026-10-18.md`. No critical or high findings.
- The privacy policy (effective 2026-10-18) and the in-app privacy text list everything stored on the device: launch history now covers launch days per space, recents and the last hint time and drives search, recents and hints; background images, the home snapshot and the process exit log are named.

## 0.3.0 — 2026-10-18

### Added
- Interface languages (ADR-0023): English is now the base language and Russian a translation; the app declares English, Russian, Spanish, Portuguese (Brazil), German, French and Indonesian through the Android 13 per-app language setting (`locales_config.xml`). Settings → System → Language (second item) offers “System default” and the seven languages, each named in itself; the choice applies at once, without a restart, and is also available in the system app-language settings. All texts are translated into Spanish, Portuguese (Brazil), German, French and Indonesian with one terminology per language (machine translation by the agent; review by native speakers is pending, Q-135 in ADR-0023).
- Keyboard layouts ES (QWERTY with ñ), PT (QWERTY with ç), DE (QWERTZ with ü, ö, ä), FR (AZERTY) and ID (QWERTY) next to EN and RU (ADR-0023). EN and RU keys keep their exact places, so learned drawings are unaffected. Swipe typing on a Latin layout follows that layout's own keys; on RU it still uses the QWERTY positions, and drawings on the home screen keep the QWERTY geometry.
- Search ignores diacritics: plain letters find “España”, “Ação”, “Über” or “Café”, letters such as ñ, ç and ü typed on the new layouts find names with or without them, and ß, æ, œ, ø and ł are spelled out (ss, ae, oe, o, l). Wrong-layout correction and transliteration still work between EN and RU only.
- Each space has its own background (ADR-0020). Space settings → Background → “Change background” opens the system photo picker when the space has no image yet, then a full-screen editor: the image in a frame with the proportions of the screen, under a mock home screen of the space (clock, date, list handle and five rows in its palette, font and text size). Drag to move the image, pinch to zoom (it always fills the screen), double-tap to reset. “Brightness” (darker to the left, lighter to the right) and “Blur” apply live. “Other image” picks a new photo, “Save” keeps the visible part at screen resolution, “Cancel” changes nothing. The space settings show a small preview, and “Remove background” deletes the image and resets both sliders. Deleting a space deletes its image; a new space starts without one.

### Changed
- Palette choice is a row of round swatches (background colour with an accent dot, a ring around the chosen one) instead of a dropdown, in Style and in the space settings.
- In the background editor the mock app list sits in the vertical middle of the preview.
- Search settings panel: “Clear space history” is replaced with “All settings”, which closes search and opens the settings.
- Settings → Home screen is now a section of Style; the separate page is gone.
- Icon-button outlines are 2 dp instead of 1 dp, and the search settings button sits further from the result list.
- The “?” hint to put a frequently used app on the home screen is based on a week of data (ADR-0025): a space shows its first hint no earlier than 7 days after it was created, the suggested app must have been launched in that space on at least 3 different days within the last 7 days (in addition to the 3 launches and the 10-point margin), and after a hint is accepted or dismissed the next one in that space waits 7 days. A dismissed app is still not suggested for 14 days. Database v9 adds the `space_launch_day` table (launch days per space and app, kept for 14 days, cleared with usage counters) and `environment.hint_at` by an automatic migration; existing data is kept.
- Spaces are created and deleted from the top of Settings (ADR-0024). A “+” button to the right of the space chips opens the new-space dialog (name, and the type when both a custom and a work space can still be created). A long press on a space chip opens a panel with “Delete space”, which asks for confirmation in a system dialog (“Delete” / “Cancel”). The normal space cannot be deleted: a long press on it only gives a short rejection vibration.
- Swipe typing settings (“Shift penalty”, “Suggestion margin”, “Restore defaults”) moved from Gestures to Settings → Keyboard → Swipe typing; values are kept (ADR-0024).
- “System” is now the last item of the settings root, after “Tips” (ADR-0024).
- Tips and onboarding animations play 1.5 times slower; slide transitions are unchanged.
- Settings → Keyboard → Layouts is a list of the enabled layouts in switching order, each with its native name, its two-letter code and “Remove” (unavailable for the last one), followed by “Add more” with the layouts not yet in the list; a new one goes to the end. The per-layout switches and the move-up buttons are gone. New installs start with the layout of the phone language followed by EN (only EN for English or an unsupported language), and the first one is active; a stored list such as EN, RU is kept (ADR-0023).
- With icons shown, the “Add apps” row has a “+” icon in the icon place and no “+” in its text; without icons the text starts with “+”.
- New installs show app icons on the left and in colour by default (Home screen → Icons: Left; Style → Color icons: on for the built-in and new spaces). Existing settings are kept (ADR-0022).
- Every icon button (edit, help, settings, back) sits on a circle with an outline, and the list drag handle on a small pill, so they keep their contrast over any background image (ADR-0021).
- Home rows over a background image all have a background now: both zebra colours of the palette are drawn at 90% opacity, so the image only shows through faintly and labels always read. This includes the “+ Add apps” row. Without an image the rows look as before (ADR-0020).
- On home the background image of the current space is blurred (up to 24 dp, the image only) and then darkened with black up to 70% or lightened with white up to 50%. Switching spaces switches the image; only the current space's image is kept in memory (ADR-0020).
- Updating from an earlier version moves the single background into every existing space on first start. The old “Background visibility” o becomes the brightness of each space: −(1 − o) on dark palettes, +(1 − o) on light ones; blur starts at 0. Database v8 adds `environment.bg_brightness` and `environment.bg_blur` (default 0) by an automatic migration.
- The “+” button on the home screen is now a list row, “+ Add apps”, with the same height, font, text size and press feedback as app rows; with icons on, its label lines up with app names. It is shown when it fits under the list; in an empty space it is the only row, and the separate “Tap + to add apps” hint is gone (ADR-0018).
- The home list starts lower by default: the gap between the clock and the list is three times larger, but never so large that fewer than four rows fit. A position you set by dragging the handle, including the very top, is kept as before (ADR-0018).
- Updating from 0.2.0 or earlier also gets the new default: the old builds saved an untouched global list offset of 0, which a one-time settings migration clears. Positions set per space by dragging are kept.
- The delete key moved from the bottom letter row of the search keyboard to a compact button at the right edge of the query row. It works as before: “×” after a drawing clears it, “⌫” while typing deletes one character, holding repeats with the system key-repeat timings, and swiping it left clears the query. It is hidden when there is nothing to delete. The letter keys stay exactly where they were, so drawings and learned shapes are unaffected; the bottom row keeps an empty gap where the key used to be (ADR-0019).
- Search recents moved into the main result list: the right-hand recents pane is gone and results use the full width. With an empty query the list starts with up to six recently launched apps of the current space, then all other apps alphabetically, separated by a thin line. Hidden apps are left out unless “Show hidden” is on. Ranking for a typed query is unchanged, and “Clear space history” removes the recent block (ADR-0019).
- Popups stand out from the screen under them (ADR-0019): menus opened by a long press on home and in search, the “?” suggestion panel, search options and settings dropdowns have a shadow and a thin contrasting outline, and the screen behind them is dimmed (40% black on dark palettes, 25% on light ones). On home and in search the content under the popup is also blurred. Tapping the dimmed area closes the popup as before.

### Removed
- Style → Background and the global “Background visibility” slider: the background is chosen and tuned per space (ADR-0020).
- Settings → Spaces: creating and deleting spaces moved to the space chips at the top of Settings, and the rest of a space's settings is opened with ✎ on the home screen (ADR-0024).
- Gestures → Search over apps: Mushin no longer links to the default-assistant settings or offers to add the Quick Settings tile. Both still work when turned on in the system settings (ADR-0024).

### Fixed
- The system back gesture from the screen edge closes settings again: the hidden search keyboard kept its area excluded from system gestures after search was closed; the exclusion now applies only while search is open.

## 0.2.0 — 2026-10-16

### Added
- A “+” button on the home screen under the last row (centred when the space is empty) opens the app picker of the current space (ADR-0017).
- First-run onboarding (ADR-0017): four slides over the home screen with dot indicators, swipes, Skip and Next/Done. Short looping animations drawn in Compose show how to set up a space, customize the launcher and teach it a drawing. It is shown once; Back goes to the previous slide.
- Settings → Tips: the onboarding animations, each on its own screen with a title and a short explanation. With animations turned off in system settings the last frame is shown still.

### Changed
- Home rows show the press feedback style chosen in settings while the finger is on them, like other buttons (ADR-0017).

### Removed
- The “Bound to a system gesture” mark: the search menu item and the mark on home and in search are gone, and such apps can be suggested again. Database v7 drops the `app_override.system_shortcut` column; other app overrides are kept (ADR-0017).

### Fixed
- Nightly UI tests in CI run on an API 36 emulator: GitHub runners have no API 37 image (ADR-0016).

## 0.1.1 — 2026-10-16

From this version on the changelog is kept in English.

### Changed
- New application ID `com.mushinlab.launcher` (was `com.bluecubelabs.env`). Android treats it as a new app: 0.1.0 has to be removed by hand, its spaces and settings are not carried over.
- Contact address `mushin-lab@proton.me` in the privacy policy and in Settings → System → Privacy.

### Code quality (ADR-0015)
- Kotlin packages renamed to `com.mushinlab.launcher`; spaces are `Space` in code, app-wide names use the `Mushin` prefix. Database tables, columns and settings keys are unchanged, so stored data stays as it is.
- UI state moved out of `MainActivity` into the ViewModel and plain state holders; platform actions are requested with events. The settings screen stack survives process death.
- Icon loading split into a renderer and a disk cache; the disk cache ignores files whose size does not match.
- detekt runs with standard thresholds; new unit tests for the ViewModel mappers, navigation, home and search interactions, app launching, icons and storage codecs.
- KDoc on the public API of the core modules and Compose previews for the base components in `core:ui` (preview tooling is debug-only).
- `CONTRIBUTING.md` added.

## 0.1.0 — 2026-10-15

### Аудит безопасности перед публикацией на GitHub
- Release без `keystore.properties` собирается неподписанным; debug-подпись — только с `-Penv.debugSignedRelease=true`.
- Actions в CI закреплены по SHA.
- Убрана ссылка на внешний журнал решений; `security-review.md` обновлён. Отчёт — `docs/release/security-audit-2026-10-15.md`.
- README на английском и лицензия Apache-2.0 (Q14).

### Свой фон (ADR-0013)
- «Стиль → Фон»: картинка из галереи (PNG, JPEG, WebP, AVIF) под списком главного экрана, ползунок «Видимость фона», «Убрать фон». Копия хранится только внутри лаунчера.

### Правки владельца, раунд 10 (ADR-0012)
- Значок-глаз в шапке поиска убран: «Показывать скрытые» — пункт с галочкой в панели под шестерёнкой.
- Положение списка на главном экране хранится у каждого спейса отдельно (БД v6).
- Пять новых тем: Lagoon, Plum, Ember (тёмные), Mist, Rose (светлые) — всего 11.

### Правки владельца, раунд 9 (ADR-0011)
- Метка «Назначено на системный жест» (меню поиска): значок рядом с названием, такие приложения не предлагаются в «?».
- Клавиша удаления: «×» после рисунка (стирает всё), «⌫» при наборе. Enter убран. Штрих вниз от клавиши начинает рисунок, а не закрывает поиск.
- Якоря размера клавиатуры с вибрацией и подсветкой, пунктир доступной области.
- Поиск поверх приложений: Mushin как цифровой помощник и плитка в быстрых настройках.
- Рисунки — векторы с временем удержания в вершинах (БД v5); показаны на клавиатуре, в шторке и в «Памяти»; в шторке — любая фигура.
- Пассивное обучение запоминает только рисунки, похожие на название приложения; «GeForce», «GitHub» и другие слова с заглавными распознаются целиком.
- «Proceed to learning» открывает шторку с усреднённым рисунком из пяти попыток.
- «Стиль → Линия → Точки на линии»; пузырёк цифры не обрезается; равные отступы у значков вариантов.

### Правки владельца, раунд 8 (ADR-0010)
- Полоска над списком главного экрана движется вместе со списком и отмечает его начало.
- «Память → Добавить жест…»: выбор приложения, кнопка «Добавить», шторка на 70 % экрана с клавиатурой для одного рисунка и кнопками «Добавить» / «Повторить» / «Отмена»; шторка закрывается движением вниз.
- Рисунок на главном экране ищет только по «Памяти» и по форме: место на экране не важно, масштаб от 1:2 до 2:1.
- После 5 ненайденных рисунков подряд — плашка «What did you mean? / Proceed to learning» сверху; тап ведёт к обучению, смахивается вбок.
- Клавиатура: кнопка размера слева от пробела с якорями (ширина, сдвиг) — меняется вся панель ввода; enter — клавиша справа от пробела; пробел в 2 раза ниже; клавиатура поднята ещё на высоту пробела; «⌫» — крупный «×». Ползунки ширины в настройках убраны.
- Строка запроса без счётчика и «×», больший верхний отступ панели ввода.
- «Стиль → Линия»: толщина и цвет (12 вариантов) для следа и линий рисунка.

### Правки владельца, раунд 7 (ADR-0009)
- Одна клавиатура: тап печатает, рисунок по клавишам распознаётся; линия не выходит за клавиатуру; переключатель режимов удалён.
- Строка запроса в 2 раза ниже, «×» и «⏎» без текста.
- Рисунок прямо на главном экране с гаснущим следом открывает найденное приложение в поиске.
- Полоска над списком главного экрана: удержание и движение сдвигают список.
- Выпадающие списки во всех настройках с выбором одного варианта; тема спейса в «Стиле»; «Спейсы» — список под «Жестами»; название спейса под заголовком настроек.
- Ширина и сдвиг клавиатуры, цветные иконки в поиске, «Переименовать» в меню поиска, радиокнопки спейсов во всплывающей панели.
- Подсказки не предлагают приложения со свайпов и из других спейсов.

### Правки владельца, раунд 6 (ADR-0008)
- Полезность приложений в спейсе (1–100, БД v4): если приложение не на главном экране заметно полезнее одного из приложений на нём, внизу справа появляется «?» с предложением заменить, добавить или не предлагать.
- Часы: тап открывает «Часы»; удержание 0,7 с — перетаскивание в одно из трёх мест (слева, по центру, справа) с подсветкой и снапом.
- Нижняя панель главного экрана: «✎» открывает настройки текущего спейса.
- Настройки: карточки со скруглением 6dp и перечислением содержимого, ряд спейсов-радиокнопок (текущий первый), новые разделы «Стиль» (5 шрифтов, насыщенность, размер) и «Система → Дополнительно» (анимация нажатия, память). Раздел «Поиск» перенесён в окно поиска.
- Поиск: шапка со значками справа — глаз «показывать скрытые» и шестерёнка с настройками поиска.
- Значки «рука со стрелкой» для свайпов (высота заглавной буквы, своё направление у каждого), счётчик уведомлений — кружок на иконке или справа от названия.
- «Закрыть все приложения в «Недавних»» не сделано: недоступно обычному приложению (Q-89).

### Правки владельца, раунд 5 (ADR-0007)
- Приложение называется Mushin Launcher; «энв» в интерфейсе — «спейс» (en: space).
- B1: после смены иконки приложения (Telegram и др.) свайп, место в спейсе, переименование, история и выученные жесты переезжают на новую точку входа; уже порванные ссылки чинятся при запуске.
- «Клавиатура → Распознавание рисунка»: ползунки «Штраф за сдвиг» и «Порог вариантов».
- Режим вариантов: значки приложений вместо текста, тап запускает.
- Раздел «Память»: выученные рисунки по приложениям (миниатюры на раскладке), частота запусков, стирание.
- «Цветные иконки» — переключатель в настройках каждого спейса (БД v3, по умолчанию выкл.).
- Поиск: «Скрыть» / «Показать» в меню долгого нажатия; глаз в колонке недавних показывает скрытые.
- Стрелки ↑ ↓ ← → у приложений, назначенных на свайп, — на главном экране и в поиске.
- Поиск из трёх скруглённых панелей с отступами (результаты, недавние, ввод).
- Удержание спейса во всплывающей панели 1 с открывает его настройки.
- «Жесты» собирают свайпы и ввод рисунком; общие пункты корня настроек под заголовком «Для всего приложения».
- Темы: белый текст приглушён к ~87 %, фон «Графита» #121212; новые темы «Ночь» (OLED) и «Песок» — всего шесть; уже созданные спейсы получают обновлённые цвета.

### Правки владельца, раунд 4 (ADR-0006)
- Распознавание рисунка: второй канал — форма без учёта сдвига и масштаба и направление штриха в каждой из 32 точек; смещённые и уменьшенные рисунки распознаются.
- Если рисунок похож на несколько приложений, в запросе «варианты…», в результатах — все они; выбор из вариантов обучает жест.
- Подготовка к Google Play: подпись ключом загрузки из `keystore.properties`; значок; вход `INFO` для кнопки «Открыть»; раздел «Конфиденциальность» в «Система»; материалы в `docs/release/`.
- Безопасность по итогам ревью:
  - данные исключены из переноса на новый телефон;
  - фоновые ошибки, повреждённые настройки и чужие иконки больше не роняют лаунчер;
  - длина меток и путей жестов ограничена;
  - убран `EmojiCompatInitializer`;
  - сторож `:app:checkReleasePermissions`.

### Правки владельца, раунд 3 (ADR-0005)
- Режим рисунка: клавиша «⌫» вместо числа результатов стирает нарисованное слово.
- Опция «Буквы на панели рисунка»: бледная раскладка QWERTY под штрихом для обучения.

### Правки владельца, раунд 2 (ADR-0004)
- Клавиатура: ряд с пробелом (высота как у клавиш), вся клавиатура поднята на половину клавиши.
- Ввод рисунком: панель вдвое выше; задержка ≥ 1 с удваивает букву; распознавание по форме пути; в запрос попадает только слово из имени установленного приложения (кириллица — как в названии); штрих стирается при закрытии поиска, блокировке и запуске.
- Переключатель «Жест» / «АБВ» слева в строке запроса; пункт из настроек клавиатуры убран.
- Обучение жестам на устройстве: после исправления жест запоминается за открытым приложением с весом (Room v2, таблица `gesture_sample`, автомиграция).
- Счётчик уведомлений на Home (опция, `NotificationListenerService`, только количество).
- Свайп вниз из верхних 20 % экрана всегда открывает шторку.
- Настройки: выбранный вариант — фон accent без галочки; новый экран «Анимация нажатия» с пятью стилями.

### Правки владельца, раунд 1 (ADR-0003)
- Клавиатура в три ряда; «Открыть ⏎» — большая кнопка справа в строке запроса под recents.
- Свайп вниз закрывает поиск: клавиатура, строка запроса, recents, конец списка результатов.
- Пикер приложений энва применяет каждый тап сразу, «добавлено» — фон accent, без галочки и «Готово»; «Избранное» → «Приложения».
- Корень настроек: секция текущего энва с пунктом «Приложения»; общий пункт переименован в «Скрытые и переименованные».
- Запуск приложения свайпом: Home уезжает в сторону свайпа, затем приложение открывается без системной анимации.
- Опция «Ввод рисунком»: пустая панель вместо клавиш, путь пальца распознаётся по QWERTY (`GestureDecoder`).
- Переходы 200 мс: слой поиска, экраны настроек, вспышка нажатия.
- Долгое нажатие на строке поиска: добавить/убрать из энва, о приложении, удалить.

### E0 Bootstrap
- Gradle 9.7.1, AGP 9.3.1, Kotlin 2.4.20, Compose BOM 2026.09.00; version catalog, build-logic (convention plugins), модули D.2.
- Спецификация разложена по `docs/spec/*`, план — `docs/plan.md`, ADR-0001, ADR-0002.
- ktlint + detekt (`env.quality`), проверка графа модулей `checkModuleGraph`, CI workflow для GitHub Actions.

### E1 Data
- Room v1 (схема в `core/data/schemas`), репозитории энвов, переопределений, истории, жестов; очистка по Q12.
- DataStore-настройки, снимок Home для первого кадра (`HomeSnapshotStore`).

### E2–E3 Каталог и иконки
- `AppCatalog` поверх `LauncherApps` (профили, callback, quiet mode, suspended), `AppLauncher`, шторка через рефлексию.
- Конвейер иконок: монохромный слой или обесцвечивание, ALPHA_8 в памяти (LRU 8 МБ) и на диске, буквенный fallback.

### E4–E6 Home, жесты, popup
- Home: часы, дата, зебра, лимит строк, иконки, карточка роли.
- `GestureArbiter` + детектор жестов без задержки тапа; popup-слой в той же композиции.

### E7–E9 Поиск
- Движок поиска (нормализация, транслит, фонетика, раскладочный своп, fuzzy, ранжирование по использованию).
- Своя клавиатура EN/RU с цифрами, повтором backspace и rollover; экран поиска с recents; аппаратная клавиатура.

### E10 Настройки
- Стек маршрутов в Activity; энвы (CRUD, палитры), редактор с drag & drop, пикеры, главный экран, поиск, клавиатура, жесты, приложения, система.

### E11 Perf
- Baseline Profile (сгенерирован на эмуляторе API 36), Macrobenchmark: холодный старт, открытие поиска, набор; microbenchmark поиска.
- Результаты эмулятора: `perf/results/*.json`. Замер на Pixel 6 не проводился.

### E12 Hardening
- Локализация ru (по умолчанию) и en; лог причин завершения процесса (`files/exit_log.tsv`); ручной чек-лист `docs/checklist.md`.
