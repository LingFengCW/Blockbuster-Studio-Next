const fs = require('fs');
const path = require('path');
const utils = require('./utils');

function safeJson(s) { try { return JSON.parse(s); } catch (e) { return []; } }

function publicUser(u) {
  return {
    id: u.id, mc_uuid: u.mc_uuid, mc_name: u.mc_name,
    display_name: u.display_name || u.mc_name, role: u.role,
    bio: u.bio || '', avatar_url: u.avatar_url || ''
  };
}

function requireUser(req, res) {
  if (!req.user) { utils.sendError(res, 401, '请先登录(正版MC账号)'); return null; }
  if (req.user.banned) { utils.sendError(res, 403, '账号已被封禁'); return null; }
  return req.user;
}

function newSession(ctx, u) {
  const now = Date.now();
  const token = utils.genToken();
  const exp = now + ctx.config.sessionTtlDays * 86400000;
  ctx.db.prepare('INSERT OR REPLACE INTO sessions(token,user_id,created_at,expires_at) VALUES(?,?,?,?)').run(token, u.id, now, exp);
  return { token, maxAge: ctx.config.sessionTtlDays * 86400 };
}

function sessionCookie(token, maxAge) {
  return `bbs_store_session=${token}; Path=/; Max-Age=${maxAge}; SameSite=Lax`;
}

async function health(req, res, ctx) { utils.sendJson(res, 200, { ok: true, time: Date.now() }); }

async function verify(req, res, ctx) {
  const b = await utils.readJson(req);
  const info = await require('./auth').verifyMinecraft(b.accessToken);
  if (!info) return utils.sendError(res, 401, 'MC 账号未验证为正版(entitlements 为空或无网络)');
  let u = ctx.db.prepare('SELECT * FROM users WHERE mc_uuid=?').get(info.uuid);
  const now = Date.now();
  if (!u) {
    ctx.db.prepare('INSERT INTO users(mc_uuid,mc_name,display_name,created_at) VALUES(?,?,?,?)').run(info.uuid, info.name, info.name, now);
    u = ctx.db.prepare('SELECT * FROM users WHERE mc_uuid=?').get(info.uuid);
  } else if (u.mc_name !== info.name) {
    ctx.db.prepare('UPDATE users SET mc_name=? WHERE id=?').run(info.name, u.id);
  }
  const s = newSession(ctx, u);
  res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8', 'Set-Cookie': sessionCookie(s.token, s.maxAge) });
  res.end(JSON.stringify({ user: publicUser(u), token: s.token }));
}

async function devLogin(req, res, ctx) {
  if (!ctx.config.devBypass) return utils.sendError(res, 403, 'devBypass disabled');
  const b = await utils.readJson(req).catch(() => ({}));
  const uuid = b.uuid || 'dev-0000-0000-0000-0000';
  const name = b.name || 'DevUser';
  let u = ctx.db.prepare('SELECT * FROM users WHERE mc_uuid=?').get(uuid);
  if (!u) {
    ctx.db.prepare('INSERT INTO users(mc_uuid,mc_name,display_name,role,created_at) VALUES(?,?,?,?,?)').run(uuid, name, name, 'admin', Date.now());
    u = ctx.db.prepare('SELECT * FROM users WHERE mc_uuid=?').get(uuid);
  }
  const s = newSession(ctx, u);
  res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8', 'Set-Cookie': sessionCookie(s.token, s.maxAge) });
  res.end(JSON.stringify({ user: publicUser(u), token: s.token, dev: true }));
}

async function logout(req, res, ctx) {
  const c = utils.parseCookies(req);
  if (c.bbs_store_session) ctx.db.prepare('DELETE FROM sessions WHERE token=?').run(c.bbs_store_session);
  utils.sendJson(res, 200, { ok: true });
}

async function me(req, res, ctx) {
  if (!req.user || req.user.banned) return utils.sendJson(res, 200, { user: null });
  utils.sendJson(res, 200, { user: publicUser(req.user) });
}

