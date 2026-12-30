package com.example.ui

import androidx.compose.ui.graphics.Color
import com.example.game.FruitDef
import com.example.game.GameWorldSnapshot
import com.example.game.ProjectileEntity
import com.example.game.WeaponSlot
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class FruitVisualSpec(
    val shape: String,
    val trail: Color,
    val glow: Color
)

enum class PrimShape {
    CUBE,
    SPHERE,
    CYLINDER,
    CONE
}

typealias BoxDrawFn = (
    x: Float, y: Float, z: Float,
    sx: Float, sy: Float, sz: Float,
    color: Color, unlit: Boolean,
    yawDeg: Float, offsetX: Float, offsetZ: Float
) -> Unit

typealias ShapeDrawFn = (
    shape: PrimShape,
    x: Float, y: Float, z: Float,
    sx: Float, sy: Float, sz: Float,
    color: Color, unlit: Boolean,
    yawDeg: Float, offsetX: Float, offsetZ: Float
) -> Unit

object FruitVisuals {

    val byFruitId: Map<String, FruitVisualSpec> = mapOf(
        "rocket" to FruitVisualSpec("missile", Color(0xFFFDBA74), Color(0xFFF97316)),
        "spin" to FruitVisualSpec("saw", Color(0xFF7DD3FC), Color(0xFF38BDF8)),
        "blade" to FruitVisualSpec("crescent", Color(0xFFE2E8F0), Color(0xFFCBD5E1)),
        "spring" to FruitVisualSpec("coil", Color(0xFFBEF264), Color(0xFFA3E635)),
        "bomb" to FruitVisualSpec("orb", Color(0xFFFED7AA), Color(0xFFFB923C)),
        "smoke" to FruitVisualSpec("cloud", Color(0xFFCBD5E1), Color(0xFF94A3B8)),
        "spike" to FruitVisualSpec("shard", Color(0xFF94A3B8), Color(0xFF64748B)),
        "blaze" to FruitVisualSpec("fireball", Color(0xFFFCA5A5), Color(0xFFEF4444)),
        "frost" to FruitVisualSpec("shard", Color(0xFFA5F3FC), Color(0xFF22D3EE)),
        "falcon" to FruitVisualSpec("feather", Color(0xFFFDE68A), Color(0xFFD97706)),
        "sand" to FruitVisualSpec("blade", Color(0xFFFDE047), Color(0xFFEAB308)),
        "dark" to FruitVisualSpec("vortex", Color(0xFFA855F7), Color(0xFF581C87)),
        "diamond" to FruitVisualSpec("prism", Color(0xFFBAE6FD), Color(0xFF7DD3FC)),
        "photon" to FruitVisualSpec("beam", Color(0xFFFEF9C3), Color(0xFFFEF08A)),
        "rubber" to FruitVisualSpec("fist", Color(0xFFFBCFE8), Color(0xFFF472B6)),
        "ghost" to FruitVisualSpec("wisp", Color(0xFFD1FAE5), Color(0xFFA7F3D0)),
        "magma" to FruitVisualSpec("meteor", Color(0xFFF87171), Color(0xFFDC2626)),
        "tremor" to FruitVisualSpec("crack", Color(0xFFEEF2FF), Color(0xFFE0E7FF)),
        "titan" to FruitVisualSpec("palm", Color(0xFFFEF08A), Color(0xFFFACC15)),
        "portal" to FruitVisualSpec("rift", Color(0xFFC7D2FE), Color(0xFF818CF8)),
        "storm" to FruitVisualSpec("bolt", Color(0xFF93C5FD), Color(0xFF60A5FA)),
        "blizzard" to FruitVisualSpec("flake", Color(0xFFE0F2FE), Color(0xFFBAE6FD)),
        "phoenix" to FruitVisualSpec("feather", Color(0xFF7DD3FC), Color(0xFF38BDF8)),
        "venom" to FruitVisualSpec("fang", Color(0xFFBEF264), Color(0xFF84CC16)),
        "dough" to FruitVisualSpec("mochi", Color(0xFFFBCFE8), Color(0xFFF9A8D4)),
        "gas" to FruitVisualSpec("cloud", Color(0xFF5EEAD4), Color(0xFF2DD4BF)),
        "yeti" to FruitVisualSpec("frost", Color(0xFFF0F9FF), Color(0xFFE0F2FE)),
        "dragon" to FruitVisualSpec("dragon", Color(0xFFFACC15), Color(0xFFEF4444)),
        "dragon_west" to FruitVisualSpec("dragon", Color(0xFFFED7AA), Color(0xFFEA580C)),
        "dragon_north" to FruitVisualSpec("dragon", Color(0xFFFFFBEB), Color(0xFFFACC15)),
        "kitsune" to FruitVisualSpec("foxflame", Color(0xFF93C5FD), Color(0xFF3B82F6)),
        "love" to FruitVisualSpec("orb", Color(0xFFFFE4E6), Color(0xFFFB7185)),
        "spider" to FruitVisualSpec("blade", Color(0xFFE2E8F0), Color(0xFFF8FAFC)),
        "sound" to FruitVisualSpec("rift", Color(0xFFFDE047), Color(0xFFC084FC)),
        "pain" to FruitVisualSpec("palm", Color(0xFFFFE4E6), Color(0xFFFDA4AF)),
        "gravity" to FruitVisualSpec("meteor", Color(0xFFE9D5FF), Color(0xFFA855F7)),
        "mammoth" to FruitVisualSpec("fang", Color(0xFFFDE68A), Color(0xFFB45309)),
        "trex" to FruitVisualSpec("fang", Color(0xFFBBF7D0), Color(0xFF16A34A)),
        "shadow" to FruitVisualSpec("wisp", Color(0xFFC7D2FE), Color(0xFF4F46E5)),
        "control" to FruitVisualSpec("rift", Color(0xFFCFFAFE), Color(0xFF06B6D4)),
        "spirit" to FruitVisualSpec("fireball", Color(0xFFFDE047), Color(0xFFF43F5E)),
        "leopard" to FruitVisualSpec("crescent", Color(0xFFFEF3C7), Color(0xFFF59E0B))
    )

    fun specFor(fruitId: String, fallback: Color): FruitVisualSpec =
        byFruitId[fruitId] ?: FruitVisualSpec("orb", fallback, fallback)

