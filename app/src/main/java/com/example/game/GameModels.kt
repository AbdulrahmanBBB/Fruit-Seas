package com.example.game

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.floor
import kotlin.math.pow

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class Faction(val label: String) {
    PIRATE("Pirate"),
    MARINE("Marine");

    companion object {
        fun fromRaw(raw: String): Faction =
            entries.firstOrNull { it.name == raw } ?: PIRATE
    }
}

enum class FruitRarity(val label: String, val weight: Int, val color: Color) {
    COMMON("Common", 40, Color(0xFF9DB2C8)),
    UNCOMMON("Uncommon", 28, Color(0xFF2EE59D)),
    RARE("Rare", 18, Color(0xFF38B6FF)),
    LEGENDARY("Legendary", 10, Color(0xFFFFC43D)),
    MYTHICAL("Mythical", 4, Color(0xFFC77DFF));

    companion object {
        fun fromRaw(raw: String): FruitRarity =
            entries.firstOrNull { it.name == raw } ?: COMMON
    }
}

enum class FruitCategory(val label: String) {
    NATURAL("Natural"),
    ELEMENTAL("Elemental"),
    BEAST("Beast")
}

enum class WeaponSlot(val label: String) {
    MELEE("Melee"),
    SWORD("Sword"),
    FRUIT("Fruit"),
    GUN("Gun")
}

enum class SkillKind {
    PROJECTILE,
    AOE_RING,
    DASH_STRIKE,
    METEOR_RAIN,
    BEAM,
    TRANSFORM,
    GRAB,
    PILLAR,
    QUAKE,
    ROOM,
    HEAL,
    FLIGHT,
    SUMMON
}

data class SkillDef(
    val key: String, // "Z", "X", "C", "V", "F"
    val name: String,
    val description: String,
    val masteryRequired: Int,
    val energyCost: Float,
    val cooldownSec: Float,
    val damageMultiplier: Float,
    val range: Float,
    val kind: SkillKind,
    val color: Color,
    val pattern: String = ""
)

data class FruitDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val rarity: FruitRarity,
    val category: FruitCategory,
    val elementColor: Color,
    val accentColor: Color,
    val m1Range: Float,
    val m1DamageBonus: Float,
    val skills: List<SkillDef>,
    val hasSwordM1: Boolean = false
)

data class SwordDef(
    val id: String,
    val name: String,
    val rarity: FruitRarity,
    val priceBeli: Int,
    val baseDamage: Float,
    val range: Float,
    val slashColor: Color,
    val description: String,
    val skills: List<SkillDef>
)

data class GunDef(
    val id: String,
    val name: String,
    val rarity: FruitRarity,
    val priceBeli: Int,
    val baseDamage: Float,
    val range: Float,
    val bulletColor: Color,
    val description: String,
    val skills: List<SkillDef>
)

data class FightingStyleDef(
    val id: String,
    val name: String,
    val priceBeli: Int,
    val baseDamage: Float,
    val accentColor: Color,
    val description: String,
    val skills: List<SkillDef>
)

data class IslandDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val minLevel: Int,
    val worldX: Float,
    val worldY: Float,
    val radius: Float,
    val sandColor: Color,
    val groundColor: Color,
    val plateauColor: Color,
    val accentColor: Color,
    val enemyName: String,
    val enemyLevel: Int,
    val enemyHp: Float,
    val enemyDamage: Float,
    val enemyColor: Color,
    val bossName: String,
    val bossLevel: Int,
    val bossHp: Float,
    val bossDamage: Float,
    val bossColor: Color,
    val questRewardBeli: Int,
    val questRewardXp: Int,
    val questKillsRequired: Int,
    val sea: Int = 1,
    val eliteName: String = "",
    val eliteLevel: Int = 1,
    val eliteHp: Float = 100f,
    val eliteDamage: Float = 10f,
    val eliteColor: Color = Color(0xFF94A3B8),
    val npcNames: List<String> = emptyList(),
    val theme: String = "dock",
    val chartNx: Float = 0.5f,
    val chartNy: Float = 0.5f,
    val chartDepth: String = "surface"
)

const val MAX_PLAYER_LEVEL = 3000L
const val SECOND_SEA_UNLOCK_LEVEL = 700L
const val THIRD_SEA_UNLOCK_LEVEL = 1500L

data class QuestDef(
    val id: String,
    val islandId: String,
    val title: String,
    val targetName: String,
    val requiredKills: Int,
    val rewardXp: Int,
    val rewardBeli: Int,
    val rewardBounty: Int,
    val isBossQuest: Boolean
)

