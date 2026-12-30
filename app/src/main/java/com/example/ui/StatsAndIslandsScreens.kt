package com.example.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsMartialArts
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.Faction
import com.example.game.GameCatalog
import com.example.game.IslandDef
import com.example.game.MAX_PLAYER_LEVEL
import com.example.game.PlayerProfile
import com.example.game.PlayerRace
import com.example.game.SECOND_SEA_UNLOCK_LEVEL
import com.example.game.THIRD_SEA_UNLOCK_LEVEL
import com.example.ui.theme.CrimsonFlame
import com.example.ui.theme.DarkInk
import com.example.ui.theme.EnergyBlue
import com.example.ui.theme.HealthGreen
import com.example.ui.theme.MistMuted
import com.example.ui.theme.MistWhite
import com.example.ui.theme.OceanAbyss
import com.example.ui.theme.OceanBorder
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanSurface
import com.example.ui.theme.SeaTurquoise
import com.example.ui.theme.TreasureGold

@Composable
fun StatsScreen(
    profile: PlayerProfile,
    onAllocate: (String, Int) -> Unit,
    onResetStats: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0C2D57), OceanAbyss)))
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp)
    ) {
        BloxStatsPanel(
            profile = profile,
            onAllocate = onAllocate,
            onResetStats = onResetStats
        )
    }
}

@Composable
private fun StatRowCard(
    title: String,
    subtitle: String,
    level: Long,
    color: Color,
    icon: ImageVector,
    availablePoints: Long,
    onSpend: (Int) -> Unit
) {
    Surface(
        color = OceanCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = color.copy(alpha = 0.2f),
                        shape = CircleShape,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = MistWhite)
                        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MistMuted)
                    }
                }
                Text("LV $level", style = MaterialTheme.typography.headlineSmall, color = color)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (level.toFloat() / 200f).coerceIn(0.03f, 1f) },
                color = color,
                trackColor = Color(0x66061529),
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatAddButton("+1", availablePoints >= 1, color, Modifier.weight(1f)) { onSpend(1) }
                StatAddButton("+5", availablePoints >= 5, color, Modifier.weight(1f)) { onSpend(5) }
                StatAddButton("MAX", availablePoints >= 1, color, Modifier.weight(1f)) {
                    onSpend(availablePoints.toInt())
                }
            }
        }
    }
}

