package lingfeng.bbsnext.mixin;

import lingfeng.bbsnext.BBSMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public class ServerWorldMixin
{
    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    public void onAddFreshEntity(Entity entity, CallbackInfoReturnable<Boolean> info)
    {
        BBSMod.getActions().spawnedEntity(entity);
    }
}