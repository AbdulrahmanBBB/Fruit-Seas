package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ElemBlaze
import com.example.ui.theme.ElemFrost
import com.example.ui.theme.ElemMagma
import com.example.ui.theme.ElemPhoton
import com.example.ui.theme.ElemSmoke
import com.example.ui.theme.ElemSpin
import com.example.ui.theme.ElemStorm
import com.example.ui.theme.ElemTitan
import com.example.ui.theme.ElemTremor
import kotlin.random.Random

object GameCatalog {

    val FRUIT_ROLL_BASE_COST = 1000L

    fun fruitRollCost(level: Long): Long =
        FRUIT_ROLL_BASE_COST + (level.coerceAtLeast(1L) - 1L) * 150L

    data class FruitM1Config(
        val mode: String,
        val reach: Float,
        val dmg: Float,
        val cd: Float,
        val furyGain: Float,
        val color: Color,
        val requiresTransform: Boolean = false
    )

    val FURY_FRUITS: Set<String> = setOf(
        "falcon", "titan", "phoenix", "mammoth", "trex",
        "venom", "gas", "leopard", "yeti", "kitsune",
        "dragon", "dragon_west", "dragon_north"
    )

    val FRUIT_M1_CONFIG: Map<String, FruitM1Config> = mapOf(
        "blade" to FruitM1Config("blade_slash", 118f, 36f, 0.22f, 0f, Color(0xFFE2E8F0), requiresTransform = false),
        "frost" to FruitM1Config("ice_trident", 122f, 38f, 0.23f, 0f, Color(0xFF22D3EE), requiresTransform = false),
        "falcon" to FruitM1Config("eagle_talon", 124f, 40f, 0.22f, 6f, Color(0xFFD97706), requiresTransform = false),
        "photon" to FruitM1Config("light_blade", 128f, 40f, 0.20f, 0f, Color(0xFFFEF08A), requiresTransform = false),
        "titan" to FruitM1Config("buddha_palm", 190f, 48f, 0.29f, 5f, Color(0xFFFACC15), requiresTransform = true),
        "phoenix" to FruitM1Config("phoenix_talon", 142f, 46f, 0.23f, 7f, Color(0xFF38BDF8), requiresTransform = true),
        "mammoth" to FruitM1Config("mammoth_tusk", 146f, 48f, 0.27f, 8f, Color(0xFF92400E), requiresTransform = true),
        "trex" to FruitM1Config("trex_bite", 148f, 50f, 0.25f, 9f, Color(0xFF65A30D), requiresTransform = false),
        "dough" to FruitM1Config("dough_combo", 132f, 44f, 0.23f, 0f, Color(0xFFF9A8D4), requiresTransform = false),
        "venom" to FruitM1Config("venom_fang", 130f, 46f, 0.24f, 8f, Color(0xFF84CC16), requiresTransform = false),
        "control" to FruitM1Config("control_blade", 126f, 46f, 0.23f, 0f, Color(0xFF38BDF8), requiresTransform = false),
        "gas" to FruitM1Config("gas_slash", 140f, 48f, 0.24f, 8f, Color(0xFF2DD4BF), requiresTransform = false),
        "leopard" to FruitM1Config("leopard_claw", 146f, 52f, 0.21f, 9f, Color(0xFFF59E0B), requiresTransform = true),
        "yeti" to FruitM1Config("yeti_slam", 154f, 54f, 0.28f, 9f, Color(0xFFE0F2FE), requiresTransform = true),
        "kitsune" to FruitM1Config("kitsune_claw", 150f, 52f, 0.21f, 10f, Color(0xFF3B82F6), requiresTransform = false),
        "dragon" to FruitM1Config("dragon_claw", 172f, 56f, 0.24f, 10f, Color(0xFFEF4444), requiresTransform = true),
        "dragon_west" to FruitM1Config("dragon_claw", 178f, 58f, 0.26f, 10f, Color(0xFFEA580C), requiresTransform = true),
        "dragon_north" to FruitM1Config("dragon_claw", 225f, 64f, 0.25f, 12f, Color(0xFFFACC15), requiresTransform = true)
    )

    fun fruitM1RawBase(fruit: FruitDef): Float {
        val cfg = FRUIT_M1_CONFIG[fruit.id]
        return cfg?.dmg ?: (32f + fruit.rarity.ordinal * 4f)
    }

    fun fruitMasteryDamageMult(masteryLevel: Int): Float =
        1f + ((masteryLevel - 1).coerceIn(0, 600) * 0.012f).coerceAtMost(2.50f)

    fun estimateFruitM1Damage(
        fruit: FruitDef,
        fruitStat: Long,
        mastery: Int,
        awakened: Boolean = false,
        shardTier: Int = 0
    ): Int {
        val raw = (fruitM1RawBase(fruit) * fruit.m1DamageBonus + fruitStat.coerceAtLeast(1L) * 7.2f) *
            fruitMasteryDamageMult(mastery) *
            (if (awakened) 1.35f else 1.0f) *
            (1f + shardTier.coerceAtLeast(0) * 0.15f)
        return raw.toInt().coerceAtLeast(1)
    }

    fun estimateFruitStatDamageBonusPct(fruitStat: Long, mastery: Int, shardTier: Int = 0, awakened: Boolean = false): Int {
        val mult = (1f + (fruitStat.coerceAtLeast(1L) - 1L) * 0.05f) *
            fruitMasteryDamageMult(mastery) *
            (if (awakened) 1.35f else 1.0f) *
            (1f + shardTier.coerceAtLeast(0) * 0.15f)
        return ((mult - 1f) * 100f).toInt().coerceAtLeast(0)
    }

    private fun fm(
        key: String,
        name: String,
        @Suppress("UNUSED_PARAMETER") mast: Int,
        cd: Float,
        en: Float,
        baseDmg: Int,
        kind: SkillKind,
        color: Color,
        desc: String = name,
        pattern: String = "",
        customRange: Float? = null
    ): SkillDef {
        val defaultRange = customRange ?: when (kind) {
            SkillKind.PROJECTILE -> 300f
            SkillKind.BEAM -> 390f
            SkillKind.DASH_STRIKE -> 260f
            SkillKind.GRAB -> 185f
            SkillKind.PILLAR -> 225f
            SkillKind.AOE_RING -> 210f
            SkillKind.QUAKE -> 295f
            SkillKind.ROOM -> 265f
            SkillKind.HEAL -> 165f
            SkillKind.FLIGHT -> 270f
            SkillKind.TRANSFORM -> 225f
            SkillKind.SUMMON -> 310f
            SkillKind.METEOR_RAIN -> 285f
        }
        val mult = if (baseDmg <= 0) 0f else (baseDmg / 22f).coerceAtLeast(0.45f)
        return SkillDef(
            key = key,
            name = name,
            description = desc,
            masteryRequired = if (key == "Z") 0 else 20,
            energyCost = en,
            cooldownSec = cd,
            damageMultiplier = mult,
            range = defaultRange,
            kind = kind,
            color = color,
            pattern = pattern
        )
    }

    private fun fruitEntry(
        id: String,
        name: String,
        subtitle: String,
        rarity: FruitRarity,
        category: FruitCategory,
        elementColor: Color,
        accentColor: Color,
        m1Range: Float,
        m1DamageBonus: Float,
        skills: List<SkillDef>,
        hasSwordM1: Boolean = false
    ) = FruitDef(
        id = id,
        name = name,
        subtitle = subtitle,
        rarity = rarity,
        category = category,
        elementColor = elementColor,
        accentColor = accentColor,
        m1Range = m1Range,
        m1DamageBonus = m1DamageBonus,
        skills = skills,
        hasSwordM1 = hasSwordM1
    )

