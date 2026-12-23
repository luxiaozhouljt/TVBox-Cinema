package com.github.tvbox.osc.ui.activity

import android.os.Bundle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.blankj.utilcode.util.ToastUtils
import com.github.tvbox.osc.R
import com.github.tvbox.osc.api.ApiConfig
import com.github.tvbox.osc.base.BaseVbActivity
import com.github.tvbox.osc.constant.IntentKey
import com.github.tvbox.osc.databinding.ActivitySettingBinding
import com.github.tvbox.osc.ui.cinema.screens.SettingChoiceSheetState
import com.github.tvbox.osc.ui.cinema.screens.SettingCinemaScreen
import com.github.tvbox.osc.ui.cinema.screens.SettingCinemaUiState
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.dialog.BackupDialog
import com.github.tvbox.osc.ui.dialog.LiveApiDialog
import com.github.tvbox.osc.util.FileUtils
import com.github.tvbox.osc.util.HawkConfig
import com.github.tvbox.osc.util.HistoryHelper
import com.github.tvbox.osc.util.OkGoHelper
import com.github.tvbox.osc.util.PlayerHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.Permission
import com.hjq.permissions.XXPermissions
import com.lxj.xpopup.XPopup
import com.lxj.xpopup.core.BasePopupView
import com.lxj.xpopup.interfaces.SimpleCallback
import com.orhanobut.hawk.Hawk
import okhttp3.HttpUrl
import tv.danmaku.ijk.media.player.IjkMediaPlayer
import xyz.doikki.videoplayer.player.VideoView
import java.io.File

class SettingActivity : BaseVbActivity<ActivitySettingBinding>() {

    private var initialHomeRec = normalizeHomeRec(Hawk.get(HawkConfig.HOME_REC, 1))
    private var initialDnsOpt = Hawk.get(HawkConfig.DOH_URL, 0)
    private var initialLiveApi = Hawk.get(HawkConfig.LIVE_URL, "")
    private val uiState = mutableStateOf(SettingCinemaUiState())

    override fun init() {
        syncState()
        mBinding.composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        mBinding.composeView.setContent {
            CinemaTheme {
                SettingCinemaScreen(
                    state = uiState.value,
                    onBack = { onBackPressed() },
                    onPickPlayer = { pickPlayer() },
                    onPickIjkCodec = { pickIjkCodec() },
                    onPickRender = { pickRender() },
                    onPickScale = { pickScale() },
                    onPickSpeed = { pickSpeed() },
                    onPickBackgroundPlay = { pickBackgroundPlay() },
                    onToggleVideoPurify = { enabled ->
                        Hawk.put(HawkConfig.VIDEO_PURIFY, enabled)
                        syncState()
                    },
                    onToggleIjkCachePlay = { enabled ->
                        Hawk.put(HawkConfig.IJK_CACHE_PLAY, enabled)
                        syncState()
                    },
                    onPickHomeRec = { pickHomeRec() },
                    onPickHistoryNum = { pickHistoryNum() },
                    onToggleHideLive = { enabled ->
                        Hawk.put(HawkConfig.HIDE_LIVE, enabled)
                        syncState()
                    },
                    onTogglePrivateBrowsing = { enabled ->
                        Hawk.put(HawkConfig.PRIVATE_BROWSING, enabled)
                        syncState()
                    },
                    onEditLiveApi = {
                        XPopup.Builder(mContext)
                            .autoFocusEditText(false)
                            .setPopupCallback(object : SimpleCallback() {
                                override fun onDismiss(popupView: BasePopupView?) {
                                    syncState()
                                }
                            })
                            .asCustom(LiveApiDialog(this))
                            .show()
                    },
                    onPickDns = { pickDns() },
                    onToggleWifiOnlyDownload = { enabled ->
                        Hawk.put(HawkConfig.DOWNLOAD_WIFI_ONLY, enabled)
                        syncState()
                    },
                    onBackup = { openBackup() },
                    onClearCache = { confirmClearCache() },
                    onDismissChoiceSheet = {
                        uiState.value = uiState.value.copy(choiceSheet = null)
                    }
                )
            }
        }
    }

