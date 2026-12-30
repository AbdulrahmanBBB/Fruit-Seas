package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.random.Random

data class EnemyEntity(
    val id: Int,
    val islandId: String,
    val name: String,
    val level: Int,
    val isBoss: Boolean,
    val homeX: Float,
    val homeY: Float,
    val x: Float,
    val y: Float,
    val hp: Float,
    val maxHp: Float,
    val damage: Float,
    val color: Color,
    val attackCooldown: Float = 0f,
    val telegraphTimer: Float = 0f,
    val hurtFlash: Float = 0f,
    val respawnTimer: Float = 0f,
    val stunTimer: Float = 0f,
    val cumulativeStun: Float = 0f,
    val poisonTimer: Float = 0f,
    val poisonTick: Float = 0f,
    val poisonDamage: Float = 0f,
    val isRaidEnemy: Boolean = false,
    val facingAngle: Float = 0f,
    val patrolPhase: Float = 0f,
    val lungeTimer: Float = 0f,
    val venomTransformed: Boolean = false,
    val venomForm: String = "Hydra"
)

data class VenomAuraSource(
    val x: Float,
    val y: Float,
    val form: String = "Hydra",
    val isSelf: Boolean = false
)

data class ChestEntity(
    val id: Int,
    val islandId: String,
    val x: Float,
    val y: Float,
    val beliValue: Long,
    val respawnTimer: Float = 0f
)

data class ProjectileEntity(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val damage: Float,
    val life: Float,
    val maxLife: Float,
    val color: Color,
    val isBeam: Boolean = false,
    val sourceSlot: WeaponSlot = WeaponSlot.FRUIT,
    val angle: Float = 0f,
    val hitEnemyIds: Set<Int> = emptySet(),
    val fruitId: String = ""
)

data class RingEffect(
    val x: Float,
    val y: Float,
    val radius: Float,
    val maxRadius: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float,
    val strokeWidth: Float = 10f
)

data class Particle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float
)

data class FloatingText(
    val x: Float,
    val y: Float,
    val text: String,
    val color: Color,
    val life: Float,
    val maxLife: Float,
    val isBig: Boolean = false
)

data class Afterimage(
    val x: Float,
    val y: Float,
    val angle: Float,
    val life: Float,
    val color: Color
)

data class SlashArc(
    val x: Float,
    val y: Float,
    val angle: Float,
    val color: Color,
    val isFinisher: Boolean,
    val life: Float,
    val maxLife: Float
)

data class FruitSkillVfx(
    val type: String,
    val color: Color,
    val x: Float,
    val y: Float,
    val angle: Float,
    val life: Float,
    val maxLife: Float
)

data class GameWorldSnapshot(
    val playerX: Float = 0f,
    val playerY: Float = 160f,
    val playerAngle: Float = -PI.toFloat() / 2f,
    val walkPhase: Float = 0f,
    val hp: Float = 130f,
    val maxHp: Float = 130f,
    val energy: Float = 123f,
    val maxEnergy: Float = 123f,
    val activeSlot: WeaponSlot = WeaponSlot.FRUIT,
    val isSailing: Boolean = false,
    val isTransformed: Boolean = false,
    val transformTimer: Float = 0f,
    val attackAnimTimer: Float = 0f,
    val comboStep: Int = 0,
    val dashCooldown: Float = 0f,
    val m2Cooldown: Float = 0f,
    val skillCooldowns: Map<String, Float> = emptyMap(),
    val skillMaxCooldowns: Map<String, Float> = emptyMap(),
    val enemies: List<EnemyEntity> = emptyList(),
    val chests: List<ChestEntity> = emptyList(),
    val projectiles: List<ProjectileEntity> = emptyList(),
    val rings: List<RingEffect> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val floatingTexts: List<FloatingText> = emptyList(),
    val afterimages: List<Afterimage> = emptyList(),
    val screenShake: Float = 0f,
    val worldTime: Float = 0f,
    val currentIslandId: String = "starter_isle",
    val nearbyQuestNpc: Boolean = false,
    val nearbyQuestSlot: Int = 0,
    val nearbyFruitDealer: Boolean = false,
    val nearbySeaCaptain: Boolean = false,
    val auraEnabled: Boolean = false,
    val auraStage: Int = 0,
    val auraXp: Int = 0,
    val instinctEnabled: Boolean = false,
    val instinctDodges: Int = 3,
    val maxInstinctDodges: Int = 3,
    val instinctXp: Int = 0,
    val instinctBreakTimer: Float = 0f,
    val radarEnabled: Boolean = true,
    val flashStepCooldown: Float = 0f,
    val playerHeight: Float = 0f,
    val airJumpsLeft: Int = 10,
    val inCombatTimer: Float = 0f,
    val fragments: Long = 0L,
    val shards: Long = 0L,
    val awakenedFruitIds: Set<String> = emptySet(),
    val fruitShardUpgrades: Map<String, Int> = emptyMap(),
    val venomForm: Int = 0, // 0 = Hydra, 1 = Crawler (only active while isTransformed)
    val raidActive: Boolean = false,
    val raidWave: Int = 0,
    val raidMaxWaves: Int = 5,
    val combatState: String = "IDLE",
    val activeRace: PlayerRace = PlayerRace.HUMAN,
    val raceV3Timer: Float = 0f,
    val raceV3Cooldown: Float = 0f,
    val inWaterDamage: Boolean = false,
    val questBannerMessage: String? = null,
    val questBannerTimer: Float = 0f,
    val playerHitFlash: Float = 0f,
    val flightTimer: Float = 0f,
    val slashArcs: List<SlashArc> = emptyList(),
    val pvpCombat: Boolean = false,
    val equippedGunId: String = "flintlock",
    val ownedGunIds: Set<String> = setOf("flintlock"),
    val gunMastery: Map<String, Int> = mapOf("flintlock" to 1),
    val fury: Float = 50f,
    val maxFury: Float = 100f,
    val furyByFruit: Map<String, Float> = GameCatalog.FURY_FRUITS.associateWith { 50f },
    val fruitVfx: List<FruitSkillVfx> = emptyList(),
    val venomAuraSources: List<VenomAuraSource> = emptyList(),
    val dayNightTimeSec: Float = 0f
) {
    val isNightTime: Boolean
        get() = dayNightTimeSec >= GameEngine.DAY_DURATION_SEC

    val dayNightRemainingSec: Float
        get() = if (isNightTime) {
            (GameEngine.FULL_DAY_NIGHT_CYCLE_SEC - dayNightTimeSec).coerceAtLeast(0f)
        } else {
            (GameEngine.DAY_DURATION_SEC - dayNightTimeSec).coerceAtLeast(0f)
        }

    val dayNightPhaseFraction: Float
        get() = if (isNightTime) {
            ((dayNightTimeSec - GameEngine.DAY_DURATION_SEC) / GameEngine.NIGHT_DURATION_SEC).coerceIn(0f, 1f)
        } else {
            (dayNightTimeSec / GameEngine.DAY_DURATION_SEC).coerceIn(0f, 1f)
        }
}

data class WorldRewardEvent(
    val xpGain: Long = 0L,
    val beliGain: Long = 0L,
    val bountyGain: Long = 0L,
    val masteryFruitId: String? = null,
    val masterySwordId: String? = null,
    val masteryGunId: String? = null,
    val masteryGain: Long = 0L,
    val killedName: String? = null,
    val killedIslandId: String? = null,
    val isBoss: Boolean = false,
    val islandChangedTo: String? = null,
    val shardGain: Long = 0L
)

class GameEngine(initialIslandId: String = "starter_isle") {
    companion object {
        const val FURY_SPAWN_VALUE = 50f
        const val FURY_TRANSFORM_REQ = 100f
        const val FURY_PASSIVE_CHARGE_PER_SEC = 100f / 90f // 1m 30s from 0% to 100%
        const val FURY_TRANSFORM_DRAIN_PER_SEC = 7f
        const val FURY_HIT_GAIN = 5f
        const val FURY_KILL_GAIN = 25f
        const val VENOM_AURA_METERS = 20f
        const val VENOM_PX_PER_METER = 16f // 20m = 320px in world space
        const val VENOM_AURA_RADIUS = VENOM_AURA_METERS * VENOM_PX_PER_METER
        const val VENOM_AURA_HP_PCT_PER_SEC = 0.05f // 5% of maxHp every second
        const val DAY_DURATION_SEC = 30f * 60f // 30 minutes
        const val NIGHT_DURATION_SEC = 15f * 60f // 15 minutes
        const val FULL_DAY_NIGHT_CYCLE_SEC = DAY_DURATION_SEC + NIGHT_DURATION_SEC // 45 minutes
    }

    private var pendingFuryDelta = 0f
    private var venomAuraTickAccum = 0f
    private var nextId = 1
    private var joyX = 0f
    private var joyY = 0f
    private var playerVx = 0f
    private var playerVy = 0f
    private var dashTimer = 0f
    private var dashDirX = 0f
    private var dashDirY = -1f
    private var m1Cooldown = 0f
    private var comboResetTimer = 0f
    private var hitstopTimer = 0f
    private var playerVz = 0f
    private var invulnTimer = 0f
    private var regenTick = 0f
    private var instinctRegenTimer = 0f
    private var waterDmgTick = 0f

    var snapshot: GameWorldSnapshot
        private set

    init {
        val startIsland = GameCatalog.islandById(initialIslandId)
        val enemies = mutableListOf<EnemyEntity>()
        val chests = mutableListOf<ChestEntity>()
        for (island in GameCatalog.islands) {
            if (island.sea >= 2) {
                // Spawn 3 Tier-1 mobs (Q1) + 3 Tier-2 Elite mobs (Q2)
                for (i in 0 until 3) {
                    val angle = (i * (2.0 * PI / 3.0)).toFloat() + 0.35f
                    val dist = island.radius * 0.48f
                    val ex = island.worldX + cos(angle) * dist
                    val ey = island.worldY + sin(angle) * dist
                    enemies.add(
                        EnemyEntity(
                            id = nextId++,
                            islandId = island.id,
                            name = island.enemyName,
                            level = island.enemyLevel,
                            isBoss = false,
                            homeX = ex,
                            homeY = ey,
                            x = ex,
                            y = ey,
                            hp = island.enemyHp,
                            maxHp = island.enemyHp,
                            damage = island.enemyDamage,
                            color = island.enemyColor,
                            patrolPhase = i * 1.3f
                        )
                    )
                }
                for (i in 0 until 3) {
                    val angle = (i * (2.0 * PI / 3.0)).toFloat() + 1.35f
                    val dist = island.radius * 0.56f
                    val ex = island.worldX + cos(angle) * dist
                    val ey = island.worldY + sin(angle) * dist
                    enemies.add(
                        EnemyEntity(
                            id = nextId++,
                            islandId = island.id,
                            name = island.eliteName,
                            level = island.eliteLevel,
                            isBoss = false,
                            homeX = ex,
                            homeY = ey,
                            x = ex,
                            y = ey,
                            hp = island.eliteHp,
                            maxHp = island.eliteHp,
                            damage = island.eliteDamage,
                            color = island.eliteColor,
                            patrolPhase = i * 1.9f
                        )
                    )
                }
            } else {
                val nonBossNpcs = island.npcNames.filterNot { it.equals(island.bossName, ignoreCase = true) }
                    .ifEmpty { listOf(island.enemyName) }
                val mobCount = maxOf(5, nonBossNpcs.size * 2)
                for (i in 0 until mobCount) {
                    val angle = (i * (2.0 * PI / mobCount)).toFloat() + 0.4f
                    val dist = island.radius * 0.46f
                    val ex = island.worldX + cos(angle) * dist
                    val ey = island.worldY + sin(angle) * dist
                    val npcLabel = nonBossNpcs[i % nonBossNpcs.size]
                    enemies.add(
                        EnemyEntity(
                            id = nextId++,
                            islandId = island.id,
                            name = npcLabel,
                            level = island.enemyLevel + (i % 2) * 3,
                            isBoss = false,
                            homeX = ex,
                            homeY = ey,
                            x = ex,
                            y = ey,
                            hp = island.enemyHp,
                            maxHp = island.enemyHp,
                            damage = island.enemyDamage,
                            color = island.enemyColor,
                            patrolPhase = i * 1.3f
                        )
                    )
                }
            }
            // Island Boss in upper-center arena
            enemies.add(
                EnemyEntity(
                    id = nextId++,
                    islandId = island.id,
                    name = island.bossName,
                    level = island.bossLevel,
                    isBoss = true,
                    homeX = island.worldX,
                    homeY = island.worldY - island.radius * 0.36f,
                    x = island.worldX,
                    y = island.worldY - island.radius * 0.36f,
                    hp = island.bossHp,
                    maxHp = island.bossHp,
                    damage = island.bossDamage,
                    color = island.bossColor,
                    venomTransformed = island.bossName.contains("Hydra", ignoreCase = true),
                    venomForm = "Hydra"
                )
            )
            // 3 Treasure Chests per island
            for (c in 0 until 3) {
                val angle = (c * 2.1f) + 0.9f
                val dist = island.radius * 0.62f
                chests.add(
                    ChestEntity(
                        id = nextId++,
                        islandId = island.id,
                        x = island.worldX + cos(angle) * dist,
                        y = island.worldY + sin(angle) * dist,
                        beliValue = (180L + island.minLevel * 18L)
                    )
                )
            }
        }
        snapshot = GameWorldSnapshot(
            playerX = startIsland.worldX,
            playerY = startIsland.worldY + 190f,
            currentIslandId = startIsland.id,
            enemies = enemies,
            chests = chests
        )
    }

    fun setJoystick(x: Float, y: Float) {
        val len = hypot(x, y)
        if (len > 1f) {
            joyX = x / len
            joyY = y / len
        } else {
            joyX = x
            joyY = y
        }
    }

    fun selectSlot(slot: WeaponSlot) {
        snapshot = snapshot.copy(activeSlot = slot)
    }