    val fruits: List<FruitDef> = listOf(
        // === COMMON (7) ===
        fruitEntry(
            "rocket", "Rocket", "Thruster Fist", FruitRarity.COMMON, FruitCategory.NATURAL,
            Color(0xFF94A3B8), Color(0xFFF97316), 105f, 1.00f,
            listOf(
                fm("Z", "Missile Fist", 1, 1.8f, 12f, 34, SkillKind.PROJECTILE, Color(0xFFF97316), "Launch a rapid rocket salvo.", "rocket_salvo"),
                fm("X", "Air Strike", 15, 3.0f, 20f, 48, SkillKind.METEOR_RAIN, Color(0xFFCBD5E1), "Rain explosive shells from above.", "bomb_rain"),
                fm("C", "Rocket Crash", 30, 4.0f, 28f, 66, SkillKind.QUAKE, Color(0xFFEA580C), "Slam down in a crater shockwave.", "crater_slam"),
                fm("F", "Blast Off", 5, 1.6f, 12f, 14, SkillKind.FLIGHT, Color(0xFFFB923C), "Jet-propel forward on thruster trails.", "jet_trail")
            )
        ),
        fruitEntry(
            "spin", "Spin", "Razor Propeller", FruitRarity.COMMON, FruitCategory.NATURAL,
            Color(0xFFA3E635), Color(0xFFBEF264), 100f, 1.02f,
            listOf(
                fm("Z", "Razor Wind", 1, 1.8f, 12f, 34, SkillKind.PROJECTILE, Color(0xFFA3E635), "Slice ahead with spinning wind blades.", "spin_blade"),
                fm("X", "Tornado Assault", 15, 3.2f, 20f, 50, SkillKind.GRAB, Color(0xFF84CC16), "Trap targets inside a funnel tornado.", "tornado_funnel"),
                fm("C", "Heli-Slam", 35, 4.2f, 28f, 68, SkillKind.AOE_RING, Color(0xFFBEF264), "Detonate a whirling cyclone ring.", "cyclone_ring"),
                fm("F", "Helicopter Flight", 5, 1.6f, 12f, 10, SkillKind.FLIGHT, Color(0xFFA3E635), "Hover and glide on spinning rotors.", "rotor_lift")
            )
        ),
        fruitEntry(
            "blade", "Blade", "Steel Edge", FruitRarity.COMMON, FruitCategory.NATURAL,
            Color(0xFFE2E8F0), Color.White, 118f, 1.06f,
            listOf(
                fm("Z", "Blade Rush", 1, 1.8f, 14f, 38, SkillKind.DASH_STRIKE, Color(0xFFE2E8F0), "Carve forward with crossed steel arcs.", "cross_slash"),
                fm("X", "Whirlwind", 20, 3.2f, 22f, 54, SkillKind.AOE_RING, Color(0xFFCBD5E1), "Orbit spinning razor blades around you.", "blade_orbit"),
                fm("C", "Festival", 40, 4.4f, 30f, 74, SkillKind.AOE_RING, Color(0xFFF8FAFC), "Unleash a blinding flurry of steel.", "steel_flurry"),
                fm("F", "Blade Flight", 10, 1.6f, 12f, 12, SkillKind.FLIGHT, Color(0xFFE2E8F0), "Streak forward leaving blade afterimages.", "afterimage_dash")
            )
        ),
        fruitEntry(
            "spring", "Spring", "Recoil Leap", FruitRarity.COMMON, FruitCategory.NATURAL,
            Color(0xFF4ADE80), Color(0xFF86EFAC), 108f, 1.04f,
            listOf(
                fm("Z", "Knock", 1, 1.8f, 14f, 36, SkillKind.DASH_STRIKE, Color(0xFF4ADE80), "Coil back and snap a spring punch.", "spring_coil"),
                fm("X", "Spring Snipe", 20, 3.2f, 22f, 54, SkillKind.DASH_STRIKE, Color(0xFF22C55E), "Ricochet cleanly through targets.", "bounce_strike"),
                fm("C", "Spring Cannon", 40, 4.4f, 30f, 72, SkillKind.QUAKE, Color(0xFF86EFAC), "Release a coiled spiral shockwave.", "shock_spiral"),
                fm("F", "Spring Leap", 10, 1.5f, 12f, 15, SkillKind.FLIGHT, Color(0xFF4ADE80), "Launch skyward on recoiling springs.", "spring_jump")
            )
        ),
        fruitEntry(
            "bomb", "Bomb", "Blast Core", FruitRarity.COMMON, FruitCategory.NATURAL,
            Color(0xFFF87171), Color(0xFFF97316), 110f, 1.08f,
            listOf(
                fm("Z", "Targeted Bomb", 1, 1.9f, 14f, 38, SkillKind.PROJECTILE, Color(0xFFF87171), "Hurl a lit fuse explosive orb.", "fuse_orb"),
                fm("X", "Bomb Grab", 20, 3.3f, 22f, 56, SkillKind.AOE_RING, Color(0xFFEF4444), "Trigger a chained detonation blast.", "chain_blast"),
                fm("C", "Land Mines", 45, 4.5f, 32f, 76, SkillKind.QUAKE, Color(0xFFDC2626), "Seed a ring of erupting mines.", "mine_field"),
                fm("V", "Self Destruct", 65, 6.2f, 44f, 112, SkillKind.AOE_RING, Color(0xFFF97316), "Detonate a massive blast dome.", "nuke_dome"),
                fm("F", "Explosive Jump", 10, 1.8f, 14f, 18, SkillKind.FLIGHT, Color(0xFFF87171), "Jet forward on explosive blasts.", "jet_trail")
            )
        ),
        fruitEntry(
            "smoke", "Smoke", "Vapor Mist", FruitRarity.COMMON, FruitCategory.ELEMENTAL,
            Color(0xFFCBD5E1), Color(0xFFE2E8F0), 110f, 1.10f,
            listOf(
                fm("Z", "Smoke Slam", 1, 1.9f, 14f, 38, SkillKind.AOE_RING, Color(0xFFCBD5E1), "Pop a dense choking smoke cloud.", "smoke_puff"),
                fm("X", "Smoke Blast", 20, 3.3f, 22f, 56, SkillKind.AOE_RING, Color(0xFF94A3B8), "Blast a wide billowing smoke cone.", "smoke_stream"),
                fm("C", "Smoke Liberation", 45, 4.6f, 32f, 78, SkillKind.GRAB, Color(0xFFE2E8F0), "Drag foes into a swirling fog vortex.", "fog_vortex"),
                fm("F", "Smoke Bomber", 10, 1.8f, 14f, 22, SkillKind.FLIGHT, Color(0xFFCBD5E1), "Glide atop an explosive ash cloud.", "cloud_ride")
            )
        ),
        fruitEntry(
            "spike", "Spike", "Iron Thorns", FruitRarity.COMMON, FruitCategory.NATURAL,
            Color(0xFFA855F7), Color(0xFFC084FC), 112f, 1.08f,
            listOf(
                fm("Z", "Summon Spike", 1, 1.9f, 14f, 38, SkillKind.PILLAR, Color(0xFFA855F7), "Erupt four rising iron thorns.", "spike_erupt"),
                fm("X", "Whirlwind", 20, 3.3f, 22f, 56, SkillKind.AOE_RING, Color(0xFF9333EA), "Burst a ring of spinning thorns.", "thorn_nova"),
                fm("C", "Spike Ball", 45, 4.5f, 32f, 76, SkillKind.QUAKE, Color(0xFFC084FC), "Crush the earth with a spiked sphere.", "crater_slam"),
                fm("F", "Spiky Roll", 10, 1.7f, 12f, 18, SkillKind.FLIGHT, Color(0xFFA855F7), "Bowl forward as a spinning spike wheel.", "spin_blade")
            )
        ),

        // === UNCOMMON (6) ===
        fruitEntry(
            "blaze", "Flame", "Elemental Fire", FruitRarity.UNCOMMON, FruitCategory.ELEMENTAL,
            Color(0xFFEF4444), Color(0xFFF97316), 120f, 1.24f,
            listOf(
                fm("Z", "Fire Bullets", 1, 2.0f, 16f, 42, SkillKind.PROJECTILE, Color(0xFFEF4444), "Twin blazing crimson fireballs.", "fire_twin"),
                fm("X", "Burning Blast", 25, 3.5f, 24f, 62, SkillKind.AOE_RING, Color(0xFFF97316), "Wide scorching cone of fire.", "flame_cone"),
                fm("C", "Fire Pillar", 50, 4.8f, 34f, 84, SkillKind.PILLAR, Color(0xFFDC2626), "Towering fiery pillars erupt skyward.", "fire_column"),
                fm("V", "Flame Destroyer", 100, 6.5f, 46f, 124, SkillKind.METEOR_RAIN, Color(0xFFEF4444), "Drop a blazing miniature sun.", "sun_meteor"),
                fm("F", "Fire Flight", 10, 1.9f, 14f, 16, SkillKind.FLIGHT, Color(0xFFFB923C), "Rocket skyward on flame jets.", "jet_trail")
            )
        ),
        fruitEntry(
            "frost", "Ice", "Elemental Ice", FruitRarity.UNCOMMON, FruitCategory.ELEMENTAL,
            Color(0xFF22D3EE), Color(0xFF67E8F9), 122f, 1.28f,
            listOf(
                fm("Z", "Ice Spears", 1, 2.0f, 16f, 42, SkillKind.PROJECTILE, Color(0xFF22D3EE), "Fan of razor-sharp glacier spears.", "ice_shards"),
                fm("X", "Ice Surge", 25, 3.5f, 24f, 62, SkillKind.PILLAR, Color(0xFF67E8F9), "Surge jagged ice spires forward.", "glacier_wave"),
                fm("C", "Ice Bird", 50, 4.5f, 34f, 82, SkillKind.PROJECTILE, Color(0xFF06B6D4), "Launch a piercing frost bird.", "ice_phoenix"),
                fm("V", "Glacial Epoch", 100, 6.5f, 46f, 120, SkillKind.AOE_RING, Color(0xFFA5F3FC), "Freeze the arena in a shattering nova.", "frost_nova"),
                fm("F", "Ice Skating", 10, 1.7f, 12f, 14, SkillKind.FLIGHT, Color(0xFF22D3EE), "Glide rapidly across frost trails.", "frost_glide")
            ),
            hasSwordM1 = true
        ),
        fruitEntry(
            "sand", "Sand", "Desert Storm", FruitRarity.UNCOMMON, FruitCategory.ELEMENTAL,
            Color(0xFFEAB308), Color(0xFFFACC15), 120f, 1.26f,
            listOf(
                fm("Z", "Desert Blade", 1, 2.0f, 16f, 42, SkillKind.BEAM, Color(0xFFEAB308), "Carve a razor sand crescent forward.", "sand_crescent"),
                fm("X", "Desert Funeral", 30, 3.6f, 24f, 64, SkillKind.GRAB, Color(0xFFCA8A04), "Crush trapped foes in quicksand.", "sand_coffin"),
                fm("C", "Sand Tornado", 60, 4.7f, 34f, 84, SkillKind.GRAB, Color(0xFFFACC15), "Spin up a roaring desert funnel.", "tornado_funnel"),
                fm("V", "Heavy Sand", 110, 6.5f, 46f, 122, SkillKind.QUAKE, Color(0xFFEAB308), "Collapse crushing dunes on enemies.", "dune_drop"),
                fm("F", "Sand Flight", 15, 1.9f, 14f, 14, SkillKind.FLIGHT, Color(0xFFFDE047), "Ride a swift swirling dust cloud.", "cloud_ride")
            )
        ),
        fruitEntry(
            "dark", "Dark", "Gravity Vortex", FruitRarity.UNCOMMON, FruitCategory.ELEMENTAL,
            Color(0xFF6366F1), Color(0xFF4F46E5), 124f, 1.30f,
            listOf(
                fm("Z", "Dark Rocks", 1, 2.0f, 16f, 44, SkillKind.PROJECTILE, Color(0xFF6366F1), "Hurl condensed void debris.", "void_debris"),
                fm("X", "Black Spiral", 30, 3.6f, 24f, 66, SkillKind.GRAB, Color(0xFF4F46E5), "Draw foes into a void spiral.", "void_spiral"),
                fm("C", "Black Hole", 60, 4.8f, 34f, 86, SkillKind.GRAB, Color(0xFF312E81), "Swallow targets into darkness.", "black_hole"),
                fm("V", "Dark Bomb", 110, 6.5f, 46f, 126, SkillKind.AOE_RING, Color(0xFF4338CA), "Detonate a massive void dome.", "nuke_dome"),
                fm("F", "Ghastly Step", 15, 1.8f, 14f, 12, SkillKind.FLIGHT, Color(0xFF6366F1), "Blink instantaneously through rifts.", "blink_rift")
            )
        ),
        fruitEntry(
            "falcon", "Eagle", "Sky Sovereign", FruitRarity.UNCOMMON, FruitCategory.BEAST,
            Color(0xFFD97706), Color(0xFFF59E0B), 124f, 1.32f,
            listOf(
                fm("Z", "Feather Shot", 1, 2.0f, 16f, 44, SkillKind.PROJECTILE, Color(0xFFD97706), "Fan out razor wing feathers.", "feather_fan"),
                fm("X", "Raptor Dive", 35, 3.6f, 24f, 66, SkillKind.DASH_STRIKE, Color(0xFFF59E0B), "Dive-bomb through nearby foes.", "dive_bomb"),
                fm("C", "Gale Gust", 70, 4.7f, 34f, 88, SkillKind.AOE_RING, Color(0xFFFBBF24), "Blast a fierce wind cone.", "wind_cone"),
                fm("V", "Sky Sovereign", 120, 6.2f, 46f, 0, SkillKind.TRANSFORM, Color(0xFFD97706), "Unleash armored Eagle transformation.", "beast_toggle"),
                fm("F", "Soaring Wings", 15, 1.8f, 14f, 18, SkillKind.FLIGHT, Color(0xFFFCD34D), "Beat mighty wings and soar.", "wing_flap")
            )
        ),
        fruitEntry(
            "diamond", "Diamond", "Prism Guard", FruitRarity.UNCOMMON, FruitCategory.NATURAL,
            Color(0xFF67E8F9), Color(0xFFA5F3FC), 122f, 1.28f,
            listOf(
                fm("Z", "Encrust", 1, 2.0f, 16f, 42, SkillKind.HEAL, Color(0xFF67E8F9), "Encase yourself in prism crystal armor.", "prism_shield"),
                fm("X", "Beaming Tackle", 30, 3.6f, 24f, 66, SkillKind.BEAM, Color(0xFF22D3EE), "Pierce lines with a prism lance.", "prism_lance"),
                fm("C", "Diamond Hail", 65, 4.7f, 34f, 88, SkillKind.METEOR_RAIN, Color(0xFFA5F3FC), "Shower razor gems from the sky.", "gem_rain"),
                fm("V", "Solar Flare", 115, 6.4f, 46f, 124, SkillKind.AOE_RING, Color(0xFFECFEFF), "Refract a blinding starburst nova.", "star_burst")
            )
        ),

        // === RARE (4) ===
        fruitEntry(
            "rubber", "Rubber", "Elastic Cannon", FruitRarity.RARE, FruitCategory.NATURAL,
            Color(0xFFF43F5E), Color(0xFFFB7185), 130f, 1.36f,
            listOf(
                fm("Z", "Pistol", 1, 1.9f, 16f, 46, SkillKind.PROJECTILE, Color(0xFFF43F5E), "Snap an elastic piston punch.", "elastic_punch"),
                fm("X", "Smash", 35, 3.5f, 24f, 68, SkillKind.QUAKE, Color(0xFFFB7185), "Crush the earth with a crater slam.", "crater_slam"),
                fm("C", "Rush", 75, 4.6f, 34f, 90, SkillKind.AOE_RING, Color(0xFFE11D48), "Unleash a blistering fist barrage.", "fist_barrage"),
                fm("V", "Gear 2", 130, 6.0f, 46f, 0, SkillKind.HEAL, Color(0xFFF43F5E), "Ignite steaming overdrive aura.", "steam_aura"),
                fm("F", "Slingshot", 20, 1.8f, 14f, 18, SkillKind.FLIGHT, Color(0xFFFDA4AF), "Catapult ahead in elastic afterimages.", "afterimage_dash")
            )
        ),
        fruitEntry(
            "ghost", "Ghost", "Spectral Echo", FruitRarity.RARE, FruitCategory.NATURAL,
            Color(0xFF99F6E4), Color(0xFF5EEAD4), 132f, 1.38f,
            listOf(
                fm("Z", "Shivering Possession", 1, 2.0f, 16f, 46, SkillKind.PROJECTILE, Color(0xFF99F6E4), "Launch a chilling soul wisp.", "soul_wisp"),
                fm("X", "Spectral Release", 40, 3.6f, 26f, 70, SkillKind.AOE_RING, Color(0xFF5EEAD4), "Unleash an ectoplasm shockwave.", "ectoplasm_wave"),
                fm("C", "Cries of the Underworld", 80, 4.8f, 36f, 92, SkillKind.AOE_RING, Color(0xFF2DD4BF), "Echoing spectral scream rings.", "scream_rings"),
                fm("V", "Ghost Busters", 140, 6.5f, 48f, 128, SkillKind.SUMMON, Color(0xFFCCFBF1), "Strike with a phantom clone barrage.", "clone_barrage"),
                fm("F", "Phantom Float", 20, 1.8f, 14f, 14, SkillKind.FLIGHT, Color(0xFF99F6E4), "Drift weightlessly on a mist cloud.", "cloud_ride")
            )
        ),
        fruitEntry(
            "magma", "Magma", "Volcanic Core", FruitRarity.RARE, FruitCategory.ELEMENTAL,
            Color(0xFFDC2626), Color(0xFFEA580C), 135f, 1.50f,
            listOf(
                fm("Z", "Magma Clap", 1, 2.1f, 18f, 50, SkillKind.PROJECTILE, Color(0xFFDC2626), "Launch a massive molten lava orb.", "lava_glob"),
                fm("X", "Magma Eruption", 45, 3.6f, 28f, 76, SkillKind.PILLAR, Color(0xFFEA580C), "Volcanic magma columns erupt skyward.", "fire_column"),
                fm("C", "Magma Fist", 95, 4.8f, 38f, 98, SkillKind.DASH_STRIKE, Color(0xFFB91C1C), "Punch forward with a giant molten fist.", "giant_fist"),
                fm("V", "Magma Meteor", 140, 6.5f, 50f, 142, SkillKind.METEOR_RAIN, Color(0xFFEF4444), "Rain burning volcanic meteors.", "bomb_rain"),
                fm("F", "Magma Floor", 20, 2.1f, 16f, 24, SkillKind.FLIGHT, Color(0xFFF97316), "Surf rapidly atop molten lava.", "frost_glide")
            )
        ),
        fruitEntry(
            "photon", "Light", "Radiant Photons", FruitRarity.RARE, FruitCategory.ELEMENTAL,
            Color(0xFFFEF08A), Color.White, 128f, 1.44f,
            listOf(
                fm("Z", "Light Ray", 1, 1.8f, 16f, 46, SkillKind.BEAM, Color(0xFFFEF08A), "Piercing laser beam of pure light.", "laser_beam"),
                fm("X", "Barrage of Light", 40, 3.5f, 26f, 70, SkillKind.METEOR_RAIN, Color(0xFFFEF9C3), "Rapid volley of falling light bolts.", "light_rain"),
                fm("C", "Reflection Kick", 80, 4.2f, 34f, 88, SkillKind.DASH_STRIKE, Color(0xFFFDE047), "Zigzag photon flash kick.", "zigzag_kick"),
                fm("V", "Sky Beam Barrage", 110, 6.2f, 48f, 130, SkillKind.PILLAR, Color(0xFFFEF08A), "Three blinding orbital sky lasers.", "sky_lasers"),
                fm("F", "Light Flight", 10, 1.6f, 14f, 14, SkillKind.FLIGHT, Color(0xFFFEF9C3), "Warp ahead as a beam of light.", "laser_dash")
            ),
            hasSwordM1 = true
        ),

        // === LEGENDARY (10) ===
        fruitEntry(
            "tremor", "Quake", "World Shaker", FruitRarity.LEGENDARY, FruitCategory.NATURAL,
            Color(0xFF38BDF8), Color(0xFFE0F2FE), 140f, 1.55f,
            listOf(
                fm("Z", "Quake Punch", 1, 2.1f, 18f, 52, SkillKind.PROJECTILE, Color(0xFFE0F2FE), "Crack the air with tremor force.", "air_crack"),
                fm("X", "Quake Crash", 50, 3.7f, 28f, 78, SkillKind.QUAKE, Color(0xFF38BDF8), "Shatter the battlefield in fault waves.", "quake_shatter"),
                fm("C", "Spatial Shockwave", 100, 4.9f, 38f, 102, SkillKind.QUAKE, Color(0xFF7DD3FC), "Expanding spiral tremor shockwave.", "shock_spiral"),
                fm("V", "Seaquake", 150, 6.8f, 52f, 146, SkillKind.QUAKE, Color(0xFF0284C7), "Unleash a colossal tsunami wall.", "tsunami_wall")
            )
        ),
        fruitEntry(
            "titan", "Buddha", "Golden Sovereign", FruitRarity.LEGENDARY, FruitCategory.BEAST,
            Color(0xFFFACC15), Color(0xFFFEF08A), 190f, 1.60f,
            listOf(
                fm("Z", "Transformation", 1, 1.5f, 20f, 0, SkillKind.TRANSFORM, Color(0xFFFACC15), "Awaken colossal golden guardian form.", "beast_toggle"),
                fm("X", "Impact", 100, 3.5f, 28f, 74, SkillKind.AOE_RING, Color(0xFFFDE047), "Shocking giant golden palm blast.", "holy_palm"),
                fm("C", "Buddha Leap", 150, 4.5f, 36f, 96, SkillKind.QUAKE, Color(0xFFEAB308), "Crushing golden crater slam.", "crater_slam"),
                fm("V", "Twilight of the Gods", 200, 6.8f, 50f, 142, SkillKind.AOE_RING, Color(0xFFFEF08A), "Radiant starburst judgment dome.", "star_burst"),
                fm("F", "Retribution Dash", 50, 2.3f, 18f, 42, SkillKind.FLIGHT, Color(0xFFFACC15), "Blitz forward leaving golden ghosts.", "afterimage_dash")
            )
        ),
        fruitEntry(
            "love", "Love", "Heart Flurry", FruitRarity.LEGENDARY, FruitCategory.NATURAL,
            Color(0xFFF472B6), Color(0xFFFBCFE8), 138f, 1.54f,
            listOf(
                fm("Z", "Heart Shot", 1, 2.0f, 18f, 50, SkillKind.PROJECTILE, Color(0xFFF472B6), "Fire a soaring pink heart arrow.", "heart_arrow"),
                fm("X", "Cupid's Zone", 50, 3.6f, 28f, 76, SkillKind.AOE_RING, Color(0xFFEC4899), "Radiate a pulsing heart aura.", "heart_aura"),
                fm("C", "Irresistible Attraction", 100, 4.8f, 38f, 98, SkillKind.GRAB, Color(0xFFFBCFE8), "Draw enemies into a charm vortex.", "fog_vortex"),
                fm("V", "Besto Friendo", 150, 6.4f, 48f, 134, SkillKind.SUMMON, Color(0xFFF472B6), "Summon a flurry of ally strikes.", "clone_barrage"),
                fm("F", "Flamingo Ride", 25, 1.8f, 14f, 16, SkillKind.FLIGHT, Color(0xFFF9A8D4), "Soar effortlessly on pink wings.", "wing_flap")
            )
        ),
        fruitEntry(
            "spider", "Spider", "Silk Lance", FruitRarity.LEGENDARY, FruitCategory.NATURAL,
            Color(0xFFE2E8F0), Color(0xFFF8FAFC), 140f, 1.56f,
            listOf(
                fm("Z", "Multi-String Attack", 1, 2.0f, 18f, 50, SkillKind.PROJECTILE, Color(0xFFE2E8F0), "Slice ahead with razor silk whips.", "silk_whips"),
                fm("X", "Silk Prison", 50, 3.6f, 28f, 76, SkillKind.GRAB, Color(0xFFCBD5E1), "Bind foes inside a web cage.", "web_cage"),
                fm("C", "Overheated Sniper", 100, 4.6f, 36f, 102, SkillKind.BEAM, Color(0xFFF97316), "Piercing crimson thermal beam.", "laser_beam"),
                fm("V", "Heavenly Punishment", 150, 6.6f, 50f, 140, SkillKind.PILLAR, Color(0xFFF8FAFC), "Rain pillars of blinding threads.", "sky_lasers"),
                fm("F", "Spider Path", 25, 1.8f, 14f, 16, SkillKind.FLIGHT, Color(0xFFE2E8F0), "Swing swiftly along silk anchors.", "silk_swing")
            )
        ),
        fruitEntry(
            "sound", "Sound", "Tempo Burst", FruitRarity.LEGENDARY, FruitCategory.NATURAL,
            Color(0xFFC084FC), Color(0xFFE879F9), 142f, 1.60f,
            listOf(
                fm("Z", "Rhapsody Notes", 1, 1.9f, 18f, 52, SkillKind.PROJECTILE, Color(0xFFC084FC), "Volley bouncing sonic notes.", "music_notes"),
                fm("X", "Fortissimo", 60, 3.6f, 28f, 78, SkillKind.AOE_RING, Color(0xFFA855F7), "Blast booming concentric sound rings.", "scream_rings"),
                fm("C", "Symphonic Radiance", 120, 4.8f, 38f, 104, SkillKind.AOE_RING, Color(0xFFE879F9), "Detonate a luminous harmonic burst.", "star_burst"),
                fm("V", "Glorious Harmony", 180, 6.6f, 50f, 144, SkillKind.PILLAR, Color(0xFFF3E8FF), "Call down resonant sky beams.", "sky_lasers"),
                fm("F", "Tempo", 30, 1.8f, 14f, 18, SkillKind.FLIGHT, Color(0xFFC084FC), "Glide atop neon soundwaves.", "frost_glide")
            )
        ),
        fruitEntry(
            "phoenix", "Phoenix", "Blue Rebirth", FruitRarity.LEGENDARY, FruitCategory.BEAST,
            Color(0xFF38BDF8), Color(0xFFBAE6FD), 142f, 1.62f,
            listOf(
                fm("Z", "Phoenix Cannon", 1, 2.0f, 18f, 48, SkillKind.PROJECTILE, Color(0xFF38BDF8), "Launch an azure phoenix blast.", "ice_phoenix"),
                fm("X", "Regeneration Flames", 75, 4.0f, 26f, 0, SkillKind.HEAL, Color(0xFF7DD3FC), "Restore HP inside blue rebirth flames.", "heal_aura"),
                fm("C", "Fast Kick", 150, 4.5f, 34f, 90, SkillKind.DASH_STRIKE, Color(0xFF0284C7), "Blitz enemies with a fiery zigzag kick.", "zigzag_kick"),
                fm("V", "Full Transformation", 250, 5.0f, 40f, 0, SkillKind.TRANSFORM, Color(0xFF38BDF8), "Ignite full azure phoenix form.", "beast_toggle"),
                fm("F", "Flaming Wings", 40, 1.8f, 14f, 18, SkillKind.FLIGHT, Color(0xFFBAE6FD), "Soar on blazing celestial wings.", "wing_flap")
            )
        ),
        fruitEntry(
            "portal", "Portal", "Rift Warp", FruitRarity.LEGENDARY, FruitCategory.NATURAL,
            Color(0xFF3B82F6), Color(0xFF93C5FD), 144f, 1.64f,
            listOf(
                fm("Z", "Portal Dash", 1, 1.9f, 18f, 50, SkillKind.DASH_STRIKE, Color(0xFF3B82F6), "Blink instantaneously from a rift.", "blink_rift"),
                fm("X", "Parallel Escape", 60, 3.6f, 26f, 0, SkillKind.HEAL, Color(0xFF60A5FA), "Mend inside a parallel sanctuary.", "heal_aura"),
                fm("C", "World Warp", 120, 4.7f, 36f, 98, SkillKind.ROOM, Color(0xFF2563EB), "Slice through a glowing rift ring.", "rift_ring"),
                fm("V", "Dimensional Rift", 200, 6.6f, 50f, 144, SkillKind.GRAB, Color(0xFF93C5FD), "Pull foes into a dark void singularity.", "black_hole"),
                fm("F", "Quantum Leap", 30, 1.6f, 14f, 16, SkillKind.FLIGHT, Color(0xFF3B82F6), "Warp instantly across the field.", "blink_rift")
            )
        ),
        fruitEntry(
            "storm", "Lightning", "Sky Voltage", FruitRarity.LEGENDARY, FruitCategory.ELEMENTAL,
            Color(0xFF38BDF8), Color(0xFFBAE6FD), 136f, 1.68f,
            listOf(
                fm("Z", "Thunderball Destruction", 1, 2.0f, 18f, 54, SkillKind.PROJECTILE, Color(0xFF38BDF8), "Hurl a crackling high-volt sphere.", "volt_orb"),
                fm("X", "Sky Thunder", 65, 3.6f, 28f, 82, SkillKind.PILLAR, Color(0xFF7DD3FC), "Strike targets with sky-high lightning.", "lightning_bolt"),
                fm("C", "Thunder Dragon", 130, 4.8f, 38f, 108, SkillKind.DASH_STRIKE, Color(0xFF0EA5E9), "Surge forward as a lightning serpent.", "serpent_wave"),
                fm("V", "Thunderstorm", 210, 6.8f, 52f, 150, SkillKind.PILLAR, Color(0xFFBAE6FD), "Unleash a raging bolt storm.", "bolt_storm"),
                fm("F", "Electric Flash", 35, 1.6f, 14f, 20, SkillKind.FLIGHT, Color(0xFF38BDF8), "Zip instantly as pure voltage.", "laser_dash")
            )
        ),
        fruitEntry(
            "pain", "Pain", "Shock Repel", FruitRarity.LEGENDARY, FruitCategory.NATURAL,
            Color(0xFFFDA4AF), Color(0xFFFFE4E6), 140f, 1.62f,
            listOf(
                fm("Z", "Heavy Pain", 1, 2.0f, 18f, 52, SkillKind.PROJECTILE, Color(0xFFFDA4AF), "Launch a heavy shockwave punch.", "elastic_punch"),
                fm("X", "Pain Barrage", 60, 3.6f, 28f, 80, SkillKind.AOE_RING, Color(0xFFFB7185), "Rapid pressurized palm barrage.", "fist_barrage"),
                fm("C", "Pain Nugget", 125, 4.8f, 38f, 106, SkillKind.PROJECTILE, Color(0xFFF43F5E), "Detonate a condensed shock orb.", "fuse_orb"),
                fm("V", "Torture", 200, 6.7f, 50f, 146, SkillKind.AOE_RING, Color(0xFFFFE4E6), "Echoing agony shockwave rings.", "scream_rings"),
                fm("F", "Self Repel", 30, 1.7f, 14f, 16, SkillKind.FLIGHT, Color(0xFFFDA4AF), "Blink away via repulsion rift.", "blink_rift")
            )
        ),
        fruitEntry(
            "blizzard", "Blizzard", "Whiteout Domain", FruitRarity.LEGENDARY, FruitCategory.ELEMENTAL,
            Color(0xFFBAE6FD), Color(0xFFE0F2FE), 146f, 1.66f,
            listOf(
                fm("Z", "Snowflake Shuriken", 1, 1.9f, 18f, 52, SkillKind.PROJECTILE, Color(0xFFBAE6FD), "Hurl razor spinning ice stars.", "spin_blade"),
                fm("X", "White Out", 65, 3.6f, 28f, 80, SkillKind.GRAB, Color(0xFF7DD3FC), "Trap targets in a blizzard vortex.", "fog_vortex"),
                fm("C", "Howling Wind", 130, 4.8f, 38f, 106, SkillKind.AOE_RING, Color(0xFF38BDF8), "Blast a freezing wind cone.", "wind_cone"),
                fm("V", "Blizzard Domain", 210, 6.8f, 52f, 148, SkillKind.AOE_RING, Color(0xFFE0F2FE), "Freeze everything in a frost nova.", "frost_nova"),
                fm("F", "Tornado Flight", 35, 1.8f, 14f, 24, SkillKind.FLIGHT, Color(0xFFBAE6FD), "Soar inside a slicing snow funnel.", "tornado_funnel")
            )
        ),

        // === MYTHICAL (13+) ===
        fruitEntry(
            "gravity", "Gravity", "Meteor Crush", FruitRarity.MYTHICAL, FruitCategory.NATURAL,
            Color(0xFF7E22CE), Color(0xFFC084FC), 148f, 1.74f,
            listOf(
                fm("Z", "Gravity Push", 1, 2.0f, 18f, 54, SkillKind.AOE_RING, Color(0xFF9333EA), "Repel enemies with a force cone.", "wind_cone"),
                fm("X", "Gravity Pull", 70, 3.6f, 28f, 82, SkillKind.GRAB, Color(0xFF7E22CE), "Drag foes into a singularity well.", "black_hole"),
                fm("C", "Meteor Pitch", 140, 4.8f, 38f, 110, SkillKind.QUAKE, Color(0xFFA855F7), "Drop massive gravity boulders.", "dune_drop"),
                fm("V", "Meteor Rain", 220, 6.8f, 52f, 154, SkillKind.METEOR_RAIN, Color(0xFFC084FC), "Summon a storm of blazing meteors.", "bomb_rain"),
                fm("F", "Boulder Flight", 35, 1.9f, 14f, 20, SkillKind.FLIGHT, Color(0xFF9333EA), "Ride atop a levitating boulder.", "cloud_ride")
            )
        ),
        fruitEntry(
            "mammoth", "Mammoth", "Ancient Stampede", FruitRarity.MYTHICAL, FruitCategory.BEAST,
            Color(0xFF92400E), Color(0xFFD97706), 146f, 1.76f,
            listOf(
                fm("Z", "Ancient Cutter", 1, 2.0f, 18f, 54, SkillKind.DASH_STRIKE, Color(0xFFB45309), "Cross-slash with colossal tusks.", "cross_slash"),
                fm("X", "True Prehistoric Puncturing", 75, 3.6f, 28f, 84, SkillKind.BEAM, Color(0xFF92400E), "Impale lines with a tusk lance.", "prism_lance"),
                fm("C", "Colossal Stampede", 150, 4.8f, 38f, 112, SkillKind.QUAKE, Color(0xFFD97706), "Shatter the ground with stampede force.", "quake_shatter"),
                fm("V", "Transformation", 300, 6.0f, 50f, 0, SkillKind.TRANSFORM, Color(0xFF92400E), "Become a towering armored mammoth.", "beast_toggle"),
                fm("F", "Prehistoric Charge", 40, 1.9f, 16f, 28, SkillKind.FLIGHT, Color(0xFFB45309), "Charge forward into a crater slam.", "crater_slam")
            )
        ),
        fruitEntry(
            "trex", "T-Rex", "Prehistoric Roar", FruitRarity.MYTHICAL, FruitCategory.BEAST,
            Color(0xFF65A30D), Color(0xFF84CC16), 148f, 1.80f,
            listOf(
                fm("Z", "Tail Swipe", 1, 1.9f, 18f, 54, SkillKind.BEAM, Color(0xFF84CC16), "Carve a shockwave crescent tail arc.", "sand_crescent"),
                fm("X", "Predatory Screech", 75, 3.6f, 28f, 84, SkillKind.AOE_RING, Color(0xFF65A30D), "Emit booming stun roar rings.", "scream_rings"),
                fm("C", "Hunter's Rage", 150, 4.7f, 38f, 114, SkillKind.DASH_STRIKE, Color(0xFF4D7C0F), "Dive-bomb viciously onto prey.", "dive_bomb"),
                fm("V", "Reptilian Mutation", 300, 6.0f, 50f, 0, SkillKind.TRANSFORM, Color(0xFF84CC16), "Unleash full apex T-Rex mutation.", "beast_toggle"),
                fm("F", "Gigantic Leap", 40, 1.9f, 16f, 28, SkillKind.FLIGHT, Color(0xFFA3E635), "Vault far ahead in a mighty leap.", "spring_jump")
            )
        ),
        fruitEntry(
            "dough", "Dough", "Sweet Striker", FruitRarity.MYTHICAL, FruitCategory.NATURAL,
            Color(0xFFF9A8D4), Color(0xFFFBCFE8), 132f, 1.82f,
            listOf(
                fm("Z", "Fried Dough", 1, 2.0f, 18f, 54, SkillKind.PROJECTILE, Color(0xFFF9A8D4), "Launch a heavy blazing mochi fist.", "elastic_punch"),
                fm("X", "Sticky Dough", 75, 3.4f, 28f, 84, SkillKind.GRAB, Color(0xFFF472B6), "Trap nearby foes in sticky dough.", "web_cage"),
                fm("C", "Carved Dough", 150, 4.6f, 38f, 112, SkillKind.AOE_RING, Color(0xFFEC4899), "Unleash a furious dough fist barrage.", "fist_barrage"),
                fm("V", "Restless Dough Barrage", 300, 6.8f, 52f, 156, SkillKind.DASH_STRIKE, Color(0xFFFBCFE8), "Crush everything with a giant fist.", "giant_fist"),
                fm("F", "Roller Donut", 30, 1.8f, 14f, 24, SkillKind.FLIGHT, Color(0xFFF9A8D4), "Spin swiftly as a pastry wheel.", "spin_blade")
            )
        ),
        fruitEntry(
            "shadow", "Shadow", "Umbra Swarm", FruitRarity.MYTHICAL, FruitCategory.NATURAL,
            Color(0xFF4C1D95), Color(0xFF8B5CF6), 148f, 1.80f,
            listOf(
                fm("Z", "Somber Rebellion", 1, 2.0f, 18f, 54, SkillKind.PROJECTILE, Color(0xFF6D28D9), "Swarm targets with shadow wisps.", "soul_wisp"),
                fm("X", "Shade Nest", 75, 3.6f, 28f, 84, SkillKind.GRAB, Color(0xFF5B21B6), "Pull enemies into a dark fog vortex.", "fog_vortex"),
                fm("C", "Nightmare Leech", 150, 4.7f, 38f, 110, SkillKind.GRAB, Color(0xFF7C3AED), "Drain vitality in a void spiral.", "void_spiral"),
                fm("V", "Corvus Torment", 275, 6.8f, 52f, 154, SkillKind.GRAB, Color(0xFF8B5CF6), "Swallow foes in a black hole storm.", "black_hole"),
                fm("F", "Umbrage", 40, 1.8f, 14f, 24, SkillKind.FLIGHT, Color(0xFF6D28D9), "Glide inside a dark shadow cloud.", "cloud_ride")
            )
        ),
        fruitEntry(
            "venom", "Venom", "Hydra / Crawler Toxins", FruitRarity.MYTHICAL, FruitCategory.NATURAL,
            Color(0xFF84CC16), Color(0xFFBEF264), 130f, 1.88f,
            listOf(
                fm("Z", "Poison Daggers", 1, 1.8f, 18f, 54, SkillKind.PROJECTILE, Color(0xFF84CC16), "Fan out razor toxic venom shards.", "ice_shards"),
                fm("X", "Noxious Shot", 75, 3.4f, 28f, 86, SkillKind.BEAM, Color(0xFFA3E635), "Fire a piercing pressurized venom beam.", "laser_beam"),
                fm("C", "Toxic Fog", 150, 4.8f, 38f, 114, SkillKind.AOE_RING, Color(0xFF65A30D), "Suffocate foes in billowing acid fog.", "smoke_puff"),
                fm("V", "Transform (Hydra / Crawler)", 300, 6.0f, 48f, 0, SkillKind.TRANSFORM, Color(0xFF84CC16), "Transform directly into Hydra (100% Fury). Switch Hydra / Crawler with B.", "venom_transform"),
                fm("F", "Serpent's Wrath", 40, 2.1f, 18f, 38, SkillKind.FLIGHT, Color(0xFFBEF264), "Surge ahead in a venomous serpent wave.", "serpent_wave")
            )
        ),
        fruitEntry(
            "control", "Control", "Tact Room", FruitRarity.MYTHICAL, FruitCategory.NATURAL,
            Color(0xFF38BDF8), Color(0xFFBAE6FD), 126f, 1.86f,
            listOf(
                fm("Z", "Control Area", 1, 2.0f, 18f, 52, SkillKind.ROOM, Color(0xFF38BDF8), "Expand a glowing spatial rift ring.", "rift_ring"),
                fm("X", "Levitate", 80, 3.6f, 28f, 84, SkillKind.PROJECTILE, Color(0xFF0284C7), "Hurl levitated void debris.", "void_debris"),
                fm("C", "Echo Knife", 160, 4.7f, 38f, 114, SkillKind.DASH_STRIKE, Color(0xFF7DD3FC), "Carve targets with twin cross slashes.", "cross_slash"),
                fm("V", "Gamma Rush", 280, 6.8f, 52f, 158, SkillKind.AOE_RING, Color(0xFFBAE6FD), "Unleash a lethal steel flurry surge.", "steel_flurry"),
                fm("F", "Teleport", 40, 1.6f, 14f, 14, SkillKind.FLIGHT, Color(0xFF38BDF8), "Warp instantaneously across the room.", "blink_rift")
            )
        ),
        fruitEntry(
            "gas", "Gas", "Toxic Surge", FruitRarity.MYTHICAL, FruitCategory.ELEMENTAL,
            Color(0xFF2DD4BF), Color(0xFF99F6E4), 140f, 1.90f,
            listOf(
                fm("Z", "Suffocating Fumes", 1, 2.0f, 18f, 54, SkillKind.AOE_RING, Color(0xFF2DD4BF), "Blast a choking stream of fumes.", "smoke_stream"),
                fm("X", "Bursting Gas", 100, 3.5f, 28f, 84, SkillKind.AOE_RING, Color(0xFF5EEAD4), "Detonate an expanding gas nuke dome.", "nuke_dome"),
                fm("C", "Smothering Grip", 200, 4.8f, 38f, 114, SkillKind.GRAB, Color(0xFF14B8A6), "Pull enemies into a toxic fog vortex.", "fog_vortex"),
                fm("V", "Gas Knight", 300, 6.2f, 50f, 0, SkillKind.TRANSFORM, Color(0xFF2DD4BF), "Become a towering armored Gas Knight.", "beast_toggle"),
                fm("F", "Vapor Glide", 40, 1.9f, 14f, 22, SkillKind.FLIGHT, Color(0xFF99F6E4), "Soar swiftly on luminous vapor clouds.", "cloud_ride")
            )
        ),
        fruitEntry(
            "spirit", "Spirit", "Soul Choir", FruitRarity.MYTHICAL, FruitCategory.NATURAL,
            Color(0xFFF43F5E), Color(0xFFFDA4AF), 132f, 1.90f,
            listOf(
                fm("Z", "Frostfire Grasp", 1, 2.0f, 18f, 56, SkillKind.PROJECTILE, Color(0xFF38BDF8), "Twin shots of blazing spirit frostfire.", "fire_twin"),
                fm("X", "Wrath of Ra", 80, 3.6f, 28f, 88, SkillKind.PILLAR, Color(0xFFFBBF24), "Call down solar sky lasers.", "sky_lasers"),
                fm("C", "End of Times", 160, 4.8f, 38f, 118, SkillKind.GRAB, Color(0xFFF43F5E), "Swallow foes into a dark void well.", "black_hole"),
                fm("V", "Soul Parade", 300, 6.8f, 52f, 160, SkillKind.SUMMON, Color(0xFFFDA4AF), "Summon a devastating clone parade.", "clone_barrage"),
                fm("F", "Sky Ruler", 40, 1.8f, 14f, 22, SkillKind.FLIGHT, Color(0xFFFB7185), "Ride atop a luminous spirit cloud.", "cloud_ride")
            )
        ),
        fruitEntry(
            "leopard", "Divine Tiger", "Celestial Sovereign Tiger", FruitRarity.MYTHICAL, FruitCategory.BEAST,
            Color(0xFFF59E0B), Color(0xFFFEF08A), 158f, 2.05f,
            listOf(
                fm("Z", "Tiger Claw Slash", 1, 1.8f, 18f, 54, SkillKind.PROJECTILE, Color(0xFFF59E0B), "Unleash razor-sharp golden tiger shockwaves.", "tiger_slash"),
                fm("X", "Celestial Pounce", 80, 3.4f, 28f, 84, SkillKind.DASH_STRIKE, Color(0xFFFBBF24), "Blitz enemies in a blinding flash of golden tiger fury.", "tiger_pounce"),
                fm("C", "Roar of the Divine Beast", 160, 4.6f, 38f, 114, SkillKind.AOE_RING, Color(0xFFFEF08A), "Release a shattering seismic shockwave of celestial energy.", "tiger_roar"),
                fm("V", "Divine Tiger Transformation", 300, 6.0f, 50f, 0, SkillKind.TRANSFORM, Color(0xFFFACC15), "Ascend into the magnificent golden-striped Divine Tiger form.", "beast_toggle"),
                fm("F", "Tiger Dash", 40, 1.6f, 14f, 24, SkillKind.FLIGHT, Color(0xFFFCD34D), "Sprint with divine feline speed.", "blink_rift")
            )
        ),
        fruitEntry(
            "yeti", "Yeti", "Glacier Titan", FruitRarity.MYTHICAL, FruitCategory.BEAST,
            Color(0xFFE0F2FE), Color(0xFF7DD3FC), 154f, 1.96f,
            listOf(
                fm("Z", "Arctic Clap", 1, 2.0f, 18f, 56, SkillKind.AOE_RING, Color(0xFFE0F2FE), "Blast a sub-zero wind cone.", "wind_cone"),
                fm("X", "Frostbite Smash", 100, 3.5f, 28f, 88, SkillKind.PILLAR, Color(0xFFBAE6FD), "Surge rising glacier spires forward.", "glacier_wave"),
                fm("C", "Glacial Onslaught", 200, 4.8f, 38f, 118, SkillKind.QUAKE, Color(0xFF7DD3FC), "Massive shattering crater slam.", "crater_slam"),
                fm("V", "Yeti Transformation", 300, 6.0f, 50f, 0, SkillKind.TRANSFORM, Color(0xFFF0F9FF), "Awaken the colossal frost beast.", "beast_toggle"),
                fm("F", "Avalanche Leap", 40, 2.0f, 16f, 26, SkillKind.FLIGHT, Color(0xFFE0F2FE), "Vault far ahead on icy gusts.", "spring_jump")
            )
        ),
        fruitEntry(
            "kitsune", "Kitsune", "Nine-Tail Blaze", FruitRarity.MYTHICAL, FruitCategory.BEAST,
            Color(0xFF3B82F6), Color(0xFF93C5FD), 150f, 2.02f,
            listOf(
                fm("Z", "Accursed Enchantment", 1, 1.8f, 18f, 58, SkillKind.PROJECTILE, Color(0xFF3B82F6), "Launch an azure foxfire soul wisp.", "soul_wisp"),
                fm("X", "Tails of Agony", 100, 3.4f, 28f, 90, SkillKind.DASH_STRIKE, Color(0xFF60A5FA), "Zigzag dash strike with nine tails.", "zigzag_kick"),
                fm("C", "Fox Fire Disruption", 200, 4.6f, 38f, 124, SkillKind.AOE_RING, Color(0xFF2563EB), "Cone blast of spectral blue flames.", "flame_cone"),
                fm("V", "Kitsune Transformation", 300, 5.8f, 48f, 0, SkillKind.TRANSFORM, Color(0xFF3B82F6), "Unleash radiant nine-tailed Kitsune.", "beast_toggle"),
                fm("F", "Wild Assault", 50, 1.8f, 14f, 34, SkillKind.FLIGHT, Color(0xFF93C5FD), "Streak forward in blazing afterimages.", "afterimage_dash")
            )
        ),
        fruitEntry(
            "dragon", "Dragon (East)", "Crimson Sky Serpent", FruitRarity.MYTHICAL, FruitCategory.BEAST,
            Color(0xFFEF4444), Color(0xFFFACC15), 172f, 2.06f,
            listOf(
                fm("Z", "Serpent Flame Breath", 1, 2.0f, 18f, 60, SkillKind.BEAM, Color(0xFFEF4444), "Coiled crimson beam of imperial flame.", "laser_beam"),
                fm("X", "Coiling Dragon Fang", 100, 3.6f, 30f, 94, SkillKind.DASH_STRIKE, Color(0xFFFACC15), "Coil forward like a blazing sky serpent.", "serpent_wave"),
                fm("C", "Imperial Meteor Coil", 200, 5.0f, 42f, 134, SkillKind.METEOR_RAIN, Color(0xFFF97316), "Unleash spiraling imperial dragon meteors.", "sun_meteor", customRange = 300f),
                fm("V", "Eastern Serpent Form", 350, 6.5f, 55f, 0, SkillKind.TRANSFORM, Color(0xFFEF4444), "Become an undulating serpentine Eastern Dragon.", "beast_toggle"),
                fm("F", "Sky Serpent Soar", 50, 1.8f, 14f, 26, SkillKind.FLIGHT, Color(0xFFFACC15), "Ride the wind in a swift serpentine coil.", "serpent_dash")
            )
        ),
        fruitEntry(
            "dragon_west", "Dragon (West)", "Winged Inferno Sovereign", FruitRarity.MYTHICAL, FruitCategory.BEAST,
            Color(0xFFEA580C), Color(0xFFFDBA74), 184f, 2.12f,
            listOf(
                fm("Z", "Inferno Wing Slash", 1, 1.9f, 18f, 64, SkillKind.BEAM, Color(0xFFEA580C), "Unleash twin sweeping blazing wing shockwaves.", "west_wing_slash", customRange = 340f),
                fm("X", "Draconic Maw Crush", 100, 3.4f, 28f, 98, SkillKind.GRAB, Color(0xFFF97316), "Lunge forward and clamp crushing molten jaws onto foes.", "west_maw_crush", customRange = 280f),
                fm("C", "Abyssal Hellfire Barrage", 200, 4.8f, 40f, 140, SkillKind.METEOR_RAIN, Color(0xFFDC2626), "Rain seven devastating volcanic hellfire meteors from above.", "west_hellfire", customRange = 360f),
                fm("V", "Western Wyvern Ascension", 350, 6.2f, 52f, 36, SkillKind.TRANSFORM, Color(0xFFEA580C), "Awaken the massive winged Western Dragon in a fiery blast.", "beast_toggle", customRange = 285f),
                fm("F", "Sovereign Sky Dive", 50, 1.7f, 14f, 32, SkillKind.FLIGHT, Color(0xFFFDBA74), "Blast forward on colossal wings, scorching everything in your path.", "west_sky_dive", customRange = 260f)
            )
        ),
        fruitEntry(
            "dragon_north", "Dragon (North)", "Divine Solar Sovereign", FruitRarity.MYTHICAL, FruitCategory.BEAST,
            Color(0xFFFACC15), Color(0xFFFFFBEB), 225f, 2.22f,
            listOf(
                fm("Z", "Divine Solar Nova", 1, 2.2f, 20f, 68, SkillKind.AOE_RING, Color(0xFFFEF08A), "Detonate an enormous 420m divine solar shockwave.", "divine_nova", customRange = 420f),
                fm("X", "Celestial Judgment", 100, 3.8f, 32f, 106, SkillKind.PILLAR, Color(0xFFFACC15), "Call down colossal pillars of divine light across 460m.", "divine_judgment", customRange = 460f),
                fm("C", "Heavenly Cataclysm", 200, 5.2f, 44f, 148, SkillKind.METEOR_RAIN, Color(0xFFFFFBEB), "Unleash the biggest 540m solar cataclysm AoE in the game.", "divine_cataclysm", customRange = 540f),
                fm("V", "Divine Dragon Form", 350, 6.5f, 55f, 40, SkillKind.TRANSFORM, Color(0xFFFACC15), "Ascend as the towering Divine Northern Dragon.", "beast_toggle", customRange = 380f),
                fm("F", "Seraphic Soar", 50, 1.8f, 14f, 34, SkillKind.FLIGHT, Color(0xFFFEF08A), "Ascend on radiant quadruple divine wings.", "wing_flap", customRange = 320f)
            )
        )
    )

