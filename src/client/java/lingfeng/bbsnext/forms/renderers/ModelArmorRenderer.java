package lingfeng.bbsnext.forms.renderers;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import lingfeng.bbsnext.cubic.model.ArmorType;
import lingfeng.bbsnext.forms.entities.IEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.Map;

/**
 * 模型盔甲部件渲染器。
 *
 * <p>用原版玩家模型作为盔甲几何根，按装备槽输出对应部件顶点。</p>
 */
public class ModelArmorRenderer
{
    private static final Map<String, Identifier> TEXTURE_CACHE = Maps.newHashMap();

    private final HumanoidModel innerModel;
    private final HumanoidModel outerModel;

    public ModelArmorRenderer(EntityModelSet modelSet, boolean slim)
    {
        ModelLayerLocation layer = slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER;

        this.innerModel = new HumanoidModel(modelSet.bakeLayer(layer));
        this.outerModel = new HumanoidModel(modelSet.bakeLayer(layer));
    }

    public void renderSlot(PoseStack matrices, VertexConsumer vertices, IEntity entity, EquipmentSlot slot, ArmorType type, int light)
    {
        this.renderParts(this.getModel(slot).root(), matrices, vertices, light);
    }

    private void renderParts(ModelPart part, PoseStack matrices, VertexConsumer vertices, int light)
    {
        part.render(matrices, vertices, light, 0, 0xFF000000);
    }

    private HumanoidModel getModel(EquipmentSlot slot)
    {
        return slot == EquipmentSlot.LEGS ? this.innerModel : this.outerModel;
    }

    private Identifier getTexture(EquipmentSlot slot, boolean secondLayer, String overlay)
    {
        String id = "textures/models/armor/" + slot.getName() + "_layer_" + (secondLayer ? 2 : 1) + (overlay == null ? "" : "_" + overlay) + ".png";

        return TEXTURE_CACHE.computeIfAbsent(id, Identifier::parse);
    }
}
