package lingfeng.bbsnext.client.renderer.item;

import com.mojang.blaze3d.systems.RenderSystem;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.blocks.entities.ModelBlockEntity;
import lingfeng.bbsnext.blocks.entities.ModelProperties;
import lingfeng.bbsnext.forms.FormUtilsClient;
import lingfeng.bbsnext.forms.entities.IEntity;
import lingfeng.bbsnext.forms.entities.StubEntity;
import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.forms.renderers.FormRenderType;
import lingfeng.bbsnext.forms.renderers.FormRenderingContext;
import lingfeng.bbsnext.utils.PoseStackUtils;
import lingfeng.bbsnext.utils.pose.Transform;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class ModelBlockItemRenderer
{
    private Map<ItemStack, Item> map = new HashMap<>();

    public void update()
    {
        Iterator<Item> it = this.map.values().iterator();

        while (it.hasNext())
        {
            Item item = it.next();

            if (item.expiration <= 0)
            {
                it.remove();
            }

            item.expiration -= 1;
            item.entity.getProperties().update(item.formEntity);
            item.formEntity.update();
        }
    }

    public void render(ItemStack stack, ItemDisplayContext mode, PoseStack matrices, VertexConsumer vertexConsumers, int light, int overlay)
    {
        Item item = this.get(stack);

        if (item != null)
        {
            ModelProperties properties = item.entity.getProperties();
            Form form = properties.getForm(mode);

            if (form != null)
            {
                item.expiration = 20;

                Transform transform = properties.getTransform(mode);

                matrices.pushPose();
                matrices.translate(0.5F, 0F, 0.5F);
                PoseStackUtils.applyTransform(matrices, transform);

                FormUtilsClient.render(form, new FormRenderingContext()
                    .set(FormRenderType.fromModelMode(mode), item.formEntity, matrices, light, overlay, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false))
                    .camera((net.minecraft.client.Camera) null));

                matrices.popPose();
            }
        }
    }

    public Item get(ItemStack stack)
    {
        if (stack == null || stack.getItem() != BBSMod.MODEL_BLOCK_ITEM)
        {
            return null;
        }

        if (this.map.containsKey(stack))
        {
            return this.map.get(stack);
        }

        var component = stack.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA);
        ModelBlockEntity entity = new ModelBlockEntity(BlockPos.ZERO, BBSMod.MODEL_BLOCK.defaultBlockState());
        Item item = new Item(entity);

        this.map.put(stack, item);

        if (component == null)
        {
            return item;
        }

        // [MC 26.2] TypedEntityData.getTag() → loadInto(BlockEntity, HolderLookup.Provider)
        component.loadInto(entity, Minecraft.getInstance().level.registryAccess());

        return item;
    }

    public static class Item
    {
        public ModelBlockEntity entity;
        public IEntity formEntity;
        public int expiration = 20;

        public Item(ModelBlockEntity entity)
        {
            this.entity = entity;
            this.formEntity = new StubEntity(Minecraft.getInstance().level);
        }
    }
}


