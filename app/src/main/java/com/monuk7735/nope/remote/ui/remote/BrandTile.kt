package com.monuk7735.nope.remote.ui.remote

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monuk7735.nope.remote.R
import com.monuk7735.nope.remote.integrated.LocalAppLang
import com.monuk7735.nope.remote.integrated.RemoteI18n

private enum class Glyph { NONE, PLAY, WAVES, SCREEN }

/** How a brand is drawn: [name] in [ink], optionally followed by [tail] in another color. */
private class BrandStyle(
    val from: Long,
    val to: Long = from,
    val ink: Long = 0xFFFFFFFF,
    val name: String? = null,
    val tail: String = "",
    val tailInk: Long = ink,
    val glyph: Glyph = Glyph.NONE,
)

private val FALLBACK = BrandStyle(0xFF3A3A40, 0xFF26262B)

private val BRANDS: Map<String, BrandStyle> = mapOf(
    "youtube" to BrandStyle(0xFFFF0000, glyph = Glyph.PLAY),
    "netflix" to BrandStyle(0xFF141414, ink = 0xFFE50914, name = "NETFLIX"),
    "disneyplus" to
        BrandStyle(0xFF06113C, 0xFF113CCF, name = "Disney", tail = "+", tailInk = 0xFF67E8F9),
    "primevideo" to BrandStyle(0xFF0F171E, 0xFF0B4B6B, name = "prime", tail = " video"),
    "appletv" to BrandStyle(0xFF1A1A1C, name = "Apple TV", tail = "+"),
    "max" to BrandStyle(0xFF001B94, 0xFF002BE7, name = "max"),
    "twitch" to BrandStyle(0xFF9146FF),
    "crunchyroll" to BrandStyle(0xFFF47521),
    "bilibili" to BrandStyle(0xFFFB7299, name = "bilibili", glyph = Glyph.SCREEN),
    "bahamut" to BrandStyle(0xFF0B758A, 0xFF0E8FA8, glyph = Glyph.PLAY),
    "hamivideo" to
        BrandStyle(0xFF1C1F26, name = "Hami", tail = " Video", tailInk = 0xFFFF5C7F),
    "linetv" to BrandStyle(0xFF06C755, name = "LINE", tail = " TV"),
    "kktv" to BrandStyle(0xFF101820, name = "KK", tail = "TV", tailInk = 0xFFFF4D6D),
    "friday" to BrandStyle(0xFFE81E4B),
    "iqiyi" to BrandStyle(0xFF00A805),
    "myvideo" to BrandStyle(0xFFFF6B00, 0xFFF97316),
    "stremio" to BrandStyle(0xFF4E38D6, 0xFF7B52FF, glyph = Glyph.PLAY),
    "plex" to BrandStyle(0xFF1F2329, name = "plex", tail = " ›", tailInk = 0xFFE5A00D),
    "jellyfin" to BrandStyle(0xFF00A4DC, 0xFFAA5CC3),
    "kodi" to BrandStyle(0xFF17B2E7, 0xFF0E6F9E),
    "smarttube" to BrandStyle(0xFFB71C1C, glyph = Glyph.PLAY),
    "spotify" to BrandStyle(0xFF1DB954, ink = 0xFF111418, glyph = Glyph.WAVES),
    "ytmusic" to BrandStyle(0xFF181818, name = "YT", tail = " Music", tailInk = 0xFFFF4E4E),
    "applemusic" to BrandStyle(0xFFFA233B, 0xFFFB5C74),
    "kkbox" to BrandStyle(0xFF00AED9),
    "livetv" to BrandStyle(0xFF0E7490, 0xFF0284C7, glyph = Glyph.SCREEN),
)

@Composable
fun BrandTile(iconKey: String, label: String, modifier: Modifier = Modifier) {
    if (iconKey == "nuvio") {
        Image(
            painter = painterResource(R.drawable.ic_shortcut_nuvio),
            contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
        return
    }
    val style = BRANDS[iconKey] ?: FALLBACK
    val ink = Color(style.ink)
    val name = style.name
        ?: RemoteI18n.localizedBoxPillLabel(iconKey, label, LocalAppLang.current)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        modifier = modifier
            .background(Brush.linearGradient(listOf(Color(style.from), Color(style.to))))
            .padding(horizontal = 10.dp),
    ) {
        if (style.glyph != Glyph.NONE) {
            Canvas(Modifier.size(15.dp)) {
                when (style.glyph) {
                    Glyph.PLAY -> drawPlay(ink)
                    Glyph.WAVES -> drawWaves(ink)
                    Glyph.SCREEN -> drawScreen(ink)
                    Glyph.NONE -> Unit
                }
            }
        }
        Text(
            text = buildAnnotatedString {
                append(name)
                withStyle(SpanStyle(color = Color(style.tailInk))) { append(style.tail) }
            },
            color = ink,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun DrawScope.drawPlay(color: Color) = drawPath(
    Path().apply {
        moveTo(size.width * 0.2f, size.height * 0.1f)
        lineTo(size.width * 0.9f, size.height * 0.5f)
        lineTo(size.width * 0.2f, size.height * 0.9f)
        close()
    },
    color,
)

private fun DrawScope.drawWaves(color: Color) {
    for ((index, inset) in listOf(0.06f, 0.14f, 0.22f).withIndex()) {
        val y = size.height * (0.28f + index * 0.24f)
        val path = Path().apply {
            moveTo(size.width * inset, y)
            quadraticTo(
                size.width * 0.5f,
                y - size.height * 0.16f,
                size.width * (1f - inset),
                y + size.height * 0.06f,
            )
        }
        drawPath(path, color, style = Stroke((2f - index * 0.3f).dp.toPx(), cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawScreen(color: Color) {
    val stroke = 1.6.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.06f, size.height * 0.16f),
        size = Size(size.width * 0.88f, size.height * 0.6f),
        cornerRadius = CornerRadius(2.5.dp.toPx()),
        style = Stroke(stroke),
    )
    drawLine(
        color = color,
        start = Offset(size.width * 0.3f, size.height * 0.92f),
        end = Offset(size.width * 0.7f, size.height * 0.92f),
        strokeWidth = stroke,
        cap = StrokeCap.Round,
    )
}
