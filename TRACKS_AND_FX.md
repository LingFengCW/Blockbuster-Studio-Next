# 泠瀑 · 轨道能力 / 特效脚本 / 输出规格

> 这份文档回答四个长期含混的问题：**轨道到底能放什么、特效怎么定义和输出、作品能导出成什么、怎么跟 BBS FS 拉开距离**。
> 全部结论来自源码核对（行号见括注），不是设计愿景。

---

## 〇、和 BBS FS 的关系：借鉴但不跟随

BBS FS（`Wemppy4/bbs-fs`，BBS 原版活跃 fork）走的是**专业动画师工具**路线：逐肢体动画、IK、物理、重做布局、纹理编辑器。
泠瀑走相反方向——**小白也能三步出片**的组件化创作：

| 维度 | BBS FS | 泠瀑（差异化） |
|---|---|---|
| 目标用户 | 熟悉原版的动画师 | 新手 + 快速出片的社区作者 |
| 核心能力 | 逐肢体/IK/物理 | 模板 / 流程组 / 代码控制组件 |
| 扩展方式 | 改源码 | 写文件（`bbs-n/quick/*`）或写脚本（`bbs_editor/fx/*`） |
| 分发 | mod 更新 | 作品包 / 社区服务端填 IP 共享 |

**快速创作台**（工具栏「快速创作」，命令面板可搜）五类创作包，落 `bbs-n/quick/`：

- **`template` 动画模板**：整套骨架（角色/相机引用 + 定时动作步骤），一键铺到当前作品。
- **`flow` 流程组**：一串定时动作。可从当前角色片段「录制转流程」反向生成，再用「替换角色片段」整体套回——这就是把一段录好的表演变成可复用通用动作流程。
- **`seq` 动作序列**：与 flow 同结构，语义是"生成的序列"；「生成动作序列」从当前角色片段产出，同样能一键套回。
- **`ctrl` 代码控制组件**：一段 JavaScript，`emit(ri, key, tick, value)` 批量生成角色属性关键帧（写进 `Scene.actorPropTracks`），适合规律运动/参数化形变。
- **`env` 环境光源配置器**：一组时间/太阳/环境/雾/阴影/泛光快照，套用即写成 `Scene.propTracks[0]` 关键帧，同时设为场景默认 `Scene.light`。

格式：统一 `format=bbs-quickkit` / `version=1` 头（`QuickKit.java`），原子写盘。文件选择全部走屏内浮层，不用系统对话框（CEF OSR 限制）。
**边界**：流程组/动作序列引用的是动作库里的绝对 id；引用的动作被删后套用会跳过那一步，不会报错中断。

---

## 一、轨道能力表（每条轨能放什么）

时间轴上的"轨"不是一个统一类型，而是 6 类彼此独立的容器（`EditorBridge.java:1181-1243`、`editor.js:1601-1649`）。

| 轨 kind | 中文名 | 能放什么 | 不能放什么 | 数据落在哪 |
|---|---|---|---|---|
| `replay` | 角色轨 | ActionClip（动作块：聊天/命令/脚本/动作组），可拖角色定义 | 关键帧直接块、特效块 | `Replay.actions`（Clips） |
| `camera` | 相机轨 | CameraClip（idle/dolly/path/keyframe/tracker） | 角色、动作 | `Film.camera`（Clips） |
| `audio` | 音频轨 | 音频素材（`assets/audio/*.ogg` / `.wav`）→ `AudioClip`；点击定位、右键删除 | 视频/图片/其他 clip | `Film.camera` 里的 `AudioClip`（不另建存储域） |
| `props` | 场景属性轨 | 整帧光照快照（LightKeyframe：时间/太阳/环境/雾/色调/泛光） | 单属性关键帧、资源 | `Scene.propTracks` → 索引里的 Gson 串 |
| `packs` | 材质包轨 | 材质包栈（PackKeyframe = 包名列表） | 其他 | `Scene.packTracks` → Gson 串 |
| `actorProp` | 角色属性轨 | 单个 float 属性关键帧（检视面板属性右侧 ◆） | vec3/color/enum 的完整值（只取第一分量/非数字归零） | `Scene.actorPropTracks`（按 ri 下标绑定） |

### 已删除的假功能（2.1.354）

