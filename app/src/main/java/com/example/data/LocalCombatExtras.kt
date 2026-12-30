package com.example.data

import android.content.Context
import com.example.game.PlayerRace

data class CombatExtras(
    val fragments: Long = 0L,
    val shards: Long = 0L,
    val auraStage: Int = 0,
    val auraXp: Int = 0,
    val instinctXp: Int = 0,
    val race: PlayerRace = PlayerRace.HUMAN,
    val awakenedFruitIds: Set<String> = emptySet(),
    val fruitShardUpgrades: Map<String, Int> = emptyMap(),
    val venomForm: Int = 0, // 0 = Hydra, 1 = Crawler
    val equippedGunId: String = "flintlock",
    val ownedGunIds: Set<String> = setOf("flintlock"),
    val gunMastery: Map<String, Int> = mapOf("flintlock" to 1),
    val ownedStyleIds: Set<String> = setOf("combat")
) {
    val maxInstinctDodges: Int
        get() = (3 + (instinctXp / 6)).coerceIn(3, 8)
}

/**
 * Lightweight device-local storage for extended Blox Fruits combat progression
 * (Fragments, Shards, Aura stage/XP, Instinct XP, Race, Awakened Fruits, Shard Upgrades,
 * Venom Form, and Gun/Style Armory state) so existing Firestore documents and security rules
 * remain 100% backward-compatible.
 */
class LocalCombatExtras(context: Context, private val userId: String) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun k(name: String) = "${userId}_$name"

    fun load(): CombatExtras {
        val rawUpgrades = prefs.getString(k("shard_upgrades"), "") ?: ""
        val upgrades = parseIntMap(rawUpgrades)
        val rawGunMastery = prefs.getString(k("gun_mastery"), "") ?: ""
        val gunMastery = parseIntMap(rawGunMastery).toMutableMap()
        if ("flintlock" !in gunMastery) gunMastery["flintlock"] = 1
        val ownedGuns = (prefs.getStringSet(k("owned_guns"), emptySet())?.toSet() ?: emptySet()) + "flintlock"
        val ownedStyles = (prefs.getStringSet(k("owned_styles"), emptySet())?.toSet() ?: emptySet()) + "combat"
        return CombatExtras(
            fragments = prefs.getLong(k("fragments"), 300L).coerceAtLeast(0L),
            shards = prefs.getLong(k("shards"), 3L).coerceAtLeast(0L),
            auraStage = prefs.getInt(k("aura_stage"), 0).coerceIn(0, 5),
            auraXp = prefs.getInt(k("aura_xp"), 0).coerceAtLeast(0),
            instinctXp = prefs.getInt(k("instinct_xp"), 0).coerceAtLeast(0),
            race = PlayerRace.fromRaw(prefs.getString(k("race"), PlayerRace.HUMAN.name) ?: PlayerRace.HUMAN.name),
            awakenedFruitIds = prefs.getStringSet(k("awakened_fruits"), emptySet())?.toSet() ?: emptySet(),
            fruitShardUpgrades = upgrades,
            venomForm = prefs.getInt(k("venom_form"), 0).coerceIn(0, 1),
            equippedGunId = (prefs.getString(k("equipped_gun"), "flintlock") ?: "flintlock").ifBlank { "flintlock" },
            ownedGunIds = ownedGuns,
            gunMastery = gunMastery,
            ownedStyleIds = ownedStyles
        )
    }

    fun save(extras: CombatExtras) {
        val encodedUpgrades = extras.fruitShardUpgrades.entries
            .filter { it.value > 0 }
            .joinToString(",") { "${it.key}:${it.value}" }
        val encodedGunMastery = extras.gunMastery.entries
            .filter { it.value > 0 }
            .joinToString(",") { "${it.key}:${it.value}" }
        prefs.edit()
            .putLong(k("fragments"), extras.fragments.coerceAtLeast(0L))
            .putLong(k("shards"), extras.shards.coerceAtLeast(0L))
            .putInt(k("aura_stage"), extras.auraStage.coerceIn(0, 5))
            .putInt(k("aura_xp"), extras.auraXp.coerceAtLeast(0))
            .putInt(k("instinct_xp"), extras.instinctXp.coerceAtLeast(0))
            .putString(k("race"), extras.race.name)
            .putStringSet(k("awakened_fruits"), extras.awakenedFruitIds)
            .putString(k("shard_upgrades"), encodedUpgrades)
            .putInt(k("venom_form"), extras.venomForm.coerceIn(0, 1))
            .putString(k("equipped_gun"), extras.equippedGunId.ifBlank { "flintlock" })
            .putStringSet(k("owned_guns"), extras.ownedGunIds + "flintlock")
            .putString(k("gun_mastery"), encodedGunMastery)
            .putStringSet(k("owned_styles"), extras.ownedStyleIds + "combat")
            .apply()
    }

    private fun parseIntMap(raw: String): Map<String, Int> =
        raw.split(",")
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val lvl = parts[1].toIntOrNull()?.coerceAtLeast(0)
                    if (parts[0].isNotBlank() && lvl != null && lvl > 0) parts[0] to lvl else null
                } else null
            }.toMap()

    private companion object {
        const val PREFS_NAME = "fruit_seas_combat_extras"
    }
}
