# 动画控制台

动画控制台是求值系统的文本入口，与节点图、函数库共用同一份 `.eval` 资产。它适合快速试验曲线/函数、检查某一帧的状态、调试求值逻辑；正式资产仍存进函数库供节点图和角色复用。

## 打开

- 快捷键 `~`（反引号键）或 `Ctrl+\`` 呼出/收起；也可以从「窗口 → 动画控制台」打开。
- 面板浮在视口之上，不占左右 dock，不挤压预览宽度。

## 输入与执行

| 操作 | 行为 |
| --- | --- |
| `Enter` | 求值当前代码 |
| `Shift + Enter` | 换行（多行编辑） |
| `↑` / `↓` | 浏览历史（单行时生效） |
| `Ctrl + S` | 存为函数：在底部内联输入函数名，回车确认 |
| `Esc` | 关闭面板 |

求值结果在下方输出区显示：成功时显示最后一条语句的返回值和帧状态提示，失败时行内显示错误（红字）。**求值只应用到当前 tick 的视口预览，不写关键帧、不落盘**；关掉面板或播放一次时间轴后即恢复工程的真实状态。

## 上下文变量

| 变量 | 含义 |
| --- | --- |
| `ctx.tick` / `ctx.localTick` | 当前帧 / 局部帧 |
| `ctx.duration` | 时间轴时长 |
| `ctx.params` | 参数表（`ctx.param("height", 1)` 读取，缺省回退） |
| `ctx.rand(seed)` | 确定性随机：同一 seed+tick+资产 永远同值 |
| `ctx.state` | 当前帧的 `FrameState`：`actors` / `scene` / `cameras` |
| `ctx.actor` | 当前选中角色在本帧的状态（x/y/z/yaw/...） |
| `ctx.prev` / `ctx.next` | 前一帧 / 后一帧的补丁（决定是否过渡） |

全局可用组合子：`ease(name, t)`、`lerp(a,b,t)`、`clamp(v,lo,hi)`、`repeat(t,len)`、`pingpong(t,len)`、`noise1d(x,seed)`、`maskRange(t,a,b)`、`timeWarp(t,fn)`。曲线族见 `EVAL_SYSTEM.md`。

写入帧状态有两种方式，可混用：

```js
// 方式一：最后一条语句返回对象 → 自动作为补丁
({ x: 1, y: ctx.actor.y + 0.5 })

// 方式二：显式写补丁
state.patch({ y: ctx.actor.y + 0.5, yaw: 90 });
```

## 函数库与节点图互通

```js
// 调用函数库里的函数（右侧列表点击可插入）
fn("bounce", { t: ctx.localTick / ctx.duration });

// 取组件的执行结果（kind=component 的 .eval）
component("walkCycle", { speed: 1 });

// 查看节点图源码（kind=component 的 graph 字段）
graph("walkCycle");

// 在指定 tick 重新求值当前代码（调试曲线形状）
evalAt(30);

// 打印某一帧的完整状态（JSON）
stateInspect(ctx.tick);
```

右侧「函数库」列出 `bbs-n/eval/func/` 下所有 `.eval`，点卡片把调用插入光标处。`Ctrl+S` 把当前代码存成一个 `kind=func` 的 `.eval`，随后即可在节点图里通过 `Fn` 节点引用。

## 落盘位置与格式

- 函数：`bbs-n/eval/func/<id>.eval`，格式头 `bbs-eval` v1，原子写。
- 字段见 `EVAL_SYSTEM.md` 第 3 节；`code` 与 `graph` 同存，轻度用户看手柄、高级用户看源码，社区传同一个文件。

## 边界（如实说明）

- 控制台求值是**视口预览**，不修改工程数据；要固化成动作必须走动作编辑器把结果写进片段。
- `component()` 当前执行组件的 `code` 字段；节点图 `graph` 的执行器尚未接入，因此只有带 `code` 的组件有求值结果，纯节点图组件返回空。
- 后端真实求值链路（Rhino → PartialState → FrameState）需游戏内确认；自动化只验证了前端事件与回执渲染。
- 协议字段（`bbs-eval`、`eval*` action 名、`bbs-n/` 落盘）按任务书第 7.3 节保留到下一批迁移，本批不改。
