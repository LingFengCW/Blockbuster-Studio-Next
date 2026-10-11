package lingfeng.bbsnext.cubic.model.loaders;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.cubic.ModelInstance;
import lingfeng.bbsnext.cubic.data.animation.Animations;
import lingfeng.bbsnext.cubic.data.model.Model;
import lingfeng.bbsnext.cubic.geo.GeoAnimationParser;
import lingfeng.bbsnext.cubic.geo.GeoModelParser;
import lingfeng.bbsnext.cubic.model.ModelManager;
import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.utils.IOUtils;

import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import lingfeng.bbsnext.BBSModClient;

public class GeoCubicModelBakery implements IModelLoader
{
    @Override
    public ModelInstance load(String id, ModelManager models, Link model, Collection<Link> links, MapType config)
    {
        Collection<Link> recursiveLinks = BBSMod.getProvider().getLinksFromPath(model, true);
        List<Link> modelGeo = IModelLoader.getLinks(links, ".geo.json");
        List<Link> modelAnimation = IModelLoader.getLinks(recursiveLinks, ".animation.json");
        Link modelTexture = IModelLoader.getLink(model.combine("model.png"), recursiveLinks, ".png");

        if (modelGeo.isEmpty())
        {
            return null;
        }

        try (InputStream geoStream = BBSMod.getProvider().getAsset(modelGeo.get(0)))
        {
            JsonObject modelJson = JsonParser.parseString(IOUtils.readText(geoStream)).getAsJsonObject();
            Animations modelAnimations = new Animations(models.parser);

            for (Link link : modelAnimation)
            {
                try (InputStream stream = BBSMod.getProvider().getAsset(link))
                {
                    JsonObject jsonObject = JsonParser.parseString(IOUtils.readText(stream)).getAsJsonObject();
                    JsonObject animationsJson = jsonObject.get("animations").getAsJsonObject();

                    for (String key : animationsJson.keySet())
                    {
                        JsonObject animation = animationsJson.getAsJsonObject(key);

                        modelAnimations.animations.put(key, GeoAnimationParser.parse(models.parser, key, animation));
                    }
                }
                catch (Exception e)
                {
                    BBSModClient.LOGGER.warn("Failed to load Bedrock entity .animation.json for model: " + model + " in " + link);
                }
            }

            Model modelModel = GeoModelParser.parse(modelJson, models.parser);
            ModelInstance newModel = new ModelInstance(id, modelModel, modelAnimations, modelTexture);

            if (modelModel.topGroups.isEmpty())
            {
                return null;
            }

            newModel.applyConfig(config);

            return newModel;
        }
        catch (Exception e)
        {
            BBSModClient.LOGGER.warn("Failed to load Bedrock entity .geo.json for model: " + model);

            BBSModClient.reportError("Geo模型(.geo.json)加载失败", e);
        }

        return null;
    }
}


