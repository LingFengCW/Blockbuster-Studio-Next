# -*- coding: utf-8 -*-
"""
泠瀑 patch：把"光照"从视口浮动弹层(#lightPop)搬进时间轴 ——
  * 删除 #btnLight 视口按钮 与 #lightPop 浮动弹层
  * 在 .timeline-wrap 内、.tl-toolbar 之后插入内嵌 #lightBar（横排光照控件）
  * CSS: .light-pop 绝对定位块 -> .light-bar 内嵌条 + .light-key 标记 + .track-row.kind-light
  * JS : renderTimeline 追加"光照轨"（关键帧标记，可拖动/右键删/空白处点加）
  * JS : bbsGlSetSceneLight 镜像到 window.bbsLight 并重绘时间轴；pushLight 同步镜像
  * JS : bindLightPop 改挂 #lightBar，去掉 btnLight 接线
  * 顺带修掉新手引导里"进入或加载一个世界后"的旧文案
读取保留 CRLF（newline=""），只做精确字符串/行级替换。
"""
import sys

P = r"D:\DEV\bbs_clean\src\client\resources\assets\bbs\editor\editor_ui.html"
_raw = open(P, encoding="utf-8", newline="").read()
CRLF = "\r\n" in _raw
src = _raw.replace("\r\n", "\n")   # 统一按 LF 处理多行锚点
lines = src.split("\n")
log = []

def must(cond, msg):
    if not cond:
        print("!! FAIL:", msg)
        sys.exit(1)

# ---------------- 1) 删除 #btnLight 按钮（连同其前面的分隔 span） ----------------
i = next((k for k, l in enumerate(lines) if 'id="btnLight"' in l), -1)
must(i >= 0, "btnLight not found")
if i - 1 >= 0 and lines[i - 1].strip().startswith('<span style="width:1px;height:18px'):
    del lines[i - 1]
    i -= 1
del lines[i]
log.append("removed #btnLight (+ separator)")

# ---------------- 2) 删除 #lightPop 浮动弹层 ----------------
i = next((k for k, l in enumerate(lines) if 'id="lightPop"' in l), -1)
must(i >= 0, "lightPop not found")
j = i
while j < len(lines) and 'id="lpReset"' not in lines[j]:
    j += 1
j += 1
while j < len(lines) and lines[j].strip() != "</div>":
    j += 1
del lines[i:j + 1]
log.append("removed #lightPop block")

# ---------------- 3) 在时间轴工具栏后插入内嵌 #lightBar ----------------
lightbar = '''        <div class="light-bar" id="lightBar">
          <span class="lb-tag"><img class="ico" src="svg/gip-sun.svg"> 光照<span id="lpSceneName" class="lp-scene"></span></span>
          <span class="lb-ctl"><label>时间 <span id="lpTimeV" class="lp-val">12:00</span></label><input id="lpTime" type="range" min="0" max="2400" value="1200"></span>
          <span class="lb-ctl"><label>太阳 <span id="lpSunV" class="lp-val">1.00</span></label><input id="lpSun" type="range" min="0" max="200" value="100"></span>
          <span class="lb-ctl"><label>环境 <span id="lpAmbV" class="lp-val">1.00</span></label><input id="lpAmb" type="range" min="0" max="200" value="100"></span>
          <span class="lb-ctl"><label>雾 <span id="lpFogV" class="lp-val">0.020</span></label><input id="lpFog" type="range" min="0" max="200" value="20"></span>
          <span class="lp-chk"><input id="lpFogOn" type="checkbox" checked><label>雾</label></span>
          <span class="lp-chk"><input id="lpShadow" type="checkbox" checked><label>阴影</label></span>
          <span class="lp-chk"><input id="lpVign" type="checkbox" checked><label>暗角</label></span>
          <span class="lp-chk"><input id="lpTone" type="checkbox" checked><label>调色</label></span>
          <span class="lp-chk"><input id="lpBloom" type="checkbox"><label>泛光</label></span>
          <span class="lb-ctl"><label>光影包</label><select id="lpPack"><option value="vanilla">原版 Vanilla</option></select></span>
          <span class="lp-key"><input id="lpKey" type="checkbox"><label>改动落到播放头关键帧</label></span>
          <button id="lpReset" class="lp-reset" type="button">重置</button>
        </div>
'''
i = next((k for k, l in enumerate(lines) if 'class="timeline-tabs"' in l), -1)
must(i >= 0, "timeline-tabs not found")
lines.insert(i, lightbar.rstrip("\n"))
log.append("inserted #lightBar into timeline")

