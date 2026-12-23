package com.github.tvbox.osc.ui.cinema.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.ui.cinema.components.CinemaGroupCard
import com.github.tvbox.osc.ui.cinema.components.CinemaMenuRow
import com.github.tvbox.osc.ui.cinema.components.CinemaTopBar
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

data class SettingChoiceSheetState(
    val title: String,
    val options: List<String>,
    val selectedIndex: Int,
    val onSelect: (Int) -> Unit
)

data class SettingCinemaUiState(
    val playerName: String = "Exo",
    val ijkCodec: String = "硬解码",
    val renderName: String = "TextureView",
    val scaleName: String = "正常适配",
    val pressSpeed: String = "2.0x",
    val backgroundPlayName: String = "画中画",
    val videoPurify: Boolean = true,
    val ijkCachePlay: Boolean = false,
    val homeRecName: String = "站点推荐",
    val historyNumName: String = "70条",
    val privateBrowsing: Boolean = false,
    val dnsName: String = "System",
    val wifiOnlyDownload: Boolean = false,
    val choiceSheet: SettingChoiceSheetState? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingCinemaScreen(
    state: SettingCinemaUiState,
    onBack: () -> Unit,
    onPickPlayer: () -> Unit,
    onPickIjkCodec: () -> Unit,
    onPickRender: () -> Unit,
    onPickScale: () -> Unit,
    onPickSpeed: () -> Unit,
    onPickBackgroundPlay: () -> Unit,
    onToggleVideoPurify: (Boolean) -> Unit,
    onToggleIjkCachePlay: (Boolean) -> Unit,
    onPickHomeRec: () -> Unit,
    onPickHistoryNum: () -> Unit,
    onTogglePrivateBrowsing: (Boolean) -> Unit,
    onEditLiveApi: () -> Unit,
    onPickDns: () -> Unit,
    onToggleWifiOnlyDownload: (Boolean) -> Unit,
    onBackup: () -> Unit,
    onClearCache: () -> Unit,
    onDismissChoiceSheet: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaTokens.Bg)
    ) {
        CinemaTopBar(
            title = "播放与系统设置",
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                SettingSectionLabel("播放与画面")
                Spacer(Modifier.height(8.dp))
                CinemaGroupCard {
                    CinemaMenuRow(
                        icon = Icons.Rounded.PlayCircle,
                        title = "默认播放内核",
                        trailingText = state.playerName,
                        trailingHighlight = true,
                        onClick = onPickPlayer
                    )
                    CinemaMenuRow(
                        icon = Icons.Rounded.Memory,
                        title = "IJK 解码方式",
                        trailingText = state.ijkCodec,
                        onClick = onPickIjkCodec
                    )
                    CinemaMenuRow(
                        icon = Icons.Rounded.Tv,
                        title = "视频渲染方式",
                        trailingText = state.renderName,
                        onClick = onPickRender
                    )
                    CinemaMenuRow(
                        icon = Icons.Rounded.AspectRatio,
                        title = "默认全屏画面模式",
                        subtitle = "仅提供「正常适配」与「铺满全屏」无拉伸模式",
                        trailingText = state.scaleName,
                        trailingHighlight = true,
                        onClick = onPickScale
                    )
                    CinemaMenuRow(
                        icon = Icons.Rounded.FastForward,
                        title = "长按快进倍速",
                        trailingText = state.pressSpeed,
                        onClick = onPickSpeed
                    )
                    CinemaMenuRow(
                        icon = Icons.Rounded.PictureInPictureAlt,
                        title = "后台播放 / 画中画",
                        trailingText = state.backgroundPlayName,
                        onClick = onPickBackgroundPlay
                    )
                    SettingSwitchRow(
                        icon = Icons.Rounded.FilterAlt,
                        title = "切片净化",
                        subtitle = "尝试过滤异常流媒体切片",
                        checked = state.videoPurify,
                        onCheckedChange = onToggleVideoPurify
                    )
                    SettingSwitchRow(
                        icon = Icons.Rounded.Cached,
                        title = "IJK 边播边缓存",
                        checked = state.ijkCachePlay,
                        showDivider = false,
                        onCheckedChange = onToggleIjkCachePlay
                    )
                }
            }

            item {
                SettingSectionLabel("浏览与隐私")
                Spacer(Modifier.height(8.dp))
                CinemaGroupCard {
                    CinemaMenuRow(
                        icon = Icons.Rounded.Home,
                        title = "首页精选展示",
                        trailingText = state.homeRecName,
                        onClick = onPickHomeRec
                    )
                    CinemaMenuRow(
                        icon = Icons.Rounded.History,
                        title = "保留历史记录数量",
                        trailingText = state.historyNumName,
                        onClick = onPickHistoryNum
                    )
                    SettingSwitchRow(
                        icon = Icons.Rounded.VisibilityOff,
                        title = "无痕浏览",
                        subtitle = "开启后不记录搜索历史与播放历史",
                        checked = state.privateBrowsing,
                        showDivider = false,
                        onCheckedChange = onTogglePrivateBrowsing
                    )
                }
            }

            item {
                SettingSectionLabel("网络与数据")
                Spacer(Modifier.height(8.dp))
                CinemaGroupCard {
                    CinemaMenuRow(
                        icon = Icons.Rounded.LiveTv,
                        title = "自定义直播源地址",
                        onClick = onEditLiveApi
                    )
                    CinemaMenuRow(
                        icon = Icons.Rounded.Dns,
                        title = "安全 DNS (DoH)",
                        trailingText = state.dnsName,
                        onClick = onPickDns
                    )
                    SettingSwitchRow(
                        icon = Icons.Rounded.Wifi,
                        title = "离线缓存仅使用 Wi-Fi",
                        checked = state.wifiOnlyDownload,
                        onCheckedChange = onToggleWifiOnlyDownload
                    )
                    CinemaMenuRow(
                        icon = Icons.Rounded.Backup,
                        title = "配置备份与恢复",
                        onClick = onBackup
                    )
                    CinemaMenuRow(
                        icon = Icons.Rounded.CleaningServices,
                        title = "清空应用临时缓存",
                        showDivider = false,
                        onClick = onClearCache
                    )
                }
            }

            item { Spacer(Modifier.height(14.dp)) }
        }
    }

    val sheet = state.choiceSheet
    if (sheet != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissChoiceSheet,
            sheetState = sheetState,
            containerColor = CinemaTokens.Surface,
            contentColor = CinemaTokens.TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = sheet.title,
                    color = CinemaTokens.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(sheet.options) { idx, option ->
                        val selected = idx == sheet.selectedIndex
                        Surface(
                            onClick = {
                                sheet.onSelect(idx)
                                onDismissChoiceSheet()
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) CinemaTokens.GoldSoft else CinemaTokens.SurfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (selected) CinemaTokens.GoldBorder else CinemaTokens.CardBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = option,
                                    color = if (selected) CinemaTokens.GoldBright else CinemaTokens.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = CinemaTokens.Gold,
                                        modifier = Modifier.size(18.dp)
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
private fun SettingSectionLabel(text: String) {
    Text(
        text = text,
        color = CinemaTokens.TextMuted,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    showDivider: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CinemaTokens.GoldSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CinemaTokens.Gold,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = CinemaTokens.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = CinemaTokens.TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CinemaTokens.OnGold,
                    checkedTrackColor = CinemaTokens.Gold,
                    uncheckedThumbColor = CinemaTokens.TextSecondary,
                    uncheckedTrackColor = CinemaTokens.SurfaceHigher,
                    uncheckedBorderColor = CinemaTokens.CardBorder
                )
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 62.dp, end = 16.dp),
                thickness = 0.5.dp,
                color = CinemaTokens.Divider
            )
        }
    }
}
