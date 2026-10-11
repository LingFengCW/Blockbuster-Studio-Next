package lingfeng.bbsnext.forms.sections;

import lingfeng.bbsnext.forms.FormCategories;
import lingfeng.bbsnext.forms.categories.FormCategory;
import lingfeng.bbsnext.forms.categories.RecentFormCategory;

import java.util.Collections;
import java.util.List;

public class RecentFormSection extends FormSection
{
    private RecentFormCategory recent;

    public RecentFormSection(FormCategories parent)
    {
        super(parent);
    }

    @Override
    public void initiate()
    {
        this.recent = new RecentFormCategory(this.parent.visibility.get("recent"));
    }

    @Override
    public List<FormCategory> getCategories()
    {
        return Collections.singletonList(this.recent);
    }
}
