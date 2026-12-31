# Frpc Android（极简 frpc 客户端）

一个只做一件事的安卓 App：跑 **frpc**，把本机端口穿透到你的 frps 服务器。

## 功能

- 填 6 个字段（服务器地址/端口/token/协议/本地端口/远程端口），点「启动」即可穿透
- 前台 Service + 常驻通知，后台保活
- 配置自动保存，下次打开还在
- 免 root

## 技术方案

- 打包官方 frpc 二进制（arm64，v0.61.1），运行时释放到应用私有目录，用 `ProcessBuilder` 调用
- 不依赖任何第三方 AAR，代码完全透明
- Kotlin + AndroidX，minSdk 24（Android 7.0+）

## 云端编译（推荐，无需本地环境）

1. 把这个目录推到你的 GitHub 仓库
2. 进入仓库的 **Actions** 标签页
3. 手动触发 **Build APK** 工作流（workflow_dispatch）
4. 等编译完成后，在 Actions 结果里下载 **frpc-release** 这个 artifact，解压得到 APK

> 编译时会自动下载 frpc 二进制并打包，无需你本地装 Android Studio 或 gradle。

## 本地编译（可选）

需要 Android Studio + JDK 17。导入工程后，先把 frpc 二进制放到
`app/src/main/assets/frpc_arm64`，然后构建即可。

## 使用

1. 安装 APK
2. 打开 App，填：
   - 服务器地址：你的 frps 服务器 IP 或域名
   - 服务器端口：7000
   - Token：你 frps 配置的 token（如 `EvercedarFrp`）
   - 协议：tcp 或 udp
   - 本地端口：手机本机要穿透的端口
   - 远程端口：暴露到服务器上的端口
3. 点「启动 frpc」
4. 别人访问 `服务器IP:远程端口` 就等于访问你手机的 `本地端口`

## 保活提示

- 首次启动会请求「通知」权限，请允许（前台服务需要）
- 在系统设置里给 App 开启「忽略电池优化」+「自启动」，避免息屏后被系统杀掉

## 文件结构

```
frpc-android/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/          (编译时自动放入 frpc 二进制)
│       ├── java/com/example/frpc/
│       │   ├── MainActivity.kt
│       │   ├── FrpcService.kt
│       │   └── ConfigStore.kt
│       └── res/
├── build.gradle
├── settings.gradle
└── .github/workflows/build.yml
```
