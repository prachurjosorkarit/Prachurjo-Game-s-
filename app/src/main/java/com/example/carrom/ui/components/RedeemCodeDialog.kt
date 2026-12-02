package com.example.carrom.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.carrom.model.CareerProfile
import com.example.carrom.model.CarromRedeemCatalog
import com.example.carrom.model.RedeemCategory
import com.example.carrom.model.RedeemCodeSpec
import com.example.carrom.ui.theme.CarromColors
import com.example.carrom.ui.theme.OxaniumNumFont
import com.example.carrom.ui.theme.clubCardSurface

@Composable
fun RedeemCodeDialog(
    career: CareerProfile,
    onRedeemCode: (String) -> Boolean,
    onDismiss: () -> Unit,
) {
    var codeInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(RedeemCategory.UNLIMITED) }

    val filteredCodes = remember(selectedCategory) {
        CarromRedeemCatalog.allCodes.filter { it.category == selectedCategory }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.86f)
                .clubCardSurface(shape = RoundedCornerShape(26.dp), highlightBorder = true)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(CarromColors.Amber.copy(alpha = 0.20f))
                            .border(1.dp, CarromColors.Amber, RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Redeem,
                            contentDescription = "Redeem Codes",
                            tint = CarromColors.Amber,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "REDEEM CODE VAULT",
                            style = MaterialTheme.typography.titleLarge,
                            color = CarromColors.TextPrimary,
                        )
                        Text(
                            text = "${career.redeemedCodes.size} / ${CarromRedeemCatalog.allCodes.size} Offline Codes Claimed",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = OxaniumNumFont),
                            color = CarromColors.Gold,
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CarromColors.SurfaceCard)
                        .testTag("redeem_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Redeem Center",
                        tint = CarromColors.TextSecondary,
                    )
                }
            }

            // VIP Unlimited Coins Status Strip
            if (career.unlimitedCoins) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    CarromColors.Amber.copy(alpha = 0.24f),
                                    CarromColors.Emerald.copy(alpha = 0.20f),
                                )
                            )
                        )
                        .border(1.dp, CarromColors.Amber, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.AllInclusive,
                        contentDescription = null,
                        tint = CarromColors.Amber,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "UNLIMITED COINS (∞) ACTIVE — Free Vault & Tables!",
                        style = MaterialTheme.typography.labelMedium,
                        color = CarromColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Manual Code Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it.uppercase().take(20) },
                    placeholder = { Text("Enter code (e.g. UNLIMITEDCOINS)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CarromColors.Gold,
                        unfocusedBorderColor = CarromColors.BorderSubtle,
                        focusedTextColor = CarromColors.TextPrimary,
                        unfocusedTextColor = CarromColors.TextPrimary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("redeem_code_input"),
                )
                Button(
                    onClick = {
                        if (onRedeemCode(codeInput)) {
                            codeInput = ""
                        }
                    },
                    enabled = codeInput.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CarromColors.Gold,
                        contentColor = CarromColors.OnAccent,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("redeem_apply_input_button"),
                ) {
                    Text("Redeem", fontWeight = FontWeight.Bold)
                }
            }

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RedeemCategory.entries.forEach { cat ->
                    val active = cat == selectedCategory
                    val countInCat = remember(cat) { CarromRedeemCatalog.allCodes.count { it.category == cat } }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) CarromColors.Gold else CarromColors.SurfaceCard)
                            .border(
                                1.dp,
                                if (active) CarromColors.GoldBright else CarromColors.BorderSubtle,
                                RoundedCornerShape(999.dp),
                            )
                            .springPressable(onClick = { selectedCategory = cat })
                            .padding(horizontal = 13.dp, vertical = 8.dp)
                            .testTag("redeem_cat_${cat.name.lowercase()}"),
                    ) {
                        Text(
                            text = "${cat.label} ($countInCat)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) CarromColors.OnAccent else CarromColors.TextPrimary,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }

            // Browsable 125+ Code List with 1-Tap Apply!
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                items(filteredCodes, key = { it.code }) { spec ->
                    val claimed = spec.code in career.redeemedCodes
                    RedeemCodeItemRow(
                        spec = spec,
                        isClaimed = claimed,
                        onApply = { onRedeemCode(spec.code) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RedeemCodeItemRow(
    spec: RedeemCodeSpec,
    isClaimed: Boolean,
    onApply: () -> Unit,
) {
    val accent = when (spec.category) {
        RedeemCategory.UNLIMITED -> CarromColors.Amber
        RedeemCategory.MEGA_COINS -> CarromColors.Gold
        RedeemCategory.GEAR_PACKS -> CarromColors.Emerald
        RedeemCategory.BONUS_SERIES -> CarromColors.Sky
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(CarromColors.SurfaceCard)
            .border(
                1.dp,
                if (isClaimed) CarromColors.Emerald.copy(alpha = 0.45f) else accent.copy(alpha = 0.35f),
                RoundedCornerShape(15.dp),
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    color = accent.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = spec.code,
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = OxaniumNumFont),
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
                if (spec.grantsUnlimitedCoins) {
                    Surface(
                        color = CarromColors.Amber.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "∞ VIP",
                            style = MaterialTheme.typography.labelSmall,
                            color = CarromColors.Amber,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Text(
                text = spec.title,
                style = MaterialTheme.typography.titleSmall,
                color = CarromColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = spec.description,
                style = MaterialTheme.typography.bodySmall,
                color = CarromColors.TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (isClaimed) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CarromColors.Emerald.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Claimed",
                    tint = CarromColors.Emerald,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelSmall,
                    color = CarromColors.Emerald,
                )
            }
        } else {
            Button(
                onClick = onApply,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color(0xFF0A101C),
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(40.dp)
                    .testTag("redeem_btn_${spec.code}"),
            ) {
                Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Apply", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