enum class PlayerRace(val label: String, val v3Name: String, val passiveHint: String) {
    HUMAN("Human", "Last Resort", "+30% Damage V3"),
    SHARK("Shark", "Water Body", "Water Immune & -35% DMG"),
    MINK("Mink", "Agility", "+40% Move Speed"),
    ANGEL("Angel", "Heavenly Blood", "Heal Burst 35% HP"),
    CYBORG("Cyborg", "Energy Core", "Energy + Shock AoE"),
    GHOUL("Ghoul", "Heightened Senses", "Lifesteal & +25% DMG");

    companion object {
        fun fromRaw(raw: String): PlayerRace =
            entries.firstOrNull { it.name == raw } ?: HUMAN
    }
}

/**
 * Firestore document at /players/{userId}
 * Note: No @DocumentId field stored inside document map; document ID equals userId.
 */
@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    val userId: String = "",
    val displayName: String = "Rookie Captain",
    val faction: String = "PIRATE",
    val level: Long = 1L,
    val xp: Long = 0L,
    val beli: Long = 3500L,
    val bounty: Long = 1000L,
    val statPoints: Long = 6L,
    val meleeStat: Long = 1L,
    val defenseStat: Long = 1L,
    val swordStat: Long = 1L,
    val fruitStat: Long = 1L,
    val equippedFruitId: String = "blaze",
    val equippedSwordId: String = "cutlass",
    val activeFightingStyle: String = "combat",
    val ownedFruitIds: List<String> = listOf("blaze"),
    val ownedSwordIds: List<String> = listOf("cutlass"),
    val fruitMastery: Map<String, Long> = mapOf("blaze" to 1L),
    val swordMastery: Map<String, Long> = mapOf("cutlass" to 1L),
    val currentIslandId: String = "starter_isle",
    val activeQuestId: String = "",
    val activeQuestProgress: Long = 0L,
    val enemiesDefeated: Long = 0L,
    val bossesDefeated: Long = 0L,
    val fragments: Long = 300L,
    val shards: Long = 3L,
    val auraStage: Long = 0L,
    val auraXp: Long = 0L,
    val instinctXp: Long = 0L,
    val race: String = "HUMAN",
    val awakenedFruitIds: List<String> = emptyList(),
    val fruitShardUpgrades: Map<String, Long> = emptyMap(),
    val venomForm: Long = 0L,
    val equippedGunId: String = "flintlock",
    val ownedGunIds: List<String> = listOf("flintlock"),
    val gunMastery: Map<String, Long> = mapOf("flintlock" to 1L),
    val ownedStyleIds: List<String> = listOf("combat"),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val graphicsQuality: Long = 10L
) {
    val maxHp: Float
        get() = 100f + (defenseStat * 22f) + (level * 8f) + (if (equippedFruitId == "titan") 120f else 0f)

    val maxEnergy: Float
        get() = 100f + (meleeStat * 18f) + (level * 5f)

    val xpForNextLevel: Long
        get() {
            val lv = level.coerceIn(1L, MAX_PLAYER_LEVEL).toDouble()
            return floor(110.0 * lv.pow(1.24) + lv * 35.0).toLong().coerceAtLeast(1L)
        }

    val reputationLabel: String
        get() = if (faction == "MARINE") "Honor" else "Bounty"

    val bountyBuffPct: Int
        get() = ((bounty / 25_000L).toInt()).coerceIn(0, 20)

    val bountyDamageMult: Float
        get() = 1f + (bountyBuffPct / 100f)

    val bountyDefenseMult: Float
        get() = 1f - ((bountyBuffPct * 0.7f) / 100f)

    val rankTitle: String
        get() = when {
            bounty >= 500_000L -> "Sea Emperor"
            bounty >= 150_000L -> "Admiral"
            bounty >= 50_000L -> "Warlord"
            bounty >= 15_000L -> "Supernova"
            bounty >= 5_000L -> "Corsair"
            else -> "Rookie"
        }

    fun masteryForFruit(fruitId: String): Int =
        (fruitMastery[fruitId] ?: 1L).toInt().coerceAtLeast(1)

    fun masteryForSword(swordId: String): Int =
        (swordMastery[swordId] ?: 1L).toInt().coerceAtLeast(1)
}

fun masteryXpRequired(mastery: Int): Int {
    val m = mastery.coerceAtLeast(1).toDouble()
    return floor(85.0 * m.pow(1.14) + m * 20.0).toInt().coerceAtLeast(1)
}

/**
 * Firestore document at /players/{userId}/rolls/{rollId}
 */
@Keep
@IgnoreExtraProperties
data class FruitRollRecord(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val fruitId: String = "",
    val rarity: String = "COMMON",
    val costBeli: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)
