const http = require('http');
const path = require('path');
const utils = require('./utils');
const api = require('./api');

const config = require('../config.json');
const dataDir = path.resolve(__dirname, '..', config.dataDir || 'data');
config.dataDir = dataDir;
utils.setConfig(config);
const db = require('./db').init(dataDir);

function getUser(req) {
  const c = utils.parseCookies(req);
  const tok = c.bbs_store_session;
  if (!tok) return null;
  const row = db.prepare('SELECT s.user_id, s.expires_at, u.* FROM sessions s JOIN users u ON u.id=s.user_id WHERE s.token=?').get(tok);
  if (!row) return null;
  if (row.expires_at < Date.now()) { db.prepare('DELETE FROM sessions WHERE token=?').run(tok); return null; }
  if (row.banned) return { banned: true, id: row.id, mc_uuid: row.mc_uuid };
  return row;
}

const routes = [
  ['GET', '/api/health', api.health],
  ['POST', '/api/auth/verify', api.verify],
  ['POST', '/api/auth/dev', api.devLogin],
  ['POST', '/api/auth/logout', api.logout],
  ['GET', '/api/me', api.me],
  ['GET', '/api/templates', api.listTemplates],
  ['POST', '/api/templates', api.createTemplate],
  ['GET', '/api/templates/:id/file', api.downloadFile],
  ['GET', '/api/templates/:id', api.templateDetail],
  ['POST', '/api/templates/:id/like', api.toggleLike],
  ['GET', '/api/templates/:id/comments', api.listComments],
  ['POST', '/api/templates/:id/comments', api.addComment],
  ['GET', '/api/users/:uid', api.userProfile],
  ['POST', '/api/users/:uid/follow', api.toggleFollow],
  ['GET', '/api/feed', api.feed],
  ['GET', '/api/search', api.search],
  ['POST', '/api/reports', api.createReport],
  ['POST', '/api/admin/templates/:id/remove', api.adminRemoveTemplate],
  ['POST', '/api/admin/templates/:id/restore', api.adminRestoreTemplate],
  ['POST', '/api/admin/comments/:cid/remove', api.adminRemoveComment],
  ['POST', '/api/admin/users/:uid/ban', api.adminBan],
  ['POST', '/api/admin/users/:uid/unban', api.adminUnban],
  ['GET', '/api/admin/reports', api.adminListReports],
  ['POST', '/api/admin/reports/:rid/handle', api.adminHandleReport],
  ['GET', '/api/thumbs/:id', api.serveThumb]
];

function matchRoute(method, pathname) {
  for (const [m, p, h] of routes) {
    if (m !== method) continue;
    if (p === pathname) return { h, params: {} };
    const pp = p.split('/'); const sp = pathname.split('/');
    if (pp.length !== sp.length) continue;
    const params = {}; let ok = true;
    for (let i = 0; i < pp.length; i++) {
      if (pp[i].startsWith(':')) params[pp[i].slice(1)] = decodeURIComponent(sp[i]);
      else if (pp[i] !== sp[i]) { ok = false; break; }
    }
    if (ok) return { h, params };
  }
  return null;
}

const server = http.createServer(async (req, res) => {
  try {
    const u = new URL(req.url, 'http://localhost');
    const pathname = decodeURIComponent(u.pathname);

    /* 浏览器/MCEF 预检：community 客户端跨 IP 带 cookie，必须回显具体 Origin，
     * 不能用 '*'（credentials:true 与 '*' 互斥）。config.corsOrigin 显式配置时以它为准。 */
    const origin = req.headers.origin || '';
    if (config.corsOrigin) utils.setConfig(Object.assign({}, config, { corsOrigin: config.corsOrigin }));
    else if (origin) utils.setConfig(Object.assign({}, config, { corsOrigin: origin }));

    if (req.method === 'OPTIONS') {
      res.writeHead(204, utils.corsHeaders());
      res.end();
      return;
    }

    const r = matchRoute(req.method, pathname);
    if (!r) { utils.sendError(res, 404, 'not found'); return; }
    const ctx = { db, config, query: Object.fromEntries(u.searchParams), params: r.params };
    req.user = getUser(req);
    await r.h(req, res, ctx);
  } catch (e) {
    console.error('[handler error]', e && e.stack ? e.stack : e);
    if (!res.headersSent) utils.sendError(res, 500, e.message || 'error');
    else if (!res.destroyed) res.destroy();
  }
});

process.on('unhandledRejection', e => console.error('[unhandledRejection]', e));

server.listen(config.port, config.host, () => {
  console.log(`BBS store server listening on http://[${config.host}]:${config.port}  (dataDir=${dataDir})`);
});
