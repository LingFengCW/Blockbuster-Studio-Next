# Rimeflow（泠瀑）文件格式标准

本文档是项目自定义文件格式的唯一规格依据。所有读写实现必须与本文一致；新增格式或改字段前先更新本文。文中 `文件:行号` 为实现证据，行号对应本规格落笔时的工作树。

---

## 0. 总览

| 后缀 | 物理格式 | 用途 | 落盘目录 | 负责类 | format/version 头 |
|---|---|---|---|---|---|
| `.bsa` | Gson JSON (UTF-8) | 角色定义 | `<game>/bbs-n/act/` | `ActorDefinition` / `ActorLibrary` | 有（`bbs-actor`, v1） |
| `.bsi` | Gson JSON (UTF-8) | 自定义物品定义 | `<game>/bbs-n/actthing/` | `ItemDefinition` / `ItemLibrary` | 有（`bbs-item`, v1） |
| `.bsac` | Gson JSON (UTF-8) | 动作 / 动作组 | `<game>/bbs-n/action/` | `ActionGroupLibrary` | 有（`bbs-action`, v1） |
| `.bsm` | ZIP（内含 `module.json`） | 模块能力包 | `<game>/bbs-n/mod/` | `ModuleDefinition` / `ModuleRegistry` | 有（`bbs-module`, v1） |
| `.dat` | GZIP 压缩的 BBS1 | 场景/世界 Film 负载 | `<project>/scenes/` | `Film` / `FilmManager` | 无 |
| `index.json` | **裸 BBS1 二进制** | 场景/序列索引 | `<project>/scenes/`、`.../sequences/` | `SceneManager` / `SequenceManager` | 无 |
| `project.json` | **裸 BBS1 二进制** | 项目元数据 | `<game>/bbs/projects/<id>/` | `ProjectManager` | 无 |
| `.seq.json` | **裸 BBS1 二进制** | 单个序列 | `<project>/sequences/` | `SequenceManager` | 无 |
| `.scenebbs` / `.seqbbs` | 裸 BBS1 二进制 | 场景/序列导出文档 | `<game>/export/` | `SceneManager` / `SequenceManager` | 无（有 `type` 标记字段） |
| `.current` | 纯文本 UTF-8 | 当前项目 id | `<game>/bbs/projects/` | `ProjectManager` | 无 |
| `document.json` / `meta.json` / `form_category.json` | 裸 BBS1 二进制 | 背包条目 | `<game>/bbs/backpack/<item>/` | `Backpack` | 无 |
| `config/bbs/*/*.json` | 普通 Gson JSON | 无版本旁表 | `<game>/config/bbs/` | 各 `*Store` | 无 |
| `assets/audio/*.ogg` / `.wav` | 原始音频（无头） | 音频轨素材 | `<assetsFolder>/audio/` | `AudioReader` / `SoundManager` | 无（按 Link 路径引用） |
| WorkPackage `.zip` | ZIP（含 `manifest.json`） | 作品分发包 | 用户输出路径 | `WorkPackage` | 有（`bbs-workpackage`, v1） |

**最容易踩的坑**：`index.json` / `project.json` / `.seq.json` / `document.json` 名字带 `.json`，内容是 BBS1 二进制，不能用 Gson 读。证据：`projects/SceneManager.java:167`、`projects/SequenceManager.java:487`、`projects/ProjectManager.java:70` 均调用 `DataStorageUtils.readFromBytes` / `writeToBytes`。

**输出快照不是工程格式**：`.obj` / `.mtl` / `.gif` / `.mp4` / `.png` 由编辑器导出到 `bbs_editor/` 或导出目录，**不参与读写往返、不走 `FormatHeader`、不可作为工程重新导入**。`.obj` 是当前帧几何快照（无骨骼/动画/贴图），`.gif` 由 MP4 经外部 ffmpeg 生成。它们的契约见 `TRACKS_AND_FX.md` 第三节。

---

## 1. Gson JSON 定义文件

### 1.1 通用契约

- 序列化器：`GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()`，UTF-8。
- 头校验入口：`data/FormatHeader.java:35-79`。规则：
  - `format` 与 `version` 均缺失 → 按 v1 放行（存量老文件兼容路径）。
  - `format` 精确匹配，不符抛 `IllegalStateException`。
  - `version` 非整数或 `<1 || >maxVersion` → 抛异常。
  - 异常由各 Library 的 `catch (Throwable)` 捕获，记日志并跳过该文件。