    val swords: List<SwordDef> = listOf(
        SwordDef(
            id = "cutlass",
            name = "Cutlass",
            rarity = FruitRarity.COMMON,
            priceBeli = 0,
            baseDamage = 14f,
            range = 105f,
            slashColor = Color(0xFFE0FBFC),
            description = "Reliable starter blade balanced for crisp sea combat.",
            skills = listOf(
                SkillDef("Z", "Air Slash", "Swift crescent wave blade.", 1, 12f, 2.6f, 1.6f, 220f, SkillKind.PROJECTILE, Color(0xFFE0FBFC)),
                SkillDef("X", "Spinning Cleave", "360-degree steel whirl.", 10, 20f, 4.5f, 2.0f, 145f, SkillKind.AOE_RING, Color(0xFFB8F2FF))
            )
        ),
        SwordDef(
            id = "dual_blades",
            name = "Dual Blades",
            rarity = FruitRarity.UNCOMMON,
            priceBeli = 4500,
            baseDamage = 24f,
            range = 115f,
            slashColor = Color(0xFF2EE59D),
            description = "Twin swift blades excelling at rapid dashes.",
            skills = listOf(
                SkillDef("Z", "Twin Cross", "Rapid twin wind projectile.", 1, 15f, 2.5f, 2.0f, 240f, SkillKind.PROJECTILE, Color(0xFF2EE59D)),
                SkillDef("X", "Whirl Rush", "Blazing twin blade dash.", 15, 22f, 4.0f, 2.5f, 240f, SkillKind.DASH_STRIKE, Color(0xFF80FFDB))
            )
        ),
        SwordDef(
            id = "saber",
            name = "Admiral Saber",
            rarity = FruitRarity.RARE,
            priceBeli = 15000,
            baseDamage = 38f,
            range = 130f,
            slashColor = Color(0xFFFFD166),
            description = "Gilded royal saber famed for triple golden shockwaves.",
            skills = listOf(
                SkillDef("Z", "Royal Rush", "Golden piercing lunge.", 1, 18f, 3.0f, 2.6f, 270f, SkillKind.DASH_STRIKE, Color(0xFFFFD166)),
                SkillDef("X", "Sovereign Wave", "Radiant crescent slash.", 20, 26f, 4.8f, 3.1f, 320f, SkillKind.BEAM, Color(0xFFFFE66D))
            )
        ),
        SwordDef(
            id = "frost_katana",
            name = "Frost Katana",
            rarity = FruitRarity.LEGENDARY,
            priceBeli = 40000,
            baseDamage = 56f,
            range = 138f,
            slashColor = Color(0xFF5CE1FF),
            description = "Glacier-forged katana with biting chill arcs.",
            skills = listOf(
                SkillDef("Z", "Rime Draw", "Flash-freeze iaido dash.", 1, 20f, 2.8f, 3.0f, 295f, SkillKind.DASH_STRIKE, Color(0xFF5CE1FF)),
                SkillDef("X", "Blizzard Arc", "Expanding icy blade nova.", 25, 30f, 5.2f, 3.6f, 210f, SkillKind.AOE_RING, Color(0xFFE0FBFC))
            )
        ),
        SwordDef(
            id = "cursed_blade",
            name = "Cursed Blade",
            rarity = FruitRarity.MYTHICAL,
            priceBeli = 90000,
            baseDamage = 84f,
            range = 152f,
            slashColor = Color(0xFFC77DFF),
            description = "Abyssal twin-edged relic radiating violet sea haki.",
            skills = listOf(
                SkillDef("Z", "Abyssal Rend", "Tears void rift forward.", 1, 24f, 2.6f, 3.8f, 360f, SkillKind.BEAM, Color(0xFFC77DFF)),
                SkillDef("X", "Soul Tempest", "Devastating purple storm.", 30, 38f, 6.2f, 4.8f, 260f, SkillKind.METEOR_RAIN, Color(0xFFFF4D6D))
            )
        ),
        SwordDef(
            id = "rengoku",
            name = "Rengoku",
            rarity = FruitRarity.LEGENDARY,
            priceBeli = 120000,
            baseDamage = 96f,
            range = 150f,
            slashColor = Color(0xFFFF5714),
            description = "Crimson-forged flame katana slicing with burning arcs.",
            skills = listOf(
                SkillDef("Z", "Demon Slayer", "Blazing lunging slash.", 1, 24f, 2.5f, 3.9f, 320f, SkillKind.DASH_STRIKE, Color(0xFFFF5714)),
                SkillDef("X", "Burning Barrage", "Scorching crimson vortex.", 30, 36f, 5.6f, 4.6f, 250f, SkillKind.AOE_RING, Color(0xFFFF9F1C))
            )
        ),
        SwordDef(
            id = "cursed_dual_katana",
            name = "Cursed Dual Katana",
            rarity = FruitRarity.MYTHICAL,
            priceBeli = 250000,
            baseDamage = 124f,
            range = 165f,
            slashColor = Color(0xFFE11D48),
            description = "Paired twin mythic blades born from Hell & Heaven trials.",
            skills = listOf(
                SkillDef("Z", "Revolving Ravager", "Twin crimson whirlwinds.", 1, 26f, 2.4f, 4.6f, 350f, SkillKind.DASH_STRIKE, Color(0xFFE11D48)),
                SkillDef("X", "Slayer of Goliath", "World-tearing X cross beam.", 35, 42f, 6.0f, 5.8f, 390f, SkillKind.BEAM, Color(0xFFC084FC))
            )
        ),
        SwordDef(
            id = "dragonheart",
            name = "Dragonheart",
            rarity = FruitRarity.MYTHICAL,
            priceBeli = 380000,
            baseDamage = 142f,
            range = 172f,
            slashColor = Color(0xFFFB923C),
            description = "Ancient draconic greatsword blazing with Sea 3 fire.",
            skills = listOf(
                SkillDef("Z", "Draco Tempest", "Molten dragon wave slash.", 1, 28f, 2.5f, 5.0f, 380f, SkillKind.BEAM, Color(0xFFFB923C)),
                SkillDef("X", "Imperial Flamefall", "Sky-shaking ember storm.", 40, 44f, 6.4f, 6.2f, 320f, SkillKind.METEOR_RAIN, Color(0xFFEA580C))
            )
        )
    )

