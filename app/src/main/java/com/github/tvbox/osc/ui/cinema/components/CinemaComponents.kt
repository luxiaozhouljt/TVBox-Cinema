package com.github.tvbox.osc.ui.cinema.components

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DecodeFormat
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.github.tvbox.osc.ui.cinema.theme.CinemaTokens

/**
 * LumaPlay 品牌标识：荧光黄 #F1F667 几何光束 + 宽字距 LUMAPLAY 字标
 */
@Composable
fun LumaBrandMark(
    modifier: Modifier = Modifier,
    showText: Boolean = true,
    iconSize: Dp = 18.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Canvas(modifier = Modifier.size(iconSize)) {
            val w = size.width
            val h = size.height
            drawLine(
                color = CinemaTokens.Accent,
                start = Offset(w * 0.34f, h * 0.14f),
                end = Offset(w * 0.16f, h * 0.86f),
                strokeWidth = w * 0.19f,
                cap = StrokeCap.Round
            )
            val tri = Path().apply {
                moveTo(w * 0.50f, h * 0.22f)
                lineTo(w * 0.90f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.78f)
                close()
            }
            drawPath(path = tri, color = CinemaTokens.Accent)
            drawPath(
                path = tri,
                color = CinemaTokens.Accent,
                style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
            )
        }
        if (showText) {
            Text(
                text = "LUMAPLAY",
                color = CinemaTokens.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.6.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * STRICHKA 风格规格小方标（#A3A3AB 20% 透明灰，用于 4K / 1080P / 年份 / 分级 / 更新集数）
 */
@Composable
fun CinemaSpecBadge(
    text: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(if (highlighted) CinemaTokens.GoldSoft else CinemaTokens.NeutralBadgeBg)
            .border(
                width = 0.75.dp,
                color = if (highlighted) CinemaTokens.GoldBorder else CinemaTokens.CardBorder,
                shape = RoundedCornerShape(5.dp)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = if (highlighted) CinemaTokens.Accent else CinemaTokens.TextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 悬浮圆形玻璃功能按钮（Hero 两侧 + / i、详情顶部返回/投屏等）
 */
@Composable
fun CinemaCircleIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 19.dp,
    tint: Color = CinemaTokens.TextPrimary,
    containerColor: Color = CinemaTokens.SurfaceOverlay,
    highlighted: Boolean = false
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (highlighted) CinemaTokens.GoldSoft else containerColor)
            .border(
                width = 1.dp,
                color = if (highlighted) CinemaTokens.GoldBorder else CinemaTokens.GlassBorder,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (highlighted) CinemaTokens.Accent else tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * 复用现有 Glide 4.12.0 的 Compose 海报加载组件（RGB_565 + 限幅解码，杜绝多源 OOM）
 */
@Composable
fun CinemaPosterImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackTitle: String? = null,
    targetWidth: Int = 320,
    targetHeight: Int = 480
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    var bitmap by remember(url) { mutableStateOf<Bitmap?>(null) }

    DisposableEffect(url, targetWidth, targetHeight) {
        val raw = url?.trim().orEmpty()
        if (raw.isEmpty()) {
            bitmap = null
            return@DisposableEffect onDispose { }
        }
        val model: Any = buildGlideModel(raw)
        val target = object : CustomTarget<Bitmap>(targetWidth, targetHeight) {
            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                bitmap = resource
            }

            override fun onLoadCleared(placeholder: Drawable?) {
                bitmap = null
            }

            override fun onLoadFailed(errorDrawable: Drawable?) {
                bitmap = null
            }
        }
        try {
            Glide.with(appContext)
                .asBitmap()
                .format(DecodeFormat.PREFER_RGB_565)
                .load(model)
                .into(target)
        } catch (_: Throwable) {
            bitmap = null
        }
        onDispose {
            try {
                Glide.with(appContext).clear(target)
            } catch (_: Throwable) {
            }
        }
    }

    val currentBmp = bitmap
    if (currentBmp != null && !currentBmp.isRecycled) {
        Image(
            bitmap = currentBmp.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1D1D22), Color(0xFF141416), Color(0xFF0E0E10))
                )
            ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(10.dp)
            ) {
                Icon(
                    imageVector = CinemaIcons.Movie,
                    contentDescription = null,
                    tint = CinemaTokens.TextMuted.copy(alpha = 0.55f),
                    modifier = Modifier.size(24.dp)
                )
                if (!fallbackTitle.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = fallbackTitle,
                        color = CinemaTokens.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun buildGlideModel(rawUrl: String): Any {
    if (!rawUrl.startsWith("http://", true) && !rawUrl.startsWith("https://", true)) {
        return rawUrl
    }
    if (!rawUrl.contains("@Referer=", true) &&
        !rawUrl.contains("@User-Agent=", true) &&
        !rawUrl.contains("@Cookie=", true)
    ) {
        return rawUrl
    }
    val parts = rawUrl.split("@")
    val cleanUrl = parts.firstOrNull().orEmpty()
    if (cleanUrl.isEmpty()) return rawUrl
    val headers = LazyHeaders.Builder()
    for (i in 1 until parts.size) {
        val seg = parts[i]
        val idx = seg.indexOf('=')
        if (idx > 0 && idx < seg.length - 1) {
            headers.addHeader(seg.substring(0, idx), seg.substring(idx + 1))
        }
    }
    return GlideUrl(cleanUrl, headers.build())
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CinemaPosterCard(
    title: String,
    posterUrl: String?,
    badge: String? = null,
    subtitle: String? = null,
    progressFraction: Float? = null,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CinemaTokens.PosterRadius))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(CinemaTokens.PosterRadius))
                .border(0.75.dp, CinemaTokens.CardBorder, RoundedCornerShape(CinemaTokens.PosterRadius))
                .background(CinemaTokens.Surface)
        ) {
            CinemaPosterImage(
                url = posterUrl,
                contentDescription = title,
                fallbackTitle = title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xCC0A0A0B))
                        )
                    )
            )
            if (!badge.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xC80A0A0B))
                        .border(0.5.dp, CinemaTokens.CardBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(CinemaTokens.Accent)
                    )
                    Text(
                        text = badge,
                        color = CinemaTokens.TextPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (progressFraction != null && progressFraction > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color(0x33FFFFFF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressFraction.coerceIn(0.03f, 1f))
                            .height(3.dp)
                            .background(CinemaTokens.Accent)
                    )
                }
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = title,
            color = CinemaTokens.TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = CinemaTokens.TextMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CinemaPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    frosted: Boolean = false
) {
    val bg by animateColorAsState(
        targetValue = when {
            selected -> CinemaTokens.Accent
            frosted -> Color(0x88141416)
            else -> CinemaTokens.SurfaceElevated
        },
        animationSpec = tween(180),
        label = "chipBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) CinemaTokens.OnGold else CinemaTokens.TextPrimary.copy(alpha = 0.90f),
        animationSpec = tween(180),
        label = "chipFg"
    )
    val borderColor = when {
        selected -> CinemaTokens.Accent
        frosted -> CinemaTokens.GlassBorder
        else -> CinemaTokens.CardBorder
    }

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(CinemaTokens.PillRadius),
        color = bg,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                color = fg,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CinemaGlassPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    leadingDotColor: Color? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    backgroundColor: Color = CinemaTokens.SurfaceOverlay
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(CinemaTokens.PillRadius))
            .background(backgroundColor)
            .border(1.dp, CinemaTokens.GlassBorder, RoundedCornerShape(CinemaTokens.PillRadius))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (leadingDotColor != null) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(leadingDotColor)
            )
        }
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = CinemaTokens.TextSecondary,
                modifier = Modifier.size(15.dp)
            )
        }
        Text(
            text = text,
            color = CinemaTokens.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = CinemaTokens.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun CinemaTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    applyStatusBarPadding: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            CinemaCircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "返回",
                onClick = onBack,
                size = 38.dp,
                iconSize = 18.dp,
                containerColor = CinemaTokens.SurfaceElevated
            )
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = CinemaTokens.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = CinemaTokens.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = actions
        )
    }
}

