package lingfeng.bbsnext.ui.film;

import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.camera.clips.misc.Subtitle;
import lingfeng.bbsnext.client.BBSShaders;
import lingfeng.bbsnext.graphics.texture.Texture;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.ui.framework.elements.utils.Batcher2D;
import lingfeng.bbsnext.ui.framework.elements.utils.FontRenderer;
import lingfeng.bbsnext.utils.PoseStackUtils;
import lingfeng.bbsnext.utils.StringUtils;
import lingfeng.bbsnext.utils.colors.Colors;
import lingfeng.bbsnext.utils.pose.Transform;
import net.minecraft.client.Minecraft;
import lingfeng.bbsnext.client.ShaderProgram;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public class UISubtitleRenderer
{
    /**
     * 字幕纹理：旧版通过离屏 framebuffer 中转，但 MC26.2 下 framebuffer 的
     * bind/clear 已是空操作，真正用到的只有纹理本体。这里直接用纹理，
     * 不再保留 framebuffer / framebuffer manager 这两个中间层。
     */
    private static Texture getSubtitleTexture()
    {
        Texture texture = BBSModClient.getTextures().getTexture(Link.bbs("camera_subtitles"));

        if (texture == null)
        {
            texture = BBSModClient.getTextures().createTexture(Link.bbs("camera_subtitles"));
        }

        return texture;
    }

    public static void renderSubtitles(PoseStack stack, Batcher2D batcher, List<Subtitle> subtitles)
    {
        if (subtitles.isEmpty())
        {
            return;
        }

        ShaderProgram program = BBSShaders.getSubtitlesProgram();
        int blurUniform = program.getUniformLocation("Blur");
        int textureSizeUniform = program.getUniformLocation("TextureSize");
        Supplier<ShaderProgram> supplier = () -> program;

        com.mojang.blaze3d.pipeline.RenderTarget fb = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        int width = fb.width;
        int height = fb.height;

        Matrix4f cache = new Matrix4f(new org.joml.Matrix4f());

        width /= 2;
        height /= 2;

        Texture texture = getSubtitleTexture();
        Matrix4f ortho = new Matrix4f().ortho(0, width, height, 0, -100, 100);
        FontRenderer font = Batcher2D.getDefaultTextRenderer();

        for (Subtitle subtitle : subtitles)
        {
            float alpha = Colors.getA(subtitle.color);

            if (alpha <= 0)
            {
                continue;
            }

            String label = StringUtils.processColoredText(subtitle.label);
            int w = 0;
            int h = 0;
            int x = (int) (width * subtitle.windowX + subtitle.x);
            int y = (int) (height * subtitle.windowY + subtitle.y);
            float scale = subtitle.size;
            int subColor = subtitle.color;

            List<String> strings = subtitle.maxWidth <= 10 ? Arrays.asList(label) : font.wrap(label, subtitle.maxWidth);

            for (String string : strings)
            {
                w = Math.max(w, font.getWidth(string.trim()));
            }

            h = (strings.size() - 1) * subtitle.lineHeight + font.getHeight();

            int fw = (int) ((w + 10) * scale);
            int fh = (int) ((h + 10) * scale);

            texture.setSize(fw, fh);

            int yy = 5;

            for (String string : strings)
            {
                string = string.trim();

                int xx = 5 + (w - font.getWidth(string)) / 2;

                if (Colors.getA(subtitle.backgroundColor) > 0)
                {
                    batcher.textCard(string, xx, yy, Colors.setA(subColor, 1F), Colors.mulA(subtitle.backgroundColor, (int) (alpha * 255F)), (int) subtitle.backgroundOffset, subtitle.textShadow);
                }
                else
                {
                    batcher.text(string, xx, yy, Colors.setA(subColor, 1F), subtitle.textShadow);
                }

                yy += subtitle.lineHeight;
            }

            /* Render the texture */
            /* fb binding removed in MC 26.2 */

            /* setProjectionMatrix removed in MC 26.2 */

            Transform transform = new Transform();

            transform.lerp(subtitle.transform, 1F - subtitle.factor);

            stack.pushPose();
            stack.translate(x, y, 0);
            PoseStackUtils.applyTransform(stack, transform);

            if (blurUniform >= 0)
            {
                program.setUniform(blurUniform, subtitle.shadow, subtitle.shadowOpaque ? 1F : 0F, 0F, 0F);
            }

            if (textureSizeUniform >= 0)
            {
                program.setUniform(textureSizeUniform, (float) texture.width, (float) texture.height, 0F, 0F);
            }

            // enableBlend removed in MC 26.2;

            batcher.texturedBox(supplier, texture.id, Colors.setA(Colors.WHITE, alpha), -fw * subtitle.anchorX, -fh * subtitle.anchorY, texture.width, texture.height, 0, 0, texture.width, texture.height, texture.width, texture.height);

            stack.popPose();
        }

        /* setProjectionMatrix removed in MC 26.2 */
    }
}



