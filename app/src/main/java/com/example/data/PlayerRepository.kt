package com.example.data

import android.content.Context
import com.example.R
import com.example.game.Faction
import com.example.game.FruitDef
import com.example.game.FruitRollRecord
import com.example.game.PlayerProfile
import com.example.game.PlayerRace
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PlayerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeProfile(userId: String): Flow<PlayerProfile?> = flow {
        val docRef = db.collection("players").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(PlayerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeRollHistory(userId: String): Flow<List<FruitRollRecord>> = flow {
        val colRef = db.collection("players").document(userId).collection("rolls")
        emitAll(
            colRef.orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FruitRollRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun createInitialProfile(
        userId: String,
        displayName: String,
        faction: Faction = Faction.PIRATE,
        seedProfile: PlayerProfile? = null
    ): Result<PlayerProfile> {
        val path = "players/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val seed = seedProfile
            val cleanName = (seed?.displayName ?: displayName).trim().take(40).ifBlank { "Rookie Captain" }
            val initial = PlayerProfile(
                userId = uid,
                displayName = cleanName,
                faction = Faction.fromRaw(seed?.faction ?: faction.name).name,
                level = (seed?.level ?: 1L).coerceIn(1L, 3000L),
                xp = (seed?.xp ?: 0L).coerceIn(0L, 100_000_000L),
                beli = (seed?.beli ?: 3500L).coerceIn(0L, 999_999_999L),
                bounty = (seed?.bounty ?: 1000L).coerceIn(0L, 999_999_999L),
                statPoints = (seed?.statPoints ?: 6L).coerceIn(0L, 10_000L),
                meleeStat = (seed?.meleeStat ?: 1L).coerceIn(1L, 3000L),
                defenseStat = (seed?.defenseStat ?: 1L).coerceIn(1L, 3000L),
                swordStat = (seed?.swordStat ?: 1L).coerceIn(1L, 3000L),
                fruitStat = (seed?.fruitStat ?: 1L).coerceIn(1L, 3000L),
                equippedFruitId = (seed?.equippedFruitId ?: "blaze").take(40),
                equippedSwordId = (seed?.equippedSwordId ?: "cutlass").ifBlank { "cutlass" }.take(40),
                activeFightingStyle = (seed?.activeFightingStyle ?: "combat").ifBlank { "combat" }.take(40),
                ownedFruitIds = (seed?.ownedFruitIds ?: listOf("blaze")).distinct().take(50),
                ownedSwordIds = (seed?.ownedSwordIds ?: listOf("cutlass")).distinct().take(20),
                fruitMastery = (seed?.fruitMastery ?: mapOf("blaze" to 1L)).entries.take(50).associate { it.key to it.value.coerceAtLeast(1L) },
                swordMastery = (seed?.swordMastery ?: mapOf("cutlass" to 1L)).entries.take(30).associate { it.key to it.value.coerceAtLeast(1L) },
                currentIslandId = (seed?.currentIslandId ?: "starter_isle").ifBlank { "starter_isle" }.take(40),
                activeQuestId = (seed?.activeQuestId ?: "").take(40),
                activeQuestProgress = (seed?.activeQuestProgress ?: 0L).coerceIn(0L, 100L),
                enemiesDefeated = (seed?.enemiesDefeated ?: 0L).coerceIn(0L, 1_000_000L),
                bossesDefeated = (seed?.bossesDefeated ?: 0L).coerceIn(0L, 100_000L),
                fragments = (seed?.fragments ?: 300L).coerceIn(0L, 999_999_999L),
                shards = (seed?.shards ?: 3L).coerceIn(0L, 999_999_999L),
                auraStage = (seed?.auraStage ?: 0L).coerceIn(0L, 5L),
                auraXp = (seed?.auraXp ?: 0L).coerceIn(0L, 1_000_000L),
                instinctXp = (seed?.instinctXp ?: 0L).coerceIn(0L, 1_000_000L),
                race = PlayerRace.fromRaw(seed?.race ?: "HUMAN").name,
                awakenedFruitIds = (seed?.awakenedFruitIds ?: emptyList()).distinct().take(50),
                fruitShardUpgrades = (seed?.fruitShardUpgrades ?: emptyMap()).entries.take(50).associate { it.key to it.value.coerceAtLeast(1L) },
                venomForm = (seed?.venomForm ?: 0L).coerceIn(0L, 1L),
                equippedGunId = (seed?.equippedGunId ?: "flintlock").ifBlank { "flintlock" }.take(40),
                ownedGunIds = ((seed?.ownedGunIds ?: listOf("flintlock")) + "flintlock").distinct().take(20),
                gunMastery = (seed?.gunMastery ?: mapOf("flintlock" to 1L)).entries.take(20).associate { it.key to it.value.coerceAtLeast(1L) }.ifEmpty { mapOf("flintlock" to 1L) },
                ownedStyleIds = ((seed?.ownedStyleIds ?: listOf("combat")) + "combat").distinct().take(20)
            )
            val payload = mapOf(
                "userId" to uid,
                "displayName" to initial.displayName,
                "faction" to initial.faction,
                "level" to initial.level,
                "xp" to initial.xp,
                "beli" to initial.beli,
                "bounty" to initial.bounty,
                "statPoints" to initial.statPoints,
                "meleeStat" to initial.meleeStat,
                "defenseStat" to initial.defenseStat,
                "swordStat" to initial.swordStat,
                "fruitStat" to initial.fruitStat,
                "equippedFruitId" to initial.equippedFruitId,
                "equippedSwordId" to initial.equippedSwordId,
                "activeFightingStyle" to initial.activeFightingStyle,
                "ownedFruitIds" to initial.ownedFruitIds,
                "ownedSwordIds" to initial.ownedSwordIds,
                "fruitMastery" to initial.fruitMastery,
                "swordMastery" to initial.swordMastery,
                "currentIslandId" to initial.currentIslandId,
                "activeQuestId" to initial.activeQuestId,
                "activeQuestProgress" to initial.activeQuestProgress,
                "enemiesDefeated" to initial.enemiesDefeated,
                "bossesDefeated" to initial.bossesDefeated,
                "fragments" to initial.fragments,
                "shards" to initial.shards,
                "auraStage" to initial.auraStage,
                "auraXp" to initial.auraXp,
                "instinctXp" to initial.instinctXp,
                "race" to initial.race,
                "awakenedFruitIds" to initial.awakenedFruitIds,
                "fruitShardUpgrades" to initial.fruitShardUpgrades,
                "venomForm" to initial.venomForm,
                "equippedGunId" to initial.equippedGunId,
                "ownedGunIds" to initial.ownedGunIds,
                "gunMastery" to initial.gunMastery,
                "ownedStyleIds" to initial.ownedStyleIds,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("players").document(uid).set(payload).await()
            Result.success(initial)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProgress(userId: String, profile: PlayerProfile): Result<Unit> {
        val path = "players/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val cleanName = profile.displayName.trim().take(40).ifBlank { "Rookie Captain" }
            val factionName = Faction.fromRaw(profile.faction).name
            val cleanStyle = profile.activeFightingStyle.ifBlank { "combat" }.take(40)
            val updates = mapOf(
                "displayName" to cleanName,
                "faction" to factionName,
                "level" to profile.level.coerceIn(1L, 3000L),
                "xp" to profile.xp.coerceIn(0L, 100_000_000L),
                "beli" to profile.beli.coerceIn(0L, 999_999_999L),
                "bounty" to profile.bounty.coerceIn(0L, 999_999_999L),
                "statPoints" to profile.statPoints.coerceIn(0L, 10_000L),
                "meleeStat" to profile.meleeStat.coerceIn(1L, 3000L),
                "defenseStat" to profile.defenseStat.coerceIn(1L, 3000L),
                "swordStat" to profile.swordStat.coerceIn(1L, 3000L),
                "fruitStat" to profile.fruitStat.coerceIn(1L, 3000L),
                "equippedFruitId" to profile.equippedFruitId.take(40),
                "equippedSwordId" to profile.equippedSwordId.ifBlank { "cutlass" }.take(40),
                "activeFightingStyle" to cleanStyle,
                "ownedFruitIds" to profile.ownedFruitIds.distinct().take(50),
                "ownedSwordIds" to profile.ownedSwordIds.distinct().take(20),
                "fruitMastery" to profile.fruitMastery.entries.take(50).associate { it.key to it.value.coerceAtLeast(1L) },
                "swordMastery" to profile.swordMastery.entries.take(30).associate { it.key to it.value.coerceAtLeast(1L) },
                "currentIslandId" to profile.currentIslandId.ifBlank { "starter_isle" }.take(40),
                "activeQuestId" to profile.activeQuestId.take(40),
                "activeQuestProgress" to profile.activeQuestProgress.coerceIn(0L, 100L),
                "enemiesDefeated" to profile.enemiesDefeated.coerceIn(0L, 1_000_000L),
                "bossesDefeated" to profile.bossesDefeated.coerceIn(0L, 100_000L),
                "fragments" to profile.fragments.coerceIn(0L, 999_999_999L),
                "shards" to profile.shards.coerceIn(0L, 999_999_999L),
                "auraStage" to profile.auraStage.coerceIn(0L, 5L),
                "auraXp" to profile.auraXp.coerceIn(0L, 1_000_000L),
                "instinctXp" to profile.instinctXp.coerceIn(0L, 1_000_000L),
                "race" to PlayerRace.fromRaw(profile.race).name,
                "awakenedFruitIds" to profile.awakenedFruitIds.distinct().take(50),
                "fruitShardUpgrades" to profile.fruitShardUpgrades.entries.take(50).associate { it.key to it.value.coerceAtLeast(1L) },
                "venomForm" to profile.venomForm.coerceIn(0L, 1L),
                "equippedGunId" to profile.equippedGunId.ifBlank { "flintlock" }.take(40),
                "ownedGunIds" to (profile.ownedGunIds + "flintlock").distinct().take(20),
                "gunMastery" to profile.gunMastery.entries.take(20).associate { it.key to it.value.coerceAtLeast(1L) }.ifEmpty { mapOf("flintlock" to 1L) },
                "ownedStyleIds" to (profile.ownedStyleIds + "combat" + cleanStyle).distinct().take(20),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("players").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordFruitRoll(
        userId: String,
        rolledFruit: FruitDef,
        costBeli: Long
    ): Result<Unit> {
        val path = "players/$userId/rolls"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val rollRef = db.collection("players").document(uid).collection("rolls").document()
            val payload = mapOf(
                "fruitId" to rolledFruit.id.take(40),
                "rarity" to rolledFruit.rarity.name,
                "costBeli" to costBeli.coerceIn(0L, 10_000_000L),
                "createdAt" to FieldValue.serverTimestamp()
            )
            rollRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
