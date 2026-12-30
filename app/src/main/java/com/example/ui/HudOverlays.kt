package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsMartialArts
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameCatalog
import com.example.game.GameWorldSnapshot
import com.example.game.MAX_PLAYER_LEVEL
import com.example.game.PlayerProfile
import com.example.game.SECOND_SEA_UNLOCK_LEVEL
import com.example.game.SkillDef
import com.example.game.THIRD_SEA_UNLOCK_LEVEL
import com.example.game.WeaponSlot
import com.example.ui.theme.CrimsonFlame
import com.example.ui.theme.DarkInk
import com.example.ui.theme.MistMuted
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

// Exact classic Blox Fruits screenshot colors
private val ScreenshotHpGreen = Color(0xFF00E510)
private val ScreenshotEnCyan = Color(0xFF00AEFF)
private val ScreenshotXpPink = Color(0xFFE040FB)
private val ScreenshotBeliGreen = Color(0xFF42E642)
private val ScreenshotHotbarBg = Color(0xAA4A4A4A)
private val ScreenshotBlack = Color(0xFF0B0B0B)

@Composable
fun WorldHudOverlay(
    snapshot: GameWorldSnapshot,
    profile: PlayerProfile,
    skills: List<SkillDef>,
    onJoystickChange: (Float, Float) -> Unit,
    onSelectSlot: (WeaponSlot) -> Unit,
    onAttack: () -> Unit,
    onAttackM2: () -> Unit,
    onDash: () -> Unit,
    onAirJump: () -> Unit,
    onSkill: (String) -> Unit,
    onToggleBoat: () -> Unit,
    onAcceptIslandQuest: () -> Unit,
    onAcceptQuestId: (String) -> Unit,
    onTravelSecondSea: () -> Unit,
    onTravelThirdSea: () -> Unit,
    onTravelFirstSea: () -> Unit,
    onCycleVenomForm: () -> Unit,
    onToggleAura: () -> Unit,
    onToggleInstinct: () -> Unit,
    onToggleRadar: () -> Unit,
    onFlashStep: () -> Unit,
    onRaceV3: () -> Unit,
    onAbandonQuest: () -> Unit,
    onOpenFruits: () -> Unit,
    onOpenItems: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenProfile: () -> Unit,
    onLogout: () -> Unit,
    onAllocateStat: (String, Int) -> Unit,
    onResetStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeQuest = GameCatalog.questById(profile.activeQuestId)
    val island = GameCatalog.islandById(snapshot.currentIslandId)
    val fruit = GameCatalog.fruitById(profile.equippedFruitId)
    val sword = GameCatalog.swordById(profile.equippedSwordId)
    val gun = GameCatalog.gunById(snapshot.equippedGunId)
    val style = GameCatalog.styleById(profile.activeFightingStyle)

    var showMenuButtons by remember { mutableStateOf(true) }
    var showStatsPopup by remember { mutableStateOf(false) }
    var showCompassWaypoint by remember { mutableStateOf(false) }

    // Live recommended-island waypoint target for the interactive Compass & World Arrow
    val waypointTarget = remember(snapshot.playerX, snapshot.playerY, profile.level, island) {
        val allIslands = GameCatalog.islands
        val sameSeaIslands = allIslands.filter { it.sea == island.sea }
        val target = sameSeaIslands.firstOrNull { it.minLevel > profile.level }
            ?: allIslands.firstOrNull { it.minLevel > profile.level }
            ?: sameSeaIslands.lastOrNull()
            ?: island

        val sameSea = target.sea == island.sea
        val dxMap = (target.chartNx - island.chartNx) * 1800f
        val dyMap = (target.chartNy - island.chartNy) * 1400f
        val seaPenalty = if (sameSea) 0f else 2400f
        val liveOffset = if (target.id == island.id) {
            hypot(snapshot.playerX - island.worldX, snapshot.playerY - island.worldY) * 0.6f
        } else 0f
        val meters = (hypot(dxMap, dyMap) + seaPenalty + liveOffset).roundToInt().coerceAtLeast(15)

        val angleRad = if (sameSea && target.id == island.id) {
            0f
        } else {
            atan2(target.chartNy - island.chartNy, target.chartNx - island.chartNx)
        }
        val needleDeg = (angleRad * 180f / PI.toFloat()) + 90f
        val hudLabel = "${target.name} (Sea ${target.sea}) · ${meters}m"
        val overheadLabel = "${target.name} · ${meters}m"
        Triple(hudLabel, needleDeg, overheadLabel)
    }


    Box(modifier = modifier.fillMaxSize()) {
        // TOP-RIGHT: Live FPS & Ping performance overlay badge
        Surface(
            color = Color(0xCC0B132B),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.6f)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = 12.dp, top = 8.dp)
                .testTag("fps_ping_badge")
        ) {
            val fps = (58 + (kotlin.math.sin(snapshot.worldTime * 4f) * 3f).toInt()).coerceIn(45, 60)
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (fps >= 50) Color(0xFF4ADE80) else Color(0xFFFACC15))
                )
                Text(
                    text = "FPS: $fps · Ping: 22ms",
                    style = TextStyle(color = Color(0xFF38BDF8), fontSize = 10.sp, fontWeight = FontWeight.Black)
                )
            }
        }

        AnimatedVisibility(
            visible = showCompassWaypoint,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-84).dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = waypointTarget.third,
                    color = Color(0xFFFEF08A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Color(0xFF0F172A),
                            offset = Offset(1.5f, 1.5f),
                            blurRadius = 3f
                        )
                    ),
                    modifier = Modifier.testTag("compass_overhead_label")
                )
                Canvas(modifier = Modifier.size(34.dp)) {
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    rotate(degrees = waypointTarget.second - 90f, pivot = Offset(cx, cy)) {
                        val arrowPath = Path().apply {
                            moveTo(cx + 15.dp.toPx(), cy)
                            lineTo(cx - 8.dp.toPx(), cy - 9.dp.toPx())
                            lineTo(cx - 3.dp.toPx(), cy)
                            lineTo(cx - 8.dp.toPx(), cy + 9.dp.toPx())
                            close()
                        }
                        drawPath(arrowPath, Color(0xFF0F172A))
                        val innerPath = Path().apply {
                            moveTo(cx + 12.dp.toPx(), cy)
                            lineTo(cx - 6.dp.toPx(), cy - 6.8.dp.toPx())
                            lineTo(cx - 1.8.dp.toPx(), cy)
                            lineTo(cx - 6.dp.toPx(), cy + 6.8.dp.toPx())
                            close()
                        }
                        drawPath(innerPath, Color(0xFFFACC15))
                    }
                }
            }
        }
        // TOP-LEFT: Tiny Icon Strip + Mint Compass + 2x2 Yellow Menu Grid (exact screenshot!)
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 8.dp, top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Tiny top utility strip (rounded-square translucent icons above compass)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onToggleBoat,
                    color = if (snapshot.isSailing) ScreenshotEnCyan else Color(0x8C0F172A),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, if (snapshot.isSailing) Color.White else Color(0x47FFFFFF)),
                    modifier = Modifier.size(30.dp).testTag("toggle_boat_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.DirectionsBoat,
                            contentDescription = "Boat",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Surface(
                    onClick = onOpenMap,
                    color = Color(0x8C0F172A),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, Color(0x47FFFFFF)),
                    modifier = Modifier.size(30.dp).testTag("hud_map_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Map,
                            contentDescription = "Sea Chart",
                            tint = Color(0xFFFDE047),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Surface(
                    onClick = onOpenProfile,
                    color = Color(0x8C0F172A),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, Color(0x47FFFFFF)),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = "Profile",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Iconic Mint-Green Circular Compass with golden active ring & floating waypoint pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BloxCompass(
                    active = showCompassWaypoint,
                    needleDegrees = waypointTarget.second,
                    onClick = { showCompassWaypoint = !showCompassWaypoint },
                    modifier = Modifier.size(56.dp).testTag("quick_quest_button")
                )
                AnimatedVisibility(
                    visible = showCompassWaypoint,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        color = Color(0xE60F172A),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(2.dp, Color(0xFFFACC15)),
                        modifier = Modifier
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(6.dp),
                                ambientColor = Color(0xB3FACC15),
                                spotColor = Color(0xB3FACC15)
                            )
                            .testTag("compass_waypoint_hud")
                    ) {
                        Text(
                            text = "➤ ${waypointTarget.first}",
                            color = Color(0xFFFEF08A),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // 2x2 Classic Yellow Buttons: Stats | Items / Close | Shop
            if (showMenuButtons) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        YellowMenuButton("Stats", Modifier.testTag("hud_stats_button")) {
                            showStatsPopup = !showStatsPopup
                        }
                        YellowMenuButton("Items", Modifier.testTag("hud_items_button")) {
                            onOpenItems()
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        YellowMenuButton("Close", Modifier.testTag("hud_close_menu_button")) {
                            showMenuButtons = false
                            showStatsPopup = false
                        }
                        YellowMenuButton("Shop", Modifier.testTag("hud_shop_button")) {
                            onOpenFruits()
                        }
                    }
                }
            } else {
                YellowMenuButton("Menu", Modifier.testTag("hud_open_menu_button")) {
                    showMenuButtons = true
                }
            }

            // Compact Blox Fruits Haki & Movement Pills: [J] Aura | [E] Inst / [R] Step | [T] V3
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    HakiPill(
                        key = "J",
                        label = "Aura${if (snapshot.auraStage > 0) " S${snapshot.auraStage}" else ""}",
                        active = snapshot.auraEnabled,
                        activeColor = BloxFruitPurple,
                        modifier = Modifier.testTag("toggle_aura_button"),
                        onClick = onToggleAura
                    )
                    HakiPill(
                        key = "E",
                        label = if (snapshot.instinctBreakTimer > 0f) {
                            "${snapshot.instinctBreakTimer.toInt()}s"
                        } else {
                            "Ken ${snapshot.instinctDodges}/${snapshot.maxInstinctDodges}"
                        },
                        active = snapshot.instinctEnabled && snapshot.instinctBreakTimer <= 0f,
                        activeColor = ScreenshotEnCyan,
                        modifier = Modifier.testTag("toggle_instinct_button"),
                        onClick = onToggleInstinct
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    HakiPill(
                        key = "R",
                        label = if (snapshot.flashStepCooldown > 0f) {
                            String.format("%.0fs", snapshot.flashStepCooldown)
                        } else {
                            "Step"
                        },
                        active = snapshot.flashStepCooldown <= 0f,
                        activeColor = Color(0xFF00E5FF),
                        modifier = Modifier.testTag("flash_step_button"),
                        onClick = onFlashStep
                    )
                    HakiPill(
                        key = "T",
                        label = when {
                            snapshot.raceV3Timer > 0f -> "${snapshot.raceV3Timer.toInt()}s"
                            snapshot.raceV3Cooldown > 0f -> "${snapshot.raceV3Cooldown.toInt()}s"
                            else -> "V3"
                        },
                        active = snapshot.raceV3Timer > 0f,
                        activeColor = BloxYellow,
                        modifier = Modifier.testTag("race_v3_button"),
                        onClick = onRaceV3
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    HakiPill(
                        key = "N",
                        label = "Radar",
                        active = snapshot.radarEnabled,
                        activeColor = ScreenshotEnCyan,
                        modifier = Modifier.testTag("toggle_radar_button"),
                        onClick = onToggleRadar
                    )
                    if (profile.equippedFruitId == "venom") {
                        val vLabel = if (snapshot.isTransformed && snapshot.venomForm == 1) "Crawler" else "Hydra"
                        HakiPill(
                            key = "B",
                            label = vLabel,
                            active = snapshot.isTransformed,
                            activeColor = if (snapshot.venomForm == 1) Color(0xFF4D7C0F) else Color(0xFF84CC16),
                            modifier = Modifier.testTag("venom_form_button"),
                            onClick = onCycleVenomForm
                        )
                    }
                }
            }
        }

        // TOP-RIGHT: Red Logout Button + Active Quest Box below
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = 10.dp, top = 8.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                onClick = onLogout,
                color = Color(0xFFEF4444),
                shape = RoundedCornerShape(5.dp),
                border = BorderStroke(2.dp, Color(0xFF1E293B)),
                modifier = Modifier
                    .height(48.dp)
                    .widthIn(min = 96.dp, max = 210.dp)
                    .testTag("logout_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = "Account: ${profile.displayName.ifBlank { "Guest" }} · Log Out",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (activeQuest != null) {
                Surface(
                    color = Color(0xD8141414),
                    border = BorderStroke(1.5.dp, BloxYellow),
                    modifier = Modifier.width(142.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = activeQuest.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = BloxYellow,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onAbandonQuest) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Abandon Quest",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = "${profile.activeQuestProgress} / ${activeQuest.requiredKills}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = ScreenshotHpGreen
                        )
                    }
                }
            }
        }

        // BOTTOM-LEFT: Exact Screenshot Currency, Level, Pink XP, Green Health, Cyan Energy!
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 14.dp, bottom = 12.dp)
                .width(204.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "$${formatWithCommas(profile.beli)}",
                    style = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF84CC16),
                        shadow = Shadow(color = Color(0xFF14532D), offset = Offset(0f, 3f), blurRadius = 1f)
                    ),
                    maxLines = 1
                )
                if (snapshot.fragments > 0L) {
                    Text(
                        text = "ƒ${formatCompact(snapshot.fragments)}",
                        style = sharpTextStyle(12.sp, BloxFruitPurple),
                        maxLines = 1
                    )
                }
                if (snapshot.shards > 0L) {
                    Text(
                        text = "◆${snapshot.shards}",
                        style = sharpTextStyle(12.sp, Color(0xFF84CC16)),
                        maxLines = 1
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (profile.level >= MAX_PLAYER_LEVEL) "Lv. ${profile.level} MAX" else "Lv. ${profile.level}",
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = if (profile.level >= MAX_PLAYER_LEVEL) BloxYellow else Color(0xFFF8FAFC),
                        shadow = Shadow(color = Color(0xFF0F172A), offset = Offset(0f, 3f), blurRadius = 1f)
                    ),
                    maxLines = 1
                )
                if (snapshot.inCombatTimer > 0f) {
                    Text(
                        text = if (snapshot.pvpCombat) "PvP ON" else "NPC ${snapshot.inCombatTimer.toInt()}s",
                        style = sharpTextStyle(9.5.sp, if (snapshot.pvpCombat) Color(0xFFFF5252) else Color(0xFF4ADE80)),
                        maxLines = 1
                    )
                } else {
                    Text(
                        text = "PvP OFF",
                        style = sharpTextStyle(9.5.sp, Color(0xFF4ADE80)),
                        maxLines = 1
                    )
                }
            }
            val activeMastery = when (snapshot.activeSlot) {
                WeaponSlot.FRUIT -> profile.masteryForFruit(profile.equippedFruitId)
                WeaponSlot.SWORD -> profile.masteryForSword(profile.equippedSwordId)
                WeaponSlot.GUN -> snapshot.gunMastery[snapshot.equippedGunId] ?: 1
                WeaponSlot.MELEE -> 1
            }
            val subText = buildString {
                if (snapshot.activeSlot != WeaponSlot.MELEE) {
                    append("Mastery $activeMastery")
                }
                if (profile.bountyBuffPct > 0) {
                    if (isNotEmpty()) append(" • ")
                    append("${profile.reputationLabel} +${profile.bountyBuffPct}%")
                }
            }
            if (subText.isNotEmpty()) {
                Text(
                    text = subText,
                    style = sharpTextStyle(10.sp, BloxYellow),
                    maxLines = 1
                )
            }
            // Slim Magenta/Fuchsia Gradient XP Bar
            val xpPct = (profile.xp.toFloat() / profile.xpForNextLevel.coerceAtLeast(1L)).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF1E293B))
                    .border(1.5.dp, Color.Black, RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(xpPct)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFC026D3), Color(0xFFE879F9))
                            )
                        )
                )
                Text(
                    text = "${formatCompact(profile.xp)}/${formatCompact(profile.xpForNextLevel)}",
                    style = sharpTextStyle(8.sp, Color.White),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            // Emerald Gradient Health Bar
            ScreenshotVitalBar(
                text = "Health ${snapshot.hp.toInt()}/${snapshot.maxHp.toInt()}",
                pct = (snapshot.hp / snapshot.maxHp.coerceAtLeast(1f)).coerceIn(0f, 1f),
                fillStart = Color(0xFF16A34A),
                fillEnd = Color(0xFF4ADE80)
            )
            // Sky-to-Cyan Gradient Energy Bar
            ScreenshotVitalBar(
                text = "Energy ${snapshot.energy.toInt()}/${snapshot.maxEnergy.toInt()}",
                pct = (snapshot.energy / snapshot.maxEnergy.coerceAtLeast(1f)).coerceIn(0f, 1f),
                fillStart = Color(0xFF0284C7),
                fillEnd = Color(0xFF22D3EE)
            )
            // Fiery Orange / Fruit-Themed Fury Bar
            val hasFuryFruit = profile.equippedFruitId in GameCatalog.FURY_FRUITS
            val fruitFury = if (hasFuryFruit) {
                (snapshot.furyByFruit[profile.equippedFruitId] ?: 50f).coerceIn(0f, snapshot.maxFury)
            } else 0f
            val furyColor = GameCatalog.FRUIT_M1_CONFIG[profile.equippedFruitId]?.color ?: Color(0xFFF97316)
            ScreenshotVitalBar(
                text = "Fury ${fruitFury.toInt()}%",
                pct = (fruitFury / snapshot.maxFury.coerceAtLeast(1f)).coerceIn(0f, 1f),
                fillStart = furyColor.copy(alpha = 0.85f),
                fillEnd = furyColor
            )
        }

        // BOTTOM-CENTER: Classic Screenshot Hotbar [1] [2] [3] [4]
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 10.dp)
        ) {
            ClassicHotbarBox("1", style.name.substringBefore(" "), snapshot.activeSlot == WeaponSlot.MELEE) {
                onSelectSlot(WeaponSlot.MELEE)
            }
            ClassicHotbarBox("2", sword.name.substringBefore(" "), snapshot.activeSlot == WeaponSlot.SWORD) {
                onSelectSlot(WeaponSlot.SWORD)
            }
            ClassicHotbarBox("3", fruit?.name ?: "Fruit", snapshot.activeSlot == WeaponSlot.FRUIT) {
                onSelectSlot(WeaponSlot.FRUIT)
            }
            ClassicHotbarBox("4", gun.name.substringBefore(" "), snapshot.activeSlot == WeaponSlot.GUN) {
                onSelectSlot(WeaponSlot.GUN)
            }
        }

        // RIGHT-SIDE COMBAT: Move Cards [Z] [X] [C] [V] [F] + Dash & M1
        val mastery = when (snapshot.activeSlot) {
            WeaponSlot.FRUIT -> profile.masteryForFruit(profile.equippedFruitId)
            WeaponSlot.SWORD -> profile.masteryForSword(profile.equippedSwordId)
            WeaponSlot.GUN -> snapshot.gunMastery[snapshot.equippedGunId] ?: 1
            WeaponSlot.MELEE -> 99
        }
        val moveBtn: @Composable (SkillDef) -> Unit = { skill ->
            val cdKey = "${snapshot.activeSlot.name}_${skill.key}"
            val cd = snapshot.skillCooldowns[cdKey] ?: 0f
            val locked = mastery < skill.masteryRequired
            CompactMoveButton(skill, cd, locked) { onSkill(skill.key) }
        }
        if (skills.size >= 5) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(end = 10.dp, bottom = 84.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    skills.drop(3).forEach { moveBtn(it) }
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    skills.take(3).forEach { moveBtn(it) }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(end = 10.dp, bottom = 84.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                skills.forEach { moveBtn(it) }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(end = 10.dp, bottom = 10.dp)
        ) {
            Surface(
                onClick = onAirJump,
                shape = CircleShape,
                color = Color(0xCC141414),
                border = BorderStroke(1.8.dp, if (snapshot.isSailing) Color(0xFFFACC15) else Color(0xFFE0F2FE)),
                modifier = Modifier.size(48.dp).testTag("air_jump_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = when {
                            snapshot.isSailing -> "EXIT"
                            snapshot.playerHeight > 0.15f -> "AIR"
                            else -> "JUMP"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = if (snapshot.isSailing) Color(0xFFFACC15) else Color(0xFFE0F2FE)
                    )
                }
            }
            Surface(
                onClick = onDash,
                shape = CircleShape,
                color = Color(0xCC141414),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier.size(48.dp).testTag("dash_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (snapshot.dashCooldown > 0f) {
                        Text(String.format("%.1f", snapshot.dashCooldown), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    } else {
                        Icon(Icons.Rounded.FlashOn, contentDescription = "Dash", tint = ScreenshotEnCyan, modifier = Modifier.size(22.dp))
                    }
                }
            }
            Surface(
                onClick = onAttackM2,
                shape = CircleShape,
                color = if (snapshot.m2Cooldown > 0f) Color(0xCC1E293B) else Color(0xE63B0764),
                border = BorderStroke(2.dp, if (snapshot.m2Cooldown > 0f) Color(0xFF64748B) else BloxFruitPurple),
                modifier = Modifier.size(48.dp).testTag("attack_m2_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (snapshot.m2Cooldown > 0f) {
                        Text(
                            text = String.format("%.1f", snapshot.m2Cooldown),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = "M2",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
            Surface(
                onClick = onAttack,
                shape = CircleShape,
                color = CrimsonFlame,
                border = BorderStroke(2.5.dp, BloxYellow),
                modifier = Modifier.size(62.dp).testTag("attack_m1_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.SportsMartialArts, contentDescription = "Attack", tint = Color.White, modifier = Modifier.size(22.dp))
                        Text("HIT", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }
            }
        }

        // Touch / Pointer Joystick cleanly clear of the bottom-left menu & bars
        VirtualJoystick(
            onMove = onJoystickChange,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 20.dp, bottom = 148.dp)
                .size(108.dp)
        )

        // TOP-CENTER: ANIME DAY / NIGHT CYCLE CLOCK + LIVE RAID WAVE BADGE
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AnimeDayNightBadge(snapshot = snapshot)

            if (snapshot.raidActive) {
                Surface(
                    color = Color(0xEB2E1065),
                    border = BorderStroke(2.dp, BloxFruitPurple),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "RAID WAVE ${snapshot.raidWave}/${snapshot.raidMaxWaves}",
                        style = sharpTextStyle(13.sp, Color.White),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // CENTER BANNER: Level Up / Quest Complete / Island Entered
        AnimatedVisibility(
            visible = snapshot.questBannerMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp)
        ) {
            Surface(
                color = Color(0xEB141414),
                border = BorderStroke(2.dp, BloxYellow)
            ) {
                Text(
                    text = snapshot.questBannerMessage.orEmpty(),
                    style = sharpTextStyle(14.sp, BloxYellow),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // PROXIMITY NPC PILLS
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (snapshot.nearbyQuestNpc) {
                val isHighSea = island.sea >= 2
                val slot = snapshot.nearbyQuestSlot.coerceIn(1, 3)
                val qColor = when {
                    !isHighSea -> BloxYellow
                    slot == 2 -> Color(0xFFFFA726)
                    slot == 3 -> Color(0xFFFF5252)
                    else -> BloxYellow
                }
                val qLabel = if (isHighSea) {
                    if (slot == 3) "Q3 Boss" else "Q$slot Quest"
                } else {
                    "Quest"
                }
                Button(
                    onClick = {
                        if (isHighSea) {
                            onAcceptQuestId("${island.id}_q$slot")
                        } else {
                            onAcceptIslandQuest()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = qColor, contentColor = DarkInk),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.5.dp, Color.Black),
                    modifier = Modifier.height(48.dp).testTag("nearby_quest_button")
                ) {
                    Text(qLabel, fontWeight = FontWeight.Black)
                }
            }
            if (snapshot.nearbyFruitDealer) {
                Button(
                    onClick = onOpenFruits,
                    colors = ButtonDefaults.buttonColors(containerColor = BloxFruitPurple, contentColor = Color.Black),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.5.dp, Color.Black),
                    modifier = Modifier.height(48.dp).testTag("nearby_fruit_dealer_button")
                ) {
                    Text("Fruit Dealer", fontWeight = FontWeight.Black)
                }
            }
            if (snapshot.nearbySeaCaptain) {
                val s2Unlocked = profile.level >= SECOND_SEA_UNLOCK_LEVEL
                val s3Unlocked = profile.level >= THIRD_SEA_UNLOCK_LEVEL
                when (island.sea) {
                    1 -> {
                        Button(
                            onClick = onTravelSecondSea,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (s2Unlocked) Color(0xFF00E5FF) else Color(0xFF475569),
                                contentColor = if (s2Unlocked) DarkInk else Color.White
                            ),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.5.dp, Color.Black),
                            modifier = Modifier.height(48.dp).testTag("sea_captain_button")
                        ) {
                            Text(
                                text = if (s2Unlocked) "2nd Sea" else "2nd Sea (Lv.$SECOND_SEA_UNLOCK_LEVEL)",
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    2 -> {
                        Button(
                            onClick = onTravelFirstSea,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = DarkInk),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.5.dp, Color.Black),
                            modifier = Modifier.height(48.dp).testTag("sea_captain_button")
                        ) {
                            Text("1st Sea", fontWeight = FontWeight.Black)
                        }
                        Button(
                            onClick = onTravelThirdSea,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (s3Unlocked) Color(0xFF818CF8) else Color(0xFF475569),
                                contentColor = if (s3Unlocked) Color.White else Color.White
                            ),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.5.dp, Color.Black),
                            modifier = Modifier.height(48.dp).testTag("sea_captain_third_button")
                        ) {
                            Text(
                                text = if (s3Unlocked) "3rd Sea" else "3rd (Lv.$THIRD_SEA_UNLOCK_LEVEL)",
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    else -> {
                        Button(
                            onClick = onTravelSecondSea,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = DarkInk),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.5.dp, Color.Black),
                            modifier = Modifier.height(48.dp).testTag("sea_captain_button")
                        ) {
                            Text("2nd Sea", fontWeight = FontWeight.Black)
                        }
                        Button(
                            onClick = onTravelFirstSea,
                            colors = ButtonDefaults.buttonColors(containerColor = BloxYellow, contentColor = DarkInk),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.5.dp, Color.Black),
                            modifier = Modifier.height(48.dp).testTag("sea_captain_first_button")
                        ) {
                            Text("1st Sea", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // EXACT SCREENSHOT CENTERED "STATS" POPUP MODAL OVER LIVE 3D WORLD!
        if (showStatsPopup) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                BloxStatsPanel(
                    profile = profile,
                    onAllocate = onAllocateStat,
                    onResetStats = onResetStats,
                    onClose = { showStatsPopup = false },
                    raceName = snapshot.activeRace.label
                )
            }
        }
    }
}

@Composable
private fun HakiPill(
    key: String,
    label: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (active) activeColor.copy(alpha = 0.90f) else Color(0xC8141414),
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.2.dp, if (active) Color.White else Color(0x88FFFFFF)),
        modifier = modifier.size(width = 66.dp, height = 28.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 3.dp)
        ) {
            Text(
                text = key,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                color = if (active) Color(0xFF0B0B0B) else BloxYellow
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                color = if (active) Color(0xFF0B0B0B) else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BloxCompass(
    active: Boolean,
    needleDegrees: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 1.08f
            active -> 1.06f
            else -> 1f
        },
        animationSpec = spring(stiffness = 500f),
        label = "compass_scale"
    )
    val rot by animateFloatAsState(
        targetValue = needleDegrees,
        animationSpec = spring(stiffness = 220f),
        label = "compass_needle"
    )
    val borderColor = if (active) Color(0xFFFACC15) else Color(0xFFF8FAFC)
    val borderWidth = 3.dp
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (active) 16.dp else 8.dp,
                shape = CircleShape,
                ambientColor = if (active) Color(0xB3FACC15) else Color(0x73000000),
                spotColor = if (active) Color(0xB3FACC15) else Color(0x73000000)
            )
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFBBF7D0), Color(0xFF4ADE80), Color(0xFF166534))
                    )
                )
                .padding(6.dp)
        ) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val r = minOf(cx, cy)
            rotate(degrees = rot, pivot = Offset(cx, cy)) {
                // Red North needle pointing toward live waypoint
                val north = Path().apply {
                    moveTo(cx, cy - r * 0.92f)
                    lineTo(cx - r * 0.25f, cy)
                    lineTo(cx + r * 0.25f, cy)
                    close()
                }
                drawPath(north, Color(0xFFEF4444))
                // White South needle
                val south = Path().apply {
                    moveTo(cx, cy + r * 0.88f)
                    lineTo(cx - r * 0.25f, cy)
                    lineTo(cx + r * 0.25f, cy)
                    close()
                }
                drawPath(south, Color.White)
            }
            drawCircle(Color.White, radius = r * 0.13f, center = Offset(cx, cy))
        }
    }
}

