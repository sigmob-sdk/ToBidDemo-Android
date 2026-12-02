package com.windmill.android.demo.manager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdManager {

    // 广告类型常量
    public static final String AD_TYPE_REWARD = "激励";
    public static final String AD_TYPE_INTERSTITIAL = "插屏";
    public static final String AD_TYPE_NATIVE = "原生";
    public static final String AD_TYPE_BANNER = "横幅";
    public static final String AD_TYPE_SPLASH = "开屏";

    // 广告渠道列表
    public static final List<String> CHANNELS = new ArrayList<String>() {
        {
            add("SigMob");
        }
    };

    // 广告数据结构：渠道 -> 广告类型 -> 广告位列表
    private static final Map<String, Map<String, List<AdPlacement>>> adData = new HashMap<>();

    static {
        addSigMobAdPlacement();
    }

    private static void addSigMobAdPlacement() {
        // 激励广告
        List<AdPlacement> rewardAds = createAdPlacements(
                "SigMob_激励视频", "9387595158051935"
        );

        // 插屏广告
        List<AdPlacement> interstitialAds = createAdPlacements(
                "Sigmob_新插屏_半屏", "2176248928423385",
                "Sigmob_全屏视频", "4753286031006593"
        );

        // 开屏广告
        List<AdPlacement> splashAds = createAdPlacements(
                "Sigmob_开屏", "2009470615832232"
        );

        // 原生广告
        List<AdPlacement> nativeAds = createAdPlacements(
                "Sigmob-demo-信息流", "9224761251541712"
        );

        // 横幅广告
        List<AdPlacement> bannerAds = createAdPlacements(
                "sigmob_横幅", "2457912811137034"
        );

        // 添加SigMob渠道数据
        addChannelAdPlacement("SigMob", rewardAds, interstitialAds, splashAds, nativeAds, bannerAds);
    }


    /**
     * 根据渠道和广告类型获取广告位列表
     *
     * @param channel 渠道名称
     * @param adType  广告类型
     * @return 广告位列表
     */
    public static List<AdPlacement> getAdPlacements(String channel, String adType) {
        Map<String, List<AdPlacement>> channelAds = adData.get(channel);
        if (channelAds != null) {
            List<AdPlacement> placements = channelAds.get(adType);
            if (placements != null) {
                return placements;
            }
        }
        return new ArrayList<>();
    }

    /**
     * 根据渠道、广告类型和位置获取广告位
     *
     * @param channel  渠道名称
     * @param adType   广告类型
     * @param position 位置索引
     * @return 广告位对象
     */
    public static AdPlacement getAdPlacement(String channel, String adType, int position) {
        List<AdPlacement> placements = getAdPlacements(channel, adType);
        if (position >= 0 && position < placements.size()) {
            return placements.get(position);
        }
        return null;
    }

    /**
     * 添加渠道广告数据
     * @param channel 渠道名称
     * @param rewardAds 激励广告位列表
     * @param interstitialAds 插屏广告位列表
     * @param splashAds 开屏广告位列表
     * @param nativeAds 原生广告位列表
     * @param bannerAds 横幅广告位列表
     */
    private static void addChannelAdPlacement(String channel,
                                              List<AdPlacement> rewardAds,
                                              List<AdPlacement> interstitialAds,
                                              List<AdPlacement> splashAds,
                                              List<AdPlacement> nativeAds,
                                              List<AdPlacement> bannerAds) {
        Map<String, List<AdPlacement>> ads = new HashMap<>();

        if (rewardAds != null && !rewardAds.isEmpty()) {
            ads.put(AD_TYPE_REWARD, rewardAds);
        }

        if (interstitialAds != null && !interstitialAds.isEmpty()) {
            ads.put(AD_TYPE_INTERSTITIAL, interstitialAds);
        }

        if (splashAds != null && !splashAds.isEmpty()) {
            ads.put(AD_TYPE_SPLASH, splashAds);
        }

        if (nativeAds != null && !nativeAds.isEmpty()) {
            ads.put(AD_TYPE_NATIVE, nativeAds);
        }

        if (bannerAds != null && !bannerAds.isEmpty()) {
            ads.put(AD_TYPE_BANNER, bannerAds);
        }

        if (!ads.isEmpty()) {
            adData.put(channel, ads);
        }
    }

    /**
     * 创建广告位列表
     * @param placements 广告位数组，格式为 [name1, id1, name2, id2, ...]
     * @return 广告位列表
     */
    private static List<AdPlacement> createAdPlacements(String... placements) {
        List<AdPlacement> result = new ArrayList<>();
        if (placements != null && placements.length > 0) {
            for (int i = 0; i < placements.length; i += 2) {
                if (i + 1 < placements.length) {
                    result.add(new AdPlacement(placements[i], placements[i + 1]));
                }
            }
        }
        return result;
    }

    /**
     * 广告位类
     */
    public static class AdPlacement {
        private String name;
        private String id;

        public AdPlacement(String name, String id) {
            this.name = name;
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public String getId() {
            return id;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}