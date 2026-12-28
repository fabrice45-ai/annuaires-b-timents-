package fr.annuairebatiment.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.annuairebatiment.R
import fr.annuairebatiment.util.ExpiryStatus
import java.util.Locale

object WarmColors {
    val Background = Color(0xFFFAF6F0)
    val Paper = Color(0xFFFFFFFF)
    val Ink = Color(0xFF3D2C29)
    val Muted = Color(0xFF6B5B55)
    val Line = Color(0xFFEADFD3)
    val Terracotta = Color(0xFFA64B2A)
    val TerracottaDark = Color(0xFF8F4228)
    val Peach = Color(0xFFF4D7C8)
    val Sand = Color(0xFFF1E5D4)
    val Sage = Color(0xFF4F6B52)
    val SageLight = Color(0xFFE3EDE3)
    val Amber = Color(0xFF8A5A12)
    val AmberLight = Color(0xFFF8EBD4)
    val Red = Color(0xFFB42318)
    val RedLight = Color(0xFFFEE4E2)
    val White = Color(0xFFFFFFFF)
}

private val LatoFamily = FontFamily(
    Font(R.font.lato_regular, FontWeight.Normal),
    Font(R.font.lato_bold, FontWeight.Bold),
    Font(R.font.lato_black, FontWeight.Black)
)

private val HomeTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Black,
        fontSize = 34.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Black,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelSmall = TextStyle(
        fontFamily = LatoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

private val WarmColorScheme = lightColorScheme(
    primary = WarmColors.Terracotta,
    onPrimary = WarmColors.White,
    primaryContainer = WarmColors.Peach,
    onPrimaryContainer = WarmColors.TerracottaDark,
    secondary = WarmColors.Sage,
    onSecondary = WarmColors.White,
    secondaryContainer = WarmColors.SageLight,
    onSecondaryContainer = Color(0xFF344A36),
    tertiary = WarmColors.Amber,
    onTertiary = WarmColors.White,
    tertiaryContainer = WarmColors.AmberLight,
    onTertiaryContainer = Color(0xFF6B4310),
    background = WarmColors.Background,
    onBackground = WarmColors.Ink,
    surface = WarmColors.Paper,
    onSurface = WarmColors.Ink,
    surfaceVariant = WarmColors.Sand,
    onSurfaceVariant = WarmColors.Muted,
    outline = WarmColors.Line,
    outlineVariant = WarmColors.Line,
    error = WarmColors.Red,
    onError = WarmColors.White,
    errorContainer = WarmColors.RedLight,
    onErrorContainer = Color(0xFF912018)
)

@Composable
fun WarmHomeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarmColorScheme,
        typography = HomeTypography,
        content = content
    )
}

