package lingfeng.bbsnext.forms;

import lingfeng.bbsnext.forms.categories.FormCategory;
import lingfeng.bbsnext.forms.sections.ExtraFormSection;
import lingfeng.bbsnext.forms.sections.FormSection;
import lingfeng.bbsnext.forms.sections.ModelFormSection;
import lingfeng.bbsnext.forms.sections.ParticleFormSection;
import lingfeng.bbsnext.forms.sections.RecentFormSection;
import lingfeng.bbsnext.forms.sections.UserFormSection;
import lingfeng.bbsnext.utils.watchdog.IWatchDogListener;
import lingfeng.bbsnext.utils.watchdog.WatchDogEvent;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FormCategories implements IWatchDogListener
{
    public final VisibilityManager visibility = new VisibilityManager();

    private List<FormSection> sections = new ArrayList<>();
    private RecentFormSection recentForms = new RecentFormSection(this);
    private UserFormSection userForms = new UserFormSection(this);

    private long lastUpdate;

    /* Setup */

    public void setup()
    {
        this.sections.clear();
        this.sections.add(this.recentForms);
        this.sections.add(this.userForms);
        this.sections.add(new ModelFormSection(this));
        this.sections.add(new ParticleFormSection(this));
        this.sections.add(new ExtraFormSection(this));

        for (FormSection section : this.sections)
        {
            section.initiate();
        }

        this.markDirty();
        this.visibility.read();
    }

    public long getLastUpdate()
    {
        return lastUpdate;
    }

    public void markDirty()
    {
        this.lastUpdate = System.currentTimeMillis();
    }

    public RecentFormSection getRecentForms()
    {
        return this.recentForms;
    }

    public UserFormSection getUserForms()
    {
        return this.userForms;
    }

    public List<FormCategory> getAllCategories()
    {
        List<FormCategory> formCategories = new ArrayList<>();

        for (FormSection section : this.sections)
        {
            formCategories.addAll(section.getCategories());
        }

        return formCategories;
    }

    @Override
    public void accept(Path path, WatchDogEvent event)
    {
        for (FormSection section : this.sections)
        {
            section.accept(path, event);
        }
    }
}