- 内嵌类型保真：JSON 中的数值必须带标签，由 `data/JsonStorage.java:32-36, 83-135` 处理：

  | 标记 | 类型 | 标记 | 类型 |
  |---|---|---|---|
  | `{"#i": n}` | int | `{"#l": n}` | long |
  | `{"#s": n}` | short | `{"#b": n}` | byte |
  | `{"#f": n}` | float | `{"#d": n}` | double |
  | `{"#ia":[...]}` | int[] | `{"#sa":[...]}` | short[] |
  | `{"#ba":[...]}` | byte[] | | |

  裸 JSON 数字一律读为 `StringType`（`JsonStorage.java:200-202`）。单键且键以 `#` 开头的对象会被当作类型标记，**禁止用此类键作普通 Map 键**（`JsonStorage.java:151-166`）。

### 1.2 `.bsa` — 角色定义

顶层字段按写入顺序（`actors/ActorDefinition.java:77-99`）：

| 字段 | 类型 | 默认值 | 说明 |
|---|---|---|---|
| `format` | string | `"bbs-actor"` | 固定 |
| `version` | int | `1` | 固定 |
| `id` | string | `""` | 绝对 ID `bbsn:actor:<uuid32>` |
| `name` | string | `""` | 显示名 |
| `kind` | string | `"bbsactor"` | `vanilla` / `bbsactor` / `plugin` |
| `model` | string | `""` | 模型引用 |
| `author` | string | `""` | 作者 |
| `appearanceType` | string | `"textured"` | `frame` / `textured` |
| `config` | object | `{}` | 原样喂 `ModelInstance.applyConfig` |
| `modules` | string[] | `[]` | `bbsn:module:<uuid32>` 引用列表 |

兼容：`id` 为空时回退为 `name`（`ActorDefinition.java:139-144`）；加载时 `ModuleRegistry.resolveInto(def)` 注入模块默认值（`ActorLibrary.java:182-184`）。

### 1.3 `.bsi` — 自定义物品定义

顶层（`actors/ItemDefinition.java:56-79`）：`format`(`bbs-item`) / `version`(1) / `id` / `name` / `model{ source, ref, texture, inline? }`。

`source` ∈ `vanilla` / `file` / `inline`；`inline` 仅非空时写出（`:71-74`），读端默认 `""`，对称。`id` 空回退 `name`（`:102-107`）。

### 1.4 `.bsac` — 动作 / 动作组

顶层由库写死（`film/replays/ActionGroupLibrary.java:39-41, 163-168`）：

```
format   "bbs-action"
version  1
id       <string>
clip     <ActionClip 类名，仅记录，读端不校验>
action   <JsonStorage 包装的 MapType>
```

读端（`:256-287`）：头校验 → `JsonStorage.fromJson` → `BBSMod.getFactoryActionClips().fromData(...)` 按 MapType 内类型标记还原，不使用 `clip` 字段选工厂。

`ActionGroup` 字段注册顺序即序列化顺序（`film/replays/ActionGroup.java:34-59`）：`subActions`, `author`, `appliesTo`（`@Deprecated`）, `bindSpec`。`appliesTo` 已被 `bindSpec` 取代，禁止新增字段继续使用。

`Replay` 字段（`film/replays/Replay.java:30-88`，`ValueGroup` 用 `LinkedHashMap` 保序）：`form`, `keyframes`, `properties`, `actions`, `materials`, `potions`, `enabled`(true), `masked`(false), `label`, `name_tag`, `shadow`(true), `locked`(false), `shadow_size`(0.5), `looping`(0), `actor`/`fp`(false), `characterType`(`keyframe`), `relative`(false), `relativeOffset`(0,0,0), `axes_preview`/`axes_preview_bone`。

`Film` 字段（`film/Film.java:17-55`）：`camera`, `replays`, `camera_groups`, `camera_materials`, `markers`, `inventory`, `hp`(20), `hunger`(20), `xp_level`(0), `xp_progress`(0), `description`, `time_spent`(0L)。

---

## 2. BBS1 二进制格式

### 2.1 文件布局

```
[4 bytes]  魔数 42 42 53 31   ASCII "BBS1"
[1 byte]   KeyType (0=BYTE 1B / 1=SHORT 2B / 2=INT 4B)
[4/2/1...] count
[count ×]  (key index, writeUTF(key))   ← 键字典
[1 byte]   根值 type id
[...]      根值负载
```

实现：`data/storage/DataStorage.java:17-63`。魔数校验失败抛异常。BBS1 **内部没有版本字段**——版本演进只能靠外部格式头或新魔数。

KeyType 选择阈值（`data/DataStorageContext.java:73-101`）：唯一键数 `<256` → BYTE，`<65536` → SHORT，其余 INT。读取时用无符号（`KeyType.java:14, 28`）。

