package lingfeng.bbsnext.utils.undo;

import lingfeng.bbsnext.data.types.MapType;

public interface IUndoElement
{
    public String getUndoId();

    public void applyUndoData(MapType data);

    public void collectUndoData(MapType data);
}