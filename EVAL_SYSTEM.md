# Rimeflow · 求值系统与 .eval 资产

> 本文对应"时间轴求值系统"落地顺序的第 1~3 步：贝塞尔任意切线、Evaluator 抽象 + 五步求值管线、`.eval` 格式。
> 实现状态以源码为准：`src/main/java/lingfeng/bbsnext/eval/`、`EditorBridge.evalAction`、`editor.js` 曲线编辑器/曲线库。

---

## 1. 一切皆求值器

时间轴上的一切最终归一为一个函数 `evaluate(tick) -> FrameState`。曲线、路径、缓动、循环、蒙版、组合、用户函数、通用动作控制组件，都是这个函数的组合子——它们都是同一种资产，可拖、可存、可分享、可发给 AI。

- **轻度用户**：拖现成资产 + 拖手柄（曲线库卡片、动作库卡片）。
- **高级用户**：改源码、改节点图、发资产。

两条路共用同一套底层，不是两套系统。

## 2. 贝塞尔：任意切线 + 源码双向同步（第 1 步）

### 2.1 真实边界（已核实，不是文档臆测）

`lx/ly/rx/ry` 是相对关键帧的 tick/值偏移：

- **值方向 `ry/ly` 完全放开**——超调、回弹、鼓包都靠它。
- **时间方向 `rx/lx` 留在段内**——前端与 Java 都做 `clamp(x1/x2, 0, 1)`，保证 X(t) 单调可逆；前端不夹会算出和 Java 两条不同的曲线。
- Java `BezierUtils` 在段两端值相等（`h==0`）时用 `0.00001` 归一化、求值末尾乘回 `h` 抵消——**水平段带垂直切线是正确的鼓包，不是 bug**。

历史记录里"仅水平切线族可安全生成"是过时的，已更正。

### 2.2 曲线编辑器源码视图

曲线编辑器（`editor.js` `openCurveEditor`）新增源码框，语法：

```
out(rx,ry) in(lx,ly)
例：out(8,2.5) in(6,-1)
```

- 拖手柄 → 实时重绘 → 源码框同步更新。
- 改源码 → 点「应用」→ 回写 `aeSetKeyBezier`（非 bezier 帧会先切到 bezier）。
- 非法输入被拒绝并提示，不发坏数据。
- 用户正在编辑源码时不覆盖（不冲掉输入）。

## 3. Evaluator 抽象 + 五步管线（第 2 步）

### 3.1 数据模型（`eval/` 包）

| 类 | 职责 |
| --- | --- |
| `FrameState` | 某帧完整状态：`actors{}` / `cameras{}` / `scene`，含 `toJson/fromJson` |
| `PartialState` | 单个求值器的输出补丁；`null` 字段不覆盖、显式值才写；`weight` 做混合 |
| `Evaluator` | 接口：`evaluate(EvalContext) -> PartialState` |
| `Modifier` | loop / pingpong / mask / blend / offset / timeWarp，重映射 tick + 权重 |
| `EvalContext` | tick/localTick/duration/params/state + 内置组合子 + 确定性 `rand(seed)` |
| `EvaluationPipeline` | 五步求值管线 |
| `EvalScriptRuntime` | Rhino 统一运行时，`ease/lerp/clamp/repeat/pingpong/noise1d/maskRange/timeWarp/state.patch` |

### 3.2 五步求值管线（`EvaluationPipeline.evaluate`）

1. **收集候选**：按 tick 命中区间过滤，按 `(优先级, 稳定序号)` 固定排序（不依赖 HashMap 顺序）。
2. **各片段求值**：调用 `Evaluator.evaluate(ctx)`。
3. **应用修饰器**：`mapTick` 重映射 localTick / 裁剪区间；`mapWeight` 混合权重。
4. **按优先级合成**：`PartialState.mergeInto` 逐帧合并，后序覆盖前序、null 不覆盖。
5. **输出 FrameState**。

单个求值器出错只写日志、不打断整帧——社区脚本质量参差，必须容错。

### 3.3 确定性

- `ctx.rand(seed)` 从 `tick + assetHash` 派生，不用系统随机。
- 求值顺序固定（优先级 + 稳定序号）。
- 这是社区"可复现徽章"和 FrameState 哈希比对的技术底座（后续步骤）。

