# HealthPilot AI APP

一个基于 Android + Jetpack Compose 的智能健康管理应用，围绕 **饮食、运动、睡眠、主动干预** 四大模块，提供本地推理、闭环评估、数据记录与端云联调能力。

## 功能概览

- 四大健康模块：饮食 / 运动 / 睡眠 / 干预
- 模块闭环评估：目标、输入、分析、执行、记录、复盘 + 完成度百分比
- 饮食拍照入口：支持调用摄像头拍照预览
- 本地数据能力：Room 持久化记录
- 安全能力：审计日志、完整性校验
- 云端联调能力：健康检查、注册登录、数据同步、备份、知识图谱、多模态识别

## 技术栈

- Android SDK 35，minSdk 26
- Kotlin 2.0.0
- Jetpack Compose (Material 3)
- Room + KSP
- OkHttp
- Kotlin Coroutines
- TensorFlow Lite（依赖已集成）

## 项目结构

```text
HealthPilotAIAPP/
├── app/                    # Android 客户端
├── cloud/                  # 一套 Python 云端实现（FastAPI 风格）
├── healthpilot-backend/    # 另一套后端服务实现（含完整 README）
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

## 快速开始（Android 客户端）

### 1) 环境要求

- Android Studio（建议最新稳定版）
- JDK 11
- Android SDK / Build Tools（按 IDE 提示安装）

### 2) 拉取并打开项目

```bash
git clone <your-repo-url>
cd HealthPilotAIAPP
```

用 Android Studio 打开项目根目录 `HealthPilotAIAPP`。

### 3) 构建与测试

```bash
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew :app:testDebugUnitTest
```

Windows PowerShell 可使用：

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:testDebugUnitTest
```

### 4) 运行 App

- 连接真机或启动模拟器
- 在 Android Studio 选择 `app` 运行

## 端云联调说明

App 默认云端地址可在应用内调整（例如模拟器常用 `http://10.0.2.2:8000/api/v1`）。

如需本地启动后端，建议优先参考：

- `healthpilot-backend/README.md`

其内包含：

- 环境变量配置
- PostgreSQL / Neo4j 依赖
- 启动命令
- API 示例与联调流程

## 当前版本边界

- 已完成核心业务流程与 UI 交互闭环
- 适合演示、开发与联调
- 真机自动化用例（`connectedAndroidTest`）依赖已连接设备

## License

本项目默认未附带开源许可证；若你准备公开到 GitHub，建议补充 `LICENSE` 文件后再发布。

