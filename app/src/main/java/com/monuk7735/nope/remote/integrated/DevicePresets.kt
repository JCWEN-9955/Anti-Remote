package com.monuk7735.nope.remote.integrated

import com.monuk7735.nope.remote.infrared.IrCodeBook
import com.monuk7735.nope.remote.infrared.IrCodeSet

/**
 * TV brands. [irCodes] is null when no reliable public codes exist; such TVs can use a remote from
 * the IR library instead. The names are stored in the settings and must not change.
 */
enum class TvBrandPreset(
    val label: L,
    val detail: L,
    val irCodes: IrCodeSet?,
    val supportsWifi: Boolean,
) {
    PANASONIC(
        L("Panasonic（國際牌）", "Panasonic（松下）", "Panasonic"),
        L("My Home Screen、VIERA", "My Home Screen、VIERA", "My Home Screen, VIERA"),
        IrCodeBook.PANASONIC_TV,
        supportsWifi = false,
    ),
    SONY(
        L("Sony（索尼）", "Sony（索尼）", "Sony"),
        L("BRAVIA", "BRAVIA", "BRAVIA"),
        IrCodeBook.SONY_TV,
        supportsWifi = true,
    ),
    SAMSUNG(
        L("Samsung（三星）", "Samsung（三星）", "Samsung"),
        L("Smart TV、QLED", "Smart TV、QLED", "Smart TV, QLED"),
        IrCodeBook.SAMSUNG_TV,
        supportsWifi = false,
    ),
    LG(
        L("LG（樂金）", "LG（乐金）", "LG"),
        L("webOS、OLED", "webOS、OLED", "webOS, OLED"),
        IrCodeBook.LG_TV,
        supportsWifi = false,
    ),
    TCL_MI(
        L("TCL / 小米 / 海信", "TCL / 小米 / 海信", "TCL / Xiaomi / Hisense"),
        L(
            "Google TV；紅外線支援 TCL 與海信",
            "Google TV；红外支持 TCL 与海信",
            "Google TV; infrared for TCL and Hisense",
        ),
        IrCodeBook.TCL_HISENSE_TV,
        supportsWifi = true,
    ),
    TW_LOCAL(
        L("BenQ / 奇美 / 聲寶", "BenQ / 奇美 / 声宝", "BenQ / CHIMEI / SAMPO"),
        L("Android TV", "Android TV", "Android TV"),
        irCodes = null,
        supportsWifi = true,
    ),
    SHARP(
        L("Sharp（夏普）", "Sharp（夏普）", "Sharp"),
        L("AQUOS", "AQUOS", "AQUOS"),
        IrCodeBook.SHARP_TV,
        supportsWifi = true,
    ),
    CUSTOM_IR(
        L("其他品牌", "其他品牌", "Other brand"),
        L(
            "Android TV，或使用紅外線庫的遙控器",
            "Android TV，或使用红外库的遥控器",
            "Android TV, or a remote from the IR library",
        ),
        irCodes = null,
        supportsWifi = true,
    ),
    ;

    val isAndroidTv: Boolean get() = supportsWifi
}

/** TV boxes and streaming devices. */
enum class BoxBrandPreset(
    val label: L,
    val detail: L,
    val irCodes: IrCodeSet?,
    val supportsWifi: Boolean,
    val supportsIr: Boolean,
) {
    HCA_6010(
        L("中嘉 HCA-6010", "中嘉 HCA-6010", "Home+ HCA-6010"),
        L("中嘉寬頻 Android 機上盒", "中嘉宽频 Android 机顶盒", "Android TV box by Home+"),
        irCodes = null,
        supportsWifi = true,
        supportsIr = true,
    ),
    GOOGLE_TV(
        L.same("Google TV"),
        L("Chromecast、Google TV Streamer", "Chromecast、Google TV Streamer", "Chromecast, Streamer"),
        irCodes = null,
        supportsWifi = true,
        supportsIr = false,
    ),
    SHIELD(
        L.same("Shield TV"),
        L.same("NVIDIA"),
        irCodes = null,
        supportsWifi = true,
        supportsIr = false,
    ),
    MI_BOX(
        L("小米盒子", "小米盒子", "Mi Box"),
        L("小米盒子、小米電視棒", "小米盒子、小米电视棒", "Mi Box, Mi TV Stick"),
        irCodes = null,
        supportsWifi = true,
        supportsIr = true,
    ),
    TW_CATV(
        L("Android 機上盒", "Android 机顶盒", "Android TV box"),
        L("OVO、凱擘 A1、台灣大寬頻", "OVO、凯擘 A1、台湾大宽频", "OVO, Kbro A1, Taiwan Mobile"),
        irCodes = null,
        supportsWifi = true,
        supportsIr = true,
    ),
    APPLE_TV(
        L.same("Apple TV"),
        L("以紅外線控制", "以红外控制", "Controlled by infrared"),
        IrCodeBook.APPLE_TV_BOX,
        supportsWifi = false,
        supportsIr = true,
    ),
    MOD(
        L("中華電信 MOD", "中华电信 MOD", "Chunghwa MOD"),
        L(
            "使用紅外線庫的遙控器",
            "使用红外库的遥控器",
            "Uses a remote from the IR library",
        ),
        irCodes = null,
        supportsWifi = false,
        supportsIr = true,
    ),
    CUSTOM_BOX(
        L("其他盒子", "其他盒子", "Other box"),
        L(
            "Android TV，或使用紅外線庫的遙控器",
            "Android TV，或使用红外库的遥控器",
            "Android TV, or a remote from the IR library",
        ),
        irCodes = null,
        supportsWifi = true,
        supportsIr = true,
    ),
}
