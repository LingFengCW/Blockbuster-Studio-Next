package lingfeng.bbsnext;

import lingfeng.bbsnext.BBSMod;
import net.fabricmc.api.ModInitializer;

/**
 * 泠瀑（BBS-NEXT）的正式入口。
 *
 * 以前 fabric.mod.json 直接把 {@code lingfeng.bbsnext.BBSMod} 当入口 —— 那是 fork 来的上游类。
 * 现在入口收到本模组自己的包名下：入口是 {@code lingfeng.bbsnext}，上游类只作为「运行实现」被委托调用。
 * 这样入口归属清晰，也不必把上游几百个类一次性搬包就能正确编译运行。
 */
public class BBSNextMod implements ModInitializer
{
    @Override
    public void onInitialize()
    {
        new BBSMod().onInitialize();
    }
}
