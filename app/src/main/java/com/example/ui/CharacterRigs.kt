package com.example.ui

import androidx.compose.ui.graphics.Color
import com.example.game.EnemyEntity
import com.example.game.FruitDef
import com.example.game.GameCatalog
import com.example.game.GameWorldSnapshot
import com.example.game.WeaponSlot
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class NpcSkinProfile(
    val id: String,
    val coat: Color,
    val trim: Color,
    val skin: Color,
    val hair: Color,
    val hat: String,
    val scale: Float
)

object CharacterRigs {

    val NPC_SKINS: Map<String, NpcSkinProfile> = mapOf(
        "boss" to NpcSkinProfile("boss", Color(0xFF7F1D1D), Color(0xFFFACC15), Color(0xFFF5CBA7), Color(0xFF1F2937), "crown", 1.32f),
        "marine" to NpcSkinProfile("marine", Color(0xFFF8FAFC), Color(0xFF0284C7), Color(0xFFF6D0B1), Color(0xFF0F172A), "cap", 1.04f),
        "undead" to NpcSkinProfile("undead", Color(0xFF312E81), Color(0xFFA78BFA), Color(0xFFCBD5E1), Color(0xFFE2E8F0), "hood", 1.02f),
        "beast" to NpcSkinProfile("beast", Color(0xFF78350F), Color(0xFFFBBF24), Color(0xFF92400E), Color(0xFF451A03), "ears", 1.12f),
        "sky" to NpcSkinProfile("sky", Color(0xFFE0F2FE), Color(0xFF38BDF8), Color(0xFFFCE2C4), Color(0xFFFEF08A), "halo", 1.04f),
        "fishman" to NpcSkinProfile("fishman", Color(0xFF0F766E), Color(0xFF2DD4BF), Color(0xFF3B9D96), Color(0xFF134E4A), "fin", 1.08f),
        "treats" to NpcSkinProfile("treats", Color(0xFFDB2777), Color(0xFFFEF08A), Color(0xFFFBD5DC), Color(0xFFF472B6), "chef", 1.03f),
        "pirate" to NpcSkinProfile("pirate", Color(0xFF991B1B), Color(0xFFF59E0B), Color(0xFFF2C6A0), Color(0xFF1E293B), "bandana", 1.00f)
    )

    private val BOSS_RE = Regex("Boss|Lord|King|Prince|Admiral|Warden|Reaper|Beard|Tyrant|God", RegexOption.IGNORE_CASE)
    private val MARINE_RE = Regex("Marine|Officer|Trainee|Commodore|Subordinate|Guard", RegexOption.IGNORE_CASE)
    private val UNDEAD_RE = Regex("Zombie|Skeleton|Vampire|Soul", RegexOption.IGNORE_CASE)
    private val BEAST_RE = Regex("Monkey|Gorilla|Yeti|Dragon|Wolf|Beast", RegexOption.IGNORE_CASE)
    private val SKY_RE = Regex("Sky|Thunder|Cloud|Isle", RegexOption.IGNORE_CASE)
    private val FISHMAN_RE = Regex("Fish|Sea|Reef|Deep|Tide", RegexOption.IGNORE_CASE)
    private val TREATS_RE = Regex("Cookie|Cake|Baking|Peanut|Ice Cream", RegexOption.IGNORE_CASE)

    fun getNpcSkin(name: String, isBoss: Boolean): NpcSkinProfile = when {
        isBoss || BOSS_RE.containsMatchIn(name) -> NPC_SKINS.getValue("boss")
        MARINE_RE.containsMatchIn(name) -> NPC_SKINS.getValue("marine")
        UNDEAD_RE.containsMatchIn(name) -> NPC_SKINS.getValue("undead")
        BEAST_RE.containsMatchIn(name) -> NPC_SKINS.getValue("beast")
        SKY_RE.containsMatchIn(name) -> NPC_SKINS.getValue("sky")
        FISHMAN_RE.containsMatchIn(name) -> NPC_SKINS.getValue("fishman")
        TREATS_RE.containsMatchIn(name) -> NPC_SKINS.getValue("treats")
        else -> NPC_SKINS.getValue("pirate")
    }