src = "\n".join(lines)

# ---------------- 4) CSS：替换 .light-pop 块 ----------------
css_new = '''/* 时间轴内嵌光照条 + 光照关键帧轨（场景绑定，随播放头打关键帧） */
.light-bar{display:flex;align-items:center;gap:10px;flex-wrap:wrap;padding:5px 8px;border-bottom:1px solid var(--c-border);background:var(--c-bg-sub);font-size:11px;color:var(--c-text-2);}
.light-bar .lb-tag{display:flex;align-items:center;gap:4px;color:var(--c-accent);font-weight:600;}
.light-bar .lb-ctl{display:flex;align-items:center;gap:5px;}
.light-bar .lb-ctl label{color:var(--c-text-3);white-space:nowrap;}
.light-bar input[type=range]{width:88px;accent-color:var(--c-accent);}
.light-bar select{background:var(--c-bg-2);color:var(--c-text);border:1px solid var(--c-border);border-radius:3px;padding:1px 3px;}
.light-bar .lp-val{color:var(--c-accent-d);font-variant-numeric:tabular-nums;min-width:34px;}
.light-bar .lp-chk{display:flex;align-items:center;gap:3px;color:var(--c-text-3);}
.light-bar .lp-key{display:flex;align-items:center;gap:4px;color:var(--c-accent);}
.light-bar .lp-scene{color:var(--c-text-3);margin-left:4px;font-weight:400;}
.light-bar .lp-reset{background:var(--c-bg-2);color:var(--c-text);border:1px solid var(--c-border);border-radius:3px;padding:2px 8px;cursor:pointer;font-size:11px;}
.light-bar .lp-reset:hover{border-color:var(--c-accent);}
/* 光照关键帧标记与轨道 */
.track-row.kind-light{height:30px;}
.track-row.kind-light .light-empty{color:var(--c-text-3);font-size:11px;padding-left:6px;}
.light-key{position:absolute;top:4px;width:14px;height:20px;margin-left:-7px;border-radius:3px;background:var(--c-accent);cursor:grab;box-shadow:0 0 0 1px rgba(0,0,0,.35);display:flex;align-items:center;justify-content:center;font-size:9px;color:#fff;user-select:none;}
.light-key.sel{background:var(--c-accent-d);}
.light-key.drag{cursor:grabbing;opacity:.75;}
'''
i = src.find("/* 网页渲染：光影 / 太阳 / 插件选项")
must(i >= 0, "light-pop css comment not found")
j = src.find(".light-pop .lp-reset:hover{", i)
must(j >= 0, "light-pop css end not found")
j = src.find("\n", j) + 1
src = src[:i] + css_new + src[j:]
log.append("replaced .light-pop CSS with .light-bar + .light-key")

