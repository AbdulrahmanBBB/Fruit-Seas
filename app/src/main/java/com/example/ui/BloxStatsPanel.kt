package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.PlayerProfile

// Exact screenshot palette for the classic Blox Fruits STATS window
internal val BloxYellow = Color(0xFFFFE02B)
internal val BloxYellowDark = Color(0xFFD9AE00)
internal val BloxCharcoal = Color(0xE0141414)
internal val BloxMeleePink = Color(0xFFF46A6A)
internal val BloxDefenseBlue = Color(0xFF4C9AFF)
internal val BloxSwordGreen = Color(0xFF6EEB52)
internal val BloxFruitPurple = Color(0xFFC084FC)
internal val BloxCloseRed = Color(0xFFDC2626)

/**
 * Iconic Blox Fruits STATS panel matching the classic Roblox layout:
 * - "Race: Human" label above top-left
 * - Red X tab protruding at top-right corner
 * - Black/gold framed table with step-size box ("1"), colored stat names, yellow "+" buttons
 * - Footer with "Available Points: X" and yellow "Refund" button
 */
@Composable
fun BloxStatsPanel(
    profile: PlayerProfile,
    onAllocate: (String, Int) -> Unit,
    onResetStats: () -> Unit,
    onClose: (() -> Unit)? = null,
    raceName: String? = null,
    modifier: Modifier = Modifier
) {
    val stepChoices = remember { intArrayOf(1, 5, 10) }
    var stepIdx by remember { mutableIntStateOf(0) }
    val stepAmount = stepChoices[stepIdx]

    Box(modifier = modifier.widthIn(max = 336.dp).fillMaxWidth()) {
        // Race label sitting cleanly on top-left outside the gold frame
        Text(
            text = "Race: ${raceName ?: "Human"}",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 4.dp)
        )

        // Protruding Red X close tab at top-right
        if (onClose != null) {
            Surface(
                onClick = onClose,
                color = BloxCloseRed,
                border = BorderStroke(1.5.dp, Color(0xFF4A0A0A)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 6.dp)
                    .size(width = 48.dp, height = 24.dp)
                    .testTag("close_stats_popup_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "X",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }

        // Main Charcoal Box with crisp Golden-Yellow border
        Column(
            modifier = Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
                .background(BloxCharcoal)
                .border(2.5.dp, BloxYellow)
        ) {
            // Header: "STATS" + white step-multiplier box ("1")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xEE0D0D0D))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "STATS",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
                Surface(
                    onClick = { stepIdx = (stepIdx + 1) % stepChoices.size },
                    color = Color(0xFFF5F5E9),
                    border = BorderStroke(1.5.dp, Color(0xFF333333)),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(width = 48.dp, height = 30.dp)
                        .testTag("stat_step_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$stepAmount",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F2937),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.5.dp, color = BloxYellowDark)

            BloxStatRow(
                label = "Melee",
                labelColor = BloxMeleePink,
                level = profile.meleeStat,
                canSpend = profile.statPoints > 0,
                onPlus = { onAllocate("melee", stepAmount.coerceAtMost(profile.statPoints.toInt())) }
            )
            HorizontalDivider(thickness = 1.dp, color = Color(0x99FFE02B))

            BloxStatRow(
                label = "Defense",
                labelColor = BloxDefenseBlue,
                level = profile.defenseStat,
                canSpend = profile.statPoints > 0,
                onPlus = { onAllocate("defense", stepAmount.coerceAtMost(profile.statPoints.toInt())) }
            )
            HorizontalDivider(thickness = 1.dp, color = Color(0x99FFE02B))

            BloxStatRow(
                label = "Sword",
                labelColor = BloxSwordGreen,
                level = profile.swordStat,
                canSpend = profile.statPoints > 0,
                onPlus = { onAllocate("sword", stepAmount.coerceAtMost(profile.statPoints.toInt())) }
            )
            HorizontalDivider(thickness = 1.dp, color = Color(0x99FFE02B))

            BloxStatRow(
                label = "Blox Fruit",
                labelColor = BloxFruitPurple,
                level = profile.fruitStat,
                canSpend = profile.statPoints > 0,
                subtitle = "+${(profile.fruitStat * 7.2f).toInt()} M1 · +${(profile.fruitStat * 8.6f).toInt()} Skill DMG",
                onPlus = { onAllocate("fruit", stepAmount.coerceAtMost(profile.statPoints.toInt())) }
            )
            HorizontalDivider(thickness = 1.5.dp, color = BloxYellowDark)

            // Footer: "Available Points: X" + bright Yellow "Refund" button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xEE0D0D0D))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Available Points: ${profile.statPoints}",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Surface(
                    onClick = onResetStats,
                    color = BloxYellow,
                    border = BorderStroke(1.5.dp, Color(0xFF423200)),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("refund_stats_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    ) {
                        Text(
                            text = "Refund",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF141414)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BloxStatRow(
    label: String,
    labelColor: Color,
    level: Long,
    canSpend: Boolean,
    subtitle: String? = null,
    onPlus: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = label,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = labelColor
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFCBD5E1)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Lv. $level",
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Spacer(Modifier.width(10.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clickable(enabled = canSpend, onClick = onPlus)
                    .testTag("stat_plus_${label.lowercase().replace(" ", "_")}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 36.dp, height = 34.dp)
                        .background(
                            if (canSpend) BloxYellow else Color(0xFF7D6E18),
                            RoundedCornerShape(3.dp)
                        )
                        .border(1.5.dp, Color(0xFF332800), RoundedCornerShape(3.dp))
                ) {
                    Text(
                        text = "+",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF111111)
                    )
                }
            }
        }
    }
}
