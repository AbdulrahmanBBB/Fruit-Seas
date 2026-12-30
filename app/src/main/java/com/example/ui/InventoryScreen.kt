package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.FightingStyleDef
import com.example.game.FruitDef
import com.example.game.GameCatalog
import com.example.game.GunDef
import com.example.game.PlayerProfile
import com.example.game.SwordDef

private enum class ItemsTab(val label: String, val emptyName: String, val testTag: String) {
    FRUITS("Fruits", "fruits", "inv_tab_fruits"),
    SWORDS("Swords", "swords", "inv_tab_swords"),
    GUNS("Guns", "guns", "inv_tab_guns"),
    STYLES("Fighting Styles", "fighting styles", "inv_tab_styles")
}

private val ModalBackdrop = Color(0xCC020617)
private val ModalPanelBg = Color(0xFF111827)
private val ModalGold = Color(0xFFFACC15)
private val ModalCloseRed = Color(0xFFEF4444)
private val ModalSubtitle = Color(0xFF94A3B8)
private val TabInactiveBg = Color(0xFF334155)
private val TabInactiveText = Color(0xFFF8FAFC)
private val TabActiveText = Color(0xFF111827)
private val CardBg = Color(0xFF1E293B)
private val CardBorderDefault = Color(0xFF334155)
private val EquippedGreen = Color(0xFF22C55E)
private val EquippedGreenText = Color(0xFF052E16)
private val EquipBlue = Color(0xFF2563EB)
private val SwordSwatch = Color(0xFFE2E8F0)
private val GunSwatch = Color(0xFFF59E0B)
private val StyleSwatch = Color(0xFF38BDF8)

