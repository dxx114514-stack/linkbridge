# LinkBridge 连桥 第三方组件声明

本文件列出 LinkBridge 各渠道发行版中包含或依赖的第三方组件、各自许可证以及获取对应源码的方式。

- 本项目自身代码依据 [MIT License](LICENSE) 授权，Copyright (c) 2026 dxx。
- 官方二进制安装包的使用另受 [最终用户许可协议（EULA）](EULA.md) 约束。
- 各组件的许可全文位于仓库与发行包内的 [`licenses/`](licenses/) 目录。

## 一、Windows 发行包

Windows 版 `linkbridge-gui.exe` **静态链接**了下列库，`linkbridge.exe` 与 `linkbridge-gui.exe` 均动态链接 MinGW-w64 运行时 DLL。

| 组件 | 版本 | 许可证 | 许可全文 | 使用方式 |
|---|---|---|---|---|
| wxWidgets | 3.2.6 | wxWindows Library Licence 3.1 | `licenses/wxWindows-Library-Licence-3.1.txt` | 静态链接进 `linkbridge-gui.exe` |
| libpng | 1.6.37 | libpng License | `licenses/libpng.txt` | 经 wxWidgets 静态链接 |
| libjpeg（IJG） | 9d | IJG License | `licenses/libjpeg-IJG.txt` | 经 wxWidgets 静态链接 |
| libtiff | 4.2.0 | libtiff License | `licenses/libtiff.txt` | 经 wxWidgets 静态链接 |
| zlib | 1.2.13.1-motley | zlib License | `licenses/zlib.txt` | 经 wxWidgets 静态链接 |
| Expat | 2.4.8 | MIT License | `licenses/expat.txt` | 经 wxWidgets 静态链接 |
| GCC 运行时（libgcc_s_seh-1.dll、libstdc++-6.dll） | 随构建工具链 | GPL-3.0 + GCC Runtime Library Exception 3.1 | `licenses/GPL-3.0.txt`、`licenses/GCC-Runtime-Library-Exception-3.1.txt` | 随包分发的动态库 |
| MinGW-w64 运行时（libwinpthread-1.dll） | 随构建工具链 | MinGW-w64 运行时许可（Zope Public License 2.1 / 公共领域 / MIT 混合） | 见 [MinGW-w64 Licensing](https://www.mingw-w64.org/licensing/) | 随包分发的动态库 |

说明：

- wxWidgets 的 wxWindows Library Licence 允许以自有条款分发基于该库的二进制目标代码；本发行包据此在 EULA 下分发 `linkbridge-gui.exe`，并在此声明所使用的库及其许可证。
- GCC 运行时库受 GCC Runtime Library Exception 3.1 约束，该例外允许将运行时库与独立程序一同分发，不要求该程序本身改用 GPL。
- 上述库的对应源码可分别从以下地址获取：wxWidgets <https://github.com/wxWidgets/wxWidgets/releases/tag/v3.2.6>、GCC <https://github.com/gcc-mirror/gcc>、MinGW-w64 <https://github.com/mingw-w64/mingw-w64>。如无法访问，可通过 [Issues](https://github.com/dxx114514-stack/linkbridge/issues) 索取。

## 二、Linux 发行包

Linux 版**不随包分发**任何第三方库，运行时依赖系统提供的库：

| 组件 | 版本 | 许可证 | 使用方式 |
|---|---|---|---|
| OpenSSL `libcrypto` | 发行版提供 | Apache-2.0 | `linkbridge` 动态链接 |
| wxWidgets GTK3（`libwx_gtk3u_*`） | 发行版提供（需 3.2） | wxWindows Library Licence 3.1 | `linkbridge-gui` 动态链接（可选） |
| glibc / libstdc++ | 发行版提供 | LGPL / GPL-3.0 + GCC Runtime Library Exception | 动态链接 |

## 三、Android 发行包（APK）

| 组件 | 许可证 | 许可全文 |
|---|---|---|
| AndroidX（core-ktx、activity-compose、lifecycle、work-runtime） | Apache-2.0 | `licenses/Apache-2.0.txt` |
| Jetpack Compose（runtime、ui、material3） | Apache-2.0 | `licenses/Apache-2.0.txt` |
| Kotlin 标准库、kotlinx-coroutines | Apache-2.0 | `licenses/Apache-2.0.txt` |
| Android NDK `libc++_shared.so` | Apache-2.0 with LLVM Exception | `licenses/Apache-2.0.txt` |

对应源码可从 [Maven Central](https://repo1.maven.org/maven2/)、[Google Maven](https://maven.google.com/)、<https://github.com/JetBrains/kotlin>、<https://github.com/Kotlin/kotlinx.coroutines> 获取。

## 四、其他

- 本项目未包含任何 GPL / AGPL 程序代码；GPL 组件仅以上述运行时库形式出现，且受 GCC Runtime Library Exception 保护。
- 若你是上述组件的版权人，认为本项目的分发方式不符合其许可证要求，请通过 [Issues](https://github.com/dxx114514-stack/linkbridge/issues) 联系，我们会及时处理。
