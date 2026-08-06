package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

/**
 * Authentic Vepudu Badge Logo Component based on the official brand artwork.
 * Displays shield container, kadai/wok illustration, spicy chilies, and emblem banner.
 */
@Composable
fun VepuduLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 160.dp,
    showSubtitle: Boolean = true
) {
    val scale = size / 160.dp
    val badgeWidth = size
    val badgeHeight = size * 1.15f

    val badgeShape = GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        // Shield badge path with arched top and pointed bottom
        moveTo(w * 0.15f, h * 0.15f)
        cubicTo(w * 0.35f, 0f, w * 0.65f, 0f, w * 0.85f, h * 0.15f)
        lineTo(w * 0.92f, h * 0.65f)
        lineTo(w * 0.5f, h * 0.98f)
        lineTo(w * 0.08f, h * 0.65f)
        close()
    }

    Box(
        modifier = modifier
            .width(badgeWidth)
            .height(badgeHeight),
        contentAlignment = Alignment.Center
    ) {
        // 1. Main Shield Background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(8.dp, badgeShape)
                .clip(badgeShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            VepuduPrimary,
                            VepuduSpiceOrange,
                            Color(0xFFD35400)
                        )
                    )
                )
                .border((3 * scale).dp, VepuduKadaiBrown, badgeShape)
        ) {
            // Sunburst Rays & Graphic Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                // Sunburst lines
                val center = Offset(w * 0.5f, h * 0.45f)
                val rayColor = Color(0x33FFFFFF)
                for (angle in 0 until 12) {
                    val rad = Math.toRadians(angle * 30.0)
                    val endX = center.x + (w * 0.6f * Math.cos(rad)).toFloat()
                    val endY = center.y + (h * 0.6f * Math.sin(rad)).toFloat()
                    drawLine(
                        color = rayColor,
                        start = center,
                        end = Offset(endX, endY),
                        strokeWidth = 4f * scale
                    )
                }

                // 2. Kadai / Wok Pan Path
                val panPath = Path().apply {
                    moveTo(w * 0.28f, h * 0.42f)
                    cubicTo(w * 0.3f, h * 0.58f, w * 0.7f, h * 0.58f, w * 0.72f, h * 0.42f)
                    close()
                }
                drawPath(
                    path = panPath,
                    color = VepuduKadaiBrown
                )
                // Pan inner sizzling bowl
                val panInner = Path().apply {
                    moveTo(w * 0.30f, h * 0.43f)
                    cubicTo(w * 0.32f, h * 0.55f, w * 0.68f, h * 0.55f, w * 0.70f, h * 0.43f)
                    close()
                }
                drawPath(
                    path = panInner,
                    color = VepuduSpiceOrange
                )

                // Pan Handles
                drawCircle(
                    color = VepuduKadaiBrown,
                    radius = 8f * scale,
                    center = Offset(w * 0.25f, h * 0.44f),
                    style = Stroke(width = 3f * scale)
                )
                drawCircle(
                    color = VepuduKadaiBrown,
                    radius = 8f * scale,
                    center = Offset(w * 0.75f, h * 0.44f),
                    style = Stroke(width = 3f * scale)
                )

                // 3. Red / Flame Chilies
                val chiliPath1 = Path().apply {
                    moveTo(w * 0.38f, h * 0.32f)
                    quadraticTo(w * 0.42f, h * 0.20f, w * 0.48f, h * 0.22f)
                    quadraticTo(w * 0.44f, h * 0.34f, w * 0.38f, h * 0.32f)
                }
                drawPath(path = chiliPath1, color = VepuduChiliRed)

                val chiliPath2 = Path().apply {
                    moveTo(w * 0.62f, h * 0.32f)
                    quadraticTo(w * 0.58f, h * 0.20f, w * 0.52f, h * 0.22f)
                    quadraticTo(w * 0.56f, h * 0.34f, w * 0.62f, h * 0.32f)
                }
                drawPath(path = chiliPath2, color = VepuduChiliRed)

                // Green Curry Leaves
                drawCircle(
                    color = Color(0xFF27AE60),
                    radius = 5f * scale,
                    center = Offset(w * 0.5f, h * 0.28f)
                )
                drawCircle(
                    color = Color(0xFF2E7D32),
                    radius = 4f * scale,
                    center = Offset(w * 0.42f, h * 0.36f)
                )
                drawCircle(
                    color = Color(0xFF2E7D32),
                    radius = 4f * scale,
                    center = Offset(w * 0.58f, h * 0.36f)
                )
            }
        }

        // 4. Banner Ribbon Overlay at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.92f)
                .offset(y = (-8 * scale).dp)
                .shadow(6.dp, RoundedCornerShape(8.dp))
                .background(
                    color = VepuduPrimary,
                    shape = RoundedCornerShape(8.dp)
                )
                .border((2.5f * scale).dp, VepuduKadaiBrown, RoundedCornerShape(8.dp))
                .padding(vertical = (4 * scale).dp, horizontal = (6 * scale).dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "VEPUDU",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = (1.5f * scale).sp
                    ),
                    textAlign = TextAlign.Center
                )
                if (showSubtitle) {
                    Text(
                        text = "AUTHENTIC INDIAN FRIED SNACKS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = (7.5f * scale).sp,
                            fontWeight = FontWeight.Bold,
                            color = VepuduKadaiBrown,
                            letterSpacing = (0.5f * scale).sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
