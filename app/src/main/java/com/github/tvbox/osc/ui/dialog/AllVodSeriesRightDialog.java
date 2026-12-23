package com.github.tvbox.osc.ui.dialog;

import android.content.Context;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ConvertUtils;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.bean.VodInfo;
import com.github.tvbox.osc.ui.activity.DetailActivity;
import com.github.tvbox.osc.ui.widget.GridSpacingItemDecoration;
import com.github.tvbox.osc.util.Utils;
import com.lxj.xpopup.core.DrawerPopupView;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * 全屏右侧暗黑影院选集抽屉（等宽 2/3/4 列对齐网格）
 */
public class AllVodSeriesRightDialog extends DrawerPopupView {

    @NonNull
    private final DetailActivity mDetailActivity;
    private boolean reverseHint = false;

    public AllVodSeriesRightDialog(@NonNull @NotNull Context context) {
        super(context);
        mDetailActivity = (DetailActivity) context;
    }

    @Override
    protected int getImplLayoutId() {
        return R.layout.dialog_all_series_with_group;
    }

    @Override
    protected void onCreate() {
        super.onCreate();

        RecyclerView mGridViewFlag = findViewById(R.id.mGridViewFlag);
        mGridViewFlag.setHasFixedSize(true);
        mGridViewFlag.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        if (mDetailActivity.seriesFlagAdapter != null) {
            mGridViewFlag.setAdapter(mDetailActivity.seriesFlagAdapter);
            List<VodInfo.VodSeriesFlag> flags = mDetailActivity.seriesFlagAdapter.getData();
            for (int i = 0; i < flags.size(); i++) {
                if (flags.get(i).selected) {
                    mGridViewFlag.scrollToPosition(i);
                    break;
                }
            }
        }

        TextView tvTitle = findViewById(R.id.tvSeriesTitle);
        TextView tvSort = findViewById(R.id.tvSort);

        if (mDetailActivity.seriesAdapter != null) {
            List<VodInfo.VodSeries> data = mDetailActivity.seriesAdapter.getData();
            if (tvTitle != null) {
                tvTitle.setText("选集 (" + data.size() + ")");
            }
            int spanCount = Utils.getSeriesSpanCount(data);
            RecyclerView rv = findViewById(R.id.rv);
            rv.setLayoutManager(new GridLayoutManager(getContext(), spanCount));
            rv.addItemDecoration(new GridSpacingItemDecoration(spanCount, ConvertUtils.dp2px(8), true));
            mDetailActivity.seriesAdapter.setGird(true);
            mDetailActivity.seriesAdapter.setSpanCount(spanCount);
            mDetailActivity.seriesAdapter.notifyDataSetChanged();
            rv.setAdapter(mDetailActivity.seriesAdapter);

            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).selected) {
                    rv.scrollToPosition(i);
                    break;
                }
            }
        }

        if (tvSort != null) {
            tvSort.setOnClickListener(view -> {
                mDetailActivity.sortSeries();
                reverseHint = !reverseHint;
                tvSort.setText(reverseHint ? "倒序" : "正序");
            });
        }
    }

    @Override
    protected void onDismiss() {
        super.onDismiss();
        if (mDetailActivity.seriesAdapter != null) {
            mDetailActivity.seriesAdapter.setGird(false);
            mDetailActivity.seriesAdapter.notifyDataSetChanged();
        }
    }
}
