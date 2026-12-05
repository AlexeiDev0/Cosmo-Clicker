package com.example.myapplication.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.myapplication.*
import com.example.myapplication.R
import com.example.myapplication.ui.theme.AppColors
import com.example.myapplication.utils.formatNum

@Composable
fun ShopAdRewards(state: GameState, amount: Double, status: RewardedAdStatus, rewardType: ShopAdReward,
    onWatch: (ShopAdReward, Double) -> Unit, onOpenCase: () -> Unit) {
    val busy = status == RewardedAdStatus.LOADING || status == RewardedAdStatus.SHOWING
    Card(colors = CardDefaults.cardColors(containerColor = AppColors.CardBackground),
        shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(
                    painter = androidx.compose.ui.res.painterResource(if (rewardType == ShopAdReward.COMMON_CASE)
                        R.drawable.minimal_case_common_1_v5 else R.drawable.ic_currency_debris_v2),
                    contentDescription = null,
                    modifier = Modifier.size(56.dp).border(1.dp, AppColors.Primary.copy(alpha = .45f), RoundedCornerShape(12.dp)).padding(4.dp),
                    contentScale = ContentScale.Fit
                )
                Column {
                    Text(stringResource(if (rewardType == ShopAdReward.COMMON_CASE) R.string.common_case else R.string.debris),
                        color = AppColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.shop_ad_rewards), color = AppColors.TextMuted, fontSize = 11.sp)
                }
            }
            if (rewardType == ShopAdReward.DEBRIS) {
                Button(onClick = { onWatch(ShopAdReward.DEBRIS, amount) }, enabled = !busy,
                    modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.shop_ad_debris, formatNum(amount)))
                }
            }
            if (rewardType == ShopAdReward.COMMON_CASE) {
                Button(onClick = {
                    if (state.shopCaseAdProgress >= ShopAdRewardEngine.CASE_ADS) onOpenCase()
                    else onWatch(ShopAdReward.COMMON_CASE, 0.0)
                }, enabled = !busy && ShopAdRewardEngine.canWatchCase(state), modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.shopCaseAdProgress >= ShopAdRewardEngine.CASE_ADS)
                        stringResource(R.string.shop_ad_open_case)
                    else stringResource(R.string.shop_ad_case, state.shopCaseAdProgress))
                }
            }
            if (status == RewardedAdStatus.LOADING || status == RewardedAdStatus.SHOWING || status == RewardedAdStatus.UNAVAILABLE) {
                Text(stringResource(when (status) {
                    RewardedAdStatus.LOADING -> R.string.ad_loading
                    RewardedAdStatus.SHOWING -> R.string.ad_showing
                    else -> R.string.shop_ad_unavailable
                }), color = AppColors.TextMuted, fontSize = 11.sp)
            }
            if (BuildConfig.TEST_ADS) Text(stringResource(R.string.ad_test_mode), color = AppColors.TextMuted, fontSize = 11.sp)
        }
    }
}