    val fightingStyles: List<FightingStyleDef> = listOf(
        FightingStyleDef(
            id = "combat",
            name = "Sea Combat",
            priceBeli = 0,
            baseDamage = 13f,
            accentColor = Color(0xFFFFF3B0),
            description = "Agile pirate brawling with clean combo finishers.",
            skills = listOf(
                SkillDef("Z", "Ground Smash", "Heavy fist shockwave.", 1, 10f, 2.6f, 1.5f, 130f, SkillKind.AOE_RING, Color(0xFFFFF3B0)),
                SkillDef("X", "Jet Lunge", "Forward haymaker dash.", 1, 16f, 3.8f, 1.9f, 210f, SkillKind.DASH_STRIKE, Color(0xFFFFD166))
            )
        ),
        FightingStyleDef(
            id = "crimson_kick",
            name = "Crimson Kick",
            priceBeli = 12000,
            baseDamage = 28f,
            accentColor = Color(0xFFFF6B2B),
            description = "Ignited heel arts focusing on fiery combo speed.",
            skills = listOf(
                SkillDef("Z", "Blaze Heel", "Fiery spinning kick.", 1, 16f, 2.8f, 2.3f, 155f, SkillKind.AOE_RING, Color(0xFFFF6B2B)),
                SkillDef("X", "Meteor Kick", "Explosive dash impact.", 1, 24f, 4.5f, 2.9f, 250f, SkillKind.DASH_STRIKE, Color(0xFFFF4D4D))
            )
        ),
        FightingStyleDef(
            id = "tide_karate",
            name = "Tide Karate",
            priceBeli = 35000,
            baseDamage = 48f,
            accentColor = Color(0xFF00D4FF),
            description = "Pressurized ocean palm strikes with wide splash AoE.",
            skills = listOf(
                SkillDef("Z", "Tidal Palm", "Crushing water wave.", 1, 18f, 2.6f, 2.9f, 280f, SkillKind.PROJECTILE, Color(0xFF00D4FF)),
                SkillDef("X", "Geyser Burst", "Massive ocean shock ring.", 1, 28f, 4.8f, 3.6f, 215f, SkillKind.AOE_RING, Color(0xFF5CE1FF))
            )
        ),
        FightingStyleDef(
            id = "sharkman_karate",
            name = "Sharkman Karate",
            priceBeli = 75000,
            baseDamage = 64f,
            accentColor = Color(0xFF38BDF8),
            description = "High-speed tidal vortex martial arts.",
            skills = listOf(
                SkillDef("Z", "Twelve Water Palms", "Rapid ocean barrage.", 1, 20f, 2.4f, 3.2f, 290f, SkillKind.BEAM, Color(0xFF38BDF8)),
                SkillDef("X", "Great Sea Spear", "Piercing vortex lunge.", 1, 28f, 4.4f, 3.9f, 270f, SkillKind.DASH_STRIKE, Color(0xFF0EA5E9))
            )
        ),
        FightingStyleDef(
            id = "electric_claw",
            name = "Electric Claw",
            priceBeli = 110000,
            baseDamage = 72f,
            accentColor = Color(0xFF60A5FA),
            description = "Lightning-fast talon strikes crackling with voltage.",
            skills = listOf(
                SkillDef("Z", "Electric Rampage", "Thunder dash combo.", 1, 22f, 2.3f, 3.5f, 310f, SkillKind.DASH_STRIKE, Color(0xFF60A5FA)),
                SkillDef("X", "Lightning Thrust", "Shocking storm burst.", 1, 30f, 4.6f, 4.2f, 260f, SkillKind.AOE_RING, Color(0xFF93C5FD))
            )
        ),
        FightingStyleDef(
            id = "godhuman",
            name = "Godhuman",
            priceBeli = 240000,
            baseDamage = 98f,
            accentColor = Color(0xFFFACC15),
            description = "Mastered pinnacle brawling fused with celestial force.",
            skills = listOf(
                SkillDef("Z", "Soaring Beast", "Supersonic golden palm.", 1, 24f, 2.2f, 4.5f, 330f, SkillKind.PROJECTILE, Color(0xFFFACC15)),
                SkillDef("X", "Sixth Realm Gun", "Arena-wide shock detonation.", 1, 36f, 5.0f, 5.4f, 300f, SkillKind.AOE_RING, Color(0xFFFFE66D))
            )
        ),
        FightingStyleDef(
            id = "sanguine_art",
            name = "Sanguine Art",
            priceBeli = 340000,
            baseDamage = 112f,
            accentColor = Color(0xFFF43F5E),
            description = "Abyssal crimson style born beneath the Sea 3 trench.",
            skills = listOf(
                SkillDef("Z", "Bloodbane Drain", "Crimson siphon fang.", 1, 26f, 2.3f, 4.9f, 340f, SkillKind.BEAM, Color(0xFFF43F5E)),
                SkillDef("X", "Devourer of Worlds", "Cataclysmic scarlet storm.", 1, 38f, 5.4f, 5.9f, 310f, SkillKind.METEOR_RAIN, Color(0xFFE11D48))
            )
        )
    )

