package lingfeng.bbsnext.forms.sections;

import lingfeng.bbsnext.forms.FormCategories;
import lingfeng.bbsnext.forms.categories.FormCategory;
import lingfeng.bbsnext.utils.watchdog.IWatchDogListener;
import lingfeng.bbsnext.utils.watchdog.WatchDogEvent;

import java.nio.file.Path;
import java.util.List;

public abstract class FormSection implements IWatchDogListener
{
    protected FormCategories parent;

    public FormSection(FormCategories parent)
    {
        this.parent = parent;
    }

    public abstract void initiate();

    public abstract List<FormCategory> getCategories();

    @Override
    public void accept(Path path, WatchDogEvent event)
    {}
}
