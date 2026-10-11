package lingfeng.bbsnext.distribution;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.actors.ActorDefinition;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.replays.ActionGroup;
import lingfeng.bbsnext.film.replays.Replay;
import lingfeng.bbsnext.forms.forms.ModelForm;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.utils.clips.Clip;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 作品包依赖收集器 —— 泠沨定稿：「作品文件要把所有的依赖都打包进去」。
 *
 * <p>从项目场景（{@link Film} 集合）里把用到的<b>外部文件依赖</b>全部挖出来，
 * 塞进 {@link WorkPackage.Spec}：</p>
 * <ul>
 *   <li>角色库引用：{@code Replay.actions} 里的 {@link ActionGroup} 就是 {@code .bsac} 动作；</li>
 *   <li>模型文件：{@code ModelForm.model} / {@code modelGroup}（{@code group:a|b} 拆开逐个收），
 *       在 {@code assets/models/} 下按文件名主干匹配出实际文件；</li>
 *   <li>贴图：{@code ModelForm.texture} 与 {@code .bsa} config 顶层的 {@code texture} 键，
 *       都是 {@code assets} 内相对路径，原样收；</li>
 *   <li>模型文件内部引用的贴图：bbmodel/bobj JSON 的 {@code textures} 数组里
 *       非内嵌（非 {@code data:}）的条目，视为 {@code assets} 相对路径一并收。</li>
 * </ul>
 *
 * <p>原版实体 / 方块 / 原版粒子贴图不收 —— 那些是游戏自带资源，不是「依赖」。</p>
 */
public final class WorkPackageDependencies
{
    private WorkPackageDependencies() {}

    /**
     * 扫描场景集合，把全部外部依赖填进 spec（asset / action 条目，去重幂等）。
     * 调用方在此之前先把角色 / 物品定义放好 —— 本方法只做「补依赖」。
     */
    public static void collect(WorkPackage.Spec spec, Collection<Film> films)
    {
        Set<String> assets = new LinkedHashSet<>();
        Set<String> packedActions = new HashSet<>();

        for (Film film : films)
        {
            if (film == null)
            {
                continue;
            }

            for (Replay replay : film.replays.getList())
            {
                if (replay == null)
                {
                    continue;
                }

                /* 动作：Replay.actions 里的 ActionGroup = .bsac 库文件 */
                for (Clip clip : replay.actions.get())
                {
                    if (!(clip instanceof ActionGroup) || !packedActions.add(clip.getId()))
                    {
                        continue;
                    }

                    spec.action(clip);
                }

                /* 模型角色：ModelForm 引用的模型文件与贴图 */
                if (replay.form.get() instanceof ModelForm form)
                {
                    collectModelForm(spec, form, assets);
                }
            }
        }

        /* .bsa config 顶层 texture（ModelInstance.applyConfig 吃的键） */
        for (ActorDefinition def : spec.actors)
        {
            String texture = def.config.getString("texture", "");

            if (!texture.isEmpty() && !texture.startsWith("minecraft:"))
            {
                assets.add(normalize(texture));
            }
        }

        /* 模型文件内部引用的贴图（bbmodel "textures" 数组）—— 二轮展开 */
        for (String path : new LinkedHashSet<>(assets))
        {
            collectModelInternalTextures(path, assets);
        }

        for (String path : assets)
        {
            spec.asset(path);
        }
    }

    /* ----------------------- ModelForm ----------------------- */

    private static void collectModelForm(WorkPackage.Spec spec, ModelForm form, Set<String> assets)
    {
        /* model 与 modelGroup（group:a|b|c 循环组）：每一段都是 models/ 下的一个模型 */
        collectModelRef(spec, form.model.get(), assets);
        collectModelRef(spec, form.modelGroup.get(), assets);

        /* 贴图：assets 内相对路径（Link.source == assets 才是外部资产） */
        Link texture = form.texture.get();

        if (texture != null && Link.isAssets(texture) && !texture.path.isEmpty())
        {
            assets.add(texture.path);
        }
    }

    private static void collectModelRef(WorkPackage.Spec spec, String ref, Set<String> assets)
    {
        if (ref == null || ref.isEmpty())
        {
            return;
        }

        if (ref.startsWith("group:"))
        {
            for (String part : ref.substring("group:".length()).split("\\|"))
            {
                addModelAsset(spec, part.trim(), assets);
            }
        }
        else
        {
            addModelAsset(spec, ref.trim(), assets);
        }
    }

    /** 模型名（无扩展名）→ 在 assets/models 下找实际文件（主干匹配）。 */
    private static void addModelAsset(WorkPackage.Spec spec, String modelName, Set<String> assets)
    {
        if (modelName.isEmpty())
        {
            return;
        }

        File models = BBSMod.getAssetsPath("models");
        File hit = findStem(models, modelName);

        if (hit != null)
        {
            assets.add("models/" + hit.getName());
        }
    }

    /** 在 folder（递归一层不看子目录，模型库是平铺惯例）里找「文件名去掉扩展名 == stem」的文件。 */
    private static File findStem(File folder, String stem)
    {
        File[] files = folder == null ? null : folder.listFiles();

        if (files == null)
        {
            return null;
        }

        for (File file : files)
        {
            String name = file.getName();
            int dot = name.lastIndexOf('.');

            if (file.isFile() && dot > 0 && name.substring(0, dot).equals(stem))
            {
                return file;
            }
        }

        /* 兜底：引用里本来就带扩展名（models/x.bbmodel 这种写法） */
        File direct = new File(folder, stem);

        return direct.isFile() ? direct : null;
    }

    /* ----------------------- 模型内部贴图 ----------------------- */

    /**
     * bbmodel / bobj 都是 JSON：里面 {@code textures} 数组的字符串条目，
     * 非内嵌（{@code data:}）非占位（{@code #}）的，就是 assets 内相对路径。
     * 解析失败（vox / 二进制 / 手写坏档）静默跳过 —— 打包不能因为一个坏文件中断。
     */
    private static void collectModelInternalTextures(String modelPath, Set<String> assets)
    {
        String lower = modelPath.toLowerCase();

        if (!lower.endsWith(".bbmodel") && !lower.endsWith(".bobj") && !lower.endsWith(".json"))
        {
            return;
        }

        File file = BBSMod.getAssetsPath(modelPath);

        if (!file.isFile())
        {
            return;
        }

        try
        {
            JsonObject root = JsonParser.parseString(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).getAsJsonObject();
            JsonElement textures = root.get("textures");

            if (textures == null || !textures.isJsonArray())
            {
                return;
            }

            for (JsonElement el : (JsonArray) textures)
            {
                if (!el.isJsonPrimitive())
                {
                    continue;
                }

                String ref = el.getAsString();

                if (ref.isEmpty() || ref.startsWith("data:") || ref.startsWith("#") || ref.startsWith("minecraft:"))
                {
                    continue;
                }

                assets.add(normalize(ref));
            }
        }
        catch (Exception ignored)
        {}
    }

    /* ----------------------- 小工具 ----------------------- */

    /** 统一成 assets 内相对路径（'/' 分隔，剥掉开头的 "assets:" 或 "./"）。 */
    private static String normalize(String path)
    {
        String s = path.replace('\\', '/');

        if (s.startsWith("assets:"))
        {
            s = s.substring("assets:".length());
        }

        while (s.startsWith("./"))
        {
            s = s.substring(2);
        }

        return s;
    }
}
