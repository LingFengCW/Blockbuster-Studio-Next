// @name 电影感（内置）
// @kind post
// @appliesTo global,camera,replay
precision mediump float;

/* BBS NEXT 内置特效：电影感后处理
 *
 * 这是可编辑的特效文件。改动后重开编辑器预览即生效；删除本文件则回退到
 * glr3.js 的基线 POST_FS。
 *
 * 可用 uniform（由 glr3.js 的 postScene 材质提供，不要声明额外 uniform）：
 *   uSrc   sampler2D  离屏渲染结果
 *   uTexel vec2       1/视口宽高，用于邻域采样
 *   uTone  float      「色调」开关（设置 → 场景光照）
 *   uBloom float      「泛光」开关
 *
 * 刻意不实现暗角（vignette）：画面四角不应被压暗，这是明确的产品决定。
 * 不要再加回来；改本文件也请保持四角亮度不受位置影响。
 *
 * 输入 vUV 为 0..1 屏幕坐标。必须写 gl_FragColor。
 */

varying vec2 vUV;
uniform sampler2D uSrc;
uniform vec2 uTexel;
uniform float uTone;
uniform float uBloom;

void main() {
    vec3 c = texture2D(uSrc, vUV).rgb;

    /* 泛光：5x5 阈值采样，与基线 POST_FS 行为一致，保证原开关不失效。 */
    if (uBloom > 0.5) {
        vec3 bloom = vec3(0.0);
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                vec3 s = texture2D(uSrc, vUV + vec2(float(i), float(j)) * uTexel * 2.0).rgb;
                bloom += max(s - 0.6, 0.0);
            }
        }
        c += (bloom / 25.0) * 0.55;
    }

    /* 色调：对比度 + 饱和度微调，与基线 POST_FS 一致。 */
    if (uTone > 0.5) {
        c = (c - 0.5) * 1.06 + 0.5;
        float g = dot(c, vec3(0.299, 0.587, 0.114));
        c = mix(vec3(g), c, 1.06);
    }

    gl_FragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
