package com.github.tvbox.osc.ui.activity

import android.content.Intent
import android.text.TextUtils
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.blankj.utilcode.util.ClipboardUtils
import com.blankj.utilcode.util.ToastUtils
import com.github.tvbox.osc.R
import com.github.tvbox.osc.base.BaseVbActivity
import com.github.tvbox.osc.bean.Source
import com.github.tvbox.osc.bean.Subscription
import com.github.tvbox.osc.constant.IntentKey
import com.github.tvbox.osc.databinding.ActivitySubscriptionBinding
import com.github.tvbox.osc.ui.cinema.screens.SubscriptionCinemaScreen
import com.github.tvbox.osc.ui.cinema.theme.CinemaTheme
import com.github.tvbox.osc.ui.dialog.ChooseSourceDialog
import com.github.tvbox.osc.ui.dialog.SubsTipDialog
import com.github.tvbox.osc.ui.dialog.SubsciptionDialog
import com.github.tvbox.osc.ui.dialog.SubsciptionDialog.OnSubsciptionListener
import com.github.tvbox.osc.util.HawkConfig
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.Permission
import com.hjq.permissions.XXPermissions
import com.lxj.xpopup.XPopup
import com.lzy.okgo.OkGo
import com.lzy.okgo.callback.AbsCallback
import com.lzy.okgo.model.Response
import com.obsez.android.lib.filechooser.ChooserDialog
import com.orhanobut.hawk.Hawk

class SubscriptionActivity : BaseVbActivity<ActivitySubscriptionBinding>() {

    private var mBeforeUrl = Hawk.get(HawkConfig.API_URL, "")
    private var mSelectedUrl = ""
    private var mSubscriptions: MutableList<Subscription> = Hawk.get(HawkConfig.SUBSCRIPTIONS, ArrayList())
    private val mSources: MutableList<Source> = ArrayList()
    private val subsState = mutableStateOf<List<Subscription>>(emptyList())

    override fun init() {
        mSubscriptions.forEach { item ->
            if (item.isChecked) {
                mSelectedUrl = item.url
            }
        }
        publishSubs(sort = true)

        mBinding.composeView.setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        mBinding.composeView.setContent {
            CinemaTheme {
                SubscriptionCinemaScreen(
                    subscriptions = subsState.value,
                    onBack = { finish() },
                    onShowTip = {
                        XPopup.Builder(this)
                            .asCustom(SubsTipDialog(this))
                            .show()
                    },
                    onAdd = { openAddDialog() },
                    onSelect = { pos -> selectSubscription(pos) },
                    onTogglePin = { pos -> togglePin(pos) },
                    onRename = { pos -> renameSubscription(pos) },
                    onCopy = { pos ->
                        ClipboardUtils.copyText(mSubscriptions[pos].url)
                        ToastUtils.showShort("已复制订阅地址")
                    },
                    onDelete = { pos -> deleteSubscription(pos) }
                )
            }
        }
    }

    private fun publishSubs(sort: Boolean = false) {
        if (sort) {
            mSubscriptions.sortWith(compareByDescending<Subscription> { it.isTop }.thenByDescending { it.isChecked })
        }
        // 新建列表触发 Compose 重组
        subsState.value = mSubscriptions.map { sub ->
            Subscription(sub.name, sub.url).apply {
                isChecked = sub.isChecked
                isTop = sub.isTop
            }
        }
    }

    private fun openAddDialog() {
        XPopup.Builder(this)
            .autoFocusEditText(false)
            .asCustom(
                SubsciptionDialog(
                    this,
                    "订阅: " + (mSubscriptions.size + 1),
                    object : OnSubsciptionListener {
                        override fun onConfirm(name: String, url: String, checked: Boolean) {
                            for (item in mSubscriptions) {
                                if (item.url == url) {
                                    ToastUtils.showLong("订阅地址与" + item.name + "相同")
                                    return
                                }
                            }
                            addSubscription(name, url, checked)
                        }

                        override fun chooseLocal(checked: Boolean) {
                            if (!XXPermissions.isGranted(mContext, Permission.MANAGE_EXTERNAL_STORAGE)) {
                                showPermissionTipPopup(checked)
                            } else {
                                pickFile(checked)
                            }
                        }
                    }
                )
            ).show()
    }

