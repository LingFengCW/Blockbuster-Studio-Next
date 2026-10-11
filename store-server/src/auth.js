// 正版校验：复用游戏本体的 MC 会话 token，服务端向 Mojang 求证拥有 Java 版。
// 编辑器(Java) 侧读取 Minecraft.getInstance().getUser().getAccessToken() 发过来即可，
// 不走浏览器 Microsoft OAuth。
async function verifyMinecraft(accessToken) {
  if (!accessToken) return null;
  try {
    const r = await fetch('https://api.minecraftservices.com/entitlements/mcstore', {
      headers: { Authorization: 'Bearer ' + accessToken }
    });
    if (!r.ok) return null;
    const j = await r.json();
    if (!(Array.isArray(j.items) && j.items.length > 0)) return null; // 非正版
    const p = await fetch('https://api.minecraftservices.com/profile', {
      headers: { Authorization: 'Bearer ' + accessToken }
    });
    if (!p.ok) return null;
    const prof = await p.json();
    return { uuid: prof.id, name: prof.name };
  } catch (e) {
    return null;
  }
}

module.exports = { verifyMinecraft };
