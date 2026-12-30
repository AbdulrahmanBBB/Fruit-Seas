package com.example.ui

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.util.Log
import androidx.compose.ui.graphics.Color
import com.example.game.Faction
import com.example.game.GameCatalog
import com.example.game.GameWorldSnapshot
import com.example.game.IslandDef
import com.example.game.PlayerProfile
import com.example.game.WeaponSlot
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * OpenGL ES 2.0 3D engine with sculpted organic meshes (spheres, cylinders, cones, cubes),
 * per-pixel sunlit Blinn-Phong + hemisphere bounce + Fresnel rim + distance mist lighting,
 * lifelike proportioned characters, and detailed natural coastal islands.
 */
class Game3DRenderer : GLSurfaceView.Renderer {

    @Volatile
    var worldSnapshot: GameWorldSnapshot = GameWorldSnapshot()

    @Volatile
    var playerProfile: PlayerProfile = PlayerProfile()

    @Volatile
    var cameraYawRad: Float = 0f

    @Volatile
    var cameraPitchRad: Float = 0.48f

    private val vpLock = Any()
    private val publishedViewProj = FloatArray(16)

    fun copyViewProjMatrix(out: FloatArray) {
        synchronized(vpLock) {
            System.arraycopy(publishedViewProj, 0, out, 0, 16)
        }
    }

    private var program = 0
    private var aPos = 0
    private var aNorm = 0
    private var uViewProj = 0
    private var uModel = 0
    private var uColor = 0
    private var uUnlit = 0
    private var uCamPos = 0
    private var uFogColor = 0
    private var uLightDir = 0
    private var uSunColor = 0
    private var uShadowColor = 0
    private var uRimColor = 0
    private var uOutlineExpand = 0

    private var activeOutlineThickness = 0f
    private var nightFactorGlobal = 0f

