package lingfeng.bbsnext.forms.forms.utils;

import lingfeng.bbsnext.data.IMapSerializable;
import lingfeng.bbsnext.data.types.MapType;
import net.minecraft.resources.Identifier;

public class ParticleSettings implements IMapSerializable
{
    public Identifier particle = Identifier.bySeparator("minecraft:flame", ':');
    public String arguments = "";

    @Override
    public void toData(MapType data)
    {
        data.putString("particle", this.particle.toString());
        data.putString("args", this.arguments);
    }

    @Override
    public void fromData(MapType data)
    {
        this.particle = Identifier.bySeparator(data.getString("particle"), ':');
        this.arguments = data.getString("args");
    }
}