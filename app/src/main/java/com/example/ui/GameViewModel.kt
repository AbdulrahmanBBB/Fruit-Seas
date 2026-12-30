package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CombatExtras
import com.example.data.LocalCombatExtras
import com.example.data.LocalGuestStorage
import com.example.data.PlayerRepository
import com.example.game.Faction
import com.example.game.FightingStyleDef
import com.example.game.FruitDef
import com.example.game.FruitRollRecord
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.game.GameWorldSnapshot
import com.example.game.MAX_PLAYER_LEVEL
import com.example.game.PlayerProfile
import com.example.game.PlayerRace
import com.example.game.SECOND_SEA_UNLOCK_LEVEL
import com.example.game.SwordDef
import com.example.game.THIRD_SEA_UNLOCK_LEVEL
import com.example.game.UiState
import com.example.game.WeaponSlot
import com.example.game.WorldRewardEvent
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class GameTab(val label: String) {
    WORLD("World"),
    FRUITS("Fruits"),
    INVENTORY("Inventory"),
    STATS("Stats"),
    ISLANDS("Islands"),
    PROFILE("Profile")
}

class GameViewModel(
    private val repository: PlayerRepository?,
    private val guestStorage: LocalGuestStorage?,
    private val combatExtras: LocalCombatExtras? = null,
    private val currentUserId: String,
    private val defaultDisplayName: String,
    val isGuestMode: Boolean = false,
    private val seedProfile: PlayerProfile? = null,
    private val onSeedConsumed: () -> Unit = {}
) : ViewModel() {

    private var lastSavedExtras = CombatExtras()
    private var lastPersistedProfile: PlayerProfile? = null

    private var engine = GameEngine("starter_isle")
    private var initializedIsland = false
    private var saveDebounceJob: Job? = null
    private var profileReady = false

    private val _profile = MutableStateFlow(PlayerProfile(userId = currentUserId, displayName = defaultDisplayName))
    val profile: StateFlow<PlayerProfile> = _profile.asStateFlow()

    private val _loadState = MutableStateFlow<UiState<PlayerProfile>>(UiState.Loading)
    val loadState: StateFlow<UiState<PlayerProfile>> = _loadState.asStateFlow()

    private val _worldSnapshot = MutableStateFlow(engine.snapshot)
    val worldSnapshot: StateFlow<GameWorldSnapshot> = _worldSnapshot.asStateFlow()

    private val _activeTab = MutableStateFlow(GameTab.WORLD)
    val activeTab: StateFlow<GameTab> = _activeTab.asStateFlow()

    private val _lastRolledFruit = MutableStateFlow<FruitDef?>(null)
    val lastRolledFruit: StateFlow<FruitDef?> = _lastRolledFruit.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError.asStateFlow()

    private val _isRolling = MutableStateFlow(false)
    val isRolling: StateFlow<Boolean> = _isRolling.asStateFlow()

    private val _cameraYaw = MutableStateFlow(0f)
    val cameraYaw: StateFlow<Float> = _cameraYaw.asStateFlow()

    private val _cameraPitch = MutableStateFlow(0.50f)
    val cameraPitch: StateFlow<Float> = _cameraPitch.asStateFlow()

    private val _ownedStyleIds = MutableStateFlow(setOf("combat"))
    val ownedStyleIds: StateFlow<Set<String>> = _ownedStyleIds.asStateFlow()

    private val fruitMasteryXp = mutableMapOf<String, Int>()
    private val swordMasteryXp = mutableMapOf<String, Int>()
    private val gunMasteryXp = mutableMapOf<String, Int>()

    private val _guestRolls = MutableStateFlow<UiState<List<FruitRollRecord>>>(
        UiState.Success(guestStorage?.loadRolls().orEmpty())
    )

    val rollHistory: StateFlow<UiState<List<FruitRollRecord>>> =
        if (isGuestMode || repository == null) {
            _guestRolls.asStateFlow()
        } else {
            repository.observeRollHistory(currentUserId)
                .map<List<FruitRollRecord>, UiState<List<FruitRollRecord>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Failed observing roll history", root)
                    emit(UiState.Error(root.message ?: "Could not load roll history"))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = UiState.Loading
                )
        }

    init {
        if (isGuestMode || repository == null) {
            combatExtras?.load()?.let { saved ->
                lastSavedExtras = saved
                _ownedStyleIds.value = saved.ownedStyleIds + "combat"
                engine.applyCombatExtras(
                    fragments = saved.fragments,
                    shards = saved.shards,
                    auraStage = saved.auraStage,
                    auraXp = saved.auraXp,
                    instinctXp = saved.instinctXp,
                    race = saved.race,
                    awakenedFruitIds = saved.awakenedFruitIds,
                    fruitShardUpgrades = saved.fruitShardUpgrades,
                    venomForm = saved.venomForm,
                    equippedGunId = saved.equippedGunId,
                    ownedGunIds = saved.ownedGunIds,
                    gunMastery = saved.gunMastery
                )
                _worldSnapshot.value = engine.snapshot
            }
        }
        observeUserProfile()
        viewModelScope.launch {
            while (true) {
                delay(10_000L)
                if (profileReady) {
                    syncCombatExtras()
                    persistProfile(_profile.value)
                }
            }
        }
    }

    private fun applyProfileCombatExtras(p: PlayerProfile) {
        val extras = CombatExtras(
            fragments = p.fragments,
            shards = p.shards,
            auraStage = p.auraStage.toInt().coerceIn(0, 5),
            auraXp = p.auraXp.toInt().coerceAtLeast(0),
            instinctXp = p.instinctXp.toInt().coerceAtLeast(0),
            race = PlayerRace.fromRaw(p.race),
            awakenedFruitIds = p.awakenedFruitIds.toSet(),
            fruitShardUpgrades = p.fruitShardUpgrades.mapValues { it.value.toInt() },
            venomForm = p.venomForm.toInt().coerceIn(0, 1),
            equippedGunId = p.equippedGunId.ifBlank { "flintlock" },
            ownedGunIds = (p.ownedGunIds + "flintlock").toSet(),
            gunMastery = p.gunMastery.mapValues { it.value.toInt() }.ifEmpty { mapOf("flintlock" to 1) },
            ownedStyleIds = (p.ownedStyleIds + "combat" + p.activeFightingStyle.ifBlank { "combat" }).toSet()
        )
        lastSavedExtras = extras
        _ownedStyleIds.value = extras.ownedStyleIds
        engine.applyCombatExtras(
            fragments = extras.fragments,
            shards = extras.shards,
            auraStage = extras.auraStage,
            auraXp = extras.auraXp,
            instinctXp = extras.instinctXp,
            race = extras.race,
            awakenedFruitIds = extras.awakenedFruitIds,
            fruitShardUpgrades = extras.fruitShardUpgrades,
            venomForm = extras.venomForm,
            equippedGunId = extras.equippedGunId,
            ownedGunIds = extras.ownedGunIds,
            gunMastery = extras.gunMastery
        )
        combatExtras?.save(extras)
    }

    private fun observeUserProfile() {
        if (isGuestMode || repository == null) {
            val loaded = guestStorage?.loadProfile(defaultDisplayName)
                ?: PlayerProfile(userId = currentUserId, displayName = defaultDisplayName)
            profileReady = true
            _profile.value = loaded
            lastPersistedProfile = loaded
            if (!initializedIsland) {
                initializedIsland = true
                engine.teleportToIsland(loaded.currentIslandId)
                engine.syncVitalsToProfile(loaded)
                _worldSnapshot.value = engine.snapshot
            }
            _loadState.value = UiState.Success(loaded)
            return
        }
        viewModelScope.launch {
            repository.observeProfile(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val root = firestoreError ?: error
                    Log.w(TAG, "Error observing profile", root)
                    _loadState.value = UiState.Error(root.message ?: "Unable to connect to cloud save")
                }
                .collect { remote ->
                    if (remote == null) {
                        if (!profileReady) {
                            val result = repository.createInitialProfile(
                                userId = currentUserId,
                                displayName = defaultDisplayName,
                                seedProfile = seedProfile
                            )
                            result.onSuccess { created ->
                                onSeedConsumed()
                                profileReady = true
                                _profile.value = created
                                lastPersistedProfile = created
                                applyProfileCombatExtras(created)
                                if (!initializedIsland) {
                                    initializedIsland = true
                                    engine.teleportToIsland(created.currentIslandId)
                                    engine.syncVitalsToProfile(created)
                                    _worldSnapshot.value = engine.snapshot
                                }
                                _loadState.value = UiState.Success(created)
                            }.onFailure { err ->
                                _loadState.value = UiState.Error(err.message ?: "Failed creating save profile")
                            }
                        }
                    } else {
                        if (!profileReady) {
                            onSeedConsumed()
                            profileReady = true
                            _profile.value = remote
                            lastPersistedProfile = remote
                            applyProfileCombatExtras(remote)
                            if (!initializedIsland) {
                                initializedIsland = true
                                engine.teleportToIsland(remote.currentIslandId)
                                engine.syncVitalsToProfile(remote)
                                _worldSnapshot.value = engine.snapshot
                            }
                        }
                        _loadState.value = UiState.Success(_profile.value)
                    }
                }
        }
    }

    fun selectTab(tab: GameTab) {
        _activeTab.value = tab
    }

    fun dismissRolledFruit() {
        _lastRolledFruit.value = null
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun clearSaveError() {
        _saveError.value = null
    }

    fun retryLoad() {
        _loadState.value = UiState.Loading
        profileReady = false
        observeUserProfile()
    }

    fun orbitCamera(deltaYaw: Float, deltaPitch: Float) {
        _cameraYaw.value = _cameraYaw.value + deltaYaw
        _cameraPitch.value = (_cameraPitch.value + deltaPitch).coerceIn(0.24f, 1.15f)
    }

    fun setJoystick(x: Float, y: Float) {
        // Transform screen joystick input into camera-relative world XZ steering
        val yaw = _cameraYaw.value
        val c = kotlin.math.cos(yaw)
        val s = kotlin.math.sin(yaw)
        val worldX = x * c + y * s
        val worldY = -x * s + y * c
        engine.setJoystick(worldX, worldY)
    }

    fun selectWeaponSlot(slot: WeaponSlot) {
        engine.selectSlot(slot)
        _worldSnapshot.value = engine.snapshot
    }

    fun toggleBoat() {
        engine.toggleBoat()
        _worldSnapshot.value = engine.snapshot
    }

    fun triggerDash() {
        engine.triggerDash()
        _worldSnapshot.value = engine.snapshot
    }

    fun triggerAirJump() {
        engine.triggerAirJump()
        _worldSnapshot.value = engine.snapshot
    }

    fun toggleAura() {
        engine.toggleAura()
        _worldSnapshot.value = engine.snapshot
    }

    fun toggleInstinct() {
        engine.toggleInstinct()
        _worldSnapshot.value = engine.snapshot
    }

    fun toggleRadar() {
        engine.toggleRadar()
        _worldSnapshot.value = engine.snapshot
    }

    fun triggerFlashStep() {
        engine.triggerFlashStep()
        _worldSnapshot.value = engine.snapshot
    }

    fun triggerRaceV3() {
        val rewards = engine.triggerRaceV3(_profile.value)
        if (rewards.isNotEmpty()) applyRewards(rewards)
        _worldSnapshot.value = engine.snapshot
    }

    fun selectRace(race: PlayerRace) {
        engine.setRace(race)
        _worldSnapshot.value = engine.snapshot
        syncCombatExtras()
        saveNow(_profile.value)
        _statusBanner.value = "Race: ${race.label} (${race.passiveHint})"
    }

    fun setGraphicsQuality(quality: Int) {
        val q = quality.coerceIn(1, 10).toLong()
        _profile.value = _profile.value.copy(graphicsQuality = q)
        syncCombatExtras()
        saveNow(_profile.value)
        _statusBanner.value = "Graphics Quality: $q/10 ${if (q <= 3) "(Pixel Block Mode)" else if (q >= 8) "(Anime Style)" else ""}"
    }

    fun awakenEquippedFruit() {
        val fruitId = _profile.value.equippedFruitId
        if (engine.awakenFruit(fruitId)) {
            _worldSnapshot.value = engine.snapshot
            syncCombatExtras()
            saveNow(_profile.value)
            val name = GameCatalog.fruitById(fruitId)?.name ?: fruitId
            _statusBanner.value = "Awakened $name! (1.35× DMG)"
        } else {
            _statusBanner.value = engine.snapshot.questBannerMessage ?: "Cannot awaken fruit"
        }
    }

    fun startRaid() {
        if (engine.startRaid(_profile.value)) {
            _worldSnapshot.value = engine.snapshot
            syncCombatExtras()
            _activeTab.value = GameTab.WORLD
            _statusBanner.value = "Raid Wave 1/5 Started!"
        } else {
            _statusBanner.value = engine.snapshot.questBannerMessage ?: "Cannot start Raid"
        }
    }

    fun upgradeEquippedFruitShard() {
        val fruitId = _profile.value.equippedFruitId
        if (engine.upgradeFruitShard(fruitId)) {
            _worldSnapshot.value = engine.snapshot
            syncCombatExtras()
            saveNow(_profile.value)
            val tier = engine.snapshot.fruitShardUpgrades[fruitId] ?: 1
            val name = GameCatalog.fruitById(fruitId)?.name ?: fruitId
            _statusBanner.value = "$name upgraded to Shard +$tier (+${tier * 15}% DMG)"
        } else {
            _statusBanner.value = engine.snapshot.questBannerMessage ?: "Need 3 Shards"
        }
    }

    fun cycleVenomForm() {
        if (engine.cycleVenomForm(_profile.value.equippedFruitId)) {
            _worldSnapshot.value = engine.snapshot
            syncCombatExtras()
            saveNow(_profile.value)
        } else {
            _statusBanner.value = engine.snapshot.questBannerMessage ?: "Equip Venom first"
        }
    }

    fun snapshotWithExtras(): PlayerProfile = _profile.value.let { p ->
        val s = engine.snapshot
        p.copy(
            fragments = s.fragments,
            shards = s.shards,
            auraStage = s.auraStage.toLong(),
            auraXp = s.auraXp.toLong(),
            instinctXp = s.instinctXp.toLong(),
            race = s.activeRace.name,
            awakenedFruitIds = s.awakenedFruitIds.toList(),
            fruitShardUpgrades = s.fruitShardUpgrades.mapValues { it.value.toLong() },
            venomForm = s.venomForm.toLong(),
            equippedGunId = s.equippedGunId,
            ownedGunIds = s.ownedGunIds.toList(),
            gunMastery = s.gunMastery.mapValues { it.value.toLong() },
            ownedStyleIds = (_ownedStyleIds.value + p.activeFightingStyle).toList()
        )
    }

    private fun syncCombatExtras() {
        if (!profileReady) return
        val s = engine.snapshot
        val styles = _ownedStyleIds.value + _profile.value.activeFightingStyle
        val current = CombatExtras(
            fragments = s.fragments,
            shards = s.shards,
            auraStage = s.auraStage,
            auraXp = s.auraXp,
            instinctXp = s.instinctXp,
            race = s.activeRace,
            awakenedFruitIds = s.awakenedFruitIds,
            fruitShardUpgrades = s.fruitShardUpgrades,
            venomForm = s.venomForm,
            equippedGunId = s.equippedGunId,
            ownedGunIds = s.ownedGunIds,
            gunMastery = s.gunMastery,
            ownedStyleIds = styles
        )
        if (current != lastSavedExtras) {
            lastSavedExtras = current
            combatExtras?.save(current)
            _profile.value = _profile.value.copy(
                fragments = current.fragments,
                shards = current.shards,
                auraStage = current.auraStage.toLong(),
                auraXp = current.auraXp.toLong(),
                instinctXp = current.instinctXp.toLong(),
                race = current.race.name,
                awakenedFruitIds = current.awakenedFruitIds.toList(),
                fruitShardUpgrades = current.fruitShardUpgrades.mapValues { it.value.toLong() },
                venomForm = current.venomForm.toLong(),
                equippedGunId = current.equippedGunId,
                ownedGunIds = current.ownedGunIds.toList(),
                gunMastery = current.gunMastery.mapValues { it.value.toLong() },
                ownedStyleIds = current.ownedStyleIds.toList()
            )
            scheduleSave()
        }
    }

    fun triggerM1() {
        val rewards = engine.triggerM1(_profile.value)
        if (rewards.isNotEmpty()) applyRewards(rewards)
        _worldSnapshot.value = engine.snapshot
        syncCombatExtras()
    }

    fun triggerM2() {
        val rewards = engine.triggerM2(_profile.value)
        if (rewards.isNotEmpty()) applyRewards(rewards)
        _worldSnapshot.value = engine.snapshot
        syncCombatExtras()
    }

    fun triggerSkill(skillKey: String) {
        val rewards = engine.triggerSkill(skillKey, _profile.value)
        if (rewards.isNotEmpty()) applyRewards(rewards)
        _worldSnapshot.value = engine.snapshot
        syncCombatExtras()
    }

    fun tickFrame(dt: Float) {
        if (!profileReady || _activeTab.value != GameTab.WORLD) return
        val rewards = engine.step(dt, _profile.value)
        if (rewards.isNotEmpty()) applyRewards(rewards)
        _worldSnapshot.value = engine.snapshot
        syncCombatExtras()
    }

    private fun applyRewards(events: List<WorldRewardEvent>) {
        var p = _profile.value
        var immediateSave = false

        for (ev in events) {
            if (ev.islandChangedTo != null) {
                p = p.copy(currentIslandId = ev.islandChangedTo)
                immediateSave = true
            }
            if (ev.beliGain > 0L) {
                p = p.copy(beli = (p.beli + ev.beliGain).coerceAtMost(999_999_999L))
            }
            if (ev.bountyGain > 0L) {
                p = p.copy(bounty = (p.bounty + ev.bountyGain).coerceAtMost(999_999_999L))
            }
            if (ev.xpGain > 0L) {
                var xp = (p.xp + ev.xpGain).coerceAtMost(99_999_999L)
                var lvl = p.level
                var sp = p.statPoints
                while (xp >= p.copy(level = lvl).xpForNextLevel && lvl < MAX_PLAYER_LEVEL) {
                    xp -= p.copy(level = lvl).xpForNextLevel
                    lvl++
                    sp += 3L
                    immediateSave = true
                    if (lvl == SECOND_SEA_UNLOCK_LEVEL) {
                        engine.showBanner("LV 700! Talk to the Sea Captain for 2nd Sea!")
                    } else {
                        engine.showBanner("LEVEL UP! Now LV $lvl (+3 Stat Points)")
                    }
                }
                if (lvl >= MAX_PLAYER_LEVEL) xp = 0L
                p = p.copy(level = lvl, xp = xp, statPoints = sp)
            }
            if (ev.masteryFruitId != null && ev.masteryFruitId.isNotEmpty() && ev.masteryGain > 0L) {
                val id = ev.masteryFruitId
                var cur = (p.fruitMastery[id] ?: 1L).toInt().coerceAtLeast(1)
                var mXp = (fruitMasteryXp[id] ?: 0) + ev.masteryGain.toInt()
                var gained = 0
                while (cur < 600 && mXp >= com.example.game.masteryXpRequired(cur)) {
                    mXp -= com.example.game.masteryXpRequired(cur)
                    cur++
                    gained++
                }
                fruitMasteryXp[id] = if (cur >= 600) 0 else mXp
                if (gained > 0) {
                    val nextMap = p.fruitMastery.toMutableMap()
                    nextMap[id] = cur.toLong().coerceAtMost(600L)
                    p = p.copy(fruitMastery = nextMap)
                    engine.showBanner("Fruit Mastery +$gained! (Now $cur)")
                }
            }
            if (ev.masterySwordId != null && ev.masterySwordId.isNotEmpty() && ev.masteryGain > 0L) {
                val id = ev.masterySwordId
                var cur = (p.swordMastery[id] ?: 1L).toInt().coerceAtLeast(1)
                var mXp = (swordMasteryXp[id] ?: 0) + ev.masteryGain.toInt()
                var gained = 0
                while (cur < 600 && mXp >= com.example.game.masteryXpRequired(cur)) {
                    mXp -= com.example.game.masteryXpRequired(cur)
                    cur++
                    gained++
                }
                swordMasteryXp[id] = if (cur >= 600) 0 else mXp
                if (gained > 0) {
                    val nextMap = p.swordMastery.toMutableMap()
                    nextMap[id] = cur.toLong().coerceAtMost(600L)
                    p = p.copy(swordMastery = nextMap)
                    engine.showBanner("Sword Mastery +$gained! (Now $cur)")
                }
            }
            if (ev.masteryGunId != null && ev.masteryGunId.isNotEmpty() && ev.masteryGain > 0L) {
                val id = ev.masteryGunId
                val cur = (engine.snapshot.gunMastery[id] ?: 1).coerceAtLeast(1)
                var mXp = (gunMasteryXp[id] ?: 0) + ev.masteryGain.toInt()
                var gained = 0
                var lvl = cur
                while (lvl < 600 && mXp >= com.example.game.masteryXpRequired(lvl)) {
                    mXp -= com.example.game.masteryXpRequired(lvl)
                    lvl++
                    gained++
                }
                gunMasteryXp[id] = if (lvl >= 600) 0 else mXp
                if (gained > 0) {
                    engine.addGunMastery(id, gained)
                    engine.showBanner("Gun Mastery +$gained! (Now $lvl)")
                }
            }
            if (ev.killedName != null) {
                if (ev.isBoss) {
                    val sea = GameCatalog.islandById(ev.killedIslandId ?: "starter_isle").sea
                    val fGain = when (sea) { 3 -> 600L; 2 -> 350L; else -> 150L }
                    val sGain = when (sea) { 3 -> 4L; 2 -> 2L; else -> 1L }
                    engine.addFragments(fGain)
                    engine.addShards(sGain)
                } else if (ev.shardGain > 0L) {
                    engine.addShards(ev.shardGain)
                }
                p = p.copy(
                    enemiesDefeated = (p.enemiesDefeated + 1L).coerceAtMost(1_000_000L),
                    bossesDefeated = if (ev.isBoss) (p.bossesDefeated + 1L).coerceAtMost(100_000L) else p.bossesDefeated
                )
                val quest = GameCatalog.questById(p.activeQuestId)
                val questIslandSea = quest?.let { GameCatalog.islandById(it.islandId).sea } ?: 1
                val matchesQuest = quest != null && (
                    quest.targetName == ev.killedName ||
                        (!quest.isBossQuest && !ev.isBoss && questIslandSea == 1 && quest.islandId == ev.killedIslandId)
                    )
                if (matchesQuest) {
                    val nextProg = p.activeQuestProgress + 1L
                    if (nextProg >= quest.requiredKills) {
                        var xp = (p.xp + quest.rewardXp).coerceAtMost(99_999_999L)
                        var lvl = p.level
                        var sp = p.statPoints
                        while (xp >= p.copy(level = lvl).xpForNextLevel && lvl < MAX_PLAYER_LEVEL) {
                            xp -= p.copy(level = lvl).xpForNextLevel
                            lvl++
                            sp += 3L
                        }
                        if (lvl >= MAX_PLAYER_LEVEL) xp = 0L
                        p = p.copy(
                            level = lvl,
                            xp = xp,
                            statPoints = sp,
                            beli = (p.beli + quest.rewardBeli).coerceAtMost(999_999_999L),
                            bounty = (p.bounty + quest.rewardBounty).coerceAtMost(999_999_999L),
                            activeQuestId = "",
                            activeQuestProgress = 0L
                        )
                        engine.showBanner("QUEST COMPLETE! +${quest.rewardBeli} Beli  +${quest.rewardXp} XP")
                        _statusBanner.value = "Quest Complete! +${quest.rewardBeli} Beli"
                        immediateSave = true
                    } else {
                        p = p.copy(activeQuestProgress = nextProg)
                    }
                }
            }
        }

        _profile.value = p
        if (immediateSave) {
            saveNow(p)
        } else {
            scheduleSave()
        }
    }

    private fun scheduleSave() {
        if (saveDebounceJob?.isActive == true) return
        saveDebounceJob = viewModelScope.launch {
            delay(2500L)
            persistProfile(_profile.value)
        }
    }

    private fun saveNow(profile: PlayerProfile) {
        saveDebounceJob?.cancel()
        viewModelScope.launch {
            persistProfile(profile)
        }
    }

    fun flushSaveSync() {
        if (!profileReady) return
        saveDebounceJob?.cancel()
        syncCombatExtras()
        val current = _profile.value
        if (isGuestMode || repository == null) {
            guestStorage?.saveProfile(current)
            lastPersistedProfile = current
        } else {
            saveNow(current)
        }
    }

    private suspend fun persistProfile(profile: PlayerProfile) {
        if (!profileReady) return
        if (profile == lastPersistedProfile) return
        if (isGuestMode || repository == null) {
            guestStorage?.saveProfile(profile)
            lastPersistedProfile = profile
            return
        }
        repository.updateProgress(currentUserId, profile).onSuccess {
            lastPersistedProfile = profile
        }.onFailure { err ->
            _saveError.value = "Cloud save delayed: ${err.localizedMessage ?: "check connection"}"
        }
    }

    fun acceptQuest(questId: String) {
        val quest = GameCatalog.questById(questId) ?: return
        val updated = _profile.value.copy(activeQuestId = quest.id, activeQuestProgress = 0L)
        _profile.value = updated
        engine.showBanner("Quest: ${quest.title} (0/${quest.requiredKills})")
        _statusBanner.value = "Quest Accepted: ${quest.title}"
        saveNow(updated)
    }

    fun abandonQuest() {
        val updated = _profile.value.copy(activeQuestId = "", activeQuestProgress = 0L)
        _profile.value = updated
        saveNow(updated)
    }

    fun sailToIsland(islandId: String) {
        val island = GameCatalog.islandById(islandId)
        if (island.sea == 2 && _profile.value.level < SECOND_SEA_UNLOCK_LEVEL) {
            _statusBanner.value = "Reach Lv. $SECOND_SEA_UNLOCK_LEVEL to unlock Second Sea!"
            engine.showBanner("Need Lv. $SECOND_SEA_UNLOCK_LEVEL for Second Sea!")
            return
        }
        if (island.sea == 3 && _profile.value.level < THIRD_SEA_UNLOCK_LEVEL) {
            _statusBanner.value = "Reach Lv. $THIRD_SEA_UNLOCK_LEVEL to unlock Third Sea!"
            engine.showBanner("Need Lv. $THIRD_SEA_UNLOCK_LEVEL for Third Sea!")
            return
        }
        val updated = _profile.value.copy(currentIslandId = island.id)
        _profile.value = updated
        engine.teleportToIsland(island.id)
        _worldSnapshot.value = engine.snapshot
        _activeTab.value = GameTab.WORLD
        saveNow(updated)
    }

    fun travelToSecondSea() {
        if (_profile.value.level < SECOND_SEA_UNLOCK_LEVEL) {
            _statusBanner.value = "Captain: Come back at Lv. $SECOND_SEA_UNLOCK_LEVEL for Second Sea!"
            engine.showBanner("Need Lv. $SECOND_SEA_UNLOCK_LEVEL for Second Sea!")
            return
        }
        sailToIsland("s2_i1")
        engine.showBanner("WELCOME TO THE SECOND SEA!")
    }

    fun travelToThirdSea() {
        if (_profile.value.level < THIRD_SEA_UNLOCK_LEVEL) {
            _statusBanner.value = "Captain: Come back at Lv. $THIRD_SEA_UNLOCK_LEVEL for Third Sea!"
            engine.showBanner("Need Lv. $THIRD_SEA_UNLOCK_LEVEL for Third Sea!")
            return
        }
        sailToIsland("s3_i1")
        engine.showBanner("WELCOME TO THE THIRD SEA (REWORKED)!")
    }

    fun travelToFirstSea() {
        sailToIsland("starter_isle")
        engine.showBanner("Returned to First Sea!")
    }

    fun rollSeaFruit() {
        if (_isRolling.value) return
        val p = _profile.value
        val cost = GameCatalog.fruitRollCost(p.level)
        if (p.beli < cost) {
            _statusBanner.value = "Need $cost Beli to roll a Sea Fruit!"
            return
        }
        _isRolling.value = true
        viewModelScope.launch {
            delay(650L)
            val rolled = GameCatalog.rollRandomFruit()
            val owned = (_profile.value.ownedFruitIds + rolled.id).distinct().take(50)
            val masteryMap = _profile.value.fruitMastery.toMutableMap()
            if (rolled.id !in masteryMap) masteryMap[rolled.id] = 1L
            val updated = _profile.value.copy(
                beli = (_profile.value.beli - cost).coerceAtLeast(0L),
                ownedFruitIds = owned,
                fruitMastery = masteryMap
            )
            _profile.value = updated
            _lastRolledFruit.value = rolled
            _isRolling.value = false
            if (isGuestMode || repository == null) {
                guestStorage?.saveProfile(updated)
                val updatedRolls = guestStorage?.appendRoll(rolled, cost).orEmpty()
                _guestRolls.value = UiState.Success(updatedRolls)
            } else {
                repository.updateProgress(currentUserId, updated)
                repository.recordFruitRoll(currentUserId, rolled, cost)
            }
        }
    }

    fun equipFruit(fruitId: String) {
        if (fruitId !in _profile.value.ownedFruitIds) return
        val masteryMap = _profile.value.fruitMastery.toMutableMap()
        if (fruitId !in masteryMap) masteryMap[fruitId] = 1L
        val updated = _profile.value.copy(equippedFruitId = fruitId, fruitMastery = masteryMap)
        _profile.value = updated
        engine.resetTransformation()
        engine.selectSlot(WeaponSlot.FRUIT)
        _worldSnapshot.value = engine.snapshot
        GameCatalog.fruitById(fruitId)?.let { _statusBanner.value = "Ate ${it.name} Fruit!" }
        saveNow(updated)
    }

    fun unlockOrEquipFruit(fruit: FruitDef) {
        val p = _profile.value
        if (fruit.id in p.ownedFruitIds) {
            equipFruit(fruit.id)
            return
        }
        val cost = GameCatalog.fruitUnlockCost(fruit)
        if (p.beli < cost) {
            _statusBanner.value = "Need $cost Beli to unlock ${fruit.name}!"
            return
        }
        val owned = (p.ownedFruitIds + fruit.id).distinct().take(50)
        val mastery = p.fruitMastery.toMutableMap()
        if (fruit.id !in mastery) mastery[fruit.id] = 1L
        val updated = p.copy(
            beli = p.beli - cost,
            ownedFruitIds = owned,
            equippedFruitId = fruit.id,
            fruitMastery = mastery
        )
        _profile.value = updated
        engine.resetTransformation()
        engine.selectSlot(WeaponSlot.FRUIT)
        _worldSnapshot.value = engine.snapshot
        _statusBanner.value = "Bought & Ate ${fruit.name} Fruit!"
        saveNow(updated)
    }

    fun buyOrEquipSword(sword: SwordDef) {
        val p = _profile.value
        if (sword.id in p.ownedSwordIds) {
            val updated = p.copy(equippedSwordId = sword.id)
            _profile.value = updated
            engine.selectSlot(WeaponSlot.SWORD)
            _worldSnapshot.value = engine.snapshot
            _statusBanner.value = "Equipped ${sword.name}"
            saveNow(updated)
        } else {
            if (p.beli < sword.priceBeli) {
                _statusBanner.value = "Need ${sword.priceBeli} Beli for ${sword.name}"
                return
            }
            val owned = (p.ownedSwordIds + sword.id).distinct().take(20)
            val mastery = p.swordMastery.toMutableMap()
            mastery[sword.id] = 1L
            val updated = p.copy(
                beli = p.beli - sword.priceBeli,
                ownedSwordIds = owned,
                equippedSwordId = sword.id,
                swordMastery = mastery
            )
            _profile.value = updated
            engine.selectSlot(WeaponSlot.SWORD)
            _worldSnapshot.value = engine.snapshot
            _statusBanner.value = "Purchased & Equipped ${sword.name}!"
            saveNow(updated)
        }
    }

    fun buyOrEquipGun(gun: com.example.game.GunDef) {
        val p = _profile.value
        val s = engine.snapshot
        if (gun.id in s.ownedGunIds || gun.priceBeli == 0) {
            engine.setEquippedGun(gun.id, unlock = true)
            _worldSnapshot.value = engine.snapshot
            syncCombatExtras()
            _statusBanner.value = "Equipped Gun: ${gun.name}"
        } else {
            if (p.beli < gun.priceBeli) {
                _statusBanner.value = "Need ${gun.priceBeli} Beli for ${gun.name}"
                return
            }
            val updated = p.copy(beli = p.beli - gun.priceBeli)
            _profile.value = updated
            engine.setEquippedGun(gun.id, unlock = true)
            _worldSnapshot.value = engine.snapshot
            syncCombatExtras()
            _statusBanner.value = "Purchased & Equipped ${gun.name}!"
            saveNow(updated)
        }
    }

    fun buyOrEquipStyle(style: FightingStyleDef) {
        val p = _profile.value
        val owned = style.id in _ownedStyleIds.value || style.id == "combat" || style.priceBeli == 0
        if (p.activeFightingStyle == style.id) {
            engine.selectSlot(WeaponSlot.MELEE)
            _worldSnapshot.value = engine.snapshot
            _statusBanner.value = "Active Style: ${style.name}"
            return
        }
        if (!owned && p.beli < style.priceBeli) {
            _statusBanner.value = "Need ${style.priceBeli} Beli to learn ${style.name}"
            return
        }
        val deduct = if (owned) 0L else style.priceBeli.toLong()
        _ownedStyleIds.value = _ownedStyleIds.value + style.id
        val updated = p.copy(
            beli = (p.beli - deduct).coerceAtLeast(0L),
            activeFightingStyle = style.id
        )
        _profile.value = updated
        engine.selectSlot(WeaponSlot.MELEE)
        _worldSnapshot.value = engine.snapshot
        syncCombatExtras()
        _statusBanner.value = "Active Style: ${style.name}"
        saveNow(updated)
    }

    fun equipOwnedSword(swordId: String) {
        val p = _profile.value
        val sword = GameCatalog.swordById(swordId)
        if (sword.id !in p.ownedSwordIds && sword.id != "cutlass") return
        val updated = p.copy(equippedSwordId = sword.id)
        _profile.value = updated
        engine.selectSlot(WeaponSlot.SWORD)
        _worldSnapshot.value = engine.snapshot
        _statusBanner.value = "Equipped ${sword.name}"
        saveNow(updated)
    }

    fun equipOwnedGun(gunId: String) {
        val s = engine.snapshot
        val gun = GameCatalog.gunById(gunId)
        if (gun.id !in s.ownedGunIds && gun.id != "flintlock") return
        engine.setEquippedGun(gun.id, unlock = false)
        engine.selectSlot(WeaponSlot.GUN)
        _worldSnapshot.value = engine.snapshot
        syncCombatExtras()
        _statusBanner.value = "Equipped Gun: ${gun.name}"
    }

    fun equipOwnedStyle(styleId: String) {
        val p = _profile.value
        val style = GameCatalog.styleById(styleId)
        if (style.id !in _ownedStyleIds.value && style.id != "combat") return
        val updated = p.copy(activeFightingStyle = style.id)
        _profile.value = updated
        engine.selectSlot(WeaponSlot.MELEE)
        _worldSnapshot.value = engine.snapshot
        syncCombatExtras()
        _statusBanner.value = "Active Style: ${style.name}"
        saveNow(updated)
    }

    fun allocateStat(statKey: String, amount: Int) {
        val p = _profile.value
        val spend = amount.toLong().coerceAtMost(p.statPoints)
        if (spend <= 0L) return
        val updated = when (statKey) {
            "melee" -> p.copy(statPoints = p.statPoints - spend, meleeStat = (p.meleeStat + spend).coerceAtMost(MAX_PLAYER_LEVEL))
            "defense" -> p.copy(statPoints = p.statPoints - spend, defenseStat = (p.defenseStat + spend).coerceAtMost(MAX_PLAYER_LEVEL))
            "sword" -> p.copy(statPoints = p.statPoints - spend, swordStat = (p.swordStat + spend).coerceAtMost(MAX_PLAYER_LEVEL))
            "fruit" -> p.copy(statPoints = p.statPoints - spend, fruitStat = (p.fruitStat + spend).coerceAtMost(MAX_PLAYER_LEVEL))
            else -> p
        }
        _profile.value = updated
        saveNow(updated)
    }

    fun resetStats() {
        val p = _profile.value
        val cost = 2000L
        if (p.beli < cost) {
            _statusBanner.value = "Need $cost Beli to refund stats"
            return
        }
        val refund = (p.meleeStat - 1L) + (p.defenseStat - 1L) + (p.swordStat - 1L) + (p.fruitStat - 1L)
        if (refund <= 0L) {
            _statusBanner.value = "All stat points are already unspent"
            return
        }
        val updated = p.copy(
            beli = p.beli - cost,
            statPoints = p.statPoints + refund,
            meleeStat = 1L,
            defenseStat = 1L,
            swordStat = 1L,
            fruitStat = 1L
        )
        _profile.value = updated
        _statusBanner.value = "Stats Refunded (+$refund Points)"
        saveNow(updated)
    }

    fun switchFaction(faction: Faction) {
        val updated = _profile.value.copy(faction = faction.name)
        _profile.value = updated
        _statusBanner.value = "Joined the ${faction.label}s!"
        saveNow(updated)
    }

    fun updateDisplayName(name: String) {
        val clean = name.trim().take(40)
        if (clean.isBlank()) return
        val updated = _profile.value.copy(displayName = clean)
        _profile.value = updated
        _statusBanner.value = "Captain renamed to $clean"
        saveNow(updated)
    }

    fun activeSkills(): List<com.example.game.SkillDef> = engine.activeSkills(_profile.value)

    private companion object {
        const val TAG = "GameViewModel"
    }
}
