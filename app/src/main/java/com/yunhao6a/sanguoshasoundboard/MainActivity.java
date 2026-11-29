package com.yunhao6a.sanguoshasoundboard;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/** 单页音效盒：BGM 控制（含切换）+ 击杀播报按钮，全部使用本地资源。 */
public class MainActivity extends Activity {

    private static final String PREF_NAME = "soundboard_prefs";
    private static final String PREF_VOLUME = "volume_percent";
    private static final String PREF_LOOP = "loop_enabled";
    private static final String PREF_BGM_INDEX = "bgm_index";
    private static final long ERROR_TOAST_INTERVAL_MS = 500;

    private BgmPlayer bgmPlayer;
    private SfxPlayer sfxPlayer;
    private SharedPreferences prefs;

    private Button bgmButton;
    private Button btnBgmPrev;
    private Button btnBgmNext;
    private Switch loopSwitch;
    private SeekBar volumeSeek;
    private TextView volumeValue;
    private TextView bgmNameText;
    private TextView statusText;

    private String[] bgmRawNames;
    private String[] bgmLabels;
    private int bgmIndex = 0;

    private boolean resumeBgmAfterPause = false;
    private long lastErrorAt = 0;
    private String lastErrorMessage = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bgmButton = findViewById(R.id.btn_bgm_toggle);
        btnBgmPrev = findViewById(R.id.btn_bgm_prev);
        btnBgmNext = findViewById(R.id.btn_bgm_next);
        bgmNameText = findViewById(R.id.tv_bgm_name);
        loopSwitch = findViewById(R.id.switch_loop);
        volumeSeek = findViewById(R.id.seek_volume);
        volumeValue = findViewById(R.id.tv_volume_value);
        statusText = findViewById(R.id.tv_status);
        GridLayout sfxGrid = findViewById(R.id.grid_sfx);

        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        bgmPlayer = new BgmPlayer(this, this::showMessage);
        sfxPlayer = new SfxPlayer(this, this::showMessage);

        bgmRawNames = getResources().getStringArray(R.array.bgm_raw_names);
        bgmLabels = getResources().getStringArray(R.array.bgm_labels);
        int savedIndex = prefs.getInt(PREF_BGM_INDEX, 0);
        bgmIndex = Math.max(0, Math.min(savedIndex, bgmRawNames.length - 1));
        bgmNameText.setText(bgmLabels[bgmIndex]);

        int savedVolume = prefs.getInt(PREF_VOLUME, 70);
        boolean savedLoop = prefs.getBoolean(PREF_LOOP, true);
        volumeSeek.setProgress(savedVolume);
        loopSwitch.setChecked(savedLoop);
        bgmPlayer.setVolume(savedVolume / 100f);
        sfxPlayer.setVolume(savedVolume / 100f);
        bgmPlayer.setLooping(savedLoop);
        updateVolumeLabel(savedVolume);
        statusText.setText(R.string.status_ready);
        bgmPlayer.load(bgmRawNames[bgmIndex]);

        bgmButton.setOnClickListener(v -> {
            bgmPlayer.toggle();
            updateBgmUi();
        });

        btnBgmPrev.setOnClickListener(v -> switchBgm(-1));
        btnBgmNext.setOnClickListener(v -> switchBgm(1));

        loopSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            bgmPlayer.setLooping(isChecked);
            prefs.edit().putBoolean(PREF_LOOP, isChecked).apply();
            statusText.setText(isChecked ? "循环播放已开启" : "循环播放已关闭");
        });

        volumeSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float value = progress / 100f;
                bgmPlayer.setVolume(value);
                sfxPlayer.setVolume(value);
                updateVolumeLabel(progress);
                if (fromUser) {
                    prefs.edit().putInt(PREF_VOLUME, progress).apply();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // 无需处理。
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // 无需处理。
            }
        });

        String[] rawNames = getResources().getStringArray(R.array.sfx_raw_names);
        String[] labels = getResources().getStringArray(R.array.sfx_labels);
        int margin = Math.round(6 * getResources().getDisplayMetrics().density);

        for (int i = 0; i < rawNames.length; i++) {
            final String rawName = rawNames[i];
            sfxPlayer.preload(rawName);

            Button button = new Button(this);
            button.setText(i < labels.length ? labels[i] : rawName);
            button.setAllCaps(false);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            // API 中没有 columnWeight 字段，用带权重的列 spec 实现等宽按钮。
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(0, 0, margin, margin);
            button.setLayoutParams(params);
            button.setOnClickListener(v -> sfxPlayer.play(rawName));
            sfxGrid.addView(button);
        }

        updateBgmUi();
    }

    /** 循环切换 BGM；若切歌前正在播放，则新曲目自动续播。 */
    private void switchBgm(int step) {
        boolean wasPlaying = bgmPlayer.isPlaying();
        bgmIndex = (bgmIndex + step + bgmRawNames.length) % bgmRawNames.length;
        bgmPlayer.load(bgmRawNames[bgmIndex]);
        if (wasPlaying) {
            bgmPlayer.start();
        }
        bgmNameText.setText(bgmLabels[bgmIndex]);
        statusText.setText("已切换 BGM：" + bgmLabels[bgmIndex]);
        prefs.edit().putInt(PREF_BGM_INDEX, bgmIndex).apply();
        updateBgmUi();
    }

    @Override
    protected void onPause() {
        resumeBgmAfterPause = bgmPlayer.isPlaying();
        bgmPlayer.pause();
        updateBgmUi();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (resumeBgmAfterPause) {
            bgmPlayer.start();
            resumeBgmAfterPause = false;
            updateBgmUi();
        }
    }

    @Override
    protected void onDestroy() {
        bgmPlayer.release();
        sfxPlayer.release();
        super.onDestroy();
    }

    private void updateBgmUi() {
        bgmButton.setText(bgmPlayer.isPlaying() ? R.string.btn_bgm_pause : R.string.btn_bgm_play);
    }

    private void updateVolumeLabel(int progress) {
        volumeValue.setText(progress + "%");
    }

    /** 统一错误/状态提示：短时间内的重复提示合并，避免 Toast 刷屏。 */
    private void showMessage(String message) {
        long now = SystemClock.elapsedRealtime();
        if (message.equals(lastErrorMessage) && now - lastErrorAt < ERROR_TOAST_INTERVAL_MS) {
            return;
        }
        lastErrorAt = now;
        lastErrorMessage = message;
        statusText.setText(message);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
