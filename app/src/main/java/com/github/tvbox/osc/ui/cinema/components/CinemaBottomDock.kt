package com.github.tvbox.osc.ui.cinema.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

private data class DockTab(
    val tabIndex: Int,
    val title: String,
    val icon: ImageVector
)

private val cinemaDockTabs = listOf(
    DockTab(0, "首页", Icons.Rounded.Home),
    DockTab(1, "直播", CinemaIcons.LiveTv),
    DockTab(2, "离线", CinemaIcons.DownloadForOffline),
    DockTab(3, "我的", Icons.Rounded.Person)
)

/**
 * STRICHKA 风格分体悬浮底部导航栏：左侧磨砂主胶囊（自动适配隐藏直播）+ 右侧独立圆形搜索球
 */
@Composable
fun CinemaBottomDock(
    selectedIndex: Int,
    showLive: Boolean = true,
    onSelect: (Int) -> Unit,
    onSearchClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val visibleTabs = remember(showLive) {
        if (showLive) cinemaDockTabs else cinemaDockTabs.filter { it.tabIndex != 1 }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.45f to Color(0x990A0A0B),
                    1.0f to Color(0xEE0A0A0B)
                )
            )
            .navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 左侧主悬浮胶囊
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp),
                shape = RoundedCornerShape(999.dp),
                color = CinemaTokens.SurfaceGlass,
                border = BorderStroke(1.dp, CinemaTokens.GlassBorder),
                shadowElevation = 14.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    visibleTabs.forEach { tab ->
                        val selected = tab.tabIndex == selectedIndex
                        val pillBg by animateColorAsState(
                            targetValue = if (selected) Color(0xFF26262B) else Color.Transparent,
                            animationSpec = tween(180),
                            label = "dockBg"
                        )
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) CinemaTokens.Accent else CinemaTokens.TextSecondary,
                            animationSpec = tween(180),
                            label = "dockFg"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(999.dp))
                                .background(pillBg)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelect(tab.tabIndex) }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.title,
                                color = contentColor,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 右侧独立悬浮圆形搜索按钮（一键直达多源聚合搜索）
            Surface(
                onClick = onSearchClick,
                modifier = Modifier.size(58.dp),
                shape = CircleShape,
                color = CinemaTokens.SurfaceGlass,
                border = BorderStroke(1.dp, CinemaTokens.GlassBorder),
                shadowElevation = 14.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "搜索",
                        tint = CinemaTokens.TextPrimary,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }
    }
}
