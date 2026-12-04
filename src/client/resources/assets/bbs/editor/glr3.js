/* glr3.js —— Rimeflow 预览渲染后端（three.js 专业 MC web 渲染管线）
 *
 * 设计：对齐 MineRender / minecraft-renderer 的 three.js 后端架构，替换原 editor.js 里的
 * 手写裸 WebGL。Java 侧推送的「烘焙 quad」（position/normal/uv + 逐 entry 渲染层/染色/透明）
 * 直接对应 THREE.BufferGeometry + RawShaderMaterial，零改造数据模型。
 *
 * 保留的 MC 渲染语义（与 26.2 原版一致，非自创假光照）：
 *   · 固定双方向面光照（顶面 1.0 / 底面 0.5 / 侧面 |nx|*0.6+|nz|*0.8）
 *   · ChunkSectionLayer 分层：SOLID/CUTOUT 不透明先画，TRANSLUCENT 透明最后画、按相机距离由远到近排序
 *   · 天球太阳几何 + skyDarken + 快云漂移、接触阴影、后期（色调/泛光；无暗角）
 *
 * 对外暴露 window.GLR3：init / resize / buildMesh / uploadTex / setList / setModels /
 * setWorld / addWorldEntry / setBlocks / setCloud / frame / stepParticles / drawParticles。
 * editor.js 仍持有相机/拾取/gizmo/数据模型，每帧调 GLR3.frame(state) 并读取 GLR._cam。
 */
