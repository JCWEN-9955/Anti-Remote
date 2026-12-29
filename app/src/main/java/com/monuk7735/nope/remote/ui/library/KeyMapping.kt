package com.monuk7735.nope.remote.ui.library

import androidx.compose.ui.graphics.Color
import com.monuk7735.nope.remote.infrared.RemoteKey
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.ResolvedLang
import com.monuk7735.nope.remote.models.database.AndroidTvButtonDBModel
import com.monuk7735.nope.remote.models.database.RemoteButtonDBModel
import com.monuk7735.nope.remote.models.database.RemoteDataDBModel
import com.monuk7735.nope.remote.models.database.SavedTvDeviceDBModel
import com.monuk7735.nope.remote.viewmodels.ANDROID_TV_KEYS

private val COLOR_KEYS = mapOf(
    "RED" to Color(0xFFE5534B),
    "GREEN" to Color(0xFF46B35E),
    "YELLOW" to Color(0xFFF2B705),
    "BLUE" to Color(0xFF5B8DEF),
)

private val ANDROID_TV_NAMES: Map<String, RemoteKey> =
    ANDROID_TV_KEYS.entries.associate { (key, code) -> code.name to key }

private val NAVIGATION_KEYS =
    setOf(RemoteKey.UP, RemoteKey.DOWN, RemoteKey.LEFT, RemoteKey.RIGHT, RemoteKey.OK)
private val NAVIGATION_NAMES: Set<String> = NAVIGATION_KEYS.flatMap { it.aliases.asList() }.toSet()

fun RemoteButtonDBModel.toGridKey() = GridKey(
    id = id,
    label = name.replace('_', ' ').trim(),
    // Databases write both "VOLUME+" and "VOLUME +".
    icon = getIcon() ?: copy(name = name.filterNot { it.isWhitespace() }).getIcon(),
    text = getTextIcon(),
    digit = getDigitValue(),
    tint = COLOR_KEYS[name.uppercase().trim()] ?: Color.Unspecified,
    isNavigation = RemoteKey.normalize(name) in NAVIGATION_NAMES,
)

private fun AndroidTvButtonDBModel.wifiKeyLabel() =
    RemoteI18n.wifiKeyLabel(keyCodeName) ?: ANDROID_TV_NAMES[keyCodeName]?.let(RemoteI18n::keyLabel)

fun AndroidTvButtonDBModel.toGridKey(lang: ResolvedLang) = GridKey(
    id = id,
    label = wifiKeyLabel()?.of(lang) ?: name,
    icon = getIcon(),
    text = getTextIcon(),
    digit = getDigitValue(),
    tint = COLOR_KEYS[keyCodeName.removePrefix("KEYCODE_PROG_")] ?: Color.Unspecified,
    isNavigation = ANDROID_TV_NAMES[keyCodeName] in NAVIGATION_KEYS,
)

val RemoteDataDBModel.allButtons: List<RemoteButtonDBModel>
    get() = onScreenRemoteButtonDBS + offScreenRemoteButtonDBS

/** Remotes from before the grid existed store pixels. [cellWidth] and [cellHeight] convert them. */
fun RemoteDataDBModel.gridLayout(
    cellWidth: Float = 0f,
    cellHeight: Float = 0f,
    buttonSize: Float = 0f,
): GridLayout = GridLayout.of(
    gridHCount,
    gridVCount,
    onScreenRemoteButtonDBS.map { button ->
        val (col, row) = button.resolveGridCoordinates(
            cellWidth,
            cellHeight,
            buttonSize,
            gridHCount,
            gridVCount,
        )
        button.id to Cell(col, row)
    },
)

/** Every button is kept: those without a cell, digits included, are stored as off-screen. */
fun RemoteDataDBModel.withLayout(
    layout: GridLayout,
    buttons: List<RemoteButtonDBModel> = allButtons,
): RemoteDataDBModel {
    val (placed, others) = buttons.partition { it.id in layout.cells }
    return copy(
        gridHCount = layout.cols,
        gridVCount = layout.rows,
        onScreenRemoteButtonDBS = placed.map {
            val cell = layout.cells.getValue(it.id)
            it.copy(gridCol = cell.col, gridRow = cell.row)
        },
        offScreenRemoteButtonDBS = others.map { it.copy(gridCol = null, gridRow = null) },
    )
}

