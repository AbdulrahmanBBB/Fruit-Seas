package com.example.data

import android.content.Context
import com.example.game.FruitDef
import com.example.game.FruitRollRecord
import com.example.game.PlayerProfile
import com.google.firebase.Timestamp
import org.json.JSONArray
import org.json.JSONObject

/**
 * Device-local persistence for Guest Mode so players can jump right in without signing in,
 * with zero unauthenticated Firestore traffic.
 */
class LocalGuestStorage(
    context: Context,
    private val accountId: String = DEFAULT_GUEST_ID
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val profileKey = if (accountId == DEFAULT_GUEST_ID) KEY_PROFILE else "${accountId}_profile_json"
    private val rollsKey = if (accountId == DEFAULT_GUEST_ID) KEY_ROLLS else "${accountId}_rolls_json"

    fun loadProfile(defaultDisplayName: String): PlayerProfile {
        val raw = prefs.getString(profileKey, null) ?: return defaultProfile(defaultDisplayName)
        return try {
            val o = JSONObject(raw)
            PlayerProfile(
                userId = accountId,
                displayName = o.optString("displayName", defaultDisplayName).ifBlank { defaultDisplayName },
                faction = o.optString("faction", "PIRATE"),
                level = o.optLong("level", 1L).coerceIn(1L, 2800L),
                xp = o.optLong("xp", 0L).coerceAtLeast(0L),
                beli = o.optLong("beli", 3500L).coerceAtLeast(0L),
                bounty = o.optLong("bounty", 1000L).coerceAtLeast(0L),
                statPoints = o.optLong("statPoints", 6L).coerceAtLeast(0L),
                meleeStat = o.optLong("meleeStat", 1L).coerceIn(1L, 2800L),
                defenseStat = o.optLong("defenseStat", 1L).coerceIn(1L, 2800L),
                swordStat = o.optLong("swordStat", 1L).coerceIn(1L, 2800L),
                fruitStat = o.optLong("fruitStat", 1L).coerceIn(1L, 2800L),
                equippedFruitId = o.optString("equippedFruitId", "blaze"),
                equippedSwordId = o.optString("equippedSwordId", "cutlass").ifBlank { "cutlass" },
                activeFightingStyle = o.optString("activeFightingStyle", "combat").ifBlank { "combat" },
                ownedFruitIds = jsonToStringList(o.optJSONArray("ownedFruitIds")).ifEmpty { listOf("blaze") },
                ownedSwordIds = jsonToStringList(o.optJSONArray("ownedSwordIds")).ifEmpty { listOf("cutlass") },
                fruitMastery = jsonToLongMap(o.optJSONObject("fruitMastery")).ifEmpty { mapOf("blaze" to 1L) },
                swordMastery = jsonToLongMap(o.optJSONObject("swordMastery")).ifEmpty { mapOf("cutlass" to 1L) },
                currentIslandId = o.optString("currentIslandId", "starter_isle").ifBlank { "starter_isle" },
                activeQuestId = o.optString("activeQuestId", ""),
                activeQuestProgress = o.optLong("activeQuestProgress", 0L).coerceAtLeast(0L),
                enemiesDefeated = o.optLong("enemiesDefeated", 0L).coerceAtLeast(0L),
                bossesDefeated = o.optLong("bossesDefeated", 0L).coerceAtLeast(0L),
                fragments = o.optLong("fragments", 300L).coerceAtLeast(0L),
                shards = o.optLong("shards", 3L).coerceAtLeast(0L),
                auraStage = o.optLong("auraStage", 0L).coerceIn(0L, 5L),
                auraXp = o.optLong("auraXp", 0L).coerceAtLeast(0L),
                instinctXp = o.optLong("instinctXp", 0L).coerceAtLeast(0L),
                race = o.optString("race", "HUMAN").ifBlank { "HUMAN" },
                awakenedFruitIds = jsonToStringList(o.optJSONArray("awakenedFruitIds")),
                fruitShardUpgrades = jsonToLongMap(o.optJSONObject("fruitShardUpgrades")),
                venomForm = o.optLong("venomForm", 0L).coerceIn(0L, 1L),
                equippedGunId = o.optString("equippedGunId", "flintlock").ifBlank { "flintlock" },
                ownedGunIds = (jsonToStringList(o.optJSONArray("ownedGunIds")) + "flintlock").distinct(),
                gunMastery = jsonToLongMap(o.optJSONObject("gunMastery")).ifEmpty { mapOf("flintlock" to 1L) },
                ownedStyleIds = (jsonToStringList(o.optJSONArray("ownedStyleIds")) + "combat").distinct()
            )
        } catch (_: Exception) {
            defaultProfile(defaultDisplayName)
        }
    }

    fun saveProfile(profile: PlayerProfile) {
        val o = JSONObject().apply {
            put("displayName", profile.displayName)
            put("faction", profile.faction)
            put("level", profile.level)
            put("xp", profile.xp)
            put("beli", profile.beli)
            put("bounty", profile.bounty)
            put("statPoints", profile.statPoints)
            put("meleeStat", profile.meleeStat)
            put("defenseStat", profile.defenseStat)
            put("swordStat", profile.swordStat)
            put("fruitStat", profile.fruitStat)
            put("equippedFruitId", profile.equippedFruitId)
            put("equippedSwordId", profile.equippedSwordId)
            put("activeFightingStyle", profile.activeFightingStyle)
            put("ownedFruitIds", JSONArray(profile.ownedFruitIds))
            put("ownedSwordIds", JSONArray(profile.ownedSwordIds))
            put("fruitMastery", JSONObject(profile.fruitMastery))
            put("swordMastery", JSONObject(profile.swordMastery))
            put("currentIslandId", profile.currentIslandId)
            put("activeQuestId", profile.activeQuestId)
            put("activeQuestProgress", profile.activeQuestProgress)
            put("enemiesDefeated", profile.enemiesDefeated)
            put("bossesDefeated", profile.bossesDefeated)
            put("fragments", profile.fragments)
            put("shards", profile.shards)
            put("auraStage", profile.auraStage)
            put("auraXp", profile.auraXp)
            put("instinctXp", profile.instinctXp)
            put("race", profile.race)
            put("awakenedFruitIds", JSONArray(profile.awakenedFruitIds))
            put("fruitShardUpgrades", JSONObject(profile.fruitShardUpgrades))
            put("venomForm", profile.venomForm)
            put("equippedGunId", profile.equippedGunId)
            put("ownedGunIds", JSONArray(profile.ownedGunIds))
            put("gunMastery", JSONObject(profile.gunMastery))
            put("ownedStyleIds", JSONArray(profile.ownedStyleIds))
        }
        prefs.edit().putString(profileKey, o.toString()).apply()
    }

    fun loadRolls(): List<FruitRollRecord> {
        val raw = prefs.getString(rollsKey, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val tsSeconds = o.optLong("ts", System.currentTimeMillis() / 1000L)
                    add(
                        FruitRollRecord(
                            id = o.optString("id", "guest_roll_$i"),
                            fruitId = o.optString("fruitId", ""),
                            rarity = o.optString("rarity", "COMMON"),
                            costBeli = o.optLong("costBeli", 0L),
                            createdAt = Timestamp(tsSeconds, 0)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun appendRoll(fruit: FruitDef, costBeli: Long): List<FruitRollRecord> {
        val newRec = FruitRollRecord(
            id = "guest_roll_${System.currentTimeMillis()}",
            fruitId = fruit.id,
            rarity = fruit.rarity.name,
            costBeli = costBeli,
            createdAt = Timestamp.now()
        )
        val updated = (listOf(newRec) + loadRolls()).take(20)
        val arr = JSONArray()
        updated.forEach { rec ->
            arr.put(
                JSONObject().apply {
                    put("id", rec.id)
                    put("fruitId", rec.fruitId)
                    put("rarity", rec.rarity)
                    put("costBeli", rec.costBeli)
                    put("ts", rec.createdAt?.seconds ?: (System.currentTimeMillis() / 1000L))
                }
            )
        }
        prefs.edit().putString(rollsKey, arr.toString()).apply()
        return updated
    }

    private fun defaultProfile(displayName: String) = PlayerProfile(
        userId = accountId,
        displayName = displayName,
        faction = "PIRATE",
        level = 1L,
        xp = 0L,
        beli = 3500L,
        bounty = 1000L,
        statPoints = 6L,
        meleeStat = 1L,
        defenseStat = 1L,
        swordStat = 1L,
        fruitStat = 1L,
        equippedFruitId = "blaze",
        equippedSwordId = "cutlass",
        activeFightingStyle = "combat",
        ownedFruitIds = listOf("blaze"),
        ownedSwordIds = listOf("cutlass"),
        fruitMastery = mapOf("blaze" to 1L),
        swordMastery = mapOf("cutlass" to 1L),
        currentIslandId = "starter_isle",
        activeQuestId = "",
        activeQuestProgress = 0L,
        enemiesDefeated = 0L,
        bossesDefeated = 0L
    )

    private fun jsonToStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i)
                if (s.isNotBlank()) add(s)
            }
        }
    }

    private fun jsonToLongMap(obj: JSONObject?): Map<String, Long> {
        if (obj == null) return emptyMap()
        val out = mutableMapOf<String, Long>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            out[k] = obj.optLong(k, 1L).coerceAtLeast(1L)
        }
        return out
    }

    private companion object {
        const val PREFS_NAME = "fruit_seas_guest_save"
        const val DEFAULT_GUEST_ID = "guest_local"
        const val KEY_PROFILE = "guest_profile_json"
        const val KEY_ROLLS = "guest_rolls_json"
    }
}
