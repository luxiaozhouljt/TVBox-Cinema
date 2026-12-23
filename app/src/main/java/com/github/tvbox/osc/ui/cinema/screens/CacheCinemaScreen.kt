package com.github.tvbox.osc.ui.cinema.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import com.github.tvbox.osc.ui.adapter.CacheGridAdapter
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaGlassPill
import com.github.tvbox.osc.ui.cinema.components.CinemaIcons
import com.github.tvbox.osc.ui.cinema.components.CinemaPosterCard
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
    val items: List<CacheSeriesUi> = emptyList()
)

/**
 * 供 Java 版 CacheFragment 绑定的 Compose 桥接控制器，复用原多线程磁盘计算与下载事件逻辑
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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CinemaTokens.Bg)
                ) {
                    CinemaTopBar(
                        title = "离线缓存",
                        subtitle = ui.storageText,
                        actions = {
                            if (ui.items.isNotEmpty()) {
                                CinemaGlassPill(
                                    text = "清空",
                                    leadingIcon = CinemaIcons.DeleteOutline,
                                    onClick = onClearAll
                                )
                            }
                        }
                    )

                    if (ui.items.isEmpty()) {
                        CinemaEmptyState(
                            icon = CinemaIcons.DownloadDone,
                            title = "暂无离线缓存",
                            subtitle = "在影片详情页点击「缓存」即可离线下载整剧"
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(ui.items, key = { index, item -> "${index}_${item.groupKey.ifEmpty { item.name }}" }) { _, item ->
                                CinemaPosterCard(
                                    title = item.name,
                                    posterUrl = item.pic,
                                    badge = item.note,
                                    subtitle = item.sizeText,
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
}