字符串：`DataOutput.writeUTF` / `DataInput.readUTF`，即 **Java modified UTF-8**：2 字节大端长度前缀、上限 65535 字节、NUL 编码为 `C0 80`（`StringType.java:33-42`）。不是标准 UTF-8。

### 2.2 类型标签表（冻结，不得更改）

来源 `data/types/BaseType.java:9-20`：

| id | 类型 | 负载 |
|---|---|---|
| 0 | MapType | int32 元素数 + 每项 (KeyType 索引 + 值) |
| 1 | ListType | int32 元素数 + 每项 (1B type + 负载) |
| 2 | StringType | writeUTF |
| 3 | ByteType | 1B |
| 4 | ShortType | 2B 大端 |
| 5 | IntType | 4B 大端 |
| 6 | FloatType | 4B IEEE754 大端 |
| 7 | LongType | 8B 大端 |
| 8 | DoubleType | 8B IEEE754 大端 |
| 9 | ByteArrayType | int32 长度 + 原始字节 |
| 10 | ShortArrayType | int32 个数 + 2×n **小端** |
| 11 | IntArrayType | int32 个数 + 4×n **小端** |

**注意**：数组元素小端，标量大端（`ShortArrayType.java:36-75`、`IntArrayType.java:36-79`）。

### 2.3 压缩

仅 Film（`.dat`）压缩：`GZIPInputStream/GZIPOutputStream`（`utils/manager/storage/CompressedDataStorage.java:24-27`、`data/storage/DataGzipStorage.java:19-28`），字节头 `1F 8B 08`。其余 BBS1 文件裸写。

### 2.4 已知非确定性

`MapType` 默认 `HashMap`（`data/types/MapType.java:19-29`），键字典索引按遍历顺序分配，因此同一数据的二进制不保证逐字节稳定。若将来需要可复现输出，必须先规定确定性排序。

---

## 3. ZIP 分发包

### 3.1 `.bsm` 模块包

必须是 ZIP，且**仅含一个 entry** `module.json`（UTF-8）。写：`ZipOutputStream` + `putNextEntry`（`actors/ModuleDefinition.java:179-190`）；读：`ZipFile.getEntry("module.json")`（`:192-204`）。`extra` 以 JSON 片段内嵌在 `module.json`，不是独立 entry。

`module.json` 顶层（`ModuleDefinition.java:85-125`）：

```
format "bbs-module" / version 1 / id / name / author / depends[]
appliesTo { mode("ALL"), actorIds[], partIds[] }
values[]  { key, label, type("float"|"int"|"color"|"bool"|"vec3"|"enum"),
            default?, keyframeable(false), min(0.0), max(1.0) }
extra {}
```

兼容：读取失败时回退按纯 JSON 读（存量坏文件 salvaging，`ModuleDefinition.java:206-221`）；保存时强制重写为 ZIP（`ModuleRegistry.java:146-149`）。该回退仅作迁移路径，新文件禁止写纯 JSON。

### 3.2 WorkPackage `.zip`

entry：`manifest.json`、`actors/<file>.bsa`、`actions/<file>.bsac`、`items/<file>.bsi`、`images/<key>.<ext>`、`assets/<相对路径>`、`scenes/<file>`、可选 `project.json`（`distribution/WorkPackage.java:56-73, 218-303`）。

`manifest.json`（`:490-527`）：`format`(`bbs-workpackage`) / `version`(1) / `id` / `name` / `author` / `modVersion` / `createdAt` / `actors[]` / `actions[]` / `items[]` / `images[]` / `assets[]` / `scenes[]` / `project`(bool)。导入拒绝 `..` 与绝对路径（`:653`）。

编辑器入口：命令面板「导出 / 导入作品包」，读写 `<gameDir>/bbs_editor/packages/`；导出收集角色库/物品库/动作库、`assets/` 全部相对路径及当前项目场景与 `project.json`，导入先 `validate` 再以 `OVERWRITE` 策略 `importInto`。

---

## 4. 旁表（config/bbs/*）

全部为普通 Gson JSON，**无 format/version 头、无备份、非原子写**，静态 `Map` 缓存 + `static{load()}`，变更时全量 `Files.write`，异常静默吞掉。

| 文件 | 类 | 顶层结构 |
|---|---|---|
| `config/bbs/cameratrack/cameratrack.json` | `CameraTrackStore` | `{ filmId: [cameraClipId,...] }` |
| `config/bbs/trackorder/trackorder.json` | `TrackOrderStore` | `{ filmId: [replayId,...] }` |
| `config/bbs/trackprops/trackprops.json` | `TrackPropStore` | `{ "<filmId>/<replayId>": {blendMode,opacity,matteSource,matteMode} }` |
| `config/bbs/leashes/leashes.json` | `LeashStore` | `{ "<filmId>/<leashedId>": LeashLink }` |
| `config/bbs/leashbones/leashbones.json` | `LeashBoneStore` | `{ "<filmId>/<replayId>": {bone,offset[3]} }` |

