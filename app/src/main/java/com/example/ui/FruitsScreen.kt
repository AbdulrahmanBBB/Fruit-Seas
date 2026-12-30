package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SportsMartialArts
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.FightingStyleDef
import com.example.game.FruitDef
import com.example.game.FruitRollRecord
import com.example.game.GameCatalog
import com.example.game.PlayerProfile
import com.example.game.SwordDef
import com.example.game.UiState
import com.example.ui.theme.DarkInk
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
fun FruitsScreen(
    profile: PlayerProfile,
    fragments: Long,
    shards: Long,
    awakenedFruitIds: Set<String>,
    fruitShardUpgrades: Map<String, Int>,
    venomForm: Int,
    raidActive: Boolean,
    raidWave: Int,
    rollHistoryState: UiState<List<FruitRollRecord>>,
    isRolling: Boolean,
    lastRolledFruit: FruitDef?,
    equippedGunId: String,
    ownedGunIds: Set<String>,
    gunMastery: Map<String, Int>,
    onRollFruit: () -> Unit,
    onDismissRoll: () -> Unit,
    onEquipFruit: (String) -> Unit,
    onBuyOrEquipFruit: (FruitDef) -> Unit,
    onAwakenFruit: () -> Unit,
    onShardUpgrade: () -> Unit,
    onCycleVenomForm: () -> Unit,
    onStartRaid: () -> Unit,
    onBuyOrEquipSword: (SwordDef) -> Unit,
    onBuyOrEquipGun: (com.example.game.GunDef) -> Unit,
    onBuyOrEquipStyle: (FightingStyleDef) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Fruits, 1 = Swords, 2 = Guns, 3 = Styles
    var fruitFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Owned, 2 = Mythical, 3 = Legendary
    val rollCost = GameCatalog.fruitRollCost(profile.level)
    val previewShrine = if (LocalInspectionMode.current) painterResource(R.drawable.img_fruit_shrine_1798585759433) else null
    val equippedDef = GameCatalog.fruitById(profile.equippedFruitId)
    val equippedAwakened = profile.equippedFruitId in awakenedFruitIds
    val equippedShardTier = fruitShardUpgrades[profile.equippedFruitId] ?: 0
    val displayedFruits = remember(fruitFilter, profile.ownedFruitIds) {
        when (fruitFilter) {
            1 -> GameCatalog.fruits.filter { it.id in profile.ownedFruitIds }
            2 -> GameCatalog.fruits.filter { it.rarity == com.example.game.FruitRarity.MYTHICAL }
            3 -> GameCatalog.fruits.filter { it.rarity == com.example.game.FruitRarity.LEGENDARY }
            else -> GameCatalog.fruits
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0C2D57), OceanAbyss))
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("FRUIT DEALER & ARMORY", style = MaterialTheme.typography.headlineLarge, color = TreasureGold)
                        Text("Buy or roll sea fruits & master your blades", style = MaterialTheme.typography.bodyMedium, color = MistMuted)
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            color = OceanCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "₿ ${formatCompact(profile.beli)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TreasureGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = OceanCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BloxFruitPurple.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "ƒ ${formatCompact(fragments)} • ◆ $shards",
                                style = MaterialTheme.typography.labelLarge,
                                color = BloxFruitPurple,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Sub-tab selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArmoryTabChip("Fruits", subTab == 0, Modifier.weight(1f)) { subTab = 0 }
                    ArmoryTabChip("Swords", subTab == 1, Modifier.weight(1f)) { subTab = 1 }
                    ArmoryTabChip("Guns", subTab == 2, Modifier.weight(1f)) { subTab = 2 }
                    ArmoryTabChip("Styles", subTab == 3, Modifier.weight(1f)) { subTab = 3 }
                }
            }

            when (subTab) {
                0 -> {
                    // Gacha Shrine Hero Card
                    item {
                        Surface(
                            color = OceanCard,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, TreasureGold.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                                ) {
                                    AsyncImage(
                                        model = R.drawable.img_fruit_shrine_1798585759433,
                                        contentDescription = stringResource(R.string.cd_fruit_shrine),
                                        placeholder = previewShrine,
                                        error = previewShrine,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color(0xCC0A2240))
                                                )
                                            )
                                    )
                                    Text(
                                        text = "MYTHICAL CHANCE • 4%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFE0AAFF),
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(12.dp)
                                    )
                                }
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Gacha Fruit Shrine",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MistWhite
                                    )
                                    Text(
                                        text = "Roll a random Elemental, Natural, or Beast Sea Fruit using Beli. Duplicate fruits stay in your collection.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MistMuted
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = onRollFruit,
                                        enabled = !isRolling,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = TreasureGold,
                                            contentColor = DarkInk
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("roll_fruit_button")
                                    ) {
                                        if (isRolling) {
                                            CircularProgressIndicator(Modifier.size(22.dp), color = DarkInk, strokeWidth = 2.5.dp)
                                            Spacer(Modifier.width(8.dp))
                                            Text("Rolling the Seas...", style = MaterialTheme.typography.titleMedium)
                                        } else {
                                            Icon(Icons.Rounded.Casino, contentDescription = null)
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = "Roll Random Fruit  •  ₿ $rollCost",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Raid & Fruit Awakening Card
                    item {
                        Surface(
                            color = OceanCard,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.5.dp, BloxFruitPurple.copy(alpha = 0.8f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("RAID, AWAKENING & SHARDS", style = MaterialTheme.typography.titleMedium, color = BloxFruitPurple)
                                Text(
                                    text = "5-Wave Raid costs 250ƒ (+1,000ƒ & +5◆ on clear). Awaken for 500ƒ (1.35× DMG). Upgrade with 3◆ (+15% DMG/tier).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistMuted
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = onStartRaid,
                                        colors = ButtonDefaults.buttonColors(containerColor = BloxFruitPurple, contentColor = DarkInk),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("start_raid_button")
                                    ) {
                                        Text(
                                            text = if (raidActive) "Wave $raidWave/5" else "Raid (250ƒ)",
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                    Button(
                                        onClick = onAwakenFruit,
                                        enabled = equippedDef != null && !equippedAwakened,
                                        colors = ButtonDefaults.buttonColors(containerColor = TreasureGold, contentColor = DarkInk),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("awaken_fruit_button")
                                    ) {
                                        Text(
                                            text = if (equippedAwakened) "Awakened ✓" else "Awaken (500ƒ)",
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = onShardUpgrade,
                                        enabled = equippedDef != null,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF84CC16), contentColor = DarkInk),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("shard_upgrade_button")
                                    ) {
                                        Text(
                                            text = "Shard +${equippedShardTier + 1} (3◆)",
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                    if (profile.equippedFruitId == "venom") {
                                        val vName = if (venomForm == 1) "Crawler" else "Hydra"
                                        Button(
                                            onClick = onCycleVenomForm,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4D7C0F), contentColor = Color.White),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("fruits_venom_form_button")
                                        ) {
                                            Text("Form: $vName", fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Fruit Rarity Filter Row for all 40 Fruits
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ArmoryTabChip("All (${GameCatalog.fruits.size})", fruitFilter == 0, Modifier.weight(1f)) { fruitFilter = 0 }
                            ArmoryTabChip("Owned", fruitFilter == 1, Modifier.weight(1f)) { fruitFilter = 1 }
                            ArmoryTabChip("Mythic", fruitFilter == 2, Modifier.weight(1f)) { fruitFilter = 2 }
                            ArmoryTabChip("Legend", fruitFilter == 3, Modifier.weight(1f)) { fruitFilter = 3 }
                        }
                    }

                    // Fruit Collection
                    items(displayedFruits, key = { it.id }) { fruit ->
                        val owned = fruit.id in profile.ownedFruitIds
                        val equipped = profile.equippedFruitId == fruit.id
                        val awakened = fruit.id in awakenedFruitIds
                        val shardTier = fruitShardUpgrades[fruit.id] ?: 0
                        val mastery = profile.masteryForFruit(fruit.id)
                        val unlockCost = GameCatalog.fruitUnlockCost(fruit)
                        FruitCard(
                            fruit = fruit,
                            owned = owned,
                            equipped = equipped,
                            awakened = awakened,
                            shardTier = shardTier,
                            mastery = mastery,
                            fruitStat = profile.fruitStat,
                            priceBeli = unlockCost,
                            canAfford = profile.beli >= unlockCost,
                            onEquip = { onEquipFruit(fruit.id) },
                            onBuy = { onBuyOrEquipFruit(fruit) }
                        )
                    }

                    // Roll History
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = SeaTurquoise, modifier = Modifier.size(18.dp))
                            Text("Recent Rolls", style = MaterialTheme.typography.titleMedium, color = MistWhite)
                        }
                    }
                    when (rollHistoryState) {
                        is UiState.Loading -> item {
                            Text("Loading cloud roll history...", style = MaterialTheme.typography.bodyMedium, color = MistMuted)
                        }
                        is UiState.Error -> item {
                            Text(rollHistoryState.message, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFFF6B6B))
                        }
                        is UiState.Success -> {
                            if (rollHistoryState.data.isEmpty()) {
                                item {
                                    Text("No rolls yet. Try your luck at the Shrine above!", style = MaterialTheme.typography.bodyMedium, color = MistMuted)
                                }
                            } else {
                                items(rollHistoryState.data.take(6)) { rec ->
                                    val def = GameCatalog.fruitById(rec.fruitId)
                                    Surface(
                                        color = OceanSurface,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, (def?.rarity?.color ?: OceanBorder).copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (def != null) {
                                                    StylizedFruitIcon(fruit = def, size = 30.dp)
                                                }
                                                Text(
                                                    text = def?.name ?: rec.fruitId,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = def?.elementColor ?: MistWhite
                                                )
                                            }
                                            Text(
                                                text = "${rec.rarity} • ₿ ${rec.costBeli}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MistMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    items(GameCatalog.swords, key = { it.id }) { sword ->
                        val owned = sword.id in profile.ownedSwordIds
                        val equipped = profile.equippedSwordId == sword.id
                        SwordCard(
                            sword = sword,
                            owned = owned,
                            equipped = equipped,
                            mastery = profile.masteryForSword(sword.id),
                            canAfford = profile.beli >= sword.priceBeli,
                            onAction = { onBuyOrEquipSword(sword) }
                        )
                    }
                }

                2 -> {
                    items(GameCatalog.guns, key = { it.id }) { gun ->
                        val owned = gun.id in ownedGunIds || gun.priceBeli == 0
                        val equipped = equippedGunId == gun.id
                        GunCard(
                            gun = gun,
                            owned = owned,
                            equipped = equipped,
                            mastery = gunMastery[gun.id] ?: 1,
                            canAfford = profile.beli >= gun.priceBeli,
                            onAction = { onBuyOrEquipGun(gun) }
                        )
                    }
                }

                3 -> {
                    items(GameCatalog.fightingStyles, key = { it.id }) { style ->
                        val equipped = profile.activeFightingStyle == style.id
                        StyleCard(
                            style = style,
                            equipped = equipped,
                            canAfford = profile.beli >= style.priceBeli,
                            onAction = { onBuyOrEquipStyle(style) }
                        )
                    }
                }
            }
        }

        // Gacha Reveal Dialog
        if (lastRolledFruit != null) {
            AlertDialog(
                onDismissRequest = onDismissRoll,
                containerColor = OceanCard,
                titleContentColor = lastRolledFruit.rarity.color,
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stars,
                            contentDescription = null,
                            tint = lastRolledFruit.rarity.color,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${lastRolledFruit.rarity.label.uppercase()} PULL!",
                            style = MaterialTheme.typography.headlineLarge,
                            color = lastRolledFruit.rarity.color
                        )
                    }
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StylizedFruitIcon(
                            fruit = lastRolledFruit,
                            size = 92.dp,
                            animateBob = true
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${lastRolledFruit.name} Fruit",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MistWhite
                        )
                        Text(
                            text = "${lastRolledFruit.category.label} • ${lastRolledFruit.subtitle}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onEquipFruit(lastRolledFruit.id)
                            onDismissRoll()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = lastRolledFruit.elementColor,
                            contentColor = DarkInk
                        )
                    ) {
                        Text("Eat Now!")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismissRoll) {
                        Text("Store", color = MistWhite)
                    }
                }
            )
        }
    }
}