`blendMode` / `opacity` / `matteSource` / `matteMode` 四个检视面板控件已经从 UI 删除。全仓核对证据：这四个字段只出现在 UI 构建、EditorBridge 分派、`TrackProp`/`TrackPropStore` 存储层，**没有任何渲染消费点**——调了不会改变画面。数据字段本身保留以兼容旧存档读取，但不再给用户"能调"的假象。

### 角色物品挂点的真实边界

`.bsa` 的 `items_main` 挂点表（骨骼名 + 位移/旋转/缩放）数据链完整：右键角色定义可加挂点、写进文件、`ModelInstance` 读取、`ModelFormRenderer.renderItems` 摆到骨骼矩阵上。
**但 MC 26.2 移除了 `ItemRenderer.renderItem` / `getItemRenderer` 等 API，当前 `renderItems` 只摆矩阵、没有把物品几何真正画出来**（`ModelFormRenderer.java:478-519`）。26.2 的物品走 `ItemModelResolver` + `ItemStackRenderState` + `submitItem` 路径，接进世界渲染（非 GUI）是独立的改造，未完成。因此现在挂点能存能改，**物品不会出现在角色手上**。

**关键澄清（用户最常问的）**：

- **一个 Replay ≠ 一条轨道**。Replay 永远在 `film.replays` 里；"在轨道上"由 `TrackOrderStore` 的有序 id 列表决定（`TrackOrderStore.java:17-30`）。同一角色还能在子时间轴展开 `key / material / potion / 插件泳道` 四条泳道。
- **`pose.bones.<bone>` 不是一条轨**，是 `FormProperties` 里通道 id 的字符串约定（`PerLimbService.java:7-15`），值类型是 `POSE_TRANSFORM`。
- **片段子类型可插拔**：相机/动作片段在 `BBSMod.java:510-553` 的 `MapFactory` 注册；关键帧值类型在 `KeyframeFactories.FACTORIES` 注册。但**新增一等轨道**要在 Java 状态构建、JS 渲染、拖拽矩阵、请求分派、持久化五处硬编码——现阶段不支持脚本新增一等轨。

### 过渡算什么

代码里没有"过渡特效"类。用户说的过渡对应两个东西：

1. **Envelope（包络）**：挂在 `Clip` 上的淡入/淡出权重曲线（`Envelope.java:17-104`），三种 mode，曲线支持线性/sine/quad/cubic/elastic/bounce 等。UI 只暴露 `fadeIn/fadeOut`（标为 blendIn/blendOut）。它是**片段的混合权重，不是特效**。
2. **ClipContext.transition**：帧间插值量（`ClipContext.java:18-22`）。相机重叠目前只打标记、取第一个匹配，没有真正的交叉淡化。

`TrackProp.blendMode` 有 UI 和白名单，但**没有任何渲染消费点**——存了不生效，别指望它做混合。

---

## 二、特效：5 种互不相干的东西

"特效"在这份代码里指 5 类完全不同的实现，别混为一谈：

| 类别 | 载体 | 作用目标 | 能否进 Film | 输出 |
|---|---|---|---|---|
| 后处理 shader | `bbs_editor/fx/*.frag` + `BBS.setGlsl` | 整屏全屏合成 | 否（session 变量） | 预览画面 + 视频 |
| 网页粒子 | `BBS.effects/emitters/particles` | 挂选中角色当前位置 | 否（页面临时数组） | 仅预览 |
| Java 粒子方案 | `ParticleScheme` / `ParticleSettings` | 资源包粒子资产 | 可（关键帧通道） | 游戏内世界 |
| 材质块/药水块 | `MaterialClip` / `PotionClip` | 按 tick 改角色外观/状态 | 是（Replay 子块） | 预览 + 游戏内 |
| 脚本动作 | `ScriptActionClip`（Rhino ES6） | 播放时执行 JS 改角色 | 是（Replay.actions） | 预览 + 游戏内 |

### 特效脚本格式（本轮新增）

后处理特效已经是**可编辑的脚本文件**：`<gameDir>/bbs_editor/fx/*.frag`。头部声明决定它针对哪类轨道：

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

- `@appliesTo` 可选值：`global / camera / replay / props / packs / actorProp`，逗号分隔，`all` 或 `*` 表示全部。
- 语义是**声明这个特效针对哪类轨道**（UI 列表标注 + 当前轨道不匹配时提示），**不是"只对某轨渲染"**——后处理是单 RT 全屏合成，技术上做不到按轨隔离，这里不撒谎。
- 编辑器工具栏「特效」打开工作区：列文件、勾选作用轨道、编辑 GLSL、保存并启用、删除、"不用特效（原版）"。
- 可用 uniform：`vUV / uSrc / uTexel / uTone / uBloom`。必须写 `gl_FragColor`。空文件 = 回退基线后处理。

