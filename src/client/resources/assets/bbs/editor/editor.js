/* ===== inline i18n fallback (generated from EditorStrings.java) =====
   Lets S(k) return a localized value before window.bbsState.strings is pushed,
   so the editor never flashes untranslated text on startup. DO NOT EDIT BY HAND. */
var BBS_DEFAULT_STRINGS = {
  "app.title": "BBS 编辑器",
  "menu.save": "保存",
  "preview.exit": "退出预览世界",
  "preview.notEntered": "未进入",
  "preview.local": "本地预览",
  "menu.close": "关闭",
  "menu.file": "文件",
  "menu.edit": "编辑",
  "menu.view": "视图",
  "menu.track": "轨道",
  "menu.window": "窗口",
  "menu.newScene": "新建场景",
  "menu.newCharacter": "新建角色",
  "menu.exitEditor": "退出编辑器",
  "menu.exit": "退出编辑器",
  "menu.undo": "撤销",
  "menu.redo": "重做",
  "menu.camFollow": "跟随相机",
  "menu.camFree": "自由相机",
  "menu.camOrbit": "轨道相机",
  "menu.camThird": "第三人称",
  "menu.actorControl": "演员控制",
  "menu.delSelectedClip": "删除选中剪辑",
  "menu.previewPlay": "预览播放",
  "menu.help": "帮助",
  "menu.helpTour": "新手引导",
  "menu.helpShortcuts": "快捷键一览",
  "menu.helpDoc": "教程文档",
  "tour.skip": "跳过",
  "tour.prev": "上一步",
  "tour.next": "下一步",
  "tb.play": "播放",
  "tb.playTitle": "播放/暂停（主时间轴·空格）",
  "tb.actionEditor": "动作编辑器",
  "tb.hint": "快速出片：点素材箱动作库卡片；右键素材箱可新建场景/角色",
  "tb.screenshot": "截图",
  "tl.toStart": "回到开头",
  "tl.toEnd": "跳到结尾",
  "vp.play": "播放",
  "vp.playTitle": "播放/暂停（主时间轴）",
  "clip.none": "无剪切",
  "clip.noneTitle": "剪切蒙版：无",
  "clip.rect": "矩形",
  "clip.rectTitle": "剪切蒙版：矩形",
  "clip.circle": "圆形",
  "clip.circleTitle": "剪切蒙版：圆形",
  "preview.loading": "正在加载世界…",
  "preview.empty": "暂无预览内容",
  "preview.world": "预览世界",
  "tl.newSeq": "＋序列",
  "tl.newSeqTitle": "新建序列",
  "tl.rename": "重命名",
  "tl.renameTitle": "重命名当前序列",
  "tl.delete": "删除",
  "tl.deleteTitle": "删除当前序列",
  "tl.zoomIn": "放大",
  "tl.zoomInTitle": "放大时间轴",
  "tl.zoomOut": "缩小",
  "tl.zoomOutTitle": "缩小时间轴",
  "tl.snap": "吸附",
  "tl.snapTitle": "吸附开关",
  "tl.snapOn": "吸附：开 (S)",
  "tl.snapOff": "吸附：关 (S)",
  "tl.more": "更多",
  "tl.moreTitle": "更多操作",
  "ae.playTitle": "播放动作编辑器预览",
  "tl.allKeyframes": "整体关键帧",
  "tl.shiftLeft": "所有关键帧左移 1 帧",
  "tl.shiftRight": "所有关键帧右移 1 帧",
  "tl.offsetFrames": "偏移帧数",
  "tl.offset": "偏移",
  "tl.offsetTitle": "按输入帧数偏移所有关键帧",
  "tl.tabMain": "主序列",
  "tl.tabNew": "+ 序列",
  "up.title": "新版本可用",
  "up.found": "发现新版本 ",
  "up.staged": "（已下载，待安装）",
  "up.download": "（点击下载并安装）",
  "up.btnStaged": "安装更新",
  "up.btnDownload": "下载并更新",
  "up.ignore": "忽略",
  "ctx.newItem": "新建项",
  "ctx.scene": "场景",
  "ctx.character": "角色",
  "ctx.particle": "粒子",
  "ctx.item": "物品",
  "ctx.camera": "相机",
  "ctx.saveWork": "保存作品",
  "ctx.closeEditor": "关闭编辑器",
  "ctx.splitAtPlayhead": "在播放头拆分",
  "ctx.deleteClip": "删除剪辑块",
  "ctx.actorControl": "演员控制",
  "ctx.charType": "角色类型",
  "ctx.keyframeChar": "关键帧角色",
  "ctx.actionChar": "动作角色",
  "ctx.playbackChar": "回放角色",
  "ctx.moveMode": "移动方式",
  "ctx.keyframePath": "关键帧路径（手动调）",
  "ctx.action": "动作",
  "ctx.openActionEditor": "打开动作编辑器",
  "ctx.newAction": "新建动作（MC 预设）",
  "ctx.equip": "装配装备",
  "ctx.toBackpack": "放入背包",
  "ctx.delete": "删除",
  "ctx.setKeyframeChar": "设为关键帧角色",
  "ctx.setActionChar": "设为动作角色",
  "ctx.selectOnTrack": "在轨道上选中",
  "ctx.renameCamera": "重命名相机",
  "ctx.exportCamera": "导出为文件（.cambbs）",
  "ctx.toBackpackCross": "放入背包（跨作品）",
  "ctx.deleteCamera": "删除相机",
  "ctx.renameCameraGroup": "重命名相机组",
  "ctx.exportCameraGroup": "导出为文件（.camgrp）",
  "ctx.deleteCameraGroup": "删除相机组",
  "ctx.packCameraGroup": "打包成相机组",
  "ctx.warnNotCamera": "所选含非相机，无法建相机组",
  "ctx.removeTrack": "移除轨道（保留角色）",
  "ctx.deleteReplay": "删除角色",
  "ctx.importBackpack": "导入到本作品",
  "ctx.deleteBackpackItem": "从背包删除",
  "ctx.openScene": "打开场景",
  "ctx.enterSequence": "进入序列",
  "dlg.new": "新建",
  "dlg.cancel": "取消",
  "dlg.ok": "确定",
  "dlg.close": "关闭",
  "dlg.rename": "重命名",
  "dlg.confirm": "确认",
  "dlg.renameSeq": "重命名序列",
  "dlg.renameCameraGroup": "重命名相机组",
  "dlg.renameCamera": "重命名相机",
  "dlg.deleteChar": "删除角色",
  "dlg.deleteCharMsg1": "确定删除角色「",
  "dlg.deleteCharMsg2": "」？该操作可通过 Ctrl+Z 撤销。",
  "dlg.unsaved": "未保存的更改",
  "dlg.unsavedMsg": "当前作品有未保存的更改，确定退出编辑器？",
  "ae.title": "动作编辑器",
  "ae.compose": "组合动作组",
  "ae.group": "▾ 动作组",
  "ae.timelineTitle": "时间轴（动作轨道 + 材质轨道：拖动块改起始帧，拖材质块右端 ▮ 改时长）",
  "ae.newActionBtn": "+ 新建动作",
  "ae.modePath": "路径",
  "ae.laneAction": "动作",
  "ae.laneMaterial": "材质",
  "ae.pathChannels": "行走路径关键帧通道（x / y / z / yaw）",
  "ae.actionList": "动作列表（拖到下方时间轴设置起始帧）",
  "ae.bodyChannels": "关键帧身体通道（选中后编辑关键帧）",
  "ae.rightHintAction": "从左侧选择一个动作进行编辑，或者从下方「材质」轨道点选一个材质片段进行编辑。",
  "ae.rightHintKeyframe": "从左侧选择一个身体通道，添加 / 删除关键帧；或点选下方「材质」轨道的片段。",
  "ae.composeConfirm1": "将把当前时间轴上的 <b>",
  "ae.composeConfirm2": "</b> 个动作组合成一个可复用动作组：<br>",
  "ae.composeConfirm3": "<br><br>确定组合？",
  "ae.f.name": "名称",
  "ae.f.duration": "时长 (duration)",
  "ae.f.frequency": "每组帧数 (frequency)",
  "ae.f.tick": "起始帧 (tick)",
  "ae.f.layer": "图层 (layer)",
  "ae.f.enabled": "启用",
  "ae.f.blendIn": "淡入 (blendIn)",
  "ae.f.blendOut": "淡出 (blendOut)",
  "ae.f.mode": "移动模式 (mode)",
  "ae.f.step": "步长 (每步方块)",
  "ae.f.blockPos": "方块坐标 (XYZ)",
  "ae.f.blockState": "方块 (ID)",
  "ae.f.drop": "破坏后掉落",
  "ae.f.progress": "破坏进度 (0-9)",
  "ae.f.deleteAction": "删除此动作",
  "ae.f.type": "类型",
  "ae.f.deleteMaterial": "删除此材质",
  "ae.f.deletePotion": "删除此药水",
  "ae.potHint": "药水效果轨道：在时间轴上添加 / 拖动 / 缩放药水片段，播放时会给角色附加对应状态效果（仅动作角色）。",
  "ae.pot.name": "名称",
  "ae.pot.effect": "效果显示名",
  "ae.pot.namePh": "药水片段名称",
  "ae.pot.effectPh": "效果显示名（如 速度）",
  "ae.pot.speed": "速度",
  "ae.pot.jump": "跳跃提升",
  "ae.pot.strength": "力量",
  "ae.pot.invis": "隐身",
  "ae.pot.fire": "抗火",
  "ae.loc.walk": "走路",
  "ae.loc.run": "奔跑",
  "ae.loc.idle": "空闲",
  "ae.scriptHint": "脚本在播放时运行，通过 bbs 接口操控这个角色。",
  "ae.scriptSrc": "脚本源码",
  "ae.saveScript": "保存脚本",
  "ae.exportJson": "导出为文件 (.json)",
  "ae.paramsHint": "自定义参数（数字，可被外部工具读取 / 导出分享）",
  "ae.addNumber": "+ 添加数字",
  "ae.mat.model": "模型 / Morph",
  "ae.mat.skin": "皮肤 / 贴图",
  "ae.mat.equip": "装备 / 物品",
  "ae.mat.itemPh": "minecraft:diamond_sword（留空=清除）",
  "ae.mat.itemId": "物品 ID (item)",
  "ae.mat.slot": "装备槽 (slot)",
  "ae.mat.modelTarget": "模型目标 (target)",
  "ae.mat.skinTarget": "贴图目标 (target)",
  "ae.mat.targetPh": "模型/Morph id，支持 MODEL:/PARTICLE:/group: 前缀",
  "ae.channelHead": "关键帧通道：",
  "ae.frames": "帧",
  "ae.addKeyframe": "◆ 添加关键帧",
  "ae.punchKeyframe": "◆ 播放头打帧",
  "ae.punchKeyframeTitle": "在当前播放位置打一个关键帧",
  "ae.frame": "帧",
  "ae.value": "值",
  "ae.noKeyframes": "暂无关键帧",
  "ae.preset.walk": "走路",
  "ae.preset.run": "奔跑",
  "ae.preset.idle": "空闲",
  "ae.preset.attack": "攻击",
  "ae.preset.swipe": "挥击",
  "ae.preset.break_block": "破坏方块",
  "ae.preset.place_block": "放置方块",
  "ae.preset.fishing": "钓鱼",
  "ae.preset.chat": "聊天",
  "ae.preset.command": "命令",
  "ae.preset.drop_item": "丢物品",
  "ae.preset.script": "脚本动作",
  "ae.blendMode": "图层混合模式 (Blend Mode)",
  "ae.opacity": "不透明度",
  "ae.matteSource": "蒙版源轨道 (Track Matte)",
  "ae.matteMode": "蒙版模式 (Matte Mode)",
  "ae.none": "(无)",
  "ae.editBig": "在大窗中编辑（上方面板）",
  "ae.closeDetail": "关闭详情",
  "ae.mask": "蒙版",
  "ae.firstPerson": "第一人称",
  "ae.shadow": "阴影",
  "ae.dockTitle": "动作编辑器（大窗模式）",
  "ae.max": "最大化",
  "rename.ph": "输入新名称",
  "form.name": "名称（留空自动命名）",
  "form.namePh": "可选",
  "form.world": "背景世界（角色在此世界中活动）",
  "form.noWorld": "（无 / 空白世界）",
  "form.itemId": "物品 ID（如 minecraft:stone）",
  "form.type": "角色形态（生物/模型/粒子/方块）",
  "form.model": "角色模型（游戏内注册的角色 / 玩家）",
  "form.modeSingle": "单选",
  "form.modeExpr": "自定义表达式",
  "form.modeGroup": "模型组",
  "form.noModel": "（无可用模型）",
  "form.modelPh": "如 minecraft:zombie 或自定义模型标识",
  "form.selected": "已选",
  "form.nameLabel": "名称",
  "create.camera": "新建相机",
  "create.sequence": "新建序列",
  "create.particle": "新建粒子",
  "create.item": "新建物品",
  "create.scene": "新建场景",
  "create.character": "新建角色",
  "type.mob": "生物",
  "type.model": "模型",
  "type.particle": "粒子",
  "type.block": "方块",
  "form.unit": "个",
  "bin.work": "作品：",
  "bin.sequence": "序列",
  "bin.cameraGroup": "相机组",
  "bin.charActions": "角色动作",
  "bin.backpack": "全局背包",
  "bin.title": "素材资源箱",
  "bin.createHint": "右键空白新建",
  
  "bin.collapse": "折叠/展开素材箱",
  "bin.worldOf": "世界：",
  "bin.ref": "引用",
  "bin.hintCreateCamera": "先用「右键素材箱空白处 › 新建项 › 相机」创建相机",
  "bin.hintSelectChar": "请先在「角色」分组里点选一个动作角色",
  "bin.scenes": "场景",
  "bin.character": "角色",
  "bin.entity": "实体",
  "bin.particle": "粒子",
  "bin.item": "物品",
  "bin.camera": "相机",
  "bin.camCount": " 台相机",
  "track.replay": "轨道",
  "track.audio": "音频",
  "track.audioEmpty": "音轨(暂无数据)",
  "track.clip": "剪辑 ",
  "track.previewPrefix": "拖到此处将新建轨道 › ",
  "clip.opHint": "拖动移动 · 拖两端改时长 · 单击选中 · 右键菜单",
  "cam.warnLostNow": "⚠ 相机丢失：当前帧没有相机覆盖，无法播放",
  "cam.warnOverlapNow": "⚠ 相机重叠：当前帧被多个相机覆盖",
  "cam.warnLost": "⚠ 相机丢失：时间轴存在无相机的区段",
  "cam.warnOverlap": "⚠ 相机重叠：时间轴存在多相机重叠的区段",
  "cam.recording": "录制中",
  "toast.charUnavailable": "该角色不可用",
  "toast.noActionToCompose": "没有可组合的动作，请先添加动作到时间轴",
  "toast.exitedPreview": "已退出预览世界",
  "toast.noActionGroup": "暂无动作组，先用「组合动作组」生成",
  "toast.addedGroup": "已加入动作组 @ tick ",
  "toast.setStartAction": "已设置起始帧：动作 #",
  "toast.setStartMaterial": "已设置起始帧：材质 #",
  "toast.atTick": " @ tick ",
  "film.prefix": "场景：",
  "ae.subActions": " 个子动作",
  "ae.matHint": "材质片段：在时间轴上拖动可改起始帧，拖右端 ▮ 可改时长。播放时在其区间内覆盖角色外观。",
  "ae.addMaterial": "+ 添加",
  "ae.disabled": "（已禁用）",
  "equip.charPrefix": "角色：",
  "equip.char": "角色",
  "equip.set": "装配",
  "equip.clear": "清除",
  "ae.mat.skinPh": "assets 贴图路径，如 skins/steve",
  "ae.slotMainHand": "主手",
  "ae.slotOffHand": "副手",
  "ae.slotHead": "头盔",
  "ae.slotChest": "胸甲",
  "ae.slotLegs": "护腿",
  "ae.slotFeet": "靴子",
  "dlg.deleteCharConfirm2": "」？将同时移除其轨道与关联引用，且不可撤销（可撤销上一步）。",
  "up.started": "已开始更新（MC 关闭后自动替换）",
  "dlg.deleteSeq": "删除序列",
  "dlg.deleteSeqMsg1": "确定删除序列「",
  "dlg.deleteSeqMsg2": "」？此操作不可撤销。",
  "toast.addedScene": "已放入当前场景：",
  "toast.dragGroupToAction": "动作组只能拖到角色动作轨",
  "toast.dropGroupToAction": "动作组只能放到角色动作轨",
  "toast.audioNotYet": "音轨暂未启用",
  "toast.cameraToCameraTrack": "相机只能放到「相机」轨",
  "toast.cameraTimeline": "已放入时间轴：相机 #",
  "toast.groupTimeline": "已加入时间轴：动作组 #",
  "toast.charToCharTrack": "角色只能放到角色轨",
  "toast.placeReorder": "已放入/重排时间轴：",
  "toast.trackToCharTrack": "轨道只能重排到角色轨",
  "toast.reorderTrack": "已重排轨道：",
  "toast.invalidDragType": "无效：只有相机/动作组能拖到时间轴",
  "toast.invalidPosition": "无效位置：请拖到右侧画布或下方时间轴",
  "ae.framesPrefix": "（共 ",
  "ae.framesBracket": "（",
  "ae.framesClose": "）",
  "splitter.assetWidth": "拖动调整素材箱宽度",
  "splitter.timelineHeight": "拖动调整时间轴高度",
  "ae.composeTitle": "把当前动作轨道上的多个子动作组合成一个可复用的动作组",
  "ae.groupTitle": "已合成的动作组：选中即加入当前角色时间轴，也可拖到下方时间轴",
};
var BBS_DEFAULT_STRINGS_EN = {
  "app.title": "BBS Editor",
  "menu.save": "Save",
  "preview.exit": "Exit Preview World",
  "preview.notEntered": "not entered",
  "preview.local": "Local preview",
  "menu.close": "Close",
  "menu.file": "File",
  "menu.edit": "Edit",
  "menu.view": "View",
  "menu.track": "Track",
  "menu.window": "Window",
  "menu.newScene": "New Scene",
  "menu.newCharacter": "New Character",
  "menu.exitEditor": "Exit Editor",
  "menu.exit": "Exit Editor",
  "menu.undo": "Undo",
  "menu.redo": "Redo",
  "menu.camFollow": "Follow Camera",
  "menu.camFree": "Free Camera",
  "menu.camOrbit": "Orbit Camera",
  "menu.camThird": "Third Person",
  "menu.actorControl": "Actor Control",
  "menu.delSelectedClip": "Delete Selected Clip",
  "menu.previewPlay": "Preview Playback",
  "menu.help": "Help",
  "menu.helpTour": "Getting Started",
  "menu.helpShortcuts": "Shortcuts",
  "menu.helpDoc": "Tutorial",
  "tour.skip": "Skip",
  "tour.prev": "Back",
  "tour.next": "Next",
  "tb.play": "Play",
  "tb.playTitle": "Play/Pause (Main Timeline - Space)",
  "tb.actionEditor": "Action Editor",
  "tb.hint": "Quick start: pick an action card in the asset box; right-click empty space to create scenes/characters",
  "tb.screenshot": "Screenshot",
  "tl.toStart": "Back to Start",
  "tl.toEnd": "Jump to End",
  "vp.play": "Play",
  "vp.playTitle": "Play/Pause (Main Timeline)",
  "clip.none": "No Clip",
  "clip.noneTitle": "Clip mask: None",
  "clip.rect": "Rectangle",
  "clip.rectTitle": "Clip mask: Rectangle",
  "clip.circle": "Circle",
  "clip.circleTitle": "Clip mask: Circle",
  "preview.loading": "Loading world…",
  "preview.empty": "No preview",
  "tl.newSeq": "+ Sequence",
  "tl.newSeqTitle": "New Sequence",
  "tl.rename": "Rename",
  "tl.renameTitle": "Rename Current Sequence",
  "tl.delete": "Delete",
  "tl.deleteTitle": "Delete Current Sequence",
  "tl.zoomIn": "Zoom In",
  "tl.zoomInTitle": "Zoom In Timeline",
  "tl.zoomOut": "Zoom Out",
  "tl.zoomOutTitle": "Zoom Out Timeline",
  "tl.snap": "Snap",
  "tl.snapTitle": "Snap Toggle",
  "tl.snapOn": "Snap: On (S)",
  "tl.snapOff": "Snap: Off (S)",
  "tl.more": "More",
  "tl.moreTitle": "More actions",
  "ae.playTitle": "Play (action editor preview)",
  "tl.splitTitle": "Split at Playhead (Shift+S)",
  "tl.allKeyframes": "All Keyframes",
  "tl.shiftLeft": "Shift all keyframes 1 frame left",
  "tl.shiftRight": "Shift all keyframes 1 frame right",
  "tl.offsetFrames": "Offset Frames",
  "tl.offset": "Offset",
  "tl.offsetTitle": "Offset all keyframes by entered frames",
  "tl.tabMain": "Main Sequence",
  "tl.tabNew": "+ Sequence",
  "up.title": "Update Available",
  "up.found": "New version found: ",
  "up.staged": "(downloaded, ready to install)",
  "up.download": "(click to download & install)",
  "up.btnStaged": "Install Update",
  "up.btnDownload": "Download & Update",
  "up.ignore": "Dismiss",
  "ctx.newItem": "New Item",
  "ctx.scene": "Scene",
  "ctx.character": "Character",
  "ctx.particle": "Particle",
  "ctx.item": "Item",
  "ctx.camera": "Camera",
  "ctx.saveWork": "Save Project",
  "ctx.closeEditor": "Close Editor",
  "ctx.splitAtPlayhead": "Split at Playhead",
  "ctx.deleteClip": "Delete Clip Block",
  "ctx.actorControl": "Actor Control",
  "ctx.charType": "Character Type",
  "ctx.keyframeChar": "Keyframe Character",
  "ctx.actionChar": "Action Character",
  "ctx.playbackChar": "Playback Character",
  "ctx.moveMode": "Movement",
  "ctx.keyframePath": "Keyframe Path (manual)",
  "ctx.action": "Action",
  "ctx.openActionEditor": "Open Action Editor",
  "ctx.newAction": "New Action (MC preset)",
  "ctx.equip": "Equip Gear",
  "ctx.toBackpack": "Add to Backpack",
  "ctx.delete": "Delete",
  "ctx.setKeyframeChar": "Set as Keyframe Character",
  "ctx.setActionChar": "Set as Action Character",
  "ctx.selectOnTrack": "Select on Track",
  "ctx.renameCamera": "Rename Camera",
  "ctx.exportCamera": "Export to File (.cambbs)",
  "ctx.toBackpackCross": "Add to Backpack (cross-project)",
  "ctx.deleteCamera": "Delete Camera",
  "ctx.renameCameraGroup": "Rename Camera Group",
  "ctx.exportCameraGroup": "Export to File (.camgrp)",
  "ctx.deleteCameraGroup": "Delete Camera Group",
  "ctx.packCameraGroup": "Pack into Camera Group",
  "ctx.warnNotCamera": "Selection contains non-camera, cannot create group",
  "ctx.removeTrack": "Remove Track (keep character)",
  "ctx.deleteReplay": "Delete Character",
  "ctx.importBackpack": "Import to Project",
  "ctx.deleteBackpackItem": "Delete from Backpack",
  "ctx.openScene": "Open Scene",
  "ctx.enterSequence": "Enter Sequence",
  "dlg.new": "New",
  "dlg.cancel": "Cancel",
  "dlg.ok": "OK",
  "dlg.close": "Close",
  "dlg.rename": "Rename",
  "dlg.confirm": "Confirm",
  "dlg.renameSeq": "Rename Sequence",
  "dlg.renameCameraGroup": "Rename Camera Group",
  "dlg.renameCamera": "Rename Camera",
  "dlg.deleteChar": "Delete Character",
  "dlg.deleteCharMsg1": "Delete character '",
  "dlg.deleteCharMsg2": "'? This can be undone with Ctrl+Z.",
  "dlg.unsaved": "Unsaved Changes",
  "dlg.unsavedMsg": "The current project has unsaved changes. Exit the editor?",
  "ae.title": "Action Editor",
  "ae.compose": "Compose Action Group",
  "ae.group": "▾ Action Groups",
  "ae.timelineTitle": "Timeline (action track + material track: drag blocks to change start frame, drag the right edge ▮ to change duration)",
  "ae.newActionBtn": "+ New Action",
  "ae.modePath": "Path",
  "ae.laneAction": "Action",
  "ae.laneMaterial": "Material",
  "ae.pathChannels": "Walk-path keyframe channels (x / y / z / yaw)",
  "ae.actionList": "Action list (drag to the timeline below to set the start frame)",
  "ae.bodyChannels": "Keyframe body channels (select to edit keyframes)",
  "ae.rightHintAction": "Select an action on the left to edit, or pick a material clip on the 'Material' track below.",
  "ae.rightHintKeyframe": "Select a body channel on the left to add / remove keyframes, or pick a clip on the 'Material' track below.",
  "ae.composeConfirm1": "Will combine <b>",
  "ae.composeConfirm2": "</b> actions on the current timeline into a reusable action group:<br>",
  "ae.composeConfirm3": "<br><br>Combine?",
  "ae.f.name": "Name",
  "ae.f.duration": "Duration",
  "ae.f.frequency": "Frames per group (frequency)",
  "ae.f.tick": "Start frame (tick)",
  "ae.f.layer": "Layer",
  "ae.f.enabled": "Enabled",
  "ae.f.blendIn": "Fade in (blendIn)",
  "ae.f.blendOut": "Fade out (blendOut)",
  "ae.f.mode": "Move mode",
  "ae.f.step": "Step (blocks per step)",
  "ae.f.blockPos": "Block pos (XYZ)",
  "ae.f.blockState": "Block (ID)",
  "ae.f.drop": "Drop on break",
  "ae.f.progress": "Break stage (0-9)",
  "ae.f.deleteAction": "Delete this action",
  "ae.f.type": "Type",
  "ae.f.deleteMaterial": "Delete this material",
  "ae.f.deletePotion": "Delete this potion",
  "ae.potHint": "Potion-effect track: add / drag / resize potion clips on the timeline; they apply status effects to the character during playback (action character only).",
  "ae.pot.name": "Name",
  "ae.pot.effect": "Effect display name",
  "ae.pot.namePh": "Potion clip name",
  "ae.pot.effectPh": "Effect display name (e.g. Speed)",
  "ae.pot.speed": "Speed",
  "ae.pot.jump": "Jump Boost",
  "ae.pot.strength": "Strength",
  "ae.pot.invis": "Invisibility",
  "ae.pot.fire": "Fire Resistance",
  "ae.loc.walk": "Walk",
  "ae.loc.run": "Run",
  "ae.loc.idle": "Idle",
  "ae.scriptHint": "The script runs during playback and controls this character via the bbs API.",
  "ae.scriptSrc": "Script Source",
  "ae.saveScript": "Save Script",
  "ae.exportJson": "Export to File (.json)",
  "ae.paramsHint": "Custom parameters (numbers, readable / shareable by external tools)",
  "ae.addNumber": "+ Add Number",
  "ae.mat.model": "Model / Morph",
  "ae.mat.skin": "Skin / Texture",
  "ae.mat.equip": "Equip / Item",
  "ae.mat.itemPh": "minecraft:diamond_sword (leave blank to clear)",
  "ae.mat.itemId": "Item ID (item)",
  "ae.mat.slot": "Equip slot (slot)",
  "ae.mat.modelTarget": "Model target (target)",
  "ae.mat.skinTarget": "Texture target (target)",
  "ae.mat.targetPh": "Model/Morph id, supports MODEL:/PARTICLE:/group: prefixes",
  "ae.channelHead": "Keyframe channel: ",
  "ae.frames": "frames",
  "ae.addKeyframe": "◆ Add Keyframe",
  "ae.punchKeyframe": "◆ Keyframe at Playhead",
  "ae.punchKeyframeTitle": "Add a keyframe at the current playhead",
  "ae.frame": "Frame",
  "ae.value": "Value",
  "ae.noKeyframes": "No keyframes",
  "ae.preset.walk": "Walk",
  "ae.preset.run": "Run",
  "ae.preset.idle": "Idle",
  "ae.preset.attack": "Attack",
  "ae.preset.swipe": "Swipe",
  "ae.preset.break_block": "Break Block",
  "ae.preset.place_block": "Place Block",
  "ae.preset.fishing": "Fishing",
  "ae.preset.chat": "Chat",
  "ae.preset.command": "Command",
  "ae.preset.drop_item": "Drop Item",
  "ae.preset.script": "Script Action",
  "ae.blendMode": "Layer Blend Mode",
  "ae.opacity": "Opacity",
  "ae.matteSource": "Matte Source Track",
  "ae.matteMode": "Matte Mode",
  "ae.none": "(none)",
  "ae.editBig": "Edit in large window (panel above)",
  "ae.closeDetail": "Close Details",
  "ae.mask": "Mask",
  "ae.firstPerson": "First Person",
  "ae.shadow": "Shadow",
  "ae.dockTitle": "Action Editor (large window)",
  "ae.max": "Maximize",
  "rename.ph": "Enter new name",
  "form.name": "Name (leave blank for auto-naming)",
  "form.namePh": "Optional",
  "form.world": "Background World (where the character acts)",
  "form.noWorld": "(none / blank world)",
  "form.itemId": "Item ID (e.g. minecraft:stone)",
  "form.type": "Character Form (mob/model/particle/block)",
  "form.model": "Character Model (in-game registered character / player)",
  "form.modeSingle": "Single",
  "form.modeExpr": "Custom Expression",
  "form.modeGroup": "Model Group",
  "form.noModel": "(no models available)",
  "form.modelPh": "e.g. minecraft:zombie or custom model id",
  "form.selected": "Selected",
  "form.nameLabel": "Name",
  "create.camera": "New Camera",
  "create.sequence": "New Sequence",
  "create.particle": "New Particle",
  "create.item": "New Item",
  "create.scene": "New Scene",
  "create.character": "New Character",
  "type.mob": "Mob",
  "type.model": "Model",
  "type.particle": "Particle",
  "type.block": "Block",
  "form.unit": "",
  "bin.work": "Project: ",
  "bin.sequence": "Sequence",
  "bin.cameraGroup": "Camera Group",
  "bin.charActions": "Character Actions",
  "bin.backpack": "Global Backpack",
  "bin.title": "Asset Library",
  "bin.createHint": "Right-click empty to create",
  
  "bin.collapse": "Collapse/Expand asset box",
  "bin.worldOf": "World: ",
  "bin.ref": "Ref",
  "bin.hintCreateCamera": "Right-click empty asset-box space › New Item › Camera to create a camera first",
  "bin.hintSelectChar": "Select an action character in the Character group first",
  "bin.scenes": "Scenes",
  "bin.character": "Character",
  "bin.entity": "Entity",
  "bin.particle": "Particle",
  "bin.item": "Item",
  "bin.camera": "Camera",
  "bin.camCount": " cameras",
  "track.replay": "Track",
  "track.audio": "Audio",
  "track.audioEmpty": "Audio track (no data)",
  "track.clip": "Clip ",
  "track.previewPrefix": "Drop here to create a track › ",
  "clip.opHint": "Drag to move · drag edges to resize · click to select · right-click for menu",
  "cam.warnLostNow": "⚠ Camera missing: no camera covers the current frame, cannot play",
  "cam.warnOverlapNow": "⚠ Camera overlap: current frame covered by multiple cameras",
  "cam.warnLost": "⚠ Camera missing: timeline has segments with no camera",
  "cam.warnOverlap": "⚠ Camera overlap: timeline has segments covered by multiple cameras",
  "cam.recording": "Recording",
  "toast.charUnavailable": "This character is unavailable",
  "toast.noActionToCompose": "No actions to combine; add actions to the timeline first",
  "toast.exitedPreview": "Exited preview world",
  "toast.noActionGroup": "No action groups yet; use 'Compose Action Group' first",
  "toast.addedGroup": "Added to action group @ tick ",
  "toast.setStartAction": "Set start frame: action #",
  "toast.setStartMaterial": "Set start frame: material #",
  "toast.atTick": " @ tick ",
  "film.prefix": "Scene: ",
  "ae.subActions": " sub-actions",
  "ae.matHint": "Material clip: drag on the timeline to change the start frame, drag the right edge ▮ to change the duration. During playback it overrides the character's appearance within its interval.",
  "ae.addMaterial": "+ Add",
  "ae.disabled": "(disabled)",
  "equip.charPrefix": "Character: ",
  "equip.char": "Character",
  "equip.set": "Equip",
  "equip.clear": "Clear",
  "ae.mat.skinPh": "assets skin path, e.g. skins/steve",
  "ae.slotMainHand": "Main Hand",
  "ae.slotOffHand": "Off Hand",
  "ae.slotHead": "Head",
  "ae.slotChest": "Chest",
  "ae.slotLegs": "Legs",
  "ae.slotFeet": "Feet",
  "dlg.deleteCharConfirm2": "'? This also removes its track and references, and cannot be undone (the previous step can be undone).",
  "up.started": "Update started (auto-applied after MC closes)",
  "dlg.deleteSeq": "Delete Sequence",
  "dlg.deleteSeqMsg1": "Delete sequence '",
  "dlg.deleteSeqMsg2": "'? This cannot be undone.",
  "toast.addedScene": "Added to current scene: ",
  "toast.dragGroupToAction": "Action groups can only be dragged onto the character-action track",
  "toast.dropGroupToAction": "Action groups can only be dropped on the character-action track",
  "toast.audioNotYet": "Audio track not enabled yet",
  "toast.cameraToCameraTrack": "Cameras can only go on the camera track",
  "toast.cameraTimeline": "Added to timeline: camera #",
  "toast.groupTimeline": "Added to timeline: action group #",
  "toast.charToCharTrack": "Characters can only go on the character track",
  "toast.placeReorder": "Placed/reordered on timeline: ",
  "toast.trackToCharTrack": "Tracks can only be reordered on the character track",
  "toast.reorderTrack": "Reordered track: ",
  "toast.invalidDragType": "Invalid: only cameras or action groups can be dropped here",
  "toast.invalidPosition": "Invalid position: drop onto the canvas on the right or the timeline below",
  "ae.framesPrefix": " (",
  "ae.framesBracket": " (",
  "ae.framesClose": ")",
  "splitter.assetWidth": "Drag to resize the asset box",
  "splitter.timelineHeight": "Drag to resize the timeline",
  "ae.composeTitle": "Combine the sub-actions on the current action track into a reusable action group",
  "ae.groupTitle": "Composed action groups: select to add to the current character timeline, or drag onto the timeline below",
};


/* ===== 声明式页面系统（规范 §3 P0）：layout schema + 页面构建器 =====
   内置页与脚本页同源：一份 layout schema（row/col/dock/widget/split）+ 一组 data-a 动作。
   构建器把 schema 转成 DOM，把 #widgetPool 中按 data-widget 标记的部件节点挂载到对应 region；
   部件内部命令式代码与事件绑定原样保留，data-a/send/BBS_ACTION 桥接不动。 */
var BBS_PAGES = {
  editor: {
    id: 'editor', title: '编辑器', builtin: true,
    layout: {
      type: 'row', id: 'mid', cls: 'mid', children: [
        { type: 'dock', side: 'left', id: 'dockLeft' },
        { type: 'widget', widget: 'resourceLibrary' },
        { type: 'split', axis: 'x', id: 'splitV' },
        { type: 'col', id: 'rightCol', children: [
          { type: 'widget', widget: 'viewport3d' },
          { type: 'split', axis: 'y', id: 'splitH' },
          { type: 'widget', widget: 'timeline' }
        ]},
        { type: 'widget', widget: 'inspector' },
        { type: 'dock', side: 'right', id: 'dockRight' }
      ]
    }
  }
};
var BBS_ACTIVE_PAGE = 'editor';
var BBS_PAGE_OVERRIDE = {}; /* id -> layout 对象（来自 getPageLayout 的持久化覆盖） */

/* 部件只能从池里"借"一次：bbsBuildPage 会把它 appendChild 到 #pageRoot，
   原节点就此离开 #widgetPool。Java 的 getPageLayout 回推（哪怕 layout 为 null）
   会再构建一次页面，旧写法第二次 querySelector 就返回 null → 时间轴/素材箱/
   预览整块消失，renderTimeline 里 ruler 变 null，每帧抛异常，所有新建入口全废。
   缓存首次取到的节点，重复构建时把它重新挂载，部件和已绑事件都还在。 */
var BBS_WIDGET_CACHE = {};
function bbsWidgetEl(name){
  if(BBS_WIDGET_CACHE[name]) return BBS_WIDGET_CACHE[name];
  var el = document.querySelector('#widgetPool [data-widget="' + name + '"]');
  if(el) BBS_WIDGET_CACHE[name] = el;
  return el;
}
function bbsBuildNode(node){
  if(!node) return null;
  if(node.type === 'row' || node.type === 'col'){
    var el = document.createElement('div');
    el.className = node.cls || (node.type === 'col' ? 'right' : 'mid');
    if(node.id) el.id = node.id;
    (node.children || []).forEach(function(c){ var ch = bbsBuildNode(c); if(ch) el.appendChild(ch); });
    return el;
  }
  if(node.type === 'dock'){
    var d = document.createElement('div');
    d.className = 'dock ' + (node.side === 'right' ? 'right' : 'left');
    d.id = node.id || ('dock' + (node.side === 'right' ? 'Right' : 'Left'));
    var rail = document.createElement('div'); rail.className = 'dock-rail'; d.appendChild(rail);
    return d;
  }
  if(node.type === 'split'){
    var s = document.createElement('div');
    s.className = node.axis === 'y' ? 'splitter-h' : 'splitter-v';
    s.id = node.id;
    return s;
  }
  if(node.type === 'widget'){
    var w = bbsWidgetEl(node.widget); /* 已存在于 #widgetPool，移动即挂载 */
    if(w && node.bind) w.setAttribute('data-bind', node.bind);
    return w;
  }
  return null;
}
function bbsBuildPage(id){
  var page = BBS_PAGES[id]; if(!page) return;
  var layout = BBS_PAGE_OVERRIDE[id] || page.layout;
  var root = document.getElementById('pageRoot');
  if(!root) return;
  root.innerHTML = '';
  var tree = bbsBuildNode(layout);
  if(tree) root.appendChild(tree);
}
function bbsSwitchPage(id){
  if(!BBS_PAGES[id]) return;
  BBS_ACTIVE_PAGE = id;
  bbsBuildPage(id);
  bbsRenderPageTabs();
  if(window.renderAll) renderAll();
}
function bbsRenderPageTabs(){
  var bar = document.getElementById('pageTabs'); if(!bar) return;
  bar.innerHTML = '';
  Object.keys(BBS_PAGES).forEach(function(id){
    var p = BBS_PAGES[id];
    var t = document.createElement('div');
    t.className = 'page-tab' + (id === BBS_ACTIVE_PAGE ? ' active' : '');
    t.textContent = p.title;
    t.dataset.page = id;
    t.onclick = function(){ bbsSwitchPage(id); };
    bar.appendChild(t);
  });
}
function bbsRegisterPage(spec){
  if(!spec || !spec.id) return;
  BBS_PAGES[spec.id] = { id: spec.id, title: spec.title || spec.id, builtin: false, layout: spec.layout };
  bbsRenderPageTabs();
}
window.bbsRegisterPage = bbsRegisterPage;
window.bbsSetPageLayout = function(id, layout){
  if(!id) return;
  if(layout) BBS_PAGE_OVERRIDE[id] = layout; else delete BBS_PAGE_OVERRIDE[id];
  if(id === BBS_ACTIVE_PAGE) bbsBuildPage(id);
};
/* 启动：构建内置页 + 标签页（必须在 dock.js 解析前完成，dock.js 依赖 .mid/#dockLeft/#dockRight） */
(function(){
  var bar = document.getElementById('pageTabs');
  if(!bar){ bar = document.createElement('div'); bar.id = 'pageTabs'; bar.className = 'page-tabs';
    var tb = document.querySelector('.toolbar-slim'); if(tb) tb.appendChild(bar); }
  bbsBuildPage('editor');
  bbsRenderPageTabs();
})();

var ICON = {
  work:'svg/work.svg', scene:'svg/scene.svg', sequence:'svg/sequence.svg',
  character:'svg/gip-character.svg', entity:'svg/entity.svg', particle:'svg/particle.svg',
  item:'svg/item.svg', backpack:'svg/backpack.svg', camera:'svg/gip-camera.svg',
  alert:'svg/gip-exclamation.svg', info:'svg/gip-info.svg', ok:'svg/gip-tick.svg',
  error:'svg/gip-cross.svg', loading:'svg/gip-loading-ring.svg', progress:'svg/gip-progress.svg',
  keyframe:'svg/gip-diamonds.svg', easeIn:'svg/gip-ease-in.svg', easeOut:'svg/gip-ease-out.svg',
  easeInOut:'svg/gip-ease-in-out.svg', linear:'svg/gip-linear.svg',
  firstFrame:'svg/gip-first-frame.svg', prevFrame:'svg/gip-previous-frame.svg',
  nextFrame:'svg/gip-next-frame.svg', lastFrame:'svg/gip-last-frame.svg',
  visible:'svg/gip-visible.svg', invisible:'svg/gip-invisible.svg',
  earth:'svg/gip-earth.svg', map:'svg/gip-map.svg', level:'svg/gip-level.svg',
  user:'svg/gip-user-avatar.svg', bone:'svg/gip-bone.svg',
  save:'svg/gip-save.svg', export:'svg/gip-export.svg', import:'svg/gip-import.svg',
  folder:'svg/gip-folder.svg', undo:'svg/gip-undo.svg', redo:'svg/gip-redo.svg',
  copy:'svg/gip-copy.svg', paste:'svg/gip-paste.svg', pencil:'svg/gip-pencil.svg',
  code:'svg/gip-code.svg', wrench:'svg/gip-wrench.svg', settings:'svg/gip-settings.svg',
  zoomIn:'svg/gip-zoom-in.svg', zoomOut:'svg/gip-zoom-out.svg', expand:'svg/gip-expand.svg',
  trash:'svg/gip-trash.svg', minus:'svg/gip-minus.svg',
  play:'svg/gip-play.svg', pause:'svg/gip-pause.svg', stop:'svg/gip-stop.svg'
};
var itemTarget = null;   /* {type, id} of the asset item right-clicked */
var bagTarget = null;    /* name of the backpack item right-clicked */
var selectedClip = -1;
var selectedClips = new Set();   /* stable clip ids selected with Ctrl */
var selKf = null;              /* selected keyframe {channel, index} for Delete key */
var pendingGroupIds = [];        /* clip ids staged for "打包成组" */
var selectedChar = -1;   /* index of the character selected in the asset box */
var assetBox = document.getElementById('assetBox');
var btnCollapse = document.getElementById('btnCollapse');
var assetList = document.getElementById('assetList');
var pxPerTickScale = 1;   /* B2: timeline zoom factor (session only) */
var snapEnabled = true;   /* B2: timeline snap toggle (placeholder) */
var assetDetailActive = false;   /* B4: asset-detail panel visibility transition guard */
var preFocusLeftW = null;   /* B4: width to restore after unfocusing a character */

var __lastCursor = -1;
function send(a, p){ p = p || {}; p.a = a;
  if(a === 'setCursor'){ var t = p.tick|0; if(t === __lastCursor) return; __lastCursor = t; }
  console.log('BBS_ACTION:' + JSON.stringify(p));
  /* 只有真正存盘的 save 才闪保存指示。以前每次 send（包括播放、移光标）都闪
     "保存中…"再回"自动保存"，让人误以为改动已自动落盘，实际并没有。 */
  if(a === 'save' && window.__sbSaveFlash) window.__sbSaveFlash(); }

/* ===== .eval 曲线库缓存 =====
   曲线/路径/函数/组件统一资产（任务书 §5）。renderAll 是同步的，不能在里面等后端；
   首次渲染发一次 evalList，回执填缓存后再触发一次 renderAssets。 */
var evalCurveCache = null;
var evalCurveSeq = 0;
window.__bbsEvalResult = function(r){
  if(!r) return;

  /* 读取单个资产：拿到 code 后套用到当前角色轨。 */
  if(r.ok && r.asset){
    var a = r.asset;
    if(typeof selectedChar === 'undefined' || selectedChar == null || selectedChar < 0){
      if(typeof toast === 'function') toast('请先选中一个角色，再套用曲线', true);
      return;
    }
    if(a.kind === 'curve' && a.code){
      /* 曲线 → 当前选中动作片段的 easeScript（通过检查器字段；这里发统一属性） */
      send('aeSetEaseScript', { value: a.code });
      if(typeof toast === 'function') toast('已套用曲线：' + (a.name || a.id));
    } else if(a.kind === 'path' && a.code){
      send('aeSetPathField', { field: 'pathScript', value: a.code });
      if(typeof toast === 'function') toast('已套用路径：' + (a.name || a.id));
    } else {
      if(typeof toast === 'function') toast('这类 .eval 需在节点图/动作编辑器里引用', true);
    }
    return;
  }

  if(r.ok && Array.isArray(r.assets) && r.assets.every(function(a){ return !a.code; })){
    /* 列表请求（摘要）：只含 curve/path 类，可拖可套 */
    evalCurveCache = r.assets.filter(function(a){ return a.kind === 'curve' || a.kind === 'path'; });
    if(typeof renderAssets === 'function' && window.bbsState) renderAssets(window.bbsState);
  }
};
function requestEvalCurves(){
  if(evalCurveCache) return;
  send('evalList', { kind: '', __id: 'eval' + (++evalCurveSeq) });
}

/* ===== 指针归属上报 v3（页面拥有一切） =====
   v1 白名单 / v2 黑名单都留了「画布上交还 Java」的口子——而 Java 那条老相机路
   是半死的，结果就是「鼠标变可点、点了没反应」。页面 canvas 自带完整的
   orbit / 选角 / gizmo / 滚轮推拉实现，根本不需要 Java 吞任何输入：
   永久 html:1，Java 侧的吞事件门从此常闭。 */
var __ptrOwner = null;
var __ptrX = Math.round(window.innerWidth / 2);
var __ptrY = Math.round(window.innerHeight / 2);

function __ptrOverHtml(){
  return true;
}
/* 只在归属真的翻转时才发消息 —— 指针动一下就发一条会把 Java 侧刷爆。 */
function __syncPtrOwner(x, y){
  if(typeof x === 'number'){ __ptrX = Math.round(x); __ptrY = Math.round(y); }
  var on = __ptrOverHtml();
  if(on === __ptrOwner) return;
  __ptrOwner = on;
  send('pointerOwner', { html: on ? 1 : 0 });
}
/* 指针一动就重新判定。elementFromPoint 只做一次命中测试，比任何轮询都便宜。
   （右键菜单/弹窗是在指针处或全屏出现的，它们的开关处另外各补一次，不必等指针再动。） */
document.addEventListener('mousemove', function(e){ __syncPtrOwner(e.clientX, e.clientY); }, true);

/* ----- 诊断：把「点击落在哪个菜单元素」和「页面内 JS 异常」上报到 Java 日志 -----
   目的是让"点了没反应"能一眼定性：菜单点击若一条都没上来，说明 CEF 根本没投递
   click 事件（输入层问题）；若上来了但没动作，说明是页面/后端逻辑问题。
   只记录右键菜单内的点击，避免拖拽/播放等高频点击刷屏。 */
window.addEventListener('error', function(e){
  try{ send('__jsError', { msg:String((e && e.message) || ''), file:String((e && e.filename) || ''), line:(e && e.lineno) || 0 }); }catch(_){}
});
window.addEventListener('unhandledrejection', function(e){
  try{ send('__jsError', { msg:'unhandledrejection: ' + String(e && e.reason), file:'', line:0 }); }catch(_){}
});
document.addEventListener('click', function(e){
  try{
    var t = e.target || {};
    var inMenu = !!(t.closest && t.closest('.context-menu, .menu-dropdown'));
    if(!inMenu) return;
    var sel = t.id ? ('#' + t.id)
      : ((t.getAttribute && t.getAttribute('data-a')) ? ('[data-a=' + t.getAttribute('data-a') + ']')
      : ('.' + String(t.className || '').split(' ')[0]));
    send('__click', { tag:(t.tagName || '?'), sel:sel });
  }catch(_){}
}, true);

/* ----- state-injected i18n -----
   Labels come from window.bbsState.strings (built by EditorStrings on the Java
   side and pushed with the state). S(k) returns the translated string, or the
   key itself as a final fallback so a missing entry never blanks the UI.
   applyStaticI18n() rewrites every [data-i18n] element (and title/placeholder
   variants) once per render, so a language switch re-paints the whole chrome
   without a page reload. */
function S(k){ var s = window.bbsState && window.bbsState.strings; if(s && s[k] != null) return s[k]; var lang = (window.bbsState && window.bbsState.lang) || 'zh_cn'; var d = (lang === 'en_gb' && typeof BBS_DEFAULT_STRINGS_EN !== 'undefined') ? BBS_DEFAULT_STRINGS_EN[k] : ((typeof BBS_DEFAULT_STRINGS !== 'undefined') ? BBS_DEFAULT_STRINGS[k] : null); return (d != null) ? d : k; }

function applyStaticI18n(){
  var nodes = document.querySelectorAll('[data-i18n]');
  for (var i = 0; i < nodes.length; i++){
    var el = nodes[i];
    var key = el.getAttribute('data-i18n');
    var texts = [];
    for (var c = 0; c < el.childNodes.length; c++){ if (el.childNodes[c].nodeType === 3) texts.push(el.childNodes[c]); }
    if (texts.length === 1) texts[0].nodeValue = S(key);
  }
  var tt = document.querySelectorAll('[data-i18n-title]');
  for (var j = 0; j < tt.length; j++){ tt[j].setAttribute('title', S(tt[j].getAttribute('data-i18n-title'))); }
  var ph = document.querySelectorAll('[data-i18n-ph]');
  for (var p = 0; p < ph.length; p++){ ph[p].setAttribute('placeholder', S(ph[p].getAttribute('data-i18n-ph'))); }
  if(typeof updateSnapUI === 'function') updateSnapUI();   /* 吸附提示文案随语言重涂 */
}

/* ----- HTML 原生弹窗（替代被 MCEF 全屏覆盖挡住的 Swing 命名窗口） ----- */
function isCreateAction(a){
  return a === 'newScene' || a === 'newCamera' || a === 'newSequence' ||
         a === 'newItem' || a === 'newCharacter';
}
/* ----- HTML 原生弹窗：替代被 MCEF 全屏遮挡的 Swing 命名窗口 -----
   新建动作统一走这里。弹窗本身就在编辑器页面内，全屏/窗口化都能正常弹出，
   不会像系统级 Swing 窗口那样被独占全屏压住，也不存在坐标错位问题。 */
var CREATE_META = {
  newScene:    { title:'create.scene', action:'createScene',    fields:['name','world'] },
  newCamera:   { title:'create.camera', action:'createCamera',   fields:['name'] },
  newSequence: { title:'create.sequence', action:'createSequence', fields:['name'] },
  newItem:     { title:'create.item', action:'createItem',     fields:['id'] },
  newCharacter:{ title:'create.character', action:'createCharacter',fields:['name','type','charType','model'] }
};
function modalField(label, html){
  var f = document.createElement('div'); f.className = 'modal-field';
  var l = document.createElement('label'); l.textContent = label; f.appendChild(l);
  var tmp = document.createElement('div'); tmp.innerHTML = html;
  f.appendChild(tmp.firstElementChild);
  return f;
}
/* ===== 对话框互斥 =====
   页面现在有 8 张 .modal-mask（新建 / 动作编辑器 / 装备 / 重命名 / 确认 / 动作信息 /
   特效工作区 / 快速创作台），外加教程浮层与命令面板。
   它们以前互不知道对方存在：任何一张没被关掉，就会把之后打开的对话框整个盖住，
   表现出来就是「弹窗看得见、按钮点不动、输入框进不去」，而且日志里查不到任何线索
   （点击压根没落到按钮上）。所有对话框统一走这里，保证同一时刻只留一张。
   名单不再硬编码 —— 硬编码那份只写了 4 个，导致特效和快速创作台能同时打开叠在一起。
   改成运行时按选择器枚举，以后新增弹窗只要带 .modal-mask 就自动纳入互斥。 */
var MODAL_SELECTOR = '.modal-mask, #tutModal, .cmd-palette';
function showModalLayer(el){
  if(!el) return;
  document.querySelectorAll(MODAL_SELECTOR).forEach(function(m){
    if(m !== el && m.classList.contains('show')) m.classList.remove('show');
  });
  el.classList.add('show');

  /* 对话框是全屏遮罩，不管指针停在哪都压在它上面 —— 立刻把指针归属交回 HTML，
     否则确定/取消的左键会被预览视口那套轨道相机吞掉。 */
  __syncPtrOwner();
}
/* 状态驱动的弹窗（动作编辑器 / 装备）不能被 renderAll 每次推送都"清场"，
   否则用户在特效台工作时一次状态刷新就把窗口关了。只在它从隐藏变显示的那一刻互斥。 */
function showStateModal(el){
  if(!el || el.classList.contains('show')) return false;
  showModalLayer(el);
  return true;
}
function openCreateModal(type){
  var m = CREATE_META[type]; if(!m) return;
  hideMenus();
  document.getElementById('modalTitle').textContent = S(m.title);
  var body = document.getElementById('modalBody'); body.innerHTML = '';
  var refs = {};
  if(m.fields.indexOf('name') >= 0){
    body.appendChild(modalField(S('form.name'), '<input id="mName" type="text" placeholder="' + S('form.namePh') + '">'));
    refs.name = 'mName';
  }
  if(m.fields.indexOf('world') >= 0){
    var ws2 = (window.bbsState && window.bbsState.worlds) ? window.bbsState.worlds : [''];
    var realW = []; for(var k=0;k<ws2.length;k++){ if(ws2[k]) realW.push(ws2[k]); }
    /* 只有一个真实世界时默认选中，免去手动操作 */
    /* 默认选中：只有一个世界就用它；否则用 Java 读出的默认世界（最近玩过的存档），
       免得用户忘了选 → 场景没绑世界 → 预览永远空白 */
    var defW = (realW.length === 1) ? realW[0] : ((window.bbsState && window.bbsState.defaultWorld) || '');
    var fieldWrap = document.createElement('div'); fieldWrap.className = 'modal-field';
    var wlab = document.createElement('label'); wlab.textContent = S('form.world'); fieldWrap.appendChild(wlab);
    var dd = document.createElement('div'); dd.className = 'dd';
    var hiW = document.createElement('input'); hiW.type = 'hidden'; hiW.id = 'mWorld'; hiW.value = defW;
    var btnW = document.createElement('button'); btnW.type = 'button'; btnW.className = 'dd-btn';
    var lblW = document.createElement('span'); lblW.className = 'dd-label'; lblW.textContent = defW ? defW : S('form.noWorld');
    var caretW = document.createElement('span'); caretW.className = 'dd-caret'; caretW.textContent = '▾';
    btnW.appendChild(lblW); btnW.appendChild(caretW);
    var popW = document.createElement('div'); popW.className = 'dd-pop';
    var chooseW = function(v, el){
      hiW.value = v;
      lblW.textContent = v ? v : S('form.noWorld');
      popW.querySelectorAll('.dd-opt').forEach(function(x){ x.classList.remove('sel'); });
      if(el) el.classList.add('sel');
      popW.classList.remove('open'); dd.classList.remove('open');
    };
    var mkOpt = function(v, txt, isSel){
      var o = document.createElement('div'); o.className = 'dd-opt' + (isSel ? ' sel' : '');
      var s1 = document.createElement('span'); s1.textContent = txt;
      var s2 = document.createElement('span'); s2.className = 'dd-tick'; s2.textContent = '✓';
      o.appendChild(s1); o.appendChild(s2);
      o.onclick = function(){ chooseW(v, o); };
      return o;
    };
    popW.appendChild(mkOpt('', S('form.noWorld'), defW === ''));
    realW.forEach(function(w){ popW.appendChild(mkOpt(w, w, defW === w)); });
    btnW.onclick = function(e){
      e.stopPropagation();
      var open = popW.classList.toggle('open');
      dd.classList.toggle('open', open);
      if(open){
        var docClose = function(ev){ if(!dd.contains(ev.target)){ popW.classList.remove('open'); dd.classList.remove('open'); document.removeEventListener('click', docClose); } };
        setTimeout(function(){ document.addEventListener('click', docClose); }, 0);
      }
    };
    popW.addEventListener('click', function(e){ e.stopPropagation(); });
    dd.appendChild(hiW); dd.appendChild(btnW); dd.appendChild(popW);
    fieldWrap.appendChild(dd);
    body.appendChild(fieldWrap);
    refs.world = 'mWorld';
  }
  if(m.fields.indexOf('id') >= 0){
    body.appendChild(modalField(S('form.itemId'), '<input id="mId" type="text" placeholder="minecraft:stone">'));
    refs.id = 'mId';
  }
  if(m.fields.indexOf('type') >= 0){
    var seg = document.createElement('div'); seg.className = 'modal-seg';
    var TYPE_LABEL = { MOB:S('type.mob'), MODEL:S('type.model') };
    ['MOB','MODEL'].forEach(function(t, i){
      var b = document.createElement('button'); b.type = 'button'; b.textContent = TYPE_LABEL[t]; b.dataset.v = t;
      if(i === 0) b.className = 'on';
      b.onclick = function(){ seg.querySelectorAll('button').forEach(function(x){ x.classList.remove('on'); }); b.classList.add('on'); };
      seg.appendChild(b);
    });
    var ft = document.createElement('div'); ft.className = 'modal-field';
    var lt = document.createElement('label'); lt.textContent = S('form.type'); ft.appendChild(lt); ft.appendChild(seg);
    body.appendChild(ft);
    refs.seg = seg;
  }
  if(m.fields.indexOf('charType') >= 0){
    var seg2 = document.createElement('div'); seg2.className = 'modal-seg';
    [['keyframe', S('ctx.keyframeChar')],['action', S('ctx.actionChar')],['playback', S('ctx.playbackChar')]].forEach(function(p, i){
      var b = document.createElement('button'); b.type = 'button'; b.textContent = p[1]; b.dataset.v = p[0];
      if(i === 0) b.className = 'on';
      b.onclick = function(){ seg2.querySelectorAll('button').forEach(function(x){ x.classList.remove('on'); }); b.classList.add('on'); };
      seg2.appendChild(b);
    });
    var f2 = document.createElement('div'); f2.className = 'modal-field';
    var l2 = document.createElement('label'); l2.textContent = S('ctx.charType'); f2.appendChild(l2); f2.appendChild(seg2);
    body.appendChild(f2);
    refs.seg2 = seg2;
  }
  if(m.fields.indexOf('model') >= 0){
    var ms2 = (window.bbsState && window.bbsState.models) ? window.bbsState.models : [];
    var fieldWrapM = document.createElement('div'); fieldWrapM.className = 'modal-field';
    var mlab = document.createElement('label'); mlab.textContent = S('form.model'); fieldWrapM.appendChild(mlab);

    var ddM = document.createElement('div'); ddM.className = 'dd';
    var hiM = document.createElement('input'); hiM.type = 'hidden'; hiM.id = 'mModel'; hiM.value = ms2.length ? ms2[0].id : '';
    var btnM = document.createElement('button'); btnM.type = 'button'; btnM.className = 'dd-btn';
    var lblM = document.createElement('span'); lblM.className = 'dd-label'; lblM.textContent = ms2.length ? ms2[0].name : S('form.noModel');
    var caretM = document.createElement('span'); caretM.className = 'dd-caret'; caretM.textContent = '▾';
    btnM.appendChild(lblM); btnM.appendChild(caretM);
    var popM = document.createElement('div'); popM.className = 'dd-pop';
    var chooseM = function(v, txt, el){ hiM.value = v; lblM.textContent = txt; popM.querySelectorAll('.dd-opt').forEach(function(x){ x.classList.remove('sel'); }); if(el) el.classList.add('sel'); popM.classList.remove('open'); ddM.classList.remove('open'); };
    var mkOptM = function(o, isSel){ var d = document.createElement('div'); d.className = 'dd-opt' + (isSel ? ' sel' : ''); var s1 = document.createElement('span'); s1.textContent = o.name; var s2 = document.createElement('span'); s2.className = 'dd-tick'; s2.textContent = '✓'; d.appendChild(s1); d.appendChild(s2); d.onclick = function(){ chooseM(o.id, o.name, d); }; return d; };
    ms2.forEach(function(o, i){ popM.appendChild(mkOptM(o, i === 0)); });
    btnM.onclick = function(e){ e.stopPropagation(); var open = popM.classList.toggle('open'); ddM.classList.toggle('open', open); if(open){ var dc = function(ev){ if(!ddM.contains(ev.target)){ popM.classList.remove('open'); ddM.classList.remove('open'); document.removeEventListener('click', dc); } }; setTimeout(function(){ document.addEventListener('click', dc); }, 0); } };
    popM.addEventListener('click', function(e){ e.stopPropagation(); });
    ddM.appendChild(hiM); ddM.appendChild(btnM); ddM.appendChild(popM);
    fieldWrapM.appendChild(ddM);

    body.appendChild(fieldWrapM);
    refs.model = 'mModel';
  }
  showModalLayer(document.getElementById('modalMask'));
  var first = body.querySelector('input'); if(first) first.focus();
  var ok = document.getElementById('modalOk');
  var cancel = document.getElementById('modalCancel');
  function cleanup(){ ok.onclick = null; cancel.onclick = null; body.onkeydown = null; document.getElementById('modalMask').classList.remove('show'); __syncPtrOwner(); }
  /* 名字框里敲回车 = 确定：万一确定按钮被层级挡住，也不至于"只能被迫用默认名" */
  body.onkeydown = function(ev){
    if(ev.key === 'Enter' && !ev.shiftKey && ev.target && ev.target.tagName === 'INPUT'){
      ev.preventDefault(); ev.stopPropagation();
      if(ok.onclick) ok.onclick();
    }
  };
  ok.onclick = function(){
    var p = {};
    if(refs.name) p.name = (document.getElementById(refs.name).value || '').trim();
    if(refs.world) p.world = document.getElementById(refs.world).value || '';
    if(refs.id)   p.id   = (document.getElementById(refs.id).value || '').trim();
    if(refs.seg){  var on  = refs.seg.querySelector('button.on');  if(on)  p.type = on.dataset.v; }
    if(refs.seg2){ var on2 = refs.seg2.querySelector('button.on'); if(on2) p.charType = on2.dataset.v; }
    if(refs.model){
      p.model = document.getElementById(refs.model).value || '';
    }
    
    send(m.action, p);
    cleanup(); renderAll();
  };
  cancel.onclick = cleanup;
}
/* 把编辑器布局比例上报给 Java，用于「中间预览区透传 3D 画面」的 blit 裁切 */
function pushMetrics(){
  var tb = document.querySelector('.toolbar-slim');
  var ap = document.getElementById('assetBox');
  var tw = document.querySelector('.timeline-wrap');
  if(!tb || !ap || !tw) return;
  var W = document.documentElement.clientWidth, H = document.documentElement.clientHeight;
  var topPx = tb.getBoundingClientRect().bottom;
  var leftPx = ap.getBoundingClientRect().right;
  var botPx = tw.getBoundingClientRect().height;
  send('viewportMetrics', { topFrac: topPx / H, leftFrac: leftPx / W, bottomFrac: botPx / H });
}
function toast(msg, err){ var t = document.createElement('div'); t.className = 'toast' + (err ? ' error' : ''); t.textContent = msg; document.body.appendChild(t); setTimeout(function(){ t.remove(); }, 1800); }
/* ===== BBS 高级通知 dialog（屏幕右上角飞入 → 停留 → 淡出扔回；多个向下堆叠） =====
 * 用法：
 *   dialog({ type:'alert', title:'警告', msg:'...', duration:5000 });
 *   dialog({ type:'info',  msg:'...' });
 *   dialog({ type:'custom', icon:'<svg ...>', title:'自定义', msg:'...', iconColor:'#f0a', barColor:'#0a0', progress:60, duration:0 });
 * type:   'alert'(!) | 'info'(i) | 'custom'(自定 SVG)
 * icon:   type=custom 时传 SVG 字符串或图片 URL
 * duration: 毫秒，0 表示常驻（需手动关闭）
 * iconColor / barColor: 任意 CSS 颜色
 * progress: 0..100 显示进度条
 */
var bbsDialogStack = [];
/* 对话框按钮回调：dialog({ onResult: function(inputs, buttonId){} }) —— 让网页侧能自己拿到
   输入框的内容，不必每次都绕回 Java 的 dialogResult。 */
var bbsDialogOnResult = {};
var bbsDialogs = {};   /* dialogId -> { el, dismiss } */

/* F1: 按 id 关闭指定 dialog（供 Java 侧 send dialogResult 后或外部调用） */
function dismissDialog(id){
  var d = bbsDialogs[id];
  if (d) d.dismiss();
}

/* F1: 按 id 增量更新 dialog 内容（title/msg/icon/progress/buttons） */
function updateDialog(id, p){
  p = p || {};
  var el = document.querySelector('[data-dialog-id="' + id + '"]');
  if (!el) return;
  if (p.title != null) { var t = el.querySelector('.bbs-dialog-title'); if (t) t.textContent = p.title; }
  if (p.msg != null || p.message != null) { var b = el.querySelector('.bbs-dialog-body'); if (b) b.textContent = (p.msg != null ? p.msg : p.message); }
  if (p.icon != null) {
    var ic = el.querySelector('.bbs-dialog-icon');
    if (ic) { ic.innerHTML = ''; if (p.icon.indexOf('<') === 0) ic.innerHTML = p.icon; else { var img = document.createElement('img'); img.src = p.icon; ic.appendChild(img); } }
  }
  if (p.progress != null) {
    var bar = el.querySelector('.bbs-dialog-bar');
    var fill = el.querySelector('.bbs-dialog-bar-fill');
    var pct = Math.max(0, Math.min(100, parseFloat(p.progress)));
    if (!fill) {
      if (!bar) { bar = document.createElement('div'); bar.className = 'bbs-dialog-bar'; el.appendChild(bar); }
      fill = document.createElement('div'); fill.className = 'bbs-dialog-bar-fill'; bar.appendChild(fill);
    }
    fill.style.width = pct + '%';
    if (p.barColor) fill.style.background = p.barColor;
  }
  if (p.buttons != null || p.actions != null) {
    var acts = el.querySelector('.bbs-dialog-actions');
    if (!acts) { acts = document.createElement('div'); acts.className = 'bbs-dialog-actions'; el.appendChild(acts); }
    renderDialogActions(acts, (p.buttons || p.actions || []), id);
  }
}

/* F1: 渲染按钮行；点击收集 inputs 并回传 dialogResult，默认关闭 */
function renderDialogActions(container, buttons, id){
  container.innerHTML = '';
  (buttons || []).forEach(function(btn){
    var b = document.createElement('button');
    b.className = 'bbs-dialog-btn' + (btn.style === 'primary' ? ' bbs-dialog-btn-primary' : (btn.style === 'danger' ? ' bbs-dialog-btn-danger' : ''));
    b.textContent = btn.label || btn.id || '';
    b.onclick = function(){
      var inputs = {};
      var fields = document.querySelectorAll('[data-dialog-id="' + id + '"] .bbs-dialog-input');
      for (var i = 0; i < fields.length; i++) {
        var f = fields[i]; var key = f.dataset.key;
        if (f.type === 'checkbox') inputs[key] = f.checked; else inputs[key] = f.value;
      }
      var callback = bbsDialogOnResult[id];
      if (callback) { try { callback(inputs, (btn.id || btn.label)); } catch(e){} }
      send('dialogResult', { id: id, type: 'button', value: (btn.id || btn.label), inputs: inputs });
      if (btn.dismiss !== false) dismissDialog(id);
    };
    container.appendChild(b);
  });
}

function dialog(opts){
  opts = opts || {};
  var type = opts.type || 'info';
  var icon = opts.icon || null;
  var title = opts.title || (type === 'alert' ? '警报' : (type === 'info' ? '提示' : ''));
  var msg = opts.msg || opts.message || '';
  var duration = (typeof opts.duration === 'number') ? opts.duration : 4000;
  var iconColor = opts.iconColor || null;
  var barColor = opts.barColor || null;
  var barPct = (typeof opts.progress === 'number') ? opts.progress : (parseFloat(opts.progress) || null);
  var dialogId = opts.id || ((window.crypto && crypto.randomUUID) ? crypto.randomUUID() : ('dlg-' + Date.now() + '-' + Math.floor(Math.random() * 1e6)));

  var el = document.createElement('div');
  el.className = 'bbs-dialog bbs-dialog-' + type;
  el.dataset.dialogId = dialogId;
  el.style.top = (12 + bbsDialogStack.length * 78) + 'px';
  el.style.right = '12px';
  /* 通知层的层级必须低于各弹层（modal-mask 9600 / tutModal 9700）：
     它是被动通知，不该压住用户主动打开的东西；再配合整卡 pointer-events:none，
     点击一律穿透到下面。 */
  el.style.zIndex = String(9450 + bbsDialogStack.length);

  var head = document.createElement('div'); head.className = 'bbs-dialog-head';
  var ic = document.createElement('span'); ic.className = 'bbs-dialog-icon';
  if (type === 'alert') { ic.textContent = '!'; }
  else if (type === 'info') { ic.textContent = 'i'; }
  else if (type === 'custom' && icon) {
    if (icon.indexOf('<') === 0) { ic.innerHTML = icon; }
    else { var img = document.createElement('img'); img.src = icon; ic.appendChild(img); }
  }
  if (iconColor) ic.style.color = iconColor;
  var t = document.createElement('span'); t.className = 'bbs-dialog-title'; t.textContent = title;
  var x = document.createElement('span'); x.className = 'bbs-dialog-close'; x.textContent = '×';
  x.onclick = function(){ dismiss(); };
  head.appendChild(ic); head.appendChild(t); head.appendChild(x);
  el.appendChild(head);

  var body = document.createElement('div'); body.className = 'bbs-dialog-body'; body.textContent = msg;
  el.appendChild(body);

  /* F1: inputs */
  if (opts.inputs && opts.inputs.length) {
    var inputsWrap = document.createElement('div'); inputsWrap.className = 'bbs-dialog-inputs';
    opts.inputs.forEach(function(inp){
      var fld = document.createElement('div'); fld.className = 'bbs-dialog-field';
      var key = inp.id || inp.key;
      if (inp.label) { var lab = document.createElement('label'); lab.textContent = inp.label; fld.appendChild(lab); }
      var input;
      if (inp.type === 'select') {
        input = document.createElement('select'); input.className = 'bbs-dialog-input';
        (inp.options || []).forEach(function(o){
          var ov = (typeof o === 'object') ? o : { value: o, label: o };
          var opt = document.createElement('option'); opt.value = ov.value; opt.textContent = (ov.label != null ? ov.label : ov.value);
          input.appendChild(opt);
        });
        if (inp.value != null) input.value = inp.value;
      } else if (inp.type === 'checkbox') {
        input = document.createElement('input'); input.type = 'checkbox'; input.className = 'bbs-dialog-input';
        input.checked = !!inp.value;
      } else if (inp.type === 'number') {
        input = document.createElement('input'); input.type = 'number'; input.className = 'bbs-dialog-input';
        if (inp.value != null) input.value = inp.value;
        if (inp.placeholder) input.placeholder = inp.placeholder;
      } else {
        input = document.createElement('input'); input.type = 'text'; input.className = 'bbs-dialog-input';
        if (inp.value != null) input.value = inp.value;
        if (inp.placeholder) input.placeholder = inp.placeholder;
      }
      input.dataset.key = key;
      fld.appendChild(input);
      inputsWrap.appendChild(fld);
    });
    el.appendChild(inputsWrap);
  }

  if (barPct !== null) {
    var barWrap = document.createElement('div'); barWrap.className = 'bbs-dialog-bar';
    var bar = document.createElement('div'); bar.className = 'bbs-dialog-bar-fill';
    bar.style.width = Math.max(0, Math.min(100, barPct)) + '%';
    if (barColor) bar.style.background = barColor;
    barWrap.appendChild(bar); el.appendChild(barWrap);
  }

  /* F1: buttons */
  if (opts.buttons && opts.buttons.length) {
    var acts = document.createElement('div'); acts.className = 'bbs-dialog-actions';
    renderDialogActions(acts, opts.buttons, dialogId);
    el.appendChild(acts);
  }

  document.body.appendChild(el);
  /* 定位必须**夹在视口内**：窗口矮、或栈里已有别的对话框时，naive 的 12+N*78 会把对话框
     往下推出屏幕，结果是顶部的 × 点得到、底部的按钮点不到（2026-09-22 泠沨实测到）。
     正文已由 CSS 限制高度并可滚动，所以这里只需把整框夹进来即可。 */
  (function(){
    var h = el.offsetHeight, vh = window.innerHeight;
    var want = 12 + bbsDialogStack.length * 78;
    var top = (h + 24 > vh) ? 12 : Math.min(want, vh - h - 12);
    el.style.top = Math.max(12, top) + 'px';
  })();
  el.style.transform = 'translateX(130%)';
  el.style.opacity = '0';
  requestAnimationFrame(function(){
    el.style.transition = 'transform .28s cubic-bezier(.2,.8,.3,1), opacity .26s ease';
    el.style.transform = 'translateX(0)';
    el.style.opacity = '1';
  });

  var dismissed = false;
  function dismiss(){
    if (dismissed) return; dismissed = true;
    delete bbsDialogs[dialogId];
    delete bbsDialogOnResult[dialogId];
    el.style.transition = 'opacity .3s ease, transform .3s ease';
    el.style.opacity = '0';
    el.style.transform = 'translateX(130%)';
    setTimeout(function(){
      var i = bbsDialogStack.indexOf(el); if (i >= 0) bbsDialogStack.splice(i, 1);
      for (var k = 0; k < bbsDialogStack.length; k++) { bbsDialogStack[k].style.top = (12 + k * 78) + 'px'; }
      if (el.parentNode) el.parentNode.removeChild(el);
    }, 320);
  }
  if (duration > 0) setTimeout(dismiss, duration);
  bbsDialogStack.push(el);
  bbsDialogs[dialogId] = { el: el, dismiss: dismiss };
  if (typeof opts.onResult === 'function'){ bbsDialogOnResult[dialogId] = opts.onResult; }
  if (opts.opened !== false) send('dialogOpened', { id: dialogId });
  return { dismiss: dismiss, el: el, id: dialogId };
}
/* 非实时（client=false）动作组照常加入，播放时不再弹相关提示（用户要求前端不显示此类信息）。 */
/* A2: 带上限的 tick 输入框（上限参考时间轴总时长），超限自动回弹 */
function tickInput(value, dur){
  var i = document.createElement('input'); i.type = 'number'; i.min = '0'; i.step = '1';
  if(dur > 0) i.max = String(dur);
  i.value = (value == null ? 0 : value);
  if(dur > 0){
    i.addEventListener('change', function(){ var v = parseInt(this.value) || 0; if(v > dur){ v = dur; this.value = v; } });
  }
  return i;
}

/* ----- 拖拽分隔条 ----- */
var rootStyle = document.documentElement.style;
function cssVar(name){ return parseFloat(getComputedStyle(document.documentElement).getPropertyValue(name)) || 0; }
function startDrag(e, axis, varName, min, max){
  e.preventDefault();
  var start = axis === 'x' ? e.clientX : e.clientY;
  var base = cssVar(varName);
  function move(ev){
    var cur = axis === 'x' ? ev.clientX : ev.clientY;
    var v = Math.max(min, Math.min(max, base + (cur - start)));
    rootStyle.setProperty(varName, v + 'px');
  }
  function up(){ document.removeEventListener('mousemove', move); document.removeEventListener('mouseup', up); saveWsSize(); pushMetrics(); }
  document.addEventListener('mousemove', move);
  document.addEventListener('mouseup', up);
}
splitV.addEventListener('mousedown', function(e){ startDrag(e, 'x', '--left-w', 160, 620); });
splitH.addEventListener('mousedown', function(e){ startDrag(e, 'y', '--bottom-h', 120, 620); });

/* ----- 渲染 ----- */
function iconImg(type){ var i = document.createElement('img'); i.className = 'ico'; i.src = ICON[type] || ICON.item; return i; }

function addRoot(text){ var d = document.createElement('div'); d.className = 'asset-root'; d.appendChild(iconImg('work')); var s = document.createElement('span'); s.textContent = text; d.appendChild(s); assetList.appendChild(d); }
function addGroup(text, onAdd){ var d = document.createElement('div'); d.className = 'asset-group'; d.textContent = text; if(onAdd){ var b = document.createElement('span'); b.textContent='+'; b.style.cssText='float:right;cursor:pointer;color:#4c8dff;font-weight:bold;padding:0 8px;'; b.onclick=function(e){ e.stopPropagation(); onAdd(); }; d.appendChild(b); } assetList.appendChild(d); }
function addItem(type, id, label, onClick, refs, isActive, isBag, ctxIndex, placed){
  var d = document.createElement('div'); d.className = 'asset-item' + (isActive ? ' active' : '') + (isBag ? ' bag' : '') + (placed ? ' placed' : '');
  /* 名字过长时列表里会截断（ellipsis），悬浮给出全名 */
  if(label) d.title = label;
  d.dataset.type = type;
  d.appendChild(iconImg(type));
  var s = document.createElement('span'); s.className = 'lbl'; s.textContent = label; d.appendChild(s);
  d.onclick = onClick;
  d.oncontextmenu = function(e){ e.preventDefault(); if(isBag){ bagTarget = label; showMenu(bagCtx, e); } else { itemTarget = { type: type, id: id, index: (typeof ctxIndex !== 'undefined' ? ctxIndex : undefined) }; showMenu(type === 'scene' ? sceneCtx : type === 'sequence' ? seqCtx : type === 'character' ? charCtx : type === 'camera' ? camCtx : type === 'cameragroup' ? camGroupCtx : itemCtx, e); } };
  /* 自定义鼠标拖拽（CEF 内原生 HTML5 DnD 不可靠，改用 mousedown/move/up） */
  if(type === 'character' || type === 'entity' || type === 'particle' || type === 'item' || type === 'camera' || type === 'cameragroup' || type === 'audio'){
    d.addEventListener('mousedown', function(e){ if(e.button!==0) return; startCustomDrag(e, type, id); });
  }
  /* 角色右下角 ▾ 展开面板（Phase F） */
  if(type === 'character'){
    var ex = document.createElement('span'); ex.className = 'exp'; ex.textContent = '▾'; ex.title = '展开操作';
    ex.onclick = function(e){ e.stopPropagation(); itemTarget = { type: 'character', id: id, index: replayIndexById(id) }; showMenu(charPanel, e); };
    d.appendChild(ex);
  }
  assetList.appendChild(d);
  if(refs && refs.length){ refs.forEach(function(r){ var sub = document.createElement('div'); sub.className = 'asset-sub'; sub.textContent = S('bin.ref') + ' ' + r.type + ' : ' + r.id; assetList.appendChild(sub); }); }
}
function addBagItem(b){
  var d = document.createElement('div'); d.className = 'asset-item bag';
  if(b && (b.label || b.name)) d.title = (b.label || b.name);
  d.appendChild(iconImg('backpack'));
  var s = document.createElement('span'); s.className = 'lbl'; s.textContent = (b.label || b.name); d.appendChild(s);
  d.oncontextmenu = function(e){ e.preventDefault(); bagTarget = b.name; showMenu(bagCtx, e); };
  assetList.appendChild(d);
}

/* 给一个 .bsa 角色定义加挂点：骨骼名 + 位置 + 角度。
   items_main 是数组 —— 加第 2 条就是副手、第 3 条就是「第三手」，想加多少加多少，一套模型复用多个槽位。 */
function addActorSlotDialog(a){
  dialog({
    type: 'info',
    title: '给「' + a.name + '」加挂点',
    msg: '写清挂在哪个骨骼、偏移多少、转多少度。每条挂点都存进这个角色自己的 .bsa 文件。',
    inputs: [
      { id:'group', label:'骨骼名', value:'right_arm' },
      { id:'x', label:'位置 x', value:'0' }, { id:'y', label:'位置 y', value:'0' }, { id:'z', label:'位置 z', value:'0' },
      { id:'rx', label:'角度 x', value:'0' }, { id:'ry', label:'角度 y', value:'0' }, { id:'rz', label:'角度 z', value:'0' }
    ],
    buttons: [{ id:'ok', label:'添加', style:'primary' }],
    duration: 0,
    onResult: function(inputs){ if(inputs) send('addActorSlot', Object.assign({ id: a.id }, inputs)); }
  });
}

/* 角色定义右键：编辑信息（作者 / 外观）或加挂点。菜单元素在 editor_ui.html，这里只接事件。 */
function editActorDefDialog(a){
  dialog({
    type: 'info',
    title: '编辑「' + (a.name || '角色') + '」信息',
    msg: '声明作者与外观类型。作者是谁做的这个角色；外观决定它是否带可更换贴图。',
    inputs: [
      { id: 'name', label: '名字', value: a.name || '' },
      { id: 'author', label: '作者', value: a.author || '' },
      { id: 'appearanceType', label: '外观', type: 'select', value: a.appearanceType || 'textured',
        options: [ { value: 'textured', label: '框架 + 可换贴图' }, { value: 'frame', label: '纯框架（无贴图）' } ] }
    ],
    buttons: [{ id: 'ok', label: '保存', style: 'primary' }],
    duration: 0,
    onResult: function(inputs){
      if(!inputs) return;
      if(inputs.author !== (a.author || '')) send('setActorDefMeta', { actorId: a.id, key: 'author', value: inputs.author || '' });
      if((inputs.appearanceType || 'textured') !== (a.appearanceType || 'textured')) send('setActorDefMeta', { actorId: a.id, key: 'appearanceType', value: inputs.appearanceType || 'textured' });
      if(inputs.name && inputs.name !== a.name) send('renameActorDef', { id: a.id, name: inputs.name });
    }
  });
}

/* 时间轴坐标系统一原点：左侧标签栏宽（.track-label 110px + .track-row 左 padding 10px，
   与 CSS --tl-head-w 保持一致）。刻度、片段、关键帧、泳道、播放头、标记、吸附线
   共用 tickToPx()，反向映射用 pxToTick()，改这里即全改，不再各处手写 120。 */
var TL_HEAD_W = 120;
function tickToPx(tick, px){ return TL_HEAD_W + tick * px; }
function pxToTick(x, px){ return (x - TL_HEAD_W) / px; }

function pxPerTickOf(dur, w){ var base = dur > 0 ? (w - TL_HEAD_W) / dur : 1; var px = base * pxPerTickScale; if(!isFinite(px) || px === 0) px = 1; return px; }

/* ===== 时间轴缩放：下限跟着内容走，不再写死 =====
   基准（scale=1）= 整个 duration 恰好铺满可视宽。素材（片段）比 duration 长时，
   原来写死的 0.25 下限会把尾巴顶到屏幕外（素材 10 倍时长时仍差 1620px），所以：
   - timelineSpan() 取「duration 与所有片段末尾」的最大值 = 内容真实跨度
   - zoomMinFor()  返回能把整个跨度塞进可视宽所需的最小倍率（常态仍是 0.25）
   - zoomClamp()   统一的上下限约束，所有放大/缩小入口都走它
   - zoomToFit()   「适应窗口」：按内容铺满，而不是无脑回到 100% */
var ZOOM_MAX = 8;         /* 放大上限（倍率） */
var ZOOM_MIN_BASE = 0.25; /* 常态缩小下限 */

function timelineSpan(s){
  s = s || {}; var span = s.duration || 0;
  var scan = function(arr){
    (arr || []).forEach(function(c){
      if(!c) return;
      var end = (c.tick || 0) + (c.duration || 0);
      if(end > span) span = end;
    });
  };
  (s.tracks || []).forEach(function(tr){ if(tr && tr.clips) scan(tr.clips); });
  scan(s.clips); scan(s.cameras);
  return span;
}

function zoomMinFor(s){
  s = s || {}; var d = s.duration || 0, span = timelineSpan(s);
  if(d <= 0 || span <= 0) return ZOOM_MIN_BASE;
  return Math.min(ZOOM_MIN_BASE, d / span);
}

function zoomClamp(v, s){
  v = parseFloat(v); if(!isFinite(v) || v <= 0) v = 1;
  return Math.max(zoomMinFor(s || window.bbsState), Math.min(ZOOM_MAX, v));
}

function zoomToFit(){
  var s = window.bbsState || {};
  var d = s.duration || 0, span = timelineSpan(s);
  var t = document.getElementById('tracks');
  var w = t ? t.clientWidth : 0;
  /* 内容没超出 duration 时（span === duration）保持干净的 100%；
     真需要缩小时才留 2px 余量吸收像素取整，避免「差 1px 还得出滚动条」。 */
  var exact = (d > 0 && span > 0) ? (d / span) : 1;
  var margin = (exact < 1 && w > TL_HEAD_W + 2) ? (w - TL_HEAD_W - 2) / (w - TL_HEAD_W) : 1;
  pxPerTickScale = zoomClamp(exact * margin, s);
  if(t) t.scrollLeft = 0;
  renderTimeline(s); updateZoomLabel(); syncZoomSlider();
}

/* F0: map a stable replay id to its list index (reverse lookup only, the only
 * place an index is derived from an id). The action-editor subsystem still keys
 * on the index, so we resolve it here rather than carrying indices around. */
function replayIndexById(id){ var rs = (window.bbsState && window.bbsState.replays) || []; for(var i = 0; i < rs.length; i++){ if(rs[i].id === id){ return (typeof rs[i].index === 'number') ? rs[i].index : i; } } return -1; }

/* B1: the asset box keeps a replay even after it owns a timeline track, so a
   character can be dragged out again. Placed entries carry a check mark and
   render dimmed instead of disappearing. */
function libLabel(c){ return (c.label || '') + (c.placed ? '  ✓' : ''); }

function renderAssets(s){
  assetList.innerHTML = '';
  addRoot(S('bin.work') + (s.project || ''));
  addGroup(S('bin.scenes'), function(){ openCreateModal('newScene'); });
  (s.scenes || []).forEach(function(sc){
    /* B5: the open scene is marked the same way the open sequence is, so the
       tree always shows where the editor currently is. */
    var isCurScene = !!s.activeScene && s.activeScene === sc.id;
    addItem('scene', sc.id, sc.name + (isCurScene ? '  ◀' : ''), function(){ send('openScene', { id: sc.id }); }, null, isCurScene);
    if(sc.background){ var sub = document.createElement('div'); sub.className = 'asset-sub'; sub.textContent = S('bin.worldOf') + sc.background; assetList.appendChild(sub); }
  });
  addGroup(S('bin.sequence'), function(){ openCreateModal('newSequence'); });
  (s.sequences || []).forEach(function(seq){
    addItem('sequence', seq.id, seq.name + (s.activeSequence === seq.id ? '  ◀' : ''), function(){ send('enterSequence', { id: seq.id }); }, seq.refs, s.activeSequence === seq.id);
  });
  /* F0: every asset now carries a stable replay id (c.id). The action-editor
   * subsystem still keys on the replay's list index, so we resolve it by id.
   * Library items are unplaced replays, so both id and index stay in sync. */
  addGroup(S('bin.character'), function(){ openCreateModal('newCharacter'); });
  (s.characters || []).forEach(function(c){ var ri = replayIndexById(c.id); addItem('character', c.id, libLabel(c), function(){ selectedChar = ri; send('addToCurrent', { type:'character', id:c.id }); send('focusCharacter', { id: c.id }); }, null, false, false, ri, c.placed); });
  addGroup(S('bin.entity'), function(){ openCreateModal('newCharacter'); });
  (s.entities || []).forEach(function(c){ addItem('entity', c.id, libLabel(c), function(){ send('addToCurrent', { type:'entity', id:c.id }); }, null, false, false, replayIndexById(c.id), c.placed); });
  (s.particles || []).forEach(function(c){ addItem('particle', c.id, libLabel(c), function(){ send('addToCurrent', { type:'particle', id:c.id }); }, null, false, false, replayIndexById(c.id), c.placed); });
  addGroup(S('bin.item'), function(){ openCreateModal('newItem'); });
  (s.items || []).forEach(function(c){ addItem('item', c.id, libLabel(c), function(){ send('addToCurrent', { type:'item', id:c.id }); }, null, false, false, replayIndexById(c.id), c.placed); });
  /* 原来这里只弹一句"请先用右键新建相机" —— 右键路径本身就不通，等于没入口 */
  addGroup(S('bin.camera'), function(){ openCreateModal('newCamera'); });
  (s.cameras || []).forEach(function(cam){
    var rec = cam.recording ? ' ●' + S('cam.recording') : '';
    addItem('camera', String(cam.id), (cam.title || cam.type) + rec, function(){ selectedClip = cam.index; send('clipOp', { op:'select', index: cam.index }); }, null, false, false, cam.index);
  });
  addGroup(S('bin.cameraGroup'));
  (s.cameraGroups || []).forEach(function(g){
    addItem('cameragroup', g.id, g.name + S('ae.framesBracket') + g.count + S('bin.camCount') + S('ae.framesClose'), function(){ send('addToCurrent', { type:'cameragroup', id: g.id }); });
  });
  /* 音频素材来自 <game>/assets/audio/*.ogg|wav，拖到底部音频轨即可放置。 */
  addGroup('音频（拖到音频轨）');
  (s.audioAssets || []).forEach(function(a){
    addItem('audio', a.file, a.name, function(){ toast('把音频拖到底部音频轨即可放置'); });
  });
  /* 动作库：普通用户点一张卡片就完成"建角色 → 加动作 → 预览"，不必进动作编辑器、
     不必写脚本、不必先建通用动作组。脚本/轨迹这类开发者预设由后端标 advanced，
     折叠进"高级动作"，默认不占普通用户的视线。 */
  addGroup('动作库 · 点一下即预览');
  var presets = s.actionPresets || [];
  var simple = presets.filter(function(p){ return !p.advanced; });
  var advanced = presets.filter(function(p){ return p.advanced; });
  /* 老存档/旧 jar 没有 actionPresets 时退化成内置名字，保证卡片区不空、索引仍对应后端。 */
  if(!presets.length){
    ['走路','奔跑','空闲','攻击','挥击','破坏方块','放置方块','钓鱼','聊天','命令','丢物品','脚本动作','轨迹动作'].forEach(function(n,i){
      simple.push({ title:n, icon:i>=11?'code':'character', desc:'', advanced:i>=11 });
    });
    advanced = simple.filter(function(p){ return p.advanced; });
    simple = simple.filter(function(p){ return !p.advanced; });
  }
  function actionCard(p, idx){
    var d = document.createElement('div'); d.className = 'asset-item act-card'; d.dataset.type = 'actcard';
    d.appendChild(iconImg(p.icon || 'character'));
    var lab = document.createElement('span'); lab.className = 'lbl'; lab.textContent = p.title; d.appendChild(lab);
    var sub = document.createElement('div'); sub.className = 'asset-sub'; sub.textContent = p.desc || ''; d.appendChild(sub);
    d.title = p.title + (p.desc ? ' · ' + p.desc : '') + '（点击直接加到当前角色并预览）';
    d.onclick = function(){ send('actionQuickAdd', { preset: idx }); };
    assetList.appendChild(d);
  }
  simple.forEach(function(p){ actionCard(p, presets.indexOf(p) >= 0 ? presets.indexOf(p) : simple.indexOf(p)); });
  if(advanced.length){
    var adv = document.createElement('div'); adv.className = 'asset-group act-adv-toggle';
    adv.textContent = '▸ 高级动作（脚本 / 轨迹，开发者）';
    adv.onclick = function(){
      var box = adv.nextElementSibling;
      if(!box) return;
      var show = box.style.display === 'none';
      box.style.display = show ? '' : 'none';
      adv.textContent = (show ? '▾' : '▸') + ' 高级动作（脚本 / 轨迹，开发者）';
    };
    assetList.appendChild(adv);
    var advBox = document.createElement('div'); advBox.style.display = 'none'; assetList.appendChild(advBox);
    advanced.forEach(function(p){
      var d = document.createElement('div'); d.className = 'asset-item act-card'; d.dataset.type = 'actcard';
      d.appendChild(iconImg(p.icon || 'code'));
      var lab = document.createElement('span'); lab.className = 'lbl'; lab.textContent = p.title; d.appendChild(lab);
      var sub = document.createElement('div'); sub.className = 'asset-sub'; sub.textContent = p.desc || ''; d.appendChild(sub);
      var realIdx = presets.indexOf(p) >= 0 ? presets.indexOf(p) : -1;
      d.onclick = function(){ if(realIdx < 0){ toast('高级动作需要新版后端支持', true); return; } send('actionQuickAdd', { preset: realIdx }); };
      advBox.appendChild(d);
    });
  }
  /* 曲线库：.eval 曲线/路径资产，点一下把 code 套到当前帧的 easeScript / pathScript。
     首次渲染异步拉取，回执填入 evalCurveCache 后本函数会被再调一次。 */
  addGroup('曲线库 · .eval（点一下套用）');
  if(!evalCurveCache){ requestEvalCurves(); }
  else if(evalCurveCache.length){
    evalCurveCache.forEach(function(a){
      var d = document.createElement('div'); d.className = 'asset-item act-card'; d.dataset.type = 'evalcard';
      d.appendChild(iconImg(a.kind === 'path' ? 'character' : 'code'));
      var lab = document.createElement('span'); lab.className = 'lbl'; lab.textContent = a.name || a.id; d.appendChild(lab);
      var sub = document.createElement('div'); sub.className = 'asset-sub'; sub.textContent = (a.desc || a.kind) + (a.author ? ' · ' + a.author : ''); d.appendChild(sub);
      d.title = '点一下读取 .eval 源码并套用到当前角色';
      d.onclick = function(){
        send('evalRead', { id: a.id, __id: 'evalread' + (++evalCurveSeq) });
        /* 读取回执由下方 __bbsEvalReadResult 处理，拿到 code 后套用 */
      };
      assetList.appendChild(d);
    });
  } else {
    var empty = document.createElement('div'); empty.className = 'asset-sub';
    empty.textContent = '还没有 .eval 曲线，高级用户可在脚本里另存为曲线';
    assetList.appendChild(empty);
  }

  addGroup(S('bin.charActions'), function(){
    if(selectedChar == null || selectedChar < 0){ toast(S('bin.hintSelectChar')); return; }
    send('newAction', { index: selectedChar });
  });
  (s.actionAssets || []).forEach(function(a){
    addItem('item', String(a.charIndex) + ':' + String(a.actionIndex), a.charLabel + ' › ' + a.title, function(){
      selectedChar = a.charIndex;
      send('openActionEditor', { index: a.charIndex, action: a.actionIndex });
    });
  });
  /* F: 通用动作（ActionGroup）天然出现在素材箱，可拖到角色轨道 / 点击加入当前角色。
   * 声明了 bindSpec（适配哪些角色）与 author（作者），本地以可分享格式存档。 */
  addGroup('通用动作');
  (s.actionGroups || []).forEach(function(g){
    var d = document.createElement('div'); d.className = 'asset-item'; d.dataset.type = 'actgroup';
    d.appendChild(iconImg('group'));
    var s1 = document.createElement('span'); s1.className = 'lbl'; s1.textContent = g.title; d.appendChild(s1);
    var sub = document.createElement('div'); sub.className = 'asset-sub';
    var bs = parseBindSpec(g.bindSpec);
    var scope = (bs.mode === 'all') ? '全部角色' : ((bs.mode === 'whitelist' ? '限 ' : '除 ') + bs.actors.length + ' 个角色');
    var who = (g.author && g.author.trim()) ? g.author : '未知作者';
    sub.textContent = '适用: ' + scope + ' · 作者: ' + who;
    d.appendChild(sub);
    d.onclick = function(){ if(selectedChar == null || selectedChar < 0){ toast('请先选择角色', true); return; } send('addActionGroup', { id: g.id }); };
    d.oncontextmenu = function(e){ e.preventDefault(); actGroupTarget = g.id; showMenu(actGroupCtx, e); };
    d.addEventListener('mousedown', function(e){ if(e.button!==0) return; startCustomDrag(e, 'group', g.id); });
    assetList.appendChild(d);
  });
  /* Rimeflow 自定义资源：一个角色 / 一个物品 = 一个独立文件（bbs-n/act、bbs-n/actthing）。
     文件里只写"长什么样 + 挂点在哪"，"绑在哪条手"属于项目的配置。 */
  addGroup('自定义角色', function(){
    dialog({
      type: 'info',
      title: '新建角色定义',
      msg: '一个角色一个 .bsa 文件（存在 bbs-n/act/）。模型填原版实体 id，例如 minecraft:iron_golem；挂点表（哪条手在哪、什么角度）也在这个文件里声明。',
      inputs: [
        { id: 'name', label: '名字', value: '' },
        { id: 'model', label: '模型', value: 'minecraft:player' },
        { id: 'author', label: '作者', value: '' },
        { id: 'appearanceType', label: '外观', type: 'select', value: 'textured', options: [ { value: 'textured', label: '框架 + 可换贴图' }, { value: 'frame', label: '纯框架（无贴图）' } ] }
      ],
      buttons: [{ id: 'ok', label: '创建', style: 'primary' }],
      duration: 0,
      onResult: function(inputs){ if (inputs) { send('createActorDef', { name: inputs.name || '', model: inputs.model || '', author: inputs.author || '', appearanceType: inputs.appearanceType || 'textured' }); } }
    });
  });
  (s.actorDefs || []).forEach(function(a){
    var d = document.createElement('div'); d.className = 'asset-item'; d.dataset.type = 'actordef';
    d.title = a.name;
    d.appendChild(iconImg('character'));
    var sA = document.createElement('span'); sA.className = 'lbl'; sA.textContent = a.name; d.appendChild(sA);
    var subA = document.createElement('div'); subA.className = 'asset-sub';
    var apLabel = (a.appearanceType === 'frame') ? '纯框架' : '带贴图';
    subA.textContent = (a.kind || 'bbsactor') + (a.model ? ' · ' + a.model : '') + (a.author ? ' · ' + a.author : '') + ' · ' + apLabel;
    d.appendChild(subA);
    d.onclick = function(){ send('useActorDef', { id: a.id }); };
    d.addEventListener('mousedown', function(e){ if(e.button!==0) return; startCustomDrag(e, 'actordef', a.id); });
    d.oncontextmenu = function(e){ e.preventDefault(); window.__actorDefCtxTarget = a; var m = document.getElementById('actorDefCtx'); if(m) showMenu(m, e); };
    assetList.appendChild(d);
  });
  addGroup('自定义物品', function(){
    dialog({
      type: 'info',
      title: '从原版扒一个物品',
      msg: '填原版物品 id（例如 minecraft:iron_sword）。模型和贴图会自动扒出来 —— 读的是游戏自己的资源栈，所以当前材质包会一并生效。',
      inputs: [{ id: 'id', label: '物品 id', value: 'minecraft:iron_sword' }],
      buttons: [{ id: 'ok', label: '扒取', style: 'primary' }],
      /* 带输入框的对话框绝不能自动关（默认 4 秒会把人输入的东西吃掉） */
      duration: 0,
      onResult: function(inputs){ if (inputs && inputs.id) { send('importVanillaItem', { id: inputs.id }); } }
    });
  });
  (s.itemDefs || []).forEach(function(it){
    var d = document.createElement('div'); d.className = 'asset-item'; d.dataset.type = 'itemdef';
    d.title = it.name;
    d.appendChild(iconImg('item'));
    var sI = document.createElement('span'); sI.className = 'lbl'; sI.textContent = it.name; d.appendChild(sI);
    var subI = document.createElement('div'); subI.className = 'asset-sub';
    subI.textContent = (it.source || 'vanilla') + (it.ref ? ' · ' + it.ref : '');
    d.appendChild(subI);
    d.onclick = function(){ send('useItemDef', { id: it.id }); };
    d.addEventListener('mousedown', function(e){ if(e.button!==0) return; startCustomDrag(e, 'itemdef', it.id); });
    assetList.appendChild(d);
  });
  addGroup(S('bin.backpack'));
  (s.backpack || []).forEach(function(b){ addBagItem(b); });
}

/* B5: sequence view keeps the actor lanes visible on top of the flat camera
   clips, otherwise switching to a sequence reads as "my characters vanished".
   The section header doubles as the visibility toggle. */
var showActorTracksInSeq = true;

function buildTrackRow(s, tr, pxPerTick){
  var row = document.createElement('div'); row.className = 'track-row';
  row.dataset.kind = tr.kind;
  /* 当前选中的角色轨：与预览画布、素材详情面板共用一个焦点（Java 侧 focusedCharacter） */
  var _fc = (window.bbsState || {}).focusedCharacter;
  if(tr.kind === 'replay' && _fc && _fc.id === tr.id){ row.classList.add('focused'); }
  /* 新建轨后单次高亮：仅当本轨 id 与本次落定 id 匹配时闪一下 */
  if (tr.kind === 'replay' && tr.id != null && s && s.flashTrackId != null && tr.id === s.flashTrackId) {
    row.classList.add('flash');
    row.addEventListener('animationend', function(){ row.classList.remove('flash'); });
  }
      if(tr.kind === 'replay'){ row.dataset.replayIndex = String(tr.index); row.dataset.replayId = tr.id; row.style.setProperty('--track-accent', 'var(--track-act)'); }
      else if(tr.kind === 'camera'){ row.style.setProperty('--track-accent', 'var(--track-mat)'); }
      else { row.style.setProperty('--track-accent', 'var(--track-char)'); }
      /* F3.2: right-click a placed track to remove it (back to library) or delete
       * the underlying replay. Both key on the stable replay id. */
      if(tr.kind === 'replay'){ row.oncontextmenu = function(e){ e.preventDefault(); itemTarget = { type: 'character', id: tr.id }; showMenu(document.getElementById('trackCtx'), e); }; }
      /* 点这一轨（行首名字也算法）= 选中这个角色：预览里出现手柄、轨道整条高亮。
         点剪辑块另有处理（见下面 blk.onclick），所以这里把块与手柄排除掉。 */
      if(tr.kind === 'replay'){
        row.onclick = function(e){
          var t = e.target;
          if(t && t.classList && (t.classList.contains('clip-block') || t.classList.contains('clip-handle') || t.classList.contains('track-flag'))) return;
          GLR._focusLocalTs = Date.now();
          GLR.selected = tr.index;
          send('focusCharacter', { id: tr.id });
          if(window.bbsState) renderTimeline(window.bbsState);
        };
      }
      if(tr.kind === 'replay'){
        var flags = document.createElement('span'); flags.className = 'track-flags';
        var eye = document.createElement('button'); eye.type = 'button';
        eye.className = 'track-flag' + (tr.enabled === false ? ' off' : '');
        eye.title = '显示 / 隐藏该轨道'; eye.textContent = (tr.enabled === false ? '🚫' : '👁');
        eye.onclick = function(e){ e.stopPropagation(); send('setTrackFlag', { replayId: tr.id, flag:'enabled', value: (tr.enabled === false) }); };
        var lk = document.createElement('button'); lk.type = 'button';
        lk.className = 'track-flag' + (tr.locked ? ' active' : '');
        lk.title = '锁定 / 解锁该轨道（锁定后禁止拖动剪辑）'; lk.textContent = (tr.locked ? '🔒' : '🔓');
        lk.onclick = function(e){ e.stopPropagation(); send('setTrackFlag', { replayId: tr.id, flag:'locked', value: !tr.locked }); };
        flags.appendChild(eye); flags.appendChild(lk); row.appendChild(flags);
      }
      var lab = document.createElement('span'); lab.className = 'track-label';
      lab.textContent = tr.label || (tr.kind === 'camera' ? S('bin.camera') : (tr.kind === 'replay' ? S('track.replay') : S('track.audio')));
      /* 拖动整条轨道重排的手势收窄到行标签：行内容区空白留给框选（Premiere 惯例） */
      if(tr.kind === 'replay'){ lab.onmousedown = function(e){ if(e.button !== 0) return; startCustomDrag(e, 'replay', tr.id); }; }
      if(tr.kind === 'replay'){ lab.title = '拖这里移动轨道 · 点行选角色'; }
      row.appendChild(lab);
      (tr.clips || []).forEach(function(cl, ci){
        var blk = document.createElement('div'); blk.className = 'clip-block' + (tr.kind === 'replay' ? ' kind-replay' : '');
        blk.dataset.id = cl.id;
        if(selectedClips.has(cl.id)){ blk.classList.add('cursor-here'); blk.classList.add('selected'); }
        if(cl.enabled === false) blk.classList.add('clip-disabled');
        blk.style.left = tickToPx(cl.tick, pxPerTick) + 'px';
        blk.style.width = Math.max(20, cl.duration * pxPerTick) + 'px';
        blk.textContent = cl.title || 'clip';
        blk.title = S('clip.opHint');
        blk.addEventListener('mousedown', function(e){ if(e.button !== 0) return; startClipDrag(e, cl, blk, 'move'); });
        var _hl = document.createElement('div'); _hl.className = 'clip-handle clip-handle-l'; _hl.addEventListener('mousedown', function(e){ startClipDrag(e, cl, blk, 'resize-l'); });
        var _hr = document.createElement('div'); _hr.className = 'clip-handle clip-handle-r'; _hr.addEventListener('mousedown', function(e){ startClipDrag(e, cl, blk, 'resize-r'); });
        blk.appendChild(_hl); blk.appendChild(_hr);
        var _st = document.createElement('span'); _st.className = 'clip-sub-toggle' + (window.subTlId === cl.id ? ' on' : ''); _st.textContent = '⌄'; _st.title = '展开 / 收起子时间轴';
        _st.onclick = function(e){ e.stopPropagation(); window.subTlId = (window.subTlId === cl.id) ? null : cl.id; renderTimeline(s); };
        blk.appendChild(_st);
        blk.onclick = function(e){
          e.stopPropagation();
          if(e.ctrlKey || e.metaKey){
            if(selectedClips.has(cl.id)) selectedClips.delete(cl.id); else selectedClips.add(cl.id);
          } else {
            selectedClips.clear(); selectedClips.add(cl.id);
          }
          if(tr.kind === 'camera'){
            selectedClip = -1; send('clipOp', { op:'select', id: cl.id });
          } else if(tr.kind === 'replay'){
            /* 单击这一块 = 选中这个角色（预览与这一轨同步高亮）；双击才进动作编辑器。 */
            var ri = replayIndexById(row.dataset.replayId);
            var rep = (s.replays || [])[ri];
            if(rep && rep.enabled === false){ toast(S('toast.charUnavailable'), true); }
            else if(ri >= 0){
              GLR._focusLocalTs = Date.now();
              GLR.selected = ri;
              send('focusCharacter', { id: row.dataset.replayId });
            }
          }
          renderTimeline(s);
        };
        blk.ondblclick = function(e){
          e.stopPropagation();
          if(tr.kind !== 'replay') return;
          var ri = replayIndexById(row.dataset.replayId);
          var rep = (s.replays || [])[ri];
          if(ri >= 0 && rep && rep.enabled !== false){ send('openActionEditor', { index: ri }); }
        };
        blk.oncontextmenu = function(e){
          e.preventDefault();
          if(e.ctrlKey || e.metaKey || selectedClips.size >= 1){
            if(!selectedClips.has(cl.id)) selectedClips.add(cl.id);
            pendingGroupIds = Array.from(selectedClips);
            var camIds = new Set((s.cameras || []).map(function(c){ return c.id; }));
            var allCam = pendingGroupIds.length > 0 && pendingGroupIds.every(function(id){ return camIds.has(id); });
            var grpItem = document.getElementById('grpCamItem');
            var warnItem = document.getElementById('grpWarn');
            if(allCam){ grpItem.classList.remove('ctx-disabled'); warnItem.style.display = 'none'; }
            else { grpItem.classList.add('ctx-disabled'); warnItem.style.display = ''; }
            showMenu(clipGroupCtx, e);
          } else {
            selectedClips.clear(); selectedClips.add(cl.id);
            if(tr.kind === 'camera'){ selectedClip = ci; }
            showMenu(clipCtx, e);
          }
        };
        row.appendChild(blk);
      });
      return row;
    }

/* 序列 / 相机轨视图：把每个 track 渲染成一行并挂到时间轴。buildTrackRow 只负责单行，
 * 轨道循环与音频占位行由 renderTimeline 统一编排（对标 Premiere / Blender 多轨结构）。 */
function appendActorTrackSection(s, allTracks, pxPerTick){
  var tracksEl = document.getElementById('tracks');
  if(!tracksEl) return;
  (s.clips || []).forEach(function(cl, i){
    var row = document.createElement('div'); row.className = 'track-row';
    var lab = document.createElement('span'); lab.className = 'track-label'; lab.textContent = cl.title || (S('track.clip') + i); row.appendChild(lab);
    var blk = document.createElement('div'); blk.className = 'clip-block';
    blk.dataset.id = cl.id;   /* 框选相交测试与组拖动都按 data-id 找块（leash 块无 data-id 自然排除） */
    if(selectedClip === i || selectedClips.has(cl.id)) blk.classList.add('cursor-here');
    blk.style.left = tickToPx(cl.tick, pxPerTick) + 'px';
    blk.style.width = Math.max(20, cl.duration * pxPerTick) + 'px';
    blk.textContent = cl.title || (S('track.clip') + i);
    blk.onclick = function(e){
      e.stopPropagation();
      if(e.ctrlKey || e.metaKey){
        if(selectedClips.has(cl.id)) selectedClips.delete(cl.id); else selectedClips.add(cl.id);
      } else {
        selectedClips.clear(); selectedClip = i; send('clipOp', { op:'select', index:i });
      }
      renderTimeline(s);
    };
    blk.oncontextmenu = function(e){
      e.preventDefault();
      /* Ctrl+right-click (or any multi-selection) opens the grouping menu. */
      if(e.ctrlKey || e.metaKey || selectedClips.size >= 1){
        if(!selectedClips.has(cl.id)) selectedClips.add(cl.id);
        pendingGroupIds = Array.from(selectedClips);
        var camIds = new Set((s.cameras || []).map(function(c){ return c.id; }));
        var allCam = pendingGroupIds.length > 0 && pendingGroupIds.every(function(id){ return camIds.has(id); });
        var grpItem = document.getElementById('grpCamItem');
        var warnItem = document.getElementById('grpWarn');
        if(allCam){ grpItem.classList.remove('ctx-disabled'); warnItem.style.display = 'none'; }
        else { grpItem.classList.add('ctx-disabled'); warnItem.style.display = ''; }
        showMenu(clipGroupCtx, e);
      } else {
        selectedClip = i; showMenu(clipCtx, e);
      }
    };
    row.appendChild(blk);
    tracksEl.appendChild(row);
  });
}

/* ===== 场景属性轨（时间轴最上面；可多条；键帧带缓动曲线） =====
   泠沨定稿：场景属性是时间轴里的一条轨，在最上面；在里面打关键帧，用它来控制光照等场景属性。 */
function lightFmt(t){ var h=Math.floor(t*24), m=Math.floor((t*24-h)*60); return (h<10?'0':'')+h+':'+(m<10?'0':'')+m; }
function easeVal(name, f){
  if(f<0) f=0; if(f>1) f=1;
  if(name==='easeIn') return f*f;
  if(name==='easeOut') return 1-(1-f)*(1-f);
  if(name==='easeInOut') return f<0.5 ? (2*f*f) : (1-2*(1-f)*(1-f));
  return f;
}
function propTracks(){ return (window.bbsLight && window.bbsLight.tracks) || []; }
function lerpLightObj(a,b,f){
  return { time:a.time+(b.time-a.time)*f, sun:a.sun+(b.sun-a.sun)*f, amb:a.amb+(b.amb-a.amb)*f,
           fog:a.fog+(b.fog-a.fog)*f, fogOn:f<0.5?a.fogOn:b.fogOn, shadow:f<0.5?a.shadow:b.shadow,
           tone:f<0.5?a.tone:b.tone, bloom:f<0.5?a.bloom:b.bloom, pack:f<0.5?a.pack:b.pack };
}
/* 指定轨在 tick 处的插值光照（缓动来自该段起始键帧） */
function trackLightAt(ti, tick){
  var tr = propTracks()[ti];
  if(!tr || !tr.keys || !tr.keys.length) return (window.bbsLight && window.bbsLight.light) || null;
  var lo=null, hi=null;
  for(var i=0;i<tr.keys.length;i++){ var k=tr.keys[i]; if(k.tick<=tick) lo=k; if(k.tick>=tick && hi==null) hi=k; }
  if(lo && hi){
    if(lo.tick===hi.tick) return lo.light;
    var f=(tick-lo.tick)/(hi.tick-lo.tick);
    f=easeVal(lo.easing, f);
    return lerpLightObj(lo.light, hi.light, f);
  }
  return lo ? lo.light : (hi ? hi.light : ((window.bbsLight && window.bbsLight.light) || null));
}
function lightEnvSnap(){
  var e=GLR.env;
  return { time:e.time, sun:e.sun, amb:e.amb, fog:e.fog, fogOn:!!e.fogOn, shadow:!!e.shadow, tone:!!e.tone, bloom:!!e.bloom, pack:e.pack||'vanilla' };
}
function selPropKey(){
  var sel = window._selPropKey; if(!sel) return null;
  var tr = propTracks()[sel.track]; if(!tr || !tr.keys) return null;
  for(var i=0;i<tr.keys.length;i++){ if(tr.keys[i].tick===sel.tick) return { track:sel.track, key:tr.keys[i] }; }
  return null;
}
function mirrorPropKey(ti, tick, easing, snap){
  if(!window.bbsLight) window.bbsLight = { tracks:[], light:null, packs:[], sceneName:'' };
  if(!window.bbsLight.tracks) window.bbsLight.tracks = [];
  var tr = window.bbsLight.tracks[ti];
  if(!tr){ tr = { name:'场景属性', keys:[] }; window.bbsLight.tracks[ti] = tr; }
  if(!tr.keys) tr.keys = [];
  var found=null;
  for(var i=0;i<tr.keys.length;i++){ if(tr.keys[i].tick===tick){ found=tr.keys[i]; break; } }
  if(found){ found.light=snap; if(easing) found.easing=easing; }
  else tr.keys.push({ tick:tick, easing:easing||'linear', light:snap });
  tr.keys.sort(function(a,b){ return a.tick-b.tick; });
}
/* 播放头光照 = 第 0 条属性轨插值（无键帧回落场景默认）；由 IIFE 的 rAF 循环调用 */
function applyScenePropsLight(){
  if(GLR._lightEditing && Date.now() < GLR._lightEditing) return;
  var L = trackLightAt(0, (GLR._cursor||0)) || GLR.sceneLight;
  if(!L) return;
  GLR.env.time=L.time; GLR.env.sun=L.sun; GLR.env.amb=L.amb;
  GLR.env.fogOn=L.fogOn; GLR.env.fog=L.fogOn?L.fog:0;
  GLR.env.shadow=L.shadow; GLR.env.tone=L.tone; GLR.env.bloom=L.bloom;
  if(L.pack) GLR.env.pack=L.pack;
  if(GLR._syncLightControls) GLR._syncLightControls();
}
function syncPropsControls(){
  var sel = selPropKey();
  var e = GLR.env, t;
  function val(id){ return document.getElementById(id); }
  t=val('ppTime'); if(t) t.value=Math.round(e.time*2400); var a=val('ppTimeV'); if(a) a.textContent=lightFmt(e.time);
  t=val('ppSun'); if(t) t.value=Math.round(e.sun*100); var b=val('ppSunV'); if(b) b.textContent=e.sun.toFixed(2);
  t=val('ppAmb'); if(t) t.value=Math.round(e.amb*100); var c=val('ppAmbV'); if(c) c.textContent=e.amb.toFixed(2);
  t=val('ppFog'); if(t) t.value=Math.round(e.fog*1000); var d=val('ppFogV'); if(d) d.textContent=e.fog.toFixed(3);
  t=val('ppFogOn'); if(t) t.checked=!!e.fogOn;
  t=val('ppShadow'); if(t) t.checked=!!e.shadow;
  t=val('ppTone'); if(t) t.checked=!!e.tone;
  t=val('ppBloom'); if(t) t.checked=!!e.bloom;
  t=val('ppPack'); if(t && e.pack) t.value=e.pack;
  t=val('ppEase'); if(t && sel) t.value = sel.key.easing || 'linear';
}
function pushPropsFromControls(){
  var sel = selPropKey();
  var ti = sel ? sel.track : 0;
  var tick = sel ? sel.tick : ((window.bbsState||{}).cursor||0);
  var ez = document.getElementById('ppEase');
  var easing = ez ? ez.value : 'linear';
  var snap = lightEnvSnap();
  mirrorPropKey(ti, tick, easing, snap);
  window._selPropKey = { track: ti, tick: tick };
  var req = snap;
  req.track = ti; req.key = true; req.tick = tick; req.easing = easing;
  send('setSceneLight', req);
}
function wirePropsControls(){
  var row = document.getElementById('propsEditRow'); if(!row) return;
  function val(id){ return document.getElementById(id); }
  if(!GLR._lightEditing) GLR._lightEditing = 0;
  row.addEventListener('input', function(){ GLR._lightEditing = Date.now()+600; });
  var t=val('ppTime'); if(t) t.oninput=function(){ GLR.env.time=(+t.value)/2400; var v=val('ppTimeV'); if(v) v.textContent=lightFmt(GLR.env.time); pushPropsFromControls(); };
  var su=val('ppSun'); if(su) su.oninput=function(){ GLR.env.sun=(+su.value)/100; var v=val('ppSunV'); if(v) v.textContent=GLR.env.sun.toFixed(2); pushPropsFromControls(); };
  var am=val('ppAmb'); if(am) am.oninput=function(){ GLR.env.amb=(+am.value)/100; var v=val('ppAmbV'); if(v) v.textContent=GLR.env.amb.toFixed(2); pushPropsFromControls(); };
  var fg=val('ppFog'); if(fg) fg.oninput=function(){ GLR.env.fog=(+fg.value)/1000; var v=val('ppFogV'); if(v) v.textContent=GLR.env.fog.toFixed(3); pushPropsFromControls(); };
  var fo=val('ppFogOn'); if(fo) fo.onchange=function(){ GLR.env.fogOn=fo.checked; if(!fo.checked) GLR.env.fog=0; pushPropsFromControls(); };
  var sh=val('ppShadow'); if(sh) sh.onchange=function(){ GLR.env.shadow=sh.checked; pushPropsFromControls(); };
  var tn=val('ppTone'); if(tn) tn.onchange=function(){ GLR.env.tone=tn.checked; pushPropsFromControls(); };
  var bl=val('ppBloom'); if(bl) bl.onchange=function(){ GLR.env.bloom=bl.checked; pushPropsFromControls(); };
  var pk=val('ppPack'); if(pk) pk.onchange=function(){ GLR.env.pack=pk.value; pushPropsFromControls(); };
  /* 场景材质包栈：顺序即优先级（靠前覆盖靠后） */
  var pks=val('ppPacks');
  if(pks) pks.onchange=function(){
    var arr=pks.value.split(',').map(function(s){return s.trim();}).filter(function(s){return s;});
    send('setScenePacks', { packs: arr });
  };
  if(pks) pks.value=((window.bbsScenePacks)||[]).join(',');
  var ez=val('ppEase'); if(ez) ez.onchange=function(){ pushPropsFromControls(); };
  var dl=val('ppDel'); if(dl) dl.onclick=function(){ var sl=selPropKey(); if(sl){ send('lightKeyDelete', { track: sl.track, tick: sl.tick }); window._selPropKey=null; } };
  GLR._syncLightControls = syncPropsControls;
  syncPropsControls();
}
function propsEditHTML(){
  return '<span class="track-label pe-label">键帧属性</span>'
   + '<span class="pe-ctl"><label>时间 <span id="ppTimeV" class="lp-val">12:00</span></label><input id="ppTime" type="range" min="0" max="2400" value="1200"></span>'
   + '<span class="pe-ctl"><label>太阳 <span id="ppSunV" class="lp-val">1.00</span></label><input id="ppSun" type="range" min="0" max="200" value="100"></span>'
   + '<span class="pe-ctl"><label>环境 <span id="ppAmbV" class="lp-val">1.00</span></label><input id="ppAmb" type="range" min="0" max="200" value="100"></span>'
   + '<span class="pe-ctl"><label>雾 <span id="ppFogV" class="lp-val">0.020</span></label><input id="ppFog" type="range" min="0" max="200" value="20"></span>'
   + '<span class="lp-chk"><input id="ppFogOn" type="checkbox" checked><label>雾</label></span>'
   + '<span class="lp-chk"><input id="ppShadow" type="checkbox" checked><label>阴影</label></span>'
   + '<span class="lp-chk"><input id="ppTone" type="checkbox" checked><label>调色</label></span>'
   + '<span class="lp-chk"><input id="ppBloom" type="checkbox"><label>泛光</label></span>'
   + '<span class="pe-ctl"><label>光影包</label><select id="ppPack"><option value="vanilla">原版 Vanilla</option></select></span>'
   + '<span class="pe-ctl"><label>材质包栈</label><input id="ppPacks" type="text" style="width:170px" placeholder="包A,包B（靠前优先）" title="场景绑定的资源包，逗号分隔；靠前的优先级更高，纹理按此顺序覆盖"></span>'
   + '<span class="pe-ctl"><label>缓动</label><select id="ppEase"><option value="linear">线性</option><option value="easeIn">缓入</option><option value="easeOut">缓出</option><option value="easeInOut">缓入缓出</option></select></span>'
   + '<button id="ppDel" class="lp-reset" type="button">删除此关键帧</button>';
}
function addPropKeyAt(ti, tick){
  var ez = document.getElementById('ppEase');
  var easing = ez ? ez.value : 'linear';
  mirrorPropKey(ti, tick, easing, lightEnvSnap());
  window._selPropKey = { track: ti, tick: tick };
  try{ renderTimeline(window.bbsState); }catch(e){}
  var snap = lightEnvSnap();
  var req = snap; req.track = ti; req.key = true; req.tick = tick; req.easing = easing;
  send('setSceneLight', req);
}
function startPropKeyDrag(e, ti, fromTick, el, pxPerTick){
  var rect = el.parentNode.getBoundingClientRect();
  el.classList.add('drag');
  function mv(ev){ var x = ev.clientX - rect.left - TL_HEAD_W; var t = Math.max(0, Math.round(x / pxPerTick)); el.style.left = tickToPx(t, pxPerTick) + 'px'; el.dataset.to = t; }
  function up(){
    document.removeEventListener('mousemove', mv); document.removeEventListener('mouseup', up);
    el.classList.remove('drag');
    var to = parseInt(el.dataset.to, 10);
    if(!isNaN(to) && to !== fromTick){
      if(window._selPropKey && window._selPropKey.track===ti && window._selPropKey.tick===fromTick) window._selPropKey.tick = to;
      send('lightKeyMove', { track: ti, from: fromTick, to: to });
    }
  }
  document.addEventListener('mousemove', mv); document.addEventListener('mouseup', up);
  e.preventDefault();
}
function appendScenePropsTracks(s, pxPerTick){
  try{
    var tracksEl = document.getElementById('tracks');
    if(!tracksEl) return;
    var list = propTracks();
    if(!list.length) list = [{ name:'场景属性', keys:[] }];
    list.forEach(function(tr, ti){
      var row = document.createElement('div');
      row.className = 'track-row kind-props'; row.dataset.kind = 'props'; row.dataset.track = String(ti);
      row.style.setProperty('--track-accent', 'var(--c-accent)');
      var flags = document.createElement('span'); flags.className = 'track-flags';
      var add = document.createElement('button'); add.type = 'button'; add.className = 'track-flag'; add.title = '在播放头打一个场景属性关键帧'; add.textContent = '＋';
      add.onclick = function(e){ e.stopPropagation(); addPropKeyAt(ti, (window.bbsState||{}).cursor||0); };
      flags.appendChild(add); row.appendChild(flags);
      var lab = document.createElement('span'); lab.className = 'track-label'; lab.textContent = tr.name || '场景属性';
      row.appendChild(lab);
      var keys = tr.keys || [];
      if(!keys.length){
        var ph = document.createElement('span'); ph.className = 'prop-empty';
        ph.textContent = '点这条轨打关键帧｜双击键帧改值｜拖动移动｜右键删除';
        row.appendChild(ph);
      } else {
        keys.forEach(function(k){
          var m = document.createElement('div');
          var isSel = window._selPropKey && window._selPropKey.track===ti && window._selPropKey.tick===k.tick;
          m.className = 'prop-key' + (isSel ? ' sel' : '');
          m.style.left = tickToPx(k.tick, pxPerTick) + 'px';
          m.title = '场景属性关键帧 @' + k.tick + '（缓动：' + (k.easing||'linear') + '）· 拖动移动 · 单击选中 · 双击改值 · 右键删除';
          m.textContent = lightFmt(k.light ? k.light.time : 0.5);
          m.onmousedown = function(e){ if(e.button !== 0) return; e.stopPropagation(); startPropKeyDrag(e, ti, k.tick, m, pxPerTick); };
          m.onclick = function(e){ e.stopPropagation(); window._selPropKey = { track:ti, tick:k.tick }; send('setCursor', { tick:k.tick }); renderTimeline(window.bbsState); };
          m.ondblclick = function(e){ e.stopPropagation(); window._selPropKey = { track:ti, tick:k.tick }; send('setCursor', { tick:k.tick }); renderTimeline(window.bbsState); };
          m.oncontextmenu = function(e){ e.preventDefault(); e.stopPropagation(); send('lightKeyDelete', { track:ti, tick:k.tick }); if(window._selPropKey && window._selPropKey.track===ti && window._selPropKey.tick===k.tick) window._selPropKey = null; };
          row.appendChild(m);
        });
      }
      row.addEventListener('mousedown', function(e){
        var t = e.target;
        if(t !== row && !(t.classList && t.classList.contains('prop-empty'))) return;
        var rect = row.getBoundingClientRect();
        var tick = Math.max(0, Math.round((e.clientX - rect.left - TL_HEAD_W) / pxPerTick));
        addPropKeyAt(ti, tick);
      });
      tracksEl.appendChild(row);
      /* 只在该轨有选中键帧时，紧随其下渲染属性编辑行（非常驻条） */
      if(window._selPropKey && window._selPropKey.track===ti && selPropKey()){
        var ed = document.createElement('div'); ed.className = 'track-row props-edit'; ed.id = 'propsEditRow';
        ed.innerHTML = propsEditHTML();
        tracksEl.appendChild(ed);
        wirePropsControls();
      }
    });
  }catch(err){ console.error('[sceneProps]', err); }
}

/* 逐帧材质包轨：场景级，播放头经过即切换该帧绑定的资源包栈（顺序=优先级）。
 * 第 0 条轨的关键帧 value 是一组包名；无关键帧时回落场景默认 bbsScenePacks。 */
function appendScenePackTracks(s, pxPerTick){
  try{
    var tracksEl = document.getElementById('tracks');
    if(!tracksEl) return;
    var list = packTracks();
    if(!list.length) list = [{ name:'材质包', keys:[] }];
    list.forEach(function(tr, ti){
      var row = document.createElement('div');
      row.className = 'track-row kind-packs'; row.dataset.kind = 'packs'; row.dataset.track = String(ti);
      row.style.setProperty('--track-accent', 'var(--c-accent)');
      var flags = document.createElement('span'); flags.className = 'track-flags';
      var add = document.createElement('button'); add.type = 'button'; add.className = 'track-flag'; add.title = '在播放头打一个材质包关键帧'; add.textContent = '＋';
      add.onclick = function(e){ e.stopPropagation(); addPackKeyAt(ti, (window.bbsState||{}).cursor||0); };
      flags.appendChild(add); row.appendChild(flags);
      var lab = document.createElement('span'); lab.className = 'track-label'; lab.textContent = tr.name || '材质包';
      row.appendChild(lab);
      var keys = tr.keys || [];
      if(!keys.length){
        var ph = document.createElement('span'); ph.className = 'prop-empty';
        ph.textContent = '点这条轨打关键帧｜单击选中｜双击改包栈｜拖动移动｜右键删除';
        row.appendChild(ph);
      } else {
        keys.forEach(function(k){
          var m = document.createElement('div');
          var isSel = window._selPackKey && window._selPackKey.track===ti && window._selPackKey.tick===k.tick;
          m.className = 'pack-key' + (isSel ? ' sel' : '');
          m.style.left = tickToPx(k.tick, pxPerTick) + 'px';
          var label = (k.packs && k.packs.length) ? k.packs.join(',') : '∅';
          m.title = '材质包关键帧 @' + k.tick + '：' + label + ' · 拖动移动 · 单击选中 · 双击改包栈 · 右键删除';
          m.textContent = label;
          m.onmousedown = function(e){ if(e.button !== 0) return; e.stopPropagation(); startPackKeyDrag(e, ti, k.tick, m, pxPerTick); };
          m.onclick = function(e){ e.stopPropagation(); window._selPackKey = { track:ti, tick:k.tick }; send('setCursor', { tick:k.tick }); renderTimeline(window.bbsState); };
          m.ondblclick = function(e){ e.stopPropagation(); window._selPackKey = { track:ti, tick:k.tick }; editPackKey(ti, k.tick); };
          m.oncontextmenu = function(e){ e.preventDefault(); e.stopPropagation(); send('packKeyDelete', { track:ti, tick:k.tick }); if(window._selPackKey && window._selPackKey.track===ti && window._selPackKey.tick===k.tick) window._selPackKey = null; };
          row.appendChild(m);
        });
      }
      /* 选中关键帧时在其下渲染包栈编辑行 */
      if(window._selPackKey && window._selPackKey.track===ti){
        var ed = document.createElement('div'); ed.className = 'track-row packs-edit';
        ed.id = 'packsEditRow';
        var cur = (function(){ var tr2=packTracks()[ti]; if(!tr2) return []; for(var i=0;i<tr2.keys.length;i++){ if(tr2.keys[i].tick===window._selPackKey.tick) return tr2.keys[i].packs||[]; } return []; })();
        var inp = document.createElement('input'); inp.type='text'; inp.id='ppPackStack'; inp.className='pack-stack-input';
        inp.style.width='280px'; inp.value=(cur||[]).join(',');
        inp.placeholder='包A,包B（靠前优先，纹理按此顺序覆盖）';
        inp.title='当前关键帧绑定的资源包栈，逗号分隔；靠前的优先级更高';
        ed.appendChild(inp);
        var save = document.createElement('button'); save.type='button'; save.className='track-flag'; save.textContent='应用'; save.title='把包栈写入当前关键帧';
        save.onclick = function(e){ e.stopPropagation(); commitPackKey(ti, window._selPackKey.tick, inp.value); };
        ed.appendChild(save);
        tracksEl.appendChild(ed);
      }
      row.addEventListener('mousedown', function(e){
        var t = e.target;
        if(t !== row && !(t.classList && t.classList.contains('prop-empty'))) return;
        var rect = row.getBoundingClientRect();
        var tick = Math.max(0, Math.round((e.clientX - rect.left - TL_HEAD_W) / pxPerTick));
        addPackKeyAt(ti, tick);
      });
      tracksEl.appendChild(row);
    });
  }catch(err){ console.error('[scenePackTracks]', err); }
}

/* 在指定轨 tick 处写入/覆盖一个材质包关键帧（取当前编辑行或未选中时为空栈），并回传 Java。 */
function addPackKeyAt(ti, tick){
  var tr = packTracks()[ti]; if(!tr) return;
  var existing = null;
  for(var i=0;i<tr.keys.length;i++){ if(tr.keys[i].tick===tick){ existing=tr.keys[i]; break; } }
  var packs = existing ? (existing.packs||[]) : packKeysAt(tick);
  if(window._selPackKey && window._selPackKey.track===ti) {
    var inp = document.getElementById('ppPackStack');
    if(inp) packs = inp.value.split(',').map(function(s){return s.trim();}).filter(function(s){return s;});
  }
  send('setScenePackKeys', { track: ti, tick: tick, key: true, packs: packs });
  window._selPackKey = { track: ti, tick: tick };
}
/* 双击关键帧：弹出内联编辑（把当前包栈填进编辑行并聚焦）。 */
function editPackKey(ti, tick){
  window._selPackKey = { track: ti, tick: tick };
  renderTimeline(window.bbsState);
  setTimeout(function(){ var inp=document.getElementById('ppPackStack'); if(inp){ inp.focus(); inp.select(); } }, 0);
}
/* 把包栈编辑行内容提交到指定关键帧。 */
function commitPackKey(ti, tick, val){
  var packs = (val||'').split(',').map(function(s){return s.trim();}).filter(function(s){return s;});
  send('setScenePackKeys', { track: ti, tick: tick, key: true, packs: packs });
  renderTimeline(window.bbsState);
}
/* 拖动材质包关键帧：松手写回 Java（同 lightKeyMove 哲学，150ms 回推会打回拖动中位置）。 */
function startPackKeyDrag(e, ti, fromTick, el, pxPerTick){
  el.classList.add('drag');
  var x0 = e.clientX;
  function mv(ev){
    var dx = ev.clientX - x0;
    var nt = Math.max(0, fromTick + Math.round(dx / pxPerTick));
    el.style.left = tickToPx(nt, pxPerTick) + 'px';
    el.dataset.to = String(nt);
  }
  function up(){
    document.removeEventListener('mousemove', mv); document.removeEventListener('mouseup', up);
    el.classList.remove('drag');
    var to = parseInt(el.dataset.to, 10);
    if(!isNaN(to) && to !== fromTick){
      if(window._selPackKey && window._selPackKey.track===ti && window._selPackKey.tick===fromTick) window._selPackKey.tick = to;
      send('packKeyMove', { track: ti, from: fromTick, to: to });
    }
  }
  document.addEventListener('mousemove', mv); document.addEventListener('mouseup', up);
  e.preventDefault();
}

/* 时间轴主渲染：标签栏 → 刻度尺 → 轨道（多轨：场景/相机/音频；单轨：角色剪辑）→ 播放头 → 拴绳叠加。
 * 还原 3191a78 重构时丢失的 renderTimeline 头（dur/cursor/ruler/tracks 清空/useTracks 编排）与 appendActorTrackSection 定义。 */
/* 子时间轴 v2（泠沨设定）：角色轨下方展开「多泳道编辑器」——
   泳道①基本状态：x/y/z/yaw 及全部双精度通道的关键帧画成菱形，横向拖动改时间
   泳道②材质块    泳道③药水块：拖动改起点
   数据来自 Java 状态推送的 bbsState.replaySlices（按 replayId 匹配，不要求动作编辑器打开）；
   写通道统一走 subTlEdit；「编辑关键帧」仍可进动作编辑器做精细编辑。
   拖动采用「松手一次到位」：Java 150ms 状态回推会打回拖动中的位置（同 moveClip 哲学）。 */
function buildSubTimeline(s, tr, pxPerTick){
  if(tr.kind !== 'replay') return null;
  var slice = null;
  var slices = (window.bbsState && window.bbsState.replaySlices) || [];
  for(var i = 0; i < slices.length; i++){ if(String(slices[i].id) === String(tr.id)) slice = slices[i]; }
  if(!slice) return null;
  var row = document.createElement('div'); row.className = 'track-row sub-tl';
  row.style.setProperty('--track-accent', 'var(--track-act)');
  var lab = document.createElement('span'); lab.className = 'track-label';
  lab.textContent = '└ 子时间轴';
  row.appendChild(lab);
  var lanes = document.createElement('div'); lanes.className = 'sub-lanes';
  var cursor = s.cursor || 0;

  function mkLane(name){
    var lane = document.createElement('div'); lane.className = 'sub-lane';
    var tag = document.createElement('span'); tag.className = 'lane-tag'; tag.textContent = name;
    lane.appendChild(tag);
    lane.onclick = function(e){
      if(e.target !== lane) return;
      var x = e.clientX - lane.getBoundingClientRect().left;
      var tick = Math.max(0, Math.round((x - TL_HEAD_W) / pxPerTick));
      send('setCursor', { tick: tick });
      renderTimeline(window.bbsState || s);
    };
    lanes.appendChild(lane);
    return lane;
  }
  function startDrag(e, apply){
    e.stopPropagation(); e.preventDefault();
    var x0 = e.clientX;
    function up(ev){
      document.removeEventListener('mouseup', up);
      apply(Math.round((ev.clientX - x0) / pxPerTick));
    }
    document.addEventListener('mouseup', up);
  }

  /* 泳道①基本状态 */
  var laneK = mkLane('基本状态');
  (slice.channels || []).forEach(function(ch){
    (ch.keyframes || []).forEach(function(k){
      var d = document.createElement('div'); d.className = 'sub-kf';
      d.style.left = tickToPx(k.tick, pxPerTick) + 'px';
      d.title = ch.id + ' @' + k.tick + ' = ' + (typeof k.value === 'number' ? Math.round(k.value * 100) / 100 : k.value);
      d.onmousedown = function(e){
        startDrag(e, function(delta){
          var nt = Math.max(0, k.tick + delta);
          if(nt === k.tick) return;
          send('subTlEdit', { replayId: tr.id, kind: 'key', channel: ch.id, index: k.index, tick: nt });
        });
      };
      laneK.appendChild(d);
    });
  });
  var ph = document.createElement('div'); ph.className = 'sub-ph'; ph.style.left = tickToPx(cursor, pxPerTick) + 'px';
  laneK.appendChild(ph);

  /* 泳道②材质 */
  var laneM = mkLane('材质');
  (slice.materials || []).forEach(function(m){
    var b = document.createElement('div'); b.className = 'sub-block sub-mat';
    b.style.left = tickToPx(m.tick, pxPerTick) + 'px';
    b.style.width = Math.max(14, m.duration * pxPerTick) + 'px';
    b.textContent = m.label || '材质';
    if(m.enabled === false) b.classList.add('off');
    b.onmousedown = function(e){
      startDrag(e, function(delta){
        var nt = Math.max(0, m.tick + delta);
        if(nt !== m.tick) send('subTlEdit', { replayId: tr.id, kind: 'material', index: m.index, tick: nt });
      });
    };
    laneM.appendChild(b);
  });

  /* 泳道③药水 */
  var laneP = mkLane('药水');
  (slice.potions || []).forEach(function(p){
    var b = document.createElement('div'); b.className = 'sub-block sub-pot';
    b.style.left = tickToPx(p.tick, pxPerTick) + 'px';
    b.style.width = Math.max(14, p.duration * pxPerTick) + 'px';
    b.textContent = p.label || '药水';
    if(p.enabled === false) b.classList.add('off');
    b.onmousedown = function(e){
      startDrag(e, function(delta){
        var nt = Math.max(0, p.tick + delta);
        if(nt !== p.tick) send('subTlEdit', { replayId: tr.id, kind: 'potion', index: p.index, tick: nt });
      });
    };
    laneP.appendChild(b);
  });

  /* 泳道④+：插件注册的自定义泳道（bbsState.subLanes，拖动写回插件注册数据） */
  ((window.bbsState && window.bbsState.subLanes) || []).forEach(function(ln){
    var lane = mkLane(ln.title || ln.id);
    (ln.items || []).forEach(function(it, ii){
      var b = document.createElement('div'); b.className = 'sub-block sub-plug';
      b.style.left = tickToPx(it.tick || 0, pxPerTick) + 'px';
      b.style.width = Math.max(14, (it.duration || 1) * pxPerTick) + 'px';
      if(it.color) b.style.background = '#' + String(it.color).replace('#', '');
      b.textContent = it.label || ln.id;
      b.onmousedown = function(e){
        startDrag(e, function(delta){
          var nt = Math.max(0, (it.tick || 0) + delta);
          if(nt !== it.tick) send('subLaneMove', { lane: ln.id, index: ii, tick: nt });
        });
      };
      lane.appendChild(b);
    });
  });

  row.appendChild(lanes);
  /* 图标操作区：默认隐藏，悬停子时间轴行才浮现（用户反馈：文字按钮碍事） */
  var ops = document.createElement('span'); ops.className = 'sub-ops';
  var ed = document.createElement('img'); ed.className = 'ico'; ed.src = 'svg/gip-pencil.svg';
  ed.title = '在动作编辑器中精细编辑这个角色';
  ed.onclick = function(e){ e.stopPropagation(); var ri = replayIndexById(tr.id); if(ri >= 0) send('openActionEditor', { index: ri }); };
  var cx = document.createElement('img'); cx.className = 'ico'; cx.src = 'svg/close.svg';
  cx.title = '收起子时间轴';
  cx.onclick = function(e){ e.stopPropagation(); window.subTlId = null; renderTimeline(window.bbsState || s); };
  ops.appendChild(ed); ops.appendChild(cx);
  row.appendChild(ops);
  return row;
}

function renderTimeline(s){
  /* 拖动中本地预览为准：Java 每 150ms 的状态回推会把拖动位置打回去，
     表现就是片段"反复蹦、拖不动"。松手发 moveClip 之后自然会有一次全量重画。 */
  if(window.clipDrag || window.leashDrag) return;
  var dur = Math.max(s.duration || 0, 1);
  var cursor = s.cursor || 0;
  var tickInfo = document.getElementById('tickInfo');
  if (tickInfo) tickInfo.textContent = cursor + ' / ' + dur;

  var timelineTabs = document.querySelector('.timeline-tabs');
  if (timelineTabs)
  {
    var tabFilm = document.getElementById('tabFilm');
    var btnNewSeq = document.getElementById('btnNewSeq');
    var oldTabs = timelineTabs.querySelectorAll('.tab-item[data-seq]');
    for (var k = 0; k < oldTabs.length; k++) { oldTabs[k].remove(); }
    (s.sequences || []).forEach(function(seq){
      var t = document.createElement('div');
      t.className = 'tab-item';
      t.setAttribute('data-seq', seq.id);
      t.textContent = seq.name;
      if (s.activeSequence === seq.id) t.classList.add('active');
      t.onclick = (function(id){ return function(){ send('enterSequence', { id: id }); }; })(seq.id);
      timelineTabs.insertBefore(t, btnNewSeq);
    });
    if (tabFilm) tabFilm.textContent = (s.scene || S('tl.tabMain'));
    if (tabFilm) tabFilm.classList.toggle('active', !s.activeSequence);
    if (tabFilm && !tabFilm.onclick)
    {
      tabFilm.onclick = function(){ send('enterSequence', {}); };
    }
  }

  /* ruler —— 布局二次构建/插件换页时节点可能暂缺，缺就跳过这一段，
     绝不能让一个空引用把整个 renderAll 打断（那会连带新建入口一起失效）。 */
  var ruler = document.getElementById('ruler');
  if(ruler) ruler.innerHTML = '';
  var tracksEl = document.getElementById('tracks');
  if(!tracksEl) return;
  var w = tracksEl.clientWidth;
  var pxPerTick = pxPerTickOf(dur, w);
  if(ruler){
    for(var t = 0; t <= dur; t += Math.max(1, Math.round(dur / 10))){
      var sp = document.createElement('span'); sp.style.left = tickToPx(t, pxPerTick) + 'px'; sp.textContent = t; ruler.appendChild(sp);
    }
  }
  /* tracks —— 重建前记住横向滚动位置（否则每次重画 scrollLeft 都被清零跳回开头） */
  var tlScroll = tracksEl.scrollLeft;
  tracksEl.innerHTML = '';
  appendScenePropsTracks(s, pxPerTick); /* 泠沨：场景属性轨固定在最上面 */
  appendScenePackTracks(s, pxPerTick); /* 泠沨：逐帧材质包轨紧随其后（场景级换皮） */
  var allTracks = (s.tracks || []);
  var useTracks = (!s.activeSequence && s.tracks && s.tracks.length) ? s.tracks : null;
  if (useTracks)
  {
    useTracks.forEach(function(tr){
      tracksEl.appendChild(buildTrackRow(s, tr, pxPerTick));
      var subRow = buildSubTimeline(s, tr, pxPerTick);
      if(subRow) tracksEl.appendChild(subRow);
    });
    (function(){
      var arow = document.createElement('div'); arow.className = 'track-row kind-audio';
      arow.dataset.kind = 'audio';
      arow.style.setProperty('--track-accent', '#5a5a60');
      var alab = document.createElement('span'); alab.className = 'track-label'; alab.textContent = S('track.audio');
      arow.appendChild(alab);
      var clips = s.audioClips || [];
      if(!clips.length){
        var ahint = document.createElement('span'); ahint.className = 'track-placeholder';
        ahint.textContent = S('track.audioEmpty') + '（把素材箱音频拖到这里）';
        arow.appendChild(ahint);
      }
      clips.forEach(function(ac){
        var blk = document.createElement('div'); blk.className = 'clip-block kind-audio-clip';
        blk.dataset.audioId = ac.id;
        blk.style.left = tickToPx(ac.tick, pxPerTick) + 'px';
        blk.style.width = Math.max(24, (ac.duration || 1) * pxPerTick) + 'px';
        blk.textContent = ac.title || ac.file || 'audio';
        blk.title = '音频：' + (ac.file || '') + '（点击定位 / 右键删除）';
        blk.onclick = function(e){ e.stopPropagation(); send('setCursor', { tick: ac.tick }); };
        blk.oncontextmenu = function(e){ e.preventDefault(); e.stopPropagation(); send('audioDeleteClip', { id: ac.id }); };
        arow.appendChild(blk);
      });
      tracksEl.appendChild(arow);
    })();
  }
  else
  {
    appendActorTrackSection(s, allTracks, pxPerTick);
  }
  /* playhead */
  var playhead = document.getElementById('playhead');
  playhead.style.left = tickToPx(cursor, pxPerTick) + 'px';
  /* 恢复横向滚动（重建会清零 scrollLeft）；播放中自动跟随播放头，避免播放头跑出可视区（必剪手感） */
  tracksEl.scrollLeft = tlScroll;
  if (window.__tlPlaying)
  {
    var phX = tickToPx(cursor, pxPerTick);
    var leftEdge = tracksEl.scrollLeft + TL_HEAD_W;
    var rightEdge = tracksEl.scrollLeft + tracksEl.clientWidth;
    var m = 48;
    if (phX < leftEdge + m) tracksEl.scrollLeft = Math.max(0, phX - TL_HEAD_W - m);
    else if (phX > rightEdge - m) tracksEl.scrollLeft = phX - tracksEl.clientWidth + m;
  }
  /* v3: overlay leash clips onto their replay lanes */
  renderLeashClips(s);
  /* 缩放滑块跟着内容走：素材变长 → 下限自动扩展，不用手动点「适应窗口」 */
  syncZoomSlider();
}

var renameShownFor = null;
function renderRename(s){
  var box = document.getElementById('renameModal');
  if(s && s.rename){
    var r = s.rename;
    var key = r.kind + ':' + r.target;
    if(renameShownFor !== key){
      renameShownFor = key;
      document.getElementById('renameTitle').textContent = (r.kind === 'sequence' ? S('dlg.renameSeq') : r.kind === 'cameragroup' ? S('dlg.renameCameraGroup') : S('dlg.renameCamera'));
      var inp = document.getElementById('renameInput');
      inp.value = (r.current || '');
      showModalLayer(box);
      setTimeout(function(){ inp.focus(); inp.select(); }, 0);
    }
  } else if(renameShownFor !== null){
    renameShownFor = null;
    box.classList.remove('show');
  }
}


/* Task #19: 工具栏模式开关。立即切换 body 类让中央透明露世界，并把状态回传 Java
   （EditorBridge 经 MCEFUI 暂停/恢复世界 blit 预览）。状态也进 bbsState，
   renderAll 从状态重放，避免整页重建后丢失。 */
window.bbsSetToolbarMode = function(on){
  window.__toolbarMode = !!on;
  document.body.classList.toggle('tb-mode', window.__toolbarMode);
  send('setToolbarMode', { on: window.__toolbarMode });
};

/* 拴绳工具面板：开启/关闭工具、锚点状态、绑定/解绑/骨骼。Ctrl+点击视口拾取锚点 A/B。 */
function renderLeashPanel(s){
  var el = document.getElementById('leashPanel');
  if(!el) return;
  var leash = (s && s.leash) || { tool:false, anchors:{a:{valid:false},b:{valid:false}}, links:[] };
  if(!leash.tool){ el.classList.remove('show'); el.innerHTML=''; return; }
  el.classList.add('show');
  if(!leash.tool){
    el.innerHTML = '<div class="lp-row"><b>'+S('leash.title')+'</b> <button onclick="send(\'leashTool\',{on:true})">'+S('leash.on')+'</button></div>';
    return;
  }
  var a = leash.anchors && leash.anchors.a; var b = leash.anchors && leash.anchors.b;
  var av = !!(a && a.valid); var bv = !!(b && b.valid);
  var fc = s && s.focusedCharacter;
  var rid = fc ? fc.id : '';
  var lb = fc ? (fc.leashBone || '') : '';
  var html = '';
  html += '<div class="lp-row"><b>'+S('leash.title')+'</b> <button class="on" onclick="send(\'leashTool\',{on:false})">'+S('leash.off')+'</button></div>';
  html += '<div class="lp-row">A(持有端): '+(av?('['+(a.proxy?'代理':a.replayId)+(a.bone?(' / '+a.bone):'')+']'):S('leash.pickA'))+'</div>';
  var mode = leash.mode || 'idle';
  var cr = leash.clipRange || 'idle';
  var pend = leash.pending || {};
  if(mode === 'pickHolder'){
    html += '<div class="lp-row" style="color:var(--c-accent)">① 在3D画面点角色/空地(代理端点)选持有端</div>';
  } else if(mode === 'pickTarget'){
    html += '<div class="lp-row" style="color:var(--c-accent)">② 在时间轴点选被拴角色轨道</div>';
    html += '<div class="lp-row">目标: '+(pend.targetReplayId||'未选')+'</div>';
    if(cr === 'awaitingStart' || cr === 'awaitingEnd'){
      var cur = (s && s.cursor) || 0;
      html += '<div class="lp-row">③ 点两下设定拴系起止（或以播放头为起点）</div>';
      html += '<div class="lp-row"><button onclick="send(\'leashClipStart\',{tick:'+cur+'})">起点=播放头('+cur+')</button> <button onclick="send(\'leashClipEnd\',{tick:'+cur+'})">终点=播放头('+cur+')</button></div>';
    }
    var ws = (pend.startTick!=null && pend.startTick>=0) ? (pend.startTick+'–'+pend.endTick) : '常驻';
    html += '<div class="lp-row">窗口: '+ws+'</div>';
    html += '<div class="lp-row"><button '+(pend.targetReplayId?'':'disabled')+' onclick="send(\'leashCommit\')">提交拴绳片段</button> <button onclick="send(\'leashCancel\')">取消</button></div>';
  } else {
    html += '<div class="lp-row"><button onclick="send(\'leashClearAnchors\')">'+S('leash.clear')+'</button></div>';
    html += '<div class="lp-row">'+S('leash.selected')+': '+(rid?rid:S('leash.none'))+'</div>';
    html += '<div class="lp-row">'+S('leash.bone')+': <input id="lpBone" value="'+lb+'" style="width:90px"/></div>';
    html += '<div class="lp-row"><button '+(rid?'':'disabled')+' onclick="leashBind()">'+S('leash.bind')+'</button> <button '+(rid?'':'disabled')+' onclick="send(\'leashUnbind\',{replayId:\''+rid+'\'})">'+S('leash.unbind')+'</button> <button '+(rid?'':'disabled')+' onclick="leashSetBone()">'+S('leash.setBone')+'</button></div>';
  }
  el.innerHTML = html;
}
function leashBind(){ var s=window.bbsState||{}; var fc=s.focusedCharacter; if(!fc) return; var bone=document.getElementById('lpBone'); send('leashBind', { replayId: fc.id, bone: bone?bone.value:'' }); }
function leashSetBone(){ var s=window.bbsState||{}; var fc=s.focusedCharacter; if(!fc) return; var bone=document.getElementById('lpBone'); send('leashSetBone', { replayId: fc.id, bone: bone?bone.value:'' }); }

/* 试用版警告：编辑器首次就绪（进入仪表盘）弹一次，提示这是试用/源代码/非官方/老分支构建 */
function showTrialWarning(){
  if (window.__trialWarned) return;
  window.__trialWarned = true;
  dialog({
    type: 'alert',
    title: '试用版 · 非官方构建',
    msg: '本版本为 Rimeflow（泠瀑）试用构建，仅供测试，请注意：\n\n' +
         '· 试用版（Trial）：功能仍在开发中，未达正式发布质量；\n' +
         '· 源代码构建（Source build）：由开发分支直接打包，未经发布流程验证；\n' +
         '· 非官方（Unofficial）：不属于上游 mchorse/bbs-mod 的官方版本；\n' +
         '· 较旧分支（Old branch）：基于阶段性开发分支，可能含未完成功能与已知问题；\n' +
         '· 存档与配置结构仍可能变动，请勿用于重要正式项目；\n' +
         '· 发现问题请反馈维护者 泠沨（LingFengCW）。\n\n' +
         '点击「我已知晓」继续。',
    buttons: [{ id: 'ok', label: '我已知晓', style: 'primary' }]
  });
}
/* 启动遮罩兜底 —— 它是默认 display:flex 且会吞点击的全屏层（z-index 99999），
   唯一的解除条件在 renderAll 里：**必须收到 Java 状态推送**才会淡出并移除。
   一旦状态没到（或到得不合时序），它就变成一块盖满全屏、吃掉所有点击的板子，
   而用户只看到中间一个小转圈 —— 也就是"界面没出来却还盖着我"。这里加硬超时，保证绝不可能长期挡路。 */
setTimeout(function(){
  var b = document.getElementById('bbsBoot');

  if(b)
  {
    b.classList.add('hide');
    setTimeout(function(){ if(b.parentNode) b.parentNode.removeChild(b); }, 220);
  }
}, 3000);

function renderAll(){
  var s = window.bbsState;
  applyStaticI18n();
  applyTheme();
  renderRename(s);
  if(!s) return;
  if(!window.__bbsReady){ window.__bbsReady = true; showTrialWarning(); var boot = document.getElementById('bbsBoot'); if(boot){ boot.classList.add('hide'); setTimeout(function(){ if(boot.parentNode) boot.parentNode.removeChild(boot); }, 220); } }
  /* 首次进入自动跑一次新手引导。"已看过"记在 localStorage —— 清 CEF 缓存会把它一并清掉，
     下次进编辑器就会重新演示一遍，这正是泠沨要的行为（原来记在 Java 侧的 bbs/ui.json 里，
     清缓存也不会重弹，等于永久性的"再也不显示"）。
     顺序仍然讲究：必须**先确认真的显示了**才写标记，否则某一步 selector 失效就会
     白白耗掉这次机会，从此永远不弹。 */
  var tourSeen = false;
  try{ tourSeen = localStorage.getItem('bbs_tour_seen') === '1'; }catch(e){}
  if(!tourSeen && !window.__bbsTourScheduled){ window.__bbsTourScheduled = true; setTimeout(startTour, 900); }
  /* Task #19: 工具栏模式从状态重放（整页重建后保持），与 window.bbsSetToolbarMode 即时切换一致。 */
  window.__toolbarMode = !!(s && s.toolbarMode);
  document.body.classList.toggle('tb-mode', window.__toolbarMode);
  projName.textContent = s.project || S('app.title');
  filmName.textContent = s.scene ? (S('film.prefix') + s.scene) : '';
  dirtyMark.className = 'title-dirty' + (s.dirty ? ' show' : '');
  window.__sbSaveSync && window.__sbSaveSync();
  renderAssets(s);
  applyAssetFilter();
  renderTimeline(s);
  renderOverview(s);
  renderMarkers(s);
  renderCameraStatus(s);
  renderUpdate(s);
  renderActionEditor(s);
  renderEquip(s);
  renderViewportToolbar(s);
  syncSelection(s);
  renderSeqToolbar(s);
  renderAssetDetail(s);
  renderLeashPanel(s);
  renderStatusBar(s);
  renderLangSelect(s);
  renderAeDock(s);
  updatePreviewPlaceholder();
}

/* ===== 选中角色：Java 侧 focusedCharacter 是唯一真源 =====
   预览画布、时间轴、素材详情面板都按它高亮。本地点击会先立刻亮起来（不等 150ms 的状态推送），
   1.5 秒内以本地为准，之后由 Java 的值校正 —— 这样点哪儿都跟手、又不会两边打架。 */
function syncSelection(s){
  var fc = s && s.focusedCharacter;
  var idx = (fc && typeof fc.index === 'number') ? fc.index : -1;

  if(Date.now() - (GLR._focusLocalTs || 0) > 1500){
    GLR.selected = idx;
  }

  /* 素材箱里的"当前角色"跟着同一个焦点走。工具栏的动作编辑器按钮发的是 selectedChar，
     以前它只在素材箱里点角色时才更新，于是从画布/时间轴选中角色后按那个按钮会发 -1，
     落到 Java 侧的"回退到第 0 个角色"分支 —— 打开的不是你选的那个。 */
  if(GLR.selected >= 0){ selectedChar = GLR.selected; }

  /* 手柄档位的默认值来自「设置 → 编辑器 → 手柄模式」。用户在视口右上角改过之后，
     同样给 1.5 秒缓冲，免得被还没回传的旧状态弹回去。 */
  var p = s && s.editorPrefs;

  /* 「手柄」总开关：Java 侧 BBSSettings.gizmos 一直在推，但页面从不读取。
     网页手柄是当前唯一预览路径，必须在这里生效（gizGeo 同时管绘制和拾取）。 */
  if(p && p.gizmos !== undefined) GLR._gizmosEnabled = !!p.gizmos;

  if(p && Date.now() - (GLR._gizmoLocalTs || 0) > 1500){
    if(p.gizmoMode === 0 || p.gizmoMode === 1 || p.gizmoMode === 2 || p.gizmoMode === 3){
      if(window.gizmoSetMode) window.gizmoSetMode(p.gizmoMode, true);
    }
  }
}

/* 相机状态：丢失（红）/ 重叠（橙）警告 */
function renderCameraStatus(s){
  var el = document.getElementById('camWarn');
  if(!el){
    el = document.createElement('div');
    el.id = 'camWarn';
    el.style.cssText = 'position:absolute;left:50%;top:54px;transform:translateX(-50%);padding:6px 14px;border-radius:8px;font-size:13px;font-weight:600;z-index:50;display:none;pointer-events:none;box-shadow:0 2px 8px rgba(0,0,0,.4);';
    document.body.appendChild(el);
  }
  if(!s.cameraStatus || (!s.cameraStatus.lost && !s.cameraStatus.overlap)){ el.style.display = 'none'; return; }
  var msg, bg;
  if(s.cameraStatus.currentLost){ msg = S('cam.warnLostNow'); bg = '#a31f1f'; }
  else if(s.cameraStatus.currentOverlap){ msg = S('cam.warnOverlapNow'); bg = '#9a6b00'; }
  else if(s.cameraStatus.lost){ msg = S('cam.warnLost'); bg = '#7a1f1f'; }
  else { msg = S('cam.warnOverlap'); bg = '#9a6b00'; }
  el.textContent = msg;
  el.style.background = bg;
  el.style.color = '#fff';
  el.style.display = 'block';
}

/* 更新提示（左下角） */
function renderUpdate(s){
  var t = document.getElementById('upToast');
  if(!s.update){ t.classList.remove('show'); return; }
  document.getElementById('upTitle').textContent = S('up.found') + s.update.version;
  document.getElementById('upSub').textContent = (s.update.releaseName || '') + (s.update.staged ? S('up.staged') : S('up.download'));
  document.getElementById('upBtn').textContent = s.update.staged ? S('up.btnStaged') : S('up.btnDownload');
  t.classList.add('show');
}
/* ---------- 非 ASCII 文本落字 ----------
   非 ASCII（中文等）由 MCEFBrowserMixin 在 MCEF 那一层接住再交到这里，
   直接落进输入框。
   ※ 刻意不模拟输入法的组合串（preedit）：那等于自造一套输入法，事件一旦不同步，
      撤不掉的拼音会留在输入框里；玩家自己装的输入法 mod 也会跟着打架。 */

/* 最后一次鼠标按下命中的输入框。CEF 离屏渲染下 document.activeElement 不一定
   停在网页的输入框上（焦点可能留在 body），只认它就会"打了字没反应"。 */
var __lastTextInput = null;

document.addEventListener('mousedown', function(e){
  var t = e.target;
  if(t && (t.tagName === 'INPUT' || t.tagName === 'TEXTAREA') && !t.disabled && !t.readOnly){
    __lastTextInput = t;
  }
}, true);

function __imeTarget(){
  var el = __lastTextInput;
  if(el && el.isConnected && !el.disabled && !el.readOnly) return el;
  el = document.activeElement;
  if(!el) return null;
  var tag = el.tagName;
  if(tag !== 'INPUT' && tag !== 'TEXTAREA') return null;
  if(el.disabled || el.readOnly) return null;
  return el;
}

window.__bbsInsertText = function(text){
  var el = __imeTarget();
  if(!el || !text) return false;
  var n = el.value.length;
  var s = (typeof el.selectionStart === 'number' && el.selectionStart !== null) ? el.selectionStart : n;
  var e = (typeof el.selectionEnd === 'number' && el.selectionEnd !== null) ? el.selectionEnd : s;
  s = Math.max(0, Math.min(s, n));
  e = Math.max(s, Math.min(e, n));
  el.value = el.value.slice(0, s) + text + el.value.slice(e);
  var p = s + text.length;
  try{ el.setSelectionRange(p, p); }catch(err){}
  el.dispatchEvent(new Event('input', { bubbles: true }));
  return true;
};

/* 每次 Java 推状态后顺手复核一次指针归属：装备面板 / 动作编辑器 / 动作信息这些层由
   Java 状态开关，关闭点散在各处，这里兜一个底（__syncPtrOwner 内部有去重，不会刷消息）。 */
window.__onState = function(){ renderAll(); __syncPtrOwner(); renderInspector(); };

/* ============================================================================
   插件：页面 + 特效（粒子特效 / 药水效果）
   ----------------------------------------------------------------------------
   Java 把插件注册的东西推成 window.bbsPlugins：
     { pages:[{id,title,body}],
       effects:[{id,kind,label,labelEn,color,life,size,speed,gravity,count,spread,textureName,plugin}],
       textures:{ 贴图名: dataURL } }
   特效库 = mod 内置的 MC 粒子/药水效果 + 插件 registerEffect 加的；可选用、可调参数、立刻在预览里看到。
   页面 = 插件 registerPage 注册的 HTML/JS 片段，跑在这个页面沙箱里，能直接调 window.send()。
   ============================================================================ */


/* 启动遮罩：页面脚本能跑到这里就说明页面本身是好的 → 立刻撤掉。
   原先它只在 renderAll 里、且排在 `if(!s) return;` 之后 —— Java 状态不来就永远盖着，
   所以才需要「8 秒硬超时」去兜，那就是拿时间掩盖问题。现在不依赖任何状态。 */
(function(){
  var b = document.getElementById('bbsBoot');
  if(!b) return;
  b.classList.add('hide');
  setTimeout(function(){ if(b.parentNode) b.parentNode.removeChild(b); }, 220);
})();

/* ----- 动作编辑器（HTML 页内模态） ----- */
function renderActionEditor(s){
  var m = document.getElementById('actionEditor');
  if(!s.actionEditorOpen){ m.classList.remove('show'); return; }
  var ae = s.actionEditor;
  showStateModal(m);

  var sel = document.getElementById('aeChar');
  sel.innerHTML = '';
  (ae.characters || []).forEach(function(c){
    var o = document.createElement('option'); o.value = c.index; o.textContent = c.label; sel.appendChild(o);
  });
  sel.value = ae.replayIndex;

  var seg = document.getElementById('aeTypeSeg');
  seg.querySelectorAll('button').forEach(function(b){
    b.classList.toggle('on', b.dataset.t === ae.characterType);
  });

  renderAeLeft(document.getElementById('aeLeft'), ae);
  renderAeRight(document.getElementById('aeRight'), ae);
  renderAeTimeline(ae);
  wireAeGroup();
  setupAeCountCtrl();
  syncAeCountCtrl(ae);
}

/* 动作组下拉：组合 / 绑定（拖入时间轴）。按钮只绑定一次。 */
var aeGroupWired = false;
function wireAeGroup(){
  if(aeGroupWired) return; aeGroupWired = true;
  var btn = document.getElementById('aeComposeBtn');
  var gbtn = document.getElementById('aeGroupBtn');
  if(btn) btn.onclick = confirmComposeGroup;
  if(gbtn) gbtn.onclick = function(e){ e.stopPropagation(); openAeGroupMenuPopup(e); };
}
/* 底部时间轴计数控制：复选框切换子轨道显隐（show* 标志），数字输入
   经 aeSetTrackCount 在后端按数量增删对应 clip 列表（仅动作角色生效）。 */
var aeCountCtrlBound = false;
function setupAeCountCtrl(){
  if(aeCountCtrlBound) return; aeCountCtrlBound = true;
  var box = document.getElementById('aeCountCtrl');
  if(!box) return;
  box.querySelectorAll('input[type="checkbox"]').forEach(function(cb){
    var track = cb.getAttribute('data-track');
    cb.onchange = function(){
      send('aeSetTrackVisible', { track: track, visible: cb.checked });
    };
  });
  box.querySelectorAll('input[type="number"]').forEach(function(num){
    var track = num.getAttribute('data-count');
    num.onchange = function(){
      var v = parseInt(this.value) || 0;
      if(v < 0) v = 0;
      send('aeSetTrackCount', { track: track, count: v });
    };
  });
}
function syncAeCountCtrl(ae){
  var box = document.getElementById('aeCountCtrl');
  if(!box) return;
  box.querySelectorAll('input[type="checkbox"]').forEach(function(cb){
    var track = cb.getAttribute('data-track');
    var flag = 'show' + track.charAt(0).toUpperCase() + track.slice(1);
    if(ae[flag] === undefined) ae[flag] = cb.checked;
    cb.checked = !!ae[flag];
  });
  var counts = { material: (ae.materials || []).length, action: (ae.actions || []).length, potion: (ae.potions || []).length };
  box.querySelectorAll('input[type="number"]').forEach(function(num){
    var track = num.getAttribute('data-count');
    if(counts[track] != null && document.activeElement !== num) num.value = counts[track];
  });
}
/* A4: 组合动作组前先弹确认，列出将组合的动作，确认才真正执行 */
function confirmComposeGroup(){
  var ae = (window.bbsState && window.bbsState.actionEditor) || {};
  var acts = ae.actions || [];
  if(acts.length === 0){ toast(S('toast.noActionToCompose'), true); return; }
  var list = acts.map(function(a){ return '· ' + escapeHtml(a.title); }).join('<br>');
  var msg = S('ae.composeConfirm1') + acts.length + S('ae.composeConfirm2') + list + S('ae.composeConfirm3');
  confirmDialog(S('ae.compose'), msg, function(){ openGroupMetaModal('create', null); }, true);
}
/* A1: 动作组下拉改为 body 级弹层，避免被 .ae 的 overflow:hidden 裁剪 */
function openAeGroupMenuPopup(e){
  hideMenus();
  var ae = window.bbsState && window.bbsState.actionEditor;
  var groups = (ae && ae.actionGroups) || [];
  var running = !!(window.bbsState && window.bbsState.running);
  var popup = document.createElement('div'); popup.className = 'context-menu'; popup.style.display = 'block';
  var x = (e && e.clientX) ? e.clientX : 330, y = (e && e.clientY) ? e.clientY : 120;
  if(x + 240 > window.innerWidth) x = window.innerWidth - 240;
  if(y + 320 > window.innerHeight) y = window.innerHeight - 320;
  popup.style.left = x + 'px'; popup.style.top = y + 'px';
  if(groups.length === 0){
    var empty = document.createElement('div'); empty.className = 'ae-group-empty';
    empty.textContent = S('toast.noActionGroup'); popup.appendChild(empty);
  } else {
    groups.forEach(function(g){
      var it = document.createElement('div'); it.className = 'ctx-main-item'; it.style.justifyContent = 'space-between';
      var span = document.createElement('span'); span.textContent = g.title;       it.appendChild(span);
      it.onclick = function(ev){
        ev.stopPropagation(); popup.remove();
        send('addActionGroup', { id: g.id });
      };
      popup.appendChild(it);
    });
  }
  document.body.appendChild(popup);
  setTimeout(function(){ document.addEventListener('click', function h(){ if(document.body.contains(popup)) popup.remove(); document.removeEventListener('click', h); }); }, 0);
}
function renderAeGroupMenu(menu){
  if(!menu) return;
  menu.innerHTML = '';
  var ae = window.bbsState && window.bbsState.actionEditor;
  var groups = (ae && ae.actionGroups) || [];
  if(groups.length === 0){
    var empty = document.createElement('div'); empty.className = 'ae-group-empty';
    empty.textContent = S('toast.noActionGroup');
    menu.appendChild(empty); return;
  }
  groups.forEach(function(g){
    var it = document.createElement('div'); it.className = 'ae-group-item';
    it.innerHTML = '<span>' + escapeHtml(g.title) + '</span><span class="cnt">' + g.count + S('ae.subActions') + '</span>';
    it.onclick = function(e){ e.stopPropagation(); send('addActionGroup', { id: g.id }); menu.classList.remove('show'); };
    it.addEventListener('mousedown', function(e){ if(e.button !== 0) return; startCustomDrag(e, 'group', g.id); });
    menu.appendChild(it);
  });
}
function escapeHtml(s){ return String(s == null ? '' : s).replace(/[&<>"']/g, function(c){ return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]; }); }

/* ===== 通用动作（ActionGroup）：素材箱拖放终点 + 信息编辑 ===== */
var actGroupTarget = null;
var groupMetaMode = 'create';
var groupMetaId = null;

/* 动作适配角色（bindSpec）解析：{'mode':'all'|'whitelist'|'blacklist','actors':[id...]} */
function parseBindSpec(json){
  if(!json) return { mode:'all', actors:[] };
  try { var o = JSON.parse(json); return { mode: o.mode || 'all', actors: (o.actors || []).slice() }; }
  catch(e){ return { mode:'all', actors:[] }; }
}
/* 把可用角色渲染成勾选列表，按已选集合预勾 */
function renderBindActors(container, checked){
  container.innerHTML = '';
  var opts = (window.bbsState && window.bbsState.actorOptions) || (window.bbsState && window.bbsState.actionEditor && window.bbsState.actionEditor.actorOptions) || [];
  if(!opts.length){ container.innerHTML = '<div class="insp-empty">暂无可用角色</div>'; return; }
  opts.forEach(function(a){
    var lab = document.createElement('label'); lab.className = 'bind-actor'; lab.style.display = 'block';
    var cb = document.createElement('input'); cb.type = 'checkbox'; cb.value = a.id; cb.id = 'gba_' + a.id;
    cb.checked = checked.indexOf(a.id) >= 0;
    lab.appendChild(cb);
    var sp = document.createElement('span'); sp.textContent = a.name + (a.kind ? (' · ' + a.kind) : '');
    lab.appendChild(sp);
    container.appendChild(lab);
  });
}

function agAddToChar(){
  if(actGroupTarget == null) return;
  if(selectedChar == null || selectedChar < 0){ toast('请先选择角色', true); return; }
  send('addActionGroup', { id: actGroupTarget });
}
function agEditMeta(){
  if(actGroupTarget == null) return;
  openGroupMetaModal('edit', actGroupTarget);
}
function openGroupMetaModal(mode, gid){
  groupMetaMode = mode || 'create';
  groupMetaId = gid;
  var author = '', bindSpec = '';
  if(groupMetaMode === 'edit' && gid){
    var ae = window.bbsState && window.bbsState.actionEditor;
    var gs = (ae && ae.actionGroups) || [];
    for(var i = 0; i < gs.length; i++){ if(gs[i].id === gid){ author = gs[i].author || ''; bindSpec = gs[i].bindSpec || ''; break; } }
  }
  var bs = parseBindSpec(bindSpec);
  document.getElementById('groupMetaTitle').textContent = (groupMetaMode === 'edit') ? '编辑动作信息' : '创建动作（声明信息）';
  document.getElementById('gmAuthor').value = author;
  document.getElementById('gmBindMode').value = bs.mode;
  renderBindActors(document.getElementById('gmBindActors'), bs.actors);
  showModalLayer(document.getElementById('groupMetaModal'));
  setTimeout(function(){ document.getElementById('gmAuthor').focus(); }, 0);
}
function closeGroupMetaModal(){ document.getElementById('groupMetaModal').classList.remove('show'); __syncPtrOwner(); }
document.getElementById('groupMetaOk').onclick = function(){
  var author = document.getElementById('gmAuthor').value.trim();
  var mode = document.getElementById('gmBindMode').value;
  var actors = [];
  document.querySelectorAll('#gmBindActors input[type=checkbox]').forEach(function(cb){ if(cb.checked) actors.push(cb.value); });
  var bs = { mode: mode, actors: actors, parts: [] };
  var bindSpec = JSON.stringify(bs);
  if(groupMetaMode === 'create'){ send('composeActionGroup', { author: author, bindSpec: bindSpec }); }
  else if(groupMetaId){ send('setActionGroupMeta', { id: groupMetaId, author: author, bindSpec: bindSpec }); }
  closeGroupMetaModal();
};
document.getElementById('groupMetaCancel').onclick = closeGroupMetaModal;
document.getElementById('groupMetaModal').addEventListener('click', function(e){ if(e.target === this) closeGroupMetaModal(); });

/* 动作编辑器左侧：动作/路径/身体通道列表。参数化以便素材详情面板复用同一渲染。 */
function renderAeLeft(rootEl, ae){
  rootEl.innerHTML = '';
  var isAction = ae.characterType === 'action';
  if(isAction && ae.leftMode !== 'path'){
    var plus = document.createElement('button'); plus.className = 'btn'; plus.style.margin = '2px 0 8px'; plus.textContent = S('ae.newActionBtn');
    plus.onclick = openAeNewMenu;
    rootEl.appendChild(plus);
  }
  if(isAction){
    var modeRow = document.createElement('div'); modeRow.className = 'ae-modeRow';
    [['action', S('ae.laneAction')],['path', S('ae.modePath')]].forEach(function(p){
      var b = document.createElement('button'); b.className = 'modal-seg'; b.type = 'button'; b.textContent = p[1];
      b.classList.toggle('on', ae.leftMode === p[0]);
      b.onclick = function(){ send('aeSetLeftMode', { mode: p[0] }); };
      modeRow.appendChild(b);
    });
    rootEl.appendChild(modeRow);
  }
  if(isAction && ae.leftMode === 'path'){
    var hint = document.createElement('div'); hint.className = 'ae-hint'; hint.textContent = S('ae.pathChannels');
    rootEl.appendChild(hint);
    (ae.channels || []).forEach(function(ch){ rootEl.appendChild(aeChannelItem(ch, ae)); });
  } else if(isAction){
    var ah = document.createElement('div'); ah.className = 'ae-hint'; ah.textContent = S('ae.actionList');
    rootEl.appendChild(ah);
    (ae.actions || []).forEach(function(a){ rootEl.appendChild(aeActionItem(a, ae)); });
  } else {
    var kh = document.createElement('div'); kh.className = 'ae-hint'; kh.textContent = S('ae.bodyChannels');
    rootEl.appendChild(kh);
    (ae.channels || []).forEach(function(ch){ rootEl.appendChild(aeChannelItem(ch, ae)); });
  }
}

/* ----- 装配装备（HTML 页内模态） ----- */
function renderEquip(s){
  var m = document.getElementById('equipModal');
  if(!s.equip){ m.classList.remove('show'); return; }
  var eq = s.equip;
  showStateModal(m);
  document.getElementById('eqLabel').textContent = eq.label ? (S('equip.charPrefix') + eq.label) : S('equip.char');
  var body = document.getElementById('eqBody');
  body.innerHTML = '';
  var idx = eq.replayIndex;
  (eq.slots || []).forEach(function(slot){
    var row = document.createElement('div'); row.className = 'eq-row';
    var name = document.createElement('span'); name.className = 'eq-name'; name.textContent = slot.name;
    var input = document.createElement('input');
    input.type = 'text';
    input.placeholder = S('ae.mat.itemPh');
    input.value = slot.itemId || '';
    var setBtn = document.createElement('button'); setBtn.className = 'btn'; setBtn.textContent = S('equip.set');
    setBtn.onclick = function(){ send('equip', { index: idx, slot: slot.key, item: input.value.trim() }); };
    var clrBtn = document.createElement('button'); clrBtn.className = 'btn'; clrBtn.textContent = S('equip.clear');
    clrBtn.onclick = function(){ input.value = ''; send('equip', { index: idx, slot: slot.key, item: '' }); };
    row.appendChild(name); row.appendChild(input); row.appendChild(setBtn); row.appendChild(clrBtn);
    body.appendChild(row);
  });
}

function aeActionItem(a, ae){
  var d = document.createElement('div');
  d.className = 'asset-item' + (a.index === ae.selectedIndex ? ' active' : '');
  var s = document.createElement('span'); s.className = 'lbl';
  s.textContent = a.title + '  [' + a.tick + '→' + (a.tick + a.duration) + ']';
  d.appendChild(s);
  d.onclick = function(){ send('aeSelectAction', { ai: a.index }); };
  d.draggable = true;
  d.addEventListener('dragstart', function(e){ e.dataTransfer.setData('text/plain', 'act:' + a.index); e.dataTransfer.effectAllowed = 'copy'; });
  return d;
}

function aeChannelItem(ch, ae){
  var d = document.createElement('div');
  d.className = 'asset-item' + (ch.id === ae.selectedChannel ? ' active' : '');
  var s = document.createElement('span'); s.className = 'lbl';
  s.textContent = ch.id + '  ' + S('ae.framesBracket') + (ch.keyframes ? ch.keyframes.length : 0) + S('ae.frames') + S('ae.framesClose');
  d.appendChild(s);
  d.onclick = function(){ send('aeSelectChannel', { channel: ch.id }); };
  return d;
}

function renderAeRight(root, ae){
  var right = root;
  right.innerHTML = '';
  var selMat = ae.selectedMaterial;
  if(selMat >= 0 && ae.materials && selMat < ae.materials.length){
    aeRenderMaterial(right, ae.materials[selMat], ae);
    return;
  }
  var selPot = ae.selectedPotion;
  if(selPot >= 0 && ae.potions && selPot < ae.potions.length){
    aeRenderPotion(right, ae.potions[selPot], ae);
    return;
  }
  var sel = ae.selectedIndex;
  var action = (sel >= 0 && ae.actions) ? ae.actions[sel] : null;
  if(action){
    aeRenderAction(right, action, ae);
    return;
  }
  if(ae.selectedChannel && ae.channels){
    for(var i = 0; i < ae.channels.length; i++){
      if(ae.channels[i].id === ae.selectedChannel){ aeRenderChannel(right, ae.channels[i], ae); return; }
    }
  }
  var hint = document.createElement('div'); hint.className = 'ae-hint';
  hint.textContent = ae.characterType === 'action'
    ? S('ae.rightHintAction')
    : S('ae.rightHintKeyframe');
  right.appendChild(hint);
}

function aeRenderAction(right, a, ae){
  function field(labelText, inputEl){
    var f = document.createElement('div'); f.className = 'ae-field';
    var l = document.createElement('label'); l.textContent = labelText; f.appendChild(l);
    if(inputEl) f.appendChild(inputEl);
    return f;
  }
  function numInput(val, min, step){
    var i = document.createElement('input'); i.type = 'number';
    if(min != null) i.min = String(min);
    if(step != null) i.step = String(step);
    i.value = (val == null ? 0 : val);
    return i;
  }
  function toggleInline(labelText, checked, onchange){
    var w = document.createElement('label'); w.className = 'modal-check';
    var cb = document.createElement('input'); cb.type = 'checkbox'; cb.checked = !!checked;
    cb.onchange = function(){ onchange(this.checked); };
    var sp = document.createElement('span'); sp.textContent = labelText;
    w.appendChild(cb); w.appendChild(sp); return w;
  }

  var tIn = document.createElement('input'); tIn.type = 'text'; tIn.value = a.title;
  tIn.onchange = function(){ send('aeSetTitle', { ai: a.index, value: this.value }); };
  right.appendChild(field(S('ae.f.name'), tIn));

  var dIn = numInput(a.duration, 1, null);
  dIn.onchange = function(){ send('aeSetDuration', { ai: a.index, value: parseInt(this.value) || 1 }); };
  right.appendChild(field(S('ae.f.duration'), dIn));

  var fIn = numInput(a.frequency, 0, null);
  fIn.onchange = function(){ send('aeSetFrequency', { ai: a.index, value: parseInt(this.value) || 0 }); };
  right.appendChild(field(S('ae.f.frequency'), fIn));

  /* ===== 动作绑定三段：重复 / 位置 / 曲线 =====
     动作片段放在角色轨道内部；这三组控件直接改该片段的绑定字段，后端 localTick 真正消费。 */
  function sectionTitle(t){
    var h = document.createElement('div'); h.className = 'ae-bind-title'; h.textContent = t;
    right.appendChild(h);
  }
  var hint = document.createElement('div'); hint.className = 'ae-hint';
  hint.textContent = '绑定只作用于当前角色轨里的这一个动作片段，不影响其它片段。';
  right.appendChild(hint);

  sectionTitle('重复');
  var loopIn = numInput(a.loopCount == null ? 0 : a.loopCount, -1, 1);
  loopIn.title = '0=不循环；-1=持续循环；N=片段内重复 N 次';
  loopIn.onchange = function(){ send('aeSetLoopCount', { ai: a.index, value: parseInt(this.value) || 0 }); };
  right.appendChild(field('片段内循环（0/-1/N）', loopIn));

  sectionTitle('曲线');
  var easeSel = document.createElement('select');
  [['linear','线性'],['easeIn','渐快'],['easeOut','渐慢'],['easeInOut','渐快渐慢'],['bounce','弹跳'],['script','脚本定义']].forEach(function(p){
    var o = document.createElement('option'); o.value = p[0]; o.textContent = p[1];
    if((a.ease || 'linear') === p[0]) o.selected = true;
    easeSel.appendChild(o);
  });
  easeSel.onchange = function(){ send('aeSetEase', { ai: a.index, value: this.value }); };
  right.appendChild(field('进度曲线', easeSel));

  var easeTip = document.createElement('div'); easeTip.className = 'ae-hint';
  easeTip.textContent = '留空则用上面的预设曲线；写脚本可自定义"这里怎么缓动"，脚本拿到 t(0~1)/duration/clip，返回 0~1。';
  right.appendChild(easeTip);
  var easeTa = document.createElement('textarea'); easeTa.value = a.easeScript || '';
  easeTa.placeholder = '// 例：前半段慢、后半段快\nreturn t * t;';
  easeTa.style.minHeight = '64px';
  right.appendChild(field('缓动脚本', easeTa));
  var easeSave = document.createElement('button'); easeSave.className = 'btn'; easeSave.textContent = '保存缓动脚本';
  easeSave.onclick = function(){ send('aeSetEaseScript', { ai: a.index, value: easeTa.value }); };
  right.appendChild(easeSave);

  sectionTitle('位置绑定');
  var bindSel = document.createElement('select');
  [['none','不绑定（用角色关键帧）'],['replay','跟随另一条角色轨'],['bone','跟随本角色骨骼']].forEach(function(p){
    var o = document.createElement('option'); o.value = p[0]; o.textContent = p[1];
    if((a.bindMode || 'none') === p[0]) o.selected = true;
    bindSel.appendChild(o);
  });
  bindSel.onchange = function(){ send('aeSetBindMode', { ai: a.index, value: this.value }); };
  right.appendChild(field('位置来源', bindSel));

  var targetIn = document.createElement('input'); targetIn.type = 'text';
  targetIn.value = a.bindTarget || ''; targetIn.placeholder = '角色名 / 骨骼名';
  targetIn.onchange = function(){ send('aeSetBindTarget', { ai: a.index, value: this.value }); };
  right.appendChild(field('目标', targetIn));

  var offRow = document.createElement('div'); offRow.style.display = 'flex'; offRow.style.gap = '6px';
  ['x','y','z'].forEach(function(ax){
    var inp = numInput(a['bind' + ax.toUpperCase()] || 0, null, 0.5);
    inp.style.width = '60px';
    inp.onchange = function(){ send('aeSetBindOffset', { ai: a.index, axis: ax, value: parseFloat(this.value) || 0 }); };
    var w = document.createElement('label'); w.style.flex = '1'; w.style.fontSize = '11px';
    w.appendChild(document.createTextNode(ax.toUpperCase())); w.appendChild(inp);
    offRow.appendChild(w);
  });
  right.appendChild(field('位置偏移', null)); right.lastChild.appendChild(offRow);

  var dur = ae.timelineMax || 0;
  var tkIn = tickInput(a.tick, dur);
  tkIn.onchange = function(){ var v = parseInt(this.value) || 0; if(dur && v > dur) v = dur; this.value = v; send('aeSetTick', { ai: a.index, value: v }); };
  right.appendChild(field(S('ae.f.tick'), tkIn));

  /* B4 扩展字段：图层 / 启用 / 淡入 / 淡出（仅暴露数据模型已有字段） */
  var layIn = numInput(a.layer, 0, null);
  layIn.onchange = function(){ send('aeSetLayer', { ai: a.index, value: parseInt(this.value) || 0 }); };
  right.appendChild(field(S('ae.f.layer'), layIn));

  right.appendChild(toggleInline(S('ae.f.enabled'), a.enabled, function(v){ send('aeSetEnabled', { ai: a.index, value: v }); }));

  var biIn = numInput(a.blendIn, 0, 0.1);
  biIn.onchange = function(){ send('aeSetBlendIn', { ai: a.index, value: parseFloat(this.value) || 0 }); };
  right.appendChild(field(S('ae.f.blendIn'), biIn));

  var boIn = numInput(a.blendOut, 0, 0.1);
  boIn.onchange = function(){ send('aeSetBlendOut', { ai: a.index, value: parseFloat(this.value) || 0 }); };
  right.appendChild(field(S('ae.f.blendOut'), boIn));

  /* 轨迹动作：旋转轴心/锚点 + 轨迹类型 + 起点终点 + 关键点/脚本。
     轨迹类型清单来自后端注册表，贡献者注册新类型后这里自动出现，不用改前端。 */
  if(a.kind === 'path'){
    right.appendChild(document.createElement('hr'));
    sectionTitle('旋转轴心 / 锚点');
    var pTip = document.createElement('div'); pTip.className = 'ae-hint';
    pTip.textContent = '锚点模式：起点贴到锚点，终点按朝向绕锚点转。轴心也可跟随另一条角色轨。';
    right.appendChild(pTip);

    var pmSel = document.createElement('select');
    [['none','不绕轴'],['anchor','绕锚点'],['replay','跟随另一角色'],['custom','自定义轴心坐标']].forEach(function(p){
      var o = document.createElement('option'); o.value = p[0]; o.textContent = p[1];
      if((a.pivotMode || 'none') === p[0]) o.selected = true;
      pmSel.appendChild(o);
    });
    pmSel.onchange = function(){ send('aeSetPathField', { ai: a.index, field: 'pivotMode', value: this.value }); };
    right.appendChild(field('轴心来源', pmSel));

    if(a.pivotMode === 'replay'){
      var ptIn = document.createElement('input'); ptIn.type = 'text';
      ptIn.value = a.pivotTarget || ''; ptIn.placeholder = '角色名';
      ptIn.onchange = function(){ send('aeSetPathField', { ai: a.index, field: 'pivotTarget', value: this.value }); };
      right.appendChild(field('跟随角色', ptIn));
    }

    var makeVec = function(title, prefix, vals){
      var row = document.createElement('div'); row.style.display = 'flex'; row.style.gap = '6px';
      ['x','y','z'].forEach(function(ax, i){
        var inp = numInput(vals[i] || 0, null, 0.5); inp.style.width = '64px';
        inp.onchange = function(){ send('aeSetPathField', { ai: a.index, field: prefix + ax.toUpperCase(), value: parseFloat(this.value) || 0 }); };
        var w = document.createElement('label'); w.style.flex = '1'; w.style.fontSize = '11px';
        w.appendChild(document.createTextNode(ax.toUpperCase())); w.appendChild(inp);
        row.appendChild(w);
      });
      right.appendChild(field(title, null)); right.lastChild.appendChild(row);
    };
    makeVec('轴心坐标', 'pivot', [a.pivotX, a.pivotY, a.pivotZ]);
    makeVec('锚点位置', 'anchor', [a.anchorX, a.anchorY, a.anchorZ]);

    sectionTitle('轨迹');
    var typeSel = document.createElement('select');
    (ae.pathTypes || []).forEach(function(t){
      var o = document.createElement('option'); o.value = t.id; o.textContent = t.label;
      if(t.description) o.title = t.description;
      if((a.pathType || 'straight') === t.id) o.selected = true;
      typeSel.appendChild(o);
    });
    typeSel.onchange = function(){ send('aeSetPathField', { ai: a.index, field: 'pathType', value: this.value }); };
    right.appendChild(field('轨迹类型', typeSel));

    makeVec('起点（方块坐标）', 'from', [a.fromX, a.fromY, a.fromZ]);
    makeVec('终点（方块坐标）', 'to', [a.toX, a.toY, a.toZ]);

    var yawRow = document.createElement('div'); yawRow.style.display = 'flex'; yawRow.style.gap = '6px';
    [['yawFrom','起始朝向',a.yawFrom],['yawTo','终点朝向',a.yawTo]].forEach(function(p){
      var inp = numInput(p[2] || 0, null, 15); inp.style.width = '76px';
      inp.onchange = function(){ send('aeSetPathField', { ai: a.index, field: p[0], value: parseFloat(this.value) || 0 }); };
      var w = document.createElement('label'); w.style.flex = '1'; w.style.fontSize = '11px';
      w.appendChild(document.createTextNode(p[1])); w.appendChild(inp); yawRow.appendChild(w);
    });
    right.appendChild(field('旋转（度）', null)); right.lastChild.appendChild(yawRow);

    var kTip = document.createElement('div'); kTip.className = 'ae-hint';
    kTip.textContent = '关键点轨迹用下面的 JSON（tick 是片段局部帧）。录制填入会把角色已录的位置写进来，之后可继续微调。';
    right.appendChild(kTip);
    var kTa = document.createElement('textarea'); kTa.value = a.keysJson || '';
    kTa.placeholder = '[{"tick":0,"x":0,"y":0,"z":0,"yaw":0},{"tick":20,"x":4,"y":0,"z":0,"yaw":0}]';
    kTa.style.minHeight = '72px';
    right.appendChild(field('关键点 JSON', kTa));
    var kBtns = document.createElement('div'); kBtns.style.display = 'flex'; kBtns.style.gap = '6px';
    var kSave = document.createElement('button'); kSave.className = 'btn'; kSave.textContent = '保存关键点';
    kSave.onclick = function(){ send('aeSetPathField', { ai: a.index, field: 'keysJson', value: kTa.value }); };
    var kRec = document.createElement('button'); kRec.className = 'btn ok'; kRec.textContent = '从录制填入';
    kRec.onclick = function(){ send('aeRecordToPath', { ai: a.index }); };
    kBtns.appendChild(kSave); kBtns.appendChild(kRec); right.appendChild(kBtns);

    var sTip = document.createElement('div'); sTip.className = 'ae-hint';
    sTip.textContent = '脚本轨迹：t(0~1)/duration/path/clip 可用，用 path.set(x,y,z,yaw) 或 path.pos(x,y,z) 决定位置。';
    right.appendChild(sTip);
    var sTa = document.createElement('textarea'); sTa.value = a.pathScript || '';
    sTa.placeholder = '// 绕圈示例\nvar a = t * 6.283;\npath.pos(fromX + Math.cos(a)*3, fromY, fromZ + Math.sin(a)*3);';
    sTa.style.minHeight = '72px';
    right.appendChild(field('轨迹脚本', sTa));
    var sSave = document.createElement('button'); sSave.className = 'btn'; sSave.textContent = '保存轨迹脚本';
    sSave.onclick = function(){ send('aeSetPathField', { ai: a.index, field: 'pathScript', value: sTa.value }); };
    right.appendChild(sSave);
  }

  if(a.kind === 'locomotion'){
    var seg = document.createElement('div'); seg.className = 'modal-seg';
    [['walk', S('ae.loc.walk')],['run', S('ae.loc.run')],['idle', S('ae.loc.idle')]].forEach(function(p){
      var b = document.createElement('button'); b.type = 'button'; b.textContent = p[1];
      b.classList.toggle('on', a.mode === p[0]);
      b.onclick = function(){ send('aeSetMode', { ai: a.index, value: p[0] }); };
      seg.appendChild(b);
    });
    right.appendChild(field(S('ae.f.mode'), null));
    right.lastChild.appendChild(seg);
    var stepIn = numInput(a.step, 0, 0.1);
    stepIn.onchange = function(){ send('aeSetStep', { ai: a.index, value: parseFloat(this.value) || 0 }); };
    right.appendChild(field(S('ae.f.step'), stepIn));
  }

  /* 方块动作（放置/破坏）：坐标 / 方块 / 破坏进度；本地预览按时间轴渲染虚拟方块层 */
  if(a.block){
    var bk = a.block;
    var coordRow = document.createElement('div'); coordRow.style.display = 'flex'; coordRow.style.gap = '6px';
    ['x','y','z'].forEach(function(ax){
      var inp = numInput(bk[ax], null, 1);
      inp.style.width = '60px';
      inp.onchange = function(){ send('aeSetActionProp', { ai: a.index, key: ax, value: parseInt(this.value) || 0 }); };
      var wrap = document.createElement('label'); wrap.style.flex = '1'; wrap.style.fontSize = '11px'; wrap.style.color = 'var(--c-text-3)';
      wrap.appendChild(document.createTextNode(ax.toUpperCase()));
      wrap.appendChild(inp);
      coordRow.appendChild(wrap);
    });
    right.appendChild(field(S('ae.f.blockPos'), null));
    right.lastChild.appendChild(coordRow);
    if(bk.placeKind === 'place'){
      var bsIn = document.createElement('input'); bsIn.type = 'text'; bsIn.value = (bk.blockState || 'minecraft:stone');
      bsIn.placeholder = 'minecraft:stone';
      bsIn.onchange = function(){ send('aeSetActionProp', { ai: a.index, key: 'blockState', value: this.value }); };
      right.appendChild(field(S('ae.f.blockState'), bsIn));
      right.appendChild(toggleInline(S('ae.f.drop'), bk.drop, function(v){ send('aeSetActionProp', { ai: a.index, key: 'drop', value: v }); }));
    } else {
      var prIn = numInput(bk.progress, 0, 1);
      prIn.onchange = function(){ var v = parseInt(this.value) || 0; if(v > 9) v = 9; this.value = v; send('aeSetActionProp', { ai: a.index, key: 'progress', value: v }); };
      right.appendChild(field(S('ae.f.progress'), prIn));
    }
  }

  /* 动作组：组内过渡脚本。相邻子动作有空隙时执行，脚本里用 prev/next/gap 决定过渡。 */
  if(a.kind === 'group'){
    right.appendChild(document.createElement('hr'));
    var gh = document.createElement('div'); gh.className = 'ae-hint';
    gh.textContent = '动作组过渡：相邻子动作之间有空隙时执行下面的脚本。可用 tick / duration / gap / prev / next / actor / player，直接改 actor 位置朝向即可过渡。';
    right.appendChild(gh);
    var ta = document.createElement('textarea'); ta.value = a.transitionScript || '';
    ta.placeholder = '// gap 是空隙帧数；prev/next 是相邻动作\n// 例：在空隙里把角色平滑抬到下一个动作的高度\nvar t = (tick - (prev.tick + prev.duration)) / gap;\nactor.setPos(actor.getX(), prevY + (nextY - prevY) * t, actor.getZ());';
    right.appendChild(field('组内过渡脚本', ta));
    var gsv = document.createElement('button'); gsv.className = 'btn ok'; gsv.textContent = '保存过渡脚本';
    gsv.onclick = function(){ send('aeSetTransitionScript', { ai: a.index, value: ta.value }); };
    right.appendChild(gsv);
  }

  var del = document.createElement('button'); del.className = 'btn'; del.textContent = S('ae.f.deleteAction'); del.style.marginTop = '6px';
  del.onclick = function(){ send('aeDeleteAction', { ai: a.index }); };
  right.appendChild(del);

  if(a.kind === 'script'){
    right.appendChild(document.createElement('hr'));
    var sh = document.createElement('div'); sh.className = 'ae-hint';
    sh.textContent = S('ae.scriptHint');
    right.appendChild(sh);
    var ta = document.createElement('textarea'); ta.id = 'aeScript'; ta.value = (a.script || '');
    right.appendChild(field(S('ae.scriptSrc'), ta));
    var save = document.createElement('button'); save.className = 'btn ok'; save.style.background = '#4c8dff'; save.style.color = '#fff'; save.textContent = S('ae.saveScript');
    save.onclick = function(){ send('aeSaveScript', { ai: a.index, value: ta.value }); };
    right.appendChild(save);
    var exp = document.createElement('button'); exp.className = 'btn'; exp.textContent = S('ae.exportJson'); exp.style.marginLeft = '8px';
    exp.onclick = function(){ send('aeExportScript', { ai: a.index }); };
    right.appendChild(exp);

    right.appendChild(document.createElement('hr'));
    var ph = document.createElement('div'); ph.className = 'ae-hint';
    ph.textContent = S('ae.paramsHint');
    right.appendChild(ph);
    var plist = document.createElement('div'); plist.className = 'ae-params';
    (a.params || []).forEach(function(p){
      var row = document.createElement('div'); row.className = 'ae-param';
      var inp = document.createElement('input'); inp.type = 'number'; inp.step = '0.1'; inp.value = p.value;
      inp.onchange = function(){ send('aeSetParam', { ai: a.index, pi: p.index, value: parseFloat(this.value) || 0 }); };
      var delp = document.createElement('button'); delp.className = 'btn'; delp.textContent = S('ctx.delete'); delp.style.padding = '4px 10px';
      delp.onclick = function(){ send('aeDelParam', { ai: a.index, pi: p.index }); };
      row.appendChild(inp); row.appendChild(delp);
      plist.appendChild(row);
    });
    right.appendChild(plist);
    var addp = document.createElement('button'); addp.className = 'btn'; addp.textContent = S('ae.addNumber');
    addp.onclick = function(){ send('aeAddParam', { ai: a.index }); };
    right.appendChild(addp);
  }
}

function aeRenderMaterial(right, mc, ae){
  function field(labelText, inputEl){
    var f = document.createElement('div'); f.className = 'ae-field';
    var l = document.createElement('label'); l.textContent = labelText; f.appendChild(l);
    if(inputEl) f.appendChild(inputEl);
    return f;
  }
  function numInput(val, min, step){
    var i = document.createElement('input'); i.type = 'number';
    if(min != null) i.min = String(min);
    if(step != null) i.step = String(step);
    i.value = (val == null ? 0 : val);
    return i;
  }
  function toggleInline(labelText, checked, onchange){
    var w = document.createElement('label'); w.className = 'modal-check';
    var cb = document.createElement('input'); cb.type = 'checkbox'; cb.checked = !!checked;
    cb.onchange = function(){ onchange(this.checked); };
    var sp = document.createElement('span'); sp.textContent = labelText;
    w.appendChild(cb); w.appendChild(sp); return w;
  }

  var hint = document.createElement('div'); hint.className = 'ae-hint';
  hint.textContent = S('ae.matHint');
  right.appendChild(hint);

  var seg = document.createElement('div'); seg.className = 'modal-seg';
  [['model', S('ae.mat.model')], ['skin', S('ae.mat.skin')], ['equip', S('ae.mat.equip')]].forEach(function(p){
    var b = document.createElement('button'); b.type = 'button'; b.textContent = p[1];
    b.classList.toggle('on', mc.type === p[0]);
    b.onclick = function(){ send('aeSetMaterialType', { mi: mc.index, value: p[0] }); };
    seg.appendChild(b);
  });
  right.appendChild(field(S('ae.f.type'), null)); right.lastChild.appendChild(seg);

  if(mc.type === 'equip'){
    var itemRow = document.createElement('div'); itemRow.style.display = 'flex'; itemRow.style.gap = '6px';
    var itemIn = document.createElement('input'); itemIn.type = 'text';
    itemIn.placeholder = S('ae.mat.itemPh'); itemIn.value = mc.item || '';
    itemIn.style.flex = '1';
    itemIn.onchange = function(){ send('aeSetMaterialItem', { mi: mc.index, value: this.value.trim() }); };
    var itemPick = document.createElement('button'); itemPick.type = 'button'; itemPick.className = 'btn';
    itemPick.textContent = '▾ 选';
    itemPick.title = '从原版物品列表挑选';
    itemPick.onclick = function(e){
      e.stopPropagation();
      openItemPicker(itemPick, itemIn.value, function(id){
        itemIn.value = id;
        send('aeSetMaterialItem', { mi: mc.index, value: id });
      });
    };
    itemRow.appendChild(itemIn); itemRow.appendChild(itemPick);
    right.appendChild(field(S('ae.mat.itemId'), itemRow));

    var slotSel = document.createElement('select');
    [['mainHand', S('ae.slotMainHand')], ['offHand', S('ae.slotOffHand')], ['armorHead', S('ae.slotHead')], ['armorChest', S('ae.slotChest')], ['armorLegs', S('ae.slotLegs')], ['armorFeet', S('ae.slotFeet')]].forEach(function(p){
      var o = document.createElement('option'); o.value = p[0]; o.textContent = p[1]; slotSel.appendChild(o);
    });
    slotSel.value = mc.slot || 'mainHand';
    slotSel.onchange = function(){ send('aeSetMaterialSlot', { mi: mc.index, value: this.value }); };
    right.appendChild(field(S('ae.mat.slot'), slotSel));
  } else {
    var tIn = document.createElement('input'); tIn.type = 'text';
    tIn.placeholder = mc.type === 'skin' ? S('ae.mat.skinPh') : S('ae.mat.targetPh');
    tIn.value = mc.target || '';
    tIn.onchange = function(){ send('aeSetMaterialTarget', { mi: mc.index, value: this.value.trim() }); };
    right.appendChild(field(mc.type === 'skin' ? S('ae.mat.skinTarget') : S('ae.mat.modelTarget'), tIn));
  }

  var dur = ae.timelineMax || 0;
  var tkIn = tickInput(mc.tick, dur);
  tkIn.onchange = function(){ var v = parseInt(this.value) || 0; if(dur && v > dur) v = dur; this.value = v; send('aeSetMaterialTick', { mi: mc.index, value: v }); };
  right.appendChild(field(S('ae.f.tick'), tkIn));

  var duIn = numInput(mc.duration, 1, null);
  duIn.onchange = function(){ send('aeSetMaterialDuration', { mi: mc.index, value: parseInt(this.value) || 1 }); };
  right.appendChild(field(S('ae.f.duration'), duIn));

  right.appendChild(toggleInline(S('ae.f.enabled'), mc.enabled, function(v){ send('aeToggleMaterialEnabled', { mi: mc.index, value: v }); }));

  var exprIn = document.createElement('input'); exprIn.type = 'text'; exprIn.placeholder = '模型表情名（留空=不切换）'; exprIn.value = mc.expression || '';
  exprIn.onchange = function(){ send('aeSetMaterialExpression', { mi: mc.index, value: this.value.trim() }); };
  right.appendChild(field('切换表情', exprIn));

  var del = document.createElement('button'); del.className = 'btn'; del.textContent = S('ae.f.deleteMaterial'); del.style.marginTop = '6px';
  del.onclick = function(){ send('aeDeleteMaterial', { mi: mc.index }); };
  right.appendChild(del);
}

/* ===== 物品选择器（equip 材质 clip，泠沨定稿「角色手持物品时间轴表示」的挑选入口）=====
   CEF OSR 打不开 <select>/<datalist> 的原生弹出（跟取色器/confirm 同类），
   所以是 fixed 自定义弹层 + 搜索过滤，交互与 .dd 同一套。
   列表懒加载：首次打开向 Java 要原版注册表物品全表（requestVanillaItems →
   window.__vanillaItems），要过一次就不再要。 */
function openItemPicker(anchor, current, onPick){
  var items = window.__vanillaItems;
  if(!items){
    if(!window.__vanillaItemsReq){
      window.__vanillaItemsReq = true;
      window.__vanillaItemsLoaded = function(){ toast('物品列表已就绪，再点一次即可挑选'); };
      send('requestVanillaItems', {});
      toast('物品列表加载中…');
    }
    return;
  }

  var mask = document.createElement('div');
  mask.style.cssText = 'position:fixed;left:0;top:0;right:0;bottom:0;z-index:9600;';

  var pop = document.createElement('div');
  pop.style.cssText = 'position:absolute;z-index:9601;background:var(--c-panel,#252526);'
    + 'border:1px solid var(--c-sel,#4a7dbd);border-radius:6px;box-shadow:0 8px 24px rgba(0,0,0,.45);'
    + 'padding:8px;display:flex;flex-direction:column;gap:6px;max-height:320px;';
  pop.style.minWidth = '260px';

  var search = document.createElement('input');
  search.type = 'text'; search.placeholder = '搜索物品 id…'; search.value = current || '';
  search.style.cssText = 'width:100%;box-sizing:border-box;';

  var list = document.createElement('div');
  list.style.cssText = 'overflow-y:auto;flex:1;';

  function renderList(){
    var q = (search.value || '').trim().toLowerCase();
    list.innerHTML = '';
    var shown = 0;
    for(var i = 0; i < items.length && shown < 80; i++){
      var id = items[i];
      if(q && id.toLowerCase().indexOf(q) < 0) continue;
      shown++;
      var opt = document.createElement('div');
      opt.className = 'dd-opt' + (id === current ? ' sel' : '');
      opt.style.padding = '3px 8px'; opt.style.cursor = 'pointer';
      var s1 = document.createElement('span'); s1.textContent = id;
      var s2 = document.createElement('span'); s2.className = 'dd-tick'; s2.textContent = '\u2713';
      opt.appendChild(s1); opt.appendChild(s2);
      opt.onclick = function(){
        close();
        onPick(this.firstChild.textContent);
      };
      list.appendChild(opt);
    }
    if(!shown){
      var empty = document.createElement('div');
      empty.style.cssText = 'padding:6px 8px;opacity:.6;';
      empty.textContent = '没有匹配的物品';
      list.appendChild(empty);
    }
  }

  function close(){
    if(mask.parentNode) mask.parentNode.removeChild(mask);
    document.removeEventListener('keydown', onKey, true);
  }

  function onKey(e){
    if(e.key === 'Escape'){ e.stopPropagation(); close(); }
  }

  search.oninput = renderList;
  mask.onclick = close;
  pop.onclick = function(e){ e.stopPropagation(); };

  pop.appendChild(search); pop.appendChild(list);
  mask.appendChild(pop);
  document.body.appendChild(mask);

  var r = anchor.getBoundingClientRect();
  var pw = Math.max(260, r.width);
  pop.style.width = pw + 'px';
  var left = Math.min(r.left, window.innerWidth - pw - 8);
  var top = r.bottom + 4;
  pop.style.left = Math.max(4, left) + 'px';
  /* 上方放不下就往下，下方放不下就整体上移夹进视口 */
  if(top + 320 > window.innerHeight) top = Math.max(4, r.top - 320 - 4);
  pop.style.top = top + 'px';

  renderList();
  search.focus();
  document.addEventListener('keydown', onKey, true);
}

function aeRenderPotion(right, pc, ae){
  function field(labelText, inputEl){
    var f = document.createElement('div'); f.className = 'ae-field';
    var l = document.createElement('label'); l.textContent = labelText; f.appendChild(l);
    if(inputEl) f.appendChild(inputEl);
    return f;
  }
  function numInput(val, min, step){
    var i = document.createElement('input'); i.type = 'number';
    if(min != null) i.min = String(min);
    if(step != null) i.step = String(step);
    i.value = (val == null ? 0 : val);
    return i;
  }
  function toggleInline(labelText, checked, onchange){
    var w = document.createElement('label'); w.className = 'modal-check';
    var cb = document.createElement('input'); cb.type = 'checkbox'; cb.checked = !!checked;
    cb.onchange = function(){ onchange(this.checked); };
    var sp = document.createElement('span'); sp.textContent = labelText;
    w.appendChild(cb); w.appendChild(sp); return w;
  }

  var hint = document.createElement('div'); hint.className = 'ae-hint';
  hint.textContent = S('ae.potHint');
  right.appendChild(hint);

  var seg = document.createElement('div'); seg.className = 'modal-seg';
  [['minecraft:speed', S('ae.pot.speed')], ['minecraft:jump_boost', S('ae.pot.jump')], ['minecraft:strength', S('ae.pot.strength')], ['minecraft:invisibility', S('ae.pot.invis')], ['minecraft:fire_resistance', S('ae.pot.fire')]].forEach(function(p){
    var b = document.createElement('button'); b.type = 'button'; b.textContent = p[1];
    b.classList.toggle('on', pc.type === p[0]);
    b.onclick = function(){ send('aeSetPotionType', { pi: pc.index, value: p[0] }); };
    seg.appendChild(b);
  });
  right.appendChild(field(S('ae.f.type'), null)); right.lastChild.appendChild(seg);

  var nameIn = document.createElement('input'); nameIn.type = 'text';
  nameIn.placeholder = S('ae.pot.namePh'); nameIn.value = pc.name || '';
  nameIn.onchange = function(){ send('aeSetPotionName', { pi: pc.index, value: this.value.trim() }); };
  right.appendChild(field(S('ae.pot.name'), nameIn));

  var effIn = document.createElement('input'); effIn.type = 'text';
  effIn.placeholder = S('ae.pot.effectPh'); effIn.value = pc.effect || '';
  effIn.onchange = function(){ send('aeSetPotionEffect', { pi: pc.index, value: this.value.trim() }); };
  right.appendChild(field(S('ae.pot.effect'), effIn));

  var dur = ae.timelineMax || 0;
  var tkIn = tickInput(pc.tick, dur);
  tkIn.onchange = function(){ var v = parseInt(this.value) || 0; if(dur && v > dur) v = dur; this.value = v; send('aeSetPotionTick', { pi: pc.index, value: v }); };
  right.appendChild(field(S('ae.f.tick'), tkIn));

  var duIn = numInput(pc.duration, 1, null);
  duIn.onchange = function(){ send('aeSetPotionDuration', { pi: pc.index, value: parseInt(this.value) || 1 }); };
  right.appendChild(field(S('ae.f.duration'), duIn));

  right.appendChild(toggleInline(S('ae.f.enabled'), pc.enabled, function(v){ send('aeTogglePotionEnabled', { pi: pc.index, value: v }); }));

  var del = document.createElement('button'); del.className = 'btn'; del.textContent = S('ae.f.deletePotion'); del.style.marginTop = '6px';
  del.onclick = function(){ send('aeDeletePotion', { pi: pc.index }); };
  right.appendChild(del);
}

function aeRenderChannel(right, ch, ae){
  var h = document.createElement('div'); h.className = 'ae-hint';
  h.textContent = S('ae.channelHead') + ch.id + S('ae.framesPrefix') + (ch.keyframes ? ch.keyframes.length : 0) + S('ae.frames') + S('ae.framesClose');
  right.appendChild(h);
  var row = document.createElement('div'); row.className = 'ae-row';
  row.appendChild(label(S('ae.frame')));
  var dur = ae.timelineMax || 0;
  var tick = tickInput(0, dur); tick.style.width = '90px';
  row.appendChild(tick);
  row.appendChild(label(S('ae.value')));
  var val = document.createElement('input'); val.type = 'number'; val.step = '0.1'; val.value = '0'; val.style.width = '100px';
  row.appendChild(val);
  var add = document.createElement('button'); add.className = 'kf-add'; add.textContent = S('ae.addKeyframe');
  add.onclick = function(){ var v = parseInt(tick.value) || 0; if(dur && v > dur) v = dur; send('aeAddKeyframe', { channel: ch.id, tick: v, value: parseFloat(val.value) || 0 }); };
  row.appendChild(add);
  var punch = document.createElement('button'); punch.className = 'kf-add'; punch.textContent = S('ae.punchKeyframe');
  punch.title = S('ae.punchKeyframeTitle');
  punch.onclick = function(){ var s = window.bbsState || {}; send('aeAddKeyframe', { channel: ch.id, tick: (s.cursor || 0), value: parseFloat(val.value) || 0 }); };
  row.appendChild(punch);
  right.appendChild(row);

  right.appendChild(document.createElement('hr'));
  var list = document.createElement('div');
  (ch.keyframes || []).forEach(function(k){
    var kr = document.createElement('div'); kr.className = 'ae-param';
    var lbl = document.createElement('span'); lbl.className = 'lbl'; lbl.style.flex = '1';
    lbl.textContent = S('ae.frame') + ' ' + k.tick + ' = ' + k.value;
    var vinp = document.createElement('input'); vinp.type = 'number'; vinp.step = '0.1'; vinp.value = k.value; vinp.style.width = '100px';
    vinp.onchange = function(){ send('aeSetKeyframeValue', { channel: ch.id, index: k.index, value: parseFloat(this.value) || 0 }); };
    var del = document.createElement('button'); del.className = 'btn'; del.textContent = S('ctx.delete'); del.style.padding = '4px 10px';
    del.onclick = function(){ send('aeDelKeyframe', { channel: ch.id, index: k.index }); };
    kr.appendChild(lbl); kr.appendChild(vinp); kr.appendChild(del);
    kr.onclick = function(){ window.selKf = { channel: ch.id, index: k.index }; document.querySelectorAll('.ae-param.kf-sel').forEach(function(x){ x.classList.remove('kf-sel'); }); kr.classList.add('kf-sel'); };
    list.appendChild(kr);
  });
  if(!(ch.keyframes && ch.keyframes.length)){
    var e = document.createElement('div'); e.className = 'ae-hint'; e.textContent = S('ae.noKeyframes');
    list.appendChild(e);
  }
  right.appendChild(list);
}

/* Multi-track timeline (lingfeng): an action lane + a material lane sharing one
 * ruler. Percentage-based positioning so it scales with the container and works
 * before the first layout pass (no reliance on clientWidth). */
function renderAeTracks(ae, tl){
  tl.innerHTML = '';
  var max = ae.timelineMax || 600;

  /* 通用刻度：按总时长选一个"整"步长（1/2/5 × 10^n），保证 4~10 个刻度；
     所有轨道共用同一把尺，拖动落位与刻度显示不会错位。 */
  var ruler = document.createElement('div'); ruler.className = 'ae-ruler';
  var niceStep = function(span){
    var raw = span / 6, mag = Math.pow(10, Math.floor(Math.log10(Math.max(1, raw))));
    var n = raw / mag;
    return (n <= 1 ? 1 : n <= 2 ? 2 : n <= 5 ? 5 : 10) * mag;
  };
  var step = Math.max(1, Math.round(niceStep(max)));
  for(var tk = 0; tk <= max; tk += step){
    var t = document.createElement('div'); t.className = 'ae-ruler-tick'; t.style.left = (tk / max * 100) + '%';
    t.textContent = tk + 'f'; ruler.appendChild(t);
    if(tk > 0){
      var grid = document.createElement('div'); grid.className = 'ae-grid-line';
      grid.style.left = (tk / max * 100) + '%'; ruler.appendChild(grid);
    }
  }
  tl.appendChild(ruler);

  /* ---- Action lane ---- */
  if (ae.showAction !== false) {
  var al = document.createElement('div'); al.className = 'ae-lane';
  var ah = document.createElement('div'); ah.className = 'ae-lane-head'; ah.setAttribute('data-kind','action'); ah.textContent = S('ae.laneAction');
  al.appendChild(ah);
  var ab = document.createElement('div'); ab.className = 'ae-lane-body';
  ab.ondragover = function(e){ if(e.dataTransfer.types.indexOf('text/plain') >= 0) e.preventDefault(); };
  ab.ondrop = function(e){
    e.preventDefault();
    var raw = e.dataTransfer.getData('text/plain');
    if(!raw) return;
      if(raw.indexOf('group:') === 0){
      var gid = raw.substring(6);
      var rect = ab.getBoundingClientRect();
      var tick = Math.max(0, Math.round(((e.clientX - rect.left) / Math.max(1, rect.width)) * max));
      send('addActionGroup', { id: gid, tick: tick });
      var g = ((window.bbsState && window.bbsState.actionEditor && window.bbsState.actionEditor.actionGroups) || []).filter(function(x){ return x.id === gid; })[0];
      var running = !!(window.bbsState && window.bbsState.running);
      toast(S('toast.addedGroup') + tick);
      return;
    }
    if(raw.indexOf('act:') !== 0) return;
    var ai = parseInt(raw.substring(4));
    if(isNaN(ai)) return;
    var rect = ab.getBoundingClientRect();
    var tick = Math.max(0, Math.round(((e.clientX - rect.left) / Math.max(1, rect.width)) * max));
    send('aeSetTick', { ai: ai, value: tick });
    toast(S('toast.setStartAction') + ai + S('toast.atTick') + tick);
  };
  (ae.actions || []).forEach(function(a){ ab.appendChild(aeActionBlock(a, ae, max)); });
  if(ae.selectedChannel && ae.channels){
    for(var i = 0; i < ae.channels.length; i++){
      if(ae.channels[i].id === ae.selectedChannel){
        (ae.channels[i].keyframes || []).forEach(function(k){
          var dot = document.createElement('div'); dot.className = 'ae-kf';
          dot.style.left = ((k.tick / max) * 100) + '%';
          ab.appendChild(dot);
        });
        break;
      }
    }
  }
  al.appendChild(ab); tl.appendChild(al);

  /* 展开的动作组：在动作轨道下方插入它的"子时间轴"，
     子动作的 tick 相对组起点，用组的 duration 归一化。 */
  (ae.actions || []).forEach(function(a){
    if (a.kind !== 'group' || !a.subs || !a.subs.length) return;
    if (!(window.__aeSubOpen && window.__aeSubOpen[a.index])) return;

    var subMax = Math.max(1, a.duration || max);
    var sl = document.createElement('div'); sl.className = 'ae-lane ae-sub-lane';
    var sh = document.createElement('div'); sh.className = 'ae-lane-head'; sh.setAttribute('data-kind','sub');
    sh.textContent = '▾ 子时间轴';
    var ab = parseBindSpec(a.bindSpec);
    var ascope = (ab.mode === 'all') ? '全部角色' : ((ab.mode === 'whitelist' ? '限 ' : '除 ') + ab.actors.length + ' 个角色');
    sh.title = a.title + '　适用: ' + ascope + (a.author ? ('　作者: ' + a.author) : '');
    sl.appendChild(sh);

    var sb = document.createElement('div'); sb.className = 'ae-lane-body';
    a.subs.forEach(function(sub){
      var b = document.createElement('div');
      b.className = 'ae-block sub';
      b.style.left = ((sub.tick / subMax) * 100) + '%';
      b.style.width = (Math.max(4, (sub.duration / subMax) * 100)) + '%';
      b.title = sub.title + '  [' + sub.tick + '→' + (sub.tick + sub.duration) + ']';
      b.textContent = sub.title;
      sb.appendChild(b);
    });
    sl.appendChild(sb); tl.appendChild(sl);
  });
  }

  /* ---- Material lane ---- */
  if (ae.showMaterial !== false) {
  var ml = document.createElement('div'); ml.className = 'ae-lane';
  var mh = document.createElement('div'); mh.className = 'ae-lane-head'; mh.setAttribute('data-kind','material');
  var mhTxt = document.createElement('span'); mhTxt.textContent = S('ae.laneMaterial'); mh.appendChild(mhTxt);
  var addBtn = document.createElement('button'); addBtn.className = 'kf-add'; addBtn.type = 'button'; addBtn.textContent = S('ae.addMaterial');
  addBtn.onclick = function(e){ e.stopPropagation(); openAeMaterialMenu(e); };
  mh.appendChild(addBtn);
  ml.appendChild(mh);
  var mb = document.createElement('div'); mb.className = 'ae-lane-body';
  mb.ondragover = function(e){ if(e.dataTransfer.types.indexOf('text/plain') >= 0) e.preventDefault(); };
  mb.ondrop = function(e){
    e.preventDefault();
    var raw = e.dataTransfer.getData('text/plain');
    if(!raw || raw.indexOf('mat:') !== 0) return;
    var mi = parseInt(raw.substring(4));
    if(isNaN(mi)) return;
    var rect = mb.getBoundingClientRect();
    var tick = Math.max(0, Math.round(((e.clientX - rect.left) / Math.max(1, rect.width)) * max));
    send('aeSetMaterialTick', { mi: mi, value: tick });
    toast(S('toast.setStartMaterial') + mi + S('toast.atTick') + tick);
  };
  (ae.materials || []).forEach(function(mc){ mb.appendChild(aeMaterialBlock(mc, ae, max)); });
  ml.appendChild(mb); tl.appendChild(ml);
  }

  /* ---- Potion lane (sketch: 药水效果时间轴, 紫) ---- */
  if (ae.characterType === 'action' && ae.showPotion !== false) {
  var pl = document.createElement('div'); pl.className = 'ae-lane';
  var ph = document.createElement('div'); ph.className = 'ae-lane-head'; ph.setAttribute('data-kind','potion');
  var phTxt = document.createElement('span'); phTxt.textContent = '药水效果'; ph.appendChild(phTxt);
  var pAdd = document.createElement('button'); pAdd.className = 'kf-add'; pAdd.type = 'button'; pAdd.textContent = S('ae.addMaterial');
  pAdd.onclick = function(e){ e.stopPropagation(); openAePotionMenu(e); };
  ph.appendChild(pAdd);
  pl.appendChild(ph);
  var pb = document.createElement('div'); pb.className = 'ae-lane-body';
  pb.ondragover = function(e){ if(e.dataTransfer.types.indexOf('text/plain') >= 0) e.preventDefault(); };
  pb.ondrop = function(e){
    e.preventDefault();
    var raw = e.dataTransfer.getData('text/plain');
    if(!raw || raw.indexOf('pot:') !== 0) return;
    var pi = parseInt(raw.substring(4));
    if(isNaN(pi)) return;
    var rect = pb.getBoundingClientRect();
    var tick = Math.max(0, Math.round(((e.clientX - rect.left) / Math.max(1, rect.width)) * max));
    send('aeSetPotionTick', { pi: pi, value: tick });
    toast(S('toast.setStartMaterial') + pi + S('toast.atTick') + tick);
  };
  (ae.potions || []).forEach(function(pc){ pb.appendChild(aePotionBlock(pc, ae, max)); });
  pl.appendChild(pb); tl.appendChild(pl);
  }

  /* ---- Camera material lane (film-level, global) ---- */
  if (window.__camMat === undefined) window.__camMat = -1;
  var camMats = (window.bbsState && window.bbsState.cameraMaterials) || [];
  var cml = document.createElement('div'); cml.className = 'ae-lane cam-mat-lane';
  var cmh = document.createElement('div'); cmh.className = 'ae-lane-head'; cmh.setAttribute('data-kind','cam-material');
  var cmhTxt = document.createElement('span'); cmhTxt.textContent = '相机材质（全局）'; cmh.appendChild(cmhTxt);
  var cmAdd = document.createElement('button'); cmAdd.className = 'kf-add'; cmAdd.type = 'button'; cmAdd.textContent = '+ 添加';
  cmAdd.onclick = function(e){ e.stopPropagation(); send('camAddMaterial', { type: 'model' }); };
  cmh.appendChild(cmAdd);
  cml.appendChild(cmh);
  var cmb = document.createElement('div'); cmb.className = 'ae-lane-body';
  camMats.forEach(function(mc){ cmb.appendChild(camMaterialBlock(mc, max)); });
  cml.appendChild(cmb); tl.appendChild(cml);

  if (window.__camMat >= 0 && camMats[window.__camMat]) {
    var cme = document.createElement('div'); cme.className = 'ae-cam-mat-editor';
    cme.appendChild(camMaterialEditor(camMats[window.__camMat]));
    tl.appendChild(cme);
  }
}

function aeActionBlock(a, ae, max){
  var blk = document.createElement('div');
  var isGroup = (a.kind === 'group' && a.subs && a.subs.length);
  blk.className = 'ae-block' + (a.index === ae.selectedIndex ? ' sel' : '') + (isGroup ? ' has-subs' : '');
  blk.style.left = ((a.tick / max) * 100) + '%';
  blk.style.width = (Math.max(4, (a.duration / max) * 100)) + '%';
  blk.title = a.title + '  [' + a.tick + '→' + (a.tick + a.duration) + ']'
    + (isGroup ? '  子动作 ' + a.subs.length + ' 个（点右上角 ▾ 展开子时间轴）' : '');
  blk.textContent = a.title;
  blk.draggable = true;
  blk.onclick = function(e){ e.stopPropagation(); send('aeSelectAction', { ai: a.index }); };
  blk.addEventListener('dragstart', function(e){ e.dataTransfer.setData('text/plain', 'act:' + a.index); e.dataTransfer.effectAllowed = 'copy'; });

  if (isGroup)
  {
    var tri = document.createElement('span');
    var open = !!(window.__aeSubOpen && window.__aeSubOpen[a.index]);
    tri.className = 'ae-tri';
    tri.textContent = open ? '▾' : '▸';
    tri.title = '展开/收起子时间轴';
    tri.onclick = function(e){
      e.stopPropagation();
      window.__aeSubOpen = window.__aeSubOpen || {};
      window.__aeSubOpen[a.index] = !window.__aeSubOpen[a.index];
      renderAeTimeline(ae);
      renderAeTimelineDock(ae);
    };
    blk.appendChild(tri);
  }

  return blk;
}

function aeMaterialBlock(mc, ae, max){
  var typeCls = (mc.type === 'skin') ? 'skin' : ((mc.type === 'equip') ? 'equip' : 'model');
  var blk = document.createElement('div');
  blk.className = 'ae-mat ' + typeCls + (mc.index === ae.selectedMaterial ? ' sel' : '');
  blk.style.left = ((mc.tick / max) * 100) + '%';
  blk.style.width = (Math.max(3, (mc.duration / max) * 100)) + '%';
  blk.style.opacity = mc.enabled ? '1' : '0.45';
  var label = (typeCls === 'skin' ? S('ae.mat.skin') : (typeCls === 'equip' ? S('ae.mat.equip') : S('ae.mat.model'))) + '：' + (mc.target || mc.item || '');
  blk.title = label + '  [' + mc.tick + '→' + (mc.tick + mc.duration) + ']' + (mc.enabled ? '' : S('ae.disabled'));
  blk.textContent = label;
  blk.onclick = function(e){ e.stopPropagation(); send('aeSelectMaterial', { mi: mc.index }); };
  blk.draggable = true;
  blk.addEventListener('dragstart', function(e){ e.dataTransfer.setData('text/plain', 'mat:' + mc.index); e.dataTransfer.effectAllowed = 'move'; });
  var len = document.createElement('div'); len.className = 'len';
  len.onmousedown = function(e){ e.stopPropagation(); startMatResize(e, blk, mc, max); };
  blk.appendChild(len);
  return blk;
}

function camMaterialBlock(mc, max){
  var typeCls = (mc.type === 'skin') ? 'skin' : ((mc.type === 'equip') ? 'equip' : 'model');
  var blk = document.createElement('div');
  blk.className = 'ae-mat ' + typeCls + (mc.mi === window.__camMat ? ' sel' : '');
  blk.style.left = ((mc.tick / max) * 100) + '%';
  blk.style.width = (Math.max(3, (mc.duration / max) * 100)) + '%';
  blk.style.opacity = mc.enabled ? '1' : '0.45';
  var label = (typeCls === 'skin' ? '皮肤' : (typeCls === 'equip' ? '装备' : '模型')) + '：' + (mc.target || mc.item || '');
  blk.title = label + '  [' + mc.tick + '→' + (mc.tick + mc.duration) + ']' + (mc.enabled ? '' : '（禁用）');
  blk.textContent = label;
  blk.onclick = function(e){ e.stopPropagation(); window.__camMat = mc.mi; renderActionEditor(window.bbsState); };
  return blk;
}

function camMaterialEditor(mc){
  var wrap = document.createElement('div');
  function row(label, el){ var r = document.createElement('div'); r.className = 'ae-field'; var l = document.createElement('label'); l.textContent = label; r.appendChild(l); r.appendChild(el); return r; }
  var typeSel = document.createElement('select');
  [['model','模型'],['skin','皮肤'],['equip','装备']].forEach(function(o){ var op = document.createElement('option'); op.value = o[0]; op.textContent = o[1]; if (o[0] === mc.type) op.selected = true; typeSel.appendChild(op); });
  typeSel.onchange = function(){ send('camSetMaterialType', { mi: mc.mi, value: this.value }); };
  wrap.appendChild(row('类型', typeSel));
  var target = document.createElement('input'); target.type = 'text'; target.value = mc.target || ''; target.onchange = function(){ send('camSetMaterialTarget', { mi: mc.mi, value: this.value }); };
  wrap.appendChild(row('目标(id)', target));
  if (mc.type === 'equip') {
    var slot = document.createElement('input'); slot.type = 'text'; slot.value = mc.slot || ''; slot.onchange = function(){ send('camSetMaterialSlot', { mi: mc.mi, value: this.value }); };
    wrap.appendChild(row('槽位', slot));
  } else {
    var item = document.createElement('input'); item.type = 'text'; item.value = mc.item || ''; item.onchange = function(){ send('camSetMaterialItem', { mi: mc.mi, value: this.value }); };
    wrap.appendChild(row('模型/皮肤', item));
  }
  var tick = document.createElement('input'); tick.type = 'number'; tick.value = mc.tick; tick.onchange = function(){ send('camSetMaterialTick', { mi: mc.mi, value: parseInt(this.value) || 0 }); };
  wrap.appendChild(row('起始tick', tick));
  var dur = document.createElement('input'); dur.type = 'number'; dur.value = mc.duration; dur.onchange = function(){ send('camSetMaterialDuration', { mi: mc.mi, value: parseInt(this.value) || 0 }); };
  wrap.appendChild(row('时长tick', dur));
  var en = document.createElement('input'); en.type = 'checkbox'; en.checked = !!mc.enabled; en.onchange = function(){ send('camToggleMaterialEnabled', { mi: mc.mi }); };
  wrap.appendChild(row('启用', en));
  var expr = document.createElement('input'); expr.type = 'text'; expr.value = mc.expression || ''; expr.placeholder = '模型表情名（留空=不切换）'; expr.onchange = function(){ send('camSetMaterialExpression', { mi: mc.mi, value: this.value.trim() }); };
  wrap.appendChild(row('切换表情', expr));
  var del = document.createElement('button'); del.className = 'kf-del'; del.type = 'button'; del.textContent = '删除';
  del.onclick = function(e){ e.stopPropagation(); window.__camMat = -1; send('camDeleteMaterial', { mi: mc.mi }); };
  wrap.appendChild(del);
  var close = document.createElement('button'); close.className = 'kf-del'; close.type = 'button'; close.textContent = '关闭';
  close.onclick = function(e){ e.stopPropagation(); window.__camMat = -1; renderActionEditor(window.bbsState); };
  wrap.appendChild(close);
  return wrap;
}

function aePotionBlock(pc, ae, max){
  var blk = document.createElement('div');
  blk.className = 'ae-mat potion' + (pc.index === ae.selectedPotion ? ' sel' : '');
  blk.style.left = ((pc.tick / max) * 100) + '%';
  blk.style.width = (Math.max(3, (pc.duration / max) * 100)) + '%';
  blk.style.opacity = pc.enabled ? '1' : '0.45';
  var label = (pc.name || '药水') + '：' + (pc.effect || '');
  blk.title = label + '  [' + pc.tick + '→' + (pc.tick + pc.duration) + ']' + (pc.enabled ? '' : S('ae.disabled'));
  blk.textContent = label;
  blk.onclick = function(e){ e.stopPropagation(); send('aeSelectPotion', { pi: pc.index }); };
  blk.draggable = true;
  blk.addEventListener('dragstart', function(e){ e.dataTransfer.setData('text/plain', 'pot:' + pc.index); e.dataTransfer.effectAllowed = 'move'; });
  var len = document.createElement('div'); len.className = 'len';
  len.onmousedown = function(e){ e.stopPropagation(); startMatResize(e, blk, pc, max, 'pot'); };
  blk.appendChild(len);
  return blk;
}

function openAePotionMenu(e){
  var items = [
    [S('ae.pot.speed'), 'minecraft:speed', S('ae.pot.speed')],
    [S('ae.pot.jump'), 'minecraft:jump_boost', S('ae.pot.jump')],
    [S('ae.pot.strength'), 'minecraft:strength', S('ae.pot.strength')],
    [S('ae.pot.invis'), 'minecraft:invisibility', S('ae.pot.invis')],
    [S('ae.pot.fire'), 'minecraft:fire_resistance', S('ae.pot.fire')]
  ];
  var popup = document.createElement('div'); popup.className = 'context-menu'; popup.style.display = 'block';
  var x = (e && e.clientX) ? e.clientX : 330, y = (e && e.clientY) ? e.clientY : 120;
  popup.style.left = x + 'px'; popup.style.top = y + 'px';
  items.forEach(function(p){
    var it = document.createElement('div'); it.className = 'ctx-main-item'; it.textContent = p[0];
    it.onclick = function(ev){ ev.stopPropagation(); popup.remove(); send('aeAddPotion', { effect: p[1], name: p[0] }); };
    popup.appendChild(it);
  });
  document.body.appendChild(popup);
  setTimeout(function(){ document.addEventListener('click', function h(){ if(document.body.contains(popup)) popup.remove(); document.removeEventListener('click', h); }); }, 0);
}

function startMatResize(e, blk, mc, max, kind){
  e.preventDefault();
  blk.draggable = false;
  var mb = blk.parentElement;
  var rect = mb.getBoundingClientRect();
  var startX = e.clientX;
  var startDur = mc.duration;
  function mv(ev){
    var dx = ev.clientX - startX;
    var nd = Math.max(1, startDur + Math.round((dx / Math.max(1, rect.width)) * max));
    blk.style.width = (Math.max(3, (nd / max) * 100)) + '%';
  }
  function up(ev){
    var dx = ev.clientX - startX;
    var nd = Math.max(1, startDur + Math.round((dx / Math.max(1, rect.width)) * max));
    document.removeEventListener('mousemove', mv);
    document.removeEventListener('mouseup', up);
    blk.draggable = true;
    if (kind === 'pot') send('aeSetPotionDuration', { pi: mc.index, value: nd });
    else send('aeSetMaterialDuration', { mi: mc.index, value: nd });
  }
  document.addEventListener('mousemove', mv);
  document.addEventListener('mouseup', up);
}

function openAeMaterialMenu(e){
  var items = [[S('ae.mat.model'), 'model'], [S('ae.mat.skin'), 'skin'], [S('ae.mat.equip'), 'equip']];
  var popup = document.createElement('div'); popup.className = 'context-menu'; popup.style.display = 'block';
  var x = (e && e.clientX) ? e.clientX : 330, y = (e && e.clientY) ? e.clientY : 120;
  popup.style.left = x + 'px'; popup.style.top = y + 'px';
  items.forEach(function(p){
    var it = document.createElement('div'); it.className = 'ctx-main-item'; it.textContent = p[0];
    it.onclick = function(ev){ ev.stopPropagation(); popup.remove(); send('aeAddMaterial', { type: p[1] }); };
    popup.appendChild(it);
  });
  document.body.appendChild(popup);
  setTimeout(function(){ document.addEventListener('click', function h(){ if(document.body.contains(popup)) popup.remove(); document.removeEventListener('click', h); }); }, 0);
}

function renderAeTimeline(ae){ renderAeTracks(ae, document.getElementById('aeTimeline')); }

/* B4: 素材详情面板（聚焦角色时显示，复用 actionEditor 状态） */
function seqNameById(s, id){
  var arr = s.sequences || [];
  for(var i = 0; i < arr.length; i++){ if(arr[i].id === id) return arr[i].name; }
  return id;
}

function renderAssetDetail(s){
  var box = document.getElementById('assetDetail');
  var show = !!(s.focusedCharacter && s.actionEditor);
  if(!show){
    box.style.display = 'none'; box.innerHTML = '';
    if(assetDetailActive){
      assetDetailActive = false;
      var restore = preFocusLeftW != null ? preFocusLeftW : '200px';
      preFocusLeftW = null;
      rootStyle.setProperty('--left-w', restore);
      pushMetrics();
    }
    return;
  }
  if(!assetDetailActive){
    assetDetailActive = true;
    var cur = parseFloat(getComputedStyle(document.documentElement).getPropertyValue('--left-w')) || 200;
    preFocusLeftW = cur + 'px';
      rootStyle.setProperty('--left-w', '250px');
    assetBox.classList.remove('collapsed');
    pushMetrics();
  }

  var fc = s.focusedCharacter;
  var ae = s.actionEditor;
  box.style.display = 'block';
  box.innerHTML = '';

  var head = document.createElement('div'); head.className = 'ad-head';
  var av = document.createElement('div'); av.className = 'ad-avatar'; av.textContent = (fc.label || '?').slice(0, 1);
  head.appendChild(av);
  var info = document.createElement('div'); info.className = 'ad-info';
  var nm = document.createElement('input'); nm.type = 'text'; nm.className = 'ad-name'; nm.value = fc.label;
  nm.onchange = function(){ send('aeSetCharName', { value: this.value }); };
  info.appendChild(nm);
  var type = document.createElement('div'); type.className = 'ad-type';
  type.textContent = (fc.characterType === 'playback' ? S('ctx.playbackChar') : (fc.characterType === 'action' ? S('ctx.actionChar') : S('ctx.keyframeChar')));
  info.appendChild(type);
  head.appendChild(info);
  var close = document.createElement('div'); close.className = 'ad-close'; close.textContent = '×'; close.title = S('ae.closeDetail');
  close.onclick = function(){ send('focusCharacter', { id: '' }); };
  head.appendChild(close);
  box.appendChild(head);

  var tog = document.createElement('div'); tog.className = 'ad-toggles';
  tog.appendChild(adToggle(S('ae.f.enabled'), fc.enabled, function(){ send('aeToggleCharEnabled'); }));
  tog.appendChild(adToggle(S('ae.mask'), fc.masked, function(){ send('setCharacterMasked', { index: fc.index, masked: !fc.masked }); }));
  tog.appendChild(adToggle(S('ae.firstPerson'), fc.fp, function(){ send('aeToggleCharFp'); }));
  tog.appendChild(adToggle(S('ae.shadow'), fc.shadow, function(){ send('aeToggleCharShadow'); }));
  box.appendChild(tog);

  var big = document.createElement('button'); big.className = 'kf-add'; big.style.marginTop = '8px'; big.textContent = S('ae.editBig');
  big.onclick = function(){ send('openActionEditor', { index: fc.index }); };
  box.appendChild(big);
}

function renderAeTimelineDock(ae){ renderAeTracks(ae, document.getElementById('aeDockTimeline')); }

/* 动作编辑器预览控制条：播放/停止/回到起点 + 时间轴拖拽 scrub。
 * 状态由 Java 端通过 window.__aePreview = {tick,duration,playing} 推送，updateAePlayhead
 * 负责把播放头定位到时间轴、刷新时间文本与按钮高亮。 */
function updateAePlayhead(){
  var ph = document.getElementById('aeDockPlayhead');
  var tracks = document.getElementById('aeDockTimeline');
  var time = document.getElementById('aePrevTime');
  var pv = window.__aePreview || { tick: 0, duration: 0, playing: false };
  if(!ph || !tracks) return;
  var dur = pv.duration || 0;
  var tick = pv.tick || 0;
  if(dur > 0 && tracks.offsetWidth > 0){
    var frac = Math.max(0, Math.min(1, tick / dur));
    ph.style.left = (tracks.offsetLeft + frac * tracks.offsetWidth) + 'px';
    ph.classList.add('show');
  } else {
    ph.classList.remove('show');
  }
  if(time) time.textContent = tick + ' / ' + dur;
  var playBtn = document.getElementById('aePrevPlay');
  if(playBtn) playBtn.classList.toggle('active', !!pv.playing);
}

function initAePreviewBar(){
  if(window.__aePreviewBarInited) return;
  window.__aePreviewBarInited = true;
  var play = document.getElementById('aePrevPlay');
  var stop = document.getElementById('aePrevStop');
  var toStart = document.getElementById('aePrevToStart');
  var tracks = document.getElementById('aeDockTimeline');
  if(play) play.onclick = function(){ send('aePreviewPlay'); };
  if(stop) stop.onclick = function(){ send('aePreviewStop'); };
  if(toStart) toStart.onclick = function(){ send('aePreviewToStart'); };
  var ruler = document.getElementById('aeDockRuler');
  if(ruler){
    function scrubFromEvent(e){
      var rect = ruler.getBoundingClientRect();
      var frac = Math.max(0, Math.min(1, (e.clientX - rect.left) / rect.width));
      var dur = (window.__aePreview && window.__aePreview.duration) || 0;
      if(dur > 0) send('aePreviewScrub', { tick: Math.round(frac * dur) });
    }
    ruler.addEventListener('click', scrubFromEvent);
    ruler.addEventListener('pointerdown', function(e){
      scrubFromEvent(e);
      function move(ev){ scrubFromEvent(ev); }
      function up(){ document.removeEventListener('pointermove', move); document.removeEventListener('pointerup', up); }
      document.addEventListener('pointermove', move);
      document.addEventListener('pointerup', up);
    });
    ruler.style.cursor = 'pointer';
  }
}
function renderAeDock(s){
  var dock = document.getElementById('aeDock');
  var show = !!(s.focusedCharacter && s.actionEditor);
  dock.style.display = show ? 'flex' : 'none';
  if(!show) return;
  var fc = s.focusedCharacter;
  var ae = s.actionEditor;
  renderAeLeft(document.getElementById('aeDockLeft'), ae);
  renderAeRight(document.getElementById('aeDockRight'), ae);
  renderAeTimelineDock(ae);
  var maxBtn = document.getElementById('aeDockMax');
  if(maxBtn) maxBtn.onclick = function(){ send('openActionEditor', { index: fc.index }); };
  initAePreviewBar();
  updateAePlayhead();
  reportAeViewport();
}

/* ===== 状态栏（专业软件标配：播放头 / 上下文 / 录制状态） ===== */
function renderStatusBar(s){
  var tick = document.getElementById('sbTick');
  var dur = document.getElementById('sbDur');
  var ctx = document.getElementById('sbCtx');
  if(tick) tick.textContent = (s.cursor != null ? s.cursor : 0);
  if(dur) dur.textContent = (s.duration != null ? s.duration : 0);
  var tc = document.getElementById('sbTc');
  if(tc){ var fps = (s.fps && s.fps > 0) ? s.fps : 30; tc.textContent = fmtTimecode((s.cursor != null ? s.cursor : 0), fps); }
  if(ctx){
    var recording = false;
    if(s.cameras && s.cameras.length){
      for(var i = 0; i < s.cameras.length; i++){ if(s.cameras[i] && s.cameras[i].recording){ recording = true; break; } }
    }
    if(recording){ ctx.textContent = '录制中 ●'; ctx.style.color = '#e0556a'; }
    else if(s.running){ ctx.textContent = '播放中'; ctx.style.color = 'var(--c-accent-d)'; }
    else { ctx.textContent = '就绪'; ctx.style.color = ''; }
  }
}

/* 编辑器内语言切换：把状态里的 languages 列表渲染成下拉，选中即发 setLanguage。
 * 选值由 Java 端 BBSSettings.language 的 postCallback 自动 reload + pushState，
 * 页面随 __onState 重渲染，无需本端额外刷新。 */
function renderLangSelect(s){
  var dd = document.getElementById('langDD');
  if(!dd || !s) return;
  var sig = s.lang + '|' + (s.languages ? s.languages.length : 0);
  if(dd._langSig === sig) return;
  dd._langSig = sig;
  /* CEF OSR 打不开 <select> 的原生弹出菜单（跟取色器/confirm 同类），
     所以这里是自定义下拉，跟素材箱的 .dd 同一套交互。 */
  var cur = s.lang, list = s.languages || [], label = cur;
  for(var i = 0; i < list.length; i++){ if(list[i].code === cur){ label = list[i].label; break; } }
  dd.innerHTML = '';
  var btn = document.createElement('button'); btn.type = 'button'; btn.className = 'dd-btn';
  var lbl = document.createElement('span'); lbl.className = 'dd-label'; lbl.textContent = label;
  var caret = document.createElement('span'); caret.className = 'dd-caret'; caret.textContent = '\u25be';
  btn.appendChild(lbl); btn.appendChild(caret);
  var pop = document.createElement('div'); pop.className = 'dd-pop';
  list.forEach(function(l){
    var o = document.createElement('div'); o.className = 'dd-opt' + (l.code === cur ? ' sel' : '');
    var s1 = document.createElement('span'); s1.textContent = l.label;
    var s2 = document.createElement('span'); s2.className = 'dd-tick'; s2.textContent = '\u2713';
    o.appendChild(s1); o.appendChild(s2);
    o.onclick = function(){
      pop.classList.remove('open'); dd.classList.remove('open');
      if(l.code !== cur){ send('setLanguage', { code: l.code }); }
    };
    pop.appendChild(o);
  });
  btn.onclick = function(e){
    e.stopPropagation();
    var open = pop.classList.toggle('open'); dd.classList.toggle('open', open);
    if(open){
      var dc = function(ev){ if(!dd.contains(ev.target)){ pop.classList.remove('open'); dd.classList.remove('open'); document.removeEventListener('click', dc); } };
      setTimeout(function(){ document.addEventListener('click', dc); }, 0);
    }
  };
  dd.appendChild(btn); dd.appendChild(pop);
}

/* ===== 新手引导（2026-09-22 重写）=====
   原版三个缺陷（都实际发生过）：
   ① startTour 在**显示之前**就把 __tourActive 置真并立刻回写「已看过」标记 →
      一旦 __showCoach 早退（coachCard/coachRing 取不到），什么都没显示却把机会耗掉，
      以后永久不再弹。现在：只有确实显示了某一步才回写。
   ② 目标元素不存在时才跳过，**尺寸为 0（藏在关闭的下拉里 / 被 display:none 祖先藏住）也会照常高亮**
      → 高亮一个空框。现在：不可见就跳到下一步。
   ③ 卡片只夹了左/上边界，矮窗口下会掉出屏幕 → 按钮点不到。现在两轴都夹进视口。
   另加 Esc 跳过 / Enter 下一步 兜底，卡片被任何东西挡住也能退出。
   层级：coach 全部低于 .modal-mask(9000)，绝不挡弹窗与右键菜单。 */
var __tourSteps = [
  { sel:'#assetBox', title:'素材资源库', text:'所有内容都从这里开始：场景、角色、相机、音频。右键空白处或分组即可新建、导入素材。' },
  { sel:'#mainViewport', title:'实时预览视口', text:'这里显示实时预览的 3D 画面。顶栏工具条可播放 / 截图 / 切换剪切蒙版；光照在下方时间轴的「光照」条里编辑（可打关键帧）。' },
  { sel:'.timeline-wrap', title:'时间轴（多轨道）', text:'非线性编辑核心区：把素材拖入轨道、拖动剪辑块、用播放头逐帧定位关键帧。' },
  { sel:'#btnPlay', title:'播放 / 暂停', text:'空格键即可播放 / 暂停预览。底部状态栏会实时显示播放头位置与当前状态。' }
];
var __tourIdx = 0;
var __tourActive = false;

/* 目标是否真的看得见：存在、有尺寸、且没有被 display:none 的祖先藏住 */
function __tourVisible(el){
  if(!el || !el.getBoundingClientRect) return false;
  if(el.offsetParent === null && getComputedStyle(el).position !== 'fixed') return false;
  var r = el.getBoundingClientRect();
  return r.width > 2 && r.height > 2;
}

function startTour(force){
  /* 只有真正的模态层开着时才推迟（右上角那张通知不算 —— 它已经不吃点击，
     卡片摆放也会主动躲开它）。手动点「帮助 → 新手引导」时 force=true，直接开。 */
  if(!force && document.querySelector('#tutModal.show, .modal-mask.show, .cmd-palette.show')){
    __tourWait = (__tourWait || 0) + 1;
    if(__tourWait <= 10){ setTimeout(startTour, 1000); }
    return;
  }
  __tourIdx = 0; __tourActive = true;
  /* 关键：显示成功才回写「已看过」。返回 false = 整轮都没有可展示的目标，机会不消耗。 */
  if(!__showCoach(0)){ __tourActive = false; return; }
  try{ localStorage.setItem('bbs_tour_seen', '1'); }catch(e){}
  try{ send('tourDone'); }catch(e){}
  try{ send('__tour', { phase:'start', active:true }); }catch(e){}
}

/* 排程兜底：原来引导只在 renderAll 里排程，而 renderAll 开头有 if(!s) return;
   ——只要 Java 状态到得晚、或某次推送丢了，引导就永远不出现（"被卡没了"）。
   这里补一条与状态无关的兜底，3.5 秒后仍没弹且没看过，就直接跑。 */
setTimeout(function(){
  var seen = false;
  try{ seen = localStorage.getItem('bbs_tour_seen') === '1'; }catch(e){}
  if(!seen && !__tourActive){ startTour(); }
}, 3500);

/* 压暗膜：4 块矩形拼出「目标亮、其余暗」（实现说明见 .coach-dim 的 CSS 注释） */
var __dimEls = null;
function __ensureDim(){
  if(__dimEls) return __dimEls;
  __dimEls = [];
  for(var i = 0; i < 4; i++){
    var d = document.createElement('div');
    d.className = 'coach-dim';
    document.body.appendChild(d);
    __dimEls.push(d);
  }
  return __dimEls;
}
/* r = 高亮目标的视口矩形；上下各一块，左右只覆盖目标那一段高度。
   这里【只算几何】不决定显隐 —— 显隐统一交给 __setTourLayers，避免"开了一半"的中间态。 */
function __placeDim(r){
  var ds = __ensureDim();
  var vw = window.innerWidth, vh = window.innerHeight;
  var box = [
    [0, 0, vw, r.top],
    [0, r.bottom, vw, vh - r.bottom],
    [0, r.top, r.left, r.height],
    [r.right, r.top, vw - r.right, r.height]
  ];
  for(var i = 0; i < 4; i++){
    var b = box[i];
    var w = Math.max(0, b[2]), h = Math.max(0, b[3]);
    ds[i].style.left = Math.max(0, b[0]) + 'px';
    ds[i].style.top = Math.max(0, b[1]) + 'px';
    ds[i].style.width = w + 'px';
    ds[i].style.height = h + 'px';
    ds[i].dataset.need = (w > 0 && h > 0) ? '1' : '0';
  }
}

/* 引导所有层的【唯一开关】：环 / 老 mask / 压暗膜 / 卡片 —— 要么一起显示，要么一起消失。
   以前每层各自设 display，中途一旦出错（或卡片被别的浮层压住走不到"下一步"），
   就会留下「标记已经写了、遮罩却还挂着」的半开状态。现在只有这一个入口。 */
function __setTourLayers(on){
  var card = document.getElementById('coachCard');
  var ring = document.getElementById('coachRing');
  var mask = document.getElementById('coachMask');
  if(ring) ring.style.display = on ? 'block' : 'none';
  if(mask) mask.style.display = on ? 'block' : 'none';
  if(card) card.style.display = on ? 'block' : 'none';
  if(__dimEls){
    for(var i = 0; i < __dimEls.length; i++){
      __dimEls[i].style.display = (on && __dimEls[i].dataset.need === '1') ? 'block' : 'none';
    }
  }
}

/* 返回值 = 是否真的显示了某一步 */
function __showCoach(i){
  var card = document.getElementById('coachCard');
  var ring = document.getElementById('coachRing');
  var mask = document.getElementById('coachMask');
  if(!card || !ring){ __tourActive = false; return false; }

  /* 从 i 起找第一个看得见的目标；一个都没有就结束整轮（不消耗机会） */
  var idx = i, el = null;
  while(idx >= 0 && idx < __tourSteps.length){
    var cand = document.querySelector(__tourSteps[idx].sel);
    if(__tourVisible(cand)){ el = cand; break; }
    idx++;
  }
  if(!el){ endTour(); return false; }

  __tourIdx = idx;
  var step = __tourSteps[idx];
  var r = el.getBoundingClientRect();

  /* 先只算几何，不显示任何层 —— 全部算完、卡片也测量完，最后一次性打开 */
  ring.style.left = (r.left - 4) + 'px';
  ring.style.top = (r.top - 4) + 'px';
  ring.style.width = (r.width + 8) + 'px';
  ring.style.height = (r.height + 8) + 'px';
  __placeDim(r);

  var title = document.getElementById('coachTitle');
  var text = document.getElementById('coachText');
  var stepEl = document.getElementById('coachStep');
  if(title) title.textContent = step.title;
  if(text) text.textContent = step.text;
  if(stepEl) stepEl.textContent = (idx + 1) + ' / ' + __tourSteps.length;

  card.style.display = 'block';
  var cw = card.offsetWidth || 320;
  var ch = card.offsetHeight || 130;
  var vw = window.innerWidth, vh = window.innerHeight, M = 8;

  /* 通知卡片挂在右上角（300 宽、可能一整列高）。引导卡片压在它下面就看不见了，
     所以有通知挂着时把右上角当禁区。 */
  var __blocked = function(l, t, w, h){
    if(typeof bbsDialogStack === 'undefined' || !bbsDialogStack.length) return false;
    var rw = Math.min(300, vw - 24);
    var rx = vw - 12 - rw;
    var ry = 12;
    var rh = Math.min(vh - 24, 220);
    return !(l + w <= rx || l >= rx + rw || t + h <= ry || t >= ry + rh);
  };

  /* 摆放候选：目标下方 → 上方 → 右侧 → 左侧。放不下、或被通知占着，就换下一个；
     都不行才允许压住目标（至少看得见）。
     素材箱这种「占满视口高」的目标上下都放不下，若直接贴视口，卡片正好落在素材箱
     上半部 —— 实测把那里的右键全吞掉（浏览器视口大所以看不出来）。 */
  var cands = [
    { l: r.left, t: r.bottom + 10 },
    { l: r.left, t: r.top - ch - 10 },
    { l: r.right + 10, t: r.top },
    { l: r.left - cw - 10, t: r.top }
  ];
  var top = r.top - ch - 10, left = r.left;

  for(var ci = 0; ci < cands.length; ci++){
    var c = cands[ci];
    if(c.l < M || c.t < M || c.l + cw > vw - M || c.t + ch > vh - M) continue;
    if(__blocked(c.l, c.t, cw, ch)) continue;
    top = c.t; left = c.l;
    break;
  }
  if(left + cw > vw - M) left = vw - cw - M;

  card.style.top = Math.max(M, Math.min(top, vh - ch - M)) + 'px';
  card.style.left = Math.max(M, Math.min(left, vw - cw - M)) + 'px';
  /* 几何全部算完，这时才一次性打开所有层 —— 中间任何一步出错都不会留下半开状态 */
  __setTourLayers(true);
  __armTourTimeout();
  return true;
}

/* 最后一道保险（不是主手段）：层的开合已经统一走 __setTourLayers，
   走完最后一步 / Esc / 页面被切走都会立刻收干净，正常路径根本用不到这里。 */
var __tourTimer = null;
function __armTourTimeout(){
  if(__tourTimer) clearTimeout(__tourTimer);
  __tourTimer = setTimeout(function(){ if(__tourActive) endTour(); }, 20000);
}

function endTour(){
  if(__tourTimer){ clearTimeout(__tourTimer); __tourTimer = null; }
  try{ send('__tour', { phase:'end', idx:__tourIdx }); }catch(e){}
  __tourActive = false;
  var card = document.getElementById('coachCard');
  var ring = document.getElementById('coachRing');
  var mask = document.getElementById('coachMask');
  __setTourLayers(false);
}
/* 页面被隐藏 / 切走时也收干净：绝不让遮罩跨会话残留 */
document.addEventListener('visibilitychange', function(){
  if(document.hidden && __tourActive) endTour();
});

function __coachNext(){
  if(__tourIdx >= __tourSteps.length - 1){ endTour(); return; }
  __showCoach(__tourIdx + 1);
}
function __coachPrev(){ __showCoach(Math.max(0, __tourIdx - 1)); }

/* 键盘兜底：卡片万一被挡住也能退出 / 推进（Enter 不与全局快捷键冲突） */
document.addEventListener('keydown', function(e){
  if(!__tourActive) return;
  if(e.key === 'Escape'){ e.preventDefault(); endTour(); return; }
  if(e.key === 'Enter'){ e.preventDefault(); __coachNext(); return; }
});

/* ===== 教程文档 / 快捷键（模态） ===== */
/* 这里只列真正接了键盘/鼠标处理器的操作。以前列过 F2 截图、K 打帧、S 吸附、
   句点解除伪装等，但键盘处理器里根本没有对应分支 —— 照着表按下去没反应，
   用户只会以为编辑器坏了。需要这些功能请走命令面板（Ctrl+K）或工具条按钮。 */
var __SHORTCUTS = [
  ['空格', '播放 / 暂停预览'],
  ['Ctrl + K', '打开命令面板（搜索并执行任意命令）'],
  ['Ctrl + S', '保存当前作品'],
  ['← / →', '播放头逐帧后退 / 前进'],
  ['Home / End', '跳到开头 / 结尾'],
  ['= / -', '时间轴放大 / 缩小'],
  ['M', '在播放头添加时间轴标记'],
  ['A', '把选中片段对齐到播放头'],
  ['Esc', '关掉当前弹窗；没有弹窗时退出编辑器'],
  ['右键素材库', '新建 / 导入素材'],
  ['Ctrl + K → 截图导出', '截图当前帧（原 F2 项未接线，已移除）'],
  ['Ctrl + K → 关键帧', '给选中目标打帧（原 K 项未接线，已移除）'],
  ['拖动素材 → 轨道', '放置剪辑块'],
  ['拖动剪辑块', '移动剪辑（同轨不许重叠，会自动夹到邻居之间）'],
  ['拖剪辑左右边缘', '裁剪起止（最小时长 1 帧）'],
  ['Shift + S', '在播放头拆分选中的剪辑'],
  ['画布内拖手柄', '直接拖：三轴箭头=移动该轴，三轴圆环=绕该轴旋转（无需切模式，抓哪个是哪个）'],
  ['画布内拖角色本体', '自由移动（XZ 平面）；按住 Shift 拖 = 升降（Y）'],  ['时间轴内滚轮', '缩放（以鼠标处那一帧为锚点）；Shift+滚轮 = 横向平移'],
  ['拖动播放头', '逐帧定位']
];

function openShortcuts(){
  var body = document.getElementById('tutBody');
  var title = document.getElementById('tutTitle');
  if(title) title.textContent = S('menu.helpShortcuts') || '快捷键一览';
  if(!body) return;
  var html = '<div class="tut-sec">快捷键一览</div>';
  for(var i = 0; i < __SHORTCUTS.length; i++){
    html += '<div style="display:flex;justify-content:space-between;gap:16px;padding:7px 0;border-bottom:1px dashed var(--c-border);font-size:13px;">'
      + '<span style="color:var(--c-text);font-weight:600;">' + __SHORTCUTS[i][0] + '</span>'
      + '<span style="color:var(--c-text-2);">' + __SHORTCUTS[i][1] + '</span></div>';
  }
  body.innerHTML = html;
  showTutModal();
}

function openTutorial(){
  var body = document.getElementById('tutBody');
  var title = document.getElementById('tutTitle');
  if(title) title.textContent = S('menu.helpDoc') || '教程文档';
  if(!body) return;
  body.innerHTML = TUTORIAL_HTML;
  showTutModal();
}

function showTutModal(){ showModalLayer(document.getElementById('tutModal')); }
function hideTutModal(){ var m = document.getElementById('tutModal'); if(m) m.classList.remove('show'); __syncPtrOwner(); }

var TUTORIAL_HTML = ''
  + '<div class="tut-sec">① 进入编辑器与工作区</div>'
  + '<div class="tut-item">编辑器是覆盖在原生 Dashboard 之上的全屏 HTML 界面（基于 MCEF / Chromium），通过 Java↔JS 桥接与游戏世界通信。四大区块：<b>顶栏菜单</b>、<b>左侧资源库</b>、<b>中央预览视口</b>、<b>底部时间轴</b>。</div>'
  + '<div class="tut-sec">② 场景与角色：从资源库新建</div>'
  + '<div class="tut-item">素材箱<b>右键空白处 → 新建项 → 场景 / 角色 / 物品 / 相机</b>；角色右键可编辑信息、加挂点。角色可套用原版实体预设或自建模型方块。动作推荐直接从「动作库」卡片添加，不用先建通用动作组。</div>'
  + '<div class="tut-sec">③ 时间轴剪辑：轨道、剪辑块与播放头</div>'
  + '<div class="tut-item">多轨道结构：角色轨、相机轨、场景属性轨、材质包轨。从素材箱拖角色进泳道即可放剪辑块；拖动块中段移动、拖两端裁剪，<code>Shift+S</code> 在播放头拆分，右键可删除。拖动播放头逐帧定位。目前不支持波纹删除与变速。</div>'
  + '<div class="tut-sec">④ 动作库与实时预览</div>'
  + '<div class="tut-item">最快出片：素材箱「动作库」点一张卡片（如「走路」），会自动建动作角色、加动作并开始预览，不用写脚本。点视口或工具条的 <code>▶</code>（或空格键）播放 / 暂停时间轴。</div>'
  + '<div class="tut-sec">⑤ 关键帧与曲线</div>'
  + '<div class="tut-item">在检视面板点属性右侧的 ◆ 打帧；变换通道（位置 / 旋转 / 缩放）有曲线编辑器，支持线性 / 缓入 / 缓出 / 贝塞尔。属性轨关键帧只有刻度与数值，没有切线字段。材质包轨道单独放在时间轴首行。</div>'
  + '<div class="tut-sec">⑥ 导出与保存</div>'
  + '<div class="tut-item">按 <code>Ctrl+K</code> 打开命令面板，搜「导出」即可选：场景 .scenebbs、序列 .seqbbs、作品包 .zip、动作脚本、OBJ 模型、截图 PNG。视口工具条的相机按钮截图当前帧，导出按钮输出 MP4。按 <code>Ctrl+S</code> 保存作品。</div>';

/* 将 3D 视口（#mainViewport）在浏览器全屏坐标系下的矩形上报给 Java 端，
 * 供两处使用：①「预览时拖动视口旋转相机」的指针命中判定 + 动作编辑器 PiP 画布；
 * ②MCEFUI.blitPreviewWorld 把主渲染目标原生 blit 进该矩形（实时世界预览）。
 * 仅在矩形变化时上报。 */
var __lastVpKey = '';
function reportAeViewport(){
  var v = document.getElementById('mainViewport');
  if(!v) return;
  var r = v.getBoundingClientRect();
  var key = Math.round(r.left)+','+Math.round(r.top)+','+Math.round(r.width)+','+Math.round(r.height);
  if(key === __lastVpKey) return;
  __lastVpKey = key;
  send('aeViewport', { x: Math.round(r.left), y: Math.round(r.top), w: Math.round(r.width), h: Math.round(r.height) });
}
window.addEventListener('resize', reportAeViewport);
setInterval(reportAeViewport, 200);
function adToggle(labelText, checked, onchange){
  var w = document.createElement('label'); w.className = 'modal-check';
  var cb = document.createElement('input'); cb.type = 'checkbox'; cb.checked = !!checked;
  cb.onchange = function(){ onchange(this.checked); };
  var sp = document.createElement('span'); sp.textContent = labelText;
  w.appendChild(cb); w.appendChild(sp);
  return w;
}
/* B1: 播放器工具栏播放按钮高亮 */
function renderViewportToolbar(s){
  var p = document.getElementById('vpPlay');
  if(p) p.classList.toggle('active', !!s.running);
  var b = document.getElementById('btnPlay');
  if(b) b.classList.toggle('active', !!s.running);
}

/* B2: 序列工具栏按钮在「无激活序列」时禁用 */
function renderSeqToolbar(s){
  var has = !!(s.activeSequence);
  var r = document.getElementById('tlRenameSeq'); if(r) r.disabled = !has;
  var d = document.getElementById('tlDelSeq'); if(d) d.disabled = !has;
}

/* 二次确认弹窗 */
var confirmCb = null;
function confirmDialog(title, msg, onYes, html){
  document.getElementById('confirmTitle').textContent = title || S('dlg.confirm');
  var el = document.getElementById('confirmMsg');
  if(html){ el.innerHTML = msg || ''; } else { el.textContent = msg || ''; }
  confirmCb = onYes;
  showModalLayer(document.getElementById('confirmModal'));
}
/* D5: 删除角色前二次确认（可通过 Ctrl+Z 撤销）。 */
function requestDeleteReplay(replayId, label){
  confirmDialog(S('dlg.deleteChar'), S('dlg.deleteCharMsg1') + (label || replayId) + S('dlg.deleteCharMsg2'), function(){ send('deleteReplay', { replayId: replayId }); });
}
/* D: 有未保存改动时，退出编辑器前先提示确认 */
function tryCloseEditor(){
  var s = window.bbsState || {};
  if(s.dirty){
    confirmDialog(S('dlg.unsaved'), S('dlg.unsavedMsg'), function(){ send('closeEditor'); });
  } else {
    send('closeEditor');
  }
}

function aeField(labelText, innerHtml){
  var f = document.createElement('div'); f.className = 'ae-field';
  var l = document.createElement('label'); l.textContent = labelText; f.appendChild(l);
  if(innerHtml){
    var tmp = document.createElement('div'); tmp.innerHTML = innerHtml;
    f.appendChild(tmp.firstElementChild);
  }
  return f;
}
function label(t){ var s = document.createElement('span'); s.className = 'lbl'; s.textContent = t; return s; }
function escAttr(s){ return String(s == null ? '' : s).replace(/&/g,'&amp;').replace(/"/g,'&quot;').replace(/</g,'&lt;').replace(/>/g,'&gt;'); }
function escHtml(s){ return String(s == null ? '' : s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;'); }

function openAeNewMenu(){
  /* 预设清单来自后端 s.actionPresets（与动作库卡片同源）；旧后端退回内置顺序。 */
  var P = (window.bbsState && window.bbsState.actionPresets) || [];
  if(!P.length){
    ['走路','奔跑','空闲','攻击','挥击','破坏方块','放置方块','钓鱼','聊天','命令','丢物品','脚本动作','轨迹动作'].forEach(function(n){
      P.push({ title:n, advanced:false });
    });
    P[11].advanced = true; P[12].advanced = true;
  }
  var popup = document.createElement('div'); popup.className = 'context-menu'; popup.style.display = 'block';
  popup.style.left = '330px'; popup.style.top = '120px';
  function addEntry(idx, p, indent){
    var it = document.createElement('div'); it.className = 'ctx-main-item';
    it.textContent = (indent ? '  ' : '') + p.title;
    it.onclick = function(e){ e.stopPropagation(); popup.remove(); send('aeCreateAction', { preset: idx }); };
    popup.appendChild(it);
  }
  P.forEach(function(p, idx){ if(!p.advanced) addEntry(idx, p, false); });
  if(P.some(function(p){ return p.advanced; })){
    var head = document.createElement('div'); head.className = 'ctx-sep'; head.textContent = '高级（开发者）';
    popup.appendChild(head);
    P.forEach(function(p, idx){ if(p.advanced) addEntry(idx, p, true); });
  }
  document.body.appendChild(popup);
  setTimeout(function(){ document.addEventListener('click', function h(){ popup.remove(); document.removeEventListener('click', h); }); }, 0);
}

/* ----- 右键菜单 ----- */
function showMenu(menu, e){
  hideMenus();
  menu.style.display = 'block';
  menu.style.left = e.clientX + 'px';
  menu.style.top = e.clientY + 'px';
  /* A1: 防止菜单超出视口被裁剪（body 是 overflow:hidden） */
  var w = menu.offsetWidth, h = menu.offsetHeight;
  if(w && h){
    if(e.clientX + w > window.innerWidth) menu.style.left = Math.max(4, window.innerWidth - w - 4) + 'px';
    if(e.clientY + h > window.innerHeight) menu.style.top = Math.max(4, window.innerHeight - h - 4) + 'px';
  }
}
function hideMenus(){ [assetCtx, clipCtx, itemCtx, bagCtx, charCtx, camCtx, camGroupCtx, clipGroupCtx, document.getElementById('trackCtx'), charPanel, sceneCtx, seqCtx, document.getElementById('actorDefCtx')].forEach(function(m){ if(m) m.style.display = 'none'; }); }
document.addEventListener('click', hideMenus);
/* A6: 右键别处也自动关闭已打开的右键菜单（捕获阶段：先关，再由元素处理器重开新菜单） */
document.addEventListener('contextmenu', hideMenus, true);
[assetCtx, clipCtx, itemCtx, bagCtx, charCtx, camCtx, camGroupCtx, clipGroupCtx, document.getElementById('trackCtx'), charPanel, sceneCtx, seqCtx, document.getElementById('actorDefCtx')].forEach(function(m){
  if(!m) return;
  m.querySelectorAll('.ctx-main-item, .menu-item').forEach(function(it){
    it.onclick = function(e){
      e.stopPropagation();
      if(it.classList.contains('ctx-disabled')) return;
      var a = it.getAttribute('data-a');
      if(!a){
        /* 无动作的父项（「新建项」「角色类型」…）：点击即展开/收起子菜单。
           CEF 的 OSR 下 CSS :hover 不可靠，只靠 hover 会让人觉得“点新建没反应”。 */
        var sub = it.querySelector('.ctx-sub');
        if(sub){
          var wasOpen = sub.style.display === 'block';
          var peers = it.parentNode ? it.parentNode.querySelectorAll('.ctx-sub') : [];
          for(var pi = 0; pi < peers.length; pi++) peers[pi].style.display = 'none';
          sub.style.display = wasOpen ? 'none' : 'block';
          it.classList.toggle('open', !wasOpen);
          if(!wasOpen){
            var rc = it.getBoundingClientRect();
            sub.classList.toggle('sub-left', (rc.right + sub.offsetWidth) > (window.innerWidth - 8));
          }
        }
        return;
      }
      if(isCreateAction(a)){ openCreateModal(a); return; }
      if(a === 'closeEditor'){ tryCloseEditor(); return; }
      var p = {};
      ['data-mode','data-op','data-index','data-type'].forEach(function(k){ if(it.getAttribute(k) != null) p[k.replace('data-','')] = it.getAttribute(k); });
      if(a === 'fromBackpack' && bagTarget) p.name = bagTarget;
      if(a === 'deleteBackpackItem' && bagTarget) p.name = bagTarget;
      if(a === 'toBackpack' && itemTarget){ p.type = itemTarget.type; p.id = (itemTarget.type === 'camera' && typeof itemTarget.index !== 'undefined') ? String(itemTarget.index) : itemTarget.id; }
      /* D5/F0: deleteReplay keys on the stable replay id; require a confirm
       * before sending so a stray click cannot wipe a character. */
      if(a === 'deleteReplay' && itemTarget){
        var dl = (window.bbsState.replays || [])[replayIndexById(itemTarget.id)];
        requestDeleteReplay(itemTarget.id, dl ? dl.label : null);
        hideMenus();
        return;
      }
      /* F3.2: remove a track without deleting the replay. */
      if(a === 'unplaceActor' && itemTarget) p.replayId = itemTarget.id;
      /* Action-editor still keys on the list index: prefer the carried index, else
       * reverse-resolve from the stable id. */
      if(a === 'openActionEditor' && itemTarget) p.index = (typeof itemTarget.index !== 'undefined') ? itemTarget.index : replayIndexById(itemTarget.id);
      if(itemTarget && itemTarget.type === 'character') p.index = (typeof itemTarget.index !== 'undefined') ? itemTarget.index : parseInt(itemTarget.id);
      /* Camera ops still keyed on the list index keep the carried ctxIndex (record/export/backpack). */
      if(itemTarget && itemTarget.type === 'camera' && (a === 'exportCameraFile' || a === 'toBackpack')) p.index = (typeof itemTarget.index !== 'undefined') ? itemTarget.index : parseInt(itemTarget.id);
      /* Camera drag-to-place ops use the stable clip id instead of the fragile list index. */
      if(itemTarget && itemTarget.type === 'camera' && (a === 'deleteCamera' || a === 'renameCamera')) p.cameraId = itemTarget.id;
      if(itemTarget && itemTarget.type === 'cameragroup') p.id = itemTarget.id;
      if(a === 'openScene' && itemTarget) p.id = itemTarget.id;
      if(a === 'enterSequence' && itemTarget) p.id = itemTarget.id;
      if(a === 'deleteScene' && itemTarget) p.id = itemTarget.id;
      if(a === 'deleteSequence' && itemTarget) p.id = itemTarget.id;
      if(a === 'createCameraGroup' && window.pendingGroupIds) p.ids = window.pendingGroupIds;
      if(a === 'deleteReplay' && itemTarget){
        var dn = itemTarget.label || p.replayId || '';
        confirmDialog(S('dlg.deleteChar'), S('dlg.deleteCharMsg1') + dn + S('dlg.deleteCharConfirm2'), function(){ send('deleteReplay', p); renderAll(); });
        hideMenus(); return;
      }
      send(a, p); hideMenus(); renderAll();
    };
  });
});

/* 角色定义右键菜单（actorDefCtx）：专用处理器，避免被通用 send(a,p) 误派发。 */
(function(){
  var m = document.getElementById('actorDefCtx');
  if(!m) return;
  m.querySelectorAll('.menu-item').forEach(function(it){
    it.onclick = function(e){
      e.stopPropagation();
      hideMenus();
      var a = window.__actorDefCtxTarget;
      if(!a) return;
      var act = it.getAttribute('data-act');
      if(act === 'info') editActorDefDialog(a);
      else if(act === 'slot') addActorSlotDialog(a);
    };
  });
})();

/* ----- 顶部/工具按钮 ----- */
btnSave.onclick = function(){ send('save'); };
btnClose.onclick = tryCloseEditor;
btnPlay.onclick = function(){ send('togglePlay'); };
btnToStart.onclick = function(){ send('setCursor', { tick:0 }); };
btnUndo.onclick = function(){ send('undo'); };
btnRedo.onclick = function(){ send('redo'); };
document.getElementById('btnToEnd').onclick = function(){ var s = window.bbsState || {}; send('setCursor', { tick: s.duration || 0 }); };
btnNewSeq.onclick = function(){ openCreateModal('newSequence'); };

tbAction.onclick = function(){ send('openActionEditor', { index: selectedChar }); };
document.getElementById('aeChar').onchange = function(){ send('aeSelectChar', { index: parseInt(this.value) }); };
document.getElementById('aeClose').onclick = function(){ send('aeClose'); };
document.getElementById('eqClose').onclick = function(){ send('equipClose'); };
document.getElementById('equipModal').addEventListener('click', function(e){ if(e.target === this) send('equipClose'); });
document.getElementById('aeTypeSeg').querySelectorAll('button').forEach(function(b){ b.onclick = function(){ send('aeSetCharType', { type: b.dataset.t }); }; });
document.getElementById('upBtn').onclick = function(){ send('updateNow'); toast(S('up.started')); };
document.getElementById('upX').onclick = function(){ send('dismissUpdate'); document.getElementById('upToast').classList.remove('show'); };
/* ----- 重命名模态：替代被 MCEF 全屏遮挡的 Swing 文本输入 ----- */
document.getElementById('renameOk').onclick = function(){
  var r = (window.bbsState && window.bbsState.rename) ? window.bbsState.rename : null; if(!r) return;
  var name = document.getElementById('renameInput').value.trim();
  send('renameCommit', { kind: r.kind, target: r.target, name: name });
};
document.getElementById('renameCancel').onclick = function(){ send('renameCancel'); };
document.getElementById('renameModal').addEventListener('click', function(e){ if(e.target === this) send('renameCancel'); });
document.querySelectorAll('.menu-item').forEach(function(it){ it.onclick = function(e){ e.stopPropagation(); var a = it.getAttribute('data-a'); if(!a) return; if(isCreateAction(a)){ openCreateModal(a); return; } if(a === 'closeEditor'){ tryCloseEditor(); return; } var p = {}; if(it.getAttribute('data-mode') != null) p.mode = parseInt(it.getAttribute('data-mode')); if(it.getAttribute('data-op') != null) p.op = it.getAttribute('data-op'); if(it.getAttribute('data-index') != null) p.index = parseInt(it.getAttribute('data-index')); send(a, p); hideMenus(); }; });
/* 帮助菜单三项：无 data-a，单独接线（新手引导 / 快捷键 / 教程文档） */
var __mht = document.getElementById('mHelpTour');
var __mhs = document.getElementById('mHelpShortcuts');
var __mhd = document.getElementById('mHelpDoc');
if(__mht) __mht.onclick = function(){ hideMenus(); startTour(true); };
if(__mhs) __mhs.onclick = function(){ hideMenus(); openShortcuts(); };
if(__mhd) __mhd.onclick = function(){ hideMenus(); openTutorial(); };
var __tclose = document.getElementById('tutClose');
if(__tclose) __tclose.onclick = function(){ hideTutModal(); };
/* 点遮罩空白 = 关掉。这个面板是全屏遮罩（z-index 9700，比弹窗 9600 还高）且不会自动消失，
   不这么绑的话，它一打开整个界面就"点哪儿都没反应"，只能靠 Esc。 */
var __tm = document.getElementById('tutModal');
if(__tm) __tm.addEventListener('click', function(e){ if(e.target === this) hideTutModal(); });
var __cskip = document.getElementById('coachSkip');
if(__cskip) __cskip.onclick = function(){ endTour(); };
var __cprev = document.getElementById('coachPrev');
if(__cprev) __cprev.onclick = function(){ __coachPrev(); };
var __cnext = document.getElementById('coachNext');
if(__cnext) __cnext.onclick = function(){ __coachNext(); };
window.addEventListener('resize', function(){ if(__tourActive) __showCoach(__tourIdx); });
/* 空白右键 = 新建项菜单。原来要求 e.target === assetList（精确命中空白），
   可素材箱里几乎处处被分组标题(.asset-group)/根标题(.asset-root)覆盖 →
   用户右键总是落在这些标题上 → 菜单不弹、什么都不发生，
   表现为「什么都新建不了，只有物品能建（它分组上恰好有 + 按钮）」。
   现在：只要不是点在某条素材项上（素材项有自己的右键菜单），一律弹新建菜单。 */
/* 绑在整个素材箱面板上（不只是列表）：标题栏 / 搜索框 / 详情面板上右键也要能弹出来。
   实测绑在 assetList 时，素材箱上半部右键毫无反应 —— 看起来就是「右键菜单弹不出来」。
   e.defaultPrevented 用来避让素材项自己的菜单（它们先处理，不该被再弹一层）。 */
assetBox.addEventListener('contextmenu', function(e){
  if(e.defaultPrevented) return;
  if(e.target && e.target.closest && e.target.closest('.asset-item')) return;
  if(e.target && e.target.closest && e.target.closest('.context-menu')) return;
  e.preventDefault();
  showMenu(assetCtx, e);
});

/* ----- B3: 素材箱折叠 ----- */
function applyAssetCollapsed(collapsed){
  assetBox.classList.toggle('collapsed', collapsed);
  btnCollapse.textContent = collapsed ? '⟩' : '⟨';
  localStorage.setItem('bbs_asset_collapsed', collapsed ? '1' : '0');
  pushMetrics();
}
btnCollapse.onclick = function(){ applyAssetCollapsed(!assetBox.classList.contains('collapsed')); };
(function(){ if(localStorage.getItem('bbs_asset_collapsed') === '1'){ assetBox.classList.add('collapsed'); btnCollapse.textContent = '⟩'; } })();

/* ----- B1: 播放器工具栏 ----- */
document.getElementById('vpPlay').onclick = function(){ send('togglePlay'); };document.getElementById('vpToStart').onclick = function(){ send('setCursor', { tick: 0 }); };
document.getElementById('vpToEnd').onclick = function(){ var s = window.bbsState || {}; send('setCursor', { tick: s.duration || 0 }); };
document.getElementById('vpShot').onclick = function(){ window.bbsCapturePreview && window.bbsCapturePreview(); };
  /* 相机复位按钮：默认视角。相机只是「镜头」—— 取景/构图是用户拖出来的，
     不做成自动按钮，免得把镜头和内容框选混成一件事。 */
  (function(){ var b = document.getElementById('vpCamReset'); if(b) b.onclick = function(){
    GLR.camClip = null;
    BBS.camReset();
    if(window.toast) toast('相机已复位');
  }; })();
  /* gizmo 不需要模式切换：三轴箭头（移动）与三轴圆环（旋转）同时显示，抓哪个是哪个 */
(function(){
  var b = document.getElementById('vpExport');
  if(!b) return;
  b.onclick = function(){
    if(!window.bbsExportVideo){ return; }
    var s = window.bbsState || {};
    var dur = s.duration || 120;
    b.disabled = true;
    window.__bbsExportDone = function(name){
      b.disabled = false;
      if(window.toast) toast('已导出 ' + name);
    };
    var started = window.bbsExportVideo({
      fps: 30, from: 0, to: dur, name: 'bbs_export',
      width: (GLR.canvas ? GLR.canvas.width : 0) || 1920,
      height: (GLR.canvas ? GLR.canvas.height : 0) || 1080
    });
    if(!started){ b.disabled = false; }
    else { setTimeout(function(){ b.disabled = false; }, 4000); }
  };
})();
/* 剪切蒙版：世界画面由 Java 原生 blit 到视口矩形（不经 <img>），无法用 CSS
   clip-path 裁剪，故改由 #vpMask 叠加画布把形状外的区域遮住（矩形=四边遮挡带，
   圆形=圆外遮挡），视觉效果与原 clip-path 一致。 */
var clipShape = 'none';
function setClipShape(shape){
  clipShape = shape;
  var map = { none:'clipNone', rect:'clipRect', circle:'clipCircle' };
  Object.keys(map).forEach(function(k){ var b = document.getElementById(map[k]); if(b) b.className = (k === shape) ? 'active' : ''; });
  if(typeof drawOverlay === 'function') drawOverlay();
}
document.getElementById('clipNone').onclick = function(){ setClipShape('none'); };
document.getElementById('clipRect').onclick = function(){ setClipShape('rect'); };
document.getElementById('clipCircle').onclick = function(){ setClipShape('circle'); };

/* ----- B2: 序列工具栏 ----- */
document.getElementById('tlNewSeq').onclick = function(){ openCreateModal('newSequence'); };
document.getElementById('tlRenameSeq').onclick = function(){ var s = window.bbsState || {}; if(!s.activeSequence) return; send('renameSequence', { id: s.activeSequence }); };
var tlDelSeq = document.getElementById('tlDelSeq');
if(tlDelSeq) tlDelSeq.onclick = function(){ var s = window.bbsState || {}; if(!s.activeSequence) return; confirmDialog(S('dlg.deleteSeq'), S('dlg.deleteSeqMsg1') + seqNameById(s, s.activeSequence) + S('dlg.deleteSeqMsg2'), function(){ send('deleteSequence', { id: s.activeSequence }); }); };
var kfL = document.getElementById('tlKfAllL'); if(kfL) kfL.onclick = function(){ send('shiftAllKeyframes', { tick: -1 }); };
var kfR = document.getElementById('tlKfAllR'); if(kfR) kfR.onclick = function(){ send('shiftAllKeyframes', { tick: 1 }); };
var kfA = document.getElementById('tlKfAllApply'); if(kfA) kfA.onclick = function(){ var n = parseInt(document.getElementById('tlKfAllN').value) || 0; if(n) send('shiftAllKeyframes', { tick: n }); };
document.getElementById('tlZoomIn').onclick = function(){ pxPerTickScale = zoomClamp(pxPerTickScale * 1.25); renderTimeline(window.bbsState); updateZoomLabel(); syncZoomSlider(); };
document.getElementById('tlZoomOut').onclick = function(){ pxPerTickScale = zoomClamp(pxPerTickScale / 1.25); renderTimeline(window.bbsState); updateZoomLabel(); syncZoomSlider(); };
document.getElementById('tlSnap').onclick = function(){ snapEnabled = !snapEnabled; updateSnapUI(); };
document.getElementById('tlSplit').onclick = function(){ send('clipOp', { op:'split' }); };

/* ----- 工具栏「更多」下拉：低频/高危操作收纳，点开才够得着，防误触 ----- */
(function(){
  var more = document.getElementById('tlMore');
  var btn = document.getElementById('tlMoreBtn');
  var menu = document.getElementById('tlMoreMenu');
  if(!more || !btn || !menu) return;
  function closeMore(){ more.classList.remove('open'); }
  btn.addEventListener('click', function(e){
    if(e.stopPropagation) e.stopPropagation();
    more.classList.toggle('open');
  });
  menu.addEventListener('click', function(e){
    if(e.stopPropagation) e.stopPropagation();
    /* 点输入框不关（还要敲数字），点任何按钮/项即收起 */
    if(!(e.target && e.target.id === 'tlKfAllN')) closeMore();
  });
  document.addEventListener('click', closeMore);
  document.addEventListener('keydown', function(e){ if(e.key === 'Escape') closeMore(); });
})();

/* ----- 吸附开关：图标（网格/网格+斜杠）+ 提示文案随状态切换 ----- */
function updateSnapUI(){
  var b = document.getElementById('tlSnap');
  if(!b) return;
  b.classList.toggle('active', snapEnabled);
  var ico = document.getElementById('tlSnapIco');
  if(ico) ico.setAttribute('src', snapEnabled ? 'svg/gip-snap.svg' : 'svg/gip-snap-off.svg');
  b.title = S(snapEnabled ? 'tl.snapOn' : 'tl.snapOff');
}

/* ===== 主题（明/暗切换） ===== */
function applyTheme(){
  var t = localStorage.getItem('bbs_theme');
  if(t !== 'dark' && t !== 'light') t = 'light';
  document.documentElement.dataset.theme = t;
  var btn = document.getElementById('btnTheme');
  if(btn) btn.classList.toggle('active', t === 'dark');
}
(function(){
  var btn = document.getElementById('btnTheme');
  if(btn) btn.onclick = function(){
    var cur = document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark';
    document.documentElement.dataset.theme = cur;
    try{ localStorage.setItem('bbs_theme', cur); }catch(e){}
    applyTheme();
  };
  applyTheme();
})();

/* ===== 时间轴缩放滑块（对数刻度） =====
   线性滑块在 0.25×–8×（32 倍区间）里绝大部分行程耗在放大端，缩小端一碰就
   过头；对数映射让「滑到中点 = 几何平均」，两端分辨率对称，全程手感均匀。
   滑块值 0–1000 只是位置，真实倍率经 zoomScaleFromSlider 换算，上下限仍走
   zoomMinFor()/ZOOM_MAX（素材变长时下限自动扩展，永远滑得到「能看全」）。 */
var ZOOM_SLIDER_STEPS = 1000;
function zoomSliderRange(){
  var lo = zoomMinFor(window.bbsState);
  var hi = ZOOM_MAX;
  if(!isFinite(lo) || lo <= 0) lo = ZOOM_MIN_BASE;
  if(hi <= lo) hi = lo * 2;   /* 退化保护：区间不能为零宽 */
  return { lo: lo, hi: hi };
}
function zoomScaleFromSlider(v){
  var r = zoomSliderRange();
  var f = Math.max(0, Math.min(1, (parseFloat(v) || 0) / ZOOM_SLIDER_STEPS));
  return r.lo * Math.pow(r.hi / r.lo, f);
}
function zoomSliderFromScale(scale){
  var r = zoomSliderRange();
  var s = Math.max(r.lo, Math.min(r.hi, scale));
  var f = Math.log(s / r.lo) / Math.log(r.hi / r.lo);
  return Math.round(Math.max(0, Math.min(1, f)) * ZOOM_SLIDER_STEPS);
}
function syncZoomSlider(){
  var z = document.getElementById('tlZoomSlider'); if(!z) return;
  var r = zoomSliderRange();
  z.min = 0; z.max = ZOOM_SLIDER_STEPS;
  z.value = zoomSliderFromScale(pxPerTickScale);
  z.title = '缩放时间轴（' + Math.round(r.lo * 100) + '% – ' + Math.round(r.hi * 100) + '%，对数刻度；素材变长时下限自动扩展）';
}
(function(){
  var z = document.getElementById('tlZoomSlider');
  if(z) z.addEventListener('input', function(){
    pxPerTickScale = zoomClamp(zoomScaleFromSlider(this.value));
    renderTimeline(window.bbsState); updateZoomLabel(); syncZoomSlider();
  });
})();

/* ===== 资源库搜索过滤 ===== */
function applyAssetFilter(){
  var box = document.getElementById('assetSearch');
  var q = box ? (box.value || '').trim().toLowerCase() : '';
  document.querySelectorAll('#assetList .asset-item').forEach(function(it){
    var lbl = it.querySelector('.lbl');
    var txt = (lbl ? lbl.textContent : it.textContent) || '';
    it.style.display = (!q || txt.toLowerCase().indexOf(q) >= 0) ? '' : 'none';
  });
  document.querySelectorAll('#assetList .asset-group').forEach(function(g){
    var n = g.nextElementSibling, any = false;
    while(n && n.classList && n.classList.contains('asset-item')){ if(n.style.display !== 'none'){ any = true; break; } n = n.nextElementSibling; }
    g.style.display = any ? '' : 'none';
  });
}
(function(){ var s = document.getElementById('assetSearch'); if(s) s.addEventListener('input', applyAssetFilter); })();

/* ===== 时间轴右键上下文菜单 ===== */
var __ctx = document.getElementById('ctxMenu');
function showCtx(x, y){
  if(!__ctx) return;
  __ctx.style.display = 'block';
  var mw = __ctx.offsetWidth, mh = __ctx.offsetHeight;
  __ctx.style.left = Math.max(4, Math.min(x, window.innerWidth - mw - 8)) + 'px';
  __ctx.style.top = Math.max(4, Math.min(y, window.innerHeight - mh - 8)) + 'px';
}
function hideCtx(){ if(__ctx) __ctx.style.display = 'none'; }
(function(){
  var zone = document.querySelector('.timeline-wrap');
  if(zone) zone.addEventListener('contextmenu', function(e){ e.preventDefault(); showCtx(e.clientX, e.clientY); });
  document.addEventListener('click', hideCtx);
  if(__ctx){
    __ctx.querySelectorAll('.ctx-item').forEach(function(it){
      it.onclick = function(){
        hideCtx();
        var a = it.getAttribute('data-a');
        if(a === 'marker'){ addMarker(); }
        else if(a === 'snap'){ snapEnabled = !snapEnabled; updateSnapUI(); }
        else if(a === 'fit'){ zoomToFit(); }
        else if(a === 'delClip'){ if(selectedClips && selectedClips.size > 0){ send('deleteClips', { ids: Array.from(selectedClips) }); selectedClips.clear(); if(window.renderInspector) renderInspector(); } }
      };
    });
  }
})();

/* ----- 二次确认弹窗 ----- */
document.getElementById('confirmOk').onclick = function(){ var cb = confirmCb; confirmCb = null; document.getElementById('confirmModal').classList.remove('show'); __syncPtrOwner(); if(cb) cb(); };
document.getElementById('confirmCancel').onclick = function(){ confirmCb = null; document.getElementById('confirmModal').classList.remove('show'); __syncPtrOwner(); };
document.getElementById('confirmModal').addEventListener('click', function(e){ if(e.target === this){ confirmCb = null; this.classList.remove('show'); __syncPtrOwner(); } });

/* ----- B4: 点非角色素材项清除聚焦 ----- */
assetList.addEventListener('click', function(e){ var it = e.target.closest('.asset-item'); if(it && it.dataset.type && it.dataset.type !== 'character'){ send('focusCharacter', { id: '' }); } });

/* Phase H: 拖到右侧画布放下 → 加入当前场景 */
var dropView = document.getElementById('mainViewport');
document.getElementById('mainViewport').addEventListener('mousedown', function(e){
  var s = window.bbsState || {};
  if(!(s.leash && s.leash.tool)) return;
  if(!e.ctrlKey && !e.metaKey) return;
  if(e.button !== 0) return;
  e.preventDefault(); e.stopPropagation();
  var which = (s.leash.anchors && s.leash.anchors.a && s.leash.anchors.a.valid) ? 'b' : 'a';
  send('leashPickAnchor', { which: which, sx: e.clientX, sy: e.clientY });
});
['dragover', 'drop'].forEach(function(ev){ dropView.addEventListener(ev, function(e){ e.preventDefault(); }); });

/* ================= 专业便捷功能（对标 Premiere / DaVinci / After Effects） ================= */

/* 时间码格式化（HH:MM:SS:FF，默认 30fps） */
function fmtTimecode(frames, fps){
  fps = fps || 30;
  var f = Math.floor(frames % fps);
  var totalSec = Math.floor(frames / fps);
  var s = totalSec % 60;
  var m = Math.floor(totalSec / 60) % 60;
  var h = Math.floor(totalSec / 3600);
  function pad(n){ return (n < 10 ? '0' : '') + n; }
  return pad(h) + ':' + pad(m) + ':' + pad(s) + ':' + pad(f);
}

/* 保存指示：跟随真实 dirty 状态。"自动保存"这个说法是假的 —— 项目只在按
   保存 / Ctrl+S 时写盘，所以这里显示"未保存更改"或"已保存"，不再误导。 */
window.__sbSaveFlash = function(){
  var el = document.getElementById('sbSave'); if(!el) return;
  var txt = document.getElementById('sbSaveTxt');
  el.classList.add('saving');
  if(txt) txt.textContent = '保存中…';
  clearTimeout(window.__sbSaveT);
  window.__sbSaveT = setTimeout(function(){
    el.classList.remove('saving');
    window.__sbSaveSync && window.__sbSaveSync();
  }, 700);
};
window.__sbSaveSync = function(){
  var txt = document.getElementById('sbSaveTxt'); if(!txt) return;
  var el = document.getElementById('sbSave');
  if(el && el.classList.contains('saving')) return;   /* 保存脉冲期间不覆盖文案 */
  var s = window.bbsState || {};
  txt.textContent = s.dirty ? '未保存更改' : '已保存';
  if(el) el.classList.toggle('dirty', !!s.dirty);
};

/* 时间轴标记：持久化在后端 Film.markers（刷新页面 / 重开项目后保留，随 .bbb 项目文件走）。
 * 前端 bbsMarkers 仅作渲染缓存，每次 renderMarkers 从 s.markers 同步。点击跳帧，右键删除。 */
var bbsMarkers = [];
function addMarker(){
  var s = window.bbsState || {};
  var t = (s.cursor != null ? s.cursor : 0);
  send('addMarker', { tick: t });
}
function removeMarker(t){ send('removeMarker', { tick: t }); }
function renderMarkers(s){
  var box = document.getElementById('tlMarkers'); if(!box) return;
  box.innerHTML = '';
  var dur = Math.max(s.duration || 0, 1);
  var tr = document.getElementById('tracks');
  var w = tr ? tr.clientWidth : 800;
  var px = pxPerTickOf(dur, w);
  bbsMarkers = (s.markers || []).map(function(t){ return { tick: t, label: '' }; });
  for(var i = 0; i < bbsMarkers.length; i++){
    (function(m){
      var mk = document.createElement('div');
      mk.className = 'tl-marker';
      mk.style.left = tickToPx(m.tick, px) + 'px';
      mk.title = '标记 @' + m.tick + '（右键删除）';
      mk.onclick = function(e){ e.stopPropagation(); send('setCursor', { tick: m.tick }); };
      mk.oncontextmenu = function(e){ e.preventDefault(); e.stopPropagation(); removeMarker(m.tick); };
      box.appendChild(mk);
    })(bbsMarkers[i]);
  }
}

/* 缩放标签同步 */
function updateZoomLabel(){ var l = document.getElementById('tlZoomLbl'); if(l) l.textContent = Math.round(pxPerTickScale * 100) + '%'; }

/* 工作区预设（localStorage 持久化，对标 Premiere 工作区 / DaVinci Pages）
 * 直接驱动面板真实尺寸变量 --left-w / --bottom-h（旧实现误写到被 flex-basis 覆盖的
 * --asset-w/--tl-h，导致预设切换不改变面板尺寸）。每个工作区的分隔条拖拽尺寸单独
 * 持久化到 bbs_ws_sizes，重启 / 切换工作区后各自恢复。 */
var WS_DEFAULTS = { animation:[300,200], editing:[238,330], preview:[186,168] };
function wsSizes(){ try{ return JSON.parse(localStorage.getItem('bbs_ws_sizes') || '{}'); }catch(e){ return {}; } }
function getWsSize(name){
  var m = wsSizes();
  if(name && m[name]) return m[name];
  var v = WS_DEFAULTS[name] || [260,240];
  return { left:v[0], bottom:v[1] };
}
function saveWsSize(){
  var name = document.body.getAttribute('data-ws');
  if(!name) return;
  var m = wsSizes();
  m[name] = { left: Math.round(cssVar('--left-w')) || 200, bottom: Math.round(cssVar('--bottom-h')) || 240 };
  try{ localStorage.setItem('bbs_ws_sizes', JSON.stringify(m)); }catch(e){}
}
function applyWorkspace(name){
  if(!name){
    document.body.removeAttribute('data-ws');
    localStorage.removeItem('bbs_workspace');
    localStorage.removeItem('bbs_ws_sizes');
    rootStyle.setProperty('--left-w', '200px');
    rootStyle.setProperty('--bottom-h', '240px');
  } else {
    document.body.setAttribute('data-ws', name);
    var sz = getWsSize(name);
    rootStyle.setProperty('--left-w', sz.left + 'px');
    rootStyle.setProperty('--bottom-h', sz.bottom + 'px');
    localStorage.setItem('bbs_workspace', name);
  }
  syncWsSeg();
}
function syncWsSeg(){
  var cur = document.body.getAttribute('data-ws');
  var seg = document.getElementById('wsSeg'); if(!seg) return;
  seg.querySelectorAll('button').forEach(function(b){ b.classList.toggle('active', b.getAttribute('data-ws') === cur); });
}

/* 自定义 tooltip：监听带 title 的元素，悬浮显示气泡 */
function initTooltips(){
  var tb = document.getElementById('tipBubble'); if(!tb) return;
  document.addEventListener('mouseover', function(e){
    var el = e.target.closest && e.target.closest('[title]');
    if(el && el !== document.body){
      tb.textContent = el.getAttribute('title');
      tb.style.display = 'block';
      var r = el.getBoundingClientRect();
      var x = r.left, y = r.bottom + 6;
      if(x + tb.offsetWidth > window.innerWidth - 8) x = window.innerWidth - tb.offsetWidth - 8;
      if(y + tb.offsetHeight > window.innerHeight - 8) y = r.top - tb.offsetHeight - 6;
      if(x < 8) x = 8;
      tb.style.left = x + 'px'; tb.style.top = y + 'px';
    } else { tb.style.display = 'none'; }
  });
  document.addEventListener('mouseout', function(e){ if(e.target.closest && e.target.closest('[title]')) tb.style.display = 'none'; });
}

/* 命令面板（Ctrl+K）：模糊过滤 + 键盘导航 + 执行 */
var BBS_COMMANDS = [
  { label:'播放 / 暂停', ico:'▶', kw:'play pause 播放', sub:'空格', run:function(){ send('togglePlay'); } },
  { label:'回到开头', ico:'⏮', kw:'start begin 开头', sub:'Home', run:function(){ send('setCursor',{tick:0}); } },
  { label:'跳到结尾', ico:'⏭', kw:'end 结尾', sub:'End', run:function(){ var s=window.bbsState||{}; send('setCursor',{tick:s.duration||0}); } },
  { label:'逐帧后退', ico:'◀', kw:'left 后退', sub:'←', run:function(){ var s=window.bbsState||{}; send('setCursor',{tick:Math.max(0,(s.cursor||0)-1)}); } },
  { label:'逐帧前进', ico:'▶', kw:'right 前进', sub:'→', run:function(){ var s=window.bbsState||{}; send('setCursor',{tick:(s.cursor||0)+1}); } },
  { label:'新建场景', ico:'＋', kw:'scene 场景', run:function(){ openCreateModal('newScene'); } },
  { label:'新建角色', ico:'＋', kw:'character 角色', run:function(){ openCreateModal('newCharacter'); } },
  { label:'新建相机', ico:'＋', kw:'camera 相机', run:function(){ openCreateModal('newCamera'); } },
  { label:'保存作品', ico:'💾', kw:'save 保存', sub:'Ctrl+S', run:function(){ send('save'); } },
  { label:'撤销', ico:'↶', kw:'undo 撤销', run:function(){ send('undo'); } },
  { label:'重做', ico:'↷', kw:'redo 重做', run:function(){ send('redo'); } },
  { label:'打开动作编辑器', ico:'⚙', kw:'action keyframe 动作', run:function(){ send('openActionEditor'); } },
  { label:'在播放头拆分剪辑', ico:'✂', kw:'split cut 拆分 切分', sub:'Shift+S', run:function(){ send('clipOp', { op:'split' }); } },
  { label:'手柄：移动', ico:'✥', kw:'gizmo move translate 手柄 移动', run:function(){ window.gizmoSetMode(3); } },
  { label:'手柄：角度（缩放）', ico:'⤢', kw:'gizmo scale 手柄 角度 缩放', run:function(){ window.gizmoSetMode(1); } },
  { label:'手柄：旋转', ico:'⟳', kw:'gizmo rotate 手柄 旋转', run:function(){ window.gizmoSetMode(2); } },
  { label:'手柄：关闭', ico:'–', kw:'gizmo off none 手柄 关闭', run:function(){ window.gizmoSetMode(0); } },
  { label:'删除选中剪辑', ico:'🗑', kw:'delete 删除剪辑', sub:'Del', run:function(){ send('clipOp', { op:'delete', index:-1 }); } },
  { label:'新建序列', ico:'＋', kw:'sequence 序列', run:function(){ openCreateModal('newSequence'); } },
  { label:'截图导出', ico:'📷', kw:'screenshot 截图', run:function(){ window.bbsCapturePreview && window.bbsCapturePreview(); } },
  { label:'导出 3D 模型（OBJ + MTL）', ico:'◈', kw:'model obj mesh 3d 模型 导出', run:function(){ window.bbsExportModel && window.bbsExportModel({ name:'bbs_model' }); } },
  { label:'导出视频并转 GIF', ico:'⧖', kw:'gif export ffmpeg 动图', run:function(){
      var s = window.bbsState || {};
      if(window.bbsExportVideo) window.bbsExportVideo({ fps:20, from:0, to:(s.duration||120), name:'bbs_gif', gif:true,
        width:(GLR.canvas ? GLR.canvas.width : 0) || 960, height:(GLR.canvas ? GLR.canvas.height : 0) || 540 });
    } },
  { label:'导出场景文档（.scenebbs）', ico:'▤', kw:'scene export 场景 导出', run:function(){ send('exportProjectDoc', { kind:'scene' }); } },
  { label:'导出序列文档（.seqbbs）', ico:'▤', kw:'sequence export 序列 导出', run:function(){ send('exportProjectDoc', { kind:'sequence' }); } },
  { label:'导出作品包（.zip）', ico:'▣', kw:'workpackage package zip 作品包 导出', run:function(){ send('workPackageExport', { name:'bbs_package' }); } },
  { label:'导入作品包（.zip）', ico:'▣', kw:'workpackage package zip 作品包 导入', run:function(){ send('workPackageList'); } },
  { label:'添加时间轴标记', ico:'★', kw:'marker 标记', sub:'M', run:function(){ addMarker(); } },
  { label:'放大时间轴', ico:'🔍', kw:'zoom in 放大', sub:'=', run:function(){ pxPerTickScale=zoomClamp(pxPerTickScale*1.25); renderTimeline(window.bbsState); updateZoomLabel(); } },
  { label:'缩小时间轴', ico:'🔍', kw:'zoom out 缩小', sub:'-', run:function(){ pxPerTickScale=zoomClamp(pxPerTickScale/1.25); renderTimeline(window.bbsState); updateZoomLabel(); } },
  { label:'适应窗口（按内容铺满）', ico:'⊡', kw:'fit 适应 铺满 素材太长', run:function(){ zoomToFit(); } },
  { label:'切换吸附', ico:'🧲', kw:'snap 吸附', sub:'S', run:function(){ snapEnabled=!snapEnabled; updateSnapUI(); } },
  { label:'工作区：动画', ico:'🎞', kw:'workspace animation 动画', run:function(){ applyWorkspace('animation'); } },
  { label:'工作区：剪辑', ico:'✂', kw:'workspace editing 剪辑', run:function(){ applyWorkspace('editing'); } },
  { label:'工作区：预览', ico:'🖥', kw:'workspace preview 预览', run:function(){ applyWorkspace('preview'); } },
  { label:'重置面板布局', ico:'↺', kw:'reset layout 重置 布局', run:function(){ applyWorkspace(null); } },
  { label:'新手引导', ico:'?', kw:'tour guide 引导', run:function(){ startTour(true); } },
  { label:'快捷键一览', ico:'⌨', kw:'shortcut 快捷键', run:function(){ openShortcuts(); } },
  { label:'教程文档', ico:'📖', kw:'tutorial doc 教程', run:function(){ openTutorial(); } },
  { label:'退出编辑器', ico:'⏏', kw:'exit close 退出', run:function(){ if(typeof tryCloseEditor==='function') tryCloseEditor(); else send('closeEditor'); } }
];
var __cpIdx = 0;
function openCmdPalette(){
  var p = document.getElementById('cmdPalette'); if(!p) return;
  showModalLayer(p);
  var i = document.getElementById('cpInput'); if(i){ i.value=''; i.focus(); }
  __cpIdx = 0; renderCmdList('');
}
function closeCmdPalette(){ var p = document.getElementById('cmdPalette'); if(p) p.classList.remove('show'); __syncPtrOwner(); }
function __cpFilter(q){ q=(q||'').toLowerCase(); return BBS_COMMANDS.filter(function(c){ return !q || c.label.toLowerCase().indexOf(q)>=0 || (c.kw && c.kw.toLowerCase().indexOf(q)>=0); }); }
function getRecents(){ try{ return JSON.parse(localStorage.getItem('bbs_cmd_recents')||'[]'); }catch(e){ return []; } }
function pushRecent(label){ try{ var a=getRecents().filter(function(x){return x!==label;}); a.unshift(label); if(a.length>5) a=a.slice(0,5); localStorage.setItem('bbs_cmd_recents', JSON.stringify(a)); }catch(e){} }
function currentCmdList(q){
  q=(q||'').toLowerCase();
  if(!q){ var rec=getRecents().map(function(l){ return BBS_COMMANDS.find(function(c){ return c.label===l; }); }).filter(Boolean); if(rec.length) return rec.concat(BBS_COMMANDS); }
  return __cpFilter(q);
}
function renderCmdList(q){
  var list = document.getElementById('cpList'); if(!list) return;
  var cmds = currentCmdList(q);
  list.innerHTML = '';
  if(!cmds.length){ list.innerHTML = '<div class="cp-empty">无匹配命令</div>'; __cpIdx = 0; return; }
  if(__cpIdx >= cmds.length) __cpIdx = 0;
  if(__cpIdx < 0) __cpIdx = 0;
  if(!q && getRecents().length>0){ var h=document.createElement('div'); h.className='cp-head'; h.textContent='最近使用'; list.appendChild(h); }
  cmds.forEach(function(c, idx){
    var it = document.createElement('div');
    it.className = 'cp-item' + (idx === __cpIdx ? ' active' : '');
    it.innerHTML = '<span class="cp-ico">' + (c.ico||'▸') + '</span><span>' + c.label + '</span>' + (c.sub ? '<span class="cp-sub">' + c.sub + '</span>' : '');
    it.onmouseenter = function(){ __cpIdx = idx; var items = list.querySelectorAll('.cp-item'); items.forEach(function(x,i){ x.classList.toggle('active', i===__cpIdx); }); };
    it.onclick = function(){ execCmd(c); };
    list.appendChild(it);
  });
}
function execCmd(c){ pushRecent(c.label); closeCmdPalette(); c.run(); }

/* ===== 接线 ===== */
var __mhcmd = document.getElementById('mHelpCmd');
if(__mhcmd) __mhcmd.onclick = function(){ hideMenus(); openCmdPalette(); };
document.getElementById('tlAddMarker').onclick = function(){ addMarker(); };
document.getElementById('tlZoomFit').onclick = function(){ zoomToFit(); };

/* 时间轴手感：**区域内**滚轮 = 缩放（以鼠标处的 tick 为锚点，缩放后它不动），
   Shift+滚轮 = 横向平移；刻度尺与轨道横向滚动同步。只在时间轴区域内生效，
   指针在属性滑杆/输入框上时不抢事件。 */
(function(){
  var wrap = document.querySelector('.timeline-wrap');
  var tracks = document.getElementById('tracks');
  var ruler = document.getElementById('ruler');
  if(!wrap || !tracks) return;
  function syncScroll(){ if(ruler) ruler.scrollLeft = tracks.scrollLeft; }
  tracks.addEventListener('scroll', syncScroll);
  wrap.addEventListener('wheel', function(e){
    var t = e.target;
    if(t && (t.tagName === 'INPUT' || t.tagName === 'SELECT' || t.tagName === 'TEXTAREA')) return;
    if(t && t.closest && t.closest('#propsEditRow')) return;
    e.preventDefault();
    e.stopPropagation();
    /* 专业 NLE 约定：普通滚轮 = 垂直滚动轨道；Ctrl 滚轮 = 缩放；Shift 滚轮 = 横向滚动。
       之前普通滚轮被吞成缩放，" 上下滚动没用 " 就是这么来的。 */
    if(!e.ctrlKey && !e.metaKey){
      if(e.altKey) return;
      tracks.scrollTop += e.deltaY;
      return;
    }
    if(e.shiftKey){ tracks.scrollLeft += e.deltaY; syncScroll(); return; }
    var next = zoomClamp(pxPerTickScale * (e.deltaY < 0 ? 1.15 : 1 / 1.15));
    if(Math.abs(next - pxPerTickScale) < 0.0001) return;
    var rect = tracks.getBoundingClientRect();
    var viewX = e.clientX - rect.left;
    var tickAt = Math.max(0, (viewX + tracks.scrollLeft - TL_HEAD_W) / clipPxPerTick());
    pxPerTickScale = next;
    renderTimeline(window.bbsState);
    if(typeof updateZoomLabel === 'function') updateZoomLabel();
    if(typeof syncZoomSlider === 'function') syncZoomSlider();
    tracks.scrollLeft = Math.max(0, TL_HEAD_W + tickAt * clipPxPerTick() - viewX);
    syncScroll();
  }, {passive:false});
})();
var __wseg = document.getElementById('wsSeg');
if(__wseg){ __wseg.querySelectorAll('button').forEach(function(b){ b.onclick = function(){ applyWorkspace(b.getAttribute('data-ws')); }; }); }
var __wr = document.getElementById('wsReset');
if(__wr) __wr.onclick = function(){ applyWorkspace(null); };
var __cpi = document.getElementById('cpInput');
if(__cpi){
  __cpi.oninput = function(){ __cpIdx = 0; renderCmdList(__cpi.value); };
  __cpi.onkeydown = function(e){
    var cmds = currentCmdList(__cpi.value);
    if(e.key === 'ArrowDown'){ e.preventDefault(); __cpIdx = Math.min(cmds.length-1, __cpIdx+1); renderCmdList(__cpi.value); }
    else if(e.key === 'ArrowUp'){ e.preventDefault(); __cpIdx = Math.max(0, __cpIdx-1); renderCmdList(__cpi.value); }
    else if(e.key === 'Enter'){ e.preventDefault(); var cmds2=currentCmdList(__cpi.value); if(cmds2[__cpIdx]) execCmd(cmds2[__cpIdx]); }
    else if(e.key === 'Escape'){ e.preventDefault(); closeCmdPalette(); }
  };
}
document.getElementById('cmdPalette').addEventListener('click', function(e){ if(e.target === this) closeCmdPalette(); });

/* ===== 时间轴总览条（Premiere navigator：全时长缩略 + 点击跳转） ===== */
function renderOverview(s){
  var ov = document.getElementById('tlOverview'); if(!ov) return;
  var dur = Math.max(s.duration || 0, 1);
  ov.innerHTML = '';
  var clips = [];
  (s.tracks || []).forEach(function(t){ (t.clips || []).forEach(function(c){ clips.push(c); }); });
  if(s.clips) s.clips.forEach(function(c){ clips.push(c); });
  clips.forEach(function(c){
    var b = document.createElement('div'); b.className = 'tl-ov-clip';
    b.style.left = (Math.max(0, c.tick || 0) / dur * 100) + '%';
    b.style.width = (Math.max(2, (c.duration || 1)) / dur * 100) + '%';
    ov.appendChild(b);
  });
  var ph = document.createElement('div'); ph.className = 'tl-ov-ph'; ph.style.left = ((s.cursor || 0) / dur * 100) + '%'; ov.appendChild(ph);
}
(function(){
  var ov = document.getElementById('tlOverview');
  if(ov) ov.addEventListener('click', function(e){
    var s = window.bbsState || {}; var dur = s.duration || 0; if(!dur) return;
    var rect = ov.getBoundingClientRect(); var pct = Math.max(0, Math.min(1, (e.clientX - rect.left) / rect.width));
    send('setCursor', { tick: Math.round(pct * dur) });
  });
})();

/* 初始化：恢复工作区、刷新缩放标签、启动 tooltip、面板最大化 */
(function(){
  var ws = localStorage.getItem('bbs_workspace');
  if(ws) applyWorkspace(ws);
  updateZoomLabel();
  initTooltips();
  /* 面板最大化（Premiere/FCP 式单面板展开） */
  function applyPanelMax(){
    var m = localStorage.getItem('bbs_pmax') || 'none';
    var ed = document.querySelector('.editor'); if(ed) ed.setAttribute('data-pmax', m);
    ['asset','view','tl'].forEach(function(w){
      var b = document.getElementById('btnMax' + w.charAt(0).toUpperCase() + w.slice(1));
      if(b) b.classList.toggle('active', m === w);
    });
  }
  function togglePanelMax(w){ var cur = localStorage.getItem('bbs_pmax') || 'none'; var next = (cur === w) ? 'none' : w; try{ localStorage.setItem('bbs_pmax', next); }catch(e){} applyPanelMax(); }
  ['asset','view','tl'].forEach(function(w){
    var b = document.getElementById('btnMax' + w.charAt(0).toUpperCase() + w.slice(1));
    if(b) b.onclick = function(){ togglePanelMax(w); };
  });
  applyPanelMax();
})();
dropView.addEventListener('dragenter', function(){ dropView.classList.add('drag-over'); });
dropView.addEventListener('dragleave', function(){ dropView.classList.remove('drag-over'); });
dropView.addEventListener('drop', function(e){
  dropView.classList.remove('drag-over');
  var raw = e.dataTransfer.getData('text/plain');
  if(!raw) return;
  var i = raw.indexOf(':');
  if(i < 0) return;
  var type = raw.substring(0, i), id = raw.substring(i + 1);
  if(type === 'character'){ selectedChar = parseInt(id); }
  send('addToCurrent', { type: type, id: id });
  toast(S('toast.addedScene') + type + ' #' + id);
});

/* 时间轴轨道：统一通过自定义拖拽(customDrag)落点，移除原生 drop 监听避免双触发 */
var tracksEl = document.getElementById('tracks');
function resolveTargetTrack(y){
  var rows = tracksEl.querySelectorAll('.track-row');
  if(!rows || !rows.length) return null;
  var best = null, bestD = Infinity;
  for(var k = 0; k < rows.length; k++){
    var r = rows[k].getBoundingClientRect();
    if(y >= r.top && y <= r.bottom){
      return { el: rows[k], kind: rows[k].dataset.kind, replayIndex: rows[k].dataset.replayIndex, replayId: rows[k].dataset.replayId };
    }
    var cy = (r.top + r.bottom) / 2, d = Math.abs(y - cy);
    if(d < bestD){ bestD = d; best = { el: rows[k], kind: rows[k].dataset.kind, replayIndex: rows[k].dataset.replayIndex, replayId: rows[k].dataset.replayId }; }
  }
  return best;
}
/* 拖素材进时间轴时，根据落点 Y 算出「应当插到哪条 replay 轨之前」：
   - 落在某条 replay 轨的垂直中线之上 → 插到它前面（即它上面的间隙）
   - 落在所有 replay 轨下方 → 返回 ''（Java 端追加到末尾，视觉上在 audio 轨之上）
   配合 showTrackPreview 的预览插位，做到「拖到两个图层之间 → 在那里新建轨」（必剪手感）。 */
function resolveDropBefore(y){
  var reps = Array.prototype.slice.call(tracksEl.querySelectorAll('.track-row[data-kind="replay"]:not(.track-preview)'));
  for(var i = 0; i < reps.length; i++){
    var r = reps[i].getBoundingClientRect();
    if(y < r.top + r.height / 2) return reps[i].dataset.replayId || '';
  }
  return '';
}

function clearDropHighlights(){
  var rows = tracksEl.querySelectorAll('.track-row');
  for(var k = 0; k < rows.length; k++){ rows[k].classList.remove('drop-target', 'drop-target-invalid', 'drop-target-camera'); }
  tracksEl.classList.remove('drop-target-create');
}

/* A: live "preview track" shown while dragging an asset over the timeline, so the
   user sees exactly where a new track will be created before dropping. */
var previewTrackEl = null;
function labelForType(t){
  if(t === 'camera') return S('bin.camera');
  if(t === 'particle') return S('bin.particle');
  if(t === 'item') return S('bin.item');
  if(t === 'entity') return S('bin.entity');
  return S('bin.character');
}
function showTrackPreview(type, y){
  if(!previewTrackEl){
    previewTrackEl = document.createElement('div');
    previewTrackEl.className = 'track-row track-preview';
    var lab = document.createElement('span'); lab.className = 'track-label';
    previewTrackEl.appendChild(lab);
  }
  var lab = previewTrackEl.querySelector('.track-label');
  lab.textContent = S('track.previewPrefix') + labelForType(type);
  /* 预览插位只对 replay 轨生效：素材落点总是新建/插入 replay 轨，与 resolveDropBefore 一致 */
  var rows = Array.prototype.slice.call(tracksEl.querySelectorAll('.track-row[data-kind="replay"]:not(.track-preview)'));
  var before = null;
  for(var i = 0; i < rows.length; i++){
    var r = rows[i].getBoundingClientRect();
    if(y < r.top + r.height / 2){ before = rows[i]; break; }
  }
  if(before) tracksEl.insertBefore(previewTrackEl, before);
  else tracksEl.appendChild(previewTrackEl);
}
function hideTrackPreview(){ if(previewTrackEl && previewTrackEl.parentNode){ previewTrackEl.parentNode.removeChild(previewTrackEl); } }

/* B: drag a clip block to move it, or drag its edges to resize duration. */
var clipDrag = null;
function clipPxPerTick(){ var s = window.bbsState || {}; return pxPerTickOf(s.duration || 0, tracks.clientWidth); }
/* B2: real snapping. Snap targets (tick positions) come from markers, every other
 * clip's left/right edge, and the playhead. The dragged clip is excluded by id so
 * it never snaps to its own edges. */
function clipSnapCandidates(excludeId){
  var s = window.bbsState || {};
  var cand = [];
  (s.markers || []).forEach(function(m){ cand.push(m); });
  if(typeof s.cursor === 'number') cand.push(s.cursor);
  function addFrom(list){ (list || []).forEach(function(c){
    if(c.id === excludeId) return;
    if(typeof c.tick === 'number'){ cand.push(c.tick); if(typeof c.duration === 'number') cand.push(c.tick + c.duration); }
  }); }
  addFrom(s.clips);
  (s.tracks || []).forEach(function(t){ addFrom(t.clips); });
  return cand;
}
function snapTicks(cands, value, thr){
  var best = value, bestD = thr + 0.0001;
  for(var i = 0; i < cands.length; i++){
    var d = Math.abs(cands[i] - value);
    if(d <= thr && d < bestD){ bestD = d; best = cands[i]; }
  }
  return best;
}
/* 成熟剪辑逻辑（对标 Premiere / 剪映 / OpenVideo）：同轨剪辑**不许重叠** ——
   拖动与裁剪都夹到邻居之间，夹不下就整段回退；最小时长 1 帧。 */
function clipSiblings(cid, rowKind, rowId){
  var s = window.bbsState || {}, out = [];
  function add(list){
    (list || []).forEach(function(c){
      if(c && c.id !== cid && typeof c.tick === 'number' && typeof c.duration === 'number') out.push(c);
    });
  }
  if(rowKind === 'replay'){ (s.tracks || []).forEach(function(t){ if(!rowId || t.id === rowId) add(t.clips); }); }
  else add(s.clips);
  return out;
}
function clipOverlaps(c, sibs){
  var a0 = c.tick, a1 = c.tick + c.duration;
  for(var i = 0; i < sibs.length; i++){
    var o = sibs[i], b0 = o.tick, b1 = o.tick + o.duration;
    if(a0 < b1 - 0.0001 && b0 < a1 - 0.0001) return true;
  }
  return false;
}
function clipClampToNeighbours(c, sibs, mode){
  var MIN = 1;
  if(mode === 'resize-r'){
    var lim = Infinity;
    sibs.forEach(function(o){ if(o.tick > c.tick) lim = Math.min(lim, o.tick); });
    if(lim < Infinity) c.duration = Math.min(c.duration, lim - c.tick);
  } else if(mode === 'resize-l'){
    var left = 0;
    sibs.forEach(function(o){ var e = o.tick + o.duration; if(e <= c.tick + c.duration - MIN) left = Math.max(left, e); });
    var back = Math.max(0, left - c.tick);
    c.tick += back; c.duration -= back;
  } else {
    var prevEnd = 0, nextStart = Infinity;
    sibs.forEach(function(o){
      var e = o.tick + o.duration;
      if(e <= c.tick + 0.0001) prevEnd = Math.max(prevEnd, e);
      else if(o.tick >= c.tick + c.duration - 0.0001) nextStart = Math.min(nextStart, o.tick);
    });
    if(nextStart < Infinity) c.tick = Math.min(c.tick, nextStart - c.duration);
    if(prevEnd > 0) c.tick = Math.max(c.tick, prevEnd);
  }
  c.tick = Math.max(0, Math.round(c.tick));
  c.duration = Math.max(MIN, Math.round(c.duration));
}
function startClipDrag(e, cl, blk, mode){
  if(e.button !== 0) return;
  e.stopPropagation(); e.preventDefault();
  var rowEl = blk.parentNode;
  var rid = (rowEl && rowEl.dataset) ? rowEl.dataset.replayId : '';
  var locked = false;
  var s0 = window.bbsState || {};
  (s0.tracks || []).forEach(function(t){ if(t.id === rid) locked = !!t.locked; });
  if(locked) toast('轨道已锁定，禁止拖动剪辑', true);
  /* 组拖动：多选状态下拖其中一个，整组水平平移、保持各自轨道（Premiere 惯例，不换轨） */
  var grp = null;
  if(mode === 'move' && !locked && selectedClips.has(cl.id) && selectedClips.size > 1){
    grp = [];
    document.querySelectorAll('#tracks .clip-block[data-id]').forEach(function(b){
      var id2 = b.dataset.id;
      if(!selectedClips.has(id2)) return;
      var st2 = clipStateById(id2);
      if(st2) grp.push({ cl: st2.clip, blk: b, origTick: st2.clip.tick });
    });
    if(grp.length < 2) grp = null;
  }
  clipDrag = { mode: mode, cl: cl, blk: blk, sx: e.clientX, sy: e.clientY, origTick: cl.tick, origDur: cl.duration, moved: false, locked: locked, rowId: rid, group: grp,
    rowKind: (blk.parentNode && blk.parentNode.dataset && blk.parentNode.dataset.kind) ? blk.parentNode.dataset.kind : 'replay' };
  document.addEventListener('mousemove', clipDragMove);
  document.addEventListener('mouseup', clipDragUp);
}
function clipDragMove(e){
  if(!clipDrag) return;
  if(clipDrag.locked) return;
  var px = clipPxPerTick();
  clipDrag._lx = e.clientX; clipDrag._ly = e.clientY;
  var dt = Math.round((e.clientX - clipDrag.sx) / px);
  if(Math.abs(e.clientX - clipDrag.sx) > 3) clipDrag.moved = true;
  var c = clipDrag.cl;
  if(clipDrag.mode === 'move'){
    c.tick = Math.max(0, clipDrag.origTick + dt);
  } else if(clipDrag.mode === 'resize-r'){
    c.duration = Math.max(1, clipDrag.origDur + dt);
  } else if(clipDrag.mode === 'resize-l'){
    var nd = Math.max(1, clipDrag.origDur - dt);
    c.tick = Math.max(0, clipDrag.origTick + (clipDrag.origDur - nd));
    c.duration = nd;
  }
  /* B2: real snapping — when enabled, snap the dragged edge to markers / other
   * clip edges / playhead within a pixel threshold, and show a snap line. */
  var snapLine = document.getElementById('snapLine');
  var snappedAt = -1;
  if(snapEnabled){
    var thr = Math.max(1, Math.round(8 / px));
    var cand = clipSnapCandidates(c.id);
    if(clipDrag.mode === 'resize-r'){
      var re = c.tick + c.duration;
      var sre = snapTicks(cand, re, thr);
      if(sre !== re){ c.duration = Math.max(1, sre - c.tick); snappedAt = sre; }
    } else {
      var le = c.tick;
      var sle = snapTicks(cand, le, thr);
      if(sle !== le){ c.tick = sle; snappedAt = sle; }
    }
  }
  if(snapLine){ if(snappedAt >= 0){ snapLine.style.left = tickToPx(snappedAt, px) + 'px'; snapLine.style.display = 'block'; } else { snapLine.style.display = 'none'; } }
  /* 夹到邻居之间 + 最小时长；夹不下（会重叠）就整段回退 */
  var sibs = clipSiblings(c.id, clipDrag.rowKind, clipDrag.rowId);
  clipClampToNeighbours(c, sibs, clipDrag.mode);
  if(clipOverlaps(c, sibs)){
    c.tick = clipDrag.origTick;
    c.duration = clipDrag.origDur;
    if(!clipDrag.blocked && typeof toast === 'function'){ clipDrag.blocked = true; toast('放不下：会和相邻剪辑重叠', true); }
  }
  var b = clipDrag.blk;
  b.style.left = tickToPx(c.tick, px) + 'px';
  b.style.width = Math.max(20, c.duration * px) + 'px';
  /* 组员：统一 dt 平移（主块被 clamp 回退也不连坐，保持拖动跟手） */
  if(clipDrag.group && clipDrag.mode === 'move'){
    clipDrag.group.forEach(function(g){
      if(g.cl === c) return;
      g.cl.tick = Math.max(0, g.origTick + dt);
      g.blk.style.left = tickToPx(g.cl.tick, px) + 'px';
    });
  }
  /* B2: a moving clip shows the same lane preview the asset box shows, so the
     drop row is visible on every drag path that can reorder the timeline.
     Resizing never changes lanes, so it must not draw a drop row. */
  if(clipDrag.mode === 'move'){
    if(withinRect(tracksEl, e.clientX, e.clientY)) showTrackPreview(clipDrag.rowKind, e.clientY);
    else hideTrackPreview();
  }
}
function clipDragUp(){
  document.removeEventListener('mousemove', clipDragMove);
  document.removeEventListener('mouseup', clipDragUp);
  hideTrackPreview();
  var sl = document.getElementById('snapLine'); if(sl) sl.style.display = 'none';
  if(clipDrag && clipDrag.moved){
    var c = clipDrag.cl;
    if(clipDrag.mode === 'move'){
      if(clipDrag.group){
        /* 组拖：整组水平平移、保持各自轨道，不换轨（PR 惯例）；只发 tick 真变了的 */
        var moves = clipDrag.group
          .filter(function(g){ return Math.round(g.cl.tick) !== Math.round(g.origTick); })
          .map(function(g){ return { id: g.cl.id, tick: Math.max(0, Math.round(g.cl.tick)) }; });
        if(moves.length) send('moveClips', { moves: moves });
      } else {
        /* 换轨：指针命中的目标行与拖动起始行不同时带 replayId，
           否则只改 tick，条子留在原轨（"拖进去找不到条子" 的根因）。 */
        var targetRow = document.elementFromPoint(clipDrag._lx, clipDrag._ly);
        targetRow = targetRow && targetRow.closest ? targetRow.closest('[data-replay-id]') : null;
        var targetId = targetRow ? (targetRow.dataset.replayId || '') : '';
        var startId = clipDrag.rowId || '';
        send('moveClip', { id: c.id, tick: c.tick, replayId: (targetId && targetId !== startId) ? targetId : '' });
      }
    }
    else send('resizeClip', { id: c.id, tick: c.tick, duration: c.duration });
  }
  clipDrag = null;
}

/* v3: drag / resize a leash clip on the timeline. Move shifts the whole window;
   resize-l / resize-r change only the start / end tick. On release the new window
   is persisted via leashSetWindow. */
var leashDrag = null;
function startLeashClipDrag(e, replayId, blk, mode){
  if(e.button !== 0) return;
  e.stopPropagation(); e.preventDefault();
  leashDrag = { mode: mode, replayId: replayId, blk: blk, sx: e.clientX,
    start: blk._ls, end: blk._le, curStart: blk._ls, curEnd: blk._le, moved: false };
  document.addEventListener('mousemove', leashDragMove);
  document.addEventListener('mouseup', leashDragUp);
}
function leashDragMove(e){
  if(!leashDrag) return;
  var px = clipPxPerTick();
  var dt = Math.round((e.clientX - leashDrag.sx) / px);
  if(Math.abs(e.clientX - leashDrag.sx) > 3) leashDrag.moved = true;
  var s = leashDrag.start, en = leashDrag.end;
  if(leashDrag.mode === 'move'){ s = leashDrag.start + dt; en = leashDrag.end + dt; }
  else if(leashDrag.mode === 'resize-l'){ s = Math.min(leashDrag.start + dt, leashDrag.end - 1); }
  else if(leashDrag.mode === 'resize-r'){ en = Math.max(leashDrag.end + dt, leashDrag.start + 1); }
  s = Math.max(0, s); en = Math.max(0, en);
  leashDrag.curStart = s; leashDrag.curEnd = en;
  leashDrag.blk._ls = s; leashDrag.blk._le = en;
  leashDrag.blk.style.left = tickToPx(s, px) + 'px';
  leashDrag.blk.style.width = Math.max(20, (en - s) * px) + 'px';
}
function leashDragUp(){
  document.removeEventListener('mousemove', leashDragMove);
  document.removeEventListener('mouseup', leashDragUp);
  if(leashDrag && leashDrag.moved){
    send('leashSetWindow', { replayId: leashDrag.replayId, startTick: leashDrag.curStart, endTick: leashDrag.curEnd });
  }
  leashDrag = null;
}

/* Render existing leash clips onto their replay lanes. Only windowed links
   (startTick/endTick >= 0) appear on the timeline; always-active links are shown
   only in the leash panel. */
function renderLeashClips(s){
  var leash = s.leash;
  if(!leash || !leash.links || !leash.links.length) return;
  var dur = Math.max(s.duration || 0, 1);
  var px = pxPerTickOf(dur, tracks.clientWidth);
  leash.links.forEach(function(link){
    if(link.startTick < 0 || link.endTick < 0) return;
    var row = tracks.querySelector('.track-row[data-replay-id="' + cssEscape(link.leashedReplayId) + '"]');
    if(!row) return;
    var s0 = Math.min(link.startTick, link.endTick);
    var e0 = Math.max(link.startTick, link.endTick);
    var rows = tracks.querySelectorAll('.track-row');
    var row = null;
    for(var ri = 0; ri < rows.length; ri++){
      if(rows[ri].dataset && rows[ri].dataset.replayId === link.leashedReplayId){ row = rows[ri]; break; }
    }
    if(!row) return;
    var blk = document.createElement('div');
    blk.className = 'clip-block leash-clip';
    blk._ls = s0; blk._le = e0;
    blk.style.left = tickToPx(s0, px) + 'px';
    blk.style.width = Math.max(20, (e0 - s0) * px) + 'px';
    blk.textContent = '🔗';
    blk.title = '拴绳片段';
    blk.addEventListener('mousedown', function(e){ if(e.button !== 0) return; startLeashClipDrag(e, link.leashedReplayId, blk, 'move'); });
    var _hl = document.createElement('div'); _hl.className = 'clip-handle clip-handle-l';
    _hl.addEventListener('mousedown', function(e){ if(e.button !== 0) return; startLeashClipDrag(e, link.leashedReplayId, blk, 'resize-l'); });
    var _hr = document.createElement('div'); _hr.className = 'clip-handle clip-handle-r';
    _hr.addEventListener('mousedown', function(e){ if(e.button !== 0) return; startLeashClipDrag(e, link.leashedReplayId, blk, 'resize-r'); });
    blk.appendChild(_hl); blk.appendChild(_hr);
    blk.oncontextmenu = function(e){
      e.preventDefault(); e.stopPropagation();
      send('leashUnbind', { replayId: link.leashedReplayId });
    };
    row.appendChild(blk);
  });
}
function updateDropHighlight(e){
  clearDropHighlights();
  if(!customDrag) return;
  var type = customDrag.type;
  var placeable = (type === 'camera' || type === 'group' || type === 'character' || type === 'entity' || type === 'particle' || type === 'item' || type === 'replay');
  if(!placeable) return;
  if(!withinRect(tracksEl, e.clientX, e.clientY)){ hideTrackPreview(); return; }
  showTrackPreview(type, e.clientY);
  var tgt = resolveTargetTrack(e.clientY);
  if(!tgt) return;
  /* ⑤ 相机拖到相机轨：专属闪烁/阴显高亮 */
  if(type === 'camera'){
    if(tgt.kind === 'camera') tgt.el.classList.add('drop-target-camera');
    else tgt.el.classList.add('drop-target-invalid');
    return;
  }
  /* group / replay：仅落在 replay 轨合法 */
  if(type === 'group' || type === 'replay'){
    if(tgt.kind === 'replay') tgt.el.classList.add('drop-target');
    else tgt.el.classList.add('drop-target-invalid');
    return;
  }
  /* character/entity/particle/item：落在时间轴任意处都会 复用闲置轨 / 新建轨，恒为合法
     ④ 无任何 replay 轨时 → 在 #tracks 上预览"将新建轨道" */
  var hasRep = (window.bbsState.tracks||[]).some(function(t){ return t.kind==='replay'; });
  if(!hasRep) tracksEl.classList.add('drop-target-create');
  else if(tgt.kind === 'replay') tgt.el.classList.add('drop-target');
}

/* 时间轴：鼠标点击/拖拽定位播放头（CEF 下不用原生 DnD） */
function tlSeek(e){ var s=window.bbsState||{}; var dur=s.duration||0; var w=tracks.clientWidth; var px=pxPerTickOf(dur,w); var x=e.clientX-tracks.getBoundingClientRect().left; var tick=Math.max(0,Math.round(pxToTick(x, px))); send('setCursor',{tick:tick}); }
var tlSeeking=false;
ruler.addEventListener('mousedown', function(e){ tlSeeking=true; tlSeek(e); e.preventDefault(); });
tracks.addEventListener('mousedown', function(e){
  /* v3: while picking the leashed target, a click on a replay lane selects it */
  var st = window.bbsState || {};
  if(st.leash && st.leash.tool && st.leash.mode === 'pickTarget'){
    var row = e.target;
    while(row && row !== tracks && !(row.classList && row.classList.contains('track-row'))) row = row.parentNode;
    if(row && row.dataset && row.dataset.replayId){
      e.preventDefault(); e.stopPropagation();
      send('leashPickTarget', { replayId: row.dataset.replayId });
      return;
    }
  }
  if(e.target&&e.target.classList.contains('clip-block')) return;
  /* 场景属性轨空白有自己的单击手势（打关键帧），不进框选 */
  var prow = e.target.closest ? e.target.closest('.track-row.kind-props') : null;
  if(prow) return;
  if(e.button !== 0){ tlSeeking=true; tlSeek(e); e.preventDefault(); return; }
  /* 空白按下：先不 seek —— 拖出 5px 切成框选（Premiere 惯例），松手没动 = 单击定位播放头。
     原行为是按下即 seek 并跟手连拖，和框选手势互斥，挪到 mouseup 里兜底。 */
  tlMarqueePress = { x: e.clientX, y: e.clientY, ctrl: e.ctrlKey || e.metaKey };
  e.preventDefault();
});
document.addEventListener('mousemove', function(e){ if(tlSeeking) tlSeek(e); });
document.addEventListener('mouseup', function(){ tlSeeking=false; });

/* ===== 时间轴框选（Premiere 惯例）：空白处拖出矩形，相交片段全选 =====
   按下不立即 seek：拖出 5px 升级成框选；松手没动 = 单击定位播放头（原手势保留）。 */
var tlMarqueePress = null;   /* 按下待定 */
var tlMarqueeBox = null;     /* 激活中的框选 */
function tlMarqueeEl(){
  var el = document.getElementById('tlMarquee');
  if(!el){ el = document.createElement('div'); el.id = 'tlMarquee'; el.className = 'tl-marquee'; document.body.appendChild(el); }
  return el;
}
function clipStateById(id){
  var s = window.bbsState || {}, out = null;
  (s.tracks || []).forEach(function(t){ (t.clips || []).forEach(function(c){ if(c.id === id) out = { clip: c, track: t }; }); });
  (s.clips || []).forEach(function(c){ if(c.id === id) out = { clip: c, track: null }; });
  return out;
}
function tlMarqueeStart(press, e){
  tlMarqueeBox = { x0: press.x, y0: press.y, x1: e.clientX, y1: e.clientY, ctrl: press.ctrl };
  /* 同一次按下可能已被别的手势占用（拖行标签 ghost）——激活框选时杀掉 */
  if(customDrag){ if(customDrag.ghost) customDrag.ghost.remove(); customDrag = null; clearDropHighlights(); }
  tlSeeking = false;
  tlMarqueeMove(e);
}
function tlMarqueeMove(e){
  if(!tlMarqueeBox) return;
  tlMarqueeBox.x1 = e.clientX; tlMarqueeBox.y1 = e.clientY;
  var el = tlMarqueeEl();
  el.style.display = 'block';
  el.style.left = Math.min(tlMarqueeBox.x0, tlMarqueeBox.x1) + 'px';
  el.style.top = Math.min(tlMarqueeBox.y0, tlMarqueeBox.y1) + 'px';
  el.style.width = Math.abs(tlMarqueeBox.x1 - tlMarqueeBox.x0) + 'px';
  el.style.height = Math.abs(tlMarqueeBox.y1 - tlMarqueeBox.y0) + 'px';
}
function tlMarqueeEnd(){
  var b = tlMarqueeBox; tlMarqueeBox = null;
  var el = document.getElementById('tlMarquee'); if(el) el.style.display = 'none';
  if(!b) return;
  var rect = { left: Math.min(b.x0,b.x1), right: Math.max(b.x0,b.x1), top: Math.min(b.y0,b.y1), bottom: Math.max(b.y0,b.y1) };
  var hit = [];
  document.querySelectorAll('#tracks .clip-block[data-id]').forEach(function(blk){
    var r = blk.getBoundingClientRect();
    if(r.left < rect.right && r.right > rect.left && r.top < rect.bottom && r.bottom > rect.top) hit.push(blk.dataset.id);
  });
  if(!b.ctrl) selectedClips.clear();
  hit.forEach(function(id){ selectedClips.add(id); });
  if(window.renderInspector) renderInspector();
  renderTimeline(window.bbsState || {});
  if(hit.length) toast('已框选 ' + hit.length + ' 个片段：A 对齐播放头 · Delete 删除 · 拖动任意选中块整体移动');
}
document.addEventListener('mousemove', function(e){
  if(tlMarqueePress && !tlMarqueeBox){
    if(Math.abs(e.clientX - tlMarqueePress.x) > 5 || Math.abs(e.clientY - tlMarqueePress.y) > 5){
      var p = tlMarqueePress; tlMarqueePress = null; tlMarqueeStart(p, e);
    }
    return;
  }
  if(tlMarqueeBox) tlMarqueeMove(e);
});
document.addEventListener('mouseup', function(e){
  if(tlMarqueePress){ tlSeek(e); tlMarqueePress = null; }   /* 没拖动 = 单击空白定位播放头 */
  if(tlMarqueeBox) tlMarqueeEnd();
});

/* 自定义拖拽放置：素材箱 → 画布 / 时间轴（替代不可靠的原生 DnD） */
var customDrag=null;
function withinRect(el,x,y){ if(!el) return false; var r=el.getBoundingClientRect(); return x>=r.left&&x<=r.right&&y>=r.top&&y<=r.bottom; }
function moveGhost(e){ if(customDrag&&customDrag.ghost){ customDrag.ghost.style.left=(e.clientX+10)+'px'; customDrag.ghost.style.top=(e.clientY+10)+'px'; if(Math.abs(e.clientX-customDrag.sx)+Math.abs(e.clientY-customDrag.sy)>4) customDrag.moved=true; } var vp=document.getElementById('mainViewport'); if(vp) vp.classList.toggle('drag-over', withinRect(vp,e.clientX,e.clientY)); updateDropHighlight(e); }
function startCustomDrag(e,type,id){ if(e.button!==0) return; customDrag={type:type,id:id,sx:e.clientX,sy:e.clientY,moved:false}; var g=document.createElement('div'); g.textContent=type+' #'+id; g.style.cssText='position:fixed;pointer-events:none;z-index:99999;background:#2367ac;color:#fff;padding:4px 8px;border-radius:3px;font-size:12px;'; document.body.appendChild(g); customDrag.ghost=g; moveGhost(e); e.preventDefault(); }
document.addEventListener('mousemove', function(e){ if(customDrag){ moveGhost(e); } });
document.addEventListener('mouseup', function(e){ if(!customDrag) return; var type=customDrag.type, id=customDrag.id, moved=customDrag.moved; if(customDrag.ghost) customDrag.ghost.remove(); var vp=document.getElementById('mainViewport'); if(vp) vp.classList.remove('drag-over'); customDrag=null; clearDropHighlights(); hideTrackPreview(); if(!moved) return; /* 纯点击：交给素材项自身 onclick，避免误报 */ var s=window.bbsState||{}; var tr=document.getElementById('tracks'); if(withinRect(vp,e.clientX,e.clientY)){ if(type==='group'){ toast(S('toast.dragGroupToAction'), true); } else { if(type==='character'){ selectedChar=replayIndexById(id); } send('addToCurrent',{type:type,id:id}); toast(S('toast.addedScene')+type+' #'+id); } } else if(withinRect(tr,e.clientX,e.clientY)){ var tgt=resolveTargetTrack(e.clientY); var dur=s.duration||0, w=tr.clientWidth, px=pxPerTickOf(dur,w); var x=e.clientX-tr.getBoundingClientRect().left; var tick=Math.max(0,Math.round(pxToTick(x, px))); if(!isFinite(tick)) tick=0; var tgtId=(tgt?tgt.replayId:''); if(type==='audio'){
      if(!tgt || tgt.kind!=='audio'){ toast('请拖到底部音频轨', true); }
      else {
        var adur = Math.min(1200, Math.max(20, (s.duration || 120) - tick));
        send('audioAddClip', { file:id, tick:tick, duration:adur });
        toast('已添加音频 ' + id + ' @ tick ' + tick);
      }
    } else if(type==='camera'){ if(!tgt||tgt.kind!=='camera'){ toast(S('toast.cameraToCameraTrack'), true); } else { send('dropCamera',{id:id,tick:tick}); toast(S('toast.cameraTimeline')+id+' @ tick '+tick); } } else if(type==='group'){ if(!tgt||tgt.kind!=='replay'){ toast(S('toast.dropGroupToAction'), true); } else { send('addActionGroup',{id:id, replayId:tgtId, tick:tick}); toast(S('toast.groupTimeline')+id); } } else if(type==='character'||type==='entity'||type==='particle'||type==='item'){ /* 必剪手感：拖到两个图层之间 → 在那个间隙新建/插入轨（落点由 resolveDropBefore 决定） */ var before = resolveDropBefore(e.clientY); var placed=(s.tracks||[]).some(function(t){ return t.kind==='replay' && t.id===id; }); if(placed){ send('dropActor',{replayId:id, targetReplayId:before}); } else { send('placeActor',{replayId:id, targetReplayId:before}); } toast(S('toast.placeReorder')+type+' #'+id); } else if(type==='actordef'){ send('useActorDef', { id: id }); } else if(type==='itemdef'){ send('useItemDef', { id: id }); } else if(type==='replay'){ if(!tgt||tgt.kind!=='replay'){ toast(S('toast.trackToCharTrack'), true); } else { send('reorderTrack', { replayId:id, targetReplayId:tgtId }); toast(S('toast.reorderTrack')+type+' #'+id); } } else { toast(S('toast.invalidDragType'), true); } } else { toast(S('toast.invalidPosition'), true); } });

/* 空格键播放/暂停 */
document.addEventListener('keydown', function(e){
  if(e.key === 'Escape'){ hideMenus(); closeCmdPalette(); var tm = document.getElementById('tutModal'); if(tm) tm.classList.remove('show'); if(!document.querySelector('.modal-mask.show, #tutModal.show, .cmd-palette.show')){ send('closeEditor'); } return; }
  /* Esc 二段语义：没有浮层可关时 = 退出编辑器回 Dashboard（泠沨定稿）。 */
  /* 命令面板优先：Ctrl+K 任意处开关（含输入态） */
  if((e.ctrlKey || e.metaKey) && (e.key === 'k' || e.key === 'K')){ e.preventDefault(); var cp = document.getElementById('cmdPalette'); if(cp && cp.classList.contains('show')) closeCmdPalette(); else openCmdPalette(); return; }
  /* Ctrl+S：保存当前作品（拦截浏览器原生保存对话框） */
  if((e.ctrlKey || e.metaKey) && (e.key === 's' || e.key === 'S')){ e.preventDefault(); send('save'); return; }
  var t = e.target;
  var typing = t && (t.tagName === 'INPUT' || t.tagName === 'TEXTAREA' || t.isContentEditable);
  if(typing) return;
  if(e.code === 'Space'){ e.preventDefault(); send('togglePlay'); return; }
  if(e.code === 'ArrowLeft'){ e.preventDefault(); var sl = window.bbsState || {}; send('setCursor', { tick: Math.max(0, (sl.cursor || 0) - 1) }); return; }
  if(e.code === 'ArrowRight'){ e.preventDefault(); var sr = window.bbsState || {}; send('setCursor', { tick: (sr.cursor || 0) + 1 }); return; }
  if(e.code === 'Home'){ e.preventDefault(); send('setCursor', { tick: 0 }); return; }
  if(e.code === 'End'){ e.preventDefault(); var se = window.bbsState || {}; send('setCursor', { tick: se.duration || 0 }); return; }
  if(e.key === '=' || e.key === '+'){ e.preventDefault(); pxPerTickScale = zoomClamp(pxPerTickScale * 1.25); renderTimeline(window.bbsState); updateZoomLabel(); return; }
  if(e.key === '-' || e.key === '_'){ e.preventDefault(); pxPerTickScale = zoomClamp(pxPerTickScale / 1.25); renderTimeline(window.bbsState); updateZoomLabel(); return; }
  if(e.key === 'm' || e.key === 'M'){ e.preventDefault(); addMarker(); return; }
  /* A：把选中的片段对齐到播放头（同轨多个按原顺序首尾相接，避免互相重叠） */
  if((e.key === 'a' || e.key === 'A') && selectedClips && selectedClips.size > 0){
    e.preventDefault();
    var sc = window.bbsState || {}, cur = sc.cursor || 0;
    var byTrack = {};
    Array.from(selectedClips).forEach(function(id){
      var st2 = clipStateById(id); if(!st2) return;
      var tk = st2.track ? st2.track.id : '_loose_';
      (byTrack[tk] = byTrack[tk] || []).push(st2.clip);
    });
    var moves = [], stacked = false;
    Object.keys(byTrack).forEach(function(tk){
      byTrack[tk].sort(function(a,b){ return a.tick - b.tick; });
      if(byTrack[tk].length > 1) stacked = true;
      var t = cur;
      byTrack[tk].forEach(function(c){ moves.push({ id: c.id, tick: Math.round(t) }); t += (c.duration || 1); });
    });
    if(moves.length){
      send('moveClips', { moves: moves });
      toast('已把 ' + moves.length + ' 个片段对齐到播放头' + (stacked ? '（同轨按原顺序首尾相接）' : ''));
    }
    return;
  }
  if(e.key === 'S' && e.shiftKey){ e.preventDefault(); send('clipOp', { op:'split' }); return; }   /* 在播放头拆分（成熟剪辑通用） */
  if(e.key === 's' || e.key === 'S'){ e.preventDefault(); snapEnabled = !snapEnabled; updateSnapUI(); return; }
  /* t：切换工具栏模式（仅悬浮工具栏 / 中央透明露游玩世界） */
  if(e.key === 't' || e.key === 'T'){ e.preventDefault(); if(window.bbsSetToolbarMode) window.bbsSetToolbarMode(!window.__toolbarMode); return; }
  if(e.key === '?'){ e.preventDefault(); openCmdPalette(); return; }
  if(e.code === 'Delete' || e.code === 'Backspace'){
    var t2 = e.target;
    if(t2 && (t2.tagName === 'INPUT' || t2.tagName === 'TEXTAREA' || t2.isContentEditable)) return;
    if(window.selKf){ send('aeDelKeyframe', { channel: window.selKf.channel, index: window.selKf.index }); window.selKf = null; e.preventDefault(); return; }
    if(selectedClips && selectedClips.size > 0){ send('deleteClips', { ids: Array.from(selectedClips) }); selectedClips.clear(); if(window.renderInspector) renderInspector(); e.preventDefault(); return; }
    var s4 = window.bbsState || {};
    if(s4.focusedCharacter){ requestDeleteReplay(s4.focusedCharacter.id, s4.focusedCharacter.label); e.preventDefault(); return; }
  }
});

/* 预览占位符：只有「场景与序列都没选中」时才提示。
   只要选中了场景或序列，预览区就是有效状态 —— 这一刻里面暂时没有东西，
   也应该画空白，而不是让一句「暂无预览内容」盖在画面正中。 */
function updatePreviewPlaceholder(){
  var ph = document.getElementById('vpPh');
  if(!ph) return;
  var s = window.bbsState || {};
  ph.style.display = (s.activeScene || s.activeSequence) ? 'none' : 'flex';
}

/* 预览刷新循环：只负责占位符显隐与蒙版/拴绳/剪切叠加层重绘 —— 3D 画面不在这一段里画。
   本地预览由网页自己的 WebGL 画布（#glCanvas）绘制；世界 / 形态另有一路 Java PiP，
   渲染在同一个视口矩形（EditorBridge.getPreviewRect()）之上。 */
setInterval(function(){
  updatePreviewPlaceholder();
  drawOverlay();
}, 100);

/* 预览叠加层：蒙版（棋盘格挖空）+ 拴绳辅助线。可见性改为 masked || leash 有内容，
   内部各自绘制；已建成的拴绳由 MC 原版渲染，这里只在未建成时画锚点圆点 / A→B 预览虚线。 */
function drawOverlay(){
  var s = window.bbsState;
  var cv = document.getElementById('vpMask');
  if(!cv) return;
  var p3 = s && s.preview3d;
  var leash = s && s.leash;
  var hasMask = !!(p3 && p3.actors && p3.actors.some(function(a){ return a.masked; }));
  var hasLeash = !!(leash && (leash.tool
    || (leash.anchors && ((leash.anchors.a && leash.anchors.a.valid) || (leash.anchors.b && leash.anchors.b.valid)))
    || (leash.links && leash.links.length)));
  var hasClip = clipShape && clipShape !== 'none';
  if(!hasMask && !hasLeash && !hasClip){
    cv.style.display = 'none';
    return;
  }
  var pose = (p3 && p3.pose) || {x:0,y:60,z:0,yaw:0,pitch:-35};
  var W = cv.clientWidth, H = cv.clientHeight;
  if(!W || !H) return;
  var dpr = window.devicePixelRatio || 1;
  cv.width = Math.floor(W*dpr); cv.height = Math.floor(H*dpr);
  var g = cv.getContext('2d');
  g.setTransform(dpr,0,0,dpr,0,0); g.clearRect(0,0,W,H);
  cv.style.pointerEvents = 'none';
  var yaw = pose.yaw*Math.PI/180, pitch = pose.pitch*Math.PI/180;
  var fx = Math.cos(pitch)*Math.cos(yaw), fy = Math.sin(pitch), fz = Math.cos(pitch)*Math.sin(yaw);
  var eye = [pose.x, pose.y, pose.z];
  function norm(v){ var l = Math.sqrt(v[0]*v[0]+v[1]*v[1]+v[2]*v[2])||1; return [v[0]/l,v[1]/l,v[2]/l]; }
  function cross(a,b){ return [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]]; }
  function dot(a,b){ return a[0]*b[0]+a[1]*b[1]+a[2]*b[2]; }
  var right = norm(cross([fx,fy,fz],[0,1,0]));
  var up = cross(right,[fx,fy,fz]);
  var fov = 60*Math.PI/180, focal = (H/2)/Math.tan(fov/2), cx = W/2, cy = H/2;
  function project(p){
    var d = [p[0]-eye[0], p[1]-eye[1], p[2]-eye[2]];
    var z = dot(d,[fx,fy,fz]); if(z <= 0.05) return null;
    return [cx + dot(d,right)*focal/z, cy - dot(d,up)*focal/z];
  }
  function drawMaskLayer(){
    var any = false;
    (p3.actors||[]).forEach(function(a){
      if(!a.masked) return;
      var P = project([a.x, a.y + 1.0, a.z]);
      if(!P) return;
      var d = [a.x-eye[0], a.y-eye[1], a.z-eye[2]];
      var dist = Math.sqrt(d[0]*d[0]+d[1]*d[1]+d[2]*d[2]) || 1;
      var scale = focal / dist;
      var w = (0.9*scale)/2, h = (1.6*scale)/2;
      if(w < 2 || h < 2) return;
      g.save();
      g.beginPath();
      g.rect(P[0]-w, P[1]-h, w*2, h*2);
      g.clip();
      var cs = 7;
      for(var yy = Math.floor(P[1]-h); yy < P[1]+h; yy += cs){
        for(var xx = Math.floor(P[0]-w); xx < P[0]+w; xx += cs){
          g.fillStyle = ((Math.floor(xx/cs)+Math.floor(yy/cs)) % 2) ? 'rgba(255,255,255,0.13)' : 'rgba(0,0,0,0.32)';
          g.fillRect(xx, yy, cs, cs);
        }
      }
      g.restore();
      any = true;
    });
    return any;
  }
  /* 拴绳辅助线：锚点圆点 + A→B 预览虚线。sx/sy 由 Java 权威下发（project 的 fov=60
     近似在 POV/轨道/自由相机下会错位），这里直接用它。已建成的拴绳不重画（原版渲染）。 */
  function drawLeashLayer(){
    var drawn = false;
    var A = leash.anchors && leash.anchors.a;
    var B = leash.anchors && leash.anchors.b;
    if(A && A.valid){
      g.save();
      g.strokeStyle = 'rgba(120,200,255,0.95)'; g.fillStyle = 'rgba(120,200,255,0.95)';
      g.lineWidth = 2;
      g.beginPath(); g.arc(A.sx, A.sy, 7, 0, Math.PI*2); g.fill();
      g.fillStyle = '#fff'; g.font = '11px sans-serif'; g.fillText('A', A.sx-3, A.sy-10);
      g.restore();
      drawn = true;
    }
    if(B && B.valid){
      g.save();
      g.strokeStyle = 'rgba(255,180,120,0.95)'; g.fillStyle = 'rgba(255,180,120,0.95)';
      g.lineWidth = 2;
      g.beginPath(); g.arc(B.sx, B.sy, 7, 0, Math.PI*2); g.fill();
      g.fillStyle = '#fff'; g.font = '11px sans-serif'; g.fillText('B', B.sx-3, B.sy-10);
      g.restore();
      drawn = true;
    }
    if(A && A.valid && B && B.valid){
      g.save();
      g.strokeStyle = 'rgba(180,220,255,0.6)'; g.lineWidth = 1.5; g.setLineDash([6,5]);
      g.beginPath(); g.moveTo(A.sx, A.sy); g.lineTo(B.sx, B.sy); g.stroke();
      g.setLineDash([]);
      g.restore();
      drawn = true;
    }
    return drawn;
  }
  /* 剪切蒙版遮挡层：把形状外区域填成编辑器背景色（跟随明暗主题），形状内透出
     Java 原生 blit 的世界画面。矩形对应 inset(12% 10% 12% 10%)，圆形对应
     circle(34% at 50% 50%)，与旧 clip-path 参数一致。 */
  function drawClipLayer(){
    var cs = getComputedStyle(document.documentElement);
    var bg = (cs.getPropertyValue('--c-bg') || '').trim() || '#fff';
    g.fillStyle = bg;
    if(clipShape === 'rect'){
      var t = H*0.12, b = H*0.88, l = W*0.10, r = W*0.90;
      g.fillRect(0, 0, W, t);
      g.fillRect(0, b, W, H - b);
      g.fillRect(0, t, l, b - t);
      g.fillRect(r, t, W - r, b - t);
    } else if(clipShape === 'circle'){
      g.beginPath();
      g.rect(0, 0, W, H);
      g.arc(W/2, H/2, Math.min(W,H)*0.34, 0, Math.PI*2);
      g.fill('evenodd');
    }
    return true;
  }
  var drawn = false;
  if(hasMask) drawn = drawMaskLayer() || drawn;
  if(hasLeash) drawn = drawLeashLayer() || drawn;
  if(hasClip) drawn = drawClipLayer() || drawn;
  cv.style.display = drawn ? 'block' : 'none';
}

/* ===== 网页 WebGL 预览渲染器（泠沨定稿：预览走 Chromium WebGL，Java 只推
   模型 mesh/纹理资产；相机与绘制循环在页面内，不依赖 MC 渲染 API） ===== */
/* ===== 网页 WebGL 预览渲染器 v2（泠沨定稿）
   1) 原版光影：直接复刻 Minecraft 26.2 光照逻辑
      - 天球太阳方向 sunDir=(0,cosθ,sinθ), θ=(0.5-dayTime/24000)·2π   (SkyRenderer 几何)
      - skyDarken = clamp(cos(t·2π)·2+0.5, 0, 1)                        (Level.getSkyDarken)
      - 实体法线漫反射用原版固定双方向光 L0=(0.2,1,-0.7)/L1=(-0.2,1,0.7) (Lighting UBO)
      - 随时间只变整体天空光亮度(1-skyDarken)，方向光不变
      逻辑取自 26.2 反编译源码，未抄 Iris/OptiFine 等开源实现。
   2) 宽接口：window.BBS 插件系统 —— 太阳模型 / 光照 / 决赛合成 / 模型转发 / GLSL 注入，
      让模组随意改渲染（实现"光影"靠模组，基线只给原版）。 ===== */
/* ===== 网页 WebGL 预览渲染器 v2.1（泠沨定稿）
   1) 原版光影：直接复刻 Minecraft 26.2 光照逻辑
      - 天球太阳方向 sunDir=(0,cosθ,sinθ), θ=(0.5-dayTime/24000)·2π   (SkyRenderer 几何)
      - skyDarken = clamp(cos(t·2π)·2+0.5, 0, 1)                        (Level.getSkyDarken)
      - 实体法线漫反射用原版固定双方向光 L0=(0.2,1,-0.7)/L1=(-0.2,1,0.7) (Lighting UBO)
      - 随时间只变整体天空光亮度(1-skyDarken)，方向光不变
      逻辑取自 26.2 反编译源码，未抄 Iris/OptiFine 等开源实现。
   2) 宽接口：window.BBS 插件系统 —— 太阳模型 / 光照 / 决赛合成 / 模型转发 / GLSL 注入 /
      原生 pre/post 绘制钩子，让模组随意改渲染（实现"光影"靠模组，基线只给原版）。 ===== */
var GLR = { gl:null, canvas:null, models:[], blocks:[], world:[],
            whiteTex:null, fbo:null, fboTex:null, fboDepth:null, fboW:0, fboH:0,
            env:{ time:0.5, sun:1.0, amb:1.0, fog:0.02, fogColor:[0.6,0.72,0.85], shadow:true,
                  tone:false, bloom:false, pack:'vanilla',
                  creatures:[], creatureIndex:-1, creatureScale:1, creatureRot:0, creatureTint:false, creatureTintColor:[0.53,0.73,1.0] },
            /* gizmo / 动画状态 */
            selected:-1, _transforms:[], _drag:null, _pick:null, _clock:0, _lastT:0, _cam:null };

/* ===== 网页 WebGL 预览「大接口」：模组可经它改写渲染的任何环节 =====
   设计原则（泠沨定稿）：
   - 不写任何自创假光照，基线只复刻 26.2 原版光照；模组经接口实现"光影"。
   - 函数足够多 + 允许直接注入任意代码（inject），让插件能植入任何逻辑。 */
window.BBS = {
  plugins:[],
  /* 事件钩子：frame(每帧) / sun / lighting / finalize 由 draw() 每帧触发。
     preDraw/postDraw 因直接碰裸 GL 会破坏 three.js 帧缓冲状态，已停用；
     transform 由 GLR3.frame 内部处理，暂不开放。 */
  _hooks:{},
  on:function(ev, cb){ (this._hooks[ev]||(this._hooks[ev]=[])).push(cb); return this; },
  _fire:function(ev, a){ var hs=this._hooks[ev]; if(hs) hs.forEach(function(cb){ try{cb(a);}catch(e){console.error('[BBS]',ev,e);} }); },
  /* 注册一个插件对象（含 sun/lighting/preDraw/postDraw/finalize/transform 任一钩子） */
  register:function(p){ if(p && p.id){ GLR.plugins.push(p); GLR._glslDirty=true; } return this; },
  /* 直接注入任意代码：拿到 BBS/GLR/send 三个全局，自由改写渲染管线（最高权限入口） */
  inject:function(code){ try{ (new Function('BBS','GLR','send', code))(window.BBS, GLR, send); }catch(e){ console.error('[BBS.inject]', e); } return this; },
  /* 模型增删（转发到 _extra，走 three.js 渲染管线）。
     增删会改 _extra 的下标集合，所以整桶重建（GLR3.setList 会 dispose 旧 mesh 再 build），
     否则新 entry 没有 _mesh，frame() 直接跳过 → 生物永远不渲染。 */
  addModel:function(m){ if(m){ (m.ri===undefined)&&(m.ri=GLR._extra.length); GLR._extra.push(m); if(window.GLR3) GLR3.setList(GLR._extra,'extra'); } return this; },
  removeModel:function(i){ if(i>=0&&i<GLR._extra.length){ GLR._extra.splice(i,1); if(window.GLR3) GLR3.setList(GLR._extra,'extra'); } return this; },
  /* 即时网格：quads=[x,y,z,u,v,...] + texture(dataURL) + transform(16 矩阵)，不走场景缓存 */
  addMesh:function(quads, texture, transform){ GLR._meshes.push({quads:quads||[], texture:texture||null, transform:transform||null}); return this; },
  removeMesh:function(i){ if(i>=0&&i<GLR._meshes.length) GLR._meshes.splice(i,1); return this; },
  /* 读取场景数据（供插件做自定义绘制 / 拾取 / 分析） */
  getModels:function(){ return GLR.models; },
  getWorld:function(){ return GLR.world; },
  getBlocks:function(){ return GLR.blocks; },
  getExtra:function(){ return GLR._extra; },
  getMeshes:function(){ return GLR._meshes; },
  /* 覆盖某角色的世界变换（绕过 Java 推送，用于插件程序化控制） */
  setModelTransform:function(i, t){ if(GLR._transforms[i]) Object.assign(GLR._transforms[i], t); return this; },
  setModelTransformExtra:function(i, t){ if(GLR._extra[i]) Object.assign(GLR._extra[i], t); return this; },
  /* GLSL 覆盖：skyFS / sceneFS / postFS 任一，传 null 复位为原版 */
  setGlsl:function(o){ if(!o) return this; if(o.skyFS!==undefined)GLR._glsl.skyFS=o.skyFS; if(o.sceneFS!==undefined)GLR._glsl.sceneFS=o.sceneFS; if(o.postFS!==undefined)GLR._glsl.postFS=o.postFS; GLR._glslDirty=true; return this; },
  recompile:function(){ GLR._glslDirty=true; return this; },
  /* 时间 / 游标 */
  getTime:function(){ return GLR.env.time; },
  setTime:function(t){ GLR.env.time=t; send('webglSetEnv', GLR.env); return this; },
  getCursor:function(){ return GLR._cursor; },
  /* 原版光照基础量（模组可调用或参考）—— vanillaSun/norm3/cross/mModel 在 IIFE 内定义后赋值 */
  _extra:[], _meshes:[]
};
GLR._extra = window.BBS._extra;
GLR._meshes = window.BBS._meshes;
GLR.plugins = window.BBS.plugins; /* register()/applyPack() 写 GLR.plugins，draw() 读 BBS.plugins，两处必须同源 */
GLR._glsl = { skyFS:null, sceneFS:null, postFS:null };
GLR._glslDirty = true;

/* 插件 / 特效 / 粒子 —— 这一段依赖 window.BBS，必须排在它的定义**之后**（语句顺序的事）。
   排在前面会 ReferenceError，而同一个 script 块里顶层异常会把它后面的一切一起带走
   （启动遮罩撤除、菜单绑定…），表现就是"界面看着在、但什么都点不了"。 */
(function(){
  BBS.pluginPages = [];
  BBS.effects = [];
  BBS.pluginTex = {};
  BBS.emitters = [];      /* {eff, x,y,z, accum, ri} ri=绑定角色下标(-1=世界坐标)，发射点每帧跟随角色 */
  BBS.particles = [];     /* {x,y,z,vx,vy,vz,life,max,size,col,tex} */
  BBS.activeEffect = null;

  function label(e){ return (bbsState.lang==='en_gb' && e.labelEn) ? e.labelEn : (e.label||e.id); }
  function hexRgb(h){ h=(h||'ffffff').replace('#',''); if(h.length<6)h='ffffff';
    return [parseInt(h.substr(0,2),16)/255, parseInt(h.substr(2,2),16)/255, parseInt(h.substr(4,2),16)/255]; }

  window.__onPlugins = function(){
    var P = window.bbsPlugins; if(!P) return;
    BBS.pluginPages = P.pages || [];
    BBS.effects = P.effects || [];
    BBS.pluginTex = P.textures || {};
    /* 记住原版色，"原版色"按钮要能一键还原 */
    BBS.effects.forEach(function(e){ if(e._orig===undefined) e._orig = e.color; });
    renderPluginUI();
  };

  /* ---------------- 特效面板 ---------------- */
  var panel, listEl, paramEl, pageEl;

  function ui(){
    if(panel) return;
    var css = document.createElement('style');
    css.textContent =
      '#pvHost{position:fixed;left:50%;transform:translateX(-50%);bottom:8px;z-index:9200;display:flex;gap:6px;}'
    + '.pv-btn{background:var(--c-panel,#1c2129);color:var(--c-fg,#dfe6ee);border:1px solid var(--c-line,#39414d);'
    + 'border-radius:4px;padding:4px 10px;font-size:12px;cursor:pointer;}'
    + '.pv-btn:hover{border-color:var(--c-accent,#4ea1ff);}'
    + '#pvPanel{position:fixed;inset:auto 0 44px 0;margin:auto;width:min(560px,calc(100vw - 20px));'
    + 'max-height:calc(100vh - 96px);overflow:auto;display:none;z-index:9210;'
    + 'background:var(--c-panel,#1c2129);border:1px solid var(--c-line,#39414d);border-radius:6px;padding:10px;'
    + 'color:var(--c-fg,#dfe6ee);font-size:12px;}'
    + '#pvPanel .pv-h{display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;}'
    + '#pvPanel .pv-sec{margin:8px 0 4px;opacity:.75;}'
    + '#pvPanel .pv-item{display:inline-flex;align-items:center;gap:6px;margin:2px 4px 2px 0;padding:3px 8px;'
    + 'border:1px solid var(--c-line,#39414d);border-radius:4px;cursor:pointer;}'
    + '#pvPanel .pv-item.on{border-color:var(--c-accent,#4ea1ff);}'
    + '#pvPanel .pv-dot{width:9px;height:9px;border-radius:50%;display:inline-block;}'
    + '#pvPanel .pv-row{display:flex;align-items:center;gap:8px;margin:4px 0;}'
    + '#pvPanel input[type=range]{flex:1;}'
    + '.pv-swatch{width:15px;height:15px;border-radius:3px;display:inline-block;cursor:pointer;'
    + 'border:1px solid var(--c-line,#39414d);vertical-align:middle;}'
    + '#pvPageView{position:fixed;inset:0;display:none;flex-direction:column;z-index:9300;'
    + 'background:var(--c-bg,#12161c);color:var(--c-fg,#dfe6ee);}'
    + '#pvPageView .pv-pp{display:flex;align-items:center;gap:8px;padding:6px 10px;border-bottom:1px solid var(--c-line,#39414d);}'
    + '#pvPageView .pv-pb{flex:1;overflow:auto;padding:10px;}'
    + '#pvTabs{display:flex;gap:6px;flex-wrap:wrap;}';
    document.head.appendChild(css);

    var host = document.createElement('div');
    host.id = 'pvHost';
    host.innerHTML = '<button class="pv-btn" id="pvFxBtn">特效</button>'
                   + '<button class="pv-btn" id="pvPgBtn">页面</button>';
    document.body.appendChild(host);

    panel = document.createElement('div');
    panel.id = 'pvPanel';
    panel.innerHTML = '<div class="pv-h"><b>插件 · 特效 / 页面</b>'
      + '<button class="pv-btn" id="pvClose">关闭</button></div>'
      + '<div id="pvTabs"></div><div id="pvList"></div><div id="pvParams"></div>';
    document.body.appendChild(panel);

    pageEl = document.createElement('div');
    pageEl.id = 'pvPageView';
    document.body.appendChild(pageEl);

    document.getElementById('pvFxBtn').onclick = function(){ show('fx'); };
    document.getElementById('pvPgBtn').onclick = function(){ show('pg'); };
    document.getElementById('pvClose').onclick = function(){ panel.style.display='none'; };

    listEl = document.getElementById('pvList');
    paramEl = document.getElementById('pvParams');
  }

  function show(which){
    ui();
    panel.style.display = 'block';
    var tabs = document.getElementById('pvTabs');
    tabs.innerHTML = '<button class="pv-btn" id="pvTabFx">特效库</button>'
                   + '<button class="pv-btn" id="pvTabPg">插件页面</button>';
    document.getElementById('pvTabFx').onclick = function(){ renderPluginUI(); };
    document.getElementById('pvTabPg').onclick = function(){ renderPages(); };
    if(which === 'pg') renderPages(); else renderPluginUI();
  }

  function renderPluginUI(){
    if(!panel) return;
    var parts = BBS.effects.filter(function(e){ return e.kind !== 'potion'; });
    var potions = BBS.effects.filter(function(e){ return e.kind === 'potion'; });
    var h = '<div class="pv-sec">粒子特效（点一下绑定到当前选中角色，角色动特效跟着动）</div>';
    h += parts.map(pill).join('');
    h += '<div class="pv-sec">药水效果</div>';
    h += potions.map(pill).join('');
    var byActor = {};
    BBS.emitters.forEach(function(em){
      var k = (em.ri === undefined || em.ri < 0) ? '世界' : ('角色 #' + em.ri);
      byActor[k] = (byActor[k] || 0) + 1;
    });
    var summary = Object.keys(byActor).map(function(k){ return k + ' ×' + byActor[k]; }).join('，') || '无';
    h += '<div class="pv-sec">正在跑的特效：' + summary
       + ' &nbsp;<button class="pv-btn" id="pvClearActor">只清当前角色</button>'
       + ' &nbsp;<button class="pv-btn" id="pvClear">全部清掉</button></div>';
    listEl.innerHTML = h;
    var clearActor = document.getElementById('pvClearActor');
    if(clearActor) clearActor.onclick = function(){
      var ri = (typeof GLR.selected === 'number' && GLR.selected >= 0) ? GLR.selected : -1;
      BBS.emitters = BBS.emitters.filter(function(em){ return em.ri !== ri; });
      BBS.particles = BBS.particles.filter(function(p){ return p.ri !== ri; });
      renderPluginUI();
    };
    var clear = document.getElementById('pvClear');
    if(clear) clear.onclick = function(){ BBS.emitters = []; BBS.particles = []; BBS.activeEffect = null; renderPluginUI(); };
    listEl.querySelectorAll('[data-fx]').forEach(function(el){
      el.onclick = function(){ pickEffect(el.getAttribute('data-fx')); };
    });
    renderParams();
  }

  function pill(e){
    var on = BBS.activeEffect && BBS.activeEffect.id === e.id;
    var c = '#' + (e.color||'ffffff');
    return '<span class="pv-item' + (on?' on':'') + '" data-fx="' + e.id + '">'
         + '<i class="pv-dot" style="background:' + c + '"></i>' + label(e)
         + (e.plugin ? ' <small style="opacity:.6">' + e.plugin + '</small>' : '') + '</span>';
  }

  function emitterPos(ri){
    var pos = [0,0,0];
    if(typeof ri === 'number' && ri >= 0){
      var t = GLR._transforms[ri] || (GLR.models && GLR.models[ri]);
      if(t && t.px !== undefined) pos = [t.px, t.py + 1.0, t.pz];
    }
    return pos;
  }
  function pickEffect(id){
    var e = null;
    for(var i=0;i<BBS.effects.length;i++) if(BBS.effects[i].id===id) e = BBS.effects[i];
    if(!e) return;
    BBS.activeEffect = e;
    /* 绑定选中角色：ri 记进发射器，渲染每帧按该角色当前位置重算发射点，角色动特效跟着动。 */
    var ri = (typeof GLR.selected === 'number' && GLR.selected >= 0) ? GLR.selected : -1;
    var pos = emitterPos(ri);
    BBS.emitters.push({ eff:e, x:pos[0], y:pos[1], z:pos[2], accum:0, ri:ri });
    toast('特效：' + label(e) + (ri >= 0 ? '（绑定角色 #' + ri + '）' : '（世界坐标）'));
    renderPluginUI();
  }
  /* 给指定角色单独挂特效：供面板与插件脚本调用，不依赖当前选中状态。 */
  BBS.bindEffectToActor = function(id, ri){
    var e = null;
    for(var i=0;i<BBS.effects.length;i++) if(BBS.effects[i].id===id) e = BBS.effects[i];
    if(!e) return false;
    var pos = emitterPos(ri);
    BBS.emitters.push({ eff:e, x:pos[0], y:pos[1], z:pos[2], accum:0, ri:ri });
    renderPluginUI();
    return true;
  };

  function renderParams(){
    var e = BBS.activeEffect;
    if(!e){ paramEl.innerHTML = '<div class="pv-sec">选一个特效就能调参数</div>'; return; }
    var h = '<div class="pv-sec">' + label(e) + ' 参数</div>';
    /* 颜色：药水效果**只要这一项**（原版预制库 + 自定义颜色）；粒子特效再多一套运动参数。
       不用 <input type=color> —— CEF 离屏渲染下打不开系统取色器，走 hex 输入 + 色块。 */
    h += '<div class="pv-row"><span style="width:74px">颜色</span>'
      + '<input type="text" data-chex="1" value="' + (e.color||'ffffff') + '" style="width:78px">'
      + ['ffffff','ff2200','ff8800','ffcc00','22cc44','2299ff','8833ff','222222'].map(function(c){
          return '<i class="pv-swatch" data-c="' + c + '" style="background:#' + c + '"></i>';
        }).join('')
      + '<button class="pv-btn" data-creset="1">原版色</button></div>';
    if(e.kind !== 'potion'){
      var fields = [['count','数量',1,60,1],['life','寿命tick',4,120,1],['size','大小',0.02,0.6,0.01],
                    ['speed','速度',0,0.3,0.005],['gravity','重力',-0.05,0.1,0.005],['spread','扩散',0,2,0.05]];
      h += fields.map(function(f){
        return '<div class="pv-row"><span style="width:74px">' + f[1] + '</span>'
          + '<input type="range" data-p="' + f[0] + '" min="' + f[2] + '" max="' + f[3] + '" step="' + f[4] + '" value="' + (e[f[0]]||0) + '">'
          + '<span style="width:44px;text-align:right" id="pvV_' + f[0] + '">' + (e[f[0]]||0) + '</span></div>';
      }).join('');
    }
    paramEl.innerHTML = h;

    function setColor(v){
      v = String(v||'').replace('#','').trim();
      if(!/^[0-9a-fA-F]{6}$/.test(v)) return;
      e.color = v.toLowerCase();
      BBS.emitters.forEach(function(em){ if(em.eff.id===e.id) em.eff = e; });
      var box = paramEl.querySelector('[data-chex]'); if(box) box.value = e.color;
    }
    paramEl.querySelectorAll('.pv-swatch').forEach(function(sw){
      sw.onclick = function(){ setColor(sw.getAttribute('data-c')); };
    });
    var hexBox = paramEl.querySelector('[data-chex]');
    if(hexBox) hexBox.oninput = function(){ setColor(hexBox.value); };
    var reset = paramEl.querySelector('[data-creset]');
    if(reset) reset.onclick = function(){ setColor(e._orig || e.color); };
    paramEl.querySelectorAll('input[type=range]').forEach(function(r){
      r.oninput = function(){
        var k = r.getAttribute('data-p');
        e[k] = parseFloat(r.value);
        var v = document.getElementById('pvV_' + k); if(v) v.textContent = r.value;
        BBS.emitters.forEach(function(em){ if(em.eff.id===e.id) em.eff = e; });
      };
    });
  }

  /* ---------------- 插件页面 ---------------- */
  function renderPages(){
    if(!panel) return;
    var h = '<div class="pv-sec">页面（插件注册的，点开就切过去；编辑器页面本身永远在）</div>';
    if(!BBS.pluginPages.length) h += '<div style="opacity:.7">还没有插件注册页面。写一个：'
      + '<code>bbs.registerPage("panel","我的面板","&lt;div&gt;你好&lt;/div&gt;")</code></div>';
    h += BBS.pluginPages.map(function(p){
      return '<span class="pv-item" data-pg="' + p.id + '">' + p.title + '</span>'
           + '<span class="pv-item" data-pgdock="' + p.id + '" title="停靠为侧边栏面板">⇥ 停靠</span>';
    }).join('');
    listEl.innerHTML = h;
    paramEl.innerHTML = '';
    listEl.querySelectorAll('[data-pg]').forEach(function(el){
      el.onclick = function(){ openPage(el.getAttribute('data-pg')); };
    });
    listEl.querySelectorAll('[data-pgdock]').forEach(function(el){
      el.onclick = function(){
        var pid = el.getAttribute('data-pgdock');
        var pg = null;
        for(var i=0;i<BBS.pluginPages.length;i++) if(BBS.pluginPages[i].id===pid) pg = BBS.pluginPages[i];
        if(pg) ensurePagePanel(pg);
      };
    });
  }

  function openPage(id){
    var pg = null;
    for(var i=0;i<BBS.pluginPages.length;i++) if(BBS.pluginPages[i].id===id) pg = BBS.pluginPages[i];
    if(!pg) return;
    pageEl.innerHTML = '<div class="pv-pp"><b>' + pg.title + '</b>'
      + '<button class="pv-btn" id="pvBack">返回编辑器</button></div><div class="pv-pb" id="pvPBody"></div>';
    pageEl.style.display = 'flex';
    var body = document.getElementById('pvPBody');
    body.innerHTML = pg.body || '';
    /* innerHTML 不会执行 <script>，手动补一遍（插件页面允许带脚本） */
    body.querySelectorAll('script').forEach(function(old){
      var s = document.createElement('script'); s.textContent = old.textContent; old.replaceWith(s);
    });
    document.getElementById('pvBack').onclick = function(){
      pageEl.style.display = 'none'; pageEl.innerHTML = '';
    };
  }

  /* 插件页停靠：把页面内容物化成持久面板注册进停靠系统（左/右侧栏 / 浮窗）。
     与全屏 openPage 并存——openPage 临时看，停靠常驻用。 */
  function ensurePagePanel(pg){
    if(!window.__bbsDock){ toast('停靠系统未就绪'); return null; }
    var safeId = String(pg.id).replace(/[^a-zA-Z0-9_\/-]/g, '_');
    var host = document.getElementById('dockPg_' + safeId.replace(/[\/-]/g, '_'));
    if(host) return host;
    host = document.createElement('div');
    host.className = 'pv-dock-page';
    host.id = 'dockPg_' + safeId.replace(/[\/-]/g, '_');
    host.innerHTML = pg.body || '';
    /* innerHTML 不执行 <script>，手动补一遍（与 openPage 同规则） */
    host.querySelectorAll('script').forEach(function(old){
      var s = document.createElement('script'); s.textContent = old.textContent; old.replaceWith(s);
    });
    document.body.appendChild(host);
    window.__bbsDock.register('plugpage/' + pg.id, host, pg.title || pg.id, 'right');
    return host;
  }

  /* 外部（控制台 / 插件脚本）也能加特效 */
  BBS.spawnEffect = function(id, x, y, z){
    for(var i=0;i<BBS.effects.length;i++){
      if(BBS.effects[i].id === id){
        BBS.emitters.push({ eff:BBS.effects[i], x:x||0, y:y||0, z:z||0, accum:0 });
        return true;
      }
    }
    return false;
  };

  /* Esc 关掉自己开的浮层 —— CEF 里没有系统窗口，浮层一旦"关不掉"就等于把用户困住。 */
  document.addEventListener('keydown', function(e){
    if(e.key !== 'Escape') return;
    if(pageEl && pageEl.style.display === 'flex'){ pageEl.style.display='none'; pageEl.innerHTML=''; e.preventDefault(); return; }
    if(panel && panel.style.display === 'block'){ panel.style.display='none'; e.preventDefault(); }
  });

})();

(function(){
  var cv = document.getElementById('glCanvas');
  if(!cv) return;
  GLR.canvas = cv;
  /* 渲染后端：three.js 专业 MC web 渲染管线（对齐 MineRender 架构），见 glr3.js。
     GLR3.init 接管 WebGL 上下文 / 场景图 / 相机 / 后期，并在失败时在 #vpPh 报红字。 */
  /* 必须先把本 IIFE 的局部 GLR 注入 glr3.js，再 init —— 否则 init() 内的 if(GLR) 守卫
     拿到的是 undefined，GLR.gl / GLR.ready 设不上，frame() 也填不了 GLR._cam
     → gizmo/拾取失效、点击被吞。 */
  GLR3.setGLR(GLR);
  GLR3.init(cv);
  /* 粒子/特效数据由页面维护（BBS.emitters/BBS.particles/BBS.pluginTex，
     见 BBS 初始化），统一交给 three.js 后端驱动，避免旧裸 GL 粒子系统在 three.js 上下文里崩溃。 */
  BBS.stepParticles = GLR3.stepParticles;
  BBS.drawParticles = GLR3.drawParticles;
  function norm3(x,y,z){ var l=Math.hypot(x,y,z)||1; return [x/l,y/l,z/l]; }
  function cross(a,b){ return [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]]; }
  function sub(a,b){ return [a[0]-b[0],a[1]-b[1],a[2]-b[2]]; }

  /* 原版固定双方向光（与 Minecraft Lighting UBO 一致） */
  var L0 = norm3(0.2,1.0,-0.7), L1 = norm3(-0.2,1.0,0.7);
  /* 与 Java WEBGL_* 常量保持一致：1 方块水平=H，垂直压缩 VS 并整体下移 VB，海平面 SEA */
  var WEBGL_H = 0.08, WEBGL_VS = 0.06, WEBGL_VB = -1.0, WEBGL_SEA = 64;

  /* ----- 预览相机：一个自由飞行相机（网页坐标，默认 0,0,0）。
     时间轴上有相机 clip 覆盖当前 tick 时，Java 用 bbsGlSetCam 把该相机的位姿推来，视点即落在相机上；
     没有相机就停在用户自己飞到的位置（初始 0,0,0）。按键/拖动只改视点，绝不写关键帧。
     朝向遵循 MC 约定：yaw=0 面向 +Z，pitch>0 表示俯视。 ----- */
  GLR.cam = { x:0, y:0, z:0, yaw:0, pitch:0 };
  GLR.camClip = null;        /* 当前 tick 的时间轴相机位姿（null = 该帧没有相机） */
  GLR.keys = {};
  GLR._vpFocus = false;      /* 指针在预览区内时才接管 WASD，避免与全局快捷键打架 */
  GLR._camSpeed = 0.9;       /* 网页单位/秒（1 个方块约 0.08） */

  /* 原版天球太阳几何 + skyDarken */
  function vanillaSun(time){
    var t = time - Math.floor(time);
    var theta = (0.5 - t) * Math.PI * 2.0;
    var dir = [0.0, Math.cos(theta), Math.sin(theta)];
    var sd = Math.cos(t * Math.PI * 2.0) * 2.0 + 0.5;
    sd = Math.max(0, Math.min(1, sd));
    return { dir:dir, skyDarken:sd, day:1.0 - sd };
  }

  /* ---- 着色器（基线原版；模组可用 BBS.setGlsl 覆盖其中任意一个） ---- */
  var SKY_VS = 'attribute vec2 aXY;varying vec2 vXY;void main(){vXY=aXY;gl_Position=vec4(aXY,1.0,1.0);}';
  var SKY_FS = 'precision mediump float;varying vec2 vXY;'
    + 'uniform vec3 uFwd,uRight,uUp,uSunDir,uHorizon,uZenith,uSunColor;'
    + 'uniform float uFov,uAspect,uSunGlow,uNight,uTime;'
    + 'float h21(vec2 p){p=fract(p*vec2(123.34,345.45));p+=dot(p,p+34.345);return fract(p.x*p.y);}'
    + 'float vnoise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);float a=h21(i),b=h21(i+vec2(1.0,0.0)),c=h21(i+vec2(0.0,1.0)),d=h21(i+vec2(1.0,1.0));return mix(mix(a,b,f.x),mix(c,d,f.x),f.y);}'
    + 'float fbm(vec2 p){float v=0.0,a=0.5;for(int i=0;i<5;i++){v+=a*vnoise(p);p=p*2.03+vec2(1.7,9.2);a*=0.5;}return v;}'
    + 'void main(){'
    + ' vec3 ray=normalize(uFwd+vXY.x*tan(uFov*0.5)*uAspect*uRight+vXY.y*tan(uFov*0.5)*uUp);'
    + ' float h=clamp(ray.y*0.5+0.5,0.0,1.0);'
    + ' vec3 sky=mix(uHorizon,uZenith,pow(h,0.55));'
    + ' sky=mix(sky,vec3(0.02,0.03,0.08),uNight*0.9);'
    + ' float glow=max(0.0,1.0-abs(ray.y)*3.0)*uSunGlow;'
    + ' sky=mix(sky,uSunColor,glow*0.4);'
    + ' float sd=max(dot(ray,normalize(uSunDir)),0.0);'
    + ' sky+=uSunColor*pow(sd,360.0)*1.5;'
    /* 云层：把视线投射到虚拟云平面，取 fbm 噪声做蓬松感；随时间漂移，只在昼间可见 */
    + ' if(ray.y>0.02){'
    + '   vec2 cp=ray.xz/ray.y*7.0+vec2(uTime*0.04,uTime*0.015);'
    + '   float cl=fbm(cp);'
    + '   cl=smoothstep(0.45,0.85,cl);'
    + '   float band=smoothstep(0.02,0.18,ray.y)*(1.0-smoothstep(0.45,0.85,ray.y));'
    + '   sky=mix(sky,vec3(1.0,1.0,1.0),cl*band*(1.0-uNight*0.85));'
    + ' }'
    + ' gl_FragColor=vec4(sky,1.0);}';
  var SCENE_VS = 'attribute vec3 aPos;attribute vec3 aNormal;attribute vec2 aUV;uniform mat4 uProj,uView,uModel;varying vec2 vUV;varying vec3 vN;varying vec3 vWorld;'
    + 'void main(){vec4 w=uModel*vec4(aPos,1.0);vWorld=w.xyz;vN=mat3(uModel)*aNormal;vUV=aUV;gl_Position=uProj*uView*w;}';
  var SCENE_FS = 'precision mediump float;varying vec2 vUV;varying vec3 vN;varying vec3 vWorld;'
    + 'uniform sampler2D uTex;uniform float uHasTex;uniform vec3 uL0,uL1,uCamPos,uLight,uTintC,uFogColor,uTintA;'
    + 'uniform float uTintMix,uFogDens,uLevel,uAlpha,uUnlit,uAlphaTest;'
    + 'void main(){'
    + ' vec4 tx=texture2D(uTex,vUV);'
    + ' vec3 base=uHasTex>0.5?tx.rgb:vec3(0.62,0.66,0.72);'
    /* MC 的 CUTOUT 层靠 alpha 裁剪（阈值 0.1），TRANSLUCENT 层不裁（阈值 0）。
       阈值由 Java 推来的 uAlphaTest 决定，经 GLR3 顶点属性传入。 */
    + ' if(uHasTex>0.5&&tx.a<uAlphaTest)discard;'
    /* 生物群系染色：MC 的草/树叶/水是"灰阶纹理 × 群系色"，uTintA 就是那个乘数 */
    + ' base*=uTintA;'
    /* 注意：法线已在顶点着色器里乘过 uModel（vN 是世界空间），片元着色器**不能**再乘一次 ——
       而且 FS 里根本没声明 uModel，写 mat3(uModel)*vN 会让整个着色器编译失败（曾长期如此，
       导致 3D 场景从来没画出来、只剩天空）。 */
    + ' vec3 N=normalize(vN);'
    /* MC 的面光照：顶面 1.0 / 底面 0.5 / 侧面 |n.x|*0.6 + |n.z|*0.8
       （vanilla 不用点积做方向光；这正是"为什么 MC 看起来是那样"的根） */
    + ' float dir=(N.y>0.001)?1.0:((N.y<-0.001)?0.5:(abs(N.x)*0.6+abs(N.z)*0.8));'
    + ' vec3 col=base*mix(dir*uLight*uLevel,vec3(1.0),uUnlit);'
    + ' col=mix(col,uTintC,uTintMix);'
    + ' float dist=length(vWorld-uCamPos);'
    + ' float f=1.0-exp(-uFogDens*dist);'
    + ' col=mix(col,uFogColor,clamp(f,0.0,1.0));'
    + ' gl_FragColor=vec4(col,uAlpha*max(tx.a,1.0-uHasTex));}';

  /* 着色器程序 / 全屏四边形 / 接触阴影四边形 / 白贴图：全部迁至 glr3.js（three.js RawShaderMaterial +
     WebGLRenderTarget + THREE 几何）。本 IIFE 不再持有裸 WebGL 资源，渲染统一走 GLR3.frame()。
     旧版的 POST_VS/POST_FS/SHADOW_VS/SHADOW_FS 一并删掉 —— 零引用（后期在 glr3.js 的 postScene，
     阴影在 glr3.js 的 shadowMesh），留着只会让人误以为晕影还能从这里调。 */

  /* 相机交互 + 角色拖拽 gizmo */
  var dragging=false, lx=0, ly=0, mode=null;
  function canvasXY(e){ var r=cv.getBoundingClientRect(); return [e.clientX-r.left, e.clientY-r.top]; }
  /* 把网页坐标(webgl)投影到屏幕像素，供拾取 */
  function projectToScreen(p){
    if(!GLR._cam) return null; var c=GLR._cam, x=p[0],y=p[1],z=p[2], v=c.view, P=c.proj;
    var e0=v[0]*x+v[4]*y+v[8]*z+v[12], e1=v[1]*x+v[5]*y+v[9]*z+v[13], e2=v[2]*x+v[6]*y+v[10]*z+v[14], e3=v[3]*x+v[7]*y+v[11]*z+v[15];
    var c0=P[0]*e0+P[4]*e1+P[8]*e2+P[12]*e3, c1=P[1]*e0+P[5]*e1+P[9]*e2+P[13]*e3, c3=P[3]*e0+P[7]*e1+P[11]*e2+P[15]*e3;
    if(c3<=0) return null;
    return [ (c0/c3*0.5+0.5)*c.w, (1-(c1/c3*0.5+0.5))*c.h ];
  }
  function pickActor(mx,my){
    var best=-1, bestD=28*28;
    for(var i=0;i<GLR.models.length;i++){
      var tf=(GLR._transforms[i]||GLR.models[i]); if(!tf||tf.px===undefined) continue;
      var s=projectToScreen([tf.px, tf.py+0.04, tf.pz]); if(!s) continue;
      var dx=s[0]-mx, dy=s[1]-my, d=dx*dx+dy*dy; if(d<bestD){ bestD=d; best=i; }
    }
    return best;
  }
  function screenRay(mx,my){
    if(!GLR._cam) return null; var c=GLR._cam;
    var nx=2*(mx/c.w)-1, ny=1-2*(my/c.h), t=Math.tan(c.fovY*0.5);
    var dir=[ c.fwd[0]+nx*t*c.aspect*c.right[0]+ny*t*c.up[0],
              c.fwd[1]+nx*t*c.aspect*c.right[1]+ny*t*c.up[1],
              c.fwd[2]+nx*t*c.aspect*c.right[2]+ny*t*c.up[2] ];
    return norm3(dir[0],dir[1],dir[2]);
  }
  /* 拖拽射线与水平面(y=planeY)求交 → 网页坐标 */
  function dragToWorld(mx,my,planeY){
    if(!GLR._cam) return null; var c=GLR._cam, dir=screenRay(mx,my); if(!dir||Math.abs(dir[1])<1e-4) return null;
    var t=(planeY-c.eye[1])/dir[1]; if(t<=0) return null;
    return [ c.eye[0]+dir[0]*t, c.eye[1]+dir[1]*t, c.eye[2]+dir[2]*t ];
  }
  /* 与竖直面(法线=cam.right，过 through 点)求交 → 取 y 分量做升降 */
  function dragToWorldV(mx,my,through){
    if(!GLR._cam) return null; var c=GLR._cam, dir=screenRay(mx,my);
    var denom=dir[0]*c.right[0]+dir[1]*c.right[1]+dir[2]*c.right[2]; if(Math.abs(denom)<1e-4) return null;
    var t=((through[0]-c.eye[0])*c.right[0]+(through[1]-c.eye[1])*c.right[1]+(through[2]-c.eye[2])*c.right[2])/denom; if(t<=0) return null;
    return [ c.eye[0]+dir[0]*t, c.eye[1]+dir[1]*t, c.eye[2]+dir[2]*t ];
  }
  var sunDrag = null;   /* Alt+拖太阳 的起始状态 */

  /* ===== 画布内 gizmo：移动 / 旋转手柄 =====
     对标 BBS 的 Gizmo（三轴箭头 + 三轴旋转环，见参考仓库 ui/utils/Gizmo.java）：
     手柄按轴高亮、按下锁定一个轴、拖动只改这个轴、松手 commit 落帧。
     BBS 用 stencil 拾取手柄，这里改用屏幕空间距离拾取（等价、无需读像素）。 */
  var gizmoDrag = null;
  /* 柄档位：0 = '-'（关手柄），1 = 角度（缩放），2 = 旋转，3 = 移动。
     默认值来自「设置 → 编辑器 → 手柄模式」（state.editorPrefs.gizmoMode），
     右上角那条切换器随时可改，改完写回同一份设置。 */
  var gizmoMode = 3;
  var GIZ_LEN = 0.9;          /* 手柄长度（方块） */
  var GIZ_AXES = [ {c:'#e0556a'}, {c:'#5ec46a'}, {c:'#4c9dff'} ];   /* X / Y / Z */

  function gizToBlock(p){ return [ p[0]/WEBGL_H, (p[1]-WEBGL_VB)/WEBGL_VS+WEBGL_SEA, p[2]/WEBGL_H ]; }
  function gizToWeb(b){ return [ b[0]*WEBGL_H, (b[1]-WEBGL_SEA)*WEBGL_VS+WEBGL_VB, b[2]*WEBGL_H ]; }
  function gizTarget(){
    var i = GLR.selected;
    if(i < 0) return null;
    var tf = (GLR._drag && GLR._drag.ri === i) ? GLR._drag : (GLR._transforms[i] || GLR.models[i]);
    if(!tf || tf.px === undefined) return null;
    return { i:i, tf:tf };
  }
  function gizGeo(){
    if(GLR._gizmosEnabled === false) return null;
    if(gizmoMode === 0) return null;
    var t = gizTarget(); if(!t) return null;
    var eye = [t.tf.px, t.tf.py, t.tf.pz];
    var c = projectToScreen(eye); if(!c) return null;
    /* 旋转档只画三个环，移动 / 角度档只画三根轴 —— 不做用不上的几何 */
    var axes = [];
    if(gizmoMode === 1 || gizmoMode === 3){
      for(var a = 0; a < 3; a++){
        var w = [eye[0], eye[1], eye[2]];
        if(a === 0) w[0] += WEBGL_H * GIZ_LEN;
        else if(a === 1) w[1] += WEBGL_VS * GIZ_LEN;
        else w[2] += WEBGL_H * GIZ_LEN;
        var e2 = projectToScreen(w); if(!e2) return null;
        axes.push({ i:a, tip:e2 });
      }
    }
    var rings = [];
    if(gizmoMode === 2){
      for(var r = 0; r < 3; r++){
        var u = (r + 1) % 3, v = (r + 2) % 3, pts = [];
        for(var s = 0; s <= 40; s++){
          var ang = s / 40 * Math.PI * 2, off = [0,0,0];
          off[u] = Math.cos(ang) * WEBGL_H * GIZ_LEN;
          off[v] = Math.sin(ang) * WEBGL_H * GIZ_LEN;
          var sp = projectToScreen([eye[0]+off[0], eye[1]+off[1], eye[2]+off[2]]);
          if(!sp) return null;
          pts.push(sp);
        }
        rings.push({ i:r, pts:pts });
      }
    }
    return { c:c, axes:axes, rings:rings, tf:t.tf, ri:t.i };
  }
  function gizSegDist(px, py, a, b){
    var vx = b[0]-a[0], vy = b[1]-a[1], L2 = vx*vx + vy*vy;
    var t = L2 > 0 ? ((px-a[0])*vx + (py-a[1])*vy) / L2 : 0;
    t = Math.max(0, Math.min(1, t));
    return Math.hypot(px-(a[0]+vx*t), py-(a[1]+vy*t));
  }
  function gizRender(){
    var svg = document.getElementById('vpGizmo');
    if(!svg) return;
    var g = gizGeo();
    function clear(){ if(svg.style.display !== 'none'){ svg.style.display = 'none'; svg.innerHTML = ''; } }
    if(!g){ clear(); return; }
    svg.style.display = 'block';
    var html = '', a, col, dx, dy, L, px, py, s = 8;
    var kindNow = (gizmoMode === 2) ? 'rot' : (gizmoMode === 1 ? 'scale' : 'move');
    if(gizmoMode === 2){
      /* 旋转档：三个环；抓住的那个加粗 */
      for(var r = 0; r < 3; r++){
        var pts = g.rings[r].pts, d = '';
        for(var i = 0; i < pts.length; i++) d += (i ? ' L' : 'M') + pts[i][0].toFixed(1) + ' ' + pts[i][1].toFixed(1);
        var onR = (gizmoDrag && gizmoDrag.kind === 'rot' && gizmoDrag.axis === r);
        html += '<path d="' + d + '" fill="none" stroke="' + GIZ_AXES[r].c + '" stroke-width="' + (onR ? 4 : 2.2) + '" stroke-linecap="round" opacity="' + (onR ? 1 : 0.8) + '"/>';
      }
    } else {
      /* 移动档画箭头，角度（缩放）档在轴末端画方块 —— 一眼就能分辨当前是哪一档 */
      for(a = 0; a < 3; a++){
        var ax = g.axes[a]; col = GIZ_AXES[a].c;
        dx = ax.tip[0]-g.c[0]; dy = ax.tip[1]-g.c[1]; L = Math.hypot(dx, dy) || 1; dx /= L; dy /= L;
        px = -dy; py = dx;
        var onA = (gizmoDrag && gizmoDrag.kind === kindNow && gizmoDrag.axis === a);
        html += '<line x1="' + g.c[0].toFixed(1) + '" y1="' + g.c[1].toFixed(1) + '" x2="' + ax.tip[0].toFixed(1) + '" y2="' + ax.tip[1].toFixed(1)
             +  '" stroke="' + col + '" stroke-width="' + (onA ? 4.5 : 3) + '" stroke-linecap="round"/>';
        if(gizmoMode === 1){
          html += '<rect x="' + (ax.tip[0] - 4.5).toFixed(1) + '" y="' + (ax.tip[1] - 4.5).toFixed(1) + '" width="9" height="9" fill="' + col + '" stroke="#fff" stroke-width="1"/>';
        } else {
          html += '<polygon points="' + (ax.tip[0]+dx*9).toFixed(1) + ',' + (ax.tip[1]+dy*9).toFixed(1) + ' '
               +  (ax.tip[0]+px*s).toFixed(1) + ',' + (ax.tip[1]+py*s).toFixed(1) + ' '
               +  (ax.tip[0]-px*s).toFixed(1) + ',' + (ax.tip[1]-py*s).toFixed(1) + '" fill="' + col + '"/>';
        }
      }
    }
    html += '<circle cx="' + g.c[0].toFixed(1) + '" cy="' + g.c[1].toFixed(1) + '" r="3.5" fill="#fff" stroke="#222" stroke-width="1"/>';
    svg.innerHTML = html;
  }
  /* 命中拾取：只认当前档的手柄（三档几何互不相同，不会互相抢） */
  function gizHit(mx, my){
    var g = gizGeo(); if(!g) return null;
    var best = null, bestD = 11;
    if(gizmoMode === 2){
      for(var r = 0; r < 3; r++){
        var pts = g.rings[r].pts;
        for(var i = 0; i < pts.length - 1; i++){
          var dr = gizSegDist(mx, my, pts[i], pts[i+1]);
          if(dr < bestD){ bestD = dr; best = { kind:'rot', axis:r, geo:g }; }
        }
      }
    } else {
      var kind = (gizmoMode === 1) ? 'scale' : 'move';
      for(var a = 0; a < 3; a++){
        var d = gizSegDist(mx, my, g.c, g.axes[a].tip);
        if(d < bestD){ bestD = d; best = { kind:kind, axis:a, geo:g }; }
      }
    }
    return best;
  }
  function gizStart(e){
    var xy = canvasXY(e), hit = gizHit(xy[0], xy[1]);
    if(!hit) return false;
    var tf = hit.geo.tf;
    gizmoDrag = { kind:hit.kind, axis:hit.axis, ri:hit.geo.ri, geo:hit.geo,
                  x0:e.clientX, y0:e.clientY, px0:tf.px, py0:tf.py, pz0:tf.pz,
                  ry0:(tf.ry||0), rp0:(tf.rp||0), sc0:(tf.sc===undefined?1:tf.sc), moved:false };
    if(hit.kind === 'rot') gizmoDrag.a0 = Math.atan2(e.clientY - hit.geo.c[1], e.clientX - hit.geo.c[0]);
    mode = 'gizmo';
    try{ cv.setPointerCapture(e.pointerId); }catch(_){}
    return true;
  }
  function gizMove(e){
    if(!gizmoDrag) return;
    var d = gizmoDrag, src = GLR._transforms[d.ri] || GLR.models[d.ri];
    if(!src) return;
    var dxs = e.clientX - d.x0, dys = e.clientY - d.y0;
    if(Math.abs(dxs) > 2 || Math.abs(dys) > 2) d.moved = true;
    var b = gizToBlock([d.px0, d.py0, d.pz0]);
    var ry = d.ry0, rp = d.rp0, sc = d.sc0;
    if(d.kind === 'move'){
      var ax = d.geo.axes[d.axis];
      var sx = ax.tip[0] - d.geo.c[0], sy = ax.tip[1] - d.geo.c[1];
      var L2 = sx*sx + sy*sy || 1;
      var blk = ((dxs*sx + dys*sy) / L2) * GIZ_LEN;
      if(snapEnabled) blk = Math.round(blk * 16) / 16;    /* 吸附到 1/16 格 */
      b[d.axis] += blk;
    } else if(d.kind === 'scale'){
      /* 沿手柄方向拖：拖满一根手柄 ≈ 比例 ×2.2，反方向拉则缩小。等比，不单独拉某一轴。 */
      var axS = d.geo.axes[d.axis];
      var sxs = axS.tip[0] - d.geo.c[0], sys = axS.tip[1] - d.geo.c[1];
      var Ls = Math.hypot(sxs, sys) || 1;
      var f = ((dxs*sxs + dys*sys) / (Ls*Ls)) * 2.2;
      sc = Math.max(0.05, Math.min(16, d.sc0 * (1 + f)));
      if(snapEnabled) sc = Math.round(sc * 20) / 20;      /* 吸附到 5% */
    } else {
      var rot = Math.atan2(e.clientY - d.geo.c[1], e.clientX - d.geo.c[0]) - d.a0;
      if(d.axis === 2) rot = -rot;                        /* Z 轴（屏幕内滚动）取反 */
      if(snapEnabled) rot = Math.round(rot / (Math.PI/12)) * (Math.PI/12);   /* 15° 吸附 */
      if(d.axis === 0) rp = d.rp0 + rot;                  /* 绕 X = 俯仰 */
      else if(d.axis === 1) ry = d.ry0 + rot;             /* 绕 Y = 偏航 */
    }
    var w = gizToWeb(b);
    /* 沿用既有约定：GLR._drag 的 px/py/pz 是网页坐标，x/y/z 是方块坐标（提交给 Java 用） */
    GLR._drag = { ri:d.ri, px:w[0], py:w[1], pz:w[2], ms:src.ms, ry:ry, rp:rp, sc:sc,
                  x:b[0], y:b[1], z:b[2], yawDeg:ry*180/Math.PI, pitchDeg:rp*180/Math.PI };
    GLR.selected = d.ri;
  }
  function gizEnd(){
    var d = gizmoDrag;
    gizmoDrag = null;
    if(!d || !d.moved || !GLR._drag) { return; }
    var g = GLR._drag;
    /* 落帧：Java 侧 pushWebglActorPos 会把值写进播放头那一帧的关键帧 */
    if(d.kind === 'scale'){ send('setActorPos', { ri:d.ri, scale:g.sc, commit:true }); }
    else { send('setActorPos', { ri:d.ri, x:g.x, y:g.y, z:g.z, yaw:g.yawDeg, pitch:g.pitchDeg, commit:true }); }
    GLR._drag = null;
  }
  /* 档位切换：右上角那条按钮、命令面板、设置项回传都走这里。
     silent = true 表示"这是从状态同步来的"，不再回写 Java（否则会来回打转）。 */
  window.gizmoSetMode = function(m, silent){
    m = (m === 0 || m === 1 || m === 2 || m === 3) ? m : 3;
    gizmoMode = m;
    var bar = document.getElementById('gizmoBar');
    if(bar){
      var bs = bar.querySelectorAll('button[data-gm]');
      for(var i = 0; i < bs.length; i++){
        bs[i].classList.toggle('active', parseInt(bs[i].getAttribute('data-gm'), 10) === m);
      }
    }
    gizRender();
    if(!silent){
      GLR._gizmoLocalTs = Date.now();
      try{ send('setEditorPref', { key:'gizmoMode', value:m }); }catch(e){}
    }
  };
  (function(){
    var bar = document.getElementById('gizmoBar');
    if(!bar) return;
    var bs = bar.querySelectorAll('button[data-gm]');
    for(var i = 0; i < bs.length; i++){
      bs[i].onclick = function(){ window.gizmoSetMode(parseInt(this.getAttribute('data-gm'), 10)); };
    }
    /* 初始就把当前档位点亮（默认"移动"），否则开页面时四个按钮全是灰的 */
    window.gizmoSetMode(gizmoMode, true);
  })();

  cv.addEventListener('pointerdown', function(e){
    if(!GLR.gl) return;   /* WebGL 不可用：预览无内容可交互，直接放行避免吞点击 */
    /* Alt+拖（或右键拖）= 直接拖太阳：水平改时间（太阳沿天空轨道走），垂直改太阳强度。
       拖动期间锁住光照编辑（GLR._lightEditing），否则 applyScenePropsLight 每帧插值会覆盖拖动值。 */
    if(e.altKey || e.button === 2){
      sunDrag = { t:(GLR.env.time||0), s:(GLR.env.sun==null?1:GLR.env.sun), x:e.clientX, y:e.clientY, moved:false };
      mode = 'sun';
      GLR._lightEditing = Date.now() + 3600000;
      try{ cv.setPointerCapture(e.pointerId); }catch(_){}
      e.preventDefault();
      return;
    }
    if(gizStart(e)) return;          /* 命中 gizmo 手柄 → 走手柄拖拽，不重新选角色 */
    var xy=canvasXY(e), ri=pickActor(xy[0],xy[1]);
    /* 画布点击 = 选中角色：本地立刻亮，同时告诉 Java（时间轴那一轨与素材详情面板跟着亮）。
       index 就是 replay 索引，两边用的是同一套序号。 */
    GLR._focusLocalTs = Date.now();
    if(ri>=0){ GLR.selected=ri; GLR._pick=ri; mode='actor'; send('focusCharacter', { index:ri }); try{cv.setPointerCapture(e.pointerId);}catch(_){} }
    else { GLR.selected=-1; mode='orbit'; dragging=true; lx=e.clientX; ly=e.clientY; send('focusCharacter', {}); try{cv.setPointerCapture(e.pointerId);}catch(_){} }
  });
  cv.addEventListener('pointermove', function(e){
    var xy=canvasXY(e);
    if(mode === 'gizmo'){ gizMove(e); return; }
    if(mode === 'sun' && sunDrag){
      var _w=Math.max(1,cv.clientWidth), _h=Math.max(1,cv.clientHeight);
      var _dx=(e.clientX-sunDrag.x)/_w, _dy=(e.clientY-sunDrag.y)/_h;
      GLR.env.time = Math.min(1, Math.max(0, sunDrag.t + _dx*1.2));
      GLR.env.sun  = Math.min(2, Math.max(0, sunDrag.s - _dy*2.0));
      if(_dx || _dy) sunDrag.moved = true;
      syncPropsControls();
      return;
    }
    if(mode==='actor' && GLR._pick>=0){
      var tf=GLR._transforms[GLR._pick]||GLR.models[GLR._pick];
      if(tf && tf.px!==undefined){
        if(e.shiftKey){
          var v=dragToWorldV(xy[0],xy[1],[tf.px,tf.py,tf.pz]);
          if(v){ var by=(v[1]-WEBGL_VB)/WEBGL_VS+WEBGL_SEA; GLR._drag={ri:GLR._pick, px:tf.px, py:v[1], pz:tf.pz, ms:tf.ms, ry:tf.ry, rp:tf.rp, x:tf.px/WEBGL_H, y:by, z:tf.pz/WEBGL_H}; }
        } else {
          var w=dragToWorld(xy[0],xy[1], tf.py);
          if(w){ var bx=w[0]/WEBGL_H, bz=w[2]/WEBGL_H, by2=(tf.py-WEBGL_VB)/WEBGL_VS+WEBGL_SEA; GLR._drag={ri:GLR._pick, px:w[0], py:tf.py, pz:w[2], ms:tf.ms, ry:tf.ry, rp:tf.rp, x:bx, y:by2, z:bz}; }
        }
      }
      return;
    }
    if(mode==='orbit'){
      GLR.cam.yaw+=(e.clientX-lx)*0.005;
      GLR.cam.pitch=Math.max(-1.55,Math.min(1.55,GLR.cam.pitch+(e.clientY-ly)*0.005));
      lx=e.clientX; ly=e.clientY;
      camApplyOrbit();   /* 轨道相机：yaw/pitch 变了要重算 eye，否则画面原地不动 */
    }
  });
  cv.addEventListener('pointerup', function(e){
    if(mode === 'gizmo'){ gizEnd(); mode=null; dragging=false; GLR._pick=-1; return; }
    if(mode==='actor' && GLR._drag){ var d=GLR._drag; send('setActorPos', { ri:d.ri, x:d.x, y:d.y, z:d.z, commit:true }); GLR._drag=null; }
    if(mode === 'sun' && sunDrag){
      GLR._lightEditing = 0;
      /* 选中了属性关键帧 → 写进那一帧；否则写场景默认光照。key=true 表示"落一帧"。 */
      send('setSceneLight', { time:GLR.env.time, sun:GLR.env.sun, key:!!window._selPropKey, tick:(window.bbsState||{}).cursor||0 });
      sunDrag = null;
    }
    mode=null; dragging=false; GLR._pick=-1;
  });
  /* 滚轮：轨道相机推拉（改 dist，eye 由 target/dist 反算） */
  cv.addEventListener('wheel', function(e){
    /* 乘性步长：靠近时 0.89、远处 1.12，同样滚一格视觉变化量基本一致 */
    camZoom(e.deltaY > 0 ? 1.12 : 0.89);
    e.preventDefault();
  }, {passive:false});

  /* WASD 平移、空格/E 上升、Shift/Q 下降 —— 只在指针位于预览区内时生效，
     并在捕获阶段吃掉按键，避免触发全局快捷键（S=吸附开关、空格=播放/暂停）。 */
  (function(){
    /* 焦点范围取整个预览区（.viewport-wrap），**不是只取 canvas** ——
       canvas 上面还压着 gizmo、选中框、右上角那几个工具按钮，
       鼠标一挪到那些地方，canvas 立刻派 pointerleave，WASD 当场失效
       （"移动动不了"就是这么来的）。
       注：这里曾有半成品"接管吞点击"块引用未定义的 camGrab/camGrabEnter，
       每次点预览区必抛 ReferenceError —— 已整体摘除；相机交互走上面 canvas
       自带的 orbit/gizmo/actor/sun 四套 pointer 处理（7393 起），职责不重复。 */
    var vpFocus = cv.closest('.viewport-wrap') || cv;
    vpFocus.addEventListener('pointerenter', function(){ GLR._vpFocus = true; });
    vpFocus.addEventListener('pointerdown', function(){ GLR._vpFocus = true; });
    vpFocus.addEventListener('pointerleave', function(){ GLR._vpFocus = false; GLR.keys = {}; });
    /* ===== Inspector：右上角小窗，编辑选中片段的属性（时间轴只看关键帧，内容在这里改） ===== */
  function findClipStateById(id){
    var s = window.bbsState || {};
    var out = null;
    (s.tracks || []).forEach(function(t){
      (t.clips || []).forEach(function(c){ if(c.id === id){ out = { clip: c, track: t }; } });
    });
    return out;
  }
  /* ===== 角色属性检视面板（规范 §3.5/§3.6） =====
     检视面板不从代码写死属性列表，而是从属性注册表（window.bbsPropRegistry）渲染。
     每个可关键帧属性右侧有 ◆ 按钮（三态：空心灰◇=无轨 / 菱形中间-=有轨但当前tick无帧 / 高亮◆=当前tick有帧）。
     编辑值：未关键帧→写回角色 config 静态值（setActorProp）；已关键帧→在该 tick 落/改一帧（actorPropKeyMove）。
     关键帧数据存场景级 actorPropTracks（Java 侧），由 pushActorProps 推到本页面。 */
  window.bbsActorProps = window.bbsActorProps || { tracks: [], values: {}, ri: -1, actorId: '' };
  window.bbsPropRegistry = window.bbsPropRegistry || [];

  function actorPropFindTrack(ri, key){
    var tr = window.bbsActorProps.tracks || [];
    for (var i=0;i<tr.length;i++){ if(tr[i].ri === ri && tr[i].key === key) return tr[i]; }
    return null;
  }
  function actorPropKeyAt(track, tick){
    if(!track || !track.keys) return null;
    for (var i=0;i<track.keys.length;i++){ if(track.keys[i].tick === tick) return track.keys[i]; }
    return null;
  }
  function actorPropTrackValueAt(track, cursor){
    if(!track || !track.keys || !track.keys.length) return null;
    var best = null;
    for (var i=0;i<track.keys.length;i++){
      if(track.keys[i].tick <= cursor && (best === null || track.keys[i].tick > best.tick)) best = track.keys[i];
    }
    return best ? best.value : null;
  }
  function actorPropKeyState(ri, key, cursor){
    var t = actorPropFindTrack(ri, key);
    if(!t || !t.keys || !t.keys.length) return 'none';
    if(actorPropKeyAt(t, cursor)) return 'on';
    return 'mid';
  }
  function actorPropDisplayValue(ri, key, type, cursor){
    var t = actorPropFindTrack(ri, key);
    var kv = t ? actorPropTrackValueAt(t, cursor) : null;
    if(kv !== null && kv !== undefined) return kv;
    var vals = window.bbsActorProps.values || {};
    return vals[key];
  }
  function actorPropParseInput(inp, type){
    if(type === 'vec3'){
      var parts = String(inp.value).split(',').map(function(s){ return parseFloat(s) || 0; });
      while(parts.length < 3) parts.push(0);
      return parts.slice(0,3);
    }
    if(type === 'int') return parseInt(inp.value, 10) || 0;
    if(type === 'bool') return inp.type === 'checkbox' ? (inp.checked ? 1 : 0) : (parseFloat(inp.value) || 0);
    return parseFloat(inp.value) || 0;
  }
  function renderActorPropInput(key, type, value, spec){
    var id = 'apv_' + key.replace(/[^a-zA-Z0-9_]/g,'_');
    if(type === 'bool'){
      var chk = (value === true || value === 1 || value === '1' || value === 'true') ? 'checked' : '';
      return '<input id="'+id+'" type="checkbox" data-key="'+escapeHtml(key)+'" data-type="bool" '+chk+'>';
    }
    if(type === 'color'){
      var col = (typeof value === 'string' && value) ? value : '#ffffff';
      return '<input id="'+id+'" type="text" data-key="'+escapeHtml(key)+'" data-type="color" value="'+escapeHtml(col)+'" style="width:90px">';
    }
    if(type === 'enum'){
      var opts = (spec && spec.options) ? spec.options : [];
      var sel = '<select id="'+id+'" data-key="'+escapeHtml(key)+'" data-type="enum">';
      opts.forEach(function(o){ var v = (typeof o === 'object') ? o.value : o; var l = (typeof o === 'object') ? o.label : o; sel += '<option value="'+escapeHtml(String(v))+'"'+(String(v)===String(value)?' selected':'')+'>'+escapeHtml(String(l))+'</option>'; });
      sel += '</select>';
      return sel;
    }
    if(type === 'vec3'){
      var arr = (Array.isArray(value)) ? value : [0,0,0];
      return '<input id="'+id+'" type="text" data-key="'+escapeHtml(key)+'" data-type="vec3" value="'+escapeHtml(arr.join(','))+'" style="width:120px" title="x,y,z">';
    }
    var min = (spec && typeof spec.min === 'number') ? spec.min : (type==='int'?null:0);
    var max = (spec && typeof spec.max === 'number') ? spec.max : (type==='int'?null:1);
    if(min !== null && max !== null){
      var step = (type==='int') ? 1 : ((max-min)/100);
      var num = (typeof value === 'number') ? value : 0;
      return '<input id="'+id+'" type="range" data-key="'+escapeHtml(key)+'" data-type="'+type+'" min="'+min+'" max="'+max+'" step="'+step+'" value="'+num+'"><span class="ap-num">'+num+'</span>';
    }
    var nv = (typeof value === 'number') ? value : 0;
    return '<input id="'+id+'" type="number" data-key="'+escapeHtml(key)+'" data-type="'+type+'" value="'+nv+'">';
  }
  function renderActorPropStrip(ri, key, cursor){
    var t = actorPropFindTrack(ri, key);
    if(!t || !t.keys || !t.keys.length) return '<span class="ap-strip-empty">无关键帧</span>';
    var s = '';
    t.keys.forEach(function(k){
      var on = (k.tick === cursor) ? ' on' : '';
      s += '<span class="ap-kf'+on+'" data-tick="'+k.tick+'" title="tick '+k.tick+'：'+k.value+'">●</span>';
    });
    return s;
  }
  /* ◆ 三态菱形图标：
   *   none 空心       = 该通道还没有任何关键帧，点击打帧
   *   mid  实心       = 有轨，但播放头不在帧上，点击打帧
   *   on   实心加横杠 = 播放头正好在帧上，点击即删（横杠就是"减掉这一帧"的意思） */
  function kfIconSvg(state){
    var fill = (state === 'none') ? 'none' : 'currentColor';
    var bar = (state === 'on')
      ? '<line class="kf-minus" x1="4.6" y1="8" x2="11.4" y2="8" stroke-width="1.7" stroke-linecap="round"/>'
      : '';
    return '<svg class="kf-ico" viewBox="0 0 16 16" width="13" height="13">'
         + '<path d="M8 1.5 L14.5 8 L8 14.5 L1.5 8 Z" fill="'+fill+'" stroke="currentColor" stroke-width="1.5"/>' + bar
         + '</svg>';
  }
  /* 自定义曲线/缓动图标：S 形贝塞尔曲线，表达“此帧带曲线/缓动” */
  function curveIconSvg(){
    return '<svg class="cu-ico" viewBox="0 0 16 16" width="13" height="13" aria-hidden="true">'
      + '<path d="M1.5 11.5 C 4 11.5, 5.5 4.5, 8 4.5 S 12 11.5, 14.5 4.5" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>'
      + '</svg>';
  }
  /* 关闭图标（替代文字 ✕） */
  function closeIconSvg(){
    return '<svg class="x-ico" viewBox="0 0 16 16" width="12" height="12" aria-hidden="true">'
      + '<path d="M3.5 3.5 L12.5 12.5 M12.5 3.5 L3.5 12.5" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>'
      + '</svg>';
  }
  /* 某变换通道在播放头所在帧是否带“可见曲线”（bezier 或任意缓动，linear/const/step 不画） */
  function transformCurveFlag(k){
    var c = (window.bbsActorChannels || {})[k];
    if(!c || c.index < 0 || !c.keys) return '';
    var kf = c.keys[c.index];
    if(!kf || !kf.interp) return '';
    return (kf.interp !== 'linear' && kf.interp !== 'constant' && kf.interp !== 'step') ? curveIconSvg() : '';
  }
  /* 变换通道 ◆ 的三态：读 Java 推来的 bbsActorChannels（index = 播放头所在帧下标，-1 = 当前无帧） */
  function transformKeyState(key){
    var c = (window.bbsActorChannels || {})[key];
    if(!c || !c.has) return 'none';
    return (c.index >= 0) ? 'on' : 'mid';
  }
  function transformKeyTitle(key){
    return transformKeyState(key) === 'on' ? '删除当前关键帧' : '在当前播放头打关键帧';
  }
  function actorTransformRow(key, label, val){
    var step = (key === 'scale') ? '0.01' : '0.05';
    var st = transformKeyState(key);
    return '<div class="actor-prop-row">'
      + '<label class="ap-label">'+label+'</label>'
      + '<input type="number" step="'+step+'" data-tf="'+key+'" value="'+val+'">'
      + '<button class="ap-key-btn state-'+st+'" data-tf="'+key+'" title="'+transformKeyTitle(key)+'">'+kfIconSvg(st)+'</button>'
      + '<span class="kf-curve-flag" data-cf="'+key+'">'+transformCurveFlag(key)+'</span>'
      + '</div>';
  }
  function renderActorInspector(body, title){
    title.textContent = '角色属性';
    var af = window.bbsActorFocus || { ri:-1, actorId:'' };
    var ri = af.ri;
    var tr = window.bbsActorTransform || null;
    var meta = window.bbsActorMeta || null;
    var reg = window.bbsPropRegistry || [];
    var cursor = (window.bbsState||{}).cursor || (GLR._cursor||0);
    var html = '';

    /* 变换：方块坐标，与 gizmo/setActorPos 同一套；选谁都有，可直接改/关键帧（方案 A） */
    html += '<div class="insp-group-title">变换 <button class="ap-curve-open" id="inspCurveBtn" title="打开关键帧曲线编辑器（缓动 / 贝塞尔拖拽）">' + curveIconSvg() + ' 曲线</button></div>';
    html += actorTransformRow('x', 'X', tr ? (+tr.x).toFixed(2) : '0.00');
    html += actorTransformRow('y', 'Y', tr ? (+tr.y).toFixed(2) : '0.00');
    html += actorTransformRow('z', 'Z', tr ? (+tr.z).toFixed(2) : '0.00');
    html += actorTransformRow('yaw', '偏航°', tr ? Math.round(tr.yaw) : 0);
    html += actorTransformRow('pitch', '俯仰°', tr ? Math.round(tr.pitch) : 0);
    html += actorTransformRow('scale', '缩放', tr ? (+tr.scale).toFixed(2) : '1.00');

    /* 基础：角色自身属性（与动作编辑器解耦） */
    html += '<div class="insp-group-title">基础</div>';
    if(meta){
      html += '<div class="actor-prop-row"><label class="ap-label">名称</label><input type="text" data-meta="label" value="'+escapeHtml(meta.label||'')+'"></div>';
      html += '<div class="actor-prop-row"><label class="ap-label">启用</label><input type="checkbox" data-meta="enabled" '+(meta.enabled?'checked':'')+'></div>';
      html += '<div class="actor-prop-row"><label class="ap-label">阴影</label><input type="checkbox" data-meta="shadow" '+(meta.shadow?'checked':'')+'></div>';
      html += '<div class="actor-prop-row"><label class="ap-label">第一人称</label><input type="checkbox" data-meta="fp" '+(meta.fp?'checked':'')+'></div>';
    } else {
      html += '<div class="insp-empty">读取角色信息中…</div>';
    }

    /* 骨骼/肢体：列出模型真实的 group（层级顺序）。当前 WebGL 把模型烘成整块 quads，
       逐骨骼位置还不能在预览里绘制，这里如实显示"不可调"，不摆假滑块骗人。
       整体位置/旋转/缩放用上面的「变换」分组，blink/scale/opacity 走属性轨+曲线编辑器。 */
    html += '<div class="insp-group-title">骨骼 / 肢体</div>';
    var bones = (window.bbsActorBones || {})[ri] || [];
    if(bones.length){
      html += '<div class="insp-empty" style="margin-bottom:6px">该角色模型含 ' + bones.length + ' 个肢体（模型真实层级）</div>';
      bones.forEach(function(b){
        var indent = b.parent ? '　└ ' : '';
        html += '<div class="actor-prop-row bone-row" title="' + escapeHtml(b.parent ? ('父对象：' + b.parent) : '根骨骼') + '">'
          + '<label class="ap-label">' + indent + escapeHtml(b.id || '(未命名)') + '</label>'
          + '<span class="ap-num">' + (b.visible === false ? '隐藏' : '可见') + '</span></div>';
      });
      html += '<p class="st-note" style="margin:6px 0">逐肢体位移/旋转需在模型烘焙层分块渲染，当前预览不支持；整体变换请在上方「变换」分组调整并打帧。</p>';
    } else {
      html += '<div class="insp-empty">该角色没有模型骨骼（非模型角色或未加载模型）</div>';
    }

    /* 属性：模块值 / 脚本注册（原检视面板逻辑），按 group 分组 */
    if(reg.length){
      var groups = {};
      reg.forEach(function(spec){ var g = spec.group || '属性'; (groups[g] = groups[g]||[]).push(spec); });
      Object.keys(groups).forEach(function(g){
        html += '<div class="insp-group-title">'+escapeHtml(g)+'</div>';
        groups[g].forEach(function(spec){
          var key = spec.key, type = spec.type || 'float', label = spec.label || key;
          var value = actorPropDisplayValue(ri, key, type, cursor);
          var kfState = actorPropKeyState(ri, key, cursor);
          var kf = spec.keyframeable ? '<button class="ap-key-btn state-'+kfState+'" data-key="'+escapeHtml(key)+'" data-type="'+type+'" title="'+(kfState === 'on' ? '删除当前关键帧' : '在当前播放头打关键帧')+'">'+kfIconSvg(kfState)+'</button>' : '';
          var tip = spec.description ? escapeHtml(spec.description) : (spec.module ? ('模块参数 · ' + escapeHtml(spec.module)) : '');
          html += '<div class="actor-prop-row" data-key="'+escapeHtml(key)+'" data-type="'+type+'" title="'+tip+'">'
                + '<label class="ap-label" title="'+tip+'">'+escapeHtml(label)+'</label>'
                + renderActorPropInput(key, type, value, spec)
                + kf + '</div>';
          html += '<div class="ap-strip" data-key="'+escapeHtml(key)+'">'+renderActorPropStrip(ri, key, cursor)+'</div>';
        });
      });
    } else {
      html += '<div class="insp-group-title">属性</div><div class="insp-empty">该角色无模块/脚本注册属性<br><span>挂模块或调 bbs.registerProperty 后此处出现</span></div>';
    }

    body.innerHTML = html;
    var curveBtn = document.getElementById('inspCurveBtn');
    if(curveBtn) curveBtn.onclick = function(){
      /* 优先打开播放头所在帧的通道；没有帧就提示先打帧，不摆空编辑器。 */
      var pick = null;
      ['y','x','z','yaw','pitch','scale'].some(function(k){
        var c = (window.bbsActorChannels || {})[k];
        if(c && c.has){ pick = k; return true; }
        return false;
      });
      if(pick) openCurveEditor(pick);
      else if(typeof toast === 'function') toast('该角色还没有关键帧，先点变换行右侧的 ◆ 打帧再调曲线');
    };
    wireActorTransformInputs(ri);
    wireActorMetaInputs(ri);
    wireActorPropInputs(ri);
    wireActorPropKeyButtons(ri);
    wireActorPropStrip(ri);
  }
  function wireActorTransformInputs(ri){
    document.querySelectorAll('#inspBody [data-tf]').forEach(function(el){
      if(el.tagName === 'BUTTON'){
        el.addEventListener('click', function(){
          var k = el.getAttribute('data-tf');
          var c = (window.bbsActorChannels || {})[k];
          /* 播放头正落在帧上：点它删掉（◆ 中间那道横杠就是这个意思） */
          if(transformKeyState(k) === 'on' && c){
            send('aeDelKeyframe', { channel: k, index: c.index });
            return;
          }
          var inp = document.querySelector('#inspBody input[data-tf="'+k+'"]');
          var val = inp ? (parseFloat(inp.value) || 0) : 0;
          var o = { ri: ri, commit: true }; o[k] = val;
          send('setActorPos', o);
        });
        el.addEventListener('contextmenu', function(e){ e.preventDefault(); openCurveEditor(k); });
        return;
      }
      el.addEventListener('change', function(){
        var k = el.getAttribute('data-tf');
        var val = parseFloat(el.value) || 0;
        var o = { ri: ri, commit: true }; o[k] = val;
        send('setActorPos', o);
      });
    });
  }
  function wireActorMetaInputs(ri){
    document.querySelectorAll('#inspBody [data-meta]').forEach(function(inp){
      inp.addEventListener('change', function(){
        var k = inp.getAttribute('data-meta');
        var v = (inp.type === 'checkbox') ? inp.checked
              : (inp.type === 'number' ? (parseInt(inp.value, 10) || 0) : inp.value);
        send('setActorMeta', { ri: ri, key: k, value: v });
      });
    });
  }
  function wireActorPropInputs(ri){
    document.querySelectorAll('#inspBody .actor-prop-row input, #inspBody .actor-prop-row select').forEach(function(inp){
      var ev = (inp.type === 'range' || inp.type === 'checkbox') ? 'input' : 'change';
      inp.addEventListener(ev, function(){
        var key = inp.getAttribute('data-key'), type = inp.getAttribute('data-type');
        var v = actorPropParseInput(inp, type);
        var af = window.bbsActorFocus || { ri:-1, actorId:'' };
        var cursor = (window.bbsState||{}).cursor || (GLR._cursor||0);
        if(actorPropKeyState(af.ri, key, cursor) !== 'none'){
          send('actorPropKeyMove', { ri: af.ri, key: key, tick: cursor, value: (type==='vec3'? (Array.isArray(v)?v[0]:0) : (typeof v==='number'?v:0)) });
        } else {
          send('setActorProp', { actorId: af.actorId, key: key, value: v, type: type });
        }
      });
    });
  }
  function wireActorPropKeyButtons(ri){
    document.querySelectorAll('#inspBody .ap-key-btn').forEach(function(btn){
      btn.addEventListener('click', function(){
        var key = btn.getAttribute('data-key'), type = btn.getAttribute('data-type');
        var af = window.bbsActorFocus || { ri:-1, actorId:'' };
        var cursor = (window.bbsState||{}).cursor || (GLR._cursor||0);
        var kfState = actorPropKeyState(af.ri, key, cursor);
        if(kfState === 'on'){
          send('actorPropKeyDelete', { ri: af.ri, key: key, tick: cursor });
        } else {
          var v = actorPropDisplayValue(af.ri, key, type, cursor);
          send('actorPropKeyMove', { ri: af.ri, key: key, tick: cursor, value: (typeof v==='number'? v : 0) });
        }
      });
    });
  }
  function wireActorPropStrip(ri){
    document.querySelectorAll('#inspBody .ap-strip .ap-kf').forEach(function(el){
      el.addEventListener('click', function(e){ e.stopPropagation(); var t = parseInt(el.getAttribute('data-tick'),10)||0; send('setCursor', { tick: t }); });
    });
  }
  function syncActorInspectorInputs(cursor){
    /* 变换（方块坐标）：从 window.bbsActorTransform 同步；提交编辑/跳转游标时由 pushActorInspector 刷新 */
    var tr = window.bbsActorTransform;
    if(tr){
      ['x','y','z','yaw','pitch','scale'].forEach(function(k){
        var inp = document.querySelector('#inspBody input[data-tf="'+k+'"]');
        if(inp && document.activeElement !== inp){
          inp.value = (k === 'yaw' || k === 'pitch') ? Math.round(tr[k]) : (+tr[k]).toFixed(2);
        }
      });
    }
    document.querySelectorAll('#inspBody .actor-prop-row[data-key]').forEach(function(row){
      var key = row.getAttribute('data-key'), type = row.getAttribute('data-type');
      var ri = (window.bbsActorFocus||{}).ri || -1;
      var value = actorPropDisplayValue(ri, key, type, cursor);
      if(value === undefined || value === null) return;
      var inputs = row.querySelectorAll('input,select');
      inputs.forEach(function(inp){
        if(document.activeElement === inp) return;
        if(inp.type === 'checkbox'){ inp.checked = (value === 1 || value === true || value === '1'); }
        else if(type === 'vec3'){ if(Array.isArray(value)) inp.value = value.join(','); }
        else if(inp.type === 'range'){ inp.value = value; var sp = inp.parentNode.querySelector('.ap-num'); if(sp) sp.textContent = value; }
        else { inp.value = value; }
      });
      var btn = row.querySelector('.ap-key-btn');
      if(btn){ var st = actorPropKeyState(ri, key, cursor); btn.className = 'ap-key-btn state-'+st; btn.innerHTML = kfIconSvg(st); }
    });
    /* 变换行的 ◆ 跟着播放头走：跳帧 / 打帧 / 删帧之后重刷三态与图标 */
    ['x','y','z','yaw','pitch','scale'].forEach(function(k){
      var b = document.querySelector('#inspBody .ap-key-btn[data-tf="'+k+'"]');
      if(!b) return;
      var st = transformKeyState(k);
      b.className = 'ap-key-btn state-'+st;
      b.title = transformKeyTitle(k);
      b.innerHTML = kfIconSvg(st);
      var f = document.querySelector('#inspBody .kf-curve-flag[data-cf="'+k+'"]');
      if(f) f.innerHTML = transformCurveFlag(k);
    });
  }
  /* ===== 关键帧曲线 / 缓动编辑器 =====
   * 引擎原生就把缓动（Interpolations 全套）和贝塞尔切线（lx/ly/rx/ry）挂在关键帧上，
   * 以前只是没人把旋钮露出来。这里做的事：选帧 → 下拉选缓动 / 拖手柄改切线。
   * 右手柄 (rx,ry) 与左手柄 (lx,ly) 都是相对该帧的偏移（tick / 值），与
   * Java BezierUtils 的 x1=aRx/w、y1=aRy/h、x2=(w-bLx)/w、y2=(h+bLy)/h 严格对应。 */
  var EASE_FN = {
    linear: function(t){ return t; },
    constant: function(t){ return 0; },
    sine: function(t){ return 1 - Math.cos(t * Math.PI / 2); },
    circle: function(t){ return 1 - Math.sqrt(Math.max(0, 1 - t * t)); },
    quad: function(t){ return t * t; },
    cubic: function(t){ return t * t * t; },
    quart: function(t){ return t * t * t * t; },
    quint: function(t){ return t * t * t * t * t; },
    exp: function(t){ return t <= 0 ? 0 : Math.pow(2, 10 * (t - 1)); },
    back: function(t){ var c = 1.70158; return t * t * ((c + 1) * t - c); },
    elastic: function(t){
      if(t <= 0 || t >= 1) return t;
      return -Math.pow(2, 10 * (t - 1)) * Math.sin(((t - 1) * 10 - 0.75) * (2 * Math.PI) / 3);
    },
    bounce: function(t){
      var n = 7.5625, d = 2.75;
      if(t < 1 / d) return n * t * t;
      if(t < 2 / d){ t -= 1.5 / d; return n * t * t + 0.75; }
      if(t < 2.5 / d){ t -= 2.25 / d; return n * t * t + 0.9375; }
      t -= 2.625 / d; return n * t * t + 0.984375;
    }
  };
  var EASE_OPTS = [
    ['linear','线性'], ['constant','常量'], ['step','阶跃'],
    ['sine_in','正弦·缓入'], ['sine_out','正弦·缓出'], ['sine_inout','正弦·缓入缓出'],
    ['circle_in','圆弧·缓入'], ['circle_out','圆弧·缓出'], ['circle_inout','圆弧·缓入缓出'],
    ['quad_in','二次·缓入'], ['quad_out','二次·缓出'], ['quad_inout','二次·缓入缓出'],
    ['cubic_in','三次·缓入'], ['cubic_out','三次·缓出'], ['cubic_inout','三次·缓入缓出'],
    ['quart_in','四次·缓入'], ['quart_out','四次·缓出'], ['quart_inout','四次·缓入缓出'],
    ['quint_in','五次·缓入'], ['quint_out','五次·缓出'], ['quint_inout','五次·缓入缓出'],
    ['exp_in','指数·缓入'], ['exp_out','指数·缓出'], ['exp_inout','指数·缓入缓出'],
    ['back_in','回弹·缓入'], ['back_out','回弹·缓出'], ['back_inout','回弹·缓入缓出'],
    ['elastic_in','弹性·缓入'], ['elastic_out','弹性·缓出'], ['elastic_inout','弹性·缓入缓出'],
    ['bounce_in','弹跳·缓入'], ['bounce_out','弹跳·缓出'], ['bounce_inout','弹跳·缓入缓出'],
    ['bezier','自定义贝塞尔（可拖手柄）']
  ];
  var CH_LABEL = { x:'X 位置', y:'Y 位置', z:'Z 位置', yaw:'偏航', pitch:'俯仰', scale:'缩放' };
  var curveEd = { ch:null, sel:0, drag:null, w:420, h:250 };

  /* 切线源码：out(rx,ry) in(lx,ly)。数值可正可负、可斜可绕，不限制 ry/ly 为 0。
   * 序列化给画布显示；解析时只认两个函数，缺项沿用当前值，非法输入返回 null 由调用方提示。 */
  function bezierSourceOf(k){
    if(!k) return '';
    return 'out(' + (+k.rx).toFixed(2) + ',' + (+k.ry).toFixed(2) + ') in('
      + (+k.lx).toFixed(2) + ',' + (+k.ly).toFixed(2) + ')';
  }
  function parseBezierSource(text, base){
    var out = { rx:base.rx, ry:base.ry, lx:base.lx, ly:base.ly };
    var m = /out\(\s*([-+]?[\d.]+)\s*,\s*([-+]?[\d.]+)\s*\)/.exec(text || '');
    var n = /in\(\s*([-+]?[\d.]+)\s*,\s*([-+]?[\d.]+)\s*\)/.exec(text || '');
    if(m){ out.rx = parseFloat(m[1]); out.ry = parseFloat(m[2]); }
    if(n){ out.lx = parseFloat(n[1]); out.ly = parseFloat(n[2]); }
    if(!m && !n) return null;
    if(!isFinite(out.rx + out.ry + out.lx + out.ly)) return null;
    /* 值方向 (ry/ly) 完全放开（超调/回弹靠它）；时间方向 (rx/lx) 必须留在段内：
     * Java BezierUtils 有 clamp(x1/x2, 0, 1)，前端不夹会算出两条不同的曲线。 */
    out.rx = Math.max(0.01, out.rx);
    out.lx = Math.max(0.01, out.lx);
    return out;
  }
  function syncBezierSource(){
    var host = document.getElementById('curveEditor');
    if(!host || !curveEd.ch) return;
    var d = curveData(curveEd.ch);
    var k = d && d.keys[curveEd.sel];
    var code = host.querySelector('.ce-src-code');
    if(code && k && document.activeElement !== code) code.value = bezierSourceOf(k);
  }
  function applyBezierSource(){
    var host = document.getElementById('curveEditor');
    var code = host && host.querySelector('.ce-src-code');
    var d = curveData(curveEd.ch);
    var k = d && d.keys[curveEd.sel];
    if(!code || !k) return;
    var parsed = parseBezierSource(code.value, k);
    if(!parsed){ if(typeof toast==='function') toast('切线源码格式不对：应为 out(rx,ry) in(lx,ly)', true); return; }
    k.rx = parsed.rx; k.ry = parsed.ry; k.lx = parsed.lx; k.ly = parsed.ly;
    if(k.interp !== 'bezier') send('aeSetKeyInterp', { channel:curveEd.ch, index:curveEd.sel, interp:'bezier' });
    send('aeSetKeyBezier', { channel:curveEd.ch, index:curveEd.sel, lx:k.lx, ly:k.ly, rx:k.rx, ry:k.ry });
    code.value = bezierSourceOf(k);
    drawCurve();
  }

  function easeFnFor(key){
    var m = /^(sine|circle|quad|cubic|quart|quint|exp|back|elastic|bounce)_(in|out|inout)$/.exec(key || '');
    if(!m) return EASE_FN.linear;
    var base = EASE_FN[m[1]] || EASE_FN.linear;
    if(m[2] === 'out') return function(t){ return 1 - base(1 - t); };
    if(m[2] === 'inout') return function(t){ return t < 0.5 ? base(2 * t) / 2 : 1 - base(2 - 2 * t) / 2; };
    return base;
  }
  function curveData(key){ return (window.bbsActorChannels || {})[key] || null; }
  /* 三次贝塞尔，P0=0 / P3=1，只给一个中间控制量 */
  function bez1(p1, p2, t){
    var u = 1 - t;
    return 3 * u * u * t * p1 + 3 * u * t * t * p2 + t * t * t;
  }
  /* 段内取值：bezier 走引擎同一套公式，其余走缓动函数 */
  function curveSegValue(a, b, x){
    if(a.interp === 'bezier'){
      var w = b.tick - a.tick, h = b.value - a.value;
      if(Math.abs(w) < 1e-6) return a.value;
      if(Math.abs(h) < 1e-6) h = 0.00001;
      /* 与 Java BezierUtils 严格一致：时间方向句柄夹到 [0,1] 保证 X(t) 单调可逆，
       * 值方向 (ry/ly) 不夹；h==0 用 0.00001 归一化、末尾乘回 h 抵消（水平段鼓包）。 */
      var x1 = Math.max(0, Math.min(1, a.rx / w)), y1 = a.ry / h;
      var x2 = Math.max(0, Math.min(1, (w - b.lx) / w)), y2 = (h + b.ly) / h;
      var lo = 0, hi = 1, t = x, i;
      for(i = 0; i < 24; i++){ t = (lo + hi) / 2; if(bez1(x1, x2, t) < x) lo = t; else hi = t; }
      return bez1(y1, y2, t) * h + a.value;
    }
    return a.value + (b.value - a.value) * easeFnFor(a.interp)(x);
  }
  function curveRange(){
    var keys = curveData(curveEd.ch).keys;
    var t0 = keys[0].tick, t1 = keys[keys.length - 1].tick;
    var v0 = keys[0].value, v1 = keys[0].value;
    keys.forEach(function(k){ v0 = Math.min(v0, k.value); v1 = Math.max(v1, k.value); });
    if(t1 - t0 < 1) t1 = t0 + 1;
    if(v1 - v0 < 0.0001){ v0 -= 1; v1 += 1; }
    var pad = (v1 - v0) * 0.15;
    return { t0:t0, t1:t1, v0:v0 - pad, v1:v1 + pad };
  }
  function curveXY(t, v, r){
    var m = 22, W = curveEd.w, H = curveEd.h;
    return [ m + (t - r.t0) / (r.t1 - r.t0) * (W - m * 2), H - m - (v - r.v0) / (r.v1 - r.v0) * (H - m * 2) ];
  }
  function curveInvXY(px, py, r){
    var m = 22, W = curveEd.w, H = curveEd.h;
    return { t: r.t0 + (px - m) / (W - m * 2) * (r.t1 - r.t0), v: r.v0 + (H - m - py) / (H - m * 2) * (r.v1 - r.v0) };
  }
  function openCurveEditor(key){
    var d = curveData(key);
    if(!d || !d.keys || !d.keys.length) return;   /* 没帧就没曲线可调，先打帧 */
    curveEd.ch = key;
    curveEd.sel = (d.index >= 0) ? d.index : 0;
    var host = document.getElementById('curveEditor');
    if(!host){
      host = document.createElement('div');
      host.id = 'curveEditor';
      host.className = 'curve-ed';
      host.onclick = function(e){ if(e.target === host) closeCurveEditor(); };
      document.body.appendChild(host);
    }
    host.innerHTML = '<div class="ce-panel">'
      + '<div class="ce-head">' + curveIconSvg() + '<span class="ce-title">曲线 · ' + (CH_LABEL[key] || key) + '</span>'
      + '<button class="ce-close" title="关闭">' + closeIconSvg() + '</button></div>'
      + '<div class="ce-row"><label>该帧缓动</label><select class="ce-ease"></select></div>'
      + '<canvas class="ce-canvas" width="' + curveEd.w + '" height="' + curveEd.h + '"></canvas>'
      + '<div class="ce-foot"><span class="ce-hint">点圆点选帧 · 拖方块手柄改切线 · 右键手柄复位</span>'
      + '<span class="ce-nums"></span></div>'
      + '<div class="ce-src"><div class="ce-src-head"><span>切线源码（与手柄双向同步）</span>'
      + '<button class="ce-src-apply" title="把源码写回手柄">应用</button>'
      + '<button class="ce-src-copy" title="复制当前帧源码">复制</button></div>'
      + '<textarea class="ce-src-code" spellcheck="false" wrap="off" rows="4"></textarea>'
      + '<div class="ce-src-hint">语法：out(rx,ry) in(lx,ly) · 例 out(8,2.5) in(6,-1) · ry/ly 任意（超调/回弹），rx/lx 留在段内</div>'
      + '</div></div>';
    host.style.display = 'block';
    var sel = host.querySelector('.ce-ease');
    EASE_OPTS.forEach(function(o){
      var op = document.createElement('option');
      op.value = o[0]; op.textContent = o[1]; sel.appendChild(op);
    });
    sel.onchange = function(){
      var dd = curveData(curveEd.ch);
      if(!dd || !dd.keys[curveEd.sel]) return;
      send('aeSetKeyInterp', { channel:curveEd.ch, index:curveEd.sel, interp:sel.value });
    };
    host.querySelector('.ce-close').onclick = closeCurveEditor;
    host.querySelector('.ce-src-apply').onclick = applyBezierSource;
    host.querySelector('.ce-src-copy').onclick = function(){
      var code = host.querySelector('.ce-src-code');
      if(code && code.value && navigator.clipboard) navigator.clipboard.writeText(code.value);
    };
    var cv = host.querySelector('.ce-canvas');
    cv.onmousedown = curveMouseDown;
    cv.onmousemove = curveMouseMove;
    cv.onmouseup = curveMouseUp;
    cv.onmouseleave = curveMouseUp;
    cv.oncontextmenu = function(e){ e.preventDefault(); curveResetHandle(); };
    drawCurve();
  }
  function closeCurveEditor(){
    var host = document.getElementById('curveEditor');
    if(host) host.style.display = 'none';
    curveEd.ch = null; curveEd.drag = null;
  }
  function curvePick(px, py){
    var keys = curveData(curveEd.ch).keys, r = curveRange(), best = null, bd = 9;
    function test(p, type, idx){
      var dx = p[0] - px, dy = p[1] - py, dist = Math.sqrt(dx * dx + dy * dy);
      if(dist < bd){ bd = dist; best = { type:type, index:idx }; }
    }
    var sk = keys[curveEd.sel], nxt = keys[curveEd.sel + 1];
    if(sk && sk.interp === 'bezier'){          /* 手柄优先于帧点 */
      test(curveXY(sk.tick + sk.rx, sk.value + sk.ry, r), 'out', curveEd.sel);
      if(nxt) test(curveXY(nxt.tick - nxt.lx, nxt.value + nxt.ly, r), 'in', curveEd.sel + 1);
      if(best) return best;
    }
    keys.forEach(function(k, i){ test(curveXY(k.tick, k.value, r), 'key', i); });
    return best;
  }
  function curveMouseDown(e){
    var rect = this.getBoundingClientRect();
    var hit = curvePick(e.clientX - rect.left, e.clientY - rect.top);
    if(!hit) return;
    if(hit.type === 'key'){ curveEd.sel = hit.index; drawCurve(); return; }
    curveEd.drag = hit;
  }
  function curveMouseMove(e){
    if(!curveEd.drag) return;
    var rect = this.getBoundingClientRect(), r = curveRange();
    var u = curveInvXY(e.clientX - rect.left, e.clientY - rect.top, r);
    var k = curveData(curveEd.ch).keys[curveEd.drag.index];
    if(!k) return;
    /* 拖动只在本地改预览，松手时才提交一次，免得每帧都重建整个页面 */
    if(curveEd.drag.type === 'out'){ k.rx = Math.max(0.2, u.t - k.tick); k.ry = u.v - k.value; }
    else { k.lx = Math.max(0.2, k.tick - u.t); k.ly = u.v - k.value; }
    drawCurve();
  }
  function curveMouseUp(){
    if(curveEd.drag){
      var k = curveData(curveEd.ch).keys[curveEd.drag.index];
      if(k) send('aeSetKeyBezier', { channel:curveEd.ch, index:curveEd.drag.index, lx:k.lx, ly:k.ly, rx:k.rx, ry:k.ry });
    }
    curveEd.drag = null;
  }
  function curveResetHandle(){
    var d = curveData(curveEd.ch);
    if(!d || !d.keys[curveEd.sel]) return;
    send('aeSetKeyBezier', { channel:curveEd.ch, index:curveEd.sel, lx:5, ly:0, rx:5, ry:0 });
  }
  function drawCurve(){
    var host = document.getElementById('curveEditor');
    if(!host || !curveEd.ch) return;
    var cv = host.querySelector('.ce-canvas');
    var d = curveData(curveEd.ch);
    if(!cv || !d || !d.keys || !d.keys.length) return;
    var g = cv.getContext('2d'), W = curveEd.w, H = curveEd.h, m = 22, keys = d.keys, r = curveRange(), i;
    g.clearRect(0, 0, W, H);
    g.strokeStyle = 'rgba(128,128,128,.22)'; g.lineWidth = 1;
    for(i = 0; i <= 4; i++){
      var gy = m + (H - m * 2) * i / 4, gx = m + (W - m * 2) * i / 4;
      g.beginPath(); g.moveTo(m, gy); g.lineTo(W - m, gy); g.stroke();
      g.beginPath(); g.moveTo(gx, m); g.lineTo(gx, H - m); g.stroke();
    }
    g.strokeStyle = '#4c9aff'; g.lineWidth = 2; g.beginPath();
    for(i = 0; i < keys.length - 1; i++){
      var a = keys[i], b = keys[i + 1];
      for(var j = 0; j <= 40; j++){
        var x = j / 40;
        var p = curveXY(a.tick + (b.tick - a.tick) * x, curveSegValue(a, b, x), r);
        if(i === 0 && j === 0) g.moveTo(p[0], p[1]); else g.lineTo(p[0], p[1]);
      }
    }
    if(keys.length > 1) g.stroke();
    keys.forEach(function(k, idx){
      var p = curveXY(k.tick, k.value, r);
      g.fillStyle = (idx === curveEd.sel) ? '#ffb020' : '#e6e6e6';
      g.strokeStyle = '#2a2a2a'; g.lineWidth = 1;
      g.beginPath(); g.arc(p[0], p[1], 4.5, 0, Math.PI * 2); g.fill(); g.stroke();
    });
    var sk = keys[curveEd.sel], nxt = keys[curveEd.sel + 1];
    if(sk && sk.interp === 'bezier'){
      var p0 = curveXY(sk.tick, sk.value, r);
      var pR = curveXY(sk.tick + sk.rx, sk.value + sk.ry, r);
      g.strokeStyle = '#ffb020'; g.lineWidth = 1.2;
      g.beginPath(); g.moveTo(p0[0], p0[1]); g.lineTo(pR[0], pR[1]); g.stroke();
      g.fillStyle = '#ffb020';
      g.beginPath(); g.rect(pR[0] - 3.5, pR[1] - 3.5, 7, 7); g.fill();
      if(nxt){
        var pb = curveXY(nxt.tick, nxt.value, r);
        var pL = curveXY(nxt.tick - nxt.lx, nxt.value + nxt.ly, r);
        g.beginPath(); g.moveTo(pb[0], pb[1]); g.lineTo(pL[0], pL[1]); g.stroke();
        g.beginPath(); g.rect(pL[0] - 3.5, pL[1] - 3.5, 7, 7); g.fill();
      }
    }
    var nums = host.querySelector('.ce-nums');
    if(nums && sk){
      nums.textContent = '帧 ' + sk.tick + ' · 值 ' + (+sk.value).toFixed(2)
        + ' · 出 (' + (+sk.rx).toFixed(1) + ',' + (+sk.ry).toFixed(2) + ')'
        + ' · 入 (' + (+sk.lx).toFixed(1) + ',' + (+sk.ly).toFixed(2) + ')';
    }
    var sel = host.querySelector('.ce-ease');
    if(sel && sk && sel.value !== sk.interp) sel.value = sk.interp;
    /* 手柄 ↔ 源码双向同步：任何重绘都把当前帧切线写回源码框，
     * 但用户正在编辑源码时不覆盖（否则打字被冲掉）。非 bezier 帧标注提示。 */
    var code = host.querySelector('.ce-src-code');
    if(code && document.activeElement !== code){
      if(sk && sk.interp === 'bezier') code.value = bezierSourceOf(sk);
      else if(sk) code.value = '/* 当前帧缓动：' + sk.interp + '（选“自定义贝塞尔”后可编辑切线） */';
    }
  }

  function applyActorPropsAtCursor(){
    var ap = window.bbsActorProps;
    if(!ap || !ap.tracks || !ap.tracks.length) return;
    var cursor = GLR._cursor || 0;
    ap.live = ap.live || {};
    ap.tracks.forEach(function(t){
      var v = actorPropTrackValueAt(t, cursor);
      if(v === null || v === undefined) v = (ap.values && ap.values[t.key] !== undefined) ? ap.values[t.key] : null;
      ap.live[t.ri+':'+t.key] = v;
      if(GLR.models && GLR.models[t.ri]){ GLR.models[t.ri].props = GLR.models[t.ri].props || {}; GLR.models[t.ri].props[t.key] = v; }
    });
    if(window.bbsActorFocus && window.bbsActorFocus.ri >= 0){
      syncActorInspectorInputs(cursor);
    }
  }
  window.applyActorPropsAtCursor = applyActorPropsAtCursor;
  window.bbsGlSetProperties = function(json){
    try { window.bbsPropRegistry = (typeof json === 'string') ? JSON.parse(json) : json; } catch(e){ window.bbsPropRegistry = []; }
    if(window.renderInspector) renderInspector(window.bbsState);
  };
  window.bbsGlSetActorProps = function(json){
    json = (typeof json === 'string') ? JSON.parse(json) : json;
    window.bbsActorFocus = { ri: (json && json.ri)|0, actorId: (json && json.actorId) || '' };
    window.bbsActorProps.values = (json && json.values) || {};
    window.bbsActorTransform = (json && json.transform) || null;   /* 方块坐标变换（与 setActorPos 同套） */
    window.bbsActorChannels = (json && json.channels) || null;     /* 各变换通道关键帧明细（含缓动/切线） */
    if(curveEd.ch) drawCurve();   /* 曲线编辑器开着时，跟着新推来的通道数据重绘 */
    window.bbsActorMeta = (json && json.meta) || null;            /* 名称/开关/图层 */
    if(window.renderInspector) renderInspector(window.bbsState);
  };
  window.bbsGlSetActorPropKeys = function(json){
    json = (typeof json === 'string') ? JSON.parse(json) : json;
    window.bbsActorProps.tracks = (json && json.tracks) || [];
  };

  function renderInspector(){
    var box = document.getElementById('inspector');
    if(!box) return;
    var body = document.getElementById('inspBody');
    var title = document.getElementById('inspTitle');
    var ids = Array.from(selectedClips || []);
    title.textContent = ids.length > 1 ? ('片段 ×' + ids.length) : (ids.length ? '片段属性' : '属性');
    if(!ids.length){
      if(window.bbsActorFocus && window.bbsActorFocus.ri >= 0 && window.bbsPropRegistry && window.bbsPropRegistry.length){
        renderActorInspector(body, title);
      } else {
        body.innerHTML = '<div class="insp-empty">未选择片段 / 角色<br><span>在时间轴选中片段，或在预览区选中角色以编辑其属性</span></div>';
      }
      return;
    }
    var rows = '';
    ids.forEach(function(id){
      var st = findClipStateById(id);
      if(!st) return;
      var c = st.clip;
      rows += '<div class="insp-row"><label>名称</label><input data-k="title" data-id="' + id + '" value="' + String(c.title || '').replace(/"/g,'&quot;') + '"></div>';
      rows += '<div class="insp-row"><label>起始 tick</label><input data-k="tick" data-id="' + id + '" type="number" value="' + (c.tick || 0) + '"></div>';
      rows += '<div class="insp-row"><label>时长</label><input data-k="duration" data-id="' + id + '" type="number" min="1" value="' + (c.duration || 1) + '"></div>';
      rows += '<div class="insp-row"><label>轨道</label><input value="' + String(st.track.name || st.track.id || '').replace(/"/g,'&quot;') + '" readonly></div>';
      rows += '<div class="insp-btns"><button data-del="' + id + '">删除片段</button></div>';
    });
    body.innerHTML = rows || '<div>未选中</div>';
    body.querySelectorAll('input[data-k]').forEach(function(inp){
      inp.onchange = function(){
        var id = inp.getAttribute('data-id'), k = inp.getAttribute('data-k');
        var v = inp.value;
        if(k !== 'title') v = parseInt(v, 10) || 0;
        send('patchClip', { id: id, key: k, value: v });
      };
    });
    body.querySelectorAll('button[data-del]').forEach(function(btn){
      btn.onclick = function(){ var ids = Array.from(selectedClips); if(!ids.length) ids = [btn.getAttribute('data-del')]; send('deleteClips', { ids: ids }); selectedClips.clear(); renderInspector(); };
    });
  }
  window.renderInspector = renderInspector;
  /* inspX 的 DOM 在文件尾部（本脚本之后）才解析 —— 直接 getElementById 绑定会拿到
     null 并把整个脚本块从这一行炸断（后面 WASD、渲染接线全没跑，"点不动+不渲染"的总根因）。
     用事件委托，与解析顺序彻底解耦。 */
  document.addEventListener('click', function(e){
    var t = e.target;
    if(t && t.id === 'inspX'){ selectedClips.clear(); renderInspector(); }
  });

  var CAM_KEYS = { KeyW:1, KeyA:1, KeyS:1, KeyD:1, KeyQ:1, KeyE:1, Space:1, ShiftLeft:1, ShiftRight:1 };
    function camTyping(){
      var t = document.activeElement;
      if(t && (t.tagName === 'INPUT' || t.tagName === 'TEXTAREA' || t.isContentEditable)) return true;
      return !!document.querySelector('#tutModal.show, .modal-mask.show, .cmd-palette.show, .ae-group-menu.show');
    }
    document.addEventListener('keydown', function(e){
      if(!GLR._vpFocus || e.ctrlKey || e.metaKey || e.altKey) return;
      if(!CAM_KEYS[e.code] || camTyping()) return;
      GLR.keys[e.code] = true;
      e.preventDefault(); e.stopPropagation();
    }, true);
    document.addEventListener('keyup', function(e){
      if(!GLR.keys[e.code]) return;
      GLR.keys[e.code] = false;
      if(GLR._vpFocus){ e.preventDefault(); e.stopPropagation(); }
    }, true);
  })();

  /* 每帧推进相机位置（帧率无关）。轨道相机下平移的是 target，eye 由 camApplyOrbit 反算。 */
  function camUpdate(dt){
    var k = GLR.keys;
    if(!k || !dt) return;
    var up = (k.Space || k.KeyE) ? 1 : 0;
    var dn = (k.ShiftLeft || k.ShiftRight || k.KeyQ) ? 1 : 0;
    var fw = (k.KeyW ? 1 : 0) - (k.KeyS ? 1 : 0);
    var sd = (k.KeyD ? 1 : 0) - (k.KeyA ? 1 : 0);
    if(!up && !dn && !fw && !sd) return;
    var fx = -Math.sin(GLR.cam.yaw), fz = Math.cos(GLR.cam.yaw);   /* 水平前向 */
    var rx = -fz, rz = fx;                                          /* 右向（面朝 +Z 时右手边是 -X） */
    /* 步长跟距离挂钩：拉远了平移同样距离看着像没动，得按比例放大 */
    var v = (GLR._camSpeed || 0.9) * dt * Math.max(1, GLR.cam.dist / 6);
    camPan((fx*fw + rx*sd) * v, (up - dn) * v, (fz*fw + rz*sd) * v);
  }

  /* 左下角相机读数（节流） */
  var camHudT = 0;
  function camHud(){
    var now = performance.now();
    if(now - camHudT < 120) return;
    camHudT = now;
    var el = document.getElementById('camHud');
    if(!el) return;
    var hidden = (cv.style.display === 'none');
    el.style.display = hidden ? 'none' : 'block';
    if(hidden) return;
    el.innerHTML = '相机 <b>' + GLR.cam.x.toFixed(2) + ' ' + GLR.cam.y.toFixed(2) + ' ' + GLR.cam.z.toFixed(2)
      + '</b> <i>距离 ' + GLR.cam.dist.toFixed(2)
      + (GLR.camClip ? ' · 时间轴相机' : ' · F 取景 / 滚轮缩放 / WASD 平移') + '</i>';
  }

  function persp(fovy, aspect, near, far){ var f=1/Math.tan(fovy/2), o=new Float32Array(16); o[0]=f/aspect; o[5]=f; o[10]=(far+near)/(near-far); o[11]=-1; o[14]=2*far*near/(near-far); return o; }
  function lookAt(eye, ctr, up){ var zx=eye[0]-ctr[0],zy=eye[1]-ctr[1],zz=eye[2]-ctr[2]; var zl=Math.hypot(zx,zy,zz)||1; zx/=zl; zy/=zl; zz/=zl; var xx=up[1]*zz-up[2]*zy, xy=up[2]*zx-up[0]*zz, xz=up[0]*zy-up[1]*zx; var xl=Math.hypot(xx,xy,xz)||1; xx/=xl; xy/=xl; xz/=xl; var yx=zy*xz-zz*xy, yy=zz*xx-zx*xz, yz=zx*xy-zy*xx; var o=new Float32Array(16); o[0]=xx;o[4]=xy;o[8]=xz;o[12]=-(xx*eye[0]+xy*eye[1]+xz*eye[2]); o[1]=yx;o[5]=yy;o[9]=yz;o[13]=-(yx*eye[0]+yy*eye[1]+yz*eye[2]); o[2]=zx;o[6]=zy;o[10]=zz;o[14]=-(zx*eye[0]+zy*eye[1]+zz*eye[2]); o[15]=1; return o; }
  function mModel(x,y,z,s,ry,rp,sc){ var k=(sc===undefined||sc===null)?1:sc, S=s*k; var c=Math.cos(ry), sn=Math.sin(ry), cp=Math.cos(rp||0), sp=Math.sin(rp||0);
    return new Float32Array([
      c*S, 0, sn*S, 0,
      -sn*sp*S, cp*S, c*sp*S, 0,
      -sn*cp*S, -sp*S, c*cp*S, 0,
      x, y, z, 1
    ]); }
  /* ===== 轨道相机（MineImator 式：绕目标点公转 + 自动取景） =====
     之前是纯自由飞行相机：eye 在 GLR.cam.x/y/z，滚轮沿视线推拉。问题很直接 ——
     角色按 index*2.2 摆在 X 轴上，相机默认在原点朝 -Z，内容直接跑到视口外面去了
     （用户反馈「相机没有完全放在预览器里面」）。

     现在引入 target（看向的点）+ dist（到 target 的距离），eye 由 target/yaw/pitch/dist
     反算出来，仍然写回 GLR.cam.x/y/z —— 拾取、gizmo、camClip 全部照旧读这三个值，
     不用改任何下游代码。这是「不破坏既有契约」的关键。 */
  GLR.cam.target = { x: 0, y: 0.9, z: 0 };
  GLR.cam.dist = 6;
  GLR.cam.minDist = 0.4;
  GLR.cam.maxDist = 400;

  /** 由 target/yaw/pitch/dist 反算 eye，写回 GLR.cam.x/y/z。 */
  function camApplyOrbit() {
    var c = GLR.cam, cp = Math.cos(c.pitch);
    c.x = c.target.x + Math.sin(c.yaw) * cp * c.dist;
    c.y = c.target.y + Math.sin(c.pitch) * c.dist;
    c.z = c.target.z + Math.cos(c.yaw) * cp * c.dist;
  }

  /** 平移 target（连同 eye 一起动，视角不变）。 */
  function camPan(dx, dy, dz) {
    var c = GLR.cam, yaw = c.yaw;
    /* 水平平移要跟着 yaw 旋转，否则「按屏幕左右」和「按世界左右」会错位 */
    var rx = Math.cos(yaw), rz = -Math.sin(yaw);
    c.target.x += rx * dx + Math.sin(yaw) * dz;
    c.target.z += rz * dx + Math.cos(yaw) * dz;
    c.target.y += dy;
    camApplyOrbit();
  }

  /** 推拉距离（滚轮）。乘性缩放，靠近时步长小、远处步长大，手感才一致。 */
  function camZoom(f) {
    var c = GLR.cam;
    c.dist = Math.max(c.minDist, Math.min(c.maxDist, c.dist * f));
    camApplyOrbit();
  }

  /** 相机复位：看向原点、默认俯角与距离。 */
  function camReset() {
    var c = GLR.cam;
    c.target.x = 0; c.target.y = 0.9; c.target.z = 0;
    c.yaw = Math.PI; c.pitch = -0.12; c.dist = 6;
    camApplyOrbit();
  }


  /* 把原版光照基础量暴露给 BBS 大接口（在 IIFE 内定义后赋值，避免对象字面量阶段未定义） */
  BBS.vanillaSun=vanillaSun; BBS.norm3=norm3; BBS.cross=cross; BBS.mModel=mModel;
  BBS.camReset=camReset;
  /* 帧缓冲由 glr3.js 用 THREE.WebGLRenderTarget 自管，这里不再持有裸 GL 资源 */


  /* 烘焙 quad → THREE 几何 / 贴图：已由 glr3.js 的 buildMesh/uploadTex 接管。
     这里只保留对 GLR3 的委托，原顶点展开代码不再持有裸 GL 资源。 */
  function buildMesh(entry){ if(GLR3) GLR3.buildMesh(entry); }
  function uploadTex(entry){ if(GLR3) GLR3.uploadTex(entry); }
  function setList(list, bucket){
    (list||[]).forEach(function(m){ if(m.color) m.base=m.color; });
    return GLR3 ? GLR3.setList(list||[], bucket||'models') : (list||[]);
  }

  function resize(){ if(GLR._exporting) return; var w=cv.clientWidth|0,h=cv.clientHeight|0; if(w>0&&h>0&&(cv.width!==w||cv.height!==h)){ cv.width=w; cv.height=h; } if(GLR3) GLR3.resize(); }

  function draw(){
    var e = GLR.env;
    /* 内置光影包 / 模组插件：sun/lighting/finalize 只改写 env（安全），preDraw/postDraw 直接碰裸
       GL 会破坏 three.js 的帧缓冲状态，已不再调用。env 改完后交给 three.js 后端统一渲染。 */
    BBS.plugins.forEach(function(p){ if(p.sun) p.sun(e); });
    BBS.plugins.forEach(function(p){ if(p.lighting) p.lighting(e); });
    BBS.plugins.forEach(function(p){ if(p.finalize) p.finalize(GLR); });
    /* BBS.on() 注册的钩子此前从未触发 —— 事件系统整体是死接口。 */
    BBS._fire('frame', { env: e, cursor: GLR._cursor });
    BBS._fire('sun', e);
    BBS._fire('lighting', e);
    BBS._fire('finalize', GLR);
    if(!GLR3.isReady()) return;
    GLR3.frame({
      env: e,
      models: GLR.models,
      world: GLR.world,
      blocks: GLR.blocks,
      extra: (BBS._extra || GLR._extra || []),
      meshes: (BBS._meshes || []),
      transforms: GLR._transforms,
      drag: GLR._drag,
      selected: GLR.selected
    });
  }

  /* 选中/拖动角色时画白色包围框：把 3D 的脚点与头顶投影到屏幕，得到框的位置与大小。 */
  function updateSelBox(){
    var box = document.getElementById('vpSelBox');
    if(!box) return;
    var i = (mode==='actor' && GLR._pick>=0) ? GLR._pick : GLR.selected;
    var tf = (i>=0) ? ((GLR._drag && GLR._drag.ri===i) ? GLR._drag : (GLR._transforms[i] || GLR.models[i])) : null;
    if(!tf || tf.px===undefined || !GLR._cam){ box.style.display='none'; return; }
    var ms = (tf.ms==null?1:tf.ms);
    var base = projectToScreen([tf.px, tf.py, tf.pz]);
    var top  = projectToScreen([tf.px, tf.py + 1.8*ms, tf.pz]);
    if(!base || !top){ box.style.display='none'; return; }
    var hgt = Math.abs(base[1]-top[1]); if(hgt < 6) hgt = 6;
    var wid = hgt*0.55;
    var ox = cv.offsetLeft||0, oy = cv.offsetTop||0;
    box.style.display='block';
    box.style.left = (ox + base[0] - wid/2) + 'px';
    box.style.top  = (oy + top[1]) + 'px';
    box.style.width  = wid + 'px';
    box.style.height = hgt + 'px';
  }
  /* ===== 离线导出：WebCodecs H.264 逐帧编码 -> mp4-muxer 封装 -> 分块回传 Java 落盘 =====
     不依赖 ffmpeg、也不是实时速度（编码快慢由 GPU/CPU 决定，通常数倍于实时）。
     以下四个坑来自另一个项目（region-map-studio）的实测，照抄结论：
       ① isConfigSupported 对 H.264 极不可靠 → 必须「真实编码一帧」探测；
       ② 首个 decoderConfig(avcC) 必须显式挂到第 0 帧，否则开头黑屏、到关键帧才突然出现；
       ③ 多路并行反而更稳（路数少会触发 "Codec reclaimed due to inactivity"，
          因为编码器 configure 后长时间没喂帧会被浏览器回收）；
       ④ 在途帧数（encodeQueueSize）必须封顶，否则 GPU readback 纹理池被撑爆。 */
  window.__bbsExportProgress = 0;
  window.__bbsExportMsg = '';
  window.__bbsAnim = {};                 /* tick -> transforms[]（导出时按帧查表） */
  window.__bbsAnimCam = {};              /* tick -> 相机位姿（导出时按帧查表） */

  function _bbsExpUI(show){
    var el = document.getElementById('bbsExpBox');
    if(!show){ if(el) el.style.display='none'; return; }
    if(!el){
      el = document.createElement('div');
      el.id = 'bbsExpBox';
      el.style.cssText = 'position:fixed;left:50%;top:16px;transform:translateX(-50%);z-index:99999;'
        + 'min-width:320px;padding:10px 14px;border-radius:8px;background:var(--c-bg);'
        + 'border:1px solid var(--c-border-2);color:var(--c-text);font:12px/1.6 system-ui,sans-serif;'
        + 'box-shadow:var(--c-shadow);pointer-events:none';
      el.innerHTML = '<div id="bbsExpTxt" style="margin-bottom:6px"></div>'
        + '<div style="height:6px;border-radius:3px;background:var(--c-bg-sub);overflow:hidden">'
        + '<div id="bbsExpFill" style="height:100%;width:0%;background:var(--c-accent);transition:width .15s"></div></div>';
      document.body.appendChild(el);
    }
    el.style.display = 'block';
  }
  window._bbsExportLog = function(m){
    window.__bbsExportMsg = m;
    console.log('[bbsExport] ' + m);
    var t = document.getElementById('bbsExpTxt'); if(t) t.textContent = m;
    var f = document.getElementById('bbsExpFill'); if(f) f.style.width = Math.round((window.__bbsExportProgress||0)*100) + '%';
  };

  /* Java 回填「一批 tick 的角色变换」；凑齐期望条数即唤醒等待者。 */
  window.bbsGlSetAnim = function(list){
    var n = 0;
    (list||[]).forEach(function(o){ if(o && o.tick != null){ window.__bbsAnim[o.tick] = o.t || []; window.__bbsAnimCam[o.tick] = (o && o.c) || null; n++; } });
    window.__bbsAnimGot = (window.__bbsAnimGot||0) + n;
    var w = window.__bbsAnimWait;
    if(w && window.__bbsAnimGot >= w.need){ window.__bbsAnimWait = null; w.done(true); }
    return n;
  };

  function _b64(u8){
    var s = '', step = 0x8000;
    for(var i=0;i<u8.length;i+=step){ s += String.fromCharCode.apply(null, u8.subarray(i, Math.min(i+step, u8.length))); }
    return btoa(s);
  }
  function _tick(){ return new Promise(function(r){ setTimeout(r, 0); }); }

  window.bbsExportVideo = function(opts){
    opts = opts || {};
    if(!GLR.canvas){ return false; }
    if(!window.VideoEncoder){ if(window.toast) toast('此 Chromium 不支持 WebCodecs，无法离线导出'); return false; }
    if(!window.Mp4Muxer){ if(window.toast) toast('mp4-muxer 未加载，无法封装 MP4'); return false; }
    if(GLR._exporting){ if(window.toast) toast('已有导出任务在进行'); return false; }
    runExport(opts);
    return true;
  };

  /* 回退：MediaRecorder 实时录 WebM（WebCodecs 不可用时兜底） */
  function exportRealtimeFallback(opts){
    if(!window.MediaRecorder){ if(window.toast) toast('当前环境既无 WebCodecs 也无 MediaRecorder'); return; }
    var mimes = ['video/webm;codecs=vp9','video/webm;codecs=vp8','video/webm'], mime = '';
    for(var i=0;i<mimes.length;i++){ if(MediaRecorder.isTypeSupported(mimes[i])){ mime=mimes[i]; break; } }
    var fps = Math.max(1, opts.fps||30);
    var dur = Math.max(1, Math.round(opts.duration || (window.bbsState && window.bbsState.duration) || 120));
    var rec = new MediaRecorder(GLR.canvas.captureStream(fps), mime?{mimeType:mime}:undefined);
    var chunks = [];
    rec.ondataavailable = function(e){ if(e.data && e.data.size) chunks.push(e.data); };
    rec.onstop = function(){
      var fr = new FileReader();
      fr.onload = function(){ send('exportVideo', { name: opts.name || 'bbs_export', fps: fps, duration: dur, data: fr.result }); };
      fr.readAsDataURL(new Blob(chunks, { type: rec.mimeType || 'video/webm' }));
    };
    rec.start();
    var i = 0;
    (function step(){
      if(i > dur){ window.__bbsExportProgress = 1; rec.stop(); return; }
      GLR._cursor = i; window.__bbsExportProgress = dur ? (i/dur) : 1;
      try { applyLightAtCursor(); draw(); } catch(e){}
      i++; setTimeout(step, 1000/fps);
    })();
  }

  async function runExport(opts){
    var cv = GLR.canvas;
    var FPS = Math.max(1, Math.min(60, Math.round(opts.fps || 30)));
    var TPS = 20;                                    /* Minecraft：1 秒 = 20 tick */
    var from = Math.max(0, Math.round(opts.from || 0));
    var to = Math.round(opts.to != null ? opts.to : ((window.bbsState && window.bbsState.duration) || 120));
    if(to <= from){ to = from + 20; }

    var totalFrames = Math.max(1, Math.round((to - from) / TPS * FPS));
    var srcW = cv.width || 1280, srcH = cv.height || 720;
    var W = Math.max(16, Math.round(opts.width || srcW));
    var H = Math.max(16, Math.round(opts.height || srcH));
    if(H > 2304){ W = Math.max(16, Math.round(W * 2304 / H)); H = 2304; }
    var kbps = Math.max(1000, Math.round(W * H * FPS * 0.00015));

    var oldW = cv.width, oldH = cv.height, oldCursor = GLR._cursor || 0;
    var oldCam = { x:GLR.cam.x, y:GLR.cam.y, z:GLR.cam.z, yaw:GLR.cam.yaw, pitch:GLR.cam.pitch };
    GLR._exporting = true;
    _bbsExpUI(true);
    window.__bbsExportProgress = 0;
    _bbsExportLog('离线导出 ' + W + '×' + H + '@' + FPS + 'fps，' + totalFrames + ' 帧…');

    var pc = document.createElement('canvas'); pc.width = W; pc.height = H;
    var pctx = pc.getContext('2d'); pctx.fillStyle = '#101418'; pctx.fillRect(0, 0, W, H);

    var encoders = [];
    try{
      /* ---- ① 真实编码探测（isConfigSupported 对 H.264 不可靠） ---- */
      async function probe(codec){
        return new Promise(function(res){
          var done = false, te;
          try{
            te = new VideoEncoder({
              output:function(){},
              error:function(e){ if(!done){ done=true; try{te.close();}catch(_){} res({ok:false, err:String(e)}); } }
            });
          }catch(e){ return res({ok:false, err:String(e)}); }
          var kill = setTimeout(function(){ if(!done){ done=true; try{te.close();}catch(_){} res({ok:false, err:'timeout'}); } }, 5000);
          try{
            te.configure({ codec:codec, width:W, height:H, bitrate:kbps, framerate:FPS });
            var tf = new VideoFrame(pc, { timestamp:0, duration:Math.round(1e6/FPS) });
            te.encode(tf); tf.close();
            te.flush().then(function(){ clearTimeout(kill); if(!done){ done=true; try{te.close();}catch(_){} res({ok:true, codec:codec}); } })
                     .catch(function(e){ clearTimeout(kill); if(!done){ done=true; try{te.close();}catch(_){} res({ok:false, err:String(e)}); } });
          }catch(e){ clearTimeout(kill); if(!done){ done=true; try{te.close();}catch(_){} res({ok:false, err:String(e)}); } }
        });
      }

      var vcodec = null;
      var PROFILES = ['avc1.640033','avc1.640032','avc1.640034','avc1.640028','avc1.4d0028','avc1.42e01f','avc1.42001f'];
      for(var pi=0; pi<PROFILES.length; pi++){
        var r = await probe(PROFILES[pi]);
        _bbsExportLog('探测 H.264 ' + PROFILES[pi] + ' → ' + (r.ok ? '可用' : '不可用'));
        if(r.ok){ vcodec = PROFILES[pi]; break; }
      }

      if(!vcodec){
        _bbsExportLog('本机 H.264 编码不可用，回退实时录制（WebM）');
        _bbsExpUI(false);
        GLR._exporting = false;
        exportRealtimeFallback(opts);
        return;
      }

      /* ---- ② 先一次性取回所有 tick 的角色变换（Java 侧按 tick 插值） ---- */
      var ticks = [];
      for(var f=0; f<totalFrames; f++){ ticks.push(from + Math.round(f * TPS / FPS)); }
      var uniq = [], seenT = {};
      for(var ti=0; ti<ticks.length; ti++){ var tk = ticks[ti]; if(!seenT[tk]){ seenT[tk] = 1; uniq.push(tk); } }

      window.__bbsAnim = {}; window.__bbsAnimCam = {}; window.__bbsAnimGot = 0;
      var animOK = await new Promise(function(res){
        window.__bbsAnimWait = { need: uniq.length, done: res };
        send('exportAnim', { ticks: uniq });
        setTimeout(function(){ if(window.__bbsAnimWait){ var w = window.__bbsAnimWait; window.__bbsAnimWait = null; res(false); } }, 30000);
      });
      _bbsExportLog('帧状态 ' + (animOK ? '就绪' : '超时（继续，角色可能不动）') + '（' + uniq.length + ' tick）');

      /* ---- ③ 离屏放大 + 多路并行编码 ---- */
      cv.width = W; cv.height = H;

      var THREADS = Math.max(1, Math.min(16, Math.round(opts.threads || 8)));
      var chunkCount = Math.max(THREADS, Math.min(96, Math.max(20, Math.ceil(totalFrames / 60))));
      var per = Math.ceil(totalFrames / chunkCount);
      var ranges = [];
      for(var c=0; c<chunkCount; c++){ var a=c*per, b=Math.min(totalFrames, a+per); if(a<b) ranges.push([a,b]); }

      var qLimit = Math.max(1, Math.floor(24 / THREADS));   /* ④ 在途帧封顶 */
      var cursor = 0, doneFrames = 0, vErr = null, vchunks = [];

      function applyTickAt(tick){
        var arr = window.__bbsAnim[tick];
        if(arr){
          var m = {};
          for(var i=0;i<arr.length;i++){ var t = arr[i]; if(t && t.ri != null) m[t.ri] = t; }
          GLR._transforms = m;
        }
        GLR._cursor = tick;
        /* 导出取景：该 tick 有相机就用相机；没有就把位置回到 0,0,0（朝向保留用户的取景） */
        var cc = window.__bbsAnimCam[tick];
        if(cc && cc.has){ GLR.cam.x=cc.x; GLR.cam.y=cc.y; GLR.cam.z=cc.z; GLR.cam.yaw=cc.yaw; GLR.cam.pitch=cc.pitch; }
        else { GLR.cam.x=0; GLR.cam.y=0; GLR.cam.z=0; }
      }

      async function worker(){
        var wc = document.createElement('canvas'); wc.width = W; wc.height = H;
        var wctx = wc.getContext('2d');
        while(true){
          var ci = cursor++;
          if(ci >= ranges.length) break;
          var s0 = ranges[ci][0], e0 = ranges[ci][1];
          var enc = null, collected = [];
          try{
            enc = new VideoEncoder({
              output:function(ch, meta){ collected.push({ ts:ch.timestamp, chunk:ch, meta:meta }); },
              error:function(err){ vErr = vErr || err; }
            });
            encoders.push(enc);
            enc.configure({ codec:vcodec, width:W, height:H, bitrate:kbps, framerate:FPS });

            for(var f=s0; f<e0 && !vErr; f++){
              applyTickAt(ticks[f]);
              try{ applyLightAtCursor(); }catch(_){}
              draw();
              wctx.clearRect(0, 0, W, H);
              wctx.drawImage(cv, 0, 0, W, H);          /* WebGL 缓冲仅本 task 内有效，必须紧跟 draw() */
              var vf = new VideoFrame(wc, { timestamp:Math.round(f*1e6/FPS), duration:Math.round(1e6/FPS) });
              try{ enc.encode(vf, { keyFrame:(f % FPS === 0) || f === s0 }); }
              catch(err){ vf.close(); vErr = vErr || err; break; }
              vf.close();
              doneFrames++;
              if((doneFrames % 8) === 0){
                window.__bbsExportProgress = doneFrames / totalFrames * 0.9;
                _bbsExportLog('编码 ' + doneFrames + '/' + totalFrames + '（' + THREADS + ' 路 / ' + ranges.length + ' 块）');
              }
              if(enc.encodeQueueSize > qLimit || (doneFrames % 24) === 0){ await _tick(); }
            }
            if(vErr) throw vErr;
            await enc.flush();
            for(var k=0;k<collected.length;k++) vchunks.push(collected[k]);
          }catch(err){
            vErr = vErr || err;
          }finally{
            try{ if(enc && enc.state !== 'closed') enc.close(); }catch(_){}
          }
        }
        wc.width = 0; wc.height = 0;
      }

      window.__bbsExportProgress = 0.05;
      await Promise.all(Array.from({ length:THREADS }, function(){ return worker(); }));
      if(vErr) throw vErr;

      /* ---- ④ 按时间戳排序写入 muxer（MP4 要求递增） ---- */
      _bbsExportLog('封装 MP4（' + vchunks.length + ' 块）…');
      window.__bbsExportProgress = 0.92;
      vchunks.sort(function(a,b){ return a.ts - b.ts; });

      var firstCfg = null;
      for(var i2=0; i2<vchunks.length; i2++){
        if(vchunks[i2].meta && vchunks[i2].meta.decoderConfig){ firstCfg = vchunks[i2].meta.decoderConfig; break; }
      }

      var muxer = new window.Mp4Muxer.Muxer({
        target: new window.Mp4Muxer.ArrayBufferTarget(),
        fastStart: 'in-memory',
        video: { codec:'avc', width:W, height:H, frameRate:FPS }
      });

      for(var i3=0; i3<vchunks.length; i3++){
        var c3 = vchunks[i3];
        var meta3 = (i3 === 0)
          ? (firstCfg ? { decoderConfig:firstCfg } : c3.meta)     /* ② avcC 必须挂第 0 帧 */
          : (c3.meta ? { decoderConfig:undefined } : undefined);
        try{ muxer.addVideoChunk(c3.chunk, meta3); }catch(e){ vErr = vErr || e; }
      }
      if(vErr) throw vErr;

      muxer.finalize();
      var buf = new Uint8Array(muxer.target.buffer);
      _bbsExportLog('回传 MP4 ' + (buf.length/1048576).toFixed(2) + ' MB…');

      /* ---- ⑤ 分块回传 Java 落盘（console 通道单包不宜过大） ---- */
      var CH = 256 * 1024, idx = 0;
      send('videoBegin', { name: opts.name || 'bbs_export', ext:'mp4', size: buf.length, gif: opts.gif === true });
      for(var off=0; off<buf.length; off+=CH, idx++){
        send('videoChunk', { idx: idx, data: _b64(buf.subarray(off, Math.min(off+CH, buf.length))) });
        window.__bbsExportProgress = 0.93 + 0.07 * (off / Math.max(1, buf.length));
        _bbsExportLog('回传 ' + Math.min(100, Math.round((off+buf.length>0?off:0)/buf.length*100)) + '%');
        await _tick();
      }
      send('videoEnd', {});

      window.__bbsExportProgress = 1;
      _bbsExportLog('导出完成（H.264 / ' + vcodec + '，' + W + '×' + H + '@' + FPS + '）');
    }
    catch(e){
      console.error(e);
      _bbsExportLog('导出失败：' + ((e && e.message) || e));
      if(window.toast) toast('导出失败：' + ((e && e.message) || e));
    }
    finally{
      for(var ei=0; ei<encoders.length; ei++){ try{ if(encoders[ei] && encoders[ei].state !== 'closed') encoders[ei].close(); }catch(_){} }
      cv.width = oldW; cv.height = oldH;
      GLR._cursor = oldCursor;
      GLR.cam.x=oldCam.x; GLR.cam.y=oldCam.y; GLR.cam.z=oldCam.z; GLR.cam.yaw=oldCam.yaw; GLR.cam.pitch=oldCam.pitch;
      GLR._exporting = false;
      send('exportDone', {});
      setTimeout(function(){ _bbsExpUI(false); window.__bbsExportProgress = 0; }, 2500);
    }
  }

  function loop(){ if(GLR._exporting){ requestAnimationFrame(loop); return; } resize(); var _n=performance.now(), _dt=GLR._camT?Math.min(0.1,(_n-GLR._camT)/1000):0; GLR._camT=_n; camUpdate(_dt); camHud(); applyLightAtCursor(); applyPackKeysAtCursor(); applyActorPropsAtCursor(); updateSelBox(); gizRender(); draw(); requestAnimationFrame(loop); }
  requestAnimationFrame(loop);

  /* 视口里到底有没有东西可画 —— models / blocks / world 三个来源任一非空就算有。
     判定必须集中在这一处：Java 是**先推一份空场景、之后才单独推世界地形**
     （webglRequestWorld → bbsGlSetWorld），只在 applyScene 里算的话，世界推上来以后
     状态还停在"空"，闸门就一直是关的 —— 表现就是"世界数据明明推了，画面还是 Java 那路"。 */
  function glSyncActive(){
    /* 预览画布常驻：哪怕没有场景数据也渲染天空/网格，避免“黑屏 + 点不了”。
       WebGL 是预览的唯一来源（Java PiP 已废弃），画布常显且始终通知 Java 让行。 */
    cv.style.display = 'block';
    updatePreviewPlaceholder();
    send('setWebglActive', { on: true });
  }

  /* Java 推送场景（角色/生物模型 + 方块 + 世界地形）。
     🔴 只有**真的带了**某一项才覆盖它 —— Java 是分几次推的：先推世界地形（bbsGlSetWorld），
     之后再推一次只含角色/方块的场景（bbsGlSetModels 就只传 models 一个字段）。
     过去的写法是 `GLR.world = setList(data.world||[])`，缺省即空数组 ——
     于是后一次推送把刚推上来的 20736 列世界整个清掉，地面就永远画不出来。
     （判定用 truthy：字段缺省 → 不动；显式传 [] → 照清，语义仍然完整。） */
  function applyScene(data){
    data = data || {};
    /* 只覆盖 Java 真推了的字段（判定用 truthy，见上方注释）：后一次只推 models 不会把世界清掉。 */
    if(data.models) { GLR.models = data.models; GLR3.setModels(GLR.models); }
    if(data.blocks) { GLR.blocks = data.blocks; GLR3.setBlocks(GLR.blocks); }
    if(data.world)  { GLR.world  = data.world;  GLR3.setWorld(GLR.world); }
    /* 骨骼/肢体列表：缓存每个角色的真实 group 列表供检视面板显示（不改变渲染）。 */
    if(data.models){
      window.bbsActorBones = {};
      data.models.forEach(function(m){
        if(m && m.replay != null) window.bbsActorBones[m.replay] = m.bones || [];
      });
      if(typeof renderInspector === 'function' && window.bbsState) renderInspector(window.bbsState);
    }
    glSyncActive();
  }
  window.bbsGlSetScene=applyScene;
  window.bbsGlSetModels=function(d){ applyScene({models:(d&&d.models)||[]}); };
  /* Java 推送每个角色在播放头的实时变换：px/py/pz(网页坐标)/ms/ry/rp(弧度) + ri。
     拖拽中由 GLR._drag 覆盖，渲染优先用覆盖值，保证拖动即时跟手。 */
  window.bbsGlSetTransforms=function(arr, cursor){
    if(cursor!=null) GLR._cursor=cursor;
    GLR._transforms={};
    (arr||[]).forEach(function(t){ if(t && t.ri!=null) GLR._transforms[t.ri]=t; });
  };
  /* Java 推送「时间轴相机」在当前 tick 的位姿（网页坐标）。
     has=false 表示该 tick 没有任何启用的相机 clip —— 视点保持用户自己飞的位置（默认 0,0,0）。 */
  window.bbsGlSetCam=function(o){
    o = o || {};
    GLR.camClip = o.has ? { x:o.x||0, y:o.y||0, z:o.z||0, yaw:o.yaw||0, pitch:o.pitch||0 } : null;
    /* 轨道相机下，光写 eye 是不够的 —— yaw/pitch/dist 也变了的话，
       下次 camApplyOrbit() 会拿旧的 target/dist 把 eye 拉回去，画面直接跳。
       所以这里同时反算 target：target = eye - dir(yaw,pitch) * dist，
       保证 camApplyOrbit() 用当前 (target,yaw,pitch,dist) 算出来的 eye 正好等于 clip 给的 eye。 */
    function syncOrbitFromEye(ex, ey, ez) {
      var c = GLR.cam, cp = Math.cos(c.pitch);
      c.target.x = ex - Math.sin(c.yaw) * cp * c.dist;
      c.target.y = ey - Math.sin(c.pitch) * c.dist;
      c.target.z = ez - Math.cos(c.yaw) * cp * c.dist;
    }
    if(o.has){
      GLR.cam.x = GLR.camClip.x; GLR.cam.y = GLR.camClip.y; GLR.cam.z = GLR.camClip.z;
      GLR.cam.yaw = GLR.camClip.yaw; GLR.cam.pitch = GLR.camClip.pitch;
      syncOrbitFromEye(GLR.cam.x, GLR.cam.y, GLR.cam.z);
    } else {
      /* 该帧无相机 clip：把用户自由视角同步回轨道状态，免得下一帧视角突跳 */
      syncOrbitFromEye(GLR.cam.x, GLR.cam.y, GLR.cam.z);
    }
  };
  /* Java 推送环境（时间/可选光影包/生物列表/已注册模组插件） */
  window.bbsGlSetEnv=function(env){
    if(env){
      if(env.time!=null) GLR.env.time=env.time;
      if(env.sun!=null) GLR.env.sun=env.sun;
      if(env.amb!=null) GLR.env.amb=env.amb;
      if(env.fog!=null) GLR.env.fog=env.fog;
      if(env.fogColor) GLR.env.fogColor=env.fogColor;
      if(env.tone!=null) GLR.env.tone=env.tone;
      if(env.bloom!=null) GLR.env.bloom=env.bloom;
      if(env.pack) GLR.env.pack=env.pack;
      if(env.creatureIndex!=null) GLR.env.creatureIndex=env.creatureIndex;
      if(env.creatureScale!=null) GLR.env.creatureScale=env.creatureScale;
      if(env.creatureRot!=null) GLR.env.creatureRot=env.creatureRot;
      if(env.creatureTint!=null) GLR.env.creatureTint=env.creatureTint;
      if(env.creatureTintColor) GLR.env.creatureTintColor=env.creatureTintColor;
    }
    if(env&&env.clouds){
      if(GLR.env._cloudsUrl !== env.clouds){
        GLR.env._cloudsUrl = env.clouds;
        if(GLR3) GLR3.setCloud(env.clouds);   /* THREE 平面几何 + 纹理由 glr3.js 自管，漂移走 cloudTex.offset */
      }
    }
    if(env&&env.packs){ var sel=document.getElementById('lpPack'); if(sel){ sel.innerHTML=''; env.packs.forEach(function(p){ var o=document.createElement('option'); o.value=p.id; o.textContent=p.name; sel.appendChild(o); }); if(env.activePack) sel.value=env.activePack; } }
    if(env&&env.creatures){ GLR.env.creatures=env.creatures; var cs=document.getElementById('glpCreature'); if(cs){ cs.innerHTML='<option value="-1">无 None</option>'; env.creatures.forEach(function(c,i){ var o=document.createElement('option'); o.value=i; o.textContent=c.name; cs.appendChild(o); }); } }
  };
  window.bbsGlSetWorld=function(world){ GLR.world=world||[]; GLR3.setWorld(GLR.world); glSyncActive(); };
  /* Java 告知当前是否在世界里（决定地形可不可推）——诊断 HUD 与占位提示共用 */
  /* Java 分块推送（新版 pushWebglWorld 一次塞几 MB 的 JSON 是卡顿来源之一，改成分批）：
     先 bbsGlSetWorld([]) 清空 → N 次 bbsGlAddWorld(一批 entry) → bbsGlEndWorld() 收尾。
     每个 entry 只 append 进 world 桶（addWorldEntry），绝不能用 setList —— setList 会先
     clearBucket 把该桶整体 dispose，而我们逐条调用就等于每推一批把整个桶（含角色）清空重建。 */
  window.bbsGlAddWorld=function(batch){ var l=batch||[]; for(var i=0;i<l.length;i++){ GLR3.addWorldEntry(l[i]); GLR.world.push(l[i]); } };
  window.bbsGlEndWorld=function(){
    glSyncActive();
  };
  /* 地形还在后台解析 / 分批编译时的状态提示（Java 侧 bbsGlWorldLoading(true/false)）。
     显示在占位提示上，让「等一下」有明确反馈，而不是看起来像卡住。 */
  window.bbsGlWorldLoading=function(on){
    GLR._worldLoading = !!on;
    var ph = document.getElementById('vpPh');
    if(!ph) return;
    if(on){ ph.textContent = '正在读取地形…'; ph.style.display = 'flex'; }
    else if((window.bbsState && (window.bbsState.activeScene || window.bbsState.activeSequence))) ph.style.display = 'none';
  };

  /* ===== 光照面板（收纳于工具栏 #lightPop，场景绑定·可关键帧） ===== */
  function fmtTime(t){ var h=Math.floor(t*24); var m=Math.floor((t*24-h)*60); return (h<10?'0':'')+h+':'+(m<10?'0':'')+m; }
  /* 关键帧插值：数值线性，布尔/光影包取最近一帧 */
  function lerpLight(a,b,f){
    return { time:a.time+(b.time-a.time)*f, sun:a.sun+(b.sun-a.sun)*f, amb:a.amb+(b.amb-a.amb)*f,
             fog:a.fog+(b.fog-a.fog)*f, fogOn:f<0.5?a.fogOn:b.fogOn, shadow:f<0.5?a.shadow:b.shadow,
             tone:f<0.5?a.tone:b.tone, bloom:f<0.5?a.bloom:b.bloom, pack:f<0.5?a.pack:b.pack };
  }
  /* 播放头处的光照 = 场景关键帧插值（无关键帧则用场景默认） */
  function applyLightAtCursor(){ applyScenePropsLight(); }
  window.applyLightAtCursor = applyLightAtCursor;
  /* Java 推送当前场景光照（默认 + 关键帧 + 光影包列表）；初始化面板与预览 */
  window.bbsGlSetSceneLight = function(data){
    if(!data) return;
    window.bbsLight = data;
    if(data.light) GLR.sceneLight = data.light;
    applyScenePropsLight();
    if(GLR._syncLightControls) GLR._syncLightControls();
    try{ renderTimeline(window.bbsState); }catch(e){}
  };;
  /* ===== 逐帧材质包轨（场景级；播放头经过即切换该帧绑定的资源包栈） ===== */
  window.bbsGlSetScenePackKeys = function(data){
    if(!data) return;
    window.bbsPackKeys = data;
    if(!window.bbsPackKeys.tracks) window.bbsPackKeys.tracks = [];
    try{ renderTimeline(window.bbsState); }catch(e){}
    applyPackKeysAtCursor();
  };
  function packTracks(){ return (window.bbsPackKeys && window.bbsPackKeys.tracks) || []; }
  window.packTracks = packTracks;
  /* 播放头处的材质包栈 = 最近一个 tick<=播放头的关键帧；无关键帧回落场景默认 bbsScenePacks */
  function packKeysAt(tick){
    var tr = packTracks()[0];
    if(!tr || !tr.keys || !tr.keys.length) return (window.bbsScenePacks || []).slice();
    var lo=null;
    for(var i=0;i<tr.keys.length;i++){ if(tr.keys[i].tick<=tick) lo=tr.keys[i]; }
    if(!lo) return (window.bbsScenePacks || []).slice();
    return (lo.packs || []).slice();
  }
  /* 把当前播放头的材质包栈推给 Java（离散跳变：只在集合变化时发，避免每帧刷屏） */
  function applyPackKeysAtCursor(){
    var arr = packKeysAt(GLR._cursor||0);
    var last = window.__lastPackArr || null;
    if(last && arr.length===last.length){ var eq=true; for(var i=0;i<arr.length;i++){ if(arr[i]!==last[i]){ eq=false; break; } } if(eq) return; }
    window.__lastPackArr = arr;
    send('setScenePacks', { packs: arr });
  }
  window.applyPackKeysAtCursor = applyPackKeysAtCursor;
  /* #lightPop 控件接线：所有改动即时更新 GLR.env 并回传 Java（场景绑定持久化；关键帧模式落到播放头） */
  function hex2rgb(h){ h=h.replace('#',''); if(h.length<6) return null; return [parseInt(h.substr(0,2),16)/255,parseInt(h.substr(2,2),16)/255,parseInt(h.substr(4,2),16)/255]; }
  function applyPack(id){
    /* 切换内置光影包：移除旧的内置插件，载入新的（模组插件不受影响） */
    GLR.plugins=GLR.plugins.filter(function(p){ return !p._builtin; });
    if(id==='vanilla') return;
    var pk=GLR._packs[id]; if(pk&&pk.plugin) GLR.plugins.push(pk.plugin);
  }
  GLR._packs={};
  /* 内置光影包示例（证明接口可让模组随意改渲染，非自创假光照） */
  GLR._packs['golden']={ plugin:{ id:'bbs.golden', _builtin:true, name:'黄金时刻',
    sun:function(e){ e.time=0.28; },                       // 锁定黄昏太阳角
    lighting:function(e){ e.sun=1.25; e.amb=0.9; e.fog=0.05; e.fogColor=[0.95,0.6,0.3]; },
    finalize:function(g){ g.env.tone=true; } } };
  GLR._packs['night']={ plugin:{ id:'bbs.night', _builtin:true, name:'夜晚',
    sun:function(e){ e.time=0.0; },
    lighting:function(e){ e.sun=0.5; e.amb=0.5; },
    finalize:function(g){ g.env.tone=true; } } };
  /* 内置光影包默认不激活，仅在面板下拉选中时经 applyPack 挂载（模组插件不受此限） */
  GLR._packs['golden'].plugin._builtin=true; GLR._packs['night'].plugin._builtin=true;

  send('webglRequestEnv', {});
  send('webglRequestModels', {});
  send('webglRequestWorld', {});
  send('requestProperties', {});
  send('getPageLayout', { id: 'editor' });
  /* 画布闸门必须在启动时打开一次：CSS 里 .gl-canvas 默认 display:none，
     过去只有 Java 推场景/世界数据时才调 glSyncActive()，空项目或数据未到时
     画布一直隐藏 → 中间视口一片空白、点不了。这里启动即常显并通知 Java 让行，
     与 glSyncActive 的“画布常驻”设计一致；后续每次推送仍会再调，幂等无副作用。 */
  glSyncActive();
})();

/* ===== 预览截图：抓页面 #glCanvas（含后处理特效），base64 交 Java 落盘 =====
   旧实现抓 MC 主渲染目标，看不到网页预览和特效——这里改为抓真实预览画布。 */
window.bbsCapturePreview = function(){
  var cv = document.getElementById('glCanvas');
  if(!cv || !cv.width || !cv.height){ toast('预览画布尚未激活', true); return false; }
  try{
    var url = cv.toDataURL('image/png');
    if(!url || url.indexOf(',') < 0){ toast('截图失败：画布无法导出', true); return false; }
    send('previewShot', { data: url.slice(url.indexOf(',') + 1) });
    return true;
  }catch(e){ toast('截图失败：' + e.message, true); return false; }
};

/* ===== 3D 模型导出：把当前帧静态几何写成 OBJ + MTL，走通用二进制回传通道 =====
   与视频共用 videoBegin/videoChunk/videoEnd，Java 侧按 ext=obj 生成同名 MTL。
   导出的是可见几何快照（不含骨骼/动画/贴图），详情见 TRACKS_AND_FX.md。 */
function _b64bytes(dataUrl){
  var raw = atob(dataUrl.slice(dataUrl.indexOf(',') + 1));
  var u = new Uint8Array(raw.length);
  for(var i = 0; i < raw.length; i++) u[i] = raw.charCodeAt(i);
  return u;
}
function _sendExportBlob(name, ext, bytes, extra){
  var CH = 256 * 1024, idx = 0;
  var begin = { name: name, ext: ext, size: bytes.length };
  if(extra) Object.keys(extra).forEach(function(k){ begin[k] = extra[k]; });
  send('videoBegin', begin);
  for(var off = 0; off < bytes.length; off += CH, idx++){
    send('videoChunk', { idx: idx, data: _b64(bytes.subarray(off, Math.min(off + CH, bytes.length))) });
  }
  send('videoEnd', {});
}
window.bbsExportModel = function(opts){
  opts = opts || {};
  if(!window.GLR3 || !GLR3.isReady()){ toast('渲染器未就绪，无法导出模型', true); return false; }
  var state = window.bbsState || {};
  var name = String(opts.name || 'bbs_model').replace(/[^A-Za-z0-9_\-]/g, '_');
  var obj;
  try{ obj = GLR3.exportObj({ cursor: state.cursor || 0, name: name }); }
  catch(e){ toast('模型导出失败：' + e.message, true); return false; }
  if(!obj){ toast('当前场景没有可导出的几何', true); return false; }

  /* 贴图先落盘，MTL 才能写 map_Kd；无贴图时 MTL 保持纯色材质。 */
  var textures = {};
  try{ textures = GLR3.exportObjTextures() || {}; }catch(e){}
  var kept = [];
  Object.keys(textures).forEach(function(bucket){
    try{
      _sendExportBlob(name + '_' + bucket, 'png', _b64bytes(textures[bucket]));
      kept.push(bucket);
    }catch(e){ console.warn('[bbsExportModel] texture skip ' + bucket, e); }
  });
  _sendExportBlob(name, 'obj', new TextEncoder().encode(obj), { textures: kept });
  return true;
};

/* ===== 作品包导入：Java 扫 <gameDir>/bbs_editor/packages/*.zip，这里做屏内选择 =====
   CEF OSR 下 prompt/confirm 恒失败，因此不用原生对话框。 */
window.__bbsPackageListResult = function(list){
  if(!list || !list.length){ toast('bbs_editor/packages 里没有作品包', true); return; }
  var old = document.getElementById('bbsPkgBox'); if(old) old.remove();
  var box = document.createElement('div'); box.id = 'bbsPkgBox';
  box.style.cssText = 'position:fixed;left:50%;top:88px;transform:translateX(-50%);z-index:9550;'
    + 'min-width:300px;max-height:60vh;overflow:auto;padding:12px;border-radius:8px;'
    + 'background:var(--c-bg);border:1px solid var(--c-border-2);color:var(--c-text);'
    + 'box-shadow:var(--c-shadow);font:12px/1.6 system-ui,sans-serif';
  var h = document.createElement('div'); h.textContent = '选择要导入的作品包'; h.style.cssText = 'font-weight:bold;margin-bottom:8px';
  box.appendChild(h);
  list.forEach(function(f){
    var b = document.createElement('button'); b.textContent = f;
    b.style.cssText = 'display:block;width:100%;margin:4px 0;padding:6px 8px;text-align:left;cursor:pointer;'
      + 'border:1px solid var(--c-border-2);border-radius:4px;background:var(--c-bg-sub);color:var(--c-text)';
    b.onclick = function(){ send('workPackageImport', { name:f }); box.remove(); };
    box.appendChild(b);
  });
  var x = document.createElement('button'); x.textContent = '关闭';
  x.style.cssText = 'float:right;margin-top:8px;padding:4px 10px;cursor:pointer';
  x.onclick = function(){ box.remove(); };
  box.appendChild(x);
  document.body.appendChild(box);
};

/* ===== 特效工作区（后期着色器预设） =====
   文件在 <gameDir>/bbs_editor/fx/*.frag，Java 侧 BuiltinFxLoader 负责扫描/读写/注入。
   这里只做 UI：列文件、选文件、编辑 GLSL、保存、删除。全部走 send('bbsFxXxx')。 */
(function(){
  var box = document.getElementById('fxWorkbench');
  var list = document.getElementById('fxFiles');
  var nameInput = document.getElementById('fxName');
  var code = document.getElementById('fxCode');
  var noneCb = document.getElementById('fxNone');
  var status = document.getElementById('fxStatus');
  if(!box || !list || !nameInput || !code) return;

  var fxItems = [];
  var currentName = '';
  var fxSeq = 0, fxPending = {};
  var TRACK_KINDS = [
    ['global','全局/整场'], ['camera','相机轨'], ['replay','角色轨'],
    ['props','场景属性轨'], ['packs','材质包轨'], ['actorProp','角色属性轨']
  ];
  var titleInput = document.getElementById('fxTitle');
  var appliesBox = document.getElementById('fxApplies');
  var activeFxMeta = null;

  /* Java 注入当前生效特效的声明头；页面据此提示"作用轨道"是否匹配当前选中轨。 */
  window.BBS && (BBS._fxMeta = function(m){ activeFxMeta = m; fxUpdateCtxTip(); });

  /* Java 侧用 MCEFUI.injectScript 回调 window.__bbsFxResult；send() 本身没有回调参数。 */
  window.__bbsFxResult = function(r){
    var id = r && r.__id;
    var cb = fxPending[id] || null;
    delete fxPending[id];
    if(r && r.ok === false){ fxStatus('失败：' + (r.error || '未知错误'), true); }
    if(r && r.list && Array.isArray(r.list)){ fxItems = r.list; fxRenderList(); }
    if(cb) cb(r || {});
  };
  function fxStatus(msg, err){ if(status){ status.textContent = msg || ''; status.className = 'fx-status' + (err ? ' err' : ''); } }
  function fxCheckedKinds(){
    var out = [];
    if(appliesBox){
      appliesBox.querySelectorAll('input[type=checkbox]').forEach(function(cb){ if(cb.checked) out.push(cb.value); });
    }
    return out.length ? out : ['global'];
  }
  function fxRenderApplies(kinds){
    if(!appliesBox) return;
    var set = {}; (kinds || ['global']).forEach(function(k){ set[k] = true; });
    appliesBox.innerHTML = '';
    TRACK_KINDS.forEach(function(t){
      var lab = document.createElement('label');
      var cb = document.createElement('input'); cb.type = 'checkbox'; cb.value = t[0]; cb.checked = !!set[t[0]];
      lab.appendChild(cb); lab.appendChild(document.createTextNode(t[1]));
      if(cb.checked) lab.classList.add('on');
      cb.onchange = function(){ lab.classList.toggle('on', cb.checked); };
      appliesBox.appendChild(lab);
    });
  }
  /* 把显示名/作用轨道写回脚本头部声明，GLSL 正文原样保留。 */
  function fxWriteHeader(src, title, kinds){
    var body = (src || '').replace(/^(\s*\/\/\s*@(?:name|appliesTo|kind)[^\r\n]*\r?\n)+/, '');
    var head = '// @name ' + (title || '未命名特效') + '\n'
      + '// @kind post\n'
      + '// @appliesTo ' + (kinds && kinds.length ? kinds.join(',') : 'global') + '\n';
    return head + body;
  }
  function fxCurrentTrackKind(){
    /* 当前选中轨：角色轨优先（选中角色），否则相机/全局。 */
    try{
      if(window.__fxTrackKindOverride) return window.__fxTrackKindOverride;
      var sel = (window.GLR && GLR.selected);
      if(typeof sel === 'number' && sel >= 0) return 'replay';
    }catch(e){}
    return 'global';
  }
  function fxUpdateCtxTip(){
    if(!status || !activeFxMeta || !activeFxMeta.appliesTo) return;
    var k = fxCurrentTrackKind();
    var list = activeFxMeta.appliesTo;
    var hit = list.indexOf(k) >= 0 || list.indexOf('global') >= 0;
    if(!hit){
      var label = k;
      TRACK_KINDS.forEach(function(t){ if(t[0] === k) label = t[1]; });
      status.textContent = '提示：当前特效声明作用于 ' + list.join('/') + '，与当前「' + label + '」不匹配';
      status.className = 'fx-status fx-ctx-tip';
    }
  }
  function fxReq(action, data, done){
    var id = 'fx' + (++fxSeq);
    if(done) fxPending[id] = done;
    var p = data || {}; p.__id = id;
    send(action, p);
  }
  function fxRenderList(){
    list.innerHTML = '';
    if(!fxItems.length){
      var e = document.createElement('div'); e.className = 'fx-empty';
      e.textContent = '还没有 .frag 特效文件。点「新建」创建第一个。';
      list.appendChild(e); return;
    }
    fxItems.forEach(function(f){
      var d = document.createElement('div');
      d.className = 'fx-file' + (f.selected ? ' on' : '');
      var dot = document.createElement('span'); dot.className = 'fx-dot'; d.appendChild(dot);
      var t = document.createElement('span'); t.textContent = f.name; d.appendChild(t);
        d.onclick = function(){
          fxReq('bbsFxSelect', { name: f.name }, function(){
            nameInput.value = f.name; noneCb.checked = false;
            fxReq('bbsFxRead', {}, function(r){
              code.value = r.source || '';
              if(titleInput) titleInput.value = r.title || f.title || f.name;
              fxRenderApplies(r.appliesTo || f.appliesTo || ['global']);
              fxStatus('已启用 ' + f.name + '（重开预览即生效）');
            });
          });
        };
      list.appendChild(d);
    });
  }
  function fxOpen(){
    showModalLayer(box);
    fxReq('bbsFxList', {}, function(){
      fxReq('bbsFxRead', {}, function(r){
        currentName = r.name || ''; nameInput.value = (currentName === 'none' ? '' : currentName);
        noneCb.checked = (currentName === 'none'); code.value = r.source || '';
        if(titleInput) titleInput.value = r.title || '';
        fxRenderApplies(currentName === 'none' ? ['global'] : (r.appliesTo || ['global']));
        fxStatus(currentName === 'none' ? '当前：原版（无特效）' : '当前特效：' + currentName);
        fxUpdateCtxTip();
      });
    });
  }
  function fxClose(){ box.classList.remove('show'); __syncPtrOwner && __syncPtrOwner(); }

  var closeBtn = document.getElementById('fxClose'); if(closeBtn) closeBtn.onclick = fxClose;
  var newBtn = document.getElementById('fxNew');
  if(newBtn) newBtn.onclick = function(){
    nameInput.value = 'new-effect.frag';
    if(titleInput) titleInput.value = '我的特效';
    fxRenderApplies(['global']);
    code.value = fxWriteHeader('', '我的特效', ['global']) +
      'precision mediump float;\nvarying vec2 vUV;\nuniform sampler2D uSrc;\nuniform vec2 uTexel;\nuniform float uTone,uBloom;\n' +
      'void main(){\n  vec3 c=texture2D(uSrc,vUV).rgb;\n  gl_FragColor=vec4(c,1.0);\n}\n';
    noneCb.checked = false; fxStatus('新特效草稿：改名并勾选作用轨道后点「保存并启用」'); code.focus();
  };
  var reloadBtn = document.getElementById('fxReload');
  if(reloadBtn) reloadBtn.onclick = function(){ fxOpen(); };
  var applyBtn = document.getElementById('fxApply');
  if(applyBtn) applyBtn.onclick = function(){
    if(noneCb.checked){ fxReq('bbsFxSelect', { name: 'none' }, function(){ fxStatus('已切换到原版（无特效）'); }); return; }
    var n = (nameInput.value || '').trim();
    if(!n){ fxStatus('请填写文件名', true); return; }
    if(!/\.frag$/i.test(n)) n += '.frag';
    var source = fxWriteHeader(code.value, titleInput ? titleInput.value : '', fxCheckedKinds());
    code.value = source;
    fxReq('bbsFxSave', { name: n, source: source }, function(){
      fxStatus('已保存并启用 ' + n + ' · 作用轨道 ' + fxCheckedKinds().join('/') + '（重开预览生效）');
    });
  };
  var delBtn = document.getElementById('fxDelete');
  if(delBtn) delBtn.onclick = function(){
    var n = (nameInput.value || '').trim(); if(!n){ fxStatus('请选择要删除的文件', true); return; }
    if(!/\.frag$/i.test(n)) n += '.frag';
    fxReq('bbsFxDelete', { name: n }, function(){ nameInput.value = ''; code.value = ''; fxStatus('已删除 ' + n); });
  };

  /* 工具栏入口：动作编辑器旁边加「特效」按钮 */
  var tb = document.querySelector('.toolbar-slim');
  if(tb){
    var b = document.createElement('button'); b.id = 'tbFx'; b.title = '特效工作区：自己做后期着色器';
    b.textContent = '特效'; b.style.marginLeft = '6px';
    var ref = document.getElementById('tbAction');
    if(ref && ref.nextSibling) tb.insertBefore(b, ref.nextSibling); else tb.appendChild(b);
    b.onclick = fxOpen;
  }
  window.bbsOpenFx = fxOpen;
})();

/* ===== 快速创作台：模板 / 流程组 / 代码控制组件 =====
   泠瀑差异化核心：把 BBS FS 的"专业动画师工具"路线换成"三步出片"的组件化流程。
   Java 侧 QuickKit 落 bbs-n/quick/，这里做列表/编辑/套用/录制转流程/代码运行。 */
(function(){
  var box = document.getElementById('quickWorkbench');
  var listEl = document.getElementById('qkFiles');
  var kindSel = document.getElementById('qkKind');
  var nameEl = document.getElementById('qkName');
  var descEl = document.getElementById('qkDesc');
  var tickEl = document.getElementById('qkTick');
  var replaceEl = document.getElementById('qkReplace');
  var stepsEl = document.getElementById('qkSteps');
  var codeEl = document.getElementById('qkCode');
  var statusEl = document.getElementById('qkStatus');
  if(!box || !listEl || !kindSel || !nameEl || !codeEl) return;

  var items = [], currentId = '', seq = 0, pending = {};
  function status(m, err){ if(statusEl){ statusEl.textContent = m || ''; statusEl.className = 'fx-status' + (err ? ' err' : ''); } }
  function req(action, data, done){
    var id = 'qk' + (++seq);
    var d = Object.assign({}, data || {}, { __id: id });
    if(done) pending[id] = done;
    send(action, d);
  }
  window.__bbsQuickResult = function(r){
    if(!r) return;
    var cb = pending[r.__id] || null;
    delete pending[r.__id];
    if(r.ok === false){ status('失败：' + (r.error || '未知错误'), true); }
    if(Array.isArray(r.list)){ items = r.list; renderList(); }
    if(cb) cb(r);
  };
  function renderList(){
    listEl.innerHTML = '';
    if(!items.length){ listEl.textContent = '这个分类还没有创作包'; return; }
    items.forEach(function(it){
      var b = document.createElement('button');
      b.textContent = (it.name || it.id) + '  · ' + it.steps + ' 步';
      b.title = it.desc || '';
      b.style.cssText = it.id === currentId ? 'font-weight:bold' : '';
      b.onclick = function(){ req('quickKitRead', { id: it.id }, function(r){ if(r.kit) loadKit(r.kit); }); };
      listEl.appendChild(b);
    });
  }
  var paramsEl = document.getElementById('qkParams');
  function renderParams(params){
    if(!paramsEl) return;
    paramsEl.innerHTML = '';
    (params || []).forEach(function(p){
      var row = document.createElement('div'); row.className = 'qk-step';
      var key = document.createElement('input'); key.type = 'text'; key.value = p.key || ''; key.placeholder = '键名';
      key.spellcheck = false; key.title = '脚本里用 params.键名 读取';
      var def = document.createElement('input'); def.type = 'number'; def.step = '0.1'; def.value = p.def != null ? p.def : 0; def.title = '默认值';
      var ty = document.createElement('select'); ty.title = '类型';
      [['float','浮点'],['int','整数'],['bool','开关']].forEach(function(o){
        var op = document.createElement('option'); op.value = o[0]; op.textContent = o[1];
        if((p.type || 'float') === o[0]) op.selected = true; ty.appendChild(op);
      });
      var del = document.createElement('button'); del.textContent = '×'; del.title = '删除参数';
      del.onclick = function(){ row.remove(); };
      row.appendChild(key); row.appendChild(def); row.appendChild(ty); row.appendChild(del);
      paramsEl.appendChild(row);
    });
  }
  function collectParams(){
    var out = [];
    if(!paramsEl) return out;
    Array.prototype.forEach.call(paramsEl.children, function(row){
      var ins = row.querySelectorAll('input,select');
      var key = (ins[0].value || '').trim();
      if(!key) return;
      out.push({ key: key, def: String(parseFloat(ins[1].value) || 0), type: ins[2].value, min: 0, max: 1 });
    });
    return out;
  }
  function paramValues(){
    var vals = {};
    collectParams().forEach(function(p){ vals[p.key] = p.type === 'bool' ? (parseFloat(p.def) !== 0) : (parseFloat(p.def) || 0); });
    return vals;
  }
  function loadKit(k){
    currentId = k.id || '';
    kindSel.value = k.kind || 'flow';
    nameEl.value = k.name || '';
    descEl.value = k.desc || '';
    codeEl.value = k.code || '';
    loadEnv(k.env);
    syncEnvRow();
    renderSteps((k.steps || []).map(function(s){ return Object.assign({}, s); }));
    renderParams(k.params || []);
    status('已载入 ' + (k.name || k.id));
  }
  function renderSteps(steps){
    stepsEl.innerHTML = '';
    (steps || []).forEach(function(s, i){
      var row = document.createElement('div'); row.className = 'qk-step';
      var ty = document.createElement('select');
      [['action','动作'],['actor','角色'],['camera','相机']].forEach(function(o){
        var op = document.createElement('option'); op.value = o[0]; op.textContent = o[1];
        if(o[0] === s.type) op.selected = true; ty.appendChild(op);
      });
      ty.onchange = function(){ s.type = ty.value; };
      var idv = document.createElement('input'); idv.type = 'text'; idv.value = s.id || ''; idv.placeholder = '库里的绝对 id'; idv.spellcheck = false;
      idv.oninput = function(){ s.id = idv.value; };
      var tk = document.createElement('input'); tk.type = 'number'; tk.value = s.tick || 0; tk.min = 0; tk.title = 'tick';
      tk.oninput = function(){ s.tick = parseInt(tk.value, 10) || 0; };
      var del = document.createElement('button'); del.textContent = '×'; del.title = '删除这一步';
      del.onclick = function(){ steps.splice(i, 1); renderSteps(steps); };
      row.appendChild(ty); row.appendChild(idv); row.appendChild(tk); row.appendChild(del);
      stepsEl.appendChild(row);
    });
  }
  function collectSteps(){
    var out = [];
    Array.prototype.forEach.call(stepsEl.children, function(row){
      var ins = row.querySelectorAll('input,select');
      out.push({ type: ins[0].value, id: (ins[1].value || '').trim(), tick: parseInt(ins[2].value, 10) || 0, slot: 0 });
    });
    return out;
  }
  function reload(){ req('quickKitList', { kind: kindSel.value || null }); }
  function open(){
    showModalLayer(box);
    reload();
  }
  var envRow = document.getElementById('qkEnv');
  function envVisible(){ return !!(envRow && kindSel.value === 'env'); }
  function syncEnvRow(){ if(envRow) envRow.style.display = envVisible() ? 'flex' : 'none'; }
  function loadEnv(e){
    if(!e) return;
    var set = function(id, v){ var el = document.getElementById(id); if(el) el.value = v; };
    var check = function(id, v){ var el = document.getElementById(id); if(el) el.checked = !!v; };
    set('qkEnvTime', e.time); set('qkEnvSun', e.sun); set('qkEnvAmb', e.amb); set('qkEnvFog', e.fog);
    check('qkEnvFogOn', e.fogOn); check('qkEnvShadow', e.shadow);
    check('qkEnvTone', e.tone); check('qkEnvBloom', e.bloom); set('qkEnvPack', e.pack || 'vanilla');
  }
  function collectEnv(){
    var num = function(id, d){ var el = document.getElementById(id); var v = el ? parseFloat(el.value) : NaN; return isNaN(v) ? d : v; };
    var chk = function(id, d){ var el = document.getElementById(id); return el ? el.checked : d; };
    var pack = document.getElementById('qkEnvPack');
    return {
      time: num('qkEnvTime', 0.5), sun: num('qkEnvSun', 1), amb: num('qkEnvAmb', 1),
      fog: num('qkEnvFog', 0.02), fogOn: chk('qkEnvFogOn', true), shadow: chk('qkEnvShadow', true),
      tone: chk('qkEnvTone', false), bloom: chk('qkEnvBloom', false),
      pack: pack && pack.value ? pack.value : 'vanilla'
    };
  }
  kindSel.onchange = function(){ currentId = ''; nameEl.value = ''; descEl.value = ''; codeEl.value = ''; renderSteps([]); renderParams([]); syncEnvRow(); reload(); };
  syncEnvRow();
  document.getElementById('qkClose').onclick = function(){ box.classList.remove('show'); __syncPtrOwner(); };
  document.getElementById('qkReload').onclick = reload;
  document.getElementById('qkNew').onclick = function(){
    currentId = ''; nameEl.value = ''; descEl.value = ''; codeEl.value = ''; renderSteps([]); renderParams([]);
    status('新草稿：填名称、加步骤后点保存');
  };
  document.getElementById('qkAddStep').onclick = function(){
    var steps = collectSteps();
    steps.push({ type: 'action', id: '', tick: steps.length * 20, slot: 0 });
    renderSteps(steps);
  };
  var addParamBtn = document.getElementById('qkAddParam');
  if(addParamBtn) addParamBtn.onclick = function(){
    var ps = collectParams();
    ps.push({ key: 'amp', def: '1', type: 'float', min: 0, max: 1 });
    renderParams(ps);
  };
  document.getElementById('qkSave').onclick = function(){
    var name = (nameEl.value || '').trim();
    if(!name){ status('请填写名称', true); return; }
    var kit = {
      format: 'bbs-quickkit', version: 1, id: currentId, kind: kindSel.value,
      name: name, desc: (descEl.value || '').trim(), author: '',
      duration: 0, steps: collectSteps(), code: codeEl.value, params: collectParams(), env: collectEnv()
    };
    req('quickKitSave', { kit: kit }, function(r){
      if(r.ok !== false){ currentId = r.id || currentId; status('已保存：' + name); reload(); }
    });
  };
  document.getElementById('qkDelete').onclick = function(){
    if(!currentId){ status('先选中一个创作包', true); return; }
    req('quickKitDelete', { id: currentId }, function(r){ if(r.ok){ currentId = ''; status('已删除'); reload(); } });
  };
  function capture(asSeq){
    var name = (nameEl.value || '').trim();
    req('quickKitCapture', { name: name, asSeq: !!asSeq }, function(r){
      if(r.ok !== false){
        kindSel.value = asSeq ? 'seq' : 'flow';
        syncEnvRow();
        status('已从角色片段' + (asSeq ? '生成动作序列' : '捕获通用流程') + ' ' + r.steps + ' 步');
        reload();
      }
    });
  }
  document.getElementById('qkCapture').onclick = function(){ capture(false); };
  var recBtn = document.getElementById('qkRecordToAction');
  if(recBtn) recBtn.onclick = function(){
    window.__bbsRecordResult = function(r){
      if(!r) return;
      status(r.ok === false ? ('失败：' + (r.message || '')) : (r.message || '已转换'), r.ok === false);
    };
    send('recordToAction', { ri: (window.selectedChar != null && window.selectedChar >= 0) ? window.selectedChar : -1, tick: parseInt(tickEl.value, 10) || 0 });
  };
  var genSeq = document.getElementById('qkGenSeq');
  if(genSeq) genSeq.onclick = function(){ capture(true); };
  document.getElementById('qkApply').onclick = function(){
    if(!currentId){ status('先选中一个创作包', true); return; }
    req('quickKitApply', {
      id: currentId,
      tick: parseInt(tickEl.value, 10) || 0,
      replace: !!(replaceEl && replaceEl.checked)
    }, function(r){
      if(r.ok !== false) status('已套用 ' + r.applied + ' 步' + (replaceEl && replaceEl.checked ? '（已替换角色片段）' : ''));
    });
  };
  document.getElementById('qkRun').onclick = function(){
    var src = codeEl.value || '';
    if(!src.trim()){ status('代码组件为空', true); return; }
    var st = window.bbsState || {};
    var ri = (window.selectedChar != null && window.selectedChar >= 0) ? window.selectedChar : 0;
    var start = parseInt(tickEl.value, 10) || 0;
    var end = Math.max(start, parseInt(st.duration, 10) || 200);
    var keys = [];
    try{
      var emit = function(r, k, t, v){ keys.push({ ri: r, key: k, tick: t, value: Number(v) || 0 }); };
      var fn = new Function('tick', 'end', 'ri', 'start', 'params', 'emit', src);
      fn(start, end, ri, start, paramValues(), emit);
    }catch(e){ status('脚本运行失败：' + e.message, true); return; }
    if(!keys.length){ status('脚本没有 emit 任何关键帧', true); return; }
    req('quickKitKeys', { keys: keys }, function(r){
      if(r.ok !== false) status('已写入 ' + r.written + ' 帧到角色属性轨');
    });
  };
  window.bbsOpenQuick = open;
  var tb = document.querySelector('.toolbar-slim');
  if(tb){
    var b = document.createElement('button'); b.id = 'tbQuick'; b.title = '快速创作台：模板 / 流程 / 代码组件';
    b.textContent = '快速创作'; b.style.marginLeft = '6px';
    var ref = document.getElementById('tbFx') || document.getElementById('tbAction');
    if(ref && ref.nextSibling) tb.insertBefore(b, ref.nextSibling); else tb.appendChild(b);
    b.onclick = open;
  }
})();

/* ===== 建模面板组：层级树 / 属性检查器 / 蒙版 / 表情预设 =====
   四块各自独立的停靠面板，由顶部「建模」按钮唤出。状态共享，界面互不混杂。
   数据由 studio.json 持久化，编译产物写进 assets/models/custom/<id>/。 */
(function(){
  var treePanel = document.getElementById('stTreePanel');
  var propPanel = document.getElementById('stPropPanel');
  var maskPanel = document.getElementById('stMaskPanel');
  var exprPanel = document.getElementById('stExprPanel');
  if(!treePanel || !propPanel || !maskPanel || !exprPanel) return;

  var NAMES = ['白','红','绿','蓝','黄','黑','灰','粉','橙','紫','青','棕','黄绿','朱红','靛蓝','深灰'];
  var items = [], model = null, gi = -1, ci = -1, seq = 0, pending = {}, registered = false, shown = false;

  function byId(id){ return document.getElementById(id); }
  function status(m, err){ if(typeof toast === 'function') toast(m || '', !!err); }
  function num(id, fallback){ var el = byId(id); return el ? (parseFloat(el.value) || fallback) : fallback; }
  function setNum(id, v){ var el = byId(id); if(el) el.value = (typeof v === 'number' ? v : 0); }
  function req(a, d, cb){
    var id = 'st' + (++seq);
    var payload = Object.assign({}, d || {}, { __id: id });
    if(cb) pending[id] = cb;
    send(a, payload);
  }
  window.__bbsStudioResult = function(r){
    if(!r) return;
    var cb = pending[r.__id] || null;
    delete pending[r.__id];
    if(r.ok === false) status('失败：' + (r.message || r.error || '未知错误'), true);
    if(Array.isArray(r.models)){ items = r.models; renderTree(); }
    if(cb) cb(r);
  };

  function fresh(name){
    return { id:name, name:name, tw:16, th:16,
      groups:[{ id:'body', parent:'', visible:true, origin:[0,0,0], rotate:[0,0,0], cubes:[] }],
      mask3d:[], mask2d:'' };
  }
  function group(){ return (model && model.groups && model.groups[gi]) || null; }
  function cube(){ var g = group(); return (g && g.cubes && g.cubes[ci]) || null; }
  function select(gIndex, cIndex){ gi = gIndex; ci = cIndex; renderTree(); syncProps(); }

  /* 层级树面板：模型列表 + 组/方块树 */
  function renderTree(){
    var files = byId('stFiles'), tree = byId('stTree');
    if(!files || !tree) return;
    files.innerHTML = '';
    if(!items.length) files.textContent = '还没有自定义模型，点 + 新建';
    items.forEach(function(it){
      var b = document.createElement('button');
      b.textContent = it.id + (it.editable ? '' : '（只读）');
      b.style.cssText = (model && it.id === model.id) ? 'font-weight:bold' : '';
      b.onclick = function(){
        req('studioRead', { id:it.id }, function(r){
          if(!r.model){ status('读取失败', true); return; }
          model = r.model; select(0, model.groups.length ? 0 : -1); syncMask();
        });
      };
      files.appendChild(b);
    });
    tree.innerHTML = '';
    if(!model || !model.groups) return;
    model.groups.forEach(function(g, i){
      var row = document.createElement('div');
      row.className = 'st-node' + (i === gi ? ' on' : '');
      row.textContent = '▸ ' + (g.id || ('组' + i)) + (g.visible === false ? '（隐藏）' : '');
      row.onclick = function(){ select(i, g.cubes && g.cubes.length ? 0 : -1); };
      tree.appendChild(row);
      (g.cubes || []).forEach(function(c, j){
        var cr = document.createElement('div');
        cr.className = 'st-node leaf' + (i === gi && j === ci ? ' on' : '');
        cr.textContent = '  · 方块 ' + j + '  ' + (NAMES[c.color] || '白');
        cr.onclick = function(){ select(i, j); };
        tree.appendChild(cr);
      });
    });
  }

  /* 属性面板：当前选中组 / 方块的真正参数 */
  function syncProps(){
    var g = group(), c = cube();
    var title = byId('stSelTitle'), parent = byId('stParent'), visible = byId('stVisible');
    if(title) title.textContent = g ? ((c ? '方块 #' + ci + ' / ' : '') + g.id) : '未选中';
    if(parent){
      parent.innerHTML = '';
      var none = document.createElement('option'); none.value = ''; none.textContent = '（无，顶级）';
      parent.appendChild(none);
      (model && model.groups ? model.groups : []).forEach(function(x){
        if(x === g) return;
        var o = document.createElement('option'); o.value = x.id; o.textContent = x.id; parent.appendChild(o);
      });
      parent.value = g ? (g.parent || '') : '';
    }
    if(visible && g) visible.checked = g.visible !== false;
    if(g){
      var o = g.origin || [0,0,0], r = g.rotate || [0,0,0];
      setNum('stGX', o[0]); setNum('stGY', o[1]); setNum('stGZ', o[2]);
      setNum('stGRX', r[0]); setNum('stGRY', r[1]); setNum('stGRZ', r[2]);
    }
    if(c){
      setNum('stCX', c.from[0]); setNum('stCY', c.from[1]); setNum('stCZ', c.from[2]);
      setNum('stSW', c.size[0]); setNum('stSH', c.size[1]); setNum('stSD', c.size[2]);
      var cr = c.rotate || [0,0,0];
      setNum('stCRX', cr[0]); setNum('stCRY', cr[1]); setNum('stCRZ', cr[2]);
      if(byId('stColor')) byId('stColor').value = String(c.color || 0);
    }
  }

  /* 蒙版面板：3D 规则列表与通用 2D 蒙版分列两页 */
  function syncMask(){
    var src = byId('stMaskSource'), dst = byId('stMaskTarget'), list = byId('stMaskList');
    if(src && dst){
      src.innerHTML = ''; dst.innerHTML = '';
      (model && model.groups ? model.groups : []).forEach(function(g){
        var o = document.createElement('option'); o.value = g.id; o.textContent = g.id;
        src.appendChild(o); dst.appendChild(o.cloneNode(true));
      });
    }
    if(list){
      list.innerHTML = '';
      (model && model.mask3d ? model.mask3d : []).forEach(function(m, i){
        var row = document.createElement('div');
        row.className = 'st-node';
        row.textContent = m.source + ' → 盖住 ' + m.target;
        row.onclick = function(){ if(model){ model.mask3d.splice(i,1); syncMask(); } };
        list.appendChild(row);
      });
      if(!list.childNodes.length) list.textContent = '暂无 3D 蒙版规则';
    }
    if(byId('stMask2d')) byId('stMask2d').value = (model && model.mask2d) || '';
    apply2dMask((model && model.mask2d) || '');
  }
  function apply2dMask(url){
    var cv = byId('glCanvas');
    if(!cv) return;
    var v = (url || '').trim();
    cv.style.webkitMaskImage = v ? ('url("' + v.replace(/"/g, '') + '")') : '';
    cv.style.maskImage = v ? ('url("' + v.replace(/"/g, '') + '")') : '';
    cv.style.webkitMaskSize = '100% 100%';
    cv.style.maskSize = '100% 100%';
  }
  function syncAll(){
    if(!model || !byId('stName')) return;
    byId('stName').value = model.name || model.id || '';
    renderTree(); syncProps(); syncMask();
  }
  function saveModel(){
    if(!model) return;
    model.name = byId('stName') ? byId('stName').value : model.id;
    req('studioSave', { id:model.id, model:model }, function(r){
      if(r.ok !== false) status('已保存并编译 ' + model.id);
      req('studioList', {});
    });
  }

  /* 颜色下拉只填一次 */
  if(byId('stColor')) NAMES.forEach(function(n, i){
    var o = document.createElement('option'); o.value = String(i); o.textContent = n;
    byId('stColor').appendChild(o);
  });

  /* 属性编辑：实时写回内存模型 */
  var parentEl = byId('stParent');
  if(parentEl) parentEl.onchange = function(){ var g = group(); if(g) g.parent = parentEl.value; };
  if(byId('stVisible')) byId('stVisible').onchange = function(){ var g = group(); if(g) g.visible = byId('stVisible').checked; };
  [['stGX',0],['stGY',1],['stGZ',2]].forEach(function(p){
    var el = byId(p[0]); if(el) el.oninput = function(){ var g = group(); if(g) g.origin[p[1]] = num(p[0],0); };
  });
  [['stGRX',0],['stGRY',1],['stGRZ',2]].forEach(function(p){
    var el = byId(p[0]); if(el) el.oninput = function(){ var g = group(); if(g) g.rotate[p[1]] = num(p[0],0); };
  });
  function onCubeInput(){
    var c = cube(); if(!c) return;
    c.from = [num('stCX',0),num('stCY',0),num('stCZ',0)];
    c.size = [num('stSW',4),num('stSH',4),num('stSD',4)];
    c.rotate = [num('stCRX',0),num('stCRY',0),num('stCRZ',0)];
    c.color = byId('stColor') ? (parseInt(byId('stColor').value,10)||0) : 0;
  }
  ['stCX','stCY','stCZ','stSW','stSH','stSD','stCRX','stCRY','stCRZ','stColor'].forEach(function(id){
    var el = byId(id); if(el) el.oninput = onCubeInput;
  });

  /* 层级树面板操作 */
  if(byId('stNew')) byId('stNew').onclick = function(){
    var name = 'myModel';
    if(typeof dialog === 'function'){
      dialog({ title:'新建模型', inputs:[{key:'name',label:'模型名（英文/数字）',value:name}], buttons:['取消','创建'],
        onResult:function(i,r){ if(i===1 && r && r.name) create(String(r.name)); } });
    } else { create(name); }
  };
  function create(name){
    var id = String(name).replace(/[^A-Za-z0-9_-]/g,'');
    if(!id){ status('模型名只能用英文、数字、下划线、短横线', true); return; }
    model = fresh(id); select(0, -1); syncMask(); status('新模型 ' + id + '：先加方块，再保存');
  }
  if(byId('stSave')) byId('stSave').onclick = saveModel;
  if(byId('stDelete')) byId('stDelete').onclick = function(){
    if(!model) return;
    req('studioDelete', { id:model.id }, function(){ model=null; gi=-1; ci=-1; req('studioList',{}); syncAll(); status('已删除'); });
  };
  if(byId('stAddGroup')) byId('stAddGroup').onclick = function(){
    if(!model) return;
    var n = 'group' + model.groups.length;
    model.groups.push({ id:n, parent:'', visible:true, origin:[0,0,0], rotate:[0,0,0], cubes:[] });
    select(model.groups.length-1, -1); syncMask();
  };
  if(byId('stDelGroup')) byId('stDelGroup').onclick = function(){
    if(!model || model.groups.length <= 1) return;
    model.groups.splice(gi,1); select(Math.max(0,gi-1), -1); syncMask();
  };
  /* 一键人形模板：从零搭骨架最费时间，这里直接铺出头/身/双臂/双腿的基础方块，
     每组带 parent 与可见颜色，套用后仍可逐块改数字或加蒙版。名称沿用当前模型。 */
  function humanTemplate(){
    var id = model ? model.id : 'human';
    var nm = (model && model.name) || id;
    function cube(from, size, color){ return { from:from, size:size, origin:[0,0,0], rotate:[0,0,0], color:color }; }
    function grp(gid, parent, cubes, origin, rotate){
      return { id:gid, parent:parent || '', visible:true,
        origin:origin || [0,0,0], rotate:rotate || [0,0,0], cubes:cubes };
    }
    model = {
      id:id, name:nm, tw:16, th:16,
      groups:[
        grp('body', '', [cube([-4,12,-2],[8,12,4], 3)], [0,12,0], [0,0,0]),
        grp('head', 'body', [cube([-4,24,-4],[8,8,8], 1)], [0,24,0], [0,0,0]),
        grp('left_arm', 'body', [cube([-10,12,-2],[2,12,4], 2)], [-6,22,0], [0,0,0]),
        grp('right_arm', 'body', [cube([8,12,-2],[2,12,4], 2)], [6,22,0], [0,0,0]),
        grp('left_leg', 'body', [cube([-4,0,-2],[3,12,4], 4)], [-2,12,0], [0,0,0]),
        grp('right_leg', 'body', [cube([1,0,-2],[3,12,4], 4)], [2,12,0], [0,0,0])
      ],
      mask3d:[], mask2d:''
    };
    gi = 0; ci = 0;
    syncAll();
    status('已铺好人形基础：头/身/双臂/双腿，改数字或加方块即可，记得保存');
  }
  if(byId('stHumanTemplate')) byId('stHumanTemplate').onclick = humanTemplate;

  /* 属性面板操作 */
  if(byId('stAddCube')) byId('stAddCube').onclick = function(){
    var g = group(); if(!g) return;
    g.cubes = g.cubes || [];
    g.cubes.push({ from:[num('stCX',0),num('stCY',0),num('stCZ',0)], size:[num('stSW',4),num('stSH',4),num('stSD',4)],
      origin:[0,0,0], rotate:[num('stCRX',0),num('stCRY',0),num('stCRZ',0)], color: byId('stColor') ? (parseInt(byId('stColor').value,10)||0) : 0 });
    ci = g.cubes.length-1; renderTree(); syncProps(); status('已加方块，改数字即可成型');
  };
  if(byId('stDelCube')) byId('stDelCube').onclick = function(){
    var g = group(); if(!g || !g.cubes || ci < 0) return;
    g.cubes.splice(ci,1); ci = Math.max(0,ci-1); renderTree(); syncProps();
  };
  if(byId('stApply')) byId('stApply').onclick = function(){
    if(!model) return;
    var ri = (typeof selectedChar === 'number' && selectedChar >= 0) ? selectedChar : -1;
    req('studioApply', { id:model.id, ri:ri }, function(r){ if(r.ok !== false) status(r.message || '已套用'); });
  };

  /* 蒙版面板操作 */
  var tabs = maskPanel.querySelectorAll('.st-tabs .btn');
  for(var ti=0; ti<tabs.length; ti++){
    (function(btn){
      btn.onclick = function(){
        for(var k=0;k<tabs.length;k++) tabs[k].classList.remove('on');
        btn.classList.add('on');
        var three = byId('stTab3d'), two = byId('stTab2d');
        if(three) three.style.display = btn.getAttribute('data-tab') === '3d' ? '' : 'none';
        if(two) two.style.display = btn.getAttribute('data-tab') === '2d' ? '' : 'none';
      };
    })(tabs[ti]);
  }
  if(byId('stMaskAdd')) byId('stMaskAdd').onclick = function(){
    if(!model) return;
    var s = byId('stMaskSource').value, t = byId('stMaskTarget').value;
    if(!s || !t || s === t){ status('请选择两个不同的组', true); return; }
    model.mask3d = (model.mask3d || []).filter(function(m){ return m.source !== s || m.target !== t; });
    model.mask3d.push({ source:s, target:t });
    syncMask(); status(s + ' 已设为盖住 ' + t);
  };
  if(byId('stMaskClear')) byId('stMaskClear').onclick = function(){
    if(model){ model.mask3d = []; syncMask(); status('3D 蒙版已清除'); }
  };
  if(byId('stMask2dApply')) byId('stMask2dApply').onclick = function(){
    if(!model) return;
    model.mask2d = byId('stMask2d').value.trim();
    apply2dMask(model.mask2d);
    status(model.mask2d ? '2D 蒙版已应用' : '2D 蒙版已关闭');
  };

  /* 表情面板：眨眼不动原眼睛，只在属性轨写 blink */
  if(byId('stBlink')) byId('stBlink').onclick = function(){
    var ri = (typeof selectedChar === 'number' && selectedChar >= 0) ? selectedChar : 0;
    var start = Math.round(num('stBlinkStart',0));
    var count = Math.max(1, Math.min(20, Math.round(num('stBlinkCount',2))));
    var gap = Math.round(num('stBlinkGap',30));
    var amt = Math.max(0, Math.min(1, num('stBlinkAmt',0.95)));
    var keys = [];
    for(var rep=0; rep<count; rep++){
      var b = start + rep*gap;
      [[0,0],[4,amt],[7,amt],[11,0]].forEach(function(k){ keys.push({ ri:ri, key:'blink', tick:b+k[0], value:k[1] }); });
    }
    send('quickKitKeys', { keys:keys });
    status('已写入 ' + count + ' 次眨眼关键帧，原眼睛模型未改动');
  };

  /* 停靠注册延后到 dock.js 加载完；四个面板各占一处 */
  function ensureDocks(){
    if(registered || !window.__bbsDock) return;
    window.__bbsDock.register('studio/tree', treePanel, '模型层级', 'left');
    window.__bbsDock.register('studio/prop', propPanel, '模型属性', 'right');
    window.__bbsDock.register('studio/mask', maskPanel, '蒙版', 'right');
    window.__bbsDock.register('studio/expr', exprPanel, '表情预设', 'right');
    registered = true;
  }
  window.bbsOpenStudio = function(){
    ensureDocks();
    shown = !shown;
    [treePanel, propPanel, maskPanel, exprPanel].forEach(function(el){ el.style.display = shown ? 'block' : 'none'; });
    /* 左右 dock 默认可能收成 rail；打开建模时展开，否则三个停靠面板看不见。
       同时把两侧收窄：默认各 260px 会把 1280 宽的视口挤到 349px（27%），
       建模时必须让出画面。记下原宽度，关闭时还原。 */
    ['dockLeft', 'dockRight'].forEach(function(id){
      var d = byId(id);
      if(!d) return;
      if(shown){
        d.classList.remove('collapsed');
        if(d.dataset.prevWidth == null) d.dataset.prevWidth = d.style.width || '';
        d.style.width = '190px';
      } else if(d.dataset.prevWidth != null){
        d.style.width = d.dataset.prevWidth;
        delete d.dataset.prevWidth;
      }
    });
    if(shown) req('studioList', {});
  };
  var bar = document.querySelector('.toolbar-slim');
  if(bar){
    var btn = document.createElement('button');
    btn.id = 'tbStudio'; btn.title = '建模：层级树 / 属性 / 蒙版 / 表情预设';
    btn.textContent = '建模'; btn.style.marginLeft = '6px';
    var ref = byId('tbQuick') || byId('tbFx') || byId('tbAction');
    if(ref && ref.nextSibling) bar.insertBefore(btn, ref.nextSibling); else bar.appendChild(btn);
    btn.onclick = window.bbsOpenStudio;
  }
})();

/* ===== 老玩家术语对照（BBS → 泠瀑） =====
   原版玩家迁移时最卡的是找不到"菜单在哪"。这里用命令面板直达，不新造窗口。 */
BBS_COMMANDS.push(
  { label:'老玩家：原版 BBS 术语对照', ico:'📖', kw:'old bbs legacy 老玩家 术语 迁移 菜单', run:function(){
    if(typeof showDialog === 'function'){
      showDialog({
        title:'原版 BBS → 泠瀑 术语对照',
        message:'素材箱 = 原来的资源/模型库\n动作编辑器 = 原来的关键帧动作面板\n时间轴 = 原来的电影编辑器轨道\n特效工作区 = 原来的后处理/着色器\n快速创作台 = 模板 + 流程 + 代码组件（泠瀑新增，原版无对应）\n操作差异：右键素材添加、Ctrl+滚轮缩放时间轴、Shift+S 拆分轨道。'
      });
    } else { toast('素材箱=资源库；动作编辑器=关键帧面板；快速创作台=模板/流程/代码组件（新增）'); }
  }},
  { label:'打开快速创作台', ico:'⚡', kw:'quick kit template flow script 快速 模板 流程 代码', run:function(){ window.bbsOpenQuick && window.bbsOpenQuick(); } },
  { label:'录制片段转通用流程', ico:'🎬', kw:'capture record flow 录制 转 流程', run:function(){
    window.bbsOpenQuick && window.bbsOpenQuick();
    var b = document.getElementById('qkCapture'); if(b) b.click();
  }}
);

/* ===== 默认布局：预览优先 =====
   历史默认素材箱200 + 检视240 + 右侧商店dock260 把视口挤到窗宽的 44%。
   首次打开（无持久化工作区）时直接套 preview 预设：素材箱186 / 时间轴168，
   并把右侧 dock 折叠成一条 rail（商店可随时点开）；有持久化则尊重用户设置。 */
(function(){
  var hadWs = false;
  try{ hadWs = !!localStorage.getItem('bbs_workspace'); }catch(e){}
  if(hadWs) return;
  if(typeof applyWorkspace === 'function') applyWorkspace('preview');
  /* dock.js 随后加载，从这里预设它的折叠状态（_cright=1），右侧商店默认收成 rail。 */
  try{
    var d = {};
    try{ d = JSON.parse(localStorage.getItem('bbsDockV1') || '{}'); }catch(e){}
    if(d._cright === undefined){ d._cright = 1; localStorage.setItem('bbsDockV1', JSON.stringify(d)); }
  }catch(e){}
})();

/* ===== 模块面板：模块自描述可调参数 → 检视面板自动生成 → 鼠标调整 → 写回 config =====
   独立面板，与建模/特效/快速创作并列；由工具箱「模块」按钮唤出。 */
(function(){
  var panel = document.getElementById('mdPanel');
  if(!panel) return;
  function byId(id){ return document.getElementById(id); }
  var listSel = byId('mdList'), nameEl = byId('mdName'), actorSel = byId('mdActor'), valuesEl = byId('mdValues');
  var items = [], current = null, seq = 0, pending = {}, registered = false, shown = false;

  function req(action, data, cb){
    var id = 'md' + (++seq);
    var payload = Object.assign({}, data || {}, { __id: id });
    if(cb) pending[id] = cb;
    send(action, payload);
  }
  window.__bbsModuleResult = function(r){
    if(!r) return;
    var cb = pending[r.__id] || null;
    delete pending[r.__id];
    if(r.ok === false && typeof toast === 'function') toast('失败：' + (r.message || '未知错误'), true);
    if(Array.isArray(r.modules)){ items = r.modules; renderList(); }
    if(cb) cb(r);
  };
  function renderList(){
    if(!listSel) return;
    listSel.innerHTML = '';
    items.forEach(function(it){
      var o = document.createElement('option'); o.value = it.id;
      o.textContent = it.name + '（' + it.values + ' 参数）';
      listSel.appendChild(o);
    });
  }
  function fillActors(){
    if(!actorSel) return;
    var prev = actorSel.value;
    actorSel.innerHTML = '';
    var chans = (window.bbsState && window.bbsState.chars) || [];
    chans.forEach(function(c){
      var o = document.createElement('option'); o.value = c.actorId || c.id || '';
      o.textContent = c.label || c.name || ('角色 ' + c.index);
      actorSel.appendChild(o);
    });
    if(prev) actorSel.value = prev;
  }
  function fresh(){
    return { format:'bbs-module', version:1, id:'', name:'新模块', author:'',
      depends:[], appliesTo:{ mode:'ALL', actorIds:[], partIds:[] }, values:[], extra:{} };
  }
  function renderValues(){
    if(!valuesEl) return;
    valuesEl.innerHTML = '';
    if(!current || !current.values) current = fresh();
    current.values.forEach(function(v, i){
      var row = document.createElement('div'); row.className = 'qk-step';
      var key = document.createElement('input'); key.type='text'; key.value=v.key||''; key.placeholder='键名'; key.title='脚本里用 params / config 读这个 key';
      var label = document.createElement('input'); label.type='text'; label.value=v.label||''; label.placeholder='显示名';
      var type = document.createElement('select');
      [['float','浮点'],['int','整数'],['bool','开关'],['color','颜色'],['vec3','向量'],['enum','枚举']].forEach(function(p){
        var o=document.createElement('option'); o.value=p[0]; o.textContent=p[1]; if((v.type||'float')===p[0]) o.selected=true; type.appendChild(o);
      });
      var def = document.createElement('input'); def.type='text'; def.value=(v.default!=null? JSON.stringify(v.default):'0'); def.title='默认值'; def.style.width='52px';
      var del = document.createElement('button'); del.textContent='×'; del.title='删参数'; del.onclick=function(){ current.values.splice(i,1); renderValues(); };
      [key,label,type,def,del].forEach(function(el){ row.appendChild(el); });
      var sync = function(){ current.values[i] = {
        key:key.value.trim(), label:label.value.trim(), type:type.value,
        default: parseDef(def.value, type.value), keyframeable: !!v.keyframeable,
        min: (typeof v.min==='number'?v.min:0), max: (typeof v.max==='number'?v.max:1)
      }; };
      [key,label,type,def].forEach(function(el){ el.onchange=sync; });
      valuesEl.appendChild(row);
    });
  }
  function parseDef(s, type){
    try{ var v = JSON.parse(s); if(type==='bool') return !!v; return v; }
    catch(e){ return type==='bool' ? (s==='true') : (type==='int' ? (parseInt(s,10)||0) : (parseFloat(s)||0)); }
  }
  function collectValues(){
    var out=[];
    Array.prototype.forEach.call(valuesEl.children, function(row){
      var ins=row.querySelectorAll('input,select');
      var key=(ins[0].value||'').trim(); if(!key) return;
      out.push({ key:key, label:(ins[1].value||'').trim()||key, type:ins[2].value,
        default:parseDef(ins[3].value, ins[2].value), keyframeable:false, min:0, max:1 });
    });
    return out;
  }
  function load(m){ current = m; if(nameEl) nameEl.value=m.name||''; renderValues(); }
  function reload(){ req('moduleList', {}, function(){}); }
  window.bbsOpenModules = function(){
    if(!registered && typeof window.__bbsDock === 'object'){
      window.__bbsDock.register('module', panel, '模块', 'right'); registered = true;
    }
    shown = !shown;
    panel.style.display = shown ? 'block' : 'none';
    if(shown){ fillActors(); reload(); }
  };
  if(listSel) listSel.onchange=function(){ req('moduleRead',{id:listSel.value},function(r){ if(r.module) load(r.module); }); };
  if(byId('mdNew')) byId('mdNew').onclick=function(){ load(fresh()); if(typeof toast==='function') toast('新模块草稿，填名称后加参数并保存'); };
  if(byId('mdAddValue')) byId('mdAddValue').onclick=function(){
    var vs = collectValues(); vs.push({key:'speed',label:'速度',type:'float',default:1,keyframeable:false,min:0,max:1});
    current = current || fresh(); current.values = vs; renderValues();
  };
  if(byId('mdSave')) byId('mdSave').onclick=function(){
    var m = current || fresh();
    m.name = nameEl ? nameEl.value.trim() : m.name;
    m.values = collectValues();
    req('moduleSave',{module:m},function(){ if(typeof toast==='function') toast('模块已保存，参数已进角色属性面板'); reload(); });
  };
  if(byId('mdDelete')) byId('mdDelete').onclick=function(){
    if(!current || !current.id) return;
    req('moduleDelete',{id:current.id},function(){ current=null; renderValues(); reload(); });
  };
  if(byId('mdAttach')) byId('mdAttach').onclick=function(){
    if(!current || !current.id) return;
    req('moduleAttach',{ actorId: actorSel?actorSel.value:'', moduleId: current.id });
  };
  if(byId('mdDetach')) byId('mdDetach').onclick=function(){
    if(!current || !current.id) return;
    req('moduleDetach',{ actorId: actorSel?actorSel.value:'', moduleId: current.id });
  };
  if(byId('mdClose')) byId('mdClose').onclick=function(){ panel.style.display='none'; shown=false; };

  var bar = document.querySelector('.toolbar-slim');
  if(bar){
    var btn = document.createElement('button'); btn.id='tbModule'; btn.title='模块：自描述可调参数，鼠标调整后喂给脚本';
    btn.textContent='模块'; btn.style.marginLeft='6px';
    var ref = byId('tbStudio') || byId('tbQuick') || byId('tbFx');
    if(ref && ref.nextSibling) bar.insertBefore(btn, ref.nextSibling); else bar.appendChild(btn);
    btn.onclick = window.bbsOpenModules;
  }
})();

/* 「窗口」菜单统一收纳各功能面板（PS 的 Window 菜单范式）：一个入口列出全部面板，
   不再靠工具栏一排文字按钮。各面板仍保持独立数据与独立入口，只是多一个集中开关。 */
(function(){
  var openers = {
    action: function(){ var b=document.getElementById('tbAction'); if(b && b.onclick) b.onclick(); },
    fx: function(){ if(window.bbsOpenFx) window.bbsOpenFx(); },
    quick: function(){ if(window.bbsOpenQuick) window.bbsOpenQuick(); },
    studio: function(){ if(window.bbsOpenStudio) window.bbsOpenStudio(); },
    module: function(){ if(window.bbsOpenModules) window.bbsOpenModules(); }
  };
  document.querySelectorAll('.menu-dropdown .menu-item[data-panel]').forEach(function(it){
    it.onclick = function(){
      var fn = openers[it.getAttribute('data-panel')];
      if(fn) fn();
      var dd = it.closest('.menu-dropdown'); if(dd) dd.style.display = 'none';
    };
  });
  var reset = document.getElementById('mwReset');
  if(reset) reset.onclick = function(){
    try{ localStorage.removeItem('bbsDockV1'); localStorage.removeItem('bbs_workspace'); }catch(e){}
    if(typeof applyWorkspace === 'function') applyWorkspace('preview');
    if(typeof toast === 'function') toast('面板布局已重置');
  };
})();

/* ===== 动画控制台（任务书批次二 §1）：求值系统的文本入口 =====
   与节点图/函数库共用 .eval 资产；即时求值不落盘，补丁经纯视口变换应用到当前帧。 */
(function(){
  var panel = document.getElementById('consolePanel'), input = document.getElementById('consoleInput'), output = document.getElementById('consoleOutput');
  var fnList = document.getElementById('consoleFnList'), status = document.getElementById('consoleStatus');
  if(!panel || !input || !output) return;

  var history = [], histIdx = -1, functions = [];
  var WEBGL_H = 0.08, WEBGL_VS = 0.06, WEBGL_VB = -1.0, WEBGL_SEA = 64;

  function consoleReq(a, p, cb){
    var id = 'con' + (Date.now() + Math.floor(Math.random()*1000));
    window.__bbsConsoleResult = function(r){ if(r && r.__id === id) cb(r); };
    p = p || {}; p.__id = id; send(a, p);
  }

  function esc(s){ return String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;'); }

  /* 把求值补丁应用到视口：只改补丁涉及的 ri，不落盘、不写关键帧。 */
  function applyToViewport(frame){
    if(!window.GLR || !GLR._transforms || !frame || !frame.actors) return;
    Object.keys(frame.actors).forEach(function(k){
      var ri = parseInt(k, 10); if(isNaN(ri)) return;
      var af = frame.actors[k], tf = GLR._transforms[ri] || {};
      if(af.x != null) tf.px = af.x * WEBGL_H;
      if(af.y != null) tf.py = (af.y - WEBGL_SEA) * WEBGL_VS + WEBGL_VB;
      if(af.z != null) tf.pz = af.z * WEBGL_H;
      if(af.yaw != null) tf.ry = af.yaw * Math.PI / 180;
      if(af.pitch != null) tf.rp = af.pitch * Math.PI / 180;
      GLR._transforms[ri] = tf;
    });
  }

  function renderResult(r){
    output.innerHTML = '';
    if(!r || r.ok === false){
      var e = document.createElement('div'); e.className = 'console-err';
      e.textContent = '✗ ' + (r && r.error ? r.error : '求值失败');
      output.appendChild(e);
      if(status) status.textContent = '错误';
      return;
    }
    var ok = document.createElement('div'); ok.className = 'console-ok';
    ok.textContent = '✓ ' + (r.returnValue || 'null');
    output.appendChild(ok);
    if(r.printed){
      var pv = document.createElement('div'); pv.textContent = r.printed; output.appendChild(pv);
    }
    if(r.frame){
      applyToViewport(r.frame);
      var fm = document.createElement('div');
      fm.textContent = '帧状态已应用（tick ' + r.frame.tick + '，视口预览，未落盘）';
      output.appendChild(fm);
    }
    if(r.pipelineFrame){
      var pm = document.createElement('div');
      pm.textContent = '五步求值管线已执行（tick ' + r.pipelineFrame.tick + '，确定性对照帧）';
      output.appendChild(pm);
    }
    if(status) status.textContent = '已求值';
  }

  function run(){
    var code = input.value;
    if(!code.trim()) return;
    history.push(code); histIdx = history.length;
    if(status) status.textContent = '求值中…';
    var st = window.bbsState || {};
    consoleReq('consoleEval', {
      code: code, tick: st.cursor || 0, duration: st.duration || 120
    }, renderResult);
  }

  function loadFunctions(){
    consoleReq('consoleList', {}, function(r){
      functions = (r && r.functions) || [];
      fnList.innerHTML = '';
      if(!functions.length){
        var em = document.createElement('div'); em.className = 'console-empty';
        em.textContent = '还没有函数。Ctrl+S 把当前代码存为函数。'; fnList.appendChild(em);
        return;
      }
      functions.forEach(function(f){
        var it = document.createElement('div'); it.className = 'console-fn-item';
        it.textContent = f.name;
        if(f.desc){ var sm = document.createElement('small'); sm.textContent = f.desc; it.appendChild(sm); }
        it.title = '点击插入 fn("' + f.id + '", {...})';
        it.onclick = function(){
          var cur = input.value;
          var call = 'fn("' + f.id + '", {t: ctx.localTick / ctx.duration})';
          input.value = cur ? cur + '\n' + call : call;
          input.focus();
        };
        fnList.appendChild(it);
      });
    });
  }

  function open(){
    panel.classList.add('show');
    loadFunctions();
    setTimeout(function(){ input.focus(); }, 30);
    __syncPtrOwner && __syncPtrOwner();
  }
  function close(){ panel.classList.remove('show'); __syncPtrOwner && __syncPtrOwner(); }
  window.bbsOpenConsole = open;

  var runBtn = document.getElementById('consoleRun'); if(runBtn) runBtn.onclick = run;
  var saveBtn = document.getElementById('consoleSaveBtn');
  var nameInput = document.createElement('input');
  nameInput.className = 'console-name';
  nameInput.placeholder = '函数名，回车确认';
  nameInput.style.display = 'none';
  if(saveBtn && nameInput){
    saveBtn.parentNode.insertBefore(nameInput, saveBtn);
  }
  function doSave(){
    var name = nameInput.value.trim() || ('console_fn_' + Date.now().toString(36));
    consoleReq('consoleSave', { name: name, code: input.value }, function(r){
      if(status) status.textContent = r && r.ok ? '已保存：' + name : '保存失败';
      nameInput.style.display = 'none';
      if(saveBtn) saveBtn.style.display = '';
      loadFunctions();
    });
  }
  if(saveBtn) saveBtn.onclick = function(){
    nameInput.style.display = ''; saveBtn.style.display = 'none'; nameInput.focus(); nameInput.select();
  };
  if(nameInput) nameInput.addEventListener('keydown', function(e){
    if(e.key === 'Enter'){ e.preventDefault(); doSave(); }
    if(e.key === 'Escape'){ e.preventDefault(); nameInput.style.display='none'; if(saveBtn) saveBtn.style.display=''; }
  });
  var refBtn = document.getElementById('consoleRefresh'); if(refBtn) refBtn.onclick = loadFunctions;
  panel.addEventListener('click', function(e){ if(e.target === panel) close(); });

  input.addEventListener('keydown', function(e){
    if(e.key === 'Enter' && !e.shiftKey){ e.preventDefault(); run(); return; }
    if(e.key === 'ArrowUp' && !input.value.includes('\n')){
      e.preventDefault();
      if(histIdx > 0){ histIdx--; input.value = history[histIdx]; }
      return;
    }
    if(e.key === 'ArrowDown' && !input.value.includes('\n')){
      e.preventDefault();
      if(histIdx < history.length - 1){ histIdx++; input.value = history[histIdx]; }
      return;
    }
    if((e.ctrlKey || e.metaKey) && (e.key === 's' || e.key === 'S')){
      e.preventDefault(); if(saveBtn) saveBtn.onclick(); return;
    }
  });

  /* 全局快捷键：~ 或 Ctrl+` 呼出。必须放在 typing 判断之前，
     否则输入框里按 ~ 会被当普通字符（命令面板 Ctrl+K 的同类处理）。 */
  document.addEventListener('keydown', function(e){
    var isConsole = (e.key === '`' || e.key === '~' || e.code === 'Backquote');
    if(isConsole && !e.ctrlKey && !e.metaKey){ e.preventDefault(); panel.classList.contains('show') ? close() : open(); return; }
    if(isConsole && (e.ctrlKey || e.metaKey) && panel.classList.contains('show')){ e.preventDefault(); close(); }
  });

  /* 窗口菜单入口 */
  var opener = document.querySelector('.menu-dropdown .menu-item[data-panel="console"]');
  if(opener) opener.onclick = function(){ open(); var dd = opener.closest('.menu-dropdown'); if(dd) dd.style.display='none'; };
})();

/* ===== 动作组状态机面板（任务书批次二 §5）=====
   开发者/贡献者用：编辑进入/退出条件、跨动作变量、转出规则，单帧求值验证。 */
(function(){
  var modal = document.getElementById('stateMachineModal');
  var listEl = document.getElementById('smStateList');
  var editEl = document.getElementById('smEdit');
  var editTitle = document.getElementById('smEditTitle');
  var statusEl = document.getElementById('smStatus');
  if(!modal || !listEl || !editEl) return;

  var states = [];       /* [{clipId,name,entryConditions,exitConditions,vars,transitionOut}] */
  var selected = -1;

  function agReq(a, p, cb){
    var id = 'ag' + (Date.now() + Math.floor(Math.random()*1000));
    window.__bbsAgResult = function(r){ if(r && r.__id === id) cb(r); };
    p = p || {}; p.__id = id; send(a, p);
  }
  function esc(s){ return String(s==null?'':s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;'); }

  /* 加/删状态用本地数据；条件/变量/转出每次编辑立即发 action 落后端。 */
  function renderList(){
    listEl.innerHTML = '';
    states.forEach(function(st, i){
      var it = document.createElement('div');
      it.className = 'sm-state-item' + (i === selected ? ' sel' : '');
      it.innerHTML = '<b>' + esc(st.name || st.clipId || '(未命名)') + '</b><small>clipId: ' + esc(st.clipId) + ' · 转出 ' + st.transitionOut.length + '</small>';
      it.onclick = function(){ selected = i; renderList(); renderEdit(); };
      listEl.appendChild(it);
    });
  }

  function field(label, key, multiline){
    var row = document.createElement('div'); row.className = 'insp-row';
    var lb = document.createElement('label'); lb.textContent = label;
    var inp = document.createElement(multiline ? 'textarea' : 'input');
    if(!multiline) inp.type = 'text';
    inp.value = states[selected][key] || '';
    inp.onchange = function(){
      states[selected][key] = inp.value;
      agReq('agSetCondition', { clipId: states[selected].clipId, kind: key === 'exitConditions' ? 'exit' : 'entry', code: inp.value }, function(r){
        if(statusEl) statusEl.textContent = r && r.ok ? '已保存条件' : '保存失败';
      });
    };
    row.appendChild(lb); row.appendChild(inp); return row;
  }

  function renderEdit(){
    editEl.innerHTML = '';
    if(selected < 0 || !states[selected]){ editTitle.textContent = '选择一个状态'; return; }
    var st = states[selected];
    editTitle.textContent = '状态：' + (st.name || st.clipId);

    /* clipId 必须能改：后端按子动作 id 关联状态，占位符求不到。 */
    var idRow = document.createElement('div'); idRow.className = 'insp-row';
    var idLb = document.createElement('label'); idLb.textContent = '子动作 clipId（必填，动作组里那个子动作的 ID）';
    var idInp = document.createElement('input'); idInp.type = 'text'; idInp.value = st.clipId;
    idInp.onchange = function(){ st.clipId = idInp.value.trim(); renderList(); };
    idRow.appendChild(idLb); idRow.appendChild(idInp); editEl.appendChild(idRow);

    editEl.appendChild(field('进入条件（返回 true 才进入）', 'entryConditions', true));
    editEl.appendChild(field('退出条件（返回 true 才转出）', 'exitConditions', true));

    /* 变量 */
    var vrow = document.createElement('div'); vrow.className = 'insp-row';
    var vlb = document.createElement('label'); vlb.textContent = '变量（key=数值，每行一个）';
    var vta = document.createElement('textarea');
    vta.value = Object.keys(st.vars).map(function(k){ return k + '=' + st.vars[k]; }).join('\n');
    vta.onchange = function(){
      st.vars = {};
      vta.value.split('\n').forEach(function(line){
        var m = line.match(/^\s*([\w]+)\s*=\s*(-?[\d.]+)\s*$/);
        if(m) st.vars[m[1]] = parseFloat(m[2]);
      });
      Object.keys(st.vars).forEach(function(k){
        agReq('agSetVar', { clipId: st.clipId, key: k, value: st.vars[k] }, function(r){
          if(statusEl) statusEl.textContent = r && r.ok ? '已保存变量' : '保存失败';
        });
      });
    };
    vrow.appendChild(vlb); vrow.appendChild(vta); editEl.appendChild(vrow);

    /* 转出规则 */
    var th = document.createElement('div'); th.className = 'sm-subhead'; th.textContent = '转出规则';
    editEl.appendChild(th);
    st.transitionOut.forEach(function(t, ti){
      var box = document.createElement('div'); box.className = 'sm-trans';
      var r1 = document.createElement('div'); r1.className = 'row';
      var toInp = document.createElement('input'); toInp.type = 'text'; toInp.placeholder = '目标 clipId'; toInp.value = t.to;
      var blInp = document.createElement('input'); blInp.type = 'number'; blInp.min = '0'; blInp.max = '1'; blInp.step = '0.1'; blInp.value = t.blend;
      r1.appendChild(toInp); r1.appendChild(blInp); box.appendChild(r1);
      var whenInp = document.createElement('input'); whenInp.type = 'text'; whenInp.placeholder = 'when 脚本（为空=总成立）'; whenInp.value = t.when;
      box.appendChild(whenInp);
      function commit(){
        t.to = toInp.value; t.blend = parseFloat(blInp.value) || 0; t.when = whenInp.value;
        agReq('agSetTransition', { clipId: st.clipId, to: t.to, when: t.when, blend: t.blend }, function(r){
          if(statusEl) statusEl.textContent = r && r.ok ? '已保存转出' : '保存失败';
        });
      }
      toInp.onchange = commit; blInp.onchange = commit; whenInp.onchange = commit;
      editEl.appendChild(box);
    });
    var addBtn = document.createElement('button'); addBtn.className = 'btn'; addBtn.textContent = '+ 转出规则';
    addBtn.onclick = function(){
      var t = { to: '', when: '', blend: 1 }; st.transitionOut.push(t); renderEdit();
    };
    editEl.appendChild(addBtn);
  }

  function open(){
    modal.classList.add('show');
    if(statusEl) statusEl.textContent = '';
    /* 首次打开：提示输入状态（当前后端不推子动作 id，开发者手输 clipId）。 */
    if(!states.length){
      states.push({ clipId: 'enter_clip_id', name: '新状态', entryConditions: '', exitConditions: '', vars: {}, transitionOut: [] });
      selected = 0;
    }
    renderList(); renderEdit();
    showModalLayer && showModalLayer(modal);
    __syncPtrOwner && __syncPtrOwner();
  }
  window.bbsOpenStateMachine = open;

  var btn = document.getElementById('aeSmBtn'); if(btn) btn.onclick = open;
  var closeBtn = document.getElementById('smClose'); if(closeBtn) closeBtn.onclick = function(){ modal.classList.remove('show'); };
  var addBtn = document.getElementById('smAddState');
  if(addBtn) addBtn.onclick = function(){
    var id = 'state_' + (states.length + 1);
    states.push({ clipId: id, name: id, entryConditions: '', exitConditions: '', vars: {}, transitionOut: [] });
    selected = states.length - 1; renderList(); renderEdit();
    if(statusEl) statusEl.textContent = '新状态 ' + id + '（clipId 需改成真实子动作 id）';
  };
  var evalBtn = document.getElementById('smEval');
  if(evalBtn) evalBtn.onclick = function(){
    if(selected < 0) return;
    var st = states[selected];
    var st8 = window.bbsState || {};
    agReq('agEvaluate', { tick: st8.cursor || 0, clipId: st.clipId }, function(r){
      if(!r || !r.ok){ if(statusEl) statusEl.textContent = '求值失败：' + (r && r.error); return; }
      var vars = Object.keys(r.vars || {}).map(function(k){ return k + '=' + r.vars[k]; }).join(', ');
      if(statusEl) statusEl.textContent = '激活: ' + r.activeClipId + ' · blend ' + r.blend + ' · vars {' + vars + '}';
    });
  };
})();

renderAll();
pushMetrics();
window.addEventListener('resize', pushMetrics);