@Composable
private fun ArmoryTabChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) SeaTurquoise else OceanCard, label = "armory_tab")
    Surface(
        onClick = onClick,
        color = bg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (selected) SeaTurquoise else OceanBorder),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) DarkInk else MistWhite
            )
        }
    }
}

@Composable
private fun FruitCard(
    fruit: FruitDef,
    owned: Boolean,
    equipped: Boolean,
    awakened: Boolean,
    shardTier: Int,
    mastery: Int,
    fruitStat: Long,
    priceBeli: Long,
    canAfford: Boolean,
    onEquip: () -> Unit,
    onBuy: () -> Unit
) {
    val estM1 = GameCatalog.estimateFruitM1Damage(
        fruit = fruit,
        fruitStat = fruitStat,
        mastery = mastery,
        awakened = awakened,
        shardTier = shardTier
    )
    val masteryPct = ((GameCatalog.fruitMasteryDamageMult(mastery) - 1f) * 100f).toInt()
    Surface(
        color = OceanCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) fruit.elementColor else OceanBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    StylizedFruitIcon(
                        fruit = fruit,
                        size = 52.dp,
                        locked = !owned
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        val badges = buildString {
                            if (awakened) append(" [AWK]")
                            if (shardTier > 0) append(" [+$shardTier]")
                        }
                        Text(
                            text = "${fruit.name}$badges • ${fruit.rarity.label}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (owned) fruit.elementColor else MistMuted
                        )
                        Text(
                            text = "${fruit.category.label} • ${fruit.subtitle}" + if (owned) " • M$mastery" else " • ₿ ${formatCompact(priceBeli)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistMuted
                        )
                        Text(
                            text = "M1 DMG: $estM1 • +${(fruitStat * 7.2f).toInt()} Fruit Stat" + if (masteryPct > 0) " • +$masteryPct% M" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = TreasureGold
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                if (equipped) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = HealthGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Active", style = MaterialTheme.typography.labelLarge, color = HealthGreen)
                    }
                } else if (owned) {
                    Button(
                        onClick = onEquip,
                        colors = ButtonDefaults.buttonColors(containerColor = fruit.elementColor, contentColor = DarkInk),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("eat_fruit_${fruit.id}")
                    ) {
                        Text("Eat")
                    }
                } else {
                    Button(
                        onClick = onBuy,
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TreasureGold,
                            contentColor = DarkInk,
                            disabledContainerColor = OceanSurface,
                            disabledContentColor = MistMuted
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("buy_fruit_${fruit.id}")
                    ) {
                        Text(
                            text = "Buy ₿ ${formatCompact(priceBeli)}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                fruit.skills.forEach { sk ->
                    val unlocked = owned && mastery >= sk.masteryRequired
                    Surface(
                        color = if (unlocked) OceanSurface else Color(0x66061529),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(sk.key, style = MaterialTheme.typography.labelMedium, color = if (unlocked) sk.color else MistMuted)
                            Text(
                                text = "M${sk.masteryRequired}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) MistWhite else MistMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwordCard(
    sword: SwordDef,
    owned: Boolean,
    equipped: Boolean,
    mastery: Int,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    Surface(
        color = OceanCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) sword.slashColor else OceanBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${sword.name} (${sword.rarity.label})", style = MaterialTheme.typography.titleMedium, color = sword.slashColor)
                Text(sword.description, style = MaterialTheme.typography.bodyMedium, color = MistMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "DMG ${sword.baseDamage.toInt()} • M$mastery",
                    style = MaterialTheme.typography.labelSmall,
                    color = TreasureGold
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onAction,
                enabled = equipped || owned || canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        equipped -> HealthGreen
                        owned -> SeaTurquoise
                        else -> TreasureGold
                    },
                    contentColor = DarkInk
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    when {
                        equipped -> "Active"
                        owned -> "Equip"
                        else -> "₿ ${formatCompact(sword.priceBeli.toLong())}"
                    }
                )
            }
        }
    }
}

@Composable
private fun StyleCard(
    style: FightingStyleDef,
    equipped: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    Surface(
        color = OceanCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) style.accentColor else OceanBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SportsMartialArts, contentDescription = null, tint = style.accentColor, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(style.name, style = MaterialTheme.typography.titleMedium, color = style.accentColor)
                    Text(style.description, style = MaterialTheme.typography.bodyMedium, color = MistMuted)
                    Text("Base DMG ${style.baseDamage.toInt()}", style = MaterialTheme.typography.labelSmall, color = TreasureGold)
                }
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onAction,
                enabled = equipped || style.priceBeli == 0 || canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (equipped) HealthGreen else TreasureGold,
                    contentColor = DarkInk
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    when {
                        equipped -> "Active"
                        style.priceBeli == 0 -> "Use"
                        else -> "₿ ${formatCompact(style.priceBeli.toLong())}"
                    }
                )
            }
        }
    }
}

@Composable
private fun GunCard(
    gun: com.example.game.GunDef,
    owned: Boolean,
    equipped: Boolean,
    mastery: Int,
    canAfford: Boolean,
    onAction: () -> Unit
) {
    Surface(
        color = OceanCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) gun.bulletColor else OceanBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${gun.name} (${gun.rarity.label})", style = MaterialTheme.typography.titleMedium, color = gun.bulletColor)
                Text(gun.description, style = MaterialTheme.typography.bodyMedium, color = MistMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "DMG ${gun.baseDamage.toInt()} • M$mastery",
                    style = MaterialTheme.typography.labelSmall,
                    color = TreasureGold
                )
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onAction,
                enabled = equipped || owned || canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        equipped -> HealthGreen
                        owned -> SeaTurquoise
                        else -> TreasureGold
                    },
                    contentColor = DarkInk
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    when {
                        equipped -> "Active"
                        owned -> "Equip"
                        else -> "₿ ${formatCompact(gun.priceBeli.toLong())}"
                    }
                )
            }
        }
    }
}
