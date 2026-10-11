package lingfeng.bbsnext;

import lingfeng.bbsnext.BBSModClient;
import net.fabricmc.api.ClientModInitializer;

/** 客户端入口，对应 {@link BBSNextMod}：入口归 lingfeng，实现委托给上游类。 */
public class BBSNextModClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        new BBSModClient().onInitializeClient();
    }
}