@Composable
fun CinemaSectionHeader(
    title: String,
    trailingText: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = CinemaTokens.TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.25).sp
        )
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                color = if (onTrailingClick != null) CinemaTokens.TextSecondary else CinemaTokens.TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = if (onTrailingClick != null) Modifier.clickable(onClick = onTrailingClick) else Modifier
            )
        }
    }
}

@Composable
fun CinemaShimmerGrid(
    columns: Int = 3,
    rows: Int = 3,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerShift"
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            CinemaTokens.Surface,
            CinemaTokens.SurfaceElevated,
            CinemaTokens.Surface
        ),
        start = Offset(shift - 300f, 0f),
        end = Offset(shift, 300f)
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        repeat(rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(columns) {
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(CinemaTokens.PosterRadius))
                                .background(brush)
                        )
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(12.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(brush)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CinemaEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(CinemaTokens.SurfaceElevated)
                .border(1.dp, CinemaTokens.CardBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CinemaTokens.Accent,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            color = CinemaTokens.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = subtitle,
                color = CinemaTokens.TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
        }
        val hasPrimary = !actionLabel.isNullOrBlank() && onAction != null
        val hasSecondary = !secondaryActionLabel.isNullOrBlank() && onSecondaryAction != null
        if (hasPrimary || hasSecondary) {
            Spacer(Modifier.height(20.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasPrimary) {
                    Button(
                        onClick = onAction!!,
                        shape = RoundedCornerShape(CinemaTokens.PillRadius),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaTokens.Accent,
                            contentColor = CinemaTokens.OnGold
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(text = actionLabel!!, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (hasSecondary) {
                    OutlinedButton(
                        onClick = onSecondaryAction!!,
                        shape = RoundedCornerShape(CinemaTokens.PillRadius),
                        border = BorderStroke(1.dp, CinemaTokens.GlassBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = CinemaTokens.TextPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(text = secondaryActionLabel!!, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun CinemaGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CinemaTokens.Surface,
        border = BorderStroke(1.dp, CinemaTokens.CardBorder)
    ) {
        Column(content = content)
    }
}

@Composable
fun CinemaMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailingText: String? = null,
    trailingHighlight: Boolean = false,
    showDivider: Boolean = true,
    iconBgColor: Color = CinemaTokens.SurfaceElevated,
    iconTint: Color = CinemaTokens.Accent,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = CinemaTokens.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        color = CinemaTokens.TextMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!trailingText.isNullOrBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = trailingText,
                    color = if (trailingHighlight) CinemaTokens.Accent else CinemaTokens.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (trailingHighlight) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = CinemaTokens.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 60.dp, end = 16.dp),
                thickness = 0.5.dp,
                color = CinemaTokens.Divider
            )
        }
    }
}

@Composable
fun CinemaStatCard(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 74.dp,
    accentBar: Boolean = false
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(16.dp),
        color = CinemaTokens.Surface,
        border = BorderStroke(1.dp, CinemaTokens.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (accentBar) {
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(16.dp)
                            .clip(CircleShape)
                            .background(CinemaTokens.Accent)
                    )
                }
                Text(
                    text = value,
                    color = CinemaTokens.TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = label,
                color = CinemaTokens.TextSecondary,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}
