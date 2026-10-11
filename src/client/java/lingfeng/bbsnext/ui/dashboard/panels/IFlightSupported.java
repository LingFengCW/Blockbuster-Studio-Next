package lingfeng.bbsnext.ui.dashboard.panels;

public interface IFlightSupported
{
    public default boolean supportsRollFOVControl()
    {
        return true;
    }
}