async function listTemplates(req, res, ctx) {
  const type = ctx.query.type;
  const q = ctx.query.q;
  const sort = ctx.query.sort || 'new';
  const page = Math.max(0, parseInt(ctx.query.page || '0') || 0);
  const where = ['t.status=?']; const args = ['public'];
  if (type) { where.push('t.type=?'); args.push(type); }
  if (q) { where.push('(t.title LIKE ? OR t.description LIKE ? OR t.tags LIKE ?)'); const lk = '%' + q + '%'; args.push(lk, lk, lk); }
  const order = sort === 'popular' ? 't.likes DESC' : sort === 'downloads' ? 't.downloads DESC' : 't.created_at DESC';
  const limit = 24, off = page * limit;
  const rows = ctx.db.prepare(`SELECT t.id,t.type,t.title,t.description,t.tags,t.downloads,t.likes,t.comments,t.thumb_url,t.created_at,u.mc_name,u.display_name FROM templates t JOIN users u ON u.id=t.author_id WHERE ${where.join(' AND ')} ORDER BY ${order} LIMIT ? OFFSET ?`).all(...args, limit, off);
  const total = ctx.db.prepare(`SELECT COUNT(*) c FROM templates t WHERE ${where.join(' AND ')}`).get(...args).c;
  utils.sendJson(res, 200, { items: rows.map(r => ({ ...r, tags: safeJson(r.tags) })), total, page, hasMore: (page + 1) * limit < total });
}

async function templateDetail(req, res, ctx) {
  const id = Number(ctx.params.id);
  const t = ctx.db.prepare('SELECT t.*, u.mc_name,u.display_name,u.bio,u.avatar_url FROM templates t JOIN users u ON u.id=t.author_id WHERE t.id=?').get(id);
  if (!t || t.status !== 'public') return utils.sendError(res, 404, 'not found');
  t.tags = safeJson(t.tags);
  t.meta = safeJson(t.meta || '{}'); if (Array.isArray(t.meta)) t.meta = {};
  if (req.user) t.liked = !!ctx.db.prepare('SELECT 1 FROM likes WHERE user_id=? AND template_id=?').get(req.user.id, id);
  utils.sendJson(res, 200, t);
}

