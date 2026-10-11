package lingfeng.bbsnext.forms.values;

import lingfeng.bbsnext.forms.forms.utils.ParticleSettings;
import lingfeng.bbsnext.settings.values.base.BaseKeyframeFactoryValue;
import lingfeng.bbsnext.utils.keyframes.factories.KeyframeFactories;

public class ValueParticleSettings extends BaseKeyframeFactoryValue<ParticleSettings>
{
    public ValueParticleSettings(String id, ParticleSettings value)
    {
        super(id, KeyframeFactories.PARTICLE_SETTINGS, value);
    }
}