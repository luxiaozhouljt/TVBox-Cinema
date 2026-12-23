package com.github.tvbox.osc.ui.adapter;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.github.tvbox.osc.R;
import com.github.tvbox.osc.bean.VodInfo;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * 暗黑影院等宽网格选集适配器（全屏右侧抽屉 / 竖屏全部选集共用）
 */
public class SeriesAdapter extends BaseQuickAdapter<VodInfo.VodSeries, BaseViewHolder> {
    private boolean isGird;
    private int spanCount = 2;
    /** 已离线缓存的集数地址(原始url),用于显示角标 */
    private HashSet<String> cachedUrls = new HashSet<>();

    public SeriesAdapter(boolean isGird) {
        super(R.layout.item_series, new ArrayList<>());
        this.isGird = isGird;
    }

    @Override
    protected void convert(BaseViewHolder helper, VodInfo.VodSeries item) {
        ViewGroup.LayoutParams lp = helper.itemView.getLayoutParams();
        if (lp != null && lp.width != ViewGroup.LayoutParams.MATCH_PARENT) {
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
            helper.itemView.setLayoutParams(lp);
        }

        TextView tvSeries = helper.getView(R.id.tvSeries);
        tvSeries.setSelected(item.selected);
        tvSeries.setTypeface(null, item.selected ? Typeface.BOLD : Typeface.NORMAL);
        tvSeries.setGravity(spanCount <= 2 ? (Gravity.START | Gravity.CENTER_VERTICAL) : Gravity.CENTER);

        boolean cached = item.url != null && cachedUrls.contains(item.url);
        StringBuilder label = new StringBuilder();
        if (item.selected) {
            label.append("▶ ");
        } else if (cached) {
            label.append("✓ ");
        }
        label.append(item.name == null ? "" : item.name);
        tvSeries.setText(label.toString());
    }

    public void setCachedUrls(HashSet<String> urls) {
        this.cachedUrls = urls == null ? new HashSet<>() : urls;
    }

    public void setGird(boolean gird) {
        isGird = gird;
    }

    public void setSpanCount(int spanCount) {
        this.spanCount = Math.max(2, spanCount);
    }
}
