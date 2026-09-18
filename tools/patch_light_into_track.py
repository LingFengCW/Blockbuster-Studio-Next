# -*- coding: utf-8 -*-
"""
泠瀑 patch 2：把光照控件搬进时间轴的轨道列表里（不是时间轴之外的条），并修掉"页面点不动"。
  1) 删除 .timeline-wrap 里那条 #lightBar（此前放在 tabs 上方 = "时间轴之外/上面"）
  2) appendLightTrack 改为在 #tracks 内渲染两条轨：控件轨(kind-light-ctl) + 关键帧标记轨(kind-light)
     控件轨动态创建 -> 每次渲染重新接线(wireLightControls)，不再依赖 IIFE 里的 bindLightPop
  3) 删除 IIFE 里的 bindLightPop 定义与调用
  4) .coach-mask 加 pointer-events:none（透明全屏层曾吞掉所有点击 -> "页面根本动不了"）
  5) 关闭新手引导自动启动（清缓存后每次都弹）
保留 CRLF。
"""
import sys
P = r"D:\DEV\bbs_clean\src\client\resources\assets\bbs\editor\editor_ui.html"
raw = open(P, encoding="utf-8", newline="").read()
CRLF = "\r\n" in raw
ls = raw.replace("\r\n", "\n").split("\n")
log = []

def find(pred, start=0):
    for i in range(start, len(ls)):
        if pred(ls[i]):
            return i
    return -1

def block_end(i):
    depth = 0; started = False
    for j in range(i, len(ls)):
        depth += ls[j].count("{") - ls[j].count("}")
        if "{" in ls[j]: started = True
        if started and depth == 0:
            return j
    return -1

def must(cond, m):
    if not cond:
        print("!! FAIL:", m); sys.exit(1)

# 1) 删除 #lightBar 静态块
i = find(lambda l: 'class="light-bar"' in l); must(i >= 0, "lightBar not found")
j = find(lambda l: l.strip() == "</div>", i); must(j >= 0, "lightBar close not found")
del ls[i:j + 1]; log.append("removed #lightBar static block")

# 2) CSS 块替换
css = '''/* 时间轴内嵌光照：控件轨 + 关键帧轨（场景绑定，随播放头打关键帧） */
.track-row.kind-light-ctl{display:flex;align-items:center;gap:10px;flex-wrap:wrap;height:auto;min-height:30px;padding:4px 10px;background:var(--c-bg-sub);border:1px solid transparent;}
.track-row.kind-light-ctl .track-label{width:110px;}
.track-row.kind-light-ctl .lb-ctl{display:flex;align-items:center;gap:5px;}
.track-row.kind-light-ctl .lb-ctl label{color:var(--c-text-3);white-space:nowrap;}
.track-row.kind-light-ctl input[type=range]{width:84px;accent-color:var(--c-accent);}
.track-row.kind-light-ctl select{background:var(--c-bg-2);color:var(--c-text);border:1px solid var(--c-border);border-radius:3px;padding:1px 3px;}
.track-row.kind-light-ctl .lp-val{color:var(--c-accent-d);font-variant-numeric:tabular-nums;min-width:34px;}
.track-row.kind-light-ctl .lp-chk{display:flex;align-items:center;gap:3px;color:var(--c-text-3);}
.track-row.kind-light-ctl .lp-key{display:flex;align-items:center;gap:4px;color:var(--c-accent);}
.track-row.kind-light-ctl .lp-scene{color:var(--c-text-3);margin-left:4px;}
.track-row.kind-light-ctl .lp-reset{background:var(--c-bg-2);color:var(--c-text);border:1px solid var(--c-border);border-radius:3px;padding:2px 8px;cursor:pointer;font-size:11px;}
.track-row.kind-light-ctl .lp-reset:hover{border-color:var(--c-accent);}
.track-row.kind-light{height:30px;}
.track-row.kind-light .light-empty{color:var(--c-text-3);font-size:11px;padding-left:6px;}
.light-key{position:absolute;top:4px;width:14px;height:20px;margin-left:-7px;border-radius:3px;background:var(--c-accent);cursor:grab;box-shadow:0 0 0 1px rgba(0,0,0,.35);display:flex;align-items:center;justify-content:center;font-size:9px;color:#fff;user-select:none;}
.light-key.sel{background:var(--c-accent-d);}
.light-key.drag{cursor:grabbing;opacity:.75;}'''
i = find(lambda l: l.startswith("/* 时间轴内嵌光照条")); must(i >= 0, "css start not found")
j = find(lambda l: ".light-key.drag{" in l); must(j >= 0, "css end not found")
ls[i:j + 1] = css.split("\n"); log.append("replaced light CSS block")

