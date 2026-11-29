package com.yunhao6a.sanguoshasoundboard;

import android.content.Context;
import android.media.MediaPlayer;

/**
 * 背景音乐播放器：单一 MediaPlayer 实例，支持播放/暂停、循环与音量。
 * 所有资源按 raw 名称动态解析，资源缺失时回调错误而不是直接崩溃。
 */
final class BgmPlayer {

    interface ErrorListener {
        void onError(String message);
    }

    private final Context context;
    private final ErrorListener errorListener;
    private MediaPlayer player;
    private String rawName;
    private boolean looping = true;
    private float volume = 0.7f;

    BgmPlayer(Context context, ErrorListener errorListener) {
        this.context = context.getApplicationContext();
        this.errorListener = errorListener;
    }

    /** 按 res/raw 中的文件名（不含扩展名）加载，例如 bgm_sanguosha。 */
    void load(String name) {
        this.rawName = name;
        releasePlayer();

        int resId = context.getResources().getIdentifier(name, "raw", context.getPackageName());
        if (resId == 0) {
            errorListener.onError("BGM 资源缺失：" + name);
            return;
        }

        try {
            // create() 内部完成 setDataSource + prepare；失败时返回 null。
            player = MediaPlayer.create(context, resId);
            if (player == null) {
                errorListener.onError("BGM 加载失败：" + name);
                return;
            }
            player.setLooping(looping);
            player.setVolume(volume, volume);
            player.setOnErrorListener((mp, what, extra) -> {
                errorListener.onError("BGM 播放失败（" + what + "/" + extra + "）");
                releasePlayer();
                return true;
            });
        } catch (RuntimeException e) {
            errorListener.onError("BGM 初始化失败：" + e.getMessage());
            releasePlayer();
        }
    }

    boolean isPlaying() {
        return player != null && player.isPlaying();
    }

    void toggle() {
        if (isPlaying()) {
            pause();
        } else {
            start();
        }
    }

    void start() {
        if (player == null) {
            // 例如上次播放出错后重试：只尝试重新加载一次已有名称。
            if (rawName != null) {
                load(rawName);
            }
            if (player == null) {
                return;
            }
        }
        try {
            if (!player.isPlaying()) {
                player.start();
            }
        } catch (IllegalStateException e) {
            errorListener.onError("BGM 播放失败：播放器状态异常");
        }
    }

    void pause() {
        if (player == null) {
            return;
        }
        try {
            if (player.isPlaying()) {
                player.pause();
            }
        } catch (IllegalStateException ignored) {
            // 已释放的播放器无需再暂停。
        }
    }

    void setLooping(boolean enabled) {
        looping = enabled;
        if (player == null) {
            return;
        }
        try {
            player.setLooping(enabled);
        } catch (IllegalStateException ignored) {
            // 状态异常时保留设置，下次加载时生效。
        }
    }

    void setVolume(float value) {
        volume = Math.max(0f, Math.min(1f, value));
        if (player == null) {
            return;
        }
        try {
            player.setVolume(volume, volume);
        } catch (IllegalStateException ignored) {
            // 状态异常时保留设置，下次加载时生效。
        }
    }

    void release() {
        releasePlayer();
    }

    private void releasePlayer() {
        if (player == null) {
            return;
        }
        try {
            player.reset();
        } catch (IllegalStateException ignored) {
            // 忽略已处于空闲状态的播放器。
        }
        player.release();
        player = null;
    }
}
