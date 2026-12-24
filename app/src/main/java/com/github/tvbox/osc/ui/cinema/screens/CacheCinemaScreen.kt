package com.github.tvbox.osc.ui.cinema.screens

import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.download.DownloadStorage
import com.github.tvbox.osc.ui.adapter.CacheGridAdapter
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaGlassPill
import com.github.tvbox.osc.ui.cinema.components.CinemaIcons
import com.github.tvbox.osc.ui.cinema.components.CinemaPosterImage
import com.github.tvbox.osc.ui.cinema.components.CinemaTopBar
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

data class CacheSeriesUi(
    val groupKey: String,
    val name: String,
    val pic: String?,
    val note: String?,
    val sizeText: String?
)

data class CacheCinemaUiState(
    val storageText: String = "已占用: …",
    val usedBytes: Long = 0L,
    val items: List<CacheSeriesUi> = emptyList()
)

private data class DeviceStorageInfo(
    val totalBytes: Long,
    val freeBytes: Long
)

private fun readDeviceStorage(): DeviceStorageInfo {
    return try {
        val stat = StatFs(Environment.getDataDirectory().path)
        DeviceStorageInfo(stat.totalBytes, stat.availableBytes)
    } catch (_: Throwable) {
        DeviceStorageInfo(0L, 0L)
    }
}

/**
 * 供 Java 版 CacheFragment 绑定的 Compose 桥接控制器（STRICHKA 风格存储容量条 + 16:9 离线列表）
 */
