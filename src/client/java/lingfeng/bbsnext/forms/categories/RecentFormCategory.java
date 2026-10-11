package lingfeng.bbsnext.forms.categories;

import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.settings.values.numeric.ValueBoolean;
import lingfeng.bbsnext.ui.UIKeys;

public class RecentFormCategory extends FormCategory
{
    public RecentFormCategory(ValueBoolean visibility)
    {
        super(UIKeys.FORMS_CATEGORIES_RECENT, visibility);
    }

    @Override
    public boolean canModify(Form form)
    {
        return true;
    }

}
