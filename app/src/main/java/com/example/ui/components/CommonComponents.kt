package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.DeepOutline
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldRich
import com.example.ui.theme.LocalNinjaAccent
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun rememberMetallicGoldBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "goldShimmer")
    val x by transition.animateFloat(
        initialValue = 0f,
        targetValue = 620f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )
    return Brush.linearGradient(
        colors = listOf(GoldDeep, GoldBright, GoldPrimary, Color.White.copy(alpha = 0.92f), GoldRich, GoldAmber),
        start = Offset(x - 240f, 0f),
        end = Offset(x + 180f, 90f)
    )
}

@Composable
fun TestNinjaLogoImage(
    size: Dp,
    cornerRadius: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    val accent = LocalNinjaAccent.current
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_test_ninja_logo) else null
    AsyncImage(
        model = R.drawable.img_test_ninja_logo,
        contentDescription = stringResource(R.string.cd_brand_crest),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(accent.primary, accent.secondary)),
                shape = RoundedCornerShape(cornerRadius)
            )
    )
}

@Composable
fun MetallicBrandTitle(
    fontSize: TextUnit = 26.sp,
    textAlign: TextAlign = TextAlign.Center,
    modifier: Modifier = Modifier
) {
    val goldBrush = rememberMetallicGoldBrush()
    Text(
        text = stringResource(R.string.brand_name),
        textAlign = textAlign,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            fontFamily = OrbitronFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            letterSpacing = 1.6.sp,
            brush = goldBrush,
            shadow = Shadow(
                color = GoldAmber.copy(alpha = 0.55f),
                offset = Offset(0f, 3f),
                blurRadius = 10f
            )
        ),
        modifier = modifier
    )
}

@Composable
fun BrandStackBlock(
    logoSize: Dp = 76.dp,
    titleSize: TextUnit = 24.sp,
    modifier: Modifier = Modifier
) {
    val accent = LocalNinjaAccent.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TestNinjaLogoImage(size = logoSize, cornerRadius = 18.dp)
        MetallicBrandTitle(fontSize = titleSize)
        Text(
            text = stringResource(R.string.brand_tagline),
            style = MaterialTheme.typography.labelLarge,
            color = accent.secondary,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.brand_subtext),
            style = MaterialTheme.typography.labelMedium,
            color = GoldBright,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun LiveCountdownBanner(
    examTitle: String,
    targetEpochMillis: Long,
    modifier: Modifier = Modifier
) {
    val accent = LocalNinjaAccent.current
    var remainingSec by remember(targetEpochMillis) {
        mutableLongStateOf(((targetEpochMillis - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L))
    }
    LaunchedEffect(targetEpochMillis) {
        while (true) {
            val sec = ((targetEpochMillis - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
            remainingSec = sec
            if (sec == 0L) break
            delay(1000L)
        }
    }

    val days = remainingSec / 86400
    val hours = (remainingSec % 86400) / 3600
    val mins = (remainingSec % 3600) / 60
    val secs = remainingSec % 60

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(listOf(accent.primary.copy(alpha = 0.8f), accent.secondary.copy(alpha = 0.7f)))
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = stringResource(R.string.cd_timer),
                        tint = accent.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = examTitle.ifBlank { "LIVE EXAM COUNTDOWN" },
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = accent.secondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (remainingSec > 0) "LIVE" else "STARTED",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CountdownCell("%02d".format(days), "DAYS", accent.primary, Modifier.weight(1f))
                CountdownCell("%02d".format(hours), "HRS", accent.secondary, Modifier.weight(1f))
                CountdownCell("%02d".format(mins), "MIN", accent.primary, Modifier.weight(1f))
                CountdownCell("%02d".format(secs), "SEC", accent.secondary, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CountdownCell(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = CarbonElevated,
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

fun localTimeGreeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..20 -> "Good Evening"
        else -> "Good Night"
    }
}

@Composable
fun StatusPill(text: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun NeonMessageBanner(message: String, isError: Boolean, modifier: Modifier = Modifier) {
    val borderColor = if (isError) MaterialTheme.colorScheme.error else LocalNinjaAccent.current.secondary
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else CarbonElevated,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.7f))
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) Color(0xFFFFB4C2) else TextPrimary
        )
    }
}

@Composable
fun MetricTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = CarbonSurface,
        border = BorderStroke(1.dp, DeepOutline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = OrbitronFontFamily),
                color = color,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1
            )
        }
    }
}
