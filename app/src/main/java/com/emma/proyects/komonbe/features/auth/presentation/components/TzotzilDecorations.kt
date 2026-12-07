package com.emma.proyects.komonbe.features.auth.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.IndigoMayaLight
import com.emma.proyects.komonbe.ui.theme.JadeLight
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.OnJadeContainer
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import com.emma.proyects.komonbe.ui.theme.SplashAccentTeal
import com.emma.proyects.komonbe.ui.theme.SurfaceCard
import com.emma.proyects.komonbe.ui.theme.ZinacantanPurple

enum class TzotzilPatternStyle {
    LIGHT_MIST,
    INDIGO_SPLASH,
}

@Composable
fun TzotzilPatternBackground(
    modifier: Modifier = Modifier,
    style: TzotzilPatternStyle = TzotzilPatternStyle.LIGHT_MIST,
    showCenterHalo: Boolean = false,
    fillMaxSize: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val baseColor = when (style) {
        TzotzilPatternStyle.LIGHT_MIST -> HighlandMist
        TzotzilPatternStyle.INDIGO_SPLASH -> IndigoMaya
    }

    val boxModifier = if (fillMaxSize) {
        modifier.fillMaxSize()
    } else {
        modifier
    }.background(baseColor)

    Box(modifier = boxModifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawTzotzilWeave(style = style, showCenterHalo = showCenterHalo)
        }
        content()
    }
}

private fun DrawScope.drawTzotzilWeave(
    style: TzotzilPatternStyle,
    showCenterHalo: Boolean,
) {
    val outerDiamondColor = when (style) {
        TzotzilPatternStyle.LIGHT_MIST -> ZinacantanPurple.copy(alpha = 0.08f)
        TzotzilPatternStyle.INDIGO_SPLASH -> Color.White.copy(alpha = 0.14f)
    }
    val innerDiamondColor = when (style) {
        TzotzilPatternStyle.LIGHT_MIST -> IndigoMaya.copy(alpha = 0.07f)
        TzotzilPatternStyle.INDIGO_SPLASH -> Color.White.copy(alpha = 0.16f)
    }
    val centerFillColor = when (style) {
        TzotzilPatternStyle.LIGHT_MIST -> QuetzalTurquoise.copy(alpha = 0.09f)
        TzotzilPatternStyle.INDIGO_SPLASH -> SplashAccentTeal.copy(alpha = 0.18f)
    }
    val zigzagColor = when (style) {
        TzotzilPatternStyle.LIGHT_MIST -> QuetzalTurquoise.copy(alpha = 0.07f)
        TzotzilPatternStyle.INDIGO_SPLASH -> SplashAccentTeal.copy(alpha = 0.16f)
    }

    val tileW = 108.dp.toPx()
    val tileH = 128.dp.toPx()
    val outerHalf = 34.dp.toPx()
    val midHalf = 22.dp.toPx()
    val innerHalf = 11.dp.toPx()
    val coreHalf = 5.dp.toPx()
    val dotOffset = outerHalf + 5.dp.toPx()
    val dotRadius = 2.dp.toPx()
    val strokeWidth = 1.2.dp.toPx()

    val cols = (size.width / tileW).toInt() + 2
    val rows = (size.height / tileH).toInt() + 2

    for (row in 0..rows) {
        val baseY = row * tileH + tileH * 0.5f
        val zigStep = 18.dp.toPx()
        val zigAmp = 6.dp.toPx()
        val zigPath = Path().apply {
            moveTo(0f, baseY)
            var x = 0f
            var up = true
            while (x < size.width + zigStep) {
                x += zigStep
                val y = if (up) baseY - zigAmp else baseY + zigAmp
                lineTo(x, y)
                up = !up
            }
        }
        drawPath(
            path = zigPath,
            color = zigzagColor,
            style = Stroke(width = 1.3.dp.toPx()),
        )
    }

    for (row in 0..rows) {
        val xShift = if (row % 2 == 1) tileW * 0.5f else 0f
        val cy = row * tileH + tileH * 0.25f
        for (col in -1..cols) {
            val cx = col * tileW + xShift
            drawDiamondStroke(cx, cy, outerHalf, outerDiamondColor, strokeWidth)
            drawDiamondStroke(cx, cy, midHalf, innerDiamondColor, strokeWidth)
            drawDiamondStroke(cx, cy, innerHalf, outerDiamondColor, strokeWidth)
            drawDiamondFill(cx, cy, coreHalf, centerFillColor)

            drawCircle(outerDiamondColor, dotRadius, Offset(cx, cy - dotOffset))
            drawCircle(outerDiamondColor, dotRadius, Offset(cx, cy + dotOffset))
            drawCircle(outerDiamondColor, dotRadius, Offset(cx - dotOffset, cy))
            drawCircle(outerDiamondColor, dotRadius, Offset(cx + dotOffset, cy))
        }
    }

    if (showCenterHalo) {
        val centerX = size.width * 0.5f
        val centerY = size.height * 0.39f
        drawDiamondStroke(centerX, centerY, 122.dp.toPx(), SplashAccentTeal.copy(alpha = 0.42f), 2.dp.toPx())
        drawDiamondStroke(centerX, centerY, 98.dp.toPx(), Color.White.copy(alpha = 0.30f), 1.6.dp.toPx())
    }
}