    private fun syncState() {
        val bgTypes = listOf("关闭", "开启", "画中画")
        val bgIdx = Hawk.get(HawkConfig.BACKGROUND_PLAY_TYPE, 2).coerceIn(0, bgTypes.lastIndex)
        val dnsIdx = Hawk.get(HawkConfig.DOH_URL, 0).coerceIn(0, OkGoHelper.dnsHttpsList.lastIndex)
        uiState.value = uiState.value.copy(
            playerName = PlayerHelper.getPlayerName(Hawk.get(HawkConfig.PLAY_TYPE, 2)),
            ijkCodec = Hawk.get(HawkConfig.IJK_CODEC, "硬解码").ifBlank { "硬解码" },
            renderName = PlayerHelper.getRenderName(Hawk.get(HawkConfig.PLAY_RENDER, 0)),
            scaleName = PlayerHelper.getScaleName(Hawk.get(HawkConfig.PLAY_SCALE, 0)),
            pressSpeed = "${Hawk.get(HawkConfig.VIDEO_SPEED, 2.0f)}x",
            backgroundPlayName = bgTypes[bgIdx],
            videoPurify = Hawk.get(HawkConfig.VIDEO_PURIFY, true),
            ijkCachePlay = Hawk.get(HawkConfig.IJK_CACHE_PLAY, false),
            homeRecName = getHomeRecName(normalizeHomeRec(Hawk.get(HawkConfig.HOME_REC, 1))),
            historyNumName = HistoryHelper.getHistoryNumName(Hawk.get(HawkConfig.HISTORY_NUM, 2)),
            hideLive = Hawk.get(HawkConfig.HIDE_LIVE, false),
            privateBrowsing = Hawk.get(HawkConfig.PRIVATE_BROWSING, false),
            liveApiStatus = if (Hawk.get(HawkConfig.LIVE_URL, "").trim().isNotEmpty()) "已自定义" else "跟随订阅",
            dnsName = OkGoHelper.dnsHttpsList[dnsIdx],
            wifiOnlyDownload = Hawk.get(HawkConfig.DOWNLOAD_WIFI_ONLY, false)
        )
    }

    private fun showChoiceSheet(title: String, options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
        uiState.value = uiState.value.copy(
            choiceSheet = SettingChoiceSheetState(
                title = title,
                options = options,
                selectedIndex = selectedIndex.coerceAtLeast(0),
                onSelect = onSelect
            )
        )
    }

    private fun pickPlayer() {
        val players = PlayerHelper.getExistPlayerTypes()
        val current = Hawk.get(HawkConfig.PLAY_TYPE, 2)
        showChoiceSheet(
            title = "选择默认播放内核",
            options = players.map { PlayerHelper.getPlayerName(it) },
            selectedIndex = players.indexOf(current)
        ) { idx ->
            Hawk.put(HawkConfig.PLAY_TYPE, players[idx])
            PlayerHelper.init()
            syncState()
        }
    }

    private fun pickIjkCodec() {
        val ijkCodes = ApiConfig.get().ijkCodes
        if (ijkCodes.isNullOrEmpty()) {
            ToastUtils.showShort("当前源未配置 IJK 解码项")
            return
        }
        val current = Hawk.get(HawkConfig.IJK_CODEC, "硬解码")
        val selected = ijkCodes.indexOfFirst { it.name == current }.coerceAtLeast(0)
        showChoiceSheet(
            title = "选择 IJK 解码方式",
            options = ijkCodes.map { it.name ?: "" },
            selectedIndex = selected
        ) { idx ->
            ijkCodes[idx].selected(true)
            syncState()
        }
    }

    private fun pickRender() {
        val renders = listOf(0, 1)
        val current = Hawk.get(HawkConfig.PLAY_RENDER, 0)
        showChoiceSheet(
            title = "选择视频渲染方式",
            options = renders.map { PlayerHelper.getRenderName(it) },
            selectedIndex = renders.indexOf(current)
        ) { idx ->
            Hawk.put(HawkConfig.PLAY_RENDER, renders[idx])
            PlayerHelper.init()
            syncState()
        }
    }

    private fun pickScale() {
        val scales = listOf(VideoView.SCREEN_SCALE_DEFAULT, VideoView.SCREEN_SCALE_CENTER_CROP)
        val current = PlayerHelper.normalizeScaleType(Hawk.get(HawkConfig.PLAY_SCALE, 0))
        showChoiceSheet(
            title = "默认全屏画面模式",
            options = scales.map { PlayerHelper.getScaleName(it) },
            selectedIndex = scales.indexOf(current)
        ) { idx ->
            Hawk.put(HawkConfig.PLAY_SCALE, PlayerHelper.normalizeScaleType(scales[idx]))
            syncState()
        }
    }

    private fun pickSpeed() {
        val speeds = listOf("2.0", "3.0", "4.0", "5.0", "6.0", "8.0", "10.0")
        val current = Hawk.get(HawkConfig.VIDEO_SPEED, 2.0f).toString()
        showChoiceSheet(
            title = "选择长按快进倍速",
            options = speeds.map { "${it}x" },
            selectedIndex = speeds.indexOf(current)
        ) { idx ->
            Hawk.put(HawkConfig.VIDEO_SPEED, speeds[idx].toFloat())
            syncState()
        }
    }

