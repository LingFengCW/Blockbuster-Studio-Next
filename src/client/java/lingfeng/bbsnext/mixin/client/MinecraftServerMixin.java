package lingfeng.bbsnext.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.utils.VideoRecorder;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.BooleanSupplier;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin
{
    /* MC 26.2: tick was renamed to tickServer and no longer re-invokes an
     * overload internally, so the whole method is wrapped instead of an
     * inner INVOKE. */
    @WrapMethod(method = "tickServer")
    private void onTick(BooleanSupplier supplier, Operation<Void> original)
    {
        VideoRecorder videoRecorder = BBSModClient.getVideoRecorder();

        if (videoRecorder.isRecording())
        {
            /* The recorder is meant to advance serverTicks per captured frame so the
             * server is ticked in lock-step; if no frames are pending (capture
             * stalled, or recorder state is inconsistent) we must still tick the
             * server at least once, otherwise the integrated server starves and the
             * world never finishes loading ("stuck on loading"). */
            int pending = videoRecorder.serverTicks - videoRecorder.lastServerTicks;

            if (pending > 0)
            {
                for (int i = 0; i < pending; i++)
                {
                    original.call(supplier);

                    videoRecorder.lastServerTicks += 1;
                }
            }
            else
            {
                original.call(supplier);
            }
        }
        else
        {
            original.call(supplier);
        }
    }
}