    val guns: List<GunDef> = listOf(
        GunDef(
            id = "flintlock",
            name = "Flintlock",
            rarity = FruitRarity.COMMON,
            priceBeli = 0,
            baseDamage = 18f,
            range = 360f,
            bulletColor = Color(0xFFD97706),
            description = "Reliable starter sidearm firing high-velocity lead rounds.",
            skills = listOf(
                SkillDef("Z", "Lead Shot", "Piercing single-shot musket round.", 1, 12f, 2.4f, 1.8f, 380f, SkillKind.PROJECTILE, Color(0xFFD97706)),
                SkillDef("X", "Spread Volley", "Rapid twin-shot shock blast.", 15, 20f, 4.4f, 2.3f, 340f, SkillKind.BEAM, Color(0xFFFBBF24))
            )
        ),
        GunDef(
            id = "kabucha",
            name = "Kabucha",
            rarity = FruitRarity.RARE,
            priceBeli = 18000,
            baseDamage = 38f,
            range = 400f,
            bulletColor = Color(0xFFF43F5E),
            description = "Explosive crimson slingshot with high knockback shots.",
            skills = listOf(
                SkillDef("Z", "Flying Bird", "Blazing phoenix pellet bolt.", 1, 16f, 2.6f, 2.5f, 420f, SkillKind.PROJECTILE, Color(0xFFF43F5E)),
                SkillDef("X", "Intense Wind", "Sonic wind cannon burst.", 25, 26f, 4.8f, 3.2f, 240f, SkillKind.AOE_RING, Color(0xFFFB7185))
            )
        ),
        GunDef(
            id = "acidum_rifle",
            name = "Acidum Rifle",
            rarity = FruitRarity.LEGENDARY,
            priceBeli = 65000,
            baseDamage = 64f,
            range = 420f,
            bulletColor = Color(0xFF84CC16),
            description = "Corrosive neon rifle firing toxic piercing blasts.",
            skills = listOf(
                SkillDef("Z", "Spiky Bomb", "Pressurized acid grenade blast.", 1, 20f, 2.6f, 3.1f, 390f, SkillKind.PROJECTILE, Color(0xFF84CC16)),
                SkillDef("X", "Acidic Smoke", "Lingering toxic mist barrage.", 30, 32f, 5.2f, 3.9f, 260f, SkillKind.METEOR_RAIN, Color(0xFFA3E635))
            )
        ),
        GunDef(
            id = "soul_guitar",
            name = "Soul Guitar",
            rarity = FruitRarity.MYTHICAL,
            priceBeli = 220000,
            baseDamage = 98f,
            range = 460f,
            bulletColor = Color(0xFFC084FC),
            description = "Spectral Sea 3 cannon resonating with violet shockwaves.",
            skills = listOf(
                SkillDef("Z", "Soul Shaker", "Resonant phantom beam wave.", 1, 24f, 2.5f, 4.2f, 450f, SkillKind.BEAM, Color(0xFFC084FC)),
                SkillDef("X", "Elites of Hell", "Massive spectral soul storm.", 40, 38f, 5.8f, 5.1f, 290f, SkillKind.AOE_RING, Color(0xFFA855F7))
            )
        )
    )

