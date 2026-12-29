package com.monuk7735.nope.remote.infrared

import android.content.Context
import android.hardware.ConsumerIrManager
import android.widget.Toast
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.infrared.patterns.IRPatternType
import com.monuk7735.nope.remote.infrared.patterns.Panasonic
import com.monuk7735.nope.remote.utils.VibrationHelper

data class PanasonicIrCode(
    val id: String,
    val label: String,
    val device: Int = 128,
    val subdevice: Int,
    val function: Int,
) {
    fun specText(): String = "Panasonic $device,$subdevice,$function"

    fun toPattern(): IRPattern {
        val intervals = Panasonic().generate(device, subdevice, function).toIntArray()
        return IRPattern(
            irPatternType = IRPatternType.Intervals,
            frequency = Panasonic.FREQUENCY,
            data = intervals,
        )
    }
}

object PanasonicIrCodes {
    const val DEFAULT_DEVICE = 128

    // Discrete input / aspect codes (subdevice = 4)
    val HDMI1 = PanasonicIrCode("hdmi1", "HDMI 1", DEFAULT_DEVICE, 4, 176)
    val HDMI2 = PanasonicIrCode("hdmi2", "HDMI 2", DEFAULT_DEVICE, 4, 177)
    val HDMI3 = PanasonicIrCode("hdmi3", "HDMI 3", DEFAULT_DEVICE, 4, 178)
    val HDMI4 = PanasonicIrCode("hdmi4", "HDMI 4", DEFAULT_DEVICE, 4, 179)
    val COMPONENT1 = PanasonicIrCode("component1", "色差 1", DEFAULT_DEVICE, 4, 124)
    val ASPECT = PanasonicIrCode("aspect", "畫面比例", DEFAULT_DEVICE, 4, 222)

    // Standard TV codes (subdevice = 0)
    val TV_TUNER = PanasonicIrCode("tv_tuner", "TV 電視", DEFAULT_DEVICE, 0, 0)
    val INPUT_AV = PanasonicIrCode("input_av", "輸入源 (AV)", DEFAULT_DEVICE, 0, 5)
    val SLEEP = PanasonicIrCode("sleep", "睡眠", DEFAULT_DEVICE, 0, 15)

    val DIGIT_1 = PanasonicIrCode("digit_1", "1", DEFAULT_DEVICE, 0, 16)
    val DIGIT_2 = PanasonicIrCode("digit_2", "2", DEFAULT_DEVICE, 0, 17)
    val DIGIT_3 = PanasonicIrCode("digit_3", "3", DEFAULT_DEVICE, 0, 18)
    val DIGIT_4 = PanasonicIrCode("digit_4", "4", DEFAULT_DEVICE, 0, 19)
    val DIGIT_5 = PanasonicIrCode("digit_5", "5", DEFAULT_DEVICE, 0, 20)
    val DIGIT_6 = PanasonicIrCode("digit_6", "6", DEFAULT_DEVICE, 0, 21)
    val DIGIT_7 = PanasonicIrCode("digit_7", "7", DEFAULT_DEVICE, 0, 22)
    val DIGIT_8 = PanasonicIrCode("digit_8", "8", DEFAULT_DEVICE, 0, 23)
    val DIGIT_9 = PanasonicIrCode("digit_9", "9", DEFAULT_DEVICE, 0, 24)
    val DIGIT_0 = PanasonicIrCode("digit_0", "0", DEFAULT_DEVICE, 0, 25)

    val VOL_UP = PanasonicIrCode("vol_up", "音量＋", DEFAULT_DEVICE, 0, 32)
    val VOL_DOWN = PanasonicIrCode("vol_down", "音量－", DEFAULT_DEVICE, 0, 33)
    val MUTE = PanasonicIrCode("mute", "靜音", DEFAULT_DEVICE, 0, 50)
    val CH_UP = PanasonicIrCode("ch_up", "頻道＋", DEFAULT_DEVICE, 0, 52)
    val CH_DOWN = PanasonicIrCode("ch_down", "頻道－", DEFAULT_DEVICE, 0, 53)
    val INFO = PanasonicIrCode("info", "資訊", DEFAULT_DEVICE, 0, 57)

    val POWER_TOGGLE = PanasonicIrCode("power_toggle", "電源", DEFAULT_DEVICE, 0, 61)
    val POWER_ON = PanasonicIrCode("power_on", "開機", DEFAULT_DEVICE, 0, 62)
    val POWER_OFF = PanasonicIrCode("power_off", "關機", DEFAULT_DEVICE, 0, 63)

    val OK = PanasonicIrCode("ok", "OK", DEFAULT_DEVICE, 0, 73)
    val UP = PanasonicIrCode("up", "上", DEFAULT_DEVICE, 0, 74)
    val DOWN = PanasonicIrCode("down", "下", DEFAULT_DEVICE, 0, 75)
    val LEFT = PanasonicIrCode("left", "左", DEFAULT_DEVICE, 0, 78)
    val RIGHT = PanasonicIrCode("right", "右", DEFAULT_DEVICE, 0, 79)

