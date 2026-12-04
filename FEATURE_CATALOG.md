# Rimeflow（泠瀑）· 功能全集（逐项）

> 本文做到「每一个功能」：界面上每个可点的东西、后端每个分派点、每个面板字段、每个数据对象、每种文件格式、每个扩展点，逐条列出。
> 行号基于工作树 `2.1.366`。相关文档：[总览](PROJECT_OVERVIEW.md) · [操作手册](USER_GUIDE.md) · [格式规格](FORMAT_SPEC.md) · [轨道与特效](TRACKS_AND_FX.md)。
>
> 阅读约定：`send('xxx')` 表示前端通过 console 通道发一个 action 给 Java；`→` 后面是 Java 侧真实调用的处理函数。
> 「页面本地」表示不经过后端、只改前端状态或 DOM。所有行号均可在对应文件直接定位。

---

## 目录

0. [怎么读这份文档](#0-怎么读这份文档)
1. [界面入口逐项：点哪里会发生什么](#1-界面入口逐项点哪里会发生什么)
2. [后端 action 全集：243 个分派点](#2-后端-action-全集243-个分派点)
3. [面板与弹窗逐项：字段与按钮](#3-面板与弹窗逐项字段与按钮)
4. [数据对象字段逐项](#4-数据对象字段逐项)
5. [文件格式逐项](#5-文件格式逐项)
6. [扩展点逐项：贡献者能加什么](#6-扩展点逐项贡献者能加什么)
7. [边界、未接项与诚实说明](#7-边界未接项与诚实说明)

---

## 0. 怎么读这份文档

编辑器是一个 MCEF 内嵌 HTML 页面 + Java 后端的服务结构：

```
editor_ui.html / editor.css / editor.js / dock.js / glr3.js
        │  console.log('BBS_ACTION:{...}')
        ▼
MCEFUI.installJsQuery()  →  EditorBridge.handle(action, req)
        │
        ├─ 改 Film / Scene / Replay / ActionClip（内存模型）
        ├─ 落盘 bbs-n/、bbs_editor/（JSON / BBS1 / zip）
        └─ pushXxx() 回推页面状态 → renderAll()
```

三条硬规则，贯穿全文：

1. **推送分次**：Java 分几次把数据推给页面，页面**绝不"缺省即清空"**——只有显式 `[]` 才清（否则分次推送会把前一批冲掉）。
2. **坐标是物理像素**：MCEF `deviceScaleFactor` 恒 1.0，页面用 `MCEFUI.scale()/toView()` 换 GUI×guiScale，不在 CSS 里换算。
3. **DOM 引用显式取**：`#widgetPool` 这类 `display:none` 容器里的元素，MCEF 不建隐式全局，所有引用必须 `document.getElementById(...)`。

---

## 1. 界面入口逐项：点哪里会发生什么

### 1.1 顶部菜单（`editor_ui.html:23-62`）

统一由 `[data-a]` 委托派发（`editor.js:4565`）；`data-panel` 走面板开关（`editor.js:9153-9176`）。

| 菜单 | 项 | 触发 | 实际效果 |
| --- | --- | --- | --- |
| 文件 | 保存 | `send('save')` | Java `save()` 原子写当前作品 |
| 文件 | 新建场景 | `openCreateModal('newScene')` → `send('newScene')` | 建 `Scene`，落 `bbs-n/` |
| 文件 | 新建角色 | `openCreateModal('newCharacter')` → `send('newCharacter')` | 建 `ActorDefinition` + 角色轨 |
| 文件 | 退出编辑器 | `tryCloseEditor()` → `send('closeEditor')` | 关叠层、恢复 MC 输入 |
| 编辑 | 撤销 / 重做 | `send('undo')` / `send('redo')` | Java 历史栈回退/前进 |
| 视图 | 跟随 / 自由 / 轨道 / 第三人称 | `send('setCameraMode',{mode:0/1/2/4})` | 改 MC 相机 POV（`EditorBridge:2770`） |
| 轨道 | 演员控制 | `send('toggleControl')` | 切换角色由玩家输入控制还是编辑器控制 |
| 轨道 | 删除选中剪辑 | `send('clipOp',{op:'delete',index:-1})` | 删当前选中片段 |
| 窗口 | 预览播放 | `send('togglePlay')` | 时间轴播放/暂停（非"进世界"） |
| 窗口 | 动作编辑器 / 特效工作区 / 快速创作台 / 建模面板组 / 模块参数 | `data-panel` → `openers` | 显隐对应面板，不改数据 |
| 窗口 | 重置面板布局 | 清 `localStorage` + `applyWorkspace('preview')` | 恢复默认 dock 尺寸 |
| 帮助 | 新手引导 / 快捷键一览 / 教程文档 / 命令面板 | 本地函数 | 只开浮层，不发 action |

### 1.2 精简工具栏（`editor_ui.html:64-81`）

| 控件 id | 功能 | 触发 |
| --- | --- | --- |
| `btnToStart` / `btnPlay` / `btnToEnd` | 回到开头 / 播放暂停 / 跳到结尾 | `setCursor{tick:0}` / `togglePlay` / `setCursor{tick:duration}` |
| `btnUndo` / `btnRedo` | 撤销 / 重做 | `undo` / `redo` |
| `tbAction` | 打开动作编辑器 | `openActionEditor{index:selectedChar}` |
| `wsSeg` 三按钮 | 工作区预设：动画 / 剪辑 / 预览 | 页面本地 `applyWorkspace()`，改 `--left-w`/`--bottom-h` 并持久化 |
| `wsReset` | 重置布局 | `applyWorkspace(null)` |
| `tbFx`（JS 动态插入） | 特效工作区 | `bbsOpenFx` |
| `tbQuick`（JS 动态） | 快速创作台 | `bbsOpenQuick` |
| `tbStudio`（JS 动态） | 建模面板组 | `bbsOpenStudio` |
| `tbModule`（JS 动态） | 模块参数 | `bbsOpenModules` |

工作区默认尺寸：`animation=[300,200]`、`editing=[238,330]`、`preview=[186,168]`（`editor.js:4973`）；每个预设的分隔条尺寸单独记在 `bbs_ws_sizes`。

### 1.3 视口工具条（`editor_ui.html:113-135`）

| 控件 | 功能 | 类型 |
| --- | --- | --- |
| `vpPlay` / `vpToStart` / `vpToEnd` | 播放 / 头 / 尾 | `togglePlay` / `setCursor` |
| `vpShot` | 截图 | `window.bbsCapturePreview()` → `previewShot{data}` → 落 `bbs_editor/screenshots/*.png` |
| `vpExport` | 导出视频（默认 30fps MP4） | `bbsExportVideo` → `exportAnim` + `videoBegin/Chunk/End` |
| `vpCamReset` | 复位相机 | 页面本地清 `GLR.camClip` |
| `clipNone/Rect/Circle` | 剪切蒙版形状 | 页面本地改 `#vpMask` 覆盖层，**不 send** |
| `gizmoBar [data-gm]` | 手柄：关/角度/旋转/移动 | 页面本地 `gizmoSetMode(0/1/2/3)` |
| `#vpPh` "暂无预览内容" | 占位提示 | 仅当 `activeScene` 与 `activeSequence` 都为空时出现 |

### 1.4 时间轴工具条（`editor_ui.html:141-175`）

| 控件 | 功能 | 类型 |
| --- | --- | --- |
| `tlNewSeq` / `tlRenameSeq` / `tlDelSeq` | 新建 / 重命名 / 删除序列 | `newSequence` / `renameSequence` / `deleteSequence`（删除有确认弹窗） |
| `tlKfAllL/R/Apply` | 全部关键帧左移/右移/应用 | `shiftAllKeyframes{tick:-1/1/n}` |
| `tlZoomIn/Out/Slider/Fit` | 缩放 | 页面本地 `zoomClamp()`，上限 `ZOOM_MAX=8` |
| `tlSnap` | 吸附开关 | 页面本地；吸附粒度 1/16 格 / 15° |
| `tlSplit` | 在播放头拆分 | `clipOp{op:'split'}` |
| `tlAddMarker` | 加标记 | 页面本地 `addMarker()`，标记右键删除 |

### 1.5 右键菜单逐项（13 张，`editor_ui.html:241-363`）

| 菜单 id | 触发对象 | 菜单项 → action |
| --- | --- | --- |
| `assetCtx` | 素材箱空白处 | 新建项→场景/序列/角色/物品/相机（`newScene`/`newSequence`/`newCharacter`/`newItem`/`newCamera`）；保存作品 `save`；关闭编辑器 `closeEditor` |
| `actorDefCtx` | 角色定义 | 编辑信息、加挂点（本地 `data-act` 处理） |
| `clipCtx` | 片段 | 拆分 `clipOp{split}`；删除 `clipOp{delete}`；演员控制 `toggleControl` |
| `charCtx` / `charPanel` | 角色项本体 / 右下角 `▾` | 角色类型→关键帧/动作/回放 `setCharacterType`；关键帧路径、动作编辑器 `openActionEditor`；新建动作 `newAction`；装配 `openEquip`；放入背包 `toBackpack`；删除 `deleteReplay` |
| `camCtx` | 相机 | 轨道上选中 `clipOp{select}`；重命名 `renameCamera`；导出 `.cambbs` `exportCameraFile`；放背包 `toBackpack`；删除 `deleteCamera` |
| `camGroupCtx` | 相机组 | 重命名 `renameCameraGroup`；导出 `.camgrp` `exportCameraGroupFile`；放背包；删除 `deleteCameraGroup` |
| `clipGroupCtx` | 多选片段 | 打包成相机组 `createCameraGroup`；含非相机时显示禁用提示 |
| `itemCtx` | 物品 | 放入背包 `toBackpack`；删除 `deleteReplay` |
| `trackCtx` | 已上轨的角色轨 | 移除轨道（保留角色）`unplaceActor`；删除角色 `deleteReplay` |
| `bagCtx` | 背包项 | 导入到本作品 `fromBackpack`；从背包删除 `deleteBackpackItem` |
| `sceneCtx` | 场景 | 打开 `openScene`；删除 `deleteScene` |
| `seqCtx` | 序列 | 进入 `enterSequence`；删除 `deleteSequence` |
| `actGroupCtx` | 动作组 | 添加到当前角色 `agAddToChar()` → `addActionGroup`；编辑信息 `agEditMeta()` → `setActionGroupMeta` |

> `trackCtx` 曾因未被通用绑定数组收录而成为死按钮，现已修复（`editor.js:4509/4513`）。所有右键菜单统一走 `showMenu()`，点击别处由 `hideMenus()` 关闭。

### 1.6 命令面板逐项（`editor.js:5030-5074`，Ctrl+K）

共 44 条，每条都能被搜索（中英文关键词 `kw`）；最近使用会记住。

| 命令 | 快捷键标注 | 行为 |
| --- | --- | --- |
| 播放 / 暂停 | 空格 | `togglePlay` |
| 回到开头 / 跳到结尾 | Home / End | `setCursor` |
| 逐帧后退 / 前进 | ← / → | `setCursor` |
| 新建场景 / 角色 / 相机 / 序列 | — | 对应 `openCreateModal` |
| 保存作品 | Ctrl+S | `save` |
| 撤销 / 重做 | — | `undo` / `redo` |
| 打开动作编辑器 | — | `openActionEditor` |
| 在播放头拆分剪辑 | Shift+S | `clipOp{split}` |
| 手柄：移动 / 角度 / 旋转 / 关闭 | — | `gizmoSetMode(3/1/2/0)` |
| 删除选中剪辑 | Del | `clipOp{delete,index:-1}` |
| 截图导出 | — | `bbsCapturePreview()` |
| 导出 3D 模型（OBJ+MTL） | — | `bbsExportModel()` |
| 导出视频并转 GIF | — | `bbsExportVideo{gif:true, fps:20}` |
| 导出场景文档 / 序列文档 | — | `exportProjectDoc{kind:scene/sequence}` |
| 导出作品包 / 导入作品包 | — | `workPackageExport` / `workPackageList` |
| 添加时间轴标记 | M | `addMarker()` |
| 放大 / 缩小时间轴 | = / - | `zoomClamp()` |
| 适应窗口 | — | `zoomToFit()` |
| 切换吸附 | S | 页面本地 `snapEnabled` |
| 工作区：动画 / 剪辑 / 预览 | — | `applyWorkspace()` |
| 重置面板布局 | — | `applyWorkspace(null)` |
| 新手引导 / 快捷键一览 / 教程文档 | — | 本地浮层 |
| 退出编辑器 | — | `closeEditor` |
| 特效工作区 / 快速创作台 / 建模 / 模块 | — | `bbsOpenFx/bbsOpenQuick/bbsOpenStudio/bbsOpenModules`（`editor.js:9111` 追加） |

> 标注为 `S` / `Del` 的命令**只能从命令面板点**，键盘处理器没有这两个键的分支（`editor.js:5698-5718`）；真实键盘接线见下节。

### 1.7 真实键盘接线（`editor.js:5698-5718`）

| 键 | 行为 |
| --- | --- |
| `Esc` | 关右键菜单 → 关命令面板 → 关教程；都无可关时 `closeEditor` |
| `Ctrl+K` | 命令面板开关（含输入框内） |
| `Ctrl+S` | 保存（同时拦浏览器原生保存） |
| `空格` | 播放/暂停 |
| `←` / `→` | 逐帧后退/前进 |
| `Home` / `End` | 跳到头/尾 |
| `=` / `-` | 时间轴缩放 |
| `M` | 加标记 |
| `A` | 选中片段对齐到播放头（同轨按序首尾相接，避免重叠） |
| `Shift+S` | 拆分选中片段 |

不存在（曾有文档误写、现已从快捷键表移除）：`F2` 截图、`K` 打帧、单独 `S` 吸附、`.` 解除伪装。

### 1.8 拖拽映射（`editor.js:5682-5695`，自定义拖拽替代原生 DnD）

| 拖什么 | 落哪里 | 发出 action |
| --- | --- | --- |
| 角色/实体/粒子/物品 | 视口 | `addToCurrent{type,id}` |
| 角色/实体/粒子/物品 | 时间轴（已上轨） | `dropActor{replayId,targetReplayId}` |
| 角色/实体/粒子/物品 | 时间轴（未上轨） | `placeActor{replayId,targetReplayId}`，落点在两轨之间插入 |
| 音频 | 音频轨 | `audioAddClip{file,tick,duration}` |
| 相机 | 相机轨 | `dropCamera{id,tick}` |
| 动作组 | 角色轨 | `addActionGroup{id,replayId,tick}` |
| 角色定义 / 物品定义 | 任意 | `useActorDef` / `useItemDef` |
| 轨道（replay） | 角色轨 | `reorderTrack{replayId,targetReplayId}` |
| 动作库卡片 | 视口 | `actionQuickAdd{preset}`（一步建角色+动作+预览） |

---

## 2. 后端 action 全集：243 个分派点

入口 `EditorBridge.handle()`（`EditorBridge.java:1962`），从 JSON 字段 `a` 取 action，主 switch 至 `3393`。下表按功能分组，行号是 `case` 标签所在行。

### 2.1 工程、场景与基础（`EditorBridge.java`）

| action | 行 | 参数 | 处理 / 效果 |
| --- | --- | --- | --- |
| `openScene` | 1988 | `id` | 打开已有场景 |
| `createScene` / `newScene` | 2030 / 2094 | `name`,`world` | 新建场景并写入 |
| `deleteScene` | 2742 | `id` | 删除场景 |
| `createSequence` / `newSequence` | 2036 / 2097 | `name` | 新建序列 |
| `deleteSequence` | 2745 | `id` | 删除序列 |
| `renameSequence` | 2754 | `id` | 改名 |
| `enterSequence` | 3026 | `id` | 进入序列编辑 |
| `save` | 2018 | — | 保存当前作品 |
| `undo` / `redo` | 2021 / 2024 | — | 历史栈回退/前进 |
| `closeEditor` | 2027 | — | 关闭编辑器叠层 |
| `setLanguage` | 2339 | — | 切换界面语言（zh_cn/en_gb 等） |
| `addToCurrent` | 3106 | `type`,`id` | 把素材加到当前作品 |
| `getPageLayout` / `setPageLayout` | 2240 / 2243 | 布局 JSON | 插件页面布局读写 |
| `requestProperties` | 2236 | — | `PropertyRegistry.toJson()` 推给页面 |
| `setEditorPref` | 2013 | `key`,`value` | 编辑器偏好 |
| `viewportMetrics` | 2088 | `topFrac`,`leftFrac`,`bottomFrac` | 记录视口分割比例 |
| `setWebglActive` | 2258 | `on` | WebGL 开关（单入口网关） |
| `pointerOwner` | 2261 | `html` | 指针归属切换（Java 相机 vs HTML） |
| `webglRequestModels` / `webglRequestEnv` / `webglRequestWorld` | 2189/2192/2195 | — | 分块推 WebGL 数据（models/env/world） |
| `webglSetEnv` | 2212 | env 对象 | 设置预览环境 |
| `setStoreUrl` | 2265 | `url` | 写 `config/bbs-n/store.json`，热更新 |
| `dialog` / `dialogResult` / `dialogOpened` | 3115/3118/3121 | — | Java 侧对话框桥 |
| `updateNow` / `dismissUpdate` | 3112 / 3124 | — | 更新提示 |
| `tourDone` | 2198 | — | 新手引导完成标记 |
| `__jsError` / `__click` / `__tour` / `__devtools` | 3129/3135/3140/2635 | 诊断字段 | 前端上报到 Java 日志 |

### 2.2 角色、物品与演员定义

| action | 行 | 参数 | 处理 / 效果 |
| --- | --- | --- | --- |
| `createCharacter` / `newCharacter` | 2045 / 2100 | — | 新建角色 |
| `createItem` / `newItem` | 2042 / 2776 | `id` | 新建物品 |
| `createCamera` | 2033 | `name` | 新建相机 |
| `createParticle` / `newParticle` | 2039 / 2773 | `name` | 新建粒子方案 |
| `createActorDef` | 2051 | `name`,`model`,`author`,`appearanceType` | 创建角色定义 |
| `useActorDef` / `useItemDef` | 2048 / 2074 | `id` | 使用定义 |
| `importVanillaItem` | 2077 | `id` | 导入原版物品 |
| `setActorDefMeta` / `renameActorDef` | 2057 / 2060 | `id`,`name` | 定义元数据 |
| `addActorSlot` | 2080 | — | 加挂点槽 |
| `focusCharacter` | 2118 | `id`,`index` | 聚焦角色 |
| `setCharacterType` | 2638 | `index`,`type` | 关键帧/动作/回放角色切换 |
| `setCharacterMasked` | 2643 | `index`,`masked` | 蒙版开关 |
| `deleteReplay` | 2648 | `replayId`,`index` | 删除角色轨 |
| `reorderTrack` | 2654 | `replayId`,`targetReplayId` | 轨道重排 |
| `setTrackFlag` | 2665 | `replayId`,`flag`,`value` | 轨道标记（锁定/静音等） |
| `dropActor` / `placeActor` | 2671 / 2672 | `replayId`,`targetReplayId` | 上轨 / 插入到间隙 |
| `unplaceActor` | 2685 | `replayId` | 移除轨道保留角色 |
| `setTrackProp` | 2688 | `replayId`,`prop`,`value` | 轨道属性 |
| `setActorMeta` | 2255 | — | 角色元数据 |
| `setActorProp` | 2246 | — | 角色属性（含模块生成的 spec 写回） |
| `actorPropKeyMove` / `actorPropKeyDelete` | 2249 / 2252 | — | 属性关键帧移动/删除 |
| `openEquip` / `equipClose` / `equip` | 2945/2948/2952 | `index`,`slot`,`item` | 装备弹窗与写回 |
| `toBackpack` / `fromBackpack` / `deleteBackpackItem` | 3016/3020/3022 | `type`,`id` / `name` | 背包跨作品搬运 |
| `leashTool` | 2694 | `on` | 开关绳索工具 |
| `leashClearAnchors` | 2697 | — | 清空已选锚点 |
| `leashPickAnchor` | 2700 | `which`,`sx`,`sy` | 在视口拾取锚点（哪一端 + 屏幕坐标） |
| `leashPickTarget` | 2706 | `replayId` | 拾取目标角色 |
| `leashClipStart` | 2709 | `tick` | 设绳索片段起始帧 |
| `leashClipEnd` | 2712 | `tick` | 设绳索片段结束帧 |
| `leashCommit` | 2715 | `replayId`,`bone` | 提交并绑定 |
| `leashBind` | 2720 | `replayId`,`bone` | 绑定骨骼 |
| `leashCancel` | 2725 | — | 取消当前操作 |
| `leashSetWindow` | 2728 | `replayId`,`startTick`,`endTick` | 设窗口范围 |
| `leashUnbind` | 2734 | `replayId` | 解除绑定 |
| `leashSetBone` | 2737 | `replayId`,`bone` | 改绑定骨骼 |

### 2.3 时间轴、片段与关键帧

| action | 行 | 参数 | 处理 / 效果 |
| --- | --- | --- | --- |
| `setCursor` | 1999 | `tick` | 移动播放头（页面做重复抑制） |
| `togglePlay` | 1994 | — | `previewTogglePlay` |
| `setActorPos` | 2007 | `x,y,z,yaw,pitch` | 视口 gizmo 改角色位置 → `pushWebglActorPos` |
| `shiftAllKeyframes` | 2748 | `tick` | 全部关键帧平移 |
| `addMarker` / `removeMarker` | 2659 / 2662 | `tick` | 标记增删 |
| `clipOp` | 2958 | `op`,`index`,`id` | `delete`/`split`/`select` 等片段操作 |
| `moveClip` / `moveClips` | 2964 / 2969 | `id`,`tick`,`moves[]` | 单/多片段移动 |
| `resizeClip` | 3011 | `id`,`tick`,`duration` | 裁剪片段两端 |
| `patchClip` | 2992 | `id`,`key`,`value` | 局部改片段字段 |
| `deleteClips` | 2997 | `ids[]` | 批量删除 |
| `subTlEdit` / `subLaneMove` | 2620 / 2628 | `replayId`,`kind`,`channel`,`tick` | 子时间轴编辑 / 泳道移动 |
| `recordToAction` | 3052 | `ri`,`tick` | 世界录制结果 → 编辑器动作 |

### 2.4 动作编辑器（`ae*` 系列，约 90 个）

**选择与结构**

| action | 行 | 效果 |
| --- | --- | --- |
| `openActionEditor` | 2106 | 打开编辑器，`{index,action}` |
| `aeClose` | 2111 | 关闭并刷页面 |
| `aeSelectChar` / `aeSetCharType` / `aeSetLeftMode` | 2303/2310/2313 | 选角色 / 改类型 / 左栏模式 |
| `aeSelectAction` / `aeSelectChannel` | 2318 / 2324 | 选动作 / 选通道 |
| `aeSetCharName` / `aeToggleCharEnabled` / `aeToggleCharFp` / `aeToggleCharShadow` | 2152/2165/2168/2171 | 角色名、启用、第一人称、阴影 |
| `aeSetLayer` / `aeSetEnabled` / `aeSetBlendIn` / `aeSetBlendOut` | 2174/2177/2180/2183 | 层号、启用、混合进出 |
| `aeSetTrackCount` / `aeSetTrackVisible` | 2479 / 2483 | 通道数量 / 可见性 |
| `aeSetTitle` / `aeSetDuration` / `aeSetFrequency` / `aeSetTick` / `aeSetMode` / `aeSetStep` | 2486-2542 | 动作标题、时长、频率、tick、模式、步长 |
| `newAction` / `aeCreateAction` / `actionQuickAdd` / `aeDeleteAction` | 2103/2342/2345/2348 | 新建 / 按预设建 / 一步建并预览 / 删除 |
| `composeActionGroup` / `addActionGroup` / `setActionGroupMeta` | 2330/2333/2336 | 组合/添加动作组、设定作者与适用角色 |

**动作绑定与曲线（开发者/贡献者向）**

| action | 行 | 参数 | 效果 |
| --- | --- | --- | --- |
| `aeSetLoopCount` | 2495 | `value` | `-1` 无限 / `0` 无 / `N` 次 |
| `aeSetEase` | 2498 | `value` | linear/easeIn/easeOut/easeInOut/bounce |
| `aeSetEaseScript` | 2501 | `value` | Rhino 脚本缓动，注入 `t/duration/clip`，返回 0~1 |
| `aeSetBindMode` / `aeSetBindTarget` / `aeSetBindOffset` | 2504/2507/2527 | `mode`,`target`,`axis`,`value` | none/replay/bone 绑定与 XYZ 偏移 |
| `aeSetTransitionScript` | 2510 | `value` | 动作组过渡脚本，注入 `tick/duration/gap/prev/next/actor/player` |
| `aeSetPathField` | 2517 | `field`,`value` | 轨迹字段（类型/from/to/keysJson/pathScript） |
| `aeRecordToPath` | 2524 | `ai` | 把角色录制轨迹写进关键点 |
| `aeSetActionProp` | 2186 | — | 通用动作属性 |
| `aeViewport` | 2363 | `x,y,w,h` | 动作编辑器视口尺寸 |
| `aePreviewPlay/Stop/ToStart/Scrub` | 2351-2360 | `tick` | `aePreviewStart/Stop/ToStart/Scrub` 真预览 |

**材质块逐项（`EditorBridge.java:2386-2416`，按 tick 给角色换材质/外观）**

| action | 行 | 参数 | 效果 |
| --- | --- | --- | --- |
| `aeAddMaterial` | 2386 | `type` | 加一个材质块 |
| `aeDeleteMaterial` | 2389 | `mi` | 删第 mi 个 |
| `aeSelectMaterial` | 2392 | `mi` | 选中第 mi 个 |
| `aeSetMaterialType` | 2395 | `value` | 材质类型 |
| `aeSetMaterialTarget` | 2398 | `value` | 作用目标 |
| `aeSetMaterialSlot` | 2401 | `value` | 装备槽 |
| `aeSetMaterialItem` | 2404 | `value` | 物品 id |
| `aeSetMaterialTick` | 2407 | `value` | 起始帧 |
| `aeSetMaterialDuration` | 2410 | `value` | 持续帧 |
| `aeToggleMaterialEnabled` | 2413 | `value` | 启用开关 |
| `aeSetMaterialExpression` | 2416 | `value` | 表达式 |

**相机材质块逐项（`EditorBridge.java:2422-2449`，作用于相机片段）**

| action | 行 | 参数 | 效果 |
| --- | --- | --- | --- |
| `camAddMaterial` | 2422 | `type` | 加块 |
| `camDeleteMaterial` | 2425 | `mi` | 删块 |
| `camSetMaterialType` | 2428 | `value` | 材质类型 |
| `camSetMaterialTarget` | 2431 | `value` | 作用目标 |
| `camSetMaterialSlot` | 2434 | `value` | 装备槽 |
| `camSetMaterialItem` | 2437 | `value` | 物品 id |
| `camSetMaterialTick` | 2440 | `value` | 起始帧 |
| `camSetMaterialDuration` | 2443 | `value` | 持续帧 |
| `camToggleMaterialEnabled` | 2446 | `value` | 启用开关 |
| `camSetMaterialExpression` | 2449 | `value` | 表达式 |

**药水块逐项（`EditorBridge.java:2452-2476`）**

| action | 行 | 参数 | 效果 |
| --- | --- | --- | --- |
| `aeAddPotion` | 2452 | — | 加药水块 |
| `aeDeletePotion` | 2455 | `pi` | 删第 pi 个 |
| `aeSelectPotion` | 2458 | `pi` | 选中 |
| `aeSetPotionType` | 2461 | `value` | 药水类型 |
| `aeSetPotionEffect` | 2464 | `value` | 效果 |
| `aeSetPotionName` | 2467 | `value` | 显示名 |
| `aeSetPotionTick` | 2470 | `value` | 起始帧 |
| `aeSetPotionDuration` | 2473 | `value` | 持续帧 |
| `aeTogglePotionEnabled` | 2476 | `value` | 启用开关 |

**动作预览逐项（`EditorBridge.java:2351-2360`）**

| action | 行 | 参数 | 效果 |
| --- | --- | --- | --- |
| `aePreviewPlay` | 2351 | — | `aePreviewStart` 启动预览 |
| `aePreviewStop` | 2354 | — | `aePreviewStop` 停止 |
| `aePreviewToStart` | 2357 | — | 回到起点 |
| `aePreviewScrub` | 2360 | `tick` | 拖到指定帧 |

**脚本参数与关键帧**

| action | 行 | 效果 |
| --- | --- | --- |
| `aeSaveScript` | 2554 | 保存脚本源码 |
| `aeAddParam` / `aeSetParam` / `aeDelParam` | 2560/2563/2570 | 脚本可调参数增删改 |
| `aeExportScript` | 2577 | 导出脚本到 `bbs_scripts/` |
| `aeAddKeyframe` / `aeDelKeyframe` | 2584 / 2590 | 关键帧增删 |
| `aeSetKeyInterp` | 2595 | 插值方式 + 贝塞尔控制柄 |
| `aeSetKeyBezier` | 2605 | `lx,ly,rx,ry`（tick/value 偏移） |
| `aeSetKeyframeValue` | 2614 | 关键帧值 |

> 贝塞尔切线 `lx/ly/rx/ry` 是相对关键帧的 tick/值偏移，**任意切线（斜向、回绕、垂直方向鼓包）都支持**。
> 值方向 `ry/ly` 完全放开（超调/回弹靠它）；时间方向 `rx/lx` 留在段内（前端与 Java 都 `clamp(x1/x2,0,1)`），保证 X(t) 单调可逆、前后端画出同一条曲线。
> 曲线编辑器支持手柄拖拽 ↔ `out(rx,ry) in(lx,ly)` 源码双向同步。Java `BezierUtils` 在段两端值相等时用
> `h=0.00001` 做归一化、求值末尾乘回 `h` 抵消——水平段带垂直切线是正确的鼓包，不是 bug。

### 2.5 相机与音频

| action | 行 | 参数 | 效果 |
| --- | --- | --- | --- |
| `setCameraMode` | 2770 | `mode` | 0 跟随 / 1 自由 / 2 轨道 / 4 第三人称 |
| `setToolbarMode` | 2779 | `on` | 工具栏模式（隐藏时间轴/aeDock，视口占满） |
| `dropCamera` | 2083 | `cameraId`,`tick` | 相机放到相机轨 |
| `renameCamera` / `deleteCamera` | 2828 / 2793 | `cameraId` | 相机改名/删除 |
| `renameCameraGroup` / `deleteCameraGroup` | 2861 / 2942 | `id` | 相机组改名/删除 |
| `createCameraGroup` | 2844 | `name`,`ids[]` | 多选片段打包相机组 |
| `renameCommit` / `renameCancel` | 2864 / 2936 | `name` | 确认/取消重命名 |
| `exportCameraFile` / `exportCameraGroupFile` | 2836 / 2842 | `index` / `id` | 导出 `.cambbs` / `.camgrp` |
| `audioAddClip` | 3277 | `file`,`tick`,`duration` | 加音频片段 |
| `audioDeleteClip` | 3312 | `id` | 删音频片段 |
| `audioScrub` | 3335 | `tick` | 音频预览 seek |

### 2.6 快速创作 / 模块 / 建模 / 特效（二级分派）

主 switch 把整组请求转发到二级函数，再按 `op` 细分：

| 主 action | 主行 | 二级 op（行号） |
| --- | --- | --- |
| `quickKitList/Read/Save/Delete/Capture/Apply/Keys` | 3036-3042 | `quickKitAction` → List 9932 / Read 9951 / Save 9962 / Delete 9977 / Capture 9982 / Apply 10027 / Keys 10149 |
| `moduleList/Read/Save/Delete/Attach/Detach` | 3060-3065 | `moduleAction` → List 9717 / Read 9733 / Save 9742 / Delete 9752 / Attach 9760 / Detach 9761 |
| `studioList/Read/Save/Delete/Apply/Reload` | 3073-3078 | `ModelStudio.list/read/save/remove/apply`，保存后 `reload()` + `pushWebglModels` |
| `bbsFxList/Select/Read/Save/Delete` | 3145-3149 | `BuiltinFxLoader.action` → list 221 / select 224 / read 233 / save 244 / delete 259 |

各二级 op 的数据字段见第 4 节。特别注意：`quickKitCapture` 曾实现完整但主 switch 漏接，现已补上（`EditorBridge.java:3040`）。

### 2.7 导出与社区

| action | 行 | 效果 |
| --- | --- | --- |
| `exportVideo` | 2282 | `handleExportVideo`，MediaRecorder WebM 回退 |
| `exportAnim` | 2285 | `handleExportAnim`，推逐帧角色/相机数据供页面编码 |
| `videoBegin` | 2288 | 开始接收：ext / gif 标志 / 贴图桶清单 |
| `videoChunk` | 2291 | 256KB 分块回传，带 idx 校验 |
| `videoEnd` | 2294 | 写盘；ext=obj 生成同名 `.mtl`（仅对真实存在的 PNG 写 `map_Kd`），gif 时起线程调 ffmpeg |
| `exportDone` | 2297 | 导出结束，刷 WebGL 变换 |
| `screenshot` | 2300 | 页面截图写盘 |
| `previewShot` | 3343 | 视口 canvas 截图（base64） |
| `exportProjectDoc` | 3362 | `{kind:scene/sequence}` → `.scenebbs` / `.seqbbs` |
| `workPackageExport` | 3165 | `{name,author}` 收集 ActorLibrary/ItemLibrary/ActionGroupLibrary/assets/Scene + project.json → zip |
| `workPackageList` | 3234 | 列出导出目录已有作品包 |
| `workPackageImport` | 3251 | 按 manifest 校验 format/version/条目，覆盖式导入并 reload 各库 |
| `storeImport` | 3158 | 社区下载包按 `.bsa/.bsi/.bsm/.bsac` 落库 + reload |
| `dialog` 系列 | 3115-3121 | 屏内对话框（禁用 `alert/confirm/prompt`，CEF OSR 下它们无效） |

---

## 3. 面板与弹窗逐项：字段与按钮

### 3.1 八张模态遮罩（`editor_ui.html`，统一 z-index 9600，互斥由 `showModalLayer` 管）

| id | 行 | 用途 | 主要控件 |
| --- | --- | --- | --- |
| `modalMask` | 366 | 通用新建对话框 | `#modalTitle`、`#modalBody`、`modalCancel`/`modalOk` |
| `actionEditor` | 378 | 动作编辑器 | `#aeChar` 角色下拉、`#aeTypeSeg` 类型段、`aeComposeBtn` 组合动作组、`aeGroupBtn` 动作组菜单、左右检查器 `#aeLeft/#aeRight`、时间轴 `#aeTimeline`、计数控制 `#aeCountCtrl`（材质/动作/药水通道数） |
| `equipModal` | 413 | 装配装备 | `#eqLabel`、`#eqBody`、`eqClose` |
| `renameModal` | 426 | 重命名 | `#renameInput`、`renameCancel`/`renameOk` |
| `confirmModal` | 442 | 二次确认（删除等） | `#confirmMsg`、`confirmCancel`/`confirmOk` |
| `groupMetaModal` | 456 | 动作组信息 | `#gmAuthor` 作者、`#gmBindMode` 适用模式（all/whitelist/blacklist）、`#gmBindActors` 角色清单 |
| `fxWorkbench` | 479 | 特效工作区 | 见 3.2 |
| `quickWorkbench` | 511 | 快速创作台 | 见 3.3 |

互斥实现：`showModalLayer(el)` 运行时枚举全部 `.modal-mask`（不再靠硬编码名单），同源的 state 驱动弹窗只在「隐藏→显示」那一刻清场，避免状态推送关掉用户正在用的窗口（`editor.js:932-960`）。

### 3.2 特效工作区字段（`editor_ui.html:479-508`）

| 控件 | 作用 |
| --- | --- |
| `#fxFiles` | `bbs_editor/fx/*.frag` 文件列表；当前生效项高亮 |
| `#fxNew` / `#fxReload` / `#fxClose` | 新建草稿（预填 GLSL 模板）/ 从磁盘重载 / 关闭 |
| `#fxName` | 文件名（不含扩展名） |
| `#fxTitle` | 显示名（写 `@name`） |
| `#fxApplies` | 作用轨道勾选（写 `@appliesTo`：global/camera/replay/props/packs/actorProp） |
| `#fxNone` | 「不用特效（原版）」→ `bbsFxSelect{name:'none'}` |
| `#fxCode` | GLSL 源码（uniform：`vUV/uSrc/uTexel/uTone/uBloom`；必须写 `gl_FragColor`） |
| `#fxApply` / `#fxDelete` | `bbsFxSave` 写盘并注入渲染 / 删除 |
| `#fxStatus` | 状态文案：当前特效 / 空文件回退 / 轨道不匹配提示 |

边界：`@appliesTo` 只是**声明**特效针对哪类轨道，后处理是单 RT 全屏合成，技术上做不到按轨隔离。

### 3.3 快速创作台字段（`editor_ui.html:511-568`）

| 控件 | 作用 |
| --- | --- |
| `#qkKind` | 五类：template / flow / ctrl / env / seq |
| `#qkName` / `#qkDesc` / `#qkTick` / `#qkReplace` | 名称、说明、起点 tick、是否替换目标轨旧动作 |
| `#qkFiles` / `#qkNew` / `#qkReload` / `#qkClose` / `#qkSave` / `#qkDelete` | 包管理与 CRUD |
| `#qkCapture` | 「录制转流程」→ `quickKitCapture` |
| `#qkRecordToAction` | 「轨迹转动作」→ `recordToAction` |
| `#qkGenSeq` | 「生成动作序列」→ 以 `seq` 类型建包 |
| `#qkEnv*` | env 包专用：时间/太阳/环境/雾浓度/雾开关/阴影/色调映射/泛光/材质包 |
| `#qkSteps` / `#qkAddStep` | 定时步骤列表（actor/action/camera，字段 `type,id,tick,slot`） |
| `#qkParams` / `#qkAddParam` | ctrl 包参数声明（`key,label,type,def,min,max`），脚本用 `params.<key>` 读 |
| `#qkCode` | ctrl 包 JS，可用 `tick/end/ri/params/emit(ri,key,tick,value)` |
| `#qkApply` / `#qkRun` | 套用到当前作品 / 仅运行代码组件 |

### 3.4 建模四面板（PS 式停靠，工具栏「建模」统一显隐）

| 面板 id | 标题 | 字段 / 按钮 |
| --- | --- | --- |
| `stTreePanel` | 模型层级 | `stNew`/`stDelete`（新建/删模型）、`stFiles` 模型列表、`stName` 名称、`stTree` 层级树、`stAddGroup`/`stDelGroup`、`stHumanTemplate`（一键人形：头/身/双臂/双腿 6 组 + parent）、`stSave` |
| `stPropPanel` | 属性检查器 | `stParent` 父对象下拉、`stVisible`、组位置 XYZ/旋转 XYZ（`stGX..stGRZ`）、方块增删 `stAddCube`/`stDelCube`、方块起点 XYZ/尺寸 XYZ/旋转 XYZ/16 色调色板 `stColor`、`stApply` |
| `stMaskPanel` | 蒙版 | 3D 标签：`stMaskSource` 盖 `stMaskTarget`、`stMaskAdd`/`stMaskClear`；2D 标签：`stMask2d` PNG dataURL + `stMask2dApply` |
| `stExprPanel` | 表情预设 | `stBlinkStart` 起帧、`stBlinkCount` 次数、`stBlinkGap` 间隔、`stBlinkAmt` 闭眼强度、`stBlink` 生成眨眼关键帧 |

### 3.5 模块面板（`mdPanel`，`editor_ui.html:650-667`）

| 控件 | 作用 |
| --- | --- |
| `mdList` / `mdNew` / `mdDelete` / `mdSave` | 模块 CRUD（落 `bbs-n/mod/*.bsm`） |
| `mdName` / `mdActor` | 模块名、目标角色 |
| `mdValues` / `mdAddValue` | 参数声明：key/label/type/default/min/max/group/description/options |
| `mdAttach` / `mdDetach` | 挂到 / 卸载自选中角色 |

模块声明的参数自动出现在右侧「角色属性」面板；鼠标改值写进 `config.module.<id>.<key>`，脚本用 `bbs.getModuleValue(actorId, moduleId, key)` 读（`ModuleRegistry.registerSpecs` / `resolveInto`）。

### 3.6 停靠机制（`dock.js`）

可停靠面板：`asset`（素材箱）、`timeline`、`store`（商店）、建模四面板、`module`、插件页面。每个面板四个停靠按钮：`⇤` 左 / `⇥` 右 / `❐` 浮窗 / `⌂` 还原，持久化在 `bbsDockV1`。面板自带 `st-head` 时，停靠按钮并入现有标题栏（不重复叠一条）。

### 3.7 动作库卡片（`editor.js` 素材箱渲染）

素材箱顶部「动作库 · 点一下即预览」区，卡片字段来自后端下推的 `actionPresets`（`EditorBridge.getStateJson`）：`title/icon/desc/advanced/id`。点击发 `actionQuickAdd{preset:id}`——没角色自动建、加动作、启动预览。脚本动作与轨迹动作归入「高级动作」折叠区，小白默认看不到。

---

## 4. 数据对象字段逐项

### 4.1 动作 `ActionClip`（`actions/types/ActionClip.java`）

| 字段 | 含义 |
| --- | --- |
| `title` / `duration` / `frequency` | 标题、时长、频率 |
| `loopCount` | 重复次数：`-1` 无限、`0` 无、`N` 次；`localTick()` 做循环重映射 |
| `bindMode` / `bindTarget` / `bindOffsetX/Y/Z` | 位置绑定：none/replay/bone，目标 id 与三轴偏移 |
| `ease` / `easeScript` | 内置曲线 / Rhino 脚本缓动（返回 0~1，按源串缓存） |
| `pivotMode` / `pivotX/Y/Z` / `anchorX/Y/Z` | 轴心模式与锚点（起点贴锚点、终点按 yaw 绕锚点转） |
| `transitionScript` | 动作组相邻片段的过渡脚本 |

### 4.2 轨迹 `PathActionClip`（`actions/types/PathActionClip.java`、`paths/`）

| 类型 id | 字段 | 求值 |
| --- | --- | --- |
| `straight` | `fromX/Y/Z`、`toX/Y/Z`、`yawFrom/yawTo` | 线性插值 + 缓动 |
| `keys` | `keysJson` = `[{tick,x,y,z,yaw},...]` | 按局部 tick 插值 |
| `recorded` | 同上 `keysJson` | 由「从录制填入」写入，仍可微调 |
| `script` | `pathScript` | 注入 `t/progress/duration/fromX..toZ/anchorX..Z/path/clip`；`path.set(x,y,z,yaw)` 或 `path.pos(x,y,z)` 决定位置 |

`PathRegistry` 是扩展点：`PathType.id()/label()/description()/create(clip)`，注册后前端下拉自动多一项；未知 id 回退 `straight`，不打断播放。

### 4.3 快速创作包 `QuickKit`（`quickkit/QuickKit.java`）

格式头 `format=bbs-quickkit`、`version=1`；落 `bbs-n/quick/<kind>/*.json`（原子写）。

| 字段 | 含义 |
| --- | --- |
| `id/kind/name/desc/author` | 标识、五类之一、显示名、说明、作者 |
| `duration` | 默认 200 tick |
| `steps[]` | `{type,id,tick,slot}`，type ∈ actor/action/camera |
| `code` | ctrl 包 JS |
| `params[]` | `{key,label,type,def,min,max}`，type ∈ float/int/bool |
| `env` | `{time,sun,amb,fog,fogOn,shadow,tone,bloom,pack}` |

### 4.4 模块 `ModuleDefinition` / `ModuleValue`（`actors/`）

`.bsm` 实际是 zip；`ModuleRegistry.resolveInto` 只补默认值、不覆盖用户已改值；`registerSpecs()` 把 values 展开成 `PropertyRegistry` 规格（key/label/type/module/keyframeable/min/max/group/description/default/options）。

### 4.5 模型工作台 `studio.json`（`mcef/ModelStudio.java`）

| 字段 | 含义 |
| --- | --- |
| `id` / `name` / `tw` / `th` | 标识、名称、纹理宽高（16×16） |
| `groups[]` | `{id,name,parent,visible,x/y/z,rx/ry/rz,cubes[]}`；`parent` 非空即真实层级变换 |
| `cubes[]` | `{x,y,z,w,h,d,rx,ry,rz,color}` |
| `mask3d[]` | `{source,target}`；编译只把 target 从产物摘除，studio.json 两侧几何都保留 |
| `mask2d` | PNG dataURL；仅前端 `apply2dMask` 作为 CSS `mask-image` 贴在 `#glCanvas`，不进编译模型 |

编译产物：`model.bbs.json`（CubicLoader 格式）+ `model.png`（16 色板）；存盘自动 reload 模型并重推 WebGL。

### 4.6 特效元数据（`.frag` 头部注释）

| 标记 | 含义 |
| --- | --- |
| `@name` | 显示名 |
| `@kind post` | 后处理特效（当前仅此一种） |
| `@appliesTo` | global/camera/replay/props/packs/actorProp，`all`/`*` 表示全部；逗号分隔 |

### 4.7 场景 `Scene`（`projects/Scene.java`）

`light` + `propTracks` + `lightAt(tick)`；`actorPropTracks`（ri,key,keys）承载角色属性轨（检视面板 ◆ 进时间轴的目标，如 `blink`）；场景属性轨与材质包轨在 `#tracks` 首行。

---

## 5. 文件格式逐项

完整规格见 `FORMAT_SPEC.md`。速查：

| 格式 | 内容 | 位置 |
| --- | --- | --- |
| `.bsa` | 角色/演员存档（含 `items_main` 挂点表） | `bbs-n/act/` |
| `.bsi` | 角色定义 / 物品定义 | `bbs-n/actthing/` |
| `.bsm` | 模块定义（zip 容器） | `bbs-n/mod/` |
| `.bsac` | 动作组库 / 脚本动作 | `bbs-n/action/` |
| `.scenebbs` | 场景文档（BBS1 二进制） | 导出目录 |
| `.seqbbs` | 序列文档（BBS1 二进制） | 导出目录 |
| `.cambbs` / `.camgrp` | 相机 / 相机组 | 导出目录 |
| `studio.json` / `model.bbs.json` / `model.png` | 建模源数据 / 编译产物 / 调色板 | `assets/models/custom/<id>/` |
| `.frag` | 后处理特效 | `bbs_editor/fx/` |
| `.json`（quickkit） | 快速创作包 | `bbs-n/quick/<kind>/` |
| `.zip`（作品包） | manifest + actors/actions/items/images/assets/scenes | 导出目录 |
| PNG / MP4 / GIF / OBJ+MTL | 截图 / 视频 / 动图 / 3D 快照 | `bbs_editor/` / 导出目录 |

所有自定义格式走 `FormatHeader` 统一校验 format/version；写盘一律临时文件 + 原子替换。26.2 存档压缩字节用 zlib（不是 GZIP），读 tag 必须看 tag id 字节、不看解析出的值类型。

---

## 6. 扩展点逐项：贡献者能加什么

| 扩展点 | 接口 / 注册方式 | 效果 |
| --- | --- | --- |
| 轨迹类型 | 实现 `PathType`，`PathRegistry.register` | 前端轨迹下拉自动多一项，同 id 覆盖 |
| 缓动脚本 | 动作检查器填 `easeScript` | Rhino 注入 `t/duration/clip`，返回 0~1 |
| 动作组过渡 | `ActionGroup.transitionScript` | 注入 `tick/duration/gap/prev/next/actor/player` |
| 代码控制组件 | quickkit `ctrl` 包，`emit(ri,key,tick,value)` | 批量生成属性关键帧；参数用 `params.<key>` |
| 后处理特效 | `bbs_editor/fx/*.frag` | 特效工作区管理，保存即注入渲染管线 |
| 插件页面 | `PluginAPI.registerPage/definePage` | 右侧面板加自定义页 |
| 子泳道 | `PluginAPI.registerSubLane` | 时间轴加自定义通道 |
| 模块 | `PluginAPI.defineModule/attachModule` | 自描述参数对象 + 脚本读值 |
| 属性 | `PluginAPI.registerProperty` | 检视面板加可调项 |
| 特效 / 图片 | `PluginAPI.registerEffect/registerImage` | 插件注入粒子贴图 / 图片 |
| 事件订阅 | `PluginAPI.subscribe(handler)` | 监听编辑器事件（Rhino Function） |
| 配置持久化 | `PluginAPI.getConfig/setConfig` | 落 `bbs_plugin_config.json` |
| 社区发布 | `PluginAPI.publishStoreItem` | 走 `StoreClient.publish` 上架 |
| 作品包 | `WorkPackage.export/importInto` | manifest + 校验 + 覆盖策略 |

---

## 7. 边界、未接项与诚实说明

| 项目 | 边界 |
| --- | --- |
| 逐骨骼位移/旋转预览 | **不支持**：WebGL 把模型烘成整块 quads，轨迹/绑定移动的是整个角色 |
| 角色物品挂点（#40） | `.bsa` 数据结构完整，但 MC 26.2 移除旧物品渲染 API，物品**不会真正画在角色手上** |
| 后处理按轨隔离 | 做不到：`@appliesTo` 只是声明提示，单 RT 全屏合成 |
| 2D 蒙版 | 只改编辑器预览画布的 CSS mask，**不进编译模型和导出视频** |
| 音频导出 | 音频只参与工程播放，**无音频导出** |
| 视频音轨 | WebCodecs H.264 纯视频无音轨；WebM 为 MediaRecorder 回退 |
| OBJ 导出 | 当前帧几何快照，不含骨骼/动画 |
| 社区前端 | 只接了上架/列表/下载/导入；点赞/评论/关注/feed/举报后端接口齐全但前端无入口 |
| 世界录制器 | 旧录制器已删；只保留「录制结果 → 动作/轨迹」的转换 |
| 贝塞尔切线 | 任意切线可拖可存可还原；时间方向句柄夹在段内、值方向放开；源码与手柄双向同步 |
| 键位 | `F2`/`K`/单独 `S`/`.` 无键盘分支，已从快捷键表移除；命令面板里 `S`/`Del` 标注只能点、不能按 |
| 本地化 | en_us 已删，en_gb 兜底；部分面板文本仍是中文硬编码、未走 i18n |
| 实机验证 | 游戏内画面效果（动作卡片预览、建模 dock 收窄、特效注入）需进游戏确认；headless 只能证明 DOM/事件/布局正确 |

---

**证据索引用法**：每条功能后的 `文件:行号` 可直接在编辑器中打开定位。本文与 `PROJECT_OVERVIEW.md`（架构总览）、`USER_GUIDE.md`（按"点哪里"组织的操作手册）互补——本文负责"到底有多少功能、每个功能叫什么、参数是什么"。
