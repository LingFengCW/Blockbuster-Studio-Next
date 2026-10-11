package lingfeng.bbsnext.events.register;

import lingfeng.bbsnext.resources.AssetProvider;

public class RegisterSourcePacksEvent
{
    public final AssetProvider provider;

    public RegisterSourcePacksEvent(AssetProvider provider)
    {
        this.provider = provider;
    }
}
