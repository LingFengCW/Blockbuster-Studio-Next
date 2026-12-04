const crypto = require('crypto');

/* 社区后端给 MCEF 页面跨 IP 访问：允许任意来源（公开社区），带 cookie 凭证，
 * 并放通 MCEF/浏览器预检用到的头。若某服务器要收紧，填 config.corsOrigin 即可。
 * 用模块级 config（server 启动时注入），避免改动所有 sendJson 调用点。 */
let serverConfig = {};

function setConfig(config) { serverConfig = config || {}; }

function corsHeaders() {
  const origin = serverConfig.corsOrigin || '*';
  return {
    'Access-Control-Allow-Origin': origin,
    'Access-Control-Allow-Credentials': 'true',
    'Access-Control-Allow-Headers': 'Content-Type, Authorization',
    'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
    'Access-Control-Max-Age': '86400'
  };
}

function sendJson(res, code, obj) {
  res.writeHead(code, Object.assign({ 'Content-Type': 'application/json; charset=utf-8' }, corsHeaders()));
  res.end(JSON.stringify(obj));
}

function sendError(res, code, msg) {
  res.writeHead(code, Object.assign({ 'Content-Type': 'application/json; charset=utf-8' }, corsHeaders()));
  res.end(JSON.stringify({ error: msg }));
}

function readBody(req) {
  return new Promise((resolve, reject) => {
    const chunks = [];
    let size = 0;
    req.on('data', c => {
      size += c.length;
      if (size > 200 * 1024 * 1024) { req.destroy(); reject(new Error('body too large')); }
      chunks.push(c);
    });
    req.on('end', () => resolve(Buffer.concat(chunks)));
    req.on('error', reject);
  });
}

async function readJson(req) {
  const b = await readBody(req);
  if (!b.length) return {};
  try { return JSON.parse(b.toString('utf8')); }
  catch (e) { throw new Error('invalid json'); }
}

function parseCookies(req) {
  const h = req.headers.cookie;
  const out = {};
  if (!h) return out;
  h.split(';').forEach(p => {
    const i = p.indexOf('=');
    if (i < 0) return;
    out[p.slice(0, i).trim()] = decodeURIComponent(p.slice(i + 1).trim());
  });
  return out;
}

function genToken() { return crypto.randomBytes(32).toString('hex'); }

function isAdmin(user, config) {
  return !!user && (user.role === 'admin' || (config.admins || []).includes(user.mc_uuid));
}

module.exports = { sendJson, sendError, readJson, parseCookies, genToken, isAdmin, corsHeaders, setConfig };