    fun toggleBoat() {
        val next = !snapshot.isSailing
        val texts = snapshot.floatingTexts.toMutableList()
        val msg = if (next) "Sloop Deployed!" else "Docked!"
        texts.add(FloatingText(snapshot.playerX, snapshot.playerY - 46f, msg, Color(0xFF5CE1FF), 1.1f, 1.1f))
        val rings = snapshot.rings.toMutableList()
        rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 20f, 88f, Color(0xFF5CE1FF), 0.35f, 0.35f, 6f))
        snapshot = snapshot.copy(isSailing = next, floatingTexts = texts, rings = rings)
    }

    fun teleportToIsland(islandId: String) {
        val island = GameCatalog.islandById(islandId)
        val rings = snapshot.rings.toMutableList()
        rings.add(RingEffect(island.worldX, island.worldY + 190f, 16f, 130f, Color(0xFFFFD166), 0.5f, 0.5f, 8f))
        val texts = snapshot.floatingTexts.toMutableList()
        texts.add(FloatingText(island.worldX, island.worldY + 130f, island.name.uppercase(), Color(0xFFFFD166), 1.6f, 1.6f, true))
        snapshot = snapshot.copy(
            playerX = island.worldX,
            playerY = island.worldY + 190f,
            isSailing = false,
            currentIslandId = island.id,
            rings = rings,
            floatingTexts = texts
        )
    }

    fun syncVitalsToProfile(profile: PlayerProfile) {
        val mHp = profile.maxHp
        val mEn = profile.maxEnergy
        snapshot = snapshot.copy(
            maxHp = mHp,
            hp = mHp,
            maxEnergy = mEn,
            energy = mEn
        )
    }

    fun resetTransformation() {
        pendingFuryDelta = 0f
        snapshot = snapshot.copy(
            isTransformed = false,
            transformTimer = 0f,
            venomForm = 0
        )
    }

    private fun addFury(delta: Float, fruitId: String, transformed: Boolean = snapshot.isTransformed) {
        if (fruitId !in GameCatalog.FURY_FRUITS) return
        if (transformed) return // Don't refill mid-transformation
        if (delta <= 0f) return
        pendingFuryDelta += delta
    }

    private fun addFuryOnHit(fruitId: String, transformed: Boolean = snapshot.isTransformed) {
        addFury(FURY_HIT_GAIN, fruitId, transformed)
    }

    private fun addFuryOnKill(fruitId: String, transformed: Boolean = snapshot.isTransformed) {
        addFury(FURY_KILL_GAIN, fruitId, transformed)
    }

    private fun flushCombatFury(baseFury: Float, fruitId: String, transformed: Boolean): Float {
        val delta = pendingFuryDelta
        pendingFuryDelta = 0f
        if (delta <= 0f || fruitId !in GameCatalog.FURY_FRUITS || transformed) return baseFury
        return (baseFury + delta).coerceIn(0f, snapshot.maxFury)
    }

    fun showBanner(msg: String) {
        snapshot = snapshot.copy(questBannerMessage = msg, questBannerTimer = 2.6f)
    }

    fun activeSkills(profile: PlayerProfile): List<SkillDef> = when (snapshot.activeSlot) {
        WeaponSlot.FRUIT -> GameCatalog.fruitById(profile.equippedFruitId)?.skills ?: emptyList()
        WeaponSlot.SWORD -> GameCatalog.swordById(profile.equippedSwordId).skills
        WeaponSlot.GUN -> GameCatalog.gunById(snapshot.equippedGunId).skills
        WeaponSlot.MELEE -> GameCatalog.styleById(profile.activeFightingStyle).skills
    }

    fun triggerDash() {
        if (snapshot.dashCooldown > 0f || snapshot.energy < 8f) return
        val len = hypot(joyX, joyY)
        if (len > 0.1f) {
            dashDirX = joyX / len
            dashDirY = joyY / len
        } else {
            dashDirX = cos(snapshot.playerAngle)
            dashDirY = sin(snapshot.playerAngle)
        }
        dashTimer = 0.22f
        invulnTimer = 0.3f
        val newEnergy = (snapshot.energy - 8f).coerceAtLeast(0f)
        val rings = snapshot.rings.toMutableList()
        rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 12f, 58f, Color(0xFFB8F2FF), 0.25f, 0.25f, 5f))
        val afterimages = snapshot.afterimages.toMutableList()
        if (afterimages.size < 10) {
            afterimages.add(Afterimage(snapshot.playerX, snapshot.playerY, atan2(dashDirY, dashDirX), 0.28f, Color(0xFF5CE1FF)))
        }
        snapshot = snapshot.copy(
            energy = newEnergy,
            dashCooldown = if (snapshot.isSailing) 1.0f else 1.35f,
            playerAngle = atan2(dashDirY, dashDirX),
            rings = rings,
            afterimages = afterimages
        )
    }

    fun setRace(race: PlayerRace) {
        snapshot = snapshot.copy(activeRace = race)
    }

    fun addFragments(amount: Long) {
        if (amount <= 0L) return
        snapshot = snapshot.copy(fragments = snapshot.fragments + amount)
    }

    fun addShards(amount: Long) {
        if (amount <= 0L) return
        snapshot = snapshot.copy(shards = snapshot.shards + amount)
    }

    fun applyCombatExtras(
        fragments: Long,
        shards: Long = 0L,
        auraStage: Int,
        auraXp: Int,
        instinctXp: Int,
        race: PlayerRace,
        awakenedFruitIds: Set<String> = emptySet(),
        fruitShardUpgrades: Map<String, Int> = emptyMap(),
        venomForm: Int = 0,
        equippedGunId: String = "flintlock",
        ownedGunIds: Set<String> = setOf("flintlock"),
        gunMastery: Map<String, Int> = mapOf("flintlock" to 1)
    ) {
        val maxDodges = (3 + (instinctXp / 6)).coerceIn(3, 8)
        snapshot = snapshot.copy(
            fragments = fragments.coerceAtLeast(0L),
            shards = shards.coerceAtLeast(0L),
            auraStage = auraStage.coerceIn(0, 5),
            auraXp = auraXp.coerceAtLeast(0),
            instinctXp = instinctXp.coerceAtLeast(0),
            maxInstinctDodges = maxDodges,
            instinctDodges = maxDodges,
            activeRace = race,
            awakenedFruitIds = awakenedFruitIds,
            fruitShardUpgrades = fruitShardUpgrades,
            venomForm = venomForm.coerceIn(0, 1),
            equippedGunId = equippedGunId.ifBlank { "flintlock" },
            ownedGunIds = ownedGunIds + "flintlock",
            gunMastery = gunMastery.ifEmpty { mapOf("flintlock" to 1) }
        )
    }

    fun setEquippedGun(gunId: String, unlock: Boolean = false) {
        val nextOwned = if (unlock) snapshot.ownedGunIds + gunId else snapshot.ownedGunIds
        val nextMastery = if (gunId !in snapshot.gunMastery) {
            snapshot.gunMastery + (gunId to 1)
        } else snapshot.gunMastery
        snapshot = snapshot.copy(
            equippedGunId = gunId,
            ownedGunIds = nextOwned,
            gunMastery = nextMastery,
            activeSlot = WeaponSlot.GUN
        )
    }

    fun addGunMastery(gunId: String, amount: Int) {
        if (amount <= 0) return
        val cur = snapshot.gunMastery[gunId] ?: 1
        val nextMap = snapshot.gunMastery.toMutableMap()
        nextMap[gunId] = (cur + amount).coerceAtMost(600)
        snapshot = snapshot.copy(gunMastery = nextMap)
    }

    fun upgradeFruitShard(fruitId: String): Boolean {
        val f = GameCatalog.fruitById(fruitId) ?: return false
        if (snapshot.shards < 3L) {
            showBanner("Need 3 Shards to upgrade ${f.name}!")
            return false
        }
        val nextTier = (snapshot.fruitShardUpgrades[fruitId] ?: 0) + 1
        val nextMap = snapshot.fruitShardUpgrades.toMutableMap()
        nextMap[fruitId] = nextTier
        snapshot = snapshot.copy(
            shards = snapshot.shards - 3L,
            fruitShardUpgrades = nextMap
        )
        showBanner("${f.name} SHARD +$nextTier! (+${nextTier * 15}% DMG)")
        return true
    }

    fun cycleVenomForm(equippedFruitId: String): Boolean {
        if (equippedFruitId != "venom") {
            showBanner("Equip Venom first.")
            return false
        }
        if (!snapshot.isTransformed) {
            snapshot = snapshot.copy(venomForm = 0)
            showBanner("Transform with Venom first before switching Hydra / Crawler.")
            return false
        }
        val nextForm = (snapshot.venomForm + 1) % 2
        val label = if (nextForm == 0) "Venom Form: Hydra" else "Venom Form: Crawler"
        val ringCol = if (nextForm == 0) Color(0xFF84CC16) else Color(0xFF4D7C0F)
        val rings = snapshot.rings.toMutableList()
        rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 14f, 130f, ringCol, 0.45f, 0.45f, 10f))
        val particles = snapshot.particles.toMutableList()
        spawnBurst(snapshot.playerX, snapshot.playerY, ringCol, 16, particles)
        snapshot = snapshot.copy(
            venomForm = nextForm,
            rings = rings,
            particles = particles
        )
        showBanner(label)
        return true
    }

    fun awakenFruit(fruitId: String): Boolean {
        val f = GameCatalog.fruitById(fruitId) ?: return false
        if (fruitId in snapshot.awakenedFruitIds) {
            showBanner("${f.name} is already Awakened!")
            return false
        }
        if (snapshot.fragments < 500L) {
            showBanner("Need 500 ƒ to Awaken ${f.name}!")
            return false
        }
        snapshot = snapshot.copy(
            fragments = snapshot.fragments - 500L,
            awakenedFruitIds = snapshot.awakenedFruitIds + fruitId
        )
        showBanner("AWAKENED ${f.name.uppercase()}! (1.35× DMG)")
        return true
    }

    fun startRaid(profile: PlayerProfile): Boolean {
        if (snapshot.raidActive) {
            showBanner("Raid Wave ${snapshot.raidWave}/5 in progress!")
            return false
        }
        if (snapshot.fragments < 250L) {
            showBanner("Need 250 ƒ to start a Raid!")
            return false
        }
        val enemies = spawnRaidWave(1, profile, snapshot.enemies.filterNot { it.isRaidEnemy })
        val rings = snapshot.rings.toMutableList()
        rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 20f, 180f, Color(0xFFC084FC), 0.55f, 0.55f, 14f))
        snapshot = snapshot.copy(
            fragments = snapshot.fragments - 250L,
            raidActive = true,
            raidWave = 1,
            raidMaxWaves = 5,
            enemies = enemies,
            rings = rings
        )
        showBanner("RAID WAVE 1/5 STARTED!")
        return true
    }

    private fun spawnRaidWave(wave: Int, profile: PlayerProfile, baseList: List<EnemyEntity>): List<EnemyEntity> {
        val out = baseList.toMutableList()
        val isBossWave = wave >= 5
        val count = if (isBossWave) 1 else 4
        val islandId = snapshot.currentIslandId
        for (i in 0 until count) {
            val a = (i * (2.0 * PI / count)).toFloat() + 0.3f
            val dist = if (isBossWave) 170f else 155f
            val ex = snapshot.playerX + cos(a) * dist
            val ey = snapshot.playerY + sin(a) * dist
            val lvl = (profile.level.toInt() + wave * 3).coerceAtLeast(1)
            val hp = (if (isBossWave) 650f else 110f) + lvl * (if (isBossWave) 48f else 18f)
            out.add(
                EnemyEntity(
                    id = nextId++,
                    islandId = islandId,
                    name = if (isBossWave) "Raid Commander" else "Raider W$wave",
                    level = lvl,
                    isBoss = isBossWave,
                    isRaidEnemy = true,
                    homeX = ex,
                    homeY = ey,
                    x = ex,
                    y = ey,
                    hp = hp,
                    maxHp = hp,
                    damage = (if (isBossWave) 26f else 11f) + lvl * 0.9f,
                    color = if (isBossWave) Color(0xFF991B1B) else Color(0xFFA855F7)
                )
            )
        }
        return out
    }

    fun triggerAirJump() {
        val maxAir = if (snapshot.activeRace == PlayerRace.ANGEL) 12 else 10
        if (snapshot.isSailing) {
            playerVz = 15.5f
            val rings = snapshot.rings.toMutableList()
            rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 12f, 64f, Color(0xFF5CE1FF), 0.32f, 0.32f, 6f))
            val texts = snapshot.floatingTexts.toMutableList()
            texts.add(FloatingText(snapshot.playerX, snapshot.playerY - 40f, "EXITED BOAT!", Color(0xFF5CE1FF), 0.85f, 0.85f))
            snapshot = snapshot.copy(
                isSailing = false,
                airJumpsLeft = maxAir,
                playerHeight = maxOf(snapshot.playerHeight, 0.35f),
                rings = rings,
                floatingTexts = texts
            )
            return
        }
        if (snapshot.airJumpsLeft <= 0 || snapshot.energy < 15f) return
        playerVz = 14.5f
        val rings = snapshot.rings.toMutableList()
        rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 10f, 52f, Color.White, 0.28f, 0.28f, 5f))
        val texts = snapshot.floatingTexts.toMutableList()
        texts.add(FloatingText(snapshot.playerX, snapshot.playerY - 36f, "GEPPO", Color(0xFFE0F2FE), 0.55f, 0.55f))
        snapshot = snapshot.copy(
            energy = (snapshot.energy - 15f).coerceAtLeast(0f),
            airJumpsLeft = (snapshot.airJumpsLeft - 1).coerceAtLeast(0),
            playerHeight = maxOf(snapshot.playerHeight, 0.25f),
            rings = rings,
            floatingTexts = texts
        )
        // Ensure maxAir stays referenced cleanly
        if (snapshot.airJumpsLeft > maxAir) {
            snapshot = snapshot.copy(airJumpsLeft = maxAir)
        }
    }

    fun toggleAura() {
        val next = !snapshot.auraEnabled
        val texts = snapshot.floatingTexts.toMutableList()
        val msg = if (next) "Aura ON (Stage ${snapshot.auraStage})" else "Aura OFF"
        texts.add(FloatingText(snapshot.playerX, snapshot.playerY - 48f, msg, Color(0xFFC084FC), 0.9f, 0.9f))
        val rings = snapshot.rings.toMutableList()
        if (next) rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 10f, 64f, Color(0xFF1F2937), 0.28f, 0.28f, 8f))
        snapshot = snapshot.copy(auraEnabled = next, floatingTexts = texts, rings = rings)
    }

    fun toggleInstinct() {
        if (!snapshot.instinctEnabled && snapshot.instinctBreakTimer > 0f) {
            showBanner("Instinct broken! ${String.format("%.1f", snapshot.instinctBreakTimer)}s")
            return
        }
        val next = !snapshot.instinctEnabled
        val nextDodges = if (next && snapshot.instinctDodges <= 0) snapshot.maxInstinctDodges else snapshot.instinctDodges
        val texts = snapshot.floatingTexts.toMutableList()
        val msg = if (next) "Instinct ON ($nextDodges/${snapshot.maxInstinctDodges})" else "Instinct OFF"
        texts.add(FloatingText(snapshot.playerX, snapshot.playerY - 48f, msg, Color(0xFF38BDF8), 0.9f, 0.9f))
        val rings = snapshot.rings.toMutableList()
        if (next) {
            rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 10f, 120f, Color(0xFF38BDF8), 0.45f, 0.45f, 6f))
        }
        snapshot = snapshot.copy(
            instinctEnabled = next,
            instinctDodges = nextDodges,
            pvpCombat = false,
            floatingTexts = texts,
            rings = rings
        )
    }

    fun toggleRadar() {
        val next = !snapshot.radarEnabled
        val texts = snapshot.floatingTexts.toMutableList()
        val msg = if (next) "NPC Radar ON" else "NPC Radar OFF"
        texts.add(FloatingText(snapshot.playerX, snapshot.playerY - 48f, msg, Color(0xFF38BDF8), 0.9f, 0.9f))
        snapshot = snapshot.copy(radarEnabled = next, floatingTexts = texts)
    }

    fun triggerFlashStep() {
        if (snapshot.flashStepCooldown > 0f || snapshot.energy < 12f) return
        val aim = autoAimAngle(320f)
        val dist = 230f
        val startX = snapshot.playerX
        val startY = snapshot.playerY
        val targetX = startX + cos(aim) * dist
        val targetY = startY + sin(aim) * dist
        val afterimages = snapshot.afterimages.toMutableList()
        for (i in 0..3) {
            val f = i / 3f
            afterimages.add(Afterimage(startX + (targetX - startX) * f, startY + (targetY - startY) * f, aim, 0.32f, Color(0xFF00E5FF)))
        }
        val rings = snapshot.rings.toMutableList()
        rings.add(RingEffect(startX, startY, 10f, 52f, Color(0xFFFFFFFF), 0.25f, 0.25f, 5f))
        rings.add(RingEffect(targetX, targetY, 10f, 70f, Color(0xFF00E5FF), 0.3f, 0.3f, 6f))
        val texts = snapshot.floatingTexts.toMutableList()
        texts.add(FloatingText(targetX, targetY - 42f, "FLASH STEP!", Color(0xFF00E5FF), 0.85f, 0.85f))
        invulnTimer = maxOf(invulnTimer, 0.32f)
        snapshot = snapshot.copy(
            playerX = targetX,
            playerY = targetY,
            playerAngle = aim,
            energy = (snapshot.energy - 12f).coerceAtLeast(0f),
            flashStepCooldown = 6.0f,
            afterimages = afterimages,
            rings = rings,
            floatingTexts = texts
        )
    }

    fun triggerRaceV3(profile: PlayerProfile): List<WorldRewardEvent> {
        if (snapshot.raceV3Cooldown > 0f) {
            showBanner("${snapshot.activeRace.v3Name}: ${String.format("%.0f", snapshot.raceV3Cooldown)}s")
            return emptyList()
        }
        val race = snapshot.activeRace
        val rewards = mutableListOf<WorldRewardEvent>()
        var hp = snapshot.hp
        var energy = snapshot.energy
        val enemies = snapshot.enemies.toMutableList()
        val particles = snapshot.particles.toMutableList()
        val rings = snapshot.rings.toMutableList()
        val texts = snapshot.floatingTexts.toMutableList()
        val auraColor = when (race) {
            PlayerRace.HUMAN -> Color(0xFFFF5252)
            PlayerRace.SHARK -> Color(0xFF00B4D8)
            PlayerRace.MINK -> Color(0xFF4ADE80)
            PlayerRace.ANGEL -> Color(0xFFFDE047)
            PlayerRace.CYBORG -> Color(0xFF38BDF8)
            PlayerRace.GHOUL -> Color(0xFFC084FC)
        }
        rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 18f, 165f, auraColor, 0.55f, 0.55f, 12f))
        spawnBurst(snapshot.playerX, snapshot.playerY, auraColor, 18, particles)
        texts.add(FloatingText(snapshot.playerX, snapshot.playerY - 60f, "${race.v3Name.uppercase()}!", auraColor, 1.3f, 1.3f, true))

        when (race) {
            PlayerRace.ANGEL -> {
                val heal = profile.maxHp * 0.35f
                hp = (hp + heal).coerceAtMost(profile.maxHp)
                texts.add(FloatingText(snapshot.playerX, snapshot.playerY - 36f, "+${heal.toInt()} HP", Color(0xFF4ADE80), 1.0f, 1.0f))
            }
            PlayerRace.CYBORG -> {
                energy = (energy + profile.maxEnergy * 0.5f).coerceAtMost(profile.maxEnergy)
                val zapDmg = (24f + profile.level * 1.4f + profile.fruitStat * 2.5f) * profile.bountyDamageMult
                for (i in enemies.indices) {
                    val e = enemies[i]
                    if (e.respawnTimer <= 0f && hypot(e.x - snapshot.playerX, e.y - snapshot.playerY) <= 175f) {
                        val a = atan2(e.y - snapshot.playerY, e.x - snapshot.playerX)
                        val res = damageEnemy(e, zapDmg, true, auraColor, a, profile, snapshot.activeSlot, particles, texts, stunSec = 0.8f)
                        enemies[i] = res.first
                        res.second?.let { rewards.add(it) }
                    }
                }
            }
            else -> Unit
        }

        val curFruitId = profile.equippedFruitId
        val hasFuryFruit = curFruitId in GameCatalog.FURY_FRUITS
        val curFury = if (hasFuryFruit) (snapshot.furyByFruit[curFruitId] ?: FURY_SPAWN_VALUE).coerceIn(0f, snapshot.maxFury) else 0f
        val nextFury = flushCombatFury(curFury, curFruitId, snapshot.isTransformed)
        val nextFuryByFruit = if (hasFuryFruit) snapshot.furyByFruit + (curFruitId to nextFury) else snapshot.furyByFruit

        snapshot = snapshot.copy(
            hp = hp,
            energy = energy,
            fury = nextFury,
            furyByFruit = nextFuryByFruit,
            raceV3Timer = 8.0f,
            raceV3Cooldown = 28.0f,
            enemies = enemies,
            particles = particles,
            rings = rings,
            floatingTexts = texts,
            screenShake = maxOf(snapshot.screenShake, 9f)
        )
        return rewards
    }

    fun triggerM1(profile: PlayerProfile): List<WorldRewardEvent> {
        if (m1Cooldown > 0f) return emptyList()
        val rewards = mutableListOf<WorldRewardEvent>()
        val nextCombo = if (comboResetTimer <= 0f) 0 else (snapshot.comboStep + 1) % 4
        comboResetTimer = 1.2f
        val isFinisher = nextCombo == 3
        val comboBonus = when (nextCombo) {
            2 -> 1.15f
            3 -> 1.65f
            else -> 1.0f
        }
        val titanBoost = if (snapshot.isTransformed) 1.45f else 1.0f
        val auraBoost = if (snapshot.auraEnabled && snapshot.activeSlot != WeaponSlot.FRUIT) {
            1.10f + snapshot.auraStage * 0.01f
        } else 1.0f
        val masteryLevel = when (snapshot.activeSlot) {
            WeaponSlot.FRUIT -> profile.masteryForFruit(profile.equippedFruitId)
            WeaponSlot.SWORD -> profile.masteryForSword(profile.equippedSwordId)
            WeaponSlot.GUN -> snapshot.gunMastery[snapshot.equippedGunId] ?: 1
            WeaponSlot.MELEE -> 1
        }
        val masteryBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT) {
            GameCatalog.fruitMasteryDamageMult(masteryLevel)
        } else {
            1f + ((masteryLevel - 1).coerceIn(0, 599) / 599f) * 0.50f
        }
        val awkBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT && profile.equippedFruitId in snapshot.awakenedFruitIds) 1.35f else 1.0f
        val shardBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT) {
            1f + (snapshot.fruitShardUpgrades[profile.equippedFruitId] ?: 0) * 0.15f
        } else 1.0f
        val venomBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT && profile.equippedFruitId == "venom" && snapshot.isTransformed) {
            when (snapshot.venomForm) {
                0 -> 1.30f // Hydra
                1 -> 1.18f // Crawler
                else -> 1.0f
            }
        } else 1.0f
        val raceDmgBoost = if (snapshot.raceV3Timer > 0f) {
            when (snapshot.activeRace) {
                PlayerRace.HUMAN -> 1.30f
                PlayerRace.GHOUL -> 1.25f
                else -> 1.0f
            }
        } else 1.0f
        val fruitId = profile.equippedFruitId
        val activeFruitFury = if (fruitId in GameCatalog.FURY_FRUITS) {
            (snapshot.furyByFruit[fruitId] ?: FURY_SPAWN_VALUE).coerceIn(0f, snapshot.maxFury)
        } else 0f
        val furyBonus = 1f + (activeFruitFury / snapshot.maxFury.coerceAtLeast(1f)).coerceIn(0f, 1f) * 0.25f
        val totalMult = comboBonus * titanBoost * auraBoost * masteryBonus * awkBonus * shardBonus * venomBonus * raceDmgBoost * furyBonus * profile.bountyDamageMult
        val isFruitTransformed = snapshot.isTransformed
        val rawFruitM1 = if (snapshot.activeSlot == WeaponSlot.FRUIT) GameCatalog.FRUIT_M1_CONFIG[fruitId] else null
        val fruitM1 = rawFruitM1?.takeIf { !it.requiresTransform || isFruitTransformed }

        val (baseDmg, range, color) = when (snapshot.activeSlot) {
            WeaponSlot.MELEE -> {
                val style = GameCatalog.styleById(profile.activeFightingStyle)
                Triple((style.baseDamage + profile.meleeStat * 3.8f) * totalMult, 108f, style.accentColor)
            }
            WeaponSlot.SWORD -> {
                val sword = GameCatalog.swordById(profile.equippedSwordId)
                Triple((sword.baseDamage + profile.swordStat * 4.2f) * totalMult, sword.range, sword.slashColor)
            }
            WeaponSlot.GUN -> {
                val gun = GameCatalog.gunById(snapshot.equippedGunId)
                Triple((gun.baseDamage + profile.fruitStat * 3.4f + profile.meleeStat * 1.4f) * totalMult, gun.range, gun.bulletColor)
            }
            WeaponSlot.FRUIT -> {
                val fruitDef = GameCatalog.fruitById(fruitId)
                if (fruitM1 != null) {
                    val bonus = fruitDef?.m1DamageBonus ?: 1f
                    Triple((fruitM1.dmg * bonus + profile.fruitStat * 7.2f) * totalMult, fruitM1.reach, fruitM1.color)
                } else if (fruitDef != null) {
                    val baseM1 = GameCatalog.fruitM1RawBase(fruitDef)
                    Triple(
                        (baseM1 * fruitDef.m1DamageBonus + profile.fruitStat * 7.2f) * totalMult,
                        fruitDef.m1Range.coerceAtLeast(108f),
                        fruitDef.elementColor
                    )
                } else {
                    val style = GameCatalog.styleById(profile.activeFightingStyle)
                    Triple((style.baseDamage + profile.fruitStat * 6.0f + profile.meleeStat * 2.0f) * totalMult, 104f, style.accentColor)
                }
            }
        }

        val reach = if (snapshot.isTransformed) range * 1.35f else range
        m1Cooldown = when {
            fruitM1 != null -> if (isFinisher) fruitM1.cd * 1.25f else fruitM1.cd
            snapshot.activeSlot == WeaponSlot.GUN -> 0.28f
            snapshot.activeSlot == WeaponSlot.SWORD -> if (isFinisher) 0.34f else 0.25f
            else -> if (isFinisher) 0.32f else 0.22f
        }

        val aimAngle = autoAimAngle(reach + 120f)
        val hitX = snapshot.playerX + cos(aimAngle) * (reach * 0.62f)
        val hitY = snapshot.playerY + sin(aimAngle) * (reach * 0.62f)

        val rings = snapshot.rings.toMutableList()
        rings.add(RingEffect(hitX, hitY, 12f, reach * 0.72f, color, 0.2f, 0.2f, if (isFinisher) 11f else 6f))
        val slashArcs = snapshot.slashArcs.toMutableList()
        val slashCol = if (snapshot.activeSlot == WeaponSlot.FRUIT && profile.equippedFruitId == "venom") {
            Color(0xFFA3E635)
        } else color
        if (slashArcs.size < 6) {
            val arcLife = if (isFinisher) 0.24f else 0.17f
            slashArcs.add(SlashArc(hitX, hitY, aimAngle, slashCol, isFinisher, arcLife, arcLife))
        }

        val enemies = snapshot.enemies.toMutableList()
        val particles = snapshot.particles.toMutableList()
        val texts = snapshot.floatingTexts.toMutableList()
        var shake = snapshot.screenShake
        var hp = snapshot.hp
        var fragments = snapshot.fragments
        val projectiles = snapshot.projectiles.toMutableList()

        var hitAny = false
        if (snapshot.activeSlot == WeaponSlot.GUN) {
            val muzzleX = snapshot.playerX + cos(aimAngle) * 26f
            val muzzleY = snapshot.playerY + sin(aimAngle) * 26f
            projectiles.add(
                ProjectileEntity(
                    id = nextId++,
                    x = muzzleX,
                    y = muzzleY,
                    vx = cos(aimAngle) * 780f,
                    vy = sin(aimAngle) * 780f,
                    radius = 12f,
                    damage = baseDmg,
                    life = 0.65f,
                    maxLife = 0.65f,
                    color = color,
                    sourceSlot = WeaponSlot.GUN,
                    angle = aimAngle
                )
            )
            spawnBurst(muzzleX, muzzleY, color, 6, particles)
            shake = maxOf(shake, 3f)
        } else {
            for (i in enemies.indices) {
                val e = enemies[i]
                if (e.respawnTimer > 0f) continue
                val d = hypot(e.x - hitX, e.y - hitY)
                val hitRadius = if (e.isBoss) reach * 0.85f + 26f else reach * 0.78f + 16f
                if (d <= hitRadius) {
                    hitAny = true
                    val crit = isFinisher || Random.nextFloat() < 0.16f
                    val finalDmg = (baseDmg * if (crit) 1.5f else 1f) * (0.94f + Random.nextFloat() * 0.12f)
                    val res = damageEnemy(
                        e, finalDmg, crit, color, aimAngle, profile, snapshot.activeSlot, particles, texts,
                        stunSec = if (isFinisher) 0.9f else 0.25f,
                        knockMult = if (isFinisher) 1.85f else 1.0f
                    )
                    enemies[i] = res.first
                    res.second?.let { ev ->
                        rewards.add(ev)
                        if (ev.isBoss) {
                            val sea = GameCatalog.islandById(ev.killedIslandId ?: "starter_isle").sea
                            val fGain = when (sea) { 3 -> 600L; 2 -> 350L; else -> 150L }
                            val sGain = when (sea) { 3 -> 4L; 2 -> 2L; else -> 1L }
                            texts.add(FloatingText(e.x, e.y - 74f, "+$fGain ƒ  +$sGain SHARD", Color(0xFFC084FC), 1.15f, 1.15f, true))
                        }
                    }
                    if (snapshot.raceV3Timer > 0f && snapshot.activeRace == PlayerRace.GHOUL) {
                        hp = (hp + finalDmg * 0.08f).coerceAtMost(profile.maxHp)
                    }
                    shake = maxOf(shake, if (isFinisher) 10f else if (crit) 8f else 4f)
                }
            }
        }
        if (hitAny && isFinisher) {
            hitstopTimer = 0.05f
        }

        // Advance Armament Aura XP & visual stage (0 -> 5) from landing hits
        var auraStage = snapshot.auraStage
        var auraXp = snapshot.auraXp
        if (hitAny && snapshot.auraEnabled) {
            auraXp++
            val nextThreshold = auraStageThreshold(auraStage)
            if (auraStage < 5 && auraXp >= nextThreshold) {
                auraStage++
                showBanner("Aura Stage $auraStage Unlocked!")
            }
        }

        // Only Kitsune claw M1 fires a foxfire projectile on the 4th combo hit; Gun fires bullets above; Sword/Melee/other M1s are pure melee
        if (snapshot.activeSlot == WeaponSlot.FRUIT && fruitM1?.mode == "kitsune_claw" && isFinisher) {
            projectiles.add(
                ProjectileEntity(
                    id = nextId++,
                    x = snapshot.playerX + cos(aimAngle) * 28f,
                    y = snapshot.playerY + sin(aimAngle) * 28f,
                    vx = cos(aimAngle) * 600f,
                    vy = sin(aimAngle) * 600f,
                    radius = 22f,
                    damage = baseDmg * 0.8f,
                    life = 0.65f,
                    maxLife = 0.65f,
                    color = fruitM1.color,
                    isBeam = false,
                    sourceSlot = WeaponSlot.FRUIT,
                    angle = aimAngle,
                    fruitId = fruitId
                )
            )
        }

        // Charges Fury on combat hits/kills (+5 / +25, capped at 100%, ignored while transformed)
        val nextFury = flushCombatFury(activeFruitFury, fruitId, snapshot.isTransformed)
        val nextFuryByFruit = if (fruitId in GameCatalog.FURY_FRUITS) {
            snapshot.furyByFruit + (fruitId to nextFury)
        } else snapshot.furyByFruit

        snapshot = snapshot.copy(
            playerAngle = aimAngle,
            hp = hp,
            fury = nextFury,
            furyByFruit = nextFuryByFruit,
            pvpCombat = false,
            fragments = fragments,
            auraStage = auraStage,
            auraXp = auraXp,
            inCombatTimer = if (hitAny) 15f else snapshot.inCombatTimer,
            attackAnimTimer = 0.22f,
            comboStep = nextCombo,
            enemies = enemies,
            rings = rings,
            particles = particles,
            floatingTexts = texts,
            projectiles = projectiles,
            slashArcs = slashArcs,
            screenShake = shake
        )
        return rewards
    }

    fun triggerM2(profile: PlayerProfile): List<WorldRewardEvent> {
        if (snapshot.m2Cooldown > 0f || snapshot.isSailing) return emptyList()
        val rewards = mutableListOf<WorldRewardEvent>()
        val fruitId = profile.equippedFruitId
        val fruitDef = GameCatalog.fruitById(fruitId)
        val hasFuryFruit = fruitId in GameCatalog.FURY_FRUITS
        val activeFruitFury = if (hasFuryFruit) {
            (snapshot.furyByFruit[fruitId] ?: FURY_SPAWN_VALUE).coerceIn(0f, snapshot.maxFury)
        } else 0f

        val titanBoost = if (snapshot.isTransformed) 1.45f else 1.0f
        val auraBoost = if (snapshot.auraEnabled && snapshot.activeSlot != WeaponSlot.FRUIT) {
            1.10f + snapshot.auraStage * 0.01f
        } else 1.0f
        val masteryLevel = when (snapshot.activeSlot) {
            WeaponSlot.FRUIT -> profile.masteryForFruit(fruitId)
            WeaponSlot.SWORD -> profile.masteryForSword(profile.equippedSwordId)
            WeaponSlot.GUN -> snapshot.gunMastery[snapshot.equippedGunId] ?: 1
            WeaponSlot.MELEE -> 1
        }
        val masteryBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT) {
            GameCatalog.fruitMasteryDamageMult(masteryLevel)
        } else {
            1f + ((masteryLevel - 1).coerceIn(0, 599) / 599f) * 0.50f
        }
        val awkBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT && fruitId in snapshot.awakenedFruitIds) 1.35f else 1.0f
        val shardBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT) {
            1f + (snapshot.fruitShardUpgrades[fruitId] ?: 0) * 0.15f
        } else 1.0f
        val venomBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT && fruitId == "venom" && snapshot.isTransformed) {
            when (snapshot.venomForm) {
                0 -> 1.30f // Hydra
                1 -> 1.18f // Crawler
                else -> 1.0f
            }
        } else 1.0f
        val raceDmgBoost = if (snapshot.raceV3Timer > 0f) {
            when (snapshot.activeRace) {
                PlayerRace.HUMAN -> 1.30f
                PlayerRace.GHOUL -> 1.25f
                else -> 1.0f
            }
        } else 1.0f
        val furyBonus = 1f + (activeFruitFury / snapshot.maxFury.coerceAtLeast(1f)).coerceIn(0f, 1f) * 0.25f
        val totalMult = 2.15f * titanBoost * auraBoost * masteryBonus * awkBonus * shardBonus * venomBonus * raceDmgBoost * furyBonus * profile.bountyDamageMult
        val fruitM1 = if (snapshot.activeSlot == WeaponSlot.FRUIT) GameCatalog.FRUIT_M1_CONFIG[fruitId] else null

        val (heavyDmg, color) = when (snapshot.activeSlot) {
            WeaponSlot.MELEE -> {
                val style = GameCatalog.styleById(profile.activeFightingStyle)
                (style.baseDamage + profile.meleeStat * 3.8f) * totalMult to style.accentColor
            }
            WeaponSlot.SWORD -> {
                val sword = GameCatalog.swordById(profile.equippedSwordId)
                (sword.baseDamage + profile.swordStat * 4.2f) * totalMult to sword.slashColor
            }
            WeaponSlot.GUN -> {
                val gun = GameCatalog.gunById(snapshot.equippedGunId)
                (gun.baseDamage + profile.fruitStat * 3.4f + profile.meleeStat * 1.4f) * totalMult to gun.bulletColor
            }
            WeaponSlot.FRUIT -> {
                if (fruitM1 != null) {
                    val bonus = fruitDef?.m1DamageBonus ?: 1f
                    (fruitM1.dmg * bonus + profile.fruitStat * 7.2f) * totalMult to fruitM1.color
                } else if (fruitDef != null) {
                    val baseM1 = GameCatalog.fruitM1RawBase(fruitDef)
                    (baseM1 * fruitDef.m1DamageBonus + profile.fruitStat * 7.2f) * totalMult to fruitDef.elementColor
                } else {
                    (22f + profile.fruitStat * 6.0f) * totalMult to Color.White
                }
            }
        }

        val isElementalSword = snapshot.activeSlot == WeaponSlot.FRUIT && fruitDef?.hasSwordM1 == true
        val isRangedWave = snapshot.activeSlot == WeaponSlot.GUN || isElementalSword
        val aimAngle = autoAimAngle(if (isRangedWave) 360f else 220f)

        dashDirX = cos(aimAngle)
        dashDirY = sin(aimAngle)
        dashTimer = if (isRangedWave) 0.14f else 0.16f
        invulnTimer = maxOf(invulnTimer, 0.25f)
        hitstopTimer = 0.05f

        val enemies = snapshot.enemies.toMutableList()
        val rings = snapshot.rings.toMutableList()
        val particles = snapshot.particles.toMutableList()
        val texts = snapshot.floatingTexts.toMutableList()
        val projectiles = snapshot.projectiles.toMutableList()
        val slashArcs = snapshot.slashArcs.toMutableList()
        var hp = snapshot.hp
        var hitAny = false

        texts.add(
            FloatingText(snapshot.playerX, snapshot.playerY - 52f, if (isRangedWave) "HEAVY WAVE!" else "HEAVY SLAM!", color, 0.95f, 0.95f, true)
        )

        if (isRangedWave) {
            val cleaveX = snapshot.playerX + cos(aimAngle) * 76f
            val cleaveY = snapshot.playerY + sin(aimAngle) * 76f
            rings.add(RingEffect(cleaveX, cleaveY, 18f, 130f, color, 0.28f, 0.28f, 12f))
            if (slashArcs.size < 6) {
                slashArcs.add(SlashArc(cleaveX, cleaveY, aimAngle, color, true, 0.26f, 0.26f))
            }
            projectiles.add(
                ProjectileEntity(
                    id = nextId++,
                    x = snapshot.playerX + cos(aimAngle) * 28f,
                    y = snapshot.playerY + sin(aimAngle) * 28f,
                    vx = cos(aimAngle) * 760f,
                    vy = sin(aimAngle) * 760f,
                    radius = 26f,
                    damage = heavyDmg * 0.92f,
                    life = 0.62f,
                    maxLife = 0.62f,
                    color = color,
                    isBeam = true,
                    sourceSlot = snapshot.activeSlot,
                    angle = aimAngle,
                    fruitId = if (snapshot.activeSlot == WeaponSlot.FRUIT) fruitId else ""
                )
            )
            spawnBurst(cleaveX, cleaveY, color, 14, particles)
            for (i in enemies.indices) {
                val e = enemies[i]
                if (e.respawnTimer > 0f) continue
                val hitR = if (e.isBoss) 145f else 120f
                if (hypot(e.x - cleaveX, e.y - cleaveY) <= hitR) {
                    hitAny = true
                    val res = damageEnemy(
                        e, heavyDmg, true, color, aimAngle, profile, snapshot.activeSlot, particles, texts,
                        stunSec = 0.75f, knockMult = 2.1f
                    )
                    enemies[i] = res.first
                    res.second?.let { rewards.add(it) }
                    if (snapshot.raceV3Timer > 0f && snapshot.activeRace == PlayerRace.GHOUL) {
                        hp = (hp + heavyDmg * 0.08f).coerceAtMost(profile.maxHp)
                    }
                }
            }
        } else {
            val radialRange = when {
                snapshot.activeSlot == WeaponSlot.FRUIT && fruitId == "dragon_north" && snapshot.isTransformed -> 380f
                snapshot.activeSlot == WeaponSlot.FRUIT && fruitId == "dragon_west" && snapshot.isTransformed -> 275f
                snapshot.activeSlot == WeaponSlot.FRUIT && fruitId == "dragon" && snapshot.isTransformed -> 255f
                snapshot.isTransformed -> 240f
                else -> 195f
            }
            rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 20f, radialRange, color, 0.42f, 0.42f, 15f))
            rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 12f, radialRange * 0.62f, Color.White, 0.30f, 0.30f, 8f))
            spawnBurst(snapshot.playerX, snapshot.playerY, color, 20, particles)
            for (i in enemies.indices) {
                val e = enemies[i]
                if (e.respawnTimer > 0f) continue
                if (hypot(e.x - snapshot.playerX, e.y - snapshot.playerY) <= radialRange + 22f) {
                    hitAny = true
                    val pushAngle = atan2(e.y - snapshot.playerY, e.x - snapshot.playerX)
                    val res = damageEnemy(
                        e, heavyDmg, true, color, pushAngle, profile, snapshot.activeSlot, particles, texts,
                        stunSec = 0.85f, knockMult = 2.95f
                    )
                    enemies[i] = res.first
                    res.second?.let { rewards.add(it) }
                    if (snapshot.raceV3Timer > 0f && snapshot.activeRace == PlayerRace.GHOUL) {
                        hp = (hp + heavyDmg * 0.08f).coerceAtMost(profile.maxHp)
                    }
                }
            }
        }

        // Charges Fury on combat hits/kills (+5 / +25, capped at 100%, ignored while transformed)
        val nextFury = flushCombatFury(activeFruitFury, fruitId, snapshot.isTransformed)
        val nextFuryByFruit = if (hasFuryFruit) snapshot.furyByFruit + (fruitId to nextFury) else snapshot.furyByFruit

        snapshot = snapshot.copy(
            playerAngle = aimAngle,
            hp = hp,
            fury = nextFury,
            furyByFruit = nextFuryByFruit,
            pvpCombat = false,
            m2Cooldown = 1.4f,
            inCombatTimer = if (hitAny) 15f else snapshot.inCombatTimer,
            attackAnimTimer = 0.34f,
            enemies = enemies,
            rings = rings,
            particles = particles,
            floatingTexts = texts,
            projectiles = projectiles,
            slashArcs = slashArcs,
            screenShake = maxOf(snapshot.screenShake, 11f)
        )
        return rewards
    }

    fun triggerSkill(skillKey: String, profile: PlayerProfile): List<WorldRewardEvent> {
        val skill = activeSkills(profile).firstOrNull { it.key == skillKey } ?: return emptyList()
        val mastery = when (snapshot.activeSlot) {
            WeaponSlot.FRUIT -> profile.masteryForFruit(profile.equippedFruitId)
            WeaponSlot.SWORD -> profile.masteryForSword(profile.equippedSwordId)
            WeaponSlot.GUN -> snapshot.gunMastery[snapshot.equippedGunId] ?: 1
            WeaponSlot.MELEE -> 99
        }
        val cdKey = "${snapshot.activeSlot.name}_$skillKey"
        if (mastery < skill.masteryRequired) {
            showBanner("Need Mastery ${skill.masteryRequired} to unlock ${skill.name}!")
            return emptyList()
        }
        if ((snapshot.skillCooldowns[cdKey] ?: 0f) > 0f) return emptyList()
        if (snapshot.energy < skill.energyCost) {
            showBanner("Low Energy! Recovering...")
            return emptyList()
        }

        val statScale = when (snapshot.activeSlot) {
            WeaponSlot.FRUIT -> 26f + profile.fruitStat * 8.6f
            WeaponSlot.SWORD -> GameCatalog.swordById(profile.equippedSwordId).baseDamage + profile.swordStat * 5.4f
            WeaponSlot.GUN -> GameCatalog.gunById(snapshot.equippedGunId).baseDamage + profile.fruitStat * 4.4f + profile.meleeStat * 1.8f
            WeaponSlot.MELEE -> GameCatalog.styleById(profile.activeFightingStyle).baseDamage + profile.meleeStat * 5.0f
        }
        val titanBoost = if (snapshot.isTransformed) 1.45f else 1.0f
        val auraBoost = if (snapshot.auraEnabled && snapshot.activeSlot != WeaponSlot.FRUIT) {
            1.22f + snapshot.auraStage * 0.03f
        } else 1.0f
        val raceDmgBoost = if (snapshot.raceV3Timer > 0f && (snapshot.activeRace == PlayerRace.HUMAN || snapshot.activeRace == PlayerRace.GHOUL)) {
            1.28f
        } else 1.0f
        val curFruitId = profile.equippedFruitId
        val curFruitDef = if (snapshot.activeSlot == WeaponSlot.FRUIT) GameCatalog.fruitById(curFruitId) else null
        val masteryBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT) {
            GameCatalog.fruitMasteryDamageMult(mastery) * (curFruitDef?.m1DamageBonus ?: 1f)
        } else {
            1f
        }
        val awkBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT && curFruitId in snapshot.awakenedFruitIds) 1.35f else 1.0f
        val shardBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT) {
            1f + (snapshot.fruitShardUpgrades[curFruitId] ?: 0) * 0.15f
        } else 1.0f
        val venomBonus = if (snapshot.activeSlot == WeaponSlot.FRUIT && curFruitId == "venom" && snapshot.isTransformed) {
            when (snapshot.venomForm) {
                0 -> 1.30f // Hydra
                1 -> 1.18f // Crawler
                else -> 1.0f
            }
        } else 1.0f
        val hasFuryFruit = curFruitId in GameCatalog.FURY_FRUITS
        var fury = if (hasFuryFruit) (snapshot.furyByFruit[curFruitId] ?: FURY_SPAWN_VALUE).coerceIn(0f, snapshot.maxFury) else 0f
        val furyBonus = 1f + (fury / snapshot.maxFury.coerceAtLeast(1f)).coerceIn(0f, 1f) * 0.25f
        val totalDmg = statScale * skill.damageMultiplier * masteryBonus * titanBoost * auraBoost * awkBonus * shardBonus * venomBonus * raceDmgBoost * furyBonus * profile.bountyDamageMult
        val aimAngle = autoAimAngle(skill.range + 160f)

        val rewards = mutableListOf<WorldRewardEvent>()
        val enemies = snapshot.enemies.toMutableList()
        val projectiles = snapshot.projectiles.toMutableList()
        val rings = snapshot.rings.toMutableList()
        val particles = snapshot.particles.toMutableList()
        val texts = snapshot.floatingTexts.toMutableList()
        var transformTimer = snapshot.transformTimer
        var transformed = snapshot.isTransformed
        var venomForm = snapshot.venomForm
        var flightTimer = snapshot.flightTimer
        var playerHeight = snapshot.playerHeight
        var isSailing = snapshot.isSailing
        var hp = snapshot.hp
        var skillHitCount = 0
        val afterimages = snapshot.afterimages.toMutableList()
        var shake = 10f

        texts.add(
            FloatingText(snapshot.playerX, snapshot.playerY - 56f, skill.name.uppercase() + "!", skill.color, 1.0f, 1.0f, true)
        )

        val slashArcs = snapshot.slashArcs.toMutableList()
        val fruitVfxList = snapshot.fruitVfx.toMutableList()
        var playerX = snapshot.playerX
        var playerY = snapshot.playerY
        val activePattern = if (snapshot.activeSlot == WeaponSlot.FRUIT) skill.pattern else ""

        // Gate Fury-based transforms at 100% Fury before charging energy, cooldown, or VFX
        if (activePattern == "venom_transform" || activePattern == "beast_toggle" || skill.kind == SkillKind.TRANSFORM) {
            if (hasFuryFruit && !transformed && fury < FURY_TRANSFORM_REQ) {
                val needed = kotlin.math.ceil((FURY_TRANSFORM_REQ - fury).coerceAtLeast(0f)).toInt()
                showBanner("Need 100% Fury to transform (${needed}% left).")
                return emptyList()
            }
        }

        if (activePattern.isNotEmpty()) {
            if (fruitVfxList.size >= 10) fruitVfxList.removeAt(0)
            fruitVfxList.add(
                FruitSkillVfx(
                    type = activePattern,
                    color = skill.color,
                    x = playerX,
                    y = playerY,
                    angle = aimAngle,
                    life = 0.58f,
                    maxLife = 0.58f
                )
            )
        }

        val usesLegacyPattern = activePattern in setOf(
            "venom_transform", "beast_toggle", "pierce_beam", "twin_shot", "shard_fan",
            "volley", "homing_bird", "heavy_orb", "cone_blast", "blink_strike",
            "pull_vortex", "ground_pillar", "sky_pillars", "frost_quake", "slam_wave",
            "shatter_ring", "meteor_burst", "heal_pulse", "warp_dash", "jet_lift",
            "glide_skates", "molten_surf", "serpent_dash",
            "laser_beam", "prism_lance", "sand_crescent", "fire_twin", "ice_shards",
            "feather_fan", "rocket_salvo", "light_rain", "flame_cone", "wind_cone",
            "smoke_stream", "cross_slash", "zigzag_kick", "blink_rift",
            "divine_nova", "divine_judgment", "divine_cataclysm",
            "west_wing_slash", "west_maw_crush", "west_hellfire", "west_sky_dive",
            "tiger_slash", "tiger_pounce", "tiger_roar"
        )

        if (usesLegacyPattern) {
            val dirX = cos(aimAngle)
            val dirY = sin(aimAngle)
            when (activePattern) {
                "venom_transform" -> {
                    if (!transformed) {
                        if (hasFuryFruit && fury < FURY_TRANSFORM_REQ) {
                            val needed = kotlin.math.ceil((FURY_TRANSFORM_REQ - fury).coerceAtLeast(0f)).toInt()
                            showBanner("Need 100% Fury to transform (${needed}% left).")
                            return emptyList()
                        }
                        transformed = true
                        venomForm = 0 // Enters directly into Hydra (no Base)
                        transformTimer = 24f
                        rings.add(RingEffect(playerX, playerY, 14f, 190f, Color(0xFF84CC16), 0.55f, 0.55f, 14f))
                        spawnBurst(playerX, playerY, Color(0xFF84CC16), 24, particles)
                        showBanner("Venom transformed → Hydra! Press B to switch Hydra / Crawler.")
                    } else {
                        transformed = false
                        venomForm = 0
                        transformTimer = 0f
                        showBanner("Venom transformation ended.")
                    }
                    shake = 12f
                }
                "beast_toggle" -> {
                    transformed = !transformed
                    transformTimer = if (transformed) 24f else 0f
                    val ringR = maxOf(210f, skill.range)
                    rings.add(RingEffect(playerX, playerY, 14f, ringR, skill.color, 0.65f, 0.65f, 16f))
                    if (totalDmg > 0f) {
                        rings.add(RingEffect(playerX, playerY, 10f, ringR * 0.72f, Color.White, 0.52f, 0.52f, 10f))
                        for (i in enemies.indices) {
                            val e = enemies[i]
                            if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= ringR) {
                                val a = atan2(e.y - playerY, e.x - playerX)
                                val res = damageEnemy(e, totalDmg, true, skill.color, a, profile, WeaponSlot.FRUIT, particles, texts)
                                enemies[i] = res.first
                                res.second?.let { rewards.add(it) }
                                skillHitCount++
                            }
                        }
                    }
                    spawnBurst(playerX, playerY, skill.color, 26, particles)
                    shake = 15f
                }
                "pierce_beam", "laser_beam", "prism_lance", "sand_crescent" -> {
                    slashArcs.add(SlashArc(playerX + dirX * 82f, playerY + dirY * 82f, aimAngle, skill.color, true, 0.28f, 0.28f))
                    projectiles.add(
                        ProjectileEntity(
                            id = nextId++, x = playerX + dirX * 32f, y = playerY + dirY * 32f,
                            vx = dirX * 860f, vy = dirY * 860f, radius = 26f, damage = totalDmg * 0.45f,
                            life = 0.46f, maxLife = 0.46f, color = skill.color, isBeam = true,
                            sourceSlot = WeaponSlot.FRUIT, angle = aimAngle, fruitId = curFruitId
                        )
                    )
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f) {
                            val dx = e.x - playerX
                            val dy = e.y - playerY
                            val dist = hypot(dx, dy)
                            val dot = dx * dirX + dy * dirY
                            if (dist <= 360f && dot > -20f) {
                                val res = damageEnemy(e, totalDmg, true, skill.color, aimAngle, profile, WeaponSlot.FRUIT, particles, texts)
                                enemies[i] = res.first
                                res.second?.let { rewards.add(it) }
                                skillHitCount++
                            }
                        }
                    }
                    shake = 12f
                }
                "twin_shot", "fire_twin" -> {
                    val perpX = -dirY
                    val perpY = dirX
                    for (off in listOf(-14f, 14f)) {
                        projectiles.add(
                            ProjectileEntity(
                                id = nextId++, x = playerX + dirX * 26f + perpX * off, y = playerY + dirY * 26f + perpY * off,
                                vx = dirX * 620f, vy = dirY * 620f, radius = 18f, damage = totalDmg * 0.6f,
                                life = 0.85f, maxLife = 0.85f, color = skill.color,
                                sourceSlot = WeaponSlot.FRUIT, angle = aimAngle, fruitId = curFruitId
                            )
                        )
                    }
                    spawnBurst(playerX + dirX * 24f, playerY + dirY * 24f, skill.color, 14, particles)
                }
                "shard_fan", "ice_shards", "feather_fan" -> {
                    for (angOff in listOf(-0.22f, 0f, 0.22f)) {
                        val a = aimAngle + angOff
                        projectiles.add(
                            ProjectileEntity(
                                id = nextId++, x = playerX + cos(a) * 26f, y = playerY + sin(a) * 26f,
                                vx = cos(a) * 580f, vy = sin(a) * 580f, radius = 16f, damage = totalDmg * 0.45f,
                                life = 0.72f, maxLife = 0.72f, color = skill.color,
                                sourceSlot = WeaponSlot.FRUIT, angle = a, fruitId = curFruitId
                            )
                        )
                    }
                    spawnBurst(playerX + dirX * 24f, playerY + dirY * 24f, skill.color, 16, particles)
                }
                "volley", "rocket_salvo", "light_rain" -> {
                    val perpX = -dirY
                    val perpY = dirX
                    for (vIdx in 0 until 4) {
                        val stagger = vIdx * 24f
                        val lateral = (vIdx - 1.5f) * 9f
                        projectiles.add(
                            ProjectileEntity(
                                id = nextId++,
                                x = playerX + dirX * (26f - stagger * 0.35f) + perpX * lateral,
                                y = playerY + dirY * (26f - stagger * 0.35f) + perpY * lateral,
                                vx = dirX * (640f + vIdx * 18f),
                                vy = dirY * (640f + vIdx * 18f),
                                radius = 15f,
                                damage = totalDmg * 0.35f,
                                life = 0.75f,
                                maxLife = 0.75f,
                                color = skill.color,
                                sourceSlot = WeaponSlot.FRUIT,
                                angle = aimAngle,
                                fruitId = curFruitId
                            )
                        )
                    }
                    spawnBurst(playerX + dirX * 26f, playerY + dirY * 26f, skill.color, 18, particles)
                    shake = 8f
                }
                "homing_bird" -> {
                    projectiles.add(
                        ProjectileEntity(
                            id = nextId++, x = playerX + dirX * 28f, y = playerY + dirY * 28f,
                            vx = dirX * 540f, vy = dirY * 540f, radius = 28f, damage = totalDmg,
                            life = 1.05f, maxLife = 1.05f, color = skill.color,
                            sourceSlot = WeaponSlot.FRUIT, angle = aimAngle, fruitId = curFruitId
                        )
                    )
                    spawnBurst(playerX + dirX * 28f, playerY + dirY * 28f, skill.color, 16, particles)
                }
                "heavy_orb" -> {
                    projectiles.add(
                        ProjectileEntity(
                            id = nextId++, x = playerX + dirX * 28f, y = playerY + dirY * 28f,
                            vx = dirX * 440f, vy = dirY * 440f, radius = 38f, damage = totalDmg,
                            life = 1.0f, maxLife = 1.0f, color = skill.color,
                            sourceSlot = WeaponSlot.FRUIT, angle = aimAngle, fruitId = curFruitId
                        )
                    )
                    spawnBurst(playerX + dirX * 28f, playerY + dirY * 28f, skill.color, 20, particles)
                    shake = 11f
                }
                "cone_blast", "flame_cone", "wind_cone", "smoke_stream" -> {
                    slashArcs.add(SlashArc(playerX + dirX * 62f, playerY + dirY * 62f, aimAngle, skill.color, true, 0.28f, 0.28f))
                    rings.add(RingEffect(playerX + dirX * 68f, playerY + dirY * 68f, 18f, 165f, skill.color, 0.36f, 0.36f, 12f))
                    spawnBurst(playerX + dirX * 70f, playerY + dirY * 70f, skill.color, 22, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f) {
                            val dx = e.x - playerX
                            val dy = e.y - playerY
                            val dist = hypot(dx, dy)
                            val dot = dx * dirX + dy * dirY
                            if (dist <= 230f && dot > -35f) {
                                val res = damageEnemy(e, totalDmg, true, skill.color, aimAngle, profile, WeaponSlot.FRUIT, particles, texts)
                                enemies[i] = res.first
                                res.second?.let { rewards.add(it) }
                                skillHitCount++
                            }
                        }
                    }
                    shake = 12f
                }
                "blink_strike", "cross_slash", "zigzag_kick", "blink_rift" -> {
                    val target = enemies.filter { it.respawnTimer <= 0f }
                        .minByOrNull { hypot(it.x - playerX, it.y - playerY) }
                        ?.takeIf { hypot(it.x - playerX, it.y - playerY) < 340f }
                    if (afterimages.size < 9) {
                        afterimages.add(Afterimage(playerX, playerY, aimAngle, 0.32f, skill.color))
                    }
                    if (target != null) {
                        playerX = target.x - dirX * 48f
                        playerY = target.y - dirY * 48f
                    } else {
                        dashDirX = dirX
                        dashDirY = dirY
                        dashTimer = 0.24f
                    }
                    invulnTimer = maxOf(invulnTimer, 0.35f)
                    slashArcs.add(SlashArc(playerX + dirX * 44f, playerY + dirY * 44f, aimAngle, skill.color, true, 0.24f, 0.24f))
                    rings.add(RingEffect(playerX + dirX * 36f, playerY + dirY * 36f, 16f, 130f, skill.color, 0.38f, 0.38f, 12f))
                    spawnBurst(playerX + dirX * 36f, playerY + dirY * 36f, skill.color, 18, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= 155f) {
                            val res = damageEnemy(e, totalDmg, true, skill.color, aimAngle, profile, WeaponSlot.FRUIT, particles, texts)
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 12f
                }
                "pull_vortex" -> {
                    val vX = playerX + dirX * 110f
                    val vY = playerY + dirY * 110f
                    rings.add(RingEffect(vX, vY, 135f, 26f, skill.color, 0.45f, 0.45f, 12f))
                    spawnBurst(vX, vY, skill.color, 22, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= 265f) {
                            val pulled = e.copy(
                                x = e.x + (playerX - e.x) * 0.55f,
                                y = e.y + (playerY - e.y) * 0.55f,
                                stunTimer = maxOf(e.stunTimer, 0.6f)
                            )
                            val res = damageEnemy(pulled, totalDmg, true, skill.color, aimAngle, profile, WeaponSlot.FRUIT, particles, texts)
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 13f
                }
                "ground_pillar", "sky_pillars" -> {
                    var hitAny = false
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= 320f) {
                            hitAny = true
                            rings.add(RingEffect(e.x, e.y, 14f, 108f, skill.color, 0.52f, 0.52f, 14f))
                            rings.add(RingEffect(e.x, e.y, 8f, 68f, Color.White, 0.38f, 0.38f, 9f))
                            spawnBurst(e.x, e.y, skill.color, 14, particles)
                            val a = atan2(e.y - playerY, e.x - playerX)
                            val res = damageEnemy(e.copy(stunTimer = maxOf(e.stunTimer, 0.45f)), totalDmg, true, skill.color, a, profile, WeaponSlot.FRUIT, particles, texts)
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    if (!hitAny) {
                        val pxTarget = playerX + dirX * 145f
                        val pyTarget = playerY + dirY * 145f
                        rings.add(RingEffect(pxTarget, pyTarget, 16f, 130f, skill.color, 0.55f, 0.55f, 14f))
                        spawnBurst(pxTarget, pyTarget, skill.color, 20, particles)
                    }
                    shake = 15f
                }
                "frost_quake", "slam_wave", "shatter_ring", "meteor_burst" -> {
                    rings.add(RingEffect(playerX, playerY, 22f, 290f, skill.color, 0.58f, 0.58f, 16f))
                    rings.add(RingEffect(playerX, playerY, 12f, 195f, Color.White, 0.42f, 0.42f, 10f))
                    spawnBurst(playerX, playerY, skill.color, 28, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= 290f) {
                            val a = atan2(e.y - playerY, e.x - playerX)
                            val res = damageEnemy(e, totalDmg, true, skill.color, a, profile, WeaponSlot.FRUIT, particles, texts)
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 17f
                }
                "divine_nova" -> {
                    val aoER = skill.range.coerceAtLeast(420f)
                    rings.add(RingEffect(playerX, playerY, 26f, aoER, skill.color, 0.62f, 0.62f, 18f))
                    rings.add(RingEffect(playerX, playerY, 16f, aoER * 0.72f, Color.White, 0.48f, 0.48f, 12f))
                    rings.add(RingEffect(playerX, playerY, 12f, aoER * 0.45f, Color(0xFFFACC15), 0.36f, 0.36f, 9f))
                    spawnBurst(playerX, playerY, skill.color, 34, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= aoER + 24f) {
                            val a = atan2(e.y - playerY, e.x - playerX)
                            val res = damageEnemy(
                                e.copy(stunTimer = maxOf(e.stunTimer, 0.45f)),
                                totalDmg, true, skill.color, a, profile, WeaponSlot.FRUIT, particles, texts
                            )
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 18f
                }
                "divine_judgment" -> {
                    val aoER = skill.range.coerceAtLeast(460f)
                    rings.add(RingEffect(playerX, playerY, 28f, aoER, Color(0xFFFACC15), 0.68f, 0.68f, 18f))
                    rings.add(RingEffect(playerX, playerY, 18f, aoER * 0.70f, Color.White, 0.52f, 0.52f, 12f))
                    spawnBurst(playerX, playerY, Color(0xFFFEF08A), 36, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= aoER + 26f) {
                            rings.add(RingEffect(e.x, e.y, 16f, 145f, skill.color, 0.54f, 0.54f, 14f))
                            rings.add(RingEffect(e.x, e.y, 10f, 90f, Color.White, 0.40f, 0.40f, 9f))
                            spawnBurst(e.x, e.y, skill.color, 14, particles)
                            val a = atan2(e.y - playerY, e.x - playerX)
                            val res = damageEnemy(
                                e.copy(stunTimer = maxOf(e.stunTimer, 0.70f)),
                                totalDmg, true, skill.color, a, profile, WeaponSlot.FRUIT, particles, texts
                            )
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 20f
                }
                "divine_cataclysm" -> {
                    val aoER = skill.range.coerceAtLeast(540f)
                    val cx = playerX + dirX * 85f
                    val cy = playerY + dirY * 85f
                    rings.add(RingEffect(cx, cy, 34f, aoER, Color(0xFFFACC15), 0.85f, 0.85f, 22f))
                    rings.add(RingEffect(cx, cy, 24f, aoER * 0.78f, Color(0xFFFEF08A), 0.70f, 0.70f, 16f))
                    rings.add(RingEffect(cx, cy, 16f, aoER * 0.52f, Color.White, 0.55f, 0.55f, 12f))
                    for (m in 0 until 7) {
                        val ma = m * (2f * PI.toFloat() / 7f) + aimAngle
                        val md = aoER * (0.28f + (m % 3) * 0.20f)
                        val mx = cx + cos(ma) * md
                        val my = cy + sin(ma) * md
                        rings.add(RingEffect(mx, my, 12f, 140f, Color(0xFFFFFBEB), 0.52f, 0.52f, 12f))
                        spawnBurst(mx, my, Color(0xFFFACC15), 10, particles)
                    }
                    spawnBurst(cx, cy, Color.White, 36, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - cx, e.y - cy) <= aoER + 32f) {
                            val a = atan2(e.y - cy, e.x - cx)
                            val res = damageEnemy(
                                e.copy(stunTimer = maxOf(e.stunTimer, 0.85f)),
                                totalDmg, true, Color(0xFFFACC15), a, profile, WeaponSlot.FRUIT, particles, texts
                            )
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 24f
                }
                "west_wing_slash" -> {
                    // Twin sweeping fiery wing blades + wide crescent blast
                    val perpX = -dirY
                    val perpY = dirX
                    for (side in listOf(-1f, 1f)) {
                        val a = aimAngle + side * 0.16f
                        val sx = playerX + dirX * 56f + perpX * side * 26f
                        val sy = playerY + dirY * 56f + perpY * side * 26f
                        slashArcs.add(SlashArc(sx, sy, a, skill.color, true, 0.30f, 0.30f))
                        projectiles.add(
                            ProjectileEntity(
                                id = nextId++,
                                x = playerX + cos(a) * 34f,
                                y = playerY + sin(a) * 34f,
                                vx = cos(a) * 820f,
                                vy = sin(a) * 820f,
                                radius = 26f,
                                damage = totalDmg * 0.55f,
                                life = 0.54f,
                                maxLife = 0.54f,
                                color = Color(0xFFF97316),
                                isBeam = true,
                                sourceSlot = WeaponSlot.FRUIT,
                                angle = a,
                                fruitId = curFruitId
                            )
                        )
                    }
                    val cx = playerX + dirX * 92f
                    val cy = playerY + dirY * 92f
                    rings.add(RingEffect(cx, cy, 18f, 220f, Color(0xFFEA580C), 0.42f, 0.42f, 14f))
                    rings.add(RingEffect(cx, cy, 12f, 145f, Color(0xFFFACC15), 0.32f, 0.32f, 9f))
                    spawnBurst(cx, cy, skill.color, 24, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f) {
                            val dx = e.x - playerX
                            val dy = e.y - playerY
                            val dist = hypot(dx, dy)
                            val dot = dx * dirX + dy * dirY
                            if (dist <= 310f && dot > -40f) {
                                val res = damageEnemy(e, totalDmg, true, skill.color, aimAngle, profile, WeaponSlot.FRUIT, particles, texts)
                                enemies[i] = res.first
                                res.second?.let { rewards.add(it) }
                                skillHitCount++
                            }
                        }
                    }
                    shake = 14f
                }
                "west_maw_crush" -> {
                    // Ferocious wing-assisted pounce + crushing molten dragon jaws pulling enemies in
                    dashDirX = dirX
                    dashDirY = dirY
                    dashTimer = 0.24f
                    invulnTimer = maxOf(invulnTimer, 0.40f)
                    val crushX = playerX + dirX * 82f
                    val crushY = playerY + dirY * 82f
                    if (afterimages.size < 9) {
                        afterimages.add(Afterimage(playerX, playerY, aimAngle, 0.28f, skill.color))
                    }
                    rings.add(RingEffect(crushX, crushY, 175f, 24f, Color(0xFFDC2626), 0.40f, 0.40f, 13f))
                    rings.add(RingEffect(crushX, crushY, 20f, 210f, Color(0xFFFACC15), 0.46f, 0.46f, 15f))
                    spawnBurst(crushX, crushY, Color(0xFFF97316), 28, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - crushX, e.y - crushY) <= skill.range) {
                            val clamped = e.copy(
                                x = crushX + (e.x - crushX) * 0.35f,
                                y = crushY + (e.y - crushY) * 0.35f,
                                stunTimer = maxOf(e.stunTimer, 0.78f)
                            )
                            val res = damageEnemy(clamped, totalDmg, true, Color(0xFFEA580C), aimAngle, profile, WeaponSlot.FRUIT, particles, texts, knockMult = 1.6f)
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 16f
                }
                "west_hellfire" -> {
                    // Volcanic hellfire bombardment with 7 meteor impacts + shockwaves
                    playerVz = maxOf(playerVz, 8.5f)
                    invulnTimer = maxOf(invulnTimer, 0.32f)
                    val aoER = skill.range.coerceAtLeast(360f)
                    val centerX = playerX + dirX * 135f
                    val centerY = playerY + dirY * 135f
                    rings.add(RingEffect(centerX, centerY, 24f, aoER, Color(0xFFDC2626), 0.72f, 0.72f, 16f))
                    rings.add(RingEffect(centerX, centerY, 16f, aoER * 0.65f, Color(0xFFFDBA74), 0.56f, 0.56f, 11f))
                    for (m in 0 until 7) {
                        val ma = m * (2f * PI.toFloat() / 7f) + aimAngle
                        val md = aoER * (0.24f + (m % 3) * 0.19f)
                        val mx = centerX + cos(ma) * md
                        val my = centerY + sin(ma) * md
                        rings.add(RingEffect(mx, my, 10f, 115f, Color(0xFFFACC15), 0.48f, 0.48f, 10f))
                        spawnBurst(mx, my, Color(0xFFEA580C), 10, particles)
                    }
                    spawnBurst(centerX, centerY, Color(0xFFDC2626), 30, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - centerX, e.y - centerY) <= aoER + 24f) {
                            val a = atan2(e.y - centerY, e.x - centerX)
                            val res = damageEnemy(
                                e.copy(stunTimer = maxOf(e.stunTimer, 0.55f)),
                                totalDmg, true, Color(0xFFEA580C), a, profile, WeaponSlot.FRUIT, particles, texts
                            )
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 19f
                }
                "west_sky_dive" -> {
                    isSailing = false
                    dashDirX = dirX
                    dashDirY = dirY
                    dashTimer = 0.40f
                    flightTimer = 2.2f
                    playerHeight = maxOf(playerHeight, 0.72f)
                    playerVz = maxOf(playerVz, 14.0f)
                    invulnTimer = maxOf(invulnTimer, 0.42f)
                    if (afterimages.size < 9) {
                        afterimages.add(Afterimage(playerX, playerY, aimAngle, 0.36f, Color(0xFFEA580C)))
                        afterimages.add(Afterimage(playerX - dirX * 32f, playerY - dirY * 32f, aimAngle, 0.28f, Color(0xFFFDBA74)))
                    }
                    rings.add(RingEffect(playerX, playerY, 16f, 185f, Color(0xFFEA580C), 0.45f, 0.45f, 12f))
                    spawnBurst(playerX, playerY, Color(0xFFF97316), 22, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= 190f) {
                            val res = damageEnemy(e, totalDmg, true, skill.color, aimAngle, profile, WeaponSlot.FRUIT, particles, texts)
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 12f
                }
                "tiger_slash" -> {
                    slashArcs.add(SlashArc(playerX + dirX * 52f, playerY + dirY * 52f, aimAngle, skill.color, true, 0.32f, 0.32f))
                    rings.add(RingEffect(playerX, playerY, 12f, 150f, skill.color, 0.5f, 0.5f, 12f))
                    spawnBurst(playerX + dirX * 45f, playerY + dirY * 45f, skill.color, 18, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f) {
                            val dx = e.x - playerX
                            val dy = e.y - playerY
                            val dist = hypot(dx, dy)
                            val dot = dx * dirX + dy * dirY
                            if (dist <= 260f && dot > -25f) {
                                val res = damageEnemy(e, totalDmg, true, skill.color, aimAngle, profile, WeaponSlot.FRUIT, particles, texts)
                                enemies[i] = res.first
                                res.second?.let { rewards.add(it) }
                                skillHitCount++
                            }
                        }
                    }
                    shake = 14f
                }
                "tiger_pounce" -> {
                    dashDirX = dirX
                    dashDirY = dirY
                    dashTimer = 0.32f
                    invulnTimer = maxOf(invulnTimer, 0.35f)
                    if (afterimages.size < 10) {
                        afterimages.add(Afterimage(playerX, playerY, aimAngle, 0.35f, Color(0xFFFBBF24)))
                    }
                    rings.add(RingEffect(playerX, playerY, 14f, 170f, Color(0xFFFACC15), 0.45f, 0.45f, 10f))
                    spawnBurst(playerX, playerY, Color(0xFFF59E0B), 20, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= 175f) {
                            val res = damageEnemy(e, totalDmg * 1.15f, true, skill.color, aimAngle, profile, WeaponSlot.FRUIT, particles, texts)
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 16f
                }
                "tiger_roar" -> {
                    val aoER = skill.range.coerceAtLeast(220f)
                    rings.add(RingEffect(playerX, playerY, 18f, aoER, Color(0xFFFEF08A), 0.65f, 0.65f, 16f))
                    spawnBurst(playerX, playerY, Color(0xFFFACC15), 26, particles)
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= aoER) {
                            val a = atan2(e.y - playerY, e.x - playerX)
                            val res = damageEnemy(
                                e.copy(stunTimer = maxOf(e.stunTimer, 0.75f)),
                                totalDmg, true, Color(0xFFF59E0B), a, profile, WeaponSlot.FRUIT, particles, texts
                            )
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                    shake = 18f
                }
                "heal_pulse" -> {
                    val equippedFruitDef = GameCatalog.fruitById(curFruitId)
                    val formHpBonus = (if (equippedFruitDef?.category == FruitCategory.BEAST) 130f else 0f) +
                        (if (transformed) 190f else 0f) +
                        (if (curFruitId == "venom" && transformed) if (venomForm == 0) 160f else 110f else 0f)
                    val maxHp = profile.maxHp + formHpBonus
                    val healAmt = (maxHp * 0.35f).coerceAtLeast(35f)
                    hp = (hp + healAmt).coerceAtMost(maxHp)
                    rings.add(RingEffect(playerX, playerY, 16f, 145f, Color(0xFF4ADE80), 0.52f, 0.52f, 10f))
                    spawnBurst(playerX, playerY, Color(0xFF4ADE80), 20, particles)
                    texts.add(FloatingText(playerX, playerY - 74f, "+35% HP", Color(0xFF4ADE80), 1.0f, 1.0f, true))
                    shake = 5f
                }
                "warp_dash", "jet_lift", "glide_skates", "molten_surf", "serpent_dash" -> {
                    val isLowSkim = activePattern == "glide_skates" || activePattern == "molten_surf"
                    isSailing = false
                    dashDirX = dirX
                    dashDirY = dirY
                    dashTimer = 0.36f
                    flightTimer = if (isLowSkim) 1.4f else 2.0f
                    playerHeight = maxOf(playerHeight, if (isLowSkim) 0.25f else 0.55f)
                    playerVz = maxOf(playerVz, if (isLowSkim) 4.5f else 12.5f)
                    invulnTimer = maxOf(invulnTimer, 0.35f)
                    if (afterimages.size < 9) {
                        afterimages.add(Afterimage(playerX, playerY, aimAngle, 0.34f, skill.color))
                    }
                    rings.add(RingEffect(playerX, playerY, 12f, 105f, skill.color, 0.4f, 0.4f, 8f))
                    spawnBurst(playerX, playerY, skill.color, 16, particles)
                    if (totalDmg > 0f) {
                        for (i in enemies.indices) {
                            val e = enemies[i]
                            if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= 135f) {
                                val res = damageEnemy(e, totalDmg, false, skill.color, aimAngle, profile, WeaponSlot.FRUIT, particles, texts)
                                enemies[i] = res.first
                                res.second?.let { rewards.add(it) }
                                skillHitCount++
                            }
                        }
                    }
                    shake = 7f
                }
                else -> {}
            }
        } else when (skill.kind) {
            SkillKind.TRANSFORM -> {
                val activatingTransform = if (snapshot.activeSlot == WeaponSlot.FRUIT && curFruitId == "venom") {
                    !transformed
                } else {
                    !transformed
                }
                if (hasFuryFruit && activatingTransform && fury < FURY_TRANSFORM_REQ) {
                    val needed = kotlin.math.ceil((FURY_TRANSFORM_REQ - fury).coerceAtLeast(0f)).toInt()
                    showBanner("Need 100% Fury to transform (${needed}% left).")
                    return emptyList()
                }
                if (snapshot.activeSlot == WeaponSlot.FRUIT && curFruitId == "venom") {
                    transformed = !transformed
                    venomForm = 0
                    transformTimer = if (transformed) 24f else 0f
                    showBanner(
                        if (transformed) "Venom transformed → Hydra! Press B to switch Hydra / Crawler."
                        else "Venom transformation ended."
                    )
                } else {
                    transformed = !transformed
                    transformTimer = if (transformed) 24f else 0f
                }
                rings.add(RingEffect(playerX, playerY, 20f, 220f, skill.color, 0.65f, 0.65f, 16f))
                spawnBurst(playerX, playerY, skill.color, 26, particles)
                shake = 14f
                if (totalDmg > 0f) {
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f && hypot(e.x - playerX, e.y - playerY) <= skill.range) {
                            val res = damageEnemy(e, totalDmg, true, skill.color, aimAngle, profile, snapshot.activeSlot, particles, texts)
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
                            skillHitCount++
                        }
                    }
                }
            }
            SkillKind.PROJECTILE -> {
                projectiles.add(
                    ProjectileEntity(
                        id = nextId++,
                        x = snapshot.playerX + cos(aimAngle) * 28f,
                        y = snapshot.playerY + sin(aimAngle) * 28f,
                        vx = cos(aimAngle) * 650f,
                        vy = sin(aimAngle) * 650f,
                        radius = 28f,
                        damage = totalDmg,
                        life = 0.85f,
                        maxLife = 0.85f,
                        color = skill.color,
                        sourceSlot = snapshot.activeSlot,
                        angle = aimAngle,
                        fruitId = if (snapshot.activeSlot == WeaponSlot.FRUIT) profile.equippedFruitId else ""
                    )
                )
                spawnBurst(snapshot.playerX + cos(aimAngle) * 24f, snapshot.playerY + sin(aimAngle) * 24f, skill.color, 14, particles)
            }
            SkillKind.BEAM -> {
                for (step in 0..2) {
                    val offset = (step - 1) * 0.08f
                    val a = aimAngle + offset
                    projectiles.add(
                        ProjectileEntity(
                            id = nextId++,
                            x = snapshot.playerX + cos(a) * 30f,
                            y = snapshot.playerY + sin(a) * 30f,
                            vx = cos(a) * 860f,
                            vy = sin(a) * 860f,
                            radius = 24f,
                            damage = totalDmg * if (step == 1) 1.0f else 0.55f,
                            life = 0.52f,
                            maxLife = 0.52f,
                            color = skill.color,
                            isBeam = true,
                            sourceSlot = snapshot.activeSlot,
                            angle = a,
                            fruitId = if (snapshot.activeSlot == WeaponSlot.FRUIT) profile.equippedFruitId else ""
                        )
                    )
                }
                shake = 12f
            }
            SkillKind.AOE_RING -> {
                rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 20f, skill.range, skill.color, 0.45f, 0.45f, 14f))
                rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 10f, skill.range * 0.7f, Color.White, 0.35f, 0.35f, 7f))
                spawnBurst(snapshot.playerX, snapshot.playerY, skill.color, 22, particles)
                for (i in enemies.indices) {
                    val e = enemies[i]
                    if (e.respawnTimer <= 0f && hypot(e.x - snapshot.playerX, e.y - snapshot.playerY) <= skill.range + 22f) {
                        val a = atan2(e.y - snapshot.playerY, e.x - snapshot.playerX)
                        val res = damageEnemy(e, totalDmg, true, skill.color, a, profile, snapshot.activeSlot, particles, texts)
                        enemies[i] = res.first
                        res.second?.let { rewards.add(it) }
skillHitCount++
                    }
                }
                shake = 13f
            }
            SkillKind.DASH_STRIKE -> {
                dashDirX = cos(aimAngle)
                dashDirY = sin(aimAngle)
                dashTimer = 0.28f
                flightTimer = 0.55f
                playerVz = maxOf(playerVz, 9.5f)
                invulnTimer = 0.38f
                val targetX = snapshot.playerX + cos(aimAngle) * skill.range
                val targetY = snapshot.playerY + sin(aimAngle) * skill.range
                if (afterimages.size < 9) {
                    afterimages.add(Afterimage(snapshot.playerX, snapshot.playerY, aimAngle, 0.32f, skill.color))
                    afterimages.add(Afterimage((snapshot.playerX + targetX) * 0.5f, (snapshot.playerY + targetY) * 0.5f, aimAngle, 0.26f, skill.color))
                }
                rings.add(RingEffect(targetX, targetY, 18f, 130f, skill.color, 0.4f, 0.4f, 12f))
                spawnBurst(targetX, targetY, skill.color, 18, particles)
                for (i in enemies.indices) {
                    val e = enemies[i]
                    if (e.respawnTimer <= 0f) {
                        val midDist = hypot(e.x - (snapshot.playerX + targetX) * 0.5f, e.y - (snapshot.playerY + targetY) * 0.5f)
                        if (midDist <= skill.range * 0.65f) {
                            val res = damageEnemy(e, totalDmg, true, skill.color, aimAngle, profile, snapshot.activeSlot, particles, texts)
                            enemies[i] = res.first
                            res.second?.let { rewards.add(it) }
skillHitCount++
                        }
                    }
                }
                shake = 11f
            }
            SkillKind.METEOR_RAIN -> {
                val centerX = snapshot.playerX + cos(aimAngle) * 140f
                val centerY = snapshot.playerY + sin(aimAngle) * 140f
                rings.add(RingEffect(centerX, centerY, 24f, skill.range, skill.color, 0.7f, 0.7f, 14f))
                for (m in 0 until 5) {
                    val ma = Random.nextFloat() * 2f * PI.toFloat()
                    val md = Random.nextFloat() * skill.range * 0.55f
                    val mx = centerX + cos(ma) * md
                    val my = centerY + sin(ma) * md
                    rings.add(RingEffect(mx, my, 8f, 88f, Color.White, 0.45f, 0.45f, 8f))
                    spawnBurst(mx, my, skill.color, 10, particles)
                }
                for (i in enemies.indices) {
                    val e = enemies[i]
                    if (e.respawnTimer <= 0f && hypot(e.x - centerX, e.y - centerY) <= skill.range + 26f) {
                        val a = atan2(e.y - centerY, e.x - centerX)
                        val res = damageEnemy(e, totalDmg, true, skill.color, a, profile, snapshot.activeSlot, particles, texts)
                        enemies[i] = res.first
                        res.second?.let { rewards.add(it) }
skillHitCount++
                    }
                }
                shake = 16f
            }
            SkillKind.GRAB -> {
                val grabX = snapshot.playerX + cos(aimAngle) * 58f
                val grabY = snapshot.playerY + sin(aimAngle) * 58f
                rings.add(RingEffect(grabX, grabY, 130f, 22f, skill.color, 0.42f, 0.42f, 11f))
                rings.add(RingEffect(grabX, grabY, 14f, 110f, Color.White, 0.35f, 0.35f, 8f))
                spawnBurst(grabX, grabY, skill.color, 22, particles)
                var grabbed = 0
                for (i in enemies.indices) {
                    val e = enemies[i]
                    if (e.respawnTimer <= 0f && grabbed < 5 && hypot(e.x - snapshot.playerX, e.y - snapshot.playerY) <= skill.range + 45f) {
                        val pulled = e.copy(
                            x = grabX + (Random.nextFloat() - 0.5f) * 26f,
                            y = grabY + (Random.nextFloat() - 0.5f) * 26f,
                            stunTimer = maxOf(e.stunTimer, 0.7f)
                        )
                        val res = damageEnemy(pulled, totalDmg, true, skill.color, aimAngle, profile, snapshot.activeSlot, particles, texts)
                        enemies[i] = res.first
                        res.second?.let { rewards.add(it) }
skillHitCount++
                        grabbed++
                    }
                }
                shake = 13f
            }
            SkillKind.PILLAR -> {
                val pillarX = snapshot.playerX + cos(aimAngle) * (skill.range * 0.62f)
                val pillarY = snapshot.playerY + sin(aimAngle) * (skill.range * 0.62f)
                rings.add(RingEffect(pillarX, pillarY, 14f, skill.range * 0.75f, skill.color, 0.55f, 0.55f, 15f))
                rings.add(RingEffect(pillarX, pillarY, 10f, skill.range * 0.45f, Color.White, 0.45f, 0.45f, 10f))
                spawnBurst(pillarX, pillarY, skill.color, 26, particles)
                for (i in enemies.indices) {
                    val e = enemies[i]
                    if (e.respawnTimer <= 0f && hypot(e.x - pillarX, e.y - pillarY) <= skill.range * 0.72f + 24f) {
                        val a = atan2(e.y - pillarY, e.x - pillarX)
                        val stunned = e.copy(stunTimer = maxOf(e.stunTimer, 0.45f))
                        val res = damageEnemy(stunned, totalDmg, true, skill.color, a, profile, snapshot.activeSlot, particles, texts)
                        enemies[i] = res.first
                        res.second?.let { rewards.add(it) }
skillHitCount++
                    }
                }
                shake = 15f
            }
            SkillKind.QUAKE -> {
                rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 24f, skill.range + 45f, skill.color, 0.62f, 0.62f, 18f))
                rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 14f, skill.range * 0.8f, Color.White, 0.48f, 0.48f, 12f))
                spawnBurst(snapshot.playerX, snapshot.playerY, skill.color, 28, particles)
                for (i in enemies.indices) {
                    val e = enemies[i]
                    if (e.respawnTimer <= 0f && hypot(e.x - snapshot.playerX, e.y - snapshot.playerY) <= skill.range + 45f) {
                        val a = atan2(e.y - snapshot.playerY, e.x - snapshot.playerX)
                        val res = damageEnemy(e, totalDmg, true, skill.color, a, profile, snapshot.activeSlot, particles, texts)
                        enemies[i] = res.first
                        res.second?.let { rewards.add(it) }
skillHitCount++
                    }
                }
                shake = 18f
            }
            SkillKind.ROOM -> {
                val roomR = skill.range + 35f
                rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 28f, roomR, skill.color, 0.85f, 0.85f, 12f))
                rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 18f, roomR * 0.88f, Color.White, 0.72f, 0.72f, 6f))
                spawnBurst(snapshot.playerX, snapshot.playerY, skill.color, 24, particles)
                for (i in enemies.indices) {
                    val e = enemies[i]
                    if (e.respawnTimer <= 0f && hypot(e.x - snapshot.playerX, e.y - snapshot.playerY) <= roomR + 20f) {
                        val a = atan2(e.y - snapshot.playerY, e.x - snapshot.playerX)
                        val stunned = e.copy(stunTimer = maxOf(e.stunTimer, 0.55f))
                        val res = damageEnemy(stunned, totalDmg, true, skill.color, a, profile, snapshot.activeSlot, particles, texts)
                        enemies[i] = res.first
                        res.second?.let { rewards.add(it) }
skillHitCount++
                    }
                }
                shake = 14f
            }
            SkillKind.HEAL -> {
                val equippedFruitDef = GameCatalog.fruitById(profile.equippedFruitId)
                val formHpBonus = (if (equippedFruitDef?.category == FruitCategory.BEAST) 130f else 0f) +
                    (if (transformed) 190f else 0f) +
                    (if (profile.equippedFruitId == "venom" && transformed) if (venomForm == 0) 160f else 110f else 0f)
                val maxHp = profile.maxHp + formHpBonus
                val healAmt = (maxHp * 0.35f).coerceAtLeast(35f)
                hp = (hp + healAmt).coerceAtMost(maxHp)
                rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 14f, 130f, Color(0xFF4ADE80), 0.55f, 0.55f, 10f))
                spawnBurst(snapshot.playerX, snapshot.playerY, Color(0xFF4ADE80), 20, particles)
                texts.add(FloatingText(snapshot.playerX, snapshot.playerY - 74f, "+${healAmt.toInt()} HP", Color(0xFF4ADE80), 1.0f, 1.0f, true))
                shake = 5f
            }
            SkillKind.FLIGHT -> {
                isSailing = false
                dashDirX = cos(aimAngle)
                dashDirY = sin(aimAngle)
                dashTimer = 0.36f
                flightTimer = 2.0f
                playerHeight = maxOf(playerHeight, 0.55f)
                playerVz = maxOf(playerVz, 12.5f)
                invulnTimer = maxOf(invulnTimer, 0.35f)
                val destX = snapshot.playerX + cos(aimAngle) * skill.range
                val destY = snapshot.playerY + sin(aimAngle) * skill.range
                if (afterimages.size < 9) {
                    afterimages.add(Afterimage(snapshot.playerX, snapshot.playerY, aimAngle, 0.35f, skill.color))
                    afterimages.add(Afterimage((snapshot.playerX + destX) * 0.5f, (snapshot.playerY + destY) * 0.5f, aimAngle, 0.28f, skill.color))
                }
                rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 12f, 95f, skill.color, 0.4f, 0.4f, 8f))
                spawnBurst(snapshot.playerX, snapshot.playerY, skill.color, 16, particles)
                if (totalDmg > 0f) {
                    for (i in enemies.indices) {
                        val e = enemies[i]
                        if (e.respawnTimer <= 0f) {
                            val midDist = hypot(e.x - (snapshot.playerX + destX) * 0.5f, e.y - (snapshot.playerY + destY) * 0.5f)
                            if (midDist <= skill.range * 0.58f) {
                                val res = damageEnemy(e, totalDmg, false, skill.color, aimAngle, profile, snapshot.activeSlot, particles, texts)
                                enemies[i] = res.first
                                res.second?.let { rewards.add(it) }
skillHitCount++
                            }
                        }
                    }
                }
                shake = 7f
            }
            SkillKind.SUMMON -> {
                rings.add(RingEffect(snapshot.playerX, snapshot.playerY, 16f, 125f, skill.color, 0.45f, 0.45f, 9f))
                val targets = enemies.withIndex()
                    .filter { it.value.respawnTimer <= 0f && hypot(it.value.x - snapshot.playerX, it.value.y - snapshot.playerY) <= skill.range + 90f }
                    .sortedBy { hypot(it.value.x - snapshot.playerX, it.value.y - snapshot.playerY) }
                    .take(5)
                if (targets.isNotEmpty()) {
                    targets.forEach { (idx, e) ->
                        rings.add(RingEffect(e.x, e.y, 10f, 85f, skill.color, 0.45f, 0.45f, 9f))
                        spawnBurst(e.x, e.y, skill.color, 12, particles)
                        val a = atan2(e.y - snapshot.playerY, e.x - snapshot.playerX)
                        val res = damageEnemy(e, totalDmg, true, skill.color, a, profile, snapshot.activeSlot, particles, texts)
                        enemies[idx] = res.first
                        res.second?.let { rewards.add(it) }
skillHitCount++
                    }
                } else {
                    val sx = snapshot.playerX + cos(aimAngle) * 140f
                    val sy = snapshot.playerY + sin(aimAngle) * 140f
                    rings.add(RingEffect(sx, sy, 14f, 110f, skill.color, 0.45f, 0.45f, 10f))
                    spawnBurst(sx, sy, skill.color, 16, particles)
                }
                shake = 13f
            }
        }

        val cooldowns = snapshot.skillCooldowns.toMutableMap()
        val maxCooldowns = snapshot.skillMaxCooldowns.toMutableMap()
        cooldowns[cdKey] = skill.cooldownSec
        maxCooldowns[cdKey] = skill.cooldownSec
        // Charges Fury on combat hits/kills (+5 / +25, capped at 100%, ignored while transformed)
        fury = flushCombatFury(fury, curFruitId, snapshot.isTransformed || transformed)
        val nextFuryByFruit = if (hasFuryFruit) snapshot.furyByFruit + (curFruitId to fury) else snapshot.furyByFruit

        snapshot = snapshot.copy(
            playerX = playerX,
            playerY = playerY,
            playerAngle = aimAngle,
            hp = hp,
            fury = fury,
            furyByFruit = nextFuryByFruit,
            energy = (snapshot.energy - skill.energyCost).coerceAtLeast(0f),
            skillCooldowns = cooldowns,
            skillMaxCooldowns = maxCooldowns,
            isTransformed = transformed,
            transformTimer = transformTimer,
            venomForm = venomForm,
            isSailing = isSailing,
            playerHeight = playerHeight,
            pvpCombat = false,
            enemies = enemies,
            projectiles = projectiles,
            rings = rings,
            particles = particles,
            floatingTexts = texts,
            slashArcs = slashArcs,
            fruitVfx = fruitVfxList,
            afterimages = afterimages,
            flightTimer = flightTimer,
            screenShake = shake,
            attackAnimTimer = 0.3f
        )
        return rewards
    }

    fun step(dtRaw: Float, profile: PlayerProfile): List<WorldRewardEvent> {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        if (hitstopTimer > 0f) {
            hitstopTimer = (hitstopTimer - dt).coerceAtLeast(0f)
            return emptyList()
        }
        val rewards = mutableListOf<WorldRewardEvent>()
        var s = snapshot

        val equippedFruitDef = GameCatalog.fruitById(profile.equippedFruitId)
        val formHpBonus = (if (equippedFruitDef?.category == FruitCategory.BEAST) 130f else 0f) +
            (if (s.isTransformed) 190f else 0f) +
            (if (profile.equippedFruitId == "venom" && s.isTransformed) if (s.venomForm == 0) 160f else 110f else 0f)
        val maxHp = profile.maxHp + formHpBonus
        val maxEnergy = profile.maxEnergy
        var hp = s.hp.coerceIn(0f, maxHp)
        var energy = s.energy.coerceIn(0f, maxEnergy)
        val curFruitId = profile.equippedFruitId
        val hasFuryFruit = curFruitId in GameCatalog.FURY_FRUITS
        var fury = if (hasFuryFruit) (s.furyByFruit[curFruitId] ?: FURY_SPAWN_VALUE).coerceIn(0f, s.maxFury) else 0f
        var venomForm = s.venomForm
        var nextTransformTimer = if (s.isTransformed) (s.transformTimer - dt).coerceAtLeast(0f) else 0f
        var isTransformed = s.isTransformed && (hasFuryFruit || nextTransformTimer > 0f)
        var nextFuryByFruit = s.furyByFruit

        if (hasFuryFruit) {
            if (isTransformed) {
                fury = (fury - FURY_TRANSFORM_DRAIN_PER_SEC * dt).coerceAtLeast(0f)
                nextTransformTimer = maxOf(nextTransformTimer, 1f)
                if (fury <= 0f) {
                    isTransformed = false
                    venomForm = 0
                    nextTransformTimer = 0f
                    showBanner("Fury depleted — returned to base form.")
                }
            } else {
                fury = (fury + FURY_PASSIVE_CHARGE_PER_SEC * dt).coerceAtMost(s.maxFury)
            }
            nextFuryByFruit = nextFuryByFruit + (curFruitId to fury)
        }

        regenTick += dt
        if (regenTick >= 0.4f) {
            regenTick = 0f
            val hpRegenMult = if (s.inCombatTimer <= 0f) 1.5f else 0.7f
            hp = (hp + maxHp * 0.015f * hpRegenMult).coerceAtMost(maxHp)
            energy = (energy + maxEnergy * 0.055f).coerceAtMost(maxEnergy)
        }

        // Update timers
        m1Cooldown = (m1Cooldown - dt).coerceAtLeast(0f)
        comboResetTimer = (comboResetTimer - dt).coerceAtLeast(0f)
        invulnTimer = (invulnTimer - dt).coerceAtLeast(0f)
        val dashCd = (s.dashCooldown - dt).coerceAtLeast(0f)
        val nextM2Cd = (s.m2Cooldown - dt).coerceAtLeast(0f)
        val attackAnim = (s.attackAnimTimer - dt).coerceAtLeast(0f)
        val shake = (s.screenShake - dt * 28f).coerceAtLeast(0f)
        val bannerTimer = (s.questBannerTimer - dt).coerceAtLeast(0f)
        var inCombatTimer = (s.inCombatTimer - dt).coerceAtLeast(0f)
        var playerHitFlash = (s.playerHitFlash - dt).coerceAtLeast(0f)
        val flightTimer = (s.flightTimer - dt).coerceAtLeast(0f)

        // Geppo / Air Jump & Flight vertical physics
        val maxAirJumps = if (s.activeRace == PlayerRace.ANGEL) 12 else 10
        var playerHeight = s.playerHeight
        var airJumpsLeft = s.airJumpsLeft
        if (playerHeight > 0f || playerVz > 0f) {
            playerHeight += playerVz * dt
            playerVz -= (if (flightTimer > 0f) 10f else 34f) * dt
            if (playerHeight <= 0f) {
                playerHeight = 0f
                playerVz = 0f
                airJumpsLeft = maxAirJumps
            }
        } else {
            airJumpsLeft = maxAirJumps
        }

        val nextCooldowns = s.skillCooldowns.mapValues { (it.value - dt).coerceAtLeast(0f) }

        // Player movement & sailing
        val afterimages = s.afterimages.mapNotNull {
            val nl = it.life - dt
            if (nl <= 0f) null else it.copy(life = nl)
        }.toMutableList()
        val slashArcs = s.slashArcs.mapNotNull {
            val nl = it.life - dt
            if (nl <= 0f) null else it.copy(life = nl)
        }
        val fruitVfxList = s.fruitVfx.mapNotNull {
            val nl = it.life - dt
            if (nl <= 0f) null else it.copy(life = nl)
        }
        val particles = s.particles.mapNotNull {
            val nl = it.life - dt
            if (nl <= 0f) null else it.copy(x = it.x + it.vx * dt, y = it.y + it.vy * dt, vx = it.vx * 0.94f, vy = it.vy * 0.94f, life = nl)
        }.toMutableList()

        val flashCd = (s.flashStepCooldown - dt).coerceAtLeast(0f)
        val nextV3Timer = (s.raceV3Timer - dt).coerceAtLeast(0f)
        val nextV3Cd = (s.raceV3Cooldown - dt).coerceAtLeast(0f)
        var nextInstinctBreak = (s.instinctBreakTimer - dt).coerceAtLeast(0f)
        var instinctEnabled = s.instinctEnabled
        var instinctDodges = s.instinctDodges
        var instinctXp = s.instinctXp
        var maxInstinctDodges = (3 + (instinctXp / 6)).coerceIn(3, 8)
        var auraStage = s.auraStage
        var auraXp = s.auraXp
        var fragments = s.fragments
        if (nextInstinctBreak <= 0f && instinctDodges < maxInstinctDodges) {
            instinctRegenTimer += dt
            if (instinctRegenTimer >= 4.5f) {
                instinctRegenTimer = 0f
                instinctDodges = (instinctDodges + 1).coerceAtMost(maxInstinctDodges)
            }
        } else {
            instinctRegenTimer = 0f
        }

        val speedBonus = (if (s.activeRace == PlayerRace.MINK) {
            if (nextV3Timer > 0f) 1.40f else 1.15f
        } else 1.0f) * (if (profile.equippedFruitId == "venom" && isTransformed && s.venomForm == 1) 1.25f else 1.0f)
        val flightBoost = if (flightTimer > 0f) 1.48f else 1.0f
        val baseSpeed = when {
            s.isSailing -> 395f
            profile.equippedFruitId == "photon" -> 265f * speedBonus * flightBoost
            else -> 225f * speedBonus * flightBoost
        }
        var px = s.playerX
        var py = s.playerY
        var angle = s.playerAngle
        var walkPhase = s.walkPhase

        if (dashTimer > 0f) {
            dashTimer = (dashTimer - dt).coerceAtLeast(0f)
            px += dashDirX * 680f * dt
            py += dashDirY * 680f * dt
            if (afterimages.size < 10 && Random.nextFloat() < 0.7f) {
                val c = GameCatalog.fruitById(profile.equippedFruitId)?.elementColor ?: Color(0xFF5CE1FF)
                afterimages.add(Afterimage(px, py, angle, 0.25f, c))
            }
        } else {
            if (flightTimer > 0f && afterimages.size < 10 && Random.nextFloat() < 0.4f) {
                val c = GameCatalog.fruitById(profile.equippedFruitId)?.elementColor ?: Color(0xFF5CE1FF)
                afterimages.add(Afterimage(px, py, angle, 0.22f, c))
            }
            val targetVx = joyX * baseSpeed
            val targetVy = joyY * baseSpeed
            playerVx += (targetVx - playerVx) * (dt * 12f).coerceAtMost(1f)
            playerVy += (targetVy - playerVy) * (dt * 12f).coerceAtMost(1f)
            px += playerVx * dt
            py += playerVy * dt
            val speedMag = hypot(playerVx, playerVy)
            if (speedMag > 16f) {
                angle = atan2(playerVy, playerVx)
                walkPhase += dt * (speedMag * 0.045f)
                if (s.isSailing && Random.nextFloat() < 0.45f) {
                    particles.add(
                        Particle(
                            px - cos(angle) * 24f + (Random.nextFloat() - 0.5f) * 18f,
                            py - sin(angle) * 24f + (Random.nextFloat() - 0.5f) * 18f,
                            -cos(angle) * 40f,
                            -sin(angle) * 40f,
                            6f + Random.nextFloat() * 5f,
                            Color(0xFFD8F7FF),
                            0.45f,
                            0.45f
                        )
                    )
                }
            }
        }

        // Sea-aware world bounds matching the 14000x12000 chart spread per sea
        val curSea = GameCatalog.islandById(s.currentIslandId).sea
        when (curSea) {
            3 -> {
                px = px.coerceIn(24200f, 39800f)
                py = py.coerceIn(-6800f, 6800f)
            }
            2 -> {
                px = px.coerceIn(8200f, 23800f)
                py = py.coerceIn(-6800f, 6800f)
            }
            else -> {
                px = px.coerceIn(-7800f, 7800f)
                py = py.coerceIn(-6800f, 6800f)
            }
        }

        // Check nearest island in the active sea & water weakness!
        val seaIslands = when (curSea) {
            3 -> GameCatalog.thirdSeaIslands
            2 -> GameCatalog.secondSeaIslands
            else -> GameCatalog.firstSeaIslands
        }
        val nearestIsland = seaIslands.minByOrNull { hypot(px - it.worldX, py - it.worldY) }!!
        val distToIsland = hypot(px - nearestIsland.worldX, py - nearestIsland.worldY)
        var isSailing = s.isSailing
        var currentIslandId = s.currentIslandId
        if (distToIsland < nearestIsland.radius - 25f && isSailing && hypot(joyX, joyY) > 0.1f) {
            // Smoothly auto-disembark when sailing onto a shore
            isSailing = false
        }
        val inDeepWater = distToIsland > nearestIsland.radius + 25f && !isSailing && playerHeight <= 0.35f
        val waterImmune = profile.equippedFruitId == "frost" || s.activeRace == PlayerRace.SHARK
        if (distToIsland < nearestIsland.radius + 10f && currentIslandId != nearestIsland.id) {
            currentIslandId = nearestIsland.id
            rewards.add(WorldRewardEvent(islandChangedTo = nearestIsland.id))
            showBanner("Entered ${nearestIsland.name}")
        }

        // Update 5-NPC proximity on current island (Q1, Q2, Q3, Fruit Dealer, Sea Captain)
        val activeIsland = GameCatalog.islandById(currentIslandId)
        val q1Dist = hypot(px - (activeIsland.worldX - 165f), py - (activeIsland.worldY + 145f))
        val q2Dist = hypot(px - (activeIsland.worldX - 45f), py - (activeIsland.worldY + 145f))
        val q3Dist = hypot(px - (activeIsland.worldX + 75f), py - (activeIsland.worldY + 145f))
        val legacyQuestDist = hypot(px - (activeIsland.worldX - 110f), py - (activeIsland.worldY + 145f))
        val nearbyQuestSlot = if (activeIsland.sea >= 2) {
            when {
                q1Dist < 95f -> 1
                q2Dist < 95f -> 2
                q3Dist < 95f -> 3
                else -> 0
            }
        } else {
            if (legacyQuestDist < 95f) 1 else 0
        }
        val fruitDealerDist = if (activeIsland.sea >= 2) {
            hypot(px - (activeIsland.worldX + 195f), py - (activeIsland.worldY + 145f))
        } else {
            hypot(px - (activeIsland.worldX + 125f), py - (activeIsland.worldY + 145f))
        }
        val seaCaptainDist = if (activeIsland.sea >= 2 || activeIsland.id == "starter_isle") {
            hypot(px - (activeIsland.worldX + 40f), py - (activeIsland.worldY + activeIsland.radius * 0.72f))
        } else 9999f

        // Update Chests
        val texts = s.floatingTexts.mapNotNull {
            val nl = it.life - dt
            if (nl <= 0f) null else it.copy(y = it.y - 36f * dt, life = nl)
        }.toMutableList()
        val rings = s.rings.mapNotNull {
            val nl = it.life - dt
            if (nl <= 0f) null else {
                val p = 1f - (nl / it.maxLife)
                it.copy(radius = it.maxRadius * p, life = nl)
            }
        }.toMutableList()

        val chests = s.chests.map { chest ->
            if (chest.respawnTimer > 0f) {
                chest.copy(respawnTimer = (chest.respawnTimer - dt).coerceAtLeast(0f))
            } else if (hypot(px - chest.x, py - chest.y) < 42f) {
                rewards.add(WorldRewardEvent(beliGain = chest.beliValue))
                texts.add(FloatingText(chest.x, chest.y - 24f, "+${chest.beliValue} Beli", Color(0xFFFFD166), 1.15f, 1.15f, true))
                spawnBurst(chest.x, chest.y, Color(0xFFFFD166), 12, particles)
                chest.copy(respawnTimer = 45f)
            } else chest
        }

        if (inDeepWater && !waterImmune) {
            waterDmgTick += dt
            if (waterDmgTick >= 0.6f) {
                waterDmgTick = 0f
                val wDmg = maxHp * 0.08f
                hp = (hp - wDmg).coerceAtLeast(0f)
                playerHitFlash = 0.14f
                texts.add(FloatingText(px, py - 42f, "WATER -${wDmg.toInt()}", Color(0xFF38BDF8), 0.85f, 0.85f))
            }
        } else {
            waterDmgTick = 0f
        }

        // Update Enemies & AI
        var shards = s.shards
        val enemies = s.enemies.toMutableList()
        var newShake = shake
        for (i in enemies.indices) {
            val e = enemies[i]
            if (e.respawnTimer > 0f) {
                val nr = (e.respawnTimer - dt).coerceAtLeast(0f)
                enemies[i] = if (nr == 0f) {
                    e.copy(
                        x = e.homeX, y = e.homeY, hp = e.maxHp,
                        respawnTimer = 0f, hurtFlash = 0f, telegraphTimer = 0f,
                        stunTimer = 0f, poisonTimer = 0f, poisonTick = 0f, poisonDamage = 0f
                    )
                } else e.copy(respawnTimer = nr)
                continue
            }
            var ex = e.x
            var ey = e.y
            var cd = (e.attackCooldown - dt).coerceAtLeast(0f)
            var tele = e.telegraphTimer
            val hurt = (e.hurtFlash - dt).coerceAtLeast(0f)
            val stun = (e.stunTimer - dt).coerceAtLeast(0f)
            var lunge = (e.lungeTimer - dt).coerceAtLeast(0f)
            val distPlayer = hypot(px - ex, py - ey)
            val aggroRange = if (e.islandId == currentIslandId && !isSailing) 340f else 0f
            var ef = e.facingAngle

            if (stun > 0f) {
                // Brief hit-stun interrupts enemy movement and windups
                tele = 0f
            } else if (tele > 0f) {
                tele = (tele - dt).coerceAtLeast(0f)
                if (tele == 0f) {
                    lunge = 0.25f
                    val hitRadius = if (e.isBoss) 110f else 68f
                    rings.add(RingEffect(ex, ey, 16f, hitRadius, Color(0xFFFF4D4D), 0.3f, 0.3f, 6f))
                    if (distPlayer <= hitRadius && invulnTimer <= 0f) {
                        val equippedFruit = GameCatalog.fruitById(profile.equippedFruitId)
                        val logiaImmune = equippedFruit?.category == FruitCategory.ELEMENTAL &&
                            !e.isBoss && profile.level >= e.level + 4
                        if (logiaImmune) {
                            texts.add(FloatingText(px, py - 42f, "IMMUNE", equippedFruit.elementColor, 0.85f, 0.85f))
                            spawnBurst(px, py, equippedFruit.elementColor, 6, particles)
                        } else if (instinctEnabled && nextInstinctBreak <= 0f && instinctDodges > 0) {
                            instinctDodges--
                            instinctXp++
                            maxInstinctDodges = (2 + (instinctXp / 6)).coerceIn(2, 8)
                            if (e.isBoss) {
                                nextInstinctBreak = 7.0f
                                instinctEnabled = false
                                texts.add(FloatingText(px, py - 46f, "INSTINCT BREAK!", Color(0xFFFF5252), 1.1f, 1.1f, true))
                            } else {
                                texts.add(FloatingText(px, py - 42f, "DODGE!", Color(0xFF38BDF8), 0.95f, 0.95f, true))
                                // Instinct dodge step-back + cyan afterimage
                                val awayAngle = atan2(py - ey, px - ex)
                                if (afterimages.size < 10) {
                                    afterimages.add(Afterimage(px, py, angle, 0.32f, Color(0xFF38BDF8)))
                                }
                                px += cos(awayAngle) * 44f
                                py += sin(awayAngle) * 44f
                            }
                            spawnBurst(px, py, Color(0xFF38BDF8), 6, particles)
                            invulnTimer = 0.45f
                            inCombatTimer = 15f
                        } else {
                            val sharkDef = if (nextV3Timer > 0f && s.activeRace == PlayerRace.SHARK) 0.65f else 1.0f
                            val auraDef = if (s.auraEnabled) (0.90f - auraStage * 0.01f) else 1.0f
                            val finalIncoming = (e.damage * profile.bountyDefenseMult * sharkDef * auraDef).coerceAtLeast(1f)
                            hp = (hp - finalIncoming).coerceAtLeast(0f)
                            playerHitFlash = 0.16f
                            invulnTimer = 0.35f
                            inCombatTimer = 15f
                            if (s.auraEnabled) {
                                auraXp++
                                if (auraStage < 5 && auraXp >= auraStageThreshold(auraStage)) {
                                    auraStage++
                                    showBanner("Aura Stage $auraStage Unlocked!")
                                }
                            }
                            newShake = maxOf(newShake, if (e.isBoss) 10f else 5f)
                            texts.add(FloatingText(px, py - 42f, "-${finalIncoming.toInt()}", Color(0xFFFF4D4D), 0.9f, 0.9f))
                        }
                    }
                    cd = if (e.isBoss) 2.2f else 1.8f
                }
            } else if (distPlayer < aggroRange) {
                val desired = if (e.isBoss) 72f else 52f
                ef = atan2(py - ey, px - ex)
                if (distPlayer > desired) {
                    val spd = if (e.isBoss) 96f else 82f
                    ex += cos(ef) * spd * dt
                    ey += sin(ef) * spd * dt
                } else if (cd <= 0f) {
                    tele = if (e.isBoss) 0.72f else 0.55f
                }
            } else {
                // Gentle patrol around home
                val targetX = e.homeX + cos(s.worldTime * 0.6f + e.patrolPhase) * 28f
                val targetY = e.homeY + sin(s.worldTime * 0.5f + e.patrolPhase) * 24f
                ex += (targetX - ex) * dt * 1.4f
                ey += (targetY - ey) * dt * 1.4f
            }

            var nextPoisonTimer = e.poisonTimer
            var nextPoisonTick = e.poisonTick
            var nextHp = e.hp
            var nextRespawn = e.respawnTimer
            if (nextPoisonTimer > 0f) {
                nextPoisonTimer = (nextPoisonTimer - dt).coerceAtLeast(0f)
                nextPoisonTick += dt
                if (nextPoisonTick >= 0.75f) {
                    nextPoisonTick = 0f
                    val pDmg = e.poisonDamage.coerceAtLeast(4f).toInt()
                    nextHp -= pDmg
                    addFuryOnHit(curFruitId, isTransformed)
                    texts.add(FloatingText(ex, ey - 34f, "TOX -$pDmg", Color(0xFF84CC16), 0.7f, 0.7f))
                    spawnBurst(ex, ey, Color(0xFF84CC16), 3, particles)
                    if (nextHp <= 0f) {
                        addFuryOnKill(curFruitId, isTransformed)
                        val (xp, masteryExp, beli) = computeNpcRewards(e, profile)
                        val isl = GameCatalog.islandById(e.islandId)
                        val bounty = if (e.isBoss) (isl.questRewardBeli * 1.2f).toLong() else (180L + e.level * 45L)
                        texts.add(FloatingText(ex, ey - 54f, "+$xp XP  +$masteryExp MAS  +$$beli", Color(0xFF2EE59D), 1.15f, 1.15f, true))
                        rewards.add(
                            WorldRewardEvent(
                                xpGain = xp,
                                beliGain = beli,
                                bountyGain = bounty,
                                masteryFruitId = profile.equippedFruitId,
                                masteryGain = masteryExp,
                                killedName = e.name,
                                killedIslandId = e.islandId,
                                isBoss = e.isBoss
                            )
                        )
                        nextHp = 0f
                        nextRespawn = if (e.isBoss) 18f else 7.5f
                        nextPoisonTimer = 0f
                    }
                }
            }

            enemies[i] = e.copy(
                x = ex, y = ey,
                hp = nextHp,
                respawnTimer = nextRespawn,
                attackCooldown = cd,
                telegraphTimer = tele,
                hurtFlash = hurt,
                stunTimer = stun,
                poisonTimer = nextPoisonTimer,
                poisonTick = nextPoisonTick,
                facingAngle = ef,
                lungeTimer = lunge
            )
        }

        // Update Projectiles
        val nextProjectiles = mutableListOf<ProjectileEntity>()
        for (proj in s.projectiles) {
            val nl = proj.life - dt
            if (nl <= 0f) continue
            val nx = proj.x + proj.vx * dt
            val ny = proj.y + proj.vy * dt
            var hitIds = proj.hitEnemyIds
            var alive = true
            for (i in enemies.indices) {
                val e = enemies[i]
                if (e.respawnTimer > 0f || e.id in hitIds) continue
                val hitR = proj.radius + if (e.isBoss) 28f else 20f
                if (hypot(e.x - nx, e.y - ny) <= hitR) {
                    hitIds = hitIds + e.id
                    val res = damageEnemy(e, proj.damage, false, proj.color, proj.angle, profile, proj.sourceSlot, particles, texts)
                    enemies[i] = res.first
                    res.second?.let { rewards.add(it) }
                    newShake = maxOf(newShake, 5f)
                    if (!proj.isBeam) {
                        spawnBurst(nx, ny, proj.color, 10, particles)
                        alive = false
                        break
                    }
                }
            }
            if (alive) {
                nextProjectiles.add(proj.copy(x = nx, y = ny, life = nl, hitEnemyIds = hitIds))
            }
        }

        // Handle Raid Wave progression & cleanup of defeated raid enemies
        var nextEnemies: List<EnemyEntity> = enemies
        var raidActive = s.raidActive
        var raidWave = s.raidWave
        if (raidActive) {
            nextEnemies = enemies.filterNot { it.isRaidEnemy && it.respawnTimer > 0f }
            val aliveRaiders = nextEnemies.count { it.isRaidEnemy }
            if (aliveRaiders == 0) {
                if (raidWave < s.raidMaxWaves) {
                    raidWave++
                    nextEnemies = spawnRaidWave(raidWave, profile, nextEnemies)
                    showBanner("RAID WAVE $raidWave/${s.raidMaxWaves}!")
                } else {
                    raidActive = false
                    raidWave = 0
                    fragments += 1000L
                    shards += 5L
                    showBanner("RAID CLEARED! +1,000 ƒ  +5 SHARDS!")
                    texts.add(FloatingText(px, py - 68f, "+1,000 ƒ +5S RAID CLEAR!", Color(0xFFC084FC), 1.4f, 1.4f, true))
                }
            }
        }

        // Apply any Fury gained from projectile/poison hits & kills this frame (ignored while transformed)
        fury = flushCombatFury(fury, curFruitId, isTransformed)
        if (hasFuryFruit) {
            nextFuryByFruit = nextFuryByFruit + (curFruitId to fury)
        }

        // Venom Transformation 20m Proximity Aura: deals 5% maxHp/sec when near a non-self Venom-transformed entity
        val activeVenomAuraSources = buildList {
            if (curFruitId == "venom" && isTransformed) {
                add(
                    VenomAuraSource(
                        x = px,
                        y = py,
                        form = if (venomForm == 1) "Crawler" else "Hydra",
                        isSelf = true
                    )
                )
            }
            for (e in nextEnemies) {
                if (e.respawnTimer <= 0f && e.hp > 0f && e.venomTransformed) {
                    add(
                        VenomAuraSource(
                            x = e.x,
                            y = e.y,
                            form = e.venomForm,
                            isSelf = false
                        )
                    )
                }
            }
        }
        val nearEnemyVenom = hp > 0f && activeVenomAuraSources.any { src ->
            !src.isSelf && hypot(src.x - px, src.y - py) <= VENOM_AURA_RADIUS
        }
        if (!nearEnemyVenom) {
            venomAuraTickAccum = 0f
        } else {
            venomAuraTickAccum += dt
            while (venomAuraTickAccum >= 1f) {
                venomAuraTickAccum -= 1f
                val auraDmg = kotlin.math.round(maxHp * VENOM_AURA_HP_PCT_PER_SEC).toInt().coerceAtLeast(1)
                hp = (hp - auraDmg).coerceAtLeast(0f)
                playerHitFlash = 0.18f
                inCombatTimer = 15f
                texts.add(FloatingText(px, py - 34f, "-$auraDmg Venom", Color(0xFFA3E635), 0.9f, 0.9f))
                if (hp <= 0f) {
                    break
                }
            }
        }

        // Respawn player at island dock if HP hits 0 (resets all Fury fruits to 50% and detransforms)
        if (hp <= 0f) {
            pendingFuryDelta = 0f
            venomAuraTickAccum = 0f
            hp = maxHp
            energy = maxEnergy
            px = activeIsland.worldX
            py = activeIsland.worldY + 190f
            isSailing = false
            isTransformed = false
            venomForm = 0
            nextTransformTimer = 0f
            fury = if (hasFuryFruit) FURY_SPAWN_VALUE else 0f
            nextFuryByFruit = GameCatalog.FURY_FRUITS.associateWith { FURY_SPAWN_VALUE }
            if (raidActive) {
                raidActive = false
                raidWave = 0
                nextEnemies = nextEnemies.filterNot { it.isRaidEnemy }
                showBanner("Raid Failed — Respawned at dock")
            }
            texts.add(FloatingText(px, py - 48f, "RESPAWNED", Color(0xFF5CE1FF), 1.4f, 1.4f, true))
        }

        val combatState = when {
            hp <= 0f -> "DEAD"
            isTransformed -> "TRANSFORMED"
            dashTimer > 0f -> "DASHING"
            attackAnim > 0f -> "ATTACKING"
            hypot(joyX, joyY) > 0.1f -> "MOVING"
            else -> "IDLE"
        }

        snapshot = s.copy(
            playerX = px,
            playerY = py,
            playerAngle = angle,
            walkPhase = walkPhase,
            hp = hp,
            maxHp = maxHp,
            energy = energy,
            maxEnergy = maxEnergy,
            isSailing = isSailing,
            isTransformed = isTransformed,
            transformTimer = nextTransformTimer,
            attackAnimTimer = attackAnim,
            dashCooldown = dashCd,
            skillCooldowns = nextCooldowns,
            enemies = nextEnemies,
            chests = chests,
            projectiles = nextProjectiles,
            rings = rings,
            particles = particles,
            floatingTexts = texts,
            afterimages = afterimages,
            screenShake = newShake,
            worldTime = s.worldTime + dt,
            currentIslandId = currentIslandId,
            nearbyQuestNpc = nearbyQuestSlot > 0,
            nearbyQuestSlot = nearbyQuestSlot,
            nearbyFruitDealer = fruitDealerDist < 95f,
            nearbySeaCaptain = seaCaptainDist < 120f,
            auraStage = auraStage,
            auraXp = auraXp,
            instinctEnabled = instinctEnabled,
            instinctDodges = instinctDodges,
            maxInstinctDodges = maxInstinctDodges,
            instinctXp = instinctXp,
            instinctBreakTimer = nextInstinctBreak,
            flashStepCooldown = flashCd,
            playerHeight = playerHeight,
            airJumpsLeft = airJumpsLeft,
            inCombatTimer = inCombatTimer,
            fragments = fragments,
            shards = shards,
            raidActive = raidActive,
            raidWave = raidWave,
            combatState = combatState,
            raceV3Timer = nextV3Timer,
            raceV3Cooldown = nextV3Cd,
            inWaterDamage = inDeepWater && !waterImmune,
            questBannerTimer = bannerTimer,
            questBannerMessage = if (bannerTimer > 0f) s.questBannerMessage else null,
            playerHitFlash = playerHitFlash,
            flightTimer = flightTimer,
            slashArcs = slashArcs,
            fruitVfx = fruitVfxList,
            pvpCombat = false,
            m2Cooldown = nextM2Cd,
            fury = fury,
            furyByFruit = nextFuryByFruit,
            venomForm = venomForm,
            venomAuraSources = activeVenomAuraSources,
            dayNightTimeSec = (s.dayNightTimeSec + dt) % FULL_DAY_NIGHT_CYCLE_SEC
        )
        return rewards
    }

    private fun autoAimAngle(maxRange: Float): Float {
        var best: EnemyEntity? = null
        var bestDist = maxRange
        for (e in snapshot.enemies) {
            if (e.respawnTimer > 0f) continue
            val d = hypot(e.x - snapshot.playerX, e.y - snapshot.playerY)
            if (d < bestDist) {
                bestDist = d
                best = e
            }
        }
        return if (best != null) {
            atan2(best.y - snapshot.playerY, best.x - snapshot.playerX)
        } else if (hypot(joyX, joyY) > 0.1f) {
            atan2(joyY, joyX)
        } else {
            snapshot.playerAngle
        }
    }

    private fun damageEnemy(
        enemy: EnemyEntity,
        damage: Float,
        crit: Boolean,
        color: Color,
        knockAngle: Float,
        profile: PlayerProfile,
        slot: WeaponSlot,
        particles: MutableList<Particle>,
        texts: MutableList<FloatingText>,
        stunSec: Float = 0.25f,
        knockMult: Float = 1.0f
    ): Pair<EnemyEntity, WorldRewardEvent?> {
        val dmgInt = damage.toInt().coerceAtLeast(1)
        texts.add(
            FloatingText(
                enemy.x + (Random.nextFloat() - 0.5f) * 20f,
                enemy.y - (if (enemy.isBoss) 38f else 26f),
                if (crit) "$dmgInt!" else "$dmgInt",
                if (crit) Color(0xFFFFD166) else color,
                0.8f,
                0.8f,
                isBig = crit
            )
        )
        spawnBurst(enemy.x, enemy.y, color, if (crit) 9 else 5, particles)
        val remaining = enemy.hp - dmgInt
        addFuryOnHit(profile.equippedFruitId)
        val kb = (if (enemy.isBoss) 8f else 22f) * knockMult
        val nx = enemy.x + cos(knockAngle) * kb
        val ny = enemy.y + sin(knockAngle) * kb

        return if (remaining <= 0f) {
            addFuryOnKill(profile.equippedFruitId)
            val island = GameCatalog.islandById(enemy.islandId)
            val (xp, masteryExp, beli) = computeNpcRewards(enemy, profile)
            val bounty = if (enemy.isBoss) (island.questRewardBeli * 1.2f).toLong() else (180L + enemy.level * 45L)
            texts.add(
                FloatingText(enemy.x, enemy.y - 54f, "+$xp XP  +$masteryExp MAS  +$$beli", Color(0xFF2EE59D), 1.2f, 1.2f, true)
            )
            spawnBurst(enemy.x, enemy.y, Color(0xFFFFD166), 18, particles)
            val droppedShard = if (!enemy.isBoss && Random.nextFloat() < 0.25f) 1L else 0L
            if (droppedShard > 0L) {
                texts.add(FloatingText(enemy.x, enemy.y - 72f, "+1 ◆ SHARD", Color(0xFF84CC16), 1.05f, 1.05f, true))
            }
            val reward = WorldRewardEvent(
                xpGain = xp,
                beliGain = beli,
                bountyGain = bounty,
                masteryFruitId = if (slot == WeaponSlot.FRUIT) profile.equippedFruitId else null,
                masterySwordId = if (slot == WeaponSlot.SWORD) profile.equippedSwordId else null,
                masteryGunId = if (slot == WeaponSlot.GUN) snapshot.equippedGunId else null,
                masteryGain = masteryExp,
                killedName = enemy.name,
                killedIslandId = enemy.islandId,
                isBoss = enemy.isBoss,
                shardGain = droppedShard
            )
            Pair(enemy.copy(hp = 0f, respawnTimer = if (enemy.isBoss) 18f else 7.5f, hurtFlash = 0.2f, stunTimer = 0f, cumulativeStun = 0f), reward)
        } else {
            val escaped = enemy.cumulativeStun >= 4.0f
            val nextStun = if (escaped) 0f else if (enemy.isBoss) stunSec * 0.35f else stunSec
            val nextCum = if (escaped) 0f else enemy.cumulativeStun + nextStun
            val escKb = if (escaped) 2.2f else 1f
            val applyVenomToxin = slot == WeaponSlot.FRUIT && profile.equippedFruitId == "venom"
            Pair(
                enemy.copy(
                    x = enemy.x + cos(knockAngle) * kb * escKb,
                    y = enemy.y + sin(knockAngle) * kb * escKb,
                    hp = remaining,
                    hurtFlash = 0.16f,
                    stunTimer = maxOf(enemy.stunTimer, nextStun),
                    cumulativeStun = nextCum,
                    poisonTimer = if (applyVenomToxin) 4.0f else enemy.poisonTimer,
                    poisonDamage = if (applyVenomToxin) maxOf(enemy.poisonDamage, (damage * 0.22f).coerceAtLeast(6f)) else enemy.poisonDamage
                ),
                null
            )
        }
    }

    private fun computeNpcRewards(enemy: EnemyEntity, profile: PlayerProfile): Triple<Long, Long, Long> {
        val lv = enemy.level.coerceAtLeast(1)
        val diffRatio = lv.toDouble() / profile.level.coerceAtLeast(1L).toDouble()
        val levelFactor = diffRatio.pow(0.65).coerceIn(0.25, 1.85)
        val bossMult = if (enemy.isBoss) 4.5 else 1.0
        val raidMult = if (snapshot.raidActive) 1.35 else 1.0
        val expGain = round((48.0 + lv * 19.0) * levelFactor * bossMult * raidMult).toLong().coerceAtLeast(18L)
        val masteryGain = round((16.0 + lv * 0.42) * minOf(1.5, levelFactor) * (if (enemy.isBoss) 3.2 else 1.0)).toLong().coerceAtLeast(8L)
        val beliGain = round((140.0 + lv * 32.0) * bossMult * raidMult).toLong().coerceAtLeast(50L)
        return Triple(expGain, masteryGain, beliGain)
    }

    private fun auraStageThreshold(stage: Int): Int = when (stage) {
        0 -> 15
        1 -> 45
        2 -> 90
        3 -> 160
        4 -> 260
        else -> Int.MAX_VALUE
    }

    private fun spawnBurst(x: Float, y: Float, color: Color, count: Int, out: MutableList<Particle>) {
        if (out.size > 160) return
        for (i in 0 until count) {
            val a = Random.nextFloat() * 2f * PI.toFloat()
            val spd = 70f + Random.nextFloat() * 190f
            out.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(a) * spd,
                    vy = sin(a) * spd,
                    size = 4f + Random.nextFloat() * 6f,
                    color = color,
                    life = 0.3f + Random.nextFloat() * 0.28f,
                    maxLife = 0.58f
                )
            )
        }
    }
}
