package lingfeng.bbsnext.settings.values.core;

import lingfeng.bbsnext.data.types.BaseType;
import lingfeng.bbsnext.forms.FormUtils;
import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.settings.values.base.BaseValueBasic;

public class ValueForm extends BaseValueBasic<Form>
{
    public ValueForm(String id)
    {
        super(id, null);
    }

    @Override
    public BaseType toData()
    {
        return this.value == null ? null : FormUtils.toData(this.value);
    }

    @Override
    public void fromData(BaseType data)
    {
        if (data != null && data.isMap())
        {
            this.value = FormUtils.fromData(data.asMap());
        }
        else
        {
            this.value = null;
        }
    }
}