    val islands: List<IslandDef> = buildFirstSeaIslands() + buildSecondSeaIslands() + buildThirdSeaIslands()

    private fun buildFirstSeaIslands(): List<IslandDef> {
        data class Sea1Spec(
            val id: String,
            val name: String,
            val subtitle: String,
            val minLv: Int,
            val nx: Float,
            val ny: Float,
            val depth: String,
            val sand: Long,
            val ground: Long,
            val plateau: Long,
            val accent: Long,
            val mob: String,
            val mobCol: Long,
            val boss: String,
            val bossCol: Long,
            val npcs: List<String>,
            val hp: Float,
            val dmg: Float,
            val bossHp: Float,
            val bossDmg: Float,
            val beli: Int,
            val xp: Int,
            val theme: String
        )
        val specs = listOf(
            Sea1Spec("starter_isle", "Pirate Starter", "Sunlit Harbor Village", 1, 0.14f, 0.78f, "surface", 0xFFF3D59B, 0xFF4CAF50, 0xFF2E7D32, 0xFFFFD166, "Bandit", 0xFFE07A5F, "Bandit Chief", 0xFFD62828, listOf("Bandit"), 65f, 7f, 320f, 15f, 1400, 220, "dock"),
            Sea1Spec("s1_marine", "Marine Starter", "Recruit Training Dock", 1, 0.86f, 0.78f, "surface", 0xFFE2E8F0, 0xFF38BDF8, 0xFF0369A1, 0xFFFFFFFF, "Trainee", 0xFF60A5FA, "Chief Petty Officer", 0xFF1D4ED8, listOf("Trainee"), 70f, 7.5f, 360f, 16f, 1500, 240, "fortress"),
            Sea1Spec("jungle_temple", "Jungle", "Ancient Emerald Ruins", 15, 0.28f, 0.62f, "surface", 0xFFE8CA8A, 0xFF2D936C, 0xFF1B5E42, 0xFF80ED99, "Monkey", 0xFFA47148, "Gorilla King", 0xFF6F4518, listOf("Monkey", "Gorilla", "Gorilla King"), 185f, 16f, 900f, 29f, 3800, 620, "jungle"),
            Sea1Spec("pirate_fortress", "Pirate Village", "Iron Bastion Port", 30, 0.22f, 0.84f, "surface", 0xFFD9B99B, 0xFF7D6B5D, 0xFF4F4035, 0xFFFF9F1C, "Pirate", 0xFF3D5A80, "Bobby", 0xFFFFB703, listOf("Pirate", "Brute", "Bobby"), 420f, 28f, 2100f, 48f, 8500, 1500, "dock"),
            Sea1Spec("s1_desert", "Desert", "Sunscorched Dunes", 60, 0.36f, 0.82f, "surface", 0xFFFDE68A, 0xFFD97706, 0xFF92400E, 0xFFFACC15, "Desert Bandit", 0xFFB45309, "Desert Officer", 0xFFEA580C, listOf("Desert Bandit", "Desert Officer"), 680f, 38f, 3000f, 62f, 12500, 2300, "desert"),
            Sea1Spec("glacier_peak", "Frozen Village", "Frozen Frost Citadel", 90, 0.50f, 0.34f, "surface", 0xFFBCE6F7, 0xFFE0F4FC, 0xFF90D5F5, 0xFF5CE1FF, "Snow Bandit", 0xFF56CFE1, "Yeti", 0xFF3A86FF, listOf("Snow Bandit", "Snowman", "Yeti"), 920f, 46f, 4400f, 78f, 18000, 3200, "snow"),
            Sea1Spec("s1_middle_town", "Middle Town", "Central Trade Plaza", 100, 0.50f, 0.56f, "surface", 0xFFE5D3B3, 0xFF52B788, 0xFF2D6A4F, 0xFFFACC15, "Saw Pirate", 0xFFEF4444, "Saw", 0xFFB91C1C, listOf("Saw"), 1050f, 50f, 5000f, 84f, 21000, 3800, "dock"),
            Sea1Spec("s1_marine_fort", "Marine Fortress", "Naval HQ Bastion", 120, 0.50f, 0.18f, "surface", 0xFFCBD5E1, 0xFF475569, 0xFF1E293B, 0xFF38BDF8, "Chief Petty Officer", 0xFF0EA5E9, "Vice Admiral", 0xFF1D4ED8, listOf("Chief Petty Officer", "Vice Admiral"), 1250f, 54f, 5800f, 90f, 24000, 4400, "fortress"),
            Sea1Spec("s1_skylands", "Skylands", "Cloud Sanctuary", 150, 0.35f, 0.20f, "sky", 0xFFFFFFFF, 0xFFBAE6FD, 0xFF7DD3FC, 0xFFFDE047, "Sky Bandit", 0xFF38BDF8, "Dark Master", 0xFF6366F1, listOf("Sky Bandit", "Dark Master"), 1550f, 62f, 7200f, 102f, 30000, 5600, "sky"),
            Sea1Spec("s1_prison", "Prison", "Ironclad Sea Keep", 190, 0.34f, 0.44f, "surface", 0xFF94A3B8, 0xFF64748B, 0xFF334155, 0xFFEF4444, "Prisoner", 0xFFFB923C, "Chief Warden", 0xFFB91C1C, listOf("Prisoner", "Warden", "Chief Warden"), 1950f, 70f, 8900f, 118f, 36000, 6900, "fortress"),
            Sea1Spec("s1_colosseum", "Colosseum", "Gladiator Arena", 225, 0.65f, 0.46f, "surface", 0xFFFED7AA, 0xFFC2410C, 0xFF7C2D12, 0xFFFBBF24, "Toga Warrior", 0xFFF59E0B, "Gladiator", 0xFFDC2626, listOf("Toga Warrior", "Gladiator"), 2400f, 78f, 10500f, 128f, 41000, 7800, "castle"),
            Sea1Spec("volcano_citadel", "Magma Village", "Caldera of Kings", 300, 0.68f, 0.26f, "surface", 0xFF594A4E, 0xFF3C2F2F, 0xFF2B1D1D, 0xFFFF5714, "Military Soldier", 0xFFFF6B2B, "Magma Admiral", 0xFFFF006E, listOf("Military Soldier", "Magma Admiral"), 3100f, 92f, 14500f, 152f, 52000, 9800, "volcano"),
            Sea1Spec("s1_underwater", "Underwater City", "Coral Trench Dome", 375, 0.52f, 0.92f, "underwater", 0xFF99F6E4, 0xFF0D9488, 0xFF115E59, 0xFF2DD4BF, "Fishman Warrior", 0xFF14B8A6, "Fishman Lord", 0xFF0284C7, listOf("Fishman Warrior", "Fishman Lord"), 4000f, 108f, 18500f, 175f, 64000, 12500, "abyss"),
            Sea1Spec("s1_upper_sky", "Upper Skylands", "Thunder God Shrine", 450, 0.24f, 0.11f, "sky", 0xFFFEF08A, 0xFF38BDF8, 0xFF0369A1, 0xFFFACC15, "God's Guard", 0xFFFDE047, "Thunder God", 0xFF00F5FF, listOf("God's Guard", "Shanda", "Thunder God"), 5100f, 126f, 24000f, 200f, 80000, 16000, "sky"),
            Sea1Spec("s1_fountain", "Fountain City", "Gilded Canal Port", 625, 0.91f, 0.48f, "surface", 0xFFE2E8F0, 0xFF0EA5E9, 0xFF0F172A, 0xFFC084FC, "Galley Pirate", 0xFF6366F1, "Cyborg", 0xFF00E5FF, listOf("Galley Pirate", "Cyborg"), 6800f, 148f, 32000f, 235f, 105000, 22000, "castle")
        )
        return specs.map { sp ->
            IslandDef(
                id = sp.id,
                name = sp.name,
                subtitle = sp.subtitle,
                minLevel = sp.minLv,
                worldX = (sp.nx - 0.5f) * 14000f,
                worldY = (sp.ny - 0.5f) * 12000f,
                radius = 580f,
                sandColor = Color(sp.sand),
                groundColor = Color(sp.ground),
                plateauColor = Color(sp.plateau),
                accentColor = Color(sp.accent),
                enemyName = sp.mob,
                enemyLevel = sp.minLv + 2,
                enemyHp = sp.hp,
                enemyDamage = sp.dmg,
                enemyColor = Color(sp.mobCol),
                bossName = sp.boss,
                bossLevel = sp.minLv + 15,
                bossHp = sp.bossHp,
                bossDamage = sp.bossDmg,
                bossColor = Color(sp.bossCol),
                questRewardBeli = sp.beli,
                questRewardXp = sp.xp,
                questKillsRequired = 5,
                sea = 1,
                npcNames = sp.npcs,
                theme = sp.theme,
                chartNx = sp.nx,
                chartNy = sp.ny,
                chartDepth = sp.depth
            )
        }
    }

