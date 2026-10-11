package lingfeng.bbsnext.network;

import net.minecraft.network.FriendlyByteBuf;

public interface IBufferReceiver
{
    public void receiveBuffer(byte[] bytes, FriendlyByteBuf buf);
}