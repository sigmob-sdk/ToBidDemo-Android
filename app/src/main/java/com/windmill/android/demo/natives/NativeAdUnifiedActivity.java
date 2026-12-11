package com.windmill.android.demo.natives;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.windmill.android.demo.R;
import com.windmill.android.demo.log.CallBackInfo;
import com.windmill.android.demo.log.CallBackItem;
import com.windmill.android.demo.log.ExpandAdapter;
import com.windmill.android.demo.log.MyListView;
import com.windmill.sdk.WMConstants;
import com.windmill.sdk.WindMillError;
import com.windmill.sdk.base.WMAutoAdLoadListener;
import com.windmill.sdk.models.AdInfo;
import com.windmill.sdk.natives.WMNativeAd;
import com.windmill.sdk.natives.WMNativeAdData;
import com.windmill.sdk.natives.WMNativeAdDataType;
import com.windmill.sdk.natives.WMNativeAdLoadListener;
import com.windmill.sdk.natives.WMNativeAdRequest;

import java.util.ArrayList;
import java.util.List;

public class NativeAdUnifiedActivity extends Activity {

    private ViewGroup adContainer;
    private WMNativeAd windNativeAd;
    private int userID = 0;
    private String placementId;
    private List<WMNativeAdData> nativeAdDataList;

    private EditText editTextWidth, editTextHeight; // 编辑框输入的宽高
    private int adWidth, adHeight; // 广告宽高
    private CheckBox checkBoxFullWidth, checkBoxAutoHeight;

    private MyListView listView;
    private ExpandAdapter adapter;
    private List<CallBackItem> callBackDataList = new ArrayList<>();

    private static final int DEFAULT_LOAD_COUNT = 1;

