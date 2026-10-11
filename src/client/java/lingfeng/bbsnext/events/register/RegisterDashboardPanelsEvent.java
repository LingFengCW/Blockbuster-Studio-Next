package lingfeng.bbsnext.events.register;

import lingfeng.bbsnext.ui.dashboard.UIDashboard;

public class RegisterDashboardPanelsEvent
{
    public final UIDashboard dashboard;

    public RegisterDashboardPanelsEvent(UIDashboard dashboard)
    {
        this.dashboard = dashboard;
    }
}

