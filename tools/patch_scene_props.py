# -*- coding: utf-8 -*-
"""
泠瀑 patch 3：把"光照"重构为时间轴最上面的「场景属性」轨（可多条，键帧带缓动曲线）。
  1) renderTimeline：把属性轨渲染移到 #tracks 清空之后（= 最上面）
  2) 用全局块替换旧的 light 帮助函数/appendLightTrack：
     - 数据 window.bbsLight.tracks=[{name,keys:[{tick,easing,light}]}]
     - trackLightAt / easeVal / lerpLightObj 缓动插值
     - appendScenePropsTracks：每条轨一行 + 选中键帧时其下渲染属性编辑行（非常驻条）
     - 点空白=打键帧；拖=移动；单击=选中+跳帧；双击=选中改值；右键=删除；缓动下拉
     - pushPropsFromControls：写回选中键帧 + mirrorPropKey 本地镜像 + send
  3) CSS：.kind-props / .prop-key / .props-edit
  4) IIFE：applyLightAtCursor 委托给全局 applyScenePropsLight；bbsGlSetSceneLight 重写
  5) 时间轴工具栏加「＋属性轨」按钮 -> send('addPropTrack')
  6) 恢复新手引导自动启动（此前被关闭）
保留 CRLF。
"""
import sys
P = r"D:\DEV\bbs_clean\src\client\resources\assets\bbs\editor\editor_ui.html"
raw = open(P, encoding="utf-8", newline="").read()
CRLF = "\r\n" in raw
s = raw.replace("\r\n", "\n")
log = []

def must(c, m):
    if not c:
        print("!! FAIL:", m); sys.exit(1)

def find(sub, start=0):
    i = s.find(sub, start)
    must(i >= 0, "anchor not found: " + sub[:60])
    return i

def block_end(i):
    depth = 0; started = False
    while i < len(s):
        ch = s[i]
        if ch == "{":
            depth += 1; started = True
        elif ch == "}":
            depth -= 1
            if started and depth == 0:
                return i
        i += 1
    return -1

# ---------- 1) 属性轨渲染移到最上面 ----------
old_call = "  appendLightTrack(s, pxPerTick);\n"
must(old_call in s, "appendLightTrack call not found")
s = s.replace(old_call, "", 1)
anchor_clear = "  tracksEl.innerHTML = '';\n"
i = find(anchor_clear)
s = s[:i + len(anchor_clear)] + "  appendScenePropsTracks(s, pxPerTick); /* 泠沨：场景属性轨固定在最上面 */\n" + s[i + len(anchor_clear):]
log.append("props track rendered at TOP of #tracks")

# ---------- 2) 替换全局 light 帮助块 ----------
new_block = r'''/* ===== 场景属性轨（时间轴最上面；可多条；键帧带缓动曲线） =====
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
           vign:f<0.5?a.vign:b.vign, tone:f<0.5?a.tone:b.tone, bloom:f<0.5?a.bloom:b.bloom, pack:f<0.5?a.pack:b.pack };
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
  return { time:e.time, sun:e.sun, amb:e.amb, fog:e.fog, fogOn:!!e.fogOn, shadow:!!e.shadow, vign:!!e.vign, tone:!!e.tone, bloom:!!e.bloom, pack:e.pack||'vanilla' };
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
  GLR.env.shadow=L.shadow; GLR.env.vign=L.vign; GLR.env.tone=L.tone; GLR.env.bloom=L.bloom;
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
  t=val('ppVign'); if(t) t.checked=!!e.vign;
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
  var vg=val('ppVign'); if(vg) vg.onchange=function(){ GLR.env.vign=vg.checked; pushPropsFromControls(); };
  var tn=val('ppTone'); if(tn) tn.onchange=function(){ GLR.env.tone=tn.checked; pushPropsFromControls(); };
  var bl=val('ppBloom'); if(bl) bl.onchange=function(){ GLR.env.bloom=bl.checked; pushPropsFromControls(); };
  var pk=val('ppPack'); if(pk) pk.onchange=function(){ GLR.env.pack=pk.value; pushPropsFromControls(); };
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
   + '<span class="lp-chk"><input id="ppVign" type="checkbox" checked><label>暗角</label></span>'
   + '<span class="lp-chk"><input id="ppTone" type="checkbox" checked><label>调色</label></span>'
   + '<span class="lp-chk"><input id="ppBloom" type="checkbox"><label>泛光</label></span>'
   + '<span class="pe-ctl"><label>光影包</label><select id="ppPack"><option value="vanilla">原版 Vanilla</option></select></span>'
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
  function mv(ev){ var x = ev.clientX - rect.left - 120; var t = Math.max(0, Math.round(x / pxPerTick)); el.style.left = (120 + t*pxPerTick) + 'px'; el.dataset.to = t; }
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
          m.style.left = (120 + k.tick*pxPerTick) + 'px';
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
        var tick = Math.max(0, Math.round((e.clientX - rect.left - 120) / pxPerTick));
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
}'''
i = find("function lightFmt(t){")
j = block_end(find("function appendLightTrack("))
s = s[:i] + new_block + s[j+1:]
log.append("replaced light helpers with scene-properties track block")