# 3) appendLightTrack 重写
new_js = r'''function lightFmt(t){ var h=Math.floor(t*24), m=Math.floor((t*24-h)*60); return (h<10?'0':'')+h+':'+(m<10?'0':'')+m; }
function syncLightControls(){
  function val(id){ return document.getElementById(id); }
  var e=GLR.env, t;
  t=val('lpTime'); if(t) t.value=Math.round(e.time*2400); var tv=val('lpTimeV'); if(tv) tv.textContent=lightFmt(e.time);
  t=val('lpSun'); if(t) t.value=Math.round(e.sun*100); var suv=val('lpSunV'); if(suv) suv.textContent=e.sun.toFixed(2);
  t=val('lpAmb'); if(t) t.value=Math.round(e.amb*100); var amv=val('lpAmbV'); if(amv) amv.textContent=e.amb.toFixed(2);
  t=val('lpFog'); if(t) t.value=Math.round(e.fog*1000); var fgv=val('lpFogV'); if(fgv) fgv.textContent=e.fog.toFixed(3);
  t=val('lpFogOn'); if(t) t.checked=!!e.fogOn;
  t=val('lpShadow'); if(t) t.checked=!!e.shadow;
  t=val('lpVign'); if(t) t.checked=!!e.vign;
  t=val('lpTone'); if(t) t.checked=!!e.tone;
  t=val('lpBloom'); if(t) t.checked=!!e.bloom;
  t=val('lpPack'); if(t && e.pack) t.value=e.pack;
}
function lightEnvSnap(){
  var e=GLR.env;
  return { time:e.time, sun:e.sun, amb:e.amb, fog:(e.fogOn?e.fog:0), fogOn:!!e.fogOn, shadow:!!e.shadow, vign:!!e.vign, tone:!!e.tone, bloom:!!e.bloom, pack:e.pack||'vanilla' };
}
function mirrorLightKey(tick, snap){
  if(!window.bbsLight) window.bbsLight = { light:null, keys:[], packs:[], sceneName:'' };
  if(!window.bbsLight.keys) window.bbsLight.keys = [];
  var arr=window.bbsLight.keys, fi=-1;
  for(var i=0;i<arr.length;i++){ if(arr[i].tick===tick){ fi=i; break; } }
  if(fi>=0) arr[fi]=snap; else arr.push(snap);
  arr.sort(function(a,b){return a.tick-b.tick;});
  window._selLightTick = tick;
}
function pushLightFromControls(){
  var key = document.getElementById('lpKey') && document.getElementById('lpKey').checked;
  var req = lightEnvSnap();
  if(key){
    var s=window.bbsState||{}; var tk=(s.cursor||0); req.key=true; req.tick=tk;
    var snap={ tick:tk, light:lightEnvSnap() };
    if(!GLR.lightKeys) GLR.lightKeys=[];
    var exi=-1; for(var i=0;i<GLR.lightKeys.length;i++){ if(GLR.lightKeys[i].tick===tk){ exi=i; break; } }
    if(exi>=0) GLR.lightKeys[exi]=snap; else GLR.lightKeys.push(snap);
    GLR.lightKeys.sort(function(a,b){return a.tick-b.tick;});
    mirrorLightKey(tk, snap);
    try{ renderTimeline(window.bbsState); }catch(e){}
  }
  send('setSceneLight', req);
}
function lightReqFor(tick){ var req = lightEnvSnap(); req.key = true; req.tick = tick; return req; }
function addLightKeyAtCursor(){
  var s = window.bbsState || {}; var tk = s.cursor || 0;
  mirrorLightKey(tk, { tick:tk, light:lightEnvSnap() });
  try{ renderTimeline(window.bbsState); }catch(e){}
  send('setSceneLight', lightReqFor(tk));
}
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
function wireLightControls(){
  var row = document.getElementById('lightCtlRow'); if(!row) return;
  function val(id){ return document.getElementById(id); }
  if(!GLR._lightEditing) GLR._lightEditing = 0;
  row.addEventListener('input', function(){ GLR._lightEditing = Date.now()+400; });
  var t=val('lpTime'); if(t) t.oninput=function(){ GLR.env.time=(+t.value)/2400; var v=val('lpTimeV'); if(v) v.textContent=lightFmt(GLR.env.time); pushLightFromControls(); };
  var su=val('lpSun'); if(su) su.oninput=function(){ GLR.env.sun=(+su.value)/100; var v=val('lpSunV'); if(v) v.textContent=GLR.env.sun.toFixed(2); pushLightFromControls(); };
  var am=val('lpAmb'); if(am) am.oninput=function(){ GLR.env.amb=(+am.value)/100; var v=val('lpAmbV'); if(v) v.textContent=GLR.env.amb.toFixed(2); pushLightFromControls(); };
  var fg=val('lpFog'); if(fg) fg.oninput=function(){ GLR.env.fog=(+fg.value)/1000; var v=val('lpFogV'); if(v) v.textContent=GLR.env.fog.toFixed(3); pushLightFromControls(); };
  var fo=val('lpFogOn'); if(fo) fo.onchange=function(){ GLR.env.fogOn=fo.checked; if(!fo.checked) GLR.env.fog=0; pushLightFromControls(); };
  var sh=val('lpShadow'); if(sh) sh.onchange=function(){ GLR.env.shadow=sh.checked; pushLightFromControls(); };
  var vg=val('lpVign'); if(vg) vg.onchange=function(){ GLR.env.vign=vg.checked; pushLightFromControls(); };
  var tn=val('lpTone'); if(tn) tn.onchange=function(){ GLR.env.tone=tn.checked; pushLightFromControls(); };
  var bl=val('lpBloom'); if(bl) bl.onchange=function(){ GLR.env.bloom=bl.checked; pushLightFromControls(); };
  var pk=val('lpPack'); if(pk) pk.onchange=function(){ GLR.env.pack=pk.value; pushLightFromControls(); };
  var rst=val('lpReset'); if(rst) rst.onclick=function(){ var d=GLR.sceneLight||{time:0.5,sun:1.0,amb:1.0,fog:0.02,fogOn:true,shadow:true,vign:true,tone:true,bloom:false,pack:'vanilla'}; Object.assign(GLR.env,d); syncLightControls(); pushLightFromControls(); };
  GLR._syncLightControls = syncLightControls;
  syncLightControls();
}
function appendLightTrack(s, pxPerTick){
  var tracksEl = document.getElementById('tracks');
  if(!tracksEl) return;
  /* 控件轨：光照控件就是时间轴里的一条轨（不在时间轴之外） */
  var ctl = document.createElement('div'); ctl.className = 'track-row kind-light-ctl'; ctl.id = 'lightCtlRow';
  ctl.innerHTML =
      '<span class="track-label">光照<span id="lpSceneName" class="lp-scene"></span></span>'
    + '<span class="lb-ctl"><label>时间 <span id="lpTimeV" class="lp-val">12:00</span></label><input id="lpTime" type="range" min="0" max="2400" value="1200"></span>'
    + '<span class="lb-ctl"><label>太阳 <span id="lpSunV" class="lp-val">1.00</span></label><input id="lpSun" type="range" min="0" max="200" value="100"></span>'
    + '<span class="lb-ctl"><label>环境 <span id="lpAmbV" class="lp-val">1.00</span></label><input id="lpAmb" type="range" min="0" max="200" value="100"></span>'
    + '<span class="lb-ctl"><label>雾 <span id="lpFogV" class="lp-val">0.020</span></label><input id="lpFog" type="range" min="0" max="200" value="20"></span>'
    + '<span class="lp-chk"><input id="lpFogOn" type="checkbox" checked><label>雾</label></span>'
    + '<span class="lp-chk"><input id="lpShadow" type="checkbox" checked><label>阴影</label></span>'
    + '<span class="lp-chk"><input id="lpVign" type="checkbox" checked><label>暗角</label></span>'
    + '<span class="lp-chk"><input id="lpTone" type="checkbox" checked><label>调色</label></span>'
    + '<span class="lp-chk"><input id="lpBloom" type="checkbox"><label>泛光</label></span>'
    + '<span class="lb-ctl"><label>光影包</label><select id="lpPack"><option value="vanilla">原版 Vanilla</option></select></span>'
    + '<span class="lp-key"><input id="lpKey" type="checkbox"><label>改动落到播放头关键帧</label></span>'
    + '<button id="lpReset" class="lp-reset" type="button">重置</button>';
  if(window.bbsLight){
    var sn = ctl.querySelector('#lpSceneName');
    if(sn && window.bbsLight.sceneName) sn.textContent = ' · ' + window.bbsLight.sceneName;
    var sel = ctl.querySelector('#lpPack');
    if(sel && window.bbsLight.packs && window.bbsLight.packs.length){
      sel.innerHTML = '';
      window.bbsLight.packs.forEach(function(p){ var o=document.createElement('option'); o.value=p.id; o.textContent=p.name; sel.appendChild(o); });
      if(window.bbsLight.activePack) sel.value = window.bbsLight.activePack;
    }
  }
  tracksEl.appendChild(ctl);
  /* 关键帧标记轨 */
  var row = document.createElement('div'); row.className = 'track-row kind-light'; row.dataset.kind = 'light';
  row.style.setProperty('--track-accent', 'var(--c-accent)');
  var flags = document.createElement('span'); flags.className = 'track-flags';
  var add = document.createElement('button'); add.type = 'button'; add.className = 'track-flag'; add.title = '在播放头添加光照关键帧'; add.textContent = '＋';
  add.onclick = function(e){ e.stopPropagation(); addLightKeyAtCursor(); };
  flags.appendChild(add); row.appendChild(flags);
  var lab = document.createElement('span'); lab.className = 'track-label'; lab.textContent = '光照关键帧';
  row.appendChild(lab);
  var keys = (window.bbsLight && window.bbsLight.keys) || [];
  if(!keys.length){
    var ph = document.createElement('span'); ph.className = 'light-empty';
    ph.textContent = '点空白处或“＋”打关键帧；双击关键帧改值，拖动移动，右键删除';
    row.appendChild(ph);
  } else {
    keys.forEach(function(k){
      var m = document.createElement('div'); m.className = 'light-key' + (window._selLightTick === k.tick ? ' sel' : '');
      m.style.left = (120 + k.tick * pxPerTick) + 'px';
      m.title = '光照关键帧 @' + k.tick + '（拖动移动 · 单击跳帧 · 双击改值 · 右键删除）';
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
    mirrorLightKey(tick, { tick:tick, light:lightEnvSnap() });
    try{ renderTimeline(window.bbsState); }catch(err){}
    send('setSceneLight', lightReqFor(tick));
  });
  tracksEl.appendChild(row);
  wireLightControls();
}'''
i = find(lambda l: l.startswith("function appendLightTrack")); must(i >= 0, "appendLightTrack not found")
j = block_end(i); must(j > i, "appendLightTrack end not found")
note = find(lambda l: l.lstrip().startswith("/* ===== 光照轨"), 0)
start = note if (0 <= note < i) else i
ls[start:j + 1] = new_js.split("\n")
log.append("rewrote light track helpers (lines %d..%d)" % (start + 1, j + 1))

