package lingfeng.bbsnext.forms.sections;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.cubic.model.ModelManager;
import lingfeng.bbsnext.forms.FormCategories;
import lingfeng.bbsnext.forms.categories.FormCategory;
import lingfeng.bbsnext.forms.categories.ModelFormCategory;
import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.forms.forms.ModelForm;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.ui.UIKeys;
import lingfeng.bbsnext.utils.watchdog.WatchDogEvent;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class ModelFormSection extends SubFormSection
{
    public ModelFormSection(FormCategories parent)
    {
        super(parent);
    }

    @Override
    public void initiate()
    {
        this.categories.clear();

        List<String> keys = BBSModClient.getModels().getAvailableKeys();

        keys.sort(String::compareToIgnoreCase);

        for (String key : keys)
        {
            this.add(key);
        }
    }

    @Override
    protected IKey getTitle()
    {
        return UIKeys.FORMS_CATEGORIES_MODELS;
    }

    @Override
    protected Form create(String key)
    {
        ModelForm form = new ModelForm();

        form.model.set(key);

        return form;
    }

    @Override
    protected FormCategory createCategory(IKey uiKey, String id)
    {
        return new ModelFormCategory(uiKey, this.parent.visibility.get("models_" + id));
    }

    @Override
    protected boolean isEqual(Form form, String key)
    {
        ModelForm modelForm = (ModelForm) form;

        return Objects.equals(modelForm.model.get(), key);
    }

    @Override
    public void accept(Path path, WatchDogEvent event)
    {
        File file = path.toFile();
        Link link = BBSMod.getProvider().getLink(file);

        if (file.isDirectory())
        {
            this.initiate();
            this.parent.markDirty();
        }
        else if (link.path.startsWith(ModelManager.MODELS_PREFIX))
        {
            String extension = this.getExtension(link);

            if (extension == null)
            {
                return;
            }

            String key = link.path.substring(ModelManager.MODELS_PREFIX.length());

            key = key.substring(0, key.length() - extension.length());

            if (event == WatchDogEvent.DELETED)
            {
                this.remove(key);
                this.parent.markDirty();
            }
            else if (event == WatchDogEvent.CREATED)
            {
                this.add(key);
                this.parent.markDirty();
            }
        }
    }

    private String getExtension(Link link)
    {
        if (BBSModClient.getModels().isRelodable(link))
        {
            return link.path.substring(link.path.lastIndexOf('/') + 1);
        }

        return null;
    }
}
