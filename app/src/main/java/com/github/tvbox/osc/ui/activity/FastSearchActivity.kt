package com.github.tvbox.osc.ui.activity

import android.os.Bundle
import android.text.TextUtils
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.ViewModelProvider
import com.blankj.utilcode.util.KeyboardUtils
import com.blankj.utilcode.util.ToastUtils
import com.github.catvod.crawler.JsLoader
import com.github.tvbox.osc.api.ApiConfig
import com.github.tvbox.osc.base.BaseVbActivity
import com.github.tvbox.osc.bean.AbsXml
import com.github.tvbox.osc.bean.Movie
import com.github.tvbox.osc.bean.SourceBean
import com.github.tvbox.osc.databinding.ActivityFastSearchBinding
import com.github.tvbox.osc.event.RefreshEvent
import com.github.tvbox.osc.event.ServerEvent
import com.github.tvbox.osc.ui.cinema.screens.SearchCinemaScreen
import com.github.tvbox.osc.ui.cinema.screens.SearchCinemaUiState
import com.github.tvbox.osc.ui.cinema.screens.SearchHitItem
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.dialog.SearchCheckboxDialog
import com.github.tvbox.osc.util.HawkConfig
import com.github.tvbox.osc.util.SearchHelper
import com.github.tvbox.osc.viewmodel.SourceViewModel
import com.lzy.okgo.OkGo
import com.orhanobut.hawk.Hawk
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class FastSearchActivity : BaseVbActivity<ActivityFastSearchBinding>() {

    companion object {
        private var mCheckSources: HashMap<String, String>? = null
        fun setCheckedSourcesForSearch(checkedSources: HashMap<String, String>?) {
            mCheckSources = checkedSources
        }
    }

    private lateinit var sourceViewModel: SourceViewModel
    private val uiState = mutableStateOf(SearchCinemaUiState())
    private var searchTitle: String = ""
    private val keyToName = HashMap<String, String>()
    private var searchExecutorService: ExecutorService? = null
    private var pauseRunnable: MutableList<Runnable>? = null
    private val allRunCount = AtomicInteger(0)

    override fun init() {
        sourceViewModel = ViewModelProvider(this).get(SourceViewModel::class.java)
        mCheckSources = SearchHelper.getSourcesForSearch()
        loadHistory()

        mBinding.composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        mBinding.composeView.setContent {
            CinemaTheme {
                SearchCinemaScreen(
                    state = uiState.value,
                    onBack = { finish() },
                    onQueryChange = { text ->
                        uiState.value = uiState.value.copy(
                            query = text,
                            hasSearched = if (text.isEmpty()) false else uiState.value.hasSearched
                        )
                    },
                    onSubmitSearch = { keyword -> search(keyword) },
                    onClearQuery = {
                        cancelSearchTasks()
                        uiState.value = uiState.value.copy(
                            query = "",
                            hasSearched = false,
                            isSearching = false,
                            allHits = emptyList(),
                            selectedSiteKey = ""
                        )
                    },
                    onClearHistory = {
                        Hawk.put(HawkConfig.HISTORY_SEARCH, ArrayList<String>())
                        loadHistory()
                    },
                    onOpenSourceFilter = { filterSearchSource() },
                    onSelectSiteFilter = { siteKey ->
                        uiState.value = uiState.value.copy(selectedSiteKey = siteKey)
                    },
                    onOpenHit = { video -> openVideoDetail(video) }
                )
            }
        }

        val initialTitle = intent?.getStringExtra("title")
        if (!initialTitle.isNullOrBlank()) {
            search(initialTitle)
        }
    }

    override fun onResume() {
        super.onResume()
        val paused = pauseRunnable
        if (!paused.isNullOrEmpty()) {
            searchExecutorService = Executors.newFixedThreadPool(10)
            allRunCount.set(paused.size)
            for (runnable in paused) {
                searchExecutorService?.execute(runnable)
            }
            paused.clear()
            pauseRunnable = null
        } else if (uiState.value.isSearching && searchExecutorService == null) {
            uiState.value = uiState.value.copy(isSearching = false)
        }
    }

    private fun loadHistory() {
        val list: List<String> = Hawk.get(HawkConfig.HISTORY_SEARCH, ArrayList())
        uiState.value = uiState.value.copy(history = list.filter { it.isNotBlank() })
    }

    private fun saveSearchHistory(searchWord: String) {
        if (searchWord.isBlank() || Hawk.get(HawkConfig.PRIVATE_BROWSING, false)) return
        val history = ArrayList<String>(Hawk.get(HawkConfig.HISTORY_SEARCH, ArrayList<String>()))
        history.remove(searchWord)
        history.add(0, searchWord)
        while (history.size > 30) {
            history.removeAt(history.lastIndex)
        }
        Hawk.put(HawkConfig.HISTORY_SEARCH, history)
        loadHistory()
    }

    private fun filterSearchSource() {
        val allSourceBean = ApiConfig.get().sourceBeanList ?: return
        val searchable = allSourceBean.filter { it.isSearchable }
        if (searchable.isNotEmpty()) {
            SearchCheckboxDialog(this, searchable, mCheckSources).show()
        } else {
            ToastUtils.showShort("暂无可搜索的片源")
        }
    }

    private fun openVideoDetail(video: Movie.Video) {
        try {
            OkGo.getInstance().cancelTag("search")
            if (searchExecutorService != null) {
                pauseRunnable = searchExecutorService!!.shutdownNow()
                searchExecutorService = null
                JsLoader.stopAll()
            }
        } catch (th: Throwable) {
            th.printStackTrace()
        }
        val bundle = Bundle().apply {
            putString("id", video.id)
            putString("sourceKey", video.sourceKey)
        }
        jumpActivity(DetailActivity::class.java, bundle)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun server(event: ServerEvent) {
        if (event.type == ServerEvent.SERVER_SEARCH) {
            val title = event.obj as? String
            if (!title.isNullOrBlank()) {
                search(title)
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    override fun refresh(event: RefreshEvent) {
        if (event.type == RefreshEvent.TYPE_SEARCH_RESULT) {
            try {
                searchData(event.obj as? AbsXml)
            } catch (_: Exception) {
                searchData(null)
            }
        }
    }

    private fun search(rawTitle: String?) {
        val title = rawTitle?.trim().orEmpty()
        if (title.isEmpty()) {
            ToastUtils.showShort("请输入搜索内容")
            return
        }
        saveSearchHistory(title)
        KeyboardUtils.hideSoftInput(this)
        cancelSearchTasks()

        searchTitle = title
        keyToName.clear()
        uiState.value = uiState.value.copy(
            query = title,
            hasSearched = true,
            isSearching = true,
            allHits = emptyList(),
            selectedSiteKey = ""
        )

        val requestList = ArrayList<SourceBean>()
        val allSources = ApiConfig.get().sourceBeanList ?: emptyList()
        requestList.addAll(allSources)
        val home = ApiConfig.get().homeSourceBean
        if (home != null) {
            requestList.remove(home)
            requestList.add(0, home)
        }

        val siteKeys = ArrayList<String>()
        for (bean in requestList) {
            if (!bean.isSearchable) continue
            if (mCheckSources != null && !mCheckSources!!.containsKey(bean.key)) continue
            siteKeys.add(bean.key)
            keyToName[bean.key] = bean.name ?: bean.key
        }

        if (siteKeys.isEmpty()) {
            uiState.value = uiState.value.copy(isSearching = false)
            return
        }

        allRunCount.set(siteKeys.size)
        searchExecutorService = Executors.newFixedThreadPool(10)
        for (key in siteKeys) {
            searchExecutorService?.execute {
                try {
                    sourceViewModel.getSearch(key, searchTitle)
                } catch (_: Throwable) {
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed) {
                            searchData(null)
                        }
                    }
                }
            }
        }
    }

    private fun matchSearchResult(video: Movie.Video, keyword: String?): Boolean {
        if (TextUtils.isEmpty(keyword)) return false
        val src = ApiConfig.get().getSource(video.sourceKey)
        if (src != null && src.api != null && src.api.startsWith("builtin://")) {
            return true
        }
        val haystack = listOfNotNull(
            video.name,
            video.note,
            video.type,
            video.area,
            video.actor,
            video.director
        ).joinToString(" ")
        if (haystack.isBlank()) return false
        val tokens = keyword!!.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return false
        return tokens.all { token -> haystack.contains(token, ignoreCase = true) }
    }

    private fun searchData(absXml: AbsXml?) {
        if (!uiState.value.hasSearched) return
        val videos = absXml?.movie?.videoList
        if (!videos.isNullOrEmpty()) {
            val matched = ArrayList<SearchHitItem>()
            for (video in videos) {
                if (!matchSearchResult(video, searchTitle)) continue
                val siteName = keyToName[video.sourceKey]
                    ?: ApiConfig.get().getSource(video.sourceKey)?.name
                    ?: video.sourceKey
                    ?: "默认源"
                matched.add(SearchHitItem(video = video, siteName = siteName))
            }
            if (matched.isNotEmpty()) {
                uiState.value = uiState.value.copy(
                    allHits = uiState.value.allHits + matched
                )
            }
        }
        val remaining = allRunCount.decrementAndGet()
        if (remaining <= 0) {
            allRunCount.set(0)
            uiState.value = uiState.value.copy(isSearching = false)
            OkGo.getInstance().cancelTag("search")
        }
    }

    private fun cancelSearchTasks() {
        OkGo.getInstance().cancelTag("search")
        try {
            searchExecutorService?.shutdownNow()
            searchExecutorService = null
            JsLoader.stopAll()
        } catch (th: Throwable) {
            th.printStackTrace()
        }
        allRunCount.set(0)
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelSearchTasks()
        try {
            JsLoader.load()
        } catch (_: Throwable) {
        }
    }
}
