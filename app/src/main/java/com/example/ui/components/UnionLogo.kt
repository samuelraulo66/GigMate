package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.TealSecondary

/**
 * Recreated Flat Vector GigMate Brand Logo
 * Features:
 * 1. Delivery rider on a motorcycle inside a circular mark.
 * 2. Subtle road curves and speed lines.
 * 3. Emerald Green (#00C853) and Teal (#00B0FF) gradient palette.
 * 4. Responsive options to show the full logo with tagline ("Run Your Gig Like a Business").
 */
@Composable
fun GigMateLogo(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    showText: Boolean = true,
    showSubtitle: Boolean = false,
    watermarkAlpha: Float = 1.0f,
    textColor: Color? = null
) {
    val emeraldColor = EmeraldGreenPrimary.copy(alpha = watermarkAlpha) // #00C853
    val tealColor = TealSecondary.copy(alpha = watermarkAlpha)       // #00B0FF
    val whiteColor = Color.White.copy(alpha = watermarkAlpha)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Circular Logo Badge
        Box(
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = (size.value * 0.12f).dp,
                    shape = CircleShape,
                    spotColor = EmeraldGreenPrimary.copy(alpha = 0.35f * watermarkAlpha)
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            emeraldColor,
                            tealColor
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.value * 1.8f, size.value * 1.8f)
                    )
                )
                .border(
                    width = (size.value * 0.035f).coerceAtLeast(1f).dp,
                    color = whiteColor.copy(alpha = 0.35f),
                    shape = CircleShape
                )
                .padding((size.value * 0.12f).dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = this.size.width
                val h = this.size.height

                // 1. SUBTLE ROAD CURVE
                val roadPath = Path().apply {
                    moveTo(w * 0.08f, h * 0.80f)
                    cubicTo(w * 0.35f, h * 0.94f, w * 0.65f, h * 0.94f, w * 0.92f, h * 0.80f)
                }
                drawPath(
                    path = roadPath,
                    color = whiteColor.copy(alpha = 0.55f),
                    style = Stroke(width = w * 0.05f, cap = StrokeCap.Round)
                )

                // 2. SPEED LINES BEHIND RIDER
                drawLine(
                    color = whiteColor.copy(alpha = 0.80f),
                    start = Offset(w * 0.06f, h * 0.44f),
                    end = Offset(w * 0.22f, h * 0.44f),
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = whiteColor.copy(alpha = 0.80f),
                    start = Offset(w * 0.02f, h * 0.56f),
                    end = Offset(w * 0.18f, h * 0.56f),
                    strokeWidth = w * 0.045f,
                    cap = StrokeCap.Round
                )

                // 3. DELIVERY BAG ON BACK OF MOTORCYCLE
                val deliveryBag = Path().apply {
                    moveTo(w * 0.25f, h * 0.42f)
                    lineTo(w * 0.38f, h * 0.42f)
                    lineTo(w * 0.38f, h * 0.58f)
                    lineTo(w * 0.25f, h * 0.58f)
                    close()
                }
                drawPath(path = deliveryBag, color = whiteColor)

                // 4. RIDER HELMET & BODY
                // Helmet
                drawCircle(
                    color = whiteColor,
                    radius = w * 0.085f,
                    center = Offset(w * 0.52f, h * 0.32f)
                )

                // Rider Body & Forward Lean Arm
                val riderBody = Path().apply {
                    moveTo(w * 0.44f, h * 0.38f)
                    lineTo(w * 0.34f, h * 0.56f)
                    lineTo(w * 0.46f, h * 0.62f)
                    lineTo(w * 0.62f, h * 0.48f)
                    close()
                }
                drawPath(path = riderBody, color = whiteColor)

                // Bike Handlebar & Frame Connection
                val frameLine = Path().apply {
                    moveTo(w * 0.36f, h * 0.60f)
                    lineTo(w * 0.66f, h * 0.52f)
                    lineTo(w * 0.72f, h * 0.62f)
                }
                drawPath(
                    path = frameLine,
                    color = whiteColor,
                    style = Stroke(width = w * 0.05f, cap = StrokeCap.Round)
                )

                // 5. WHEELS & HUBS
                val wheelRadius = w * 0.11f
                val rearWheel = Offset(w * 0.32f, h * 0.68f)
                val frontWheel = Offset(w * 0.72f, h * 0.68f)

                // Outer Wheel Rings
                drawCircle(
                    color = whiteColor,
                    radius = wheelRadius,
                    center = rearWheel,
                    style = Stroke(width = w * 0.05f)
                )
                drawCircle(
                    color = whiteColor,
                    radius = wheelRadius,
                    center = frontWheel,
                    style = Stroke(width = w * 0.05f)
                )

                // Inner Hub Centers
                drawCircle(color = tealColor, radius = wheelRadius * 0.45f, center = rearWheel)
                drawCircle(color = tealColor, radius = wheelRadius * 0.45f, center = frontWheel)
            }
        }

        if (showText) {
            Spacer(modifier = Modifier.height((size.value * 0.14f).dp))
            val baseTextColor = textColor ?: MaterialTheme.colorScheme.onBackground
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = baseTextColor, fontWeight = FontWeight.Bold)) {
                        append("Gig")
                    }
                    withStyle(style = SpanStyle(color = EmeraldGreenPrimary, fontWeight = FontWeight.ExtraBold)) {
                        append("Mate")
                    }
                },
                fontSize = (size.value * 0.32f).coerceAtLeast(13f).sp,
                letterSpacing = 0.5.sp
            )

            if (showSubtitle) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFDCFCE7))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "Run Your Gig Like a Business",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF15803D),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun UnionLogo(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    GigMateLogo(
        modifier = modifier,
        size = size,
        showText = false
    )
}


