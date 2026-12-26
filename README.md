<div align="center">

<img src="assets/icon.png" width="96" alt="行测复盘图标">

# 行测复盘

**把每一次模考都变成可复用的经验**

记录成绩 · 诊断短板 · 追踪趋势，支持 AI 一键识别成绩单截图

<br/>

<a href="https://github.com/xiao-jie520/xingce-helper/releases/latest"><img src="https://img.shields.io/github/v/release/xiao-jie520/xingce-helper?style=flat-square&label=%E4%B8%8B%E8%BD%BD&color=2f80ed" alt="release"></a>
<img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="android">
<img src="https://img.shields.io/badge/Kotlin-2.5-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="kotlin">
<img src="https://img.shields.io/badge/Jetpack%20Compose-1.13-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="compose">
<img src="https://img.shields.io/badge/miuix-HyperOS-FF6900?style=flat-square" alt="miuix">
<a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square" alt="license"></a>

</div>

---

## 三步用起来

1. **选模板** —— 国考新大纲、省考联考、事业单位职测、旧大纲真题，题量已按真题预填
2. **填数字** —— 每个板块填对/错题数（可一键切换口径），实时看到预计正确率
3. **看报告** —— 自动出评级、板块拆解、较上次 / 较平均对比、趋势与诊断

有历史数据后，还能回答这些问题：*我最近在进步吗？哪块一直在拖后腿？*

---

## 功能

### 📊 成绩分析

| 能力 | 说明 |
| --- | --- |
| **概览页** | 近五次加权平均正确率、场均答对、各模块平均、历史趋势 |
| **成绩报告** | 评级、板块拆解、**较上次 / 较平均双列对比**、诊断建议，可分享为纯文本 |
| **综合分析** | 按时间范围（全部 / 近 7·30·90 天 / 自定义）统计各模块加权平均、场次、波动 |
| **历史管理** | 按月归档、按类别筛选、查看 / 编辑 / 删除 |

### 🤖 AI 识别截图

把其他 App 的成绩单截图直接丢进来，自动填好录入页：

```
选截图  ──►  AI 识别  ──►  预填录入页  ──►  核对保存
```

- 识别各模块**题数、答对数、用时**，以及试卷名称与日期
- 智能匹配试卷模板（匹配不上自动转自定义模板）
- 支持任意 OpenAI 兼容视觉模型，内置 **DeepSeek / 智谱 GLM / MiMo / OpenAI / Kimi / 通义千问 / SiliconFlow** 预设，点选即填好接口地址
- 模型 ID 可从接口拉取，也可手动添加自定义
- API Key 只存本机，截图只发给你自己配置的接口

> 需要支持图片输入的模型，如 `deepseek-flash`、`glm-4.6v`、`mimo-v2.6-pro`、`gpt-4o`、`qwen-vl-max`。

### 🎨 界面

基于 [miuix](https://github.com/compose-miuix-ui/miuix)（HyperOS 设计语言）：底部 **悬浮玻璃导航栏**（`GlassNavigationBar`，背景真模糊）、连续圆角按钮、系统风格弹窗与菜单。

- 版式遵循 **浅灰页面底 + 纯白卡片** 的层次规范，深色模式自动切换纯黑底
- 底部导航栏支持 **界面自定义**：模糊强度、不透明度、圆角均可调，实时生效并保存

---

## 题型模板

按 2025 年起的新大纲（新增「政治理论」20 题，常识降至 15、言语降至 30、判断降至 35）：

| 试卷类型 | 政治理论 | 常识判断 | 言语理解 | 数量关系 | 判断推理 | 资料分析 | 合计 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| 国考 · 行政执法 / 地市级 | 20 | 15 | 30 | 10 | 35 | 20 | **130** |
| 国考 · 副省级 | 20 | 15 | 30 | 15 | 35 | 20 | **135** |
| 省考 · 联考通用 | 20 | 15 | 30 | 15 | 35 | 20 | **135** |
| 事业单位 · 职测 A | — | 20 | 20 | 10 | 35 | 15 | **100** |
| 国考 · 2024 前旧卷 | — | 20 | 40 | 10 | 40 | 20 | **130** |

各省联考题量略有差异，录入页可直接改每个板块的题量。

---

## 统计口径

- **加权正确率** —— 总答对 ÷ 总题量，不受题量少的场次干扰
- **场均答对** —— 该模块总答对 ÷ 作答场次
- **较上次 / 较平均** —— 与上一次、与之前所有记录平均值的差值，单位为百分点

---

## 构建

需要 **JDK 17** 与 Android SDK（Platform 37、Build-Tools 37）。

```bash
./gradlew assembleDebug     # 调试包
./gradlew assembleRelease   # R8 优化包
```

<details>
<summary>构建注意事项</summary>

- 项目路径含中文时 AGP 会拒绝构建，已在 `gradle.properties` 中通过 `android.overridePathCheck=true` 关闭该检查
- AGP 9 默认内置 Kotlin，需移除 `org.jetbrains.kotlin.android` 插件（只保留 `kotlin.plugin.compose`）
- `miuix-blur` 声明 `minSdk 33`，低于 33 时需在 Manifest 里加 `tools:overrideLibrary="top.yukonga.miuix.kmp.blur"`（玻璃效果在 Android 13 以下自动降级为不透明填充）

</details>

---

## 技术栈

| 项目 | 版本 |
| :--- | :--- |
| Kotlin | 2.5.0 |
| Jetpack Compose | BOM 2026.11.01（1.13.0） |
| miuix | 0.9.5-rc06（含 miuix-glass） |
| Android Gradle Plugin | 9.5.3 |
| Gradle | 9.9.4 |
| compileSdk / minSdk | 37 / 26 |

成绩记录用 `org.json` 序列化到应用私有目录，写入采用「临时文件 + 重命名」保证原子性；界面组件全部来自 miuix，不额外引入第三方 UI 库。

---

## 许可

[MIT](LICENSE) © 我不是冰墩墩
