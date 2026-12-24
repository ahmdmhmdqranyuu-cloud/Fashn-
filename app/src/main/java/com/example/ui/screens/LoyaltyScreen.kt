package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.cloud.CloudLoyaltySummary
import com.example.data.cloud.CloudLoyaltyTransaction
import com.example.data.cloud.LoyaltyRewardOption
import com.example.data.cloud.LoyaltyRules
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatEgp
import com.example.ui.theme.BrandGoldAccent
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBright
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun LoyaltyScreen(
    summary: CloudLoyaltySummary,
    transactions: List<CloudLoyaltyTransaction>,
    selectedRedeemPoints: Int,
    onSelectReward: (Int) -> Unit,
    onGoToCart: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val progressToNext = remember(summary.totalEarned) {
        val target = summary.nextTierTarget().coerceAtLeast(1L)
        (summary.totalEarned.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("loyalty_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
            }
            Column {
                Text(
                    text = "نقاط الولاء والمكافآت",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "اكسب نقاط مع كل طلب واستبدلها بخصومات فورية",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Loyalty Card
            item(key = "loyalty_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(BrandOrangeDeep, BrandOrangeBright, BrandGoldAccent)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.24f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Stars,
                                        contentDescription = null,
                                        tint = com.example.ui.theme.BeigeOnAccent,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "رصيدك الحالي",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.9f)
                                    )
                                    Text(
                                        text = "${summary.balance} نقطة",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 26.sp
                                        ),
                                        color = com.example.ui.theme.BeigeOnAccent
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.25f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = com.example.ui.theme.BeigeOnAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "فئة ${summary.tierName()}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = com.example.ui.theme.BeigeOnAccent
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (summary.totalEarned >= 1000) "أنت في أعلى مستوى!"
                                    else "التقدم نحو فئة ${summary.nextTierName()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.92f)
                                )
                                Text(
                                    text = "${summary.totalEarned} / ${summary.nextTierTarget()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = com.example.ui.theme.BeigeOnAccent
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progressToNext },
                                color = com.example.ui.theme.BeigeOnAccent,
                                trackColor = com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.3f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LoyaltyStatPill(
                                label = "مكتسب",
                                value = "${summary.totalEarned}",
                                modifier = Modifier.weight(1f)
                            )
                            LoyaltyStatPill(
                                label = "مستبدل",
                                value = "${summary.totalRedeemed}",
                                modifier = Modifier.weight(1f)
                            )
                            LoyaltyStatPill(
                                label = "القيمة التقريبية",
                                value = formatEgp(summary.balance * 0.25),
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                    }
                }
            }

            // Earning rules strip
            item(key = "earn_rules") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BrandGoldSoft,
                    border = BorderStroke(1.dp, BrandGoldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = BrandOrangeDeep,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = "كيف تجمع النقاط وتستبدلها؟",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = BrandOrangeDeep
                            )
                            Text(
                                text = "تكسب نقطة واحدة مقابل كل 10 ج.م من قيمة طلبك (بحد أدنى 10 نقاط لكل طلب)، وكل 100 نقطة تمنحك خصم 25 ج.م فوراً عند إتمام الشراء.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item(key = "rewards_header") {
                SectionHeader(title = "استبدال النقاط بخصومات", actionLabel = null)
            }

            items(LoyaltyRules.rewardOptions, key = { it.pointsRequired }) { option ->
                RewardOptionCard(
                    option = option,
                    currentBalance = summary.balance.toInt(),
                    isSelected = selectedRedeemPoints == option.pointsRequired,
                    onSelect = {
                        if (selectedRedeemPoints == option.pointsRequired) {
                            onSelectReward(0)
                        } else {
                            onSelectReward(option.pointsRequired)
                        }
                    },
                    onGoToCart = onGoToCart,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item(key = "history_header") {
                SectionHeader(title = "سجل حركات النقاط", actionLabel = null)
            }

            if (transactions.isEmpty()) {
                item(key = "no_tx") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "لا توجد حركات نقاط بعد. أتمم أول طلب لك لتبدأ بجمع نقاط الولاء والحصول على خصومات حصرية!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(transactions, key = { it.id }) { tx ->
                    LoyaltyTransactionCard(
                        transaction = tx,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoyaltyStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.22f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = com.example.ui.theme.BeigeOnAccent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.9f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RewardOptionCard(
    option: LoyaltyRewardOption,
    currentBalance: Int,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onGoToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canAfford = currentBalance >= option.pointsRequired
    val missing = (option.pointsRequired - currentBalance).coerceAtLeast(0)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) SuccessGreenSoft.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) SuccessGreen else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (canAfford) BrandOrange.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    tint = when {
                        isSelected -> SuccessGreen
                        canAfford -> BrandOrange
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (canAfford) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (canAfford) {
                        "يتطلب ${option.pointsRequired} نقطة"
                    } else {
                        "يتطلب ${option.pointsRequired} نقطة (متبقٍ $missing نقطة)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isSelected) {
                Column(horizontalAlignment = Alignment.End) {
                    OutlinedButton(
                        onClick = onSelect,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SuccessGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessGreen)
                    ) {
                        Text("مفعّل", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onGoToCart,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("استخدام الآن", style = MaterialTheme.typography.labelSmall)
                    }
                }
            } else {
                Button(
                    onClick = onSelect,
                    enabled = canAfford,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("redeem_option_${option.pointsRequired}")
                ) {
                    Text("استبدال", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LoyaltyTransactionCard(
    transaction: CloudLoyaltyTransaction,
    modifier: Modifier = Modifier
) {
    val isEarn = transaction.type == "EARN"
    val dateLabel = remember(transaction.createdAt) {
        transaction.createdAt?.toDate()?.let { date ->
            SimpleDateFormat("d MMM yyyy • hh:mm a", Locale("ar")).format(date)
        } ?: "الآن"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isEarn) SuccessGreenSoft else BrandOrange.copy(alpha = 0.14f))
            ) {
                Icon(
                    imageVector = if (isEarn) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                    contentDescription = null,
                    tint = if (isEarn) SuccessGreen else BrandOrangeDeep,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = if (isEarn) "+${transaction.points}" else "-${transaction.points}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (isEarn) SuccessGreen else BrandOrangeDeep
            )
        }
    }
}
