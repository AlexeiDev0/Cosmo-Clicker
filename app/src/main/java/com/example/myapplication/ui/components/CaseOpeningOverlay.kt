package com.example.myapplication.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import com.example.myapplication.ui.components.cosmicIconPainter as painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.FleetConfig
import com.example.myapplication.CaseType
import com.example.myapplication.GameResourceRegistry
import com.example.myapplication.R
import com.example.myapplication.ui.theme.AppColors
import kotlinx.coroutines.delay

@Composable
fun CaseOpeningOverlay(
    isOpening: Boolean,
    caseType: CaseType,
    lastDroppedDrone: FleetConfig?,
    remainingCases: Int = 1,
    bundleRewards: List<Pair<FleetConfig, Int>> = emptyList(),
    showBundleSummary: Boolean = false,
    onFinishOpening: () -> Unit,
    onOpenAll: () -> Unit,
    onClearReward: () -> Unit,
    onClearBundleSummary: () -> Unit,
    onOpeningPulse: (Int) -> Unit = {},
    reduceMotion: Boolean = false
) {
    var hasClickedToOpen by remember { mutableStateOf(false) }
    var currentFrame by remember { mutableIntStateOf(1) }
    var displayedCaseType by remember { mutableStateOf(caseType) }
    var rewardPage by remember(showBundleSummary) { mutableIntStateOf(0) }
    val caseAccent = when (displayedCaseType) {
        CaseType.COMMON -> Color(0xFF9BBDC8)
        CaseType.RARE -> Color(0xFF79C6F4)
        CaseType.LEGENDARY -> Color(0xFFF0CB7D)
        CaseType.HALLOWEEN -> Color(0xFFFFA44B)
    }

    // Сброс состояния при закрытии
    LaunchedEffect(isOpening) {
        if (isOpening) {
            displayedCaseType = caseType
        } else {
            hasClickedToOpen = false
            currentFrame = 1
        }
    }

    // Анимация открытия запускается ТОЛЬКО после клика
    LaunchedEffect(hasClickedToOpen) {
        if (hasClickedToOpen) {
            if (reduceMotion) {
                currentFrame = 8
                onOpeningPulse(8)
                delay(100)
                onFinishOpening()
                return@LaunchedEffect
            }
            // Проигрываем анимацию 1..8 один раз
            for (frame in 1..8) {
                currentFrame = frame
                onOpeningPulse(frame)
                delay(CASE_FRAME_DURATION_MS)
            }
            delay(CASE_REVEAL_HOLD_MS)
            onFinishOpening()
        }
    }

    val infiniteTransition = if (isOpening && !reduceMotion) rememberInfiniteTransition(label = "case_idle") else null
    val bounceOffset = infiniteTransition?.animateFloat(
        initialValue = 0f, targetValue = -20f,
        animationSpec = infiniteRepeatable(tween(1000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = ""
    )?.value ?: 0f
    val textAlpha = infiniteTransition?.animateFloat(
        initialValue = 0.4f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = ""
    )?.value ?: 1f
    val openingShake = infiniteTransition?.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(75, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "caseOpeningShake"
    )?.value ?: 0f
    Box(modifier = Modifier.fillMaxSize()) {
        // ЭКРАН КЕЙСА (ОЖИДАНИЕ ИЛИ АНИМАЦИЯ)
        AnimatedVisibility(visible = isOpening, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.bg_case_vault_v3),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    alpha = .72f
                )
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .28f)))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!hasClickedToOpen) {
                        Text(
                            stringResource(R.string.case_tap_to_open),
                            color = AppColors.Primary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.graphicsLayer { alpha = textAlpha }
                        )
                        Spacer(modifier = Modifier.height(40.dp))
                    }

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = 0,
                                    y = if (!hasClickedToOpen) bounceOffset.dp.roundToPx() else 0
                                )
                            }
                            .graphicsLayer {
                                translationX = if (hasClickedToOpen && !reduceMotion) openingShake else 0f
                            }
                            .size(250.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!hasClickedToOpen) hasClickedToOpen = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier.fillMaxSize().background(caseAccent.copy(alpha = .05f), CircleShape)
                        )
                        Canvas(Modifier.fillMaxSize()) {
                            val rim = Size(size.width * .88f, size.height * .88f)
                            val origin = Offset(size.width * .06f, size.height * .06f)
                            drawArc(caseAccent.copy(alpha = .35f), 25f, 115f, false, origin, rim, style = Stroke(1.5.dp.toPx()))
                            drawArc(caseAccent.copy(alpha = .35f), 205f, 115f, false, origin, rim, style = Stroke(1.5.dp.toPx()))
                        }
                        Image(
                            painter = painterResource(id = GameResourceRegistry.caseFrame(displayedCaseType, currentFrame)),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(18.dp)
                        )
                        if (remainingCases > 1) {
                            Surface(
                                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                                shape = CircleShape,
                                color = Color(0xFF10284A),
                                border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.Primary.copy(alpha = 0.75f)),
                                shadowElevation = 10.dp
                            ) {
                                Text(
                                    text = "×$remainingCases",
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                    color = AppColors.Primary,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                    if (!hasClickedToOpen && remainingCases > 1) {
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = onOpenAll,
                            modifier = Modifier.fillMaxWidth(0.72f).heightIn(min = 48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary, contentColor = Color.Black),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.open_all_cases, remainingCases), fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // ЭКРАН НАГРАДЫ (ПОСЛЕ АНИМАЦИИ)
        AnimatedVisibility(
            visible = lastDroppedDrone != null,
            enter = if (reduceMotion) fadeIn() else fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = .65f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.bg_case_vault_v3),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillBounds,
                    alpha = .12f
                )
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .54f)))
                lastDroppedDrone?.let { drone ->
                    Column(
                        modifier = Modifier.padding(24.dp).widthIn(max = 300.dp).fillMaxWidth()
                            .background(AppColors.CardBackground, RoundedCornerShape(22.dp)).padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            rarityLabel(drone.rarity),
                            color = drone.rarity.color,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            stringResource(R.string.unlocked),
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        Box(contentAlignment = Alignment.Center) {
                            Box(modifier = Modifier.size(116.dp).shadow(16.dp, CircleShape, ambientColor = drone.rarity.color, spotColor = drone.rarity.color))
                            FleetIcon(item = drone, iconSize = 104.dp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            localizedDroneName(drone),
                            modifier = Modifier.fillMaxWidth(),
                            color = drone.rarity.color,
                            fontSize = 20.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onClearReward,
                            colors = ButtonDefaults.buttonColors(containerColor = drone.rarity.color),
                            modifier = Modifier.widthIn(min = 124.dp, max = 176.dp).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            compact = true
                        ) {
                            Text(
                                stringResource(R.string.collect),
                                color = Color.Black,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = showBundleSummary, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.92f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
                contentAlignment = Alignment.Center
            ) {
                Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 44.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.case_results_title), color = AppColors.Primary, fontSize = 26.sp, fontWeight = FontWeight.Black)
                    Text(stringResource(R.string.case_results_total, bundleRewards.sumOf { it.second }), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    Spacer(Modifier.height(18.dp))
                    val totalRewards = bundleRewards.sumOf { it.second }
                    val pageCount = (totalRewards + 9) / 10
                    val pageRewards = sequence {
                        bundleRewards.forEach { (drone, count) -> repeat(count) { yield(drone) } }
                    }.drop(rewardPage * 10).take(10).toList()
                    Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(2) { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                repeat(5) { column ->
                                    val drone = pageRewards.getOrNull(row * 5 + column)
                                    Box(Modifier.weight(1f).height(88.dp), contentAlignment = Alignment.Center) {
                                        if (drone != null) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                FleetIcon(item = drone, iconSize = 50.dp)
                                                Text(localizedDroneName(drone), color = drone.rarity.color,
                                                    fontSize = 8.sp, maxLines = 2, lineHeight = 9.sp,
                                                    textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (pageCount > 1) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Button(onClick = { rewardPage-- }, enabled = rewardPage > 0) { Text("‹") }
                                Text("${rewardPage + 1}/$pageCount", color = Color.White)
                                Button(onClick = { rewardPage++ }, enabled = rewardPage + 1 < pageCount) { Text("›") }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onClearBundleSummary, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.collect), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private const val CASE_FRAME_DURATION_MS = 280L
private const val CASE_REVEAL_HOLD_MS = 450L
