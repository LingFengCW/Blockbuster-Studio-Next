package lingfeng.bbsnext.cubic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import lingfeng.bbsnext.cubic.data.model.Model;
import lingfeng.bbsnext.cubic.data.model.ModelGroup;
import lingfeng.bbsnext.utils.MathUtils;
import lingfeng.bbsnext.utils.PoseStackUtils;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * 模型骨骼矩阵采集器。
 *
 * <p>递归遍历模型分组，把每组最终的变换矩阵与原点矩阵记录下来，
 * 供动画骨骼 / 时间轴姿态预览使用。这是纯数据采集，不触碰任何渲染管线。</p>
 */
public class ModelMatrixCapture
{
    private final List<Matrix4f> matrices = new ArrayList<>();
    private final List<Matrix4f> origins = new ArrayList<>();

    public ModelMatrixCapture(Model model)
    {
        for (int i = 0; i < model.getAllGroupKeys().size(); i++)
        {
            this.matrices.add(new Matrix4f());
            this.origins.add(new Matrix4f());
        }
    }

    public List<Matrix4f> getMatrices()
    {
        return this.matrices;
    }

    public List<Matrix4f> getOrigins()
    {
        return this.origins;
    }

    public void capture(Model model)
    {
        PoseStack stack = new PoseStack();

        for (ModelGroup group : model.topGroups)
        {
            this.captureGroup(stack, group);
        }
    }

    private void captureGroup(PoseStack stack, ModelGroup group)
    {
        stack.pushPose();

        Vector3f translate = group.current.translate;
        Vector3f pivot = group.initial.translate;

        stack.translate(
            -(translate.x - pivot.x) / 16F,
            (translate.y - pivot.y) / 16F,
            (translate.z - pivot.z) / 16F
        );

        this.origins.get(group.index).set(stack.last().pose());

        stack.translate(pivot.x / 16F, pivot.y / 16F, pivot.z / 16F);
        this.rotate(stack, group);
        PoseStackUtils.scaleStack(stack, group.current.scale.x, group.current.scale.y, group.current.scale.z);
        stack.translate(-pivot.x / 16F, -pivot.y / 16F, -pivot.z / 16F);

        this.matrices.get(group.index).set(stack.last().pose());

        for (ModelGroup child : group.children)
        {
            this.captureGroup(stack, child);
        }

        stack.popPose();
    }

    private void rotate(PoseStack stack, ModelGroup group)
    {
        if (group.current.rotate.z != 0F) stack.mulPose(Axis.ZP.rotation(MathUtils.toRad(group.current.rotate.z)));
        if (group.current.rotate.y != 0F) stack.mulPose(Axis.YP.rotation(MathUtils.toRad(group.current.rotate.y)));
        if (group.current.rotate.x != 0F) stack.mulPose(Axis.XP.rotation(MathUtils.toRad(group.current.rotate.x)));

        if (group.current.rotate2.z != 0F) stack.mulPose(Axis.ZP.rotation(MathUtils.toRad(group.current.rotate2.z)));
        if (group.current.rotate2.y != 0F) stack.mulPose(Axis.YP.rotation(MathUtils.toRad(group.current.rotate2.y)));
        if (group.current.rotate2.x != 0F) stack.mulPose(Axis.XP.rotation(MathUtils.toRad(group.current.rotate2.x)));
    }
}