    private fun selectSubscription(position: Int) {
        if (position !in mSubscriptions.indices) return
        for (i in mSubscriptions.indices) {
            val subscription = mSubscriptions[i]
            if (i == position) {
                subscription.setChecked(true)
                mSelectedUrl = subscription.url
            } else {
                subscription.setChecked(false)
            }
        }
        publishSubs(sort = false)
    }

    private fun togglePin(position: Int) {
        if (position !in mSubscriptions.indices) return
        val item = mSubscriptions[position]
        item.isTop = !item.isTop
        publishSubs(sort = true)
    }

    private fun renameSubscription(position: Int) {
        if (position !in mSubscriptions.indices) return
        val item = mSubscriptions[position]
        XPopup.Builder(this)
            .asInputConfirm(
                "重命名订阅",
                "",
                item.name,
                "新的订阅名",
                { text ->
                    if (!TextUtils.isEmpty(text)) {
                        val trimmed = text.trim()
                        if (trimmed.length > 12) {
                            ToastUtils.showShort("名称过长，请控制在 12 字以内")
                        } else {
                            item.name = trimmed
                            publishSubs(sort = false)
                        }
                    }
                },
                null,
                R.layout.dialog_input
            ).show()
    }

    private fun deleteSubscription(position: Int) {
        if (position !in mSubscriptions.indices) return
        val target = mSubscriptions[position]
        val wasChecked = target.isChecked
        MaterialAlertDialogBuilder(this)
            .setTitle("删除订阅")
            .setMessage("确定删除「${target.name}」吗？")
            .setNegativeButton("取消", null)
            .setPositiveButton("确定") { _, _ ->
                mSubscriptions.removeAt(position)
                if (wasChecked) {
                    if (mSubscriptions.isNotEmpty()) {
                        mSubscriptions[0].setChecked(true)
                        mSelectedUrl = mSubscriptions[0].url
                    } else {
                        mSelectedUrl = ""
                    }
                }
                publishSubs(sort = false)
            }
            .show()
    }

    private fun showPermissionTipPopup(checked: Boolean) {
        MaterialAlertDialogBuilder(this)
            .setTitle("提示")
            .setMessage("本地导入需要读取设备文件权限")
            .setNegativeButton("取消", null)
            .setPositiveButton("确定") { _, _ ->
                XXPermissions.with(this)
                    .permission(Permission.MANAGE_EXTERNAL_STORAGE)
                    .request(object : OnPermissionCallback {
                        override fun onGranted(permissions: List<String>, all: Boolean) {
                            if (all) {
                                pickFile(checked)
                            } else {
                                ToastUtils.showLong("部分权限未正常授予,请授权")
                            }
                        }

                        override fun onDenied(permissions: List<String>, never: Boolean) {
                            if (never) {
                                ToastUtils.showLong("读写文件权限被永久拒绝，请手动授权")
                                XXPermissions.startPermissionActivity(this@SubscriptionActivity, permissions)
                            } else {
                                ToastUtils.showShort("获取权限失败")
                            }
                        }
                    })
            }
            .show()
    }

    private fun pickFile(checked: Boolean) {
        ChooserDialog(this, R.style.FileChooser)
            .withFilter(false, false, "txt", "json")
            .withStartFile(
                if (TextUtils.isEmpty(Hawk.get("before_selected_path"))) "/storage/emulated/0/Download"
                else Hawk.get("before_selected_path")
            )
            .withChosenListener(ChooserDialog.Result { _, pathFile ->
                Hawk.put("before_selected_path", pathFile.parent)
                val clanPath = pathFile.absolutePath.replace("/storage/emulated/0", "clan://localhost")
                for (item in mSubscriptions) {
                    if (item.url == clanPath) {
                        ToastUtils.showLong("订阅地址与" + item.name + "相同")
                        return@Result
                    }
                }
                addSubscription(pathFile.name, clanPath, checked)
            })
            .build()
            .show()
    }