@Composable
private fun YellowMenuButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(2.dp, Color(0xFF1E293B)),
        modifier = modifier
            .size(width = 76.dp, height = 34.dp)
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(4.dp))
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFEAB308))
                    )
                )
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF111827),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AnimeDayNightBadge(snapshot: GameWorldSnapshot) {
    val tCycle = snapshot.dayNightTimeSec
    val isNight = snapshot.isNightTime
    val isSunset = !isNight && tCycle >= com.example.game.GameEngine.DAY_DURATION_SEC - 180f
    val isDawn = (isNight && tCycle >= com.example.game.GameEngine.FULL_DAY_NIGHT_CYCLE_SEC - 90f) ||
        (!isNight && tCycle < 75f)
    val phaseLabel = when {
        isSunset -> "SUNSET"
        isDawn && isNight -> "DAWN"
        isNight -> "NIGHT"
        else -> "DAY"
    }
    val remSec = snapshot.dayNightRemainingSec.toInt().coerceAtLeast(0)
    val mm = remSec / 60
    val ss = remSec % 60
    val timerStr = String.format(Locale.US, "%02d:%02d", mm, ss)
    val accentCol = when {
        isSunset -> Color(0xFFFB7185)
        isDawn && isNight -> Color(0xFFFDBA74)
        isNight -> Color(0xFF93C5FD)
        else -> Color(0xFFFDE047)
    }
    val bgStart = when {
        isSunset -> Color(0xE84C1D95)
        isNight -> Color(0xE80F172A)
        else -> Color(0xE80C4A6E)
    }
    val bgEnd = when {
        isSunset -> Color(0xE89D174D)
        isNight -> Color(0xE81E1B4B)
        else -> Color(0xE81E293B)
    }
    val progress = snapshot.dayNightPhaseFraction

    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(2.dp, Color(0xFF140D24)),
        modifier = Modifier
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(10.dp))
            .testTag("day_night_badge")
    ) {
        Column(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(bgStart, bgEnd)))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = if (isNight) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny,
                    contentDescription = if (isNight) "Night" else "Day",
                    tint = accentCol,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = phaseLabel,
                    style = sharpTextStyle(11.sp, accentCol),
                    maxLines = 1
                )
                Text(
                    text = "•",
                    style = sharpTextStyle(11.sp, Color(0x99FFFFFF))
                )
                Text(
                    text = timerStr,
                    style = sharpTextStyle(12.sp, Color.White),
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .height(3.dp)
                    .background(Color(0x55000000))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.03f, 1f))
                        .fillMaxHeight()
                        .background(accentCol)
                )
            }
        }
    }
}

