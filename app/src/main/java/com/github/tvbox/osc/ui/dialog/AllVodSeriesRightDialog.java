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
    private TextView mTvTitle;
    private TextView mTvSort;
    private RecyclerView mRvSeries;
    private GridLayoutManager mGridLayoutManager;
    private GridSpacingItemDecoration mSpacingDecoration;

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

        mTvTitle = findViewById(R.id.tvSeriesTitle);
        mTvSort = findViewById(R.id.tvSort);
        mRvSeries = findViewById(R.id.rv);

        if (mDetailActivity.seriesAdapter != null && mRvSeries != null) {
            List<VodInfo.VodSeries> data = mDetailActivity.seriesAdapter.getData();
            int spanCount = Utils.getSeriesSpanCount(data);
            mGridLayoutManager = new GridLayoutManager(getContext(), spanCount);
            mRvSeries.setLayoutManager(mGridLayoutManager);
            mSpacingDecoration = new GridSpacingItemDecoration(spanCount, ConvertUtils.dp2px(8), true);
            mRvSeries.addItemDecoration(mSpacingDecoration);
            mDetailActivity.seriesAdapter.setGird(true);
            mDetailActivity.seriesAdapter.setSpanCount(spanCount);
            mDetailActivity.seriesAdapter.notifyDataSetChanged();
            mRvSeries.setAdapter(mDetailActivity.seriesAdapter);
            syncHeaderAndScroll(data);
        }

        if (mTvSort != null) {
            updateSortLabel();
            mTvSort.setOnClickListener(view -> {
                mDetailActivity.sortSeries();
                updateSortLabel();
            });
        }
    }

    /** 抽屉内切换线路或排序后，同步刷新集数标题、网格列数、间距与选中滚动位置 */
    public void onSeriesDataChanged() {
        if (mDetailActivity.seriesAdapter == null || mRvSeries == null) return;
        List<VodInfo.VodSeries> data = mDetailActivity.seriesAdapter.getData();
        int spanCount = Utils.getSeriesSpanCount(data);
        if (mGridLayoutManager == null || mGridLayoutManager.getSpanCount() != spanCount) {
            mGridLayoutManager = new GridLayoutManager(getContext(), spanCount);
            mRvSeries.setLayoutManager(mGridLayoutManager);
            if (mSpacingDecoration != null) {
                mRvSeries.removeItemDecoration(mSpacingDecoration);
            }
            mSpacingDecoration = new GridSpacingItemDecoration(spanCount, ConvertUtils.dp2px(8), true);
            mRvSeries.addItemDecoration(mSpacingDecoration);
        }
        mDetailActivity.seriesAdapter.setGird(true);
        mDetailActivity.seriesAdapter.setSpanCount(spanCount);
        mDetailActivity.seriesAdapter.notifyDataSetChanged();
        updateSortLabel();
        syncHeaderAndScroll(data);
    }

    private void updateSortLabel() {
        if (mTvSort != null) {
            mTvSort.setText(mDetailActivity.isReverseSort() ? "倒序" : "正序");
        }
    }

    private void syncHeaderAndScroll(List<VodInfo.VodSeries> data) {
        if (mTvTitle != null && data != null) {
            mTvTitle.setText("选集 (" + data.size() + ")");
        }
        if (mRvSeries != null && data != null) {
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).selected) {
                    mRvSeries.scrollToPosition(i);
                    break;
                }
            }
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
