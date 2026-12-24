package com.github.tvbox.osc.ui.cinema.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.tvbox.osc.ui.cinema.components.CinemaSpecBadge
import com.github.tvbox.osc.ui.cinema.components.CinemaTopBar
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

object AboutCinemaBinder {
    @JvmStatic
    fun bind(
        composeView: ComposeView,
        versionName: String,
        aboutText: String,
        onBack: Runnable
    ) {
        composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        composeView.setContent {
            CinemaTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CinemaTokens.Bg)
                ) {
                    CinemaTopBar(
                        title = "关于 LumaPlay",
                        onBack = { onBack.run() }
                    )

                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = CinemaTokens.Surface,
                                border = BorderStroke(1.dp, CinemaTokens.CardBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 28.dp, horizontal = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // LumaPlay 荧光黄圆角品牌图标
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFFF7FC86),
                                                        CinemaTokens.Accent,
                                                        Color(0xFFDCE444)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.size(38.dp)) {
                                            val w = size.width
                                            val h = size.height
                                            drawLine(
                                                color = CinemaTokens.Bg,
                                                start = Offset(w * 0.34f, h * 0.16f),
                                                end = Offset(w * 0.17f, h * 0.84f),
                                                strokeWidth = w * 0.17f,
                                                cap = StrokeCap.Round
                                            )
                                            val tri = Path().apply {
                                                moveTo(w * 0.50f, h * 0.24f)
                                                lineTo(w * 0.88f, h * 0.50f)
                                                lineTo(w * 0.50f, h * 0.76f)
                                                close()
                                            }
                                            drawPath(path = tri, color = CinemaTokens.Bg)
                                            drawPath(
                                                path = tri,
                                                color = CinemaTokens.Bg,
                                                style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "LumaPlay",
                                        color = CinemaTokens.TextPrimary,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.6.sp
                                    )
                                    CinemaSpecBadge(text = "v$versionName", highlighted = true)
                                }
                            }
                        }

                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = CinemaTokens.Surface,
                                border = BorderStroke(1.dp, CinemaTokens.CardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "简介与开源许可",
                                        color = CinemaTokens.TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = aboutText,
                                        color = CinemaTokens.TextSecondary,
                                        fontSize = 13.sp,
                                        lineHeight = 21.sp
                                    )
                                }
                            }
                        }

                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = CinemaTokens.Surface,
                                border = BorderStroke(1.dp, CinemaTokens.CardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "上游项目致谢",
                                        color = CinemaTokens.TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    listOf(
                                        "kertou/TVBox-mobile (AGPL-3.0)",
                                        "XiaoRanLiu3119/TVBoxOS-Mobile",
                                        "CatVodTVOfficial/TVBoxOSC",
                                        "q215613905/TVBoxOS",
                                        "Google ExoPlayer (Apache-2.0)",
                                        "Bilibili IJKPlayer (LGPL-2.1+)"
                                    ).forEach { credit ->
                                        Text(
                                            text = "•  $credit",
                                            color = CinemaTokens.TextSecondary,
                                            fontSize = 12.sp,
                                            lineHeight = 19.sp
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
}