# 4) 删除 IIFE 里的 bindLightPop 定义
i = find(lambda l: l.lstrip().startswith("function bindLightPop(")); must(i >= 0, "bindLightPop not found")
j = block_end(i); must(j > i, "bindLightPop end not found")
del ls[i:j + 1]; log.append("removed bindLightPop def")

# 5) 删除 bindLightPop(); 调用
i = find(lambda l: l.strip() == "bindLightPop();"); must(i >= 0, "bindLightPop call not found")
del ls[i]; log.append("removed bindLightPop() call")

# 6) coach-mask: pointer-events:none（否则透明全屏层吞点击 = 页面点不动）
i = find(lambda l: l.startswith(".coach-mask{")); must(i >= 0, "coach-mask not found")
ls[i] = ".coach-mask{position:fixed;inset:0;z-index:9800;background:transparent;pointer-events:none;display:none;}"
log.append("coach-mask pointer-events:none")

# 7) 关闭新手引导自动启动
i = find(lambda l: "bbs_tour_seen" in l and "setTimeout(startTour" in l); must(i >= 0, "tour autostart not found")
ls[i] = "  /* 新手引导不再自动弹出（可从 帮助 → 新手引导 手动开启） */"
log.append("disabled auto tour")

out = "\n".join(ls)
open(P, "w", encoding="utf-8", newline=("\r\n" if CRLF else "")).write(out)
print("\n".join(" - " + x for x in log))
print("done; CRLF=%s bytes=%d" % (CRLF, len(out)))