private fun DrawScope.drawDiamondStroke(
    cx: Float,
    cy: Float,
    halfSize: Float,
    color: Color,
    strokeWidth: Float,
) {
    drawPath(path = diamondPath(cx, cy, halfSize), color = color, style = Stroke(width = strokeWidth))
}

private fun DrawScope.drawDiamondFill(
    cx: Float,
    cy: Float,
    halfSize: Float,
    color: Color,
) {
    drawPath(path = diamondPath(cx, cy, halfSize), color = color)
}

private fun diamondPath(cx: Float, cy: Float, halfSize: Float): Path = Path().apply {
    moveTo(cx, cy - halfSize)
    lineTo(cx + halfSize, cy)
    lineTo(cx, cy + halfSize)
    lineTo(cx - halfSize, cy)
    close()
}

@Composable
fun TzotzilGrecaBorder(
    modifier: Modifier = Modifier,
    darkBackground: Boolean = false,
) {
    val palette = if (darkBackground) {
        listOf(SplashAccentTeal, IndigoMayaLight, ZinacantanPurple, SplashAccentTeal)
    } else {
        listOf(IndigoMaya, QuetzalTurquoise, ZinacantanPurple, IndigoMayaLight)
    }
    val innerDotColor = if (darkBackground) IndigoMaya else SurfaceCard

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp),
    ) {
        val step = 18.dp.toPx()
        val halfW = 7.dp.toPx()
        val halfH = 4.5.dp.toPx()
        val cy = size.height * 0.5f
        val count = (size.width / step).toInt() + 2

        for (i in 0 until count) {
            val cx = i * step + step * 0.5f
            val color = palette[i % palette.size]
            val p = Path().apply {
                moveTo(cx, cy - halfH)
                lineTo(cx + halfW, cy)
                lineTo(cx, cy + halfH)
                lineTo(cx - halfW, cy)
                close()
            }
            drawPath(path = p, color = color)
            drawCircle(
                color = innerDotColor,
                radius = 1.6.dp.toPx(),
                center = Offset(cx, cy),
            )
        }
    }
}

@Composable
fun KomonBeBrandEmblem(
    modifier: Modifier = Modifier,
    containerSize: Dp = 72.dp,
    containerColor: Color = IndigoMayaLight,
) {
    val diamondSize = containerSize * 0.56f
    val iconSize = containerSize * 0.28f

    Box(
        modifier = modifier
            .size(containerSize)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(diamondSize)) {
            val half = size.minDimension * 0.44f
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            drawPath(
                path = diamondPath(cx, cy, half),
                color = QuetzalTurquoise,
                style = Stroke(width = 2.4.dp.toPx()),
            )
        }
        Icon(
            imageVector = Icons.Rounded.DirectionsCar,
            contentDescription = null,
            tint = IndigoMaya,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun KomonBePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                ),
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun CarpoolTrustBanner(
    modifier: Modifier = Modifier,
    text: String = "Viaje compartido • Sin fin de lucro",
) {
    Surface(
        color = JadeLight,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            Icon(
                imageVector = Icons.Outlined.VerifiedUser,
                contentDescription = null,
                tint = QuetzalTurquoise,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = OnJadeContainer,
            )
        }
    }
}

@Composable
fun InlineErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = "Error",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
}

@Composable
fun KomonBeSuccessBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = JadeLight,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, QuetzalTurquoise.copy(alpha = 0.4f)),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = QuetzalTurquoise,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.labelSmall,
                color = OnJadeContainer,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Cerrar aviso",
                    tint = OnJadeContainer,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
internal fun authTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = IndigoMaya,
    unfocusedBorderColor = LightThreadOutline,
    focusedContainerColor = SurfaceCard,
    unfocusedContainerColor = SurfaceCard,
    errorContainerColor = SurfaceCard,
)