    private fun addSubscription(name: String, url: String, checked: Boolean) {
        if (url.startsWith("clan://") || url.startsWith("assets://")) {
            addSub2List(name, url, checked)
            publishSubs(sort = true)
        } else if (url.startsWith("http")) {
            showLoadingDialog()
            OkGo.get<String>(url)
                .tag("get_subscription")
                .execute(object : AbsCallback<String?>() {
                    override fun onSuccess(response: Response<String?>) {
                        dismissLoadingDialog()
                        try {
                            val json = JsonParser.parseString(response.body()).asJsonObject
                            val urls = json["urls"]
                            val storeHouse = json["storeHouse"]
                            if (urls != null && urls.isJsonArray) {
                                if (checked) ToastUtils.showLong("多条线路请主动选择")
                                val urlList = urls.asJsonArray
                                if (urlList != null && urlList.size() > 0 && urlList[0].isJsonObject
                                    && urlList[0].asJsonObject.has("url")
                                    && urlList[0].asJsonObject.has("name")
                                ) {
                                    for (i in 0 until urlList.size()) {
                                        val obj = urlList[i] as JsonObject
                                        val subName = obj["name"].asString.trim().replace("<|>|《|》|-".toRegex(), "")
                                        val subUrl = obj["url"].asString.trim()
                                        mSubscriptions.add(Subscription(subName, subUrl))
                                    }
                                }
                            } else if (storeHouse != null && storeHouse.isJsonArray) {
                                val storeHouseList = storeHouse.asJsonArray
                                if (storeHouseList != null && storeHouseList.size() > 0 && storeHouseList[0].isJsonObject
                                    && storeHouseList[0].asJsonObject.has("sourceName")
                                    && storeHouseList[0].asJsonObject.has("sourceUrl")
                                ) {
                                    mSources.clear()
                                    for (i in 0 until storeHouseList.size()) {
                                        val obj = storeHouseList[i] as JsonObject
                                        val srcName = obj["sourceName"].asString.trim().replace("<|>|《|》|-".toRegex(), "")
                                        val srcUrl = obj["sourceUrl"].asString.trim()
                                        mSources.add(Source(srcName, srcUrl))
                                    }
                                    XPopup.Builder(this@SubscriptionActivity)
                                        .asCustom(
                                            ChooseSourceDialog(this@SubscriptionActivity, mSources) { position: Int, _: String? ->
                                                addSubscription(
                                                    mSources[position].sourceName,
                                                    mSources[position].sourceUrl,
                                                    checked
                                                )
                                            }
                                        ).show()
                                }
                            } else {
                                addSub2List(name, url, checked)
                            }
                        } catch (_: Throwable) {
                            addSub2List(name, url, checked)
                        }
                        publishSubs(sort = true)
                    }

                    @Throws(Throwable::class)
                    override fun convertResponse(response: okhttp3.Response): String {
                        return response.body()!!.string()
                    }

                    override fun onError(response: Response<String?>) {
                        super.onError(response)
                        dismissLoadingDialog()
                        ToastUtils.showLong("订阅失败,请检查地址或网络状态")
                    }
                })
        } else {
            ToastUtils.showShort("订阅格式不正确")
        }
    }

    private fun addSub2List(name: String, url: String, checkNewest: Boolean) {
        if (checkNewest) {
            for (subscription in mSubscriptions) {
                subscription.setChecked(false)
            }
            mSelectedUrl = url
            mSubscriptions.add(Subscription(name, url).setChecked(true))
        } else {
            mSubscriptions.add(Subscription(name, url).setChecked(false))
        }
    }

    private fun persistSubscriptions() {
        Hawk.put(HawkConfig.API_URL, mSelectedUrl)
        Hawk.put<List<Subscription>?>(HawkConfig.SUBSCRIPTIONS, mSubscriptions)
    }

    override fun onPause() {
        super.onPause()
        persistSubscriptions()
    }

    override fun finish() {
        // 必须在跳转 MainActivity 之前落盘，避免 finish() 早于 onPause() 导致首页读到旧订阅地址
        persistSubscriptions()
        if (mBeforeUrl != mSelectedUrl) {
            mBeforeUrl = mSelectedUrl
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(MainActivity.EXTRA_TAB, 0)
                putExtra(MainActivity.EXTRA_RELOAD_HOME, true)
                putExtra(IntentKey.CACHE_CONFIG_CHANGED, false)
            }
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
        super.finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        OkGo.getInstance().cancelTag("get_subscription")
    }
}
