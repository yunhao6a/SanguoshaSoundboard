# 三国杀音效盒子（SanguoshaSoundboard）

简约风格的 Android 本地音频播放器：4 首 BGM 可切换（经典/大厅/鏖战/七夕）、播放/暂停、单曲循环、音量调节，以及 12 段播报（一破～无双 + 癫狂屠戮等）。所有音频为用户提供的本地 MP3，打包在 `res/raw`，Manifest 未声明 INTERNET 权限，运行时不访问网络或外部路径。

## 下载安装

- 前往 [GitHub Releases](https://github.com/yunhao6a/SanguoshaSoundboard/releases) 下载 `SanguoshaSoundboard-v1.0.0.apk`。
- 手机设置中允许安装「未知来源」应用，然后打开 APK 安装即可；支持 Android 7.0（API 24）及以上。
- 当前 APK 为 debug 签名版本，方便直接安装体验；正式分发建议改用自有正式 keystore 签名。

## 目录结构

```
SanguoshaSoundboard/
├── settings.gradle                      # 仓库与插件源
├── build.gradle                         # AGP 8.6.1
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties  # Gradle 8.7
├── app/
│   ├── build.gradle                     # namespace / minSdk 24 / targetSdk 35
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml          # 应用图标、主题、无网络权限
│       ├── java/com/yunhao6a/sanguoshasoundboard/
│       │   ├── MainActivity.java        # UI、偏好保存、错误处理汇总
│       │   ├── BgmPlayer.java           # MediaPlayer：播放/暂停/循环/音量
│       │   └── SfxPlayer.java           # SoundPool：预加载、连点防抖、并发播放
│       └── res/
│           ├── layout/activity_main.xml # 单页布局，ScrollView + GridLayout
│           ├── values/                  # strings / arrays / colors / themes / integers
│           ├── values-sw600dp/integers.xml  # 平板每行 3 个按钮
│           ├── values-sw720dp/integers.xml  # 大屏每行 4 个按钮
│           ├── drawable/                # 卡片、按钮、自适应图标前景
│           ├── drawable-nodpi/ic_launcher_source.jpg  # 图标原图（1920×1920）
│           ├── mipmap-nodpi/ic_launcher.jpg           # 低版本系统启动图标
│           ├── mipmap-anydpi-v26/ic_launcher.xml      # Android 8+ 自适应图标
│           └── raw/                     # 16 个真实 MP3（4 BGM + 12 播报）
└── tools/generate_placeholders.py       # 占位 WAV 生成器（默认跳过已存在文件）
```

## 内置音频

`res/raw/` 中已内置用户提供的 16 个 MP3（来源：`三国杀Online V4.0.8.5音乐音效`）。按同名文件替换即可，无需改代码：

| 文件名 | 用途 / 按钮文案 |
| --- | --- |
| `bgm_sanguosha.mp3` | BGM · 经典（默认） |
| `bgm_dating.mp3` | BGM · 大厅 |
| `bgm_aohan.mp3` | BGM · 鏖战 |
| `bgm_qixi.mp3` | BGM · 七夕 |
| `sfx_wolong_yipo.mp3` | 一破，卧龙出山 |
| `sfx_shuanglian_yizhan.mp3` | 双连，一战成名 |
| `sfx_sanlian_jushi.mp3` | 三连，举世皆惊 |
| `sfx_silian_wudi.mp3` | 四连，天下无敌 |
| `sfx_wulian_zhutian.mp3` | 五连，诛天灭地 |
| `sfx_liulian_zhutian.mp3` | 六连，诛天灭地 |
| `sfx_qilian_zhutian.mp3` | 七连，诛天灭地 |
| `sfx_wushuang_qushou.mp3` | 无双，万军取首 |
| `sfx_diankuang_tulu.mp3` | 癫狂屠戮 |
| `sfx_fengkuang_shalu.mp3` | 疯狂杀戮 |
| `sfx_miaoshou_huichun.mp3` | 妙手回春 |
| `sfx_yishu_gaochao.mp3` | 医术高超 |

- Android 资源名只能包含小写字母、数字和下划线；保持文件名一致，扩展名可用 `.wav` / `.mp3` / `.ogg` / `.m4a`。
- 新增/改文案：编辑 `app/src/main/res/values/strings.xml` 的 `bgm_raw_names`、`bgm_labels`、`sfx_raw_names`、`sfx_labels` 四个数组（顺序一一对应）。
- 版权说明：《三国杀》BGM 与击杀播报的权利归其权利人所有。请仅在已获授权或个人学习范围内使用与分发。

## 图标配置

来源：`D:\ai project\picture\yunhao6a,program.jpg`（1920×1920，已复制进项目）。

- Android 8.0（API 26）以上：`mipmap-anydpi-v26/ic_launcher.xml` 自适应图标，背景色 `#1F2329`，前景引用 `drawable/ic_launcher_foreground.xml`，图片缩到 66dp 安全区内避免被launcher裁剪。
- Android 8.0 以下：直接使用 `mipmap-nodpi/ic_launcher.jpg`。
- `AndroidManifest.xml` 已设置 `android:icon` 与 `android:roundIcon`。

## 默认行为

- BGM 首次安装为「经典」，且默认**单曲循环**（`Switch` 默认勾选、SharedPreferences 默认 `true`，点击开关可手动关闭）。
- BGM 卡片提供「上一曲 / 下一曲」按钮，在 4 首曲目间循环切换；切歌前若在播放，新曲目会自动续播。
- 音量默认 70%；当前曲目、循环开关与音量都会保存，下次打开沿用。

## 错误处理

- 资源缺失：`getIdentifier()` 返回 0 时提示「资源缺失：xxx」，不崩溃。
- 加载/播放失败：MediaPlayer 返回 null、`OnErrorListener`、SoundPool 加载状态码与 `play()` 返回 0 均有提示。
- 重复点击：同一音效 300ms 内只响应一次；错误 Toast 在 500ms 内合并，防止刷屏。
- 生命周期：`onPause` 暂停 BGM，`onResume` 恢复，`onDestroy` 释放播放器；音量与循环状态保存在 SharedPreferences。

## 构建

- 环境要求：JDK 17、Gradle 8.7、Android SDK Platform 35 + Build-Tools 35.0.0（AGP 8.6.1）。
- 用 Android Studio 打开项目目录即可同步运行；首次同步会自动补齐 Gradle Wrapper 的 `gradle-wrapper.jar`。命令行可先执行 `gradle wrapper` 再 `./gradlew assembleDebug`。
- 产物路径：`app/build/outputs/apk/debug/app-debug.apk`。
- 国内网络建议使用镜像：Gradle 发行版可用腾讯云镜像，Maven 依赖可配置阿里云镜像仓库；本项目源码本身不写死任何镜像地址。

## 版本说明

- `v1.0.0`：内置 4 首 BGM + 12 段播报，支持 BGM 切换、单曲循环与音量调节。