@Composable
fun InventoryScreen(
    profile: PlayerProfile,
    equippedGunId: String,
    ownedGunIds: Set<String>,
    gunMastery: Map<String, Int>,
    ownedStyleIds: Set<String>,
    onEquipFruit: (FruitDef) -> Unit,
    onEquipSword: (SwordDef) -> Unit,
    onEquipGun: (GunDef) -> Unit,
    onEquipStyle: (FightingStyleDef) -> Unit,
    onClose: () -> Unit
) {
    var activeTab by remember { mutableStateOf(ItemsTab.FRUITS) }

    val ownedFruits = remember(profile.ownedFruitIds) {
        GameCatalog.fruits.filter { it.id in profile.ownedFruitIds }
    }
    val ownedSwords = remember(profile.ownedSwordIds) {
        GameCatalog.swords.filter { it.id in profile.ownedSwordIds || it.id == "cutlass" }
    }
    val ownedGuns = remember(ownedGunIds) {
        GameCatalog.guns.filter { it.id in ownedGunIds || it.id == "flintlock" }
    }
    val ownedStyles = remember(ownedStyleIds) {
        GameCatalog.fightingStyles.filter { it.id in ownedStyleIds || it.id == "combat" }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(ModalBackdrop)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Surface(
            color = ModalPanelBg,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(3.dp, ModalGold),
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Items (Owned Inventory)",
                            color = ModalGold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Equip owned gear only — use Shop to buy or roll.",
                            color = ModalSubtitle,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        onClick = onClose,
                        color = ModalCloseRed,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("items_close_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = "Close",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Category tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ItemsTab.entries.forEach { tab ->
                        val active = activeTab == tab
                        Surface(
                            onClick = { activeTab = tab },
                            color = if (active) ModalGold else TabInactiveBg,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag(tab.testTag)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Text(
                                    text = tab.label,
                                    color = if (active) TabActiveText else TabInactiveText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Owned-only responsive grid
                val isEmpty = when (activeTab) {
                    ItemsTab.FRUITS -> ownedFruits.isEmpty()
                    ItemsTab.SWORDS -> ownedSwords.isEmpty()
                    ItemsTab.GUNS -> ownedGuns.isEmpty()
                    ItemsTab.STYLES -> ownedStyles.isEmpty()
                }

                if (isEmpty) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = "No owned ${activeTab.emptyName} yet.",
                            color = ModalSubtitle,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 155.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 6.dp, end = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (activeTab) {
                            ItemsTab.FRUITS -> {
                                items(ownedFruits, key = { it.id }) { fruit ->
                                    val isEq = profile.equippedFruitId == fruit.id
                                    val mastery = profile.masteryForFruit(fruit.id)
                                    val shardTier = profile.fruitShardUpgrades[fruit.id]?.toInt() ?: 0
                                    val awakened = fruit.id in profile.awakenedFruitIds
                                    val estM1 = GameCatalog.estimateFruitM1Damage(
                                        fruit = fruit,
                                        fruitStat = profile.fruitStat,
                                        mastery = mastery,
                                        awakened = awakened,
                                        shardTier = shardTier
                                    )
                                    val mMultPct = ((GameCatalog.fruitMasteryDamageMult(mastery) - 1f) * 100f).toInt()
                                    OwnedItemCard(
                                        swatch = fruit.elementColor,
                                        name = fruit.name,
                                        meta = "${fruit.rarity.label} · M$mastery",
                                        statLine = "M1 DMG $estM1 · +${(profile.fruitStat * 7.2f).toInt()} Stat${if (mMultPct > 0) " (+${mMultPct}% M)" else ""}",
                                        equipped = isEq,
                                        testTag = "owned_fruit_${fruit.id}",
                                        leading = {
                                            StylizedFruitIcon(
                                                fruit = fruit,
                                                size = 34.dp,
                                                locked = false
                                            )
                                        },
                                        onEquip = { onEquipFruit(fruit) }
                                    )
                                }
                            }
                            ItemsTab.SWORDS -> {
                                items(ownedSwords, key = { it.id }) { sword ->
                                    val isEq = profile.equippedSwordId == sword.id
                                    val mastery = profile.masteryForSword(sword.id)
                                    OwnedItemCard(
                                        swatch = SwordSwatch,
                                        name = sword.name,
                                        meta = "Melee Sword · M$mastery",
                                        equipped = isEq,
                                        testTag = "owned_sword_${sword.id}",
                                        onEquip = { onEquipSword(sword) }
                                    )
                                }
                            }
                            ItemsTab.GUNS -> {
                                items(ownedGuns, key = { it.id }) { gun ->
                                    val isEq = equippedGunId == gun.id
                                    val mastery = gunMastery[gun.id] ?: 1
                                    OwnedItemCard(
                                        swatch = GunSwatch,
                                        name = gun.name,
                                        meta = "Ranged Gun · M$mastery",
                                        equipped = isEq,
                                        testTag = "owned_gun_${gun.id}",
                                        onEquip = { onEquipGun(gun) }
                                    )
                                }
                            }
                            ItemsTab.STYLES -> {
                                items(ownedStyles, key = { it.id }) { style ->
                                    val isEq = profile.activeFightingStyle == style.id
                                    OwnedItemCard(
                                        swatch = StyleSwatch,
                                        name = style.name,
                                        meta = "Fighting Style",
                                        equipped = isEq,
                                        testTag = "owned_style_${style.id}",
                                        onEquip = { onEquipStyle(style) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnedItemCard(
    swatch: Color,
    name: String,
    meta: String,
    equipped: Boolean,
    testTag: String,
    statLine: String? = null,
    leading: (@Composable () -> Unit)? = null,
    onEquip: () -> Unit
) {
    Surface(
        color = CardBg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(2.dp, if (equipped) EquippedGreen else CardBorderDefault),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(swatch)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (leading != null) {
                    leading()
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        color = TabInactiveText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = meta,
                        color = ModalSubtitle,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (statLine != null) {
                        Text(
                            text = statLine,
                            color = ModalGold,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Button(
                onClick = onEquip,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (equipped) EquippedGreen else EquipBlue,
                    contentColor = if (equipped) EquippedGreenText else Color.White
                ),
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(
                    text = if (equipped) "Equipped" else "Equip",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}
