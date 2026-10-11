package lingfeng.bbsnext.cubic.model.extract;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.actors.ItemDefinition;
import lingfeng.bbsnext.actors.ItemLibrary;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 「自动扒原版」的入口：给一个原版物品 id，扒出它的模型与贴图，落成一个 {@code .bsi} 定义。
 *
 * <p>走 MC 的资源管理器（见 {@link VanillaModelExtractor}），所以**材质包栈天然生效** ——
 * 扒到的是当前启用材质包那一版，跟游戏里看到的一致。</p>
 */
public class ItemImporter
{
    /**
     * 扒一个原版物品 → 写 {@code bbs-n/actthing/<名字>.bsi}。成功返回定义，失败返回 null。
     *
     * <p>物品模型的查找规则与 MC 一致：{@code <ns>:item/<path>}，即
     * {@code assets/<ns>/models/item/<path>.json}（再跟随它自己的 parent 链）。</p>
     */
    public static ItemDefinition importVanilla(String itemId)
    {
        Identifier id = parse(itemId);

        if (id == null)
        {
            return null;
        }

        /* 26.2 的注册表 get 返回 Optional<Reference<T>> */
        var found = BuiltInRegistries.ITEM.get(id);
        Item item = found.isEmpty() ? null : found.get().value();

        if (item == null)
        {
            return null;
        }

        Identifier modelId = Identifier.fromNamespaceAndPath(id.getNamespace(), "item/" + id.getPath());
        List<String> textures = VanillaModelExtractor.extractTextures(modelId);

        ItemDefinition def = new ItemDefinition();

        def.id = id.getNamespace() + ":" + id.getPath();
        def.name = displayName(item, id);
        def.modelSource = ItemDefinition.SOURCE_VANILLA;
        def.modelRef = def.id;
        def.texture = textures.isEmpty() ? "" : textures.get(0);

        ItemLibrary.save(def);

        BBSMod.LOGGER.info("[ItemImporter] 已扒出 {} → {}（贴图 {} 张）",
            def.id, ItemLibrary.fileNameFor(def), textures.size());

        return def;
    }

    private static String displayName(Item item, Identifier id)
    {
        try
        {
            String name = new ItemStack(item).getHoverName().getString();

            if (name != null && !name.isEmpty())
            {
                return name;
            }
        }
        catch (Throwable ignored)
        {
            /* 物品没有翻译键之类的边角情况，退回注册名 */
        }

        return id.getPath();
    }

    private static Identifier parse(String value)
    {
        if (value == null || value.trim().isEmpty())
        {
            return null;
        }

        String text = value.trim();

        if (text.indexOf(':') < 0)
        {
            text = "minecraft:" + text;
        }

        try
        {
            return Identifier.parse(text);
        }
        catch (Throwable ignored)
        {
            return null;
        }
    }
}
