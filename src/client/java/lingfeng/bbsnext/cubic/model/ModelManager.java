package lingfeng.bbsnext.cubic.model;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.cubic.ModelInstance;
import lingfeng.bbsnext.cubic.MolangHelper;
import lingfeng.bbsnext.cubic.model.loaders.BOBJModelBakery;
import lingfeng.bbsnext.cubic.model.loaders.CubicModelBakery;
import lingfeng.bbsnext.cubic.model.loaders.GeoCubicModelBakery;
import lingfeng.bbsnext.cubic.model.loaders.IModelLoader;
import lingfeng.bbsnext.cubic.model.loaders.VoxModelBakery;
import lingfeng.bbsnext.data.DataToString;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.math.molang.MolangParser;
import lingfeng.bbsnext.resources.AssetProvider;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.utils.IOUtils;
import lingfeng.bbsnext.utils.StringUtils;
import lingfeng.bbsnext.utils.pose.PoseManager;
import lingfeng.bbsnext.utils.pose.ShapeKeysManager;
import lingfeng.bbsnext.utils.watchdog.IWatchDogListener;
import lingfeng.bbsnext.utils.watchdog.WatchDogEvent;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lingfeng.bbsnext.BBSModClient;

public class ModelManager implements IWatchDogListener
{
    public static final String MODELS_PREFIX = "models/";

    public final Map<String, ModelInstance> models = new HashMap<>();
    public final List<IModelLoader> loaders = new ArrayList<>();
    public final AssetProvider provider;
    public final MolangParser parser;

    private ModelBakery loader = new ModelBakery(this);

    public ModelManager(AssetProvider provider)
    {
        this.provider = provider;
        this.parser = new MolangParser();

        MolangHelper.registerVars(this.parser);

        this.setupLoaders();
    }

    private void setupLoaders()
    {
        this.loaders.clear();
        this.loaders.add(new BOBJModelBakery());
        this.loaders.add(new CubicModelBakery());
        this.loaders.add(new GeoCubicModelBakery());
        this.loaders.add(new VoxModelBakery());
    }

    /**
     * Get all models that can be loaded by
     */
    public List<String> getAvailableKeys()
    {
        List<Link> models = new ArrayList<>(BBSMod.getProvider().getLinksFromPath(Link.assets("models"), true));
        Set<String> keys = new HashSet<>();

        models.sort((a, b) -> a.toString().compareToIgnoreCase(b.toString()));

        for (Link link : models)
        {
            if (this.isRelodable(link))
            {
                String path = link.path;

                int slash = path.indexOf('/');
                int lastSlash = path.lastIndexOf('/');

                if (slash != lastSlash)
                {
                    path = path.substring(slash + 1, lastSlash);

                    keys.add(path);
                }
            }
        }

        return new ArrayList<>(keys);
    }

    public ModelInstance getModel(String id)
    {
        if (this.models.containsKey(id))
        {
            return this.models.get(id);
        }

        this.models.put(id, null);
        this.loader.add(id);

        return null;
    }

    public ModelInstance loadModel(String id)
    {
        ModelInstance model = null;
        Link modelLink = Link.assets(MODELS_PREFIX + id);
        Collection<Link> links = this.provider.getLinksFromPath(modelLink, true);
        MapType config = this.loadConfig(modelLink);

        for (IModelLoader loader : this.loaders)
        {
            model = loader.load(id, this, modelLink, links, config);

            if (model != null)
            {
                break;
            }
        }

        if (model == null)
        {
            BBSModClient.LOGGER.warn("Model \"" + id + "\" wasn't loaded properly, or was loaded with no top level groups!");
        }
        else
        {
            BBSModClient.LOGGER.info("Model \"" + id + "\" was loaded!");

            model.setup();
        }

        this.models.put(id, model);

        return model;
    }

    private MapType loadConfig(Link modelLink)
    {
        try (InputStream asset = this.provider.getAsset(modelLink.combine("config.json")))
        {
            String string = IOUtils.readText(asset);

            return (MapType) DataToString.fromString(string);
        }
        catch (Exception e)
        {}

        return null;
    }

    public void reload()
    {
        for (ModelInstance model : this.models.values())
        {
            if (model != null)
            {
            }
        }

        this.models.clear();
        PoseManager.INSTANCE.clear();
        ShapeKeysManager.INSTANCE.clear();
        this.setupLoaders();
    }

    public boolean isRelodable(Link link)
    {
        if (!link.path.startsWith(MODELS_PREFIX))
        {
            return false;
        }

        if (link.path.contains("/animations/") || link.path.contains("/shapes/"))
        {
            return false;
        }

        return link.path.endsWith(".bbs.json")
            || link.path.endsWith(".geo.json")
            || link.path.endsWith(".bobj")
            || link.path.endsWith(".obj")
            || link.path.endsWith(".animation.json")
            || link.path.endsWith(".vox")
            || link.path.endsWith("/config.json");
    }

    /**
     * Watch dog listener implementation. This is a pretty bad hardcoded
     * solution that would only work for the cubic model loader.
     */
    @Override
    public void accept(Path path, WatchDogEvent event)
    {
        Link link = BBSMod.getProvider().getLink(path.toFile());

        if (link == null)
        {
            return;
        }

        if (this.isRelodable(link))
        {
            String key = StringUtils.parentPath(link.path.substring(MODELS_PREFIX.length()));
            ModelInstance model = this.models.remove(key);

            if (model != null)
            {
            }
        }
    }
}