## 4. .eval 格式（第 3 步）

统一容器：曲线 / 路径 / 函数 / 修饰器 / 组件共用，落 `bbs-n/eval/<kind>/<id>.eval`，走 `FormatHeader` 校验 + 临时文件原子替换。

```json
{
  "format": "bbs-eval",
  "version": 1,
  "id": "bounce",
  "kind": "curve",
  "name": "弹跳",
  "author": "官方",
  "desc": "落地回弹",
  "tags": ["弹", "回弹", "落地"],
  "license": "CC0",
  "minVersion": "2.1.366",
  "params": [{"key":"height","label":"高度","type":"float","def":1,"min":0,"max":5}],
  "code": "return ease('bounce', localTick/duration);",
  "graph": {},
  "handles": [{"tick":0,"value":0,"lx":5,"ly":0,"rx":5,"ry":0}],
  "preview": {}
}
```

- `graph` + `code` + `handles` 三存：轻度用户看手柄，高级用户看源码，社区传同一个文件。
- 现有 `.bsa/.bsi/.bsm/.bsac` 不动，`.eval` 是新增一层。

### 4.1 编辑器接线（`eval*` action）

| action | 作用 |
| --- | --- |
| `evalList` | 列出资产（只给摘要，不含源码/图） |
| `evalRead` | 读取单个资产完整数据 |
| `evalSave` | 保存 `.eval`（原子写） |
| `evalDelete` | 删除 |
| `evalEval` | 即时求值一帧脚本，返回 FrameState（曲线预览/状态检查器底座） |

回执走 `window.__bbsEvalResult`。素材箱「曲线库 · .eval」分组首次渲染异步拉取，点曲线卡片把 `code` 套到当前动作片段的 `easeScript`、点路径卡片套到 `pathScript`。

## 5. 与现有系统的关系

- **不砍能力**：现有 243 个 action、`Replay.applyClientActions` 的直接求值链路全部保留。eval 包是**并行新增的求值视图**，不是替换。
- `easeScript`（`ActionClip.localTick`）、`pathScript`（`PathRegistry`）、`transitionScript`（`GroupTransitionRuntime`）目前仍走各自运行时；`EvalScriptRuntime` 提供统一入口，收编是渐进的，不一次性切断旧链路。
- `bindMode/bindTarget/bindOffset`、`pivotMode/锚点`、`loopCount` 语义保留。

## 6. 后续步骤（任务书剩余，本轮未做）

| 步骤 | 内容 | 状态 |
| --- | --- | --- |
| 4 | 节点图编辑器 Graph/Node/Edge、inlineValue、连线类型校验 | 未做 |
| 5 | 节点类型第一批（输入/曲线/路径/数学/时间/区间/输出） | `EvalScriptRuntime` 已备内置组合子，图编辑器未做 |
| 6 | 时间轴控制条 ↔ 节点图双向同步 | 未做 |
| 7 | 素材箱曲线库微动预览、拖拽套用、右侧手柄 | 曲线库基础已做，微动预览未做 |
| 8 | 通用动作控制组件 + bindComponent/unbindComponent | 未做 |
| 9 | 状态检查器 + 帧状态导出 JSON | `FrameState.toJson` 已备，UI 未做 |
| 10~11 | 社区前端入口、深层改造（身份/依赖/版本/联邦/哈希） | 服务端未验证（按要求），前端入口未做 |
| 12~13 | 简化模式、术语表、导出前检查 | 未做 |

## 7. 验收（本轮可验）

- ✅ 任意值方向切线可拖、可存、可还原（`aeSetKeyBezier` + `putChannel` 回推已通）；源码与手柄双向同步（headless 实测）。
- ✅ `.eval` 在两台机器间可读（FormatHeader + `toJson/fromJson`），handles 与 code 同存。
- ✅ 求值管线五步 + FrameState JSON（Java 编译通过）。
- ✅ 现有 243 action、格式、扩展点一个不丢（主 switch 只新增 5 个 eval case）。
- ⏳ 节点图成为主编辑器、社区深层、简化模式等后续步骤——见上表，未假装完成。