@Composable
private fun StatAddButton(
    label: String,
    enabled: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = DarkInk
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(48.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun IslandsScreen(
    profile: PlayerProfile,
    onSailToIsland: (String) -> Unit,
    onAcceptQuest: (String) -> Unit
) {
    val previewMap = if (LocalInspectionMode.current) painterResource(R.drawable.img_sea_map_banner_1798585759808) else null
    val currentSea = remember(profile.currentIslandId) {
        GameCatalog.islandById(profile.currentIslandId).sea
    }
    var selectedSea by remember(currentSea) { mutableStateOf(currentSea) }
    val secondSeaUnlocked = profile.level >= SECOND_SEA_UNLOCK_LEVEL
    val thirdSeaUnlocked = profile.level >= THIRD_SEA_UNLOCK_LEVEL
    val displayedIslands = remember(selectedSea) {
        when (selectedSea) {
            3 -> GameCatalog.thirdSeaIslands
            2 -> GameCatalog.secondSeaIslands
            else -> GameCatalog.firstSeaIslands
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0C2D57), OceanAbyss)))
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("SEA CHART • MAX LV. $MAX_PLAYER_LEVEL", style = MaterialTheme.typography.headlineSmall, color = TreasureGold)
                Text(
                    text = when (selectedSea) {
                        3 -> "Third Sea • ${GameCatalog.thirdSeaIslands.size} Islands • Lv. $THIRD_SEA_UNLOCK_LEVEL+"
                        2 -> "Second Sea • ${GameCatalog.secondSeaIslands.size} Islands • Lv. 700–1499"
                        else -> "First Sea • ${GameCatalog.firstSeaIslands.size} Islands • Lv. 1–699 (Sea 2 @ Lv. $SECOND_SEA_UNLOCK_LEVEL)"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistMuted
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = { selectedSea = 1 },
                        color = if (selectedSea == 1) SeaTurquoise else OceanCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, if (selectedSea == 1) MistWhite else OceanBorder),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("sea_tab_first")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Sea 1 (${GameCatalog.firstSeaIslands.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                color = if (selectedSea == 1) DarkInk else MistWhite
                            )
                        }
                    }
                    Surface(
                        onClick = { selectedSea = 2 },
                        color = if (selectedSea == 2) TreasureGold else OceanCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, if (selectedSea == 2) MistWhite else OceanBorder),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("sea_tab_second")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (!secondSeaUnlocked) {
                                Icon(
                                    Icons.Rounded.Lock,
                                    contentDescription = "Locked until Lv. $SECOND_SEA_UNLOCK_LEVEL",
                                    tint = if (selectedSea == 2) DarkInk else MistMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                            }
                            Text(
                                text = "Sea 2 (${GameCatalog.secondSeaIslands.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                color = if (selectedSea == 2) DarkInk else MistWhite
                            )
                        }
                    }
                    Surface(
                        onClick = { selectedSea = 3 },
                        color = if (selectedSea == 3) Color(0xFF818CF8) else OceanCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, if (selectedSea == 3) MistWhite else OceanBorder),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("sea_tab_third")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (!thirdSeaUnlocked) {
                                Icon(
                                    Icons.Rounded.Lock,
                                    contentDescription = "Locked until Lv. $THIRD_SEA_UNLOCK_LEVEL",
                                    tint = if (selectedSea == 3) MistWhite else MistMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                            }
                            Text(
                                text = "Sea 3 (${GameCatalog.thirdSeaIslands.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                color = MistWhite
                            )
                        }
                    }
                }
            }
            item {
                val seaLocked = (selectedSea == 2 && !secondSeaUnlocked) || (selectedSea == 3 && !thirdSeaUnlocked)
                val reqLv = if (selectedSea == 3) THIRD_SEA_UNLOCK_LEVEL else SECOND_SEA_UNLOCK_LEVEL
                Surface(
                    color = if (seaLocked) Color(0xFF2B1F2E) else OceanCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (seaLocked) CrimsonFlame else SeaTurquoise),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(
                                text = when {
                                    seaLocked -> "Sea $selectedSea Locked (Lv. $reqLv+)"
                                    selectedSea == 3 -> "Sea 3 (Reworked) • Endgame Ready"
                                    selectedSea == 2 -> "Experienced Captain Ready"
                                    else -> "First Sea • Starter Isle Captain"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (seaLocked) Color(0xFFFFB703) else MistWhite
                            )
                            Text(
                                text = when {
                                    seaLocked -> "Your level: ${profile.level} / $reqLv. Earn higher rewards in Sea ${selectedSea - 1}!"
                                    selectedSea >= 2 -> "Each island has 5 NPCs: Q1, Q2, Q3 Boss, Fruit Dealer & Sea Captain."
                                    else -> "Sail to Starter Isle to speak with the Sea Captain."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MistMuted
                            )
                        }
                        if (selectedSea == 2 && secondSeaUnlocked && currentSea != 2) {
                            Button(
                                onClick = { onSailToIsland("s2_i1") },
                                colors = ButtonDefaults.buttonColors(containerColor = TreasureGold, contentColor = DarkInk),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Enter", fontWeight = FontWeight.Black)
                            }
                        } else if (selectedSea == 3 && thirdSeaUnlocked && currentSea != 3) {
                            Button(
                                onClick = { onSailToIsland("s3_i1") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF818CF8), contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Enter", fontWeight = FontWeight.Black)
                            }
                        } else if (selectedSea == 1 && currentSea != 1) {
                            Button(
                                onClick = { onSailToIsland("starter_isle") },
                                colors = ButtonDefaults.buttonColors(containerColor = SeaTurquoise, contentColor = DarkInk),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Return", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
            item {
                val seaLocked = (selectedSea == 2 && !secondSeaUnlocked) || (selectedSea == 3 && !thirdSeaUnlocked)
                InteractiveSeaChart(
                    islands = displayedIslands,
                    currentIslandId = profile.currentIslandId,
                    seaNumber = selectedSea,
                    seaLocked = seaLocked,
                    onSelectIsland = onSailToIsland
                )
            }
            items(displayedIslands, key = { it.id }) { island ->
                val locked = (island.sea == 2 && !secondSeaUnlocked) || (island.sea == 3 && !thirdSeaUnlocked)
                IslandCard(
                    island = island,
                    isCurrent = profile.currentIslandId == island.id,
                    isLocked = locked,
                    activeQuestId = profile.activeQuestId,
                    onSail = { onSailToIsland(island.id) },
                    onAcceptQuest = onAcceptQuest
                )
            }
        }
    }
}

@Composable
private fun InteractiveSeaChart(
    islands: List<IslandDef>,
    currentIslandId: String,
    seaNumber: Int,
    seaLocked: Boolean,
    onSelectIsland: (String) -> Unit
) {
    val density = LocalDensity.current.density
    val infiniteTransition = rememberInfiniteTransition(label = "sky_bob")
    val bobPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bob_phase"
    )
    val titlePaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val subPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
    }
    val skyTop = when (seaNumber) {
        3 -> Color(0xFF312E81)
        2 -> Color(0xFF1E3A8A)
        else -> Color(0xFF075985)
    }
    val skyBot = when (seaNumber) {
        3 -> Color(0xFFA855F7)
        2 -> Color(0xFF60A5FA)
        else -> Color(0xFF38BDF8)
    }
    val water = when (seaNumber) {
        3 -> Color(0xFF3730A3)
        2 -> Color(0xFF1D4ED8)
        else -> Color(0xFF0284C7)
    }

    Surface(
        color = OceanCard,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, if (seaLocked) CrimsonFlame.copy(alpha = 0.7f) else SeaTurquoise.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth().testTag("interactive_sea_chart")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SEA $seaNumber CHART • TAP ANY ISLAND TO SAIL",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    color = TreasureGold
                )
                Text(
                    text = "${islands.size} Islands",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistMuted
                )
            }
            Spacer(Modifier.height(6.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(292.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            0.0f to skyTop,
                            0.28f to skyBot,
                            0.32f to water,
                            1.0f to Color(0xFF091526)
                        )
                    )
                    .pointerInput(islands) {
                        detectTapGestures { tap ->
                            if (islands.isEmpty()) return@detectTapGestures
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            val padX = 28f * density
                            val padY = 18f * density
                            val usableW = (w - padX * 2f).coerceAtLeast(1f)
                            val usableH = (h - padY * 2f).coerceAtLeast(1f)

                            var bestId: String? = null
                            var bestDist = 40f * density
                            for (isl in islands) {
                                val cx = padX + isl.chartNx * usableW
                                val cy = padY + isl.chartNy * usableH
                                val dist = kotlin.math.hypot(tap.x - cx, tap.y - cy)
                                if (dist < bestDist) {
                                    bestDist = dist
                                    bestId = isl.id
                                }
                            }
                            if (bestId != null) {
                                onSelectIsland(bestId)
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height
                // Subtle compass grid lines + sky/sea horizon at 30% height
                val gridColor = Color(0x1FFFFFFF)
                for (i in 1..4) {
                    val gx = w * i / 5f
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f * density)
                }
                drawLine(gridColor, Offset(0f, h * 0.30f), Offset(w, h * 0.30f), strokeWidth = 1f * density)

                if (islands.isEmpty()) return@Canvas
                val padX = 28f * density
                val padY = 18f * density
                val usableW = (w - padX * 2f).coerceAtLeast(1f)
                val usableH = (h - padY * 2f).coerceAtLeast(1f)

                val orderedIslands = islands.sortedBy { it.minLevel }
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f * density, 5f * density), 0f)
                val routeColor = if (seaLocked) Color(0x33BAE6FD) else Color(0x66E0F2FE)
                for (i in 0 until orderedIslands.size - 1) {
                    val a = orderedIslands[i]
                    val b = orderedIslands[i + 1]
                    val ax = padX + a.chartNx * usableW
                    val ay = padY + a.chartNy * usableH
                    val bx = padX + b.chartNx * usableW
                    val by = padY + b.chartNy * usableH
                    drawLine(
                        color = routeColor,
                        start = Offset(ax, ay),
                        end = Offset(bx, by),
                        strokeWidth = 1.6f * density,
                        pathEffect = dashEffect
                    )
                }

                val nc = drawContext.canvas.nativeCanvas

                orderedIslands.forEachIndexed { idx, isl ->
                    val cx = padX + isl.chartNx * usableW
                    val cy = padY + isl.chartNy * usableH
                    val bob = if (isl.chartDepth == "sky") {
                        kotlin.math.sin(bobPhase + idx * 0.85f) * 3f * density
                    } else {
                        0f
                    }
                    val py = cy + bob
                    val selected = isl.id == currentIslandId
                    val rx = (if (isl.chartDepth == "underwater") 23f else 18f) * density
                    val ry = (if (isl.chartDepth == "underwater") 7f else 8.5f) * density

                    val fillCol = when (isl.chartDepth) {
                        "underwater" -> Color(0xFF0F766E)
                        "sky" -> Color(0xFFE2E8F0)
                        else -> Color(0xFF22C55E)
                    }.let { if (seaLocked) it.copy(alpha = 0.6f) else it }

                    drawOval(
                        color = fillCol,
                        topLeft = Offset(cx - rx, py - ry),
                        size = Size(rx * 2f, ry * 2f)
                    )
                    if (selected) {
                        drawOval(
                            color = Color(0xFFFEF08A),
                            topLeft = Offset(cx - rx, py - ry),
                            size = Size(rx * 2f, ry * 2f),
                            style = Stroke(width = 2.6f * density)
                        )
                    }

                    titlePaint.textSize = (if (selected) 9.8f else 8.8f) * density
                    titlePaint.typeface = Typeface.create(
                        Typeface.DEFAULT,
                        if (selected) Typeface.BOLD else Typeface.NORMAL
                    )
                    titlePaint.color = if (selected) 0xFFFEF08A.toInt() else 0xFFF8FAFC.toInt()
                    nc.drawText("#${idx + 1} ${isl.name}", cx, py - ry - 4f * density, titlePaint)

                    subPaint.textSize = 7.4f * density
                    subPaint.color = 0xFFBAE6FD.toInt()
                    nc.drawText(
                        "${isl.chartDepth.uppercase()} · Lv.${isl.minLevel}+",
                        cx,
                        py + ry + 9f * density,
                        subPaint
                    )
                }
            }
        }
    }
}

