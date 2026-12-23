package xyz.doikki.videoplayer.render;

import android.view.View;

import xyz.doikki.videoplayer.player.VideoView;

public class MeasureHelper {

    private int mVideoWidth;

    private int mVideoHeight;

    private int mCurrentScreenScale;

    private int mVideoRotationDegree;

    public void setVideoRotation(int videoRotationDegree) {
        mVideoRotationDegree = videoRotationDegree;
    }

    public void setVideoSize(int width, int height) {
        mVideoWidth = width;
        mVideoHeight = height;
    }

    public void setScreenScale(int screenScale) {
        mCurrentScreenScale = screenScale;
    }

    /**
     * 注意：VideoView的宽高一定要定死，否者以下算法不成立
     */
    public int[] doMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (mVideoRotationDegree == 90 || mVideoRotationDegree == 270) { // 软解码时处理旋转信息，交换宽高
            widthMeasureSpec = widthMeasureSpec + heightMeasureSpec;
            heightMeasureSpec = widthMeasureSpec - heightMeasureSpec;
            widthMeasureSpec = widthMeasureSpec - heightMeasureSpec;
        }

        int width = View.MeasureSpec.getSize(widthMeasureSpec);
        int height = View.MeasureSpec.getSize(heightMeasureSpec);

        if (mVideoHeight == 0 || mVideoWidth == 0) {
            return new int[]{width, height};
        }

        // 仅保留两种等比画面模式，禁止任何非等比拉伸变形：
        // 1) SCREEN_SCALE_DEFAULT: 正常适配（保持原比例完整显示）
        // 2) SCREEN_SCALE_CENTER_CROP: 铺满全屏（等比缩放铺满视口）
        long vw = mVideoWidth;
        long vh = mVideoHeight;
        long w = width;
        long h = height;
        if (mCurrentScreenScale == VideoView.SCREEN_SCALE_CENTER_CROP) {
            if (vw * h > w * vh) {
                width = (int) (h * vw / vh);
            } else if (vw * h < w * vh) {
                height = (int) (w * vh / vw);
            }
        } else {
            if (vw * h < w * vh) {
                width = (int) (h * vw / vh);
            } else if (vw * h > w * vh) {
                height = (int) (w * vh / vw);
            }
        }
        return new int[]{width, height};
    }
}
