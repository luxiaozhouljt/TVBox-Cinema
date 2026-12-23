package com.github.tvbox.osc.ui.activity;

import com.blankj.utilcode.util.AppUtils;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.base.BaseVbActivity;
import com.github.tvbox.osc.databinding.ActivityAboutBinding;
import com.github.tvbox.osc.ui.cinema.screens.AboutCinemaBinder;

/**
 * 关于页（Compose 暗黑影院重做）
 */
public class AboutActivity extends BaseVbActivity<ActivityAboutBinding> {

    @Override
    protected void init() {
        AboutCinemaBinder.bind(
                mBinding.composeView,
                AppUtils.getAppVersionName(),
                getString(R.string.about),
                this::finish
        );
    }
}
