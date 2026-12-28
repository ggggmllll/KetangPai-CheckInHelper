# 课堂派签到助手 Android

使用 Kotlin + Jetpack Compose 开发的原生 Android 应用，直接调用课堂派 API，支持在一台手机上管理多个账号。

## 功能

- 账号池：添加账号、更新密码、启用或停用账号；优先同步本学期课程，课程列表默认折叠，展开后可逐门启用或停用。
- 切换学期：账号页「课程学期」可以选择课堂派返回的任一天学期，或保留「自动（按当前日期）」。课程挂在旧学年（例如 12 月还留在 2025-2026 第一学期）时手动切过去即可，选择只保存在本机、跨重启保留；切换后按所选学期重新同步各账号课程并保留每门课的启用状态。
- 考勤刷新：仅在前台轮询，有待签到时每 15 秒查询一次，没有待签到也没有接口错误时放慢到 60 秒一次；接口异常时保留受影响账号的上次结果并显示错误。课程列表每 3 小时或跨学期时自动重新同步，不必手动点同步。
- 刷新时机（省登录额度）：课堂派对同一账号 10 分钟内只给 5 次登录机会。因此切到后台再回到前台不再立即刷新，改密码、删账号也不再顺手全量刷新，只有真正退出应用后重新进入（冷启动或按返回键退出重进）才自动刷新一次；顶栏刷新、首页同步、签到后刷新这些手动或结果驱动的刷新照旧保留。
- 数字签到：自动获取数字码，也可手动输入。
- GPS 签到：使用手机当前位置、手动输入经纬度，或选择已保存地点。
- 自由选账号：签到不再要求账号事先绑定这门课程，任何启用的账号都能为任意考勤提交。数字与 GPS 签到可逐条勾选参与账号，默认选中原本就选了该课的账号；二维码签到默认使用全部启用账号。
- GPS 地点列表：命名保存地点，支持手动输入和采样手机当前位置，显示位置来源和精度。
- 二维码签到：相机扫描或粘贴链接，WeChat/OpenCV 与 ML Kit 并行识别，支持自动缩放、手动缩放、点击对焦、补光和扫码诊断。
- 扫码后自动签到：扫到二维码默认立刻提交给全部启用账号，结果用顶部提示告知；可在顶栏「设置」里关掉，关掉后只把链接填进待签到页，由你选账号手动提交。
- 本机记录：分别展示各账号的签到结果。
- 暗黑模式：内置浅色与深色两套配色，顶栏「设置」面板可在「跟随系统 / 浅色 / 深色」之间切换，选择只保存在本机；状态栏、导航栏与启动底色会随主题同步，深色下不会闪白屏。
- 界面：按 iOS HIG 组织——大标题 + 分组卡片（inset grouped）、行内 0.5dp 内缩分隔线、填充式输入框、底部 49dp 标签栏；正文 17sp、说明 13sp，替代了原先 11–12sp 的密集小字。
- 关于：设置面板底部显示应用图标、名称与版本号，并提供 GitHub 仓库、问题反馈与开源协议（MIT）三个外链。

账号、密码、登录 token 和地点加密保存在本机。首次添加账号需要联网。当前未实现后台持续监控，锁屏或切换到其他应用后不保证持续刷新。

课程同步先通过课堂派 `/courseApi/semesterList` 读取学期，再使用学年和学期参数查询 `/CourseApi/semesterCourseList`。默认选择当前日期对应的学期（8 月至次年 1 月为第一学期，2 至 7 月为第二学期），没有匹配项时采用接口返回的最近学期；账号卡片显示实际选择的学期。手动指定的学期优先，该账号没有这个学期时才回退到按日期选择。仅查询所选学期的考勤，同步保留同一课程原来的启用状态。

采样位置时，同时请求可用的系统融合、网络和 GPS 定位，不依赖 Google Play 服务。30 秒内、精度在 100 米以内的缓存可直接使用；其他情况最多给精度改善预留 2.5 秒，已有精度在 1 千米以内的近期位置就返回，仍无可用结果时最多等待 12 秒。不会使用超过 60 秒的位置，低精度结果会提示核对。系统定位关闭时直接提示；失败保留输入，手动编辑或选择保存地点会取消正在进行的采样。首次卫星定位的速度仍受室内环境、网络及系统定位服务影响。

## 开发与构建

使用 Android Studio 打开此目录，安装 JDK 17 和 Android SDK 36。最低支持 Android 8.0（API 26）。SDK 路径可通过 `ANDROID_HOME` 环境变量或根目录 `local.properties` 的 `sdk.dir` 配置。

Windows 构建：