    private fun pickBackgroundPlay() {
        val options = listOf("关闭", "开启", "画中画")
        val current = Hawk.get(HawkConfig.BACKGROUND_PLAY_TYPE, 2)
        showChoiceSheet(
            title = "后台播放 / 画中画",
            options = options,
            selectedIndex = current
        ) { idx ->
            Hawk.put(HawkConfig.BACKGROUND_PLAY_TYPE, idx)
            syncState()
        }
    }

    private fun pickHomeRec() {
        val types = listOf(1, 2)
        val current = normalizeHomeRec(Hawk.get(HawkConfig.HOME_REC, 1))
        showChoiceSheet(
            title = "首页精选展示",
            options = types.map { getHomeRecName(it) },
            selectedIndex = types.indexOf(current).coerceAtLeast(0)
        ) { idx ->
            Hawk.put(HawkConfig.HOME_REC, types[idx])
            syncState()
        }
    }

    private fun pickHistoryNum() {
        val types = listOf(0, 1, 2)
        val current = Hawk.get(HawkConfig.HISTORY_NUM, 2)
        showChoiceSheet(
            title = "保留历史记录数量",
            options = types.map { HistoryHelper.getHistoryNumName(it) },
            selectedIndex = types.indexOf(current)
        ) { idx ->
            Hawk.put(HawkConfig.HISTORY_NUM, types[idx])
            syncState()
        }
    }

    private fun pickDns() {
        val options = OkGoHelper.dnsHttpsList.toList()
        val current = Hawk.get(HawkConfig.DOH_URL, 0)
        showChoiceSheet(
            title = "选择安全 DNS (DoH)",
            options = options,
            selectedIndex = current
        ) { idx ->
            Hawk.put(HawkConfig.DOH_URL, idx)
            val url = OkGoHelper.getDohUrl(idx)
            OkGoHelper.dnsOverHttps.setUrl(if (url.isEmpty()) null else HttpUrl.get(url))
            IjkMediaPlayer.toggleDotPort(idx > 0)
            syncState()
        }
    }

    private fun openBackup() {
        if (XXPermissions.isGranted(this, Permission.MANAGE_EXTERNAL_STORAGE)) {
            BackupDialog(this).show()
        } else {
            XXPermissions.with(this)
                .permission(Permission.MANAGE_EXTERNAL_STORAGE)
                .request(object : OnPermissionCallback {
                    override fun onGranted(permissions: List<String>, all: Boolean) {
                        if (all) BackupDialog(this@SettingActivity).show()
                    }

                    override fun onDenied(permissions: List<String>, never: Boolean) {
                        if (never) {
                            ToastUtils.showLong("获取存储权限失败,请在系统设置中开启")
                            XXPermissions.startPermissionActivity(this@SettingActivity, permissions)
                        } else {
                            ToastUtils.showShort("获取存储权限失败")
                        }
                    }
                })
        }
    }

    private fun confirmClearCache() {
        MaterialAlertDialogBuilder(this)
            .setTitle("清空临时缓存")
            .setMessage("确定清空应用临时缓存吗？（不会删除已下载的离线影片）")
            .setNegativeButton("取消", null)
            .setPositiveButton("确定") { _, _ ->
                val cacheDir = File(FileUtils.getCachePath())
                if (cacheDir.exists()) {
                    Thread {
                        try {
                            FileUtils.cleanDirectory(cacheDir)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }.start()
                }
                ToastUtils.showLong("缓存已清空")
            }
            .show()
    }

    override fun onBackPressed() {
        if (initialHomeRec != normalizeHomeRec(Hawk.get(HawkConfig.HOME_REC, 1)) ||
            initialDnsOpt != Hawk.get(HawkConfig.DOH_URL, 0) ||
            initialLiveApi != Hawk.get(HawkConfig.LIVE_URL, "")
        ) {
            val useCacheOnly = (initialLiveApi == Hawk.get(HawkConfig.LIVE_URL, ""))
            val intent = android.content.Intent(this, MainActivity::class.java).apply {
                flags = android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(MainActivity.EXTRA_TAB, 0)
                putExtra(MainActivity.EXTRA_RELOAD_HOME, true)
                putExtra(IntentKey.CACHE_CONFIG_CHANGED, useCacheOnly)
            }
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
            finish()
        } else {
            super.onBackPressed()
        }
    }

    private fun normalizeHomeRec(type: Int): Int = if (type == 2) 2 else 1

    private fun getHomeRecName(type: Int): String = when (normalizeHomeRec(type)) {
        1 -> "显示精选（站点推荐）"
        else -> "关闭精选（直达分类）"
    }
}
