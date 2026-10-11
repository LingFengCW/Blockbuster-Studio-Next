package lingfeng.bbsnext.mixin.client;

import net.dimaskama.mcef.impl.MCEFBrowserImpl;
import net.minecraft.client.input.CharacterEvent;
import org.cef.browser.CefBrowser;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 非 ASCII 字符（中文等）的输入适配。
 *
 * <p>MCEF 送字符只有一条路：
 * {@code onCharTyped} → AWT {@code KeyEvent(KEY_TYPED)} → JCEF 的 Windows 分支
 * 把 {@code keyChar} 直接当作 {@code windows_key_code} 交给 CEF。
 * 离屏渲染下这条路对非 ASCII 不可靠；而 JCEF 的 Java 层并没有暴露 IME
 * （{@code CefBrowser} / {@code CefBrowser_N} 里都没有 {@code ImeSetComposition}
 * / {@code ImeCommitText}），宿主无法从 CEF 一侧补齐。</p>
 *
 * <p>所以在这一层把非 ASCII 交给页面里聚焦的输入框。ASCII 仍走 MCEF
 * 原路径，不改动 —— 那条路是通的。</p>
 */
@Mixin(value = MCEFBrowserImpl.class, remap = false)
public abstract class MCEFBrowserMixin
{
    @Inject(method = "onCharTyped", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void bbsnext$insertNonAscii(CharacterEvent event, CallbackInfo info)
    {
        int codepoint = event.codepoint();

        if (codepoint < 0x80)
        {
            return;
        }

        String text = new String(Character.toChars(codepoint));

        if (text.isEmpty())
        {
            return;
        }

        CefBrowser browser = ((MCEFBrowserImpl) (Object) this).getCefBrowser();

        if (browser == null)
        {
            return;
        }

        browser.executeJavaScript(
            "window.__bbsInsertText ? window.__bbsInsertText(" + bbsnext$quote(text) + ") : false", null, 0);

        info.cancel();
    }

    /** 全部转成四位十六进制转义序列 —— 中文直接放进 JS 字符串字面量会碰到编码转换，
     *  转义后没有这个风险。 */
    @Unique
    private static String bbsnext$quote(String text)
    {
        StringBuilder sb = new StringBuilder(text.length() * 6 + 2);

        sb.append('"');

        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);

            if (c >= 0x20 && c < 0x7F && c != '"' && c != '\\')
            {
                sb.append(c);
            }
            else
            {
                sb.append(String.format("\\u%04x", (int) c));
            }
        }

        sb.append('"');

        return sb.toString();
    }
}
