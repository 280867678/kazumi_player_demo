//package com.example.kazumi_player_demo;
//
//import io.flutter.embedding.android.FlutterActivity;
//import android.app.PendingIntent;
//import android.content.BroadcastReceiver;
//import android.content.Context;
//import android.content.Intent;
//import android.content.IntentFilter;
//import android.content.pm.PackageManager;
//import android.app.RemoteAction;
//import android.os.Build;
//import android.os.Bundle;
//import android.os.StatFs;
//import android.net.Uri;
//import android.app.PictureInPictureParams;
//import android.graphics.drawable.Icon;
//import android.util.Rational;
//import androidx.annotation.NonNull;
//import androidx.core.content.ContextCompat;
//import io.flutter.embedding.engine.FlutterEngine;
//import io.flutter.plugin.common.MethodChannel;
////import com.ryanheise.audioservice.AudioServiceActivity;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//public class MainActivity extends FlutterActivity {
//
//    // 通道常量
//    private static final String CHANNEL = "com.predidit.kazumi/intent";
//    private static final String STORAGE_CHANNEL = "com.predidit.kazumi/storage";
//    private static final String PIP_CHANNEL = "com.predidit.kazumi/pip";
//
//    private MethodChannel intentChannel;
//    private MethodChannel pipChannel;
//
//    // PIP 相关变量
//    private boolean pipIsPlaying = false;
//    private boolean pipDanmakuEnabled = false;
//    private boolean pipActionReceiverRegistered = false;
//    private boolean autoEnterPipOnHomeGesture = false;
//    private boolean pipInPlayerPage = false;
//    private int pipAspectWidth = 16;
//    private int pipAspectHeight = 9;
//
//    // PIP 广播动作
//    private static final String ACTION_PIP_PLAY_PAUSE = "com.predidit.kazumi.pip.PLAY_PAUSE";
//    private static final String ACTION_PIP_FORWARD = "com.predidit.kazumi.pip.FORWARD";
//    private static final String ACTION_PIP_TOGGLE_DANMAKU = "com.predidit.kazumi.pip.TOGGLE_DANMAKU";
//
//    // 广播接收器
//    private final BroadcastReceiver pipActionReceiver = new BroadcastReceiver() {
//        @Override
//        public void onReceive(Context context, Intent intent) {
//            String action = intent.getAction();
//            if (action == null) return;
//
//            switch (action) {
//                case ACTION_PIP_PLAY_PAUSE:
//                    notifyFlutterPipAction("play_pause");
//                    break;
//                case ACTION_PIP_FORWARD:
//                    notifyFlutterPipAction("forward");
//                    break;
//                case ACTION_PIP_TOGGLE_DANMAKU:
//                    notifyFlutterPipAction("toggle_danmaku");
//                    break;
//            }
//        }
//    };
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        registerPipActionReceiverIfNeeded();
//    }
//
//    @Override
//    protected void onDestroy() {
//        unregisterPipActionReceiverIfNeeded();
//        super.onDestroy();
//    }
//
//    @Override
//    public void configureFlutterEngine(@NonNull FlutterEngine flutterEngine) {
//        super.configureFlutterEngine(flutterEngine);
//
//        // 主通道
//        intentChannel = new MethodChannel(flutterEngine.getDartExecutor().getBinaryMessenger(), CHANNEL);
//        intentChannel.setMethodCallHandler((call, result) -> {
//            switch (call.method) {
//                case "openWithMime":
//                    String url = call.argument("url");
//                    String mimeType = call.argument("mimeType");
//                    if (url != null && mimeType != null) {
//                        openWithMime(url, mimeType);
//                        result.success(null);
//                    } else {
//                        result.error("INVALID_ARGUMENT", "URL and MIME type required", null);
//                    }
//                    break;
//                case "checkIfInMultiWindowMode":
//                    boolean isInMultiWindow = checkIfInMultiWindowMode();
//                    result.success(isInMultiWindow);
//                    break;
//                case "getAndroidSdkVersion":
//                    int sdkVersion = getAndroidSdkVersion();
//                    result.success(sdkVersion);
//                    break;
//                default:
//                    result.notImplemented();
//                    break;
//            }
//        });
//
//        // 存储通道
//        new MethodChannel(flutterEngine.getDartExecutor().getBinaryMessenger(), STORAGE_CHANNEL)
//                .setMethodCallHandler((call, result) -> {
//                    if (call.method.equals("getAvailableStorage")) {
//                        String path = call.argument("path");
//                        if (path == null) path = getFilesDir().getAbsolutePath();
//                        long availableBytes = getAvailableStorage(path);
//                        result.success(availableBytes);
//                    } else {
//                        result.notImplemented();
//                    }
//                });
//
//        // PIP 通道
//        pipChannel = new MethodChannel(flutterEngine.getDartExecutor().getBinaryMessenger(), PIP_CHANNEL);
//        pipChannel.setMethodCallHandler((call, result) -> {
//            switch (call.method) {
//                case "isPictureInPictureSupported":
//                    result.success(isPictureInPictureSupported());
//                    break;
//                case "enterPictureInPictureMode":
//                    Integer width = call.argument("width");
//                    Integer height = call.argument("height");
//                    if (width != null) pipAspectWidth = width;
//                    if (height != null) pipAspectHeight = height;
//                    boolean entered = enterPictureInPicture();
//                    result.success(entered);
//                    break;
//                case "updatePictureInPictureActions":
//                    Boolean playing = call.argument("playing");
//                    Boolean danmakuEnabled = call.argument("danmakuEnabled");
//                    Integer w = call.argument("width");
//                    Integer h = call.argument("height");
//                    if (playing != null) pipIsPlaying = playing;
//                    if (danmakuEnabled != null) pipDanmakuEnabled = danmakuEnabled;
//                    if (w != null) pipAspectWidth = w;
//                    if (h != null) pipAspectHeight = h;
//                    updatePictureInPictureActions(pipIsPlaying, pipDanmakuEnabled);
//                    result.success(true);
//                    break;
//                case "setAndroidAutoEnterPIPEnabled":
//                    Boolean enabled = call.argument("enabled");
//                    autoEnterPipOnHomeGesture = enabled != null && enabled;
//                    refreshPictureInPictureParamsIfNeeded();
//                    result.success(true);
//                    break;
//                case "setAndroidPIPInPlayerPage":
//                    Boolean inPlayerPage = call.argument("inPlayerPage");
//                    pipInPlayerPage = inPlayerPage != null && inPlayerPage;
//                    refreshPictureInPictureParamsIfNeeded();
//                    result.success(true);
//                    break;
//                default:
//                    result.notImplemented();
//                    break;
//            }
//        });
//    }
//
//    // 打开文件/链接
//    private void openWithMime(String url, String mimeType) {
//        Intent intent = new Intent();
//        intent.setAction(Intent.ACTION_VIEW);
//        intent.setDataAndType(Uri.parse(url), mimeType);
//        startActivity(intent);
//    }
//
//    // 检查多窗口模式
//    private boolean checkIfInMultiWindowMode() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//            return this.isInMultiWindowMode();
//        } else {
//            return false;
//        }
//    }
//
//    // 获取 Android SDK 版本
//    private int getAndroidSdkVersion() {
//        return Build.VERSION.SDK_INT;
//    }
//
//    // PIP 是否支持
//    private boolean isPictureInPictureSupported() {
//        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
//            return false;
//        }
//        return getPackageManager().hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE);
//    }
//
//    // 进入 PIP 模式
//    private boolean enterPictureInPicture() {
//        if (!isPictureInPictureSupported()) {
//            return false;
//        }
//        if (isInPictureInPictureMode()) {
//            return true;
//        }
//        return enterPictureInPictureMode(buildPictureInPictureParams());
//    }
//
//    // 更新 PIP 动作
//    private void updatePictureInPictureActions(boolean playing, boolean danmakuEnabled) {
//        if (!isPictureInPictureSupported()) {
//            return;
//        }
//        pipIsPlaying = playing;
//        pipDanmakuEnabled = danmakuEnabled;
//        refreshPictureInPictureParamsIfNeeded();
//    }
//
//    // 构建 PIP 参数
//    private PictureInPictureParams buildPictureInPictureParams() {
//        List<RemoteAction> actions = buildPipActions();
//        PictureInPictureParams.Builder builder = new PictureInPictureParams.Builder()
//                .setAspectRatio(new Rational(pipAspectWidth, pipAspectHeight));
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//            builder.setAutoEnterEnabled(autoEnterPipOnHomeGesture && pipInPlayerPage);
//            builder.setSeamlessResizeEnabled(false);
//        }
//        if (!actions.isEmpty()) {
//            builder.setActions(actions);
//        }
//        return builder.build();
//    }
//
//    // 刷新 PIP 参数
//    private void refreshPictureInPictureParamsIfNeeded() {
//        if (!isPictureInPictureSupported()) {
//            return;
//        }
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            setPictureInPictureParams(buildPictureInPictureParams());
//        }
//    }
//
//    // 构建 PIP 动作按钮
//    private List<RemoteAction> buildPipActions() {
//        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
//            return new ArrayList<>();
//        }
//
//        List<RemoteAction> allActions = new ArrayList<>();
//        // 弹幕开关
//        allActions.add(createPipAction(
//                ACTION_PIP_TOGGLE_DANMAKU,
//                1003,
//                pipDanmakuEnabled ? R.drawable.ic_pip_danmaku_on : R.drawable.ic_pip_danmaku_off,
//                pipDanmakuEnabled ? "Danmaku On" : "Danmaku Off",
//                pipDanmakuEnabled ? "Turn off danmaku" : "Turn on danmaku",
//                true
//        ));
//        // 播放/暂停
//        allActions.add(createPipAction(
//                ACTION_PIP_PLAY_PAUSE,
//                1001,
//                pipIsPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play,
//                pipIsPlaying ? "Pause" : "Play",
//                pipIsPlaying ? "Pause playback" : "Play playback",
//                true
//        ));
//        // 快进
//        allActions.add(createPipAction(
//                ACTION_PIP_FORWARD,
//                1002,
//                R.drawable.ic_pip_forward_80,
//                "Forward",
//                "Forward by custom seconds",
//                true
//        ));
//
//        // 限制最大动作数量
//        int maxActions = getMaxNumPictureInPictureActions();
//        if (allActions.size() > maxActions) {
//            allActions = allActions.subList(0, maxActions);
//        }
//        return allActions;
//    }
//
//    // 创建 PIP 按钮
//    private RemoteAction createPipAction(String action, int requestCode, int iconRes, String title, String description, boolean enabled) {
//        Intent intent = new Intent(action).setPackage(getPackageName());
//        PendingIntent pendingIntent = PendingIntent.getBroadcast(
//                this,
//                requestCode,
//                intent,
//                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
//        );
//
//        RemoteAction remoteAction = new RemoteAction(
//                Icon.createWithResource(this, iconRes),
//                title,
//                description,
//                pendingIntent
//        );
//        remoteAction.setEnabled(enabled);
//        return remoteAction;
//    }
//
//    // 通知 Flutter PIP 动作
//    private void notifyFlutterPipAction(String action) {
//        if (pipChannel != null) {
//            Map<String, String> map = new HashMap<>();
//            map.put("action", action);
//            pipChannel.invokeMethod("onAction", map);
//        }
//    }
//
//    // 注册 PIP 广播
//    private void registerPipActionReceiverIfNeeded() {
//        if (pipActionReceiverRegistered || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
//            return;
//        }
//        IntentFilter filter = new IntentFilter();
//        filter.addAction(ACTION_PIP_PLAY_PAUSE);
//        filter.addAction(ACTION_PIP_FORWARD);
//        filter.addAction(ACTION_PIP_TOGGLE_DANMAKU);
//
//        ContextCompat.registerReceiver(
//                this,
//                pipActionReceiver,
//                filter,
//                ContextCompat.RECEIVER_NOT_EXPORTED
//        );
//        pipActionReceiverRegistered = true;
//    }
//
//    // 注销 PIP 广播
//    private void unregisterPipActionReceiverIfNeeded() {
//        if (!pipActionReceiverRegistered) {
//            return;
//        }
//        unregisterReceiver(pipActionReceiver);
//        pipActionReceiverRegistered = false;
//    }
//
//    // 获取可用存储
//    private long getAvailableStorage(String path) {
//        try {
//            StatFs stat = new StatFs(path);
//            return stat.getAvailableBlocksLong() * stat.getBlockSizeLong();
//        } catch (Exception e) {
//            return -1L;
//        }
//    }
//
//}
