# Rimeflow（泠瀑）项目总览

> 这份文档回答一个问题：**这个项目到底是什么、能做什么、怎么做到、边界在哪。**  
> 面向使用者、贡献者和接手维护的人。所有结论以当前工作树源码为准，能给出处的地方都给了 `文件:行号`。  
> 最后核对：2026-11-29，`gradle.properties` 版本 `2.1.361`。



---

## 目录

1. [一页速览](#1-一页速览)
2. [来历与定位](#2-来历与定位)
3. [技术栈与运行时架构](#3-技术栈与运行时架构)
4. [源码目录导览](#4-源码目录导览)
5. [数据模型：项目里到底有什么](#5-数据模型项目里到底有什么)
6. [功能全景](#6-功能全景)
7. [文件格式与落盘](#7-文件格式与落盘)
8. [扩展点与开发者接口](#8-扩展点与开发者接口)
9. [构建、部署与运行](#9-构建部署与运行)
10. [真实边界与未完成事项](#10-真实边界与未完成事项)
11. [术语表](#11-术语表)
12. [证据索引](#12-证据索引)

---

## 1. 一页速览

| 项       | 值                                                                      |
| ------- | ---------------------------------------------------------------------- |
| 名称      | Rimeflow                                                               |
| 中文代号    | 泠瀑                                                                     |
| 维护者     | LingFengCW（泠沨）                                                         |
| 历史来源   | fork 自 McHorse 的 BBS mod（MIT）；现为独立演进项目，包名 `lingfeng.bbsnext`           |
| 运行平台    | Minecraft 26.2 + Fabric Loader 0.19.3 + Fabric API 0.153.0+26.2        |
| 目标 Java | 编译目标 Java 25（`build.gradle:83-93`），本机构建用 JDK 26                        |
| 编辑器 UI  | MCEF Modern（JCEF / Chromium 146）承载的 HTML/CSS/JS 叠层，替代原生 Dashboard      |
| 3D 预览   | three.js r160 + 自写 `glr3.js` 离屏渲染管线，不是 MC 原生渲染                         |
| 脚本引擎    | Rhino（内嵌 JS，Jar‑in‑Jar 随包分发）                                           |
| 社区后端    | `store-server/`，零依赖 Node + `node:sqlite` REST 服务，玩家自填服务器地址             |
| 许可      | 上游文件 MIT；本项目新增/重写部分 PNC（公开‑非商业），见 `NOTICE.md`                          |
| 官网      | `docs/` 静态站（GitHub Pages 源目录），`docs/index.html` / `docs/tutorial.html` |

**一句话定位**：在 MC 游戏内运行的专业动画/电影编辑器——让新手用模板和组件快速出片，让贡献者用脚本和文件扩展能力，让社区通过作品包和自建服务端共享内容。

**它不做什么**：

- 不做 IK / 物理 / 逐骨骼专业性动画师工具（那是 BBS FS 的路线）；
- 不退回 MC 原生渲染（高端特效必须留在 WebGL/GLSL 管线里）；
- 不留"点了没反应"的假控件——没有渲染消费点的 UI 一律删掉或标明边界。

---

## 2. 来历与定位

### 2.1 上游与移植

项目的历史起点是 [McHorse 的 BBS mod](https://github.com/mchorse/bbs-mod)（MIT），由泠沨移植到 Minecraft 26.2 的 Fabric 环境后独立演进。包名从 `mchorse.bbs_mod` 整体并入 `lingfeng.bbsnext`；残留的 `mchorse` 字样只剩注释与人名，不影响运行。入口为 `BBSNextMod` / `BBSModClient`，后者委托 `new BBSMod().onInitialize()`。渲染、UI、求值系统、资产格式与社区后端均已重写，**本项目不是 BBS 的官方版本，也不接收上游更新**；完整关系说明见 `README.md`「与 BBS 的关系」。

移植不仅是改版本号：MC 26.2 删掉了若干旧 API（`ItemRenderer.renderItem` / `getItemRenderer` 等），存档 region chunk 压缩从 GZIP 变成 zlib，本地化兜底从 `en_us` 改为 `en_gb`，这些都在代码里做了对应处理。

### 2.2 与 BBS FS 的差异化

| 维度    | BBS FS               | 泠瀑                                          |
| ----- | -------------------- | ------------------------------------------- |
| 目标用户  | 熟悉原版的动画师             | 新手 + 快速出片的社区作者                              |
| 核心能力  | 逐肢体 / IK / 物理 / 纹理编辑 | 模板 / 流程组 / 代码控制组件 / 快速出片                    |
| 扩展方式  | 改源码                  | 写文件（`bbs-n/quick/*`）或写脚本（`bbs_editor/fx/*`） |
| UI 组织 | 大弹窗                  | PS 式工具栏 + 可停靠面板收纳，选项丰富                      |
| 分发    | 跟随 mod 更新            | 作品包 / 社区自建服务端填 IP 共享                        |

借鉴 FS 的功能点（粒子、预设、动作组织）是按"重新实现并划清边界"的方式吸收的，不是照搬。

### 2.3 三条设计原则

1. **小白路径要短**：快速创作台五类组件（模板 / 流程组 / 动作序列 / 代码控制 / 环境光源）覆盖"三步出片"。
2. **深度能力交给文件与脚本**：动作组过渡、缓动曲线、轨迹类型、后处理特效全部可由贡献者定义，注册表驱动，不改前端。
3. **诚实边界**：技术上做不到的（逐骨骼位移预览、全屏后处理按轨隔离、音轨导出）明确标注，不摆假控件。

---

## 3. 技术栈与运行时架构

### 3.1 分层

```
Minecraft 26.2 (Fabric)
  └─ Java 后端 lingfeng.bbsnext
       ├─ 数据层：Projects / Film / Scene / Replay / Clips / BBS1 & Gson 文件
       ├─ 桥接层：EditorBridge（action 分派 + 状态推送 + 回执）
       ├─ 渲染层：CubicModelBakery / GLR 模型烘焙 / AudioClientClip
       └─ MCEF Modern（JCEF / Chromium 146）
            └─ editor_ui.html + editor.css + editor.js + dock.js + glr3.js
                 ├─ three.js r160（场景图 / 相机 / 拾取 / gizmo）
                 ├─ glr3.js（RawShaderMaterial + GLSL ES 1.00 + RenderTarget → postScene）
                 └─ WebCodecs H.264 导出 / GIF 转换
  └─ Rhino（JS 脚本：动作、轨迹、缓动、过渡、代码组件）
  └─ store-server（独立 Node 进程，HTTP REST，可选）
```

### 3.2 关键依赖

| 依赖            | 版本                        | 用途                           | 来源                     |
| ------------- | ------------------------- | ---------------------------- | ---------------------- |
| Minecraft     | 26.2                      | 运行平台                         | `gradle.properties:7`  |
| Fabric Loader | 0.19.3                    | 加载器                          | `gradle.properties:9`  |
| Fabric API    | 0.153.0+26.2              | 基础 API                       | `gradle.properties:20` |
| Sodium        | mc26.2-0.9.0-fabric       | 渲染性能（兼容 Vulkan 路径）           | `gradle.properties:23` |
| Iris          | 1.11.1+26.2-fabric        | 着色器兼容（compileOnly）           | `gradle.properties:24` |
| MCEF Modern   | 0.3.3+mc26.2.jcef146.0.10 | 内嵌 Chromium UI，Jar‑in‑Jar 随包 | `build.gradle:65-71`   |
| JCEF API      | jcef-d3de827+cef-146      | 编译期绑定                        | `libs/`                |
| Rhino         | 1.7.14                    | 用户脚本引擎，Jar‑in‑Jar            | `build.gradle:58-59`   |
| three.js      | r160                      | 网页端 3D 预览                    | 前端资源 UMD               |
| mp4‑muxer     | —                         | 网页端 MP4 封装                   | 前端资源                   |

**MCEF 随包分发**：产物含 `META-INF/jars/mcef-modern-*.jar`，`mods/` 里不能再放独立 MCEF，否则双份冲突。

### 3.3 桥接机制

Java → 页面推送状态，页面 → Java 通过 `send(action, data)` / `req(action, data)` 请求，回执写进 `window.__bbsXxxResult`。

关键网关：

- `glSyncActive()` → `send('setWebglActive', {on})` 并显示 canvas。这是 WebGL 开关的唯一入口。
- 世界几何必须分块推：`bbsGlSetWorld([])` → N 次 `bbsGlAddWorld(约48)` → `bbsGlEndWorld()`。一次性推大数组会卡死。
- 分次推送时页面**不许"缺省即清空"**：只有显式 `[]` 才清桶（`if (data.models)` / `if (data.world)`）。
- 脚本侧 `send` 的名字必须与 `EditorBridge` 主 `switch` 的 `case` 完全一致；历史上 `dropActor` / `placeActor` 函数存在但漏了 `case`，表现为"拖角色到时间轴没反应"。

### 3.4 渲染管线事实（`glr3.js`）

- 四个几何桶：`models`（角色）/ `world`（地形）/ `blocks` / `extra`（生物）；粒子单独，云 mesh 不在桶内。
- `RawShaderMaterial` + GLSL ES 1.00，顶点属性 `aLight`（block×16 + sky）与 `aCol`（染色 × AO）；光照曲线使用 `pow(0.8, 15-level)`，不是线性。
- 离屏 `WebGLRenderTarget` → `postScene` 合成；后处理特效 `.frag` 挂在这一步，因此**天然是全屏的**。
- 粒子发射器记录 `ri`，每帧按绑定角色当前位置重算发射点；可以"只清当前角色"。
- 消费 `props.blink`（Y 轴压扁）、`props.scale`、`props.opacity`；`blink` 写在 `Scene.actorPropTracks`。
- 无暗角（vignette）：源码与内置 `cinematic.frag` 都已删除，jar 内资源重新解包也不会复活。

### 3.5 坐标与输入

- MCEF 的 `deviceScaleFactor` 恒为 1.0；视口/鼠标坐标必须用物理像素 `MCEFUI.scale()` / `toView()`（GUI × guiScale）。用 GUI 单位会让 CSS 视口缩到 640×360。
- 指针归属恒为页面（Java 相机不吞点击）；`UIScreen.mouseClicked(MouseButtonEvent, boolean doubled)` 第二参数原样透传。
- IME 不走 JCEF：真入口是 MC 通道 `UIScreen.preeditUpdated` → `MCEFUI.onImePreedit`，只取组合结束后的最终文本。
- 系统对话框（`confirm` / `prompt` / `alert`）在 CEF OSR 下恒返回 false/null，一律用屏内浮层。颜色编辑用 hex + 色块，不用 `<input type=color>`。

---

## 4. 源码目录导览

| 路径                                               | 内容                                                                                                                               |
| ------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------- |
| `src/main/java/lingfeng/bbsnext/`                | 公共逻辑：数据模型、文件格式、动作、相机、形态、插件、QuickKit、路径系统                                                                                         |
| `src/client/java/lingfeng/bbsnext/`              | 客户端：MCEF UI、`EditorBridge`、渲染、建模 `ModelStudio`、特效加载、预设提取                                                                         |
| `src/main/resources/assets/bbs/`                 | 方块/物品/着色器/声音等游戏资源                                                                                                                |
| `src/client/resources/assets/bbs/editor/`        | 编辑器前端：`editor_ui.html`、`editor.css`、`editor.js`、`dock.js`、`glr3.js`、`fx/`                                                        |
| `src/client/resources/assets/bbs/assets/models/` | 内置模型预设（player / emoticons，含 bbmodel 与 bbs.json）                                                                                  |
| `bbs-n/`（运行期，游戏目录）                               | `act/`(.bsa) `actthing/`(.bsi) `action/`(.bsac) `mod/`(.bsm) `quick/`(创作包)                                                       |
| `bbs_editor/`（运行期）                               | `fx/` `.frag` 特效、`screenshots/`、`packages/` 作品包、CEF 缓存资源                                                                         |
| `config/bbs-n/store.json`                        | 社区服务端地址 `url`                                                                                                                    |
| `store-server/`                                  | 社区后端源码、配置、数据目录                                                                                                                   |
| `docs/`                                          | 静态官网与中文教程，GitHub Pages 源目录                                                                                                       |
| 根目录 `*.md`                                       | `README.md` 概览、`PROJECT_OVERVIEW.md` 本总览、`FORMAT_SPEC.md` 格式规格、`TRACKS_AND_FX.md` 轨道/特效/输出、`NOTICE.md` 许可、`CONTRIBUTING.md` 贡献规范 |

---

## 5. 数据模型：项目里到底有什么

### 5.1 层级

```
Project（项目，project.json）
 ├─ Film（影片，scenes/*.dat）
 │    ├─ camera：CameraClip 列表（含 AudioClip）
 │    ├─ replays：Replay 列表（一个 Replay = 一个角色实例）
 │    │    └─ Replay.actions：ActionClip 列表（动作块）
 │    ├─ camera_groups / markers / inventory / hp / hunger / xp
 │    └─ Scene 关联：propTracks / packTracks / actorPropTracks / light
 └─ Sequence（序列，sequences/*.seq.json）
      └─ 可引用 Scene 与其他 Sequence（绝对 ID，环检测 + 深度上限 8）
```

**最容易误解的两点**：

1. **一个 Replay 不是一条轨道**。Replay 永远在 `film.replays` 里；"在轨道上"由 `TrackOrderStore` 的有序 id 列表决定（`TRACKS_AND_FX.md` 第 1 节）。同一角色还能在子时间轴展开 `key / material / potion / 插件泳道` 四条泳道。
2. **`pose.bones.<bone>` 不是一条轨**，它是 `FormProperties` 里的通道 id 字符串约定，值类型是 `POSE_TRANSFORM`。

### 5.2 六类一等轨道

| 轨 kind      | 中文名   | 能放什么                                         | 数据落点                               |
| ----------- | ----- | -------------------------------------------- | ---------------------------------- |
| `replay`    | 角色轨   | ActionClip（聊天/命令/脚本/动作组等），可拖角色定义             | `Replay.actions`                   |
| `camera`    | 相机轨   | CameraClip（idle/dolly/path/keyframe/tracker） | `Film.camera`                      |
| `audio`     | 音频轨   | `.ogg` / `.wav` 素材 → `AudioClip`             | `Film.camera`（不另建存储域）              |
| `props`     | 场景属性轨 | 整帧光照快照（时间/太阳/环境/雾/色调/泛光）                     | `Scene.propTracks`                 |
| `packs`     | 材质包轨  | 材质包栈（包名列表）                                   | `Scene.packTracks`                 |
| `actorProp` | 角色属性轨 | 单个 float 属性关键帧（检视面板属性右侧 ◆）                   | `Scene.actorPropTracks`（按 `ri` 绑定） |

已删除的假功能：`blendMode` / `opacity` / `matteSource` / `matteMode` 四个控件没有渲染消费点，UI 已移除，字段仅保留兼容旧存档。

新增一等轨道需要同时改 Java 状态构建、JS 渲染、拖拽矩阵、请求分派、持久化五处，现阶段不支持脚本新增。

### 5.3 六个核心概念

| 概念           | 是什么                          | 不是什么                   | 落点                                 |
| ------------ | ---------------------------- | ---------------------- | ---------------------------------- |
| **角色定义**     | 可复用的角色蓝图（模型/外观/配置/模块引用）      | 不是时间轴上的实例              | `.bsa`                             |
| **Replay**   | 影片中的角色实例，带关键帧与动作块            | 不等于一条轨道                | `Film.replays`                     |
| **模块**       | 自描述的能力包：可放时间轴/角色体系，声明可调参数与脚本 | 不只是"挂在角色上的参数包"；也不是独立进程 | `.bsm`                             |
| **动作 / 动作组** | 可复用动作片段与带过渡脚本的片段集合，开发者/贡献者向  | 不是模板组件那类小白功能           | `.bsac`                            |
| **轨迹**       | 描述"从哪走到哪、怎么走"的可扩展路径类型        | 不是逐骨骼蒙皮动画              | `PathActionClip`                   |
| **特效**       | 五种互不相干的实现（见 6.5）             | 不是同一种东西，不能合并           | `.frag` / 页面数组 / 粒子方案 / 材质块 / 脚本动作 |

### 5.4 角色跨存储域

一个可复用角色横跨 6 个域：Replay 实例、`.bsa` 定义、`.bsm` 模块、材质/资源、4 个 `(filmId, replayId)` 旁表、场景级 `actorPropTracks`。

- 角色右键「放入背包」→ 跨作品「导入到本作品」，导出整个 Replay（form + keyframes + actions）。
- 背包导出会把 `actorPropTracks` 一起写进 document（`_bbs_actor_props`），导入按新下标重绑定。
- 删除角色后重映射所有 `actorPropTracks.ri`（`Scene.onReplayRemoved`），撤销时反向复原。

### 5.5 引用与路径规则

- 角色→模块、序列→场景/序列一律用绝对 ID `bbsn:<type>:<uuid32>`，不内嵌对象。
- 序列嵌套必须环检测 + 深度上限 8。  
  |  |  |  
  | --- | --- |
- 导出场景名需 `sanitize` 剥除 `[\\/:*?"<>|]`；WorkPackage 拒绝 `..` 与绝对路径。
- 定义文件写盘用 `<target>.tmp` + `ATOMIC_MOVE`；Film 有备份机制（详见 `FORMAT_SPEC.md` 第 5 节）。

---

## 6. 功能全景

### 6.1 新手六步

1. 进入游戏，打开编辑器叠层（MCEF 窗口），新建项目。
2. **点素材箱「动作库」的一张卡片**（走路/攻击等）——没角色会自动建，立刻预览。不需要写脚本、不需要进动作编辑器。
3. 从素材箱拖入角色定义或角色预设，角色轨自动生成；想换模型用建模面板的「人形模板」起步。
4. 打开「快速创作」，选一个 `template` 模板铺到当前作品；需要复用表演时用「录制转流程」。
5. 相机轨加运镜，属性轨加环境光照，特效工作区启用一个 `.frag`（保存/状态见 `USER_GUIDE.md` 第 4 节）。
6. 视口截图 / 导出视频，或命令面板导出作品包分享。

完整的操作步骤、特效保存与状态、角色编辑面板入口、建模入门见 [`USER_GUIDE.md`](USER_GUIDE.md)。

### 6.2 角色、模型与素材

- **形态系统**：变身任意原版实体、模型方块、粒子、自定义模型；内置 player / emoticons 预设。
- **原版实体自动提取**：`VanillaEntityModelExtractor` 把 MC 里的实体自动提取为预设。
- **角色物品挂点**：`.bsa` 的 `items_main` 表可存骨骼名 + 位移/旋转/缩放，数据链完整；**但 MC 26.2 移除了旧物品渲染 API，物品目前不会真正画在角色手上**（详见第 10 节）。
- **材质包换肤**：`textureDataUrl(ref, ACTIVE_PACKS)`，`ACTIVE_PACKS` 取场景 `scene.packs`；空包栈表示全局。材质包轨改栈会重推世界几何。

### 6.3 时间轴与动作

时间轴是 NLE 式：轨道、关键帧、片段拖拽、缩放（统一 `zoomClamp()`，`ZOOM_MAX=8`）、`Shift+S` 拆分、吸附 1/16 格 / 15°、同轨不许重叠。

**动作检查器可用的绑定项**（开发者/贡献者向）：

| 能力    | 字段                                            | 行为                                                        |
| ----- | --------------------------------------------- | --------------------------------------------------------- |
| 重复    | `loopCount`                                   | -1 无限 / 0 无 / N 次；`localTick()` 重映射                       |
| 曲线    | `ease`                                        | linear / easeIn / easeOut / easeInOut / bounce            |
| 脚本缓动  | `easeScript`                                  | Rhino 注入 `t/duration/clip`，返回 0~1 覆盖预设曲线，按源串缓存            |
| 位置绑定  | `bindMode` / `bindTarget` / `bindOffsetX/Y/Z` | none / replay / bone，供子类取位置                               |
| 轨迹    | `PathActionClip`                              | 见下表                                                       |
| 动作组过渡 | `ActionGroup.transitionScript`                | 相邻子动作有空隙时执行，注入 `tick/duration/gap/prev/next/actor/player` |
| 从录制填入 | `aeRecordToPath`                              | 把角色已录的 x/y/z/yaw 写进轨迹关键点                                  |
| 轴心/锚点 | `pivotMode` + `pivotX/Y/Z` + `anchorX/Y/Z`    | anchor 起点贴锚点、终点按 yaw 绕锚点转；replay 跟随另一角色                   |

**轨迹类型**（注册表驱动，前端下拉自动更新）：

| 类型    | 数据                                    | 说明                                                                                    |
| ----- | ------------------------------------- | ------------------------------------------------------------------------------------- |
| 起点到终点 | `fromX/Y/Z`、`toX/Y/Z`、`yawFrom/YawTo` | 线性插值 + 缓动                                                                             |
| 关键点轨迹 | `keysJson`：`[{tick,x,y,z,yaw},...]`   | tick 为片段局部帧，按帧插值                                                                      |
| 录制轨迹  | 同上 `keysJson`                         | 「从录制填入」自动写入，仍可微调                                                                      |
| 脚本轨迹  | `pathScript`                          | 注入 `t/progress/duration/path/clip/...`；`path.set(x,y,z,yaw)` 或 `path.pos(x,y,z)` 决定位置 |


**动作组**用 `transitionScript` 自行处理相邻片段的空隙、跨度过大中间插入什么、间隔过近怎么压。脚本出错写日志并回退原进度；未知轨迹类型回退直线，不打断播放。

### 6.4 相机与音频

- 相机片段类型：idle / dolly / path / keyframe / tracker，外加 angle / dolly‑zoom / drag / entity / look / math / orbit / remapper / shake / translate 等修饰片段，以及 converters（各类型互转）。
- 视点是自由飞行相机；相机 clip 覆盖当前 tick 后落 `bbsGlSetCam`（绝不写关键帧）。yaw 增大 = 右转（yaw0 = 南 / +Z）。
- 音频素材只认 `<assetsFolder>/audio/` 下的 `.ogg` / `.wav`；拖到音频轨创建 `AudioClip`，游戏内走 `AudioClientClip.manageSounds`，编辑器预览走 `EditorBridge.audioPreview`（OpenAL，按播放头相对秒数 seek）。
- 音频只参与工程播放，**不导出为文件**。

### 6.5 渲染与特效（五种互不相干的东西）

| 类别         | 载体                                     | 作用目标            | 能否进 Film          | 输出        |
| ---------- | -------------------------------------- | --------------- | ----------------- | --------- |
| 后处理 shader | `bbs_editor/fx/*.frag` + `BBS.setGlsl` | 整屏全屏合成          | 否（session 变量）     | 预览画面 + 视频 |
| 网页粒子       | `BBS.effects/emitters/particles`       | 挂选中角色当前位置       | 否（页面临时数组）         | 仅预览       |
| Java 粒子方案  | `ParticleScheme` / `ParticleSettings`  | 资源包粒子资产         | 可（关键帧通道）          | 游戏内世界     |
| 材质块 / 药水块  | `MaterialClip` / `PotionClip`          | 按 tick 改角色外观/状态 | 是（Replay 子块）      | 预览 + 游戏内  |
| 脚本动作       | `ScriptActionClip`（Rhino）              | 播放时执行 JS 改角色    | 是（Replay.actions） | 预览 + 游戏内  |

**后处理特效脚本格式**：

```glsl
// @name 电影感
// @kind post
// @appliesTo camera,replay
precision mediump float;
varying vec2 vUV;
uniform sampler2D uSrc;
uniform vec2 uTexel;
uniform float uTone, uBloom;
void main(){
  vec3 c = texture2D(uSrc, vUV).rgb;
  gl_FragColor = vec4(c, 1.0);
}
```

- `@appliesTo` 可选 `global / camera / replay / props / packs / actorProp`，逗号分隔，`all` / `*` 表示全部。
- 语义是**声明特效针对哪类轨道**（UI 列表标注 + 当前轨不匹配时提示），**不是"只对某轨渲染"**——后处理是单 RT 全屏合成，技术上做不到按轨隔离。
- 可用 uniform：`vUV / uSrc / uTexel / uTone / uBloom`，必须写 `gl_FragColor`；空文件回退基线后处理。
- 工具栏「特效」工作区可列文件、勾选轨道、编辑 GLSL、保存启用、删除、恢复默认。

**渲染风格**：真实感光照 + Reinhard 软肩、线性雾、AO 折进顶点色；无暗角。

### 6.6 建模、父对象、蒙版、眨眼（五个独立功能）

| 功能       | 入口                 | 数据落点                                    | 说明                                             |
| -------- | ------------------ | --------------------------------------- | ---------------------------------------------- |
| 建模（方块）   | 左侧「模型层级」+ 右侧「模型属性」 | `assets/models/custom/<id>/studio.json` | 组/方块增删改、坐标尺寸旋转、16 色调色板                         |
| 父对象      | 「模型属性」的父对象下拉       | 同上 `groups[].parent`                    | 编译进 `model.bbs.json`，真实影响层级变换                  |
| 3D 蒙版    | 「蒙版」面板第一个标签        | 同上 `mask3d[]`                           | source 组盖 target 组；被盖几何只从编译产物摘除，studio.json 保留 |
| 通用 2D 蒙版 | 「蒙版」面板第二个标签        | 同上 `mask2d`（PNG dataURL）                | 用 alpha 裁切预览画布，关掉即恢复                           |
| 眨眼表情     | 「表情预设」面板           | `Scene.actorPropTracks` 的 `blink` 轨     | 只写关键帧，不改原眼睛模型；渲染按 blink 压扁 Y 轴                 |

- 四个建模面板是 PS 式停靠面板，由工具栏「建模」统一显隐，可拖到左/右侧栏。
- 编译产物 `model.bbs.json` + `model.png` 供 `CubicModelBakery` 与网页 WebGL 预览共同读取；保存后自动 reload 模型并刷新预览。
- 建模与特效**不合并**：`.frag` 仍走特效工作区，粒子走特效浮层。

### 6.7 快速创作台（五类组件）

工具栏「快速创作」，命令面板可搜。五类创作包落 `bbs-n/quick/`，统一 `format=bbs-quickkit` / `version=1` 头，原子写盘。

| type       | 名称      | 作用                                              |
| ---------- | ------- | ----------------------------------------------- |
| `template` | 动画模板    | 整套骨架（角色/相机引用 + 定时动作步骤），一键铺到当前作品                 |
| `flow`     | 流程组     | 一串定时动作，可从当前角色片段「录制转流程」反向生成                      |
| `seq`      | 动作序列    | 与 flow 同结构，语义是"生成的序列"，可用「生成动作序列」产出              |
| `ctrl`     | 代码控制组件  | 一段 JS，`emit(ri, key, tick, value)` 批量生成角色属性关键帧  |
| `env`      | 环境光源配置器 | 时间/太阳/环境/雾/阴影/泛光快照，写成 `Scene.propTracks[0]` 关键帧 |

**边界**：流程组/动作序列引用动作库的绝对 id；被引用的动作被删后套用会跳过那一步，但不报错中断。

### 6.8 导出能力

| 输出      | 入口                        | 格式                       | 状态                                                     |
| ------- | ------------------------- | ------------------------ | ------------------------------------------------------ |
| 视频      | 视口「导出视频」                  | WebCodecs H.264 MP4      | 可用；无音轨。MediaRecorder WebM 为回退                          |
| 截图      | 视口「截图」                    | PNG                      | 抓页面预览 canvas（含特效），落 `bbs_editor/screenshots/`          |
| GIF     | 命令面板「导出视频并转 GIF」          | `.gif`                   | 先出 MP4，再调 ffmpeg 两遍调色板法；12fps / 宽 480                  |
| 3D 模型   | 命令面板「导出 3D 模型（OBJ + MTL）」 | `.obj` + `.mtl` + `.png` | 当前帧几何快照，含贴图（`map_Kd`），**不含骨骼/动画**                      |
| 场景 / 序列 | 命令面板                      | `.scenebbs` / `.seqbbs`  | BBS1 二进制文档                                             |
| 角色包     | 角色右键「放入背包」                | 背包 document              | 连角色属性关键帧一起带走                                           |
| 作品包     | 命令面板「导出/导入作品包」            | `.zip`                   | 含 manifest + actors/actions/items/images/assets/scenes |
| 相机      | 右键菜单                      | `.cambbs` / `.camgrp`    | BBS1 二进制                                               |
| 音频      | —                         | —                        | **无音频导出**                                              |

ffmpeg 查找顺序：`BBS_FFMPEG` 环境变量 → `<gameDir>/bbs_editor/ffmpeg.exe` → `D:/DEV/ffmpeg/ffmpeg.exe` → PATH。未找到明确报错。

`VideoEncoder.isConfiguredSupported` 对 H.264 不可靠，判据是"真实编码一帧 + flush"。

### 6.9 社区服务端

`store-server/` 是零依赖 Node + `node:sqlite` REST 服务，**服务端**已实现：正版 MC 登录（entitlements + profile 换 session）、模板 CRUD 与文件下载、点赞、评论、关注、feed、search、举报、管理接口（删除/恢复模板、删评论、封禁/解禁、举报处理），共约 20 条路由（`store-server/src/server.js:23-49`、`src/api.js:33-313`）。

**前端接了多少要说清**：编辑器侧当前只接了「上架」（`PluginAPI.publishStoreItem` → `StoreClient.publish`，`StoreClient.java:35-61`）、模板列表/搜索、文件上传下载与导入回库（`dock.js:214,235,287-305`；`EditorBridge.importStoreAsset` 5416-5482）。点赞/评论/关注/feed/举报接口虽然在服务端存在，但当前前端工作树里没有对应调用。地址读 `config/bbs-n/store.json` 的 `url`——**玩家自己填服务器 IP 即可**（缺省 `http://localhost:8080`），`EditorBridge.storeBaseUrl()` 缓存 10s、写盘后热更新页面（`2262-2278`）。

已修复：下载作品进入素材箱的闭环（页面 base64 → Java 按 `.bsa/.bsi/.bsm/.bsac` 落库 + reload）；服务端 CORS + OPTIONS 预检（`server.js:72-82`）。

部署要点：

1. 把 `store-server/` 放公网机器，`node src/server.js`。
2. 改 `config.json`：`publicBase` 改成你的地址，`admins` 填你的 MC UUID，生产环境 `devBypass` 设 `false`。
3. 必要时填 `corsOrigin` 收紧来源。

### 6.10 界面导览

```
┌──────────────────────────────────────────────────────────────┐
│ 文件  编辑  视图  轨道  窗口  帮助        [工具栏：动作编辑器…] │
├──────────┬───────────────────────────────┬────────────────────┤
│ 素材箱   │                               │ 检视面板           │
│ 模型层级 │            3D 视口             │ 模型属性           │
│          │       （截图 / 导出视频）       │ 模块参数           │
├──────────┴───────────────────────────────┴────────────────────┤
│ 时间轴：角色 / 相机 / 音频 / 属性 / 材质包 / 角色属性轨          │
└──────────────────────────────────────────────────────────────┘
```

- **顶部菜单**（`editor_ui.html`）：
  - 文件：保存 / 新建场景 / 新建角色 / 退出编辑器
  - 编辑：撤销 / 重做
  - 视图：跟随相机 / 自由相机 / 轨道相机 / 第三人称
  - 轨道：演员控制 / 删除选中剪辑
  - 窗口：预览播放；**动作编辑器 / 特效工作区 / 快速创作台 / 建模面板组 / 模块参数**；重置面板布局
  - 帮助：新手引导 / 快捷键一览 / 教程文档 / 命令面板（Ctrl+K）
- **命令面板**（`Ctrl+K`）是查找功能的统一入口；右键菜单承担片段操作与相机导出（`.cambbs` / `.camgrp`）。
- **面板层级（z-index，高→低）**：`#bbsBoot` / toast `99999` > 教程 `9700` > 模态遮罩 `9600` > 右键菜单 `9999` > 对话框 `9450` > 页面视图 `9300` > 普通面板 `9000`。对话框互斥由 `showModalLayer` 管理。
- **启动兜底**：`#bbsBoot` 是默认全屏吃点击层，初始化 IIFE 立即撤 + 3s 超时 + `renderAll` 三重兜底。排查"点不了"先确认它是否还在。

### 6.11 四条典型工作流

**A. 把一段录好的表演变成可复用动作**

1. 角色轨录制得到 x/y/z/yaw 关键帧；
2. 快速创作台「录制转流程」生成 `flow` 包，或动作检查器「从录制填入」写入 `PathActionClip.keysJson`；
3. 用「替换角色片段」把流程整体套回任意角色；
4. 保存到 `bbs-n/quick/`，或打进作品包发布。

**B. 给角色做眨眼而不动原眼睛模型**

1. 「表情预设」面板加 `blink` 关键帧到 `Scene.actorPropTracks`；
2. 渲染后端按 blink 值压扁模型 Y 轴；
3. 关掉关键帧即恢复，原眼睛几何与贴图零改动。

**C. 写一个自定义后处理特效**

1. 特效工作区「新建」创建 `bbs_editor/fx/<name>.frag`；
2. 写 `@name` / `@kind post` / `@appliesTo`，实现 `main()` 并输出 `gl_FragColor`；
3. 保存并启用 → 视口实时预览；
4. 导出视频/截图时特效随画面一起输出（后处理在合成阶段）。

**D. 发布一个社区模板**

1. 服务端部署 `store-server/`（`node src/server.js`，填 `publicBase` / `admins`，关 `devBypass`）；
2. 客户端把地址填进 `config/bbs-n/store.json` 的 `url`；
3. 模板 CRUD / 点赞评论 / 关注 / feed / search 走 REST；
4. 别人下载后由 `__bbsStoreImport` 按 `.bsa/.bsi/.bsm/.bsac` 落库并 reload，进入素材箱。

---

## 7. 文件格式与落盘

完整规格见 [`FORMAT_SPEC.md`](FORMAT_SPEC.md)。这里给速查表。

| 后缀                                                            | 物理格式                  | 用途                     | 落盘目录                     | format 头                 |
| ------------------------------------------------------------- | --------------------- | ---------------------- | ------------------------ | ------------------------ |
| `.bsa`                                                        | Gson JSON (UTF‑8)     | 角色定义                   | `<game>/bbs-n/act/`      | `bbs-actor` v1           |
| `.bsi`                                                        | Gson JSON             | 自定义物品                  | `<game>/bbs-n/actthing/` | `bbs-item` v1            |
| `.bsac`                                                       | Gson JSON             | 动作 / 动作组               | `<game>/bbs-n/action/`   | `bbs-action` v1          |
| `.bsm`                                                        | ZIP（内含 `module.json`） | 模块能力包                  | `<game>/bbs-n/mod/`      | `bbs-module` v1          |
| `.dat`                                                        | GZIP 压缩 BBS1          | 场景/世界 Film             | `<project>/scenes/`      | 无                        |
| `index.json` / `project.json` / `.seq.json` / `document.json` | **裸 BBS1 二进制**        | 索引 / 项目元数据 / 序列 / 背包条目 | 各项目目录                    | 无                        |
| `.scenebbs` / `.seqbbs`                                       | 裸 BBS1                | 场景/序列导出文档              | `<game>/export/`         | 无（type 标记）               |
| `.frag`                                                       | GLSL 文本 + 头部注释        | 后处理特效                  | `<game>/bbs_editor/fx/`  | `@name/@kind/@appliesTo` |
| 快速创作包                                                         | Gson JSON             | 五类组件                   | `<game>/bbs-n/quick/`    | `bbs-quickkit` v1        |
| WorkPackage `.zip`                                            | ZIP + `manifest.json` | 作品分发包                  | 用户输出路径                   | `bbs-workpackage` v1     |

**命名陷阱**：`index.json` 等文件名字带 `.json`，内容是 BBS1 二进制，不能用 Gson 读。BBS1 魔数 `42 42 53 31`（"BBS1"），内部没有版本字段；类型 id 0…11 冻结不得更改。

**层级与兼容**：

- 定义文件写 `<target>.tmp` 再 `ATOMIC_MOVE`；Film 备份到 `_<name>/<name>.<时间戳>.dat`。
- 坏文件统一记日志跳过，不中断整批加载。
- `ModuleRegistry.reload()` 把磁盘模块 values 注册进 `PropertyRegistry`，`ModelInstance.applyConfig` 自动可见。
- 存档 region chunk 在 MC 26.2 用 zlib 压缩（不是 GZIP），按压缩字节分流处理。

---

## 8. 扩展点与开发者接口

| 扩展点     | 做法                                                                            | 证据 / 入口                   |
| ------- | ----------------------------------------------------------------------------- | ------------------------- |
| 新关键帧值类型 | 在 `KeyframeFactories.FACTORIES` 注册工厂                                          | `FORMAT_SPEC.md` 第 6 节    |
| 新片段子类型  | `BBSMod` 的 `MapFactory` 注册                                                    | 同上                        |
| 新轨迹类型   | `PathRegistry.register(PathType)`，实现采样，`toJson()` 推给前端                        | `paths/PathRegistry.java` |
| 新缓动     | JS 脚本写进 `ActionClip.easeScript`                                               | 动作检查器「曲线 → 脚本定义」          |
| 新动作组过渡  | JS 写进 `ActionGroup.transitionScript`                                          | 动作组检查器                    |
| 新后处理特效  | `bbs_editor/fx/*.frag` + 头部声明                                                 | 工具栏「特效」                   |
| 新快速组件   | `bbs-n/quick/` 下按五类格式写文件                                                      | 快速创作台                     |
| 新模块参数   | `.bsm` 的 `values[]`（key/label/type/default/min/max/group/description/options） | 模块面板                      |
| 脚本读模块值  | `bbs.getModuleValue(actorId, moduleId, key)`                                  | `PluginAPI.java`          |
| 脚本生成关键帧 | `emit(ri, key, tick, value)`                                                  | `ctrl` 代码组件               |
| 新一等轨道   | **不支持脚本扩展**：需改五处硬编码                                                           | `TRACKS_AND_FX.md` 第 6 节  |

**修改格式/字段的强制流程**：先改文档 → 写 `format`/`version` 头 → `ensureId()` → `toData`/`fromData` 双向对称 → 二进制类型 id 与字节宽度不动 → `.tmp` + `ATOMIC_MOVE` → 引用做环检测与深度限制。

---

## 9. 构建、部署与运行

### 9.1 构建（必须离线）

在线构建会拉取新的 Loom / MC 26.2 映射，导致大量旧 API 编译错误。使用离线 Gradle 9.5.1 CLI：

```bash
java -jar "D:/DEV/gradle-9.5.1/lib/gradle-gradle-cli-main-9.5.1.jar" \
  -p "D:/DEV/bbs_clean" build -x test --offline --no-daemon
```

`--offline` / `--no-daemon` 不可省（守护进程会占住旧 mod jar）。约 1 分钟。

注意：

- `build.gradle` 每次成功编译自动把 `mod_version` 末位 +1；jar 文件名/内部 version 可能落后一位，**以 jar 内实际内容为准**（可用 Python `zipfile` 读取核验）。
- 大批删源文件后先删 `build/classes`、`build/tmp`、`build/generated`，否则增量编译会留下引用方的假绿。
- 改了 `src/client/resources/**` 必须 clean build。
- 不要用 `./gradlew build`（触发在线解析）。

### 9.2 部署

实例根：`/d/E/MC/.minecraft/versions/luzhi/`。

1. **先备份**旧 jar 为 `bbs-next-<ver>.bak-<日期>`。
2. 删除 `mods/bbs-next-*.jar`；删不掉就绝不拷新 jar（同 id 双 jar = 启动失败）。不要连动 `-sources.jar`。
3. 拷入新 jar，确认 mods 里只有一个 bbs-next。
4. 不再清空整个 `bbs_editor/`：`MCEFUI.purgeCacheKeepingUserData` 只清过期资源，保留 `fx/ screenshots/ packages/ pages/`。

### 9.3 运行与官网

- 安装 MC 26.2 + Fabric Loader + Fabric API，把 jar 放 `mods/`；可选 Sodium / Iris。
- 官网与教程在 `docs/`，GitHub Pages 直接以 `docs/` 为源目录，无需构建。本地预览可用 `python -m http.server 8080` 后访问 `/docs/`。

---

## 10. 真实边界与未完成事项

这些是当前版本的诚实清单，**不是 bug 清单，也不是即将完成的承诺**：

| 项                               | 现状                    | 原因 / 边界                                                                                                             |
| ------------------------------- | --------------------- | ------------------------------------------------------------------------------------------------------------------- |
| 逐骨骼位移/旋转预览                      | 不支持                   | WebGL 把模型烘成整块 quads，骨骼列表只显示名称/可见性                                                                                   |
| 属性轨关键帧缓动/切线                     | 不支持                   | 曲线编辑器只覆盖变换通道；属性轨无缓动字段                                                                                               |
| 角色物品挂点实物显示                      | 未完成                   | MC 26.2 移除 `ItemRenderer.renderItem`；26.2 走 `ItemModelResolver` + `ItemStackRenderState` + `submitItem`，接进世界渲染是独立改造 |
| 世界录制器                           | 已删除（提交 `008af3e`）     | 只恢复"录制结果 → 编辑器动作"的转换，未恢复旧录制器                                                                                        |
| 音轨导出                            | 无                     | `AudioRenderer` 混流 WAV 未接进网页导出链路；音频只参与工程播放                                                                          |
| OBJ 模型导出                        | 当前帧快照                 | 无骨骼绑定/关键帧动画；同桶多贴图只导第一张                                                                                              |
| 全屏后处理按轨隔离                       | 做不到                   | 单 RenderTarget 全屏合成，`@appliesTo` 只是声明式提示                                                                            |
| 相机重叠交叉淡化                        | 未实现                   | 目前只打标记、取第一个匹配；`ClipContext.transition` 是帧间插值量                                                                       |
| `config/bbs/*` 旁表               | 无版本头/非原子/无备份          | 字段变更会静默丢数据，已知待改                                                                                                     |
| BBS1 ↔ NBT 类型                   | `ShortArrayType` 会丢类型 | 只用于网络/BlockState/ItemStack，不用于文件落盘                                                                                  |
| `DataStorageUtils.writeToBytes` | 异常被吞返回 `byte[0]`      | 可能写出空文件，已知待改                                                                                                        |
| 社区前端交互                          | 只接了上架/列表/下载/导入        | 点赞/评论/关注/feed/举报后端接口齐全，前端尚无调用入口                                                                                     |

### 10.1 已修复的断口（2026-11-29 核对）

- **`quickKitCapture` 漏接**：实现存在于 `quickKitAction`（`EditorBridge.java:9895-9939`），但主 `switch` 六个 `quickKit*` case 里漏了它（`:3030-3041`），前端 `editor.js:8621` 一发就落到 default 返回 unknown action——"录制转流程 / 生成动作序列"实际点不动。已补 case。
- **三个假最大化按钮**：`btnMaxAsset` / `btnMaxView` / `btnMaxTl` 在 HTML 里存在但 JS 零引用，点了没反应；连同孤儿样式 `.max-btn` 一起删除。动作编辑器 `aeDockMax` 是真接线的，保留。
- **`S('menu.save')` 显示瑕疵**：标题栏保存按钮露出未替换的模板字符串，已改为直出「保存」。
- **自检方法**：正则提取前端所有 `send('x')` / `req('x')` 与 `EditorBridge` 的 `case "x"` 做差集。当前前端 200 个 action、后端 274 个 case，差集只剩占位符 `bbsFxXxx`；`bbsFx*` 走 `BuiltinFxLoader` 二级分派，不是断口。

---

## 11. 术语表

| 术语          | 含义                                                |
| ----------- | ------------------------------------------------- |
| BBS1        | 项目自有二进制序列化格式，魔数 `BBS1`，类型 id 0…11 冻结              |
| Replay      | 影片中的角色实例，不等于轨道                                    |
| Film        | 一个场景/世界影片数据，含相机片段与 Replay 列表                      |
| Scene       | 场景级设置：光照、材质包栈、角色属性轨                               |
| Clip        | 时间轴片段（相机/动作/音频/材质/药水等）                            |
| ActionClip  | 角色内部轨道的动作片段，可由脚本/轨迹/动作组驱动                         |
| PathType    | 可注册的动作轨迹采样类型                                      |
| QuickKit    | 五类小白创作组件的统称                                       |
| WorkPackage | ZIP 作品分发包                                         |
| MCEF        | Minecraft Chromium Embedded Framework，HTML UI 承载层 |
| GLR3        | `glr3.js` 中的 three.js 渲染桥                         |
| `ri`        | Replay 在影片中的下标，用于把粒子/属性轨绑到具体角色                    |

---

## 12. 证据索引

| 主题                               | 文档                                     |
| -------------------------------- | -------------------------------------- |
| 文件格式、BBS1 类型表、落盘约束、写读对称审计        | [`FORMAT_SPEC.md`](FORMAT_SPEC.md)     |
| 轨道能力、特效五分类、输出规格、社区服务端、建模/动作/轨迹系统 | [`TRACKS_AND_FX.md`](TRACKS_AND_FX.md) |
| 官网与新手引导                          | `docs/index.html`、`docs/tutorial.html` |
| 贡献规范（代码风格、PR 规则）                 | [`CONTRIBUTING.md`](CONTRIBUTING.md)   |
| 许可与署名（MIT / PNC / 第三方）           | [`NOTICE.md`](NOTICE.md)               |
| 构建参数与依赖版本                        | `build.gradle`、`gradle.properties`     |

> 本总览是"地图"，不是"规格书"。改动实现前请读对应的规格文档和源码；新增格式或字段时，**先改规格文档再改代码**。