---

## 三、输出：到底能导出什么

| 输出 | 入口 | 格式 | 现状 |
|---|---|---|---|
| 视频 | 视口「导出视频」 | WebCodecs H.264 MP4 | **可用**；无音轨。MediaRecorder WebM 为回退 |
| 截图 | 视口「截图」 | PNG | **已修复**：抓页面预览 canvas（含特效），落 `bbs_editor/screenshots/` |
| 脚本 JSON | 动作编辑器「导出为文件」 | `.json` | 可用 |
| 相机 | 右键菜单 | `.cambbs` / `.camgrp` | 可用（BBS1 二进制） |
| 场景 / 序列 | 命令面板「导出场景文档 / 导出序列文档」 | `.scenebbs` / `.seqbbs` | **本轮补上 UI 入口**（原先只有 Java API） |
| 角色包 | 角色右键「放入背包」 | 背包 document | 可用；**连角色属性关键帧一起带走** |
| 作品包 | 命令面板「导出 / 导入作品包」 | `.zip` | **已接 UI**：导出到并读取 `<gameDir>/bbs_editor/packages/` |
| 3D 模型 | 命令面板「导出 3D 模型（OBJ + MTL）」 | `.obj` + `.mtl` + 贴图 `.png` | 当前帧几何快照（已应用角色变换），**含贴图**：有纹理的桶落 PNG，MTL 写 `map_Kd` |
| GIF | 命令面板「导出视频并转 GIF」 | `.gif` | 先出 MP4，再调 ffmpeg 两遍调色板法转 GIF |
| 音轨 | — | — | **仍无音频导出**：AudioRenderer 的混流 WAV 未接进网页导出链路；音频只参与工程播放 |

**关于 3D 模型的边界**：导出的是 `models/world/blocks/extra` 四个桶里所有烘焙 quad 的**当前帧快照**，逐顶点应用 `mesh.matrixWorld`，所以拖动后的姿态会被如实写入。它**不含骨骼绑定和关键帧动画**——本项目是时间轴动画编辑器，不是建模器；要保留动画请导出视频或工程数据。同一桶有多个不同贴图时只导出第一张，MTL 只为真实落盘的 PNG 写 `map_Kd`，不猜、不指向空文件。

**关于音频轨**：素材文件放在 `<assetsFolder>/audio/`（`AudioReader` 只支持 `.ogg` 和 `.wav`，`.mp3` 不会被列出）。拖到时间轴底部音频轨即创建 `AudioClip`，写进 `film.camera` ——不新建存储域，因此不会与相机片段双写漂移。播放由两套已存在的机制驱动：游戏内走 `AudioClientClip.manageSounds`，编辑器预览走 `EditorBridge.audioPreview`（经 OpenAL，按播放头相对秒数 seek）；暂停或拖出片段区间立即停声。右键 clip 删除会同时 `SoundManager.stop`。这条路不产出音频文件。

**关于 GIF**：ffmpeg 查找顺序为 `BBS_FFMPEG` 环境变量 → `<gameDir>/bbs_editor/ffmpeg.exe` → `D:/DEV/ffmpeg/ffmpeg.exe` → PATH。转换在独立线程执行，完成后屏内提示；未找到 ffmpeg 时明确报错，不会静默失败。输出 12fps / 宽 480（等比、偶数高），MP4 原件保留。

---

## 四、角色剥离（本轮改动）

一个可复用角色横跨 6 个存储域：Replay 实例、`.bsa` 定义、`.bsm` 模块、材质/资源、4 个 `(filmId,replayId)` 旁表、场景级 `actorPropTracks`。

- 现有操作：角色右键「放入背包」→ 跨作品「导入到本作品」，导出整个 Replay（form+keyframes+actions）。
- **本轮修复**：背包导出现在把该角色的 `actorPropTracks` 一起写进 document（`_bbs_actor_props`），导入时按新下标重绑定——历史上这部分会静默丢失。
- **本轮修复**：删除角色后重映射所有 `actorPropTracks.ri`（`Scene.onReplayRemoved`），撤销时反向复原（`onReplayRestored`）——否则删一个角色，后面所有角色的属性关键帧会错位到相邻角色身上。

