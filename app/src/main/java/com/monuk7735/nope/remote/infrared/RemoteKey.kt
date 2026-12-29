package com.monuk7735.nope.remote.infrared

/**
 * Everything a key on the remote can mean, independent of brand and transport.
 *
 * [id] is stored in the user's shortcuts and must not change. [aliases] are the names under which
 * the key appears in community IR databases, written without spaces and separators.
 */
enum class RemoteKey(val id: String, vararg val aliases: String) {
    HDMI1("hdmi1", "HDMI1", "INPUTHDMI1"),
    HDMI2("hdmi2", "HDMI2", "INPUTHDMI2"),
    HDMI3("hdmi3", "HDMI3", "INPUTHDMI3"),
    HDMI4("hdmi4", "HDMI4", "INPUTHDMI4"),
    INPUT("input_av", "INPUT", "SOURCE", "INPUTSOURCE", "TVAV", "AV", "TVVIDEO", "SIGNAL"),
    DIGITAL_TV("input_tv_digital", "TV", "LIVETV", "DIGITALTV", "INPUTTV", "DTV"),

    HOME("home", "HOME", "HOMEPAGE", "SMARTHUB", "SMART"),
    APPS("apps", "APPS", "APP"),
    TV_YOUTUBE("tv_youtube", "YOUTUBE"),
    TV_NETFLIX("tv_netflix", "NETFLIX"),
    GUIDE("guide", "GUIDE", "EPG", "PROGRAMGUIDE"),
    TOOLS("viera_tools", "TOOLS", "OPTIONS", "OPTION", "QMENU", "SETTINGS"),
    INFO("info", "INFO", "DISPLAY", "INFORMATION"),
    SLEEP("sleep", "SLEEP", "TIMER"),
    EXIT("exit", "EXIT", "CLOSE", "CANCEL"),

    UP("up", "UP", "CURSORUP", "ARROWUP", "DIRECTIONUP", "NAVUP"),
    DOWN("down", "DOWN", "CURSORDOWN", "ARROWDOWN", "DIRECTIONDOWN", "NAVDOWN"),
    LEFT("left", "LEFT", "CURSORLEFT", "ARROWLEFT", "DIRECTIONLEFT", "NAVLEFT"),
    RIGHT("right", "RIGHT", "CURSORRIGHT", "ARROWRIGHT", "DIRECTIONRIGHT", "NAVRIGHT"),
    OK("ok", "OK", "ENTER", "SELECT", "CURSORENTER", "CENTER", "NAVOK"),
    BACK("return", "BACK", "RETURN", "GOBACK"),
    MENU("menu", "MENU", "SETUP"),

    VOLUME_UP("vol_up", "VOL+", "VOLUP", "VOLUME+", "VOLUMEUP"),
    VOLUME_DOWN("vol_down", "VOL-", "VOLDOWN", "VOLDN", "VOLUME-", "VOLUMEDOWN"),
    MUTE("mute", "MUTE", "MUTING", "VOLUMEMUTE"),
    CHANNEL_UP("ch_up", "CH+", "CHUP", "CHANNEL+", "CHANNELUP", "CHNEXT", "PROG+"),
    CHANNEL_DOWN("ch_down", "CH-", "CHDOWN", "CHANNEL-", "CHANNELDOWN", "CHPREV", "PROG-"),

    POWER("power_toggle", "POWER", "POWERTOGGLE", "POWERONOFF", "PWR", "ONOFF"),
    POWER_ON("power_on", "POWERON"),
    POWER_OFF("power_off", "POWEROFF"),

    RED("red", "RED"),
    GREEN("green", "GREEN"),
    YELLOW("yellow", "YELLOW"),
    BLUE("blue", "BLUE"),

    DIGIT_1("digit_1", "1"),
    DIGIT_2("digit_2", "2"),
    DIGIT_3("digit_3", "3"),
    DIGIT_4("digit_4", "4"),
    DIGIT_5("digit_5", "5"),
    DIGIT_6("digit_6", "6"),
    DIGIT_7("digit_7", "7"),
    DIGIT_8("digit_8", "8"),
    DIGIT_9("digit_9", "9"),
    DIGIT_0("digit_0", "0"),

    PLAY_PAUSE("play_pause", "PLAYPAUSE", "PLAY", "PAUSE"),
    REWIND("rewind", "REWIND", "REW", "FASTBACKWARD"),
    FAST_FORWARD("fast_forward", "FASTFORWARD", "FORWARD", "FF", "FWD"),
    ;

    companion object {
        private val byId = entries.associateBy { it.id }

        fun fromId(id: String): RemoteKey? = byId[id]

        /** Order matches a phone keypad: 1 to 9, then 0. */
        val DIGITS: List<RemoteKey> = entries.filter { it.id.startsWith("digit_") }

        /** Reduces `VOL_UP`, `Vol up` and `VOL-UP` to one spelling, but keeps a trailing sign. */
        fun normalize(name: String): String {
            val upper = name.uppercase().trim()
            val sign = upper.takeLast(1).takeIf { it == "+" || it == "-" }.orEmpty()
            return upper.filter { it.isLetterOrDigit() } + sign
        }
    }
}
