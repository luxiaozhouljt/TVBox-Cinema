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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaGlassPill
import com.github.tvbox.osc.ui.cinema.components.CinemaPillChip
import com.github.tvbox.osc.ui.cinema.components.CinemaShimmerGrid
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

data class DetailFlagUi(
    val name: String,
    val selected: Boolean
)

data class DetailEpisodeUi(
    val name: String,
    val selected: Boolean,
    val cached: Boolean
)

data class DetailParseUi(
    val name: String,
    val selected: Boolean
)

data class DetailCinemaUiState(
    val isLoading: Boolean = true,
    val isEmpty: Boolean = false,
    val title: String = "",
    val siteName: String = "",
    val remark: String = "",
    val metaLine: String = "",
    val directorActorLine: String = "",
    val description: String = "",
    val isCollected: Boolean = false,
    val isPrivateBrowsing: Boolean = false,
    val hasPlaylist: Boolean = false,
    val isReverse: Boolean = false,
    val flags: List<DetailFlagUi> = emptyList(),
    val episodes: List<DetailEpisodeUi> = emptyList(),
    val showParseRow: Boolean = false,
    val parses: List<DetailParseUi> = emptyList()
)

interface DetailCinemaCallbacks {
    fun onFullscreen()
    fun onToggleCollect()
    fun onDownload()
    fun onCast()
    fun onSwitchSourceSite()
    fun onQuickLineChange()
    fun onSelectFlag(index: Int)
    fun onSelectEpisode(index: Int)
    fun onToggleSort()
    fun onShowAllSeries()
    fun onSelectParse(index: Int)
    fun onRetry()
    fun onPrivateTip()
}

class DetailCinemaController(
    composeView: ComposeView,
    private val callbacks: DetailCinemaCallbacks
) {
    private val uiState: MutableState<DetailCinemaUiState> = mutableStateOf(DetailCinemaUiState())

    init {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        composeView.setContent {
            CinemaTheme {
                DetailCinemaSheet(
                    state = uiState.value,
                    callbacks = callbacks
                )
            }
        }
    }

    fun update(state: DetailCinemaUiState) {
        uiState.value = state
    }
}

