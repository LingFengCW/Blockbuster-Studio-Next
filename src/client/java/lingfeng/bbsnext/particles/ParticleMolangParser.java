package lingfeng.bbsnext.particles;

import lingfeng.bbsnext.math.molang.MolangParser;
import lingfeng.bbsnext.particles.functions.GetParticleVariable;
import lingfeng.bbsnext.particles.functions.SetParticleVariable;

public class ParticleMolangParser extends MolangParser
{
    public final ParticleScheme scheme;

    public ParticleMolangParser(ParticleScheme scheme)
    {
        this.scheme = scheme;

        this.functions.put("v.set", SetParticleVariable.class);
        this.functions.put("v.get", GetParticleVariable.class);
    }
}