# ---------------- 5) JS：光照轨渲染 + 交互（插到 renderTimeline 之前） ----------------
js_helpers = '''/* ===== 光照轨（时间轴内嵌）：关键帧标记 + 拖动/右键删/空白处点加 ===== */
function lightReqFor(tick){
  var e = GLR.env;
  return { time:e.time, sun:e.sun, amb:e.amb, fog:(e.fogOn?e.fog:0), fogOn:!!e.fogOn,
           shadow:!!e.shadow, vign:!!e.vign, tone:!!e.tone, bloom:!!e.bloom, pack:e.pack||'vanilla',
           key:true, tick:tick };
}
function addLightKeyAtCursor(){ var s = window.bbsState || {}; send('setSceneLight', lightReqFor(s.cursor||0)); }
function startLightKeyDrag(e, fromTick, el, pxPerTick){
  var rect = el.parentNode.getBoundingClientRect();
  el.classList.add('drag');
  function mv(ev){ var x = ev.clientX - rect.left - 120; var t = Math.max(0, Math.round(x / pxPerTick)); el.style.left = (120 + t*pxPerTick) + 'px'; el.dataset.to = t; }
  function up(){
    document.removeEventListener('mousemove', mv); document.removeEventListener('mouseup', up);
    el.classList.remove('drag');
    var to = parseInt(el.dataset.to, 10);
    if(!isNaN(to) && to !== fromTick){ send('lightKeyMove', { from: fromTick, to: to }); }
  }
  document.addEventListener('mousemove', mv); document.addEventListener('mouseup', up);
  e.preventDefault();
}
function appendLightTrack(s, pxPerTick){
  var tracksEl = document.getElementById('tracks');
  if(!tracksEl) return;
  var row = document.createElement('div'); row.className = 'track-row kind-light'; row.dataset.kind = 'light';
  row.style.setProperty('--track-accent', 'var(--c-accent)');
  var flags = document.createElement('span'); flags.className = 'track-flags';
  var add = document.createElement('button'); add.type = 'button'; add.className = 'track-flag'; add.title = '在播放头添加光照关键帧'; add.textContent = '＋';
  add.onclick = function(e){ e.stopPropagation(); addLightKeyAtCursor(); };
  flags.appendChild(add); row.appendChild(flags);
  var lab = document.createElement('span'); lab.className = 'track-label'; lab.textContent = '光照';
  row.appendChild(lab);
  var keys = (window.bbsLight && window.bbsLight.keys) || [];
  if(!keys.length){
    var ph = document.createElement('span'); ph.className = 'light-empty';
    ph.textContent = '默认光照 · 点空白处或“＋”打关键帧；双击关键帧改值，拖动移动，右键删除';
    row.appendChild(ph);
  } else {
    keys.forEach(function(k){
      var m = document.createElement('div'); m.className = 'light-key' + (window._selLightTick === k.tick ? ' sel' : '');
      m.style.left = (120 + k.tick * pxPerTick) + 'px';
      m.title = '光照关键帧 @' + k.tick + '（拖动移动 · 右键删除）';
      m.textContent = '☀';
      m.onmousedown = function(e){ if(e.button !== 0) return; e.stopPropagation(); startLightKeyDrag(e, k.tick, m, pxPerTick); };
      m.onclick = function(e){ e.stopPropagation(); window._selLightTick = k.tick; send('setCursor', { tick: k.tick }); renderTimeline(window.bbsState); };
      m.ondblclick = function(e){ e.stopPropagation(); window._selLightTick = k.tick; var cb = document.getElementById('lpKey'); if(cb) cb.checked = true; send('setCursor', { tick: k.tick }); renderTimeline(window.bbsState); };
      m.oncontextmenu = function(e){ e.preventDefault(); e.stopPropagation(); send('lightKeyDelete', { tick: k.tick }); };
      row.appendChild(m);
    });
  }
  row.addEventListener('mousedown', function(e){
    var t = e.target;
    if(t !== row && !(t.classList && t.classList.contains('light-empty'))) return;
    var rect = row.getBoundingClientRect();
    var tick = Math.max(0, Math.round((e.clientX - rect.left - 120) / pxPerTick));
    send('setSceneLight', lightReqFor(tick));
  });
  tracksEl.appendChild(row);
}

'''
anchor = "/* 时间轴主渲染："
i = src.find(anchor)
must(i >= 0, "renderTimeline comment anchor not found")
src = src[:i] + js_helpers + src[i:]
log.append("inserted appendLightTrack() + helpers")

# 6) renderTimeline 内追加光照轨（播放头之前）
a = "  /* playhead */\n  var playhead = document.getElementById('playhead');"
must(a in src, "playhead anchor not found")
src = src.replace(a, "  appendLightTrack(s, pxPerTick);\n" + a, 1)
log.append("renderTimeline calls appendLightTrack")

# 7) bbsGlSetSceneLight：镜像 window.bbsLight + 重绘时间轴
a = "    if(GLR.sceneLight) Object.assign(GLR.env, GLR.sceneLight);\n    if(GLR._syncLightControls) GLR._syncLightControls();\n  };"
must(a in src, "bbsGlSetSceneLight tail not found")
src = src.replace(a,
  "    if(GLR.sceneLight) Object.assign(GLR.env, GLR.sceneLight);\n"
  "    if(GLR._syncLightControls) GLR._syncLightControls();\n"
  "    window.bbsLight = data;\n"
  "    try{ renderTimeline(window.bbsState); }catch(e){}\n  };", 1)
log.append("bbsGlSetSceneLight mirrors window.bbsLight + repaints")

# 8) pushLight：镜像到时间轴标记
a = "        if(exi>=0) GLR.lightKeys[exi]=snap; else GLR.lightKeys.push(snap);\n        GLR.lightKeys.sort(function(a,b){return a.tick-b.tick;});\n      }\n      send('setSceneLight', req);"
must(a in src, "pushLight key block not found")
src = src.replace(a,
  "        if(exi>=0) GLR.lightKeys[exi]=snap; else GLR.lightKeys.push(snap);\n"
  "        GLR.lightKeys.sort(function(a,b){return a.tick-b.tick;});\n"
  "        /* 同步时间轴光照轨标记 */\n"
  "        if(!window.bbsLight) window.bbsLight = { light:null, keys:[], packs:[], sceneName:'' };\n"
  "        if(!window.bbsLight.keys) window.bbsLight.keys = [];\n"
  "        var lk=window.bbsLight.keys, fi=-1;\n"
  "        for(var j=0;j<lk.length;j++){ if(lk[j].tick===tk){ fi=j; break; } }\n"
  "        if(fi>=0) lk[fi]=snap; else lk.push(snap);\n"
  "        lk.sort(function(a,b){return a.tick-b.tick;});\n"
  "        try{ renderTimeline(window.bbsState); }catch(e){}\n"
  "      }\n      send('setSceneLight', req);", 1)