---

## 五、社区服务端（本轮改动）

社区后端**已经存在**：`store-server/` 是零依赖 Node + `node:sqlite` REST 服务（正版 MC 登录、模板 CRUD、点赞评论、关注、feed/search、举报）。客户端也有完整 HTTP 发布/浏览链路，地址读 `config/bbs-n/store.json` 的 `url`——**玩家自己填服务器 IP 即可**。

- **本轮修复**：`__bbsStoreImport` 下载闭环（页面 base64 → Java 按 `.bsa/.bsi/.bsm/.bsac` 落库 + reload）。之前能下载但进不了素材箱。
- **本轮修复**：服务端 CORS + OPTIONS 预检，跨 IP 的 MCEF `fetch` 不再被同源策略拦。
- **部署时你要做的**：把 `store-server/` 放公网机器，`node src/server.js`；改 `config.json` 的 `publicBase` 为你的地址、`admins` 填你的 MC UUID，生产环境把 `devBypass` 设 `false`，必要时填 `corsOrigin` 收紧来源。

---

## 六、新增格式/扩展点的强制流程

1. **新关键帧值类型**：在 `KeyframeFactories.FACTORIES` 注册工厂，写清 `type` 标签。
2. **新片段子类型**：在 `BBSMod` 的 `MapFactory` 注册。
3. **新特效**：在 `bbs_editor/fx/` 放 `.frag`，写头部 `@name/@kind/@appliesTo`，工具栏「特效」里启用。
4. **新一等轨道**：需同时改 Java 状态构建、JS 渲染、拖拽矩阵、请求分派、持久化五处——现阶段不建议脚本扩展。
5. **任何新文件格式**：写 `format` + `version` 头，接 `FormatHeader` 校验，更新 `FORMAT_SPEC.md`。

---

## 七、建模 / 父对象 / 蒙版 / 表情 / 角色特效（各自独立，不合并）

这五项是**五个独立功能**，各有自己的入口与数据，不共用一个弹窗：

| 功能 | 入口 | 数据落点 | 说明 |
|---|---|---|---|
| 建模（方块） | 左侧「模型层级」+ 右侧「模型属性」 | `assets/models/custom/<id>/studio.json` | 组 / 方块增删改、坐标尺寸旋转、16 色调色板 |
| 父对象 | 「模型属性」的父对象下拉 | 同上 `groups[].parent` | 编译进 `model.bbs.json` 的 parent，真实影响层级变换 |
| 3D 蒙版 | 「蒙版」面板第一个标签 | 同上 `mask3d[]` | source 组盖住 target 组；被盖的几何只从编译产物摘掉，studio.json 保留，清除即还原 |
| 通用 2D 蒙版 | 「蒙版」面板第二个标签 | 同上 `mask2d`（PNG dataURL） | 用 alpha 裁切预览画布，关掉即恢复 |
| 眨眼表情 | 「表情预设」面板 | `Scene.actorPropTracks` 的 `blink` 轨 | 只写关键帧，不改动原眼睛模型；渲染后端按 blink 压扁 Y 轴 |

- 编译产物 `model.bbs.json` + `model.png` 供 CubicModelBakery 与网页 WebGL 预览共同读取；保存后自动 reload 模型并刷新预览。
- 建模四面板是停靠面板（`__bbsDock.register`），由工具栏「建模」按钮统一显隐，可各自拖到左/右侧栏。
- 特效**不并入建模**：后处理 `.frag` 仍走「特效」工作区（全屏合成，`appliesTo` 是声明式提示，不撒谎说能只作用某轨）；粒子特效走「特效」浮层，现在每个发射器记录 `ri`，每帧按绑定角色当前位置重算发射点，角色移动特效跟着走，并可「只清当前角色」。

### 新 action（EditorBridge）

`studioList` / `studioRead` / `studioSave` / `studioDelete` / `studioApply` / `studioReload`，回执 `window.__bbsStudioResult`。
`dropActor` / `placeActor` 此前函数存在但主 switch 未接线（拖角色到时间轴无反应），本轮补上 case。

---

## 八、动作绑定 / 录制转动作 / 模块自描述 / 过渡脚本（本轮）

