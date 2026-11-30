package com.windmill.android.demo;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import com.windmill.sdk.WindMillAd;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

public class VersionActivity extends Activity {

    private TableLayout tl;

    private Map<String, String> mAdVersions = new LinkedHashMap<>();

    private String[] mAdNames = {"WindMill", "Sigmob", "优量汇", "穿山甲", "百度", "快手", "布鲁肯", "AdScope", "Tap ADN", "趣盟", "华为lite", "荣耀", "美数", "章鱼", "泛为", "聚推", "旺脉", "vivo_adn", "oppo_adn", "酷盈", "Billowlink", "领摩"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_version);
        tl = findViewById(R.id.tl_version);
        initChannelVersion();
        createView();
    }

    public int dipsToIntPixels(int dips) {
        float density = this.getResources().getDisplayMetrics().density;
        return (int) ((dips * density) + 0.5f);
    }


    private void createView() {
        tl.removeAllViews();
        if (mAdVersions.size() > 0) {
            TableRow row = new TableRow(this);
            row.setBackgroundColor(Color.GRAY);
            row.setPadding(1, 1, 1, 1);
            row.setGravity(Gravity.CENTER_VERTICAL);

            TextView tv1 = new TextView(this);
            TableRow.LayoutParams params1 = new TableRow.LayoutParams(0, dipsToIntPixels(40));
            params1.weight = 1;
            params1.setMargins(0, 0, 1, 0);
            tv1.setLayoutParams(params1);
            tv1.setGravity(Gravity.CENTER);
            tv1.setBackgroundColor(Color.WHITE);
            tv1.setText("渠道");
            tv1.setTextSize(15);
            row.addView(tv1);

            TextView tv2 = new TextView(this);
            TableRow.LayoutParams params2 = new TableRow.LayoutParams(0, dipsToIntPixels(40));
            params2.weight = 1;
            tv2.setLayoutParams(params2);
            tv2.setGravity(Gravity.CENTER);
            tv2.setBackgroundColor(Color.WHITE);
            tv2.setText("SDK版本");
            tv2.setTextSize(15);
            row.addView(tv2);

            tl.addView(row);


            for (Map.Entry<String, String> entry : mAdVersions.entrySet()) {

                String key = entry.getKey();
                String value = entry.getValue();

                TableRow tb = new TableRow(this);
                tb.setBackgroundColor(Color.GRAY);
                tb.setPadding(1, 0, 1, 1);
                tb.setGravity(Gravity.CENTER_VERTICAL);

                TextView tv3 = new TextView(this);
                TableRow.LayoutParams params3 = new TableRow.LayoutParams(0, dipsToIntPixels(40));
                params3.weight = 1;
                params3.setMargins(0, 0, 1, 0);
                tv3.setLayoutParams(params3);
                tv3.setGravity(Gravity.CENTER);
                tv3.setBackgroundColor(Color.WHITE);
                tv3.setText(key);
                tv3.setTextSize(14);
                tb.addView(tv3);

                TextView tv4 = new TextView(this);
                TableRow.LayoutParams params4 = new TableRow.LayoutParams(0, dipsToIntPixels(40));
                params4.weight = 1;
                tv4.setLayoutParams(params4);
                tv4.setGravity(Gravity.CENTER);
                tv4.setBackgroundColor(Color.WHITE);
                tv4.setText(value);
                tv4.setTextSize(14);
                tb.addView(tv4);

                tl.addView(tb);
            }
        }
    }

    private void initChannelVersion() {
        mAdVersions.clear();
        for (int i = 0; i < mAdNames.length; i++) {
            String mAdName = mAdNames[i];
            switch (mAdName) {
                case "WindMill":
                    mAdVersions.put(mAdName, WindMillAd.sharedAds().getSdkVersion());
                    break;
                case "Sigmob":
                    try {
                        Class aClass = Class.forName("com.sigmob.windad.WindAds");
                        Method method = aClass.getMethod("getVersion");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "穿山甲":
                    try {
                        Class ttAdSdk = Class.forName("com.bytedance.sdk.openadsdk.TTAdSdk");
                        Method getAdManager = ttAdSdk.getMethod("getAdManager");
                        getAdManager.setAccessible(true);
                        Object ttAdManager = getAdManager.invoke(ttAdSdk);
                        Class<?> aClass = ttAdManager.getClass();
                        Method getSDKVersion = aClass.getMethod("getSDKVersion");
                        getSDKVersion.setAccessible(true);
                        String invoke = (String) getSDKVersion.invoke(ttAdManager);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "快手":
                    try {
                        Class aClass = Class.forName("com.kwad.sdk.api.KsAdSDK");
                        Method method = aClass.getMethod("getSDKVersion");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "优量汇":
                    try {
                        Class aClass = Class.forName("com.qq.e.comm.managers.status.SDKStatus");
                        Method method = aClass.getMethod("getIntegrationSDKVersion");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "百度":
                    try {
                        Class aClass = Class.forName("com.baidu.mobads.sdk.api.AdSettings");
                        Method method = aClass.getMethod("getSDKVersion");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "AdScope":
                    try {
                        Class aClass = Class.forName("com.beizi.fusion.BeiZis");
                        Method method = aClass.getMethod("getSdkVersion");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "Tap ADN":
                    try {
                        Class aClass = Class.forName("com.tapsdk.tapad.TapAdSdk");
                        Method method = aClass.getMethod("getVersion");
                        method.setAccessible(true);
                        Object invoke = method.invoke(aClass);
                        mAdVersions.put(mAdName, String.valueOf(invoke));
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "趣盟":
                    try {
                        Class aClass = Class.forName("com.qumeng.advlib.api.AiClkAdManager");
                        Method method = aClass.getMethod("getSdkVersion");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
//                case "HUAWEI":
//                    break;
                case "荣耀":
                    try {
                        Class aClass = Class.forName("com.hihonor.adsdk.base.BuildConfig");
                        Field field = aClass.getField("SDK_VERSION");
                        field.setAccessible(true);
                        String value = (String) field.get(null);
                        mAdVersions.put(mAdName, value);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "美数":
                    try {
                        Class aClass = Class.forName("com.meishu.sdk.core.AdSdk");
                        Method method = aClass.getMethod("getVersionName");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "章鱼":
                    try {
                        Class aClass = Class.forName("com.octopus.ad.Octopus");
                        Method method = aClass.getMethod("getSdkVersion");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "聚推":
                    try {
                        Class aClass = Class.forName("com.jutui.ads.core.JuTuiAdSdk");
                        Method method = aClass.getMethod("getVersionName");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "旺脉":
                    try {
                        Class aClass = Class.forName("com.wangmai.appsdkdex.WMAdSdk");
                        Method method = aClass.getMethod("getSdkVersion");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "泛为":
                    try {
                        Class<?> aClass = Class.forName("com.ptg.adsdk.lib.PtgSDKConfig");
                        Object configInstance = aClass.getDeclaredConstructor().newInstance();
                        Method method = aClass.getMethod("getSdkVersionName");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(configInstance);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "酷盈":
                    try {
                        Class<?> aClass = Class.forName("com.smartdigimkt.sdk.api.SDMSDK");
                        java.lang.reflect.Constructor<?> constructor = aClass.getDeclaredConstructor();
                        constructor.setAccessible(true);
                        Object sdmSdkInstance = constructor.newInstance();
                        Method getVersionMethod = aClass.getMethod("getSDKVersion");
                        getVersionMethod.setAccessible(true);
                        String invoke = (String) getVersionMethod.invoke(sdmSdkInstance);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "布鲁肯":
                    try {
                        Class aClass = Class.forName("com.adprof.sdk.AdprofSdk");
                        Method method = aClass.getMethod("getVersionName");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "vivo_adn":
                    try {
                        Class aClass = Class.forName("com.vivo.mobad.BuildConfig");
                        Field field = aClass.getField("VERSION_NAME");
                        field.setAccessible(true);
                        String value = (String) field.get(null);
                        mAdVersions.put(mAdName, value);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "oppo_adn":
                    try {
                        Class aClass = Class.forName("com.heytap.msp.mobad.api.MobAdManager");
                        Method getInstance = aClass.getMethod("getInstance");
                        getInstance.setAccessible(true);
                        Object manager = getInstance.invoke(aClass);
                        Method method = aClass.getMethod("getSdkVerName");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(manager);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "Billowlink":
                    try {
                        Class aClass = Class.forName("com.billow.sdk.BillowAdSdk");
                        Method method = aClass.getMethod("getSdkVersionName");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "华为lite":
                    try {
                        Class aClass = Class.forName("com.huawei.hms.ads.HwAds");
                        Method method = aClass.getMethod("getSDKVersion");
                        method.setAccessible(true);
                        String invoke = (String) method.invoke(aClass);
                        mAdVersions.put(mAdName, invoke);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
                case "领摩":
                    try {
                        Class aClass = Class.forName("com.adbid.sdk.AdbidSdk");
                        Field field = aClass.getField("VERSION");
                        field.setAccessible(true);
                        String value = (String) field.get(null);
                        mAdVersions.put(mAdName, value);
                    } catch (Exception e) {
                        mAdVersions.put(mAdName, "NoChannel");
                        e.printStackTrace();
                    }
                    break;
            }
        }
    }
}