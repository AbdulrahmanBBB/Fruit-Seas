package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOut
import com.example.data.LocalAuthStorage
import com.example.data.LocalAuthUser
import com.example.data.LocalCombatExtras
import com.example.data.LocalGuestStorage
import com.example.data.PlayerRepository
import com.example.game.GameCatalog
import com.example.game.PlayerProfile
import com.example.game.UiState
import com.example.ui.AuthScreen
import com.example.ui.FruitsScreen
import com.example.ui.Game3DView
import com.example.ui.GameTab
import com.example.ui.GameViewModel
import com.example.ui.InventoryScreen
import com.example.ui.IslandsScreen
import com.example.ui.ProfileScreen
import com.example.ui.StatsScreen
import com.example.ui.WorldHudOverlay
import com.example.ui.theme.DarkInk
import com.example.ui.theme.FruitSeasTheme
import com.example.ui.theme.MistMuted
import com.example.ui.theme.MistWhite
import com.example.ui.theme.OceanAbyss
import com.example.ui.theme.OceanCard
import com.example.ui.theme.SeaTurquoise
import com.example.ui.theme.TreasureGold
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FruitSeasTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val localAuthStorage = remember(context) { LocalAuthStorage(context) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var localUser by remember { mutableStateOf<LocalAuthUser?>(localAuthStorage.currentSession()) }
    var isGuestMode by remember { mutableStateOf(false) }
    var pendingSeedProfile by remember { mutableStateOf<PlayerProfile?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isGuestMode = false
                localUser = null
                localAuthStorage.logout()
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    val activeLocalUser = localUser
    when {
        user != null -> {
            key(user.uid) {
                FruitSeasGameShell(
                    currentUserId = user.uid,
                    defaultDisplayName = user.displayName ?: "Captain",
                    isGuestMode = false,
                    seedProfile = pendingSeedProfile,
                    onSeedConsumed = { pendingSeedProfile = null },
                    onRequestServerLink = {},
                    onExitGuest = {}
                )
            }
        }
        activeLocalUser != null -> {
            key(activeLocalUser.userId) {
                FruitSeasGameShell(
                    currentUserId = activeLocalUser.userId,
                    defaultDisplayName = activeLocalUser.username,
                    isGuestMode = true,
                    seedProfile = null,
                    onSeedConsumed = {},
                    onRequestServerLink = { seed -> pendingSeedProfile = seed },
                    onExitGuest = {
                        localAuthStorage.logout()
                        localUser = null
                        isGuestMode = false
                    }
                )
            }
        }
        isGuestMode -> {
            key("guest_local") {
                FruitSeasGameShell(
                    currentUserId = "guest_local",
                    defaultDisplayName = "Guest Captain",
                    isGuestMode = true,
                    seedProfile = null,
                    onSeedConsumed = {},
                    onRequestServerLink = { seed -> pendingSeedProfile = seed },
                    onExitGuest = { isGuestMode = false }
                )
            }
        }
        else -> {
            AuthScreen(
                onAuthSuccess = {
                    pendingSeedProfile = null
                    isGuestMode = false
                    localUser = null
                    currentUser = Firebase.auth.currentUser
                },
                onLocalAuthSuccess = { authenticated ->
                    pendingSeedProfile = null
                    isGuestMode = false
                    localUser = authenticated
                },
                onPlayAsGuest = {
                    pendingSeedProfile = null
                    isGuestMode = true
                }
            )
        }
    }
}

@Composable
fun FruitSeasGameShell(
    currentUserId: String,
    defaultDisplayName: String,
    isGuestMode: Boolean,
    seedProfile: PlayerProfile? = null,
    onSeedConsumed: () -> Unit = {},
    onRequestServerLink: (PlayerProfile) -> Unit = {},
    onExitGuest: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GameViewModel = viewModel(
        key = "${if (isGuestMode) "guest" else "auth"}_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val extras = LocalCombatExtras(app, currentUserId)
                if (isGuestMode) {
                    GameViewModel(
                        repository = null,
                        guestStorage = LocalGuestStorage(app, accountId = currentUserId),
                        combatExtras = extras,
                        currentUserId = currentUserId,
                        defaultDisplayName = defaultDisplayName,
                        isGuestMode = true
                    )
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    GameViewModel(
                        repository = PlayerRepository(db),
                        guestStorage = null,
                        combatExtras = extras,
                        currentUserId = currentUserId,
                        defaultDisplayName = defaultDisplayName,
                        isGuestMode = false,
                        seedProfile = seedProfile,
                        onSeedConsumed = onSeedConsumed
                    )
                }
            }
        }
    )

    val loadState by viewModel.loadState.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val snapshot by viewModel.worldSnapshot.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val rollHistoryState by viewModel.rollHistory.collectAsStateWithLifecycle()
    val lastRolledFruit by viewModel.lastRolledFruit.collectAsStateWithLifecycle()
    val isRolling by viewModel.isRolling.collectAsStateWithLifecycle()
    val ownedStyleIds by viewModel.ownedStyleIds.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val saveError by viewModel.saveError.collectAsStateWithLifecycle()
    val cameraYaw by viewModel.cameraYaw.collectAsStateWithLifecycle()
    val cameraPitch by viewModel.cameraPitch.collectAsStateWithLifecycle()

    // Back handler returns secondary tabs to the live World view
    BackHandler(enabled = activeTab != GameTab.WORLD) {
        viewModel.selectTab(GameTab.WORLD)
    }

    // Smooth 30 FPS real-time simulation loop (keeps CPU cool & lag-free on older phones)
    LaunchedEffect(activeTab, loadState) {
        if (loadState is UiState.Success && activeTab == GameTab.WORLD) {
            var lastTime = System.nanoTime()
            while (true) {
                delay(33L)
                val now = System.nanoTime()
                val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0.005f, 0.06f)
                lastTime = now
                viewModel.tickFrame(dt)
            }
        }
    }

    // Auto-dismiss transient banners
    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(2600L)
            viewModel.clearBanner()
        }
    }
    LaunchedEffect(saveError) {
        if (saveError != null) {
            delay(3600L)
            viewModel.clearSaveError()
        }
    }

    when (val state = loadState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize().background(OceanAbyss),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = TreasureGold, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(14.dp))
                    Text("Loading your pirate save...", style = MaterialTheme.typography.titleMedium, color = MistWhite)
                }
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize().background(OceanAbyss).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = OceanCard,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, TreasureGold)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Cloud Save Error", style = MaterialTheme.typography.headlineSmall, color = TreasureGold)
                        Text(state.message, style = MaterialTheme.typography.bodyMedium, color = MistMuted)
                        Button(
                            onClick = viewModel::retryLoad,
                            colors = ButtonDefaults.buttonColors(containerColor = SeaTurquoise, contentColor = DarkInk)
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
        is UiState.Success -> {
            Box(modifier = Modifier.fillMaxSize().background(OceanAbyss)) {
                when (activeTab) {
                    GameTab.WORLD -> {
                        Game3DView(
                            snapshot = snapshot,
                            profile = profile,
                            cameraYaw = cameraYaw,
                            cameraPitch = cameraPitch,
                            onOrbitCamera = viewModel::orbitCamera,
                            onOpenSeaMap = { viewModel.selectTab(GameTab.ISLANDS) },
                            onToggleRadar = viewModel::toggleRadar,
                            modifier = Modifier.fillMaxSize()
                        )
                        WorldHudOverlay(
                            snapshot = snapshot,
                            profile = profile,
                            skills = viewModel.activeSkills(),
                            onJoystickChange = viewModel::setJoystick,
                            onSelectSlot = viewModel::selectWeaponSlot,
                            onAttack = viewModel::triggerM1,
                            onAttackM2 = viewModel::triggerM2,
                            onDash = viewModel::triggerDash,
                            onAirJump = viewModel::triggerAirJump,
                            onSkill = viewModel::triggerSkill,
                            onToggleBoat = viewModel::toggleBoat,
                            onAcceptIslandQuest = {
                                val isl = GameCatalog.islandById(snapshot.currentIslandId)
                                val qId = if (isl.sea >= 2) "${isl.id}_q1" else "${isl.id}_mob"
                                viewModel.acceptQuest(qId)
                            },
                            onAcceptQuestId = viewModel::acceptQuest,
                            onTravelSecondSea = viewModel::travelToSecondSea,
                            onTravelThirdSea = viewModel::travelToThirdSea,
                            onTravelFirstSea = viewModel::travelToFirstSea,
                            onCycleVenomForm = viewModel::cycleVenomForm,
                            onToggleAura = viewModel::toggleAura,
                            onToggleInstinct = viewModel::toggleInstinct,
                            onToggleRadar = viewModel::toggleRadar,
                            onFlashStep = viewModel::triggerFlashStep,
                            onRaceV3 = viewModel::triggerRaceV3,
                            onAbandonQuest = viewModel::abandonQuest,
                            onOpenFruits = { viewModel.selectTab(GameTab.FRUITS) },
                            onOpenItems = { viewModel.selectTab(GameTab.INVENTORY) },
                            onOpenMap = { viewModel.selectTab(GameTab.ISLANDS) },
                            onOpenProfile = { viewModel.selectTab(GameTab.PROFILE) },
                            onLogout = {
                                viewModel.flushSaveSync()
                                if (isGuestMode) {
                                    onExitGuest()
                                } else {
                                    signOut(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            },
                            onAllocateStat = viewModel::allocateStat,
                            onResetStats = viewModel::resetStats
                        )
                    }
                    GameTab.FRUITS -> {
                        FruitsScreen(
                            profile = profile,
                            fragments = snapshot.fragments,
                            shards = snapshot.shards,
                            awakenedFruitIds = snapshot.awakenedFruitIds,
                            fruitShardUpgrades = snapshot.fruitShardUpgrades,
                            venomForm = snapshot.venomForm,
                            raidActive = snapshot.raidActive,
                            raidWave = snapshot.raidWave,
                            equippedGunId = snapshot.equippedGunId,
                            ownedGunIds = snapshot.ownedGunIds,
                            gunMastery = snapshot.gunMastery,
                            rollHistoryState = rollHistoryState,
                            isRolling = isRolling,
                            lastRolledFruit = lastRolledFruit,
                            onRollFruit = viewModel::rollSeaFruit,
                            onDismissRoll = viewModel::dismissRolledFruit,
                            onEquipFruit = viewModel::equipFruit,
                            onBuyOrEquipFruit = viewModel::unlockOrEquipFruit,
                            onAwakenFruit = viewModel::awakenEquippedFruit,
                            onShardUpgrade = viewModel::upgradeEquippedFruitShard,
                            onCycleVenomForm = viewModel::cycleVenomForm,
                            onStartRaid = viewModel::startRaid,
                            onBuyOrEquipSword = viewModel::buyOrEquipSword,
                            onBuyOrEquipGun = viewModel::buyOrEquipGun,
                            onBuyOrEquipStyle = viewModel::buyOrEquipStyle
                        )
                    }
                    GameTab.INVENTORY -> {
                        InventoryScreen(
                            profile = profile,
                            equippedGunId = snapshot.equippedGunId,
                            ownedGunIds = snapshot.ownedGunIds,
                            gunMastery = snapshot.gunMastery,
                            ownedStyleIds = ownedStyleIds,
                            onEquipFruit = { viewModel.equipFruit(it.id) },
                            onEquipSword = { viewModel.equipOwnedSword(it.id) },
                            onEquipGun = { viewModel.equipOwnedGun(it.id) },
                            onEquipStyle = { viewModel.equipOwnedStyle(it.id) },
                            onClose = { viewModel.selectTab(GameTab.WORLD) }
                        )
                    }
                    GameTab.STATS -> {
                        StatsScreen(
                            profile = profile,
                            onAllocate = viewModel::allocateStat,
                            onResetStats = viewModel::resetStats
                        )
                    }
                    GameTab.ISLANDS -> {
                        IslandsScreen(
                            profile = profile,
                            onSailToIsland = viewModel::sailToIsland,
                            onAcceptQuest = viewModel::acceptQuest
                        )
                    }
                    GameTab.PROFILE -> {
                        ProfileScreen(
                            profile = profile,
                            selectedRace = snapshot.activeRace,
                            isGuestMode = isGuestMode,
                            onSwitchFaction = viewModel::switchFaction,
                            onSelectRace = viewModel::selectRace,
                            onRename = viewModel::updateDisplayName,
                            onSetGraphicsQuality = viewModel::setGraphicsQuality,
                            onLinkServerAccount = if (isGuestMode) {
                                {
                                    viewModel.flushSaveSync()
                                    onRequestServerLink(viewModel.snapshotWithExtras())
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {},
                                        onAuthError = { _ -> onSeedConsumed() },
                                        scope = scope,
                                        onAuthCancelled = { onSeedConsumed() }
                                    )
                                }
                            } else null,
                            onSignOut = {
                                viewModel.flushSaveSync()
                                if (isGuestMode) {
                                    onExitGuest()
                                } else {
                                    signOut(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            }
                        )
                    }
                }

                // Clean top-right Close button when inside Shop / Stats / Islands / Profile
                if (activeTab != GameTab.WORLD && activeTab != GameTab.INVENTORY) {
                    Surface(
                        onClick = { viewModel.selectTab(GameTab.WORLD) },
                        color = androidx.compose.ui.graphics.Color(0xFFDC2626),
                        border = BorderStroke(1.5.dp, androidx.compose.ui.graphics.Color.White),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(top = 10.dp, end = 12.dp)
                            .size(width = 48.dp, height = 36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "X",
                                color = MistWhite,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }

                // Toast Banner
                AnimatedVisibility(
                    visible = statusBanner != null || saveError != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 8.dp)
                ) {
                    val isErr = statusBanner == null && saveError != null
                    Surface(
                        color = if (isErr) androidx.compose.ui.graphics.Color(0xEE7A1C1C) else OceanCard,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, if (isErr) androidx.compose.ui.graphics.Color(0xFFFF6B6B) else TreasureGold)
                    ) {
                        Text(
                            text = statusBanner ?: saveError.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MistWhite,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