    private fun buildSecondSeaIslands(): List<IslandDef> {
        data class Spec(
            val name: String,
            val subtitle: String,
            val minLv: Int,
            val nx: Float,
            val ny: Float,
            val depth: String,
            val sand: Long,
            val ground: Long,
            val plateau: Long,
            val accent: Long,
            val mob: String,
            val mobCol: Long,
            val elite: String,
            val eliteCol: Long,
            val boss: String,
            val bossCol: Long,
            val npcs: List<String>,
            val theme: String
        )
        val specs = listOf(
            Spec("Kingdom of Rose", "Crimson Harbor", 700, 0.52f, 0.58f, "surface", 0xFFE8C89E, 0xFF52B788, 0xFF2D6A4F, 0xFFFF758F, "Raider", 0xFFEF476F, "Mercenary", 0xFFFF9F1C, "Diamond", 0xFFB5179E, listOf("Raider", "Mercenary", "Diamond"), "castle"),
            Spec("Green Zone", "Giant Vine Isle", 875, 0.34f, 0.38f, "surface", 0xFFD9C598, 0xFF40916C, 0xFF1B4332, 0xFF95D5B2, "Marine Lieutenant", 0xFF3A86FF, "Marine Captain", 0xFF1D3557, "Jeremy", 0xFF7209B7, listOf("Marine Lieutenant", "Jeremy"), "jungle"),
            Spec("Graveyard", "Haunted Crypts", 950, 0.24f, 0.64f, "surface", 0xFF8E9AAF, 0xFF4A4E69, 0xFF22223B, 0xFFC77DFF, "Zombie", 0xFF52B788, "Vampire", 0xFF9E2A2B, "Soul Reaper", 0xFF5A189A, listOf("Zombie", "Vampire"), "graveyard"),
            Spec("Snow Mountain", "Frostbite Ridge", 1000, 0.52f, 0.26f, "surface", 0xFFCAE9FF, 0xFFF1FAEE, 0xFFA8DADC, 0xFF00B4D8, "Snow Trooper", 0xFF48CAE4, "Winter Warrior", 0xFF0077B6, "Yeti Lord", 0xFF023E8A, listOf("Snow Trooper", "Winter Warrior"), "snow"),
            Spec("Hot and Cold", "Split Element Isle", 1100, 0.72f, 0.34f, "surface", 0xFF9B5DE5, 0xFFE76F51, 0xFF264653, 0xFF00F5D4, "Lab Subordinate", 0xFF457B9D, "Horned Warrior", 0xFFE63946, "Smoke Admiral", 0xFFF4A261, listOf("Lab Subordinate", "Smoke Admiral"), "volcano"),
            Spec("Cursed Ship", "Ghost Galleon", 1250, 0.14f, 0.32f, "surface", 0xFF6C757D, 0xFF495057, 0xFF212529, 0xFF80FFDB, "Ship Deckhand", 0xFF3D5A80, "Ship Engineer", 0xFF6930C3, "Cursed Captain", 0xFF00F5D4, listOf("Ship Deckhand", "Cursed Captain"), "graveyard"),
            Spec("Ice Castle", "Glacial Citadel", 1350, 0.78f, 0.66f, "surface", 0xFFADE8F4, 0xFFE0FBFC, 0xFF90E0EF, 0xFF0096C7, "Arctic Warrior", 0xFF4895EF, "Snow Lurker", 0xFF4361EE, "Awakened Ice Admiral", 0xFF3F37C9, listOf("Arctic Warrior", "Awakened Ice Admiral"), "snow"),
            Spec("Forgotten Island", "Deep Tide Atoll", 1425, 0.38f, 0.16f, "surface", 0xFFC2B280, 0xFF2A9D8F, 0xFF264653, 0xFF00E5FF, "Sea Soldier", 0xFF00B4D8, "Water Fighter", 0xFF0077B6, "Tide Keeper", 0xFF03045E, listOf("Sea Soldier", "Tide Keeper"), "dock"),
            Spec("Dark Arena", "Shadow Boss Sanctum", 1000, 0.86f, 0.22f, "surface", 0xFF475569, 0xFF1E293B, 0xFF0F172A, 0xFFC084FC, "Shadow Guard", 0xFF6366F1, "Abyss Herald", 0xFF7E22CE, "Dark Beard", 0xFF000000, listOf("Dark Beard"), "graveyard")
        )
        return specs.mapIndexed { k, sp ->
            val midLvl = sp.minLv + 50
            val avgXpPerLvl = 80L + midLvl * 55L + (midLvl.toLong() * midLvl.toLong()) / 2L
            val totalXp = 105L * avgXpPerLvl
            val baseQuestXp = (totalXp / 9L).coerceAtMost(60_000_000L).toInt()
            val hpScale = 1.0f + k * 0.55f
            val dmgScale = 1.0f + k * 0.35f
            IslandDef(
                id = "s2_i${k + 1}",
                name = sp.name,
                subtitle = sp.subtitle,
                minLevel = sp.minLv,
                worldX = 16000f + (sp.nx - 0.5f) * 14000f,
                worldY = (sp.ny - 0.5f) * 12000f,
                radius = 640f,
                sandColor = Color(sp.sand),
                groundColor = Color(sp.ground),
                plateauColor = Color(sp.plateau),
                accentColor = Color(sp.accent),
                enemyName = sp.mob,
                enemyLevel = sp.minLv + 10,
                enemyHp = 2600f * hpScale,
                enemyDamage = 95f * dmgScale,
                enemyColor = Color(sp.mobCol),
                eliteName = sp.elite,
                eliteLevel = sp.minLv + 45,
                eliteHp = 4400f * hpScale,
                eliteDamage = 135f * dmgScale,
                eliteColor = Color(sp.eliteCol),
                bossName = sp.boss,
                bossLevel = sp.minLv + 85,
                bossHp = 11500f * hpScale,
                bossDamage = 195f * dmgScale,
                bossColor = Color(sp.bossCol),
                questRewardBeli = 25000 + k * 9500,
                questRewardXp = baseQuestXp,
                questKillsRequired = 4,
                sea = 2,
                npcNames = sp.npcs,
                theme = sp.theme,
                chartNx = sp.nx,
                chartNy = sp.ny,
                chartDepth = sp.depth
            )
        }
    }

