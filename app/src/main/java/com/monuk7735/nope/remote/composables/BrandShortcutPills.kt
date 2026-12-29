package com.monuk7735.nope.remote.composables

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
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
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.ResolvedLang
import com.monuk7735.nope.remote.integrated.TvShortcut

@Composable
internal fun AntiRemoteLogoIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_anti_remote_logo),
            contentDescription = "Anti-Remote",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

internal fun tvShortcutBrandIconKey(shortcut: TvShortcut): String? = when {
    shortcut.codeId == "tv_youtube" &&
        (
            shortcut.label == "電視 YouTube" ||
                shortcut.label == "电视 YouTube" ||
                shortcut.label == "YouTube"
            ) -> "youtube"
    shortcut.codeId == "tv_netflix" &&
        (
            shortcut.label == "Netflix" ||
                shortcut.label == "電視 Netflix" ||
                shortcut.label == "电视 Netflix"
            ) -> "netflix"
    else -> null
}

@Composable
internal fun FullBleedBrandPill(
    iconKey: String,
    label: String,
    modifier: Modifier = Modifier,
    lang: ResolvedLang = ResolvedLang.ZH_TW,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        when (iconKey) {
            "nuvio" -> {
                Image(
                    painter = painterResource(id = R.drawable.ic_shortcut_nuvio),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            "youtube" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFFF0000)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayTriangleIcon(color = Color.White, size = 15.dp)
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "YouTube",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "spotify" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1DB954)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SpotifyWavesIcon(color = Color(0xFF111418))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Spotify",
                        color = Color(0xFF111418),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "netflix" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF141414)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "NETFLIX",
                        color = Color(0xFFE50914),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                    )
                }
            }
            "disneyplus" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF06113C), Color(0xFF113CCF)),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) { append("Disney") }
                            withStyle(SpanStyle(color = Color(0xFF67E8F9))) { append("+") }
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "primevideo" -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0F171E)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "prime video",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                    Canvas(modifier = Modifier.size(width = 42.dp, height = 7.dp)) {
                        val path = Path().apply {
                            moveTo(size.width * 0.1f, size.height * 0.25f)
                            quadraticTo(
                                size.width * 0.5f,
                                size.height * 1.1f,
                                size.width * 0.88f,
                                size.height * 0.25f,
                            )
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFF00A8E1),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                }
            }
            "appletv" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF111111)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = " tv+",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
            "max" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF001B94), Color(0xFF002BE7)),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "max",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                    )
                }
            }
            "twitch" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF9146FF)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .background(Color.White, RoundedCornerShape(2.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "T",
                            color = Color(0xFF9146FF),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Twitch",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "crunchyroll" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF47521)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFFF47521), CircleShape),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "CR",
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "bilibili" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFFB7299)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Canvas(modifier = Modifier.size(14.dp)) {
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(size.width * 0.08f, size.height * 0.25f),
                            size = Size(size.width * 0.84f, size.height * 0.65f),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                            style = Stroke(width = 1.6.dp.toPx()),
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(size.width * 0.28f, size.height * 0.08f),
                            end = Offset(size.width * 0.44f, size.height * 0.25f),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(size.width * 0.72f, size.height * 0.08f),
                            end = Offset(size.width * 0.56f, size.height * 0.25f),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "bilibili",
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "bahamut" -> {
                val bahamutText = RemoteI18n.localizedBoxPillLabel("bahamut", label, lang)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0B758A), Color(0xFF0E8FA8)),
                            ),
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayTriangleIcon(color = Color.White, size = 12.dp)
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = bahamutText,
                        color = Color.White,
                        fontSize = if (lang == ResolvedLang.EN) 10.sp else 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "hamivideo" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1C1F26)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Hami",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE11D48), RoundedCornerShape(3.dp))
                            .padding(horizontal = 3.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = "Video",
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }
            "linetv" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF06C755)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "LINE",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .background(Color.White, RoundedCornerShape(3.dp))
                            .padding(horizontal = 3.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = "TV",
                            color = Color(0xFF06C755),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                        )
                    }
                }
            }
            "kktv" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF101820)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White)) { append("KK") }
                            withStyle(SpanStyle(color = Color(0xFFFF4D6D))) { append("TV") }
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp,
                        maxLines = 1,
                    )
                }
            }
            "friday" -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFE81E4B)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "friDay",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 11.sp,
                        maxLines = 1,
                    )
                    Text(
                        text = if (lang == ResolvedLang.EN) "Video" else "影音",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 9.sp,
                        maxLines = 1,
                    )
                }
            }
            "iqiyi" -> {
                val iqiyiText = RemoteI18n.localizedBoxPillLabel("iqiyi", label, lang)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF00BE06)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "iQ",
                            color = Color(0xFF00BE06),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Black,
                        )
                    }
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = iqiyiText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "myvideo" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFF6B00), Color(0xFFF97316)),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "MyVideo",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                    )
                }
            }
            "stremio" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF4E38D6), Color(0xFF7B52FF)),
                            ),
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayTriangleIcon(color = Color.White, size = 12.dp)
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "Stremio",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
            "plex" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1F2329)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "plex",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                    )
                    Text(
                        text = "›",
                        color = Color(0xFFE5A00D),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }
            "jellyfin" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF00A4DC), Color(0xFFAA5CC3)),
                            ),
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .background(Color.White.copy(alpha = 0.9f), CircleShape),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Jellyfin",
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "kodi" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF17B2E7), Color(0xFF0E6F9E)),
                            ),
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "◆ Kodi",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "smarttube" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFB71C1C)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "⚡SmartTube",
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "ytmusic" -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF181818)),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(Color(0xFFFF0000), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        PlayTriangleIcon(color = Color.White, size = 8.dp)
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Music",
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "applemusic" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFA233B), Color(0xFFFB5C74)),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "♪ Music",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            "kkbox" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF00AED9)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "KKBOX",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                    )
                }
            }
            "livetv" -> {
                val liveTvText = RemoteI18n.localizedBoxPillLabel("livetv", label, lang)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0E7490), Color(0xFF0284C7)),
                            ),
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Canvas(modifier = Modifier.size(14.dp)) {
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(size.width * 0.08f, size.height * 0.22f),
                            size = Size(size.width * 0.84f, size.height * 0.58f),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                        drawLine(
                            color = Color.White,
                            start = Offset(size.width * 0.30f, size.height * 0.88f),
                            end = Offset(size.width * 0.70f, size.height * 0.88f),
                            strokeWidth = 1.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = liveTvText,
                        color = Color.White,
                        fontSize = if (lang == ResolvedLang.EN) 10.5.sp else 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2563EB), Color(0xFF7C3AED)),
                            ),
                        )
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label.trim().take(6).ifEmpty { "?" },
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayTriangleIcon(color: Color, size: androidx.compose.ui.unit.Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val path = Path().apply {
            moveTo(this@Canvas.size.width * 0.25f, this@Canvas.size.height * 0.16f)
            lineTo(this@Canvas.size.width * 0.85f, this@Canvas.size.height * 0.5f)
            lineTo(this@Canvas.size.width * 0.25f, this@Canvas.size.height * 0.84f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
private fun SpotifyWavesIcon(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val stroke1 = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val stroke2 = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        val stroke3 = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
        val p1 = Path().apply {
            moveTo(size.width * 0.14f, size.height * 0.34f)
            quadraticTo(
                size.width * 0.5f,
                size.height * 0.22f,
                size.width * 0.88f,
                size.height * 0.42f,
            )
        }
        val p2 = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.55f)
            quadraticTo(
                size.width * 0.52f,
                size.height * 0.45f,
                size.width * 0.82f,
                size.height * 0.62f,
            )
        }
        val p3 = Path().apply {
            moveTo(size.width * 0.26f, size.height * 0.74f)
            quadraticTo(
                size.width * 0.52f,
                size.height * 0.66f,
                size.width * 0.76f,
                size.height * 0.8f,
            )
        }
        drawPath(p1, color = color, style = stroke1)
        drawPath(p2, color = color, style = stroke2)
        drawPath(p3, color = color, style = stroke3)
    }
}
