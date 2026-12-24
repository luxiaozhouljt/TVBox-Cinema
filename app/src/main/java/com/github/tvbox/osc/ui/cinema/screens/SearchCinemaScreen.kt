package com.github.tvbox.osc.ui.cinema.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.bean.Movie
import com.github.tvbox.osc.ui.cinema.components.CinemaCircleIconButton
import com.github.tvbox.osc.ui.cinema.components.CinemaEmptyState
import com.github.tvbox.osc.ui.cinema.components.CinemaIcons
import com.github.tvbox.osc.ui.cinema.components.CinemaPillChip
import com.github.tvbox.osc.ui.cinema.components.CinemaPosterImage
import com.github.tvbox.osc.ui.cinema.components.CinemaSpecBadge
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

data class SearchHitItem(
    val video: Movie.Video,
    val siteName: String
)

data class SearchGroupItem(
    val title: String,
    val primary: SearchHitItem,
    val hits: List<SearchHitItem>
)

data class SearchCinemaUiState(
    val query: String = "",
    val hasSearched: Boolean = false,
    val isSearching: Boolean = false,
    val history: List<String> = emptyList(),
    val hotWords: List<String> = listOf("电影", "电视剧", "动漫", "综艺", "纪录片", "4K"),
    val allHits: List<SearchHitItem> = emptyList(),
    val selectedSiteKey: String = ""
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchCinemaScreen(
    state: SearchCinemaUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onClearQuery: () -> Unit,
    onClearHistory: () -> Unit,
    onOpenSourceFilter: () -> Unit,
    onSelectSiteFilter: (String) -> Unit,
    onOpenHit: (Movie.Video) -> Unit
) {
    val siteTabs = remember(state.allHits) {
        val map = LinkedHashMap<String, Pair<String, Int>>()
        state.allHits.forEach { hit ->
            val key = hit.video.sourceKey ?: ""
            val prev = map[key]
            map[key] = (hit.siteName.ifBlank { key }) to ((prev?.second ?: 0) + 1)
        }
        map.entries.map { Triple(it.key, it.value.first, it.value.second) }
    }

    val filteredHits = remember(state.allHits, state.selectedSiteKey) {
        if (state.selectedSiteKey.isEmpty()) state.allHits
        else state.allHits.filter { (it.video.sourceKey ?: "") == state.selectedSiteKey }
    }

    // 全部站点视图按片名自动聚合多源；单站点视图直接展示对应条目
    val groupedResults = remember(filteredHits, state.selectedSiteKey) {
        if (state.selectedSiteKey.isNotEmpty()) {
            filteredHits.map { SearchGroupItem(it.video.name.orEmpty(), it, listOf(it)) }
        } else {
            val map = LinkedHashMap<String, MutableList<SearchHitItem>>()
            filteredHits.forEach { hit ->
                val norm = hit.video.name.orEmpty().trim().lowercase()
                map.getOrPut(norm) { ArrayList() }.add(hit)
            }
            map.values.map { list ->
                SearchGroupItem(
                    title = list.first().video.name.orEmpty(),
                    primary = list.first(),
                    hits = list
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaTokens.Bg)
            .statusBarsPadding()
    ) {
        // 顶部沉浸搜索栏（STRICHKA 风格深灰搜索囊）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CinemaCircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "返回",
                onClick = onBack,
                size = 40.dp,
                iconSize = 18.dp,
                containerColor = CinemaTokens.SurfaceElevated
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(CinemaTokens.PillRadius))
                    .background(CinemaTokens.Surface)
                    .border(1.dp, CinemaTokens.CardBorder, RoundedCornerShape(CinemaTokens.PillRadius))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = CinemaTokens.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                BasicTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = CinemaTokens.TextPrimary,
                        fontSize = 14.sp
                    ),
                    cursorBrush = SolidColor(CinemaTokens.Accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(state.query) }),
                    decorationBox = { inner ->
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                            if (state.query.isEmpty()) {
                                Text(
                                    text = "搜索片名、类型或清晰度",
                                    color = CinemaTokens.TextMuted,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                if (state.query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "清空",
                        tint = CinemaTokens.TextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(onClick = onClearQuery)
                    )
                }
            }

            CinemaCircleIconButton(
                icon = CinemaIcons.Tune,
                contentDescription = "搜索源设置",
                onClick = onOpenSourceFilter,
                size = 40.dp,
                iconSize = 18.dp,
                containerColor = CinemaTokens.SurfaceElevated
            )
        }

        if (state.isSearching) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = CinemaTokens.Accent,
                trackColor = CinemaTokens.Surface
            )
        }

        if (!state.hasSearched) {
            // 搜索发现页：最近搜索胶囊 + STRICHKA 风格序号热搜榜
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (state.history.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "最近搜索",
                                    color = CinemaTokens.TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "清空",
                                    color = CinemaTokens.TextSecondary,
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onClearHistory)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.history.forEach { word ->
                                    CinemaPillChip(
                                        label = word,
                                        selected = false,
                                        leadingIcon = Icons.Rounded.Search,
                                        onClick = { onSubmitSearch(word) }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "快捷探索",
                            color = CinemaTokens.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CinemaTokens.Surface,
                            border = BorderStroke(1.dp, CinemaTokens.CardBorder)
                        ) {
                            Column {
                                state.hotWords.forEachIndexed { index, word ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSubmitSearch(word) }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            color = if (index < 3) CinemaTokens.Accent else CinemaTokens.TextMuted,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.width(26.dp)
                                        )
                                        Text(
                                            text = word,
                                            color = CinemaTokens.TextPrimary,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = CinemaTokens.TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (index < state.hotWords.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 42.dp, end = 16.dp),
                                            thickness = 0.5.dp,
                                            color = CinemaTokens.Divider
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // 站点过滤胶囊条（选中态 #F1F667 实底黑字）
            if (siteTabs.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        CinemaPillChip(
                            label = "全部 (${state.allHits.size})",
                            selected = state.selectedSiteKey.isEmpty(),
                            onClick = { onSelectSiteFilter("") }
                        )
                    }
                    items(siteTabs) { (key, name, count) ->
                        CinemaPillChip(
                            label = "$name ($count)",
                            selected = state.selectedSiteKey == key,
                            onClick = { onSelectSiteFilter(key) }
                        )
                    }
                }
            }

            if (!state.isSearching && groupedResults.isEmpty()) {
                CinemaEmptyState(
                    icon = CinemaIcons.SearchOff,
                    title = "未找到相关影片",
                    subtitle = "尝试更换关键词，或点击右上角勾选更多搜索源",
                    actionLabel = "重新搜索",
                    onAction = { onSubmitSearch(state.query) }
                )
            } else if (state.isSearching && groupedResults.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = CinemaTokens.Accent,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "正在多源聚合搜索…",
                            color = CinemaTokens.TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(groupedResults) { index, group ->
                        if (index == 0) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "TOP RESULT",
                                    color = CinemaTokens.TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.4.sp
                                )
                                SearchTopResultCard(
                                    group = group,
                                    onOpenHit = onOpenHit
                                )
                            }
                        } else {
                            SearchAggregatedCard(
                                group = group,
                                onOpenHit = onOpenHit
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * STRICHKA 风格 TOP RESULT 置顶大卡：大海报 + 醒目 #F1F667 直达播放按钮 + 多源标签
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchTopResultCard(
    group: SearchGroupItem,
    onOpenHit: (Movie.Video) -> Unit
) {
    val primary = group.primary.video
    Surface(
        onClick = { onOpenHit(primary) },
        shape = RoundedCornerShape(18.dp),
        color = CinemaTokens.Surface,
        border = BorderStroke(1.dp, CinemaTokens.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(86.dp)
                        .height(124.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(0.75.dp, CinemaTokens.CardBorder, RoundedCornerShape(12.dp))
                ) {
                    CinemaPosterImage(
                        url = primary.pic,
                        contentDescription = group.title,
                        fallbackTitle = group.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = group.title,
                        color = CinemaTokens.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val meta = listOfNotNull(
                        primary.type?.takeIf { it.isNotBlank() },
                        primary.year.takeIf { it > 0 }?.toString(),
                        primary.area?.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            color = CinemaTokens.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!primary.note.isNullOrBlank()) {
                        CinemaSpecBadge(text = primary.note, highlighted = true)
                    }
                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = { onOpenHit(primary) },
                        modifier = Modifier.height(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaTokens.Accent,
                            contentColor = CinemaTokens.OnGold
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("播放", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (group.hits.size > 1) {
                SourceChipsRow(hits = group.hits, onOpenHit = onOpenHit)
            }
        }
    }
}

@Composable
private fun SearchAggregatedCard(
    group: SearchGroupItem,
    onOpenHit: (Movie.Video) -> Unit
) {
    val primary = group.primary.video
    Surface(
        onClick = { onOpenHit(primary) },
        shape = RoundedCornerShape(16.dp),
        color = CinemaTokens.Surface,
        border = BorderStroke(1.dp, CinemaTokens.CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(100.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(0.75.dp, CinemaTokens.CardBorder, RoundedCornerShape(10.dp))
            ) {
                CinemaPosterImage(
                    url = primary.pic,
                    contentDescription = group.title,
                    fallbackTitle = group.title,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = group.title,
                        color = CinemaTokens.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!primary.note.isNullOrBlank()) {
                        Spacer(Modifier.width(6.dp))
                        CinemaSpecBadge(text = primary.note)
                    }
                }

                val meta = listOfNotNull(
                    primary.year.takeIf { it > 0 }?.toString(),
                    primary.type?.takeIf { it.isNotBlank() },
                    primary.area?.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta,
                        color = CinemaTokens.TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                SourceChipsRow(hits = group.hits, onOpenHit = onOpenHit)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SourceChipsRow(
    hits: List<SearchHitItem>,
    onOpenHit: (Movie.Video) -> Unit
) {
    // 单卡片最多展示 6 个源，其余折叠提示防大订阅撑爆布局
    val maxChips = 6
    val visibleHits = hits.take(maxChips)
    val extraCount = hits.size - visibleHits.size
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        visibleHits.forEachIndexed { idx, hit ->
            val label = buildString {
                append(hit.siteName.ifBlank { "线路${idx + 1}" })
                if (!hit.video.note.isNullOrBlank() && idx > 0) {
                    append(" · ")
                    append(hit.video.note)
                }
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (idx == 0) CinemaTokens.GoldSoft else CinemaTokens.SurfaceElevated)
                    .border(
                        0.75.dp,
                        if (idx == 0) CinemaTokens.GoldBorder else CinemaTokens.CardBorder,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { onOpenHit(hit.video) }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = if (idx == 0) CinemaTokens.Accent else CinemaTokens.TextSecondary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = label,
                    color = if (idx == 0) CinemaTokens.Accent else CinemaTokens.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (extraCount > 0) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CinemaTokens.SurfaceElevated)
                    .border(0.75.dp, CinemaTokens.CardBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "+$extraCount 源",
                    color = CinemaTokens.TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}
