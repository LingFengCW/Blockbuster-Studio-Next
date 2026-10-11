package lingfeng.bbsnext.entity;

import lingfeng.bbsnext.forms.forms.Form;

public interface IEntityFormProvider
{
    public int getEntityId();

    public Form getForm();

    public void setForm(Form form);
}