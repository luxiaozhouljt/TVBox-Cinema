package com.github.tvbox.osc.ui.cinema.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.ui.cinema.components.CinemaGlassPill
import com.github.tvbox.osc.ui.cinema.components.CinemaGroupCard
import com.github.tvbox.osc.ui.cinema.components.CinemaIcons
import com.github.tvbox.osc.ui.cinema.components.CinemaMenuRow
import com.github.tvbox.osc.ui.cinema.components.CinemaStatCard
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

data class MyCinemaUiState(
    val versionText: String = "v3.1.1",
    val activeSubName: String = "默认公开源",
    val siteCount: Int = 0,
    val historyCount: Int = 0,
    val collectCount: Int = 0,
    val cacheSizeText: String = "0 B",
    val playerSummary: String = "Exo · 正常适配",
    val showLive: Boolean = true
)

interface MyCinemaCallbacks {
    fun onHistory()
    fun onCollect()
    fun onCache()
    fun onLive()
    fun onSubscription()
    fun onSetting()
    fun onAbout()
}

class MyCinemaController(
    composeView: ComposeView,
    private val callbacks: MyCinemaCallbacks
) {
    private val state: MutableState<MyCinemaUiState> = mutableStateOf(MyCinemaUiState())

    init {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        composeView.setContent {
            CinemaTheme {
                val ui = state.value
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CinemaTokens.Bg)
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 顶部影院抬头
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "我的影院",
                                    color = CinemaTokens.TextPrimary,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "当前订阅：${ui.activeSubName}" + if (ui.siteCount > 0) " · ${ui.siteCount} 个片库" else "",
                                    color = CinemaTokens.TextSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            CinemaGlassPill(
                                text = ui.versionText,
                                onClick = callbacks::onAbout
                            )
                        }
                    }

                    // 观影数据三格速览卡
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CinemaStatCard(
                                value = ui.historyCount.toString(),
                                label = "观看历史",
                                onClick = callbacks::onHistory,
                                modifier = Modifier.weight(1f)
                            )
                            CinemaStatCard(
                                value = ui.collectCount.toString(),
                                label = "我的收藏",
                                onClick = callbacks::onCollect,
                                modifier = Modifier.weight(1f)
                            )
                            CinemaStatCard(
                                value = ui.cacheSizeText,
                                label = "离线缓存",
                                onClick = callbacks::onCache,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // 常用功能分组
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "片源与播放",
                                color = CinemaTokens.TextMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            CinemaGroupCard {
                                CinemaMenuRow(
                                    icon = CinemaIcons.Subscriptions,
                                    title = "订阅管理",
                                    subtitle = "导入网络或本地 TVBox 订阅源，支持多源切换",
                                    trailingText = ui.activeSubName,
                                    trailingHighlight = true,
                                    onClick = callbacks::onSubscription
                                )
                                if (ui.showLive) {
                                    CinemaMenuRow(
                                        icon = CinemaIcons.LiveTv,
                                        title = "频道直播",
                                        subtitle = "电视频道与自定义直播源播放",
                                        onClick = callbacks::onLive
                                    )
                                }
                                CinemaMenuRow(
                                    icon = Icons.Rounded.Settings,
                                    title = "播放与系统设置",
                                    subtitle = "内核解码、画面模式、安全 DNS 与缓存规则",
                                    trailingText = ui.playerSummary,
                                    showDivider = false,
                                    onClick = callbacks::onSetting
                                )
                            }
                        }
                    }

                    // 记录与管理
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "观影记录",
                                color = CinemaTokens.TextMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            CinemaGroupCard {
                                CinemaMenuRow(
                                    icon = CinemaIcons.History,
                                    title = "观看历史",
                                    trailingText = "${ui.historyCount} 条",
                                    onClick = callbacks::onHistory
                                )
                                CinemaMenuRow(
                                    icon = CinemaIcons.Bookmark,
                                    title = "我的收藏",
                                    trailingText = "${ui.collectCount} 部",
                                    onClick = callbacks::onCollect
                                )
                                CinemaMenuRow(
                                    icon = CinemaIcons.DownloadForOffline,
                                    title = "离线缓存",
                                    trailingText = ui.cacheSizeText,
                                    showDivider = false,
                                    onClick = callbacks::onCache
                                )
                            }
                        }
                    }

                    // 关于
                    item {
                        CinemaGroupCard {
                            CinemaMenuRow(
                                icon = Icons.Rounded.Info,
                                title = "关于与开源协议",
                                subtitle = "AGPL-3.0 · ExoPlayer / IJKPlayer",
                                trailingText = ui.versionText,
                                showDivider = false,
                                onClick = callbacks::onAbout
                            )
                        }
                    }

                    item { Spacer(Modifier.height(10.dp)) }
                }
            }
        }
    }

    fun update(uiState: MyCinemaUiState) {
        state.value = uiState
    }
}