    val MENU = PanasonicIrCode("menu", "選單", DEFAULT_DEVICE, 0, 82)
    val RED = PanasonicIrCode("red", "紅", DEFAULT_DEVICE, 0, 112)
    val GREEN = PanasonicIrCode("green", "綠", DEFAULT_DEVICE, 0, 113)
    val YELLOW = PanasonicIrCode("yellow", "黃", DEFAULT_DEVICE, 0, 114)
    val BLUE = PanasonicIrCode("blue", "藍", DEFAULT_DEVICE, 0, 115)
    val EXIT = PanasonicIrCode("exit", "離開", DEFAULT_DEVICE, 0, 211)
    val RETURN = PanasonicIrCode("return", "返回", DEFAULT_DEVICE, 0, 212)
    val VIERA_TOOLS = PanasonicIrCode("viera_tools", "VIERA Tools", DEFAULT_DEVICE, 0, 239)

    // Modern Panasonic My Home Screen codes (subdevice = 9 / 2, verified via Flipper-IRDB & irdb)
    val HOME = PanasonicIrCode("home", "電視主頁 (Home)", DEFAULT_DEVICE, 9, 149)
    val TV_YOUTUBE = PanasonicIrCode("tv_youtube", "電視 YouTube", DEFAULT_DEVICE, 9, 236)
    val APPS = PanasonicIrCode("apps", "電視 Apps", DEFAULT_DEVICE, 9, 143)
    val INPUT_TV_DIGITAL = PanasonicIrCode("input_tv_digital", "數位電視 (TV)", DEFAULT_DEVICE, 2, 48)
    val TV_NETFLIX = PanasonicIrCode("tv_netflix", "電視 Netflix", DEFAULT_DEVICE, 9, 242)
    val GUIDE = PanasonicIrCode("guide", "節目表 (Guide)", DEFAULT_DEVICE, 9, 135)
    val VIERA_LINK = PanasonicIrCode("viera_link", "VIERA Link", DEFAULT_DEVICE, 9, 177)

    // Candidate Home / Apps codes for Panasonic My Home Screen testing
    val HOME_CANDIDATE_1 = PanasonicIrCode("home_c1", "Home 候選 1", DEFAULT_DEVICE, 4, 240)
    val APPS_CANDIDATE = PanasonicIrCode("apps_c", "Apps 候選", DEFAULT_DEVICE, 4, 246)
    val HOME_CANDIDATE_2 = PanasonicIrCode("home_c2", "Home 候選 2", DEFAULT_DEVICE, 0, 128)

    val ALL_DIGITS = listOf(
        DIGIT_1,
        DIGIT_2,
        DIGIT_3,
        DIGIT_4,
        DIGIT_5,
        DIGIT_6,
        DIGIT_7,
        DIGIT_8,
        DIGIT_9,
        DIGIT_0,
    )

    val ALL_COMMON_CODES = listOf(
        HDMI1,
        HDMI2,
        HDMI3,
        HDMI4,
        COMPONENT1,
        ASPECT,
        TV_TUNER,
        INPUT_AV,
        SLEEP,
        VOL_UP,
        VOL_DOWN,
        MUTE,
        CH_UP,
        CH_DOWN,
        INFO,
        POWER_TOGGLE,
        POWER_ON,
        POWER_OFF,
        OK,
        UP,
        DOWN,
        LEFT,
        RIGHT,
        MENU,
        RED,
        GREEN,
        YELLOW,
        BLUE,
        EXIT,
        RETURN,
        VIERA_TOOLS,
        HOME,
        TV_YOUTUBE,
        APPS,
        INPUT_TV_DIGITAL,
        TV_NETFLIX,
        GUIDE,
        HOME_CANDIDATE_1,
        APPS_CANDIDATE,
        HOME_CANDIDATE_2,
        VIERA_LINK,
    ) + ALL_DIGITS

    val TESTER_CODES = listOf(
        HDMI1,
        HOME,
        TV_YOUTUBE,
        INPUT_TV_DIGITAL,
        APPS,
        INPUT_AV,
        HDMI2,
        HDMI3,
        HDMI4,
        TV_NETFLIX,
        GUIDE,
        TV_TUNER,
        POWER_ON,
        POWER_OFF,
        VIERA_LINK,
        VIERA_TOOLS,
        HOME_CANDIDATE_1,
        HOME_CANDIDATE_2,
        APPS_CANDIDATE,
    )

    fun hasIrEmitter(context: Context): Boolean {
        val manager = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        return manager?.hasIrEmitter() == true
    }

    fun transmitSafe(
        context: Context,
        code: PanasonicIrCode,
        showMissingIrToast: Boolean = true,
    ): Boolean = transmitSafe(context, code.toPattern(), showMissingIrToast)

    fun transmitSafe(
        context: Context,
        pattern: IRPattern,
        showMissingIrToast: Boolean = true,
    ): Boolean {
        val manager = context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        if (manager == null || !manager.hasIrEmitter()) {
            if (showMissingIrToast) {
                Toast.makeText(
                    context,
                    "此手機未偵測到紅外線發射器",
                    Toast.LENGTH_SHORT,
                ).show()
            }
            return false
        }
        return try {
            manager.transmit(pattern.frequency, pattern.intervals)
            VibrationHelper.vibrate(context, durationMs = 45)
            true
        } catch (e: Exception) {
            if (showMissingIrToast) {
                Toast.makeText(
                    context,
                    "紅外線發射失敗：${e.message ?: "未知錯誤"}",
                    Toast.LENGTH_SHORT,
                ).show()
            }
            false
        }
    }
}