# ---------- 3) CSS ----------
css = '''/* 场景属性轨（时间轴最上面）+ 键帧标记 + 键帧属性编辑行（仅选中时出现） */
.track-row.kind-props{height:30px;}
.track-row.kind-props .prop-empty{color:var(--c-text-3);font-size:11px;padding-left:6px;}
.prop-key{position:absolute;top:4px;min-width:30px;height:20px;margin-left:-15px;padding:0 5px;border-radius:3px;background:var(--c-accent);cursor:grab;box-shadow:0 0 0 1px rgba(0,0,0,.35);display:flex;align-items:center;justify-content:center;font-size:9px;color:#fff;user-select:none;white-space:nowrap;}
.prop-key.sel{background:var(--c-accent-d);box-shadow:0 0 0 2px var(--c-accent-d);}
.prop-key.drag{cursor:grabbing;opacity:.75;}
.track-row.props-edit{display:flex;align-items:center;gap:10px;flex-wrap:wrap;height:auto;min-height:30px;padding:4px 10px;background:var(--c-bg-sub);border:1px dashed var(--c-border-2);}
.track-row.props-edit .pe-ctl{display:flex;align-items:center;gap:5px;}
.track-row.props-edit .pe-ctl label{color:var(--c-text-3);white-space:nowrap;}
.track-row.props-edit input[type=range]{width:84px;accent-color:var(--c-accent);}
.track-row.props-edit select{background:var(--c-bg-2);color:var(--c-text);border:1px solid var(--c-border);border-radius:3px;padding:1px 3px;}
.track-row.props-edit .lp-val{color:var(--c-accent-d);font-variant-numeric:tabular-nums;min-width:34px;}
.track-row.props-edit .lp-chk{display:flex;align-items:center;gap:3px;color:var(--c-text-3);}
.track-row.props-edit .pe-label{color:var(--c-accent);}
.track-row.props-edit .lp-reset{background:var(--c-bg-2);color:var(--c-text);border:1px solid var(--c-border);border-radius:3px;padding:2px 8px;cursor:pointer;font-size:11px;}
.track-row.props-edit .lp-reset:hover{border-color:var(--c-danger,var(--c-accent));}'''
i = find("/* 时间轴内嵌光照：")
j = find(".light-key.drag{")
j = s.find("\n", j) + 1
s = s[:i] + css + "\n" + s[j:]
log.append("replaced light CSS with .kind-props/.prop-key/.props-edit")

# ---------- 4) IIFE applyLightAtCursor 委托全局 ----------
i = find("  function applyLightAtCursor(){")
j = block_end(i)
s = s[:i] + "  function applyLightAtCursor(){ applyScenePropsLight(); }" + s[j+1:]
log.append("IIFE applyLightAtCursor delegates to applyScenePropsLight")

# ---------- 5) IIFE bbsGlSetSceneLight 重写 ----------
i = find("  window.bbsGlSetSceneLight = function(data){")
j = block_end(i)
newsetter = r'''  window.bbsGlSetSceneLight = function(data){
    if(!data) return;
    window.bbsLight = data;
    if(data.light) GLR.sceneLight = data.light;
    applyScenePropsLight();
    if(GLR._syncLightControls) GLR._syncLightControls();
    try{ renderTimeline(window.bbsState); }catch(e){}
  };'''
s = s[:i] + newsetter + s[j+1:]
log.append("IIFE bbsGlSetSceneLight rewritten (window.bbsLight + tracks)")

# ---------- 6) 工具栏「＋属性轨」按钮 ----------
anchor = '<button id="tlAddMarker"'
i = find(anchor)
line_end = s.find("\n", i)
btn = '\n          <button id="tlAddPropTrack" title="新增一条「场景属性」轨"><img class="ico" src="svg/plus.svg"> 属性轨</button>'
s = s[:line_end] + btn + s[line_end:]
log.append("timeline toolbar: + 属性轨 button")

# ---------- 7) 恢复新手引导自动启动 ----------
old_tour = "  /* 新手引导不再自动弹出（可从 帮助 → 新手引导 手动开启） */"
must(old_tour in s, "tour comment not found")
s = s.replace(old_tour,
  "  /* 首次进入自动跑一次新手引导（localStorage 记忆，仅一次；coachMask 已 pointer-events:none 不再吞点击） */\n"
  "  if(!localStorage.getItem('bbs_tour_seen')){ try{ localStorage.setItem('bbs_tour_seen','1'); }catch(e){} setTimeout(startTour, 800); }", 1)
log.append("tour auto-start restored")

# ---------- 8) 绑定 ＋属性轨 ----------
anchor2 = "document.getElementById('tlZoomFit').onclick"
i = find(anchor2)
s = s[:i] + "document.getElementById('tlAddPropTrack').onclick = function(){ send('addPropTrack'); };\n" + s[i:]
log.append("wired + 属性轨 button")

open(P, "w", encoding="utf-8", newline=("\r\n" if CRLF else "")).write(s)
print("\n".join(" - " + x for x in log))
print("done; CRLF=%s bytes=%d" % (CRLF, len(s)))