    private void initCallBack() {
        resetCallBackData();
        final MyListView listViewSnapshot = findViewById(R.id.callback_lv);
        listView = listViewSnapshot;
        adapter = new ExpandAdapter(this, callBackDataList);
        listViewSnapshot.setAdapter(adapter);
        listViewSnapshot.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Log.d("lance", "------onItemClick------" + position);
                CallBackItem callItem = callBackDataList.get(position);
                if (callItem != null) {
                    if (callItem.is_expand()) {
                        callItem.set_expand(false);
                    } else {
                        callItem.set_expand(true);
                    }
                    final ExpandAdapter adapterSnapshot = adapter;
                    adapterSnapshot.notifyDataSetChanged();
                }
            }
        });
    }

    private void getExtraInfo() {
        Intent intent = getIntent();
        placementId = intent.getStringExtra("placementId");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_native_ad_unified);
        adContainer = findViewById(R.id.native_ad_container);
        getExtraInfo();

        editTextWidth = (EditText) findViewById(R.id.editWidth);
        editTextHeight = (EditText) findViewById(R.id.editHeight);

        final CheckBox checkBoxFullWidthSnapshot = (CheckBox) findViewById(R.id.checkboxFullWidth);
        checkBoxFullWidth = checkBoxFullWidthSnapshot;
        final CheckBox checkBoxAutoHeightSnapshot = (CheckBox) findViewById(R.id.checkboxAutoHeight);
        checkBoxAutoHeight = checkBoxAutoHeightSnapshot;
        checkBoxFullWidthSnapshot.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                final EditText editTextWidthSnapshot = editTextWidth;
                if (isChecked) {
                    editTextWidthSnapshot.setText("0");
                    editTextWidthSnapshot.setEnabled(false);
                } else {
                    editTextWidthSnapshot.setText("340");
                    editTextWidthSnapshot.setEnabled(true);
                }
            }
        });
        checkBoxAutoHeightSnapshot.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                final EditText editTextHeightSnapshot = editTextHeight;
                if (isChecked) {
                    editTextHeightSnapshot.setText("0");
                    editTextHeightSnapshot.setEnabled(false);
                } else {
                    editTextHeightSnapshot.setText("320");
                    editTextHeightSnapshot.setEnabled(true);
                }
            }
        });

        initCallBack();
    }

    public void ButtonClick(View view) {
        int id = view.getId();
        if (id == R.id.load_native_button) {
            resetCallBackData();
            final ExpandAdapter adapterSnapshot = this.adapter;
            if (adapterSnapshot != null) {
                adapterSnapshot.notifyDataSetChanged();
            }
            //加载原生广告
            loadNativeAd();
        } else if (id == R.id.show_native_button) {
            //展示原生广告
            showNativeAd();
        }
    }

    private boolean checkEditTextEmpty() {
        final EditText editTextWidthSnapshot = editTextWidth;
        String width = editTextWidthSnapshot.getText().toString();
        final EditText editTextHeightSnapshot = editTextHeight;
        String height = editTextHeightSnapshot.getText().toString();
        if (TextUtils.isEmpty(width) || TextUtils.isEmpty(height)) {
            Toast.makeText(this, "请先输入广告位的宽、高！", Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }

    public static int screenWidthAsIntDips(Context context) {
        int pixels = context.getResources().getDisplayMetrics().widthPixels;
        float density = context.getResources().getDisplayMetrics().density;
        return (int) ((pixels / density) + 0.5f);
    }

    private void loadNativeAd() {
        Log.d("lance", "-----------loadNativeAd-----------");

        if (checkEditTextEmpty()) {
            return;
        }

        final EditText editTextWidthSnapshot = editTextWidth;
        adWidth = Integer.valueOf(editTextWidthSnapshot.getText().toString());
        final EditText editTextHeightSnapshot = editTextHeight;
        adHeight = Integer.valueOf(editTextHeightSnapshot.getText().toString());

        if (adWidth == 0) {//最大宽度
            adWidth = screenWidthAsIntDips(this) - 20;//减20因为容器有个margin 10dp//340
        }

        if (adHeight == 0) {
            adHeight = WMConstants.AUTO_SIZE;//自适应高度
        }

        userID++;
        WMNativeAd windNativeAdCurrentSnapshot = windNativeAd;
        if (windNativeAdCurrentSnapshot == null) {
            windNativeAdCurrentSnapshot = new WMNativeAd(this, new WMNativeAdRequest(placementId, String.valueOf(userID), null));
            windNativeAd = windNativeAdCurrentSnapshot;
        }

        windNativeAdCurrentSnapshot.setAutoLoadListener(new WMAutoAdLoadListener() {
            @Override
            public void onAutoAdLoadSuccess(String placementId) {
                logCallBack("onAutoAdLoadSuccess", "" );
            }

            @Override
            public void onAutoAdLoadFail(WindMillError error, String placementId) {
                final WMNativeAd windNativeAdSnapshot = windNativeAd;
                logCallBack("onAutoAdLoadFail", windNativeAdSnapshot.getLoadFailMessages() + ":" + placementId);
            }
        });

        windNativeAdCurrentSnapshot.setNativeAdLoadListener(new WMNativeAdLoadListener() {
            @Override
            public void onError(WindMillError windMillError, String s) {
                final WMNativeAd windNativeAdSnapshot = windNativeAd;
                Log.d("lance", "onError:" + windNativeAdSnapshot.getLoadFailMessages() + ":" + placementId + " " + windMillError);
                logCallBack("onError", windNativeAdSnapshot.getLoadFailMessages() + ":" + placementId);
                Toast.makeText(NativeAdUnifiedActivity.this, "onError", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFeedAdLoad(List<WMNativeAdData> list, String s) {
                Toast.makeText(NativeAdUnifiedActivity.this, "onFeedAdLoad", Toast.LENGTH_SHORT).show();
                logCallBack("onFeedAdLoad", "");
                if (list != null && list.size() > 0) {
                    Log.d("lance", "onFeedAdLoad:" + list.size());
                    nativeAdDataList = list;
                }
            }
        });
        windNativeAdCurrentSnapshot.loadAd(DEFAULT_LOAD_COUNT);

    }

    private void showNativeAd() {
        Log.d("lance", "-----------showNativeAd-----------");
        final List<WMNativeAdData> nativeAdDataListSnapshot = this.nativeAdDataList;
        if (nativeAdDataListSnapshot != null && nativeAdDataListSnapshot.size() > 0) {
            WMNativeAdData nativeAdData = nativeAdDataListSnapshot.get(0);
            prepareNativeData(nativeAdData);
            if (nativeAdData.isExpressAd()) {//模版广告
                nativeAdData.render();//onRenderSuccess
                View expressAdView = nativeAdData.getExpressAdView();
                //媒体最终将要展示广告的容器
                final ViewGroup adContainerSnapshot = this.adContainer;
                if (adContainerSnapshot != null) {
                    if (expressAdView != null) {
                        adContainerSnapshot.removeAllViews();
                        adContainerSnapshot.addView(expressAdView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    }
                }
            } else {//自渲染广告
                NativeAdDemoRender nativeAdDemoRender = new NativeAdDemoRender();
                View adView = nativeAdDemoRender.getAdView(this, nativeAdData);
                final ViewGroup adContainerSnapshot = this.adContainer;
                if (adContainerSnapshot != null) {
                    if (adView.getParent() != null) {
                        ViewGroup root = (ViewGroup) adView.getParent();
                        root.removeView(adView);
                    }
                    adContainerSnapshot.addView(adView, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                }
            }
        }
    }

    private void prepareNativeData(WMNativeAdData nativeAdData) {
        if (nativeAdData == null) {
            return;
        }
        nativeAdData.setInteractionListener(new WMNativeAdData.NativeAdInteractionListener() {
            @Override
            public void onADExposed(AdInfo adInfo) {
                Log.d("lance", "onADExposed: " + adInfo);
                logCallBack("onADExposed", "");
            }

            @Override
            public void onADClicked(AdInfo adInfo) {
                Log.d("lance", "onADClicked: " + adInfo);
                logCallBack("onADClicked", "");
            }

            @Override
            public void onADRenderSuccess(AdInfo adInfo, View view, float width, float height) {
                runOnUiThread(() -> {
                    logCallBack("onADRenderSuccess", "");
                    Log.d("lance", "onADRenderSuccess: " + adInfo + "， width : " + width + "， height : " + height);
                    final ViewGroup adContainerSnapshot = adContainer;
                    if (adContainerSnapshot != null) {
                        adContainerSnapshot.removeAllViews();
                        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT,
                                RelativeLayout.LayoutParams.MATCH_PARENT);
                        layoutParams.addRule(RelativeLayout.CENTER_IN_PARENT);
                        adContainerSnapshot.addView(view, layoutParams);
                    }
                });
            }

            @Override
            public void onADError(AdInfo adInfo, WindMillError error) {
                Log.d("lance", "onADError: " + adInfo + "， error : " + error);
                logCallBack("onADError", error.getMessage());
            }
        });

        if (nativeAdData.getAdPatternType() == WMNativeAdDataType.NATIVE_VIDEO_AD) {
            nativeAdData.setMediaListener(new WMNativeAdData.NativeADMediaListenerExt() {
                @Override
                public void onVideoProgressUpdate(long l, long l1) {
                    Log.d("lance", "视频播放进度更新: " + l + " / " + l1);
                }

                @Override
                public void onVideoLoad() {
                    Log.d("lance", "视频素材加载完成");
                }

                @Override
                public void onVideoError(WindMillError error) {
                    Log.d("lance", "视频播放出错: " + error);
                }

                @Override
                public void onVideoStart() {
                    Log.d("lance", "视频开始播放，时长：" + nativeAdData.getVideoDuration());
                }

                @Override
                public void onVideoPause() {
                    Log.d("lance", "视频暂停");
                }

                @Override
                public void onVideoResume() {
                    Log.d("lance", "视频继续");
                }

                @Override
                public void onVideoCompleted() {
                    Log.d("lance", "视频播放完成");
                }

            });
        }

        nativeAdData.setDownloadListener(new WMNativeAdData.AppDownloadListener() {
            @Override
            public void onIdle() {
                Log.d("lance", "下载状态: idle");
            }

            @Override
            public void onDownloadActive(long totalBytes, long currBytes, String fileName, String appName) {
                Log.d("lance", "下载中 " + currBytes + "/" + totalBytes);
            }

            @Override
            public void onDownloadPaused(long totalBytes, long currBytes, String fileName, String appName) {
                Log.d("lance", "下载暂停");
            }

            @Override
            public void onDownloadFailed(long totalBytes, long currBytes, String fileName, String appName) {
                Log.d("lance", "下载失败");
            }

            @Override
            public void onDownloadFinished(long totalBytes, String fileName, String appName) {
                Log.d("lance", "下载完成");
            }

            @Override
            public void onInstalled(String fileName, String appName) {
                Log.d("lance", "安装完成");
            }
        });

        nativeAdData.setDislikeInteractionCallback(this, new WMNativeAdData.WMDislikeInteractionCallback() {
            @Override
            public void onShow() {
                Log.d("lance", "不喜欢展示");

            }

            @Override
            public void onSelected(int position, String value, boolean enforce) {
                final ViewGroup adContainerSnapshot = adContainer;
                if (adContainerSnapshot != null) {
                    adContainerSnapshot.removeAllViews();
                }
                Log.d("lance", "不喜欢原因: " + value);
            }

            @Override
            public void onCancel() {
                Log.d("lance", "取消不喜欢操作");
            }

        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        final List<WMNativeAdData> nativeAdDataListSnapshot = this.nativeAdDataList;
        if (nativeAdDataListSnapshot != null && !nativeAdDataListSnapshot.isEmpty()) {
            for (WMNativeAdData ad : nativeAdDataListSnapshot) {
                if (ad != null) {
                    ad.destroy();
                }
            }
        }
        final WMNativeAd windNativeAdSnapshot = this.windNativeAd;
        if (windNativeAdSnapshot != null) {
            windNativeAdSnapshot.destroy();
        }
    }

    private void resetCallBackData() {
        callBackDataList.clear();
        for (int i = 0; i < CallBackInfo.NATIVE_CALLBACK.length; i++) {
            callBackDataList.add(new CallBackItem(CallBackInfo.NATIVE_CALLBACK[i], "", false, false));
        }
    }

    private void logCallBack(String call, String child) {
        for (int i = 0; i < callBackDataList.size(); i++) {
            CallBackItem callItem = callBackDataList.get(i);
            if (callItem.getText().equals(call)) {
                callItem.set_callback(true);
                if (!TextUtils.isEmpty(child)) {
                    callItem.setChild_text(child);
                }
                break;
            }
        }
        final ExpandAdapter adapterSnapshot = this.adapter;
        if (adapterSnapshot != null) {
            adapterSnapshot.notifyDataSetChanged();
        }
    }

}
