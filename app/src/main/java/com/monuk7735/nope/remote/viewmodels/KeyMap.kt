package com.monuk7735.nope.remote.viewmodels

import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage.RemoteKeyCode
import com.monuk7735.nope.remote.infrared.RemoteKey

/** Android TV key codes. Keys that only make sense for infrared are missing on purpose. */
internal val ANDROID_TV_KEYS: Map<RemoteKey, RemoteKeyCode> = mapOf(
    RemoteKey.UP to RemoteKeyCode.KEYCODE_DPAD_UP,
    RemoteKey.DOWN to RemoteKeyCode.KEYCODE_DPAD_DOWN,
    RemoteKey.LEFT to RemoteKeyCode.KEYCODE_DPAD_LEFT,
    RemoteKey.RIGHT to RemoteKeyCode.KEYCODE_DPAD_RIGHT,
    RemoteKey.OK to RemoteKeyCode.KEYCODE_DPAD_CENTER,
    RemoteKey.BACK to RemoteKeyCode.KEYCODE_BACK,
    RemoteKey.HOME to RemoteKeyCode.KEYCODE_HOME,
    RemoteKey.MENU to RemoteKeyCode.KEYCODE_MENU,
    RemoteKey.POWER to RemoteKeyCode.KEYCODE_POWER,
    RemoteKey.VOLUME_UP to RemoteKeyCode.KEYCODE_VOLUME_UP,
    RemoteKey.VOLUME_DOWN to RemoteKeyCode.KEYCODE_VOLUME_DOWN,
    RemoteKey.MUTE to RemoteKeyCode.KEYCODE_VOLUME_MUTE,
    RemoteKey.CHANNEL_UP to RemoteKeyCode.KEYCODE_CHANNEL_UP,
    RemoteKey.CHANNEL_DOWN to RemoteKeyCode.KEYCODE_CHANNEL_DOWN,
    RemoteKey.DIGITAL_TV to RemoteKeyCode.KEYCODE_TV,
    RemoteKey.INPUT to RemoteKeyCode.KEYCODE_TV_INPUT,
    RemoteKey.HDMI1 to RemoteKeyCode.KEYCODE_TV_INPUT_HDMI_1,
    RemoteKey.HDMI2 to RemoteKeyCode.KEYCODE_TV_INPUT_HDMI_2,
    RemoteKey.HDMI3 to RemoteKeyCode.KEYCODE_TV_INPUT_HDMI_3,
    RemoteKey.HDMI4 to RemoteKeyCode.KEYCODE_TV_INPUT_HDMI_4,
    RemoteKey.GUIDE to RemoteKeyCode.KEYCODE_GUIDE,
    RemoteKey.INFO to RemoteKeyCode.KEYCODE_INFO,
    RemoteKey.TOOLS to RemoteKeyCode.KEYCODE_SETTINGS,
    RemoteKey.SLEEP to RemoteKeyCode.KEYCODE_SLEEP,
    RemoteKey.APPS to RemoteKeyCode.KEYCODE_ALL_APPS,
    RemoteKey.EXIT to RemoteKeyCode.KEYCODE_ESCAPE,
    RemoteKey.RED to RemoteKeyCode.KEYCODE_PROG_RED,
    RemoteKey.GREEN to RemoteKeyCode.KEYCODE_PROG_GREEN,
    RemoteKey.YELLOW to RemoteKeyCode.KEYCODE_PROG_YELLOW,
    RemoteKey.BLUE to RemoteKeyCode.KEYCODE_PROG_BLUE,
    RemoteKey.PLAY_PAUSE to RemoteKeyCode.KEYCODE_MEDIA_PLAY_PAUSE,
    RemoteKey.REWIND to RemoteKeyCode.KEYCODE_MEDIA_REWIND,
    RemoteKey.FAST_FORWARD to RemoteKeyCode.KEYCODE_MEDIA_FAST_FORWARD,
    RemoteKey.DIGIT_0 to RemoteKeyCode.KEYCODE_0,
    RemoteKey.DIGIT_1 to RemoteKeyCode.KEYCODE_1,
    RemoteKey.DIGIT_2 to RemoteKeyCode.KEYCODE_2,
    RemoteKey.DIGIT_3 to RemoteKeyCode.KEYCODE_3,
    RemoteKey.DIGIT_4 to RemoteKeyCode.KEYCODE_4,
    RemoteKey.DIGIT_5 to RemoteKeyCode.KEYCODE_5,
    RemoteKey.DIGIT_6 to RemoteKeyCode.KEYCODE_6,
    RemoteKey.DIGIT_7 to RemoteKeyCode.KEYCODE_7,
    RemoteKey.DIGIT_8 to RemoteKeyCode.KEYCODE_8,
    RemoteKey.DIGIT_9 to RemoteKeyCode.KEYCODE_9,
)

/** Apps with a search the remote can open directly. */
enum class SearchApp(private val packageHint: String) {
    NUVIO("nuvio"),
    YOUTUBE("youtube"),
    SPOTIFY("spotify"),
    ;

    companion object {
        fun fromPackage(packageName: String?): SearchApp? = entries.firstOrNull {
            packageName?.contains(it.packageHint, ignoreCase = true) == true
        }
    }
}
