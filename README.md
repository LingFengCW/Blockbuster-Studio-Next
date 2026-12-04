# Rimeflow（泠瀑）

<p align="center">
  <img src="icon.svg" width="128" height="128" alt="Rimeflow 图标">
</p>

一个基于 **Fabric** 的 Minecraft 26.2 模组，用于在游戏内制作动画与电影（MC 视频 / 动画制作工具）。
A Fabric Minecraft 26.2 mod for creating animations and cinematics inside the game.

本项目最初派生自 [McHorse 的 BBS mod](https://github.com/mchorse/bbs-mod)（MIT），现由 [LingFengCW（泠沨）](https://github.com/LingFengCW) 独立维护与重写，目标平台为 Minecraft 26.2（Fabric / Vulkan 渲染后端）。本项目**不是 BBS 的官方版本，也不跟随上游版本演进**；准确关系见下方「与 BBS 的关系」。

- 操作手册（点哪里 / 特效怎么存 / 角色编辑面板在哪 / 建模入门）：[`USER_GUIDE.md`](USER_GUIDE.md)
- **功能全集（逐项：每个界面入口、243 个后端 action、面板字段、数据字段、扩展点）**：[`FEATURE_CATALOG.md`](FEATURE_CATALOG.md)
- 动画控制台（求值系统的文本入口 / 快捷键 / 函数库）：[`CONSOLE.md`](CONSOLE.md)
- 求值系统与 .eval 资产（Evaluator/FrameState/五步管线/贝塞尔双向同步）：[`EVAL_SYSTEM.md`](EVAL_SYSTEM.md)
- 完整项目说明（架构 / 功能全景 / 数据模型 / 扩展点 / 边界）：[`PROJECT_OVERVIEW.md`](PROJECT_OVERVIEW.md)

## 与 BBS 的关系 / Relationship to BBS

**一句话：BBS 是历史起点，不是当前归属。** 本项目是独立演进的衍生作品，与上游没有组织、发布或版本同步关系。

### 1. 历史起点
代码库最初 fork 自 McHorse 的 [bbs-mod](https://github.com/mchorse/bbs-mod)（MIT）。上游代码的版权与 MIT 许可在 [`NOTICE.md`](NOTICE.md) 中逐项保留，未作减损。

### 2. 独立演进（当前事实）
- **包名**：整体从 `mchorse.bbs_mod` 并入 `lingfeng.bbsnext`，入口为 `BBSNextMod` / `BBSModClient`。
- **渲染**：从原版 MC 渲染改为 three.js r160 + 自定义 GLSL（GLR3）离屏管线。
- **UI**：从原生 Dashboard 改为 MCEF/Chromium 全屏 HTML 编辑器。
- **功能**：新增求值系统（Evaluator + 五步管线）、节点图、`.eval` 资产、控制台、动作组状态机、社区后端等，均非上游功能。
- **版本**：目标 Minecraft 26.2；不兼容上游 1.20.4 存档，也不接收上游更新。

因此，本项目不以"BBS 官方续作 / 官方分支"名义发布，也不代表上游立场。

### 3. 许可分层
| 范围 | 许可 |
|---|---|
| 源自上游 McHorse 的文件 | MIT（保留原作者署名与许可全文） |
| 本项目新增 / 重写文件、包 `lingfeng.bbsnext.*` | PNC（公开‑非商业） |

### 4. 保留的兼容标识（不是品牌归属）
下列字符串刻意保留，**只用于存档 / 格式 / 桥接兼容**，不代表依附上游或品牌从属关系。切换项目名时不得改动，否则会破坏已有工程与插件：

- mod id `bbs-next`、落盘目录 `bbs-n/`、缓存目录 `bbs_editor/`
- 扩展名 `.bsa` / `.bsi` / `.bsm` / `.bsac` / `.scenebbs` / `.seqbbs` / `.cambbs` / `.frag`
- 格式头 `format=bbs-*`（如 `bbs-module`、`bbs-eval`）
- 前端桥接 `BBS_ACTION` / `window.__bbs*Result` / `window.bbsState`
- 既有 action 名与包名 `lingfeng.bbsnext`

### 5. 品牌名切换
中文代号 **泠瀑**，英文名 **Rimeflow**。本次改名只切换显示层（UI 标题、文档、模组显示名、仓库 About），第 4 节兼容标识保持不变：mod id 仍为 `bbs-next`，产物 JAR 仍为 `bbs-next-<version>-26.2.jar`，包名仍为 `lingfeng.bbsnext`。

---

## 核心特性 / Features

- 🎬 **时间轴编辑器** — 类 NLE / Premiere 风格的时间轴，支持轨道、关键帧、剪辑拖拽与实时预览
- 🎭 **形态 / 模型系统** — 变身任意实体、模型方块、粒子，以及自定义模型（custom models）
- 🎥 **专业运镜** — 推拉、摇移、轨道、变焦等电影级摄像机控制
- 🎞️ **动作序列（预览动作）** — 将攻击 / 指令 / 脚本 / 形态等离散动作片段拼接成序列并预览播放
- 📜 **动作录制与回放** — 录制玩家动作并作为 Replay 复用
- 🖼️ **HTML 编辑器** — 基于 MCEF（Chromium / CEF）的现代化编辑器叠层，覆盖原生 Dashboard，支持图标化控件、原生风格对话框、悬停高亮
- 🌐 **实时 3D 预览** — 编辑器在原位打开场景绑定的真实存档世界进行预览，编辑器本身不退出
- 🔧 **离线优先** — 完全离线构建与运行，不依赖在线资源

---

## 安装 / Installation

1. 安装 [Minecraft](https://www.minecraft.net/) 26.2
2. 安装 [Fabric Loader](https://fabricmc.net/use/)（最新版，对应 MC 26.2）
3. 安装 [Fabric API](https://modrinth.com/mod/fabric-api) 对应版本
4. 将本模组的 JAR 放入 `.minecraft/versions/<你的版本>/mods/`
5. （可选）安装 Sodium / Iris 以获得更好性能（本项目兼容 Vulkan + Sodium 渲染路径）

> 提示：独占全屏模式下部分原生对话框可能无法置顶，建议使用窗口化 / 无边框模式。

---

## 构建 / Build（⚠️ 必须离线）

本项目使用 **Gradle 9.5.1 + Loom SNAPSHOT**，且**必须离线构建**。
在线构建会拉取新的 Loom / MC 26.2 映射，导致大量旧 API 编译错误，整项目损坏。

环境要求 / Requirements:

- **JDK 26**（编译目标 Java 25，见 `build.gradle:83-93`）
- 离线 Gradle 9.5.1 CLI（本机 `D:/DEV/gradle-9.5.1/`）

构建命令（离线，严禁联网）：

```bash
java -jar "D:/DEV/gradle-9.5.1/lib/gradle-gradle-cli-main-9.5.1.jar" \
  -p "D:/DEV/bbs_clean" build -x test --offline --no-daemon
```

`--offline` / `--no-daemon` 不可省（守护进程会占住旧 mod jar）。构建产物位于 `build/libs/bbs-next-<version>-26.2.jar`；`build.gradle` 每次成功编译自动把 `mod_version` 末位 +1，jar 内 version 可能与文件名差一位，以 jar 内实际内容为准。

> 不要使用 `./gradlew build`（会触发在线解析 / 重映射并失败）。本项目使用离线 Gradle 直接调用。

### 部署 / Deploy

1. 先备份旧 jar（`bbs-next-<ver>.bak-<日期>`）
2. 删除 `versions/<版本>/mods/bbs-next-*.jar`；删不掉就绝不拷新（同 id 双 jar = 启动失败）
3. 拷贝 `build/libs/` 中的新 JAR，确认 `mods/` 里只有一个 bbs-next
4. 不再清空整个 `bbs_editor/`：`MCEFUI.purgeCacheKeepingUserData` 只清过期资源，保留 `fx/ screenshots/ packages/ pages/`

---

## 官网与教程 / Website & Docs

静态官网与中文教程位于 `docs/`（GitHub Pages 源目录，无需构建）：

- 首页：`docs/index.html`
- 教程：`docs/tutorial.html`

本地预览：`python -m http.server 8080` 后访问 `http://localhost:8080/docs/`。

---

## 许可证 / License

本项目按代码来源分别适用许可：源自上游 McHorse 的代码保持 MIT 并保留原作者署名；本项目新增 / 重写代码适用 PNC。详见 [`NOTICE.md`](NOTICE.md)：

- **原作（McHorse 的 BBS mod）**：MIT — 见 [`LICENSE-MIT`](LICENSE-MIT)
- **本项目（包 `lingfeng.bbsnext.*` 及新增 / 重写文件）**：PNC（Public‑Not‑Commercial，公开‑非商业）— 见 [`LICENSE`](LICENSE)（英文）/ [`LICENSE.zh-CN`](LICENSE.zh-CN)

PNC 关键条款摘要（仅约束本项目专有部分）：
- 闭源分发须在 README / 关于页 / 更新日志显著标注原作者（McHorse）；
- 未经原作者书面许可不得用于任何商业行为；
- 修改后的衍生二进制未经原作者书面许可不得公开渠道分发（本地编译 / 自用除外）；
- 贡献者提交代码即自动授予接收者专利许可；谁先拿专利起诉本项目，谁的专利许可自动终止（§6）。

PNC §5‑A 的比率计算逻辑定义见 [`LICENSE.zh-CN`](LICENSE.zh-CN) 第 5‑A 条；本仓库不随包分发计算脚本。

---

## 链接 / Links

- [GitHub](https://github.com/LingFengCW/Blockbuster-Studio-Next)
- [上游原版 Upstream (MIT)](https://github.com/mchorse/bbs-mod)
