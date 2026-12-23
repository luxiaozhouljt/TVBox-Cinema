package com.github.tvbox.osc.ui.cinema.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.bean.Movie
import com.github.tvbox.osc.bean.MovieSort
import com.github.tvbox.osc.bean.SourceBean
import com.github.tvbox.osc.bean.VodInfo
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaGlassPill
import com.github.tvbox.osc.ui.cinema.components.CinemaPillChip
import com.github.tvbox.osc.ui.cinema.components.CinemaPosterCard
import com.github.tvbox.osc.ui.cinema.components.CinemaPosterImage
import com.github.tvbox.osc.ui.cinema.components.CinemaSectionHeader
import com.github.tvbox.osc.ui.cinema.components.CinemaShimmerGrid
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

data class CategoryFeedState(
    val videos: List<Movie.Video> = emptyList(),
    val page: Int = 1,
    val maxPage: Int = 1,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasLoaded: Boolean = false,
    val errorMsg: String? = null
)

data class HomeCinemaUiState(
    val siteName: String = "TVBox",
    val isBootLoading: Boolean = true,
    val bootError: String? = null,
    val tabs: List<MovieSort.SortData> = emptyList(),
    val selectedTabIndex: Int = 0,
    val featuredVideos: List<Movie.Video> = emptyList(),
    val continueWatching: List<VodInfo> = emptyList(),
    val categoryFeeds: Map<String, CategoryFeedState> = emptyMap(),
    val filterRevision: Int = 0,
    val showSiteSheet: Boolean = false,
    val availableSites: List<SourceBean> = emptyList(),
    val activeSiteKey: String = "",
    val showFilterSheet: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeCinemaScreen(
    state: HomeCinemaUiState,
    onOpenSiteSwitch: () -> Unit,
    onDismissSiteSwitch: () -> Unit,
    onSelectSite: (SourceBean) -> Unit,
    onOpenSubscriptions: () -> Unit,
    onRefreshAll: () -> Unit,
    onOpenSearch: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenFilter: () -> Unit,
    onDismissFilter: () -> Unit,
    onApplyFilter: (Map<String, String>) -> Unit,
    onLoadMoreCategory: (MovieSort.SortData) -> Unit,
    onRetryCategory: (MovieSort.SortData) -> Unit,
    onClickVideo: (Movie.Video) -> Unit,
    onLongClickVideo: (Movie.Video) -> Unit,
    onClickHistory: (VodInfo) -> Unit
) {
    val activeTab = state.tabs.getOrNull(state.selectedTabIndex)
    val activeFilterCount = remember(activeTab, state.filterRevision) {
        activeTab?.filterSelectCount() ?: 0
    }
    val hasFilters = activeTab != null && activeTab.id != "my0" && !activeTab.filters.isNullOrEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaTokens.Bg)
            .statusBarsPadding()
    ) {
        // 顶部栏：站点切换胶囊 + 沉浸搜索条
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CinemaGlassPill(
                text = state.siteName.ifBlank { "选择片源" },
                onClick = onOpenSiteSwitch,
                onLongClick = onRefreshAll,
                leadingDotColor = CinemaTokens.Gold,
                trailingIcon = Icons.Rounded.KeyboardArrowDown,
                modifier = Modifier.widthIn(max = 148.dp)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(CinemaTokens.PillRadius))
                    .background(CinemaTokens.Surface)
                    .border(1.dp, CinemaTokens.CardBorder, RoundedCornerShape(CinemaTokens.PillRadius))
                    .clickable(onClick = onOpenSearch)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "搜索",
                    tint = CinemaTokens.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "搜索影片、类型或线路",
                    color = CinemaTokens.TextMuted,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 分类胶囊条 + 筛选按钮
        if (state.tabs.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(state.tabs) { index, tab ->
                        val title = if (tab.id == "my0") "精选" else tab.name.orEmpty()
                        CinemaPillChip(
                            label = title,
                            selected = index == state.selectedTabIndex,
                            onClick = { onSelectTab(index) }
                        )
                    }
                }
                if (hasFilters) {
                    val label = if (activeFilterCount > 0) "筛选($activeFilterCount)" else "筛选"
                    CinemaPillChip(
                        label = label,
                        selected = activeFilterCount > 0,
                        leadingIcon = Icons.Rounded.Tune,
                        onClick = onOpenFilter,
                        modifier = Modifier.padding(end = 14.dp, start = 6.dp)
                    )
                }
            }
        }

        // 主体内容
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.isBootLoading -> {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(196.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CinemaTokens.Surface)
                        )
                        Spacer(Modifier.height(18.dp))
                        CinemaShimmerGrid(columns = 3, rows = 3)
                    }
                }

                !state.bootError.isNullOrBlank() && state.tabs.isEmpty() -> {
                    CinemaEmptyState(
                        icon = Icons.Rounded.ErrorOutline,
                        title = "片源加载失败",
                        subtitle = state.bootError,
                        actionLabel = "重试加载",
                        onAction = onRefreshAll
                    )
                }

                activeTab == null -> {
                    CinemaEmptyState(
                        icon = Icons.Rounded.MovieFilter,
                        title = "暂无可用影视源",
                        subtitle = "可在「订阅管理」切换或导入新的 TVBox 源",
                        actionLabel = "管理订阅",
                        onAction = onOpenSubscriptions
                    )
                }

                activeTab.id == "my0" -> {
                    FeaturedHomeFeed(
                        featuredVideos = state.featuredVideos,
                        continueWatching = state.continueWatching,
                        onClickVideo = onClickVideo,
                        onLongClickVideo = onLongClickVideo,
                        onClickHistory = onClickHistory,
                        onRefresh = onRefreshAll
                    )
                }

                else -> {
                    val feed = state.categoryFeeds[activeTab.id] ?: CategoryFeedState(isLoading = true)
                    CategoryGridFeed(
                        sortData = activeTab,
                        feed = feed,
                        onLoadMore = { onLoadMoreCategory(activeTab) },
                        onRetry = { onRetryCategory(activeTab) },
                        onClickVideo = onClickVideo,
                        onLongClickVideo = onLongClickVideo
                    )
                }
            }
        }
    }

    // 站点切换底部抽屉
    if (state.showSiteSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissSiteSwitch,
            sheetState = sheetState,
            containerColor = CinemaTokens.Surface,
            contentColor = CinemaTokens.TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 26.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "切换片源站点",
                        color = CinemaTokens.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    CinemaGlassPill(
                        text = "订阅管理",
                        leadingIcon = Icons.Rounded.Subscriptions,
                        onClick = {
                            onDismissSiteSwitch()
                            onOpenSubscriptions()
                        }
                    )
                }
                Spacer(Modifier.height(14.dp))
                if (state.availableSites.isEmpty()) {
                    CinemaEmptyState(
                        icon = Icons.Rounded.Subscriptions,
                        title = "暂无可选站点",
                        actionLabel = "去订阅管理",
                        onAction = {
                            onDismissSiteSwitch()
                            onOpenSubscriptions()
                        }
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height((state.availableSites.size.coerceAtMost(7) * 58).dp)
                    ) {
                        items(state.availableSites) { site ->
                            val isActive = site.key == state.activeSiteKey
                            Surface(
                                onClick = { onSelectSite(site) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isActive) CinemaTokens.GoldSoft else CinemaTokens.SurfaceElevated,
                                border = BorderStroke(
                                    1.dp,
                                    if (isActive) CinemaTokens.GoldBorder else CinemaTokens.CardBorder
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
                                        text = site.name.orEmpty(),
                                        color = if (isActive) CinemaTokens.GoldBright else CinemaTokens.TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isActive) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "当前选中",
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

    // 分类筛选底部抽屉
    if (state.showFilterSheet && activeTab != null && !activeTab.filters.isNullOrEmpty()) {
        CinemaFilterSheet(
            sortData = activeTab,
            onDismiss = onDismissFilter,
            onApply = onApplyFilter
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FeaturedHomeFeed(
    featuredVideos: List<Movie.Video>,
    continueWatching: List<VodInfo>,
    onClickVideo: (Movie.Video) -> Unit,
    onLongClickVideo: (Movie.Video) -> Unit,
    onClickHistory: (VodInfo) -> Unit,
    onRefresh: () -> Unit
) {
    if (featuredVideos.isEmpty() && continueWatching.isEmpty()) {
        CinemaEmptyState(
            icon = Icons.Rounded.MovieFilter,
            title = "暂无推荐影片",
            subtitle = "可切换顶部分类标签浏览或刷新当前片源",
            actionLabel = "刷新片源",
            onAction = onRefresh
        )
        return
    }

    val heroItems = remember(featuredVideos) { featuredVideos.take(4) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. 沉浸式 Hero 推荐大卡
        if (heroItems.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                val pagerState = rememberPagerState(pageCount = { heroItems.size })
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        HeroSpotlightCard(
                            video = heroItems[page],
                            onPlay = { onClickVideo(heroItems[page]) }
                        )
                    }
                    if (heroItems.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(heroItems.size) { index ->
                                val selected = index == pagerState.currentPage
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .height(4.dp)
                                        .width(if (selected) 18.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) CinemaTokens.Gold else CinemaTokens.SurfaceHigher)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. 继续观看横滑条
        if (continueWatching.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CinemaSectionHeader(
                        title = "继续观看",
                        trailingText = "断点续播"
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(continueWatching.take(10)) { item ->
                            ContinueWatchingCard(
                                vodInfo = item,
                                onClick = { onClickHistory(item) }
                            )
                        }
                    }
                }
            }
        }

        // 3. 影院海报流
        if (featuredVideos.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CinemaSectionHeader(
                    title = "影院片单",
                    trailingText = "${featuredVideos.size} 部",
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            itemsIndexed(featuredVideos, key = { index, it -> "${index}_${it.sourceKey}_${it.id}" }) { _, video ->
                CinemaPosterCard(
                    title = video.name.orEmpty(),
                    posterUrl = video.pic,
                    badge = video.note?.takeIf { it.isNotBlank() },
                    subtitle = video.year.takeIf { it > 0 }?.toString(),
                    onClick = { onClickVideo(video) },
                    onLongClick = { onLongClickVideo(video) }
                )
            }
        }
    }
}

@Composable
private fun HeroSpotlightCard(
    video: Movie.Video,
    onPlay: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, CinemaTokens.CardBorder, RoundedCornerShape(20.dp))
            .background(CinemaTokens.Surface)
            .clickable(onClick = onPlay)
    ) {
        CinemaPosterImage(
            url = video.pic,
            contentDescription = video.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // 电影暗角渐变遮罩
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x33090B10),
                        0.45f to Color(0x66090B10),
                        1.0f to Color(0xF5090B10)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!video.note.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC090B10))
                            .border(0.75.dp, CinemaTokens.GoldBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = video.note,
                            color = CinemaTokens.GoldBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                if (video.year > 0) {
                    Text(
                        text = video.year.toString(),
                        color = CinemaTokens.TextPrimary.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x99090B10))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = video.name.orEmpty(),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onPlay,
                        shape = RoundedCornerShape(CinemaTokens.PillRadius),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaTokens.Gold,
                            contentColor = CinemaTokens.OnGold
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "立即播放",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!video.type.isNullOrBlank()) {
                        Text(
                            text = video.type,
                            color = CinemaTokens.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(
    vodInfo: VodInfo,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.width(178.dp),
        shape = RoundedCornerShape(14.dp),
        color = CinemaTokens.Surface,
        border = BorderStroke(1.dp, CinemaTokens.CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(46.dp)
                    .height(62.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CinemaTokens.SurfaceElevated)
            ) {
                CinemaPosterImage(
                    url = vodInfo.pic,
                    contentDescription = vodInfo.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(Color(0xB3090B10)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = CinemaTokens.Gold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = vodInfo.name.orEmpty(),
                    color = CinemaTokens.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val note = vodInfo.playNote?.takeIf { it.isNotBlank() }
                    ?: vodInfo.note?.takeIf { it.isNotBlank() }
                    ?: "点击续播"
                Text(
                    text = note,
                    color = CinemaTokens.GoldBright,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CategoryGridFeed(
    sortData: MovieSort.SortData,
    feed: CategoryFeedState,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onClickVideo: (Movie.Video) -> Unit,
    onLongClickVideo: (Movie.Video) -> Unit
) {
    when {
        feed.isLoading && feed.videos.isEmpty() -> {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                CinemaShimmerGrid(columns = 3, rows = 4)
            }
        }

        feed.videos.isEmpty() -> {
            CinemaEmptyState(
                icon = Icons.Rounded.MovieFilter,
                title = "该分类暂无匹配内容",
                subtitle = feed.errorMsg ?: "可尝试清空筛选条件或刷新列表",
                actionLabel = "重新加载",
                onAction = onRetry
            )
        }

        else -> {
            val gridState = rememberLazyGridState()
            val shouldLoadMore by remember(feed.videos.size, feed.page, feed.maxPage, feed.isLoadingMore) {
                derivedStateOf {
                    val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                    feed.page <= feed.maxPage &&
                        !feed.isLoadingMore &&
                        feed.videos.isNotEmpty() &&
                        lastVisible >= feed.videos.size - 6
                }
            }
            LaunchedEffect(shouldLoadMore) {
                if (shouldLoadMore) {
                    onLoadMore()
                }
            }

            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(feed.videos) { video ->
                    val isFolder = video.tag == "folder" || video.tag == "cover"
                    CinemaPosterCard(
                        title = video.name.orEmpty(),
                        posterUrl = video.pic,
                        badge = if (isFolder) "目录" else video.note?.takeIf { it.isNotBlank() },
                        subtitle = video.year.takeIf { it > 0 }?.toString(),
                        onClick = { onClickVideo(video) },
                        onLongClick = { onLongClickVideo(video) }
                    )
                }
                if (feed.isLoadingMore) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = CinemaTokens.Gold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CinemaFilterSheet(
    sortData: MovieSort.SortData,
    onDismiss: () -> Unit,
    onApply: (Map<String, String>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val draft = remember(sortData) {
        mutableStateMapOf<String, String>().apply {
            if (sortData.filterSelect != null) {
                putAll(sortData.filterSelect)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CinemaTokens.Surface,
        contentColor = CinemaTokens.TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${sortData.name} · 筛选",
                    color = CinemaTokens.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "重置",
                    color = CinemaTokens.Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { draft.clear() }
                )
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                items(sortData.filters) { filter ->
                    val currentVal = draft[filter.key].orEmpty()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = filter.name.orEmpty(),
                            color = CinemaTokens.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filter.values?.forEach { (display, value) ->
                                val isSelected = (currentVal.isEmpty() && value.isEmpty()) || currentVal == value
                                CinemaPillChip(
                                    label = display,
                                    selected = isSelected,
                                    onClick = {
                                        if (value.isEmpty()) {
                                            draft.remove(filter.key)
                                        } else {
                                            draft[filter.key] = value
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(CinemaTokens.PillRadius),
                    border = BorderStroke(1.dp, CinemaTokens.CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CinemaTokens.TextPrimary)
                ) {
                    Text("取消")
                }
                Button(
                    onClick = { onApply(draft.toMap()) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(CinemaTokens.PillRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaTokens.Gold,
                        contentColor = CinemaTokens.OnGold
                    )
                ) {
                    Text("应用筛选", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