(function () {
  'use strict';
  var THREE = window.THREE;
  var GLR = window.GLR;

  var renderer = null, scene = null, camera = null;
  var postScene = null, postCam = null, rt = null, rtW = 0, rtH = 0;
  var skyMesh = null, cloudMesh = null, cloudMat = null, cloudTex = null, cloudDrift = 0;
  var ringMesh = null;                 /* 选中角色脚下高亮环 */
  var shadowMesh = null, SHADOW_MAX = 8192;   /* 接触阴影（InstancedMesh） */
  var pvMesh = null, PV_MAX = 4096;           /* 粒子（InstancedMesh billboard） */
  var buckets = { models: [], world: [], blocks: [], extra: [], meshes: [] };
  var clock = 0, lastT = 0;
  var ready = false;

  /* ---- 原版固定双方向光（与 Minecraft Lighting UBO 一致） ---- */
  function norm3(x, y, z) { var l = Math.hypot(x, y, z) || 1; return [x / l, y / l, z / l]; }
  var L0 = norm3(0.2, 1.0, -0.7), L1 = norm3(-0.2, 1.0, 0.7);

  function vanillaSun(time) {
    var t = time - Math.floor(time);
    var theta = (0.5 - t) * Math.PI * 2.0;
    var dir = [0.0, Math.cos(theta), Math.sin(theta)];
    var sd = Math.cos(t * Math.PI * 2.0) * 2.0 + 0.5;
    sd = Math.max(0, Math.min(1, sd));
    return { dir: dir, skyDarken: sd, day: 1.0 - sd };
  }

  /* ===== 着色器（GLSL ES 1.00，RawShaderMaterial 不加 #version，WebGL2 下按 1.00 编译） ===== */
  /* ---- 场景着色器：按 MC 原版语义还原光照 ----
     · 逐顶点光照/颜色（aLight/aCol）—— MC 在烘焙期（BlockModelLighter）就把平滑光照
       （相邻四格平均）与 AO 折进顶点数据，页面直接用，别再自己造近似。
     · 光照等级曲线 pow(0.8, 15-level)：0.8/0.64/0.512/0.41/0.328… 与 MC LightTexture 表逐项吻合。
     · 固定面明暗 顶1.0/底0.5/Z面0.8/X面0.6。
     · 线性雾 linear_fog(start,end)，不是指数雾。 */
  var SCENE_VS =
    'precision highp float;' +
    'attribute vec3 position;attribute vec3 normal;attribute vec2 uv;' +
    'attribute float aLight;attribute vec3 aCol;' +
    'uniform mat4 uProj,uView,uModel;' +
    'varying vec2 vUV;varying vec3 vN;varying vec3 vWorld;varying float vLight;varying vec3 vCol;' +
    'void main(){vec4 w=uModel*vec4(position,1.0);vWorld=w.xyz;vN=mat3(uModel)*normal;vUV=uv;' +
    'vLight=aLight;vCol=aCol;gl_Position=uProj*uView*w;}';
  var SCENE_FS =
    'precision highp float;' +
    'varying vec2 vUV;varying vec3 vN;varying vec3 vWorld;varying float vLight;varying vec3 vCol;' +
    'uniform sampler2D uTex;uniform float uHasTex;uniform vec3 uL0,uL1,uCamPos,uLight,uTintC,uFogColor,uTintA;' +
    'uniform float uTintMix,uFogDens,uLevel,uAlpha,uUnlit,uAlphaTest;' +
    'void main(){' +
    ' vec4 tx=texture2D(uTex,vUV);' +
    ' vec3 base=uHasTex>0.5?tx.rgb:vec3(0.62,0.66,0.72);' +
    ' if(uHasTex>0.5&&tx.a<uAlphaTest)discard;' +
    ' base*=uTintA;' +
    ' base*=vCol;' +
    ' vec3 N=normalize(vN);' +
    ' float dir=(N.y>0.001)?1.0:((N.y<-0.001)?0.5:(abs(N.x)*0.6+abs(N.z)*0.8));' +
    ' float blk=floor(vLight/16.0);' +
    ' float sky=vLight-blk*16.0;' +
    ' float lum=max(pow(0.8,15.0-clamp(blk,0.0,15.0)),pow(0.8,15.0-clamp(sky,0.0,15.0)));' +
    /* 原版没有真正的方向光，但烘焙的程序光照在相邻面上会有轻微明暗差。
       这里用两条烘焙方向 uL0/uL1 做半球近似，幅度很小（±8%），只消除"死平"；
       不改 pow(0.8,15-level) 曲线，不改固定面明暗 dir，避免偏离 MC 观感。 */
    ' float hemi=0.5+0.5*max(dot(N,normalize(uL0)),dot(N,normalize(uL1)));' +
    ' float shade=dir*lum*(0.92+0.16*hemi);' +
    ' vec3 col=base*mix(shade*uLevel*uLight,vec3(1.0),uUnlit);' +
    ' col=mix(col,uTintC,uTintMix);' +
    ' float dist=length(vWorld-uCamPos);' +
    ' float fogEnd=clamp(1.0/max(0.0001,uFogDens),20.0,400.0);' +
    ' float f=clamp((dist-fogEnd*0.72)/max(0.001,fogEnd*0.28),0.0,1.0);' +
    ' col=mix(col,uFogColor,f);' +
    ' gl_FragColor=vec4(col,uAlpha*max(tx.a,1.0-uHasTex));}';

  var SKY_VS =
    'precision mediump float;attribute vec3 position;varying vec2 vXY;' +
    'void main(){vXY=position.xy;gl_Position=vec4(position.xy,1.0,1.0);}';
  var SKY_FS =
    'precision mediump float;varying vec2 vXY;' +
    'uniform vec3 uFwd,uRight,uUp,uSunDir,uHorizon,uZenith,uSunColor;' +
    'uniform float uFov,uAspect,uSunGlow,uNight,uTime;' +
    'float h21(vec2 p){p=fract(p*vec2(123.34,345.45));p+=dot(p,p+34.345);return fract(p.x*p.y);}' +
    'float vnoise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);float a=h21(i),b=h21(i+vec2(1.0,0.0)),c=h21(i+vec2(0.0,1.0)),d=h21(i+vec2(1.0,1.0));return mix(mix(a,b,f.x),mix(c,d,f.x),f.y);}' +
    'float fbm(vec2 p){float v=0.0,a=0.5;for(int i=0;i<5;i++){v+=a*vnoise(p);p=p*2.03+vec2(1.7,9.2);a*=0.5;}return v;}' +
    'void main(){' +
    ' vec3 ray=normalize(uFwd+vXY.x*tan(uFov*0.5)*uAspect*uRight+vXY.y*tan(uFov*0.5)*uUp);' +
    ' float h=clamp(ray.y*0.5+0.5,0.0,1.0);' +
    ' vec3 sky=mix(uHorizon,uZenith,pow(h,0.55));' +
    ' sky=mix(sky,vec3(0.02,0.03,0.08),uNight*0.9);' +
    ' float glow=max(0.0,1.0-abs(ray.y)*3.0)*uSunGlow;' +
    ' sky=mix(sky,uSunColor,glow*0.4);' +
    ' float sd=max(dot(ray,normalize(uSunDir)),0.0);' +
    ' sky+=uSunColor*pow(sd,360.0)*1.5;' +
    ' if(ray.y>0.02){' +
    '   vec2 cp=ray.xz/ray.y*7.0+vec2(uTime*0.04,uTime*0.015);' +
    '   float cl=fbm(cp);cl=smoothstep(0.45,0.85,cl);' +
    '   float band=smoothstep(0.02,0.18,ray.y)*(1.0-smoothstep(0.45,0.85,ray.y));' +
    '   sky=mix(sky,vec3(1.0,1.0,1.0),cl*band*(1.0-uNight*0.85));' +
    ' }' +
    ' gl_FragColor=vec4(sky,1.0);}';

  var POST_VS =
    'precision mediump float;attribute vec3 position;varying vec2 vUV;' +
    'void main(){vUV=position.xy*0.5+0.5;gl_Position=vec4(position.xy,0.0,1.0);}';
  var POST_FS =
    'precision mediump float;varying vec2 vUV;uniform sampler2D uSrc;uniform vec2 uTexel;' +
    'uniform float uTone,uBloom;' +
    'void main(){' +
    ' vec3 c=texture2D(uSrc,vUV).rgb;' +
    ' if(uBloom>0.5){vec3 b=vec3(0.0);float w=0.0;for(int i=-2;i<=2;i++){for(int j=-2;j<=2;j++){vec3 s=texture2D(uSrc,vUV+vec2(float(i),float(j))*uTexel*2.0).rgb;b+=max(s-0.6,0.0);w+=1.0;}}c+=(b/w)*0.55;}' +
    /* Reinhard 软肩：亮部不过曝、暗部不糊。只压 >1 的高光，中间调保持不变，
       避免把 MC 的像素色整体洗白（用户明确不要暗角/不要乱调色）。 */
    ' if(uTone>0.5){c=c/(1.0+max(c,vec3(0.0))*0.12);c=pow(c,vec3(0.97));}' +
    ' gl_FragColor=vec4(clamp(c,0.0,1.0),1.0);}';

  var SHADOW_VS =
    'precision mediump float;attribute vec3 position;attribute vec2 uv;attribute mat4 instanceMatrix;' +
    'uniform mat4 uProj,uView;varying vec2 vUV;' +
    'void main(){vUV=uv;gl_Position=uProj*uView*(instanceMatrix*vec4(position,1.0));}';
  var SHADOW_FS =
    'precision mediump float;varying vec2 vUV;uniform float uA;' +
    'void main(){float d=length(vUV-0.5)*2.0;float a=max(0.0,1.0-d)*uA;gl_FragColor=vec4(0.0,0.0,0.0,a);}';

  var PV_VS =
    'precision mediump float;attribute vec3 position;attribute vec2 uv;' +
    'attribute vec3 aCenter;attribute float aSize;attribute vec4 aColor;' +
    'uniform mat4 uProj,uView;uniform vec3 uRight,uUp;' +
    'varying vec2 vUV;varying vec4 vCol;' +
    'void main(){vUV=uv;vCol=aColor;' +
    ' vec3 w=aCenter+uRight*(position.x*2.0*aSize)+uUp*(position.y*2.0*aSize);' +
    ' gl_Position=uProj*uView*vec4(w,1.0);}';
  var PV_FS =
    'precision mediump float;varying vec2 vUV;varying vec4 vCol;uniform sampler2D uTex;uniform float uHasTex;' +
    'void main(){vec4 c=vCol;if(uHasTex>0.5){c*=texture2D(uTex,vUV);}' +
    'else{float d=length(vUV-0.5)*2.0;c.a*=smoothstep(1.0,0.2,d);}' +
    ' if(c.a<0.01)discard;gl_FragColor=c;}';

  /* ---- GLSL 注入（BBS.setGlsl）消费端 ----
     editor.js 的 BBS.setGlsl() 只写 GLR._glsl.{skyFS,sceneFS,postFS} 与 _glslDirty，
     旧裸 GL 渲染器下线后没人读这两个字段 —— 注入是死接口，模组写光影 shader 不会生效。
     这里让 three.js 后端真正消费：新建材质时取注入值，dirty 时重编译已有材质。
     传 null 或空串复位为基线 FS。 */
  function fsOf(name, fallback) {
    var g = GLR && GLR._glsl;
    return (g && typeof g[name] === 'string' && g[name].length) ? g[name] : fallback;
  }

  function applyGlsl() {
    if (!GLR || !GLR._glslDirty) return;
    GLR._glslDirty = false;

    var sceneFs = fsOf('sceneFS', SCENE_FS);
    Object.keys(buckets).forEach(function (k) {
      (buckets[k] || []).forEach(function (e) {
        if (!e || !e._mat) return;
        e._mat.fragmentShader = sceneFs;
        e._mat.needsUpdate = true;
      });
    });
    if (cloudMat) { cloudMat.fragmentShader = sceneFs; cloudMat.needsUpdate = true; }

    if (skyMesh && skyMesh.material) {
      skyMesh.material.fragmentShader = fsOf('skyFS', SKY_FS);
      skyMesh.material.needsUpdate = true;
    }
    if (postScene && postScene.children.length && postScene.children[0].material) {
      var pm = postScene.children[0].material;
      pm.fragmentShader = fsOf('postFS', POST_FS);
      pm.needsUpdate = true;
    }
  }

  /* ===== BBS.addMesh 即时网格 =====
     editor.js 的 BBS.addMesh() 把 {quads, texture, transform} 塞进 _meshes，
     但从没交给渲染器 —— 接口是死的。这里做增量同步：数组内容变化才重建 mesh，
     否则只更新 4x4 变换矩阵与逐帧 uniforms。 */
  function syncMeshes(list, projEls, viewEls, eye, light, env) {
    list = list || [];
    var changed = buckets.meshes.length !== list.length;
    if (!changed) {
      for (var c = 0; c < list.length; c++) {
        if (buckets.meshes[c] !== list[c]) { changed = true; break; }
      }
    }
    if (changed) {
      clearBucket('meshes');
      for (var k = 0; k < list.length; k++) {
        var src = list[k];
        if (!src) continue;
        buildMesh(src);
        uploadTex(src);
        buckets.meshes.push(src);
      }
    }
    for (var i = 0; i < buckets.meshes.length; i++) {
      var entry = buckets.meshes[i], mesh = entry && entry._mesh;
      if (!mesh) continue;
      /* matrixAutoUpdate=false：updateMatrix() 会用 position/scale 覆盖矩阵；
         updateMatrixWorld() 在 autoUpdate=false 时不会调 updateMatrix，直接写 matrix 才保住插件变换。 */
      mesh.matrixAutoUpdate = false;
      if (entry.transform && entry.transform.length >= 16) mesh.matrix.fromArray(entry.transform);
      mesh.matrixWorldNeedsUpdate = true;
      mesh.updateMatrixWorld(true);
      var u = entry._mat.uniforms;
      u.uModel.value.copy(mesh.matrixWorld);
      u.uProj.value.fromArray(projEls);
      u.uView.value.fromArray(viewEls);
      u.uCamPos.value.set(eye[0], eye[1], eye[2]);
      u.uLight.value.set(light[0], light[1], light[2]);
      u.uFogDens.value = (env.fog != null ? env.fog : 0.02);
      var fc = (env.fogColor || [0.6, 0.72, 0.85]);
      u.uFogColor.value.set(fc[0], fc[1], fc[2]);
      u.uLevel.value = 1;
      u.uTintA.value.set(1, 1, 1);
      u.uAlpha.value = (entry.alpha === undefined ? 1 : entry.alpha);
      u.uUnlit.value = entry.unlit ? 1 : 0;
      u.uAlphaTest.value = (entry.alphaTest !== undefined ? entry.alphaTest : (entry._layer === 'translucent' ? 0 : 0.05));
      if (entry.base) { u.uTintC.value.set(entry.base[0], entry.base[1], entry.base[2]); u.uTintMix.value = 1; }
      else { u.uTintC.value.set(0, 0, 0); u.uTintMix.value = 0; }
    }
  }

  /* ---- 工具 ---- */
  function makeSceneMat() {
    return new THREE.RawShaderMaterial({
      vertexShader: SCENE_VS, fragmentShader: fsOf('sceneFS', SCENE_FS),
      uniforms: {
        uProj: { value: new THREE.Matrix4() }, uView: { value: new THREE.Matrix4() }, uModel: { value: new THREE.Matrix4() },
        uTex: { value: null }, uHasTex: { value: 0 },
        uL0: { value: new THREE.Vector3(L0[0], L0[1], L0[2]) },
        uL1: { value: new THREE.Vector3(L1[0], L1[1], L1[2]) },
        uCamPos: { value: new THREE.Vector3() }, uLight: { value: new THREE.Vector3(1, 1, 1) },
        uTintC: { value: new THREE.Vector3() }, uFogColor: { value: new THREE.Vector3(0.6, 0.72, 0.85) },
        uTintA: { value: new THREE.Vector3(1, 1, 1) },
        uTintMix: { value: 0 }, uFogDens: { value: 0.02 }, uLevel: { value: 1 },
        uAlpha: { value: 1 }, uUnlit: { value: 0 }, uAlphaTest: { value: 0.05 }
      },
      /* 云/选中环等几何没有 aLight/aCol（它们不吃逐顶点光照），给默认满级 + 纯白，
         否则驱动读到未定义属性值。地形 entry 自带这两个 attribute，会覆盖这里的默认。 */
      defaultAttributeValues: { aLight: [255], aCol: [1, 1, 1] },
      transparent: false, depthTest: true, depthWrite: true
    });
  }

  function layerOf(m) { return m && m.layer ? m.layer : 'solid'; }

  /* 每个 quad 的 4 个顶点 → 6 个三角顶点（MC 的标准扇形拆分） */
  var QVI = [0, 1, 2, 0, 2, 3];

  function buildMesh(entry) {
    if (!entry || entry._mesh) return;
    var q = entry.quads || [];
    if (q.length < 20) return;
    var L = entry.lights, C = entry.colors;
    var pos = [], uv = [], nrm = [], lit = [], col = [];
    var nq = (q.length / 20) | 0;
    for (var qi = 0; qi < nq; qi++) {
      var b = qi * 20;
      var v = [];
      for (var k = 0; k < 20; k++) v.push(q[b + k]);
      var quad = [
        [v[0], v[1], v[2], v[3], v[4]], [v[5], v[6], v[7], v[8], v[9]],
        [v[10], v[11], v[12], v[13], v[14]], [v[15], v[16], v[17], v[18], v[19]]
      ];
      for (var vi = 0; vi < 6; vi++) {
        var a = quad[QVI[vi]];
        pos.push(a[0], a[1], a[2]); uv.push(a[3], a[4]);
        /* 逐顶点光照：MC 打包格式 block*16+sky，缺省 255(满级) */
        lit.push(L ? L[qi * 4 + QVI[vi]] : 255);
        /* 逐顶点颜色 = 生物群系染色 × AO，缺省纯白 */
        if (C) {
          var ci = (qi * 4 + QVI[vi]) * 3;
          col.push(C[ci] / 255, C[ci + 1] / 255, C[ci + 2] / 255);
        } else col.push(1, 1, 1);
      }
    }
    if (pos.length < 9) return;
    /* 面法线（与原始 buildMesh 一致） */
    for (var t = 0; t < pos.length; t += 9) {
      var ax = pos[t + 3] - pos[t], ay = pos[t + 4] - pos[t + 1], az = pos[t + 5] - pos[t + 2];
      var bx = pos[t + 6] - pos[t], by = pos[t + 7] - pos[t + 1], bz = pos[t + 8] - pos[t + 2];
      var nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
      var nl = Math.hypot(nx, ny, nz) || 1; nx /= nl; ny /= nl; nz /= nl;
      for (var c2 = 0; c2 < 3; c2++) nrm.push(nx, ny, nz);
    }
    var g = new THREE.BufferGeometry();
    g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
    g.setAttribute('uv', new THREE.Float32BufferAttribute(uv, 2));
    g.setAttribute('normal', new THREE.Float32BufferAttribute(nrm, 3));
    g.setAttribute('aLight', new THREE.Float32BufferAttribute(lit, 1));
    g.setAttribute('aCol', new THREE.Float32BufferAttribute(col, 3));
    var mat = makeSceneMat();
    var L = layerOf(entry);
    if (L === 'translucent') { mat.transparent = true; mat.depthWrite = false; }
    var mesh = new THREE.Mesh(g, mat);
    mesh.frustumCulled = false;
    mesh.rotation.order = 'YXZ';
    entry._mesh = mesh; entry._mat = mat; entry._layer = L;
    scene.add(mesh);
  }

  /* MC 的纹理过滤：放大用 NEAREST 保住像素块的锐利（MC 近距离观感的来源），
     缩小用 mipmap + 各向异性抑制远处闪烁。WebGL2 下 NPOT 也能生成 mipmap。 */
  function texFilter(t) {
    t.magFilter = THREE.NearestFilter;
    t.minFilter = THREE.LinearMipmapLinearFilter;
    t.generateMipmaps = true;
    var cap = renderer && renderer.capabilities ? renderer.capabilities.getMaxAnisotropy() : 1;
    t.anisotropy = Math.min(4, cap || 1);
    return t;
  }

  function uploadTex(entry) {
    if (!entry || !entry.texture || entry._tex3) return;
    var img = new Image();
    img.onload = function () {
      if (!entry._mat) return;
      var t = texFilter(new THREE.Texture(img));
      t.wrapS = t.wrapT = THREE.ClampToEdgeWrapping;
      t.needsUpdate = true;
      entry._tex3 = t;
      entry._mat.uniforms.uTex.value = t;
      entry._mat.uniforms.uHasTex.value = 1;
    };
    img.src = entry.texture;
  }

  function disposeEntry(e) {
    if (e && e._mesh) {
      scene.remove(e._mesh);
      if (e._mesh.geometry) e._mesh.geometry.dispose();
      if (e._mat) e._mat.dispose();
      if (e._tex3) e._tex3.dispose();
      e._mesh = null; e._mat = null; e._tex3 = null;
    }
  }

  function clearBucket(name) {
    (buckets[name] || []).forEach(disposeEntry);
    buckets[name] = [];
  }

  function setList(list, bucket) {
    bucket = bucket || 'models';
    clearBucket(bucket);
    (list || []).forEach(function (m) { buildMesh(m); uploadTex(m); buckets[bucket].push(m); });
    return list;
  }
  function addWorldEntry(entry) { buildMesh(entry); uploadTex(entry); buckets.world.push(entry); return entry; }

  /* 云：clouds.png 平铺在 y≈6.68 平面（抄 MC fast 云），unlit / alphaTest 0.5 / 漂移 */
  function setCloud(url) {
    if (!url) return;
    var img = new Image();
    img.onload = function () {
      if (cloudTex) cloudTex.dispose();
      cloudTex = texFilter(new THREE.Texture(img));
      cloudTex.wrapS = cloudTex.wrapT = THREE.RepeatWrapping;
      cloudTex.needsUpdate = true;
      if (!cloudMesh) {
        var ext = 3072 * 0.08;
        var y = (192 - 64) * 0.06 - 1.0;
        var g = new THREE.PlaneGeometry(1, 1);
        g.rotateX(-Math.PI / 2);
        cloudMat = new THREE.RawShaderMaterial({
          vertexShader: SCENE_VS, fragmentShader: fsOf('sceneFS', SCENE_FS),
          uniforms: makeSceneMat().uniforms, transparent: false, depthTest: true, depthWrite: true
        });
        /* 🔴 云是 PlaneGeometry（indexed），**没有** aLight/aCol 这两个 attribute。
           千万别指望 material.defaultAttributeValues 兜底：three.js r160 里
           defaultAttributeValues 只在 non-indexed 的 setupVertexAttributes 路径生效，
           indexed 几何走 setupIndexedVertexAttributes，缺失 attribute 会留下 (0,0,0)，
           着色器里 base*=vCol 直接把云乘成纯黑（2026-10-06 实测）。
           所以这里显式往 geometry 上塞满级光照 + 纯白，颜色才正确。 */
        g.setAttribute('aLight', new THREE.Float32BufferAttribute(
          new Float32Array(new Array(g.attributes.position.count).fill(255)), 1));
        g.setAttribute('aCol', new THREE.Float32BufferAttribute(
          new Float32Array(new Array(g.attributes.position.count * 3).fill(1)), 3));
        cloudMat.uniforms.uHasTex = { value: 1 };
        cloudMat.uniforms.uUnlit = { value: 1 };
        cloudMat.uniforms.uAlphaTest = { value: 0.5 };
        cloudMat.uniforms.uTintA = { value: new THREE.Vector3(1, 1, 1) };
        cloudMat.uniforms.uTintC = { value: new THREE.Vector3(1, 1, 1) };
        cloudMat.uniforms.uTintMix = { value: 0 };
        cloudMat.uniforms.uTex = { value: cloudTex };
        cloudMesh = new THREE.Mesh(g, cloudMat);
        cloudMesh.scale.set(ext * 2, 1, ext * 2);
        cloudMesh.position.y = y;
        cloudMesh.frustumCulled = false;
        scene.add(cloudMesh);
      } else {
        cloudMat.uniforms.uTex.value = cloudTex;
      }
    };
    img.src = url;
  }

  /* 选中环（XZ 平面朝上） */
  function ensureRing() {
    if (ringMesh) return;
    var g = new THREE.RingGeometry(0.12, 0.16, 48);
    g.rotateX(-Math.PI / 2);
    var m = new THREE.MeshBasicMaterial({ color: 0x33e6ff, transparent: true, opacity: 0.85, depthTest: false });
    ringMesh = new THREE.Mesh(g, m);
    ringMesh.renderOrder = 10;
    ringMesh.visible = false;
    ringMesh.frustumCulled = false;
    scene.add(ringMesh);
  }

  /* ===== 粒子（InstancedMesh billboard） ===== */
  function ensurePv() {
    if (pvMesh) return;
    var g = new THREE.PlaneGeometry(1, 1);
    var m = new THREE.RawShaderMaterial({
      vertexShader: PV_VS, fragmentShader: PV_FS,
      uniforms: {
        uProj: { value: new THREE.Matrix4() }, uView: { value: new THREE.Matrix4() },
        uRight: { value: new THREE.Vector3() }, uUp: { value: new THREE.Vector3() },
        uTex: { value: null }, uHasTex: { value: 0 }
      },
      transparent: true, depthTest: true, depthWrite: false
    });
    pvMesh = new THREE.InstancedMesh(g, m, PV_MAX);
    pvMesh.frustumCulled = false;
    pvMesh.count = 0;
    pvMesh.instanceMatrix.setUsage(THREE.DynamicDrawUsage);
    scene.add(pvMesh);
  }
  function stepParticles(dt) {
    var BBS = window.BBS; if (!dt || !BBS) return;
    var em = BBS.emitters, out = BBS.particles, i;
    if (!em || !out) return;
    function rand(a, b) { return a + Math.random() * (b - a); }
    function hexRgb(h) {
      if (!h) return [1, 1, 1];
      h = h.replace('#', ''); if (h.length < 6) return [1, 1, 1];
      return [parseInt(h.substr(0, 2), 16) / 255, parseInt(h.substr(2, 2), 16) / 255, parseInt(h.substr(4, 2), 16) / 255];
    }
    for (i = 0; i < em.length; i++) {
      var emi = em[i], e = emi.eff;
      /* 绑定角色：每帧按该角色当前变换重算发射点，角色移动/播放动画时特效跟着走。 */
      if (emi.ri !== undefined && emi.ri >= 0) {
        var src = GLR && ((GLR._transforms && GLR._transforms[emi.ri]) || (GLR.models && GLR.models[emi.ri]));
        if (src && src.px !== undefined) { emi.x = src.px; emi.y = src.py + 1.0; emi.z = src.pz; }
      }
      var perSec = (e.count || 10) * (e.kind === 'potion' ? 0.6 : 4);
      emi.accum += dt * perSec;
      while (emi.accum >= 1) {
        emi.accum -= 1;
        var sp = e.speed || 0.02, sp2 = e.spread || 0.35, col = hexRgb(e.color);
        out.push({
          x: emi.x + rand(-sp2, sp2), y: emi.y + rand(-sp2 * 0.4, sp2 * 0.8), z: emi.z + rand(-sp2, sp2),
          vx: rand(-sp, sp), vy: rand(-sp, sp) + 0.01, vz: rand(-sp, sp),
          life: 0, max: Math.max(2, (e.life || 20) / 20), size: (e.size || 0.12) * rand(0.7, 1.3),
          g: (e.gravity || 0), col: col, tex: e.textureName ? (e.textureName.split(',')[0] || '').trim() : '',
          ri: (emi.ri === undefined ? -1 : emi.ri)
        });
        if (out.length > 4000) out.shift();
      }
    }
    for (i = out.length - 1; i >= 0; i--) {
      var p = out[i];
      p.life += dt;
      if (p.life >= p.max) { out.splice(i, 1); continue; }
      p.vy -= (p.g || 0) * dt;
      p.x += p.vx * dt; p.y += p.vy * dt; p.z += p.vz * dt;
    }
  }
  function drawParticles(projEls, viewEls, right, up) {
    var BBS = window.BBS; if (!BBS || !BBS.particles || !BBS.particles.length) return;
    ensurePv();
    var arr = BBS.particles, n = Math.min(arr.length, PV_MAX);
    /* 取首个有贴图的粒子决定整批贴图（预览足够；多贴图混排极少） */
    var texUrl = null;
    for (var i = 0; i < n; i++) { if (arr[i].tex && BBS.pluginTex && BBS.pluginTex[arr[i].tex]) { texUrl = BBS.pluginTex[arr[i].tex]; break; } }
    if (!pvMesh._cache) pvMesh._cache = {};
    var texObj = null;
    if (texUrl) {
      if (pvMesh._cache[texUrl] === undefined) {
        (function (u) {
          var im = new Image();
          im.onload = function () { var t = new THREE.Texture(im); t.minFilter = t.magFilter = THREE.NearestFilter; t.wrapS = t.wrapT = THREE.ClampToEdgeWrapping; t.needsUpdate = true; pvMesh._cache[u] = t; };
          im.src = u; pvMesh._cache[u] = null;
        })(texUrl);
      }
      texObj = pvMesh._cache[texUrl];
    }
    pvMesh.material.uniforms.uProj.value.fromArray(projEls);
    pvMesh.material.uniforms.uView.value.fromArray(viewEls);
    pvMesh.material.uniforms.uRight.value.set(right[0], right[1], right[2]);
    pvMesh.material.uniforms.uUp.value.set(up[0], up[1], up[2]);
    pvMesh.material.uniforms.uTex.value = texObj;
    pvMesh.material.uniforms.uHasTex.value = texObj ? 1 : 0;
    if (!pvMesh._aCenter) {
      pvMesh._aCenter = new THREE.InstancedBufferAttribute(new Float32Array(PV_MAX * 3), 3);
      pvMesh._aSize = new THREE.InstancedBufferAttribute(new Float32Array(PV_MAX), 1);
      pvMesh._aColor = new THREE.InstancedBufferAttribute(new Float32Array(PV_MAX * 4), 4);
      pvMesh.geometry.setAttribute('aCenter', pvMesh._aCenter);
      pvMesh.geometry.setAttribute('aSize', pvMesh._aSize);
      pvMesh.geometry.setAttribute('aColor', pvMesh._aColor);
    }
    for (var j = 0; j < n; j++) {
      var p = arr[j], tt = p.life / p.max, s = p.size * (0.6 + 0.4 * (1 - tt)), a = Math.max(0, 1 - tt);
      pvMesh._aCenter.setXYZ(j, p.x, p.y, p.z);
      pvMesh._aSize.setX(j, s);
      pvMesh._aColor.setXYZW(j, p.col[0], p.col[1], p.col[2], a);
    }
    pvMesh._aCenter.needsUpdate = true; pvMesh._aSize.needsUpdate = true; pvMesh._aColor.needsUpdate = true;
    pvMesh.count = n;
  }

  /* ===== 接触阴影（InstancedMesh，逐 entry 一个径向 alpha 四边形） ===== */
  function ensureShadow() {
    if (shadowMesh) return;
    var g = new THREE.PlaneGeometry(1, 1);
    g.rotateX(-Math.PI / 2);
    var m = new THREE.RawShaderMaterial({
      vertexShader: SHADOW_VS, fragmentShader: SHADOW_FS,
      uniforms: { uProj: { value: new THREE.Matrix4() }, uView: { value: new THREE.Matrix4() }, uA: { value: 0.32 } },
      transparent: true, depthTest: true, depthWrite: false
    });
    shadowMesh = new THREE.InstancedMesh(g, m, SHADOW_MAX);
    shadowMesh.frustumCulled = false;
    shadowMesh.count = 0;
    scene.add(shadowMesh);
  }
  var _shadowDummy = null;
  function updateShadow(projEls, viewEls, lists, state) {
    ensureShadow();
    _shadowDummy = _shadowDummy || new THREE.Object3D();
    var n = 0;
    for (var b = 0; b < lists.length; b++) {
      var L = lists[b] || [];
      for (var i = 0; i < L.length && n < SHADOW_MAX; i++) {
        var m = L[i]; if (!m || !m._mesh) continue;
        /* 落点：地形/方块 entry 自带 pos；角色/生物只有 px,pz（网页坐标）——
           两者都要算，否则角色脚下没有接触阴影。 */
        var sx, sz;
        if (m.pos) { sx = m.pos[0]; sz = m.pos[2]; }
        else {
          var t = (state.transforms && state.transforms[i]) || m;
          if (t.px === undefined) continue;
          sx = t.px; sz = t.pz;
        }
        var sc = 1.4 * (m.shadowScale || 1);
        _shadowDummy.position.set(sx, 0.02, sz);
        _shadowDummy.scale.set(sc, 1, sc);
        _shadowDummy.updateMatrix();
        shadowMesh.setMatrixAt(n++, _shadowDummy.matrix);
      }
    }
    shadowMesh.count = n;
    shadowMesh.instanceMatrix.needsUpdate = true;
    shadowMesh.material.uniforms.uProj.value.fromArray(projEls);
    shadowMesh.material.uniforms.uView.value.fromArray(viewEls);
  }

  /* ===== 初始化 ===== */
  function init(canvas) {
    if (!THREE) { console.error('[GLR3] THREE 未加载'); return; }
    try {
      renderer = new THREE.WebGLRenderer({ canvas: canvas, antialias: true, alpha: true, preserveDrawingBuffer: false });
      renderer.setPixelRatio(1);
      renderer.autoClear = true;
      scene = new THREE.Scene();
      camera = new THREE.PerspectiveCamera(60, 1, 0.05, 600);

      /* 天空：全屏四边形（renderOrder 最前、不写深度），原版天球梯度 + 太阳 + 快云 */
      var skyG = new THREE.PlaneGeometry(2, 2);
      var skyMat = new THREE.RawShaderMaterial({
        vertexShader: SKY_VS, fragmentShader: fsOf('skyFS', SKY_FS),
        uniforms: {
          uFwd: { value: new THREE.Vector3(0, 0, 1) }, uRight: { value: new THREE.Vector3(1, 0, 0) },
          uUp: { value: new THREE.Vector3(0, 1, 0) }, uSunDir: { value: new THREE.Vector3(0, 1, 0) },
          uHorizon: { value: new THREE.Vector3(0.55, 0.7, 0.9) }, uZenith: { value: new THREE.Vector3(0.18, 0.42, 0.85) },
          uSunColor: { value: new THREE.Vector3(1.0, 0.85, 0.55) }, uFov: { value: 60 * Math.PI / 180 },
          uAspect: { value: 1 }, uSunGlow: { value: 0 }, uNight: { value: 0 }, uTime: { value: 0 }
        },
        depthTest: false, depthWrite: false
      });
      skyMesh = new THREE.Mesh(skyG, skyMat);
      skyMesh.frustumCulled = false;
      skyMesh.renderOrder = -9999;
      scene.add(skyMesh);

      /* 后期：全屏四边形 + POST_FS */
      postScene = new THREE.Scene();
      postCam = new THREE.Camera();
      var postG = new THREE.PlaneGeometry(2, 2);
      var postMat = new THREE.RawShaderMaterial({
        vertexShader: POST_VS, fragmentShader: fsOf('postFS', POST_FS),
        uniforms: { uSrc: { value: null }, uTexel: { value: new THREE.Vector2(1, 1) }, uTone: { value: 1 }, uBloom: { value: 0 } },
        depthTest: false, depthWrite: false
      });
      postScene.add(new THREE.Mesh(postG, postMat));

      if (GLR) {
        GLR.gl = renderer.getContext();
        GLR.ready = true;
        GLR.fboTex = null; /* 由 frame 在创建 rt 后回填 */
      }
      ready = true;
      console.log('[GLR3] three.js 渲染后端初始化成功');
    } catch (e) {
      console.error('[GLR3] 初始化失败：', e);
      if (GLR) { GLR.ready = false; GLR.gl = null; }
      ready = false;
      var ph = document.getElementById('vpPh');
      if (ph) { ph.textContent = 'WebGL/three.js 初始化失败：预览无法渲染（检查浏览器/显卡加速）'; ph.style.display = 'flex'; }
    }
  }

  function ensureRt(w, h) {
    if (rt && rtW === w && rtH === h) return;
    if (rt) rt.dispose();
    rt = new THREE.WebGLRenderTarget(w, h, { minFilter: THREE.LinearFilter, magFilter: THREE.LinearFilter, depthBuffer: true });
    rtW = w; rtH = h;
    if (GLR) GLR.fboTex = rt.texture;
    if (postScene) {
      var pm = postScene.children[0].material;
      pm.uniforms.uSrc.value = rt.texture;
      pm.uniforms.uTexel.value.set(1 / w, 1 / h);
    }
  }

  function resize() {
    if (!renderer) return;
    var cv = renderer.domElement;
    var w = cv.width || cv.clientWidth || 1, h = cv.height || cv.clientHeight || 1;
    if (w < 1) w = 1; if (h < 1) h = 1;
    if (renderer.domElement.width !== w || renderer.domElement.height !== h) {
      renderer.setSize(w, h, false);
    }
    ensureRt(w, h);
  }

  /* ===== 每帧 ===== */
  function frame(state) {
    if (!ready || !renderer) return;
    applyGlsl();
    state = state || {};
    var e = state.env || (GLR && GLR.env) || {};
    var cv = renderer.domElement;
    var w = cv.width || cv.clientWidth || 1, h = cv.height || cv.clientHeight || 1;
    if (w < 1) w = 1; if (h < 1) h = 1;
    if (renderer.domElement.width !== w || renderer.domElement.height !== h) renderer.setSize(w, h, false);
    ensureRt(w, h);

    var nowT = performance.now();
    var dt = lastT ? Math.min(0.05, (nowT - lastT) / 1000) : 0;
    lastT = nowT; clock += dt;
    stepParticles(dt);

    /* ---- 相机（与原始 draw 数学一致，保证拾取/gizmo 不变） ---- */
    var cp = Math.cos(GLR.cam.pitch);
    var eye = [GLR.cam.x, GLR.cam.y, GLR.cam.z];
    var ctr = [eye[0] - Math.sin(GLR.cam.yaw) * cp, eye[1] - Math.sin(GLR.cam.pitch), eye[2] + Math.cos(GLR.cam.yaw) * cp];
    var fwd = norm3(ctr[0] - eye[0], ctr[1] - eye[1], ctr[2] - eye[2]);
    var right = norm3(cross3(fwd, [0, 1, 0]));
    var up = cross3(right, fwd);
    camera.aspect = w / h;
    camera.position.set(eye[0], eye[1], eye[2]);
    camera.up.set(0, 1, 0);
    camera.lookAt(ctr[0], ctr[1], ctr[2]);
    camera.updateProjectionMatrix();
    camera.updateMatrixWorld(true);
    var projEls = camera.projectionMatrix.elements, viewEls = camera.matrixWorldInverse.elements;

    /* 供 gizmo 拾取 / 拖拽射线使用（布局同原始 Float32Array(16)，列主序） */
    if (GLR) {
      GLR._cam = { eye: eye, ctr: ctr, fwd: fwd, right: right, up: up, fovY: 60 * Math.PI / 180, aspect: w / h, w: w, h: h, proj: projEls, view: viewEls };
    }

    /* ---- 光照（原版整体亮度：夜晚保留月光下限，正午满亮） ---- */
    var sun = vanillaSun(e.time != null ? e.time : 0.5);
    var day = sun.day, night = 1.0 - day;
    var bright = (0.22 + 0.78 * day) * (e.sun != null ? e.sun : 1.0);
    var light = [bright, bright, bright];
    var nt = [0.55, 0.68, 1.0];
    light[0] *= (nt[0] + (1 - nt[0]) * day); light[1] *= (nt[1] + (1 - nt[1]) * day); light[2] *= (nt[2] + (1 - nt[2]) * day);
    var amb = (e.amb != null ? e.amb : 1.0);
    light[0] *= amb; light[1] *= amb; light[2] *= amb;

    /* 天空 uniforms */
    var skyU = skyMesh.material.uniforms;
    skyU.uFwd.value.set(fwd[0], fwd[1], fwd[2]);
    skyU.uRight.value.set(right[0], right[1], right[2]);
    skyU.uUp.value.set(up[0], up[1], up[2]);
    skyU.uSunDir.value.set(sun.dir[0], sun.dir[1], sun.dir[2]);
    skyU.uAspect.value = w / h;
    skyU.uNight.value = night;
    var glow = (sun.dir[1] > -0.1 && sun.dir[1] < 0.35) ? (1.0 - Math.abs(sun.dir[1]) * 2.8) * day : 0;
    skyU.uSunGlow.value = Math.max(0, glow);
    skyU.uTime.value = clock;

    /* 云漂移 */
    if (cloudTex) { cloudDrift = clock * 0.6 * 0.08; cloudTex.offset.x = -cloudDrift; }

    var lists = [state.models || [], state.world || [], state.blocks || [], state.extra || []];
    for (var b = 0; b < lists.length; b++) {
      var L = lists[b];
      for (var i = 0; i < L.length; i++) {
        var m = L[i]; if (!m || !m._mesh) continue;
        var tf = (state.drag && state.drag.ri === i) ? state.drag : (state.transforms && state.transforms[i] ? state.transforms[i] : m);
        var px, py, pz, ms, ry, rp, sc;
        if (tf && tf.px !== undefined) { px = tf.px; py = tf.py; pz = tf.pz; ms = (tf.ms !== undefined ? tf.ms : 1); ry = tf.ry || 0; rp = tf.rp || 0; sc = (tf.sc === undefined ? 1 : tf.sc); }
        else if (b === 0) { px = (m.index || i) * 2.2; py = 0; pz = 0; ms = 1; ry = 0; rp = 0; sc = 1; }
        else { var p0 = m.pos || [0, 0, 0]; px = p0[0]; py = p0[1]; pz = p0[2]; ms = 1; ry = 0; rp = 0; sc = 1; }
        if (b === 3) { /* extra（生物）按 creatureScale/rot */
          ms = (e.creatureScale != null ? e.creatureScale : 1); ry = (e.creatureRot != null ? e.creatureRot * Math.PI / 180 : 0);
        }
        m._mesh.position.set(px, py, pz);
        /* 角色属性轨：blink 沿 Y 压扁（不改动原模型眼睛），scale 逐轴缩放，opacity 走 alpha。 */
        var props = (b === 0 && m.props) ? m.props : null;
        var sy = 1, sx = 1, sz = 1;
        if (props) {
          if (props.blink !== undefined && props.blink !== null) sy *= Math.max(0.02, 1 - Math.max(0, Math.min(1, props.blink)));
          if (Array.isArray(props.scale) && props.scale.length >= 3) {
            sx = props.scale[0] || 1; sy *= props.scale[1] || 1; sz = props.scale[2] || 1;
          }
        }
        m._mesh.scale.set(ms * sc * sx, ms * sc * sy, ms * sc * sz);
        m._mesh.rotation.set(rp, ry, 0);
        m._mesh.updateMatrix();
        m._mesh.updateMatrixWorld(true);
        var u = m._mat.uniforms;
        u.uModel.value.copy(m._mesh.matrixWorld);
        u.uProj.value.fromArray(projEls);
        u.uView.value.fromArray(viewEls);
        u.uCamPos.value.set(eye[0], eye[1], eye[2]);
        u.uLight.value.set(light[0], light[1], light[2]);
        u.uFogDens.value = (e.fog != null ? e.fog : 0.02);
        u.uFogColor.value.set((e.fogColor || [0.6, 0.72, 0.85])[0], (e.fogColor || [0.6, 0.72, 0.85])[1], (e.fogColor || [0.6, 0.72, 0.85])[2]);
        u.uLevel.value = (m.light === undefined || m.light === null) ? 1 : m.light;
        u.uTintA.value.set(m.tint ? m.tint[0] : 1, m.tint ? m.tint[1] : 1, m.tint ? m.tint[2] : 1);
        u.uAlpha.value = (props && props.opacity !== undefined && props.opacity !== null)
          ? Math.max(0, Math.min(1, props.opacity))
          : ((m.alpha === undefined || m.alpha === null) ? 1 : m.alpha);
        u.uUnlit.value = m.unlit ? 1 : 0;
        u.uAlphaTest.value = (m.alphaTest !== undefined) ? m.alphaTest : (m._layer === 'cutout' ? 0.1 : (m._layer === 'translucent' ? 0.0 : 0.05));
        if (m._tex3) { u.uTintC.value.set(0, 0, 0); u.uTintMix.value = 0; }
        else {
          var bx = m.base ? m.base[0] : 0.62, by = m.base ? m.base[1] : 0.66, bz = m.base ? m.base[2] : 0.72;
          u.uTintC.value.set(bx, by, bz); u.uTintMix.value = 1;
        }
        /* 选中高亮（仅角色） */
        if (b === 0 && state.selected === i) { u.uTintC.value.set(0.2, 0.9, 1.0); u.uTintMix.value = 0.35; }
      }
    }

    /* 云：更新相机/光照/雾/模型矩阵（漂移由 cloudTex.offset 处理，不走 uModel） */
    if (cloudMesh && cloudMat) {
      cloudMesh.updateMatrixWorld(true);
      var cu = cloudMat.uniforms;
      cu.uModel.value.copy(cloudMesh.matrixWorld);
      cu.uProj.value.fromArray(projEls);
      cu.uView.value.fromArray(viewEls);
      cu.uCamPos.value.set(eye[0], eye[1], eye[2]);
      cu.uLight.value.set(light[0], light[1], light[2]);
      cu.uFogDens.value = (e.fog != null ? e.fog : 0.02);
      var fc = (e.fogColor || [0.6, 0.72, 0.85]);
      cu.uFogColor.value.set(fc[0], fc[1], fc[2]);
      cu.uLevel.value = 1;
      cu.uAlpha.value = 0.92;
      cu.uUnlit.value = 1;
      cu.uAlphaTest.value = 0.5;
      cu.uTintA.value.set(1, 1, 1);
      cu.uTintC.value.set(1, 1, 1);
      /* uTintMix=0：云直接显示 clouds.png 的真实白色形状，不再被 (0.98,0.98,1.0)
         洗成偏蓝的色块（2026-10-06 实测云不像 MC）。MC 云为白色半透。 */
      cu.uTintMix.value = 0;
    }

    /* 选中环 */
    if (state.selected >= 0 && buckets.models[state.selected] && buckets.models[state.selected]._mesh) {
      ensureRing();
      var stf = (state.drag && state.drag.ri === state.selected) ? state.drag : (state.transforms && state.transforms[state.selected]) || buckets.models[state.selected];
      if (stf && stf.px !== undefined) { ringMesh.visible = true; ringMesh.position.set(stf.px, stf.py - 0.005, stf.pz); }
      else ringMesh.visible = false;
    } else if (ringMesh) ringMesh.visible = false;

    /* 接触阴影 */
    if (e.shadow !== false) updateShadow(projEls, viewEls, lists, state);
    else if (shadowMesh) shadowMesh.count = 0;

    /* 粒子 */
    var BBS = window.BBS;
    if (BBS && BBS.particles && BBS.particles.length) drawParticles(projEls, viewEls, right, up);
    else if (pvMesh) pvMesh.count = 0;

    /* 插件即时网格（BBS.addMesh） */
    if (state.meshes && state.meshes.length) syncMeshes(state.meshes, projEls, viewEls, eye, light, e);
    else if (buckets.meshes.length) clearBucket('meshes');

    /* ---- 渲染：天空+场景 → rt，后期 → 屏幕 ---- */
    renderer.setRenderTarget(rt);
    renderer.setClearColor(0x88aacc, 1);
    renderer.clear();
    renderer.render(scene, camera);
    renderer.setRenderTarget(null);
    var pm = postScene.children[0].material;
    pm.uniforms.uTone.value = e.tone ? 1 : 0;
    pm.uniforms.uBloom.value = e.bloom ? 1 : 0;
    renderer.render(postScene, postCam);
  }

  /* ---- 静态几何导出（OBJ） ----
     导出的是「当前帧的世界坐标快照」：角色/世界/方块/生物的烘焙 quad 已经过
     frame() 写入 mesh.matrixWorld，这里逐顶点应用该矩阵，所以拖动后的姿态会
     被如实导出。不含骨骼绑定、关键帧动画和贴图数据 —— 这是快照，不是工程。 */
  function f6(x)
  {
    var v = Math.round((x || 0) * 1000000) / 1000000;
    return Object.is(v, -0) ? '0' : String(v);
  }

  function exportObj(meta)
  {
    if (!ready || !THREE) return '';
    meta = meta || {};
    var name = String(meta.name || 'bbs_model').replace(/[^A-Za-z0-9_\-]/g, '_');
    var lines = [
      '# Rimeflow (LingPu) static mesh snapshot',
      '# tick=' + (meta.cursor || 0) + ' buckets=models,world,blocks,extra',
      'mtllib ' + name + '.mtl'
    ];
    var groups = [
      ['models', buckets.models], ['world', buckets.world],
      ['blocks', buckets.blocks], ['extra', buckets.extra]
    ];
    var v = new THREE.Vector3(), n = new THREE.Vector3(), nm = new THREE.Matrix3();
    var vOff = 0, any = false, emitted = {};

    for (var gi = 0; gi < groups.length; gi++)
    {
      var bucket = groups[gi][0], list = groups[gi][1];
      var matName = 'bbs_' + bucket;

      for (var ei = 0; ei < list.length; ei++)
      {
        var entry = list[ei], mesh = entry && entry._mesh;
        if (!mesh || !mesh.geometry) continue;
        var g = mesh.geometry, pa = g.getAttribute('position');
        var ua = g.getAttribute('uv'), na = g.getAttribute('normal');
        if (!pa || !pa.count) continue;

        mesh.updateMatrixWorld(true);
        nm.getNormalMatrix(mesh.matrixWorld);
        if (!emitted[matName]) { emitted[matName] = true; lines.push('usemtl ' + matName); }
        lines.push('g ' + bucket + '_' + ei);

        var base = vOff;
        for (var i = 0; i < pa.count; i++)
        {
          v.fromBufferAttribute(pa, i).applyMatrix4(mesh.matrixWorld);
          lines.push('v ' + f6(v.x) + ' ' + f6(v.y) + ' ' + f6(v.z));
          if (ua) lines.push('vt ' + f6(ua.getX(i)) + ' ' + f6(1 - ua.getY(i)));
          if (na)
          {
            n.fromBufferAttribute(na, i).applyMatrix3(nm).normalize();
            lines.push('vn ' + f6(n.x) + ' ' + f6(n.y) + ' ' + f6(n.z));
          }
        }
        for (var t = 0; t + 2 < pa.count; t += 3)
        {
          var a = base + t + 1, b = base + t + 2, c = base + t + 3;
          lines.push('f ' + a + '/' + a + '/' + a + ' ' + b + '/' + b + '/' + b + ' ' + c + '/' + c + '/' + c);
        }
        vOff += pa.count;
        any = true;
      }
    }
    return any ? lines.join('\n') + '\n' : '';
  }

  /* 每个桶取第一张非空贴图（data URL）。同一桶 entry 共用一张贴图时足够；
     混合贴图的世界几何只导出第一张，MTL 会如实标注，不做静默猜测。 */
  function exportObjTextures()
  {
    var out = {};
    var groups = [
      ['bbs_models', buckets.models], ['bbs_world', buckets.world],
      ['bbs_blocks', buckets.blocks], ['bbs_extra', buckets.extra]
    ];
    for (var gi = 0; gi < groups.length; gi++)
    {
      var list = groups[gi][1];
      for (var i = 0; i < list.length; i++)
      {
        var tex = list[i] && list[i].texture;
        if (typeof tex === 'string' && tex.indexOf('base64,') > 0)
        {
          out[groups[gi][0]] = tex;
          break;
        }
      }
    }
    return out;
  }

  function cross3(a, b) { return [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]; }

  /* editor.js 的 GLR 全局对象（相机/拾取/gizmo/数据模型的宿主）晚于本脚本加载 ——
     顶部 var GLR = window.GLR 拿到的是 undefined，init() 里 GLR.gl = … 会 NPE。
     editor.js 在调 init() 之前必须先 GLR3.setGLR(GLR) 把这个引用补上。 */
  function setGLR(g) { GLR = g; }

  window.GLR3 = {
    init: init, resize: resize, buildMesh: buildMesh, uploadTex: uploadTex,
    setList: setList, setModels: function (l) { return setList(l, 'models'); },
    setWorld: function (l) { return setList(l, 'world'); },
    addWorldEntry: addWorldEntry, setBlocks: function (l) { return setList(l, 'blocks'); },
    setCloud: setCloud, frame: frame, stepParticles: stepParticles, drawParticles: drawParticles,
    exportObj: exportObj, exportObjTextures: exportObjTextures,
    isReady: function () { return ready; },
    getContext: function () { return renderer ? renderer.getContext() : null; },
    setGLR: setGLR
  };
})();
