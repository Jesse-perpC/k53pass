package com.perpcorp.k53pass.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.perpcorp.k53pass.model.SignVisualType
import com.perpcorp.k53pass.ui.theme.SpaceGroteskFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val SignRed = Color(0xFFD92D20)
private val SignBlue = Color(0xFF155EEF)
private val SignGreen = Color(0xFF0B7A4B)
private val SignYellow = Color(0xFFFACC15)
private val SignBlack = Color(0xFF111827)
private val SignWhite = Color(0xFFFFFFFF)
private val Tarmac = Color(0xFF28303B)

@Composable
fun RoadSignCanvas(
    visualType: SignVisualType,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp
) {
    val textMeasurer = rememberTextMeasurer()
    Box(
        modifier = modifier
            .size(size)
            .aspectRatio(1f)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = min(this.size.width, this.size.height)
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = s * 0.44f

            when (visualType) {
                SignVisualType.STOP_OCTAGON -> drawStopSign(cx, cy, r, textMeasurer)
                SignVisualType.YIELD_TRIANGLE -> drawYieldTriangle(cx, cy, r)
                SignVisualType.SPEED_LIMIT_60 -> drawSpeedCircle(cx, cy, r, "60", SignWhite, textMeasurer)
                SignVisualType.SPEED_LIMIT_120 -> drawSpeedCircle(cx, cy, r, "120", SignWhite, textMeasurer)
                SignVisualType.NO_OVERTAKING -> drawNoOvertaking(cx, cy, r)
                SignVisualType.NO_U_TURN -> drawNoUTurn(cx, cy, r)
                SignVisualType.NO_ENTRY -> drawNoEntry(cx, cy, r)
                SignVisualType.NO_STOPPING -> drawNoStopping(cx, cy, r)
                SignVisualType.COMMAND_KEEP_LEFT -> drawCommandKeepLeft(cx, cy, r)
                SignVisualType.COMMAND_TURN_RIGHT -> drawCommandTurnRight(cx, cy, r)
                SignVisualType.COMMAND_MOTORCYCLES_ONLY -> drawCommandMotorcycles(cx, cy, r)
                SignVisualType.PEDESTRIAN_PRIORITY -> drawPedestrianPriority(cx, cy, r)
                SignVisualType.WARN_STEEP_DESCENT -> drawWarningTriangle(cx, cy, r, SignWhite) { drawSteepDescentGlyph(cx, cy, r) }
                SignVisualType.WARN_SHARP_CURVE_RIGHT -> drawWarningTriangle(cx, cy, r, SignWhite) { drawSharpCurveRightGlyph(cx, cy, r) }
                SignVisualType.WARN_PEDESTRIAN_CROSSING -> drawWarningTriangle(cx, cy, r, SignWhite) { drawPedestrianGlyph(cx, cy, r) }
                SignVisualType.WARN_TRAFFIC_SIGNALS -> drawWarningTriangle(cx, cy, r, SignWhite) { drawTrafficSignalGlyph(cx, cy, r) }
                SignVisualType.WARN_FOUR_WAY_STOP -> drawWarningTriangle(cx, cy, r, SignWhite) { drawFourWayGlyph(cx, cy, r, textMeasurer) }
                SignVisualType.WARN_RAILWAY_CROSSING -> drawWarningTriangle(cx, cy, r, SignWhite) { drawRailwayGlyph(cx, cy, r) }
                SignVisualType.WARN_DOMESTIC_ANIMALS -> drawWarningTriangle(cx, cy, r, SignWhite) { drawAnimalsGlyph(cx, cy, r) }
                SignVisualType.WARN_SLIPPERY_ROAD -> drawWarningTriangle(cx, cy, r, SignWhite) { drawSlipperyGlyph(cx, cy, r) }
                SignVisualType.GUIDE_FREEWAY_START -> drawFreewayStart(cx, cy, r)
                SignVisualType.GUIDE_HOSPITAL -> drawHospitalSign(cx, cy, r, textMeasurer)
                SignVisualType.GUIDE_DEAD_END -> drawDeadEndSign(cx, cy, r)
                SignVisualType.GUIDE_ROUNDABOUT -> drawRoundaboutGuidance(cx, cy, r)
                SignVisualType.TEMP_ROADWORKS -> drawWarningTriangle(cx, cy, r, SignYellow) { drawRoadworksGlyph(cx, cy, r) }
                SignVisualType.TEMP_SPEED_40 -> drawSpeedCircle(cx, cy, r, "40", SignYellow, textMeasurer)
                SignVisualType.TEMP_LANE_CLOSED_RIGHT -> drawTempLaneClosed(cx, cy, r)
                SignVisualType.TEMP_FLAGMAN -> drawWarningTriangle(cx, cy, r, SignYellow) { drawFlagmanGlyph(cx, cy, r) }
                SignVisualType.MARKING_SOLID_BARRIER -> drawSolidBarrierMarking(cx, cy, r)
                SignVisualType.MARKING_YELLOW_EDGE -> drawYellowEdgeMarking(cx, cy, r)
                SignVisualType.MARKING_PEDESTRIAN_ISLAND -> drawPaintedIslandMarking(cx, cy, r)
                SignVisualType.SIGNAL_FLASHING_GREEN_ARROW -> drawFlashingArrowSignal(cx, cy, r)
            }
        }
    }
}

