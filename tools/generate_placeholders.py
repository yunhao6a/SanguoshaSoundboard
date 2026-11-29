#!/usr/bin/env python3
"""生成可播放的占位 WAV（仅用于验证播放器逻辑，不含任何游戏原声）。

用法：python tools/generate_placeholders.py
只依赖 Python 标准库；生成物写入 app/src/main/res/raw/。
"""

import math
import os
import struct
import wave

RAW_DIR = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                       "app", "src", "main", "res", "raw")

BGM = ("bgm_sanguosha",)
# 8 段击杀播报，顺序需与 values/strings.xml 的 sfx_labels 一致。
SFX = (
    "sfx_wolong_yipo",
    "sfx_shuanglian_yizhan",
    "sfx_sanlian_jushi",
    "sfx_silian_wudi",
    "sfx_wulian_miedi",
    "sfx_liulian_miedi",
    "sfx_qilian_miedi",
    "sfx_wushuang_qushou",
)


def write_wav(name, seconds, sample_rate, freq, amplitude):
    total = int(seconds * sample_rate)
    frames = bytearray()
    for i in range(total):
        t = i / sample_rate
        # 头尾各 40ms 淡入淡出，避免爆音。
        fade = min(1.0, t / 0.04, (seconds - t) / 0.04)
        sample = math.sin(2 * math.pi * freq * t) + 0.35 * math.sin(2 * math.pi * freq * 1.5 * t)
        value = int(max(-1.0, min(1.0, sample * amplitude * fade)) * 32767)
        frames.extend(struct.pack("<h", value))

    path = os.path.join(RAW_DIR, name + ".wav")
    with wave.open(path, "wb") as out:
        out.setnchannels(1)
        out.setsampwidth(2)
        out.setframerate(sample_rate)
        out.writeframes(bytes(frames))
    print("generated", os.path.basename(path), len(frames) // 2, "samples")


def main():
    os.makedirs(RAW_DIR, exist_ok=True)
    write_wav(BGM[0], seconds=6.0, sample_rate=8000, freq=220.0, amplitude=0.08)
    for index, name in enumerate(SFX):
        write_wav(name, seconds=0.55, sample_rate=11025,
                  freq=440.0 + index * 55.0, amplitude=0.22)


if __name__ == "__main__":
    main()