    /**
     * Sculpted, lifelike Meta Knight / Heroic Warrior 3D rig with articulated limbs,
     * contoured chestplate, rounded shoulder pauldrons, flowing layered cape, smooth curved helm,
     * conical horns, and detailed weapon / fruit geometry.
     */
    fun drawMetaKnightPlayer3D(
        snap: GameWorldSnapshot,
        fruit: FruitDef?,
        px: Float,
        py: Float,
        pz: Float,
        pYawDeg: Float,
        scale: Float,
        runFactor: Float,
        t: Float,
        drawShape: ShapeDrawFn
    ) {
        val hitFlash = snap.playerHitFlash > 0f
        val aura = snap.auraEnabled
        val v3 = snap.raceV3Timer > 0f
        val isBeast = fruit?.category == com.example.game.FruitCategory.BEAST
        val bob = sin(t * (3.5f + runFactor * 7f)) * (0.04f + runFactor * 0.09f) * scale
        val capeWave = sin(t * 4.5f) * (0.18f + runFactor * 0.34f) * scale
        val legSwing = sin(snap.walkPhase * 4f) * 0.42f * scale
        val atkActive = snap.attackAnimTimer > 0f
        val armSwing = if (atkActive) 0.95f * scale else -legSwing * 0.42f

        fun col(c: Color): Color = if (hitFlash) Color.White else c
        fun sph(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, c: Color, unlit: Boolean = false, yaw: Float = pYawDeg, ox: Float = 0f, oz: Float = 0f) =
            drawShape(PrimShape.SPHERE, x, y, z, sx, sy, sz, c, unlit, yaw, ox, oz)
        fun cyl(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, c: Color, unlit: Boolean = false, yaw: Float = pYawDeg, ox: Float = 0f, oz: Float = 0f) =
            drawShape(PrimShape.CYLINDER, x, y, z, sx, sy, sz, c, unlit, yaw, ox, oz)
        fun cone(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, c: Color, unlit: Boolean = false, yaw: Float = pYawDeg, ox: Float = 0f, oz: Float = 0f) =
            drawShape(PrimShape.CONE, x, y, z, sx, sy, sz, c, unlit, yaw, ox, oz)
        fun box(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float, c: Color, unlit: Boolean = false, yaw: Float = pYawDeg, ox: Float = 0f, oz: Float = 0f) =
            drawShape(PrimShape.CUBE, x, y, z, sx, sy, sz, c, unlit, yaw, ox, oz)

        val capeOuter = col(if (aura) Color(0xFF1E1B4B) else Color(0xFF312E81))
        val capeEdge = col(Color(0xFF0F172A))
        val capeInner = col(Color(0xFF7C3AED))
        val armorMain = col(when {
            aura -> Color(0xFF4F46E5)
            v3 -> Color(0xFFEAB308)
            else -> Color(0xFF1D4ED8)
        })
        val armorDeep = col(if (aura) Color(0xFF1E1B4B) else Color(0xFF172554))
        val pauldronCol = col(if (aura) Color(0xFF818CF8) else Color(0xFF93C5FD))
        val silverHelm = col(Color(0xFFE2E8F0))
        val helmShade = col(Color(0xFF94A3B8))
        val visorDark = col(Color(0xFF090D16))
        val gold = col(Color(0xFFFACC15))
        val eyeGlow = col(if (snap.instinctEnabled) Color(0xFF38BDF8) else Color(0xFFFDE047))
        val gloveCol = col(Color(0xFF60A5FA))

        // 1. Flowing sculpted back cape with rounded shoulder drape & folds
        cyl(px, py + 2.08f * scale + bob * 0.5f, pz, 0.42f * scale, 0.34f * scale, 1.38f * scale, capeOuter, false, pYawDeg, -0.34f * scale, 0f)
        box(px, py + 1.56f * scale + bob * 0.45f, pz, 0.18f * scale, 1.48f * scale, 1.42f * scale, capeOuter, false, pYawDeg, -0.66f * scale, capeWave * 0.32f)
        box(px, py + 0.94f * scale + bob * 0.25f, pz, 0.16f * scale, 1.12f * scale, 1.72f * scale, capeEdge, false, pYawDeg, -0.98f * scale + capeWave * 0.22f, capeWave * 0.55f)
        box(px, py + 1.42f * scale + bob * 0.35f, pz, 0.12f * scale, 0.98f * scale, 0.88f * scale, capeInner, false, pYawDeg, -0.54f * scale, capeWave * 0.22f)

        // 2. Articulated anatomical legs (thighs, knees, tapered greaves, sculpted boots)
        for (side in listOf(-1f, 1f)) {
            val lSw = if (side < 0f) legSwing else -legSwing
            val zOff = side * 0.26f * scale
            // Thigh
            cyl(px, py + 0.88f * scale, pz, 0.38f * scale, 0.56f * scale, 0.38f * scale, armorDeep, false, pYawDeg, lSw * 0.65f, zOff)
            // Knee guard
            sph(px, py + 0.62f * scale, pz, 0.36f * scale, 0.28f * scale, 0.36f * scale, pauldronCol, false, pYawDeg, lSw * 0.88f + 0.04f * scale, zOff)
            // Shin / Greave
            cyl(px, py + 0.36f * scale, pz, 0.34f * scale, 0.54f * scale, 0.34f * scale, armorDeep, false, pYawDeg, lSw, zOff)
            // Sculpted leather-iron boot + toe cap
            sph(px, py + 0.14f * scale, pz, 0.56f * scale, 0.26f * scale, 0.38f * scale, col(Color(0xFF2563EB)), false, pYawDeg, lSw + 0.10f * scale, zOff)
        }

        // 3. Anatomical contoured torso, waist belt & golden clasp
        cyl(px, py + 1.32f * scale + bob, pz, 0.64f * scale, 0.44f * scale, 0.92f * scale, armorDeep, false, pYawDeg, 0f, 0f)
        cyl(px, py + 1.78f * scale + bob, pz, 0.78f * scale, 0.86f * scale, 1.12f * scale, armorMain, false, pYawDeg, 0f, 0f)
        sph(px, py + 1.88f * scale + bob, pz, 0.82f * scale, 0.68f * scale, 1.16f * scale, armorMain, false, pYawDeg, 0.06f * scale, 0f)
        // Gold waist belt + center buckle orb
        cyl(px, py + 1.24f * scale + bob, pz, 0.72f * scale, 0.18f * scale, 1.00f * scale, gold, false, pYawDeg, 0f, 0f)
        sph(px, py + 1.24f * scale + bob, pz, 0.22f * scale, 0.24f * scale, 0.28f * scale, Color(0xFFFEF08A), true, pYawDeg, 0.36f * scale, 0f)

        // 4. Rounded shoulder pauldrons & articulated arms (upper arm, elbow, gauntlet, fist)
        for (side in listOf(-1f, 1f)) {
            val aSw = if (side < 0f) -legSwing * 0.4f else armSwing * 0.45f
            val zShoulder = side * 0.74f * scale
            // Sculpted pauldron dome
            sph(px, py + 2.16f * scale + bob, pz, 0.56f * scale, 0.50f * scale, 0.54f * scale, pauldronCol, false, pYawDeg, 0f, zShoulder)
            // Upper arm
            cyl(px, py + 1.82f * scale + bob, pz, 0.30f * scale, 0.46f * scale, 0.30f * scale, armorDeep, false, pYawDeg, aSw * 0.45f, side * 0.78f * scale)
            // Elbow joint
            sph(px, py + 1.60f * scale + bob, pz, 0.30f * scale, 0.26f * scale, 0.30f * scale, armorMain, false, pYawDeg, aSw * 0.72f, side * 0.80f * scale)
            // Forearm gauntlet
            cyl(px, py + 1.42f * scale + bob, pz, 0.34f * scale, 0.42f * scale, 0.34f * scale, gloveCol, false, pYawDeg, aSw * 0.92f + 0.08f * scale, side * 0.82f * scale)
            // Armored fist
            sph(px, py + 1.20f * scale + bob, pz, 0.36f * scale, 0.32f * scale, 0.36f * scale, pauldronCol, false, pYawDeg, aSw + 0.14f * scale, side * 0.84f * scale)
        }

        // 5. Neck + smooth spherical Meta Knight helmet, tapered conical horns, dark curved visor & luminous eyes
        cyl(px, py + 2.34f * scale + bob * 0.9f, pz, 0.34f * scale, 0.26f * scale, 0.34f * scale, armorDeep, false, pYawDeg, 0f, 0f)
        val headY = py + 2.82f * scale + bob * 0.85f
        sph(px, headY, pz, 0.96f * scale, 0.92f * scale, 0.98f * scale, silverHelm, false, pYawDeg, 0f, 0f)
        // Crown ridge
        sph(px, headY + 0.28f * scale, pz, 0.78f * scale, 0.42f * scale, 0.78f * scale, helmShade, false, pYawDeg, -0.02f * scale, 0f)
        // Tapered conical horns
        cone(px, headY + 0.62f * scale, pz, 0.28f * scale, 0.72f * scale, 0.24f * scale, silverHelm, false, pYawDeg, -0.06f * scale, -0.46f * scale)
        cone(px, headY + 0.62f * scale, pz, 0.28f * scale, 0.72f * scale, 0.24f * scale, silverHelm, false, pYawDeg, -0.06f * scale, 0.46f * scale)
        // Curved dark face visor + bright visor eyes
        sph(px, headY - 0.04f * scale, pz, 0.24f * scale, 0.44f * scale, 0.74f * scale, visorDark, true, pYawDeg, 0.40f * scale, 0f)
        sph(px, headY - 0.02f * scale, pz, 0.14f * scale, 0.22f * scale, 0.14f * scale, eyeGlow, true, pYawDeg, 0.48f * scale, -0.18f * scale)
        sph(px, headY - 0.02f * scale, pz, 0.14f * scale, 0.22f * scale, 0.14f * scale, eyeGlow, true, pYawDeg, 0.48f * scale, 0.18f * scale)

        // Optional Beast wings when holding untransformed Beast fruit
        if (isBeast) {
            val flap = sin(t * 9f) * 0.42f * scale
            val wingCol = fruit?.elementColor ?: gold
            sph(px, py + 2.35f * scale + flap, pz, 0.24f * scale, 1.32f * scale, 1.72f * scale, wingCol, true, pYawDeg, -0.82f * scale, -1.25f * scale)
            sph(px, py + 2.35f * scale + flap, pz, 0.24f * scale, 1.32f * scale, 1.72f * scale, wingCol, true, pYawDeg, -0.82f * scale, 1.25f * scale)
        }

        // 6. Detailed Weapon / Gun / Orbiting Devil Fruit
        when {
            snap.activeSlot == WeaponSlot.GUN -> {
                val gun = GameCatalog.gunById(snap.equippedGunId)
                cyl(px, py + 1.62f * scale + bob, pz, 0.22f * scale, 1.54f * scale, 0.22f * scale, col(Color(0xFF475569)), false, pYawDeg, 1.34f * scale, 0.86f * scale)
                box(px, py + 1.62f * scale + bob, pz, 1.48f * scale, 0.20f * scale, 0.18f * scale, col(Color(0xFF334155)), false, pYawDeg, 1.36f * scale, 0.86f * scale)
                sph(px, py + 1.66f * scale + bob, pz, 0.30f * scale, 0.22f * scale, 0.22f * scale, gun.bulletColor, true, pYawDeg, 2.08f * scale, 0.86f * scale)
                box(px, py + 1.36f * scale + bob, pz, 0.34f * scale, 0.38f * scale, 0.20f * scale, col(Color(0xFF78350F)), false, pYawDeg, 0.84f * scale, 0.86f * scale)
            }
            snap.activeSlot == WeaponSlot.FRUIT && fruit != null && !fruit.hasSwordM1 -> {
                val fy = py + 1.88f * scale + bob + sin(t * 6f) * 0.12f
                sph(px, fy, pz, 0.64f * scale, 0.64f * scale, 0.64f * scale, fruit.elementColor, true, t * 110f, 1.22f * scale, 0.90f * scale)
                sph(px, fy + 0.08f * scale, pz, 0.68f * scale, 0.20f * scale, 0.68f * scale, fruit.accentColor, true, -t * 90f, 1.22f * scale, 0.90f * scale)
                cyl(px, fy + 0.42f * scale, pz, 0.12f * scale, 0.28f * scale, 0.12f * scale, Color(0xFF16A34A), true, t * 110f, 1.22f * scale, 0.90f * scale)
            }
            else -> {
                val swingFrac = if (atkActive) (1f - (snap.attackAnimTimer / 0.22f).coerceIn(0f, 1f)) else 0f
                val swingDir = if (snap.comboStep % 2 == 0) 1f else -1f
                val bladeYaw = pYawDeg + (if (atkActive) (-60f + swingFrac * 120f) * swingDir else -12f)
                val isElementalBlade = snap.activeSlot == WeaponSlot.FRUIT && fruit?.hasSwordM1 == true
                val hiltCol = if (isElementalBlade) (fruit?.accentColor ?: gold) else gold
                val bladeBase = when {
                    isElementalBlade -> fruit?.elementColor ?: Color(0xFFFEF08A)
                    aura -> Color(0xFF312E81)
                    else -> Color(0xFFE2E8F0)
                }
                val bladeTip = when {
                    isElementalBlade -> Color.White
                    aura -> Color(0xFF818CF8)
                    else -> Color(0xFFFEF9C3)
                }
                sph(px, py + 1.56f * scale + bob, pz, 0.24f * scale, 0.24f * scale, 0.24f * scale, hiltCol, true, bladeYaw, 0.56f * scale, 0.88f * scale)
                box(px, py + 1.56f * scale + bob, pz, 0.52f * scale, 0.14f * scale, 0.14f * scale, hiltCol, true, bladeYaw, 0.72f * scale, 0.88f * scale)
                box(px, py + 1.56f * scale + bob, pz, 0.20f * scale, 0.76f * scale, 0.22f * scale, hiltCol, true, bladeYaw, 1.00f * scale, 0.88f * scale)
                box(px, py + 1.56f * scale + bob, pz, 1.78f * scale, 0.24f * scale, 0.12f * scale, bladeBase, true, bladeYaw, 1.98f * scale, 0.88f * scale)
                sph(px, py + 1.56f * scale + bob, pz, 0.92f * scale, 0.18f * scale, 0.10f * scale, bladeTip, true, bladeYaw, 3.16f * scale, 0.88f * scale)
            }
        }
    }