| 能力 | 入口 | 数据落点 | 真实边界 |
|---|---|---|---|
| 动作绑重复 | 动作检查器「重复」 | ActionClip.loopCount（-1 无限 / 0 无 / N 次） | localTick 重映射后传给子类，真生效 |
| 动作绑曲线 | 动作检查器「曲线」 | ActionClip.ease | linear/easeIn/easeOut/easeInOut/bounce，作用于片段进度 |
| 动作绑位置 | 动作检查器「位置绑定」 | bindMode( none/replay/bone ) + bindTarget + offset | 提供 resolveBindPosition 供子类用；UI 已接 |
| 录制转动作 | 快速创作台「轨迹转动作」 | RecordedPathActionClip（recorded_path） | 复制角色已录 x/y/z/yaw 关键帧成片段 |
| 模块自描述 | 工具栏「模块」 | .bsm 的 values（key/label/type/default/min/max/group/description/options） | reload 时自动注册到检视面板，鼠标改后写 config.module.<id>.<key>，脚本用 bbs.getModuleValue 读 |
| 动作组过渡脚本 | 动作组检查器 | ActionGroup.transitionScript | 相邻子动作有空隙时执行，注入 tick/duration/gap/prev/next/actor/player |
| 骨骼/肢体列表 | 角色属性面板 | 模型 getOrderedGroups() 真实 group | 仅显示名称/可见性；逐肢体位移预览不支持（模型烘成整块 quads），不摆假控件 |
| 曲线编辑器 | 角色属性「变换」标题「曲线」按钮 | 变换通道关键帧（interp + lx/ly/rx/ry） | 仅覆盖变换通道；属性轨关键帧无缓动字段，未接 |

世界录制功能在提交 008af3e 被整包删除，当前无世界录制入口；本轮只恢复「录制结果（角色轨迹关键帧）→ 编辑器动作」的转换能力，未恢复旧录制器。

---

## 九、可扩展轨迹系统（本轮）

动作片段现在能描述"从哪走到哪、怎么走"，轨迹类型由注册表提供，贡献者可加类型而不改前端。

| 能力 | 入口 | 数据落点 | 说明 |
|---|---|---|---|
| 轨迹动作 | 新建动作 →「轨迹动作」 | `PathActionClip`（`path_follow`） | 拖进角色内部轨道，检查器调起点/终点/朝向；播放时按轨迹采样并真正移动演员与假玩家 |
| 起点到终点 | 轨迹类型「起点到终点」 | `fromX/Y/Z`、`toX/Y/Z`、`yawFrom/YawTo` | 线性插值，带缓动 |
| 关键点轨迹 | 轨迹类型「关键点轨迹」 | `keysJson`：`[{tick,x,y,z,yaw},...]` | tick 为片段局部帧，按帧插值；解析结果按源串缓存 |
| 录制轨迹 | 轨迹类型「录制轨迹」+ 检查器「从录制填入」 | 同上 `keysJson` | 把当前角色已录的 x/y/z/yaw 写进关键点，类型自动切 `keys`，写入后仍可微调 |
| 脚本轨迹 | 轨迹类型「脚本轨迹」 | `pathScript` | Rhino 注入 `t/progress/duration/path/clip/fromX..toZ/anchorX..Z`；用 `path.set(x,y,z,yaw)` 或 `path.pos(x,y,z)` 决定位置 |
| 脚本缓动 | 动作检查器「曲线」→「脚本定义」 | `ActionClip.easeScript` | 注入 `t/duration/clip`，返回 0~1 作为重映射进度；非空时覆盖预设曲线；编译结果按源串缓存 |
| 旋转轴心/锚点 | 轨迹检查器「旋转轴心/锚点」 | `pivotMode`（none/anchor/replay/custom）+ `pivotX/Y/Z` + `anchorX/Y/Z` | anchor 模式起点贴锚点、终点按 yaw 绕锚点转；replay 模式跟随另一角色当前位置 |

- 注册表：`lingfeng.bbsnext.paths.PathRegistry.register(PathType)`。内置 `straight/keys/recorded/script`；`toJson()` 推给前端下拉，贡献者注册后编辑器自动出现新选项，无需改 JS。
- 写入桥接：`aeSetPathField`（统一字段写入）、`aeSetEaseScript`、`aeRecordToPath`（录制→选中轨迹动作）；后端 `buildActionEditorState` 输出 `pathTypes` 与全部轨迹字段。
- 边界：轨迹移动的是**整个角色**，不是逐骨骼；逐肢体位移仍受 WebGL 整块 quads 限制（见第八节）。未知轨迹类型回退到直线，不打断播放；脚本报错写日志并回退原进度。