@Composable
private fun IslandCard(
    island: IslandDef,
    isCurrent: Boolean,
    isLocked: Boolean,
    activeQuestId: String,
    onSail: () -> Unit,
    onAcceptQuest: (String) -> Unit
) {
    val islandQuests = remember(island.id) { GameCatalog.questsForIsland(island.id) }
    Surface(
        color = OceanCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (isCurrent) 2.dp else 1.dp, if (isCurrent) SeaTurquoise else OceanBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(island.name, style = MaterialTheme.typography.headlineSmall, color = MistWhite)
                    Text(
                        text = if (island.sea >= 2) {
                            "${island.subtitle} • Lv. ${island.minLevel}+ • 5 NPCs"
                        } else {
                            "${island.subtitle} • Rec. LV ${island.minLevel}+"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = island.accentColor
                    )
                }
                Button(
                    onClick = onSail,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            isLocked -> Color(0xFF475569)
                            isCurrent -> HealthGreen
                            else -> SeaTurquoise
                        },
                        contentColor = if (isLocked) MistWhite else DarkInk
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        if (isLocked) Icons.Rounded.Lock else Icons.Rounded.DirectionsBoat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when {
                            isLocked -> "Lv.${if (island.sea == 3) THIRD_SEA_UNLOCK_LEVEL else SECOND_SEA_UNLOCK_LEVEL}+"
                            isCurrent -> "Docked"
                            else -> "Sail"
                        }
                    )
                }
            }
            if (island.npcNames.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "NPCs: ${island.npcNames.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistMuted
                )
            }
            if (island.sea >= 2) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (island.sea == 3) "3 Quests • Endgame Shards & XP" else "3 Quests • Do each ~3× to advance (+~140 Lv)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TreasureGold
                )
            }
            Spacer(Modifier.height(8.dp))
            if (island.sea >= 2) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    islandQuests.forEachIndexed { idx, q ->
                        val active = activeQuestId == q.id
                        val accent = when (idx) {
                            1 -> Color(0xFFFFA726)
                            2 -> CrimsonFlame
                            else -> TreasureGold
                        }
                        Surface(
                            onClick = { onAcceptQuest(q.id) },
                            color = if (active) accent.copy(alpha = 0.25f) else OceanSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) accent else OceanBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "${q.title} (${q.requiredKills} kills)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (idx == 2) Color(0xFFFFB703) else MistWhite
                                    )
                                    Text(
                                        text = "₿ ${formatCompact(q.rewardBeli.toLong())} • ${formatCompact(q.rewardXp.toLong())} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent
                                    )
                                }
                                Text(
                                    text = if (active) "Active" else "Start",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    color = accent
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val mobActive = activeQuestId == "${island.id}_mob"
                    val bossActive = activeQuestId == "${island.id}_boss"
                    Surface(
                        onClick = { onAcceptQuest("${island.id}_mob") },
                        color = if (mobActive) TreasureGold.copy(alpha = 0.25f) else OceanSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (mobActive) TreasureGold else OceanBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${island.enemyName}s", style = MaterialTheme.typography.labelLarge, color = MistWhite)
                            Text("₿ ${island.questRewardBeli} • ${island.questRewardXp} XP", style = MaterialTheme.typography.labelSmall, color = TreasureGold)
                        }
                    }
                    Surface(
                        onClick = { onAcceptQuest("${island.id}_boss") },
                        color = if (bossActive) CrimsonFlame.copy(alpha = 0.28f) else OceanSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (bossActive) CrimsonFlame else OceanBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Boss: ${island.bossName}", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFFB703))
                            Text("₿ ${(island.questRewardBeli * 2.6).toInt()} • Boss", style = MaterialTheme.typography.labelSmall, color = CrimsonFlame)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: PlayerProfile,
    selectedRace: PlayerRace,
    isGuestMode: Boolean,
    onSwitchFaction: (Faction) -> Unit,
    onSelectRace: (PlayerRace) -> Unit,
    onRename: (String) -> Unit,
    onSetGraphicsQuality: (Int) -> Unit,
    onLinkServerAccount: (() -> Unit)? = null,
    onSignOut: () -> Unit
) {
    val faction = Faction.fromRaw(profile.faction)
    var editingName by remember { mutableStateOf(false) }
    var nameInput by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    val previewCrest = if (LocalInspectionMode.current) painterResource(R.drawable.img_captain_crest_1798585758813) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0C2D57), OceanAbyss)))
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("CAPTAIN PROFILE", style = MaterialTheme.typography.headlineLarge, color = TreasureGold)
            }

            item {
                Surface(
                    color = OceanCard,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_captain_crest_1798585758813,
                                contentDescription = stringResource(R.string.cd_captain_crest),
                                placeholder = previewCrest,
                                error = previewCrest,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        if (editingName) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { if (it.length <= 32) nameInput = it },
                                    singleLine = true,
                                    label = { Text("Captain Name") },
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        onRename(nameInput)
                                        editingName = false
                                    },
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text("Save")
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(profile.displayName, style = MaterialTheme.typography.headlineSmall, color = MistWhite)
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    onClick = { editingName = true },
                                    color = OceanSurface,
                                    shape = CircleShape,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Rename captain", tint = SeaTurquoise, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                        Text(
                            text = "${profile.rankTitle} • ${faction.label} • LV ${profile.level}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TreasureGold
                        )
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = HealthGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, HealthGreen.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = if (isGuestMode) SeaTurquoise else HealthGreen, modifier = Modifier.size(16.dp))
                                Text(
                                    text = stringResource(if (isGuestMode) R.string.label_guest_saved else R.string.label_cloud_saved),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isGuestMode) SeaTurquoise else HealthGreen
                                )
                            }
                        }
                    }
                }
            }

            // Faction Toggle
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FactionButton(
                        label = "Pirate",
                        selected = faction == Faction.PIRATE,
                        color = CrimsonFlame,
                        modifier = Modifier.weight(1f)
                    ) { onSwitchFaction(Faction.PIRATE) }
                    FactionButton(
                        label = "Marine",
                        selected = faction == Faction.MARINE,
                        color = SeaTurquoise,
                        modifier = Modifier.weight(1f)
                    ) { onSwitchFaction(Faction.MARINE) }
                }
            }

            // Race & V3 Selector
            item {
                Surface(
                    color = OceanCard,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, OceanBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("RACE & V3 ABILITY", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = TreasureGold)
                            Text(selectedRace.v3Name, style = MaterialTheme.typography.labelSmall, color = SeaTurquoise)
                        }
                        val rows = PlayerRace.entries.chunked(3)
                        rows.forEach { rowRaces ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowRaces.forEach { race ->
                                    val selected = race == selectedRace
                                    Surface(
                                        onClick = { onSelectRace(race) },
                                        color = if (selected) TreasureGold else OceanSurface,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, if (selected) MistWhite else OceanBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("race_${race.name.lowercase()}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = race.label,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                                color = if (selected) DarkInk else MistWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = "Tap [T] in combat: ${selectedRace.passiveHint}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistMuted
                        )
                    }
                }
            }

            // Graphics Quality (1 - 10)
            item {
                Surface(
                    color = OceanCard,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, OceanBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("GRAPHICS QUALITY (1 - 10)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = TreasureGold)
                            val curQ = profile.graphicsQuality.toInt()
                            val label = when {
                                curQ <= 3 -> "Pixel Block (Performance)"
                                curQ >= 8 -> "Anime Style (High Quality)"
                                else -> "Balanced"
                            }
                            Text("$curQ/10 · $label", style = MaterialTheme.typography.labelSmall, color = SeaTurquoise)
                        }
                        val levels = (1..10).toList().chunked(5)
                        levels.forEach { rowLevels ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowLevels.forEach { lvl ->
                                    val selected = profile.graphicsQuality.toInt() == lvl
                                    Surface(
                                        onClick = { onSetGraphicsQuality(lvl) },
                                        color = if (selected) TreasureGold else OceanSurface,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (selected) MistWhite else OceanBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .testTag("graphics_lvl_$lvl")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$lvl",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                                color = if (selected) DarkInk else MistWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = "1 = Low poly pixel blocks (maximum FPS), 10 = Full Anime Shaders & Visuals.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistMuted
                        )
                    }
                }
            }

            // Career Stats Grid
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val repSuffix = if (profile.bountyBuffPct > 0) " (+${profile.bountyBuffPct}%)" else ""
                    SummaryMetric("${profile.reputationLabel}$repSuffix", "★ ${formatCompact(profile.bounty)}", TreasureGold, Modifier.weight(1f))
                    SummaryMetric("Beli", "₿ ${formatCompact(profile.beli)}", HealthGreen, Modifier.weight(1f))
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryMetric("Foes Defeated", "${profile.enemiesDefeated}", SeaTurquoise, Modifier.weight(1f))
                    SummaryMetric("Bosses Slain", "${profile.bossesDefeated}", Color(0xFFC77DFF), Modifier.weight(1f))
                }
            }

            if (isGuestMode && onLinkServerAccount != null) {
                item {
                    Button(
                        onClick = onLinkServerAccount,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HealthGreen,
                            contentColor = DarkInk
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("link_server_account_button")
                    ) {
                        Icon(Icons.Rounded.CloudDone, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Sign In & Save to Server Account",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, CrimsonFlame),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CrimsonFlame)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(if (isGuestMode) R.string.action_back_to_sign_in else R.string.action_sign_out),
                        color = CrimsonFlame,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun FactionButton(
    label: String,
    selected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (selected) color.copy(alpha = 0.28f) else OceanCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) color else OceanBorder),
        modifier = modifier.height(54.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selected) {
                Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(label, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = if (selected) color else MistMuted)
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    Surface(
        color = OceanCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, OceanBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MistMuted)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = tint)
        }
    }
}
