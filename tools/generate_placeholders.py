#!/usr/bin/env python3
"""生成可播放的占位 WAV（仅用于验证播放器逻辑，不含游戏原声）。

注意：项目现已内置真实音频。本脚本默认跳过已存在的同名文件，
避免误覆盖 res/raw 中的正式音频。仅依赖 Python 标准库。
"""

import math
import os
import struct
import wave

RAW_DIR = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                       "app", "src", "main", "res", "raw")

BGM = ("bgm_sanguosha", "bgm_dating", "bgm_aohan", "bgm_qixi")
SFX = (
    "sfx_wolong_yipo",
    "sfx_shuanglian_yizhan",
    "sfx_sanlian_jushi",
    "sfx_silian_wudi",
    "sfx_wulian_zhutian",
    "sfx_liulian_zhutian",
    "sfx_qilian_zhutian",
    "sfx_wushuang_qushou",
    "sfx_diankuang_tulu",
    "sfx_fengkuang_shalu",
    "sfx_miaoshou_huichun",
    "sfx_yishu_gaochao",
)


def write_wav(name, seconds, sample_rate, freq, amplitude):
    path = os.path.join(RAW_DIR, name + ".wav")
    if os.path.exists(path):
        print("skipped (already exists)", os.path.basename(path))
        return
    total = int(seconds * sample_rate)
    frames = bytearray()
    for i in range(total):
        t = i / sample_rate
        # 头尾各 40ms 淡入淡出，避免爆音。
        fade = min(1.0, t / 0.04, (seconds - t) / 0.04)
        sample = math.sin(2 * math.pi * freq * t) + 0.35 * math.sin(2 * math.pi * freq * 1.5 * t)
        value = int(max(-1.0, min(1.0, sample * amplitude * fade)) * 32767)
        frames.extend(struct.pack("<h", value))

    with wave.open(path, "wb") as out:
        out.setnchannels(1)
        out.setsampwidth(2)
        out.setframerate(sample_rate)
        out.writeframes(bytes(frames))
    print("generated", os.path.basename(path), len(frames) // 2, "samples")


def main():
    os.makedirs(RAW_DIR, exist_ok=True)
    for index, name in enumerate(BGM):
        write_wav(name, seconds=6.0, sample_rate=8000,
                  freq=180.0 + index * 40.0, amplitude=0.08)
    for index, name in enumerate(SFX):
        write_wav(name, seconds=0.55, sample_rate=11025,
                  freq=440.0 + index * 55.0, amplitude=0.22)


if __name__ == "__main__":
    main()
