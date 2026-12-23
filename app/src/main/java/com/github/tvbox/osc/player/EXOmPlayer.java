package com.github.tvbox.osc.player;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.github.tvbox.osc.util.PlayerHelper;
import com.github.tvbox.osc.util.StringUtils;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.Tracks;
import com.google.android.exoplayer2.source.TrackGroup;
import com.google.android.exoplayer2.source.TrackGroupArray;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector.SelectionOverride;
import com.google.android.exoplayer2.trackselection.MappingTrackSelector;
import com.google.android.exoplayer2.trackselection.MappingTrackSelector.MappedTrackInfo;
import com.google.android.exoplayer2.util.MimeTypes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

import xyz.doikki.videoplayer.exo.ExoMediaPlayer;

public class EXOmPlayer extends ExoMediaPlayer {
    private String audioId = "";
    private String subtitleId = "";
    private boolean manualVideoTrack = false;
    private int selectedVideoGroupId = -1;
    private int selectedVideoTrackId = -1;

    public EXOmPlayer(Context context) {
        super(context);
    }

    @SuppressLint("UnsafeOptInUsageError")
    public List<TrackInfoBean> getVideoQualities() {
        List<TrackInfoBean> result = new ArrayList<>();
        if (getTrackSelector() == null) return result;
        MappingTrackSelector.MappedTrackInfo trackInfo = getTrackSelector().getCurrentMappedTrackInfo();
        if (trackInfo == null) return result;

        LinkedHashMap<String, TrackInfoBean> uniqueMap = new LinkedHashMap<>();
        for (int rendererIndex = 0; rendererIndex < trackInfo.getRendererCount(); rendererIndex++) {
            if (trackInfo.getRendererType(rendererIndex) != C.TRACK_TYPE_VIDEO) continue;
            TrackGroupArray groupArray = trackInfo.getTrackGroups(rendererIndex);
            for (int groupIndex = 0; groupIndex < groupArray.length; groupIndex++) {
                TrackGroup group = groupArray.get(groupIndex);
                for (int formatIndex = 0; formatIndex < group.length; formatIndex++) {
                    if (trackInfo.getTrackSupport(rendererIndex, groupIndex, formatIndex) != C.FORMAT_HANDLED) {
                        continue;
                    }
                    Format format = group.getFormat(formatIndex);
                    if (format.width <= 0 || format.height <= 0) continue;
                    String key = format.width + "x" + format.height;
                    TrackInfoBean existing = uniqueMap.get(key);
                    int bitrate = Math.max(0, format.bitrate);
                    if (existing == null || bitrate > existing.bitrate) {
                        TrackInfoBean bean = new TrackInfoBean();
                        bean.renderId = rendererIndex;
                        bean.trackGroupId = groupIndex;
                        bean.trackId = formatIndex;
                        bean.width = format.width;
                        bean.height = format.height;
                        bean.bitrate = bitrate;
                        String label = PlayerHelper.formatResolutionLabel(format.width, format.height);
                        bean.name = label + " (" + format.width + "x" + format.height + ")";
                        bean.language = "";
                        bean.selected = manualVideoTrack && selectedVideoGroupId == groupIndex && selectedVideoTrackId == formatIndex;
                        uniqueMap.put(key, bean);
                    }
                }
            }
        }
        if (uniqueMap.isEmpty()) return result;

        List<TrackInfoBean> sorted = new ArrayList<>(uniqueMap.values());
        Collections.sort(sorted, (a, b) -> {
            long pa = (long) a.width * a.height;
            long pb = (long) b.width * b.height;
            if (pa != pb) return Long.compare(pb, pa);
            return Integer.compare(b.bitrate, a.bitrate);
        });

        TrackInfoBean auto = new TrackInfoBean();
        auto.trackId = -1;
        auto.trackGroupId = -1;
        auto.renderId = sorted.get(0).renderId;
        auto.name = "自动（优先高画质）";
        auto.language = "";
        auto.selected = !manualVideoTrack;
        result.add(auto);
        result.addAll(sorted);
        return result;
    }

    @SuppressLint("UnsafeOptInUsageError")
    public void selectVideoQuality(@Nullable TrackInfoBean qualityBean) {
        if (getTrackSelector() == null) return;
        MappingTrackSelector.MappedTrackInfo trackInfo = getTrackSelector().getCurrentMappedTrackInfo();
        if (trackInfo == null) return;
        DefaultTrackSelector.Parameters.Builder builder = getTrackSelector().buildUponParameters();
        if (qualityBean == null || qualityBean.trackId < 0) {
            manualVideoTrack = false;
            selectedVideoGroupId = -1;
            selectedVideoTrackId = -1;
            for (int rendererIndex = 0; rendererIndex < trackInfo.getRendererCount(); rendererIndex++) {
                if (trackInfo.getRendererType(rendererIndex) == C.TRACK_TYPE_VIDEO) {
                    builder.clearSelectionOverrides(rendererIndex);
                }
            }
            getTrackSelector().setParameters(builder);
        } else {
            TrackGroupArray groupArray = trackInfo.getTrackGroups(qualityBean.renderId);
            DefaultTrackSelector.SelectionOverride override = new DefaultTrackSelector.SelectionOverride(
                    qualityBean.trackGroupId, qualityBean.trackId);
            builder.setRendererDisabled(qualityBean.renderId, false);
            builder.setSelectionOverride(qualityBean.renderId, groupArray, override);
            getTrackSelector().setParameters(builder);
            manualVideoTrack = true;
            selectedVideoGroupId = qualityBean.trackGroupId;
            selectedVideoTrackId = qualityBean.trackId;
        }
    }

