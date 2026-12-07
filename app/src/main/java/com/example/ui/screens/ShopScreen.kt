package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AquaDroidEntity
import com.example.data.MarinePetEntity
import com.example.data.PlayerProgressEntity
import com.example.i18n.LocalAppStrings
import com.example.i18n.localizedName
import com.example.model.GrowthStage
import com.example.model.MarinePetSpecies
import com.example.model.PetCareAction
import com.example.model.ShopCatalog
import com.example.model.ShopCategory
import com.example.model.ShopItem
import com.example.ui.components.AeroGlassCard
import com.example.ui.components.AmbientAeroWaterOverlay
import com.example.ui.components.AquaDropsBadge
import com.example.ui.components.ExpressiveSpringButton
import com.example.ui.theme.AeroCoral
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanBright
import com.example.ui.theme.AeroMint
import com.example.ui.theme.AeroSolarAmber
import kotlin.math.PI
import kotlin.math.sin

private enum class ShopFilter {
    ALL,
    BABY_ONLY,
    CLOTHING,
    ACCESSORY,
    TOY,
    DECOR,
    ELECTRONICS
}

@Composable
fun ShopScreen(
    activeDroid: AquaDroidEntity?,
    progress: PlayerProgressEntity,
    ownedItemIds: Set<String>,
    marinePets: List<MarinePetEntity>,
    onBuyItem: (ShopItem) -> Unit,
    onToggleEquipOrPlay: (ShopItem) -> Unit,
    onBuyMarinePet: (MarinePetSpecies, String?) -> Unit,
    onCareMarinePet: (Long, PetCareAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var selectedFilter by remember { mutableStateOf(ShopFilter.ALL) }
    var stageFilter by remember { mutableStateOf<GrowthStage?>(null) }
    var showPetShop by remember { mutableStateOf(false) }
    var greetingIndex by remember { mutableIntStateOf(0) }
    var vendorSpeechOverride by remember { mutableStateOf<String?>(null) }

    val currentGrowth = activeDroid?.growthStage ?: GrowthStage.CHILD

    val filteredItems = remember(selectedFilter, stageFilter) {
        val catFiltered = when (selectedFilter) {
            ShopFilter.ALL -> ShopCatalog.items
            ShopFilter.BABY_ONLY -> ShopCatalog.items.filter { it.isBabyItem }
            ShopFilter.CLOTHING -> ShopCatalog.items.filter { it.category == ShopCategory.CLOTHING }
            ShopFilter.ACCESSORY -> ShopCatalog.items.filter { it.category == ShopCategory.ACCESSORY }
            ShopFilter.TOY -> ShopCatalog.items.filter { it.category == ShopCategory.TOY }
            ShopFilter.DECOR -> ShopCatalog.items.filter { it.category == ShopCategory.DECOR }
            ShopFilter.ELECTRONICS -> ShopCatalog.items.filter { it.category == ShopCategory.ELECTRONICS }
        }
        if (stageFilter == null) catFiltered else catFiltered.filter { it.minGrowthStage == stageFilter }
    }

    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val bgBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF06162B), Color(0xFF0B2747), Color(0xFF051426)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFD6F7FF), Color(0xFFF0FBFF), Color(0xFFC8F2FF)))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        AmbientAeroWaterOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Bar with Paw Icon toggle for Marine Animal Pet Shop!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (showPetShop) strings.petShopTitle else strings.shopTitle,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = if (showPetShop) strings.petShopSubtitle else "${strings.shopSubtitle} · ${currentGrowth.localizedName(strings.language)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (showPetShop) AeroMint else Color.White.copy(alpha = 0.72f),
                        border = androidx.compose.foundation.BorderStroke(1.2.dp, Color.White),
                        shadowElevation = 4.dp
                    ) {
                        IconButton(
                            onClick = { showPetShop = !showPetShop },
                            modifier = Modifier.testTag("toggle_pet_shop_button")
                        ) {
                            Icon(
                                imageVector = if (showPetShop) Icons.Rounded.ShoppingBag else Icons.Rounded.Pets,
                                contentDescription = strings.petShopToggleDesc,
                                tint = if (showPetShop) Color.White else AeroCoral
                            )
                        }
                    }
                    AquaDropsBadge(drops = progress.aquaDrops)
                }
            }

            if (showPetShop) {
                MarinePetsContent(
                    marinePets = marinePets,
                    progress = progress,
                    onBuyPet = onBuyMarinePet,
                    onCarePet = onCareMarinePet,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 26.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Greeting Bubble Vendor Banner
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        val greetingText = vendorSpeechOverride
                            ?: strings.vendorGreetings[greetingIndex % strings.vendorGreetings.size]
                        BubbleVendorBanner(
                            vendorName = strings.vendorName,
                            speechText = greetingText,
                            onTapVendor = {
                                vendorSpeechOverride = null
                                greetingIndex = (greetingIndex + 1) % strings.vendorGreetings.size
                            }
                        )
                    }

                    if (currentGrowth == GrowthStage.EGG) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            AeroGlassCard(
                                accentGlow = AeroSolarAmber,
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = AeroSolarAmber)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.eggLockHint, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    // Category Filter Chips (including Baby 34 & Famous Electronics!)
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        val filters = listOf(
                            ShopFilter.ALL to strings.catAll,
                            ShopFilter.BABY_ONLY to strings.catBaby,
                            ShopFilter.ELECTRONICS to strings.catElectronics,
                            ShopFilter.CLOTHING to strings.catClothing,
                            ShopFilter.ACCESSORY to strings.catAccessory,
                            ShopFilter.TOY to strings.catToy,
                            ShopFilter.DECOR to strings.catDecor
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(filters.size) { index ->
                                    val (filter, label) = filters[index]
                                    FilterChip(
                                        selected = selectedFilter == filter,
                                        onClick = { selectedFilter = filter },
                                        label = { Text(label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AeroCyan.copy(alpha = 0.28f)
                                        ),
                                        modifier = Modifier.testTag("shop_cat_${filter.name}")
                                    )
                                }
                            }

                            // Stage Filter Row (Bebé, Niño, Adolescente, Adulto)
                            val stageChips = listOf(
                                null to strings.stageAllLabel,
                                GrowthStage.BABY to strings.babyTag,
                                GrowthStage.CHILD to strings.childLockTag,
                                GrowthStage.TEEN to strings.teenLockTag,
                                GrowthStage.ADULT to strings.adultLockTag
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(stageChips.size) { idx ->
                                    val (st, stLabel) = stageChips[idx]
                                    FilterChip(
                                        selected = stageFilter == st,
                                        onClick = { stageFilter = st },
                                        label = { Text(stLabel, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AeroMint.copy(alpha = 0.28f)
                                        ),
                                        modifier = Modifier.testTag("shop_stage_${st?.name ?: "ALL"}")
                                    )
                                }
                            }
                        }
                    }

                    items(filteredItems, key = { it.id }) { item ->
                        val isOwned = ownedItemIds.contains(item.id)
                        val isEquipped = activeDroid != null && (
                            activeDroid.equippedClothingId == item.id ||
                                activeDroid.equippedAccessoryId == item.id ||
                                activeDroid.equippedDecorId == item.id ||
                                activeDroid.activeToyId == item.id ||
                                activeDroid.equippedElectronicId == item.id
                            )
                        val isAgeLocked = currentGrowth.ordinal < item.minGrowthStage.ordinal
                        val canAfford = progress.aquaDrops >= item.cost
                        val requiredTag = when (item.minGrowthStage) {
                            GrowthStage.ADULT -> strings.adultLockTag
                            GrowthStage.TEEN -> strings.teenLockTag
                            GrowthStage.CHILD -> strings.childLockTag
                            else -> strings.babyTag
                        }

                        AeroGlassCard(
                            accentGlow = if (isAgeLocked) Color.Gray else item.primaryColor,
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier
                                .alpha(if (isAgeLocked) 0.68f else if (isOwned || canAfford) 1f else 0.78f)
                                .testTag("shop_item_${item.id}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            isAgeLocked -> AeroCoral.copy(alpha = 0.2f)
                                            item.isElectronic -> Color(0xFF6C5CE7).copy(alpha = 0.22f)
                                            item.isBabyItem -> AeroSolarAmber.copy(alpha = 0.22f)
                                            else -> item.primaryColor.copy(alpha = 0.18f)
                                        }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        ) {
                                            if (isAgeLocked) {
                                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(11.dp), tint = AeroCoral)
                                                Spacer(modifier = Modifier.width(3.dp))
                                            } else if (item.isElectronic) {
                                                Icon(Icons.Rounded.Devices, contentDescription = null, modifier = Modifier.size(11.dp), tint = Color(0xFF6C5CE7))
                                                Spacer(modifier = Modifier.width(3.dp))
                                            } else if (item.isBabyItem) {
                                                Icon(Icons.Rounded.ChildCare, contentDescription = null, modifier = Modifier.size(11.dp), tint = AeroSolarAmber)
                                                Spacer(modifier = Modifier.width(3.dp))
                                            }
                                            Text(
                                                text = when {
                                                    isAgeLocked -> requiredTag
                                                    item.isElectronic -> "+${item.addictionRisk}%"
                                                    item.isBabyItem -> strings.babyTag
                                                    item.minGrowthStage == GrowthStage.TEEN -> strings.teenLockTag
                                                    item.minGrowthStage == GrowthStage.ADULT -> strings.adultLockTag
                                                    item.category == ShopCategory.CLOTHING -> strings.catClothing
                                                    item.category == ShopCategory.ACCESSORY -> strings.catAccessory
                                                    item.category == ShopCategory.TOY -> strings.catToy
                                                    else -> strings.catDecor
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (isOwned) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = strings.ownedBadge,
                                            tint = AeroMint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${item.cost}g",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (canAfford) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                ShopItemPreviewOrb(item = item)
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = item.localizedName(strings.language),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1
                                )
                                if (item.isElectronic) {
                                    Text(
                                        text = "${strings.addictionRiskLabel}: ${item.addictionRisk}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AeroCoral,
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                if (isAgeLocked) {
                                    ExpressiveSpringButton(
                                        text = requiredTag,
                                        icon = Icons.Rounded.Lock,
                                        onClick = {
                                            vendorSpeechOverride = strings.vendorLockedMsg
                                            onBuyItem(item)
                                        },
                                        containerColor = Color(0xFF5D768C),
                                        enabled = true,
                                        hapticsEnabled = progress.hapticsEnabled,
                                        testTag = "locked_${item.id}",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else if (isOwned) {
                                    val btnText = when {
                                        item.category == ShopCategory.TOY -> if (isEquipped) strings.equippedLabel else strings.playToyLabel
                                        isEquipped -> strings.equippedLabel
                                        else -> strings.equipLabel
                                    }
                                    ExpressiveSpringButton(
                                        text = btnText,
                                        icon = when (item.category) {
                                            ShopCategory.TOY -> Icons.Rounded.SportsEsports
                                            ShopCategory.ELECTRONICS -> Icons.Rounded.PhoneAndroid
                                            else -> Icons.Rounded.Checkroom
                                        },
                                        onClick = {
                                            vendorSpeechOverride = strings.vendorEquipMsg
                                            onToggleEquipOrPlay(item)
                                        },
                                        containerColor = if (isEquipped) AeroMint else item.primaryColor,
                                        hapticsEnabled = progress.hapticsEnabled,
                                        testTag = "equip_${item.id}",
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    ExpressiveSpringButton(
                                        text = "${strings.buyLabel} · ${item.cost}",
                                        icon = Icons.Rounded.ShoppingBag,
                                        onClick = {
                                            vendorSpeechOverride = strings.vendorBoughtMsg
                                            onBuyItem(item)
                                        },
                                        containerColor = item.primaryColor,
                                        enabled = canAfford,
                                        hapticsEnabled = progress.hapticsEnabled,
                                        testTag = "buy_${item.id}",
                                        modifier = Modifier.fillMaxWidth()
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
private fun BubbleVendorBanner(
    vendorName: String,
    speechText: String,
    onTapVendor: () -> Unit
) {
    var tappedCount by remember { mutableIntStateOf(0) }
    val waveScale by animateFloatAsState(
        targetValue = if (tappedCount % 2 == 1) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "vendor_pop"
    )

    val infinite = rememberInfiniteTransition(label = "vendor_bob")
    val bob by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "vendor_wave"
    )

    AeroGlassCard(
        accentGlow = AeroCyanBright,
        cornerRadius = 28.dp,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = waveScale; scaleY = waveScale }
            .clickable {
                tappedCount++
                onTapVendor()
            }
            .testTag("bubble_vendor_banner")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(68.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f + sin(bob) * 4f
                val r = size.minDimension * 0.42f

                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, AeroCyanBright, AeroCyan)),
                    radius = r,
                    center = Offset(cx, cy)
                )
                drawCircle(Color.White.copy(alpha = 0.85f), r, Offset(cx, cy), style = Stroke(2.4f))

                val handAngle = sin(bob * 2.2f) * 10f
                drawCircle(
                    Color(0xFF9BF6FF),
                    r * 0.24f,
                    Offset(cx + r * 0.95f, cy - r * 0.3f + handAngle)
                )

                drawCircle(Color(0xFF062038), r * 0.13f, Offset(cx - r * 0.32f, cy - r * 0.08f))
                drawCircle(Color(0xFF062038), r * 0.13f, Offset(cx + r * 0.32f, cy - r * 0.08f))
                drawCircle(Color.White, r * 0.05f, Offset(cx - r * 0.35f, cy - r * 0.12f))
                drawCircle(Color.White, r * 0.05f, Offset(cx + r * 0.29f, cy - r * 0.12f))
                drawCircle(AeroCoral.copy(alpha = 0.45f), r * 0.14f, Offset(cx - r * 0.46f, cy + r * 0.15f))
                drawCircle(AeroCoral.copy(alpha = 0.45f), r * 0.14f, Offset(cx + r * 0.46f, cy + r * 0.15f))
                drawArc(
                    Color(0xFF062038),
                    15f,
                    150f,
                    false,
                    Offset(cx - r * 0.22f, cy + r * 0.06f),
                    Size(r * 0.44f, r * 0.25f),
                    style = Stroke(3f, cap = StrokeCap.Round)
                )

                drawCircle(AeroSolarAmber, r * 0.14f, Offset(cx - r * 0.25f, cy - r * 0.92f))
                drawCircle(AeroSolarAmber, r * 0.18f, Offset(cx, cy - r * 1.0f))
                drawCircle(AeroSolarAmber, r * 0.14f, Offset(cx + r * 0.25f, cy - r * 0.92f))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AeroSolarAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = vendorName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.72f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
                ) {
                    Text(
                        text = speechText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF072238),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopItemPreviewOrb(item: ShopItem) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(Color.White, item.accentColor.copy(alpha = 0.75f), item.primaryColor)
                )
            )
            .border(1.8.dp, Color.White.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(44.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = size.minDimension * 0.42f
            when (item.category) {
                ShopCategory.CLOTHING -> {
                    drawRoundRect(
                        color = item.primaryColor,
                        topLeft = Offset(cx - r * 0.75f, cy - r * 0.55f),
                        size = Size(r * 1.5f, r * 1.2f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawCircle(Color.White, r * 0.25f, Offset(cx, cy - r * 0.5f))
                }
                ShopCategory.ACCESSORY -> {
                    drawCircle(Color.White, r * 0.55f, Offset(cx, cy), style = Stroke(4.5f))
                    drawCircle(item.primaryColor, r * 0.28f, Offset(cx, cy))
                }
                ShopCategory.TOY -> {
                    drawCircle(item.primaryColor, r * 0.62f, Offset(cx, cy))
                    drawArc(item.accentColor, 0f, 150f, true, Offset(cx - r * 0.62f, cy - r * 0.62f), Size(r * 1.24f, r * 1.24f))
                    drawCircle(Color.White, r * 0.2f, Offset(cx - r * 0.2f, cy - r * 0.2f))
                }
                ShopCategory.DECOR -> {
                    drawCircle(item.accentColor.copy(alpha = 0.7f), r * 0.65f, Offset(cx, cy))
                    drawCircle(item.primaryColor, r * 0.36f, Offset(cx, cy))
                    drawCircle(Color.White, r * 0.14f, Offset(cx - r * 0.15f, cy - r * 0.15f))
                }
                ShopCategory.ELECTRONICS -> {
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(cx - r * 0.72f, cy - r * 0.52f),
                        size = Size(r * 1.44f, r * 1.04f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = Color(0xFF56E2FF),
                        topLeft = Offset(cx - r * 0.52f, cy - r * 0.36f),
                        size = Size(r * 1.04f, r * 0.72f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawCircle(item.primaryColor, r * 0.14f, Offset(cx - r * 0.64f, cy))
                    drawCircle(item.accentColor, r * 0.14f, Offset(cx + r * 0.64f, cy))
                }
            }
        }
    }
}