async function createTemplate(req, res, ctx) {
  const u = requireUser(req, res); if (!u) return;
  const b = await utils.readJson(req);
  const type = b.type;
  if (typeof type !== 'string' || !type.trim() || type.length > 32) return utils.sendError(res, 400, 'type 必填且为长度≤32的字符串(任意类型: scene/action/model/pack/module/...)');
  const title = (b.title || '').toString().slice(0, 120);
  if (!title) return utils.sendError(res, 400, 'title 必填');
  const desc = (b.description || '').toString().slice(0, 4000);
  let tags = b.tags; if (!Array.isArray(tags)) tags = []; tags = JSON.stringify(tags.slice(0, 20).map(String));
  let meta = b.meta; if (typeof meta !== 'object' || meta === null || Array.isArray(meta)) meta = {}; meta = JSON.stringify(meta);
  const fileName = (b.fileName || 'template.bin').toString().replace(/[\\/:*?"<>|]/g, '_').slice(0, 120);
  if (!b.contentBase64) return utils.sendError(res, 400, 'contentBase64 必填');
  let buf; try { buf = Buffer.from(b.contentBase64, 'base64'); } catch (e) { return utils.sendError(res, 400, 'contentBase64 非法'); }
  if (buf.length > 200 * 1024 * 1024) return utils.sendError(res, 400, '文件过大(>200MB)');
  const now = Date.now();
  const info = ctx.db.prepare('INSERT INTO templates(author_id,type,title,description,tags,meta,file_path,file_name,file_size,version,created_at,updated_at) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)').run(u.id, type, title, desc, tags, meta, '', fileName, buf.length, '1.0', now, now);
  const id = Number(info.lastInsertRowid);
  const safe = `${id}_${fileName}`;
  fs.writeFileSync(path.join(ctx.config.dataDir, 'files', safe), buf);
  ctx.db.prepare('UPDATE templates SET file_path=? WHERE id=?').run(safe, id);
  let thumbUrl = '';
  if (b.thumbBase64) {
    try {
      const tb = Buffer.from(b.thumbBase64, 'base64');
      if (tb.length < 10 * 1024 * 1024) {
        fs.writeFileSync(path.join(ctx.config.dataDir, 'thumbs', id + '.png'), tb);
        thumbUrl = ctx.config.publicBase + '/api/thumbs/' + id;
        ctx.db.prepare('UPDATE templates SET thumb_url=? WHERE id=?').run(thumbUrl, id);
      }
    } catch (e) { /* 缩略图可选 */ }
  }
  utils.sendJson(res, 201, { id, title, type, meta: (() => { try { const j = JSON.parse(meta); return j && typeof j === 'object' ? j : {}; } catch (e) { return {}; } })(), thumb_url: thumbUrl });
}

async function downloadFile(req, res, ctx) {
  const id = Number(ctx.params.id);
  const t = ctx.db.prepare('SELECT * FROM templates WHERE id=? AND status=?').get(id, 'public');
  if (!t) return utils.sendError(res, 404, 'not found');
  const fp = path.join(ctx.config.dataDir, 'files', t.file_path);
  if (!fs.existsSync(fp)) return utils.sendError(res, 404, 'file missing');
  ctx.db.prepare('UPDATE templates SET downloads=downloads+1 WHERE id=?').run(id);
  res.writeHead(200, {
    'Content-Type': 'application/octet-stream',
    'Content-Disposition': `attachment; filename="${encodeURIComponent(t.file_name)}"`,
    'Content-Length': t.file_size
  });
  const stream = fs.createReadStream(fp);
  stream.on('error', () => { if (!res.destroyed) res.destroy(); });
  stream.pipe(res);
}

async function serveThumb(req, res, ctx) {
  const id = ctx.params.id;
  const fp = path.join(ctx.config.dataDir, 'thumbs', id + '.png');
  if (!fs.existsSync(fp)) return utils.sendError(res, 404, 'no thumb');
  res.writeHead(200, { 'Content-Type': 'image/png' });
  const stream = fs.createReadStream(fp);
  stream.on('error', () => { if (!res.destroyed) res.destroy(); });
  stream.pipe(res);
}

async function toggleLike(req, res, ctx) {
  const u = requireUser(req, res); if (!u) return;
  const id = Number(ctx.params.id);
  const t = ctx.db.prepare('SELECT id,status FROM templates WHERE id=?').get(id);
  if (!t || t.status !== 'public') return utils.sendError(res, 404, 'not found');
  const ex = ctx.db.prepare('SELECT 1 FROM likes WHERE user_id=? AND template_id=?').get(u.id, id);
  if (ex) {
    ctx.db.prepare('DELETE FROM likes WHERE user_id=? AND template_id=?').run(u.id, id);
    ctx.db.prepare('UPDATE templates SET likes=likes-1 WHERE id=?').run(id);
  } else {
    ctx.db.prepare('INSERT OR IGNORE INTO likes(user_id,template_id,created_at) VALUES(?,?,?)').run(u.id, id, Date.now());
    ctx.db.prepare('UPDATE templates SET likes=likes+1 WHERE id=?').run(id);
  }
  const likes = ctx.db.prepare('SELECT likes FROM templates WHERE id=?').get(id).likes;
  utils.sendJson(res, 200, { liked: !ex, likes });
}

async function listComments(req, res, ctx) {
  const id = Number(ctx.params.id);
  const rows = ctx.db.prepare('SELECT c.id,c.parent_id,c.content,c.created_at,c.removed,u.mc_name,u.display_name FROM comments c JOIN users u ON u.id=c.user_id WHERE c.template_id=? ORDER BY c.created_at ASC').all(id);
  utils.sendJson(res, 200, { items: rows });
}

async function addComment(req, res, ctx) {
  const u = requireUser(req, res); if (!u) return;
  const id = Number(ctx.params.id);
  const t = ctx.db.prepare('SELECT id,status FROM templates WHERE id=?').get(id);
  if (!t || t.status !== 'public') return utils.sendError(res, 404, 'not found');
  const b = await utils.readJson(req);
  const content = (b.content || '').toString().slice(0, 1000);
  if (!content.trim()) return utils.sendError(res, 400, '内容为空');
  const parent = b.parentId ? Number(b.parentId) : null;
  const info = ctx.db.prepare('INSERT INTO comments(template_id,user_id,parent_id,content,created_at) VALUES(?,?,?,?,?)').run(id, u.id, parent, content, Date.now());
  ctx.db.prepare('UPDATE templates SET comments=comments+1 WHERE id=?').run(id);
  utils.sendJson(res, 201, { id: Number(info.lastInsertRowid) });
}

async function userProfile(req, res, ctx) {
  const uid = ctx.params.uid;
  let u;
  if (/^\d+$/.test(uid)) u = ctx.db.prepare('SELECT * FROM users WHERE id=?').get(Number(uid));
  else u = ctx.db.prepare('SELECT * FROM users WHERE mc_uuid=?').get(uid);
  if (!u) return utils.sendError(res, 404, 'not found');
  const templateCount = ctx.db.prepare('SELECT COUNT(*) c FROM templates WHERE author_id=? AND status=?').get(u.id, 'public').c;
  const followers = ctx.db.prepare('SELECT COUNT(*) c FROM follows WHERE followee_id=?').get(u.id).c;
  let following = null;
  if (req.user) following = !!ctx.db.prepare('SELECT 1 FROM follows WHERE follower_id=? AND followee_id=?').get(req.user.id, u.id);
  utils.sendJson(res, 200, { user: publicUser(u), templateCount, followers, following });
}

async function toggleFollow(req, res, ctx) {
  const u = requireUser(req, res); if (!u) return;
  const uid = ctx.params.uid;
  let target;
  if (/^\d+$/.test(uid)) target = ctx.db.prepare('SELECT id FROM users WHERE id=?').get(Number(uid));
  else target = ctx.db.prepare('SELECT id FROM users WHERE mc_uuid=?').get(uid);
  if (!target) return utils.sendError(res, 404, 'not found');
  if (target.id === u.id) return utils.sendError(res, 400, '不能关注自己');
  const ex = ctx.db.prepare('SELECT 1 FROM follows WHERE follower_id=? AND followee_id=?').get(u.id, target.id);
  if (ex) ctx.db.prepare('DELETE FROM follows WHERE follower_id=? AND followee_id=?').run(u.id, target.id);
  else ctx.db.prepare('INSERT OR IGNORE INTO follows(follower_id,followee_id,created_at) VALUES(?,?,?)').run(u.id, target.id, Date.now());
  utils.sendJson(res, 200, { following: !ex });
}

async function feed(req, res, ctx) {
  let rows;
  if (req.user) {
    const fids = ctx.db.prepare('SELECT followee_id FROM follows WHERE follower_id=?').all(req.user.id).map(r => r.followee_id);
    if (fids.length) {
      const ph = fids.map(() => '?').join(',');
      rows = ctx.db.prepare(`SELECT t.id,t.type,t.title,t.thumb_url,t.created_at,u.mc_name FROM templates t JOIN users u ON u.id=t.author_id WHERE t.status='public' AND t.author_id IN (${ph}) ORDER BY t.created_at DESC LIMIT 60`).all(...fids);
    } else {
      rows = ctx.db.prepare(`SELECT t.id,t.type,t.title,t.thumb_url,t.created_at,u.mc_name FROM templates t JOIN users u ON u.id=t.author_id WHERE t.status='public' ORDER BY t.created_at DESC LIMIT 40`).all();
    }
  } else {
    rows = ctx.db.prepare(`SELECT t.id,t.type,t.title,t.thumb_url,t.created_at,u.mc_name FROM templates t JOIN users u ON u.id=t.author_id WHERE t.status='public' ORDER BY t.created_at DESC LIMIT 40`).all();
  }
  utils.sendJson(res, 200, { items: rows });
}

async function search(req, res, ctx) {
  const q = ctx.query.q || '';
  const lk = '%' + q + '%';
  const templates = ctx.db.prepare(`SELECT t.id,t.type,t.title,t.thumb_url FROM templates t WHERE t.status='public' AND (t.title LIKE ? OR t.description LIKE ? OR t.tags LIKE ?) ORDER BY t.likes DESC LIMIT 20`).all(lk, lk, lk);
  const users = ctx.db.prepare(`SELECT id,mc_name,display_name,avatar_url FROM users WHERE mc_name LIKE ? OR display_name LIKE ? ORDER BY mc_name LIMIT 20`).all(lk, lk);
  utils.sendJson(res, 200, { templates, users });
}

async function createReport(req, res, ctx) {
  const u = requireUser(req, res); if (!u) return;
  const b = await utils.readJson(req);
  if (!['template', 'comment'].includes(b.kind)) return utils.sendError(res, 400, 'kind invalid');
  const tid = Number(b.targetId); if (!tid) return utils.sendError(res, 400, 'targetId required');
  const reason = (b.reason || '').toString().slice(0, 500);
  ctx.db.prepare('INSERT INTO reports(kind,target_id,reporter_id,reason,created_at) VALUES(?,?,?,?,?)').run(b.kind, tid, u.id, reason, Date.now());
  utils.sendJson(res, 201, { ok: true });
}

// ---- 管理后台 ----
function needAdmin(req, res, ctx) {
  if (!utils.isAdmin(req.user, ctx.config)) { utils.sendError(res, 403, '需要管理员权限'); return false; }
  return true;
}

async function adminRemoveTemplate(req, res, ctx) {
  if (!needAdmin(req, res, ctx)) return;
  ctx.db.prepare("UPDATE templates SET status='removed' WHERE id=?").run(Number(ctx.params.id));
  utils.sendJson(res, 200, { ok: true });
}
async function adminRestoreTemplate(req, res, ctx) {
  if (!needAdmin(req, res, ctx)) return;
  ctx.db.prepare("UPDATE templates SET status='public' WHERE id=?").run(Number(ctx.params.id));
  utils.sendJson(res, 200, { ok: true });
}
async function adminRemoveComment(req, res, ctx) {
  if (!needAdmin(req, res, ctx)) return;
  const cid = Number(ctx.params.cid);
  ctx.db.prepare('UPDATE comments SET removed=1 WHERE id=?').run(cid);
  ctx.db.prepare('UPDATE templates SET comments=comments-1 WHERE id=(SELECT template_id FROM comments WHERE id=?)').run(cid);
  utils.sendJson(res, 200, { ok: true });
}
async function adminBan(req, res, ctx) {
  if (!needAdmin(req, res, ctx)) return;
  const uid = ctx.params.uid;
  let u; if (/^\d+$/.test(uid)) u = ctx.db.prepare('SELECT id FROM users WHERE id=?').get(Number(uid));
  else u = ctx.db.prepare('SELECT id FROM users WHERE mc_uuid=?').get(uid);
  if (!u) return utils.sendError(res, 404, 'not found');
  const b = await utils.readJson(req).catch(() => ({}));
  ctx.db.prepare('UPDATE users SET banned=1, ban_reason=? WHERE id=?').run(b.reason || '', u.id);
  utils.sendJson(res, 200, { ok: true });
}
async function adminUnban(req, res, ctx) {
  if (!needAdmin(req, res, ctx)) return;
  const uid = ctx.params.uid;
  let u; if (/^\d+$/.test(uid)) u = ctx.db.prepare('SELECT id FROM users WHERE id=?').get(Number(uid));
  else u = ctx.db.prepare('SELECT id FROM users WHERE mc_uuid=?').get(uid);
  if (!u) return utils.sendError(res, 404, 'not found');
  ctx.db.prepare('UPDATE users SET banned=0, ban_reason=? WHERE id=?').run('', u.id);
  utils.sendJson(res, 200, { ok: true });
}
async function adminListReports(req, res, ctx) {
  if (!needAdmin(req, res, ctx)) return;
  const rows = ctx.db.prepare('SELECT * FROM reports WHERE handled=0 ORDER BY created_at DESC').all();
  utils.sendJson(res, 200, { items: rows });
}
async function adminHandleReport(req, res, ctx) {
  if (!needAdmin(req, res, ctx)) return;
  ctx.db.prepare('UPDATE reports SET handled=1 WHERE id=?').run(Number(ctx.params.rid));
  utils.sendJson(res, 200, { ok: true });
}

module.exports = {
  health, verify, devLogin, logout, me,
  listTemplates, templateDetail, createTemplate, downloadFile, serveThumb,
  toggleLike, listComments, addComment, userProfile, toggleFollow,
  feed, search, createReport,
  adminRemoveTemplate, adminRestoreTemplate, adminRemoveComment,
  adminBan, adminUnban, adminListReports, adminHandleReport
};