    fun drawFruitProjectile3D(
        proj: ProjectileEntity,
        equippedFruitId: String,
        worldScale: Float,
        t: Float,
        drawShape: ShapeDrawFn
    ) {
        fun drawBox(
            x: Float, y: Float, z: Float,
            sx: Float, sy: Float, sz: Float,
            color: Color, unlit: Boolean = false,
            yawDeg: Float = 0f, offsetX: Float = 0f, offsetZ: Float = 0f
        ) = drawShape(PrimShape.CUBE, x, y, z, sx, sy, sz, color, unlit, yawDeg, offsetX, offsetZ)

        val prx = proj.x * worldScale
        val prz = proj.y * worldScale
        val rad = (proj.radius * worldScale).coerceAtLeast(0.65f)
        val yawDeg = -proj.angle * 180f / PI.toFloat()
        val spd = hypot(proj.vx, proj.vy).coerceAtLeast(1f)
        val dirX = proj.vx / spd
        val dirZ = proj.vy / spd

        if (proj.sourceSlot != WeaponSlot.FRUIT) {
            if (proj.isBeam) {
                drawShape(PrimShape.SPHERE, prx, 2.6f, prz, 4.4f, rad, rad, proj.color, true, yawDeg, 0f, 0f)
            } else {
                drawShape(PrimShape.SPHERE, prx, 2.6f, prz, rad * 1.4f, rad * 1.4f, rad * 1.4f, proj.color, true, yawDeg, 0f, 0f)
            }
            drawShape(PrimShape.SPHERE, prx - dirX * 1.15f, 2.6f, prz - dirZ * 1.15f, rad * 0.85f, rad * 0.85f, rad * 0.85f, proj.color, true, yawDeg, 0f, 0f)
            return
        }

        val resolvedId = proj.fruitId.ifEmpty { equippedFruitId }
        val vis = specFor(resolvedId, proj.color)
        val shape = if (proj.isBeam && vis.shape != "dragon" && vis.shape != "foxflame") "beam" else vis.shape
        val yPos = 2.6f

        when (shape) {
            "dragon" -> {
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 2.6f, rad * 1.15f, rad * 1.35f, proj.color, true, yawDeg, rad * 0.25f, 0f)
                drawShape(PrimShape.SPHERE, prx, yPos + rad * 0.1f, prz, rad * 1.45f, rad * 0.95f, rad * 1.55f, vis.glow, true, yawDeg, -rad * 0.8f, 0f)
                drawShape(PrimShape.CONE, prx, yPos + rad * 0.72f, prz, rad * 0.44f, rad * 1.45f, rad * 0.44f, vis.trail, true, yawDeg + 18f, -rad * 0.85f, -rad * 0.75f)
                drawShape(PrimShape.CONE, prx, yPos + rad * 0.72f, prz, rad * 0.44f, rad * 1.45f, rad * 0.44f, vis.trail, true, yawDeg - 18f, -rad * 0.85f, rad * 0.75f)
            }
            "foxflame" -> {
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 2.2f, rad * 1.25f, rad * 1.25f, proj.color, true, yawDeg, 0f, 0f)
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 1.35f, rad * 0.65f, rad * 0.6f, vis.trail, true, yawDeg + 22f, -rad * 1.35f, -rad * 0.45f)
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 1.35f, rad * 0.65f, rad * 0.6f, vis.trail, true, yawDeg - 22f, -rad * 1.35f, rad * 0.45f)
            }
            "beam" -> {
                drawShape(PrimShape.SPHERE, prx, yPos, prz, 4.9f, rad * 0.85f, rad * 0.85f, vis.glow, true, yawDeg, 0f, 0f)
                drawShape(PrimShape.SPHERE, prx, yPos, prz, 5.0f, rad * 0.44f, rad * 0.44f, vis.trail, true, yawDeg, 0f, 0f)
            }
            "crescent", "blade" -> {
                drawBox(prx, yPos, prz, rad * 0.55f, rad * 0.35f, rad * 2.4f, proj.color, true, yawDeg, rad * 0.35f, 0f)
                drawBox(prx, yPos, prz, rad * 1.35f, rad * 0.32f, rad * 0.65f, vis.trail, true, yawDeg + 35f, -rad * 0.25f, -rad * 0.9f)
                drawBox(prx, yPos, prz, rad * 1.35f, rad * 0.32f, rad * 0.65f, vis.trail, true, yawDeg - 35f, -rad * 0.25f, rad * 0.9f)
            }
            "saw" -> {
                val spinYaw = t * 520f
                drawShape(PrimShape.CYLINDER, prx, yPos, prz, rad * 2.4f, rad * 0.34f, rad * 2.4f, proj.color, true, spinYaw, 0f, 0f)
                drawBox(prx, yPos, prz, rad * 2.6f, rad * 0.30f, rad * 0.45f, vis.trail, true, spinYaw + 45f, 0f, 0f)
            }
            "fang" -> {
                drawShape(PrimShape.CONE, prx, yPos, prz, rad * 1.0f, rad * 2.1f, rad * 1.0f, proj.color, true, yawDeg, rad * 0.2f, 0f)
                drawShape(PrimShape.CONE, prx, yPos, prz, rad * 0.52f, rad * 1.55f, rad * 0.52f, vis.trail, true, yawDeg + 15f, -rad * 0.3f, -rad * 0.65f)
                drawShape(PrimShape.CONE, prx, yPos, prz, rad * 0.52f, rad * 1.55f, rad * 0.52f, vis.trail, true, yawDeg - 15f, -rad * 0.3f, rad * 0.65f)
            }
            "missile" -> {
                drawShape(PrimShape.CYLINDER, prx, yPos, prz, rad * 2.4f, rad * 0.95f, rad * 0.95f, proj.color, true, yawDeg, 0f, 0f)
                drawShape(PrimShape.CONE, prx, yPos, prz, rad * 0.9f, rad * 0.85f, rad * 0.9f, vis.trail, true, yawDeg, rad * 1.25f, 0f)
                drawBox(prx, yPos, prz, rad * 0.7f, rad * 1.6f, rad * 0.32f, vis.glow, true, yawDeg, -rad * 0.9f, 0f)
            }
            "coil" -> {
                for (c in -1..1) {
                    val pulse = sin(t * 20f + c) * 0.22f
                    drawShape(PrimShape.SPHERE, prx, yPos + pulse, prz, rad * 0.65f, rad * 1.35f, rad * 1.35f, if (c == 0) vis.trail else proj.color, true, yawDeg, c * rad * 0.7f, 0f)
                }
            }
            "cloud", "wisp" -> {
                val bob = sin(t * 14f) * 0.25f
                drawShape(PrimShape.SPHERE, prx, yPos + bob, prz, rad * 1.75f, rad * 1.45f, rad * 1.75f, proj.color, true, yawDeg, 0f, 0f)
                drawShape(PrimShape.SPHERE, prx, yPos + 0.35f, prz, rad * 1.25f, rad * 1.1f, rad * 1.25f, vis.trail, true, yawDeg, -rad * 0.55f, rad * 0.45f)
                drawShape(PrimShape.SPHERE, prx, yPos - 0.2f, prz, rad * 1.15f, rad * 1.0f, rad * 1.15f, vis.glow, true, yawDeg, rad * 0.4f, -rad * 0.45f)
            }
            "shard", "prism" -> {
                drawShape(PrimShape.CONE, prx, yPos, prz, rad * 1.05f, rad * 2.4f, rad * 1.05f, proj.color, true, yawDeg, 0f, 0f)
                drawBox(prx, yPos, prz, rad * 1.1f, rad * 1.25f, rad * 1.25f, vis.trail, true, yawDeg + 45f, -rad * 0.35f, 0f)
            }
            "flake" -> {
                val rot = t * 240f
                drawBox(prx, yPos, prz, rad * 2.2f, rad * 0.32f, rad * 0.45f, proj.color, true, rot, 0f, 0f)
                drawBox(prx, yPos, prz, rad * 2.2f, rad * 0.32f, rad * 0.45f, vis.trail, true, rot + 60f, 0f, 0f)
                drawBox(prx, yPos, prz, rad * 2.2f, rad * 0.32f, rad * 0.45f, vis.glow, true, rot + 120f, 0f, 0f)
            }
            "vortex", "rift" -> {
                val spin = t * 380f
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 1.35f, rad * 1.35f, rad * 1.35f, vis.glow, true, spin, 0f, 0f)
                drawBox(prx, yPos, prz, rad * 2.2f, rad * 0.35f, rad * 0.55f, vis.trail, true, spin + 45f, 0f, 0f)
                drawBox(prx, yPos, prz, rad * 0.55f, rad * 0.35f, rad * 2.2f, proj.color, true, spin + 45f, 0f, 0f)
            }
            "fist", "palm", "mochi" -> {
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 1.85f, rad * 1.55f, rad * 1.85f, proj.color, true, yawDeg, rad * 0.25f, 0f)
                drawShape(PrimShape.CYLINDER, prx, yPos, prz, rad * 1.0f, rad * 1.15f, rad * 1.15f, vis.trail, true, yawDeg, -rad * 0.85f, 0f)
            }
            "bolt" -> {
                drawBox(prx, yPos, prz, rad * 2.2f, rad * 0.55f, rad * 0.55f, proj.color, true, yawDeg + 18f, rad * 0.4f, 0.25f)
                drawBox(prx, yPos, prz, rad * 2.2f, rad * 0.55f, rad * 0.55f, vis.trail, true, yawDeg - 18f, -rad * 0.7f, -0.25f)
            }
            "feather" -> {
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 2.4f, rad * 0.32f, rad * 0.95f, proj.color, true, yawDeg, 0f, 0f)
                drawShape(PrimShape.SPHERE, prx, yPos + 0.1f, prz, rad * 1.4f, rad * 0.24f, rad * 0.45f, vis.trail, true, yawDeg, -rad * 0.6f, 0f)
            }
            "fireball", "meteor" -> {
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 1.85f, rad * 1.85f, rad * 1.85f, proj.color, true, t * 180f, 0f, 0f)
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 1.32f, rad * 1.32f, rad * 1.32f, vis.trail, true, -t * 220f, 0f, 0f)
            }
            else -> {
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 1.6f, rad * 1.6f, rad * 1.6f, proj.color, true, yawDeg, 0f, 0f)
                drawShape(PrimShape.SPHERE, prx, yPos, prz, rad * 1.1f, rad * 1.1f, rad * 1.1f, vis.trail, true, yawDeg + 45f, 0f, 0f)
            }
        }

        // Glow + trail behind every fruit projectile
        drawShape(PrimShape.SPHERE, prx - dirX * 1.15f, yPos, prz - dirZ * 1.15f, rad * 0.95f, rad * 0.95f, rad * 0.95f, vis.trail, true, yawDeg, 0f, 0f)
        drawShape(PrimShape.SPHERE, prx - dirX * 2.2f, yPos, prz - dirZ * 2.2f, rad * 0.56f, rad * 0.56f, rad * 0.56f, vis.glow, true, yawDeg, 0f, 0f)
    }

    fun drawFullTransformation3D(
        snap: GameWorldSnapshot,
        fruit: FruitDef?,
        px: Float,
        py: Float,
        pz: Float,
        pYawDeg: Float,
        scale: Float,
        crouch: Float,
        t: Float,
        runFactor: Float = 0f,
        drawShape: ShapeDrawFn
    ) {
        fun drawBox(
            x: Float, y: Float, z: Float,
            sx: Float, sy: Float, sz: Float,
            color: Color, unlit: Boolean = false,
            yawDeg: Float = 0f, offsetX: Float = 0f, offsetZ: Float = 0f
        ) = drawShape(PrimShape.CUBE, x, y, z, sx, sy, sz, color, unlit, yawDeg, offsetX, offsetZ)
        fun drawSphere(
            x: Float, y: Float, z: Float,
            sx: Float, sy: Float, sz: Float,
            color: Color, unlit: Boolean = false,
            yawDeg: Float = 0f, offsetX: Float = 0f, offsetZ: Float = 0f
        ) = drawShape(PrimShape.SPHERE, x, y, z, sx, sy, sz, color, unlit, yawDeg, offsetX, offsetZ)
        fun drawCyl(
            x: Float, y: Float, z: Float,
            sx: Float, sy: Float, sz: Float,
            color: Color, unlit: Boolean = false,
            yawDeg: Float = 0f, offsetX: Float = 0f, offsetZ: Float = 0f
        ) = drawShape(PrimShape.CYLINDER, x, y, z, sx, sy, sz, color, unlit, yawDeg, offsetX, offsetZ)
        fun drawCone(
            x: Float, y: Float, z: Float,
            sx: Float, sy: Float, sz: Float,
            color: Color, unlit: Boolean = false,
            yawDeg: Float = 0f, offsetX: Float = 0f, offsetZ: Float = 0f
        ) = drawShape(PrimShape.CONE, x, y, z, sx, sy, sz, color, unlit, yawDeg, offsetX, offsetZ)

        val fruitId = fruit?.id ?: ""
        val vis = specFor(fruitId, fruit?.elementColor ?: Color(0xFFFACC15))
        val isVenomHydra = fruitId == "venom" && snap.isTransformed && snap.venomForm == 0
        val isVenomCrawler = fruitId == "venom" && snap.isTransformed && snap.venomForm == 1
        val hitFlash = snap.playerHitFlash > 0f
        fun col(c: Color): Color = if (hitFlash) Color.White else c

        val breath = sin(t * 2.4f) * 0.14f * scale
        val surge = if (snap.attackAnimTimer > 0f) 1f else 0f
        val swing = sin(snap.walkPhase * 4f) * 0.44f * scale
        val armSwing = if (snap.attackAnimTimer > 0f) 1.25f * scale else -swing

        when {
            fruitId == "dragon" && snap.isTransformed -> {
                // Dragon (East): Long undulating snake-like Eastern Dragon (no bat wings, no standing humanoid legs)
                val levitate = (0.95f + sin(t * 3.0f) * 0.24f) * scale
                val scaleRed = col(Color(0xFFDC2626))
                val scaleCrimson = col(Color(0xFF991B1B))
                val bellyCream = col(Color(0xFFFEF08A))
                val goldTrim = col(Color(0xFFFACC15))
                val crestOrange = col(Color(0xFFF97316))
                val antlerCream = col(Color(0xFFFEF9C3))
                val eyeWhiteGold = col(Color(0xFFFFFFFF))

                fun drawEastSeg(
                    lx: Float, ly: Float, lz: Float,
                    sx: Float, sy: Float, sz: Float,
                    color: Color, unlit: Boolean = false,
                    localYawDeg: Float = 0f,
                    shape: PrimShape = PrimShape.SPHERE
                ) {
                    val rad = localYawDeg * (PI.toFloat() / 180f)
                    val c = cos(rad)
                    val s = sin(rad)
                    val ox = lx * c - lz * s
                    val oz = lx * s + lz * c
                    drawShape(shape, px, ly, pz, sx, sy, sz, color, unlit, pYawDeg + localYawDeg, ox, oz)
                }

                // Coiled S-curve serpentine body (12 articulated spherical/tapered segments from neck to whip tail)
                val segCount = 12
                for (seg in 0 until segCount) {
                    val frac = seg / (segCount - 1f)
                    val bodyX = (1.18f - seg * 0.56f + surge * 0.22f) * scale
                    val snakeWaveZ = sin(t * 4.8f - seg * 0.62f) * (0.28f + frac * 0.62f) * scale
                    val snakeWaveY = cos(t * 3.6f - seg * 0.54f) * (0.14f + frac * 0.24f) * scale
                    val segYaw = cos(t * 4.8f - seg * 0.62f) * 16f
                    val thickness = (0.98f - frac * 0.64f).coerceAtLeast(0.28f) * scale
                    val bodyY = py + levitate + 0.92f * scale + snakeWaveY

                    // Main scarlet serpent scales + pale gold underbelly
                    val segColor = if (seg % 2 == 0) scaleRed else scaleCrimson
                    drawEastSeg(bodyX, bodyY, snakeWaveZ, 0.78f * scale, thickness * 0.94f, thickness * 1.06f, segColor, false, segYaw, PrimShape.SPHERE)
                    drawEastSeg(bodyX, bodyY - thickness * 0.36f, snakeWaveZ, 0.70f * scale, thickness * 0.34f, thickness * 0.86f, bellyCream, true, segYaw, PrimShape.SPHERE)

                    // Fiery conical dorsal spine crest running along entire snake back
                    drawEastSeg(bodyX, bodyY + thickness * 0.56f, snakeWaveZ, 0.24f * scale, thickness * 0.52f, 0.16f * scale, if (seg % 2 == 0) goldTrim else crestOrange, true, segYaw, PrimShape.CONE)

                    // 4 compact Eastern dragon clawed legs tucked at shoulders (seg 2) & haunches (seg 7)
                    if (seg == 2 || seg == 7) {
                        val limbStride = sin(t * 5.2f + seg) * 0.18f * scale
                        for (side in listOf(-1f, 1f)) {
                            drawEastSeg(bodyX + limbStride, bodyY - thickness * 0.42f, snakeWaveZ + side * (thickness * 0.68f), 0.28f * scale, 0.54f * scale, 0.26f * scale, scaleCrimson, false, segYaw, PrimShape.CYLINDER)
                            drawEastSeg(bodyX + limbStride + 0.12f * scale, bodyY - thickness * 0.70f, snakeWaveZ + side * (thickness * 0.78f), 0.34f * scale, 0.20f * scale, 0.26f * scale, antlerCream, true, segYaw, PrimShape.SPHERE)
                        }
                    }

                    // Swirling imperial flame-silk wisps flanking upper & mid serpent body
                    if (seg == 1 || seg == 4) {
                        val wispWave = sin(t * 5.0f + seg) * 0.26f * scale
                        for (side in listOf(-1f, 1f)) {
                            drawEastSeg(bodyX - 0.12f * scale, bodyY + 0.22f * scale + wispWave, snakeWaveZ + side * (thickness * 0.95f), 0.72f * scale, 0.22f * scale, 0.44f * scale, goldTrim, true, segYaw - side * 22f, PrimShape.SPHERE)
                            drawEastSeg(bodyX - 0.58f * scale, bodyY + 0.14f * scale - wispWave * 0.6f, snakeWaveZ + side * (thickness * 1.25f), 0.58f * scale, 0.18f * scale, 0.30f * scale, crestOrange, true, segYaw - side * 32f, PrimShape.SPHERE)
                        }
                    }
                }

                // Tail plume burst at tip of serpent tail
                val tipX = (1.18f - segCount * 0.56f + surge * 0.22f) * scale
                val tipZ = sin(t * 4.8f - segCount * 0.62f) * 0.92f * scale
                val tipY = py + levitate + 0.92f * scale + cos(t * 3.6f - segCount * 0.54f) * 0.36f * scale
                drawEastSeg(tipX, tipY, tipZ, 0.84f * scale, 0.48f * scale, 0.48f * scale, goldTrim, true, shape = PrimShape.SPHERE)
                drawEastSeg(tipX - 0.34f * scale, tipY + 0.08f * scale, tipZ, 0.62f * scale, 0.32f * scale, 0.30f * scale, crestOrange, true, shape = PrimShape.SPHERE)

                // Sculpted Serpent Dragon Head (front) + whiskers + branching conical antlers
                val hWaveZ = sin(t * 4.8f) * 0.18f * scale
                val hWaveY = cos(t * 3.6f) * 0.10f * scale
                val headX = (1.68f + surge * 0.34f) * scale
                val headY = py + levitate + 1.18f * scale + hWaveY
                drawEastSeg(headX, headY, hWaveZ, 1.12f * scale, 0.80f * scale, 0.92f * scale, scaleRed, true, shape = PrimShape.SPHERE)
                drawEastSeg(headX + 0.64f * scale, headY - 0.08f * scale, hWaveZ, 0.88f * scale, 0.50f * scale, 0.66f * scale, scaleRed, true, shape = PrimShape.SPHERE)
                drawEastSeg(headX + 0.56f * scale, headY - 0.32f * scale, hWaveZ, 0.78f * scale, 0.24f * scale, 0.58f * scale, goldTrim, true, shape = PrimShape.SPHERE)
                // Neck flame mane
                drawEastSeg(headX - 0.44f * scale, headY + 0.08f * scale, hWaveZ, 0.54f * scale, 1.06f * scale, 1.16f * scale, crestOrange, true, shape = PrimShape.SPHERE)
                // Glowing eyes
                drawEastSeg(headX + 0.38f * scale, headY + 0.14f * scale, hWaveZ - 0.38f * scale, 0.22f * scale, 0.18f * scale, 0.16f * scale, eyeWhiteGold, true, shape = PrimShape.SPHERE)
                drawEastSeg(headX + 0.38f * scale, headY + 0.14f * scale, hWaveZ + 0.38f * scale, 0.22f * scale, 0.18f * scale, 0.16f * scale, eyeWhiteGold, true, shape = PrimShape.SPHERE)

                for (side in listOf(-1f, 1f)) {
                    val whiskerWave = sin(t * 6.2f + side) * 0.16f * scale
                    // Flowing golden whiskers (barbels)
                    drawEastSeg(headX + 0.48f * scale, headY - 0.16f * scale + whiskerWave * 0.5f, hWaveZ + side * 0.64f * scale, 0.88f * scale, 0.11f * scale, 0.11f * scale, goldTrim, true, -side * 28f, PrimShape.SPHERE)
                    drawEastSeg(headX - 0.05f * scale, headY - 0.10f * scale - whiskerWave, hWaveZ + side * 1.02f * scale, 0.76f * scale, 0.09f * scale, 0.09f * scale, bellyCream, true, -side * 38f, PrimShape.SPHERE)
                    // Sweeping branching conical stag antlers
                    drawEastSeg(headX - 0.22f * scale, headY + 0.68f * scale, hWaveZ + side * 0.34f * scale, 0.24f * scale, 0.96f * scale, 0.22f * scale, antlerCream, true, -side * 16f, PrimShape.CONE)
                    drawEastSeg(headX - 0.44f * scale, headY + 1.02f * scale, hWaveZ + side * 0.52f * scale, 0.28f * scale, 0.52f * scale, 0.20f * scale, antlerCream, true, -side * 24f, PrimShape.CONE)
                }
            }

            fruitId == "dragon_north" && snap.isTransformed -> {
                // Dragon (North): Colossal Divine Dragon — towering celestial gold/ivory guardian with 4 seraphic wings & rotating halo
                val levitate = (0.36f + sin(t * 2.8f) * 0.18f) * scale
                val ivoryCore = col(Color(0xFFFFFBEB))
                val solarGold = col(Color(0xFFFEF08A))
                val divineAmber = col(Color(0xFFFACC15))
                val deepSolar = col(Color(0xFFEA580C))
                val moltenDark = col(Color(0xFF7C2D12))
                val pureWhite = col(Color(0xFFFFFFFF))

                fun drawNLocal(
                    lx: Float, ly: Float, lz: Float,
                    sx: Float, sy: Float, sz: Float,
                    color: Color, unlit: Boolean = false,
                    localYawDeg: Float = 0f,
                    shape: PrimShape = PrimShape.CUBE
                ) {
                    val rad = localYawDeg * (PI.toFloat() / 180f)
                    val c = cos(rad)
                    val s = sin(rad)
                    val ox = lx * c - lz * s
                    val oz = lx * s + lz * c
                    drawShape(shape, px, ly, pz, sx, sy, sz, color, unlit, pYawDeg + localYawDeg, ox, oz)
                }

                // 1. Towering Double Sacred Chakra Halo + 10 Orbiting Divine Pearls
                val haloCenterY = py + 3.05f * scale + levitate
                val haloX = -1.02f * scale
                val haloR = 2.18f * scale
                val outerSegs = 16
                for (i in 0 until outerSegs) {
                    val ang = t * 0.58f + i * (2f * PI.toFloat() / outerSegs)
                    val hz = cos(ang) * haloR * 1.18f
                    val hy = haloCenterY + sin(ang) * haloR * 1.14f
                    val segCol = if (i % 2 == 0) divineAmber else solarGold
                    drawNLocal(haloX, hy, hz, 0.22f * scale, 0.28f * scale, 0.46f * scale, segCol, true, shape = PrimShape.SPHERE)
                }
                for (i in 0 until 12) {
                    val ang = -t * 0.42f + i * (2f * PI.toFloat() / 12f)
                    val iz = cos(ang) * haloR * 0.74f
                    val iy = haloCenterY + sin(ang) * haloR * 0.74f
                    drawNLocal(haloX + 0.08f * scale, iy, iz, 0.16f * scale, 0.22f * scale, 0.24f * scale, pureWhite, true, shape = PrimShape.SPHERE)
                }
                for (i in 0 until 10) {
                    val ang = t * 1.25f + i * (2f * PI.toFloat() / 10f)
                    val bz = cos(ang) * haloR * 0.98f
                    val by = haloCenterY + sin(ang) * haloR * 0.98f
                    val pearlCol = when (i % 3) {
                        0 -> pureWhite
                        1 -> solarGold
                        else -> divineAmber
                    }
                    drawNLocal(haloX - 0.10f * scale, by, bz, 0.30f * scale, 0.30f * scale, 0.30f * scale, pearlCol, true, shape = PrimShape.SPHERE)
                }

                // 2. Massive Dual-Tier Seraphic Divine Dragon Wings (4 sweeping sculpted wings!)
                val beat = sin(t * 3.8f) * (0.48f + surge * 0.28f) * scale
                val lowerBeat = sin(t * 3.8f - 0.6f) * (0.36f + surge * 0.22f) * scale
                for (side in listOf(-1f, 1f)) {
                    drawNLocal(-0.62f * scale, py + 3.22f * scale + levitate + beat * 0.55f, side * 1.72f * scale, 0.30f * scale, 1.54f * scale, 2.38f * scale, ivoryCore, true, -side * 10f, PrimShape.SPHERE)
                    drawNLocal(-1.12f * scale, py + 3.86f * scale + levitate + beat * 0.92f, side * 2.84f * scale, 0.24f * scale, 1.05f * scale, 1.82f * scale, divineAmber, true, -side * 18f, PrimShape.SPHERE)
                    drawNLocal(-1.42f * scale, py + 3.48f * scale + levitate + beat * 0.55f, side * 3.46f * scale, 0.18f * scale, 0.56f * scale, 1.24f * scale, deepSolar, true, -side * 8f, PrimShape.SPHERE)
                    drawNLocal(-0.56f * scale, py + 3.74f * scale + levitate + beat * 0.78f, side * 2.26f * scale, 0.16f * scale, 0.18f * scale, 2.75f * scale, pureWhite, true, -side * 12f, PrimShape.CYLINDER)

                    drawNLocal(-0.74f * scale, py + 2.02f * scale + levitate + lowerBeat * 0.48f, side * 1.52f * scale, 0.26f * scale, 1.04f * scale, 1.86f * scale, solarGold, true, -side * 16f, PrimShape.SPHERE)
                    drawNLocal(-1.18f * scale, py + 2.26f * scale + levitate + lowerBeat * 0.78f, side * 2.38f * scale, 0.22f * scale, 0.74f * scale, 1.38f * scale, deepSolar, true, -side * 24f, PrimShape.SPHERE)
                }

                // 3. Towering Divine Guardian Body, Cylindrical Limbs, & Armored Pauldrons
                drawNLocal(swing * 0.7f, py + 0.74f * scale + levitate * 0.4f, -0.52f * scale, 0.68f * scale, 1.44f * scale, 0.68f * scale, moltenDark, false, shape = PrimShape.CYLINDER)
                drawNLocal(-swing * 0.7f, py + 0.74f * scale + levitate * 0.4f, 0.52f * scale, 0.68f * scale, 1.44f * scale, 0.68f * scale, moltenDark, false, shape = PrimShape.CYLINDER)
                drawNLocal(swing * 0.7f + 0.18f * scale, py + 0.24f * scale + levitate * 0.4f, -0.52f * scale, 0.84f * scale, 0.36f * scale, 0.74f * scale, divineAmber, true, shape = PrimShape.SPHERE)
                drawNLocal(-swing * 0.7f + 0.18f * scale, py + 0.24f * scale + levitate * 0.4f, 0.52f * scale, 0.84f * scale, 0.36f * scale, 0.74f * scale, divineAmber, true, shape = PrimShape.SPHERE)

                drawNLocal(0f, py + 2.24f * scale + levitate, 0f, 1.82f * scale, 1.72f * scale, 2.04f * scale, deepSolar, false, shape = PrimShape.SPHERE)
                drawNLocal(0.46f * scale, py + 2.34f * scale + levitate, 0f, 0.96f * scale, 1.28f * scale, 1.42f * scale, ivoryCore, true, shape = PrimShape.SPHERE)
                drawNLocal(0.86f * scale, py + 2.42f * scale + levitate, 0f, 0.34f * scale, 0.58f * scale, 0.58f * scale, pureWhite, true, shape = PrimShape.SPHERE)
                drawNLocal(-0.10f * scale, py + 1.54f * scale + levitate, 0f, 1.56f * scale, 0.60f * scale, 1.76f * scale, moltenDark, false, shape = PrimShape.CYLINDER)

                drawNLocal(-swing * 0.4f + 0.28f * scale, py + 2.12f * scale + levitate, -1.36f * scale, 0.78f * scale, 1.38f * scale, 0.66f * scale, deepSolar, false, shape = PrimShape.CYLINDER)
                drawNLocal(armSwing * 0.5f + 0.34f * scale, py + 2.12f * scale + levitate, 1.36f * scale, 0.78f * scale, 1.38f * scale, 0.66f * scale, deepSolar, false, shape = PrimShape.CYLINDER)
                drawNLocal(-swing * 0.4f + 0.56f * scale, py + 1.54f * scale + levitate, -1.38f * scale, 0.72f * scale, 0.46f * scale, 0.64f * scale, divineAmber, true, shape = PrimShape.SPHERE)
                drawNLocal(armSwing * 0.5f + 0.62f * scale, py + 1.54f * scale + levitate, 1.38f * scale, 0.72f * scale, 0.46f * scale, 0.64f * scale, divineAmber, true, shape = PrimShape.SPHERE)

                for ((idx, side) in listOf(-1f, 1f).withIndex()) {
                    val bob = sin(t * 4.2f + idx) * 0.10f * scale
                    drawNLocal(0.08f * scale, py + 3.10f * scale + levitate + bob, side * 1.42f * scale, 1.06f * scale, 0.96f * scale, 1.06f * scale, divineAmber, true, shape = PrimShape.SPHERE)
                    drawNLocal(0.14f * scale, py + 3.52f * scale + levitate + bob, side * 1.52f * scale, 0.50f * scale, 0.78f * scale, 0.44f * scale, ivoryCore, true, shape = PrimShape.CONE)
                }

                // 4. Crowned Divine Dragon Head + Solar Crest + Glowing Third-Eye Jewel
                val headX = (0.48f + surge * 0.30f) * scale
                val headY = py + 3.54f * scale + levitate + surge * 0.12f * scale
                drawNLocal(headX, headY, 0f, 1.42f * scale, 1.02f * scale, 1.24f * scale, ivoryCore, true, shape = PrimShape.SPHERE)
                drawNLocal(headX + 0.58f * scale, headY - 0.16f * scale, 0f, 0.92f * scale, 0.48f * scale, 0.86f * scale, divineAmber, true, shape = PrimShape.SPHERE)
                drawNLocal(headX + 0.64f * scale, headY + 0.34f * scale, 0f, 0.24f * scale, 0.26f * scale, 0.26f * scale, pureWhite, true, shape = PrimShape.SPHERE)
                drawNLocal(headX + 0.68f * scale, headY + 0.04f * scale, 0f, 0.22f * scale, 0.20f * scale, 0.92f * scale, solarGold, true, shape = PrimShape.SPHERE)
                drawNLocal(headX - 0.18f * scale, headY + 0.86f * scale, 0f, 0.42f * scale, 0.96f * scale, 0.28f * scale, divineAmber, true, shape = PrimShape.CONE)
                for (side in listOf(-1f, 1f)) {
                    drawNLocal(headX - 0.20f * scale, headY + 0.54f * scale, side * 0.70f * scale, 0.64f * scale, 0.34f * scale, 0.84f * scale, solarGold, true, -side * 20f, PrimShape.CONE)
                    drawNLocal(headX - 0.64f * scale, headY + 0.86f * scale, side * 1.24f * scale, 0.48f * scale, 0.30f * scale, 0.62f * scale, ivoryCore, true, -side * 28f, PrimShape.CONE)
                }

                // 5. Radiant Celestial Tail with Golden Flame Plume
                val tailWag = sin(t * 4.2f) * 0.42f * scale
                for (seg in 1..5) {
                    val segFrac = seg / 5f
                    val wave = tailWag * segFrac + sin(t * 4.2f - seg * 0.8f) * 0.18f * scale
                    val sz = (1.10f - seg * 0.14f) * scale
                    drawNLocal(-0.35f * scale - seg * 0.95f * scale, py + 1.48f * scale + levitate * 0.7f + wave * 0.25f, wave, sz * 1.20f, sz * 0.96f, sz * 0.96f, if (seg % 2 == 0) divineAmber else deepSolar, true, shape = PrimShape.SPHERE)
                    drawNLocal(-0.35f * scale - seg * 0.95f * scale, py + 1.98f * scale + levitate * 0.7f + wave * 0.25f, wave, sz * 0.38f, sz * 0.58f, 0.24f * scale, pureWhite, true, shape = PrimShape.CONE)
                }
            }

            fruitId == "dragon_west" && snap.isTransformed -> {
                // Dragon (West): Massive Heavy-Bodied Sculpted Dragon with Huge Sweeping Wings
                val emberBright = col(Color(0xFFFDBA74))
                val emberMid = col(Color(0xFFEA580C))
                val emberCrimson = col(Color(0xFF9A3412))
                val emberDark = col(Color(0xFF431407))
                val wingFar = col(Color(0xFF7C2D12))
                val wingFarTip = col(Color(0xFF270E07))
                val wingNear = col(Color(0xFFFB923C))
                val hornCream = col(Color(0xFFFEF3C7))
                val eyeGold = col(Color(0xFFFEF08A))
                val eyeGlow = col(Color(0xFFFACC15))
                val flap = sin(t * 3.5f) * (0.68f + surge * 0.38f) * scale
                val tailWag = sin(t * 5.0f) * 0.52f * scale

                // Heavy clawed hind legs
                drawCyl(px, py + 0.68f * scale, pz, 0.68f * scale, 1.36f * scale, 0.68f * scale, emberDark, false, pYawDeg, swing, -0.52f * scale)
                drawCyl(px, py + 0.68f * scale, pz, 0.68f * scale, 1.36f * scale, 0.68f * scale, emberDark, false, pYawDeg, -swing, 0.52f * scale)
                drawSphere(px, py + 0.22f * scale, pz, 0.86f * scale, 0.36f * scale, 0.74f * scale, hornCream, true, pYawDeg, swing + 0.16f * scale, -0.52f * scale)
                drawSphere(px, py + 0.22f * scale, pz, 0.86f * scale, 0.36f * scale, 0.74f * scale, hornCream, true, pYawDeg, -swing + 0.16f * scale, 0.52f * scale)

                // Broad heavily-armored muscular chest, spiked shoulders & molten core
                drawSphere(px, py + 2.02f * scale + breath, pz, 1.82f * scale, 1.62f * scale, 1.64f * scale, emberMid, false, pYawDeg, 0f, 0f)
                drawSphere(px, py + 2.12f * scale + breath, pz, 0.84f * scale, 1.28f * scale, 1.22f * scale, emberBright, true, pYawDeg, 0.62f * scale, 0f)
                drawCyl(px, py + 1.52f * scale + breath, pz, 1.48f * scale, 0.62f * scale, 1.38f * scale, emberDark, false, pYawDeg, -0.10f * scale, 0f)
                drawSphere(px, py + 2.74f * scale + breath, pz, 0.96f * scale, 0.78f * scale, 0.88f * scale, emberCrimson, false, pYawDeg, 0.08f * scale, -1.10f * scale)
                drawSphere(px, py + 2.74f * scale + breath, pz, 0.96f * scale, 0.78f * scale, 0.88f * scale, emberCrimson, false, pYawDeg, 0.08f * scale, 1.10f * scale)

                // Heavy draconic clawed arms
                drawCyl(px, py + 1.90f * scale + breath, pz, 0.88f * scale, 0.66f * scale, 0.58f * scale, emberMid, false, pYawDeg, -swing * 0.5f + 0.34f * scale, -1.14f * scale)
                drawCyl(px, py + 1.90f * scale + breath, pz, 0.88f * scale, 0.66f * scale, 0.58f * scale, emberMid, false, pYawDeg, armSwing * 0.55f + 0.40f * scale, 1.14f * scale)

                // Huge 3-panel articulated wings (sweeping wide!) + bone spars + wing claws
                drawSphere(px, py + 2.66f * scale + breath + flap * 0.65f, pz, 0.34f * scale, 1.72f * scale, 2.55f * scale, wingFar, true, pYawDeg + 8f, -0.72f * scale, -1.96f * scale)
                drawSphere(px, py + 3.48f * scale + breath + flap * 0.92f, pz, 0.26f * scale, 1.16f * scale, 1.95f * scale, wingFarTip, true, pYawDeg + 15f, -1.26f * scale, -2.98f * scale)
                drawSphere(px, py + 3.12f * scale + breath + flap * 0.52f, pz, 0.20f * scale, 0.64f * scale, 1.24f * scale, emberDark, true, pYawDeg + 20f, -1.58f * scale, -3.56f * scale)
                drawCyl(px, py + 3.36f * scale + breath + flap * 0.85f, pz, 0.16f * scale, 0.18f * scale, 2.75f * scale, hornCream, true, pYawDeg + 12f, -0.68f * scale, -2.35f * scale)

                drawSphere(px, py + 2.66f * scale + breath + flap, pz, 0.34f * scale, 1.72f * scale, 2.55f * scale, wingNear, true, pYawDeg - 8f, -0.72f * scale, 1.96f * scale)
                drawSphere(px, py + 3.48f * scale + breath + flap * 1.18f, pz, 0.26f * scale, 1.16f * scale, 1.95f * scale, wingFar, true, pYawDeg - 15f, -1.26f * scale, 2.98f * scale)
                drawSphere(px, py + 3.12f * scale + breath + flap * 0.72f, pz, 0.20f * scale, 0.64f * scale, 1.24f * scale, wingFarTip, true, pYawDeg - 20f, -1.58f * scale, 3.56f * scale)
                drawCyl(px, py + 3.36f * scale + breath + flap * 1.05f, pz, 0.16f * scale, 0.18f * scale, 2.75f * scale, hornCream, true, pYawDeg - 12f, -0.68f * scale, 2.35f * scale)

                // Fierce horned dragon head + glowing ember jaw & twin swept conical horns
                val headFwd = (0.44f + surge * 0.34f) * scale
                drawSphere(px, py + 3.12f * scale + breath + surge * 0.14f * scale, pz, 1.44f * scale, 1.04f * scale, 1.18f * scale, wingNear, false, pYawDeg, headFwd, 0f)
                drawSphere(px, py + 2.86f * scale + breath + surge * 0.14f * scale, pz, 1.56f * scale, 0.56f * scale, 0.82f * scale, wingFar, true, pYawDeg, headFwd + 0.78f * scale, 0f)
                drawSphere(px, py + 2.98f * scale + breath + surge * 0.14f * scale, pz, 0.66f * scale, 0.24f * scale, 0.66f * scale, eyeGlow, true, pYawDeg, headFwd + 1.02f * scale, 0f)
                drawSphere(px, py + 3.26f * scale + breath + surge * 0.14f * scale, pz, 0.22f * scale, 0.22f * scale, 0.86f * scale, eyeGold, true, pYawDeg, headFwd + 0.62f * scale, 0f)
                drawCone(px, py + 3.86f * scale + breath + surge * 0.14f * scale, pz, 0.36f * scale, 1.32f * scale, 0.30f * scale, hornCream, true, pYawDeg, headFwd - 0.42f * scale, -0.64f * scale)
                drawCone(px, py + 3.86f * scale + breath + surge * 0.14f * scale, pz, 0.36f * scale, 1.32f * scale, 0.30f * scale, hornCream, true, pYawDeg, headFwd - 0.42f * scale, 0.64f * scale)

                // Thick spiked dragon tail
                for (seg in 1..5) {
                    val segFrac = seg / 5f
                    val wave = tailWag * segFrac + sin(t * 5.0f - seg * 0.85f) * 0.24f * scale
                    val segSize = (1.22f - seg * 0.15f) * scale
                    drawSphere(px, py + 1.44f * scale + breath * 0.5f + wave * 0.35f, pz, segSize * 1.38f, segSize * 1.04f, segSize * 1.04f, emberMid, true, pYawDeg, -seg * 1.18f * scale, wave)
                    drawCone(px, py + 2.14f * scale + breath * 0.5f + wave * 0.35f, pz, segSize * 0.44f, segSize * 0.68f, segSize * 0.26f, hornCream, true, pYawDeg, -seg * 1.18f * scale, wave)
                }
            }
            fruitId == "kitsune" && snap.isTransformed -> {
                val coatBright = col(Color(0xFF60A5FA))
                val coatDeep = col(Color(0xFF1E3A8A))
                val coatShadow = col(Color(0xFF090D16))
                val tailRoyal = col(Color(0xFF3B82F6))
                val tailSapphire = col(Color(0xFF1D4ED8))
                val azureTip = col(Color(0xFF93C5FD))
                val earIce = col(Color(0xFFDBEAFE))
                val eyeWhiteBlue = col(Color(0xFFE0F2FE))
                val eyeGlow = col(Color(0xFF38BDF8))

                // Striding spirit-fox legs
                drawCyl(px, py + 0.62f * scale, pz, 0.44f * scale, 1.24f * scale, 0.44f * scale, coatShadow, false, pYawDeg, swing, -0.38f * scale)
                drawCyl(px, py + 0.62f * scale, pz, 0.44f * scale, 1.24f * scale, 0.44f * scale, coatShadow, false, pYawDeg, -swing, 0.38f * scale)
                // Shaded sculpted spirit-fox body & coat
                drawSphere(px, py + 1.80f * scale + breath * 0.6f, pz, 1.32f * scale, 1.44f * scale, 1.16f * scale, coatDeep, false, pYawDeg, 0f, 0f)
                drawSphere(px, py + 2.15f * scale + breath * 0.6f, pz, 1.10f * scale, 0.72f * scale, 1.20f * scale, coatBright, true, pYawDeg, 0.08f * scale, 0f)
                drawCyl(px, py + 1.26f * scale + breath * 0.6f, pz, 1.02f * scale, 0.56f * scale, 0.94f * scale, coatShadow, false, pYawDeg, -0.05f * scale, 0f)
                // Clawed forelimbs
                drawCyl(px, py + 1.78f * scale + breath * 0.6f, pz, 0.64f * scale, 0.48f * scale, 0.46f * scale, coatBright, true, pYawDeg, -swing * 0.5f + 0.22f * scale, -0.82f * scale)
                drawCyl(px, py + 1.78f * scale + breath * 0.6f, pz, 0.64f * scale, 0.48f * scale, 0.46f * scale, coatBright, true, pYawDeg, armSwing * 0.5f + 0.32f * scale, 0.82f * scale)
                // Kitsune mask, pointed snout, tall ice-blue conical ears & glowing eyes
                drawSphere(px, py + 2.88f * scale + breath * 0.6f, pz, 0.98f * scale, 0.88f * scale, 0.92f * scale, earIce, false, pYawDeg, 0.16f * scale, 0f)
                drawSphere(px, py + 2.74f * scale + breath * 0.6f, pz, 0.82f * scale, 0.44f * scale, 0.52f * scale, coatDeep, true, pYawDeg, 0.82f * scale, 0f)
                drawSphere(px, py + 2.94f * scale + breath * 0.6f, pz, 0.18f * scale, 0.24f * scale, 0.58f * scale, eyeWhiteBlue, true, pYawDeg, 0.62f * scale, 0f)
                drawSphere(px, py + 3.06f * scale + breath * 0.6f, pz, 0.14f * scale, 0.12f * scale, 0.66f * scale, eyeGlow, true, pYawDeg, 0.60f * scale, 0f)
                drawCone(px, py + 3.64f * scale + breath * 0.6f, pz, 0.34f * scale, 0.92f * scale, 0.28f * scale, earIce, true, pYawDeg, 0.10f * scale, -0.36f * scale)
                drawCone(px, py + 3.64f * scale + breath * 0.6f, pz, 0.34f * scale, 0.92f * scale, 0.28f * scale, earIce, true, pYawDeg, 0.10f * scale, 0.36f * scale)
                // 7 layered fluffy spirit-fox tails with glowing azure tips
                for (i in -3..3) {
                    val wave = sin(t * 4.2f + i * 0.7f) * 0.34f * scale
                    val tailCol = if (i % 2 == 0) tailSapphire else tailRoyal
                    val zSpread = i * 0.48f * scale
                    val yArc = (2.15f + (3 - abs(i)) * 0.24f) * scale + breath * 0.4f
                    drawSphere(px, py + yArc + wave * 0.45f, pz, 1.98f * scale, 0.46f * scale, 0.42f * scale, tailCol, true, pYawDeg - i * 9f, -1.45f * scale, zSpread + wave * 0.8f)
                    drawSphere(px, py + yArc + 0.32f * scale + wave * 0.7f, pz, 1.22f * scale, 0.38f * scale, 0.36f * scale, azureTip, true, pYawDeg - i * 11f, -2.42f * scale, zSpread * 1.28f + wave * 1.2f)
                }
            }
            fruitId == "titan" && snap.isTransformed -> {
                val gold = col(Color(0xFFFACC15))
                val radiant = col(Color(0xFFFEF08A))
                val amber = col(Color(0xFFD97706))
                val bronze = col(Color(0xFF92400E))
                // Colossal golden Buddha legs, sculpted cel-shaded torso, shoulder pauldrons & radiant halo
                drawCyl(px, py + 0.72f * scale, pz, 0.68f * scale, 1.44f * scale, 0.68f * scale, amber, false, pYawDeg, swing, -0.44f * scale)
                drawCyl(px, py + 0.72f * scale, pz, 0.68f * scale, 1.44f * scale, 0.68f * scale, amber, false, pYawDeg, -swing, 0.44f * scale)
                drawCyl(px, py + 1.38f * scale, pz, 1.18f * scale, 0.44f * scale, 1.32f * scale, bronze, false, pYawDeg, 0f, 0f)
                drawSphere(px, py + 2.25f * scale + breath * 0.5f, pz, 1.30f * scale, 1.66f * scale, 1.78f * scale, gold, false, pYawDeg, 0f, 0f)
                drawSphere(px, py + 2.34f * scale + breath * 0.5f, pz, 0.66f * scale, 1.08f * scale, 1.18f * scale, radiant, true, pYawDeg, 0.46f * scale, 0f)
                drawSphere(px, py + 2.86f * scale + breath * 0.5f, pz, 0.74f * scale, 0.66f * scale, 0.74f * scale, amber, false, pYawDeg, 0f, -1.16f * scale)
                drawSphere(px, py + 2.86f * scale + breath * 0.5f, pz, 0.74f * scale, 0.66f * scale, 0.74f * scale, amber, false, pYawDeg, 0f, 1.16f * scale)
                drawCyl(px, py + 2.15f * scale, pz, 0.58f * scale, 1.48f * scale, 0.58f * scale, gold, false, pYawDeg, -swing * 0.5f, -1.26f * scale)
                drawCyl(px, py + 2.15f * scale, pz, 0.58f * scale, 1.48f * scale, 0.58f * scale, gold, false, pYawDeg, armSwing * 0.5f, 1.26f * scale)
                drawSphere(px, py + 3.55f * scale + breath * 0.35f, pz, 1.08f * scale, 1.10f * scale, 1.08f * scale, gold, false, pYawDeg, 0f, 0f)
                drawSphere(px, py + 4.18f * scale + breath * 0.35f, pz, 0.56f * scale, 0.48f * scale, 0.56f * scale, amber, false, pYawDeg, 0f, 0f)
                drawSphere(px, py + 3.62f * scale + breath * 0.35f, pz, 0.16f * scale, 0.20f * scale, 0.62f * scale, radiant, true, pYawDeg, 0.52f * scale, 0f)
                for (k in 0 until 8) {
                    val ha = t * 2.2f + k * (2f * PI.toFloat() / 8f)
                    val beadCol = if (k % 2 == 0) radiant else gold
                    drawSphere(
                        px,
                        py + 3.05f * scale + sin(ha) * 1.62f * scale,
                        pz,
                        0.34f * scale,
                        0.40f * scale,
                        0.40f * scale,
                        beadCol,
                        true,
                        pYawDeg,
                        -0.88f * scale,
                        cos(ha) * 1.62f * scale
                    )
                }
            }
            fruitId == "phoenix" && snap.isTransformed -> {
                val skyBlue = col(vis.glow)
                val paleCyan = col(vis.trail)
                val flameGold = col(Color(0xFFFDE047))
                val flap = sin(t * 10f) * 0.58f * scale
                val hoverY = sin(t * 5f) * 0.25f * scale
                drawCyl(px, py + 0.55f * scale + hoverY, pz, 0.38f * scale, 1.05f * scale, 0.38f * scale, flameGold, true, pYawDeg, swing * 0.6f, -0.32f * scale)
                drawCyl(px, py + 0.55f * scale + hoverY, pz, 0.38f * scale, 1.05f * scale, 0.38f * scale, flameGold, true, pYawDeg, -swing * 0.6f, 0.32f * scale)
                drawSphere(px, py + 1.85f * scale + hoverY, pz, 1.24f * scale, 1.30f * scale, 1.08f * scale, skyBlue, true, pYawDeg, 0f, 0f)
                drawSphere(px, py + 2.85f * scale + hoverY, pz, 0.88f * scale, 0.82f * scale, 0.86f * scale, paleCyan, true, pYawDeg, 0.15f * scale, 0f)
                drawCone(px, py + 2.82f * scale + hoverY, pz, 0.38f * scale, 0.68f * scale, 0.36f * scale, flameGold, true, pYawDeg, 0.76f * scale, 0f)
                drawCone(px, py + 3.55f * scale + hoverY, pz, 0.84f * scale, 0.64f * scale, 0.26f * scale, skyBlue, true, pYawDeg, -0.15f * scale, 0f)
                drawSphere(px, py + 2.45f * scale + flap + hoverY, pz, 0.28f * scale, 1.25f * scale, 2.75f * scale, paleCyan, true, pYawDeg, -0.55f * scale, -1.95f * scale)
                drawSphere(px, py + 2.45f * scale + flap + hoverY, pz, 0.28f * scale, 1.25f * scale, 2.75f * scale, paleCyan, true, pYawDeg, -0.55f * scale, 1.95f * scale)
                drawSphere(px, py + 1.75f * scale + hoverY, pz, 2.05f * scale, 0.42f * scale, 0.80f * scale, skyBlue, true, pYawDeg, -1.45f * scale, 0f)
            }
            isVenomHydra || isVenomCrawler -> {
                val farWingInner = col(Color(0xFF3B0764))
                val farWingOuter = col(Color(0xFF090D16))
                val nearWingMagenta = col(Color(0xFFC026D3))
                val nearWingViolet = col(Color(0xFF6B21A8))
                val nearWingDeep = col(Color(0xFF1E1B4B))
                val wingRibGlow = col(Color(0xFFF0ABFC))
                val acidLime = col(Color(0xFFA3E635))
                val acidNeon = col(Color(0xFFD9F99D))
                val acidBright = col(Color(0xFFBEF264))
                val magentaGlow = col(Color(0xFFE879F9))

                fun drawLocalShape(
                    lx: Float, ly: Float, lz: Float,
                    sx: Float, sy: Float, sz: Float,
                    color: Color, unlit: Boolean = false,
                    localYawDeg: Float = 0f,
                    shape: PrimShape = PrimShape.SPHERE
                ) {
                    val rad = localYawDeg * (PI.toFloat() / 180f)
                    val c = cos(rad)
                    val s = sin(rad)
                    val ox = lx * c - lz * s
                    val oz = lx * s + lz * c
                    drawShape(shape, px, ly, pz, sx, sy, sz, color, unlit, pYawDeg + localYawDeg, ox, oz)
                }

                val flapSpeed = if (isVenomCrawler) 4.6f else 5.6f
                val flapAmp = if (isVenomCrawler) 0.42f else 0.78f
                val wingBeat = sin(t * flapSpeed) * (flapAmp + surge * 0.30f) * scale
                val hover = if (isVenomCrawler) 0f else 0.22f * scale + sin(t * 3.4f) * 0.20f * scale

                if (isVenomCrawler) {
                    val moveDrive = maxOf(runFactor.coerceIn(0f, 1f), if (snap.combatState == "MOVING") 0.85f else 0.18f)
                    val stride = sin(snap.walkPhase * 4.6f) * (0.28f + moveDrive * 0.44f) * scale
                    val prowlBob = abs(sin(snap.walkPhase * 4.6f)) * moveDrive * 0.14f * scale
                    val crouchDrop = (0.14f * moveDrive + crouch * 0.15f) * scale
                    val bodyY = 1.32f * scale - crouchDrop + prowlBob + breath * 0.35f

                    val hindChitinTop = col(Color(0xFF4C1D95))
                    val hindChitinTip = col(Color(0xFF090D16))
                    val torsoDark = col(Color(0xFF1E1B4B))
                    val torsoMid = col(Color(0xFF6B21A8))
                    val torsoTrim = col(Color(0xFFC026D3))
                    val forePurple = col(Color(0xFF9333EA))
                    val headDark = col(Color(0xFF3B0764))
                    val headMid = col(Color(0xFF7E22CE))
                    val headSnoutGlow = col(Color(0xFFE879F9))

                    val shoulderBaseY = py + bodyY + 0.48f * scale
                    for (side in listOf(-1f, 1f)) {
                        drawLocalShape(0.72f * scale, shoulderBaseY, side * 0.62f * scale, 0.58f * scale, 0.48f * scale, 0.48f * scale, torsoTrim, true, side * 14f, PrimShape.SPHERE)
                        drawLocalShape(0.84f * scale, shoulderBaseY + 0.08f * scale, side * 0.84f * scale, 0.24f * scale, 0.22f * scale, 0.22f * scale, acidLime, true, side * 18f, PrimShape.SPHERE)
                        drawLocalShape(0.56f * scale, shoulderBaseY + 0.44f * scale + wingBeat * 0.55f, side * 1.44f * scale, 0.24f * scale, 1.18f * scale, 1.62f * scale, farWingInner, true, side * 16f, PrimShape.SPHERE)
                        drawLocalShape(0.18f * scale, shoulderBaseY + 0.66f * scale + wingBeat * 0.82f, side * 2.38f * scale, 0.18f * scale, 0.78f * scale, 1.38f * scale, farWingOuter, true, -side * 18f, PrimShape.SPHERE)
                        drawLocalShape(0.78f * scale, shoulderBaseY + 0.52f * scale + wingBeat * 0.65f, side * 1.38f * scale, 0.26f * scale, 1.24f * scale, 1.56f * scale, nearWingMagenta, true, side * 22f, PrimShape.SPHERE)
                        drawLocalShape(0.52f * scale, shoulderBaseY + 0.76f * scale + wingBeat * 0.94f, side * 2.26f * scale, 0.22f * scale, 0.84f * scale, 1.36f * scale, nearWingViolet, true, -side * 14f, PrimShape.SPHERE)
                        drawLocalShape(0.06f * scale, shoulderBaseY + 0.46f * scale + wingBeat * 0.62f, side * 2.86f * scale, 0.16f * scale, 0.46f * scale, 1.08f * scale, nearWingDeep, true, -side * 24f, PrimShape.SPHERE)
                        drawLocalShape(0.96f * scale, shoulderBaseY + 0.64f * scale + wingBeat * 0.52f, side * 1.14f * scale, 0.16f * scale, 0.18f * scale, 1.26f * scale, wingRibGlow, true, side * 28f, PrimShape.CYLINDER)
                        drawLocalShape(1.16f * scale, shoulderBaseY + 1.10f * scale + wingBeat * 0.88f, side * 1.80f * scale, 0.14f * scale, 0.15f * scale, 1.32f * scale, wingRibGlow, true, -side * 6f, PrimShape.CYLINDER)
                        drawLocalShape(0.64f * scale, shoulderBaseY + 1.18f * scale + wingBeat * 1.06f, side * 2.54f * scale, 0.12f * scale, 0.13f * scale, 1.18f * scale, wingRibGlow, true, -side * 22f, PrimShape.CYLINDER)
                        drawLocalShape(1.42f * scale, shoulderBaseY + 1.18f * scale + wingBeat * 0.90f, side * 1.86f * scale, 0.46f * scale, 0.18f * scale, 0.18f * scale, headSnoutGlow, true, side * 8f, PrimShape.CONE)
                    }

                    for (d in 0 until 4) {
                        val dropCycle = ((t * 2.1f + d * 0.25f) % 1f)
                        val dropY = py + (1.72f - dropCycle * 1.48f) * scale - crouchDrop * 0.4f
                        val dropZ = (if (d < 2) (if (d == 0) -1.28f else 1.28f) else (if (d == 2) -0.24f else 0.24f)) * scale
                        val dropX = (if (d < 2) 0.95f else 1.62f) * scale + sin(t * 7f + d) * 0.08f * scale
                        drawLocalShape(dropX, dropY, dropZ, 0.14f * scale, 0.20f * scale, 0.14f * scale, if (d % 2 == 0) acidLime else magentaGlow, true, shape = PrimShape.SPHERE)
                    }

                    for (side in listOf(-1f, 1f)) {
                        val legSw = side * stride
                        drawLocalShape(-0.76f * scale - legSw * 0.8f, py + 0.92f * scale - crouchDrop * 0.4f, side * 0.50f * scale, 0.44f * scale, 0.72f * scale, 0.40f * scale, hindChitinTop, false, side * 6f, PrimShape.CYLINDER)
                        drawLocalShape(-0.92f * scale - legSw, py + 0.34f * scale, side * 0.52f * scale, 0.36f * scale, 0.66f * scale, 0.34f * scale, hindChitinTip, false, shape = PrimShape.CYLINDER)
                        drawLocalShape(-0.68f * scale - legSw, py + 0.10f * scale, side * 0.52f * scale, 0.38f * scale, 0.18f * scale, 0.32f * scale, headMid, true, shape = PrimShape.SPHERE)
                    }

                    drawLocalShape(0.66f * scale, py + bodyY + 0.08f * scale, 0f, 1.18f * scale, 1.00f * scale, 1.22f * scale, torsoMid, true, shape = PrimShape.SPHERE)
                    drawLocalShape(0.88f * scale, py + bodyY + 0.16f * scale, 0f, 0.78f * scale, 0.80f * scale, 1.28f * scale, torsoTrim, true, shape = PrimShape.SPHERE)
                    drawLocalShape(-0.08f * scale, py + bodyY - 0.02f * scale, 0f, 1.28f * scale, 0.78f * scale, 0.98f * scale, headDark, false, shape = PrimShape.SPHERE)
                    drawLocalShape(-0.66f * scale, py + bodyY - 0.06f * scale, 0f, 0.90f * scale, 0.72f * scale, 0.86f * scale, torsoDark, false, shape = PrimShape.SPHERE)
                    for (side in listOf(-1f, 1f)) {
                        drawLocalShape(0.56f * scale, py + bodyY + 0.04f * scale, side * 0.61f * scale, 0.44f * scale, 0.14f * scale, 0.08f * scale, acidLime, true, side * 8f, PrimShape.SPHERE)
                        drawLocalShape(0.38f * scale, py + bodyY - 0.12f * scale, side * 0.58f * scale, 0.36f * scale, 0.12f * scale, 0.08f * scale, acidBright, true, side * 8f, PrimShape.SPHERE)
                    }

                    for (sp in 0 until 5) {
                        val spX = (0.86f - sp * 0.38f) * scale
                        val spY = py + bodyY + (0.62f - sp * 0.06f) * scale
                        val spH = (0.42f - sp * 0.045f) * scale
                        drawLocalShape(spX, spY, 0f, 0.24f * scale, spH, 0.18f * scale, acidLime, true, shape = PrimShape.CONE)
                    }

                    for (side in listOf(-1f, 1f)) {
                        val fSw = -side * stride
                        drawLocalShape(0.76f * scale + fSw * 0.85f, py + 0.98f * scale - crouchDrop * 0.45f, side * 0.58f * scale, 0.44f * scale, 0.78f * scale, 0.40f * scale, forePurple, true, -side * 6f, PrimShape.CYLINDER)
                        drawLocalShape(0.96f * scale + fSw + surge * 0.26f * scale, py + 0.36f * scale, side * 0.56f * scale, 0.36f * scale, 0.70f * scale, 0.34f * scale, torsoDark, false, shape = PrimShape.CYLINDER)
                        drawLocalShape(1.20f * scale + fSw + surge * 0.32f * scale, py + 0.10f * scale, side * 0.56f * scale, 0.38f * scale, 0.18f * scale, 0.32f * scale, headSnoutGlow, true, shape = PrimShape.SPHERE)
                    }

                    val headX = 1.38f * scale + surge * 0.38f * scale
                    val headY = py + bodyY + 0.56f * scale - crouchDrop * 0.25f + sin(t * 6.2f) * 0.06f * scale
                    val headPurple = col(Color(0xFF9333EA))
                    drawLocalShape(1.02f * scale + surge * 0.18f * scale, py + bodyY + 0.36f * scale, 0f, 0.54f * scale, 0.52f * scale, 0.56f * scale, headMid, true, shape = PrimShape.CYLINDER)
                    drawLocalShape(headX, headY, 0f, 1.16f * scale, 0.78f * scale, 0.86f * scale, headPurple, true, shape = PrimShape.SPHERE)
                    drawLocalShape(headX + 0.08f * scale, headY - 0.28f * scale, 0f, 0.98f * scale, 0.24f * scale, 0.72f * scale, headDark, false, shape = PrimShape.SPHERE)
                    for (side in listOf(-1f, 1f)) {
                        drawLocalShape(headX - 0.18f * scale, headY + 0.42f * scale, side * 0.24f * scale, 0.32f * scale, 0.42f * scale, 0.24f * scale, magentaGlow, true, shape = PrimShape.CONE)
                    }
                    drawLocalShape(headX + 0.46f * scale, headY + 0.10f * scale, 0f, 0.20f * scale, 0.20f * scale, 0.72f * scale, acidBright, true, shape = PrimShape.SPHERE)
                } else {
                    val wingY = 2.26f * scale + hover
                    for (side in listOf(-1f, 1f)) {
                        drawLocalShape(-0.62f * scale, py + wingY + wingBeat * 0.55f, side * 1.56f * scale, 0.26f * scale, 1.42f * scale, 2.04f * scale, farWingInner, true, -side * 12f, PrimShape.SPHERE)
                        drawLocalShape(-1.12f * scale, py + wingY + 0.54f * scale + wingBeat * 0.82f, side * 2.42f * scale, 0.20f * scale, 0.86f * scale, 1.52f * scale, farWingOuter, true, -side * 20f, PrimShape.SPHERE)
                        drawLocalShape(-0.52f * scale, py + wingY + 0.04f * scale + wingBeat * 0.72f, side * 1.62f * scale, 0.26f * scale, 1.44f * scale, 2.08f * scale, nearWingMagenta, true, -side * 10f, PrimShape.SPHERE)
                        drawLocalShape(-0.98f * scale, py + wingY + 0.56f * scale + wingBeat, side * 2.46f * scale, 0.22f * scale, 0.88f * scale, 1.54f * scale, nearWingViolet, true, -side * 18f, PrimShape.SPHERE)
                        drawLocalShape(-0.84f * scale, py + wingY + 0.18f * scale + wingBeat * 0.48f, side * 2.94f * scale, 0.18f * scale, 0.42f * scale, 1.18f * scale, nearWingDeep, true, -side * 8f, PrimShape.SPHERE)
                        drawLocalShape(-0.56f * scale, py + wingY + 0.54f * scale + wingBeat * 0.82f, side * 1.76f * scale, 0.12f * scale, 0.15f * scale, 2.02f * scale, wingRibGlow, true, -side * 12f, PrimShape.CYLINDER)
                        drawLocalShape(-0.46f * scale, py + wingY + 0.14f * scale + wingBeat * 0.52f, side * 1.52f * scale, 0.12f * scale, 0.13f * scale, 1.62f * scale, wingRibGlow, true, -side * 4f, PrimShape.CYLINDER)
                    }

                    val neckLeft = col(Color(0xFF4C1D95))
                    val neckMid = col(Color(0xFF7E22CE))
                    val neckRight = col(Color(0xFF581C87))
                    val headPurple = col(Color(0xFF9333EA))

                    for (d in 0 until 4) {
                        val dropCycle = ((t * 1.9f + d * 0.25f) % 1f)
                        val dropY = py + (2.45f - dropCycle * 2.05f) * scale + hover
                        val dropZ = ((d - 1.5f) * 0.56f + sin(t * 7f + d) * 0.14f) * scale
                        val dropX = -0.40f * scale + d * 0.26f * scale
                        val dropColor = if (d % 2 == 0) acidLime else magentaGlow
                        drawSphere(px, dropY, pz, 0.18f * scale, 0.24f * scale, 0.18f * scale, dropColor, true, pYawDeg, dropX, dropZ)
                    }

                    drawCyl(px, py + 0.58f * scale + hover * 0.5f, pz, 0.54f * scale, 1.16f * scale, 0.54f * scale, nearWingDeep, false, pYawDeg, swing, -0.34f * scale)
                    drawCyl(px, py + 0.58f * scale + hover * 0.5f, pz, 0.54f * scale, 1.16f * scale, 0.54f * scale, nearWingDeep, false, pYawDeg, -swing, 0.34f * scale)
                    drawSphere(px, py + 1.62f * scale + hover, pz, 1.32f * scale, 1.22f * scale, 1.48f * scale, neckLeft, false, pYawDeg, 0f, 0f)
                    drawSphere(px, py + 1.72f * scale + hover, pz, 0.68f * scale, 0.90f * scale, 1.06f * scale, nearWingMagenta, true, pYawDeg, 0.48f * scale, 0f)

                    val heads = listOf(
                        Triple(-1.12f, 3.04f, -18f) to Pair(neckLeft, 0.0f),
                        Triple(0.0f, 3.82f, 4f) to Pair(neckMid, 1.4f),
                        Triple(1.18f, 2.90f, 22f) to Pair(neckRight, 2.8f)
                    )
                    heads.forEach { (pose, meta) ->
                        val (zOff, hTop, yawOff) = pose
                        val (nCol, phase) = meta
                        val sway = sin(t * 5.2f + phase) * 0.28f * scale + surge * 0.16f * scale
                        val neckZ = zOff * scale + sway
                        val midY = (1.62f + hTop) * 0.5f * scale + hover
                        val fwdSurge = surge * 0.36f * scale
                        drawCyl(px, py + midY - 0.14f * scale, pz, 0.42f * scale, (hTop - 1.52f) * 0.56f * scale, 0.42f * scale, nCol, true, pYawDeg + yawOff * 0.5f, 0.10f * scale, neckZ * 0.6f)
                        drawCyl(px, py + (hTop - 0.32f) * scale + hover + sway * 0.35f, pz, 0.38f * scale, 0.72f * scale, 0.38f * scale, nCol, true, pYawDeg + yawOff, 0.28f * scale + fwdSurge * 0.5f, neckZ)
                        drawSphere(px, py + hTop * scale + hover + sway * 0.45f, pz, 1.08f * scale, 0.72f * scale, 0.78f * scale, headPurple, true, pYawDeg + yawOff, 0.56f * scale + fwdSurge, neckZ)
                        drawCone(px, py + (hTop + 0.38f) * scale + hover + sway * 0.45f, pz, 0.30f * scale, 0.42f * scale, 0.22f * scale, magentaGlow, true, pYawDeg + yawOff, 0.38f * scale + fwdSurge, neckZ - 0.22f * scale)
                        drawCone(px, py + (hTop + 0.38f) * scale + hover + sway * 0.45f, pz, 0.30f * scale, 0.42f * scale, 0.22f * scale, magentaGlow, true, pYawDeg + yawOff, 0.38f * scale + fwdSurge, neckZ + 0.22f * scale)
                        drawSphere(px, py + (hTop + 0.08f) * scale + hover + sway * 0.45f, pz, 0.18f * scale, 0.18f * scale, 0.64f * scale, acidBright, true, pYawDeg + yawOff, 0.92f * scale + fwdSurge, neckZ)
                    }
                }
            }
            fruitId == "gas" && snap.isTransformed -> {
                val gasGlow = col(vis.glow)
                val darkArmor = col(Color(0xFF134E4A))
                val brightVapor = col(vis.trail)
                drawCyl(px, py + 0.65f * scale, pz, 0.56f * scale, 1.30f * scale, 0.56f * scale, darkArmor, false, pYawDeg, swing, -0.34f * scale)
                drawCyl(px, py + 0.65f * scale, pz, 0.56f * scale, 1.30f * scale, 0.56f * scale, darkArmor, false, pYawDeg, -swing, 0.34f * scale)
                drawSphere(px, py + 1.95f * scale, pz, 1.15f * scale, 1.50f * scale, 1.50f * scale, gasGlow, true, pYawDeg, 0f, 0f)
                drawCyl(px, py + 1.92f * scale, pz, 0.54f * scale, 1.25f * scale, 0.54f * scale, darkArmor, false, pYawDeg, -swing * 0.5f, -1.02f * scale)
                drawCyl(px, py + 1.92f * scale, pz, 0.54f * scale, 1.25f * scale, 0.54f * scale, darkArmor, false, pYawDeg, armSwing * 0.5f, 1.02f * scale)
                drawSphere(px, py + 3.05f * scale, pz, 0.98f * scale, 0.98f * scale, 0.98f * scale, darkArmor, false, pYawDeg, 0f, 0f)
                drawSphere(px, py + 3.12f * scale, pz, 0.18f * scale, 0.22f * scale, 0.64f * scale, brightVapor, true, pYawDeg, 0.50f * scale, 0f)
                drawCone(px, py + 3.72f * scale, pz, 0.28f * scale, 0.78f * scale, 0.28f * scale, brightVapor, true, pYawDeg, 0.1f * scale, -0.42f * scale)
                drawCone(px, py + 3.72f * scale, pz, 0.28f * scale, 0.78f * scale, 0.28f * scale, brightVapor, true, pYawDeg, 0.1f * scale, 0.42f * scale)
                for (k in 0 until 4) {
                    val ga = t * 4.2f + k * (PI.toFloat() / 2f)
                    drawSphere(px + cos(ga) * 1.8f * scale, py + 2.1f * scale + sin(t * 6f + k) * 0.25f, pz + sin(ga) * 1.8f * scale, 0.68f * scale, 0.68f * scale, 0.68f * scale, gasGlow, true, t * 90f, 0f, 0f)
                }
            }
            fruitId == "yeti" && snap.isTransformed -> {
                val snowWhite = col(Color(0xFFF0F9FF))
                val frostBlue = col(Color(0xFF7DD3FC))
                drawCyl(px, py + 0.65f * scale, pz, 0.62f * scale, 1.30f * scale, 0.62f * scale, frostBlue, false, pYawDeg, swing, -0.40f * scale)
                drawCyl(px, py + 0.65f * scale, pz, 0.62f * scale, 1.30f * scale, 0.62f * scale, frostBlue, false, pYawDeg, -swing, 0.40f * scale)
                drawSphere(px, py + 1.98f * scale, pz, 1.34f * scale, 1.56f * scale, 1.92f * scale, snowWhite, false, pYawDeg, 0f, 0f)
                drawSphere(px, py + 2.55f * scale, pz, 1.24f * scale, 0.96f * scale, 2.52f * scale, frostBlue, true, pYawDeg, 0f, 0f)
                drawCyl(px, py + 1.85f * scale, pz, 0.64f * scale, 1.38f * scale, 0.64f * scale, snowWhite, false, pYawDeg, -swing * 0.5f, -1.25f * scale)
                drawCyl(px, py + 1.85f * scale, pz, 0.64f * scale, 1.38f * scale, 0.64f * scale, snowWhite, false, pYawDeg, armSwing * 0.5f, 1.25f * scale)
                drawSphere(px, py + 3.15f * scale, pz, 1.06f * scale, 0.98f * scale, 1.06f * scale, snowWhite, false, pYawDeg, 0.1f * scale, 0f)
                drawSphere(px, py + 3.20f * scale, pz, 0.16f * scale, 0.18f * scale, 0.58f * scale, col(Color(0xFF00F5FF)), true, pYawDeg, 0.60f * scale, 0f)
                drawCone(px, py + 3.82f * scale, pz, 0.34f * scale, 0.82f * scale, 0.32f * scale, frostBlue, true, pYawDeg, 0.2f * scale, -0.45f * scale)
                drawCone(px, py + 3.82f * scale, pz, 0.34f * scale, 0.82f * scale, 0.32f * scale, frostBlue, true, pYawDeg, 0.2f * scale, 0.45f * scale)
            }
            fruitId == "rubber" && snap.isTransformed -> {
                val gearSkin = col(Color(0xFFFB7185))
                val hakiBlack = col(Color(0xFF111827))
                drawCyl(px, py + 0.58f * scale, pz, 0.48f * scale, 1.16f * scale, 0.48f * scale, col(Color(0xFF1E3A8A)), false, pYawDeg, swing, -0.28f * scale)
                drawCyl(px, py + 0.58f * scale, pz, 0.48f * scale, 1.16f * scale, 0.48f * scale, col(Color(0xFF1E3A8A)), false, pYawDeg, -swing, 0.28f * scale)
                drawSphere(px, py + 1.78f * scale, pz, 0.94f * scale, 1.32f * scale, 1.34f * scale, col(Color(0xFFDC2626)), true, pYawDeg, 0f, 0f)
                drawCyl(px, py + 1.76f * scale, pz, 0.48f * scale, 1.18f * scale, 0.48f * scale, hakiBlack, true, pYawDeg, -swing * 0.5f, -0.90f * scale)
                drawCyl(px, py + 1.76f * scale, pz, 0.48f * scale, 1.18f * scale, 0.48f * scale, hakiBlack, true, pYawDeg, armSwing * 0.5f, 0.90f * scale)
                drawSphere(px, py + 2.88f * scale, pz, 0.94f * scale, 0.94f * scale, 0.94f * scale, gearSkin, true, pYawDeg, 0f, 0f)
                drawSphere(px, py + 2.94f * scale, pz, 0.16f * scale, 0.18f * scale, 0.54f * scale, col(Color.White), true, pYawDeg, 0.48f * scale, 0f)
                for (sIdx in 0 until 4) {
                    val phase = ((t * 1.8f + sIdx * 0.25f) % 1f)
                    val a = sIdx * (PI.toFloat() / 2f) + t * 2f
                    drawSphere(
                        px + cos(a) * 1.25f * scale,
                        py + 0.8f + phase * 3.6f * scale,
                        pz + sin(a) * 1.25f * scale,
                        0.48f * (1f - phase * 0.4f),
                        0.48f * (1f - phase * 0.4f),
                        0.48f * (1f - phase * 0.4f),
                        col(Color.White),
                        true,
                        0f,
                        0f,
                        0f
                    )
                }
            }
            fruitId == "leopard" && snap.isTransformed -> {
                val gold = col(Color(0xFFFACC15))
                val radiant = col(Color(0xFFFEF08A))
                val amber = col(Color(0xFFD97706))
                val stripeDark = col(Color(0xFF451A03))
                // Powerful feline hind legs & crouching muscular torso
                drawCyl(px, py + 0.64f * scale, pz, 0.54f * scale, 1.28f * scale, 0.54f * scale, amber, false, pYawDeg, swing, -0.40f * scale)
                drawCyl(px, py + 0.64f * scale, pz, 0.54f * scale, 1.28f * scale, 0.54f * scale, amber, false, pYawDeg, -swing, 0.40f * scale)
                drawSphere(px, py + 1.82f * scale + breath * 0.5f, pz, 1.22f * scale, 1.48f * scale, 1.54f * scale, gold, false, pYawDeg, 0f, 0f)
                drawSphere(px, py + 1.88f * scale + breath * 0.5f, pz, 0.62f * scale, 1.02f * scale, 1.08f * scale, radiant, true, pYawDeg, 0.38f * scale, 0f)
                // Dark celestial tiger stripes across back and flanks
                for (s in -2..2) {
                    drawSphere(px, py + (1.5f + abs(s) * 0.22f) * scale, pz, 1.32f * scale, 0.22f * scale, 1.25f * scale, stripeDark, true, pYawDeg, s * 0.32f * scale, 0f)
                }
                // Powerful pouncing forelimbs
                drawCyl(px, py + 1.62f * scale + breath * 0.5f, pz, 0.52f * scale, 1.05f * scale, 0.52f * scale, amber, true, pYawDeg, -swing * 0.5f + 0.28f * scale, -0.92f * scale)
                drawCyl(px, py + 1.62f * scale + breath * 0.5f, pz, 0.52f * scale, 1.05f * scale, 0.52f * scale, amber, true, pYawDeg, armSwing * 0.5f + 0.32f * scale, 0.92f * scale)
                // Ferocious tiger head with amber ears and glowing eyes
                drawSphere(px, py + 2.82f * scale + breath * 0.3f, pz, 1.06f * scale, 0.94f * scale, 1.02f * scale, gold, false, pYawDeg, 0.48f * scale, 0f)
                drawSphere(px, py + 2.88f * scale + breath * 0.3f, pz, 0.18f * scale, 0.22f * scale, 0.56f * scale, radiant, true, pYawDeg, 0.72f * scale, 0f)
                drawCone(px, py + 3.42f * scale + breath * 0.3f, pz, 0.32f * scale, 0.75f * scale, 0.28f * scale, amber, true, pYawDeg, 0.22f * scale, -0.42f * scale)
                drawCone(px, py + 3.42f * scale + breath * 0.3f, pz, 0.32f * scale, 0.75f * scale, 0.28f * scale, amber, true, pYawDeg, 0.22f * scale, 0.42f * scale)
                // Flowing golden celestial tail with striped tip
                val tailWag = sin(t * 5.2f) * 0.48f * scale
                for (seg in 1..4) {
                    val frac = seg / 4f
                    val wave = tailWag * frac + sin(t * 5.2f - seg * 0.9f) * 0.16f * scale
                    val sz = (0.95f - seg * 0.15f) * scale
                    drawSphere(px, py + 1.22f * scale + wave * 0.3f, pz, sz * 1.25f, sz, sz, if (seg % 2 == 0) stripeDark else gold, true, pYawDeg, -seg * 0.88f * scale, wave)
                }
                // Orbiting golden aura beads
                for (k in 0 until 6) {
                    val ha = t * 3.2f + k * (2f * PI.toFloat() / 6f)
                    drawSphere(
                        px,
                        py + 2.45f * scale + sin(ha) * 1.35f * scale,
                        pz,
                        0.28f * scale,
                        0.32f * scale,
                        0.32f * scale,
                        radiant,
                        true,
                        pYawDeg,
                        -0.75f * scale,
                        cos(ha) * 1.35f * scale
                    )
                }
            }
            snap.isTransformed -> {
                val mainCol = col(vis.glow)
                val accentCol = col(vis.trail)
                val darkCol = col(Color(0xFF1E293B))
                drawCyl(px, py + 0.60f * scale, pz, 0.50f * scale, 1.20f * scale, 0.50f * scale, darkCol, false, pYawDeg, swing, -0.30f * scale)
                drawCyl(px, py + 0.60f * scale, pz, 0.50f * scale, 1.20f * scale, 0.50f * scale, darkCol, false, pYawDeg, -swing, 0.30f * scale)
                drawSphere(px, py + 1.82f * scale, pz, 1.00f * scale, 1.38f * scale, 1.42f * scale, mainCol, true, pYawDeg, 0f, 0f)
                drawCyl(px, py + 1.78f * scale, pz, 0.48f * scale, 1.18f * scale, 0.48f * scale, accentCol, true, pYawDeg, -swing * 0.5f, -0.94f * scale)
                drawCyl(px, py + 1.78f * scale, pz, 0.48f * scale, 1.18f * scale, 0.48f * scale, accentCol, true, pYawDeg, armSwing * 0.5f, 0.94f * scale)
                drawSphere(px, py + 2.92f * scale, pz, 0.98f * scale, 0.96f * scale, 0.98f * scale, mainCol, true, pYawDeg, 0.1f * scale, 0f)
                drawSphere(px, py + 2.98f * scale, pz, 0.18f * scale, 0.20f * scale, 0.58f * scale, col(Color.White), true, pYawDeg, 0.58f * scale, 0f)
                drawCone(px, py + 3.55f * scale, pz, 0.28f * scale, 0.66f * scale, 0.26f * scale, accentCol, true, pYawDeg, 0.08f * scale, -0.36f * scale)
                drawCone(px, py + 3.55f * scale, pz, 0.28f * scale, 0.66f * scale, 0.26f * scale, accentCol, true, pYawDeg, 0.08f * scale, 0.36f * scale)
                if (fruitId == "leopard" || fruitId == "trex" || fruitId == "mammoth") {
                    val wave = sin(t * 7f) * 0.38f * scale
                    drawSphere(px, py + 1.35f * scale, pz, 1.92f * scale, 0.42f * scale, 0.42f * scale, accentCol, true, pYawDeg, -1.25f * scale, wave)
                } else {
                    for (k in 0 until 3) {
                        val a = t * 3.6f + k * (2f * PI.toFloat() / 3f)
                        drawSphere(px + cos(a) * 1.65f * scale, py + 2.2f * scale, pz + sin(a) * 1.65f * scale, 0.54f * scale, 0.95f * scale, 0.54f * scale, mainCol, true, t * 120f, 0f, 0f)
                    }
                }
            }
        }
    }
}