@Composable
private fun DetailCinemaSheet(
    state: DetailCinemaUiState,
    callbacks: DetailCinemaCallbacks
) {
    var synopsisExpanded by remember(state.title) { mutableStateOf(false) }
    val segmentSize = 20
    val segmentCount = remember(state.episodes.size) {
        if (state.episodes.size > segmentSize) (state.episodes.size + segmentSize - 1) / segmentSize else 0
    }
    val selectedEpisodeIdx = remember(state.episodes) {
        state.episodes.indexOfFirst { it.selected }.coerceAtLeast(0)
    }
    var selectedSegment by remember(state.flags, state.episodes.size, selectedEpisodeIdx) {
        mutableIntStateOf(if (segmentCount > 0) (selectedEpisodeIdx / segmentSize).coerceIn(0, segmentCount - 1) else 0)
    }

    when {
        state.isLoading -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CinemaTokens.Bg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CinemaTokens.Surface)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CinemaTokens.Surface)
                )
                Spacer(Modifier.height(6.dp))
                CinemaShimmerGrid(columns = 3, rows = 2)
            }
        }

        state.isEmpty -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CinemaTokens.Bg)
            ) {
                CinemaEmptyState(
                    icon = Icons.Rounded.ErrorOutline,
                    title = "暂无影片详情数据",
                    subtitle = "当前源可能暂时不可访问，可重试或切换其他片源",
                    actionLabel = "重新加载",
                    onAction = callbacks::onRetry
                )
            }
        }

        else -> {
            val useTwoColumns = remember(state.episodes) {
                state.episodes.any { it.name.length >= 6 }
            }
            val visibleEpisodes = remember(state.episodes, selectedSegment, segmentCount) {
                if (segmentCount <= 0) {
                    state.episodes.mapIndexed { idx, ep -> idx to ep }
                } else {
                    val start = selectedSegment * segmentSize
                    val end = (start + segmentSize).coerceAtMost(state.episodes.size)
                    (start until end).map { idx -> idx to state.episodes[idx] }
                }
            }
            val colCount = if (useTwoColumns) 2 else 4
            val episodeRows = remember(visibleEpisodes, colCount) {
                visibleEpisodes.chunked(colCount)
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CinemaTokens.Bg),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. 标题与元信息
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = state.title.ifBlank { "未知影片" },
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (state.remark.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CinemaTokens.GoldSoft)
                                        .border(0.75.dp, CinemaTokens.GoldBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = state.remark,
                                        color = CinemaTokens.GoldBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CinemaGlassPill(
                                text = "来源：${state.siteName.ifBlank { "默认源" }}",
                                trailingIcon = Icons.Rounded.SwapHoriz,
                                onClick = callbacks::onSwitchSourceSite
                            )
                            if (state.isPrivateBrowsing) {
                                CinemaGlassPill(
                                    text = "无痕",
                                    leadingIcon = Icons.Rounded.VisibilityOff,
                                    onClick = callbacks::onPrivateTip
                                )
                            }
                        }

                        if (state.metaLine.isNotBlank()) {
                            Text(
                                text = state.metaLine,
                                color = CinemaTokens.TextSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (state.description.isNotBlank() || state.directorActorLine.isNotBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CinemaTokens.Surface)
                                    .border(0.75.dp, CinemaTokens.CardBorder, RoundedCornerShape(12.dp))
                                    .clickable { synopsisExpanded = !synopsisExpanded }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (state.directorActorLine.isNotBlank() && synopsisExpanded) {
                                    Text(
                                        text = state.directorActorLine,
                                        color = CinemaTokens.TextMuted,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = state.description.ifBlank { state.directorActorLine },
                                        color = CinemaTokens.TextSecondary,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        maxLines = if (synopsisExpanded) 12 else 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = if (synopsisExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "展开简介",
                                        tint = CinemaTokens.TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. 四键操作栏：全屏播放 · 收藏 · 缓存 · 投屏
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = callbacks::onFullscreen,
                            modifier = Modifier.weight(1.25f).height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CinemaTokens.Gold,
                                contentColor = CinemaTokens.OnGold
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("全屏播放", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        DetailActionTile(
                            icon = if (state.isCollected) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            label = if (state.isCollected) "已收藏" else "收藏",
                            highlighted = state.isCollected,
                            onClick = callbacks::onToggleCollect,
                            modifier = Modifier.weight(1f)
                        )
                        DetailActionTile(
                            icon = Icons.Rounded.Download,
                            label = "缓存",
                            highlighted = false,
                            onClick = callbacks::onDownload,
                            modifier = Modifier.weight(1f)
                        )
                        DetailActionTile(
                            icon = Icons.Rounded.Cast,
                            label = "投屏",
                            highlighted = false,
                            onClick = callbacks::onCast,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 3. 解析线路（若外部源需要）
                if (state.showParseRow && state.parses.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "解析接口",
                                color = CinemaTokens.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(state.parses) { idx, parse ->
                                    CinemaPillChip(
                                        label = parse.name,
                                        selected = parse.selected,
                                        onClick = { callbacks.onSelectParse(idx) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. 播放线路区
                if (!state.hasPlaylist) {
                    item {
                        CinemaEmptyState(
                            icon = Icons.Rounded.ErrorOutline,
                            title = "暂无可播放线路",
                            subtitle = "点击上方来源按钮切换其他片源站点"
                        )
                    }
                } else {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "播放线路",
                                    color = CinemaTokens.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (state.flags.size > 1) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(onClick = callbacks::onQuickLineChange)
                                            .padding(horizontal = 6.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SwapHoriz,
                                            contentDescription = null,
                                            tint = CinemaTokens.Gold,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "快捷换线",
                                            color = CinemaTokens.Gold,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(state.flags) { idx, flag ->
                                    Surface(
                                        onClick = { callbacks.onSelectFlag(idx) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (flag.selected) CinemaTokens.GoldSoft else CinemaTokens.Surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (flag.selected) CinemaTokens.GoldBorder else CinemaTokens.CardBorder
                                        )
                                    ) {
                                        Text(
                                            text = flag.name,
                                            color = if (flag.selected) CinemaTokens.GoldBright else CinemaTokens.TextPrimary.copy(alpha = 0.85f),
                                            fontSize = 12.sp,
                                            fontWeight = if (flag.selected) FontWeight.SemiBold else FontWeight.Normal,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. 选集标题 + 分段胶囊 + 选集网格
                    item {
                        HorizontalDivider(thickness = 0.5.dp, color = CinemaTokens.Divider)
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "选集 (${state.episodes.size})",
                                    color = CinemaTokens.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(onClick = callbacks::onToggleSort)
                                            .padding(horizontal = 4.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SwapVert,
                                            contentDescription = null,
                                            tint = CinemaTokens.Gold,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = if (state.isReverse) "倒序" else "正序",
                                            color = CinemaTokens.Gold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(onClick = callbacks::onShowAllSeries)
                                            .padding(horizontal = 4.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ViewModule,
                                            contentDescription = null,
                                            tint = CinemaTokens.Gold,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "全部",
                                            color = CinemaTokens.Gold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            if (segmentCount > 1) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    itemsIndexed((0 until segmentCount).toList()) { segIdx, _ ->
                                        val start = segIdx * segmentSize + 1
                                        val end = ((segIdx + 1) * segmentSize).coerceAtMost(state.episodes.size)
                                        CinemaPillChip(
                                            label = "$start-$end",
                                            selected = segIdx == selectedSegment,
                                            onClick = { selectedSegment = segIdx }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    itemsIndexed(episodeRows) { _, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { (epIndex, ep) ->
                                EpisodeCard(
                                    episode = ep,
                                    onClick = { callbacks.onSelectEpisode(epIndex) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(colCount - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun DetailActionTile(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) CinemaTokens.GoldSoft else CinemaTokens.Surface,
        border = BorderStroke(
            1.dp,
            if (highlighted) CinemaTokens.GoldBorder else CinemaTokens.CardBorder
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) CinemaTokens.Gold else CinemaTokens.TextPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                color = if (highlighted) CinemaTokens.GoldBright else CinemaTokens.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EpisodeCard(
    episode: DetailEpisodeUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(11.dp),
        color = if (episode.selected) CinemaTokens.GoldSoft else CinemaTokens.Surface,
        border = BorderStroke(
            1.dp,
            if (episode.selected) CinemaTokens.GoldBorder else CinemaTokens.CardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (episode.selected) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = CinemaTokens.Gold,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = episode.name,
                color = if (episode.selected) CinemaTokens.GoldBright else CinemaTokens.TextPrimary,
                fontSize = 12.sp,
                fontWeight = if (episode.selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (episode.cached) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(CinemaTokens.Success)
                )
            }
        }
    }
}
