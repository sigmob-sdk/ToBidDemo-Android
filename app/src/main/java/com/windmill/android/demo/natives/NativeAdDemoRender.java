package com.windmill.android.demo.natives;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.windmill.android.demo.R;
import com.windmill.sdk.natives.WMNativeAdData;
import com.windmill.sdk.natives.WMNativeAdDataType;
import com.windmill.sdk.natives.WMNativeAdRender;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NativeAdDemoRender{

    private static final String TAG = NativeAdDemoRender.class.getSimpleName();

    private static class NativeAdView {

        /**
         * 多布局根据adPatternType复用不同的根视图
         */
        private Map<Integer, View> developViewMap = new HashMap<>();
        private ImageView img_logo;
        private ImageView ad_logo;
        private RelativeLayout ad_choice;
        private ImageView img_dislike;
        private TextView text_desc;
        private View mButtonsContainer;
        private Button mPlayButton;
        private Button mPauseButton;
        private Button mStopButton;
        private FrameLayout mMediaViewLayout;
        private ImageView mImagePoster;
        private LinearLayout native_3img_ad_container;
        private ImageView img_1;
        private ImageView img_2;
        private ImageView img_3;
        private TextView text_title;
        private Button mCTAButton;

        public NativeAdView() {

        }

        public void updateAdAction(String ctaText) {
            //如果拉取广告包含CTA组件，则渲染该组件
            final Button mCTAButtonSnapshot = mCTAButton;
            mCTAButtonSnapshot.setText(ctaText);
            mCTAButtonSnapshot.setVisibility(View.VISIBLE);
        }

        public void renderAdView(View view, final WMNativeAdData adData) {
            Context context = view.getContext();
            Log.d("lance", "renderAdView:" + adData.getTitle());
            final ImageView img_logoSnapshot = view.findViewById(R.id.img_logo);
            img_logo = img_logoSnapshot;
            final ImageView ad_logoSnapshot = view.findViewById(R.id.channel_ad_logo);
            ad_logo = ad_logoSnapshot;
            final RelativeLayout ad_choiceSnapshot = view.findViewById(R.id.channel_ad_choice);
            ad_choice = ad_choiceSnapshot;
            img_dislike = view.findViewById(R.id.iv_dislike);

            final TextView text_descSnapshot = view.findViewById(R.id.text_desc);
            text_desc = text_descSnapshot;

            final View mButtonsContainerSnapshot = view.findViewById(R.id.video_btn_container);
            mButtonsContainer = mButtonsContainerSnapshot;
            final Button mPlayButtonSnapshot = view.findViewById(R.id.btn_play);
            mPlayButton = mPlayButtonSnapshot;
            final Button mPauseButtonSnapshot = view.findViewById(R.id.btn_pause);
            mPauseButton = mPauseButtonSnapshot;
            final Button mStopButtonSnapshot = view.findViewById(R.id.btn_stop);
            mStopButton = mStopButtonSnapshot;

            final FrameLayout mMediaViewLayoutSnapshot = view.findViewById(R.id.media_layout);
            mMediaViewLayout = mMediaViewLayoutSnapshot;
            final ImageView mImagePosterSnapshot = view.findViewById(R.id.img_poster);
            mImagePoster = mImagePosterSnapshot;

            final LinearLayout native_3img_ad_containerSnapshot = view.findViewById(R.id.native_3img_ad_container);
            native_3img_ad_container = native_3img_ad_containerSnapshot;
            img_1 = view.findViewById(R.id.img_1);
            img_2 = view.findViewById(R.id.img_2);
            img_3 = view.findViewById(R.id.img_3);

            final TextView text_titleSnapshot = view.findViewById(R.id.text_title);
            text_title = text_titleSnapshot;
            mCTAButton = view.findViewById(R.id.btn_cta);

            //渲染UI
            if (!TextUtils.isEmpty(adData.getIconUrl())) {
                img_logoSnapshot.setVisibility(View.VISIBLE);
                Glide.with(context.getApplicationContext()).load(adData.getIconUrl()).into(img_logoSnapshot);
            } else {
//            img_logo.setVisibility(View.GONE);
            }

            if (!TextUtils.isEmpty(adData.getTitle())) {
                text_titleSnapshot.setText(adData.getTitle());
            } else {
                text_titleSnapshot.setText("点开有惊喜");
            }

            if (!TextUtils.isEmpty(adData.getDesc())) {
                text_descSnapshot.setText(adData.getDesc());
            } else {
                text_descSnapshot.setText("听说点开它的人都交了好运!");
            }

            if (adData.getAdLogo() != null) {
                ad_logoSnapshot.setVisibility(View.VISIBLE);
                ad_logoSnapshot.setImageBitmap(adData.getAdLogo());
            } else {
                ad_logoSnapshot.setVisibility(View.GONE);
            }

            if (adData.getAdChoice() != null) {
                ad_choiceSnapshot.setVisibility(View.VISIBLE);
                ad_choiceSnapshot.removeAllViews();
                ad_choiceSnapshot.addView(adData.getAdChoice());
            } else {
                ad_choiceSnapshot.setVisibility(View.GONE);
            }

            //clickViews数量必须大于等于1
            List<View> clickableViews = new ArrayList<>();
            //可以被点击的view, 也可以把convertView放进来意味item可被点击
//            clickableViews.add(view);
            //触发创意广告的view（点击下载或拨打电话）
            List<View> creativeViewList = new ArrayList<>();
            // 所有广告类型，注册mDownloadButton的点击事件
            clickableViews.add(mCTAButton);
//        clickableViews.add(mDownloadButton);

            List<ImageView> imageViews = new ArrayList<>();
            int patternType = adData.getAdPatternType();
            Log.d("lance", "patternType:" + patternType);
            //ITEM_VIEW_TYPE_LARGE_PIC_AD
            if (patternType == WMNativeAdDataType.NATIVE_SMALL_IMAGE_AD || patternType == WMNativeAdDataType.NATIVE_BIG_IMAGE_AD) {
                // 双图双文、单图双文：注册mImagePoster的点击事件
                mImagePosterSnapshot.setVisibility(View.VISIBLE);
                mButtonsContainerSnapshot.setVisibility(View.GONE);
                native_3img_ad_containerSnapshot.setVisibility(View.GONE);
                mMediaViewLayoutSnapshot.setVisibility(View.GONE);
                //可开启素材视频/大图点击
//                clickableViews.add(mImagePoster);
                imageViews.add(mImagePosterSnapshot);
            } else if (patternType == WMNativeAdDataType.NATIVE_GROUP_IMAGE_AD) {//IMAGE_MODE_GROUP_IMG
                // 三小图广告：注册native_3img_ad_container的点击事件
                native_3img_ad_containerSnapshot.setVisibility(View.VISIBLE);
                mImagePosterSnapshot.setVisibility(View.GONE);
                mButtonsContainerSnapshot.setVisibility(View.GONE);
                mMediaViewLayoutSnapshot.setVisibility(View.GONE);
                //可开启图片多图点击
//                clickableViews.add(native_3img_ad_container);
                imageViews.add(img_1);
                imageViews.add(img_2);
                imageViews.add(img_3);
            }

            //重要! 这个涉及到广告计费，必须正确调用。convertView必须使用ViewGroup。
            //作为creativeViewList传入，点击不进入详情页，直接下载或进入落地页，视频和图文广告均生效
            adData.bindViewForInteraction(context, view, clickableViews, creativeViewList, img_dislike);

            //需要等到bindViewForInteraction后再去添加media
            if (!imageViews.isEmpty()) {
                adData.bindImageViews(context, imageViews, 0);
            } else if (patternType == WMNativeAdDataType.NATIVE_VIDEO_AD) {
                // 视频广告，注册mMediaView的点击事件
                mImagePosterSnapshot.setVisibility(View.GONE);
                native_3img_ad_containerSnapshot.setVisibility(View.GONE);
                mMediaViewLayoutSnapshot.setVisibility(View.VISIBLE);
                adData.bindMediaView(context, mMediaViewLayoutSnapshot);

                mButtonsContainerSnapshot.setVisibility(View.VISIBLE);

                View.OnClickListener listener = new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (v == mPlayButton) {
                            adData.startVideo();
                        } else if (v == mPauseButton) {
                            adData.pauseVideo();
                        } else if (v == mStopButton) {
                            adData.stopVideo();
                        }
                    }
                };
                mPlayButtonSnapshot.setOnClickListener(listener);
                mPauseButtonSnapshot.setOnClickListener(listener);
                mStopButtonSnapshot.setOnClickListener(listener);
            }

            /**
             * 营销组件
             * 支持项目：智能电话（点击跳转拨号盘），外显表单
             *  bindCTAViews 绑定营销组件监听视图，注意：bindCTAViews的视图不可调用setOnClickListener，否则SDK功能可能受到影响
             *  ad.getCTAText 判断拉取广告是否包含营销组件，如果包含组件，展示组件按钮，否则展示download按钮
             */
            String ctaText = adData.getCTAText(); //获取组件文案
            Log.d("lance", "ctaText:" + ctaText);
            updateAdAction(ctaText);
        }

    }

    public void updateAdAction(String ctaText) {
        final NativeAdView nativeAdViewSnapshot = this.nativeAdView;
        if (nativeAdViewSnapshot != null) {
            nativeAdViewSnapshot.updateAdAction(ctaText);
        }
    }

    private NativeAdView nativeAdView;
    public View getAdView(Context context, WMNativeAdData nativeAdData) {
        FrameLayout container = new FrameLayout(context);
        View adView;
        switch (nativeAdData.getAdPatternType()) {
            case WMNativeAdDataType.NATIVE_SMALL_IMAGE_AD:
                adView = LayoutInflater.from(context).inflate(R.layout.native_ad_item_small, null);
                break;
            default:
                adView = LayoutInflater.from(context).inflate(R.layout.native_ad_item_normal, null);
                break;
        }
        container.addView(adView);
        final NativeAdView nativeAdViewSnapshot = new NativeAdView();
        nativeAdView = nativeAdViewSnapshot;
        nativeAdViewSnapshot.renderAdView(adView, nativeAdData);

        return container;
    }
}