`LeashLink` 字段（`LeashStore.java:196-203`）：`holderReplayId`, `leashedReplayId`, `holderBone`, `leashedBone`, `holderType`(`replay`|`proxy`), `holderX/Y/Z`, `startTick`/`endTick`(-1=常驻)。

注意 `BBSMod.getSettingsPath()`（`BBSMod.java:344-357`）在项目激活时把部分配置重定向到 `<project>/settings/<path>`，因此这些文件不一定真在 `config/bbs/` 下。

---

## 5. 落盘工程约束

- **定义文件**（`.bsa`/`.bsi`/`.bsac`/`.bsm`）：写 `<target>.tmp` 再 `Files.move(tmp, target, REPLACE_EXISTING, ATOMIC_MOVE)`；无备份。例：`ActorLibrary.java:129-133`。
- **Film 备份**：`BaseManager.save()`（`utils/manager/BaseManager.java:63-111`）先备份到 `_<name>/<name>.<yyyy_MM_dd_HH>[_X0].dat`，主文件非原子写。
- **坏文件**：统一 `catch(Throwable)` → `LOGGER.warn("...读取失败，已跳过")` → 跳过，不抛出中断整批加载。
- **扫描**：定义文件库单层 `folder.listFiles()`，非递归，无排序保证；缓存懒加载，外部改动不自动失效。
- **孤儿清理**：`removeStaleFiles()` 按 id 删除改名前的旧文件（如 `ActorLibrary.java:196-235`）。
- **迁移**：`ActionGroupLibrary.migrateLegacy()`（`:289-333`）把 `config/bbs/action_groups.json`（BBS1 `Clips`）拆成 `.bsac` 并重命名为 `.migrated`。
- **引用规则**：角色→模块、序列→场景/序列均用绝对 ID 引用（`bbsn:<type>:<uuid32>`），不内嵌；序列嵌套必须环检测 + 深度上限 8（`SequenceManager.java:38-39, 189-239`）。
- **路径安全**：导出场景名需 `sanitize` 剥除 `[\\/:*?"<>|]`；WorkPackage 拒绝 `..` 与绝对路径。

---

## 6. 写读对称审计清单（回归测试项）

任何改动触及这些字段时必须跑对存读往返验证：

| 项 | 风险 | 当前状态 |
|---|---|---|
| `Replay.masked` | 曾漏 `add()` 进 ValueGroup → UI 可改但重开丢失 | 已修（`Replay.java:71-73`） |
| `AnimationPart` 关键帧时间 | `fromData` 乘 20F，`toData` 必须除 20F | 已修（`AnimationPart.java:130-131`） |
| `ModuleRegistry` 保存 | 曾写纯 JSON 但读端按 ZIP → 保存即坏 | 已修（写 ZIP + 纯 JSON 回退） |
| `format`/`version` 头 | 四个格式写了从不校验 | 已修（`FormatHeader.validate` 接四端） |
| `SequenceRef.in/out` | 落盘但不推页面 | 已修 |
| 根状态 `s.actionGroups` | 素材箱"通用动作"永远空 | 已修 |
| `Scene.lightKeys` ↔ `propTracks[0].keys` | 双写同步 | 读时 `ensurePropTracks()` 从旧字段迁移（`Scene.java:70-93`） |
| `DataStorageUtils` BBS1↔NBT | `ShortArrayType` → `IntArrayTag` 类型丢失 | 未修；仅用于网络/BlockState/ItemStack，不用于文件落盘 |
| `DataStorageUtils.writeToBytes` | 序列化异常被吞返回 `byte[0]`，可能写出空文件 | 未修 |
| `config/bbs/*` 旁表 | 无版本头 / 非原子 / 无备份 / 异常静默 | 未修；字段变更会静默丢数据 |

---

## 7. 新增格式或改字段的强制流程

1. 先更新本文档对应章节，再改代码。
2. 定义文件必须带 `format` + `version`，并接 `FormatHeader.validate`。
3. 写出前 `ensureId()`；禁止用显示名当 ID。
4. 写读对称：新增字段必须同时在 `toData`/`fromData`（或 `toJson`/`fromJson`）注册，并补往返测试。
5. 二进制格式不得改动 0…11 的 type id 与字节宽度。
6. 落盘用 `.tmp` + `ATOMIC_MOVE`；坏文件记日志跳过，不得中断整批加载。
7. 涉及引用的必须做环检测与深度限制。
