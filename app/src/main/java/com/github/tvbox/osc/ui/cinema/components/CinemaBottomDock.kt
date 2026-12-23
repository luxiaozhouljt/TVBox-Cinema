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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    DockTab(2, "缓存", CinemaIcons.DownloadForOffline),
    DockTab(3, "我的", Icons.Rounded.Person)
)

@Composable
fun CinemaBottomDock(
    selectedIndex: Int,
    showLive: Boolean = true,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleTabs = remember(showLive) {
        if (showLive) cinemaDockTabs else cinemaDockTabs.filter { it.tabIndex != 1 }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(CinemaTokens.Bg)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = CinemaTokens.Surface,
            border = BorderStroke(1.dp, CinemaTokens.CardBorder),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                visibleTabs.forEach { tab ->
                    val selected = tab.tabIndex == selectedIndex
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) CinemaTokens.GoldSoft else Color.Transparent,
                        animationSpec = tween(180),
                        label = "dockBg"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) CinemaTokens.Gold else CinemaTokens.TextSecondary,
                        animationSpec = tween(180),
                        label = "dockFg"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(pillBg)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelect(tab.tabIndex) }
                            .padding(vertical = 7.dp),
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
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
