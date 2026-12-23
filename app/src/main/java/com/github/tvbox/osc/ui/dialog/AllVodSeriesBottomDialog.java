package com.github.tvbox.osc.ui.dialog;

import android.content.Context;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ConvertUtils;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.bean.VodInfo;
import com.github.tvbox.osc.ui.adapter.SeriesAdapter;
import com.github.tvbox.osc.ui.widget.GridSpacingItemDecoration;
import com.github.tvbox.osc.util.Utils;
import com.lxj.xpopup.core.BottomPopupView;
import com.lxj.xpopup.interfaces.OnSelectListener;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * 竖屏底部全部选集抽屉（等宽 2/3/4 列暗黑影院网格）
 */
public class AllVodSeriesBottomDialog extends BottomPopupView {

    List<VodInfo.VodSeries> mList;
    private final OnSelectListener mSelectListener;

    public AllVodSeriesBottomDialog(@NonNull @NotNull Context context, List<VodInfo.VodSeries> list, OnSelectListener selectListener) {
        super(context);
        mList = list;
        mSelectListener = selectListener;
    }

    @Override
    protected int getImplLayoutId() {
        return R.layout.dialog_all_series;
    }

    @Override
    protected void onCreate() {
        super.onCreate();
        TextView tvAllTitle = findViewById(R.id.tvAllTitle);
        if (tvAllTitle != null && mList != null) {
            tvAllTitle.setText("全部选集 (" + mList.size() + ")");
        }

        int spanCount = Utils.getSeriesSpanCount(mList);
        RecyclerView rv = findViewById(R.id.rv);
        rv.setLayoutManager(new GridLayoutManager(getContext(), spanCount));
        rv.addItemDecoration(new GridSpacingItemDecoration(spanCount, ConvertUtils.dp2px(8), true));

        SeriesAdapter seriesAdapter = new SeriesAdapter(true);
        seriesAdapter.setSpanCount(spanCount);
        seriesAdapter.setNewData(mList);
        rv.setAdapter(seriesAdapter);

        rv.postDelayed(() -> {
            if (mList == null) return;
            for (int i = 0; i < mList.size(); i++) {
                if (mList.get(i).selected) {
                    rv.smoothScrollToPosition(i);
                    break;
                }
            }
        }, 300);

        seriesAdapter.setOnItemClickListener((adapter, view, position) -> {
            for (int j = 0; j < seriesAdapter.getData().size(); j++) {
                seriesAdapter.getData().get(j).selected = false;
                seriesAdapter.notifyItemChanged(j);
            }
            seriesAdapter.getData().get(position).selected = true;
            seriesAdapter.notifyItemChanged(position);
            mSelectListener.onSelect(position, "");
            dismiss();
        });
    }
}
