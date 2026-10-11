package lingfeng.bbsnext.forms.categories;

import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.forms.sections.UserFormSection;
import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.settings.values.numeric.ValueBoolean;

public class UserFormCategory extends FormCategory
{
    private UserFormSection section;

    public UserFormCategory(IKey title, ValueBoolean visibility, UserFormSection section)
    {
        super(title, visibility);

        this.section = section;
    }

    @Override
    public boolean canModify(Form form)
    {
        return true;
    }

    @Override
    public void addForm(Form form)
    {
        super.addForm(form);

        this.section.writeUserCategories(this);
    }

    @Override
    public void replaceForm(int index, Form form)
    {
        super.replaceForm(index, form);

        this.section.writeUserCategories(this);
    }

    @Override
    public void removeForm(Form form)
    {
        super.removeForm(form);

        this.section.writeUserCategories(this);
    }
}
