package lingfeng.bbsnext.forms;

import lingfeng.bbsnext.data.types.MapType;
import lingfeng.bbsnext.forms.forms.Form;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.utils.factory.MapFactory;

public class FormArchitect extends MapFactory<Form, Void>
{
    @Override
    public String getTypeKey()
    {
        return "id";
    }

    public boolean has(MapType data)
    {
        if (data.has(this.getTypeKey()))
        {
            Link id = Link.create(data.getString(this.getTypeKey()));

            return this.factory.containsKey(id);
        }

        return false;
    }
}