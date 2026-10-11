package lingfeng.bbsnext.camera.clips;

import lingfeng.bbsnext.camera.clips.converters.IClipConverter;
import lingfeng.bbsnext.resources.Link;
import lingfeng.bbsnext.ui.utils.icons.Icon;
import lingfeng.bbsnext.utils.clips.Clip;
import lingfeng.bbsnext.utils.colors.Colors;

import java.util.HashMap;
import java.util.Map;

public class ClipFactoryData
{
    public final Icon icon;
    public final int color;
    public final Map<Link, IClipConverter<? extends Clip, ? extends Clip>> converters = new HashMap<>();

    public ClipFactoryData(Icon icon, int color)
    {
        this.icon = icon;
        this.color = color & Colors.RGB;
    }

    public ClipFactoryData withConverter(Link to, IClipConverter<? extends Clip, ? extends Clip> converter)
    {
        this.converters.put(to, converter);

        return this;
    }
}