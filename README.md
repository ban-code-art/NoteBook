# 📔 NoteApp - 优雅的笔记本应用

<div align="center">

![NoteApp Logo](https://img.shields.io/badge/NoteApp-v1.0.0-blue?style=for-the-badge&logo=android)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-purple?style=for-the-badge&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.5.0-green?style=for-the-badge&logo=android)](https://developer.android.com/jetpack/compose)
[![Material Design 3](https://img.shields.io/badge/Material%20Design%203-UI-orange?style=for-the-badge&logo=material-design)](https://m3.material.io)
[![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)](LICENSE)

**一款现代化的 Android 笔记应用，让你的笔记井然有序**

[📥 下载 APK](#下载) · [✨ 功能特性](#功能特性) · [📸 应用截图](#应用截图) · [🛠️ 技术栈](#技术栈) · [🚀 快速开始](#快速开始)

</div>

---

## 🎯 项目简介

NoteApp 是一款基于 Material Design 3 设计规范的现代笔记应用，采用 Jetpack Compose 全新 UI 框架开发。应用支持将笔记组织到不同的笔记本中，每个笔记本都有独特的封面颜色和图标，让笔记管理既高效又美观。

### 🌟 核心亮点

- 🎨 **视觉优雅**：10 种精选配色 × 6 款精美图标 = 60 种个性化封面组合
- 📚 **笔记本管理**：像整理实体笔记本一样组织你的数字笔记
- ⚡ **流畅体验**：Material Design 3 + Jetpack Compose 打造丝滑交互
- 🌙 **深色模式**：自动适配系统主题，保护你的眼睛
- 📱 **完全本地**：所有数据存储在本地，无需联网，隐私安全

---

## ✨ 功能特性

### 📔 笔记本功能

| 功能 | 说明 |
|------|------|
| 🎨 **封面定制** | 10 种配色（蓝、红、绿、橙、紫、青、粉、棕、灰蓝、珊瑚）|
| 🖼️ **图标选择** | 6 种图标风格（书本、笔记、日记、手册、收藏、便签）|
| 📝 **类型分类** | 支持普通笔记本和日记本两种类型 |
| 🔢 **笔记统计** | 实时显示每个笔记本的笔记数量 |
| ✏️ **快速编辑** | 长按笔记本卡片即可编辑或删除 |
| 🗑️ **级联删除** | 删除笔记本时自动清理内部所有笔记 |

### 📝 笔记功能

- **Markdown 支持**：标题、列表、粗体、斜体、代码块等
- **富文本编辑**：工具栏快捷插入格式
- **图片插入**：支持从相册选择图片
- **标签系统**：为笔记添加多个标签便于分类
- **置顶功能**：重要笔记一键置顶
- **全文搜索**：快速定位所需内容
- **自动保存**：实时保存，无需担心数据丢失
- **回收站**：误删笔记可从回收站恢复，30 天自动清理

### ✅ 待办功能

- **任务管理**：创建待办事项，跟踪完成状态
- **子任务**：大任务拆解为多个子任务
- **截止日期**：设置任务的 Deadline
- **重复任务**：每日、每周、每月重复
- **优先级**：低、中、高三级优先级

### ⚙️ 个性化设置

- **主题切换**：亮色/暗色模式自动/手动切换
- **主题颜色**：6 种主题配色可选
- **字体大小**：小、中、大三档字号
- **标签管理**：统一管理所有标签
- **数据管理**：回收站查看与清理

---

## 📸 应用截图

<div align="center">

### 笔记本列表

<img src="screenshots/notebook_list.jpg" width="250" alt="笔记本列表">

*网格布局展示所有笔记本，封面颜色和图标一目了然*

---

### 笔记本编辑

<img src="screenshots/notebook_edit.jpg" width="250" alt="编辑笔记本">

*选择你喜欢的颜色和图标，打造独一无二的笔记本*

---

### 笔记列表

<img src="screenshots/note_list.jpg" width="250" alt="笔记列表">

*清爽的笔记列表，支持置顶和时间分组*

---

### 笔记编辑

<img src="screenshots/note_edit.jpg" width="250" alt="编辑笔记">

*强大的 Markdown 编辑器，支持实时预览*

---

### 待办清单

<img src="screenshots/todo_list.jpg" width="250" alt="待办清单">

*高效管理任务，支持子任务和重复*

---

### 深色模式

<img src="screenshots/dark_mode.jpg" width="250" alt="深色模式">

*优雅的深色模式，夜间使用更舒适*

</div>

---

## 🛠️ 技术栈

### 架构与设计

- **架构模式**：MVVM (Model-View-ViewModel)
- **UI 框架**：Jetpack Compose (声明式 UI)
- **设计规范**：Material Design 3
- **编程语言**：Kotlin 100%

### 核心库

| 库 | 版本 | 用途 |
|----|------|------|
| Jetpack Compose | 1.5.0 | UI 构建 |
| Room | 2.5.2 | 本地数据库 |
| Navigation Compose | 2.7.0 | 导航管理 |
| ViewModel | 2.6.1 | 状态管理 |
| Coroutines | 1.7.3 | 异步处理 |
| Kotlin Flow | - | 响应式数据流 |
| Material Icons | - | 图标库 |
| DataStore | 1.0.0 | 偏好设置 |

### 数据库设计

- **ORM 框架**：Room Persistence Library
- **数据库版本**：v3
- **表结构**：
  - `notebooks`：笔记本表
  - `notes`：笔记表（外键关联笔记本）
  - `todos`：待办表
  - `tags`：标签表
- **迁移策略**：支持数据库版本迁移，自动创建默认笔记本

---

## 🚀 快速开始

### 📥 下载

**方式 1：直接下载 APK**

前往 [Releases](https://github.com/ban-code-art/NoteBook/releases) 页面下载最新版本的 APK 文件。

**方式 2：从源码构建**

```bash
# 克隆仓库
git clone https://github.com/ban-code-art/NoteBook.git
cd NoteBook

# 方式 A: 使用 Android Studio
# 1. 打开项目
# 2. Build > Build Bundle(s) / APK(s) > Build APK(s)

# 方式 B: 使用命令行（Windows）
build_apk.bat

# 方式 C: 使用命令行（Mac/Linux）
./gradlew assembleDebug
```

构建完成后，APK 文件位于：`app/build/outputs/apk/debug/app-debug.apk`

### 📋 环境要求

- **Android Studio**: Arctic Fox (2020.3.1) 或更高版本
- **JDK**: 11 或更高版本
- **Android SDK**: API 24 (Android 7.0) 或更高
- **Gradle**: 8.0+

### 🔧 开发环境配置

1. **克隆项目**
   ```bash
   git clone https://github.com/ban-code-art/NoteBook.git
   ```

2. **打开项目**
   - 使用 Android Studio 打开项目文件夹
   - 等待 Gradle 自动同步依赖

3. **运行项目**
   - 连接 Android 设备或启动模拟器
   - 点击运行按钮（绿色三角）

---

## 📁 项目结构

```
NoteApp/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/noteapp/
│   │   │   │   ├── data/              # 数据层
│   │   │   │   │   ├── db/            # 数据库（Room）
│   │   │   │   │   ├── entity/        # 数据实体
│   │   │   │   │   └── repository/    # 仓库模式
│   │   │   │   ├── ui/                # UI 层
│   │   │   │   │   ├── notebook/      # 笔记本模块
│   │   │   │   │   ├── note/          # 笔记模块
│   │   │   │   │   ├── todo/          # 待办模块
│   │   │   │   │   ├── settings/      # 设置模块
│   │   │   │   │   ├── navigation/    # 导航
│   │   │   │   │   └── theme/         # 主题
│   │   │   │   ├── util/              # 工具类
│   │   │   │   ├── NoteApp.kt         # Application
│   │   │   │   └── MainActivity.kt    # 主 Activity
│   │   │   ├── res/                   # 资源文件
│   │   │   └── AndroidManifest.xml
│   │   └── test/                      # 测试代码
│   ├── build.gradle.kts               # 模块构建配置
│   └── proguard-rules.pro             # 混淆规则
├── build.gradle.kts                   # 项目构建配置
├── settings.gradle.kts                # Gradle 设置
├── push_to_github.bat                 # Git 推送脚本
├── build_apk.bat                      # APK 构建脚本
└── README.md                          # 项目说明文档
```

---

## 🎨 设计理念

### 配色方案

NoteApp 提供 10 种精心挑选的封面配色：

| 颜色 | Hex | 适用场景 |
|------|-----|----------|
| 🔵 蓝色 | `#1A73E8` | 工作、技术笔记 |
| 🔴 红色 | `#E53935` | 重要、紧急事项 |
| 🟢 绿色 | `#43A047` | 生活、健康 |
| 🟠 橙色 | `#FB8C00` | 创意、灵感 |
| 🟣 紫色 | `#8E24AA` | 学习、阅读 |
| 🔵 青色 | `#00ACC1` | 旅行、记录 |
| 🩷 粉色 | `#D81B60` | 日记、心情 |
| 🟤 棕色 | `#6D4C41` | 资料、归档 |
| ⚫ 灰蓝 | `#546E7A` | 项目、规划 |
| 🟧 珊瑚 | `#FF7043` | 兴趣、爱好 |

### 图标设计

6 种图标风格，搭配不同场景：

- 📖 **书本**：适合学习笔记、读书笔记
- ✏️ **笔记**：通用笔记本
- 📔 **日记**：个人日记、心情记录
- 📚 **手册**：知识库、参考资料
- ⭐ **收藏**：精选内容、重要事项
- 📝 **便签**：临时记录、待整理

---

## 🔄 版本历史

### v1.0.0 (2024-06-06)

#### ✨ 新功能
- 📔 笔记本管理功能上线
- 🎨 10 种封面配色 + 6 种图标
- 📝 笔记本类型选择（笔记本/日记本）
- �� 笔记本内独立搜索
- 🗑️ 级联删除功能

#### 🔧 技术改进
- 数据库升级到 v3
- 添加 Notebook 实体和 TypeConverter
- 实现级联删除逻辑
- URL 编码支持中文笔记本名
- Repository 模式依赖注入优化

#### 📦 数据迁移
- 自动创建"默认笔记本"
- 已有笔记自动迁移到默认笔记本

---

## 🤝 贡献指南

欢迎为 NoteApp 贡献代码！

### 如何贡献

1. **Fork 本仓库**
2. **创建功能分支** (`git checkout -b feature/AmazingFeature`)
3. **提交更改** (`git commit -m 'Add some AmazingFeature'`)
4. **推送到分支** (`git push origin feature/AmazingFeature`)
5. **提交 Pull Request**

### 代码规范

- 遵循 [Kotlin 官方编码规范](https://kotlinlang.org/docs/coding-conventions.html)
- 使用有意义的变量和函数命名
- 添加必要的注释
- 保持代码简洁易读

### 问题反馈

遇到 Bug 或有功能建议？欢迎提交 [Issue](https://github.com/ban-code-art/NoteBook/issues)。

---

## 📄 开源协议

本项目基于 [MIT License](LICENSE) 开源。

```
MIT License

Copyright (c) 2024 NoteApp

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 👨‍💻 作者

**ban-code-art**

- GitHub: [@ban-code-art](https://github.com/ban-code-art)

---

## 🙏 致谢

- [Jetpack Compose](https://developer.android.com/jetpack/compose) - 现代 Android UI 工具包
- [Material Design 3](https://m3.material.io) - Google 设计规范
- [Room](https://developer.android.com/training/data-storage/room) - 数据库持久化库
- [Kotlin](https://kotlinlang.org) - 现代化编程语言

---

## 📧 联系方式

如有问题或建议，欢迎通过以下方式联系：

- 📧 Email: [你的邮箱]
- 💬 Issues: [提交 Issue](https://github.com/ban-code-art/NoteBook/issues)
- 🌐 Website: [你的网站]

---

<div align="center">

**⭐ 如果这个项目对你有帮助，请给一个 Star！⭐**

Made with ❤️ by ban-code-art

</div>