class CacheCinemaController(
    composeView: ComposeView,
    private val onClickItem: (CacheGridAdapter.Item) -> Unit,
    private val onLongClickItem: (CacheGridAdapter.Item) -> Unit,
    private val onClearAll: () -> Unit
) {
    private val state: MutableState<CacheCinemaUiState> = mutableStateOf(CacheCinemaUiState())

    private fun CacheSeriesUi.toAdapterItem(): CacheGridAdapter.Item = CacheGridAdapter.Item().apply {
        groupKey = this@toAdapterItem.groupKey
        name = this@toAdapterItem.name
        pic = this@toAdapterItem.pic
        note = this@toAdapterItem.note
        sizeText = this@toAdapterItem.sizeText
    }

    init {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        composeView.setContent {
            CinemaTheme {
                val ui = state.value
                val deviceStorage = remember(ui.usedBytes, ui.items.size) { readDeviceStorage() }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CinemaTokens.Bg)
                ) {
                    CinemaTopBar(
                        title = "离线缓存",
                        subtitle = if (ui.items.isNotEmpty()) "${ui.items.size} 部影片 · 长按删除" else null,
                        actions = {
                            if (ui.items.isNotEmpty()) {
                                CinemaGlassPill(
                                    text = "清空",
                                    leadingIcon = CinemaIcons.DeleteOutline,
                                    backgroundColor = CinemaTokens.SurfaceElevated,
                                    onClick = onClearAll
                                )
                            }
                        }
                    )

                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = CinemaTokens.FloatingDockClearance
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // STRICHKA 风格本机存储容量可视化条
                        item {
                            StorageSummaryCard(
                                appUsedBytes = ui.usedBytes,
                                storageText = ui.storageText,
                                deviceStorage = deviceStorage
                            )
                        }

                        if (ui.items.isEmpty()) {
                            item {
                                CinemaEmptyState(
                                    icon = CinemaIcons.DownloadDone,
                                    title = "暂无离线缓存",
                                    subtitle = "在影片详情页点击「缓存」即可离线下载整剧"
                                )
                            }
                        } else {
                            item {
                                Text(
                                    text = "已缓存影片",
                                    color = CinemaTokens.TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            itemsIndexed(
                                ui.items,
                                key = { index, item -> "${index}_${item.groupKey.ifEmpty { item.name }}" }
                            ) { _, item ->
                                CacheSeriesRowCard(
                                    item = item,
                                    onClick = { onClickItem(item.toAdapterItem()) },
                                    onLongClick = { onLongClickItem(item.toAdapterItem()) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun updateItems(items: List<CacheGridAdapter.Item>) {
        // 转为不可变 data class 快照，保证二段渲染回填 sizeText 后 Compose 必定触发重组
        val snapshots = items.map { item ->
            CacheSeriesUi(
                groupKey = item.groupKey.orEmpty(),
                name = item.name.orEmpty(),
                pic = item.pic,
                note = item.note,
                sizeText = item.sizeText
            )
        }
        state.value = state.value.copy(items = snapshots)
    }

    fun updateStorageText(text: String) {
        state.value = state.value.copy(storageText = text)
    }

    fun updateStorageStats(usedBytes: Long, text: String) {
        state.value = state.value.copy(usedBytes = usedBytes.coerceAtLeast(0L), storageText = text)
    }
}

@Composable
private fun StorageSummaryCard(
    appUsedBytes: Long,
    storageText: String,
    deviceStorage: DeviceStorageInfo
) {
    val total = deviceStorage.totalBytes.coerceAtLeast(1L)
    val free = deviceStorage.freeBytes.coerceIn(0L, total)
    val otherUsed = (total - free - appUsedBytes).coerceAtLeast(0L)
    val appFraction = if (appUsedBytes > 0L) (appUsedBytes.toFloat() / total.toFloat()).coerceIn(0.03f, 0.90f) else 0f
    val otherFraction = (otherUsed.toFloat() / total.toFloat()).coerceIn(0f, 1f - appFraction)
    val appDisplay = if (appUsedBytes > 0L) DownloadStorage.formatSize(appUsedBytes) else storageText.removePrefix("已占用:").trim()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CinemaTokens.Surface,
        border = BorderStroke(1.dp, CinemaTokens.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "本机存储",
                    color = CinemaTokens.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (deviceStorage.totalBytes > 0L) {
                    Text(
                        text = "可用 ${DownloadStorage.formatSize(free)} / ${DownloadStorage.formatSize(total)}",
                        color = CinemaTokens.TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // 分段存储条：#F1F667 (LumaPlay) + #4A4A52 (其他) + #232328 (可用)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(CinemaTokens.SurfaceHigher)
            ) {
                if (appFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(appFraction)
                            .background(CinemaTokens.Accent)
                    )
                }
                if (otherFraction > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(otherFraction)
                            .background(Color(0xFF52525B))
                    )
                }
                val remain = (1f - appFraction - otherFraction).coerceAtLeast(0.001f)
                Spacer(modifier = Modifier.weight(remain))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StorageLegendItem(color = CinemaTokens.Accent, text = "LumaPlay · $appDisplay")
                StorageLegendItem(color = Color(0xFF52525B), text = "其他占用")
                StorageLegendItem(color = CinemaTokens.SurfaceHigher, text = "可用")
            }
        }
    }
}

@Composable
private fun StorageLegendItem(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            color = CinemaTokens.TextSecondary,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CacheSeriesRowCard(
    item: CacheSeriesUi,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CinemaTokens.Surface,
        border = BorderStroke(1.dp, CinemaTokens.CardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(106.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(0.75.dp, CinemaTokens.CardBorder, RoundedCornerShape(10.dp))
                    .background(CinemaTokens.SurfaceElevated)
            ) {
                CinemaPosterImage(
                    url = item.pic,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    targetWidth = 360,
                    targetHeight = 220,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.name,
                    color = CinemaTokens.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sub = listOfNotNull(
                    item.note?.takeIf { it.isNotBlank() },
                    item.sizeText?.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                if (sub.isNotBlank()) {
                    Text(
                        text = sub,
                        color = CinemaTokens.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(CinemaTokens.SurfaceElevated)
                    .border(1.dp, CinemaTokens.CardBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "播放缓存",
                    tint = CinemaTokens.Accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
