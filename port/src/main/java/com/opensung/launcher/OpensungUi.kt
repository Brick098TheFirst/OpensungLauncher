package com.opensung.launcher

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val OpensungLight = lightColorScheme(
    primary = Color(0xFF6C4CF1),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7DFFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1E192B),
    tertiary = Color(0xFFB83A87),
    tertiaryContainer = Color(0xFFFFD8E7),
    onTertiaryContainer = Color(0xFF3E0023),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1B1A22),
    surface = Color(0xFFFBF8FF),
    onSurface = Color(0xFF1B1A22),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF7A757F),
    outlineVariant = Color(0xFFCAC4CF),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF5F1FB),
    surfaceContainer = Color(0xFFF0EBF6),
    surfaceContainerHigh = Color(0xFFEAE5F0),
    surfaceContainerHighest = Color(0xFFE4DFEA),
)

private val OpensungDark = darkColorScheme(
    primary = Color(0xFFCFBCFF),
    onPrimary = Color(0xFF361E7A),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = Color(0xFFCCC2DC),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFFFB0D0),
    tertiaryContainer = Color(0xFF84355C),
    onTertiaryContainer = Color(0xFFFFD8E7),
    background = Color(0xFF131018),
    onBackground = Color(0xFFE8E0F0),
    surface = Color(0xFF131018),
    onSurface = Color(0xFFE8E0F0),
    surfaceVariant = Color(0xFF49454E),
    onSurfaceVariant = Color(0xFFCAC4CF),
    outline = Color(0xFF948F99),
    outlineVariant = Color(0xFF49454E),
    surfaceContainerLowest = Color(0xFF0D0B12),
    surfaceContainerLow = Color(0xFF1B1724),
    surfaceContainer = Color(0xFF201B2B),
    surfaceContainerHigh = Color(0xFF2A2436),
    surfaceContainerHighest = Color(0xFF342D42),
)

private val BaseTypography = Typography()
private fun TextStyle.strong(w: FontWeight = FontWeight.SemiBold) = copy(fontWeight = w)
private val OpensungTypography = Typography(
    headlineLarge = BaseTypography.headlineLarge.strong(FontWeight.Bold),
    headlineMedium = BaseTypography.headlineMedium.strong(FontWeight.Bold),
    headlineSmall = BaseTypography.headlineSmall.strong(FontWeight.SemiBold),
    titleLarge = BaseTypography.titleLarge.strong(FontWeight.SemiBold),
    titleMedium = BaseTypography.titleMedium.strong(FontWeight.SemiBold),
    titleSmall = BaseTypography.titleSmall.strong(FontWeight.Medium),
    bodyLarge = BaseTypography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = BaseTypography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = BaseTypography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = BaseTypography.labelLarge.strong(FontWeight.SemiBold),
    labelMedium = BaseTypography.labelMedium.strong(FontWeight.Medium),
    labelSmall = BaseTypography.labelSmall.strong(FontWeight.Medium),
)
private val OpensungShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun OpensungTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val scheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dark -> dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> dynamicLightColorScheme(context)
        dark -> OpensungDark
        else -> OpensungLight
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = OpensungTypography,
        shapes = OpensungShapes,
        content = content,
    )
}

@Composable
fun OpensungCard(
    title: String? = null,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(vertical = 10.dp)) {
            if (title != null) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (subtitle != null) {
                        Text(
                            subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            content()
        }
    }
}

