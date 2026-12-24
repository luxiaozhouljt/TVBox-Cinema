# LumaPlay

一款免费、无广告、OLED 极简暗黑风的 Android 手机影视播放器（包名 `com.lumaplay.app`），基于开源项目 [kertou/TVBox-mobile](https://github.com/kertou/TVBox-mobile)（`v3.1.1`，Commit `423144c`）重构打造。采用 **Jetpack Compose + 原生稳定播控** 混合架构，完整兼容 TVBox 通用数据源、多格式直播源与离线缓存能力。

---

## 核心特性

- **OLED 暗黑影院视觉（LumaPlay Design System）**
  - 全局锁定 OLED 深黑画布（`#0A0A0B`）、双层暗面（`#141416` / `#1D1D20`）与高辨识度荧光柠檬黄（`#F1F667`）主强调色，冷启动零白屏、无壁纸动态取色串色。
  - Jetpack Compose（BOM `2024.06.00`）重做全部浏览与管理页面：全出血单焦点 Hero（顶部悬浮品牌标识、切源胶囊与磨砂分类条）、16:9 宽幅「继续观看」进度卡、标志性分体悬浮底栏（左侧主导航胶囊 + 右侧独立圆形搜索球）、`TOP RESULT` 置顶多源搜索卡、本机存储可视化容量条与彩色图标分组设置页。
- **核心浏览、多源聚合与全格式直播**
  - 支持分类浏览与多维筛选、跨站点按影片名自动归并多源的聚合搜索（带线程池限流与多源 OOM 保护）、详情可折叠简介、横向多线路胶囊、20 集自动分段选集、收藏、观看历史（跨订阅源历史防崩溃回退搜索）与离线缓存管理。
  - 直播源原生支持 **M3U / M3U8 / TXT / JSON**，并在「播放与系统设置」中提供 **「隐藏直播界面」** 开关，按需一键隐藏直播入口并自动收拢底部导航栏。
  - 首页切站点秒级原地重载，订阅管理切源即时生效，无需退出重启。
- **播放器与画面适配**
  - 双内核 ExoPlayer（硬解优先 + FFmpeg 软解回退）与 IJKPlayer，支持 HLS / DASH / MP4，提供多码率自适应清晰度切换、播放失败自动软解回退及明确的重试 / 换线 / 换核入口。
  - **无拉伸双画面模式**：全屏与设置项仅保留 **「正常适配」**（原比例完整显示）与 **「铺满全屏」**（等比裁剪铺满），全屏底栏支持一键切换；横竖屏自适应并适配刘海屏 / 挖孔屏 / 曲面屏（`SHORT_EDGES` + `WindowInsetsCompat.Type.displayCutout()` 安全区避让）。
  - 等宽 2/3/4 列全屏右侧选集抽屉、进度拖动、音量/亮度手势、长按倍速、锁屏、画中画（PiP）与 DLNA 投屏。
- **开箱可验证公开源 & 纯净无广告**
  - 内置公开授权、无贴片广告、直连可播的测试片库（Blender 开源电影、DASH-IF、Apple 官方 HLS、MDN CC0），真实分辨率与视频流一致；支持在 **「我的 → 订阅管理」** 导入个人外部 TVBox 订阅源（网络地址或本地配置文件）。
  - 移除开屏/贴片广告、第三方外部热搜联想请求、外链下载提示与无关弹窗。

---

## 内置源位置与维护

- 订阅入口：`app/src/main/assets/builtin/config.json`（默认 `assets://builtin/config.json`）
- 片库配置：`app/src/main/assets/builtin/catalog_main.json`、`catalog_test.json`
- 离线海报：`app/src/main/assets/builtin/posters/*.png`
- 本地解析：`app/src/main/java/com/github/tvbox/osc/api/BuiltinCatalogSpider.java`

> **片源范围说明**：内置源仅收录公开合法、无版权争议的开源影视与标准流媒体，用于开箱验证分类、筛选、搜索、多线路与清晰度切换；如需商业剧集或综艺资源，请在应用内自行导入外部订阅源。

---

## 从源码构建

### 环境要求
- **JDK 17**
- **Android SDK**：`compileSdk 36`、`build-tools 36.0.0 / 35.0.0`（最低支持 Android 7.0 `minSdk 24`，ABI：`arm64-v8a`）
- **Gradle**：项目内置 Gradle Wrapper `8.13`（AGP `8.13.2`，Kotlin `1.9.24`）

### 编译步骤
1. 在项目根目录创建 `local.properties` 配置本机 Android SDK 路径（可选配置 Release 签名）：
   ```properties
   sdk.dir=/path/to/android-sdk

   # 可选：Release 自签名配置（未配置时仍可直接编译 Debug 包）
   # signing.storeFile=/path/to/release.jks
   # signing.keyAlias=your_alias
   # signing.storePassword=your_store_password
   # signing.keyPassword=your_key_password
   ```
2. 执行编译：
   ```bash
   # Debug 包（无需额外签名配置）
   ./gradlew :app:assembleDebug

   # Release 包（需先在 local.properties 配置签名证书）
   ./gradlew :app:assembleRelease
   ```
3. 产物输出路径：`app/build/outputs/apk/`（Release 包文件名形如 `LumaPlay_v3.1.1_release_YYYYMMDD.apk`）

---

## 开源协议与版权声明

本项目基于上游仓库完整遵循 **GNU Affero General Public License v3.0 (AGPL-3.0)** 协议开源，完整协议见 [`LICENSE`](LICENSE)。

### 上游项目与第三方组件致谢
- [kertou/TVBox-mobile](https://github.com/kertou/TVBox-mobile)（AGPL-3.0）
- [XiaoRanLiu3119/TVBoxOS-Mobile](https://github.com/XiaoRanLiu3119/TVBoxOS-Mobile)
- [CatVodTVOfficial/TVBoxOSC](https://github.com/CatVodTVOfficial/TVBoxOSC)
- [q215613905/TVBoxOS](https://github.com/q215613905/TVBoxOS)
- [ExoPlayer](https://github.com/google/ExoPlayer)（Apache-2.0）
- [IJKPlayer](https://github.com/bilibili/ijkplayer)（LGPL-2.1+）
- 内置公开片源版权归各自创作者所有：Blender Foundation（CC-BY 3.0 / CC-BY 2.5）、DASH-IF、Apple Streaming Samples、MDN（CC0）。
