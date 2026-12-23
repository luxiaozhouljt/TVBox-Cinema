package com.github.tvbox.osc.ui.cinema.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import com.github.tvbox.osc.ui.adapter.CacheGridAdapter
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaGlassPill
import com.github.tvbox.osc.ui.cinema.components.CinemaPosterCard
import com.github.tvbox.osc.ui.cinema.components.CinemaTopBar
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

data class CacheCinemaUiState(
    val storageText: String = "已占用: …",
    val items: List<CacheGridAdapter.Item> = emptyList()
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
                                    leadingIcon = Icons.Rounded.DeleteOutline,
                                    onClick = onClearAll
                                )
                            }
                        }
                    )

                    if (ui.items.isEmpty()) {
                        CinemaEmptyState(
                            icon = Icons.Rounded.DownloadDone,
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
                            itemsIndexed(ui.items, key = { index, item -> "${index}_${item.groupKey ?: item.name.orEmpty()}" }) { _, item ->
                                CinemaPosterCard(
                                    title = item.name.orEmpty(),
                                    posterUrl = item.pic,
                                    badge = item.note,
                                    subtitle = item.sizeText,
                                    onClick = { onClickItem(item) },
                                    onLongClick = { onLongClickItem(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun updateItems(items: List<CacheGridAdapter.Item>) {
        state.value = state.value.copy(items = ArrayList(items))
    }

    fun updateStorageText(text: String) {
        state.value = state.value.copy(storageText = text)
    }
}