@Composable
fun WarmCard(
    modifier: Modifier = Modifier,
    containerColor: Color = WarmColors.Paper,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(1.dp, WarmColors.Line),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

enum class HomeIconKind {
    HOUSE,
    SEARCH,
    SHIELD,
    FOLDER,
    HELP,
    CHECK,
    ALERT
}

@Composable
fun HomeIcon(
    kind: HomeIconKind,
    modifier: Modifier = Modifier,
    tint: Color = WarmColors.Terracotta
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val strokeWidth = size.minDimension * 0.07f
            val stroke = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
            when (kind) {
                HomeIconKind.HOUSE -> {
                    val roof = Path().apply {
                        moveTo(w * 0.08f, h * 0.46f)
                        lineTo(w * 0.50f, h * 0.10f)
                        lineTo(w * 0.92f, h * 0.46f)
                    }
                    drawPath(roof, tint, style = stroke)
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(w * 0.20f, h * 0.42f),
                        size = Size(w * 0.60f, h * 0.46f),
                        cornerRadius = CornerRadius(w * 0.05f),
                        style = stroke
                    )
                    drawLine(
                        tint,
                        Offset(w * 0.43f, h * 0.88f),
                        Offset(w * 0.43f, h * 0.62f),
                        strokeWidth
                    )
                    drawLine(
                        tint,
                        Offset(w * 0.43f, h * 0.62f),
                        Offset(w * 0.60f, h * 0.62f),
                        strokeWidth
                    )
                    drawLine(
                        tint,
                        Offset(w * 0.60f, h * 0.62f),
                        Offset(w * 0.60f, h * 0.88f),
                        strokeWidth
                    )
                }

                HomeIconKind.SEARCH -> {
                    drawCircle(
                        color = tint,
                        radius = w * 0.28f,
                        center = Offset(w * 0.38f, h * 0.38f),
                        style = stroke
                    )
                    drawLine(
                        tint,
                        Offset(w * 0.60f, h * 0.60f),
                        Offset(w * 0.90f, h * 0.90f),
                        strokeWidth,
                        StrokeCap.Round
                    )
                }

                HomeIconKind.SHIELD -> {
                    val shield = Path().apply {
                        moveTo(w * 0.50f, h * 0.06f)
                        lineTo(w * 0.86f, h * 0.20f)
                        lineTo(w * 0.80f, h * 0.58f)
                        lineTo(w * 0.50f, h * 0.94f)
                        lineTo(w * 0.20f, h * 0.58f)
                        lineTo(w * 0.14f, h * 0.20f)
                        close()
                    }
                    drawPath(shield, tint, style = stroke)
                    drawLine(
                        tint,
                        Offset(w * 0.30f, h * 0.48f),
                        Offset(w * 0.44f, h * 0.62f),
                        strokeWidth,
                        StrokeCap.Round
                    )
                    drawLine(
                        tint,
                        Offset(w * 0.44f, h * 0.62f),
                        Offset(w * 0.72f, h * 0.32f),
                        strokeWidth,
                        StrokeCap.Round
                    )
                }

                HomeIconKind.FOLDER -> {
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(w * 0.08f, h * 0.28f),
                        size = Size(w * 0.84f, h * 0.58f),
                        cornerRadius = CornerRadius(w * 0.08f),
                        style = stroke
                    )
                    val tab = Path().apply {
                        moveTo(w * 0.10f, h * 0.30f)
                        lineTo(w * 0.28f, h * 0.12f)
                        lineTo(w * 0.55f, h * 0.12f)
                        lineTo(w * 0.65f, h * 0.28f)
                    }
                    drawPath(tab, tint, style = stroke)
                }

                HomeIconKind.HELP -> {
                    drawCircle(
                        color = tint,
                        radius = size.minDimension * 0.44f,
                        style = stroke
                    )
                }

                HomeIconKind.CHECK -> {
                    drawCircle(color = tint, radius = size.minDimension * 0.50f)
                    drawLine(
                        WarmColors.White,
                        Offset(w * 0.22f, h * 0.52f),
                        Offset(w * 0.42f, h * 0.70f),
                        strokeWidth,
                        StrokeCap.Round
                    )
                    drawLine(
                        WarmColors.White,
                        Offset(w * 0.42f, h * 0.70f),
                        Offset(w * 0.78f, h * 0.30f),
                        strokeWidth,
                        StrokeCap.Round
                    )
                }

                HomeIconKind.ALERT -> {
                    val triangle = Path().apply {
                        moveTo(w * 0.50f, h * 0.08f)
                        lineTo(w * 0.94f, h * 0.88f)
                        lineTo(w * 0.06f, h * 0.88f)
                        close()
                    }
                    drawPath(triangle, tint, style = stroke)
                    drawLine(
                        tint,
                        Offset(w * 0.50f, h * 0.36f),
                        Offset(w * 0.50f, h * 0.62f),
                        strokeWidth,
                        StrokeCap.Round
                    )
                    drawCircle(
                        color = tint,
                        radius = strokeWidth * 0.55f,
                        center = Offset(w * 0.50f, h * 0.74f)
                    )
                }
            }
        }
        if (kind == HomeIconKind.HELP) {
            Text(
                text = "?",
                color = tint,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CompanyAvatar(name: String, modifier: Modifier = Modifier.size(56.dp)) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = WarmColors.Peach
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = companyInitials(name),
                color = WarmColors.TerracottaDark,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
fun HomeStatusChip(
    status: ExpiryStatus,
    label: String,
    modifier: Modifier = Modifier
) {
    val containerColor = when (status) {
        ExpiryStatus.VALID -> WarmColors.SageLight
        ExpiryStatus.EXPIRING_SOON -> WarmColors.AmberLight
        ExpiryStatus.EXPIRED -> WarmColors.RedLight
        ExpiryStatus.UNKNOWN -> WarmColors.Sand
    }
    val contentColor = when (status) {
        ExpiryStatus.VALID -> WarmColors.Sage
        ExpiryStatus.EXPIRING_SOON -> WarmColors.Amber
        ExpiryStatus.EXPIRED -> WarmColors.Red
        ExpiryStatus.UNKNOWN -> WarmColors.Muted
    }
    val iconKind = when (status) {
        ExpiryStatus.VALID -> HomeIconKind.CHECK
        ExpiryStatus.UNKNOWN -> HomeIconKind.HELP
        else -> HomeIconKind.ALERT
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeIcon(
                kind = iconKind,
                modifier = Modifier.size(16.dp),
                tint = contentColor
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

fun companyInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase(Locale.ROOT)
        else -> (parts[0].first().toString() + parts[1].first()).uppercase(Locale.ROOT)
    }
}

fun homeInsuranceLabel(status: ExpiryStatus): String = when (status) {
    ExpiryStatus.VALID -> "Assurance à jour"
    ExpiryStatus.EXPIRING_SOON -> "Assurance : bientôt"
    ExpiryStatus.EXPIRED -> "Assurance expirée"
    ExpiryStatus.UNKNOWN -> "Assurance à voir"
}

fun homeQualificationLabel(status: ExpiryStatus, rgeOnly: Boolean): String = when (status) {
    ExpiryStatus.VALID -> if (rgeOnly) "RGE à jour" else "Qualifications à jour"
    ExpiryStatus.EXPIRING_SOON -> if (rgeOnly) "RGE : bientôt" else "Qualifications : bientôt"
    ExpiryStatus.EXPIRED -> if (rgeOnly) "RGE expiré" else "Qualifications expirées"
    ExpiryStatus.UNKNOWN -> if (rgeOnly) "RGE à vérifier" else "Qualifications à vérifier"
}

fun qualificationCountLabel(count: Int): String = when (count) {
    0 -> "Aucune qualification"
    1 -> "1 qualification"
    else -> "$count qualifications"
}

fun insuranceCountLabel(count: Int): String = when (count) {
    0 -> "0 assurance"
    1 -> "1 assurance"
    else -> "$count assurances"
}
