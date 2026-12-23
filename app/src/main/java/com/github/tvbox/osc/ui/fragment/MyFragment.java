package com.github.tvbox.osc.ui.fragment;

import android.text.TextUtils;

import com.blankj.utilcode.util.AppUtils;
import com.github.tvbox.osc.api.ApiConfig;
import com.github.tvbox.osc.base.BaseVbFragment;
import com.github.tvbox.osc.bean.Subscription;
import com.github.tvbox.osc.cache.RoomDataManger;
import com.github.tvbox.osc.databinding.FragmentMyBinding;
import com.github.tvbox.osc.download.DownloadStorage;
import com.github.tvbox.osc.ui.activity.AboutActivity;
import com.github.tvbox.osc.ui.activity.CollectActivity;
import com.github.tvbox.osc.ui.activity.HistoryActivity;
import com.github.tvbox.osc.ui.activity.MainActivity;
import com.github.tvbox.osc.ui.activity.SettingActivity;
import com.github.tvbox.osc.ui.activity.SubscriptionActivity;
import com.github.tvbox.osc.ui.cinema.screens.MyCinemaCallbacks;
import com.github.tvbox.osc.ui.cinema.screens.MyCinemaController;
import com.github.tvbox.osc.ui.cinema.screens.MyCinemaUiState;
import com.github.tvbox.osc.util.HawkConfig;
import com.github.tvbox.osc.util.HeavyTaskUtil;
import com.github.tvbox.osc.util.PlayerHelper;
import com.orhanobut.hawk.Hawk;

import java.util.ArrayList;
import java.util.List;

/**
 * 我的影院页（Compose 暗黑影院重做）
 */
public class MyFragment extends BaseVbFragment<FragmentMyBinding> {

    private MyCinemaController mController;

    @Override
    protected void init() {
        mController = new MyCinemaController(mBinding.composeView, new MyCinemaCallbacks() {
            @Override
            public void onHistory() {
                jumpActivity(HistoryActivity.class);
            }

            @Override
            public void onCollect() {
                jumpActivity(CollectActivity.class);
            }

            @Override
            public void onCache() {
                if (mActivity instanceof MainActivity) {
                    ((MainActivity) mActivity).goToTab(2);
                }
            }

            @Override
            public void onLive() {
                if (mActivity instanceof MainActivity) {
                    ((MainActivity) mActivity).goToTab(1);
                }
            }

            @Override
            public void onSubscription() {
                jumpActivity(SubscriptionActivity.class);
            }

            @Override
            public void onSetting() {
                jumpActivity(SettingActivity.class);
            }

            @Override
            public void onAbout() {
                jumpActivity(AboutActivity.class);
            }
        });
        refreshStats();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshStats();
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && mController != null) {
            refreshStats();
        }
    }

    private void refreshStats() {
        if (mController == null) return;
        HeavyTaskUtil.executeNewTask(() -> {
            int historyCount = 0;
            int collectCount = 0;
            long cacheBytes = 0;
            try {
                historyCount = RoomDataManger.getAllVodRecord(100).size();
            } catch (Throwable ignored) {
            }
            try {
                collectCount = RoomDataManger.getAllVodCollect().size();
            } catch (Throwable ignored) {
            }
            try {
                long cached = CacheFragment.getCachedTotalBytes();
                cacheBytes = cached >= 0 ? cached : DownloadStorage.totalUsedBytes();
            } catch (Throwable ignored) {
            }

            String activeSub = "未配置订阅";
            try {
                List<Subscription> subs = Hawk.get(HawkConfig.SUBSCRIPTIONS, new ArrayList<>());
                if (subs != null) {
                    for (Subscription s : subs) {
                        if (s != null && s.isChecked()) {
                            String name = s.getName();
                            activeSub = TextUtils.isEmpty(name) ? "当前订阅" : name;
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            int siteCount = 0;
            try {
                if (ApiConfig.get().getSourceBeanList() != null) {
                    siteCount = ApiConfig.get().getSourceBeanList().size();
                }
            } catch (Throwable ignored) {
            }

            String playerName = PlayerHelper.getPlayerName(Hawk.get(HawkConfig.PLAY_TYPE, 2));
            String scaleName = PlayerHelper.getScaleName(Hawk.get(HawkConfig.PLAY_SCALE, 0));
            String ver = AppUtils.getAppVersionName();

            final MyCinemaUiState ui = new MyCinemaUiState(
                    "v" + (TextUtils.isEmpty(ver) ? "3.1.1" : ver),
                    activeSub == null ? "未配置订阅" : activeSub,
                    siteCount,
                    historyCount,
                    collectCount,
                    DownloadStorage.formatSize(cacheBytes),
                    playerName + " · " + scaleName,
                    !Hawk.get(HawkConfig.HIDE_LIVE, false)
            );
            if (mActivity != null) {
                mActivity.runOnUiThread(() -> {
                    if (mController != null) {
                        mController.update(ui);
                    }
                });
            }
        });
    }
}