    /**
     * Lifelike, anatomically proportioned Enemy & Boss characters for all 8 biome archetypes
     * (human limbs, boots, contoured jackets/armor, rounded heads with facial features/beards,
     * sculpted hats/horns/halos/wings, and archetype weapons).
     */
    fun drawSkinnedNpc3D(
        e: EnemyEntity,
        ex: Float,
        ez: Float,
        t: Float,
        drawShape: ShapeDrawFn
    ) {
        val skinCfg = getNpcSkin(e.name, e.isBoss)
        val isBossScale = skinCfg.id == "boss" || e.isBoss
        val s = if (e.isBoss) maxOf(skinCfg.scale, 1.72f) else skinCfg.scale
        val baseH = if (e.isBoss) 2.38f else 1.48f
        val bob = abs(sin(t * 6f + e.id)) * 0.12f * s
        val lungeAmt = if (e.lungeTimer > 0f) (e.lungeTimer / 0.25f) * 1.15f * s else 0f
        val exL = ex + cos(e.facingAngle) * lungeAmt
        val ezL = ez + sin(e.facingAngle) * lungeAmt
        val h = baseH + bob
        val yawDeg = -e.facingAngle * 180f / PI.toFloat()
        val swing = sin(t * 5f + e.id) * 0.32f * s
        val armRaise = if (e.telegraphTimer > 0f) 0.48f * s else 0f

        val flash = e.hurtFlash > 0f
        fun col(c: Color): Color = if (flash) Color.White else c
        val coatCol = col(skinCfg.coat)
        val trimCol = col(skinCfg.trim)
        val headCol = col(skinCfg.skin)
        val hairCol = col(skinCfg.hair)
        val pantCol = col(when (skinCfg.id) {
            "marine" -> Color(0xFF1E3A8A)
            "sky" -> Color(0xFFCBD5E1)
            "treats" -> Color(0xFF831843)
            "fishman" -> Color(0xFF134E4A)
            else -> Color(0xFF1E293B)
        })
        val bootCol = col(Color(0xFF292524))

        fun sph(y: Float, sx: Float, sy: Float, sz: Float, c: Color, unlit: Boolean = false, yaw: Float = yawDeg, ox: Float = 0f, oz: Float = 0f) =
            drawShape(PrimShape.SPHERE, exL, y, ezL, sx, sy, sz, c, unlit, yaw, ox, oz)
        fun cyl(y: Float, sx: Float, sy: Float, sz: Float, c: Color, unlit: Boolean = false, yaw: Float = yawDeg, ox: Float = 0f, oz: Float = 0f) =
            drawShape(PrimShape.CYLINDER, exL, y, ezL, sx, sy, sz, c, unlit, yaw, ox, oz)
        fun cone(y: Float, sx: Float, sy: Float, sz: Float, c: Color, unlit: Boolean = false, yaw: Float = yawDeg, ox: Float = 0f, oz: Float = 0f) =
            drawShape(PrimShape.CONE, exL, y, ezL, sx, sy, sz, c, unlit, yaw, ox, oz)
        fun box(y: Float, sx: Float, sy: Float, sz: Float, c: Color, unlit: Boolean = false, yaw: Float = yawDeg, ox: Float = 0f, oz: Float = 0f) =
            drawShape(PrimShape.CUBE, exL, y, ezL, sx, sy, sz, c, unlit, yaw, ox, oz)

        // 1. Articulated human/creature legs + leather boots
        for (side in listOf(-1f, 1f)) {
            val lSw = if (side < 0f) swing else -swing
            val zOff = side * 0.25f * s
            cyl(h + 0.86f * s, 0.36f * s, 0.56f * s, 0.36f * s, pantCol, false, yawDeg, lSw * 0.65f, zOff)
            sph(h + 0.60f * s, 0.32f * s, 0.26f * s, 0.32f * s, pantCol, false, yawDeg, lSw * 0.88f, zOff)
            cyl(h + 0.36f * s, 0.30f * s, 0.52f * s, 0.30f * s, bootCol, false, yawDeg, lSw, zOff)
            sph(h + 0.14f * s, 0.50f * s, 0.24f * s, 0.34f * s, bootCol, false, yawDeg, lSw + 0.10f * s, zOff)
        }

        // 2. Sculpted torso, tailored jacket/vest, waist belt & chest collar
        cyl(h + 1.24f * s, 0.64f * s, 0.40f * s, 0.88f * s, pantCol, false, yawDeg, 0f, 0f)
        cyl(h + 1.72f * s, 0.72f * s, 0.92f * s, 1.06f * s, coatCol, false, yawDeg, 0f, 0f)
        sph(h + 1.84f * s, 0.76f * s, 0.68f * s, 1.10f * s, coatCol, false, yawDeg, 0.04f * s, 0f)
        // Waist sash / belt + front coat trim
        cyl(h + 1.24f * s, 0.70f * s, 0.18f * s, 0.96f * s, trimCol, isBossScale, yawDeg, 0f, 0f)
        box(h + 1.74f * s, 0.14f * s, 0.82f * s, 0.24f * s, trimCol, isBossScale, yawDeg, 0.34f * s, 0f)
        if (isBossScale) {
            // Flowing boss commander cape on shoulders
            box(h + 1.54f * s, 0.16f * s, 1.62f * s, 1.24f * s, coatCol, false, yawDeg, -0.46f * s, 0f)
            sph(h + 2.18f * s, 0.52f * s, 0.40f * s, 0.52f * s, trimCol, true, yawDeg, 0f, -0.66f * s)
            sph(h + 2.18f * s, 0.52f * s, 0.40f * s, 0.52f * s, trimCol, true, yawDeg, 0f, 0.66f * s)
        }

        // 3. Articulated arms (shoulders, upper arms, elbows, forearms, fists)
        for (side in listOf(-1f, 1f)) {
            val aSw = if (side < 0f) -swing * 0.5f else swing * 0.5f
            val zS = side * 0.72f * s
            sph(h + 2.08f * s + armRaise, 0.40f * s, 0.38f * s, 0.40f * s, coatCol, false, yawDeg, 0f, zS)
            cyl(h + 1.76f * s + armRaise, 0.30f * s, 0.48f * s, 0.30f * s, coatCol, false, yawDeg, aSw * 0.55f, side * 0.74f * s)
            sph(h + 1.52f * s + armRaise, 0.28f * s, 0.24f * s, 0.28f * s, coatCol, false, yawDeg, aSw * 0.78f, side * 0.74f * s)
            cyl(h + 1.32f * s + armRaise, 0.26f * s, 0.44f * s, 0.26f * s, coatCol, false, yawDeg, aSw * 0.95f, side * 0.76f * s)
            sph(h + 1.08f * s + armRaise, 0.30f * s, 0.28f * s, 0.30f * s, headCol, false, yawDeg, aSw + 0.06f * s, side * 0.76f * s)
        }

        // 4. Neck, sculpted realistic head, nose, jawline & eyes
        cyl(h + 2.26f * s, 0.30f * s, 0.24f * s, 0.30f * s, headCol, false, yawDeg, 0f, 0f)
        sph(h + 2.68f * s, 0.80f * s, 0.86f * s, 0.78f * s, headCol, false, yawDeg, 0f, 0f)
        // Subtle jawline/chin + nose bridge
        sph(h + 2.48f * s, 0.54f * s, 0.34f * s, 0.56f * s, headCol, false, yawDeg, 0.12f * s, 0f)
        sph(h + 2.66f * s, 0.22f * s, 0.16f * s, 0.14f * s, headCol, false, yawDeg, 0.40f * s, 0f)
        // Expressive eyes + brow
        val eyeCol = if (e.isBoss) Color(0xFFFACC15) else if (skinCfg.id == "undead") Color(0xFFA855F7) else Color(0xFF0F172A)
        sph(h + 2.74f * s, 0.12f * s, 0.14f * s, 0.14f * s, Color.White, true, yawDeg, 0.36f * s, -0.16f * s)
        sph(h + 2.74f * s, 0.12f * s, 0.14f * s, 0.14f * s, Color.White, true, yawDeg, 0.36f * s, 0.16f * s)
        sph(h + 2.74f * s, 0.10f * s, 0.10f * s, 0.09f * s, eyeCol, true, yawDeg, 0.40f * s, -0.16f * s)
        sph(h + 2.74f * s, 0.10f * s, 0.10f * s, 0.09f * s, eyeCol, true, yawDeg, 0.40f * s, 0.16f * s)
        box(h + 2.84f * s, 0.10f * s, 0.06f * s, 0.50f * s, hairCol, false, yawDeg, 0.38f * s, 0f)

        // Hair cap & character beard/mustache where fitting
        if (skinCfg.hat != "hood" && skinCfg.hat != "fin") {
            sph(h + 2.90f * s, 0.82f * s, 0.46f * s, 0.80f * s, hairCol, false, yawDeg, -0.04f * s, 0f)
        }
        if (skinCfg.id == "boss" || skinCfg.id == "pirate") {
            sph(h + 2.46f * s, 0.46f * s, 0.34f * s, 0.58f * s, hairCol, false, yawDeg, 0.24f * s, 0f)
        }

        // 5. Held archetype weapon in right hand
        val weapX = swing * 0.5f + 0.48f * s
        val weapY = h + 1.24f * s + armRaise
        when (skinCfg.id) {
            "boss" -> {
                // Ornate gilded broadsword / warblade
                cyl(weapY, 0.14f * s, 0.40f * s, 0.14f * s, trimCol, true, yawDeg, weapX - 0.18f * s, 0.78f * s)
                box(weapY + 0.26f * s, 1.56f * s, 0.26f * s, 0.10f * s, Color(0xFFE2E8F0), true, yawDeg, weapX + 0.48f * s, 0.78f * s)
                sph(weapY + 0.26f * s, 0.62f * s, 0.22f * s, 0.08f * s, trimCol, true, yawDeg, weapX + 1.24f * s, 0.78f * s)
            }
            "marine" -> {
                // Naval rifle / saber
                box(weapY + 0.22f * s, 1.26f * s, 0.16f * s, 0.10f * s, Color(0xFFCBD5E1), false, yawDeg, weapX + 0.38f * s, 0.78f * s)
                box(weapY + 0.18f * s, 0.20f * s, 0.34f * s, 0.16f * s, trimCol, false, yawDeg, weapX - 0.04f * s, 0.78f * s)
            }
            "beast" -> {
                // Heavy iron-studded club
                cyl(weapY + 0.28f * s, 0.24f * s, 1.18f * s, 0.24f * s, Color(0xFF451A03), false, yawDeg, weapX + 0.14f * s, 0.78f * s)
                sph(weapY + 0.78f * s, 0.42f * s, 0.42f * s, 0.42f * s, Color(0xFF78350F), false, yawDeg, weapX + 0.18f * s, 0.78f * s)
            }
            "fishman" -> {
                // Coral trident
                cyl(weapY + 0.44f * s, 0.12f * s, 1.75f * s, 0.12f * s, trimCol, false, yawDeg, weapX + 0.22f * s, 0.78f * s)
                cone(weapY + 1.44f * s, 0.22f * s, 0.48f * s, 0.22f * s, Color(0xFF99F6E4), true, yawDeg, weapX + 0.22f * s, 0.78f * s)
            }
            else -> {
                // Pirate / Undead / Sky / Treats curved steel blade
                box(weapY + 0.18f * s, 1.08f * s, 0.18f * s, 0.08f * s, Color(0xFFE2E8F0), false, yawDeg, weapX + 0.34f * s, 0.78f * s)
                box(weapY + 0.16f * s, 0.16f * s, 0.30f * s, 0.16f * s, trimCol, false, yawDeg, weapX - 0.02f * s, 0.78f * s)
            }
        }

        // 6. Sculpted archetype headwear & silhouettes
        when (skinCfg.hat) {
            "crown" -> {
                val cYaw = if (e.isBoss) t * 48f else yawDeg
                cyl(h + 3.16f * s, 0.86f * s, 0.22f * s, 0.86f * s, Color(0xFFFACC15), true, cYaw, 0f, 0f)
                for (pt in 0 until 4) {
                    val a = pt * (PI.toFloat() / 2f)
                    cone(h + 3.44f * s, 0.22f * s, 0.40f * s, 0.22f * s, Color(0xFFFEF08A), true, cYaw, cos(a) * 0.30f * s, sin(a) * 0.30f * s)
                }
            }
            "cap" -> {
                cyl(h + 3.08f * s, 0.88f * s, 0.28f * s, 0.88f * s, Color.White, false, yawDeg, 0f, 0f)
                box(h + 3.00f * s, 0.46f * s, 0.10f * s, 0.78f * s, Color(0xFF0C4A6E), false, yawDeg, 0.48f * s, 0f)
            }
            "hood" -> {
                sph(h + 2.98f * s, 0.96f * s, 0.62f * s, 0.98f * s, coatCol, false, yawDeg, -0.06f * s, 0f)
                box(h + 2.66f * s, 0.84f * s, 0.82f * s, 0.18f * s, coatCol, false, yawDeg, -0.06f * s, -0.44f * s)
                box(h + 2.66f * s, 0.84f * s, 0.82f * s, 0.18f * s, coatCol, false, yawDeg, -0.06f * s, 0.44f * s)
                box(h + 2.66f * s, 0.24f * s, 0.86f * s, 0.96f * s, coatCol, false, yawDeg, -0.44f * s, 0f)
            }
            "ears" -> {
                // Beast snout + conical furry ears
                sph(h + 2.60f * s, 0.56f * s, 0.36f * s, 0.48f * s, trimCol, false, yawDeg, 0.38f * s, 0f)
                cone(h + 3.22f * s, 0.28f * s, 0.48f * s, 0.26f * s, trimCol, false, yawDeg, 0.04f * s, -0.34f * s)
                cone(h + 3.22f * s, 0.28f * s, 0.48f * s, 0.26f * s, trimCol, false, yawDeg, 0.04f * s, 0.34f * s)
            }
            "halo" -> {
                val hBob = sin(t * 4f + e.id) * 0.08f
                for (k in 0 until 6) {
                    val ha = t * 1.4f + k * (2f * PI.toFloat() / 6f)
                    sph(h + 3.44f * s + hBob, 0.24f * s, 0.12f * s, 0.24f * s, Color(0xFFFEF08A), true, yawDeg, cos(ha) * 0.42f * s, sin(ha) * 0.42f * s)
                }
                // Sky island feathered wings
                sph(h + 2.04f * s, 0.20f * s, 1.05f * s, 0.86f * s, Color.White, false, yawDeg - 18f, -0.48f * s, -0.78f * s)
                sph(h + 2.04f * s, 0.20f * s, 1.05f * s, 0.86f * s, Color.White, false, yawDeg + 18f, -0.48f * s, 0.78f * s)
            }
            "fin" -> {
                cone(h + 3.26f * s, 0.56f * s, 0.62f * s, 0.16f * s, trimCol, false, yawDeg, -0.06f * s, 0f)
                cone(h + 2.08f * s, 0.48f * s, 0.64f * s, 0.14f * s, trimCol, false, yawDeg, -0.52f * s, 0f)
            }
            "chef" -> {
                cyl(h + 3.12f * s, 0.84f * s, 0.26f * s, 0.84f * s, Color.White, false, yawDeg, 0f, 0f)
                sph(h + 3.46f * s, 0.98f * s, 0.56f * s, 0.98f * s, Color.White, false, yawDeg, 0f, 0f)
            }
            else -> {
                // Pirate bandana + knot
                cyl(h + 3.04f * s, 0.86f * s, 0.24f * s, 0.86f * s, trimCol, false, yawDeg, 0f, 0f)
                cone(h + 2.98f * s, 0.26f * s, 0.36f * s, 0.26f * s, coatCol, false, yawDeg, -0.52f * s, 0f)
            }
        }
    }
}
