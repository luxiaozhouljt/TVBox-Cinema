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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.bean.Movie
import com.github.tvbox.osc.bean.MovieSort
import com.github.tvbox.osc.bean.SourceBean
import com.github.tvbox.osc.bean.VodInfo
import com.github.tvbox.osc.ui.cinema.components.CinemaCircleIconButton
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaGlassPill
import com.github.tvbox.osc.ui.cinema.components.CinemaIcons
import com.github.tvbox.osc.ui.cinema.components.CinemaPillChip
import com.github.tvbox.osc.ui.cinema.components.CinemaPosterCard
import com.github.tvbox.osc.ui.cinema.components.CinemaPosterImage
import com.github.tvbox.osc.ui.cinema.components.CinemaSectionHeader
import com.github.tvbox.osc.ui.cinema.components.CinemaShimmerGrid
import com.github.tvbox.osc.ui.cinema.components.CinemaSpecBadge
import com.github.tvbox.osc.ui.cinema.components.LumaBrandMark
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
    val siteName: String = "LumaPlay",
    val hasSubscription: Boolean = false,
    val isBootLoading: Boolean = true,
    val bootError: String? = null,
    val tabs: List<MovieSort.SortData> = emptyList(),
    val selectedTabIndex: Int = 0,
    val featuredVideos: List<Movie.Video> = emptyList(),
    val continueWatching: List<VodInfo> = emptyList(),
    val collectedKeys: Set<String> = emptySet(),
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
    onQuickCollectVideo: (Movie.Video) -> Unit = {},
    onClickHistory: (VodInfo) -> Unit
) {
    val activeTab = state.tabs.getOrNull(state.selectedTabIndex)
    val activeFilterCount = remember(activeTab, state.filterRevision) {
        activeTab?.filterSelectCount() ?: 0
    }
    val hasFilters = activeTab != null && activeTab.id != "my0" && !activeTab.filters.isNullOrEmpty()
    val isImmersiveFeatured = activeTab?.id == "my0" && !state.isBootLoading && state.featuredVideos.isNotEmpty()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaTokens.Bg)
    ) {
        if (isImmersiveFeatured) {
            // STRICHKA 风格沉浸全出血精选首页：Hero 直通状态栏，顶栏与磨砂分类胶囊悬浮其上
            FeaturedHomeFeed(
                siteName = state.siteName,
                tabs = state.tabs,
                selectedTabIndex = state.selectedTabIndex,
                featuredVideos = state.featuredVideos,
                continueWatching = state.continueWatching,
                collectedKeys = state.collectedKeys,
                onOpenSiteSwitch = onOpenSiteSwitch,
                onRefreshAll = onRefreshAll,
                onSelectTab = onSelectTab,
                onClickVideo = onClickVideo,
                onLongClickVideo = onLongClickVideo,
                onQuickCollectVideo = onQuickCollectVideo,
                onClickHistory = onClickHistory
            )
        } else {
            // 分类浏览 / 启动加载 / 空态视图：简洁顶部栏 + 分类胶囊 + 内容网格
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                HomeTopHeaderRow(
                    siteName = state.siteName,
                    onOpenSiteSwitch = onOpenSiteSwitch,
                    onRefreshAll = onRefreshAll
                )

                if (state.tabs.isNotEmpty()) {
                    HomeCategoryPillStrip(
                        tabs = state.tabs,
                        selectedTabIndex = state.selectedTabIndex,
                        hasFilters = hasFilters,
                        activeFilterCount = activeFilterCount,
                        frosted = false,
                        onSelectTab = onSelectTab,
                        onOpenFilter = onOpenFilter
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        state.isBootLoading -> {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(260.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(CinemaTokens.Surface)
                                )
                                Spacer(Modifier.height(18.dp))
                                CinemaShimmerGrid(columns = 3, rows = 3)
                            }
                        }

                        !state.bootError.isNullOrBlank() && state.tabs.isEmpty() -> {
                            CinemaEmptyState(
                                icon = CinemaIcons.ErrorOutline,
                                title = "片源加载失败",
                                subtitle = state.bootError,
                                actionLabel = "重试加载",
                                onAction = onRefreshAll,
                                secondaryActionLabel = "订阅管理",
                                onSecondaryAction = onOpenSubscriptions,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = CinemaTokens.FloatingDockClearance)
                            )
                        }

                        activeTab == null && !state.hasSubscription -> {
                            CinemaEmptyState(
                                icon = CinemaIcons.Subscriptions,
                                title = "尚未配置订阅源",
                                subtitle = "请点击下方按钮导入外部 TVBox 订阅地址或本地配置文件",
                                actionLabel = "添加订阅源",
                                onAction = onOpenSubscriptions,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = CinemaTokens.FloatingDockClearance)
                            )
                        }

                        activeTab == null -> {
                            CinemaEmptyState(
                                icon = CinemaIcons.MovieFilter,
                                title = "当前站点暂无分类数据",
                                subtitle = "该站点可能响应超时或暂无可用分类，可切换其他站点或重试",
                                actionLabel = "切换站点",
                                onAction = onOpenSiteSwitch,
                                secondaryActionLabel = "重试加载",
                                onSecondaryAction = onRefreshAll,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = CinemaTokens.FloatingDockClearance)
                            )
                        }

                        activeTab.id == "my0" -> {
                            if (state.continueWatching.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    CinemaSectionHeader(
                                        title = "继续观看",
                                        trailingText = "断点续播",
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        items(state.continueWatching.take(10)) { item ->
                                            ContinueWatchingWideCard(
                                                vodInfo = item,
                                                onClick = { onClickHistory(item) }
                                            )
                                        }
                                    }
                                    CinemaEmptyState(
                                        icon = CinemaIcons.MovieFilter,
                                        title = "当前站点暂无精选推荐",
                                        subtitle = "可切换顶部分类标签浏览或切换其他站点",
                                        actionLabel = "切换站点",
                                        onAction = onOpenSiteSwitch
                                    )
                                }
                            } else {
                                CinemaEmptyState(
                                    icon = CinemaIcons.MovieFilter,
                                    title = "暂无推荐影片",
                                    subtitle = "可切换顶部分类标签浏览或刷新当前片源",
                                    actionLabel = "刷新片源",
                                    onAction = onRefreshAll,
                                    secondaryActionLabel = "订阅管理",
                                    onSecondaryAction = onOpenSubscriptions
                                )
                            }
                        }

                        else -> {
                            val feed = state.categoryFeeds[activeTab.id] ?: CategoryFeedState(isLoading = true)
                            key(activeTab.id, state.filterRevision) {
                                CategoryGridFeed(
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
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    CinemaGlassPill(
                        text = "订阅管理",
                        leadingIcon = CinemaIcons.Subscriptions,
                        backgroundColor = CinemaTokens.SurfaceElevated,
                        onClick = {
                            onDismissSiteSwitch()
                            onOpenSubscriptions()
                        }
                    )
                }
                Spacer(Modifier.height(14.dp))
                if (state.availableSites.isEmpty()) {
                    CinemaEmptyState(
                        icon = CinemaIcons.Subscriptions,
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
                                        color = if (isActive) CinemaTokens.Accent else CinemaTokens.TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isActive) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "当前选中",
                                            tint = CinemaTokens.Accent,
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

@Composable
private fun HomeTopHeaderRow(
    siteName: String,
    onOpenSiteSwitch: () -> Unit,
    onRefreshAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        LumaBrandMark()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CinemaGlassPill(
                text = siteName.ifBlank { "选择片源" },
                onClick = onOpenSiteSwitch,
                onLongClick = onRefreshAll,
                leadingDotColor = CinemaTokens.Accent,
                trailingIcon = Icons.Rounded.KeyboardArrowDown,
                modifier = Modifier.widthIn(max = 152.dp)
            )
            CinemaCircleIconButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = "刷新片源",
                onClick = onRefreshAll,
                size = 34.dp,
                iconSize = 17.dp
            )
        }
    }
}

