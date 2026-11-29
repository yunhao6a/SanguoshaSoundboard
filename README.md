# 三国杀音效盒子（SanguoshaSoundboard）

简约风格的 Android 本地音频播放器：BGM 播放/暂停、**默认单曲循环**、音量调节，以及 8 个击杀播报按钮（一破～无双）。不含技能音效。所有音频来自 `res/raw`，Manifest 未声明 INTERNET 权限，运行时不访问网络或外部路径。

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
│           └── raw/                     # 占位音频（9 个 WAV）
└── tools/generate_placeholders.py       # 重新生成占位 WAV（仅标准库）
```

## 替换音频（重要）

`res/raw/` 中的 WAV 是**可播放的占位音源**（低音量提示音），不是游戏原声。按同名文件替换即可，无需改代码：

| 文件名 | 按钮文案 |
| --- | --- |
| `bgm_sanguosha.wav` | 背景音乐 |
| `sfx_wolong_yipo.wav` | 一破，卧龙出山 |
| `sfx_shuanglian_yizhan.wav` | 双连，一战成名 |
| `sfx_sanlian_jushi.wav` | 三连，举世皆惊 |
| `sfx_silian_wudi.wav` | 四连，天下无敌 |
| `sfx_wulian_miedi.wav` | 五连，诸天灭地 |
| `sfx_liulian_miedi.wav` | 六连，诸天灭地 |
| `sfx_qilian_miedi.wav` | 七连，诸天灭地 |
| `sfx_wushuang_qushou.wav` | 无双，万军取首 |

- Android 资源名只能包含小写字母、数字和下划线；保持文件名一致，扩展名可用 `.wav` / `.mp3` / `.ogg` / `.m4a`。
- 新增/改文案：编辑 `app/src/main/res/values/strings.xml` 的 `sfx_raw_names` 与 `sfx_labels` 两个数组（顺序一一对应），并放入同名音频。
- 版权说明：《三国杀》BGM 与击杀播报的权利归其权利人所有。本项目只包含原创占位音，请在取得合法授权后再替换为真实音频。

## 图标配置

来源：`D:\ai project\picture\yunhao6a,program.jpg`（1920×1920，已复制进项目）。

- Android 8.0（API 26）以上：`mipmap-anydpi-v26/ic_launcher.xml` 自适应图标，背景色 `#1F2329`，前景引用 `drawable/ic_launcher_foreground.xml`，图片缩到 66dp 安全区内避免被launcher裁剪。
- Android 8.0 以下：直接使用 `mipmap-nodpi/ic_launcher.jpg`。
- `AndroidManifest.xml` 已设置 `android:icon` 与 `android:roundIcon`。

## 默认行为

- BGM 首次安装即**单曲循环**（`Switch` 默认勾选、SharedPreferences 默认 `true`，点击开关可手动关闭）。
- 音量默认 70%，循环与音量设置会被保存，下次打开沿用。

## 错误处理

- 资源缺失：`getIdentifier()` 返回 0 时提示「资源缺失：xxx」，不崩溃。
- 加载/播放失败：MediaPlayer 返回 null、`OnErrorListener`、SoundPool 加载状态码与 `play()` 返回 0 均有提示。
- 重复点击：同一音效 300ms 内只响应一次；错误 Toast 在 500ms 内合并，防止刷屏。
- 生命周期：`onPause` 暂停 BGM，`onResume` 恢复，`onDestroy` 释放播放器；音量与循环状态保存在 SharedPreferences。

## 构建

使用 Android Studio（自带 JDK 17）打开项目目录即可同步并运行；Gradle 8.7 / AGP 8.6.1 / compileSdk 35。首次同步会由 Android Studio 自动补齐 Gradle Wrapper 的 `gradle-wrapper.jar`；若用命令行，先在装有 Gradle 8.7 的环境执行 `gradle wrapper` 再构建。

## 推送到 GitHub

仓库地址：`https://github.com/yunhao6a/SanguoshaSoundboard`（已存在）。
注意：`https://github.com/users/yunhao6a/projects/1` 是 **GitHub Projects 项目看板**，不是 Git 远端；先把代码推到上面的仓库，再在 GitHub 上把该仓库关联到项目看板。

```bash
cd "D:/ai project/SanguoshaSoundboard"

git init -b main
git add .
git commit -m "feat: initial Android soundboard with local audio placeholders"
git remote add origin https://github.com/yunhao6a/SanguoshaSoundboard.git
git branch -M main
git push -u origin main
```

若本地已初始化过，跳过 `git init`；若 `remote add` 提示已存在，改用：

```bash
git remote set-url origin https://github.com/yunhao6a/SanguoshaSoundboard.git
```

若远端已有提交（例如创建仓库时勾选了 README），先同步再推送，避免 non-fast-forward：

```bash
git pull origin main --allow-unrelated-histories
git push -u origin main
```

可选：用 GitHub CLI 把仓库关联到项目看板（需先 `gh auth login`）：

```bash
gh project link 1 --owner yunhao6a --repo yunhao6a/SanguoshaSoundboard
```

推送前可用 `git status` 检查待提交文件。当前本地已完成 `git init`、身份配置与首次提交（`d34c405`），`origin` 已指向上面的仓库，只差 `git push -u origin main`。提交身份可在仓库内用 `git config user.name/user.email` 修改；如需改已提交的作者，改完配置后执行 `git commit --amend --reset-author --no-edit`。