    private lateinit var cubeMesh: Mesh3D
    private lateinit var sphereMesh: Mesh3D
    private lateinit var cylinderMesh: Mesh3D
    private lateinit var skyCylinderMesh: Mesh3D
    private lateinit var coneMesh: Mesh3D
    private lateinit var flatQuadMesh: Mesh3D
    private var boundMesh: Mesh3D? = null

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val viewProjMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)

    private var prevPx = Float.NaN
    private var prevPz = Float.NaN
    private var prevTime = Float.NaN
    private var smoothedRunFactor = 0f

    private val clouds = arrayOf(
        floatArrayOf(-52f, 32f, -66f, 20f),
        floatArrayOf(26f, 36f, -74f, 24f),
        floatArrayOf(72f, 30f, -24f, 18f),
        floatArrayOf(-68f, 34f, 26f, 21f),
        floatArrayOf(16f, 33f, 70f, 22f)
    )

    // Deterministic upper-hemisphere starfield directions + twinkle phase
    private val stars = Array(64) { i ->
        val az = (i * 2.3999632f) % (2f * PI.toFloat())
        val el = 0.24f + ((i * 37) % 64) / 64f * 0.95f
        val size = 0.42f + ((i * 19) % 10) * 0.055f
        floatArrayOf(az, el, size, i * 1.37f)
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.18f, 0.66f, 0.98f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)
        GLES20.glFrontFace(GLES20.GL_CCW)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        program = buildProgram(VERT_SHADER, FRAG_SHADER)
        aPos = GLES20.glGetAttribLocation(program, "aPosition")
        aNorm = GLES20.glGetAttribLocation(program, "aNormal")
        uViewProj = GLES20.glGetUniformLocation(program, "uViewProj")
        uModel = GLES20.glGetUniformLocation(program, "uModel")
        uColor = GLES20.glGetUniformLocation(program, "uColor")
        uUnlit = GLES20.glGetUniformLocation(program, "uUnlit")
        uCamPos = GLES20.glGetUniformLocation(program, "uCamPos")
        uFogColor = GLES20.glGetUniformLocation(program, "uFogColor")
        uLightDir = GLES20.glGetUniformLocation(program, "uLightDir")
        uSunColor = GLES20.glGetUniformLocation(program, "uSunColor")
        uShadowColor = GLES20.glGetUniformLocation(program, "uShadowColor")
        uRimColor = GLES20.glGetUniformLocation(program, "uRimColor")
        uOutlineExpand = GLES20.glGetUniformLocation(program, "uOutlineExpand")

        GLES20.glUseProgram(program)
        GLES20.glEnableVertexAttribArray(aPos)
        GLES20.glEnableVertexAttribArray(aNorm)
        GLES20.glUniform1f(uOutlineExpand, 0f)

        cubeMesh = buildCubeMesh()
        sphereMesh = buildSphereMesh(stacks = 8, slices = 12)
        cylinderMesh = buildCylinderMesh(slices = 12)
        skyCylinderMesh = buildOpenCylinderMesh(slices = 24)
        coneMesh = buildConeMesh(slices = 12)
        flatQuadMesh = buildFlatQuadMesh()
        boundMesh = null
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, w, h)
        Matrix.perspectiveM(projMatrix, 0, 52f, w.toFloat() / h.toFloat(), 0.8f, 230f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val snap = worldSnapshot
        val profile = playerProfile
        val t = snap.worldTime
        val activeIsland = GameCatalog.islandById(snap.currentIslandId)
        val activeSea = activeIsland.sea
        val isDesertTheme = activeIsland.theme == "desert"

        // --- 30-Min Day (1800s) / 15-Min Night (900s) Anime Atmosphere ---
        val tCycle = snap.dayNightTimeSec
        val dayDur = com.example.game.GameEngine.DAY_DURATION_SEC
        val fullDur = com.example.game.GameEngine.FULL_DAY_NIGHT_CYCLE_SEC
        val isNight = tCycle >= dayDur

        val sunsetFactor = if (!isNight) {
            smoothStep(dayDur - 180f, dayDur - 35f, tCycle)
        } else {
            1f - smoothStep(dayDur, dayDur + 95f, tCycle)
        }
        val dawnFactor = if (isNight) {
            smoothStep(fullDur - 115f, fullDur - 25f, tCycle)
        } else {
            (1f - smoothStep(0f, 18f, tCycle)) * 0.35f
        }
        val twilightFactor = maxOf(sunsetFactor, dawnFactor).coerceIn(0f, 1f)
        val nightFactor = if (isNight) {
            smoothStep(dayDur - 25f, dayDur + 80f, tCycle) * (1f - smoothStep(fullDur - 85f, fullDur, tCycle))
        } else {
            smoothStep(dayDur - 30f, dayDur, tCycle) * 0.35f
        }.coerceIn(0f, 1f)
        nightFactorGlobal = nightFactor

        val dayZenith = when (activeSea) {
            3 -> Color(0xFF312E81)
            2 -> Color(0xFF0E7490)
            else -> Color(0xFF1A8FE3)
        }
        val dayHorizon = when {
            activeSea == 3 -> Color(0xFF6366F1)
            activeSea == 2 -> Color(0xFF67E8F9)
            isDesertTheme -> Color(0xFFFEF08A)
            else -> Color(0xFFBAEAFF)
        }
        val twilightZenith = Color(0xFF1E40AF)
        val twilightHorizon = Color(0xFFFDBA74)
        val nightZenith = Color(0xFF070A1E)
        val nightHorizon = Color(0xFF1B1F4B)

        val skyZenith = lerpColor(lerpColor(dayZenith, twilightZenith, twilightFactor), nightZenith, nightFactor)
        val skyHorizon = lerpColor(lerpColor(dayHorizon, twilightHorizon, twilightFactor * 0.90f), nightHorizon, nightFactor)
        val fogColor = lerpColor(skyHorizon, skyZenith, 0.25f)

        val dayOcean = when (activeSea) {
            3 -> Color(0xFF1E1B4B)
            2 -> Color(0xFF0D9488)
            else -> Color(0xFF0284C7)
        }
        val sunsetOcean = Color(0xFF1D4ED8)
        val nightOcean = Color(0xFF071330)
        val oceanColor = lerpColor(lerpColor(dayOcean, sunsetOcean, twilightFactor * 0.55f), nightOcean, nightFactor * 0.90f)

        GLES20.glClearColor(skyZenith.red, skyZenith.green, skyZenith.blue, 1.0f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        if (program == 0) return

        val px = snap.playerX * WORLD_SCALE
        val pz = snap.playerY * WORLD_SCALE
        val py = if (snap.isSailing) 0.16f + sin(t * 2.2f) * 0.1f else 1.48f + snap.playerHeight
        if (!prevPx.isNaN() && !prevTime.isNaN()) {
            val dtFrame = (t - prevTime).coerceIn(0.001f, 0.25f)
            val instSpeed = hypot(snap.playerX - prevPx, snap.playerY - prevPz) / dtFrame
            val targetRun = (instSpeed / 220f).coerceIn(0f, 1f)
            smoothedRunFactor += (targetRun - smoothedRunFactor) * 0.25f
        }
        prevPx = snap.playerX
        prevPz = snap.playerY
        prevTime = t

        val shakeX = if (snap.screenShake > 0.4f) (Random.nextFloat() - 0.5f) * 0.25f else 0f
        val camDist = when {
            snap.isSailing -> 31f
            snap.isTransformed && profile.equippedFruitId == "dragon_north" -> 34.5f
            snap.isTransformed && profile.equippedFruitId == "titan" -> 31.5f
            snap.isTransformed && (profile.equippedFruitId == "dragon_west" || profile.equippedFruitId == "dragon") -> 30.5f
            snap.isTransformed -> 28f
            else -> 22.5f
        }
        val pitch = cameraPitchRad.coerceIn(0.24f, 1.05f)
        val yaw = cameraYawRad

        val targetX = px + shakeX
        val targetY = py + when {
            snap.isTransformed && profile.equippedFruitId == "titan" -> 4.2f
            snap.isTransformed && profile.equippedFruitId == "dragon_north" -> 2.9f
            else -> 2.1f
        }
        val targetZ = pz

        val camX = targetX + sin(yaw) * cos(pitch) * camDist
        val camY = targetY + sin(pitch) * camDist
        val camZ = targetZ + cos(yaw) * cos(pitch) * camDist

        // Celestial Orbit (Sun for 30m Day, Moon + Stars for 15m Night)
        val phaseFrac = snap.dayNightPhaseFraction
        val arcElev = if (!isNight) {
            0.18f + sin(phaseFrac * PI.toFloat()) * 0.92f
        } else {
            0.22f + sin(phaseFrac * PI.toFloat()) * 0.84f
        }
        val arcAz = (0.5f - phaseFrac) * 1.55f
        val celDirX = sin(arcAz) * cos(arcElev * 0.72f)
        val celDirY = sin(arcElev * 0.92f).coerceAtLeast(0.14f)
        val celDirZ = -cos(arcAz) * cos(arcElev * 0.55f)
        val celLen = hypot(hypot(celDirX, celDirY), celDirZ).coerceAtLeast(0.001f)
        val keyDirX = celDirX / celLen
        val keyDirY = (celDirY / celLen).coerceAtLeast(0.36f)
        val keyDirZ = celDirZ / celLen

        val dayLight = Color(0xFFFFFBF0)
        val sunsetLight = Color(0xFFFFAE7A)
        val nightLight = Color(0xFF93B4FF)
        val sunLightCol = lerpColor(lerpColor(dayLight, sunsetLight, twilightFactor), nightLight, nightFactor)

        val dayShadow = Color(0xFF7B89BC)
        val sunsetShadow = Color(0xFF8C6478)
        val nightShadow = Color(0xFF3A417A)
        val shadowTintCol = lerpColor(lerpColor(dayShadow, sunsetShadow, twilightFactor), nightShadow, nightFactor)

        val dayRim = Color(0xFF72E4FF)
        val sunsetRim = Color(0xFFFFB26B)
        val nightRim = Color(0xFF8FB8FF)
        val rimTintCol = lerpColor(lerpColor(dayRim, sunsetRim, twilightFactor), nightRim, nightFactor)

        GLES20.glUniform3f(uCamPos, camX, camY, camZ)
        GLES20.glUniform3f(uFogColor, fogColor.red, fogColor.green, fogColor.blue)
        GLES20.glUniform3f(uLightDir, keyDirX, keyDirY, keyDirZ)
        GLES20.glUniform3f(uSunColor, sunLightCol.red, sunLightCol.green, sunLightCol.blue)
        GLES20.glUniform3f(uShadowColor, shadowTintCol.red, shadowTintCol.green, shadowTintCol.blue)
        GLES20.glUniform3f(uRimColor, rimTintCol.red, rimTintCol.green, rimTintCol.blue)
        GLES20.glUniform1f(uOutlineExpand, 0f)

        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, targetX, targetY, targetZ, 0f, 1f, 0f)
        Matrix.multiplyMM(viewProjMatrix, 0, projMatrix, 0, viewMatrix, 0)
        synchronized(vpLock) {
            System.arraycopy(viewProjMatrix, 0, publishedViewProj, 0, 16)
        }

        // --- OPAQUE PASS ---
        GLES20.glDisable(GLES20.GL_BLEND)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        activeOutlineThickness = 0f

        // 1. 360-Degree Capless Anime Sky Gradient Bands + Stars + Sun/Moon (never write depth so sky never clips world geometry)
        GLES20.glDepthMask(false)
        val skyMidCol = lerpColor(skyHorizon, skyZenith, 0.54f)
        val skyGlowBand = lerpColor(skyHorizon, Color(0xFFFFC8A2), twilightFactor * 0.50f)
        GLES20.glCullFace(GLES20.GL_FRONT)
        drawMeshInstance(skyCylinderMesh, px, 7.5f, pz, 242f, 22f, 242f, skyGlowBand, unlitMode = 2f)
        drawMeshInstance(skyCylinderMesh, px, 27.5f, pz, 240f, 24f, 240f, skyMidCol, unlitMode = 2f)
        drawMeshInstance(skyCylinderMesh, px, 50.0f, pz, 238f, 26f, 238f, skyZenith, unlitMode = 2f)
        GLES20.glCullFace(GLES20.GL_BACK)

        // 2. Twinkling Starfield (visible at dusk/night/dawn) & Sun / Moon Orbit
        if (nightFactor > 0.06f) {
            for (st in stars) {
                val az = st[0] + t * 0.004f
                val el = st[1]
                val distR = 114f
                val sx = px + sin(az) * cos(el) * distR
                val sy = 8f + sin(el) * 86f
                val sz = pz - cos(az) * cos(el) * distR
                val twinkle = (0.55f + 0.45f * sin(t * 2.8f + st[3])) * nightFactor
                val stSize = st[2] * twinkle
                if (stSize > 0.14f) {
                    val starCol = if (st[3].toInt() % 3 == 0) Color(0xFFBAE6FD) else Color(0xFFFEF9C3)
                    drawShape(PrimShape.SPHERE, sx, sy, sz, stSize, stSize, stSize, starCol, unlitMode = 2f)
                }
            }
        }

        val celSkyDist = 110f
        val celX = px + celDirX * celSkyDist
        val celY = 4f + celDirY * 84f
        val celZ = pz + celDirZ * celSkyDist
        if (!isNight) {
            // Radiant Anime Sun with warm halo rings
            val sunBoost = 1f + twilightFactor * 0.34f
            val outerCol = lerpColor(Color(0xFFFDE047), Color(0xFFFB7185), twilightFactor)
            val midCol = lerpColor(Color(0xFFFEF08A), Color(0xFFFDBA74), twilightFactor)
            val coreCol = lerpColor(Color(0xFFFFFBEB), Color(0xFFFFEDD5), twilightFactor * 0.5f)
            drawShape(PrimShape.SPHERE, celX, celY, celZ, 26f * sunBoost, 26f * sunBoost, 4f, outerCol, unlitMode = 2f)
            drawShape(PrimShape.SPHERE, celX, celY, celZ, 18f * sunBoost, 18f * sunBoost, 4.4f, midCol, unlitMode = 2f)
            drawShape(PrimShape.SPHERE, celX, celY, celZ, 11.5f * sunBoost, 11.5f * sunBoost, 4.8f, coreCol, unlitMode = 2f)
        } else {
            // Luminous Anime Full Moon with silver-indigo halo
            drawShape(PrimShape.SPHERE, celX, celY, celZ, 22f, 22f, 4f, Color(0xFF6366F1), unlitMode = 2f)
            drawShape(PrimShape.SPHERE, celX, celY, celZ, 14.5f, 14.5f, 4.4f, Color(0xFFBAE6FD), unlitMode = 2f)
            drawShape(PrimShape.SPHERE, celX, celY, celZ, 10.2f, 10.2f, 4.8f, Color(0xFFF8FAFC), unlitMode = 2f)
        }
        GLES20.glDepthMask(true)

        // 3. Sculpted Anime Cumulus Clouds tinted dynamically by Day / Sunset / Night
        val cloudBaseCol = lerpColor(lerpColor(Color(0xFFCBD5E1), Color(0xFFFDA4AF), twilightFactor), Color(0xFF312E81), nightFactor)
        val cloudTopCol = lerpColor(lerpColor(Color(0xFFFFFFFF), Color(0xFFFFEDD5), twilightFactor), Color(0xFF818CF8), nightFactor * 0.72f)
        for ((idx, c) in clouds.withIndex()) {
            val drift = ((c[0] + t * (1.4f + idx * 0.30f) + 100f) % 200f) - 100f
            val cy = c[1] + (idx % 2) * 2.5f
            val cz = pz + c[2]
            val baseW = c[3]
            drawShape(PrimShape.SPHERE, px + drift, cy, cz, baseW * 0.85f, 3.2f, baseW * 0.45f, cloudBaseCol, unlitMode = 2f)
            drawShape(PrimShape.SPHERE, px + drift - baseW * 0.25f, cy + 1.1f, cz, baseW * 0.46f, 3.2f, baseW * 0.40f, cloudTopCol, unlitMode = 2f)
            drawShape(PrimShape.SPHERE, px + drift + baseW * 0.05f, cy + 1.9f, cz, baseW * 0.52f, 3.6f, baseW * 0.44f, cloudTopCol, unlitMode = 2f)
            drawShape(PrimShape.SPHERE, px + drift + baseW * 0.32f, cy + 0.9f, cz, baseW * 0.42f, 2.8f, baseW * 0.36f, cloudTopCol, unlitMode = 2f)
        }

        // 4. Ocean Surface + Animated Anime Wave Crests & Celestial Shimmer
        bindMesh(flatQuadMesh)
        drawQuad(px, 0.0f, pz, 270f, 270f, oceanColor, unlit = true)

        val dayWave1 = when (activeSea) {
            3 -> Color(0xFF6366F1)
            2 -> Color(0xFF2DD4BF)
            else -> Color(0xFF38BDF8)
        }
        val dayWave2 = when (activeSea) {
            3 -> Color(0xFF4F46E5)
            2 -> Color(0xFF14B8A6)
            else -> Color(0xFFBAE6FD)
        }
        val waveCol1 = lerpColor(lerpColor(dayWave1, Color(0xFFFB7185), twilightFactor * 0.55f), Color(0xFF312E81), nightFactor * 0.85f)
        val waveCol2 = lerpColor(lerpColor(dayWave2, Color(0xFFFDBA74), twilightFactor * 0.65f), Color(0xFF60A5FA), nightFactor * 0.75f)
        for (w in 0..3) {
            val zBand = -42f + w * 26f
            val drift = (t * (2.0f + w * 0.45f)) % 28f
            for (i in -3..3) {
                val wx = px + i * 28f + drift - 14f
                val wz = pz + zBand + sin(i * 1.1f + t * 1.8f + w) * 2.4f
                val wy = 0.03f + sin(t * 2.4f + i + w) * 0.02f
                drawShape(
                    PrimShape.SPHERE,
                    wx, wy, wz,
                    13.5f - w * 1.2f, 0.12f, 1.35f,
                    if (w % 2 == 0) waveCol1 else waveCol2,
                    unlit = true
                )
            }
        }
        // Sparkling anime sun/moon reflection path on ocean water
        val glintCol = lerpColor(lerpColor(Color(0xFFFEF08A), Color(0xFFFDBA74), twilightFactor), Color(0xFFBAE6FD), nightFactor)
        for (g in 1..6) {
            val distW = 14f + g * 12f
            val gx = px + celDirX * distW + sin(t * 2.6f + g) * 1.8f
            val gz = pz + celDirZ * distW
            val gw = (4.2f - g * 0.35f) * (0.75f + 0.25f * sin(t * 4.5f + g * 1.7f))
            drawShape(PrimShape.SPHERE, gx, 0.05f, gz, gw, 0.08f, 0.65f, glintCol, unlit = true)
        }

        // 5. Detailed Natural Coastal Islands (cel-shaded terrain, warm night lanterns)
        for (island in GameCatalog.islands) {
            val ix = island.worldX * WORLD_SCALE
            val iz = island.worldY * WORLD_SCALE
            val distToIsland = hypot(ix - px, iz - pz)
            val isCurrent = island.id == snap.currentIslandId
            if (!isCurrent && distToIsland > 82f) continue
            if (isCurrent && distToIsland > 130f) continue
            drawIsland(island, ix, iz, t)
        }

        // 6. Sculpted Ornate Treasure Chests (with crisp anime ink outlines when nearby)
        for (chest in snap.chests) {
            if (chest.respawnTimer > 0f) continue
            val cx = chest.x * WORLD_SCALE
            val cz = chest.y * WORLD_SCALE
            val dist = hypot(cx - px, cz - pz)
            if (dist > 75f) continue
            activeOutlineThickness = if (dist < 34f) 0.042f else 0f
            val bob = sin(t * 2.8f + chest.id) * 0.1f
            drawBox(cx, 1.92f + bob, cz, 1.65f, 0.72f, 1.10f, Color(0xFF78350F))
            drawShape(PrimShape.CYLINDER, cx, 2.34f + bob, cz, 1.66f, 0.42f, 1.12f, Color(0xFF92400E))
            drawBox(cx, 2.16f + bob, cz, 1.72f, 0.16f, 1.18f, Color(0xFFFACC15), unlit = true)
            drawShape(PrimShape.SPHERE, cx, 2.08f + bob, cz + 0.58f, 0.24f, 0.28f, 0.14f, Color(0xFFFEF08A), unlit = true)
        }

        // 7. Lifelike Enemies & Bosses (with crisp anime ink outlines)
        for (e in snap.enemies) {
            if (e.respawnTimer > 0f) continue
            val ex = e.x * WORLD_SCALE
            val ez = e.y * WORLD_SCALE
            val dist = hypot(ex - px, ez - pz)
            if (dist > CULL_NPC_DIST_GL) continue
            activeOutlineThickness = when {
                dist > 38f -> 0f
                e.isBoss -> 0.060f
                else -> 0.044f
            }
            CharacterRigs.drawSkinnedNpc3D(
                e = e,
                ex = ex,
                ez = ez,
                t = t,
                drawShape = ::drawShape
            )
        }

        // 8. Player Avatar OR Realistic Sailing Vessel (crisp anime ink outlines)
        val pYawDeg = -snap.playerAngle * 180f / PI.toFloat()
        val faction = Faction.fromRaw(profile.faction)
        val fruit = GameCatalog.fruitById(profile.equippedFruitId)

        if (snap.isSailing) {
            activeOutlineThickness = 0.055f
            drawBoat(px, py, pz, pYawDeg, faction)
        } else {
            val isVenomTransformed = profile.equippedFruitId == "venom" && snap.isTransformed
            val isFullyTransformed = snap.isTransformed
            val s = when {
                snap.isTransformed && profile.equippedFruitId == "dragon_north" -> 2.60f
                snap.isTransformed && profile.equippedFruitId == "dragon_west" -> 2.08f
                snap.isTransformed && profile.equippedFruitId == "dragon" -> 1.82f
                snap.isTransformed && profile.equippedFruitId == "titan" -> 2.15f
                isVenomTransformed -> 1.85f
                snap.isTransformed -> 1.85f
                profile.equippedFruitId == "titan" -> 1.35f
                fruit?.category == com.example.game.FruitCategory.BEAST -> 1.18f
                else -> 1.04f
            }
            activeOutlineThickness = if (isFullyTransformed) 0.068f else 0.046f
            val crouch = 0f

            if (isFullyTransformed) {
                FruitVisuals.drawFullTransformation3D(
                    snap = snap,
                    fruit = fruit,
                    px = px,
                    py = py,
                    pz = pz,
                    pYawDeg = pYawDeg,
                    scale = s,
                    crouch = crouch,
                    t = t,
                    runFactor = smoothedRunFactor,
                    drawShape = ::drawShape
                )
            } else {
                CharacterRigs.drawMetaKnightPlayer3D(
                    snap = snap,
                    fruit = fruit,
                    px = px,
                    py = py,
                    pz = pz,
                    pYawDeg = pYawDeg,
                    scale = s,
                    runFactor = smoothedRunFactor,
                    t = t,
                    drawShape = ::drawShape
                )
            }
        }
        activeOutlineThickness = 0f

        // 7. Fruit-Specific 3D Projectiles
        for (proj in snap.projectiles) {
            FruitVisuals.drawFruitProjectile3D(
                proj = proj,
                equippedFruitId = profile.equippedFruitId,
                worldScale = WORLD_SCALE,
                t = t,
                drawShape = ::drawShape
            )
        }

        // 8. Capped Fast Particles
        val maxParticles = snap.particles.size.coerceAtMost(20)
        for (i in 0 until maxParticles) {
            val pt = snap.particles[i]
            val frac = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            val sz = (pt.size * 0.09f * frac).coerceAtLeast(0.22f)
            drawShape(PrimShape.SPHERE, pt.x * WORLD_SCALE, 2.2f + (1f - frac) * 2.0f, pt.y * WORLD_SCALE, sz, sz, sz, pt.color, unlit = true)
        }

        // --- Translucent Pass ---
        val hasTelegraph = snap.enemies.any { it.respawnTimer <= 0f && it.telegraphTimer > 0f }
        val hasVenomAura = snap.venomAuraSources.any { !it.isSelf }
        if (snap.rings.isNotEmpty() || !snap.isSailing || hasTelegraph || hasVenomAura || snap.slashArcs.isNotEmpty() || snap.fruitVfx.isNotEmpty() || snap.afterimages.isNotEmpty() || (snap.instinctEnabled && snap.instinctBreakTimer <= 0f)) {
            GLES20.glEnable(GLES20.GL_BLEND)
            GLES20.glDepthMask(false)
            bindMesh(flatQuadMesh)
            if (!snap.isSailing) {
                val isVenomTransformed = profile.equippedFruitId == "venom" && snap.isTransformed
                val isNorthDragon = profile.equippedFruitId == "dragon_north" && snap.isTransformed
                val isWestDragon = profile.equippedFruitId == "dragon_west" && snap.isTransformed
                val isEastDragon = profile.equippedFruitId == "dragon" && snap.isTransformed
                val isCrawler = isVenomTransformed && snap.venomForm == 1
                val shW = when {
                    isNorthDragon -> 7.6f
                    isEastDragon -> 8.8f
                    isWestDragon -> 6.2f
                    isCrawler -> 5.9f
                    snap.isTransformed -> 5.0f
                    else -> 2.5f
                }
                val shD = when {
                    isNorthDragon -> 6.2f
                    isEastDragon -> 2.5f
                    isWestDragon -> 4.8f
                    snap.isTransformed -> 3.8f
                    else -> 2.5f
                }
                if (isVenomTransformed) {
                    val puddlePulse = 1f + sin(t * 4.2f) * 0.06f
                    drawQuad(px, py + 0.044f, pz, shW * 1.38f * puddlePulse, shD * 1.34f * puddlePulse, Color(0x5E6B21A8), unlit = true, yawDeg = pYawDeg)
                    drawQuad(px, py + 0.048f, pz, shW * 1.16f * puddlePulse, shD * 1.14f * puddlePulse, Color(0x66581C87), unlit = true, yawDeg = pYawDeg)
                } else if (isNorthDragon) {
                    val divPulse = 1f + sin(t * 3.2f) * 0.05f
                    drawQuad(px, py + 0.042f, pz, shW * 1.55f * divPulse, shD * 1.55f * divPulse, Color(0x40FEF08A), unlit = true, yawDeg = pYawDeg)
                    drawQuad(px, py + 0.046f, pz, shW * 1.22f * divPulse, shD * 1.22f * divPulse, Color(0x3AFACC15), unlit = true, yawDeg = -pYawDeg)
                    val outerSegs = 16
                    val outerR = 5.1f
                    for (seg in 0 until outerSegs) {
                        val ang = seg * (2f * PI.toFloat() / outerSegs) + t * 0.42f
                        val rx = px + cos(ang) * outerR
                        val rz = pz + sin(ang) * outerR
                        val segCol = if (seg % 2 == 0) Color(0xE6FEF08A) else Color(0xCCFACC15)
                        drawQuad(rx, py + 0.056f, rz, 1.25f, 0.26f, segCol, unlit = true, yawDeg = -ang * 180f / PI.toFloat() + 90f)
                    }
                    val innerSegs = 8
                    val innerR = 3.25f
                    for (seg in 0 until innerSegs) {
                        val ang = seg * (2f * PI.toFloat() / innerSegs) - t * 0.65f
                        val rx = px + cos(ang) * innerR
                        val rz = pz + sin(ang) * innerR
                        drawQuad(rx, py + 0.058f, rz, 0.90f, 0.20f, Color(0xCCFFFFFF), unlit = true, yawDeg = -ang * 180f / PI.toFloat() + 90f)
                    }
                } else if (isEastDragon) {
                    val snakePulse = 1f + sin(t * 4.5f) * 0.07f
                    drawQuad(px, py + 0.045f, pz, shW * 1.18f * snakePulse, shD * 1.45f * snakePulse, Color(0x3AEF4444), unlit = true, yawDeg = pYawDeg)
                    val segs = 10
                    val rRing = 3.4f
                    for (seg in 0 until segs) {
                        val ang = seg * (2f * PI.toFloat() / segs) + t * 0.85f
                        val rx = px + cos(ang) * rRing
                        val rz = pz + sin(ang) * rRing * 0.68f
                        drawQuad(rx, py + 0.054f, rz, 0.72f, 0.20f, Color(0xAAFACC15), unlit = true, yawDeg = -ang * 180f / PI.toFloat() + 90f)
                    }
                } else if (isWestDragon) {
                    val wingPulse = 1f + sin(t * 3.6f) * 0.06f
                    drawQuad(px, py + 0.045f, pz, shW * 1.32f * wingPulse, shD * 1.38f * wingPulse, Color(0x4DEA580C), unlit = true, yawDeg = pYawDeg)
                } else if (profile.equippedFruitId == "titan" && snap.isTransformed) {
                    val buddhaPulse = 1f + sin(t * 3.4f) * 0.05f
                    drawQuad(px, py + 0.045f, pz, shW * 1.36f * buddhaPulse, shD * 1.36f * buddhaPulse, Color(0x4DFACC15), unlit = true, yawDeg = pYawDeg)
                }
                drawQuad(px, py + 0.052f, pz, shW, shD, Color(0x7A020617), unlit = true, yawDeg = pYawDeg)
            }
            for (e in snap.enemies) {
                if (e.respawnTimer > 0f) continue
                val ex = e.x * WORLD_SCALE
                val ez = e.y * WORLD_SCALE
                if (hypot(ex - px, ez - pz) > CULL_NPC_DIST_GL) continue
                val sh = if (e.isBoss) 3.8f else 2.2f
                drawQuad(ex, 1.52f, ez, sh, sh, Color(0x4D000000), unlit = true)
            }
            if (snap.auraEnabled && !snap.isSailing) {
                val auraPulse = 3.2f + sin(t * 6f) * 0.25f
                drawQuad(px, py + 0.06f, pz, auraPulse, auraPulse, Color(0x55818CF8), unlit = true)
            }
            if (snap.instinctEnabled && snap.instinctBreakTimer <= 0f) {
                val instPulse = 4.6f + sin(t * 7f) * 0.45f
                drawQuad(px, py + 0.08f, pz, instPulse, instPulse, Color(0x5538BDF8), unlit = true)
            }
            for (ring in snap.rings) {
                val alpha = (ring.life / ring.maxLife).coerceIn(0f, 1f) * 0.65f
                val d = (ring.radius * WORLD_SCALE * 2f).coerceAtLeast(1.0f)
                drawQuad(ring.x * WORLD_SCALE, 1.58f, ring.y * WORLD_SCALE, d, d, ring.color.copy(alpha = alpha), unlit = true)
            }
            for (src in snap.venomAuraSources) {
                if (src.isSelf) continue
                val sx = src.x * WORLD_SCALE
                val sz = src.y * WORLD_SCALE
                if (hypot(sx - px, sz - pz) > CULL_NPC_DIST_GL + 14f) continue
                val pulse = 0.88f + sin(t * 4f) * 0.06f
                val rGl = com.example.game.GameEngine.VENOM_AURA_RADIUS * WORLD_SCALE * pulse
                drawQuad(sx, 1.54f, sz, rGl * 2f, rGl * 2f, Color(0x1484CC16), unlit = true)
                val dashCount = 16
                for (seg in 0 until dashCount) {
                    val ang = seg * (2f * PI.toFloat() / dashCount) + t * 0.35f
                    val dx = sx + cos(ang) * rGl
                    val dz = sz + sin(ang) * rGl
                    drawQuad(
                        dx, 1.59f, dz,
                        (rGl * 0.24f).coerceAtLeast(0.8f), 0.28f,
                        Color(0x59A3E635), unlit = true,
                        yawDeg = -ang * 180f / PI.toFloat() + 90f
                    )
                }
            }
            if (hasTelegraph) {
                val pulse = 0.85f + sin(t * 24f) * 0.2f
                for (e in snap.enemies) {
                    if (e.respawnTimer > 0f || e.telegraphTimer <= 0f) continue
                    val ex = e.x * WORLD_SCALE
                    val ez = e.y * WORLD_SCALE
                    if (hypot(ex - px, ez - pz) > 75f) continue
                    val d = (if (e.isBoss) 8.4f else 5.2f) * pulse
                    drawQuad(ex, 1.56f, ez, d, d, if (e.isBoss) Color(0x77EF4444) else Color(0x77F97316), unlit = true)
                }
            }
            for (arc in snap.slashArcs) {
                val frac = (arc.life / arc.maxLife).coerceIn(0f, 1f)
                val sx = if (arc.isFinisher) 5.6f else 3.8f
                val sz = if (arc.isFinisher) 1.55f else 0.92f
                drawQuad(
                    arc.x * WORLD_SCALE,
                    2.6f,
                    arc.y * WORLD_SCALE,
                    sx * (1.25f - frac * 0.25f),
                    sz,
                    arc.color.copy(alpha = frac * 0.78f),
                    unlit = true,
                    yawDeg = -arc.angle * 180f / PI.toFloat() + 90f
                )
            }
            if (snap.afterimages.isNotEmpty()) {
                for (ai in snap.afterimages) {
                    val alpha = (ai.life / 0.32f).coerceIn(0f, 1f) * 0.42f
                    val ax = ai.x * WORLD_SCALE
                    val az = ai.y * WORLD_SCALE
                    val aYaw = -ai.angle * 180f / PI.toFloat()
                    drawShape(PrimShape.CYLINDER, ax, 2.8f, az, 0.85f, 2.1f, 0.95f, ai.color.copy(alpha = alpha), unlit = true, yawDeg = aYaw)
                }
            }
            if (snap.fruitVfx.isNotEmpty()) {
                FruitSkillVfxRenderer.drawAll(
                    vfxList = snap.fruitVfx,
                    worldScale = WORLD_SCALE,
                    bindCube = { bindMesh(cubeMesh) },
                    bindQuad = { bindMesh(flatQuadMesh) },
                    drawBox = ::drawVfxBox,
                    drawQuad = ::drawQuad
                )
            }
            GLES20.glDepthMask(true)
            GLES20.glDisable(GLES20.GL_BLEND)
        }
    }

    private fun drawIsland(island: IslandDef, ix: Float, iz: Float, t: Float) {
        val r = island.radius * WORLD_SCALE
        val surfPulse = 1f + sin(t * 2.1f + ix * 0.1f) * 0.018f
        val (lagoonCol, foamCol) = when (island.theme) {
            "abyss" -> Color(0xFF0F766E) to Color(0xFF5EEAD4)
            "volcano" -> Color(0xFF1E293B) to Color(0xFF94A3B8)
            "snow" -> Color(0xFF0284C7) to Color(0xFFE0F2FE)
            else -> Color(0xFF0EA5E9) to Color(0xFFE0F2FE)
        }
        val cliffCol = when (island.theme) {
            "desert" -> Color(0xFFA16207)
            "snow" -> Color(0xFF64748B)
            "volcano" -> Color(0xFF3E2723)
            "graveyard" -> Color(0xFF334155)
            "abyss" -> Color(0xFF115E59)
            else -> Color(0xFF785233)
        }

        // 1. Sloped natural circular coastline: shallow coral lagoon -> surf foam -> sandy beach -> rocky cliff -> green meadow
        drawShape(PrimShape.CYLINDER, ix, 0.04f, iz, r * 2.52f, 0.08f, r * 2.52f, lagoonCol, unlit = true)
        drawShape(PrimShape.CYLINDER, ix, 0.10f, iz, r * 2.34f * surfPulse, 0.10f, r * 2.34f * surfPulse, foamCol, unlit = true)
        drawShape(PrimShape.CYLINDER, ix, 0.28f, iz, r * 2.18f, 0.42f, r * 2.18f, island.sandColor)
        drawShape(PrimShape.CYLINDER, ix, 0.56f, iz, r * 2.02f, 0.46f, r * 2.02f, island.sandColor)
        drawShape(PrimShape.CYLINDER, ix, 0.88f, iz, r * 1.90f, 0.50f, r * 1.90f, cliffCol)
        drawShape(PrimShape.CYLINDER, ix, 1.24f, iz, r * 1.84f, 0.44f, r * 1.84f, island.groundColor)

        // Rolling natural upper terrain hillock + sloped hillside boulders
        drawShape(PrimShape.CYLINDER, ix, 1.88f, iz - r * 0.36f, r * 1.06f, 0.96f, r * 0.86f, island.plateauColor)
        drawShape(PrimShape.SPHERE, ix - r * 0.42f, 1.48f, iz - r * 0.24f, r * 0.54f, 1.10f, r * 0.48f, island.plateauColor)
        drawShape(PrimShape.SPHERE, ix + r * 0.44f, 1.44f, iz - r * 0.28f, r * 0.48f, 0.96f, r * 0.44f, island.plateauColor)

        // Coastal rocks & stone flagstones leading from the pier into the plaza
        drawRockCluster(ix - r * 0.86f, 1.18f, iz + r * 0.48f, 1.5f, cliffCol)
        drawRockCluster(ix + r * 0.88f, 1.16f, iz + r * 0.42f, 1.4f, cliffCol)
        drawRockCluster(ix - r * 0.72f, 1.26f, iz - r * 0.68f, 1.8f, cliffCol)
        val pathCol = if (island.theme == "desert") Color(0xFFD6B57A) else Color(0xFF94A3B8)
        for (p in 0..4) {
            val pzOff = iz + r * 0.86f - p * 2.1f
            drawShape(PrimShape.CYLINDER, ix + (if (p % 2 == 0) -0.25f else 0.25f), 1.48f, pzOff, 2.2f, 0.08f, 1.4f, pathCol)
        }

        // Natural coastal grass tufts or desert sage shrubs
        if (island.theme == "desert") {
            for (g in -3..3) {
                val gx = ix + g * (r * 0.24f)
                drawShape(PrimShape.SPHERE, gx, 1.50f, iz + r * 0.78f, r * 0.20f, 0.22f, 0.65f, Color(0xFFEAB308))
            }
        } else if (island.theme != "snow" && island.theme != "volcano" && island.theme != "abyss") {
            val shrubCol = if (island.theme == "graveyard") Color(0xFF475569) else Color(0xFF22C55E)
            for (g in -4..4) {
                val gx = ix + g * (r * 0.19f)
                val gz = iz + r * 0.84f - abs(g) * 0.35f
                drawShape(PrimShape.SPHERE, gx, 1.52f, gz, 0.85f, 0.56f, 0.85f, shrubCol)
            }
        }

        // 2. Realistic wooden harbor pier with dock pilings & warm glowing dockside lanterns
        val pierZ = iz + r * 1.04f
        drawBox(ix, 0.64f, pierZ, 4.4f, 0.36f, 7.8f, Color(0xFF6B4423))
        for (plank in -3..3) {
            drawBox(ix, 0.86f, pierZ + plank * 1.02f, 4.5f, 0.10f, 0.86f, Color(0xFF9C6644))
        }
        for (side in listOf(-2.0f, 2.0f)) {
            for (pzOff in listOf(-2.2f, 0.6f, 3.3f)) {
                drawShape(PrimShape.CYLINDER, ix + side, 0.96f, pierZ + pzOff, 0.42f, 2.1f, 0.42f, Color(0xFF4A2E1B))
            }
            drawLantern(ix + side, 1.98f, pierZ + 3.3f)
        }

        // 3. Biome Landmarks, Trees & Lifelike Architecture
        when (island.id) {
            "starter_isle" -> {
                // Stone town plaza fountain
                drawShape(PrimShape.CYLINDER, ix, 1.66f, iz + 2.8f, 4.6f, 0.46f, 4.6f, Color(0xFFCBD5E1))
                drawShape(PrimShape.CYLINDER, ix, 1.90f, iz + 2.8f, 3.6f, 0.16f, 3.6f, Color(0xFF38BDF8), unlit = true)
                drawShape(PrimShape.CYLINDER, ix, 2.38f, iz + 2.8f, 0.72f, 1.35f, 0.72f, Color(0xFF94A3B8))
                drawShape(PrimShape.SPHERE, ix, 3.12f, iz + 2.8f, 0.95f, 0.42f, 0.95f, Color(0xFFBAE6FD), unlit = true)

                drawHouse(ix - 10.5f, 1.46f, iz - 1.5f, Color(0xFFFFF8E8), Color(0xFFC2593F))
                drawHouse(ix + 10.5f, 1.46f, iz + 2.0f, Color(0xFFFFF8E8), Color(0xFF2B6CB0))
                drawPalm(ix - 12.6f, 1.46f, iz + 7.2f, t, 0f)
                drawPalm(ix + 12.6f, 1.46f, iz - 6.2f, t, 1.2f)
                drawOakTree(ix - 7.8f, 1.46f, iz - 11.4f, Color(0xFF15803D))
                drawOakTree(ix + 8.6f, 1.46f, iz - 10.2f, Color(0xFF16A34A))
            }
            else -> {
                when (island.theme) {
                    "castle", "fortress" -> {
                        val wallCol = if (island.theme == "fortress") Color(0xFF64748B) else Color(0xFFCBD5E1)
                        val roofCol = if (island.theme == "fortress") Color(0xFF1E3A8A) else Color(0xFFB91C1C)
                        // Cylindrical stone bastion towers with conical roofs + crenellated curtain wall
                        for (sx in listOf(-10f, 10f)) {
                            drawShape(PrimShape.CYLINDER, ix + sx, 4.2f, iz - r * 0.34f, 4.2f, 5.4f, 4.2f, wallCol)
                            drawShape(PrimShape.CYLINDER, ix + sx, 7.05f, iz - r * 0.34f, 4.6f, 0.45f, 4.6f, Color(0xFF475569))
                            drawShape(PrimShape.CONE, ix + sx, 8.6f, iz - r * 0.34f, 4.8f, 2.8f, 4.8f, roofCol)
                            drawLantern(ix + sx, 4.2f, iz - r * 0.34f + 2.25f)
                        }
                        drawBox(ix, 3.2f, iz - r * 0.48f, 17.5f, 3.4f, 2.0f, island.plateauColor)
                        drawBox(ix, 2.8f, iz - r * 0.48f + 1.05f, 2.6f, 2.4f, 0.3f, Color(0xFF451A03))
                    }
                    "jungle" -> {
                        // Ancient terraced stone temple + overgrown broadleaf trees + jungle palms
                        drawShape(PrimShape.CYLINDER, ix, 3.1f, iz - r * 0.34f, 9.6f, 1.8f, 9.6f, Color(0xFF475569))
                        drawShape(PrimShape.CYLINDER, ix, 4.6f, iz - r * 0.34f, 6.4f, 1.5f, 6.4f, Color(0xFF64748B))
                        drawShape(PrimShape.CYLINDER, ix - 2.6f, 4.4f, iz - r * 0.34f + 2.6f, 0.7f, 2.6f, 0.7f, Color(0xFF3F6212))
                        drawShape(PrimShape.CYLINDER, ix + 2.6f, 4.4f, iz - r * 0.34f + 2.6f, 0.7f, 2.6f, 0.7f, Color(0xFF3F6212))
                        drawShape(PrimShape.SPHERE, ix, 6.2f, iz - r * 0.34f, 1.9f, 1.9f, 1.9f, island.accentColor, unlit = true)
                        drawOakTree(ix - 12.2f, 1.46f, iz + 5.2f, Color(0xFF14532D))
                        drawOakTree(ix + 12.2f, 1.46f, iz + 4.8f, Color(0xFF166534))
                        drawPalm(ix - 11.4f, 1.46f, iz - 8.2f, t, 0.4f)
                        drawPalm(ix + 11.4f, 1.46f, iz - 7.8f, t, 1.8f)
                    }
                    "snow" -> {
                        // Towering snow-capped conical peaks + crystal glacier spires + frosted pines
                        drawShape(PrimShape.CONE, ix, 5.8f, iz - r * 0.48f, 9.4f, 8.6f, 9.4f, Color(0xFF64748B))
                        drawShape(PrimShape.CONE, ix, 7.6f, iz - r * 0.48f, 6.2f, 5.2f, 6.2f, Color(0xFFF8FAFC))
                        drawShape(PrimShape.CONE, ix - 10f, 4.0f, iz - 4f, 3.8f, 5.2f, 3.8f, Color(0xFF72EFDD))
                        drawShape(PrimShape.CONE, ix + 10f, 3.6f, iz - 5f, 3.2f, 4.4f, 3.2f, Color(0xFF48CAE4))
                        drawPineTree(ix - 12.5f, 1.46f, iz + 6.5f, snowy = true)
                        drawPineTree(ix + 12.5f, 1.46f, iz + 6.5f, snowy = true)
                        drawPineTree(ix - 8.5f, 1.46f, iz - 10.5f, snowy = true)
                    }
                    "volcano" -> {
                        // Conical basalt volcano + glowing molten crater & flowing magma
                        drawShape(PrimShape.CONE, ix, 5.6f, iz - r * 0.44f, 15.2f, 8.6f, 15.2f, Color(0xFF2B1D1D))
                        drawShape(PrimShape.CYLINDER, ix, 8.8f, iz - r * 0.44f, 6.4f, 1.2f, 6.4f, Color(0xFF3E2723))
                        val lavaPulse = 4.8f + sin(t * 4f) * 0.7f
                        drawShape(PrimShape.SPHERE, ix, 9.4f, iz - r * 0.44f, lavaPulse, 1.1f, lavaPulse, Color(0xFFF97316), unlit = true)
                        drawRockCluster(ix - 11f, 1.46f, iz + 4f, 2.2f, Color(0xFF1C1917))
                        drawRockCluster(ix + 11f, 1.46f, iz + 4f, 2.0f, Color(0xFF1C1917))
                    }
                    "graveyard" -> {
                        // Gothic stone mausoleum + crooked oaks + tilted headstones + ghostly lanterns
                        drawBox(ix, 4.4f, iz - r * 0.40f, 7.6f, 5.0f, 5.6f, Color(0xFF1E293B))
                        drawShape(PrimShape.CONE, ix, 8.2f, iz - r * 0.40f, 6.6f, 3.2f, 6.6f, Color(0xFF312E81))
                        drawShape(PrimShape.SPHERE, ix, 10.0f, iz - r * 0.40f, 1.4f, 1.4f, 1.4f, Color(0xFFC084FC), unlit = true)
                        drawOakTree(ix - 11.5f, 1.46f, iz + 4.0f, Color(0xFF334155))
                        drawOakTree(ix + 11.5f, 1.46f, iz + 4.0f, Color(0xFF475569))
                        for (gs in listOf(-9f, -5.5f, 5.5f, 9f)) {
                            drawShape(PrimShape.CYLINDER, ix + gs, 2.1f, iz + 2.5f, 0.95f, 1.4f, 0.45f, Color(0xFF64748B))
                        }
                    }
                    "treats" -> {
                        drawShape(PrimShape.CYLINDER, ix, 4.2f, iz - r * 0.36f, 8.4f, 4.6f, 8.4f, Color(0xFFF472B6))
                        drawShape(PrimShape.SPHERE, ix, 6.8f, iz - r * 0.36f, 7.4f, 2.4f, 7.4f, Color(0xFFFEF08A), unlit = true)
                        drawShape(PrimShape.CYLINDER, ix - 10f, 3.0f, iz + 3f, 2.6f, 3.2f, 2.6f, Color(0xFFFDA4AF))
                        drawShape(PrimShape.CONE, ix - 10f, 5.4f, iz + 3f, 3.0f, 1.8f, 3.0f, Color(0xFFF8FAFC))
                        drawShape(PrimShape.CYLINDER, ix + 10f, 3.0f, iz + 3f, 2.6f, 3.2f, 2.6f, Color(0xFFFDA4AF))
                        drawShape(PrimShape.CONE, ix + 10f, 5.4f, iz + 3f, 3.0f, 1.8f, 3.0f, Color(0xFFF8FAFC))
                    }
                    "tiki" -> {
                        // Round thatched huts + carved wooden tiki totems + glowing torches
                        for (sx in listOf(-9.5f, 9.5f)) {
                            drawShape(PrimShape.CYLINDER, ix + sx, 3.2f, iz - r * 0.32f, 4.0f, 3.4f, 4.0f, Color(0xFF78350F))
                            drawShape(PrimShape.CONE, ix + sx, 6.1f, iz - r * 0.32f, 5.2f, 2.6f, 5.2f, Color(0xFFD97706))
                            drawShape(PrimShape.SPHERE, ix + sx, 3.8f, iz - r * 0.32f + 2.0f, 1.6f, 0.55f, 0.28f, Color(0xFFFDE68A), unlit = true)
                        }
                        drawPalm(ix - 13.2f, 1.46f, iz + 5.2f, t, 0.8f)
                        drawPalm(ix + 13.2f, 1.46f, iz + 5.2f, t, 2.1f)
                    }
                    "desert" -> {
                        // Sandstone pyramid + oasis + ribbed desert cacti
                        drawShape(PrimShape.CONE, ix, 5.0f, iz - r * 0.38f, 11.4f, 6.8f, 11.4f, Color(0xFFD97706))
                        drawShape(PrimShape.SPHERE, ix + 8.5f, 1.48f, iz - 2f, 4.8f, 0.14f, 3.8f, Color(0xFF0EA5E9), unlit = true)
                        drawPalm(ix + 10.6f, 1.46f, iz - 3.6f, t, 0.6f)
                        for (cxOff in listOf(-11.5f, 11.5f)) {
                            drawShape(PrimShape.CYLINDER, ix + cxOff, 2.9f, iz + 4.5f, 0.95f, 3.0f, 0.95f, Color(0xFF15803D))
                            drawShape(PrimShape.CYLINDER, ix + cxOff - 0.85f, 3.3f, iz + 4.5f, 0.55f, 1.4f, 0.55f, Color(0xFF16A34A))
                            drawShape(PrimShape.CYLINDER, ix + cxOff + 0.85f, 3.1f, iz + 4.5f, 0.55f, 1.2f, 0.55f, Color(0xFF16A34A))
                        }
                    }
                    "sky" -> {
                        // Cloud sanctuary with white marble columns & golden dome
                        drawShape(PrimShape.SPHERE, ix - 8f, 1.8f, iz + 3f, 5.5f, 1.6f, 4.8f, Color.White)
                        drawShape(PrimShape.SPHERE, ix + 8f, 1.8f, iz + 3f, 5.5f, 1.6f, 4.8f, Color.White)
                        drawShape(PrimShape.CYLINDER, ix, 2.9f, iz - r * 0.34f, 9.6f, 1.0f, 7.6f, Color(0xFFF1F5F9))
                        for (cxCol in listOf(-3.2f, 3.2f)) {
                            drawShape(PrimShape.CYLINDER, ix + cxCol, 4.9f, iz - r * 0.34f + 2.6f, 0.85f, 3.2f, 0.85f, Color.White)
                            drawShape(PrimShape.CYLINDER, ix + cxCol, 4.9f, iz - r * 0.34f - 2.6f, 0.85f, 3.2f, 0.85f, Color.White)
                        }
                        drawShape(PrimShape.SPHERE, ix, 7.0f, iz - r * 0.34f, 5.2f, 3.4f, 5.2f, Color(0xFFFACC15), unlit = true)
                    }
                    "abyss" -> {
                        drawShape(PrimShape.CONE, ix - 10f, 4.2f, iz - 3f, 2.8f, 5.6f, 2.8f, Color(0xFF0D9488))
                        drawShape(PrimShape.CONE, ix + 10f, 4.2f, iz - 3f, 2.8f, 5.6f, 2.8f, Color(0xFF0284C7))
                        drawShape(PrimShape.CYLINDER, ix, 5.2f, iz - r * 0.36f, 6.4f, 6.0f, 6.4f, Color(0xFF1E293B))
                        drawShape(PrimShape.SPHERE, ix, 8.8f, iz - r * 0.36f, 2.8f, 2.4f, 2.8f, Color(0xFF2DD4BF), unlit = true)
                    }
                    else -> {
                        drawHouse(ix - 9.5f, 1.46f, iz - r * 0.25f, Color(0xFFF8FAFC), island.accentColor)
                        drawOakTree(ix + 9.5f, 1.46f, iz - r * 0.22f, Color(0xFF15803D))
                        drawPalm(ix - 11.8f, 1.46f, iz + 5.5f, t, 0.2f)
                        drawPalm(ix + 11.8f, 1.46f, iz + 5.5f, t, 1.5f)
                    }
                }
            }
        }

        // 4. Lifelike Friendly Island NPCs (outlines when close, warm lantern glow at night)
        val prevOutline = activeOutlineThickness
        if (island.sea >= 2) {
            val qCoords = listOf(
                Triple(-165f, Color(0xFFFFD166), Color(0xFF1D3557)),
                Triple(-45f, Color(0xFFFF9F1C), Color(0xFF7C2D12)),
                Triple(75f, Color(0xFFFF4D4D), Color(0xFF7F1D1D))
            )
            for ((dx, markerCol, coatCol) in qCoords) {
                val qx = (island.worldX + dx) * WORLD_SCALE
                val qz = (island.worldY + 145f) * WORLD_SCALE
                activeOutlineThickness = 0.042f
                drawFriendlyHumanNpc(qx, 1.48f, qz, coatCol, Color(0xFFF5CBA7), Color(0xFF475569), markerCol, t, hasCap = false)
            }
            activeOutlineThickness = 0f
            val fx = (island.worldX + 195f) * WORLD_SCALE
            val fz = (island.worldY + 145f) * WORLD_SCALE
            drawFruitMarketStall(fx, 1.48f, fz, t, multiFruit = false)

            val cx = (island.worldX + 40f) * WORLD_SCALE
            val cz = (island.worldY + island.radius * 0.72f) * WORLD_SCALE
            activeOutlineThickness = 0.042f
            drawFriendlyHumanNpc(cx, 1.48f, cz, Color(0xFF0077B6), Color(0xFFF5CBA7), Color(0xFF023E8A), Color(0xFF00E5FF), t, hasCap = true)
        } else {
            val qx = (island.worldX - 110f) * WORLD_SCALE
            val qz = (island.worldY + 145f) * WORLD_SCALE
            activeOutlineThickness = 0.042f
            drawFriendlyHumanNpc(qx, 1.48f, qz, Color(0xFF1D3557), Color(0xFFF5CBA7), Color(0xFF78350F), Color(0xFFFFD166), t, hasCap = false)

            activeOutlineThickness = 0f
            val fx = (island.worldX + 125f) * WORLD_SCALE
            val fz = (island.worldY + 145f) * WORLD_SCALE
            drawFruitMarketStall(fx, 1.48f, fz, t, multiFruit = true)

            if (island.id == "starter_isle") {
                val cx = (island.worldX + 40f) * WORLD_SCALE
                val cz = (island.worldY + island.radius * 0.72f) * WORLD_SCALE
                activeOutlineThickness = 0.042f
                drawFriendlyHumanNpc(cx, 1.48f, cz, Color(0xFF0077B6), Color(0xFFF5CBA7), Color(0xFF023E8A), Color(0xFF00E5FF), t, hasCap = true)
            }
        }
        activeOutlineThickness = prevOutline
    }

    private fun drawFriendlyHumanNpc(
        x: Float,
        y: Float,
        z: Float,
        coat: Color,
        skin: Color,
        hatCol: Color,
        markerCol: Color,
        t: Float,
        hasCap: Boolean
    ) {
        val breathe = sin(t * 2.5f + x) * 0.03f
        // Boots & legs
        drawShape(PrimShape.CYLINDER, x - 0.22f, y + 0.48f, z, 0.28f, 0.96f, 0.28f, Color(0xFF1E293B))
        drawShape(PrimShape.CYLINDER, x + 0.22f, y + 0.48f, z, 0.28f, 0.96f, 0.28f, Color(0xFF1E293B))
        // Torso & coat
        drawShape(PrimShape.CYLINDER, x, y + 1.42f + breathe, z, 0.78f, 0.96f, 0.56f, coat)
        drawShape(PrimShape.CYLINDER, x, y + 1.02f + breathe, z, 0.80f, 0.16f, 0.58f, Color(0xFFFACC15))
        // Arms & hands
        drawShape(PrimShape.CYLINDER, x - 0.54f, y + 1.40f + breathe, z, 0.24f, 0.82f, 0.24f, coat)
        drawShape(PrimShape.CYLINDER, x + 0.54f, y + 1.40f + breathe, z, 0.24f, 0.82f, 0.24f, coat)
        drawShape(PrimShape.SPHERE, x - 0.54f, y + 0.94f + breathe, z, 0.24f, 0.22f, 0.24f, skin)
        drawShape(PrimShape.SPHERE, x + 0.54f, y + 0.94f + breathe, z, 0.24f, 0.22f, 0.24f, skin)
        // Sculpted Head & facial details
        drawShape(PrimShape.SPHERE, x, y + 2.24f + breathe, z, 0.68f, 0.74f, 0.66f, skin)
        drawShape(PrimShape.SPHERE, x - 0.14f, y + 2.28f + breathe, z + 0.28f, 0.10f, 0.10f, 0.08f, Color(0xFF0F172A), unlit = true)
        drawShape(PrimShape.SPHERE, x + 0.14f, y + 2.28f + breathe, z + 0.28f, 0.10f, 0.10f, 0.08f, Color(0xFF0F172A), unlit = true)
        // Hat / Hair
        if (hasCap) {
            drawShape(PrimShape.CYLINDER, x, y + 2.60f + breathe, z, 0.76f, 0.26f, 0.76f, hatCol)
            drawBox(x, y + 2.52f + breathe, z + 0.38f, 0.68f, 0.08f, 0.36f, Color(0xFF0F172A))
        } else {
            drawShape(PrimShape.SPHERE, x, y + 2.46f + breathe, z - 0.02f, 0.72f, 0.38f, 0.70f, hatCol)
        }
        // Floating quest indicator crystal
        drawShape(PrimShape.SPHERE, x, y + 3.24f + sin(t * 4f) * 0.16f, z, 0.44f, 0.54f, 0.44f, markerCol, unlit = true, yawDeg = t * 80f)
    }

    private fun drawFruitMarketStall(x: Float, y: Float, z: Float, t: Float, multiFruit: Boolean) {
        // Wooden vendor counter + awning posts + striped canopy + merchant + hovering Devil Fruits
        drawBox(x, y + 0.62f, z, 3.2f, 1.24f, 1.8f, Color(0xFF78350F))
        drawBox(x, y + 1.28f, z, 3.4f, 0.14f, 2.0f, Color(0xFFB45309))
        drawShape(PrimShape.CYLINDER, x - 1.45f, y + 2.1f, z - 0.75f, 0.22f, 3.2f, 0.22f, Color(0xFF5C3D2E))
        drawShape(PrimShape.CYLINDER, x + 1.45f, y + 2.1f, z - 0.75f, 0.22f, 3.2f, 0.22f, Color(0xFF5C3D2E))
        drawBox(x, y + 3.72f, z - 0.1f, 3.6f, 0.26f, 2.3f, Color(0xFF6B21A8))
        drawFriendlyHumanNpc(x, y, z - 1.35f, Color(0xFF581C87), Color(0xFFF5CBA7), Color(0xFFA855F7), Color(0xFFC084FC), t, hasCap = false)

        if (multiFruit) {
            val fruits = listOf(Triple(-0.9f, 0f, Color(0xFFFB923C)), Triple(0f, 1.4f, Color(0xFF67E8F9)), Triple(0.9f, 2.8f, Color(0xFFFEF08A)))
            for ((dx, ph, fCol) in fruits) {
                val fy = y + 1.85f + sin(t * 3.6f + ph) * 0.14f
                drawShape(PrimShape.SPHERE, x + dx, fy, z + 0.2f, 0.68f, 0.68f, 0.68f, fCol, unlit = true, yawDeg = t * 55f)
                drawShape(PrimShape.CYLINDER, x + dx, fy + 0.42f, z + 0.2f, 0.12f, 0.24f, 0.12f, Color(0xFF16A34A), unlit = true)
            }
        } else {
            val fBob = sin(t * 3.8f) * 0.16f
            drawShape(PrimShape.SPHERE, x, y + 1.95f + fBob, z + 0.2f, 0.82f, 0.82f, 0.82f, Color(0xFFC084FC), unlit = true, yawDeg = t * 65f)
            drawShape(PrimShape.CYLINDER, x, y + 2.45f + fBob, z + 0.2f, 0.14f, 0.28f, 0.14f, Color(0xFF16A34A), unlit = true)
        }
    }

    private fun drawHouse(x: Float, y: Float, z: Float, wall: Color, roof: Color) {
        // Stone foundation + timber-framed stucco cottage + pitched terracotta roof + chimney + glowing windows
        drawBox(x, y + 0.28f, z, 4.7f, 0.56f, 3.9f, Color(0xFF64748B))
        drawBox(x, y + 1.72f, z, 4.4f, 2.6f, 3.6f, wall)
        drawBox(x, y + 3.25f, z, 5.2f, 0.65f, 4.4f, roof)
        drawShape(PrimShape.CONE, x, y + 4.18f, z, 5.3f, 1.55f, 4.5f, roof)
        drawShape(PrimShape.CYLINDER, x + 1.35f, y + 4.35f, z - 0.8f, 0.62f, 1.25f, 0.62f, Color(0xFF78350F))
        drawBox(x - 1.0f, y + 1.75f, z + 1.84f, 0.96f, 0.96f, 0.14f, Color(0xFFFFE66D), unlit = true)
        drawBox(x + 1.0f, y + 1.18f, z + 1.84f, 0.92f, 1.82f, 0.14f, Color(0xFF5C3D2E))
    }

    private fun drawPalm(x: Float, y: Float, z: Float, t: Float = 0f, phase: Float = 0f) {
        val sway = sin(t * 1.4f + phase) * 0.28f
        // Curved tapering segmented coconut palm trunk + coconuts + 6 arching spherical fronds
        drawShape(PrimShape.CYLINDER, x, y + 1.05f, z, 0.68f, 2.1f, 0.68f, Color(0xFF78350F))
        drawShape(PrimShape.CYLINDER, x + sway * 0.35f + 0.18f, y + 2.75f, z, 0.56f, 2.0f, 0.56f, Color(0xFF92400E))
        drawShape(PrimShape.CYLINDER, x + sway * 0.72f + 0.36f, y + 4.15f, z, 0.44f, 1.5f, 0.44f, Color(0xFFA16207))
        val topX = x + sway + 0.44f
        val topY = y + 4.82f
        drawShape(PrimShape.SPHERE, topX - 0.22f, topY - 0.34f, z + 0.22f, 0.36f, 0.36f, 0.36f, Color(0xFF451A03))
        drawShape(PrimShape.SPHERE, topX + 0.24f, topY - 0.34f, z - 0.20f, 0.36f, 0.36f, 0.36f, Color(0xFF451A03))
        for (fr in 0 until 6) {
            val angDeg = fr * 60f + sway * 14f
            val rad = angDeg * (PI.toFloat() / 180f)
            drawShape(
                PrimShape.SPHERE,
                topX + cos(rad) * 1.45f,
                topY + 0.10f,
                z + sin(rad) * 1.45f,
                2.8f, 0.36f, 0.96f,
                if (fr % 2 == 0) Color(0xFF16A34A) else Color(0xFF22C55E),
                yawDeg = -angDeg
            )
        }
    }

    private fun drawOakTree(x: Float, y: Float, z: Float, leafCol: Color) {
        drawShape(PrimShape.CYLINDER, x, y + 1.45f, z, 0.86f, 2.9f, 0.86f, Color(0xFF5C3D2E))
        drawShape(PrimShape.SPHERE, x, y + 3.45f, z, 3.2f, 2.5f, 3.2f, leafCol)
        drawShape(PrimShape.SPHERE, x - 0.95f, y + 3.05f, z + 0.75f, 2.2f, 1.9f, 2.2f, leafCol)
        drawShape(PrimShape.SPHERE, x + 0.95f, y + 3.15f, z - 0.65f, 2.3f, 2.0f, 2.3f, Color(0xFF22C55E))
    }

    private fun drawPineTree(x: Float, y: Float, z: Float, snowy: Boolean) {
        drawShape(PrimShape.CYLINDER, x, y + 1.0f, z, 0.70f, 2.0f, 0.70f, Color(0xFF4A2E1B))
        val c1 = if (snowy) Color(0xFF1E3A2F) else Color(0xFF14532D)
        val c2 = if (snowy) Color(0xFFE2E8F0) else Color(0xFF166534)
        drawShape(PrimShape.CONE, x, y + 2.5f, z, 3.2f, 2.2f, 3.2f, c1)
        drawShape(PrimShape.CONE, x, y + 3.8f, z, 2.5f, 2.0f, 2.5f, c1)
        drawShape(PrimShape.CONE, x, y + 4.9f, z, 1.7f, 1.6f, 1.7f, c2)
    }

    private fun drawRockCluster(x: Float, y: Float, z: Float, scale: Float, rockCol: Color) {
        drawShape(PrimShape.SPHERE, x, y + 0.35f * scale, z, 1.6f * scale, 1.1f * scale, 1.4f * scale, rockCol)
        drawShape(PrimShape.SPHERE, x + 0.75f * scale, y + 0.22f * scale, z + 0.45f * scale, 1.1f * scale, 0.78f * scale, 1.0f * scale, rockCol)
    }

    private fun drawLantern(x: Float, y: Float, z: Float) {
        drawShape(PrimShape.CYLINDER, x, y + 0.25f, z, 0.16f, 0.50f, 0.16f, Color(0xFF334155))
        val glowScale = 1f + nightFactorGlobal * 0.45f
        val lanternCol = if (nightFactorGlobal > 0.35f) Color(0xFFFFE66D) else Color(0xFFFDE047)
        drawShape(PrimShape.SPHERE, x, y + 0.56f, z, 0.34f * glowScale, 0.42f * glowScale, 0.34f * glowScale, lanternCol, unlit = true)
    }

    private fun drawBoat(px: Float, py: Float, pz: Float, yawDeg: Float, faction: Faction) {
        // Curved sculpted wooden hull + prow + deck trim + cylindrical mast + billowing sail + helmsman
        drawShape(PrimShape.SPHERE, px, py + 0.58f, pz, 6.2f, 1.25f, 3.1f, Color(0xFF7C471E), yawDeg = yawDeg)
        drawShape(PrimShape.CYLINDER, px, py + 1.08f, pz, 5.4f, 0.24f, 2.6f, Color(0xFF9C6644), yawDeg = yawDeg)
        drawShape(PrimShape.CONE, px, py + 1.02f, pz, 1.2f, 1.6f, 1.2f, Color(0xFFFFD166), unlit = true, yawDeg = yawDeg, offsetX = 2.85f)
        drawShape(PrimShape.CYLINDER, px, py + 3.5f, pz, 0.38f, 5.4f, 0.38f, Color(0xFF5C3D2E), yawDeg = yawDeg)
        drawShape(PrimShape.SPHERE, px, py + 4.0f, pz, 0.48f, 3.1f, 3.8f, if (faction == Faction.PIRATE) Color.White else Color(0xFFCAF0F8), yawDeg = yawDeg, offsetX = 0.48f)
        drawShape(PrimShape.CYLINDER, px, py + 1.95f, pz, 0.72f, 1.25f, 0.82f, if (faction == Faction.PIRATE) Color(0xFF0E2C5C) else Color(0xFFF1F5F9), yawDeg = yawDeg, offsetX = -1.5f)
        drawShape(PrimShape.SPHERE, px, py + 2.95f, pz, 0.72f, 0.76f, 0.72f, Color(0xFFF5CBA7), yawDeg = yawDeg, offsetX = -1.5f)
    }

    private fun bindMesh(mesh: Mesh3D) {
        if (boundMesh === mesh) return
        boundMesh = mesh
        mesh.posBuffer.position(0)
        GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 0, mesh.posBuffer)
        mesh.normBuffer.position(0)
        GLES20.glVertexAttribPointer(aNorm, 3, GLES20.GL_FLOAT, false, 0, mesh.normBuffer)
    }

    private fun drawShape(
        shape: PrimShape,
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        color: Color,
        unlit: Boolean = false,
        yawDeg: Float = 0f,
        offsetX: Float = 0f,
        offsetZ: Float = 0f
    ) = drawShape(shape, x, y, z, sx, sy, sz, color, if (unlit) 1f else 0f, yawDeg, offsetX, offsetZ)

    private fun drawShape(
        shape: PrimShape,
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        color: Color,
        unlitMode: Float,
        yawDeg: Float = 0f,
        offsetX: Float = 0f,
        offsetZ: Float = 0f
    ) {
        val targetMesh = when (shape) {
            PrimShape.CUBE -> cubeMesh
            PrimShape.SPHERE -> sphereMesh
            PrimShape.CYLINDER -> cylinderMesh
            PrimShape.CONE -> coneMesh
        }
        drawMeshInstance(targetMesh, x, y, z, sx, sy, sz, color, unlitMode, yawDeg, offsetX, offsetZ)
    }

    private fun drawMeshInstance(
        targetMesh: Mesh3D,
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        color: Color,
        unlitMode: Float,
        yawDeg: Float = 0f,
        offsetX: Float = 0f,
        offsetZ: Float = 0f
    ) {
        bindMesh(targetMesh)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (yawDeg != 0f) Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        if (offsetX != 0f || offsetZ != 0f) Matrix.translateM(modelMatrix, 0, offsetX, 0f, offsetZ)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)

        GLES20.glUniformMatrix4fv(uViewProj, 1, false, viewProjMatrix, 0)
        GLES20.glUniformMatrix4fv(uModel, 1, false, modelMatrix, 0)

        if (activeOutlineThickness > 0f && unlitMode < 0.5f && maxOf(sx, sy, sz) >= 0.18f) {
            GLES20.glCullFace(GLES20.GL_FRONT)
            GLES20.glUniform1f(uOutlineExpand, activeOutlineThickness)
            GLES20.glUniform4f(uColor, 0.06f, 0.06f, 0.09f, color.alpha)
            GLES20.glUniform1f(uUnlit, 2f)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, targetMesh.vertexCount)
            GLES20.glCullFace(GLES20.GL_BACK)
            GLES20.glUniform1f(uOutlineExpand, 0f)
        }

        GLES20.glUniform4f(uColor, color.red, color.green, color.blue, color.alpha)
        GLES20.glUniform1f(uUnlit, unlitMode)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, targetMesh.vertexCount)
    }

    private fun drawBox(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        color: Color,
        unlit: Boolean = false,
        yawDeg: Float = 0f,
        offsetX: Float = 0f,
        offsetZ: Float = 0f
    ) = drawShape(PrimShape.CUBE, x, y, z, sx, sy, sz, color, unlit, yawDeg, offsetX, offsetZ)

    private fun drawVfxBox(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        color: Color,
        unlit: Boolean = false,
        yawDeg: Float = 0f,
        rotX: Float = 0f,
        rotZ: Float = 0f
    ) {
        bindMesh(cubeMesh)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (yawDeg != 0f) Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        if (rotX != 0f) Matrix.rotateM(modelMatrix, 0, rotX, 1f, 0f, 0f)
        if (rotZ != 0f) Matrix.rotateM(modelMatrix, 0, rotZ, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)

        GLES20.glUniformMatrix4fv(uViewProj, 1, false, viewProjMatrix, 0)
        GLES20.glUniformMatrix4fv(uModel, 1, false, modelMatrix, 0)
        GLES20.glUniform1f(uOutlineExpand, 0f)
        GLES20.glUniform4f(uColor, color.red, color.green, color.blue, color.alpha)
        GLES20.glUniform1f(uUnlit, if (unlit) 1f else 0f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, cubeMesh.vertexCount)
    }

    private fun drawQuad(x: Float, y: Float, z: Float, sx: Float, sz: Float, color: Color, unlit: Boolean, yawDeg: Float = 0f) {
        bindMesh(flatQuadMesh)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (yawDeg != 0f) Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, 1f, sz)

        GLES20.glUniformMatrix4fv(uViewProj, 1, false, viewProjMatrix, 0)
        GLES20.glUniformMatrix4fv(uModel, 1, false, modelMatrix, 0)
        GLES20.glUniform1f(uOutlineExpand, 0f)
        GLES20.glUniform4f(uColor, color.red, color.green, color.blue, color.alpha)
        GLES20.glUniform1f(uUnlit, if (unlit) 1f else 0f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, flatQuadMesh.vertexCount)
    }

    private fun smoothStep(edge0: Float, edge1: Float, x: Float): Float {
        if (edge1 <= edge0) return if (x >= edge1) 1f else 0f
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun lerpColor(a: Color, b: Color, t: Float): Color {
        val k = t.coerceIn(0f, 1f)
        return Color(
            red = a.red + (b.red - a.red) * k,
            green = a.green + (b.green - a.green) * k,
            blue = a.blue + (b.blue - a.blue) * k,
            alpha = a.alpha + (b.alpha - a.alpha) * k
        )
    }

    private fun buildProgram(vertSrc: String, fragSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragSrc)
        return GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
            val status = IntArray(1)
            GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, status, 0)
            if (status[0] == 0) {
                Log.e("Game3DRenderer", "Program link failed: ${GLES20.glGetProgramInfoLog(prog)}")
            }
        }
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e("Game3DRenderer", "Shader compile failed: ${GLES20.glGetShaderInfoLog(shader)}")
        }
        return shader
    }

    private class Mesh3D(
        val posBuffer: FloatBuffer,
        val normBuffer: FloatBuffer,
        val vertexCount: Int
    )

    private fun toFloatBuffer(arr: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(arr.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(arr)
            position(0)
        }

    // Verified CCW outward winding on all 6 faces
    private fun buildCubeMesh(): Mesh3D {
        val h = 0.5f
        val p = floatArrayOf(
            -h,-h,h,  h,-h,h,  h,h,h,  -h,-h,h,  h,h,h, -h,h,h,
             h,-h,-h,-h,-h,-h,-h,h,-h,  h,-h,-h,-h,h,-h, h,h,-h,
             h,-h,h,  h,-h,-h, h,h,-h,  h,-h,h,  h,h,-h, h,h,h,
            -h,-h,-h,-h,-h,h, -h,h,h,  -h,-h,-h,-h,h,h, -h,h,-h,
            -h,h,h,   h,h,h,   h,h,-h, -h,h,h,   h,h,-h,-h,h,-h,
            -h,-h,-h, h,-h,-h, h,-h,h, -h,-h,-h, h,-h,h,-h,-h,h
        )
        val n = floatArrayOf(
            0f,0f,1f, 0f,0f,1f, 0f,0f,1f, 0f,0f,1f, 0f,0f,1f, 0f,0f,1f,
            0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,
            1f,0f,0f, 1f,0f,0f, 1f,0f,0f, 1f,0f,0f, 1f,0f,0f, 1f,0f,0f,
            -1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,
            0f,1f,0f, 0f,1f,0f, 0f,1f,0f, 0f,1f,0f, 0f,1f,0f, 0f,1f,0f,
            0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f,0f,-1f,0f
        )
        return Mesh3D(toFloatBuffer(p), toFloatBuffer(n), 36)
    }

    // Verified outward CCW UV sphere bounded inside [-0.5, +0.5]
    private fun buildSphereMesh(stacks: Int, slices: Int): Mesh3D {
        val pos = ArrayList<Float>(stacks * slices * 18)
        val norm = ArrayList<Float>(stacks * slices * 18)
        fun addVert(nx: Float, ny: Float, nz: Float) {
            pos.add(nx * 0.5f); pos.add(ny * 0.5f); pos.add(nz * 0.5f)
            norm.add(nx); norm.add(ny); norm.add(nz)
        }
        for (i in 0 until stacks) {
            val phi0 = i * PI.toFloat() / stacks
            val phi1 = (i + 1) * PI.toFloat() / stacks
            val y0 = cos(phi0); val r0 = sin(phi0)
            val y1 = cos(phi1); val r1 = sin(phi1)
            for (j in 0 until slices) {
                val t0 = j * 2f * PI.toFloat() / slices
                val t1 = (j + 1) * 2f * PI.toFloat() / slices
                val st0 = sin(t0); val ct0 = cos(t0)
                val st1 = sin(t1); val ct1 = cos(t1)

                if (i != stacks - 1) {
                    addVert(r0 * st0, y0, r0 * ct0)
                    addVert(r1 * st0, y1, r1 * ct0)
                    addVert(r1 * st1, y1, r1 * ct1)
                }
                if (i != 0) {
                    addVert(r0 * st0, y0, r0 * ct0)
                    addVert(r1 * st1, y1, r1 * ct1)
                    addVert(r0 * st1, y0, r0 * ct1)
                }
            }
        }
        val pArr = pos.toFloatArray()
        val nArr = norm.toFloatArray()
        return Mesh3D(toFloatBuffer(pArr), toFloatBuffer(nArr), pArr.size / 3)
    }

    // Verified outward CCW capped cylinder bounded inside [-0.5, +0.5]
    private fun buildCylinderMesh(slices: Int): Mesh3D {
        val pos = ArrayList<Float>(slices * 36)
        val norm = ArrayList<Float>(slices * 36)
        val r = 0.5f
        fun addVert(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float) {
            pos.add(x); pos.add(y); pos.add(z)
            norm.add(nx); norm.add(ny); norm.add(nz)
        }
        for (j in 0 until slices) {
            val t0 = j * 2f * PI.toFloat() / slices
            val t1 = (j + 1) * 2f * PI.toFloat() / slices
            val s0 = sin(t0); val c0 = cos(t0)
            val s1 = sin(t1); val c1 = cos(t1)
            val x0 = r * s0; val z0 = r * c0
            val x1 = r * s1; val z1 = r * c1

            // Side quad (CCW outward)
            addVert(x0, 0.5f, z0, s0, 0f, c0)
            addVert(x0, -0.5f, z0, s0, 0f, c0)
            addVert(x1, -0.5f, z1, s1, 0f, c1)

            addVert(x0, 0.5f, z0, s0, 0f, c0)
            addVert(x1, -0.5f, z1, s1, 0f, c1)
            addVert(x1, 0.5f, z1, s1, 0f, c1)

            // Top cap (+Y)
            addVert(0f, 0.5f, 0f, 0f, 1f, 0f)
            addVert(x0, 0.5f, z0, 0f, 1f, 0f)
            addVert(x1, 0.5f, z1, 0f, 1f, 0f)

            // Bottom cap (-Y)
            addVert(0f, -0.5f, 0f, 0f, -1f, 0f)
            addVert(x1, -0.5f, z1, 0f, -1f, 0f)
            addVert(x0, -0.5f, z0, 0f, -1f, 0f)
        }
        val pArr = pos.toFloatArray()
        val nArr = norm.toFloatArray()
        return Mesh3D(toFloatBuffer(pArr), toFloatBuffer(nArr), pArr.size / 3)
    }

    // Capless cylinder wall for 360-degree sky backdrop (no interior caps to occlude elevated cameras)
    private fun buildOpenCylinderMesh(slices: Int): Mesh3D {
        val pos = ArrayList<Float>(slices * 18)
        val norm = ArrayList<Float>(slices * 18)
        val r = 0.5f
        fun addVert(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float) {
            pos.add(x); pos.add(y); pos.add(z)
            norm.add(nx); norm.add(ny); norm.add(nz)
        }
        for (j in 0 until slices) {
            val t0 = j * 2f * PI.toFloat() / slices
            val t1 = (j + 1) * 2f * PI.toFloat() / slices
            val s0 = sin(t0); val c0 = cos(t0)
            val s1 = sin(t1); val c1 = cos(t1)
            val x0 = r * s0; val z0 = r * c0
            val x1 = r * s1; val z1 = r * c1

            addVert(x0, 0.5f, z0, s0, 0f, c0)
            addVert(x0, -0.5f, z0, s0, 0f, c0)
            addVert(x1, -0.5f, z1, s1, 0f, c1)

            addVert(x0, 0.5f, z0, s0, 0f, c0)
            addVert(x1, -0.5f, z1, s1, 0f, c1)
            addVert(x1, 0.5f, z1, s1, 0f, c1)
        }
        val pArr = pos.toFloatArray()
        val nArr = norm.toFloatArray()
        return Mesh3D(toFloatBuffer(pArr), toFloatBuffer(nArr), pArr.size / 3)
    }

    // Verified outward CCW cone bounded inside [-0.5, +0.5]
    private fun buildConeMesh(slices: Int): Mesh3D {
        val pos = ArrayList<Float>(slices * 18)
        val norm = ArrayList<Float>(slices * 18)
        val r = 0.5f
        val nr = 0.894427f
        val ny = 0.447214f
        fun addVert(x: Float, y: Float, z: Float, nx: Float, nyVal: Float, nz: Float) {
            pos.add(x); pos.add(y); pos.add(z)
            norm.add(nx); norm.add(nyVal); norm.add(nz)
        }
        for (j in 0 until slices) {
            val t0 = j * 2f * PI.toFloat() / slices
            val t1 = (j + 1) * 2f * PI.toFloat() / slices
            val tm = (t0 + t1) * 0.5f
            val s0 = sin(t0); val c0 = cos(t0)
            val s1 = sin(t1); val c1 = cos(t1)
            val sm = sin(tm); val cm = cos(tm)

            // Side face (CCW outward)
            addVert(0f, 0.5f, 0f, sm * nr, ny, cm * nr)
            addVert(r * s0, -0.5f, r * c0, s0 * nr, ny, c0 * nr)
            addVert(r * s1, -0.5f, r * c1, s1 * nr, ny, c1 * nr)

            // Bottom cap (-Y)
            addVert(0f, -0.5f, 0f, 0f, -1f, 0f)
            addVert(r * s1, -0.5f, r * c1, 0f, -1f, 0f)
            addVert(r * s0, -0.5f, r * c0, 0f, -1f, 0f)
        }
        val pArr = pos.toFloatArray()
        val nArr = norm.toFloatArray()
        return Mesh3D(toFloatBuffer(pArr), toFloatBuffer(nArr), pArr.size / 3)
    }

    // Horizontal quad facing +Y (CCW from above)
    private fun buildFlatQuadMesh(): Mesh3D {
        val p = floatArrayOf(
            -0.5f, 0f, -0.5f, -0.5f, 0f, 0.5f,  0.5f, 0f, 0.5f,
            -0.5f, 0f, -0.5f,  0.5f, 0f, 0.5f,  0.5f, 0f, -0.5f
        )
        val n = floatArrayOf(
            0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f,
            0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f
        )
        return Mesh3D(toFloatBuffer(p), toFloatBuffer(n), 6)
    }

    companion object {
        const val WORLD_SCALE = 1f / 26f
        const val CULL_NPC_DIST_GL = 46f

        private val VERT_SHADER = """
            uniform mat4 uViewProj;
            uniform mat4 uModel;
            uniform float uOutlineExpand;
            attribute vec4 aPosition;
            attribute vec3 aNormal;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            vec3 safeNorm(vec3 v) {
                float d = dot(v, v);
                return d > 1e-6 ? v * inversesqrt(d) : vec3(0.0, 1.0, 0.0);
            }
            void main() {
                vec4 worldPos = uModel * aPosition;
                vec3 worldNorm = safeNorm((uModel * vec4(aNormal, 0.0)).xyz);
                if (uOutlineExpand > 0.0) {
                    vec3 expandDir = safeNorm((uModel * vec4(safeNorm(aPosition.xyz), 0.0)).xyz);
                    worldPos.xyz += expandDir * uOutlineExpand;
                }
                vWorldPos = worldPos.xyz;
                vNormal = worldNorm;
                gl_Position = uViewProj * worldPos;
            }
        """.trimIndent()

        private val FRAG_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            uniform float uUnlit;
            uniform vec3 uCamPos;
            uniform vec3 uFogColor;
            uniform vec3 uLightDir;
            uniform vec3 uSunColor;
            uniform vec3 uShadowColor;
            uniform vec3 uRimColor;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            vec3 safeNormF(vec3 v) {
                float d = dot(v, v);
                return d > 1e-6 ? v * inversesqrt(d) : vec3(0.0, 1.0, 0.0);
            }
            void main() {
                if (uUnlit > 1.5) {
                    gl_FragColor = uColor;
                    return;
                }
                float dist = length(uCamPos - vWorldPos);
                float fog = clamp((dist - 62.0) / 118.0, 0.0, 0.55);
                if (uUnlit > 0.5) {
                    vec3 emissive = mix(uColor.rgb, uFogColor, fog * 0.30);
                    gl_FragColor = vec4(emissive, uColor.a);
                    return;
                }
                vec3 N = safeNormF(vNormal);
                vec3 L = safeNormF(uLightDir);
                vec3 V = safeNormF(uCamPos - vWorldPos);
                vec3 H = safeNormF(L + V);

                float ndl = dot(N, L);
                float bandMid = smoothstep(-0.10, -0.02, ndl);
                float bandHi = smoothstep(0.32, 0.40, ndl);
                vec3 midLight = mix(uShadowColor, uSunColor, 0.62);
                vec3 hiLight = uSunColor * 1.12;
                vec3 lightCol = mix(uShadowColor, midLight, bandMid);
                lightCol = mix(lightCol, hiLight, bandHi);

                float spec = smoothstep(0.92, 0.96, max(dot(N, H), 0.0)) * 0.28;
                float fresnel = pow(1.0 - max(dot(N, V), 0.0), 3.0);
                float rim = smoothstep(0.38, 0.62, fresnel) * (0.28 + 0.72 * max(ndl, 0.0));

                float luma = dot(uColor.rgb, vec3(0.299, 0.587, 0.114));
                vec3 vivid = clamp(mix(vec3(luma), uColor.rgb, 1.14), 0.0, 1.0);
                vec3 baseCol = clamp(vivid * lightCol + uRimColor * (rim * 0.26) + uSunColor * spec, 0.0, 1.0);

                vec3 finalRgb = mix(baseCol, uFogColor, fog);
                gl_FragColor = vec4(finalRgb, uColor.a);
            }
        """.trimIndent()
    }
}
