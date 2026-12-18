package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdaptiveBannerAd
import com.example.domain.CosmeticCategory
import com.example.domain.ShopCatalog
import com.example.domain.ShopItem
import com.example.ui.components.CoinsBadge
import com.example.ui.components.TactileCard
import com.example.ui.render.ShopItemPreviewCanvas
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldMint
import com.example.ui.viewmodel.AppUiState

@Composable
fun ShopScreen(
    uiState: AppUiState,
    canRequestAds: Boolean,
    onItemAction: (ShopItem) -> Unit,
    onBonusCoinsAd: (Activity?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current as? Activity
    var selectedCategory by remember { mutableStateOf(CosmeticCategory.ARROW_SKIN) }
    val items = remember(selectedCategory) { ShopCatalog.itemsByCategory(selectedCategory) }

    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("shop_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Cosmetic Shop",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${uiState.ownedItemIds.size}/${ShopCatalog.allItems.size} unlocked",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CoinsBadge(coins = uiState.prefs.coins, onClick = {})
        }

        // Optional Bonus Rewarded Ad strip
        Surface(
            onClick = { onBonusCoinsAd(activity) },
            shape = RoundedCornerShape(18.dp),
            color = AmberGold.copy(alpha = 0.22f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("shop_bonus_coins_ad_button"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.VideoLibrary,
                    contentDescription = null,
                    tint = Color(0xFFB45309),
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Free Bonus Chest",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Watch a short ad to earn +100 coins",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "+100",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFB45309),
                )
            }
        }

        // 5 Category Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(CosmeticCategory.entries) { cat ->
                val active = cat == selectedCategory
                Surface(
                    onClick = { selectedCategory = cat },
                    shape = RoundedCornerShape(20.dp),
                    color = if (active) CobaltPrimary else MaterialTheme.colorScheme.surface,
                    shadowElevation = if (active) 4.dp else 1.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("shop_tab_${cat.name.lowercase()}"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        Text(
                            text = "${cat.label} (${ShopCatalog.itemsByCategory(cat).size})",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // Live Cosmetic Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(items, key = { it.id }) { item ->
                val owned = uiState.ownedItemIds.contains(item.id)
                val equipped = uiState.prefs.equippedId(item.category) == item.id
                ShopItemCard(
                    item = item,
                    owned = owned,
                    equipped = equipped,
                    canAfford = uiState.prefs.coins >= item.price,
                    onClick = { onItemAction(item) },
                )
            }
        }

        // Non-gameplay Adaptive Banner safely above navigation bar
        AdaptiveBannerAd(
            canRequestAds = canRequestAds,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        )
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItem,
    owned: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    onClick: () -> Unit,
) {
    TactileCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_item_${item.id}")
            .clickable(onClick = onClick),
        cornerRadius = 20.dp,
        bevelDepth = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (equipped) {
                        Modifier.border(2.dp, EmeraldMint, RoundedCornerShape(20.dp))
                    } else {
                        Modifier
                    },
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            ) {
                ShopItemPreviewCanvas(item = item)
                if (equipped) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Equipped",
                        tint = EmeraldMint,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(22.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))

            val pillBg = when {
                equipped -> EmeraldMint
                owned -> CobaltPrimary
                canAfford -> AmberGold
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val pillFg = when {
                equipped || owned -> Color.White
                canAfford -> Color(0xFF2B1B00)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(pillBg),
                contentAlignment = Alignment.Center,
            ) {
                if (equipped) {
                    Text("Equipped", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = pillFg)
                } else if (owned) {
                    Text("Equip", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = pillFg)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = pillFg,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${item.price}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
                            color = pillFg,
                        )
                    }
                }
            }
        }
    }
}
