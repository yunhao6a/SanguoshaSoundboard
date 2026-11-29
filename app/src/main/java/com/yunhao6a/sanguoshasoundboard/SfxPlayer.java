package com.yunhao6a.sanguoshasoundboard;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.SystemClock;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 击杀播报播放器：SoundPool 预加载所有播报，支持并发与快速连点。
 * 资源缺失、加载失败、播放失败与重复点击都有明确回调。
 */
final class SfxPlayer {

    interface ErrorListener {
        void onError(String message);
    }

    private static final long CLICK_DEBOUNCE_MS = 300;

    private final Context context;
    private final ErrorListener errorListener;
    private final SoundPool soundPool;
    private final Map<String, Integer> soundIds = new HashMap<>();
    private final Set<Integer> loadedIds = new HashSet<>();
    private final Set<Integer> pendingIds = new HashSet<>();
    private final Map<String, Long> lastClickAt = new HashMap<>();
    private float volume = 1f;

    SfxPlayer(Context context, ErrorListener errorListener) {
        this.context = context.getApplicationContext();
        this.errorListener = errorListener;

        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(attributes)
                .build();
        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            if (status == 0) {
                loadedIds.add(sampleId);
                // 加载期间被点击的音效，加载完成后补播一次。
                if (pendingIds.remove(sampleId)) {
                    playLoaded(sampleId);
                }
            } else {
                errorListener.onError("音效加载失败（状态码 " + status + "）");
            }
        });
    }

    /** 预加载 res/raw 中的音效，例如 sfx_wolong_yipo。 */
    void preload(String name) {
        int resId = context.getResources().getIdentifier(name, "raw", context.getPackageName());
        if (resId == 0) {
            errorListener.onError("音效资源缺失：" + name);
            return;
        }
        try {
            int sampleId = soundPool.load(context, resId, 1);
            if (sampleId <= 0) {
                errorListener.onError("音效加载失败：" + name);
                return;
            }
            soundIds.put(name, sampleId);
        } catch (RuntimeException e) {
            errorListener.onError("音效加载异常：" + name);
        }
    }

    void play(String name) {
        long now = SystemClock.elapsedRealtime();
        Long last = lastClickAt.get(name);
        if (last != null && now - last < CLICK_DEBOUNCE_MS) {
            errorListener.onError("重复点击已忽略，请稍后再试");
            return;
        }
        lastClickAt.put(name, now);

        Integer sampleId = soundIds.get(name);
        if (sampleId == null) {
            errorListener.onError("音效资源缺失：" + name);
            return;
        }
        if (!loadedIds.contains(sampleId)) {
            pendingIds.add(sampleId);
            errorListener.onError("音效加载中，请稍候");
            return;
        }
        playLoaded(sampleId);
    }

    private void playLoaded(int sampleId) {
        try {
            int streamId = soundPool.play(sampleId, volume, volume, 1, 0, 1f);
            if (streamId == 0) {
                errorListener.onError("音效播放失败，请重试");
            }
        } catch (RuntimeException e) {
            errorListener.onError("音效播放失败，请重试");
        }
    }

    void setVolume(float value) {
        volume = Math.max(0f, Math.min(1f, value));
    }

    void release() {
        pendingIds.clear();
        loadedIds.clear();
        soundIds.clear();
        soundPool.release();
    }
}
