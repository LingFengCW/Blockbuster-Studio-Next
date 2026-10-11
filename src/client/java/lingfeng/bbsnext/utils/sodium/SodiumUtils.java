package lingfeng.bbsnext.utils.sodium;

import lingfeng.bbsnext.forms.renderers.utils.RecolorVertexSodiumConsumer;
import lingfeng.bbsnext.utils.colors.Color;
import com.mojang.blaze3d.vertex.VertexConsumer;

public class SodiumUtils
{
    public static VertexConsumer createVertexBuffer(VertexConsumer b, Color color)
    {
        return new RecolorVertexSodiumConsumer(b);
    }
}
