package lingfeng.bbsnext;

import lingfeng.bbsnext.actions.ActionManager;
import lingfeng.bbsnext.actions.types.AttackActionClip;
import lingfeng.bbsnext.actions.types.DamageActionClip;
import lingfeng.bbsnext.actions.types.SwipeActionClip;
import lingfeng.bbsnext.actions.types.LocomotionActionClip;
import lingfeng.bbsnext.actions.types.PathActionClip;
import lingfeng.bbsnext.actions.types.RecordedPathActionClip;
import lingfeng.bbsnext.actions.types.ScriptActionClip;
import lingfeng.bbsnext.actions.types.blocks.BreakBlockActionClip;
import lingfeng.bbsnext.actions.types.blocks.InteractBlockActionClip;
import lingfeng.bbsnext.actions.types.blocks.PlaceBlockActionClip;
import lingfeng.bbsnext.actions.types.chat.ChatActionClip;
import lingfeng.bbsnext.actions.types.chat.CommandActionClip;
import lingfeng.bbsnext.actions.types.item.ItemDropActionClip;
import lingfeng.bbsnext.actions.types.item.UseBlockItemActionClip;
import lingfeng.bbsnext.actions.types.item.UseItemActionClip;
import lingfeng.bbsnext.blocks.ModelBlock;
import lingfeng.bbsnext.blocks.entities.ModelBlockEntity;
import lingfeng.bbsnext.blocks.entities.ModelProperties;
import lingfeng.bbsnext.camera.clips.ClipFactoryData;
import lingfeng.bbsnext.camera.clips.converters.DollyToKeyframeConverter;
import lingfeng.bbsnext.camera.clips.converters.DollyToPathConverter;
import lingfeng.bbsnext.camera.clips.converters.IdleConverter;
import lingfeng.bbsnext.camera.clips.converters.IdleToDollyConverter;
import lingfeng.bbsnext.camera.clips.converters.IdleToKeyframeConverter;
import lingfeng.bbsnext.camera.clips.converters.IdleToPathConverter;
import lingfeng.bbsnext.camera.clips.converters.PathToDollyConverter;
import lingfeng.bbsnext.camera.clips.converters.PathToKeyframeConverter;
import lingfeng.bbsnext.camera.clips.misc.AudioClip;
import lingfeng.bbsnext.camera.clips.misc.CurveClip;
import lingfeng.bbsnext.camera.clips.misc.SubtitleClip;
import lingfeng.bbsnext.camera.clips.modifiers.AngleClip;
import lingfeng.bbsnext.camera.clips.modifiers.DollyZoomClip;
import lingfeng.bbsnext.camera.clips.modifiers.DragClip;
import lingfeng.bbsnext.camera.clips.modifiers.LookClip;
import lingfeng.bbsnext.camera.clips.modifiers.MathClip;
import lingfeng.bbsnext.camera.clips.modifiers.OrbitClip;
import lingfeng.bbsnext.camera.clips.modifiers.RemapperClip;
import lingfeng.bbsnext.camera.clips.modifiers.ShakeClip;
import lingfeng.bbsnext.camera.clips.modifiers.TrackerClip;
import lingfeng.bbsnext.camera.clips.modifiers.TranslateClip;
import lingfeng.bbsnext.camera.clips.overwrite.DollyClip;
import lingfeng.bbsnext.camera.clips.overwrite.IdleClip;
import lingfeng.bbsnext.camera.clips.overwrite.KeyframeClip;
import lingfeng.bbsnext.camera.clips.overwrite.PathClip;
import lingfeng.bbsnext.entity.ActorEntity;
import lingfeng.bbsnext.entity.GunProjectileEntity;
import lingfeng.bbsnext.events.BBSAddonMod;
import lingfeng.bbsnext.events.EventBus;
import lingfeng.bbsnext.plugins.PluginManager;
import lingfeng.bbsnext.events.register.RegisterSettingsEvent;
import lingfeng.bbsnext.events.register.RegisterSourcePacksEvent;
import lingfeng.bbsnext.film.FilmManager;
import lingfeng.bbsnext.forms.FormArchitect;
import lingfeng.bbsnext.forms.forms.AnchorForm;
import lingfeng.bbsnext.forms.forms.BillboardForm;
import lingfeng.bbsnext.forms.forms.BlockForm;
import lingfeng.bbsnext.forms.forms.ExtrudedForm;
import lingfeng.bbsnext.forms.forms.FramebufferForm;
import lingfeng.bbsnext.forms.forms.ItemForm;
import lingfeng.bbsnext.forms.forms.LabelForm;
import lingfeng.bbsnext.forms.forms.MobForm;
import lingfeng.bbsnext.forms.forms.ModelForm;
import lingfeng.bbsnext.forms.forms.ParticleForm;
import lingfeng.bbsnext.forms.forms.TrailForm;
import lingfeng.bbsnext.forms.forms.VanillaParticleForm;
import lingfeng.bbsnext.items.GunItem;
import lingfeng.bbsnext.network.ServerNetwork;
import lingfeng.bbsnext.resources.AssetProvider;
import lingfeng.bbsnext.resources.ISourcePack;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.resources.packs.DynamicSourcePack;
import lingfeng.bbsnext.resources.packs.ExternalAssetsSourcePack;
import lingfeng.bbsnext.resources.packs.InternalAssetsSourcePack;
import lingfeng.bbsnext.settings.Settings;
import lingfeng.bbsnext.settings.SettingsBuilder;
import lingfeng.bbsnext.settings.SettingsManager;
import lingfeng.bbsnext.ui.utils.icons.Icon;
import lingfeng.bbsnext.ui.utils.icons.Icons;
import lingfeng.bbsnext.film.replays.ActionGroup;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.colors.Colors;
import lingfeng.bbsnext.utils.factory.MapFactory;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;