@Composable
fun OpensungSwitchRow(
    title: String,
    detail: String? = null,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (detail != null) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun OpensungChipRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 4.dp),
    ) {
        options.forEachIndexed { index, text ->
            val selected = index == selectedIndex
            Surface(
                onClick = { onSelect(index) },
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
            ) {
                Text(
                    text,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
    }
}

private fun shapeFor(key: String): Shape = when (key) {
    "circle" -> GenericShape { s, _ ->
        addOval(androidx.compose.ui.geometry.Rect(0f, 0f, s.width, s.height))
    }
    "square" -> RoundedCornerShape(percent = 14)
    "four_sided_cookie" -> RoundedCornerShape(percent = 28)
    "seven_sided_cookie" -> RoundedCornerShape(percent = 38)
    "arch" -> RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomStartPercent = 10, bottomEndPercent = 10)
    "squircle" -> GenericShape { s, _ ->
        val w = s.width; val h = s.height
        moveTo(w * 0.5f, 0f)
        cubicTo(w * 0.12f, 0f, 0f, h * 0.12f, 0f, h * 0.5f)
        cubicTo(0f, h * 0.88f, w * 0.12f, h, w * 0.5f, h)
        cubicTo(w * 0.88f, h, w, h * 0.88f, w, h * 0.5f)
        cubicTo(w, h * 0.12f, w * 0.88f, 0f, w * 0.5f, 0f)
        close()
    }
    "rounded_square" -> RoundedCornerShape(percent = 24)
    "teardrop" -> GenericShape { s, _ ->
        val w = s.width; val h = s.height
        moveTo(w * 0.5f, 0f)
        arcTo(androidx.compose.ui.geometry.Rect(0f, 0f, w, h), 180f, 180f, false)
        lineTo(w, h * 0.85f)
        cubicTo(w, h * 0.93f, w * 0.93f, h, w * 0.85f, h)
        lineTo(w * 0.5f, h)
        arcTo(androidx.compose.ui.geometry.Rect(0f, 0f, w, h), 90f, 90f, false)
        close()
    }
    "hexagon" -> GenericShape { s, _ ->
        val w = s.width; val h = s.height
        val pts = listOf(0.25f to 0.03f, 0.75f to 0.03f, 1f to 0.5f, 0.75f to 0.97f, 0.25f to 0.97f, 0f to 0.5f)
        moveTo(w * pts[0].first, h * pts[0].second)
        for (i in 1 until pts.size) lineTo(w * pts[i].first, h * pts[i].second)
        close()
    }
    "octagon" -> GenericShape { s, _ ->
        val w = s.width; val h = s.height
        val pts = listOf(0.29f to 0f, 0.71f to 0f, 1f to 0.29f, 1f to 0.71f, 0.71f to 1f, 0.29f to 1f, 0f to 0.71f, 0f to 0.29f)
        moveTo(w * pts[0].first, h * pts[0].second)
        for (i in 1 until pts.size) lineTo(w * pts[i].first, h * pts[i].second)
        close()
    }
    "diamond" -> GenericShape { s, _ ->
        val w = s.width; val h = s.height
        moveTo(w * 0.5f, 0f); lineTo(w, h * 0.5f); lineTo(w * 0.5f, h); lineTo(0f, h * 0.5f); close()
    }
    "leaf" -> GenericShape { s, _ ->
        val w = s.width; val h = s.height
        moveTo(0f, h * 0.5f)
        cubicTo(0f, h * 0.2f, w * 0.2f, 0f, w * 0.5f, 0f)
        lineTo(w, 0f); lineTo(w, h * 0.5f)
        cubicTo(w, h * 0.8f, w * 0.8f, h, w * 0.5f, h)
        cubicTo(w * 0.2f, h, 0f, h * 0.8f, 0f, h * 0.5f)
        close()
    }
    "shield" -> GenericShape { s, _ ->
        val w = s.width; val h = s.height
        moveTo(w * 0.5f, 0f); lineTo(w, h * 0.16f); lineTo(w, h * 0.55f)
        cubicTo(w, h * 0.78f, w * 0.78f, h * 0.94f, w * 0.5f, h)
        cubicTo(w * 0.22f, h * 0.94f, 0f, h * 0.78f, 0f, h * 0.55f)
        lineTo(0f, h * 0.16f); close()
    }
    "star" -> GenericShape { s, _ ->
        val w = s.width; val h = s.height
        val cx = w / 2f; val cy = h / 2f
        val outer = w * 0.52f; val inner = w * 0.24f
        for (i in 0 until 10) {
            val ang = -Math.PI / 2 + i * Math.PI / 5
            val r = if (i % 2 == 0) outer else inner
            val x = cx + (r * Math.cos(ang)).toFloat()
            val y = cy + (r * Math.sin(ang)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    else -> RoundedCornerShape(percent = 24)
}

@Composable
fun OpensungShapePreview(
    key: String,
    selected: Boolean,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
        border = androidx.compose.foundation.BorderStroke(
            if (selected) 1.5.dp else 0.dp,
            if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        ),
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
            Box(
                Modifier
                    .size(34.dp)
                    .clip(shapeFor(key))
                    .background(Brush.linearGradient(listOf(Color(0xFF7C5CFF), Color(0xFFE0447C), Color(0xFFF4B740)))),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                maxLines = 2,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@Composable
fun OpensungRadioRow(
    title: String,
    detail: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (detail != null) {
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(2.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
            }
        }
    }
}
