package lingfeng.bbsnext.forms.forms;

import lingfeng.bbsnext.settings.values.core.ValueColor;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.settings.values.numeric.ValueBoolean;
import lingfeng.bbsnext.settings.values.core.ValueLink;
import lingfeng.bbsnext.utils.colors.Color;

public class ExtrudedForm extends Form
{
    public final ValueLink texture = new ValueLink("texture", null);
    public final ValueColor color = new ValueColor("color", Color.white());
    public final ValueBoolean billboard = new ValueBoolean("billboard", false);
    public final ValueBoolean shading = new ValueBoolean("shading", true);

    public ExtrudedForm()
    {
        super();

        this.add(this.texture);
        this.add(this.color);
        this.add(this.billboard);
        this.add(this.shading);
    }

    @Override
    public String getDefaultDisplayName()
    {
        Link link = this.texture.get();

        return link == null ? "none" : link.toString();
    }
}