    @SuppressLint("UnsafeOptInUsageError")
    public TrackInfo getTrackInfo() {
        TrackInfo data = new TrackInfo();
        MappingTrackSelector.MappedTrackInfo trackInfo = getTrackSelector().getCurrentMappedTrackInfo();
        if (trackInfo != null) {
            getExoSelectedTrack();
            for (int groupArrayIndex = 0; groupArrayIndex < trackInfo.getRendererCount(); groupArrayIndex++) {
                TrackGroupArray groupArray = trackInfo.getTrackGroups(groupArrayIndex);
                for (int groupIndex = 0; groupIndex < groupArray.length; groupIndex++) {
                    TrackGroup group = groupArray.get(groupIndex);
                    for (int formatIndex = 0; formatIndex < group.length; formatIndex++) {
                        Format format = group.getFormat(formatIndex);
                        if (MimeTypes.isAudio(format.sampleMimeType)) {
                            String trackName = trackNameProvider.getTrackName(format) + "[" + (TextUtils.isEmpty(format.codecs)?format.sampleMimeType:format.codecs) + "]";
                            TrackInfoBean t = new TrackInfoBean();
                            t.name = trackName;
                            t.language = "";
                            t.trackId = formatIndex;
                            t.selected = !StringUtils.isEmpty(audioId) && audioId.equals(format.id);
                            t.trackGroupId = groupIndex;
                            t.renderId = groupArrayIndex;
                            data.addAudio(t);
                        } else if (MimeTypes.isText(format.sampleMimeType)) {
                            String trackName = trackNameProvider.getTrackName(format);
                            TrackInfoBean t = new TrackInfoBean();
                            t.name = trackName;
                            t.language = "";
                            t.trackId = formatIndex;
                            t.selected = !StringUtils.isEmpty(subtitleId) && subtitleId.equals(format.id);
                            t.trackGroupId = groupIndex;
                            t.renderId = groupArrayIndex;
                            data.addSubtitle(t);
                        }
                    }
                }
            }
        }
        return data;
    }

    @SuppressLint("UnsafeOptInUsageError")
    private void getExoSelectedTrack() {
        audioId = "";
        subtitleId = "";
        for (Tracks.Group group : mMediaPlayer.getCurrentTracks().getGroups()) {
            if (!group.isSelected()) continue;
            for (int trackIndex = 0; trackIndex < group.length; trackIndex++) {
                if (!group.isTrackSelected(trackIndex)) continue;
                Format format = group.getTrackFormat(trackIndex);
                if (MimeTypes.isAudio(format.sampleMimeType)) {
                    audioId = format.id;
                }
                if (MimeTypes.isText(format.sampleMimeType)) {
                    subtitleId = format.id;
                }
            }
        }
    }

    @SuppressLint("UnsafeOptInUsageError")
    public void selectExoTrack(@Nullable TrackInfoBean videoTrackBean) {
        MappingTrackSelector.MappedTrackInfo trackInfo = getTrackSelector().getCurrentMappedTrackInfo();
        if (trackInfo != null) {
            if (videoTrackBean == null) {
                for (int renderIndex = 0; renderIndex < trackInfo.getRendererCount(); renderIndex++) {
                    if (trackInfo.getRendererType(renderIndex) == C.TRACK_TYPE_TEXT) {
                        DefaultTrackSelector.Parameters.Builder parametersBuilder = getTrackSelector().getParameters().buildUpon();
                        parametersBuilder.setRendererDisabled(renderIndex, true);
                        getTrackSelector().setParameters(parametersBuilder);
                        break;
                    }
                }
            } else {
                TrackGroupArray trackGroupArray = trackInfo.getTrackGroups(videoTrackBean.renderId);
                @SuppressLint("UnsafeOptInUsageError") DefaultTrackSelector.SelectionOverride override = new DefaultTrackSelector.SelectionOverride(videoTrackBean.trackGroupId, videoTrackBean.trackId);
                DefaultTrackSelector.Parameters.Builder parametersBuilder = getTrackSelector().buildUponParameters();
                parametersBuilder.setRendererDisabled(videoTrackBean.renderId, false);
                parametersBuilder.setSelectionOverride(videoTrackBean.renderId, trackGroupArray, override);
                getTrackSelector().setParameters(parametersBuilder);
            }
        }

    }

    public void setOnTimedTextListener(Player.Listener listener) {
        mMediaPlayer.addListener(listener);
    }

}
