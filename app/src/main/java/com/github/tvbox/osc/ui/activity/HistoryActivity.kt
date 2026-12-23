package com.github.tvbox.osc.ui.activity

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.ToastUtils
import com.github.tvbox.osc.api.ApiConfig
import com.github.tvbox.osc.base.BaseVbActivity
import com.github.tvbox.osc.bean.VodInfo
import com.github.tvbox.osc.cache.RoomDataManger
import com.github.tvbox.osc.databinding.ActivityHistoryBinding
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaGlassPill
import com.github.tvbox.osc.ui.cinema.components.CinemaIcons
import com.github.tvbox.osc.ui.cinema.components.CinemaPosterCard
import com.github.tvbox.osc.ui.cinema.components.CinemaTopBar
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryActivity : BaseVbActivity<ActivityHistoryBinding>() {

    private val itemsState = mutableStateOf<List<VodInfo>>(emptyList())
    private val showClearDialog = mutableStateOf(false)

    override fun init() {
        mBinding.composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        mBinding.composeView.setContent {
            CinemaTheme {
                val items = itemsState.value
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CinemaTokens.Bg)
                ) {
                    CinemaTopBar(
                        title = "观看历史",
                        subtitle = if (items.isNotEmpty()) "共 ${items.size} 条 · 长按删除单条" else null,
                        onBack = { finish() },
                        actions = {
                            if (items.isNotEmpty()) {
                                CinemaGlassPill(
                                    text = "清空",
                                    leadingIcon = CinemaIcons.DeleteOutline,
                                    onClick = { showClearDialog.value = true }
                                )
                            }
                        }
                    )

                    if (items.isEmpty()) {
                        CinemaEmptyState(
                            icon = CinemaIcons.History,
                            title = "暂无观看记录",
                            subtitle = "播放过的影片会自动记录进度，下次打开一键续播"
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(items, key = { index, vod -> "${index}_${vod.sourceKey}_${vod.id}" }) { _, vod ->
                                CinemaPosterCard(
                                    title = vod.name.orEmpty(),
                                    posterUrl = vod.pic,
                                    badge = vod.playNote?.takeIf { it.isNotBlank() } ?: vod.note,
                                    onClick = { openDetail(vod) },
                                    onLongClick = { removeHistory(vod) }
                                )
                            }
                        }
                    }
                }

                if (showClearDialog.value) {
                    AlertDialog(
                        onDismissRequest = { showClearDialog.value = false },
                        containerColor = CinemaTokens.Surface,
                        titleContentColor = CinemaTokens.TextPrimary,
                        textContentColor = CinemaTokens.TextSecondary,
                        title = { Text("清空观看历史") },
                        text = { Text("确定清空全部观看历史记录吗？") },
                        dismissButton = {
                            TextButton(onClick = { showClearDialog.value = false }) {
                                Text("取消", color = CinemaTokens.TextSecondary)
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                showClearDialog.value = false
                                clearAll()
                            }) {
                                Text("确定", color = CinemaTokens.Danger)
                            }
                        }
                    )
                }
            }
        }
        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun openDetail(vod: VodInfo) {
        if (!vod.sourceKey.isNullOrEmpty() && ApiConfig.get().getSource(vod.sourceKey) != null) {
            val bundle = Bundle().apply {
                putString("id", vod.id)
                putString("sourceKey", vod.sourceKey)
            }
            jumpActivity(DetailActivity::class.java, bundle)
        } else if (!vod.name.isNullOrBlank()) {
            ToastUtils.showShort("当前订阅不含原站点，已按片名跳转搜索")
            val bundle = Bundle().apply { putString("title", vod.name) }
            jumpActivity(FastSearchActivity::class.java, bundle)
        } else {
            ToastUtils.showShort("当前订阅未找到该片源")
        }
    }

    private fun removeHistory(vod: VodInfo) {
        lifecycleScope.launch(Dispatchers.IO) {
            RoomDataManger.deleteVodRecord(vod.sourceKey, vod)
            withContext(Dispatchers.Main) {
                itemsState.value = itemsState.value.filterNot { it.id == vod.id && it.sourceKey == vod.sourceKey }
                ToastUtils.showShort("已删除记录")
            }
        }
    }

    private fun clearAll() {
        lifecycleScope.launch(Dispatchers.IO) {
            RoomDataManger.deleteVodRecordAll()
            withContext(Dispatchers.Main) {
                itemsState.value = emptyList()
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch(Dispatchers.IO) {
            val all = RoomDataManger.getAllVodRecord(100) ?: emptyList()
            all.forEach { vod ->
                if (!vod.playNote.isNullOrEmpty()) vod.note = vod.playNote
            }
            withContext(Dispatchers.Main) {
                itemsState.value = all.toList()
            }
        }
    }
}
