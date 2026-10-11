package lingfeng.bbsnext.utils.keyframes.factories;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.forms.forms.utils.ParticleSettings;
import lingfeng.bbsnext.utils.interps.IInterp;

public class ParticleSettingsKeyframeFactory implements IKeyframeFactory<ParticleSettings>
{
    @Override
    public ParticleSettings fromData(BaseType data)
    {
        ParticleSettings settings = new ParticleSettings();

        if (data.isMap())
        {
            settings.fromData(data.asMap());
        }

        return settings;
    }

    @Override
    public BaseType toData(ParticleSettings value)
    {
        return value.toData();
    }

    @Override
    public ParticleSettings createEmpty()
    {
        return new ParticleSettings();
    }

    @Override
    public ParticleSettings copy(ParticleSettings value)
    {
        ParticleSettings configs = new ParticleSettings();

        configs.fromData(value.toData());

        return configs;
    }

    @Override
    public ParticleSettings interpolate(ParticleSettings preA, ParticleSettings a, ParticleSettings b, ParticleSettings postB, IInterp interpolation, float x)
    {
        return a;
    }
}