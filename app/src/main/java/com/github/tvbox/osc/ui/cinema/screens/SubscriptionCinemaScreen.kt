package com.github.tvbox.osc.ui.cinema.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.bean.Subscription
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaTopBar
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

@Composable
fun SubscriptionCinemaScreen(
    subscriptions: List<Subscription>,
    onBack: () -> Unit,
    onShowTip: () -> Unit,
    onAdd: () -> Unit,
    onSelect: (Int) -> Unit,
    onTogglePin: (Int) -> Unit,
    onRename: (Int) -> Unit,
    onCopy: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaTokens.Bg)
    ) {
        CinemaTopBar(
            title = "订阅管理",
            subtitle = "点击切换片源，返回后自动生效",
            onBack = onBack,
            actions = {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(CinemaTokens.SurfacePill)
                        .border(1.dp, CinemaTokens.CardBorder, CircleShape)
                        .clickable(onClick = onShowTip),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HelpOutline,
                        contentDescription = "帮助",
                        tint = CinemaTokens.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Button(
                    onClick = onAdd,
                    shape = RoundedCornerShape(CinemaTokens.PillRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaTokens.Gold,
                        contentColor = CinemaTokens.OnGold
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("添加", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        )

        if (subscriptions.isEmpty()) {
            CinemaEmptyState(
                icon = Icons.Rounded.Subscriptions,
                title = "暂无订阅源",
                subtitle = "点击右上角「添加」导入网络或本地 TVBox 配置",
                actionLabel = "添加订阅",
                onAction = onAdd
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(subscriptions) { index, sub ->
                    val checked = sub.isChecked
                    Surface(
                        onClick = { onSelect(index) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (checked) CinemaTokens.GoldSoft else CinemaTokens.Surface,
                        border = BorderStroke(
                            1.dp,
                            if (checked) CinemaTokens.GoldBorder else CinemaTokens.CardBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (checked) CinemaTokens.Gold else CinemaTokens.TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = sub.name.orEmpty(),
                                            color = if (checked) CinemaTokens.GoldBright else CinemaTokens.TextPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (sub.isTop) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(CinemaTokens.SurfacePill)
                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                            ) {
                                                Text("置顶", color = CinemaTokens.GoldBright, fontSize = 10.sp)
                                            }
                                        }
                                        if (checked) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(CinemaTokens.Gold)
                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                            ) {
                                                Text("当前", color = CinemaTokens.OnGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = sub.url.orEmpty(),
                                        color = CinemaTokens.TextMuted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SubMiniAction(
                                    icon = Icons.Rounded.PushPin,
                                    label = if (sub.isTop) "取消置顶" else "置顶",
                                    onClick = { onTogglePin(index) }
                                )
                                SubMiniAction(
                                    icon = Icons.Rounded.Edit,
                                    label = "重命名",
                                    onClick = { onRename(index) }
                                )
                                SubMiniAction(
                                    icon = Icons.Rounded.ContentCopy,
                                    label = "复制",
                                    onClick = { onCopy(index) }
                                )
                                Spacer(Modifier.weight(1f))
                                if (!checked) {
                                    SubMiniAction(
                                        icon = Icons.Rounded.DeleteOutline,
                                        label = "删除",
                                        danger = true,
                                        onClick = { onDelete(index) }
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
private fun SubMiniAction(
    icon: ImageVector,
    label: String,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    val tint = if (danger) CinemaTokens.Danger else CinemaTokens.TextSecondary
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (danger) CinemaTokens.DangerSoft else CinemaTokens.SurfacePill)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(text = label, color = tint, fontSize = 11.sp)
    }
}
