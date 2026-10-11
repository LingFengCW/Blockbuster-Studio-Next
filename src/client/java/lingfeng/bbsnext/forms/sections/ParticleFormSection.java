package lingfeng.bbsnext.forms.sections;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.forms.FormCategories;
import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.forms.forms.ParticleForm;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.ui.UIKeys;
import lingfeng.bbsnext.utils.watchdog.WatchDogEvent;

import java.nio.file.Path;
import java.util.Objects;

public class ParticleFormSection extends SubFormSection
{
    public ParticleFormSection(FormCategories parent)
    {
        super(parent);
    }

    @Override
    public void initiate()
    {
        for (String key : BBSModClient.getParticles().getKeys())
        {
            this.add(key);
        }
    }

    @Override
    protected IKey getTitle()
    {
        return UIKeys.FORMS_CATEGORIES_PARTICLES;
    }

    @Override
    protected Form create(String key)
    {
        ParticleForm form = new ParticleForm();

        form.effect.set(key);

        return form;
    }

    @Override
    protected boolean isEqual(Form form, String key)
    {
        ParticleForm particleForm = (ParticleForm) form;

        return Objects.equals(particleForm.effect.get(), key);
    }

    @Override
    public void accept(Path path, WatchDogEvent event)
    {
        Link link = BBSMod.getProvider().getLink(path.toFile());

        if (link.path.startsWith("particles/") && link.path.endsWith(".json"))
        {
            String key = link.path.substring("particles/".length());

            key = key.substring(0, key.length() - ".json".length());

            if (event == WatchDogEvent.DELETED)
            {
                this.remove(key);
            }
            else
            {
                this.add(key);
            }

            this.parent.markDirty();
        }
    }
}