import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;





import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.LevelResource;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BBSMod implements ModInitializer
{
    public static final String MOD_ID = "bbs";
    public static final Logger LOGGER = LoggerFactory.getLogger("BBS");

    public static final EventBus events = new EventBus();

    private static ActionManager actions;
    private static PluginManager pluginManager;

    /* Important folders */
    private static File gameFolder;
    private static File assetsFolder;
    private static File settingsFolder;

    /* Core services */
    private static AssetProvider provider;
    private static DynamicSourcePack dynamicSourcePack;
    private static ExternalAssetsSourcePack originalSourcePack;

    /* Foundation services */
    private static SettingsManager settings;
    private static FormArchitect forms;

    /* Data */
    private static FilmManager films;

    private static List<Runnable> runnables = new ArrayList<>();

    private static MapFactory<Clip, ClipFactoryData> factoryCameraClips;
    private static MapFactory<Clip, ClipFactoryData> factoryActionClips;

    public static EntityType<ActorEntity> ACTOR_ENTITY;
    public static EntityType<GunProjectileEntity> GUN_PROJECTILE_ENTITY;

    public static Block MODEL_BLOCK;
    public static Block CHROMA_RED_BLOCK;
    public static Block CHROMA_GREEN_BLOCK;
    public static Block CHROMA_BLUE_BLOCK;
    public static Block CHROMA_CYAN_BLOCK;
    public static Block CHROMA_MAGENTA_BLOCK;
    public static Block CHROMA_YELLOW_BLOCK;
    public static Block CHROMA_BLACK_BLOCK;
    public static Block CHROMA_WHITE_BLOCK;

    public static BlockItem MODEL_BLOCK_ITEM;
    public static GunItem GUN_ITEM;
    public static BlockItem CHROMA_RED_BLOCK_ITEM;
    public static BlockItem CHROMA_GREEN_BLOCK_ITEM;
    public static BlockItem CHROMA_BLUE_BLOCK_ITEM;
    public static BlockItem CHROMA_CYAN_BLOCK_ITEM;
    public static BlockItem CHROMA_MAGENTA_BLOCK_ITEM;
    public static BlockItem CHROMA_YELLOW_BLOCK_ITEM;
    public static BlockItem CHROMA_BLACK_BLOCK_ITEM;
    public static BlockItem CHROMA_WHITE_BLOCK_ITEM;

    public static GameRule BBS_EDITING_RULE;

    public static BlockEntityType<ModelBlockEntity> MODEL_BLOCK_ENTITY;

    public static CreativeModeTab ITEM_GROUP;

    public static final SoundEvent CLICK = registerSound("click");

    private static SoundEvent registerSound(String path)
    {
        Identifier id = Identifier.parse(MOD_ID + ":" + path);

        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    private static File worldFolder;

    private static EntityType registerActor()
    {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.parse(MOD_ID + ":actor"));

        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
            EntityType.Builder.of(ActorEntity::new, MobCategory.MISC)
                .sized(0.6F, 1.8F)
                .build(key));
    }

    private static EntityType registerGunProjectile()
    {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.parse(MOD_ID + ":gun_projectile"));

        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
            EntityType.Builder.of(GunProjectileEntity::new, MobCategory.MISC)
                .sized(0.25F, 0.25F)
                .build(key));
    }

    private static BlockEntityType<ModelBlockEntity> registerModelBlockEntity()
    {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Identifier.parse(MOD_ID + ":model"),
            FabricBlockEntityTypeBuilder.create(ModelBlockEntity::new, MODEL_BLOCK).build());
    }

    private static CreativeModeTab registerItemGroup()
    {
        return FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(MODEL_BLOCK_ITEM))
            .title(Component.translatable("itemGroup.bbs.main"))
            .displayItems((context, entries) ->
            {
                entries.accept(MODEL_BLOCK_ITEM);
                entries.accept(CHROMA_RED_BLOCK_ITEM);
                entries.accept(CHROMA_GREEN_BLOCK_ITEM);
                entries.accept(CHROMA_BLUE_BLOCK_ITEM);
                entries.accept(CHROMA_CYAN_BLOCK_ITEM);
                entries.accept(CHROMA_MAGENTA_BLOCK_ITEM);
                entries.accept(CHROMA_YELLOW_BLOCK_ITEM);
                entries.accept(CHROMA_BLACK_BLOCK_ITEM);
                entries.accept(CHROMA_WHITE_BLOCK_ITEM);
                entries.accept(GUN_ITEM);
            })
            .build();
    }

    private static Block createChromaBlock(ResourceKey<Block> key)
    {
        return new Block(BlockBehaviour.Properties.of()
            .setId(key)
            .noLootTable()
            .requiresCorrectToolForDrops()
            .strength(-1F, 3600000F));
    }

    private static ItemStack createModelBlockStack(Link texture)
    {
        ItemStack stack = new ItemStack(MODEL_BLOCK_ITEM);
        ModelBlockEntity entity = new ModelBlockEntity(BlockPos.ZERO, MODEL_BLOCK.defaultBlockState());
        CompoundTag nbt = new CompoundTag();
        BillboardForm form = new BillboardForm();
        ModelProperties properties = entity.getProperties();

        form.transform.get().translate.set(0F, 0.5F, 0F);
        form.texture.set(texture);
        properties.setForm(form);
        properties.getTransformFirstPerson().translate.set(0F, 0F, -0.25F);

        CompoundTag compound = entity.saveWithFullMetadata(net.minecraft.core.RegistryAccess.EMPTY);

        nbt.put("BlockEntityTag", compound);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(nbt));

        return stack;
    }

    /**
     * Main folder, where all the other folders are located.
     */
    public static File getGameFolder()
    {
        return gameFolder;
    }

    public static File getGamePath(String path)
    {
        return new File(gameFolder, path);
    }

    public static PluginManager getPluginManager()
    {
        return pluginManager;
    }

    /**
     * Assets folder within game's folder. It's used to store any assets that can
     * be loaded by {@link #provider}.
     */
    public static File getAssetsFolder()
    {
        ISourcePack sourcePack = getDynamicSourcePack().getSourcePack();

        if (sourcePack instanceof ExternalAssetsSourcePack pack)
        {
            return pack.getFolder();
        }

        return assetsFolder;
    }

    public static File getAudioFolder()
    {
        return getAssetsPath("audio");
    }

    public static File getAssetsPath(String path)
    {
        return new File(getAssetsFolder(), path);
    }

    public static File getAudioCacheFolder()
    {
        return getSettingsPath("audio_cache");
    }

    /**
     * Config folder within game's folder. It's used to store any configuration
     * files.
     */
    public static File getSettingsFolder()
    {
        return settingsFolder;
    }

    public static File getSettingsPath(String path)
    {
        /* Project isolation: when a project is active, all BBS data (forms,
         * categories, animation data, ...) is scoped to that project's own
         * directory so different works never share or overwrite state. */
        lingfeng.bbsnext.projects.BBSProject project = lingfeng.bbsnext.projects.ProjectManager.get().getCurrent();

        if (project != null)
        {
            return project.getDirectory().resolve("settings").resolve(path).toFile();
        }

        return new File(settingsFolder, path);
    }

    public static File getExportFolder()
    {
        return getGamePath("export");
    }

    /**
     * 泠瀑：角色定义（.bsa）的落盘目录。新建的与自动生成的都进这里。
     * 目录由插件启动时自动创建（见 BBSModClient 的 create-folders 段），**不需要用户手动建**。
     */
    public static File getActFolder()
    {
        return getGamePath("bbs-n/act");
    }

    /** 泠瀑：自定义物品定义的落盘目录，同上由插件自动创建。 */
    public static File getActThingFolder()
    {
        return getGamePath("bbs-n/actthing");
    }

    /**
     * 泠瀑：动作（动作组）的落盘目录 —— **一个动作一个文件**（{@code .bsac}）。
     * 与 act / actthing 并列，同样由插件启动时自动创建，不需要用户手动建。
     */
    public static File getActionFolder()
    {
        return getGamePath("bbs-n/action");
    }

    /**
     * 泠瀑：模块（{@code .bsm} 能力包）的落盘目录，与 act / actthing / action 并列。
     * 由插件启动时自动创建，不需要用户手动建。模块是角色身上的「能力包」，自包含
     * zip（内部 {@code module.json} 自描述），不耦合 bbs-fs（规范 §1.4 红线）。
     */
    public static File getModuleFolder()
    {
        return getGamePath("bbs-n/mod");
    }

    public static ActionManager getActions()
    {
        return actions;
    }

    public static AssetProvider getProvider()
    {
        return provider;
    }

    public static DynamicSourcePack getDynamicSourcePack()
    {
        return dynamicSourcePack;
    }

    public static ExternalAssetsSourcePack getOriginalSourcePack()
    {
        return originalSourcePack;
    }

    public static SettingsManager getSettings()
    {
        return settings;
    }

    public static FormArchitect getForms()
    {
        return forms;
    }

    public static FilmManager getFilms()
    {
        return films;
    }

    public static MapFactory<Clip, ClipFactoryData> getFactoryCameraClips()
    {
        return factoryCameraClips;
    }

    public static MapFactory<Clip, ClipFactoryData> getFactoryActionClips()
    {
        return factoryActionClips;
    }

    @Override
    public void onInitialize()
    {
        /* Core */
        gameFolder = net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().toFile();
        assetsFolder = new File(gameFolder, "config/bbs/assets");
        settingsFolder = new File(gameFolder, "config/bbs/settings");

        assetsFolder.mkdirs();

        /* Plugin mechanism #1: Fabric mods that declare a "bbs-addon" entrypoint. */
        FabricLoader.getInstance()
            .getEntrypointContainers("bbs-addon", BBSAddonMod.class)
            .forEach((container) ->
            {
                events.register(container.getEntrypoint());
            });

        /* Plugin mechanism #2: user script plugins dropped into <gameDir>/bbsnplugin/.
           Loaded here (before events are posted) so scripts can subscribe in time. */
        pluginManager = new PluginManager();
        pluginManager.load();

        actions = new ActionManager();

        originalSourcePack = new ExternalAssetsSourcePack(Link.ASSETS, assetsFolder).providesFiles();
        dynamicSourcePack = new DynamicSourcePack(originalSourcePack);
        provider = new AssetProvider();
        provider.register(dynamicSourcePack);
        provider.register(new InternalAssetsSourcePack());

        events.post(new RegisterSourcePacksEvent(provider));

        settings = new SettingsManager();
        forms = new FormArchitect();
        forms
            .register(Link.bbs("billboard"), BillboardForm.class, null)
            .register(Link.bbs("label"), LabelForm.class, null)
            .register(Link.bbs("model"), ModelForm.class, null)
            .register(Link.bbs("particle"), ParticleForm.class, null)
            .register(Link.bbs("extruded"), ExtrudedForm.class, null)
            .register(Link.bbs("block"), BlockForm.class, null)
            .register(Link.bbs("item"), ItemForm.class, null)
            .register(Link.bbs("anchor"), AnchorForm.class, null)
            .register(Link.bbs("mob"), MobForm.class, null)
            .register(Link.bbs("vanilla_particles"), VanillaParticleForm.class, null)
            .register(Link.bbs("trail"), TrailForm.class, null)
            .register(Link.bbs("framebuffer"), FramebufferForm.class, null);

        /* The server side loads films through this manager (ServerNetwork), so it
         * must look where the editor actually writes them: the active project's
         * scenes folder (see SceneManager). Binding it to the MC world folder
         * made every film request from the preview world fail with a
         * FileNotFoundException, because project data lives outside the save. */
        films = new FilmManager(() ->
        {
            lingfeng.bbsnext.projects.BBSProject project = lingfeng.bbsnext.projects.ProjectManager.get().getCurrent();

            if (project != null)
            {
                return project.getDirectory().resolve(lingfeng.bbsnext.projects.SceneManager.SCENES_DIR).toFile();
            }

            return new File(worldFolder, "bbs/films");
        });

        /* Register camera clips */
        factoryCameraClips = new MapFactory<Clip, ClipFactoryData>()
            .register(Link.bbs("idle"), IdleClip.class, new ClipFactoryData(Icons.FRUSTUM, 0x159e64)
                .withConverter(Link.bbs("dolly"), new IdleToDollyConverter())
                .withConverter(Link.bbs("path"), new IdleToPathConverter())
                .withConverter(Link.bbs("keyframe"), new IdleToKeyframeConverter()))
            .register(Link.bbs("dolly"), DollyClip.class, new ClipFactoryData(Icons.CAMERA, 0xffa500)
                .withConverter(Link.bbs("idle"), IdleConverter.CONVERTER)
                .withConverter(Link.bbs("path"), new DollyToPathConverter())
                .withConverter(Link.bbs("keyframe"), new DollyToKeyframeConverter()))
            .register(Link.bbs("path"), PathClip.class, new ClipFactoryData(Icons.GALLERY, 0x6820ad)
                .withConverter(Link.bbs("idle"), IdleConverter.CONVERTER)
                .withConverter(Link.bbs("dolly"), new PathToDollyConverter())
                .withConverter(Link.bbs("keyframe"), new PathToKeyframeConverter()))
            .register(Link.bbs("keyframe"), KeyframeClip.class, new ClipFactoryData(Icons.CURVES, 0xde2e9f)
                .withConverter(Link.bbs("idle"), IdleConverter.CONVERTER))
            .register(Link.bbs("translate"), TranslateClip.class, new ClipFactoryData(Icons.UPLOAD, 0x4ba03e))
            .register(Link.bbs("angle"), AngleClip.class, new ClipFactoryData(Icons.ARC, 0xd77a0a))
            .register(Link.bbs("drag"), DragClip.class, new ClipFactoryData(Icons.FADING, 0x4baff7))
            .register(Link.bbs("shake"), ShakeClip.class, new ClipFactoryData(Icons.EXCHANGE, 0x159e64))
            .register(Link.bbs("math"), MathClip.class, new ClipFactoryData(Icons.GRAPH, 0x6820ad))
            .register(Link.bbs("look"), LookClip.class, new ClipFactoryData(Icons.VISIBLE, 0x197fff))
            .register(Link.bbs("orbit"), OrbitClip.class, new ClipFactoryData(Icons.GLOBE, 0xd82253))
            .register(Link.bbs("remapper"), RemapperClip.class, new ClipFactoryData(Icons.TIME, 0x222222))
            .register(Link.bbs("audio"), AudioClip.class, new ClipFactoryData(Icons.SOUND, 0xffc825))
            .register(Link.bbs("subtitle"), SubtitleClip.class, new ClipFactoryData(Icons.FONT, 0x888899))
            .register(Link.bbs("curve"), CurveClip.class, new ClipFactoryData(Icons.ARC, 0xff1493))
            .register(Link.bbs("tracker"), TrackerClip.class, new ClipFactoryData(Icons.USER, 0xffffff))
            .register(Link.bbs("dolly_zoom"), DollyZoomClip.class, new ClipFactoryData(Icons.FILTER, 0x7d56c9));

        factoryActionClips = new MapFactory<Clip, ClipFactoryData>()
            .register(Link.bbs("chat"), ChatActionClip.class, new ClipFactoryData(Icons.BUBBLE, Colors.YELLOW))
            .register(Link.bbs("command"), CommandActionClip.class, new ClipFactoryData(Icons.PROPERTIES, Colors.ACTIVE))
            .register(Link.bbs("place_block"), PlaceBlockActionClip.class, new ClipFactoryData(Icons.BLOCK, Colors.INACTIVE))
            .register(Link.bbs("interact_block"), InteractBlockActionClip.class, new ClipFactoryData(Icons.FULLSCREEN, Colors.MAGENTA))
            .register(Link.bbs("break_block"), BreakBlockActionClip.class, new ClipFactoryData(Icons.BULLET, Colors.GREEN))
            .register(Link.bbs("use_item"), UseItemActionClip.class, new ClipFactoryData(Icons.POINTER, Colors.BLUE))
            .register(Link.bbs("use_block_item"), UseBlockItemActionClip.class, new ClipFactoryData(Icons.BUCKET, Colors.CYAN))
            .register(Link.bbs("drop_item"), ItemDropActionClip.class, new ClipFactoryData(Icons.ARROW_DOWN, Colors.DEEP_PINK))
            .register(Link.bbs("attack"), AttackActionClip.class, new ClipFactoryData(Icons.DROP, Colors.RED))
            .register(Link.bbs("damage"), DamageActionClip.class, new ClipFactoryData(Icons.SKULL, Colors.CURSOR))
            .register(Link.bbs("swipe"), SwipeActionClip.class, new ClipFactoryData(Icons.LIMB, Colors.ORANGE))
            .register(Link.bbs("locomotion"), LocomotionActionClip.class, new ClipFactoryData(Icons.USER, Colors.GREEN))
            .register(Link.bbs("recorded_path"), RecordedPathActionClip.class, new ClipFactoryData(Icons.USER, Colors.ACTIVE))
            .register(Link.bbs("path_follow"), PathActionClip.class, new ClipFactoryData(Icons.GRAPH, Colors.CYAN))
            .register(Link.bbs("script"), ScriptActionClip.class, new ClipFactoryData(Icons.PROCESSOR, Colors.MAGENTA))
            .register(Link.bbs("action_group"), ActionGroup.class, new ClipFactoryData(Icons.LIST, Colors.ORANGE));

        setupConfig(Icons.PROCESSOR, "bbs", new File(settingsFolder, "bbs.json"), BBSSettings::register);

        events.post(new RegisterSettingsEvent());

        /* Networking */
        ServerNetwork.setup();

        /* Commands */
        CommandRegistrationCallback.EVENT.register(BBSCommands::register);

        /* Event listener */
        registerEvents();

        /* Blocks */
        MODEL_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
            ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":model")),
            new ModelBlock(BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":model")))
                .noOcclusion().strength(0F)));
        CHROMA_RED_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
            ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_red")),
            createChromaBlock(ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_red"))));
        CHROMA_GREEN_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
            ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_green")),
            createChromaBlock(ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_green"))));
        CHROMA_BLUE_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
            ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_blue")),
            createChromaBlock(ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_blue"))));
        CHROMA_CYAN_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
            ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_cyan")),
            createChromaBlock(ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_cyan"))));
        CHROMA_MAGENTA_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
            ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_magenta")),
            createChromaBlock(ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_magenta"))));
        CHROMA_YELLOW_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
            ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_yellow")),
            createChromaBlock(ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_yellow"))));
        CHROMA_BLACK_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
            ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_black")),
            createChromaBlock(ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_black"))));
        CHROMA_WHITE_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
            ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_white")),
            createChromaBlock(ResourceKey.create(Registries.BLOCK, Identifier.parse(MOD_ID + ":chroma_white"))));

        MODEL_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
            ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":model")),
            new BlockItem(MODEL_BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":model")))));
        GUN_ITEM = Registry.register(BuiltInRegistries.ITEM,
            ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":gun")),
            new GunItem(new Item.Properties().stacksTo(1).setId(ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":gun")))));
        CHROMA_RED_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
            ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_red")),
            new BlockItem(CHROMA_RED_BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_red")))));
        CHROMA_GREEN_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
            ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_green")),
            new BlockItem(CHROMA_GREEN_BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_green")))));
        CHROMA_BLUE_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
            ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_blue")),
            new BlockItem(CHROMA_BLUE_BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_blue")))));
        CHROMA_CYAN_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
            ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_cyan")),
            new BlockItem(CHROMA_CYAN_BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_cyan")))));
        CHROMA_MAGENTA_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
            ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_magenta")),
            new BlockItem(CHROMA_MAGENTA_BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_magenta")))));
        CHROMA_YELLOW_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
            ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_yellow")),
            new BlockItem(CHROMA_YELLOW_BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_yellow")))));
        CHROMA_BLACK_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
            ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_black")),
            new BlockItem(CHROMA_BLACK_BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_black")))));
        CHROMA_WHITE_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
            ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_white")),
            new BlockItem(CHROMA_WHITE_BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Identifier.parse(MOD_ID + ":chroma_white")))));

        ACTOR_ENTITY = registerActor();
        GUN_PROJECTILE_ENTITY = registerGunProjectile();
        MODEL_BLOCK_ENTITY = registerModelBlockEntity();

        ITEM_GROUP = registerItemGroup();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.parse(MOD_ID + ":main"), ITEM_GROUP);
    }

    private void registerEvents()
    {
        ServerLifecycleEvents.SERVER_STARTED.register((event) -> worldFolder = event.getWorldPath(LevelResource.ROOT).toFile());
        ServerPlayConnectionEvents.JOIN.register((a, b, c) -> ServerNetwork.sendHandshake(c, b));

        ServerTickEvents.START_SERVER_TICK.register((server) ->
        {
            actions.tick();
        });

        ServerTickEvents.END_SERVER_TICK.register((server) ->
        {
            for (Runnable runnable : runnables)
            {
                runnable.run();
            }

            runnables.clear();
        });

        ServerLifecycleEvents.SERVER_STOPPED.register((server) ->
        {
            actions.reset();
            ServerNetwork.reset();
        });

    }

    public static Settings setupConfig(Icon icon, String id, File destination, Consumer<SettingsBuilder> registerer)
    {
        SettingsBuilder builder = new SettingsBuilder(icon, id, destination);
        Settings settings = builder.getConfig();

        registerer.accept(builder);

        BBSMod.settings.modules.put(settings.getId(), settings);
        BBSMod.settings.load(settings, settings.file);

        return settings;
    }
}