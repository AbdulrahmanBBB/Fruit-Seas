package com.example.ui

import androidx.compose.ui.graphics.Color
import com.example.game.FruitSkillVfx
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

typealias VfxBoxFn = (
    x: Float, y: Float, z: Float,
    sx: Float, sy: Float, sz: Float,
    color: Color, unlit: Boolean, yawDeg: Float, rotX: Float, rotZ: Float
) -> Unit

typealias VfxQuadFn = (
    x: Float, y: Float, z: Float,
    sx: Float, sz: Float,
    color: Color, unlit: Boolean, yawDeg: Float
) -> Unit

/**
 * Renders distinct per-fruit 3D OpenGL VFX matching the 40-fruit skill animation keys.
 * Call inside the translucent pass of Game3DRenderer (with GL_BLEND enabled and depthMask false).
 */
object FruitSkillVfxRenderer {

    fun drawAll(
        vfxList: List<FruitSkillVfx>,
        worldScale: Float,
        bindCube: () -> Unit,
        bindQuad: () -> Unit,
        drawBox: VfxBoxFn,
        drawQuad: VfxQuadFn
    ) {
        if (vfxList.isEmpty()) return

        // Ground rings / flat streaks pass
        bindQuad()
        for (v in vfxList) {
            val p = (1f - (v.life / v.maxLife)).coerceIn(0f, 1f)
            val inv = (1f - p).coerceIn(0f, 1f)
            val ox = v.x * worldScale
            val oz = v.y * worldScale
            val dx = cos(v.angle)
            val dz = sin(v.angle)
            val yawDeg = -v.angle * 180f / PI.toFloat()

            when (v.type) {
                "tornado_funnel", "fog_vortex" -> {
                    val cx = ox + dx * 4.8f
                    val cz = oz + dz * 4.8f
                    val r = 2.6f + p * 5.0f
                    drawQuad(cx, 1.62f, cz, r, r, v.color.copy(alpha = inv * 0.48f), true, p * 360f)
                }
                "black_hole", "void_spiral", "rift_ring" -> {
                    val cx = ox + dx * 6.0f
                    val cz = oz + dz * 6.0f
                    val outer = 3.2f + p * 6.6f
                    drawQuad(cx, 1.65f, cz, outer, outer, v.color.copy(alpha = inv * 0.55f), true, p * 420f)
                    drawQuad(cx, 1.68f, cz, outer * 0.55f, outer * 0.55f, Color(0xFF090D16).copy(alpha = inv * 0.85f), true, 0f)
                }
                "quake_shatter", "tsunami_wall", "crater_slam" -> {
                    val cx = ox + dx * 2.2f
                    val cz = oz + dz * 2.2f
                    val d = 2.5f + p * 14.0f
                    drawQuad(cx, 1.64f, cz, d, d, v.color.copy(alpha = inv * 0.62f), true, yawDeg)
                    drawQuad(cx, 1.68f, cz, d * 0.72f, d * 0.72f, Color.White.copy(alpha = inv * 0.36f), true, yawDeg)
                }
                "nuke_dome", "star_burst", "frost_nova", "sun_meteor" -> {
                    val d = 3.0f + p * 15.0f
                    drawQuad(ox, 1.64f, oz, d, d, v.color.copy(alpha = inv * 0.52f), true, p * 180f)
                }
                "divine_nova", "divine_judgment", "divine_cataclysm" -> {
                    val mult = if (v.type == "divine_cataclysm") 1.38f else 1.12f
                    val d = (4.2f + p * 23.0f) * mult
                    drawQuad(ox, 1.63f, oz, d, d, Color(0xFFFACC15).copy(alpha = inv * 0.54f), true, p * 160f)
                    drawQuad(ox, 1.66f, oz, d * 0.72f, d * 0.72f, Color(0xFFFFFBEB).copy(alpha = inv * 0.48f), true, -p * 220f)
                }
                "cross_slash", "blade_orbit", "steel_flurry", "sand_crescent", "west_wing_slash" -> {
                    val sx = (if (v.type == "west_wing_slash") 9.2f else 7.2f) * (0.8f + p * 0.6f)
                    val sz = (if (v.type == "west_wing_slash") 1.55f else 1.25f) * inv.coerceAtLeast(0.2f)
                    val cx = ox + dx * 4.2f
                    val cz = oz + dz * 4.2f
                    drawQuad(cx, 2.5f, cz, sx, sz, v.color.copy(alpha = inv * 0.85f), true, yawDeg + 34f)
                    drawQuad(cx, 2.55f, cz, sx, sz, Color(0xFFFACC15).copy(alpha = inv * 0.78f), true, yawDeg - 34f)
                }
                "west_maw_crush" -> {
                    val cx = ox + dx * 4.5f
                    val cz = oz + dz * 4.5f
                    val d = 3.2f + p * 11.5f
                    drawQuad(cx, 1.63f, cz, d, d, Color(0xFFDC2626).copy(alpha = inv * 0.56f), true, yawDeg)
                    drawQuad(cx, 1.66f, cz, d * 0.64f, d * 0.64f, Color(0xFFFACC15).copy(alpha = inv * 0.65f), true, p * 120f)
                }
                "west_hellfire" -> {
                    val cx = ox + dx * 5.2f
                    val cz = oz + dz * 5.2f
                    val d = 4.0f + p * 18.5f
                    drawQuad(cx, 1.63f, cz, d, d, Color(0xFFEA580C).copy(alpha = inv * 0.56f), true, p * 140f)
                    drawQuad(cx, 1.66f, cz, d * 0.68f, d * 0.68f, Color(0xFFDC2626).copy(alpha = inv * 0.52f), true, -p * 180f)
                }
                "heart_aura", "heal_aura", "steam_aura", "prism_shield", "beast_toggle", "venom_transform" -> {
                    val d = 2.8f + p * 8.5f
                    drawQuad(ox, 1.64f, oz, d, d, v.color.copy(alpha = inv * 0.58f), true, p * 220f)
                }
                "mine_field", "chain_blast", "web_cage" -> {
                    val cx = ox + dx * 3.5f
                    val cz = oz + dz * 3.5f
                    val d = 3.2f + p * 10.5f
                    drawQuad(cx, 1.64f, cz, d, d, v.color.copy(alpha = inv * 0.50f), true, yawDeg + p * 90f)
                }
                else -> {
                    val dist = p * 8.2f
                    val cx = ox + dx * dist
                    val cz = oz + dz * dist
                    val d = 1.8f + p * 3.4f
                    drawQuad(cx, 1.64f, cz, d, d, v.color.copy(alpha = inv * 0.50f), true, yawDeg)
                }
            }
        }

        // 3D volumetric cubes / beams / pillars / spirals pass
        bindCube()
        for (v in vfxList) {
            val p = (1f - (v.life / v.maxLife)).coerceIn(0f, 1f)
            val inv = (1f - p).coerceIn(0f, 1f)
            val ox = v.x * worldScale
            val oz = v.y * worldScale
            val dx = cos(v.angle)
            val dz = sin(v.angle)
            val pxPerp = -dz
            val pzPerp = dx
            val yawDeg = -v.angle * 180f / PI.toFloat()

            when (v.type) {
                "laser_beam", "prism_lance" -> {
                    val beamLen = 19.0f
                    val thick = (1.35f * inv).coerceAtLeast(0.25f)
                    val cx = ox + dx * (beamLen * 0.5f)
                    val cz = oz + dz * (beamLen * 0.5f)
                    drawBox(cx, 3.0f, cz, beamLen, thick, thick, v.color.copy(alpha = inv * 0.85f), true, yawDeg, 0f, 0f)
                    drawBox(cx, 3.0f, cz, beamLen, thick * 0.45f, thick * 0.45f, Color.White.copy(alpha = inv * 0.92f), true, yawDeg, 0f, 0f)
                }
                "tornado_funnel", "fog_vortex" -> {
                    val cx = ox + dx * 4.8f
                    val cz = oz + dz * 4.8f
                    for (i in 0 until 6) {
                        val h = 1.8f + i * 1.35f
                        val ringR = 0.8f + i * 0.48f + p * 0.9f
                        val ang = p * 12f + i * 1.15f
                        val rx = cx + cos(ang) * ringR
                        val rz = cz + sin(ang) * ringR
                        drawBox(rx, h, rz, ringR * 1.15f, 0.36f, 0.48f, v.color.copy(alpha = inv * 0.78f), true, -ang * 57.3f, 0f, 0f)
                        val rx2 = cx - cos(ang) * ringR
                        val rz2 = cz - sin(ang) * ringR
                        drawBox(rx2, h, rz2, ringR * 1.15f, 0.36f, 0.48f, v.color.copy(alpha = inv * 0.65f), true, -ang * 57.3f, 0f, 0f)
                    }
                }
                "fire_column", "sky_lasers", "lightning_bolt", "bolt_storm" -> {
                    for (i in 0 until 3) {
                        val dist = 4.2f + i * 3.8f
                        val lx = ox + dx * dist + pxPerp * ((i - 1) * 1.4f)
                        val lz = oz + dz * dist + pzPerp * ((i - 1) * 1.4f)
                        val w = (1.55f * inv).coerceAtLeast(0.28f)
                        val h = 16.0f
                        drawBox(lx, h * 0.5f + 1.2f, lz, w, h, w, v.color.copy(alpha = inv * 0.82f), true, yawDeg + p * 90f, 0f, 0f)
                        drawBox(lx, h * 0.5f + 1.2f, lz, w * 0.45f, h, w * 0.45f, Color.White.copy(alpha = inv * 0.88f), true, yawDeg, 0f, 0f)
                    }
                }
                "black_hole", "void_spiral" -> {
                    val cx = ox + dx * 6.0f
                    val cz = oz + dz * 6.0f
                    val coreR = 1.2f + p * 2.2f
                    drawBox(cx, 3.2f, cz, coreR, coreR, coreR, Color(0xFF090D16).copy(alpha = inv * 0.92f), true, p * 240f, p * 120f, 0f)
                    for (k in 0 until 4) {
                        val a = p * 9f + k * (PI.toFloat() / 2f)
                        val orbit = coreR + 0.8f + p * 1.5f
                        drawBox(
                            cx + cos(a) * orbit, 3.2f + sin(a * 2f) * 0.6f, cz + sin(a) * orbit,
                            0.75f, 0.75f, 1.35f, v.color.copy(alpha = inv * 0.80f), true, -a * 57.3f, 0f, 0f
                        )
                    }
                }
                "tiger_slash" -> {
                    val cx = ox + dx * 4.5f
                    val cz = oz + dz * 4.5f
                    val len = 7.5f * (0.8f + p * 0.5f)
                    drawBox(cx, 3.0f, cz, len, 0.5f, 1.4f, Color(0xFFFACC15).copy(alpha = inv * 0.88f), true, yawDeg + 25f, 0f, 15f)
                    drawBox(cx, 3.0f, cz, len * 0.8f, 0.3f, 0.9f, Color.White.copy(alpha = inv * 0.92f), true, yawDeg - 25f, 0f, -15f)
                }
                "tiger_pounce" -> {
                    val travel = p * 11.0f
                    val px2 = ox + dx * travel
                    val pz2 = oz + dz * travel
                    drawBox(px2, 2.8f, pz2, 4.2f, 1.2f, 2.8f, Color(0xFFFBBF24).copy(alpha = inv * 0.75f), true, yawDeg, 0f, 0f)
                    drawBox(px2, 2.8f, pz2, 2.4f, 0.8f, 1.8f, Color.White.copy(alpha = inv * 0.85f), true, yawDeg, 0f, 45f)
                }
                "tiger_roar" -> {
                    val d = 2.4f + p * 12.5f
                    drawBox(ox, 2.2f + d * 0.3f, oz, d, d * 0.65f, d, Color(0xFFFEF08A).copy(alpha = inv * 0.52f), true, p * 180f, 0f, 0f)
                    drawBox(ox, 2.2f + d * 0.25f, oz, d * 0.6f, d * 0.6f, d * 0.6f, Color(0xFFF59E0B).copy(alpha = inv * 0.65f), true, -p * 180f, 0f, 0f)
                }
                "cross_slash", "blade_orbit", "steel_flurry" -> {
                    val cx = ox + dx * 4.2f
                    val cz = oz + dz * 4.2f
                    val len = 6.2f * (0.7f + p * 0.5f)
                    val thick = (0.42f * inv).coerceAtLeast(0.14f)
                    drawBox(cx, 3.2f, cz, len, thick, thick, v.color.copy(alpha = inv * 0.88f), true, yawDeg + 42f, 0f, 22f)
                    drawBox(cx, 3.2f, cz, len, thick, thick, v.color.copy(alpha = inv * 0.88f), true, yawDeg - 42f, 0f, -22f)
                    drawBox(cx, 3.2f, cz, len * 0.85f, thick * 0.5f, thick * 0.5f, Color.White.copy(alpha = inv * 0.9f), true, yawDeg, 0f, 0f)
                }
                "spike_erupt", "glacier_wave", "thorn_nova", "dune_drop" -> {
                    for (i in 0 until 4) {
                        val dist = 2.6f + i * 2.5f
                        val sx = ox + dx * dist
                        val sz = oz + dz * dist
                        val h = ((2.4f + i * 0.95f) * inv).coerceAtLeast(0.3f)
                        val w = (0.95f * inv).coerceAtLeast(0.22f)
                        drawBox(sx, 1.5f + h * 0.5f, sz, w, h, w, v.color.copy(alpha = inv * 0.86f), true, yawDeg + i * 18f, 0f, 0f)
                    }
                }
                "heart_arrow", "heart_aura" -> {
                    val travel = p * 9.0f
                    val hx = ox + dx * travel
                    val hz = oz + dz * travel
                    val hy = 3.2f + sin(p * PI.toFloat()) * 0.9f
                    val sc = 0.72f + (1f - inv) * 0.35f
                    drawBox(hx + pxPerp * 0.42f, hy + 0.32f, hz + pzPerp * 0.42f, sc, sc, sc, v.color.copy(alpha = inv * 0.9f), true, yawDeg, 0f, 0f)
                    drawBox(hx - pxPerp * 0.42f, hy + 0.32f, hz - pzPerp * 0.42f, sc, sc, sc, v.color.copy(alpha = inv * 0.9f), true, yawDeg, 0f, 0f)
                    drawBox(hx, hy - 0.25f, hz, sc * 0.88f, sc * 0.88f, sc * 0.88f, Color.White.copy(alpha = inv * 0.82f), true, yawDeg, 0f, 45f)
                }
                "music_notes" -> {
                    for (i in 0 until 3) {
                        val travel = 1.8f + p * 8.5f + i * 1.4f
                        val mx = ox + dx * travel + pxPerp * ((i - 1) * 1.1f)
                        val mz = oz + dz * travel + pzPerp * ((i - 1) * 1.1f)
                        val my = 3.0f + sin(p * 12f + i * 1.6f) * 0.85f
                        drawBox(mx, my, mz, 0.55f, 0.55f, 0.55f, v.color.copy(alpha = inv * 0.9f), true, yawDeg, 0f, 0f)
                        drawBox(mx, my + 0.55f, mz, 0.18f, 0.85f, 0.18f, Color.White.copy(alpha = inv * 0.85f), true, yawDeg, 0f, 0f)
                    }
                }
                "nuke_dome", "star_burst", "frost_nova", "sun_meteor" -> {
                    val d = 1.8f + p * 7.5f
                    drawBox(ox, 1.8f + d * 0.35f, oz, d, d * 0.72f, d, v.color.copy(alpha = inv * 0.44f), true, p * 140f, 0f, 0f)
                    drawBox(ox, 1.8f + d * 0.28f, oz, d * 0.55f, d * 0.55f, d * 0.55f, Color.White.copy(alpha = inv * 0.55f), true, -p * 140f, 0f, 0f)
                }
                "divine_nova" -> {
                    val d = 2.6f + p * 13.5f
                    drawBox(ox, 1.8f + d * 0.28f, oz, d, d * 0.56f, d, Color(0xFFFACC15).copy(alpha = inv * 0.42f), true, p * 150f, 0f, 0f)
                    drawBox(ox, 1.8f + d * 0.24f, oz, d * 0.62f, d * 0.62f, d * 0.62f, Color.White.copy(alpha = inv * 0.58f), true, -p * 150f, 0f, 0f)
                }
                "divine_judgment" -> {
                    for (i in 0 until 6) {
                        val ang = i * (PI.toFloat() / 3f) + p * 1.4f
                        val dist = 3.8f + (i % 2) * 4.4f
                        val lx = ox + cos(ang) * dist
                        val lz = oz + sin(ang) * dist
                        val w = (2.1f * inv).coerceAtLeast(0.35f)
                        val h = 21.0f
                        drawBox(lx, h * 0.5f + 1.2f, lz, w, h, w, Color(0xFFFACC15).copy(alpha = inv * 0.80f), true, -ang * 57.3f, 0f, 0f)
                        drawBox(lx, h * 0.5f + 1.2f, lz, w * 0.48f, h, w * 0.48f, Color.White.copy(alpha = inv * 0.90f), true, 0f, 0f, 0f)
                    }
                }
                "divine_cataclysm" -> {
                    val cx = ox + dx * 3.4f
                    val cz = oz + dz * 3.4f
                    val dome = 3.4f + p * 16.5f
                    drawBox(cx, 1.8f + dome * 0.30f, cz, dome, dome * 0.68f, dome, Color(0xFFFACC15).copy(alpha = inv * 0.38f), true, p * 120f, 0f, 0f)
                    drawBox(cx, 1.8f + dome * 0.24f, cz, dome * 0.58f, dome * 0.58f, dome * 0.58f, Color(0xFFFFFBEB).copy(alpha = inv * 0.54f), true, -p * 120f, 0f, 0f)
                    for (m in 0 until 6) {
                        val ang = m * (PI.toFloat() / 3f) + p * 2.2f
                        val dropY = (16.0f * inv) + 1.8f
                        val radDist = 4.2f + (m % 2) * 5.2f
                        drawBox(cx + cos(ang) * radDist, dropY, cz + sin(ang) * radDist, 1.55f, 3.2f, 1.55f, Color(0xFFFEF08A).copy(alpha = inv * 0.88f), true, -ang * 57.3f, 0f, 0f)
                    }
                }
                "serpent_wave" -> {
                    for (sIdx in 0 until 5) {
                        val travel = 1.2f + p * 9.5f - sIdx * 1.15f
                        val lateral = sin(p * 12f - sIdx * 0.9f) * 1.35f
                        val bx = ox + dx * travel + pxPerp * lateral
                        val bz = oz + dz * travel + pzPerp * lateral
                        val sz = (1.25f - sIdx * 0.16f).coerceAtLeast(0.45f)
                        drawBox(bx, 2.8f + cos(p * 10f - sIdx) * 0.4f, bz, sz * 1.3f, sz, sz, v.color.copy(alpha = inv * 0.85f), true, yawDeg, 0f, 0f)
                    }
                }
                "west_wing_slash" -> {
                    // Twin soaring crescent fire wing-blades
                    val travel = 1.8f + p * 12.5f
                    for (side in listOf(-1f, 1f)) {
                        val sx = ox + dx * travel + pxPerp * side * (1.2f + p * 2.2f)
                        val sz = oz + dz * travel + pzPerp * side * (1.2f + p * 2.2f)
                        val len = 5.6f * (0.75f + p * 0.55f)
                        drawBox(sx, 3.0f, sz, len, 0.45f, 1.35f, Color(0xFFEA580C).copy(alpha = inv * 0.88f), true, yawDeg + side * 24f, 0f, side * 14f)
                        drawBox(sx, 3.0f, sz, len * 0.85f, 0.24f, 0.65f, Color(0xFFFEF08A).copy(alpha = inv * 0.92f), true, yawDeg + side * 24f, 0f, side * 14f)
                    }
                }
                "west_maw_crush" -> {
                    // Giant upper and lower volcanic dragon jaws clamping shut onto targets
                    val cx = ox + dx * 4.6f
                    val cz = oz + dz * 4.6f
                    val biteGap = ((1f - p * 2.4f).coerceAtLeast(0f)) * 2.8f
                    drawBox(cx, 3.4f + biteGap, cz, 3.6f, 0.95f, 3.4f, Color(0xFFEA580C).copy(alpha = inv * 0.92f), true, yawDeg, 0f, -12f)
                    drawBox(cx, 2.2f - biteGap * 0.5f, cz, 3.6f, 0.85f, 3.2f, Color(0xFF9A3412).copy(alpha = inv * 0.92f), true, yawDeg, 0f, 10f)
                    // Glowing fangs & crush flash
                    for (side in listOf(-1f, 1f)) {
                        drawBox(cx + pxPerp * side * 1.15f, 2.85f + biteGap * 0.3f, cz + pzPerp * side * 1.15f, 0.45f, 1.45f, 0.45f, Color(0xFFFEF3C7).copy(alpha = inv * 0.95f), true, yawDeg, 0f, 0f)
                    }
                    drawBox(cx, 2.85f, cz, 2.2f * (0.6f + p), 1.6f * (0.6f + p), 2.2f * (0.6f + p), Color(0xFFFACC15).copy(alpha = inv * 0.68f), true, p * 180f, 0f, 0f)
                }
                "west_hellfire" -> {
                    // Volcanic hellfire meteor shower + central magma eruption
                    val cx = ox + dx * 5.2f
                    val cz = oz + dz * 5.2f
                    val dome = 2.6f + p * 10.5f
                    drawBox(cx, 1.8f + dome * 0.25f, cz, dome, dome * 0.55f, dome, Color(0xFFDC2626).copy(alpha = inv * 0.45f), true, p * 140f, 0f, 0f)
                    for (m in 0 until 6) {
                        val ang = m * (PI.toFloat() / 3f) + p * 1.8f
                        val dropY = (14.5f * inv) + 1.8f
                        val radDist = 2.8f + (m % 2) * 3.8f
                        val mx = cx + cos(ang) * radDist
                        val mz = cz + sin(ang) * radDist
                        drawBox(mx, dropY, mz, 1.45f, 2.8f, 1.45f, Color(0xFFEA580C).copy(alpha = inv * 0.90f), true, -ang * 57.3f, 0f, 20f)
                        drawBox(mx, dropY + 0.6f, mz, 0.85f, 1.8f, 0.85f, Color(0xFFFEF08A).copy(alpha = inv * 0.85f), true, -ang * 57.3f, 0f, 20f)
                    }
                }
                "west_sky_dive" -> {
                    // Colossal twin fiery wingbeat arcs sweeping outward
                    for (side in listOf(-1f, 1f)) {
                        val wingDist = 2.2f + p * 4.2f
                        val wx = ox - dx * (p * 3.0f) + pxPerp * side * wingDist
                        val wz = oz - dz * (p * 3.0f) + pzPerp * side * wingDist
                        drawBox(wx, 3.2f + sin(p * PI.toFloat()) * 1.2f, wz, 2.8f, 0.45f, 4.4f, Color(0xFFF97316).copy(alpha = inv * 0.84f), true, yawDeg - side * 28f, 0f, 0f)
                        drawBox(wx, 3.4f + sin(p * PI.toFloat()) * 1.2f, wz, 1.8f, 0.25f, 3.2f, Color(0xFFFEF08A).copy(alpha = inv * 0.88f), true, yawDeg - side * 28f, 0f, 0f)
                    }
                }
                "rocket_salvo", "bomb_rain", "gem_rain", "light_rain", "feather_fan", "ice_shards" -> {
                    for (i in 0 until 4) {
                        val dropY = (11.0f * inv) + 1.8f
                        val dist = 2.6f + i * 2.1f
                        val bx = ox + dx * dist + pxPerp * ((i - 1.5f) * 1.3f)
                        val bz = oz + dz * dist + pzPerp * ((i - 1.5f) * 1.3f)
                        drawBox(bx, dropY, bz, 0.75f, 1.45f, 0.75f, v.color.copy(alpha = inv * 0.85f), true, yawDeg, 0f, 0f)
                    }
                }
                "beast_toggle", "venom_transform", "steam_aura", "heal_aura", "prism_shield" -> {
                    val r = 1.4f + p * 2.8f
                    val h = 4.6f * (0.6f + p * 0.8f)
                    for (k in 0 until 4) {
                        val a = p * 8f + k * (PI.toFloat() / 2f)
                        drawBox(ox + cos(a) * r, 1.5f + h * 0.5f, oz + sin(a) * r, 0.48f, h, 0.48f, v.color.copy(alpha = inv * 0.65f), true, -a * 57.3f, 0f, 0f)
                    }
                }
                "quake_shatter", "tsunami_wall", "crater_slam" -> {
                    val waveDist = 1.6f + p * 9.5f
                    val wWidth = 4.5f + p * 6.5f
                    val wHeight = (3.4f * inv).coerceAtLeast(0.55f)
                    drawBox(ox + dx * waveDist, 1.5f + wHeight * 0.5f, oz + dz * waveDist, 1.2f, wHeight, wWidth, v.color.copy(alpha = inv * 0.78f), true, yawDeg, 0f, 0f)
                }
                "giant_fist", "elastic_punch", "holy_palm", "fist_barrage" -> {
                    val travel = 1.4f + p * 8.2f
                    val sz = 1.85f * (0.85f + inv * 0.5f)
                    drawBox(ox + dx * travel, 3.0f, oz + dz * travel, sz * 1.4f, sz, sz, v.color.copy(alpha = inv * 0.86f), true, yawDeg, 0f, 0f)
                    drawBox(ox + dx * (travel - 2.0f), 3.0f, oz + dz * (travel - 2.0f), 3.6f, 0.65f, 0.65f, Color.White.copy(alpha = inv * 0.6f), true, yawDeg, 0f, 0f)
                }
                else -> {
                    val travel = p * 8.2f
                    val bx = ox + dx * travel
                    val bz = oz + dz * travel
                    val sz = 0.85f + p * 1.4f
                    drawBox(bx, 2.9f, bz, sz, sz, sz, v.color.copy(alpha = inv * 0.72f), true, yawDeg + p * 180f, 0f, 0f)
                }
            }
        }
    }
}
