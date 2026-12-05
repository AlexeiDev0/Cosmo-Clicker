package com.example.myapplication.ui.components

import androidx.compose.foundation.Image
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import com.example.myapplication.ui.components.cosmicIconPainter as painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.AchievementEngine
import com.example.myapplication.DroneTraitEngine
import com.example.myapplication.EconomyBalance
import com.example.myapplication.GameState
import com.example.myapplication.GameViewModel
import com.example.myapplication.GalacticCollectionEngine
import com.example.myapplication.GalacticCollectionProgress
import com.example.myapplication.OverallProgressEngine
import com.example.myapplication.R
import com.example.myapplication.Technology
import com.example.myapplication.Rarity
import com.example.myapplication.ShopAdReward
import com.example.myapplication.ui.theme.AppColors
import com.example.myapplication.ui.theme.SpaceDisplayFont
import com.example.myapplication.ui.theme.SpaceDesign
import com.example.myapplication.utils.formatNum

val LocalDroneActionSound = staticCompositionLocalOf<(Boolean) -> Unit> { {} }

@Composable
fun ShopBar(viewModel: GameViewModel, state: GameState, onClose: () -> Unit, modifier: Modifier = Modifier,
    adRewards: (@Composable (ShopAdReward) -> Unit)? = null) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabColors = List(4) { AppColors.Secondary }
    val accent = tabColors[selectedTab]
    Card(
        modifier = modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .fillMaxHeight(0.80f)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = SpaceDesign.SheetRadius, topEnd = SpaceDesign.SheetRadius),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF07111F)),
        border = null
    ) {
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(R.drawable.bg_shop_calm_v4),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = .85f
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(AppColors.SpaceBlack.copy(alpha = .56f), AppColors.CardBackground.copy(alpha = .82f), AppColors.SpaceBlack.copy(alpha = .94f))
                        )
                    )
            )
            Column(Modifier.fillMaxSize().padding(SpaceDesign.SheetPadding)) {
                SpaceSheetHeader(stringResource(R.string.case_shop_title), stringResource(R.string.case_shop_subtitle), onClose)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf(R.string.shop_tab_upgrades, R.string.shop_tab_cases, R.string.shop_tab_planets, R.string.shop_tab_systems).forEachIndexed { index, title ->
                        SpaceTab(stringResource(title), selectedTab == index, { selectedTab = index }, Modifier.weight(1f),
                            accent = tabColors[index], iconSheetIndex = index)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    when (selectedTab) {
                    0 -> {
                        items(viewModel.clickItems.chunked(2), key = { it.first().id }) { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { upgrade ->
                        val level = state.clickLevels[upgrade.id] ?: 0
                        val marketMultiplier = if (state.weeklyGalaxy.active && state.weeklyGalaxy.rule == com.example.myapplication.WeeklyRule.VOLATILE_MARKET) {
                            com.example.myapplication.FeatureEngine.volatilePriceMultiplier()
                        } else 1.0
                        val cost = EconomyBalance.clickUpgradeCost(upgrade.base, level, marketMultiplier).toLong()
                        ShopCompactUpgradeCard(
                            name = localizedUpgradeName(upgrade.id),
                            meta = stringResource(R.string.shop_click_effect, formatNum(upgrade.value)),
                            cost = cost,
                            enabled = level < EconomyBalance.MAX_CLICK_UPGRADE_LEVEL && state.totalDebris >= cost,
                            iconRes = upgrade.iconRes,
                            iconIndex = viewModel.clickItems.indexOf(upgrade).let { if (it < 9) it else it - 9 },
                            sheetDrawable = if (viewModel.clickItems.indexOf(upgrade) < 9) R.drawable.shop_upgrades_minimal_sheet_v1 else R.drawable.shop_upgrades_expansion_sheet_v1,
                            sheetColumns = if (viewModel.clickItems.indexOf(upgrade) < 9) 3 else 5,
                            sheetRows = if (viewModel.clickItems.indexOf(upgrade) < 9) 3 else 2,
                            accent = tabColors[0],
                            level = level,
                            maxLevel = EconomyBalance.MAX_CLICK_UPGRADE_LEVEL,
                            onBuy = { viewModel.buyClickUpgrade(upgrade.id) },
                            modifier = Modifier.weight(1f)
                        )
                        }
                        repeat(2 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                        }
                        if (adRewards != null) item(key = "upgrade_bonus") { adRewards(ShopAdReward.DEBRIS) }
                    }
                    1 -> {
                        item { MysteryCaseRow(viewModel, state, compact = true) }
                        if (adRewards != null) item(key = "case_bonus") { adRewards(ShopAdReward.COMMON_CASE) }
                    }
                    2 -> {
                        items(viewModel.planets.toList().chunked(2), key = { it.first().first }) { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (id, planet) ->
                        val active = state.currentPlanetId == id
                        val owned = id in state.ownedPlanets
                        val planetIndex = EconomyBalance.planetIndex(id)
                        val requirementsMet = owned || EconomyBalance.planetFleetObjectiveMet(state, planetIndex)
                        ShopCompactPlanetCard(
                            name = localizedPlanetName(id),
                            bonus = localizedPlanetBonus(id) + "\n" + stringResource(
                                R.string.planet_income_multiplier,
                                formatNum(EconomyBalance.planetIncomeMultiplier(id))
                            ),
                            price = planet.price.toLong(),
                            active = active,
                            owned = owned,
                            canBuy = !active && (owned || (state.totalDebris >= planet.price && requirementsMet)),
                            iconRes = planet.imageRes,
                            spriteIndex = planet.spriteIndex,
                            showLock = !owned,
                            onClick = { viewModel.buyPlanet(id) },
                            modifier = Modifier.weight(1f)
                        )
                        }
                        repeat(2 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                        }
                        if (adRewards != null) item(key = "planet_bonus") { adRewards(ShopAdReward.DEBRIS) }
                    }
                        else -> {
                        items(listOf("autoclick", "flight", "spawn", "magnet").chunked(2)) { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { id ->
                        val level = viewModel.utilityUpgradeLevel(id)
                        val max = viewModel.utilityUpgradeMaxLevel(id)
                        val cost = viewModel.utilityUpgradeCost(id, level)
                        ShopCompactUpgradeCard(
                            name = stringResource(when (id) { "autoclick" -> R.string.upgrade_autoclicker; "flight" -> R.string.upgrade_flight_slots; "spawn" -> R.string.upgrade_spawn_speed; else -> R.string.upgrade_magnet_radius }),
                            meta = if (id == "autoclick") stringResource(R.string.shop_autoclick_speed, level) else "",
                            cost = cost.toLong(),
                            enabled = level < max && state.totalDebris >= cost,
                            iconRes = when (id) {
                                "autoclick" -> R.drawable.upgrade_neural_matrix_v2
                                "flight" -> R.drawable.upgrade_flight_slots_v2
                                "spawn" -> R.drawable.upgrade_spawn_speed_v2
                                else -> R.drawable.upgrade_magnet_v2
                            },
                            iconIndex = when (id) { "autoclick" -> 8; "flight" -> 9; "spawn" -> 10; else -> 11 },
                            sheetDrawable = R.drawable.shop_ui_minimal_sheet_v1,
                            sheetColumns = 4,
                            sheetRows = 4,
                            accent = tabColors[3],
                            level = level,
                            maxLevel = max,
                            onBuy = { viewModel.buyUtilityUpgrade(id) },
                            modifier = Modifier.weight(1f)
                        )
                        }
                        }
                        }
                        if (adRewards != null) item(key = "system_bonus") { adRewards(ShopAdReward.DEBRIS) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopCompactUpgradeCard(
    name: String, meta: String, cost: Long, enabled: Boolean, iconRes: Int,
    iconIndex: Int, sheetDrawable: Int, sheetColumns: Int, sheetRows: Int,
    accent: Color, level: Int, maxLevel: Int, onBuy: () -> Unit, modifier: Modifier = Modifier
) {
    Column(
        modifier.background(AppColors.Surface.copy(alpha = .94f), RoundedCornerShape(14.dp))
            .border(1.dp, AppColors.Outline.copy(alpha = .35f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        GeneratedSheetIcon(sheetDrawable, iconIndex, 64.dp, Modifier.align(Alignment.CenterHorizontally), sheetColumns, sheetRows)
        Text(name, color = AppColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            maxLines = 2, minLines = 2, lineHeight = 14.sp, overflow = TextOverflow.Ellipsis)
        Text("${level}/${maxLevel}  $meta", color = accent, fontSize = 10.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Button(onClick = onBuy, enabled = enabled, modifier = Modifier.fillMaxWidth().height(44.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent), contentPadding = PaddingValues(horizontal = 4.dp)) {
            Icon(painterResource(R.drawable.ic_currency_debris_v2), null, Modifier.size(15.dp), tint = Color.Unspecified)
            Spacer(Modifier.width(3.dp))
            Text(formatNum(cost.toDouble()), maxLines = 1, overflow = TextOverflow.Ellipsis,
                fontSize = 11.sp, fontFamily = SpaceDisplayFont)
        }
    }
}

@Composable
private fun ShopCompactPlanetCard(
    name: String, bonus: String, price: Long, active: Boolean,
    owned: Boolean, canBuy: Boolean, iconRes: Int, spriteIndex: Int,
    showLock: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier
) {
    val accent = if (active) AppColors.Primary else if (owned) AppColors.Secondary else AppColors.Warning
    Column(
        modifier.background(AppColors.Surface.copy(alpha = .94f), RoundedCornerShape(14.dp))
            .border(1.dp, accent.copy(alpha = .32f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)).align(Alignment.CenterHorizontally)) {
            if (spriteIndex >= 0) {
                val col = spriteIndex % 4
                val row = spriteIndex / 4
                Image(painterResource(iconRes), null, Modifier.requiredSize(336.dp, 252.dp)
                    .offset(x = (-84 * col).dp, y = (-84 * row).dp), contentScale = ContentScale.FillBounds)
            } else Image(painterResource(iconRes), null, Modifier.size(84.dp), contentScale = ContentScale.Fit)
            if (showLock) Image(painterResource(R.drawable.ui_lock_simple), null,
                Modifier.size(24.dp).align(Alignment.Center))
        }
        Text(name, color = AppColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp,
            maxLines = 2, minLines = 2, lineHeight = 14.sp, overflow = TextOverflow.Ellipsis)
        Text(bonus, color = accent, fontSize = 10.sp, maxLines = 2, minLines = 2,
            lineHeight = 12.sp, overflow = TextOverflow.Ellipsis)
        Button(onClick = onClick, enabled = !active && canBuy, modifier = Modifier.fillMaxWidth().height(44.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent), contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(when { active -> stringResource(R.string.active); owned -> stringResource(R.string.select)
                price == 0L -> stringResource(R.string.free); else -> formatNum(price.toDouble()) },
                maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ClickUpgradeRow(
    name: String,
    meta: String,
    cost: Long,
    enabled: Boolean,
    iconRes: Int,
    iconIndex: Int? = null,
    sheetDrawable: Int = R.drawable.shop_upgrades_minimal_sheet_v1,
    sheetColumns: Int = 3,
    sheetRows: Int = 3,
    accent: Color = AppColors.Primary,
    level: Int? = null,
    maxLevel: Int? = null,
    onBuy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(AppColors.Surface, AppColors.CardBackground)), RoundedCornerShape(14.dp))
            .border(1.dp, AppColors.Outline.copy(alpha = .30f), RoundedCornerShape(14.dp))
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(42.dp),
            shape = RoundedCornerShape(11.dp),
            color = Color(0xFF091526),
            border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = .35f))
        ) {
            if (iconIndex != null) GeneratedSheetIcon(sheetDrawable, iconIndex, 42.dp, Modifier.clip(RoundedCornerShape(10.dp)), sheetColumns, sheetRows)
            else Image(painterResource(iconRes), null, Modifier.padding(5.dp), contentScale = ContentScale.Fit)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                name,
                color = AppColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (level != null) {
                    val levelText = if (maxLevel != null && level >= maxLevel) "$level/$maxLevel" else "$level"
                    Text(
                        levelText,
                        modifier = Modifier.background(accent.copy(alpha = .14f), RoundedCornerShape(5.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        color = accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = SpaceDisplayFont
                    )
                }
                if (meta.isNotEmpty()) Text(meta, color = AppColors.TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(8.dp))
        Button(
            modifier = Modifier.width(124.dp).height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            enabled = enabled,
            onClick = onBuy,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_currency_debris_v2), null, Modifier.size(16.dp), tint = Color.Unspecified)
                Spacer(Modifier.width(4.dp))
                Text(formatNum(cost.toDouble()), color = AppColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = SpaceDisplayFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun DroneHangarPanel(viewModel: GameViewModel, state: GameState, onClose: () -> Unit, modifier: Modifier = Modifier) {
    var filter by rememberSaveable { mutableStateOf(HangarFilter.ALL) }
    val active = state.activeFleetCounts.values.sum()
    val owned = state.fleetCounts.values.sum()
    val discovered = viewModel.fleetItems.count { it.id !in com.example.myapplication.HalloweenEvent.exclusiveDroneIds &&
        (it.id in state.discoveredDroneIds || (state.fleetCounts[it.id] ?: 0) > 0) }
    // One clock drives the entire grid. A transition per card kept every off-screen
    // drone animating and scaled linearly with the collection size.
    val hangarMotion = if (!com.example.myapplication.ui.theme.LocalReducedMotion.current) rememberInfiniteTransition(label = "hangar_hover") else null
    val hangarHoverPhase = hangarMotion?.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_600, easing = LinearEasing)),
        label = "hangar_hover_phase"
    )?.value ?: 0f
    val visibleDrones = viewModel.fleetItems.filter { drone ->
        when (filter) {
            HangarFilter.ALL -> true
            HangarFilter.OWNED -> (state.fleetCounts[drone.id] ?: 0) > 0
            HangarFilter.ACTIVE -> (state.activeFleetCounts[drone.id] ?: 0) > 0
        }
    }.sortedWith(compareBy({ it.rarity.ordinal }, { it.base }))
    SpacePanel(
        stringResource(R.string.drone_hangar_title),
        stringResource(R.string.drone_hangar_subtitle),
        onClose,
        modifier,
        backgroundRes = R.drawable.bg_hangar_calm_v2
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.Surface.copy(alpha = .90f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.Primary.copy(alpha = 0.24f))
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(stringResource(R.string.hangar_overview), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.hangar_fleet_ready), color = AppColors.TextMuted, fontSize = 11.sp)
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = AppColors.Primary.copy(alpha = .13f)) {
                            Text("$discovered / ${com.example.myapplication.GameResourceRegistry.STANDARD_DRONE_COUNT}", Modifier.padding(horizontal = 10.dp, vertical = 6.dp), color = AppColors.Primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    HangarCapacityLine(stringResource(R.string.drones_in_flight), active, viewModel.activeDroneCapacity(state), AppColors.Primary)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HangarMetric(stringResource(R.string.hangar_owned), owned.toString(), AppColors.Secondary, Modifier.weight(1f))
                        HangarMetric(stringResource(R.string.hangar_discovered), discovered.toString(), AppColors.Warning, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HangarFilter.entries.forEach { option ->
                            HangarFilterChip(option, filter == option, { filter = option }, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        if (visibleDrones.isEmpty()) {
            item {
                Text(stringResource(R.string.hangar_empty_filter), Modifier.fillMaxWidth().padding(24.dp), color = AppColors.TextMuted, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
        items(visibleDrones.chunked(2), key = { row -> row.first().id }) { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { drone ->
                    CompactHangarDroneCard(drone, viewModel, state, Modifier.weight(1f), hangarHoverPhase)
                }
                repeat(2 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private enum class HangarFilter { ALL, OWNED, ACTIVE }

@Composable
private fun HangarFilterChip(filter: HangarFilter, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = when (filter) {
        HangarFilter.ALL -> R.string.hangar_filter_all
        HangarFilter.OWNED -> R.string.hangar_filter_owned
        HangarFilter.ACTIVE -> R.string.hangar_filter_active
    }
    Button(
        modifier = modifier.height(48.dp),
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        style = if (selected) CosmicButtonStyle.Primary else CosmicButtonStyle.Secondary,
        state = if (selected) CosmicButtonState.Selected else CosmicButtonState.Normal,
        compact = true,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(stringResource(label), color = if (selected) AppColors.Primary else AppColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HangarMetric(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier, shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = .04f)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = AppColors.TextMuted, fontSize = 11.sp)
            Text(value, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun CompactHangarDroneCard(
    drone: com.example.myapplication.FleetConfig,
    viewModel: GameViewModel,
    state: GameState,
    modifier: Modifier = Modifier,
    hoverPhase: Float = 0f
) {
    val playDroneActionSound = LocalDroneActionSound.current
    val count = state.fleetCounts[drone.id] ?: 0
    val active = state.activeFleetCounts[drone.id] ?: 0
    val damaged = state.damagedFleetCounts[drone.id] ?: 0
    val repairCost = if (damaged > 0) EconomyBalance.droneRepairCost(state.totalDebris, drone.rarity) else 0.0
    val discovered = drone.id in state.discoveredDroneIds || count > 0
    val canDeploy = active > 0 || (count > 0 && state.totalDebris >= repairCost && state.activeFleetCounts.values.sum() < viewModel.activeDroneCapacity(state))
    val hoverOffset = -kotlin.math.sin(hoverPhase * Math.PI).toFloat() *
        if (drone.rarity == Rarity.LEGENDARY) 4f else 2.5f
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (active > 0) AppColors.Primary.copy(alpha = .15f) else AppColors.Surface.copy(alpha = .88f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (active > 0) AppColors.Primary.copy(alpha = .38f) else AppColors.Outline.copy(alpha = .7f))
    ) {
        Box {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(8.dp), color = drone.rarity.color.copy(alpha = .14f)) {
                    Text(if (discovered) rarityLabel(drone.rarity) else "—", Modifier.padding(horizontal = 7.dp, vertical = 3.dp), color = if (discovered) drone.rarity.color else AppColors.TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                if (active > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).background(AppColors.Primary, CircleShape))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.hangar_active_badge), color = AppColors.Primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(74.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(drone.iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(68.dp).offset(y = hoverOffset.dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                        androidx.compose.ui.graphics.Color(0xFFE4F1F7),
                        androidx.compose.ui.graphics.BlendMode.Modulate
                    ),
                    alpha = if (discovered) 1f else .18f
                )
                if (!discovered) Icon(
                    painter = painterResource(R.drawable.ui_lock_simple),
                    contentDescription = stringResource(R.string.locked),
                    tint = Color.Unspecified,
                    modifier = Modifier.size(25.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(if (discovered) localizedDroneName(drone) else stringResource(R.string.locked), color = if (discovered) drone.rarity.color else AppColors.TextMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(stringResource(R.string.hangar_drone_count, count), color = if (count > 0) AppColors.Secondary else AppColors.TextMuted, fontSize = 11.sp)
            if (damaged > 0 && active == 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    GeneratedSheetIcon(
                        drawable = R.drawable.ui_meteor_repair_sheet_v1,
                        index = 1,
                        size = 24.dp,
                        columns = 2,
                        rows = 3
                    )
                    Text(
                        stringResource(R.string.drone_repair_cost, formatNum(repairCost)),
                        color = AppColors.Warning,
                        fontSize = 11.sp
                    )
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 7.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CosmicHangarAction(
                    text = if (active > 0) stringResource(R.string.send_to_storage)
                        else if (damaged > 0) stringResource(R.string.repair_and_launch)
                        else stringResource(R.string.send_to_flight),
                    iconRes = if (active > 0) R.drawable.ic_action_recall else R.drawable.ic_action_launch,
                    enabled = canDeploy,
                    primary = true,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (active > 0) viewModel.recallDrone(drone.id) else viewModel.deployDrone(drone.id)
                        playDroneActionSound(active == 0)
                    }
                )
                CosmicHangarAction(
                    text = stringResource(R.string.sell),
                    iconRes = R.drawable.ic_action_sell,
                    enabled = count > 0,
                    primary = false,
                    modifier = Modifier.width(38.dp),
                    onClick = { viewModel.sellFleet(drone.id) }
                )
            }
        }
        }
    }
}

@Composable
private fun CosmicHangarAction(
    text: String,
    iconRes: Int,
    enabled: Boolean,
    primary: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = if (primary) AppColors.Primary else AppColors.Danger
    Button(
        onClick = onClick,
        playClickSound = !primary,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        style = if (primary) CosmicButtonStyle.Primary else CosmicButtonStyle.Danger,
        state = if (enabled) CosmicButtonState.Normal else CosmicButtonState.Locked,
        compact = true,
        generatedArtwork = true,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(if (primary) 18.dp else 16.dp)
            )
            if (primary) {
                Spacer(Modifier.width(5.dp))
                Text(text = text, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun HangarCapacityLine(label: String, value: Int, maximum: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = AppColors.TextMuted, fontSize = 11.sp)
            Text("$value / $maximum", color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (value.toFloat() / maximum.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
            color = color,
            trackColor = Color.White.copy(alpha = 0.10f)
        )
    }
}

@Composable
fun AchievementsPanel(viewModel: GameViewModel, state: GameState, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val totalAchievements = AchievementEngine.definitions.size
    val claimedCount = state.claimedAchievementIds.size
    val completion = claimedCount.toFloat() / totalAchievements.coerceAtLeast(1)
    val upgradeIds = viewModel.clickItems.map { it.id }
    val progressCategories = OverallProgressEngine.categories(state, upgradeIds)
    val overallProgress = OverallProgressEngine.percent(state, upgradeIds)
    val collection = GalacticCollectionEngine.progress(state, com.example.myapplication.GameResourceRegistry.STANDARD_DRONE_COUNT)
    Card(
        modifier = modifier.widthIn(max = 720.dp).fillMaxWidth().fillMaxHeight(0.76f),
        shape = RoundedCornerShape(topStart = SpaceDesign.SheetRadius, topEnd = SpaceDesign.SheetRadius),
        colors = CardDefaults.cardColors(containerColor = AppColors.CardBackground),
        border = null
    ) {
        Box(Modifier.fillMaxSize()) {
            Image(painterResource(R.drawable.bg_achievements_archive_v1), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = .58f)
            Box(Modifier.fillMaxSize().background(Color(0xA608101C)))
        Column(Modifier.fillMaxSize().padding(SpaceDesign.SheetPadding)) {
            SpaceSheetHeader(stringResource(R.string.achievements), stringResource(R.string.achievements_subtitle), onClose)
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item(key = "progress_summary") { Row(
                Modifier.fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(AppColors.Warning.copy(alpha = .18f), AppColors.Primary.copy(alpha = .08f))), RoundedCornerShape(16.dp))
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(painterResource(R.drawable.ic_achievement_medal), null, Modifier.size(38.dp), tint = Color.Unspecified)
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.achievements), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("$claimedCount / $totalAchievements", color = AppColors.Warning, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text(stringResource(R.string.overall_progress, overallProgress), color = AppColors.Secondary, fontSize = 11.sp)
                    LinearProgressIndicator(
                        progress = { completion },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = AppColors.Warning,
                        trackColor = Color.White.copy(alpha = .10f)
                    )
                }
            } }
            item(key = "progress_breakdown") {
                ProgressBreakdown(progressCategories)
            }
            item(key = "galactic_collection") {
                GalacticCollectionCard(collection)
            }
            item(key = "debris_collection") { DebrisCollectionCard(state) }
            item(key = "player_rank") {
                val rank = com.example.myapplication.MilestoneProgress.rank(state)
                val title = listOf(R.string.rank_noob, R.string.rank_novice, R.string.rank_professional, R.string.rank_veteran, R.string.rank_legend)[rank]
                Column(Modifier.fillMaxWidth().background(AppColors.Secondary.copy(alpha = .1f), RoundedCornerShape(14.dp)).padding(14.dp)) {
                    Text(stringResource(R.string.player_rank, stringResource(title)), color = AppColors.Warning, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.time_achievement_hint), color = AppColors.TextMuted, fontSize = 12.sp)
                }
            }
            com.example.myapplication.QuestDifficulty.entries.forEach { difficulty ->
                item(key = "difficulty_$difficulty") { DifficultyHeading(difficulty) }
                items(com.example.myapplication.MilestoneProgress.ordered(state, difficulty), key = { it.id }) { achievement ->
            val unlocked = achievement.id in state.unlockedAchievementIds
            val claimed = achievement.id in state.claimedAchievementIds
            val reward = if (achievement.rewardPrestigePoints > 0) {
                stringResource(R.string.achievement_reward_points, achievement.rewardPrestigePoints)
            } else {
                stringResource(R.string.achievement_reward_debris, formatNum(AchievementEngine.debrisReward(achievement, state)))
            }
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(
                        when { claimed -> Color.White.copy(alpha = .035f); unlocked -> AppColors.Warning.copy(alpha = .10f); else -> AppColors.Surface.copy(alpha = .82f) },
                        RoundedCornerShape(15.dp)
                    )
                    .padding(horizontal = 11.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_achievement_medal),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(30.dp).alpha(if (claimed) .42f else 1f)
                )
                Spacer(Modifier.width(9.dp))
                Column(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        stringResource(achievementTitle(achievement.id)),
                        color = AppColors.Secondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!claimed) {
                        val fraction = com.example.myapplication.MilestoneProgress.fraction(achievement.id, state)
                        LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth().height(4.dp),
                            color = AppColors.Primary, trackColor = AppColors.Outline)
                        Text("${(fraction * 100).toInt()}%", color = AppColors.Primary, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (achievement.rewardPrestigePoints == 0) {
                            Icon(painterResource(R.drawable.ic_currency_debris_v2), null, Modifier.size(14.dp), tint = Color.Unspecified)
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(reward, color = if (unlocked && !claimed) AppColors.Warning else AppColors.TextMuted, fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.claimAchievement(achievement.id) },
                    enabled = unlocked && !claimed,
                    modifier = Modifier.widthIn(min = 96.dp, max = 128.dp).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(0.dp, Color.Transparent),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Warning.copy(alpha = .18f), contentColor = AppColors.Warning),
                    style = CosmicButtonStyle.Reward
                ) {
                    Text(
                        stringResource(if (claimed) R.string.achievement_claimed else if (unlocked) R.string.achievement_claim else R.string.achievement_locked),
                        fontSize = 11.sp,
                        maxLines = 2,
                        lineHeight = 15.sp,
                        overflow = TextOverflow.Ellipsis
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
private fun ProgressBreakdown(categories: List<OverallProgressEngine.Category>) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(AppColors.Surface.copy(alpha = SpaceDesign.StrongSurfaceAlpha), RoundedCornerShape(SpaceDesign.CardRadius))
            .padding(SpaceDesign.CardPadding),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Text(
            stringResource(R.string.progress_breakdown),
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        categories.forEach { category ->
            val title = when (category.id) {
                "planets" -> R.string.progress_planets
                "upgrades" -> R.string.progress_upgrades
                "achievements" -> R.string.progress_achievements
                "technologies" -> R.string.progress_technologies
                else -> R.string.progress_station
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(title), Modifier.width(92.dp), color = AppColors.TextMuted, fontSize = 11.sp)
                LinearProgressIndicator(
                    progress = { category.fraction },
                    modifier = Modifier.weight(1f).height(5.dp).clip(CircleShape),
                    color = if (category.percent >= 100) AppColors.Warning else AppColors.Primary,
                    trackColor = Color.White.copy(alpha = SpaceDesign.TrackAlpha)
                )
                Text(
                    stringResource(R.string.progress_count, category.completed, category.total),
                    Modifier.width(58.dp),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun GalacticCollectionCard(collection: GalacticCollectionProgress) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF6F5AEF).copy(alpha = .22f), AppColors.Primary.copy(alpha = .10f))
                ),
                RoundedCornerShape(SpaceDesign.CardRadius)
            )
            .padding(SpaceDesign.CardPadding),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_goal_route_minimal), null, Modifier.size(30.dp), tint = Color.Unspecified)
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.galactic_collection), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.galactic_collection_subtitle), color = AppColors.TextMuted, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }
        LinearProgressIndicator(
            progress = { collection.fraction },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = Color(0xFF9F8BFF),
            trackColor = Color.White.copy(alpha = SpaceDesign.TrackAlpha)
        )
        Text(
            stringResource(R.string.collection_entries, collection.discoveredEntries, collection.totalEntries),
            color = AppColors.Secondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CollectionMetric(R.string.progress_planets, collection.planets, collection.totalPlanets, Modifier.weight(1f))
            CollectionMetric(R.string.collection_events, collection.eventTypes, collection.totalEventTypes, Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CollectionMetric(R.string.progress_achievements, collection.achievements, collection.totalAchievements, Modifier.weight(1f))
            CollectionMetric(R.string.collection_drones, collection.droneDiscoveries, collection.totalDrones, Modifier.weight(1f))
        }
        CollectionMetric(R.string.debris_collection, collection.debrisTypes, collection.totalDebrisTypes, Modifier.fillMaxWidth())
    }
}

@Composable
private fun CollectionMetric(label: Int, value: Int, total: Int, modifier: Modifier = Modifier) {
    Row(
        modifier.background(Color.White.copy(alpha = SpaceDesign.MutedSurfaceAlpha), RoundedCornerShape(10.dp)).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(stringResource(label), Modifier.weight(1f), color = AppColors.TextMuted, fontSize = 11.sp, maxLines = 2)
        Text("$value/$total", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable
fun PrestigeShopPanel(viewModel: GameViewModel, state: GameState, onClose: () -> Unit, modifier: Modifier = Modifier) {
    SpacePanel(
        stringResource(R.string.prestige_shop),
        stringResource(R.string.prestige_shop_subtitle),
        onClose,
        modifier,
        backgroundRes = R.drawable.bg_prestige_core_v3
    ) {
        item {
            Surface(modifier = Modifier.fillMaxWidth().height(68.dp), shape = RoundedCornerShape(16.dp), color = Color(0xCC091426), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8A77FF).copy(.28f))) {
                Box(Modifier.fillMaxSize()) {
                    Image(painterResource(R.drawable.ic_prestige_hologram_v2), null, Modifier.align(Alignment.CenterEnd).offset(x = 12.dp).size(94.dp).alpha(.10f), contentScale = ContentScale.Fit)
                    Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_prestige_hologram_v2), null, Modifier.size(24.dp), tint = Color.Unspecified)
                        Spacer(Modifier.width(9.dp))
                        Column {
                            Text(stringResource(R.string.prestige_balance), color = AppColors.TextMuted, fontSize = 11.sp)
                            Text("${state.prestigePoints}", color = Color(0xFFB8A7FF), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        items(Technology.entries, key = { it.name }) { technology ->
            val owned = technology in state.technologies
            val name = when (technology) {
                Technology.POWER_CORE -> R.string.technology_power_core
                Technology.OFFLINE_AI -> R.string.technology_offline_ai
                Technology.LUCK_MATRIX -> R.string.technology_luck_matrix
            }
            val description = when (technology) {
                Technology.POWER_CORE -> R.string.technology_power_core_desc
                Technology.OFFLINE_AI -> R.string.technology_offline_ai_desc
                Technology.LUCK_MATRIX -> R.string.technology_luck_matrix_desc
            }
            val icon = when (technology) {
                Technology.POWER_CORE -> R.drawable.ic_product_power_core
                Technology.OFFLINE_AI -> R.drawable.ic_product_offline_ai
                Technology.LUCK_MATRIX -> R.drawable.ic_product_luck_matrix
            }
            val accent = when (technology) {
                Technology.POWER_CORE -> Color(0xFFFF9D3D)
                Technology.OFFLINE_AI -> Color(0xFF55D9FF)
                Technology.LUCK_MATRIX -> Color(0xFFB987FF)
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xD90A1425),
                border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = if (owned) .12f else .32f))
            ) {
                Column(Modifier.background(Brush.horizontalGradient(listOf(accent.copy(.09f), Color.Transparent))).padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(42.dp), shape = RoundedCornerShape(12.dp), color = accent.copy(alpha = .11f), border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(.22f))) {
                            Image(painterResource(icon), null, Modifier.padding(8.dp), contentScale = ContentScale.Fit, alpha = if (owned) .42f else 1f)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(stringResource(name), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 15.sp)
                            Text(stringResource(description), color = AppColors.TextMuted, fontSize = 11.sp, lineHeight = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(R.drawable.ic_nav_prestige_minimal), null, Modifier.size(18.dp), tint = Color.Unspecified)
                            Spacer(Modifier.width(6.dp))
                            Text("${technology.cost}", color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        val canBuy = !owned && state.prestigePoints >= technology.cost
                        Surface(
                            modifier = Modifier.height(48.dp).widthIn(min = 104.dp)
                                .alpha(if (owned || canBuy) 1f else .38f)
                                .clickable(enabled = canBuy) { viewModel.buyTechnology(technology) },
                            shape = RoundedCornerShape(11.dp),
                            color = if (owned) {
                                AppColors.SurfaceRaised.copy(alpha = .72f)
                            } else {
                                accent.copy(alpha = if (canBuy) .18f else .08f)
                            },
                            border = if (owned) null else androidx.compose.foundation.BorderStroke(
                                1.dp,
                                accent.copy(alpha = if (canBuy) .58f else .24f)
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(stringResource(if (owned) R.string.prestige_owned else R.string.prestige_buy), color = if (owned) AppColors.TextMuted else accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatisticsPanel(viewModel: GameViewModel, state: GameState, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val upgradeIds = viewModel.clickItems.map { it.id }
    val categories = OverallProgressEngine.categories(state, upgradeIds)
    val overallProgress = OverallProgressEngine.percent(state, upgradeIds)
    SpacePanel(
        title = stringResource(R.string.statistics_and_achievements),
        subtitle = stringResource(R.string.statistics_subtitle),
        onClose = onClose,
        modifier = modifier
    ) {
        item(key = "completion") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(AppColors.Primary.copy(alpha = .18f), Color(0xFF6F5AEF).copy(alpha = .18f))
                        ),
                        RoundedCornerShape(SpaceDesign.CardRadius)
                    )
                    .padding(SpaceDesign.CardPadding),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.progress_breakdown), color = Color.White, fontWeight = FontWeight.Bold)
                    Text("$overallProgress%", color = AppColors.Primary, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
                LinearProgressIndicator(
                    progress = { overallProgress / 100f },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = AppColors.Primary,
                    trackColor = Color.White.copy(alpha = SpaceDesign.TrackAlpha)
                )
            }
        }
        item(key = "categories") { ProgressBreakdown(categories) }
        item(key = "planets") { StatisticRow(stringResource(R.string.stat_planets), "${state.ownedPlanets.size}/${EconomyBalance.MAX_PLANET_INDEX}") }
        item(key = "clicks") { StatisticRow(stringResource(R.string.stat_clicks), state.lifetimeStats.clicks.toString()) }
        item(key = "combo") { StatisticRow(stringResource(R.string.stat_best_combo), state.lifetimeStats.bestCombo.toString()) }
        item(key = "debris") { StatisticRow(stringResource(R.string.stat_debris_collected), formatNum(state.lifetimeStats.debrisCollected.toDouble())) }
        item(key = "drones") { StatisticRow(stringResource(R.string.stat_drones_discovered), "${state.discoveredDroneIds.count { it !in com.example.myapplication.HalloweenEvent.exclusiveDroneIds }}/${com.example.myapplication.GameResourceRegistry.STANDARD_DRONE_COUNT}") }
        item(key = "cases") { StatisticRow(stringResource(R.string.stat_cases_opened), state.lifetimeStats.casesOpened.toString()) }
        item(key = "events") { StatisticRow(stringResource(R.string.stat_events_completed), state.lifetimeStats.eventsCompleted.toString()) }
        item(key = "quests") { StatisticRow(stringResource(R.string.stat_quests), state.completedQuestIds.size.toString()) }
        item(key = "prestige") { StatisticRow(stringResource(R.string.stat_prestiges), state.lifetimeStats.prestiges.toString()) }
        item(key = "achievements") { StatisticRow(stringResource(R.string.stat_achievements), "${state.claimedAchievementIds.size}/${AchievementEngine.definitions.size}") }
    }
}

@Composable
private fun StatisticRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(AppColors.Surface.copy(alpha = SpaceDesign.StrongSurfaceAlpha), RoundedCornerShape(SpaceDesign.ControlRadius))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), color = Color.White.copy(alpha = .88f), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.width(12.dp))
        Text(value, color = Color.White, fontFamily = SpaceDisplayFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
    }
}

@Composable
private fun SpacePanel(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
    modifier: Modifier,
    backgroundRes: Int? = null,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    Card(
        modifier = modifier.widthIn(max = 720.dp).fillMaxWidth().fillMaxHeight(0.80f),
        shape = RoundedCornerShape(topStart = SpaceDesign.SheetRadius, topEnd = SpaceDesign.SheetRadius),
        colors = CardDefaults.cardColors(containerColor = AppColors.CardBackground),
        border = null
    ) {
        Box(Modifier.fillMaxSize()) {
            if (backgroundRes != null) {
                Image(
                    painter = painterResource(backgroundRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = .72f
                )
                Box(Modifier.fillMaxSize().background(Color(0xB807101D)))
            }
            Column(Modifier.fillMaxSize().padding(SpaceDesign.SheetPadding)) {
                SpaceSheetHeader(title, subtitle, onClose)
                Spacer(Modifier.height(14.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(bottom = 14.dp),
                content = content
            )
            }
        }
    }
}

@Composable fun HangarLauncherButton(onClick: () -> Unit) = LauncherIcon(R.drawable.ic_nav_hangar_minimal, R.string.open_hangar, onClick)
@Composable fun AchievementsLauncherButton(onClick: () -> Unit) = LauncherIcon(R.drawable.ic_achievement_medal, R.string.open_achievements, onClick)

@Composable
private fun LauncherIcon(icon: Int, description: Int, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = stringResource(description),
            modifier = Modifier.padding(11.dp),
            tint = Color.Unspecified
        )
    }
}

private fun achievementTitle(id: String): Int = when (id) {
    "click_100" -> R.string.achievement_click_100
    "click_1000" -> R.string.achievement_click_1000
    "click_10000" -> R.string.achievement_click_10000
    "click_100000" -> R.string.achievement_click_100000
    "fleet_5" -> R.string.achievement_fleet_5
    "fleet_12" -> R.string.achievement_fleet_12
    "fleet_50" -> R.string.achievement_fleet_50
    "salvage_10" -> R.string.achievement_salvage_10
    "salvage_15" -> R.string.achievement_salvage_15
    "salvage_20" -> R.string.achievement_salvage_20
    "salvage_28" -> R.string.achievement_salvage_28
    "collection_15" -> R.string.achievement_collection_15
    "collection_29" -> R.string.achievement_collection_29
    "planets_5" -> R.string.achievement_planets_5
    "planets_10" -> R.string.achievement_planets_10
    "planets_20" -> R.string.achievement_planets_20
    "planets_24" -> R.string.achievement_planets_24
    "events_10" -> R.string.achievement_events_10
    "events_50" -> R.string.achievement_events_50
    "cases_25" -> R.string.achievement_cases_25
    "cases_100" -> R.string.achievement_cases_100
    "prestige_1" -> R.string.achievement_prestige_1
    "prestige_5" -> R.string.achievement_prestige_5
    "click_250k" -> R.string.achievement_click_250k
    "click_1m" -> R.string.achievement_click_1m
    "click_5m" -> R.string.achievement_click_5m
    "debris_10m" -> R.string.achievement_debris_10m
    "debris_100m" -> R.string.achievement_debris_100m
    "debris_1b" -> R.string.achievement_debris_1b
    "debris_10b" -> R.string.achievement_debris_10b
    "cases_250" -> R.string.achievement_cases_250
    "cases_500" -> R.string.achievement_cases_500
    "cases_1000" -> R.string.achievement_cases_1000
    "events_100" -> R.string.achievement_events_100
    "events_250" -> R.string.achievement_events_250
    "events_500" -> R.string.achievement_events_500
    "prestige_10" -> R.string.achievement_prestige_10
    "prestige_25" -> R.string.achievement_prestige_25
    "prestige_50" -> R.string.achievement_prestige_50
    "fleet_100" -> R.string.achievement_fleet_100
    "fleet_250" -> R.string.achievement_fleet_250
    "fleet_500" -> R.string.achievement_fleet_500
    "parts_25" -> R.string.achievement_parts_25
    "parts_100" -> R.string.achievement_parts_100
    "parts_300" -> R.string.achievement_parts_300
    "station_5" -> R.string.achievement_station_5
    "station_10" -> R.string.achievement_station_10
    "station_20" -> R.string.achievement_station_20
    "planets_21" -> R.string.achievement_planets_21
    "planets_22" -> R.string.achievement_planets_22
    "planets_23" -> R.string.achievement_planets_23
    "wealth_1t" -> R.string.achievement_wealth_1t
    "wealth_1q" -> R.string.achievement_wealth_1q
    "tech_all" -> R.string.achievement_tech_all
    "achievements_40" -> R.string.achievement_achievements_40
    else -> R.string.unknown_item
}
