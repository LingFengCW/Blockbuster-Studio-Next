package lingfeng.bbsnext.ui.framework.elements.overlay;

import lingfeng.bbsnext.l10n.keys.IKey;
import lingfeng.bbsnext.ui.framework.elements.buttons.UIIcon;
import lingfeng.bbsnext.ui.utils.UIUtils;
import lingfeng.bbsnext.ui.utils.icons.Icons;

import java.io.File;

public class UIMessageFolderOverlayPanel extends UIMessageOverlayPanel
{
    public UIIcon folder;

    private File file;

    public UIMessageFolderOverlayPanel(IKey title, IKey message, File file)
    {
        super(title, message);

        this.file = file;

        this.folder = new UIIcon(Icons.FOLDER, (b) -> UIUtils.openFolder(this.file));

        this.icons.add(this.folder);
    }
}