log.append("pushLight mirrors timeline markers")

# 9) bindLightPop：改挂 #lightBar，去掉 btnLight 接线
a = "    var lp=val('lightPop'); if(lp) lp.addEventListener('input', function(){ GLR._lightEditing = Date.now()+400; });\n    var lb=val('btnLight'); if(lb) lb.onclick=function(){ if(lp) lp.style.display = (lp.style.display==='none' ? 'block' : 'none'); };"
must(a in src, "bindLightPop lightPop/btnLight wiring not found")
src = src.replace(a,
  "    var lb=val('lightBar'); if(lb) lb.addEventListener('input', function(){ GLR._lightEditing = Date.now()+400; });", 1)
log.append("bindLightPop wired to #lightBar")

# 10) 新手引导文案：去掉"进入或加载一个世界后"
old_tour = "这里显示 Minecraft 的 3D 画面。进入或加载一个世界后预览会自动出现；顶栏工具条可播放 / 截图 / 切换剪切蒙版。"
new_tour = "这里显示实时预览的 3D 画面。顶栏工具条可播放 / 截图 / 切换剪切蒙版；光照在下方时间轴的「光照」轨与光照条里编辑（可打关键帧）。"
must(old_tour in src, "tour text not found")
src = src.replace(old_tour, new_tour, 1)
log.append("fixed tour text")

# ---------------- 11) 预览占位遮挡修复：占位符跟随 WebGL 实际内容 ----------------
# applyScene 有内容时隐占位；但 100ms setInterval 曾按"有无角色"判定，会把占位符重新盖在
# 已渲染的世界/方块上 —— 这里改为统一读 window._glHasContent（由 applyScene/推送世界时写入）。
old = ("    var any=GLR.models.length||GLR.blocks.length||GLR.world.length;\n"
       "    cv.style.display=any?'block':'none';\n"
       "    var ph=document.getElementById('vpPh'); if(ph&&any) ph.style.display='none';")
must(old in src, "applyScene ph block not found")
src = src.replace(old,
  "    var any=GLR.models.length||GLR.blocks.length||GLR.world.length;\n"
  "    window._glHasContent = !!any;\n"
  "    cv.style.display=any?'block':'none';\n"
  "    var ph=document.getElementById('vpPh'); if(ph) ph.style.display = any ? 'none' : 'flex';", 1)
log.append("applyScene sets window._glHasContent")

old = "  window.bbsGlSetWorld=function(world){ GLR.world=setList(world||[]); };"
must(old in src, "bbsGlSetWorld not found")
src = src.replace(old,
  "  window.bbsGlSetWorld=function(world){ GLR.world=setList(world||[]);\n"
  "    window._glHasContent = !!(GLR.models.length||GLR.blocks.length||GLR.world.length);\n"
  "    var ph=document.getElementById('vpPh'); if(ph) ph.style.display = window._glHasContent ? 'none' : 'flex'; };", 1)
log.append("bbsGlSetWorld sets window._glHasContent")

old = "  var hasContent = !!(s.characters && s.characters.length);"
must(old in src, "setInterval hasContent not found")
src = src.replace(old, "  var hasContent = !!window._glHasContent;", 1)
log.append("setInterval uses window._glHasContent (no more cover-over-render)")

# ---------------- 12) 占位文案去"世界"味 ----------------
src = src.replace('data-i18n="preview.empty">预览待机<', 'data-i18n="preview.empty">暂无预览内容<', 1)
src = src.replace('"preview.empty": "预览待机",', '"preview.empty": "暂无预览内容",', 1)
src = src.replace('"preview.empty": "Preview idle",', '"preview.empty": "No preview",', 1)
log.append("neutralised preview.empty wording")

open(P, "w", encoding="utf-8", newline=("\r\n" if CRLF else "")).write(src)
print("\n".join(" - " + x for x in log))
print("done; CRLF=%s bytes=%d" % (CRLF, len(src)))