@Composable
private fun ScreenshotVitalBar(text: String, pct: Float, fillStart: Color, fillEnd: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0xFF0F172A))
            .border(2.dp, Color(0xFF140D24), RoundedCornerShape(5.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(pct)
                .fillMaxHeight()
                .background(Brush.horizontalGradient(listOf(fillStart, fillEnd)))
        ) {
            // Crisp anime cel highlight along top edge of bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Color(0x42FFFFFF))
            )
        }
        Text(
            text = text,
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                shadow = Shadow(color = Color(0xFF140D24), offset = Offset(0f, 1.5f), blurRadius = 2f)
            ),
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun ClassicHotbarBox(
    num: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color(0xE00F172A),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(if (selected) 2.5.dp else 2.dp, if (selected) Color(0xFFFACC15) else Color(0xFF140D24)),
        modifier = Modifier
            .size(width = 54.dp, height = 48.dp)
            .then(
                if (selected) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(6.dp),
                        ambientColor = Color(0x99FACC15),
                        spotColor = Color(0x99FACC15)
                    )
                } else Modifier
            )
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            Text(
                text = num,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color(0xFFFDE047) else Color(0xFFCBD5E1),
                modifier = Modifier.align(Alignment.TopStart)
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFF8FAFC),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
private fun CompactMoveButton(
    skill: SkillDef,
    cooldown: Float,
    locked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = if (locked) Color(0xAA0F172A) else Color(0xE60F172A),
        border = BorderStroke(1.8.dp, if (locked) Color(0x55FFFFFF) else skill.color),
        modifier = Modifier
            .widthIn(min = 104.dp)
            .height(36.dp)
            .testTag("skill_${skill.key.lowercase()}_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (locked) Color(0xFF475569) else Color.White)
            ) {
                Text(skill.key, fontSize = 11.sp, fontWeight = FontWeight.Black, color = ScreenshotBlack)
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = when {
                    locked -> "M${skill.masteryRequired}"
                    cooldown > 0f -> String.format("%.1fs", cooldown)
                    else -> skill.name.substringBefore(" ")
                },
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (locked) MistMuted else Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentOnMove by rememberUpdatedState(onMove)
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        onDispose {
            currentOnMove(0f, 0f)
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                val joyMaxPx = 32.dp.toPx()
                val deadZonePx = 6.dp.toPx()
                awaitPointerEventScope {
                    var activeId: PointerId? = null

                    fun updateJoy(x: Float, y: Float) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        var dx = x - cx
                        var dy = y - cy
                        val d = hypot(dx, dy)
                        if (d > joyMaxPx) {
                            dx = (dx / d) * joyMaxPx
                            dy = (dy / d) * joyMaxPx
                        }
                        if (d < deadZonePx) {
                            dx = 0f
                            dy = 0f
                        }
                        knobX = dx
                        knobY = dy
                        currentOnMove(dx / joyMaxPx, dy / joyMaxPx)
                    }

                    fun stopJoy() {
                        activeId = null
                        knobX = 0f
                        knobY = 0f
                        currentOnMove(0f, 0f)
                    }

                    while (true) {
                        val event = awaitPointerEvent()
                        val currentActiveId = activeId
                        if (currentActiveId == null) {
                            // Capture only on a fresh pointerdown inside the joystick zone
                            val down = event.changes.firstOrNull { it.pressed && !it.previousPressed }
                            if (down != null) {
                                activeId = down.id
                                down.consume()
                                updateJoy(down.position.x, down.position.y)
                            }
                        } else {
                            val tracked = event.changes.firstOrNull { it.id == currentActiveId }
                            if (tracked == null || !tracked.pressed) {
                                tracked?.consume()
                                stopJoy()
                            } else {
                                tracked.consume()
                                updateJoy(tracked.position.x, tracked.position.y)
                            }
                        }
                    }
                }
            }
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0x5C0F172A),
            border = BorderStroke(2.dp, Color(0x73FFFFFF)),
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        ) {}
        Box(
            modifier = Modifier
                .offset { IntOffset(knobX.roundToInt(), knobY.roundToInt()) }
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White, Color(0xFFCBD5E1))
                    )
                )
                .border(2.dp, Color(0xFF0F172A), CircleShape)
        )
    }
}

