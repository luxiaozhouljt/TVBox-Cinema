package com.github.tvbox.osc.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.ToastUtils
import com.github.tvbox.osc.api.ApiConfig
import com.github.tvbox.osc.api.ApiConfig.LoadConfigCallback
import com.github.tvbox.osc.base.App
import com.github.tvbox.osc.base.BaseVbFragment
import com.github.tvbox.osc.bean.AbsSortXml
import com.github.tvbox.osc.bean.AbsXml
import com.github.tvbox.osc.bean.Movie
import com.github.tvbox.osc.bean.MovieSort
import com.github.tvbox.osc.bean.SourceBean
import com.github.tvbox.osc.bean.Subscription
import com.github.tvbox.osc.bean.VodInfo
import com.github.tvbox.osc.cache.RoomDataManger
import com.github.tvbox.osc.constant.IntentKey
import com.github.tvbox.osc.databinding.FragmentHomeBinding
import com.github.tvbox.osc.server.ControlManager
import com.github.tvbox.osc.ui.activity.DetailActivity
import com.github.tvbox.osc.ui.activity.FastSearchActivity
import com.github.tvbox.osc.ui.activity.MainActivity
import com.github.tvbox.osc.ui.activity.SubscriptionActivity
import com.github.tvbox.osc.ui.cinema.screens.CategoryFeedState
import com.github.tvbox.osc.ui.cinema.screens.HomeCinemaScreen
import com.github.tvbox.osc.ui.cinema.screens.HomeCinemaUiState
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.util.DefaultConfig
import com.github.tvbox.osc.util.HawkConfig
import com.github.tvbox.osc.util.HeavyTaskUtil
import com.github.tvbox.osc.viewmodel.SourceViewModel
import com.lzy.okgo.OkGo
import com.orhanobut.hawk.Hawk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeFragment : BaseVbFragment<FragmentHomeBinding>() {

    private var sourceViewModel: SourceViewModel? = null
    private val mHandler = Handler(Looper.getMainLooper())
    private val uiState = mutableStateOf(HomeCinemaUiState())

    private var dataInitOk = false
    private var jarInitOk = false
    var onlyConfigChanged = false

    /** 为每个分类维护最新请求序号，彻底杜绝并发切分类或改筛选串数据 */
    private var nextListToken = 0
    private val categoryRequestTokens = HashMap<String, Int>()
    private val folderStacks = HashMap<Int, ArrayDeque<Pair<String, String?>>>()
    private var notifyLiveOnConfigSuccess = false

    override fun init() {
        ControlManager.get().startServer()
        mBinding.composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        mBinding.composeView.setContent {
            CinemaTheme {
                HomeCinemaScreen(
                    state = uiState.value,
                    onOpenSiteSwitch = { openSiteSheet() },
                    onDismissSiteSwitch = {
                        uiState.value = uiState.value.copy(showSiteSheet = false)
                    },
                    onSelectSite = { site ->
                        uiState.value = uiState.value.copy(showSiteSheet = false)
                        ApiConfig.get().setSourceBean(site)
                        reloadSources(reloadFullConfig = false)
                    },
                    onOpenSubscriptions = { jumpActivity(SubscriptionActivity::class.java) },
                    onRefreshAll = { reloadSources(reloadFullConfig = true) },
                    onOpenSearch = { jumpActivity(FastSearchActivity::class.java) },
                    onSelectTab = { index -> selectCategoryTab(index) },
                    onOpenFilter = {
                        uiState.value = uiState.value.copy(showFilterSheet = true)
                    },
                    onDismissFilter = {
                        uiState.value = uiState.value.copy(showFilterSheet = false)
                    },
                    onApplyFilter = { selectedFilters -> applyCategoryFilters(selectedFilters) },
                    onLoadMoreCategory = { sortData -> loadCategoryPage(sortData, reset = false) },
                    onRetryCategory = { sortData -> loadCategoryPage(sortData, reset = true) },
                    onClickVideo = { video -> handleVideoClick(video) },
                    onLongClickVideo = { video -> openSearchFor(video.name.orEmpty()) },
                    onQuickCollectVideo = { video -> toggleHeroCollect(video) },
                    onClickHistory = { vod -> openHistoryDetail(vod) }
                )
            }
        }
        initViewModel()
        loadContinueWatching()
        initData()
    }

    override fun onResume() {
        super.onResume()
        loadContinueWatching()
    }

    private fun initViewModel() {
        sourceViewModel = ViewModelProvider(this).get(SourceViewModel::class.java)

        sourceViewModel?.sortResult?.observe(viewLifecycleOwner) { absXml: AbsSortXml? ->
            val homeBean = ApiConfig.get().homeSourceBean
            val homeKey = homeBean?.key ?: ""
            val rawSorts = absXml?.classes?.sortList ?: ArrayList()
            val adjusted = DefaultConfig.adjustSort(homeKey, rawSorts, true)
            val tabs = if (Hawk.get(HawkConfig.HOME_REC, 1) == 2 && adjusted.isNotEmpty() && adjusted[0].id == "my0") {
                adjusted.drop(1)
            } else {
                adjusted
            }
            val featured = absXml?.videoList
                ?.distinctBy { "${it.sourceKey}_${it.id}_${it.name}" }
                ?: emptyList()

            uiState.value = uiState.value.copy(
                siteName = homeBean?.name?.takeIf { it.isNotBlank() } ?: resolveActiveSubscriptionName(),
                hasSubscription = Hawk.get(HawkConfig.API_URL, "").trim().isNotEmpty(),
                activeSiteKey = homeKey,
                isBootLoading = false,
                bootError = null,
                tabs = tabs,
                selectedTabIndex = 0,
                featuredVideos = featured,
                categoryFeeds = emptyMap()
            )
            // 若关闭了精选页，自动加载第一个分类
            tabs.firstOrNull()?.let { first ->
                if (first.id != "my0") {
                    loadCategoryPage(first, reset = true)
                }
            }
        }

        sourceViewModel?.taggedListResult?.observe(viewLifecycleOwner) { resp ->
            if (resp == null) return@observe
            val expectedToken = categoryRequestTokens[resp.categoryId]
            if (expectedToken == null || expectedToken != resp.requestToken) {
                return@observe
            }
            val feeds = uiState.value.categoryFeeds.toMutableMap()
            val current = feeds[resp.categoryId] ?: CategoryFeedState()
            val newVideos = resp.data?.movie?.videoList ?: emptyList()
            val pageCount = resp.data?.movie?.pagecount ?: resp.page

            val merged = if (resp.page <= 1) {
                newVideos.distinctBy { "${it.sourceKey}_${it.id}_${it.name}" }
            } else {
                (current.videos + newVideos).distinctBy { "${it.sourceKey}_${it.id}_${it.name}" }
            }
            feeds[resp.categoryId] = current.copy(
                videos = merged,
                page = resp.page + 1,
                maxPage = pageCount.coerceAtLeast(resp.page),
                isLoading = false,
                isLoadingMore = false,
                hasLoaded = true,
                errorMsg = if (merged.isEmpty()) "当前分类暂无可播内容" else null
            )
            uiState.value = uiState.value.copy(categoryFeeds = feeds)
        }
    }

    private fun resolveActiveSubscriptionName(): String {
        val apiUrl = Hawk.get(HawkConfig.API_URL, "").trim()
        if (apiUrl.isEmpty()) return "未配置订阅"
        try {
            val subs: List<Subscription>? = Hawk.get(HawkConfig.SUBSCRIPTIONS, null)
            if (subs != null) {
                val checked = subs.firstOrNull { it.isChecked && !it.name.isNullOrBlank() }
                if (checked != null) return checked.name
                val matched = subs.firstOrNull { it.url == apiUrl && !it.name.isNullOrBlank() }
                if (matched != null) return matched.name
            }
        } catch (_: Throwable) {
        }
        return "加载中..."
    }

    private fun initData() {
        val mainActivity = mActivity as? MainActivity
        onlyConfigChanged = mainActivity?.useCacheConfig ?: false

        val apiUrl = Hawk.get(HawkConfig.API_URL, "").trim()
        if (apiUrl.isEmpty()) {
            ApiConfig.get().clearRuntimeConfig()
            dataInitOk = false
            jarInitOk = false
            uiState.value = uiState.value.copy(
                siteName = "未配置订阅",
                hasSubscription = false,
                activeSiteKey = "",
                availableSites = emptyList(),
                isBootLoading = false,
                bootError = null,
                tabs = emptyList(),
                featuredVideos = emptyList(),
                categoryFeeds = emptyMap()
            )
            return
        }

        val home = if (dataInitOk) ApiConfig.get().homeSourceBean else null
        val displaySiteName = if (home != null && !home.name.isNullOrEmpty()) {
            home.name
        } else {
            resolveActiveSubscriptionName()
        }
        uiState.value = uiState.value.copy(
            siteName = displaySiteName,
            hasSubscription = true,
            activeSiteKey = if (home != null) (home.key ?: "") else "",
            isBootLoading = true,
            bootError = null
        )

        HeavyTaskUtil.executeNewTask {
            when {
                dataInitOk && jarInitOk -> {
                    sourceViewModel?.getSort(ApiConfig.get().homeSourceBean?.key)
                }
                dataInitOk && !jarInitOk -> {
                    loadJar()
                }
                else -> {
                    loadConfig()
                }
            }
        }
    }

    private fun loadConfig() {
        ApiConfig.get().loadConfig(onlyConfigChanged, object : LoadConfigCallback {
            override fun retry() {
                mHandler.post { initData() }
            }

            override fun success() {
                dataInitOk = true
                if (ApiConfig.get().spider.isNullOrEmpty()) {
                    jarInitOk = true
                }
                if (notifyLiveOnConfigSuccess) {
                    notifyLiveOnConfigSuccess = false
                    mHandler.post { (mActivity as? MainActivity)?.notifyLiveSourceDirty() }
                }
                mHandler.postDelayed({ initData() }, 40)
            }

            override fun error(msg: String) {
                if (msg.equals("-1", ignoreCase = true)) {
                    mHandler.post {
                        dataInitOk = false
                        jarInitOk = false
                        uiState.value = uiState.value.copy(
                            siteName = "未配置订阅",
                            hasSubscription = false,
                            activeSiteKey = "",
                            availableSites = emptyList(),
                            isBootLoading = false,
                            bootError = null,
                            tabs = emptyList(),
                            featuredVideos = emptyList(),
                            categoryFeeds = emptyMap()
                        )
                    }
                } else {
                    mHandler.post {
                        uiState.value = uiState.value.copy(
                            siteName = resolveActiveSubscriptionName(),
                            activeSiteKey = "",
                            availableSites = emptyList(),
                            isBootLoading = false,
                            bootError = msg.ifBlank { "订阅加载失败，请重试或切换订阅源" }
                        )
                    }
                }
            }
        }, activity)
    }

    private fun loadJar() {
        val spider = ApiConfig.get().spider
        if (!spider.isNullOrEmpty()) {
            ApiConfig.get().loadJar(
                onlyConfigChanged,
                spider,
                object : LoadConfigCallback {
                    override fun success() {
                        jarInitOk = true
                        mHandler.postDelayed({ initData() }, 40)
                    }

                    override fun retry() {}

                    override fun error(msg: String) {
                        jarInitOk = true
                        mHandler.post {
                            ToastUtils.showShort("扩展源加载失败，继续加载基础源")
                            initData()
                        }
                    }
                }
            )
        } else {
            jarInitOk = true
            mHandler.post { initData() }
        }
    }

    private fun loadContinueWatching() {
        lifecycleScope.launch {
            val (list, collected) = withContext(Dispatchers.IO) {
                val records = try {
                    RoomDataManger.getAllVodRecord(20).map { vod ->
                        if (!vod.playNote.isNullOrEmpty()) {
                            vod.note = vod.playNote
                        }
                        vod
                    }
                } catch (_: Throwable) {
                    emptyList()
                }
                val keys = try {
                    RoomDataManger.getAllVodCollect()
                        ?.map { "${it.sourceKey.orEmpty()}_${it.vodId.orEmpty()}" }
                        ?.toSet()
                        ?: emptySet()
                } catch (_: Throwable) {
                    emptySet()
                }
                records to keys
            }
            uiState.value = uiState.value.copy(
                continueWatching = list,
                collectedKeys = collected
            )
        }
    }

    private fun toggleHeroCollect(video: Movie.Video) {
        val sourceKey = video.sourceKey?.takeIf { it.isNotBlank() }
            ?: ApiConfig.get().homeSourceBean?.key
            ?: ""
        val vodId = video.id.orEmpty()
        if (sourceKey.isEmpty() || vodId.isEmpty()) {
            handleVideoClick(video)
            return
        }
        val key = "${sourceKey}_${vodId}"
        lifecycleScope.launch {
            val added = withContext(Dispatchers.IO) {
                try {
                    val info = VodInfo().apply {
                        id = vodId
                        name = video.name
                        pic = video.pic
                    }
                    if (RoomDataManger.isVodCollect(sourceKey, vodId)) {
                        RoomDataManger.deleteVodCollect(sourceKey, info)
                        false
                    } else {
                        RoomDataManger.insertVodCollect(sourceKey, info)
                        true
                    }
                } catch (_: Throwable) {
                    null
                }
            }
            if (added != null) {
                val next = uiState.value.collectedKeys.toMutableSet()
                if (added) next.add(key) else next.remove(key)
                uiState.value = uiState.value.copy(collectedKeys = next)
                ToastUtils.showShort(if (added) "已加入我的收藏" else "已移出收藏")
            }
        }
    }

    private fun selectCategoryTab(index: Int) {
        val tabs = uiState.value.tabs
        if (index !in tabs.indices) return
        uiState.value = uiState.value.copy(selectedTabIndex = index)
        val tab = tabs[index]
        if (tab.id != "my0") {
            val existing = uiState.value.categoryFeeds[tab.id]
            if (existing == null || !existing.hasLoaded) {
                loadCategoryPage(tab, reset = true)
            }
        }
    }

    private fun applyCategoryFilters(selectedFilters: Map<String, String>) {
        val activeTab = uiState.value.tabs.getOrNull(uiState.value.selectedTabIndex) ?: return
        activeTab.filterSelect.clear()
        selectedFilters.forEach { (k, v) ->
            if (v.isNotEmpty()) activeTab.filterSelect[k] = v
        }
        uiState.value = uiState.value.copy(
            showFilterSheet = false,
            filterRevision = uiState.value.filterRevision + 1
        )
        loadCategoryPage(activeTab, reset = true)
    }

    private fun loadCategoryPage(sortData: MovieSort.SortData, reset: Boolean) {
        val catId = sortData.id ?: return
        val feeds = uiState.value.categoryFeeds.toMutableMap()
        val prev = feeds[catId] ?: CategoryFeedState()
        val nextPage = if (reset) 1 else prev.page
        if (!reset && (prev.isLoadingMore || nextPage > prev.maxPage)) return

        val token = ++nextListToken
        categoryRequestTokens[catId] = token
        feeds[catId] = if (reset) {
            CategoryFeedState(page = 1, maxPage = 1, isLoading = true, isLoadingMore = false)
        } else {
            prev.copy(isLoadingMore = true)
        }
        uiState.value = uiState.value.copy(categoryFeeds = feeds)
        sourceViewModel?.getListForCategory(sortData, nextPage, token)
    }

    private fun handleVideoClick(video: Movie.Video) {
        val activeTab = uiState.value.tabs.getOrNull(uiState.value.selectedTabIndex)
        val uiTag = activeTab?.flag?.firstOrNull() ?: '0'
        if ((uiTag == '1' || uiTag == '2') && (video.tag == "folder" || video.tag == "cover") && activeTab != null) {
            val stack = folderStacks.getOrPut(uiState.value.selectedTabIndex) { ArrayDeque() }
            stack.addLast(activeTab.id to activeTab.flag)
            activeTab.id = video.id
            activeTab.flag = if (video.tag == "folder") "1" else null
            loadCategoryPage(activeTab, reset = true)
            return
        }

        val homeSourceBean = ApiConfig.get().homeSourceBean
        val allowFastSearch = activeTab == null ||
            activeTab.flag.isNullOrEmpty() ||
            activeTab.flag.length < 2 ||
            activeTab.flag[1] == '1'
        val bundle = Bundle().apply {
            putString("id", video.id)
            putString("sourceKey", video.sourceKey ?: homeSourceBean?.key ?: "")
            putString("title", video.name)
        }
        if (homeSourceBean != null && homeSourceBean.isQuickSearch && Hawk.get(HawkConfig.FAST_SEARCH_MODE, false) && allowFastSearch) {
            jumpActivity(FastSearchActivity::class.java, bundle)
        } else if (TextUtils.isEmpty(video.id) || video.id.startsWith("msearch:")) {
            jumpActivity(FastSearchActivity::class.java, bundle)
        } else {
            jumpActivity(DetailActivity::class.java, bundle)
        }
    }

    private fun openHistoryDetail(vod: VodInfo) {
        if (!vod.sourceKey.isNullOrEmpty() && ApiConfig.get().getSource(vod.sourceKey) != null) {
            val bundle = Bundle().apply {
                putString("id", vod.id)
                putString("sourceKey", vod.sourceKey)
            }
            jumpActivity(DetailActivity::class.java, bundle)
        } else if (!vod.name.isNullOrBlank()) {
            ToastUtils.showShort("当前订阅不含原站点，已按片名跳转搜索")
            openSearchFor(vod.name)
        } else {
            ToastUtils.showShort("当前订阅未找到该片源")
        }
    }

    private fun openSearchFor(title: String) {
        if (title.isBlank()) return
        val bundle = Bundle().apply { putString("title", title) }
        jumpActivity(FastSearchActivity::class.java, bundle)
    }

    private fun openSiteSheet() {
        val sites = ApiConfig.get().sourceBeanList ?: emptyList()
        uiState.value = uiState.value.copy(
            availableSites = sites.toList(),
            activeSiteKey = ApiConfig.get().homeSourceBean?.key ?: "",
            showSiteSheet = true
        )
    }

    /**
     * 原地重载首页数据，无需重启 MainActivity（避免 singleTop + 缺 FLAG_ACTIVITY_NEW_TASK 导致切源无响应）
     * @param reloadFullConfig true=切换了订阅源或手动刷新（重拉配置+jar）；false=仅切换当前订阅下的站点或设置
     */
    fun reloadSources(reloadFullConfig: Boolean) {
        mHandler.removeCallbacksAndMessages(null)
        OkGo.getInstance().cancelTag("home_cat_list")
        categoryRequestTokens.clear()
        folderStacks.clear()
        if (reloadFullConfig) {
            // 切换订阅源或清空订阅时必须立即清掉旧订阅的站点缓存，防止右上角继续显示旧源名
            ApiConfig.get().clearRuntimeConfig()
        }
        val home = if (reloadFullConfig) null else ApiConfig.get().homeSourceBean
        val nextSiteName = if (home != null && !home.name.isNullOrEmpty()) {
            home.name
        } else {
            resolveActiveSubscriptionName()
        }
        uiState.value = uiState.value.copy(
            siteName = nextSiteName,
            activeSiteKey = if (home != null) (home.key ?: "") else "",
            availableSites = if (reloadFullConfig) emptyList() else uiState.value.availableSites,
            isBootLoading = true,
            bootError = null,
            tabs = emptyList(),
            selectedTabIndex = 0,
            featuredVideos = emptyList(),
            categoryFeeds = emptyMap(),
            showSiteSheet = false,
            showFilterSheet = false
        )
        if (reloadFullConfig || !dataInitOk || !jarInitOk) {
            notifyLiveOnConfigSuccess = reloadFullConfig
            dataInitOk = false
            jarInitOk = false
            onlyConfigChanged = false
            (mActivity as? MainActivity)?.useCacheConfig = false
            initData()
        } else {
            HeavyTaskUtil.executeNewTask {
                sourceViewModel?.getSort(ApiConfig.get().homeSourceBean?.key)
            }
        }
    }

    /** 供 MainActivity 返回键调用：文件夹回退 -> 回到首个分类 -> 交给宿主退出 */
    fun handleBack(): Boolean {
        val state = uiState.value
        if (state.showFilterSheet) {
            uiState.value = state.copy(showFilterSheet = false)
            return true
        }
        if (state.showSiteSheet) {
            uiState.value = state.copy(showSiteSheet = false)
            return true
        }
        val activeTab = state.tabs.getOrNull(state.selectedTabIndex)
        if (activeTab != null) {
            val stack = folderStacks[state.selectedTabIndex]
            if (stack != null && stack.isNotEmpty()) {
                val (prevId, prevFlag) = stack.removeLast()
                activeTab.id = prevId
                activeTab.flag = prevFlag
                loadCategoryPage(activeTab, reset = true)
                return true
            }
        }
        if (state.selectedTabIndex != 0) {
            selectCategoryTab(0)
            return true
        }
        return false
    }

    override fun onDestroyView() {
        mHandler.removeCallbacksAndMessages(null)
        OkGo.getInstance().cancelTag("home_cat_list")
        super.onDestroyView()
    }

    override fun onDestroy() {
        mHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
        ControlManager.get().stopServer()
    }
}
