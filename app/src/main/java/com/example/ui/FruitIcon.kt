package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.FruitDef
import kotlin.math.PI
import kotlin.math.sin

private val FRUIT_ICON_PALETTES: Map<String, Pair<Color, Color>> = mapOf(
    "photon" to (Color(0xFFFEF08A) to Color(0xFFEAB308)),
    "blaze" to (Color(0xFFFB923C) to Color(0xFFDC2626)),
    "frost" to (Color(0xFF67E8F9) to Color(0xFF0284C7)),
    "magma" to (Color(0xFFF87171) to Color(0xFF991B1B)),
    "venom" to (Color(0xFFA3E635) to Color(0xFF4D7C0F)),
    "dragon" to (Color(0xFFFDBA74) to Color(0xFFEA580C)),
    "dragon_north" to (Color(0xFFFDBA74) to Color(0xFFEA580C)),
    "dragon_west" to (Color(0xFFFED7AA) to Color(0xFFEA580C)),
    "kitsune" to (Color(0xFF93C5FD) to Color(0xFF1D4ED8)),
    "dough" to (Color(0xFFFBCFE8) to Color(0xFFDB2777)),
    "titan" to (Color(0xFFFDE047) to Color(0xFFCA8A04)),
    "gas" to (Color(0xFF5EEAD4) to Color(0xFF0F766E)),
    "yeti" to (Color(0xFFF0F9FF) to Color(0xFF38BDF8))
)

fun fruitIconColors(fruit: FruitDef): Pair<Color, Color> =
    FRUIT_ICON_PALETTES[fruit.id] ?: (fruit.elementColor to fruit.accentColor)

@Composable
fun StylizedFruitIcon(
    fruit: FruitDef,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    locked: Boolean = false,
    animateBob: Boolean = false
) {
    val bobOffsetFraction = if (animateBob) {
        val transition = rememberInfiniteTransition(label = "fruit_bob")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI.toFloat()),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "fruit_bob_phase"
        )
        sin(phase) * 0.06f
    } else {
        0f
    }

    val (rawHighlight, rawBase) = fruitIconColors(fruit)
    val c1 = if (locked) Color(0xFF64748B) else rawHighlight
    val c2 = if (locked) Color(0xFF334155) else rawBase

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "${fruit.name} Fruit icon" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val r = (minOf(w, h) * 0.34f)
        val cx = w * 0.5f
        val cy = h * 0.56f + h * bobOffsetFraction

        // Soft outer radial bloom glow
        if (!locked) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c1.copy(alpha = 0.55f), c1.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.48f
                ),
                radius = r * 1.48f,
                center = Offset(cx, cy)
            )
        }

        // Main stylized fruit orb with offset radial highlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c1, c2),
                center = Offset(cx - r * 0.30f, cy - r * 0.30f),
                radius = r * 1.18f
            ),
            radius = r,
            center = Offset(cx, cy)
        )

        // Subtle rim highlight ring for crispness
        drawCircle(
            color = (if (locked) Color.White.copy(alpha = 0.18f) else c1.copy(alpha = 0.55f)),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = (r * 0.10f).coerceAtLeast(1.2f))
        )

        // Signature Devil-Fruit swirl arc emblem
        val swirlSize = r * 0.90f
        drawArc(
            color = Color.White.copy(alpha = if (locked) 0.30f else 0.72f),
            startAngle = 12f,
            sweepAngle = 225f,
            useCenter = false,
            topLeft = Offset(cx - swirlSize * 0.5f, cy - swirlSize * 0.5f),
            size = Size(swirlSize, swirlSize),
            style = Stroke(width = (r * 0.16f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
        )

        // Specular highlight dot
        drawCircle(
            color = Color.White.copy(alpha = if (locked) 0.22f else 0.65f),
            radius = r * 0.16f,
            center = Offset(cx - r * 0.34f, cy - r * 0.32f)
        )

        // Curved green stem with tiny leaf curl
        val stemPath = Path().apply {
            moveTo(cx, cy - r * 0.94f)
            quadraticTo(cx + r * 0.38f, cy - r * 1.48f, cx + r * 0.72f, cy - r * 1.12f)
        }
        drawPath(
            path = stemPath,
            color = if (locked) Color(0xFF475569) else Color(0xFF16A34A),
            style = Stroke(width = (r * 0.22f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
        )
        if (!locked) {
            val leafPath = Path().apply {
                moveTo(cx + r * 0.10f, cy - r * 1.08f)
                quadraticTo(cx - r * 0.34f, cy - r * 1.42f, cx - r * 0.56f, cy - r * 1.08f)
                quadraticTo(cx - r * 0.20f, cy - r * 0.96f, cx + r * 0.10f, cy - r * 1.08f)
                close()
            }
            drawPath(path = leafPath, color = Color(0xFF22C55E))
        }
    }
}