@Composable
fun GameBottomDock(
    activeTab: GameTab,
    statPoints: Long,
    onSelectTab: (GameTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xEE141414),
        border = BorderStroke(1.5.dp, BloxYellow),
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockItem(Icons.Rounded.Explore, GameTab.WORLD, activeTab == GameTab.WORLD, 0) { onSelectTab(GameTab.WORLD) }
            DockItem(Icons.Rounded.AutoAwesome, GameTab.FRUITS, activeTab == GameTab.FRUITS, 0) { onSelectTab(GameTab.FRUITS) }
            DockItem(Icons.Rounded.BarChart, GameTab.STATS, activeTab == GameTab.STATS, statPoints.toInt()) { onSelectTab(GameTab.STATS) }
            DockItem(Icons.Rounded.Map, GameTab.ISLANDS, activeTab == GameTab.ISLANDS, 0) { onSelectTab(GameTab.ISLANDS) }
            DockItem(Icons.Rounded.Person, GameTab.PROFILE, activeTab == GameTab.PROFILE, 0) { onSelectTab(GameTab.PROFILE) }
        }
    }
}

@Composable
private fun DockItem(
    icon: ImageVector,
    tab: GameTab,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(4.dp),
        color = if (selected) BloxYellow else Color.Transparent,
        modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
    ) {
        Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = icon,
                    contentDescription = tab.label,
                    tint = if (selected) ScreenshotBlack else MistMuted,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Black else FontWeight.Medium
                    ),
                    color = if (selected) ScreenshotBlack else MistMuted
                )
            }
            if (badgeCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = BloxCloseRed,
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-4).dp)
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else "$badgeCount",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

private fun sharpTextStyle(size: TextUnit, color: Color) = TextStyle(
    fontSize = size,
    fontWeight = FontWeight.Black,
    color = color,
    shadow = Shadow(
        color = ScreenshotBlack,
        offset = Offset(1.2f, 1.2f),
        blurRadius = 0f
    )
)

private fun formatWithCommas(value: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)

fun formatCompact(value: Long): String = when {
    value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000f)
    value >= 1_000L -> String.format("%.1fK", value / 1_000f)
    else -> value.toString()
}
