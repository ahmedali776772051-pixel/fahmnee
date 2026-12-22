package com.example.forsati.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.forsati.theme.CairoFontFamily
import com.example.forsati.theme.JetBrainsMonoFontFamily
import com.example.forsati.theme.Navy800
import com.example.forsati.theme.Navy900
import com.example.forsati.theme.Turquoise400
import com.example.forsati.theme.Turquoise500

@Composable
fun ForsatiLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Background rounded square with deep navy gradient
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Navy900, Navy800),
                start = Offset.Zero,
                end = Offset(w, h)
            ),
            cornerRadius = CornerRadius(w * 0.28f, h * 0.28f)
        )

        // Subtle turquoise orbit arc
        drawArc(
            color = Turquoise400.copy(alpha = 0.55f),
            startAngle = -65f,
            sweepAngle = 210f,
            useCenter = false,
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round),
            topLeft = Offset(w * 0.16f, h * 0.16f),
            size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.68f)
        )

        // Compass spark / rising arrow path representing Opportunity + AI
        val sparkPath = Path().apply {
            moveTo(w * 0.50f, h * 0.20f)
            quadraticTo(w * 0.53f, h * 0.47f, w * 0.80f, h * 0.50f)
            quadraticTo(w * 0.53f, h * 0.53f, w * 0.50f, h * 0.80f)
            quadraticTo(w * 0.47f, h * 0.53f, w * 0.20f, h * 0.50f)
            quadraticTo(w * 0.47f, h * 0.47f, w * 0.50f, h * 0.20f)
            close()
        }
        drawPath(
            path = sparkPath,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, Turquoise400),
                start = Offset(w * 0.2f, h * 0.2f),
                end = Offset(w * 0.8f, h * 0.8f)
            )
        )

        // Center dot
        drawCircle(
            color = Turquoise500,
            radius = w * 0.06f,
            center = Offset(w * 0.50f, h * 0.50f)
        )
    }
}

@Composable
fun ForsatiBrandLogo(
    modifier: Modifier = Modifier,
    lightOnDark: Boolean = false,
    iconSize: Dp = 38.dp
) {
    val textColor = if (lightOnDark) Color.White else MaterialTheme.colorScheme.onSurface
    val badgeBg = if (lightOnDark) Turquoise500 else MaterialTheme.colorScheme.secondaryContainer
    val badgeFg = if (lightOnDark) Navy900 else MaterialTheme.colorScheme.onSecondaryContainer

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ForsatiLogoMark(size = iconSize)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "فرصتي",
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = textColor
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "AI",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = badgeFg
                )
            }
        }
    }
}