private fun DrawScope.drawCenteredLabel(
    textMeasurer: TextMeasurer,
    text: String,
    center: Offset,
    color: Color,
    fontSizeSp: Float
) {
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSizeSp.sp,
            color = color
        )
    )
    drawText(
        textLayoutResult = result,
        topLeft = Offset(
            center.x - result.size.width / 2f,
            center.y - result.size.height / 2f
        )
    )
}

private fun octagonPath(cx: Float, cy: Float, radius: Float): Path {
    val path = Path()
    for (i in 0 until 8) {
        val angle = (22.5 + i * 45.0) * PI / 180.0
        val x = cx + radius * cos(angle).toFloat()
        val y = cy + radius * sin(angle).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun DrawScope.drawStopSign(cx: Float, cy: Float, r: Float, tm: TextMeasurer) {
    drawPath(octagonPath(cx, cy, r), color = SignRed)
    drawPath(octagonPath(cx, cy, r * 0.90f), color = SignWhite, style = Stroke(width = r * 0.08f))
    drawCenteredLabel(tm, "STOP", Offset(cx, cy), SignWhite, fontSizeSp = (r * 0.27f).coerceIn(13f, 34f))
}

private fun DrawScope.drawYieldTriangle(cx: Float, cy: Float, r: Float) {
    val topY = cy - r * 0.72f
    val bottomY = cy + r * 0.92f
    val halfW = r * 0.96f
    val path = Path().apply {
        moveTo(cx - halfW, topY)
        lineTo(cx + halfW, topY)
        lineTo(cx, bottomY)
        close()
    }
    drawPath(path, color = SignWhite)
    drawPath(path, color = SignRed, style = Stroke(width = r * 0.22f, join = StrokeJoin.Round))
}

private fun DrawScope.drawSpeedCircle(
    cx: Float,
    cy: Float,
    r: Float,
    speed: String,
    bgColor: Color,
    tm: TextMeasurer
) {
    drawCircle(color = bgColor, radius = r, center = Offset(cx, cy))
    drawCircle(color = SignRed, radius = r * 0.88f, center = Offset(cx, cy), style = Stroke(width = r * 0.22f))
    val fontSize = if (speed.length >= 3) (r * 0.34f) else (r * 0.44f)
    drawCenteredLabel(tm, speed, Offset(cx, cy), SignBlack, fontSizeSp = fontSize.coerceIn(14f, 44f))
}

private fun DrawScope.drawNoOvertaking(cx: Float, cy: Float, r: Float) {
    drawCircle(color = SignWhite, radius = r, center = Offset(cx, cy))
    drawCircle(color = SignRed, radius = r * 0.88f, center = Offset(cx, cy), style = Stroke(width = r * 0.20f))
    // Left black car & right red car
    drawRoundRect(
        color = SignBlack,
        topLeft = Offset(cx - r * 0.48f, cy - r * 0.16f),
        size = Size(r * 0.38f, r * 0.36f),
        cornerRadius = CornerRadius(r * 0.06f)
    )
    drawRoundRect(
        color = SignRed,
        topLeft = Offset(cx + r * 0.10f, cy - r * 0.16f),
        size = Size(r * 0.38f, r * 0.36f),
        cornerRadius = CornerRadius(r * 0.06f)
    )
    drawLine(
        color = SignRed,
        start = Offset(cx - r * 0.58f, cy - r * 0.58f),
        end = Offset(cx + r * 0.58f, cy + r * 0.58f),
        strokeWidth = r * 0.15f
    )
}

private fun DrawScope.drawNoUTurn(cx: Float, cy: Float, r: Float) {
    drawCircle(color = SignWhite, radius = r, center = Offset(cx, cy))
    drawCircle(color = SignRed, radius = r * 0.88f, center = Offset(cx, cy), style = Stroke(width = r * 0.20f))
    val uPath = Path().apply {
        moveTo(cx - r * 0.24f, cy + r * 0.36f)
        lineTo(cx - r * 0.24f, cy - r * 0.10f)
        cubicTo(
            cx - r * 0.24f, cy - r * 0.44f,
            cx + r * 0.24f, cy - r * 0.44f,
            cx + r * 0.24f, cy - r * 0.10f
        )
        lineTo(cx + r * 0.24f, cy + r * 0.26f)
    }
    drawPath(uPath, color = SignBlack, style = Stroke(width = r * 0.14f, cap = StrokeCap.Round))
    val head = Path().apply {
        moveTo(cx + r * 0.08f, cy + r * 0.14f)
        lineTo(cx + r * 0.24f, cy + r * 0.36f)
        lineTo(cx + r * 0.40f, cy + r * 0.14f)
        close()
    }
    drawPath(head, color = SignBlack)
    drawLine(
        color = SignRed,
        start = Offset(cx - r * 0.58f, cy - r * 0.58f),
        end = Offset(cx + r * 0.58f, cy + r * 0.58f),
        strokeWidth = r * 0.14f
    )
}

private fun DrawScope.drawNoEntry(cx: Float, cy: Float, r: Float) {
    drawCircle(color = SignRed, radius = r, center = Offset(cx, cy))
    drawRoundRect(
        color = SignWhite,
        topLeft = Offset(cx - r * 0.68f, cy - r * 0.16f),
        size = Size(r * 1.36f, r * 0.32f),
        cornerRadius = CornerRadius(r * 0.06f)
    )
}

private fun DrawScope.drawNoStopping(cx: Float, cy: Float, r: Float) {
    drawCircle(color = SignBlue, radius = r, center = Offset(cx, cy))
    drawCircle(color = SignRed, radius = r * 0.88f, center = Offset(cx, cy), style = Stroke(width = r * 0.20f))
    val offset = r * 0.58f
    drawLine(SignRed, Offset(cx - offset, cy - offset), Offset(cx + offset, cy + offset), strokeWidth = r * 0.18f)
    drawLine(SignRed, Offset(cx + offset, cy - offset), Offset(cx - offset, cy + offset), strokeWidth = r * 0.18f)
}

private fun DrawScope.drawCommandKeepLeft(cx: Float, cy: Float, r: Float) {
    drawCircle(color = SignBlue, radius = r, center = Offset(cx, cy))
    drawCircle(color = SignWhite, radius = r * 0.90f, center = Offset(cx, cy), style = Stroke(width = r * 0.06f))
    drawLine(
        color = SignWhite,
        start = Offset(cx + r * 0.38f, cy - r * 0.38f),
        end = Offset(cx - r * 0.34f, cy + r * 0.34f),
        strokeWidth = r * 0.18f,
        cap = StrokeCap.Round
    )
    val head = Path().apply {
        moveTo(cx - r * 0.42f, cy + r * 0.42f)
        lineTo(cx - r * 0.42f, cy + r * 0.02f)
        lineTo(cx - r * 0.02f, cy + r * 0.42f)
        close()
    }
    drawPath(head, color = SignWhite)
}

private fun DrawScope.drawCommandTurnRight(cx: Float, cy: Float, r: Float) {
    drawCircle(color = SignBlue, radius = r, center = Offset(cx, cy))
    drawCircle(color = SignWhite, radius = r * 0.90f, center = Offset(cx, cy), style = Stroke(width = r * 0.06f))
    val arrow = Path().apply {
        moveTo(cx - r * 0.20f, cy + r * 0.48f)
        lineTo(cx - r * 0.20f, cy - r * 0.08f)
        lineTo(cx + r * 0.34f, cy - r * 0.08f)
    }
    drawPath(arrow, color = SignWhite, style = Stroke(width = r * 0.17f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val head = Path().apply {
        moveTo(cx + r * 0.50f, cy - r * 0.08f)
        lineTo(cx + r * 0.18f, cy - r * 0.34f)
        lineTo(cx + r * 0.18f, cy + r * 0.18f)
        close()
    }
    drawPath(head, color = SignWhite)
}

private fun DrawScope.drawCommandMotorcycles(cx: Float, cy: Float, r: Float) {
    drawCircle(color = SignBlue, radius = r, center = Offset(cx, cy))
    drawCircle(color = SignWhite, radius = r * 0.90f, center = Offset(cx, cy), style = Stroke(width = r * 0.06f))
    // Stylized motorcycle silhouette
    drawCircle(SignWhite, r * 0.18f, Offset(cx - r * 0.34f, cy + r * 0.22f), style = Stroke(width = r * 0.08f))
    drawCircle(SignWhite, r * 0.18f, Offset(cx + r * 0.36f, cy + r * 0.22f), style = Stroke(width = r * 0.08f))
    val frame = Path().apply {
        moveTo(cx - r * 0.34f, cy + r * 0.22f)
        lineTo(cx - r * 0.06f, cy - r * 0.06f)
        lineTo(cx + r * 0.22f, cy - r * 0.06f)
        lineTo(cx + r * 0.36f, cy + r * 0.22f)
        moveTo(cx + r * 0.12f, cy - r * 0.26f)
        lineTo(cx + r * 0.24f, cy - r * 0.06f)
    }
    drawPath(frame, color = SignWhite, style = Stroke(width = r * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(SignWhite, r * 0.10f, Offset(cx - r * 0.04f, cy - r * 0.32f))
}

private fun DrawScope.drawPedestrianPriority(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = SignBlue,
        topLeft = Offset(cx - r * 0.88f, cy - r * 0.88f),
        size = Size(r * 1.76f, r * 1.76f),
        cornerRadius = CornerRadius(r * 0.14f)
    )
    val diamond = Path().apply {
        moveTo(cx, cy - r * 0.68f)
        lineTo(cx + r * 0.68f, cy)
        lineTo(cx, cy + r * 0.68f)
        lineTo(cx - r * 0.68f, cy)
        close()
    }
    drawPath(diamond, color = SignWhite)
    drawPath(diamond, color = SignRed, style = Stroke(width = r * 0.12f, join = StrokeJoin.Round))
    drawPedestrianGlyph(cx, cy + r * 0.04f, r * 0.68f)
}

private fun DrawScope.drawWarningTriangle(
    cx: Float,
    cy: Float,
    r: Float,
    fillColor: Color,
    content: DrawScope.() -> Unit
) {
    val topY = cy - r * 0.90f
    val bottomY = cy + r * 0.78f
    val halfW = r * 0.98f
    val path = Path().apply {
        moveTo(cx, topY)
        lineTo(cx + halfW, bottomY)
        lineTo(cx - halfW, bottomY)
        close()
    }
    drawPath(path, color = fillColor)
    drawPath(path, color = SignRed, style = Stroke(width = r * 0.20f, join = StrokeJoin.Round))
    content()
}

private fun DrawScope.drawSteepDescentGlyph(cx: Float, cy: Float, r: Float) {
    val slope = Path().apply {
        moveTo(cx - r * 0.42f, cy + r * 0.14f)
        lineTo(cx + r * 0.48f, cy + r * 0.58f)
        lineTo(cx - r * 0.42f, cy + r * 0.58f)
        close()
    }
    drawPath(slope, color = SignBlack)
    drawRoundRect(
        color = SignBlack,
        topLeft = Offset(cx - r * 0.16f, cy + r * 0.06f),
        size = Size(r * 0.34f, r * 0.18f),
        cornerRadius = CornerRadius(r * 0.04f)
    )
}

private fun DrawScope.drawSharpCurveRightGlyph(cx: Float, cy: Float, r: Float) {
    val curve = Path().apply {
        moveTo(cx - r * 0.18f, cy + r * 0.50f)
        lineTo(cx - r * 0.18f, cy + r * 0.12f)
        lineTo(cx + r * 0.24f, cy + r * 0.12f)
    }
    drawPath(curve, color = SignBlack, style = Stroke(width = r * 0.15f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val head = Path().apply {
        moveTo(cx + r * 0.40f, cy + r * 0.12f)
        lineTo(cx + r * 0.16f, cy - r * 0.08f)
        lineTo(cx + r * 0.16f, cy + r * 0.32f)
        close()
    }
    drawPath(head, color = SignBlack)
}

private fun DrawScope.drawPedestrianGlyph(cx: Float, cy: Float, r: Float) {
    drawCircle(SignBlack, radius = r * 0.10f, center = Offset(cx, cy - r * 0.16f))
    val body = Path().apply {
        moveTo(cx, cy - r * 0.04f)
        lineTo(cx, cy + r * 0.28f)
        moveTo(cx - r * 0.18f, cy + r * 0.12f)
        lineTo(cx + r * 0.18f, cy + r * 0.06f)
        moveTo(cx, cy + r * 0.26f)
        lineTo(cx - r * 0.16f, cy + r * 0.52f)
        moveTo(cx, cy + r * 0.26f)
        lineTo(cx + r * 0.18f, cy + r * 0.52f)
    }
    drawPath(body, color = SignBlack, style = Stroke(width = r * 0.09f, cap = StrokeCap.Round))
}

private fun DrawScope.drawTrafficSignalGlyph(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = SignBlack,
        topLeft = Offset(cx - r * 0.15f, cy - r * 0.24f),
        size = Size(r * 0.30f, r * 0.78f),
        cornerRadius = CornerRadius(r * 0.08f)
    )
    drawCircle(SignRed, r * 0.08f, Offset(cx, cy - r * 0.06f))
    drawCircle(SignYellow, r * 0.08f, Offset(cx, cy + r * 0.15f))
    drawCircle(SignGreen, r * 0.08f, Offset(cx, cy + r * 0.36f))
}

private fun DrawScope.drawFourWayGlyph(cx: Float, cy: Float, r: Float, tm: TextMeasurer) {
    drawLine(SignBlack, Offset(cx, cy - r * 0.20f), Offset(cx, cy + r * 0.52f), strokeWidth = r * 0.12f)
    drawLine(SignBlack, Offset(cx - r * 0.34f, cy + r * 0.16f), Offset(cx + r * 0.34f, cy + r * 0.16f), strokeWidth = r * 0.12f)
    drawCircle(SignRed, radius = r * 0.18f, center = Offset(cx, cy + r * 0.16f))
    drawCenteredLabel(tm, "4", Offset(cx, cy + r * 0.16f), SignWhite, fontSizeSp = (r * 0.18f).coerceIn(9f, 20f))
}

private fun DrawScope.drawRailwayGlyph(cx: Float, cy: Float, r: Float) {
    drawLine(SignBlack, Offset(cx - r * 0.14f, cy - r * 0.16f), Offset(cx - r * 0.14f, cy + r * 0.54f), strokeWidth = r * 0.08f)
    drawLine(SignBlack, Offset(cx + r * 0.14f, cy - r * 0.16f), Offset(cx + r * 0.14f, cy + r * 0.54f), strokeWidth = r * 0.08f)
    for (i in 0..3) {
        val y = cy - r * 0.04f + i * r * 0.17f
        drawLine(SignBlack, Offset(cx - r * 0.28f, y), Offset(cx + r * 0.28f, y), strokeWidth = r * 0.07f)
    }
}

private fun DrawScope.drawAnimalsGlyph(cx: Float, cy: Float, r: Float) {
    // Stylized cow silhouette
    drawRoundRect(
        color = SignBlack,
        topLeft = Offset(cx - r * 0.28f, cy + r * 0.04f),
        size = Size(r * 0.50f, r * 0.26f),
        cornerRadius = CornerRadius(r * 0.06f)
    )
    drawCircle(SignBlack, radius = r * 0.11f, center = Offset(cx + r * 0.24f, cy + r * 0.04f))
    drawLine(SignBlack, Offset(cx - r * 0.22f, cy + r * 0.30f), Offset(cx - r * 0.22f, cy + r * 0.52f), strokeWidth = r * 0.07f)
    drawLine(SignBlack, Offset(cx + r * 0.14f, cy + r * 0.30f), Offset(cx + r * 0.14f, cy + r * 0.52f), strokeWidth = r * 0.07f)
}

private fun DrawScope.drawSlipperyGlyph(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = SignBlack,
        topLeft = Offset(cx - r * 0.20f, cy - r * 0.14f),
        size = Size(r * 0.40f, r * 0.22f),
        cornerRadius = CornerRadius(r * 0.05f)
    )
    val skid1 = Path().apply {
        moveTo(cx - r * 0.14f, cy + r * 0.12f)
        cubicTo(cx - r * 0.34f, cy + r * 0.26f, cx + r * 0.10f, cy + r * 0.38f, cx - r * 0.18f, cy + r * 0.54f)
    }
    val skid2 = Path().apply {
        moveTo(cx + r * 0.14f, cy + r * 0.12f)
        cubicTo(cx - r * 0.06f, cy + r * 0.26f, cx + r * 0.34f, cy + r * 0.38f, cx + r * 0.10f, cy + r * 0.54f)
    }
    drawPath(skid1, SignBlack, style = Stroke(width = r * 0.06f, cap = StrokeCap.Round))
    drawPath(skid2, SignBlack, style = Stroke(width = r * 0.06f, cap = StrokeCap.Round))
}

private fun DrawScope.drawFreewayStart(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = SignGreen,
        topLeft = Offset(cx - r * 0.90f, cy - r * 0.72f),
        size = Size(r * 1.80f, r * 1.44f),
        cornerRadius = CornerRadius(r * 0.14f)
    )
    drawRoundRect(
        color = SignWhite,
        topLeft = Offset(cx - r * 0.80f, cy - r * 0.62f),
        size = Size(r * 1.60f, r * 1.24f),
        cornerRadius = CornerRadius(r * 0.10f),
        style = Stroke(width = r * 0.06f)
    )
    // Dual lane converging upward + bridge bar
    val leftLane = Path().apply {
        moveTo(cx - r * 0.46f, cy + r * 0.44f)
        lineTo(cx - r * 0.18f, cy - r * 0.40f)
        lineTo(cx - r * 0.05f, cy - r * 0.40f)
        lineTo(cx - r * 0.18f, cy + r * 0.44f)
        close()
    }
    val rightLane = Path().apply {
        moveTo(cx + r * 0.46f, cy + r * 0.44f)
        lineTo(cx + r * 0.18f, cy - r * 0.40f)
        lineTo(cx + r * 0.05f, cy - r * 0.40f)
        lineTo(cx + r * 0.18f, cy + r * 0.44f)
        close()
    }
    drawPath(leftLane, SignWhite)
    drawPath(rightLane, SignWhite)
    drawRect(color = SignGreen, topLeft = Offset(cx - r * 0.56f, cy - r * 0.06f), size = Size(r * 1.12f, r * 0.14f))
    drawRect(color = SignWhite, topLeft = Offset(cx - r * 0.56f, cy - r * 0.03f), size = Size(r * 1.12f, r * 0.08f))
}

private fun DrawScope.drawHospitalSign(cx: Float, cy: Float, r: Float, tm: TextMeasurer) {
    drawRoundRect(
        color = SignBlue,
        topLeft = Offset(cx - r * 0.88f, cy - r * 0.88f),
        size = Size(r * 1.76f, r * 1.76f),
        cornerRadius = CornerRadius(r * 0.14f)
    )
    drawRoundRect(
        color = SignWhite,
        topLeft = Offset(cx - r * 0.78f, cy - r * 0.78f),
        size = Size(r * 1.56f, r * 1.56f),
        cornerRadius = CornerRadius(r * 0.10f),
        style = Stroke(width = r * 0.06f)
    )
    drawCenteredLabel(tm, "H", Offset(cx, cy), SignWhite, fontSizeSp = (r * 0.66f).coerceIn(22f, 64f))
}

private fun DrawScope.drawDeadEndSign(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = SignBlue,
        topLeft = Offset(cx - r * 0.88f, cy - r * 0.88f),
        size = Size(r * 1.76f, r * 1.76f),
        cornerRadius = CornerRadius(r * 0.14f)
    )
    drawRect(color = SignWhite, topLeft = Offset(cx - r * 0.14f, cy - r * 0.24f), size = Size(r * 0.28f, r * 0.82f))
    drawRect(color = SignRed, topLeft = Offset(cx - r * 0.42f, cy - r * 0.52f), size = Size(r * 0.84f, r * 0.28f))
}

private fun DrawScope.drawRoundaboutGuidance(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = SignGreen,
        topLeft = Offset(cx - r * 0.88f, cy - r * 0.88f),
        size = Size(r * 1.76f, r * 1.76f),
        cornerRadius = CornerRadius(r * 0.14f)
    )
    drawCircle(SignWhite, radius = r * 0.34f, center = Offset(cx, cy), style = Stroke(width = r * 0.12f))
    drawLine(SignWhite, Offset(cx, cy + r * 0.34f), Offset(cx, cy + r * 0.68f), strokeWidth = r * 0.12f)
    drawLine(SignWhite, Offset(cx, cy - r * 0.34f), Offset(cx, cy - r * 0.68f), strokeWidth = r * 0.12f)
    drawLine(SignWhite, Offset(cx + r * 0.34f, cy), Offset(cx + r * 0.68f, cy), strokeWidth = r * 0.12f)
}

private fun DrawScope.drawRoadworksGlyph(cx: Float, cy: Float, r: Float) {
    drawCircle(SignBlack, r * 0.10f, Offset(cx - r * 0.10f, cy - r * 0.10f))
    val figure = Path().apply {
        moveTo(cx - r * 0.10f, cy + r * 0.02f)
        lineTo(cx - r * 0.20f, cy + r * 0.48f)
        moveTo(cx - r * 0.10f, cy + r * 0.12f)
        lineTo(cx + r * 0.24f, cy + r * 0.38f)
    }
    drawPath(figure, SignBlack, style = Stroke(width = r * 0.09f, cap = StrokeCap.Round))
    val mound = Path().apply {
        moveTo(cx + r * 0.02f, cy + r * 0.54f)
        lineTo(cx + r * 0.24f, cy + r * 0.28f)
        lineTo(cx + r * 0.46f, cy + r * 0.54f)
        close()
    }
    drawPath(mound, SignBlack)
}

private fun DrawScope.drawTempLaneClosed(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = SignYellow,
        topLeft = Offset(cx - r * 0.88f, cy - r * 0.88f),
        size = Size(r * 1.76f, r * 1.76f),
        cornerRadius = CornerRadius(r * 0.14f)
    )
    drawRoundRect(
        color = SignBlack,
        topLeft = Offset(cx - r * 0.80f, cy - r * 0.80f),
        size = Size(r * 1.60f, r * 1.60f),
        cornerRadius = CornerRadius(r * 0.10f),
        style = Stroke(width = r * 0.06f)
    )
    // Left straight lane arrow
    drawLine(SignBlack, Offset(cx - r * 0.28f, cy + r * 0.54f), Offset(cx - r * 0.28f, cy - r * 0.44f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
    // Right closed lane with red T-bar
    drawLine(SignBlack, Offset(cx + r * 0.28f, cy + r * 0.54f), Offset(cx + r * 0.28f, cy + r * 0.02f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
    drawLine(SignRed, Offset(cx + r * 0.06f, cy + r * 0.02f), Offset(cx + r * 0.50f, cy + r * 0.02f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
}

private fun DrawScope.drawFlagmanGlyph(cx: Float, cy: Float, r: Float) {
    drawCircle(SignBlack, r * 0.10f, Offset(cx, cy - r * 0.14f))
    drawLine(SignBlack, Offset(cx, cy - r * 0.02f), Offset(cx, cy + r * 0.48f), strokeWidth = r * 0.10f)
    drawLine(SignBlack, Offset(cx - r * 0.24f, cy + r * 0.12f), Offset(cx + r * 0.28f, cy + r * 0.04f), strokeWidth = r * 0.08f)
    drawRect(color = SignRed, topLeft = Offset(cx + r * 0.22f, cy - r * 0.08f), size = Size(r * 0.22f, r * 0.16f))
}

private fun DrawScope.drawSolidBarrierMarking(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = Tarmac,
        topLeft = Offset(cx - r * 0.90f, cy - r * 0.80f),
        size = Size(r * 1.80f, r * 1.60f),
        cornerRadius = CornerRadius(r * 0.14f)
    )
    drawLine(SignWhite, Offset(cx - r * 0.08f, cy - r * 0.68f), Offset(cx - r * 0.08f, cy + r * 0.68f), strokeWidth = r * 0.10f)
    drawLine(SignWhite, Offset(cx + r * 0.08f, cy - r * 0.68f), Offset(cx + r * 0.08f, cy + r * 0.68f), strokeWidth = r * 0.10f)
}

private fun DrawScope.drawYellowEdgeMarking(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = Tarmac,
        topLeft = Offset(cx - r * 0.90f, cy - r * 0.80f),
        size = Size(r * 1.80f, r * 1.60f),
        cornerRadius = CornerRadius(r * 0.14f)
    )
    drawLine(SignYellow, Offset(cx - r * 0.54f, cy - r * 0.68f), Offset(cx - r * 0.54f, cy + r * 0.68f), strokeWidth = r * 0.14f)
    for (i in -2..1) {
        val y1 = cy + i * r * 0.34f
        drawLine(SignWhite, Offset(cx + r * 0.18f, y1), Offset(cx + r * 0.18f, y1 + r * 0.18f), strokeWidth = r * 0.08f)
    }
}

private fun DrawScope.drawPaintedIslandMarking(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = Tarmac,
        topLeft = Offset(cx - r * 0.90f, cy - r * 0.80f),
        size = Size(r * 1.80f, r * 1.60f),
        cornerRadius = CornerRadius(r * 0.14f)
    )
    drawLine(SignWhite, Offset(cx - r * 0.34f, cy - r * 0.68f), Offset(cx - r * 0.34f, cy + r * 0.68f), strokeWidth = r * 0.09f)
    drawLine(SignWhite, Offset(cx + r * 0.34f, cy - r * 0.68f), Offset(cx + r * 0.34f, cy + r * 0.68f), strokeWidth = r * 0.09f)
    for (i in -2..2) {
        val y = cy + i * r * 0.24f
        drawLine(SignWhite, Offset(cx - r * 0.30f, y - r * 0.12f), Offset(cx + r * 0.30f, y + r * 0.12f), strokeWidth = r * 0.08f)
    }
}

private fun DrawScope.drawFlashingArrowSignal(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        color = SignBlack,
        topLeft = Offset(cx - r * 0.44f, cy - r * 0.88f),
        size = Size(r * 0.88f, r * 1.76f),
        cornerRadius = CornerRadius(r * 0.18f)
    )
    drawCircle(SignRed, r * 0.20f, Offset(cx, cy - r * 0.44f))
    drawCircle(Color(0xFF374151), r * 0.20f, Offset(cx, cy))
    drawCircle(Color(0xFF064E3B), r * 0.24f, Offset(cx, cy + r * 0.44f))
    val arrow = Path().apply {
        moveTo(cx - r * 0.14f, cy + r * 0.44f)
        lineTo(cx + r * 0.14f, cy + r * 0.44f)
        moveTo(cx + r * 0.04f, cy + r * 0.32f)
        lineTo(cx + r * 0.16f, cy + r * 0.44f)
        lineTo(cx + r * 0.04f, cy + r * 0.56f)
    }
    drawPath(arrow, color = Color(0xFF34D399), style = Stroke(width = r * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
