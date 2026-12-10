package com.windmill.android.demo;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.windmill.android.demo.manager.SdkInitManager;
import com.windmill.sdk.WindMillAd;


/**
 * Demo首页
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int REQUEST_CODE_PHONE_STATE = 1001;
    private static final int REQUEST_CODE_LOCATION = 1002;
    boolean doubleBackToExitPressedOnce = false;

    /**，
     * 防止用户重复点击启动按钮。
     */
    private boolean startCalled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 隐私设置
        findViewById(R.id.bt_privacy_setting).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, PrivacySettingActivity.class));
            }
        });

        // 隐私设备信息控制
        findViewById(R.id.bt_device_setting).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, DeviceSettingActivity.class));
            }
        });

        // 申请手机状态权限
        findViewById(R.id.bt_permission_phone).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestPhoneStatePermission();
            }
        });

        // 申请位置权限
        findViewById(R.id.bt_permission_location).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestLocationPermission();
            }
        });

        // SDK初始化
        findViewById(R.id.bt_sdk_init).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                initSdk();
            }
        });

        // SDK启动
        findViewById(R.id.bt_sdk_start).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startSdk();
            }
        });

        // 个人信息查询
        findViewById(R.id.bt_privacy_view).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WindMillAd.sharedAds().openPrivacyView(MainActivity.this);
            }
        });
    }

    /**
     * 第一步：初始化 SDK
     */
    private void initSdk() {
        WindMillAd ads = WindMillAd.sharedAds();

        if (ads.isStartSuccess()) {
            Toast.makeText(MainActivity.this, "SDK已启动，无需重复初始化", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ads.isConfigured()) {
            Toast.makeText(MainActivity.this, "SDK已初始化，请点击\"SDK启动\"", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SdkInitManager.initSDK(MainActivity.this);
        } catch (Exception e) {
            Log.e(TAG, "------SDK init exception------", e);
            Toast.makeText(MainActivity.this, "SDK初始化异常：" + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        if (ads.isConfigured()) {
            Log.d(TAG, "------onInitSuccess------");
            Toast.makeText(MainActivity.this, "SDK初始化成功，请点击\"SDK启动\"", Toast.LENGTH_SHORT).show();
        } else {
            Log.d(TAG, "------onInitFailed: isConfigured=false------");
            Toast.makeText(MainActivity.this, "SDK初始化失败，请检查appId配置", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * 第二步：启动 SDK
     */
    private void startSdk() {
        WindMillAd ads = WindMillAd.sharedAds();

        if (ads.isStartSuccess()) {
            Toast.makeText(MainActivity.this, "SDK已启动", Toast.LENGTH_SHORT).show();
            enterAdEntry();
            return;
        }
        if (!ads.isConfigured()) {
            Toast.makeText(MainActivity.this, "请先点击\"SDK初始化\"", Toast.LENGTH_SHORT).show();
            return;
        }
        if (startCalled) {
            Toast.makeText(MainActivity.this, "SDK正在启动中，请勿重复点击", Toast.LENGTH_SHORT).show();
            return;
        }

        startCalled = true;
        Toast.makeText(MainActivity.this, "SDK启动中...", Toast.LENGTH_SHORT).show();

        SdkInitManager.startSDK(new WindMillAd.WindMillAdStartListener() {
            @Override
            public void onStartSuccess() {
                Log.d(TAG, "------onStartSuccess------");
                Toast.makeText(MainActivity.this, "SDK启动成功", Toast.LENGTH_LONG).show();
                enterAdEntry();
            }

            @Override
            public void onStartFailed(int errorCode, String errorMsg) {
                Log.d(TAG, "------onStartFailed------" + errorCode + errorMsg);
                Toast.makeText(MainActivity.this, "SDK启动失败：" + errorMsg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void enterAdEntry() {
        startActivity(new Intent(MainActivity.this, AdEntryActivity.class));
    }

    @Override
    public void onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            super.onBackPressed();
            return;
        }

        this.doubleBackToExitPressedOnce = true;

        try {
            Toast.makeText(this, "再按一次退出应用", Toast.LENGTH_SHORT).show();
        } catch (Throwable e) {
            e.printStackTrace();
        }

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                doubleBackToExitPressedOnce = false;
            }
        }, 2000);
    }

    private void requestPhoneStatePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_PHONE_STATE},
                        REQUEST_CODE_PHONE_STATE);
            } else {
                Toast.makeText(this, "手机状态权限已授权", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "当前系统版本无需动态申请", Toast.LENGTH_SHORT).show();
        }
    }

    private void requestLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACCESS_COARSE_LOCATION},
                        REQUEST_CODE_LOCATION);
            } else {
                Toast.makeText(this, "位置权限已授权", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "当前系统版本无需动态申请", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length == 0) return;
        switch (requestCode) {
            case REQUEST_CODE_PHONE_STATE:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "手机状态权限已授权", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "手机状态权限被拒绝", Toast.LENGTH_SHORT).show();
                }
                break;
            case REQUEST_CODE_LOCATION:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "位置权限已授权", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "位置权限被拒绝", Toast.LENGTH_SHORT).show();
                }
                break;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}