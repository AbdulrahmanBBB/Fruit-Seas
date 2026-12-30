package com.example.ui

import android.graphics.Paint
import android.graphics.Typeface
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.game.EnemyEntity
import com.example.game.GameCatalog
import com.example.game.GameWorldSnapshot
import com.example.game.PlayerProfile
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLDisplay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Ultra-fast 3D view tuned for 2011-era phones and emulators:
 * - Renders the 3D surface at ~420px short-side resolution (4x-8x fewer pixels shaded!)
 *   upscaled cleanly by hardware compositor
 * - Uses RENDERMODE_WHEN_DIRTY synced to the game loop (stops runaway thread contention)
 * - Uses fast RGB565 + 16-bit depth EGL config for half the memory bandwidth
 * - Draws razor-sharp native-resolution overhead HP bars & names with single-pass text
 */
@Composable
fun Game3DView(
    snapshot: GameWorldSnapshot,
    profile: PlayerProfile,
    cameraYaw: Float,
    cameraPitch: Float,
    onOrbitCamera: (Float, Float) -> Unit,
    onOpenSeaMap: () -> Unit = {},
    onToggleRadar: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val renderer = remember { Game3DRenderer() }
    renderer.worldSnapshot = snapshot
    renderer.playerProfile = profile
    renderer.cameraYawRad = cameraYaw
    renderer.cameraPitchRad = cameraPitch

    val density = LocalDensity.current.density
    val glViewRef = remember { arrayOfNulls<GLSurfaceView>(1) }
    val fixedSet = remember { intArrayOf(0, 0) }
    val lifecycleOwner = LocalLifecycleOwner.current

    val vpBuffer = remember { FloatArray(16) }
    val inVec = remember { FloatArray(4) }
    val outVec = remember { FloatArray(4) }

    // Trigger one GL frame whenever the simulation snapshot or camera moves
    SideEffect {
        glViewRef[0]?.requestRender()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glViewRef[0]?.onResume()
                Lifecycle.Event.ON_PAUSE -> glViewRef[0]?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glViewRef[0]?.onPause()
            glViewRef[0] = null
        }
    }

    val namePaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val shadowPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            color = android.graphics.Color.rgb(10, 15, 25)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { sz ->
                if (sz.width > 0 && sz.height > 0) {
                    val dpr = density.coerceIn(1f, 2.5f)
                    val shortEdge = minOf(sz.width, sz.height).toFloat()
                    // Crisp HiDPI scaling: keep full native resolution up to 1080px short-side
                    val targetShort = (1080f * (dpr / 2.5f)).coerceIn(720f, 1080f)
                    val scale = (targetShort / shortEdge).coerceAtMost(1f)
                    val rw = (sz.width * scale).toInt().coerceAtLeast(360)
                    val rh = (sz.height * scale).toInt().coerceAtLeast(360)
                    if (fixedSet[0] != rw || fixedSet[1] != rh) {
                        fixedSet[0] = rw
                        fixedSet[1] = rh
                        glViewRef[0]?.holder?.setFixedSize(rw, rh)
                    }
                }
            }
    ) {
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(2)
                    setEGLConfigChooser(PotatoConfigChooser())
                    setRenderer(renderer)
                    renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
                    glViewRef[0] = this
                    if (fixedSet[0] > 0 && fixedSet[1] > 0) {
                        holder.setFixedSize(fixedSet[0], fixedSet[1])
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        onOrbitCamera(-drag.x * 0.009f, drag.y * 0.006f)
                    }
                }
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            renderer.copyViewProjMatrix(vpBuffer)

            fun projectX(wx: Float, wy: Float, wz: Float): Float {
                inVec[0] = wx; inVec[1] = wy; inVec[2] = wz; inVec[3] = 1f
                Matrix.multiplyMV(outVec, 0, vpBuffer, 0, inVec, 0)
                if (outVec[3] <= 0.1f) return Float.NaN
                val ndcX = outVec[0] / outVec[3]
                if (ndcX < -1.1f || ndcX > 1.1f) return Float.NaN
                val ndcY = outVec[1] / outVec[3]
                if (ndcY < -1.1f || ndcY > 1.1f) return Float.NaN
                return (ndcX * 0.5f + 0.5f) * w
            }

            fun projectedY(): Float = (1f - ((outVec[1] / outVec[3]) * 0.5f + 0.5f)) * h

            val nativeCanvas = drawContext.canvas.nativeCanvas
            val dropOff = 1.4f * density

            fun drawTag(text: String, x: Float, y: Float, sizePx: Float, colorInt: Int) {
                shadowPaint.textSize = sizePx
                namePaint.textSize = sizePx
                namePaint.color = colorInt
                nativeCanvas.drawText(text, x + dropOff, y + dropOff, shadowPaint)
                nativeCanvas.drawText(text, x, y, namePaint)
            }

            val sc = Game3DRenderer.WORLD_SCALE
            val instinctActive = snapshot.instinctEnabled && snapshot.instinctBreakTimer <= 0f
            val instinctPulse = 0.65f + sin(snapshot.worldTime * 8f) * 0.25f
            val instinctDash = PathEffect.dashPathEffect(floatArrayOf(6f * density, 4f * density), 0f)
            val camFwdX = -sin(cameraYaw)
            val camFwdY = -cos(cameraYaw)
            val visibleEnemies = getVisibleNpcLabels(
                playerX = snapshot.playerX,
                playerY = snapshot.playerY,
                enemies = snapshot.enemies,
                camFwdX = camFwdX,
                camFwdY = camFwdY,
                maxDist = if (instinctActive) INSTINCT_LABEL_DIST else CULL_LABEL_DIST,
                maxLabels = MAX_NPC_LABELS
            )
            for ((e, distToPlayer) in visibleEnemies) {
                val headY = if (e.isBoss) 10.4f else 5.2f
                val sx = projectX(e.x * sc, headY, e.y * sc)
                if (sx.isNaN()) continue
                val sy = projectedY()

                val barW = (if (e.isBoss) 68f else 42f) * density
                val barH = (if (e.isBoss) 7f else 4.5f) * density
                val pct = (e.hp / e.maxHp).coerceIn(0f, 1f)
                val showInstinct = instinctActive && distToPlayer <= INSTINCT_LABEL_DIST
                if (showInstinct) {
                    val boxW = (if (e.isBoss) 62f else 36f) * density
                    val boxH = (if (e.isBoss) 80f else 50f) * density
                    drawRect(
                        color = (if (e.isBoss) Color(0xFFFACC15) else Color(0xFF38BDF8)).copy(alpha = instinctPulse),
                        topLeft = Offset(sx - boxW * 0.5f, sy + barH + 4f * density),
                        size = Size(boxW, boxH),
                        style = Stroke(width = 2.4f * density, pathEffect = instinctDash)
                    )
                    drawTag(
                        "INSTINCT · ${distToPlayer.roundToInt()}m",
                        sx, sy - 17f * density,
                        9.2f * density,
                        android.graphics.Color.rgb(224, 242, 254)
                    )
                }
                drawRect(Color(0xEE0B1220), Offset(sx - barW * 0.5f - 2f, sy - 2f), Size(barW + 4f, barH + 4f))
                drawRect(
                    color = if (e.isBoss) Color(0xFFFFB703) else Color(0xFFEF233C),
                    topLeft = Offset(sx - barW * 0.5f, sy),
                    size = Size(barW * pct, barH)
                )
                val stunTag = if (e.stunTimer > 0f) " [STUN]" else ""
                val toxTag = if (e.poisonTimer > 0f) " [TOXIN]" else ""
                drawTag(
                    "${e.name} [Lv.${e.level}]$stunTag$toxTag",
                    sx, sy - 4f * density,
                    (if (e.isBoss) 13f else 10.5f) * density,
                    when {
                        e.poisonTimer > 0f -> android.graphics.Color.rgb(163, 230, 53)
                        e.isBoss -> android.graphics.Color.rgb(255, 214, 102)
                        else -> android.graphics.Color.WHITE
                    }
                )
            }

            // World-space labels for non-self 20m Venom Transformation Aura rings
            for (src in snapshot.venomAuraSources) {
                if (src.isSelf) continue
                val sx = projectX(src.x * sc, 9.8f, src.y * sc)
                if (!sx.isNaN()) {
                    drawTag(
                        "Venom ${src.form} Aura · 20m",
                        sx,
                        projectedY(),
                        11f * density,
                        android.graphics.Color.rgb(190, 242, 100)
                    )
                }
            }

            val activeIsl = GameCatalog.islandById(snapshot.currentIslandId)
            if (activeIsl.sea >= 2) {
                val labels = listOf(
                    Triple(-165f, "Q1 !", android.graphics.Color.rgb(255, 214, 102)),
                    Triple(-45f, "Q2 !", android.graphics.Color.rgb(255, 159, 28)),
                    Triple(75f, "Q3 BOSS", android.graphics.Color.rgb(255, 77, 77))
                )
                for ((dx, txt, col) in labels) {
                    val tx = projectX((activeIsl.worldX + dx) * sc, 6.0f, (activeIsl.worldY + 145f) * sc)
                    if (!tx.isNaN()) drawTag(txt, tx, projectedY(), 10.5f * density, col)
                }
                val fx = projectX((activeIsl.worldX + 195f) * sc, 5.6f, (activeIsl.worldY + 145f) * sc)
                if (!fx.isNaN()) drawTag("FRUITS", fx, projectedY(), 10.5f * density, android.graphics.Color.rgb(228, 178, 255))
                val cx = projectX((activeIsl.worldX + 40f) * sc, 6.1f, (activeIsl.worldY + activeIsl.radius * 0.72f) * sc)
                if (!cx.isNaN()) drawTag("SEA CAPT", cx, projectedY(), 10.5f * density, android.graphics.Color.rgb(0, 229, 255))
            } else {
                val qx = projectX((activeIsl.worldX - 110f) * sc, 6.0f, (activeIsl.worldY + 145f) * sc)
                if (!qx.isNaN()) {
                    drawTag("QUEST !", qx, projectedY(), 11f * density, android.graphics.Color.rgb(255, 214, 102))
                }
                val fx = projectX((activeIsl.worldX + 125f) * sc, 5.6f, (activeIsl.worldY + 145f) * sc)
                if (!fx.isNaN()) {
                    drawTag("FRUITS", fx, projectedY(), 11f * density, android.graphics.Color.rgb(228, 178, 255))
                }
                if (activeIsl.id == "starter_isle") {
                    val cx = projectX((activeIsl.worldX + 40f) * sc, 6.2f, (activeIsl.worldY + activeIsl.radius * 0.72f) * sc)
                    if (!cx.isNaN()) {
                        drawTag("2ND SEA [Lv.700]", cx, projectedY(), 10.5f * density, android.graphics.Color.rgb(0, 229, 255))
                    }
                }
            }

            for (ft in snapshot.floatingTexts) {
                val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
                val rise = (1f - alpha) * 4.0f
                val dx = projectX(ft.x * sc, 4.8f + rise, ft.y * sc)
                if (dx.isNaN()) continue
                val c = ft.color
                val aInt = (alpha * 255).toInt()
                shadowPaint.alpha = aInt
                drawTag(
                    ft.text,
                    dx, projectedY(),
                    (if (ft.isBig) 18f else 13.5f) * density,
                    android.graphics.Color.argb(aInt, (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
                )
            }
            shadowPaint.alpha = 255

            // Lightweight square minimap radar scoped to active sea
            val rSize = 56f * density
            val rLeft = w - rSize - 10f * density
            val rTop = 124f * density
            val rCx = rLeft + rSize * 0.5f
            val rCy = rTop + rSize * 0.5f
            drawRect(Color(0xCC0B1528), Offset(rLeft, rTop), Size(rSize, rSize))
            drawRect(Color(0xEE38BDF8), Offset(rLeft, rTop), Size(rSize, rSize), style = Stroke(width = 1.5f * density))
            val seaIslands = when (activeIsl.sea) {
                3 -> GameCatalog.thirdSeaIslands
                2 -> GameCatalog.secondSeaIslands
                else -> GameCatalog.firstSeaIslands
            }
            val centerX = when (activeIsl.sea) {
                3 -> 32000f
                2 -> 16000f
                else -> 0f
            }
            val innerPad = 4f * density
            val innerSize = rSize - innerPad * 2f
            for (isl in seaIslands) {
                val half = 2.6f * density
                val ix = rLeft + innerPad + isl.chartNx * innerSize
                val iy = rTop + innerPad + isl.chartNy * innerSize
                val dotCol = when (isl.chartDepth) {
                    "underwater" -> Color(0xFF0F766E)
                    "sky" -> Color(0xFFE2E8F0)
                    else -> Color(0xFF22C55E)
                }
                drawRect(
                    dotCol,
                    Offset(ix - half, iy - half),
                    Size(half * 2f, half * 2f)
                )
                if (isl.id == snapshot.currentIslandId) {
                    drawRect(
                        Color(0xFFFEF08A),
                        Offset(ix - half - 1.2f * density, iy - half - 1.2f * density),
                        Size(half * 2f + 2.4f * density, half * 2f + 2.4f * density),
                        style = Stroke(width = 1.2f * density)
                    )
                }
            }
            val pnx = ((snapshot.playerX - centerX) / 14000f + 0.5f).coerceIn(0f, 1f)
            val pny = (snapshot.playerY / 12000f + 0.5f).coerceIn(0f, 1f)
            drawCircle(
                Color.White,
                2.8f * density,
                Offset(rLeft + innerPad + pnx * innerSize, rTop + innerPad + pny * innerSize)
            )
            drawTag(
                "MAP",
                rCx,
                rTop + rSize + 10.5f * density,
                8.5f * density,
                android.graphics.Color.rgb(56, 189, 248)
            )

            // Circular sweeping NPC Radar (side-by-side left of Sea Map square)
            if (snapshot.radarEnabled) {
                val radarR = 28f * density
                val radarCx = rLeft - 10f * density - radarR
                val radarCy = rTop + radarR
                val radarRange = 520f

                drawCircle(Color(0xD1080F1E), radarR, Offset(radarCx, radarCy))
                drawCircle(Color(0xFF38BDF8), radarR, Offset(radarCx, radarCy), style = Stroke(width = 1.8f * density))
                drawCircle(Color(0x4094A3B8), radarR * 0.5f, Offset(radarCx, radarCy), style = Stroke(width = 1f * density))
                drawLine(Color(0x4094A3B8), Offset(radarCx - radarR, radarCy), Offset(radarCx + radarR, radarCy), strokeWidth = 1f * density)
                drawLine(Color(0x4094A3B8), Offset(radarCx, radarCy - radarR), Offset(radarCx, radarCy + radarR), strokeWidth = 1f * density)

                val sweepAngle = (snapshot.worldTime * 3.0f) % (2f * PI.toFloat())
                drawLine(
                    color = Color(0xA638BDF8),
                    start = Offset(radarCx, radarCy),
                    end = Offset(radarCx + cos(sweepAngle) * radarR, radarCy + sin(sweepAngle) * radarR),
                    strokeWidth = 1.8f * density
                )
                drawCircle(Color(0xFF4ADE80), 3.0f * density, Offset(radarCx, radarCy))

                var nearbyCount = 0
                val blipScale = (radarR - 4f * density) / radarRange
                for (e in snapshot.enemies) {
                    if (e.respawnTimer > 0f) continue
                    val dx = e.x - snapshot.playerX
                    val dy = e.y - snapshot.playerY
                    val dist = hypot(dx, dy)
                    if (dist > radarRange) continue
                    nearbyCount++
                    drawCircle(
                        color = if (e.isBoss) Color(0xFFFACC15) else Color(0xFFEF4444),
                        radius = (if (e.isBoss) 4.2f else 2.8f) * density,
                        center = Offset(radarCx + dx * blipScale, radarCy + dy * blipScale)
                    )
                }

                drawTag(
                    "RADAR ($nearbyCount)",
                    radarCx,
                    radarCy + radarR + 10.5f * density,
                    8.5f * density,
                    android.graphics.Color.rgb(203, 213, 225)
                )
            }
        }

        if (snapshot.radarEnabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 124.dp, end = 76.dp)
                    .size(56.dp)
                    .testTag("npc_radar_widget")
                    .semantics { contentDescription = "Toggle NPC Radar" }
                    .clickable(onClick = onToggleRadar)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 124.dp, end = 10.dp)
                .size(56.dp)
                .testTag("minimap_radar_button")
                .semantics { contentDescription = "Open Sea Chart" }
                .clickable(onClick = onOpenSeaMap)
        )
    }
}

