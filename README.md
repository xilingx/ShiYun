# 拾韵（PoetryNiA）

一款完全免费、无广告、离线优先的中华古诗词 Android 阅读应用。  
界面设计致敬传统纸墨美学（宣纸底纹、朱砂印章、多套护眼纸色与古风竖排），工程架构严格遵循 Google 官方 **Now in Android (NiA)** 多模块规范，诗词数据源自开源项目 [chinese-poetry/chinese-poetry](https://github.com/chinese-poetry/chinese-poetry)。

---

## 核心特性

- **宣纸纸墨美学**：
  - Compose Canvas 程序化绘制细腻宣纸肌理与淡墨晕染，零大图内存负担。
  - 内置 **4 套阅读纸张主题**（`宣纸白`、`复古黄`、`青竹绿`、`墨韵夜`）与 **6 套中国传统主题配色**（`朱砂红`、`黛蓝青`、`竹影绿`、`琥珀金`、`绛梅紫`、`松烟墨`），首页与阅读页均可一键自由组合并全局实时生效。
  - 传统**朱砂方印章**点缀朝代与出处，支持字体风格切换与字号平滑缩放。
- **古诗词逐字注音（Ruby Pinyin）**：
  - 汉字正上方居中标注带声调拼音，标点符号自动过滤且基线对齐，自动换行不断字不断音。
  - 采用**古诗高频多音词最大正向匹配 + 8,892 字单字拼音表兜底**，准确处理如“重阳（chóng yáng）”、“单于（chán yú）”、“将进酒（qiāng jìn jiǔ）”等古诗读音。
  - 详情页顶部提供一键“注音 · 开/关”胶囊按钮，随时切换。
- **横排 / 古风竖排切换**：
  - 支持居中横排注音阅读，以及从右向左的传统古风竖排展示。
- **三大核心栏目 + 沉浸阅读器**：
  - **首页**：每日一诗沉浸式宣纸卡片（支持“换一首”随机赏读）+ 雅集文库分类流（唐诗三百首、宋词三百首、诗经、楚辞、全唐诗、全宋词）。
  - **搜索**：支持诗名、诗人、诗句全文防抖检索 + 朝代/体裁组合筛选 + 搜索历史管理 + 名家诗人/经典意象快捷标签。
  - **收藏**：本地 Room 独立库持久化珍藏诗词，支持按朝代快速过滤，与首页/搜索/详情页实时同步。
  - **详情页**：全屏宣纸阅读、逐字注音、纸墨样式弹窗、一键复制全文、附带诗人小传。
- **离线全朝代大满贯词库**：
  - 融合 `chinese-poetry/chinese-poetry` 与 `Werneror/Poetry`，内置 **792,301 首**去重简体古诗词（完整覆盖先秦、汉、魏晋南北朝、隋、唐、五代、宋、辽金、元、明、清）及 **13,236 位**诗人小传，离线拼音词典覆盖 **13,829 个汉字**。

---

## 模块架构（Now in Android 范式）

```text
PoetryNiA/
├── build-logic/convention/   # 8 个 Gradle Convention Plugins (application/library/feature/hilt/room/compose/jvm)
├── gradle/libs.versions.toml # 统一依赖版本目录 (Version Catalog)
├── scripts/                  # chinese-poetry 数据拉取与离线 SQLite / 拼音词典构建脚本
├── app/                      # 应用入口、Hilt 初始化、3 栏底部导航 (首页 / 搜索 / 收藏)
├── core/
│   ├── model/                # 纯 Kotlin 领域模型 (Poem, Author, ReadingPreferences, PinyinChar)
│   ├── database/             # Room 双库设计：只读预置词库 poetry.db + 独立用户库 (收藏/搜索历史)
│   ├── datastore/            # Preferences DataStore 持久化阅读样式偏好
│   ├── data/                 # Offline-First Repository 接口与实现
│   ├── domain/               # PinyinAnnotator 离线古诗词注音引擎与单元测试
│   ├── designsystem/         # PoetryTheme、宣纸背景 Canvas、朱砂印章、极简底栏
│   └── ui/                   # RubyPoemText 逐字注音、VerticalPoemCard 竖排、列表卡片、设置面板
└── feature/
    ├── home/                 # 首页栏目
    ├── search/               # 搜索栏目
    ├── bookmarks/            # 收藏栏目
    └── detail/               # 诗词详情与注音阅读器
```

---

## 技术栈

- **UI**：Jetpack Compose + Material 3 + Edge-to-Edge
- **架构**：Now in Android 多模块 + MVVM + 单向数据流（UDF / `StateFlow`）
- **依赖注入**：Hilt + KSP
- **持久化**：Room（预置资产数据库 `createFromAsset` + 独立用户库）+ Jetpack DataStore
- **导航**：Navigation Compose（Type-safe 路由封装与状态保存）
- **构建**：Kotlin 2.0.21 + AGP 8.7.3 + Gradle 8.9 + Version Catalog + `build-logic`

---

## 快速构建与运行

### 环境要求
- Android Studio Ladybug 或更新版本（内置 JDK 17 / JDK 21）
- Android SDK `compileSdk 35` / `minSdk 24`

### 编译与安装
```bash
# 1. 编译 Debug APK
./gradlew :app:assembleDebug

# 2. 安装到已连接的 Android 设备或模拟器
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 生成离线全量词库（编译前首次执行）
由于全量离线数据库 `poetry.db`（34.4 万首，约 118 MB）超过 GitHub 单文件体积限制，仓库内仅保留构建脚本。克隆代码后请先运行以下脚本生成本地数据库（需 Python 3.10+、`zhconv`、`pypinyin`）：

```bash
python scripts/fetch_chinese_poetry.py ./poetry_raw
python scripts/build_poetry_db.py \
  ./poetry_raw \
  core/database/src/main/assets/database/poetry.db \
  core/domain/src/main/assets/poetry_pinyin_dict.json
```

---

## 数据致谢

- 诗词与诗人数据源自开源项目 [chinese-poetry/chinese-poetry](https://github.com/chinese-poetry/chinese-poetry) 与 [Werneror/Poetry](https://github.com/Werneror/Poetry)，感谢社区维护者的无私整理与贡献。
- 架构范式参考 Google 官方示例 [android/nowinandroid](https://github.com/android/nowinandroid)。