@Composable
private fun HomeCategoryPillStrip(
    tabs: List<MovieSort.SortData>,
    selectedTabIndex: Int,
    hasFilters: Boolean,
    activeFilterCount: Int,
    frosted: Boolean,
    onSelectTab: (Int) -> Unit,
    onOpenFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(tabs) { index, tab ->
                val title = if (tab.id == "my0") "精选" else tab.name.orEmpty()
                CinemaPillChip(
                    label = title,
                    selected = index == selectedTabIndex,
                    frosted = frosted,
                    onClick = { onSelectTab(index) }
                )
            }
        }
        if (hasFilters) {
            val label = if (activeFilterCount > 0) "筛选($activeFilterCount)" else "筛选"
            CinemaPillChip(
                label = label,
                selected = activeFilterCount > 0,
                frosted = frosted,
                leadingIcon = CinemaIcons.Tune,
                onClick = onOpenFilter,
                modifier = Modifier.padding(end = 16.dp, start = 6.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FeaturedHomeFeed(
    siteName: String,
    tabs: List<MovieSort.SortData>,
    selectedTabIndex: Int,
    featuredVideos: List<Movie.Video>,
    continueWatching: List<VodInfo>,
    collectedKeys: Set<String>,
    onOpenSiteSwitch: () -> Unit,
    onRefreshAll: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onClickVideo: (Movie.Video) -> Unit,
    onLongClickVideo: (Movie.Video) -> Unit,
    onQuickCollectVideo: (Movie.Video) -> Unit,
    onClickHistory: (VodInfo) -> Unit
) {
    val heroItems = remember(featuredVideos) { featuredVideos.take(4) }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(bottom = CinemaTokens.FloatingDockClearance),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. 全出血单焦点 Hero（STRICHKA Play-First 布局，直通状态栏并承载顶部悬浮条）
        item(span = { GridItemSpan(maxLineSpan) }) {
            val pagerState = rememberPagerState(pageCount = { heroItems.size })
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(472.dp)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val video = heroItems[page]
                    val key = "${video.sourceKey.orEmpty()}_${video.id.orEmpty()}"
                    ImmersiveHeroPage(
                        video = video,
                        siteName = siteName,
                        isCollected = collectedKeys.contains(key),
                        onPlay = { onClickVideo(video) },
                        onCollect = { onQuickCollectVideo(video) },
                        onInfo = { onClickVideo(video) }
                    )
                }

                // 顶部悬浮栏 + 磨砂分类胶囊直接叠在 Hero 海报顶部暗角上
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0xCC0A0A0B),
                                0.72f to Color(0x660A0A0B),
                                1.0f to Color.Transparent
                            )
                        )
                        .statusBarsPadding()
                ) {
                    HomeTopHeaderRow(
                        siteName = siteName,
                        onOpenSiteSwitch = onOpenSiteSwitch,
                        onRefreshAll = onRefreshAll
                    )
                    if (tabs.size > 1) {
                        HomeCategoryPillStrip(
                            tabs = tabs,
                            selectedTabIndex = selectedTabIndex,
                            hasFilters = false,
                            activeFilterCount = 0,
                            frosted = true,
                            onSelectTab = onSelectTab,
                            onOpenFilter = {}
                        )
                    }
                }

                // 底部极简轮播圆点
                if (heroItems.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(heroItems.size) { index ->
                            val selected = index == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(4.dp)
                                    .width(if (selected) 18.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) CinemaTokens.TextPrimary else Color(0x4DFFFFFF))
                            )
                        }
                    }
                }
            }
        }

        // 2. 继续观看 16:9 宽幅剧照横滑行（配荧光黄进度条）
        if (continueWatching.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CinemaSectionHeader(
                        title = "继续观看",
                        trailingText = "断点续播",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(continueWatching.take(10)) { item ->
                            ContinueWatchingWideCard(
                                vodInfo = item,
                                onClick = { onClickHistory(item) }
                            )
                        }
                    }
                }
            }
        }

        // 3. 精选片库（3 列 2:3 竖版海报墙）
        item(span = { GridItemSpan(maxLineSpan) }) {
            CinemaSectionHeader(
                title = "精选片单",
                trailingText = "${featuredVideos.size} 部",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )
        }

        // Grid 内部自带左右 16dp 留白：用每行 3 列自定义 Row 包裹最整洁，避免 Hero 全出血与网格边距冲突
        val chunkedVideos = featuredVideos.chunked(3)
        itemsIndexed(
            items = chunkedVideos,
            key = { rowIdx, row -> "row_${rowIdx}_${row.firstOrNull()?.id}" },
            span = { _, _ -> GridItemSpan(maxLineSpan) }
        ) { _, rowVideos ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowVideos.forEach { video ->
                    CinemaPosterCard(
                        title = video.name.orEmpty(),
                        posterUrl = video.pic,
                        badge = video.note?.takeIf { it.isNotBlank() },
                        subtitle = video.year.takeIf { it > 0 }?.toString(),
                        onClick = { onClickVideo(video) },
                        onLongClick = { onLongClickVideo(video) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(3 - rowVideos.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ImmersiveHeroPage(
    video: Movie.Video,
    siteName: String,
    isCollected: Boolean,
    onPlay: () -> Unit,
    onCollect: () -> Unit,
    onInfo: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onPlay)
    ) {
        CinemaPosterImage(
            url = video.pic,
            contentDescription = video.name,
            contentScale = ContentScale.Crop,
            targetWidth = 720,
            targetHeight = 960,
            modifier = Modifier.fillMaxSize()
        )
        // 无缝融底 OLED 黑色渐变遮罩
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x550A0A0B),
                        0.32f to Color(0x140A0A0B),
                        0.62f to Color(0x990A0A0B),
                        0.86f to Color(0xEE0A0A0B),
                        1.0f to CinemaTokens.Bg
                    )
                )
        )

        // 底部居中单焦点信息与三联 CTA（+ / #F1F667 Play / i）
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 品牌眉标
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(CinemaTokens.Accent)
                )
                Text(
                    text = "${siteName.ifBlank { "LUMAPLAY" }.uppercase()} · 精选推荐",
                    color = CinemaTokens.TextPrimary.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 电影级居中大标题
            Text(
                text = video.name.orEmpty(),
                color = CinemaTokens.TextPrimary,
                fontSize = 26.sp,
                lineHeight = 31.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // 元信息与规格小方标（使用 FlowRow + 限宽，兼容外部源长更新备注不裁切）
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val metaParts = listOfNotNull(
                    video.type?.takeIf { it.isNotBlank() },
                    video.year.takeIf { it > 0 }?.toString()
                )
                if (metaParts.isNotEmpty()) {
                    Text(
                        text = metaParts.joinToString(" · "),
                        color = CinemaTokens.TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!video.note.isNullOrBlank()) {
                    CinemaSpecBadge(
                        text = video.note,
                        modifier = Modifier.widthIn(max = 180.dp)
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // 标志性三联操作区：+ 收藏 · 宽幅荧光黄主播放键 · i 详情
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CinemaCircleIconButton(
                    icon = if (isCollected) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = if (isCollected) "已收藏" else "加入收藏",
                    onClick = onCollect,
                    size = 46.dp,
                    iconSize = 21.dp,
                    highlighted = isCollected
                )

                Button(
                    onClick = onPlay,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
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
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "立即播放",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                CinemaCircleIconButton(
                    icon = CinemaIcons.InfoOutline,
                    contentDescription = "影片详情",
                    onClick = onInfo,
                    size = 46.dp,
                    iconSize = 20.dp
                )
            }
        }
    }
}

/**
 * STRICHKA 风格 16:9 宽幅继续观看卡片：中间玻璃播放钮 + 底部集数 + 荧光黄进度条
 */
@Composable
private fun ContinueWatchingWideCard(
    vodInfo: VodInfo,
    onClick: () -> Unit
) {
    val note = vodInfo.playNote?.takeIf { it.isNotBlank() }
        ?: vodInfo.note?.takeIf { it.isNotBlank() }
        ?: "点击续播"

    Column(
        modifier = Modifier
            .width(196.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(0.75.dp, CinemaTokens.CardBorder, RoundedCornerShape(12.dp))
                .background(CinemaTokens.Surface)
        ) {
            CinemaPosterImage(
                url = vodInfo.pic,
                contentDescription = vodInfo.name,
                contentScale = ContentScale.Crop,
                targetWidth = 480,
                targetHeight = 270,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x180A0A0B),
                            0.55f to Color(0x400A0A0B),
                            1.0f to Color(0xDE0A0A0B)
                        )
                    )
            )
            // 居中半透明圆形播放微标
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color(0x990A0A0B))
                    .border(1.dp, CinemaTokens.GlassBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = CinemaTokens.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            // 左下集数说明（带荧光黄竖条标识，不伪造虚假进度百分比）
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 8.dp, end = 8.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(CinemaTokens.Accent)
                )
                Text(
                    text = note,
                    color = CinemaTokens.TextPrimary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = vodInfo.name.orEmpty(),
            color = CinemaTokens.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CategoryGridFeed(
    feed: CategoryFeedState,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onClickVideo: (Movie.Video) -> Unit,
    onLongClickVideo: (Movie.Video) -> Unit
) {
    when {
        feed.isLoading && feed.videos.isEmpty() -> {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                CinemaShimmerGrid(columns = 3, rows = 4)
            }
        }

        feed.videos.isEmpty() -> {
            CinemaEmptyState(
                icon = CinemaIcons.MovieFilter,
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
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 6.dp,
                    bottom = CinemaTokens.FloatingDockClearance
                ),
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
                                color = CinemaTokens.Accent,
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
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "重置",
                    color = CinemaTokens.Accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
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
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CinemaTokens.CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CinemaTokens.TextPrimary)
                ) {
                    Text("取消")
                }
                Button(
                    onClick = { onApply(draft.toMap()) },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaTokens.Accent,
                        contentColor = CinemaTokens.OnGold
                    )
                ) {
                    Text("应用筛选", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