/**
 * Selects crisp RGBA8888 + 16-bit depth first so sky/ocean gradients render smoothly
 * without 16-bit banding, falling back cleanly to RGB565 on legacy GPUs.
 */
private class PotatoConfigChooser : GLSurfaceView.EGLConfigChooser {
    override fun chooseConfig(egl: EGL10, display: EGLDisplay): EGLConfig {
        val configs = arrayOfNulls<EGLConfig>(1)
        val numConfig = IntArray(1)

        val rgba24 = intArrayOf(
            EGL10.EGL_RED_SIZE, 8,
            EGL10.EGL_GREEN_SIZE, 8,
            EGL10.EGL_BLUE_SIZE, 8,
            EGL10.EGL_ALPHA_SIZE, 8,
            EGL10.EGL_DEPTH_SIZE, 24,
            EGL10.EGL_RENDERABLE_TYPE, 4,
            EGL10.EGL_NONE
        )
        if (egl.eglChooseConfig(display, rgba24, configs, 1, numConfig) && numConfig[0] > 0 && configs[0] != null) {
            return configs[0]!!
        }

        val rgba16 = intArrayOf(
            EGL10.EGL_RED_SIZE, 8,
            EGL10.EGL_GREEN_SIZE, 8,
            EGL10.EGL_BLUE_SIZE, 8,
            EGL10.EGL_ALPHA_SIZE, 8,
            EGL10.EGL_DEPTH_SIZE, 16,
            EGL10.EGL_RENDERABLE_TYPE, 4,
            EGL10.EGL_NONE
        )
        if (egl.eglChooseConfig(display, rgba16, configs, 1, numConfig) && numConfig[0] > 0 && configs[0] != null) {
            return configs[0]!!
        }

        val rgb565 = intArrayOf(
            EGL10.EGL_RED_SIZE, 5,
            EGL10.EGL_GREEN_SIZE, 6,
            EGL10.EGL_BLUE_SIZE, 5,
            EGL10.EGL_DEPTH_SIZE, 16,
            EGL10.EGL_RENDERABLE_TYPE, 4,
            EGL10.EGL_NONE
        )
        egl.eglChooseConfig(display, rgb565, configs, 1, numConfig)
        return requireNotNull(configs[0]) { "No compatible EGL config found for OpenGL ES 2.0" }
    }
}

private const val CULL_LABEL_DIST = 460f
private const val INSTINCT_LABEL_DIST = 560f
private const val MAX_NPC_LABELS = 6

private data class VisibleNpcLabel(
    val enemy: EnemyEntity,
    val dist: Float
)

private fun getVisibleNpcLabels(
    playerX: Float,
    playerY: Float,
    enemies: List<EnemyEntity>,
    camFwdX: Float,
    camFwdY: Float,
    maxDist: Float = CULL_LABEL_DIST,
    maxLabels: Int = MAX_NPC_LABELS
): List<VisibleNpcLabel> {
    return enemies.asSequence()
        .filter { it.respawnTimer <= 0f }
        .map { npc ->
            val dx = npc.x - playerX
            val dy = npc.y - playerY
            val dist = hypot(dx, dy)
            val inFront = (dx * camFwdX + dy * camFwdY > 0f) || dist < 110f
            Triple(npc, dist, inFront)
        }
        .filter { (_, dist, inFront) -> inFront && dist <= maxDist }
        .sortedBy { (_, dist, _) -> dist }
        .take(maxLabels)
        .map { (npc, dist, _) -> VisibleNpcLabel(npc, dist) }
        .toList()
}