```powershell
.\gradlew.bat :android-app:assembleDebug
.\gradlew.bat :android-app:assembleRelease
```

macOS / Linux 构建：

```sh
./gradlew :android-app:assembleDebug
./gradlew :android-app:assembleRelease
```

构建产物：

- Debug：`android-app/build/outputs/apk/debug/android-app-debug.apk`
- Release：配置本地签名后输出 `android-app/build/outputs/apk/release/android-app-release.apk`；未配置签名时输出同目录下的 `android-app-release-unsigned.apk`。Release 默认只包含 `arm64-v8a`，启用 R8 和 native 库压缩，当前约 15MB；适合 ARM64 真机。Debug 版本也只包含 `arm64-v8a`，模拟器或 32 位 ARM 设备不在此 APK 的支持范围内。

体积构成：解压后约 28MB 是扫码引擎的 native 库（`libopencv_java4.so` 23MB、`libbarhopper_v3.so` 4.8MB），压缩进 APK 后仍占一半以上；其余 dex、资源、模型合计约 7MB。图标已改用 WebP 自适应图标（1.16MB → 25KB），网络层用 JDK 自带的 `HttpURLConnection` 替代 OkHttp，不再引入额外依赖。

签名 Release 所需材料（`release.jks` 与 `keystore.properties`）已随仓库公开，本地与 GitHub Actions 均直接用这份密钥构建，因此任何人编译出的 Release 与官方发布签名完全一致（证书 SHA-1 `1cdd9d17…`），可以无缝覆盖安装升级。这也意味着签名私钥不具保密性，请勿依赖它来校验更新来源；如需校验 APK 完整性，请用 Release 页面给出的 SHA-256。

连接手机后安装 Debug 版本（保留已有数据）：

```powershell
adb install -r android-app/build/outputs/apk/debug/android-app-debug.apk
```

## 项目结构

```text
android-app/
  src/main/
    AndroidManifest.xml
    java/com/ketangpai/checkin/
      MainActivity.kt    # 应用入口、页面路由与轮询调度
      DeviceLocation.kt  # 多来源定位、缓存与精度选择
      LocationSampler.kt # 采样状态与取消
      QrScanner.kt       # CameraX 预览、对焦与诊断
      QrFrameAnalyzer.kt # ML Kit / WeChat 并行识别
      QrLuminance.kt     # 相机亮度平面读取
      WeChatQrDecoder.kt # OpenCV 模型与小码识别
      DirectApi.kt       # 课堂派 API、账号与本机数据存储
      CourseSemester.kt  # 学期选择与展示（自动 / 手动指定）
      Settings.kt        # 应用级设置：扫码即签到、手选学期
      Theme.kt           # iOS 语义配色、字号层级、主题模式与偏好存储
      ui/                # 各页面与对话框
        Ios.kt           # 设计系统：分组卡片、行、分隔线、按钮、输入框、弹窗
        IosTabBar.kt     # 底部标签栏与顶部工具栏
        HomeScreen.kt
        AccountsScreen.kt
        PendingScreen.kt
        PlacesScreen.kt
        HistoryScreen.kt
        Dialogs.kt
        SemesterSheet.kt # 课程学期选择面板
    res/                # Android 资源（mipmap 自适应图标，values/ 与 values-night/ 各一套窗口主题）
  build.gradle.kts
gradle/libs.versions.toml # 依赖与插件版本集中管理
.github/workflows/        # 打 tag 自动构建并发布 APK
gradle/wrapper/         # Gradle Wrapper
build.gradle.kts
settings.gradle.kts
gradle.properties
gradlew
gradlew.bat
```

## 自动发布

推送 `v*` 形式的 tag（例如 `v1.4.1`）会触发 `.github/workflows/android-release.yml`：
在 GitHub 的 Ubuntu 环境装好 JDK 21 与 SDK 36，使用仓库内公开的 `release.jks` 构建签名 Release APK，计算 SHA-256，
并上传到对应的 Release。手动触发（workflow_dispatch）只产出构建产物，不发布。

签名材料（`release.jks` + `keystore.properties`）已随仓库公开，无需在仓库 Secrets 中配置，CI 构建出的 APK 与本地签名一致。

> 同一个 `applicationId` 换签名后无法覆盖安装，请长期保管同一份 `.jks`（本仓库已内置）。


## 许可

保留原项目的 MIT 版权及许可声明，见 [LICENSE](LICENSE)。

扫码采用与 Ketangpai_Batch_Signer 相同的 WeChatQRCode 2.6.0 引擎及模型。相关许可及第三方声明位于 `android-app/src/main/assets/licenses/`，随 APK 一同打包。
