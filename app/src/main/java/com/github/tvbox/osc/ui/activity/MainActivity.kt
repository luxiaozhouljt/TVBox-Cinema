package com.github.tvbox.osc.ui.activity

import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.view.KeyEvent
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager.SimpleOnPageChangeListener
import com.blankj.utilcode.util.ActivityUtils
import com.blankj.utilcode.util.ToastUtils
import com.github.tvbox.osc.R
import com.github.tvbox.osc.base.App
import com.github.tvbox.osc.base.BaseVbActivity
import com.github.tvbox.osc.constant.IntentKey
import com.github.tvbox.osc.databinding.ActivityMainBinding
import com.github.tvbox.osc.ui.cinema.components.CinemaBottomDock
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.fragment.CacheFragment
import com.github.tvbox.osc.ui.fragment.HomeFragment
import com.github.tvbox.osc.ui.fragment.LiveFragment
import com.github.tvbox.osc.ui.fragment.MyFragment
import com.github.tvbox.osc.util.HawkConfig
import com.orhanobut.hawk.Hawk
import kotlin.system.exitProcess

class MainActivity : BaseVbActivity<ActivityMainBinding>() {

    companion object {
        /** 通知/页面跳转直达指定底部 tab(0=首页 1=直播 2=我的缓存 3=我的) */
        const val EXTRA_TAB = "extra_tab"
        /** 切换订阅源/片源配置后通知首页立即重载 */
        const val EXTRA_RELOAD_HOME = "extra_reload_home"
    }

    var fragments = listOf<Fragment>(HomeFragment(), LiveFragment(), CacheFragment(), MyFragment())
    var useCacheConfig = false
    private var exitTime = 0L
    private val selectedTabState = mutableIntStateOf(0)
    private val hideLiveState = mutableStateOf(false)
    private var lastNonLiveTab = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        window.setBackgroundDrawableResource(R.color.launch_bg)
        super.onCreate(savedInstanceState)
    }

    override fun init() {
        App.getInstance().isNormalStart = true
        useCacheConfig = intent.extras?.getBoolean(IntentKey.CACHE_CONFIG_CHANGED, false) ?: false
        hideLiveState.value = Hawk.get(HawkConfig.HIDE_LIVE, false)

        mBinding.bottomDock.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        mBinding.bottomDock.setContent {
            CinemaTheme {
                CinemaBottomDock(
                    selectedIndex = selectedTabState.intValue,
                    showLive = !hideLiveState.value,
                    onSelect = { index ->
                        goToTab(index)
                    },
                    onSearchClick = {
                        jumpActivity(FastSearchActivity::class.java)
                    }
                )
            }
        }

        mBinding.vp.adapter = object : FragmentPagerAdapter(supportFragmentManager) {
            override fun getItem(position: Int): Fragment = fragments[position]
            override fun getCount(): Int = fragments.size
        }
        mBinding.vp.offscreenPageLimit = 1
        mBinding.vp.postDelayed({ mBinding.vp.offscreenPageLimit = fragments.size - 1 }, 600)

        mBinding.vp.addOnPageChangeListener(object : SimpleOnPageChangeListener() {
            override fun onPageSelected(position: Int) {
                if (hideLiveState.value && position == 1) {
                    val target = if (lastNonLiveTab == 0) 2 else 0
                    mBinding.vp.post { mBinding.vp.setCurrentItem(target, false) }
                    return
                }
                if (position != 1) {
                    lastNonLiveTab = position
                }
                selectedTabState.intValue = position
            }
        })

        goToTab(intent.getIntExtra(EXTRA_TAB, 0))
    }

    override fun onResume() {
        super.onResume()
        val hideLive = Hawk.get(HawkConfig.HIDE_LIVE, false)
        hideLiveState.value = hideLive
        if (hideLive && mBinding.vp.currentItem == 1) {
            goToTab(0)
        }
    }

    public override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val needReload = intent.getBooleanExtra(EXTRA_RELOAD_HOME, false)
        val cacheChanged = intent.extras?.getBoolean(IntentKey.CACHE_CONFIG_CHANGED, false) ?: false
        if (needReload) {
            useCacheConfig = cacheChanged
            goToTab(0)
            val homeFragment = fragments[0] as HomeFragment
            if (homeFragment.isAdded) {
                homeFragment.reloadSources(reloadFullConfig = !cacheChanged)
            }
        } else {
            goToTab(intent.getIntExtra(EXTRA_TAB, 0))
        }
    }

    /** 切换底部 tab(直播标题栏返回/我的页入口/通知点击等统一入口) */
    fun goToTab(index: Int) {
        if (index < 0 || index >= fragments.size) return
        val target = if (hideLiveState.value && index == 1) 0 else index
        if (target != 1) {
            lastNonLiveTab = target
        }
        selectedTabState.intValue = target
        mBinding.vp.setCurrentItem(target, false)
    }

    /** 订阅源或自定义直播源更新后，通知直播 Tab 原地刷新频道列表 */
    fun notifyLiveSourceDirty() {
        val liveFragment = fragments[1] as? LiveFragment ?: return
        if (liveFragment.isAdded) {
            liveFragment.markLiveSourceDirty()
        }
    }

    override fun onBackPressed() {
        if (mBinding.vp.currentItem != 0) {
            val liveFragment = fragments[1] as LiveFragment
            if (liveFragment.isUiReady() && liveFragment.handleBack()) {
                return
            }
            goToTab(0)
            return
        }
        val homeFragment = fragments[0] as HomeFragment
        if (homeFragment.isAdded && homeFragment.handleBack()) {
            return
        }
        confirmExit()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (mBinding.vp.currentItem == 1) {
            val liveFragment = fragments[1] as LiveFragment
            if (liveFragment.isUiReady()) {
                liveFragment.handleKeyEvent(event)
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun confirmExit() {
        if (System.currentTimeMillis() - exitTime > 2000) {
            ToastUtils.showShort("再按一次退出程序")
            exitTime = System.currentTimeMillis()
        } else {
            ActivityUtils.finishAllActivities(true)
            Process.killProcess(Process.myPid())
            exitProcess(0)
        }
    }
}
