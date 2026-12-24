package com.github.tvbox.osc.ui.cinema.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaIcons
import com.github.tvbox.osc.ui.cinema.components.CinemaPillChip
import com.github.tvbox.osc.ui.cinema.components.CinemaShimmerGrid
import com.github.tvbox.osc.ui.cinema.components.CinemaSpecBadge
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

@OptIn(ExperimentalLayoutApi::class)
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
    val selectedEpisodeName = remember(state.episodes, selectedEpisodeIdx) {
        state.episodes.getOrNull(selectedEpisodeIdx)?.name.orEmpty()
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
                        .height(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CinemaTokens.Surface)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CinemaTokens.Surface)
                )
                Spacer(Modifier.height(4.dp))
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
                    icon = CinemaIcons.ErrorOutline,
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. 电影级标题 + 元信息 + STRICHKA 规格小方标行
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = state.title.ifBlank { "未知影片" },
                            color = CinemaTokens.TextPrimary,
                            fontSize = 24.sp,
                            lineHeight = 29.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.45).sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (state.metaLine.isNotBlank()) {
                            Text(
                                text = state.metaLine,
                                color = CinemaTokens.TextSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (state.remark.isNotBlank()) {
                                CinemaSpecBadge(text = state.remark, highlighted = true)
                            }
                            CinemaSpecBadge(
                                text = "片源 · ${state.siteName.ifBlank { "默认源" }}",
                                modifier = Modifier.clickable(onClick = callbacks::onSwitchSourceSite)
                            )
                            if (state.flags.isNotEmpty()) {
                                CinemaSpecBadge(text = "${state.flags.size} 条线路")
                            }
                            if (state.isPrivateBrowsing) {
                                CinemaSpecBadge(
                                    text = "无痕模式",
                                    modifier = Modifier.clickable(onClick = callbacks::onPrivateTip)
                                )
                            }
                        }
                    }
                }

                // 2. STRICHKA 标志性全宽 #F1F667 主播放按钮 + 4 键拇指区极简图标行
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        val playBtnText = if (selectedEpisodeName.isNotBlank() && state.episodes.size > 1) {
                            "全屏播放 · $selectedEpisodeName"
                        } else {
                            "全屏播放"
                        }
                        Button(
                            onClick = callbacks::onFullscreen,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CinemaTokens.Accent,
                                contentColor = CinemaTokens.OnGold
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = playBtnText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // 4 列拇指区极简操作栏（与 STRICHKA 详情页一致）
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            DetailThumbAction(
                                icon = if (state.isCollected) CinemaIcons.Bookmark else CinemaIcons.BookmarkBorder,
                                label = if (state.isCollected) "已收藏" else "收藏",
                                highlighted = state.isCollected,
                                onClick = callbacks::onToggleCollect,
                                modifier = Modifier.weight(1f)
                            )
                            DetailThumbAction(
                                icon = CinemaIcons.Download,
                                label = "缓存",
                                highlighted = false,
                                onClick = callbacks::onDownload,
                                modifier = Modifier.weight(1f)
                            )
                            DetailThumbAction(
                                icon = CinemaIcons.Cast,
                                label = "投屏",
                                highlighted = false,
                                onClick = callbacks::onCast,
                                modifier = Modifier.weight(1f)
                            )
                            DetailThumbAction(
                                icon = CinemaIcons.SwapHoriz,
                                label = "换源",
                                highlighted = false,
                                onClick = callbacks::onSwitchSourceSite,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 3. 极简可展开简介
                if (state.description.isNotBlank() || state.directorActorLine.isNotBlank()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CinemaTokens.Surface)
                                .clickable { synopsisExpanded = !synopsisExpanded }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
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
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    maxLines = if (synopsisExpanded) 14 else 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(4.dp))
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

                // 4. 解析接口（若外部源提供）
                if (state.showParseRow && state.parses.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "解析接口",
                                color = CinemaTokens.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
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

                // 5. 播放线路区
                if (!state.hasPlaylist) {
                    item {
                        CinemaEmptyState(
                            icon = CinemaIcons.ErrorOutline,
                            title = "暂无可播放线路",
                            subtitle = "点击上方「换源」切换其他片源站点"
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
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (state.flags.size > 1) {
                                    Text(
                                        text = "快捷换线 ›",
                                        color = CinemaTokens.Accent,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(onClick = callbacks::onQuickLineChange)
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(state.flags) { idx, flag ->
                                    CinemaPillChip(
                                        label = flag.name,
                                        selected = flag.selected,
                                        onClick = { callbacks.onSelectFlag(idx) }
                                    )
                                }
                            }
                        }
                    }

                    // 6. 选集区（分段 + 自适应等宽网格）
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
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(CinemaTokens.SurfaceElevated)
                                            .clickable(onClick = callbacks::onToggleSort)
                                            .padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = CinemaIcons.SwapVert,
                                            contentDescription = null,
                                            tint = CinemaTokens.Accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (state.isReverse) "倒序" else "正序",
                                            color = CinemaTokens.TextPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(CinemaTokens.SurfaceElevated)
                                            .clickable(onClick = callbacks::onShowAllSeries)
                                            .padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = CinemaIcons.ViewModule,
                                            contentDescription = null,
                                            tint = CinemaTokens.Accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "全部",
                                            color = CinemaTokens.TextPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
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

                    item { Spacer(Modifier.height(18.dp)) }
                }
            }
        }
    }
}

@Composable
private fun DetailThumbAction(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlighted) CinemaTokens.Accent else CinemaTokens.TextPrimary,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            color = if (highlighted) CinemaTokens.Accent else CinemaTokens.TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (highlighted) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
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
        shape = RoundedCornerShape(12.dp),
        color = if (episode.selected) CinemaTokens.GoldSoft else CinemaTokens.Surface,
        border = BorderStroke(
            width = if (episode.selected) 1.25.dp else 1.dp,
            color = if (episode.selected) CinemaTokens.GoldBorder else CinemaTokens.CardBorder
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
                    tint = CinemaTokens.Accent,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = episode.name,
                color = if (episode.selected) CinemaTokens.Accent else CinemaTokens.TextPrimary,
                fontSize = 12.sp,
                fontWeight = if (episode.selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (episode.cached) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(CinemaTokens.Positive)
                )
            }
        }
    }
}