    private fun buildThirdSeaIslands(): List<IslandDef> {
        data class Spec3(
            val name: String,
            val subtitle: String,
            val minLv: Int,
            val nx: Float,
            val ny: Float,
            val depth: String,
            val sand: Long,
            val ground: Long,
            val plateau: Long,
            val accent: Long,
            val mob: String,
            val mobCol: Long,
            val elite: String,
            val eliteCol: Long,
            val boss: String,
            val bossCol: Long,
            val npcs: List<String>,
            val theme: String
        )
        val specs = listOf(
            Spec3("Port Town", "Sea 3 Reworked Harbor", 1500, 0.44f, 0.76f, "surface", 0xFFD9C3A3, 0xFF3B5249, 0xFF1F2D3A, 0xFF38BDF8, "Pirate Millionaire", 0xFF60A5FA, "Pistol Billionaire", 0xFFF59E0B, "Stone", 0xFFE11D48, listOf("Pirate Millionaire", "Stone"), "dock"),
            Spec3("Hydra Island", "Serpent Waterfall Keep", 1575, 0.74f, 0.66f, "surface", 0xFFBDE0FE, 0xFF166534, 0xFF052E16, 0xFF84CC16, "Dragon Crew Warrior", 0xFF4ADE80, "Dragon Crew Archer", 0xFFA3E635, "Hydra Leader", 0xFF15803D, listOf("Dragon Crew Warrior", "Hydra Leader"), "jungle"),
            Spec3("Great Tree", "Skyward Canopy Peak", 1700, 0.62f, 0.52f, "surface", 0xFFDDB892, 0xFF3F6212, 0xFF1A2E05, 0xFFFACC15, "Marine Commodore", 0xFF3B82F6, "Marine Rear Admiral", 0xFF1D4ED8, "Kilo Admiral", 0xFFF59E0B, listOf("Marine Commodore", "Kilo Admiral"), "jungle"),
            Spec3("Floating Turtle", "Ancient Shell Isle", 1775, 0.48f, 0.36f, "sky", 0xFFD4A373, 0xFF2D6A4F, 0xFF1B4332, 0xFF52B788, "Forest Pirate", 0xFF22C55E, "Mythological Pirate", 0xFF0EA5E9, "Beautiful Pirate", 0xFFC084FC, listOf("Forest Pirate", "Beautiful Pirate"), "sky"),
            Spec3("Castle on the Sea", "Citadel of Kings", 1950, 0.34f, 0.56f, "surface", 0xFFC7D2FE, 0xFF334155, 0xFF1E1B4B, 0xFFC084FC, "Peanut President", 0xFF818CF8, "Ice Cream Commander", 0xFFA855F7, "Rip Commander", 0xFFF43F5E, listOf("Peanut President", "Ice Cream Commander"), "castle"),
            Spec3("Haunted Castle", "Soul Reaper's Crypt", 1975, 0.15f, 0.52f, "surface", 0xFF64748B, 0xFF334155, 0xFF0F172A, 0xFFA855F7, "Reborn Skeleton", 0xFFCBD5E1, "Demonic Soul", 0xFF7E22CE, "Soul Reaper", 0xFFE11D48, listOf("Reborn Skeleton", "Soul Reaper"), "graveyard"),
            Spec3("Sea of Treats", "Candy Fortress", 2075, 0.84f, 0.32f, "surface", 0xFFFBCFE8, 0xFFF472B6, 0xFF831843, 0xFFFDE047, "Cookie Crafter", 0xFFFBBF24, "Cake Guard", 0xFFFB7185, "Cake Prince", 0xFFE11D48, listOf("Cookie Crafter", "Cake Prince"), "treats"),
            Spec3("Tiki Outpost", "Storm Sanctum Reworked", 2450, 0.62f, 0.16f, "surface", 0xFFE2C799, 0xFF14532D, 0xFF0F172A, 0xFFFACC15, "Isle Outlaw", 0xFFFB923C, "Sun-kissed Warrior", 0xFF22D3EE, "Tyrant of the Skies", 0xFFEF4444, listOf("Isle Outlaw", "Tyrant of the Skies"), "tiki"),
            Spec3("Submerged Island", "Abyssal Trench Domain", 2600, 0.52f, 0.92f, "underwater", 0xFF475569, 0xFF1E293B, 0xFF0F172A, 0xFF2DD4BF, "Deep Guard", 0xFF06B6D4, "Reef Warden", 0xFF6366F1, "Abyssal Warden", 0xFF00F5D4, listOf("Deep Guard", "Abyssal Warden"), "abyss")
        )
        return specs.mapIndexed { k, sp ->
            val hpScale = 4.2f + k * 0.9f
            val dmgScale = 2.6f + k * 0.45f
            val baseQuestXp = 18_000_000 + k * 7_500_000
            IslandDef(
                id = "s3_i${k + 1}",
                name = sp.name,
                subtitle = sp.subtitle,
                minLevel = sp.minLv,
                worldX = 32000f + (sp.nx - 0.5f) * 14000f,
                worldY = (sp.ny - 0.5f) * 12000f,
                radius = 660f,
                sandColor = Color(sp.sand),
                groundColor = Color(sp.ground),
                plateauColor = Color(sp.plateau),
                accentColor = Color(sp.accent),
                enemyName = sp.mob,
                enemyLevel = sp.minLv + 20,
                enemyHp = 4500f * hpScale,
                enemyDamage = 115f * dmgScale,
                enemyColor = Color(sp.mobCol),
                eliteName = sp.elite,
                eliteLevel = sp.minLv + 90,
                eliteHp = 7800f * hpScale,
                eliteDamage = 165f * dmgScale,
                eliteColor = Color(sp.eliteCol),
                bossName = sp.boss,
                bossLevel = (sp.minLv + 180).coerceAtMost(MAX_PLAYER_LEVEL.toInt()),
                bossHp = 22000f * hpScale,
                bossDamage = 240f * dmgScale,
                bossColor = Color(sp.bossCol),
                questRewardBeli = 95000 + k * 25000,
                questRewardXp = baseQuestXp,
                questKillsRequired = 4,
                sea = 3,
                npcNames = sp.npcs,
                theme = sp.theme,
                chartNx = sp.nx,
                chartNy = sp.ny,
                chartDepth = sp.depth
            )
        }
    }

    val firstSeaIslands: List<IslandDef>
        get() = islands.filter { it.sea == 1 }

    val secondSeaIslands: List<IslandDef>
        get() = islands.filter { it.sea == 2 }

    val thirdSeaIslands: List<IslandDef>
        get() = islands.filter { it.sea == 3 }

    val quests: List<QuestDef> = islands.flatMap { island ->
        if (island.sea >= 2) {
            listOf(
                QuestDef(
                    id = "${island.id}_q1",
                    islandId = island.id,
                    title = "Q1: ${island.enemyName}s",
                    targetName = island.enemyName,
                    requiredKills = 4,
                    rewardXp = (island.questRewardXp * 0.85).toInt(),
                    rewardBeli = island.questRewardBeli,
                    rewardBounty = island.questRewardBeli / 2,
                    isBossQuest = false
                ),
                QuestDef(
                    id = "${island.id}_q2",
                    islandId = island.id,
                    title = "Q2: ${island.eliteName}s",
                    targetName = island.eliteName,
                    requiredKills = 5,
                    rewardXp = island.questRewardXp,
                    rewardBeli = (island.questRewardBeli * 1.45).toInt(),
                    rewardBounty = island.questRewardBeli,
                    isBossQuest = false
                ),
                QuestDef(
                    id = "${island.id}_q3",
                    islandId = island.id,
                    title = "Q3: ${island.bossName}",
                    targetName = island.bossName,
                    requiredKills = 1,
                    rewardXp = (island.questRewardXp * 1.15).toInt(),
                    rewardBeli = (island.questRewardBeli * 2.2).toInt(),
                    rewardBounty = island.questRewardBeli * 2,
                    isBossQuest = true
                )
            )
        } else {
            listOf(
                QuestDef(
                    id = "${island.id}_mob",
                    islandId = island.id,
                    title = "Clear ${island.enemyName}s",
                    targetName = island.enemyName,
                    requiredKills = island.questKillsRequired,
                    rewardXp = island.questRewardXp,
                    rewardBeli = island.questRewardBeli,
                    rewardBounty = island.questRewardBeli / 2,
                    isBossQuest = false
                ),
                QuestDef(
                    id = "${island.id}_boss",
                    islandId = island.id,
                    title = "Defeat ${island.bossName}",
                    targetName = island.bossName,
                    requiredKills = 1,
                    rewardXp = (island.questRewardXp * 2.4).toInt(),
                    rewardBeli = (island.questRewardBeli * 2.6).toInt(),
                    rewardBounty = island.questRewardBeli * 2,
                    isBossQuest = true
                )
            )
        }
    }

    fun questsForIsland(islandId: String): List<QuestDef> = quests.filter { it.islandId == islandId }

    fun fruitById(id: String): FruitDef? = fruits.firstOrNull { it.id == id }
    fun fruitUnlockCost(fruit: FruitDef): Long = when (fruit.rarity) {
        FruitRarity.COMMON -> 2000L
        FruitRarity.UNCOMMON -> 5000L
        FruitRarity.RARE -> 12000L
        FruitRarity.LEGENDARY -> 35000L
        FruitRarity.MYTHICAL -> 90000L
    }
    fun swordById(id: String): SwordDef = swords.firstOrNull { it.id == id } ?: swords.first()
    fun gunById(id: String): GunDef = guns.firstOrNull { it.id == id } ?: guns.first()
    fun styleById(id: String): FightingStyleDef =
        fightingStyles.firstOrNull { it.id == id } ?: fightingStyles.first()
    fun islandById(id: String): IslandDef = islands.firstOrNull { it.id == id } ?: islands.first()
    fun questById(id: String): QuestDef? = quests.firstOrNull { it.id == id }

    fun rollRandomFruit(): FruitDef {
        val totalWeight = fruits.sumOf { it.rarity.weight }
        var ticket = Random.nextInt(totalWeight)
        for (fruit in fruits) {
            ticket -= fruit.rarity.weight
            if (ticket < 0) return fruit
        }
        return fruits.first()
    }
}
