package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AntiqueGoldAccent
import kotlin.math.min

/**
 * Traditional 8-point Rub el Hizb geometric medallion framing a Juz number.
 */
@Composable
fun RubElHizbMedallion(
    number: Int,
    selected: Boolean,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier,
) {
    val fillColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    }
    val strokeColor = if (selected) {
        AntiqueGoldAccent
    } else {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f)
    }
    val textColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val side = min(this.size.width, this.size.height) * 0.64f
            val topLeft = Offset((this.size.width - side) / 2f, (this.size.height - side) / 2f)
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val rectSize = Size(side, side)
            val stroke = Stroke(width = 1.6.dp.toPx())

            drawRect(color = fillColor, topLeft = topLeft, size = rectSize)
            rotate(degrees = 45f, pivot = center) {
                drawRect(color = fillColor, topLeft = topLeft, size = rectSize)
            }

            drawRect(color = strokeColor, topLeft = topLeft, size = rectSize, style = stroke)
            rotate(degrees = 45f, pivot = center) {
                drawRect(color = strokeColor, topLeft = topLeft, size = rectSize, style = stroke)
            }
        }
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = textColor,
        )
    }
}

/**
 * Subtle geometric lattice divider used between sections for manuscript polish.
 */
@Composable
fun ManuscriptDivider(modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
    val diamondColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.height(16.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(lineColor),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Canvas(modifier = Modifier.size(10.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val path = Path().apply {
                moveTo(cx, 0f)
                lineTo(size.width, cy)
                lineTo(cx, size.height)
                lineTo(0f, cy)
                close()
            }
            drawPath(path = path, color = diamondColor)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(lineColor),
        )
    }
}

/**
 * Animated / static radial accuracy ring for the Results screen.
 */
@Composable
fun ScoreProgressRing(
    percentage: Int,
    correctCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier,
) {
    val trackColor = Color.White.copy(alpha = 0.22f)
    val arcColor = when {
        percentage >= 80 -> AntiqueGoldAccent
        percentage >= 50 -> Color(0xFF9BE7C4)
        else -> Color(0xFFF3B3A6)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(148.dp),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 11.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = (percentage.coerceIn(0, 100) / 100f) * 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percentage%",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
            )
            Text(
                text = "$correctCount / $totalCount",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
    }
}

/**
 * Delicate gold-rimmed badge pill used for references and question tags.
 */
@Composable
fun ReferenceBadge(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    borderColor: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(containerColor, RoundedCornerShape(999.dp))
            .border(1.dp, borderColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}