val SavedTvDeviceDBModel.allButtons: List<AndroidTvButtonDBModel>
    get() = getEffectiveOnScreenButtons() + getEffectiveOffScreenButtons()

fun SavedTvDeviceDBModel.gridLayout(): GridLayout = GridLayout.of(
    gridHCount,
    gridVCount,
    getEffectiveOnScreenButtons().mapNotNull { button ->
        val col = button.gridCol
        val row = button.gridRow
        if (col == null || row == null) null else button.id to Cell(col, row)
    },
)

fun SavedTvDeviceDBModel.withLayout(layout: GridLayout): SavedTvDeviceDBModel {
    val (placed, others) = allButtons.partition { it.id in layout.cells }
    return copy(
        gridHCount = layout.cols,
        gridVCount = layout.rows,
        onScreenButtons = placed.map {
            val cell = layout.cells.getValue(it.id)
            it.copy(gridCol = cell.col, gridRow = cell.row)
        },
        offScreenButtons = others.map { it.copy(gridCol = null, gridRow = null) },
    )
}

/** Arranges the keys of a downloaded remote like a real one, instead of showing only Power. */
object StandardLayout {
    private const val COLS = 5
    private const val ROWS = 9

    private val PLACES: Map<RemoteKey, Cell> = mapOf(
        RemoteKey.POWER to Cell(0, 0),
        RemoteKey.INPUT to Cell(2, 0),
        RemoteKey.MUTE to Cell(4, 0),
        RemoteKey.VOLUME_UP to Cell(0, 1),
        RemoteKey.VOLUME_DOWN to Cell(0, 2),
        RemoteKey.CHANNEL_UP to Cell(4, 1),
        RemoteKey.CHANNEL_DOWN to Cell(4, 2),
        RemoteKey.HOME to Cell(2, 1),
        RemoteKey.MENU to Cell(1, 3),
        RemoteKey.INFO to Cell(3, 3),
        RemoteKey.UP to Cell(2, 3),
        RemoteKey.LEFT to Cell(1, 4),
        RemoteKey.OK to Cell(2, 4),
        RemoteKey.RIGHT to Cell(3, 4),
        RemoteKey.DOWN to Cell(2, 5),
        RemoteKey.BACK to Cell(1, 5),
        RemoteKey.EXIT to Cell(3, 5),
        RemoteKey.REWIND to Cell(1, 6),
        RemoteKey.PLAY_PAUSE to Cell(2, 6),
        RemoteKey.FAST_FORWARD to Cell(3, 6),
        RemoteKey.RED to Cell(0, 7),
        RemoteKey.GREEN to Cell(1, 7),
        RemoteKey.YELLOW to Cell(3, 7),
        RemoteKey.BLUE to Cell(4, 7),
        RemoteKey.GUIDE to Cell(1, 8),
        RemoteKey.TOOLS to Cell(2, 8),
        RemoteKey.SLEEP to Cell(3, 8),
    )

    fun arrange(buttons: List<RemoteButtonDBModel>): GridLayout {
        val byName = buttons.associateBy { RemoteKey.normalize(it.name) }
        val cells = LinkedHashMap<String, Cell>()
        for ((key, cell) in PLACES) {
            val button = key.aliases.firstNotNullOfOrNull { byName[it] } ?: continue
            if (button.id !in cells) cells[button.id] = cell
        }
        var layout = GridLayout.of(COLS, ROWS, cells.toList())
        // A device with unusual names, such as a fan, still gets its first keys on screen.
        if (layout.cells.size < MIN_RECOGNIZED) {
            for (button in buttons) {
                if (button.getDigitValue() == null) layout = layout.add(button.id)
            }
        }
        return layout
    }

    private const val MIN_RECOGNIZED = 5
}
