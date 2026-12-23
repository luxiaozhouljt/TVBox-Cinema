package com.github.tvbox.osc.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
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
import com.github.tvbox.osc.cache.RoomDataManger
import com.github.tvbox.osc.cache.VodCollect
import com.github.tvbox.osc.databinding.ActivityCollectBinding
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaGlassPill
import com.github.tvbox.osc.ui.cinema.components.CinemaPosterCard
import com.github.tvbox.osc.ui.cinema.components.CinemaTopBar
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CollectActivity : BaseVbActivity<ActivityCollectBinding>() {

    private val itemsState = mutableStateOf<List<VodCollect>>(emptyList())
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
                        title = "我的收藏",
                        subtitle = if (items.isNotEmpty()) "共 ${items.size} 部 · 长按移出收藏" else null,
                        onBack = { finish() },
                        actions = {
                            if (items.isNotEmpty()) {
                                CinemaGlassPill(
                                    text = "清空",
                                    leadingIcon = Icons.Rounded.DeleteOutline,
                                    onClick = { showClearDialog.value = true }
                                )
                            }
                        }
                    )

                    if (items.isEmpty()) {
                        CinemaEmptyState(
                            icon = Icons.Rounded.BookmarkBorder,
                            title = "暂无收藏影片",
                            subtitle = "在影片详情页点击「收藏」，即可快速回看"
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(items, key = { index, item -> "${index}_${item.id}" }) { _, item ->
                                val siteName = ApiConfig.get().getSource(item.sourceKey)?.name
                                CinemaPosterCard(
                                    title = item.name.orEmpty(),
                                    posterUrl = item.pic,
                                    badge = siteName,
                                    onClick = { openCollectItem(item) },
                                    onLongClick = { removeCollectItem(item) }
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
                        title = { Text("清空收藏") },
                        text = { Text("确定清空全部收藏影片吗？") },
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

    private fun openCollectItem(item: VodCollect) {
        if (ApiConfig.get().getSource(item.sourceKey) != null) {
            val bundle = Bundle().apply {
                putString("id", item.vodId)
                putString("sourceKey", item.sourceKey)
            }
            jumpActivity(DetailActivity::class.java, bundle)
        } else {
            val newIntent = Intent(this, FastSearchActivity::class.java).apply {
                putExtra("title", item.name)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(newIntent)
        }
    }

    private fun removeCollectItem(item: VodCollect) {
        lifecycleScope.launch(Dispatchers.IO) {
            RoomDataManger.deleteVodCollect(item.id)
            withContext(Dispatchers.Main) {
                itemsState.value = itemsState.value.filterNot { it.id == item.id }
                ToastUtils.showShort("已移出收藏")
            }
        }
    }

    private fun clearAll() {
        lifecycleScope.launch(Dispatchers.IO) {
            RoomDataManger.deleteVodCollectAll()
            withContext(Dispatchers.Main) {
                itemsState.value = emptyList()
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch(Dispatchers.IO) {
            val all = RoomDataManger.getAllVodCollect() ?: emptyList()
            withContext(Dispatchers.Main) {
                itemsState.value = all.toList()
            }
        }
    }
}
