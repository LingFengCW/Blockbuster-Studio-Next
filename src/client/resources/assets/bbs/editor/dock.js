/* 泠瀑·灵活停靠 v1：任意面板 → 左/右侧栏 / 浮窗 / 收起轨，布局持久化 localStorage。
   自包含：只操作自建节点与既存面板根，语句自上而下，不依赖既有闭包。 */
(function () {
  var STORE_BASE = 'http://localhost:8080';
  var LS = 'bbsDockV1';
  function q(s, r) { return (r || document).querySelector(s); }
  function mk(t, c, h) { var e = document.createElement(t); if (c) e.className = c; if (h != null) e.innerHTML = h; return e; }

  var mid = q('.mid'), dockL = q('#dockLeft'), dockR = q('#dockRight'), editor = q('.editor');
  if (!mid || !dockL || !dockR || !editor) return;
  editor.style.position = 'relative';

  var state = {};
  try { state = JSON.parse(localStorage.getItem(LS) || '{}'); } catch (e) { state = {}; }
  var saveT = null;
  function save() { clearTimeout(saveT); saveT = setTimeout(function () { try { localStorage.setItem(LS, JSON.stringify(state)); } catch (e) {} }, 300); }
  function st(p) { if (!state[p.id]) state[p.id] = {}; return state[p.id]; }

  var panels = [];

  function toast(msg) {
    var t = mk('div', 'bbs-dock-toast', msg);
    document.body.appendChild(t);
    setTimeout(function () { t.remove(); }, 2600);
  }

  function chrome(p) {
    /* 面板自带标题栏（建模 .st-head / 动作编辑器 .ae-dock-head）时不再叠一条 p-head，
       否则同一面板顶部会出现两条标题栏 —— 用户看到的"UI 重叠"就是这里。
       改成把四个停靠按钮塞进现有标题栏右侧，标题文字沿用面板自己的。 */
    var own = q('.st-head, .ae-dock-head', p.el);
    var h;
    if (own) {
      h = own;
      h.classList.add('p-head-inline');
      var spacer = mk('span', 'p-title', '');
      spacer.style.flex = '1';
      h.appendChild(spacer);
    } else {
      h = mk('div', 'p-head');
      h.innerHTML = '<span class="p-title">' + p.title + '</span>';
      p.el.insertBefore(h, p.el.firstChild);
    }
    function btn(txt, tip, fn) { var b = mk('button', '', txt); b.title = tip; b.onclick = function (ev) { ev.stopPropagation(); fn(); }; h.appendChild(b); return b; }
    p.bL = btn('⇤', '停靠为左侧栏', function () { p.place = 'left'; apply(p); syncSplitters(); save(); });
    p.bR = btn('⇥', '停靠为右侧栏', function () { p.place = 'right'; apply(p); syncSplitters(); save(); });
    p.bF = btn('❐', '浮窗', function () { p.place = 'float'; apply(p); syncSplitters(); save(); });
    p.bH = btn('⌂', '还原默认位置', function () { p.place = 'home'; apply(p); syncSplitters(); save(); });
    p.header = h;
  }

  function floatWin(p) {
    var w = mk('div', 'float-win');
    var f = st(p).float || { x: 140, y: 100, w: 420, h: 320 };
    w.style.left = f.x + 'px'; w.style.top = f.y + 'px'; w.style.width = f.w + 'px'; w.style.height = f.h + 'px';
    w.appendChild(p.el);
    var rz = mk('div', 'resize-h'); w.appendChild(rz);
    p.header.style.cursor = 'move';
    p.header.onmousedown = function (e) {
      if (e.target.tagName === 'BUTTON') return;
      var sx = e.clientX - w.offsetLeft, sy = e.clientY - w.offsetTop;
      function mv(ev) { w.style.left = Math.max(0, ev.clientX - sx) + 'px'; w.style.top = Math.max(0, ev.clientY - sy) + 'px'; }
      function up() {
        document.removeEventListener('mousemove', mv); document.removeEventListener('mouseup', up);
        st(p).float = { x: w.offsetLeft, y: w.offsetTop, w: w.offsetWidth, h: w.offsetHeight }; save();
      }
      document.addEventListener('mousemove', mv); document.addEventListener('mouseup', up); e.preventDefault();
    };
    rz.onmousedown = function (e) {
      var sw = w.offsetWidth - e.clientX, sh = w.offsetHeight - e.clientY;
      function mv(ev) { w.style.width = Math.max(240, ev.clientX + sw) + 'px'; w.style.height = Math.max(160, ev.clientY + sh) + 'px'; }
      function up() {
        document.removeEventListener('mousemove', mv); document.removeEventListener('mouseup', up);
        st(p).float = { x: w.offsetLeft, y: w.offsetTop, w: w.offsetWidth, h: w.offsetHeight }; save();
      }
      document.addEventListener('mousemove', mv); document.addEventListener('mouseup', up); e.preventDefault();
    };
    p.floatBox = w;
    editor.appendChild(w);
  }

  function dockSplit(above) {
    var sp = mk('div', 'dock-split');
    sp.onmousedown = function (e) {
      var y0 = e.clientY, h0 = above.offsetHeight;
      function mv(ev) { above.style.flex = '0 0 ' + Math.max(80, h0 + ev.clientY - y0) + 'px'; }
      function up() { document.removeEventListener('mousemove', mv); document.removeEventListener('mouseup', up); }
      document.addEventListener('mousemove', mv); document.addEventListener('mouseup', up); e.preventDefault();
    };
    return sp;
  }

  function edgeSplit(d, side) {
    var sp = mk('div', 'dock-edge');
    sp.onmousedown = function (e) {
      var w0 = d.offsetWidth, x0 = e.clientX;
      function mv(ev) {
        var w = side === 'left' ? (w0 + ev.clientX - x0) : (w0 - (ev.clientX - x0));
        w = Math.max(120, Math.min(560, w));
        d.style.width = w + 'px'; d.style.flexBasis = w + 'px';
        state['_w' + side] = w; save();
      }
      function up() { document.removeEventListener('mousemove', mv); document.removeEventListener('mouseup', up); }
      document.addEventListener('mousemove', mv); document.addEventListener('mouseup', up); e.preventDefault();
    };
    d.appendChild(sp);
  }
  edgeSplit(dockL, 'left'); edgeSplit(dockR, 'right');

  function render(d, side) {
    Array.prototype.slice.call(d.querySelectorAll('.docked-panel, .dock-split')).forEach(function (n) { n.remove(); });
    var list = panels.filter(function (p) { return p.place === side; });
    var prev = null;
    list.forEach(function (p) {
      if (prev) d.insertBefore(dockSplit(prev), d.querySelector('.dock-edge'));
      p.el.classList.add('docked-panel');
      d.insertBefore(p.el, d.querySelector('.dock-edge'));
      prev = p;
    });
    d.classList.toggle('empty', list.length === 0);
    var rail = d.querySelector('.dock-rail');
    rail.innerHTML = '';
    list.forEach(function (p) {
      var b = mk('button', '', p.title);
      b.title = '点击还原到默认位置';
      b.onclick = function () { p.place = 'home'; apply(p); syncSplitters(); save(); };
      rail.appendChild(b);
    });
    d.classList.toggle('collapsed', !!state['_c' + side]);
    var tg = d.querySelector('.dock-toggle');
    if (!tg) {
      tg = mk('button', 'dock-toggle', side === 'left' ? '⟨' : '⟩');
      tg.onclick = function () { state['_c' + side] = !state['_c' + side]; save(); d.classList.toggle('collapsed'); };
      d.appendChild(tg);
    } else {
      tg.textContent = d.classList.contains('collapsed') ? (side === 'left' ? '⟩' : '⟨') : (side === 'left' ? '⟨' : '⟩');
    }
  }

  function apply(p) {
    if (p.floatBox) { p.floatBox.remove(); p.floatBox = null; }
    p.header.style.cursor = '';
    p.header.onmousedown = null;
    p.el.classList.remove('docked-panel');
    if (p.place === 'home') {
      if (p.homeNext && p.homeNext.parentNode === p.homeParent) p.homeParent.insertBefore(p.el, p.homeNext);
      else p.homeParent.appendChild(p.el);
    } else if (p.place === 'left' || p.place === 'right') {
      render(dockL, 'left'); render(dockR, 'right');
    } else if (p.place === 'float') {
      floatWin(p);
    }
    [p.bL, p.bR, p.bF, p.bH].forEach(function (b) { b.style.color = ''; });
    if (p.place === 'left') p.bL.style.color = 'var(--c-accent)';
    if (p.place === 'right') p.bR.style.color = 'var(--c-accent)';
    if (p.place === 'float') p.bF.style.color = 'var(--c-accent)';
  }

  function syncSplitters() {
    var a = null, t = null;
    panels.forEach(function (p) { if (p.id === 'asset') a = p; if (p.id === 'timeline') t = p; });
    var sv = q('#splitV'), sh = q('#splitH');
    if (sv) sv.style.display = (a && a.place === 'home') ? '' : 'none';
    if (sh) sh.style.display = (t && t.place === 'home') ? '' : 'none';
  }

  function reg(id, sel, title, defPlace) {
    var host = q(sel);
    if (!host) return;
    var s = state[id] || {};
    var p = { id: id, el: host, title: title, place: s.place || defPlace, homeParent: host.parentNode, homeNext: host.nextSibling };
    panels.push(p);
    chrome(p);
    apply(p);
  }

  var store = mk('div', 'store-panel'); store.id = 'storePanel';
  store.innerHTML = '<div class="store-bar"><input id="storeUrl" class="store-url" style="flex:1;min-width:110px" placeholder="商店地址（留空=本机）" title="商店服务器地址，例如 http://192.168.1.5:8080 或公网地址；留空则连本机 localhost:8080"><input id="storeQ" placeholder="搜索模板…"><select id="storeT"><option value="">全部</option><option value="scene">场景</option><option value="action">动作</option><option value="model">角色/模型</option></select><img id="storeRe" class="ico" src="svg/gip-reset.svg" title="刷新"></div>'
    + '<div class="store-status" id="storeStatus">正在连接商店…</div>'
    + '<div class="store-list" id="storeList"></div>';
  editor.appendChild(store);

  reg('asset', '#assetBox', '素材资源箱', 'home');
  reg('timeline', '.timeline-wrap', '时间轴', 'home');
  reg('store', '#storePanel', '商店', 'right');
  (function () {
    var su = q('#storeUrl');
    if (su) {
      su.value = storeBase();
      su.onchange = function () {
        var v = (this.value || '').trim();
        send('setStoreUrl', { url: v });
        setStoreStatus('商店地址已保存：' + (v || '本机 localhost:8080') + '，正在重新连接…', false);
        loadStore(q('#storeQ').value, q('#storeT').value);
      };
    }
  })();
  syncSplitters();
  ['left', 'right'].forEach(function (s) {
    var w = state['_w' + s];
    var d = s === 'left' ? dockL : dockR;
    if (w) { d.style.width = w + 'px'; d.style.flexBasis = w + 'px'; }
  });

  function storeBase(){ return (window.bbsState && window.bbsState.storeUrl) || STORE_BASE; }

  function setStoreStatus(msg, err){
    var st = q('#storeStatus'); if(!st) return;
    st.textContent = msg;
    st.classList.toggle('err', !!err);
    window.__storeErr = !!err;
  }

  function fmtSize(n){
    if(!n && n !== 0) return '';
    if(n > 1024 * 1024) return (n / 1024 / 1024).toFixed(1) + ' MB';
    if(n > 1024) return (n / 1024).toFixed(0) + ' KB';
    return n + ' B';
  }

  function loadStore(qq, tt) {
    var list = q('#storeList');
    if (!list) return;
    var base = storeBase();
    setStoreStatus('加载中…（' + base + '）', false);
    list.innerHTML = '';
    var url = base + '/api/templates?' + (tt ? 'type=' + tt + '&' : '') + (qq ? 'q=' + encodeURIComponent(qq) : '');
    fetch(url).then(function (r) { return r.json(); }).then(function (j) {
      list.innerHTML = '';
      if (!j.items || !j.items.length) { setStoreStatus('商店还是空的，发一个模板吧', false); return; }
      setStoreStatus(j.total + ' 个模板 · ' + base, false);
      j.items.forEach(function (it) {
        var card = mk('div', 'store-card');
        var thumb = mk('div', 'store-thumb');
        if (it.thumb_url) {
          var img = mk('img'); img.src = it.thumb_url; img.onerror = function(){ thumb.classList.add('ph'); img.remove(); };
          thumb.appendChild(img);
        } else { thumb.classList.add('ph'); }
        var typeMap = { scene: '场景', action: '动作', model: '角色/模型' };
        card.innerHTML = '<div class="si-t" title="' + it.title + '">' + it.title + '</div>'
          + '<div class="si-m"><span class="si-type t-' + it.type + '">' + (typeMap[it.type] || it.type) + '</span>'
          + '<span>' + (it.display_name || it.mc_name || '') + '</span></div>'
          + '<div class="si-m si-num"><span>♥ ' + (it.likes || 0) + '</span><span>↓ ' + (it.downloads || 0) + '</span><span>' + fmtSize(it.file_size || (it.size || 0)) + '</span></div>';
        var dl = mk('button', 'si-dl', '下载导入');
        dl.onclick = function (ev) {
          ev.stopPropagation();
          dl.disabled = true; dl.textContent = '拉取中…';
          fetch(storeBase() + '/api/templates/' + it.id + '/file').then(function (r) { return r.arrayBuffer(); }).then(function (buf) {
            dl.textContent = '下载导入';
            if (typeof window.__bbsStoreImport === 'function') {
              try { window.__bbsStoreImport(new Uint8Array(buf), it.file_name, it.type); toast('已拉取「' + it.title + '」'); }
              catch (e) { toast('拉取成功但导入失败：' + e.message); }
            } else { toast('已拉取「' + it.title + '」，导入接线待 Java 桥补（__bbsStoreImport）'); }
          }).catch(function (e) { dl.disabled = false; dl.textContent = '下载导入'; toast('下载失败：' + e.message); });
        };
        card.appendChild(thumb);
        card.appendChild(dl);
        list.appendChild(card);
      });
    }).catch(function () {
      list.innerHTML = '';
      setStoreStatus('商店服务没连上（' + base + '）—— 5 秒后自动重试', true);
      setTimeout(function(){ if (window.__storeErr) loadStore(q('#storeQ').value, q('#storeT').value); }, 5000);
    });
  }
  var deb = null;
  q('#storeQ').oninput = function () { var v = this.value; clearTimeout(deb); deb = setTimeout(function () { loadStore(v, q('#storeT').value); }, 350); };
  q('#storeT').onchange = function () { loadStore(q('#storeQ').value, this.value); };
  var reBtn = q('#storeRe');
  if (reBtn) reBtn.onclick = function () { loadStore(q('#storeQ').value, q('#storeT').value); };
  /* Java 侧可在 config/bbs-n/store.json 改商店地址（bbsState.storeUrl 下发）；首帧状态到达后拉一次 */
  (function(){
    var prev = window.__onState;
    window.__onState = function(){
      if (prev) prev();
      if (window.__storeFirst !== false && window.bbsState && window.bbsState.storeUrl) {
        window.__storeFirst = false;
        loadStore(q('#storeQ').value, q('#storeT').value);
      }
    };
  })();
  loadStore('', '');

  /* 供插件页面 / 后续功能把任意元素注册为可停靠面板（左/右侧栏、浮窗、收起轨）。 */
  window.__bbsDock = {
    register: function (id, el, title, defPlace) {
      if (!el) return null;
      for (var i = 0; i < panels.length; i++) if (panels[i].id === id) return panels[i];
      var s = state[id] || {};
      var p = { id: id, el: el, title: title || id, place: s.place || defPlace || 'right', homeParent: el.parentNode, homeNext: el.nextSibling };
      panels.push(p);
      chrome(p);
      apply(p);
      syncSplitters();
      return p;
    }
  };
  /* 社区下载闭环：把字节交给 Java 落库（storeImport action）。
     Java 写盘 + reload 资源库后用 __bbsStoreImportResult 回报，这里弹 toast 并刷新素材箱。 */
  window.__bbsStoreImport = function (bytes, fileName, type) {
    var arr = bytes instanceof Uint8Array ? bytes : new Uint8Array(bytes || []);
    var bin = '';
    var CH = 8192;
    for (var i = 0; i < arr.length; i += CH) {
      bin += String.fromCharCode.apply(null, arr.subarray(i, i + CH));
    }
    if (typeof send !== 'function') { toast('导入桥不可用（send 未定义）'); return false; }
    send('storeImport', { data: btoa(bin), fileName: fileName || '', type: type || '' });
    toast('已提交「' + (fileName || '资源') + '」给编辑器导入');
    return true;
  };
  window.__bbsStoreImportResult = function (r) {
    if (!r) return;
    if (r.ok) {
      toast('已导入「' + (r.name || '资源') + '」到素材库');
      try { if (typeof renderAll === 'function') renderAll(); } catch (e) {}
    } else {
      toast('导入失败：' + (r.error || '未知错误'));
    }
  };

  /* F12 = CEF DevTools（Java 侧反射探测 getDevTools，不可用则静默） */
  document.addEventListener('keydown', function (e) {
    if (e.key === 'F12') { e.preventDefault(); send('__devtools'); }
  }, true);
})();
