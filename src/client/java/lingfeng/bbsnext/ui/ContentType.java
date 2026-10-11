package lingfeng.bbsnext.ui;

import lingfeng.bbsnext.BBSMod;
import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.film.Film;
import lingfeng.bbsnext.film.FilmManager;
import lingfeng.bbsnext.network.ClientNetwork;
import lingfeng.bbsnext.particles.ParticleScheme;
import lingfeng.bbsnext.settings.values.core.ValueGroup;
import lingfeng.bbsnext.ui.dashboard.UIDashboard;
import lingfeng.bbsnext.ui.dashboard.panels.UIDataDashboardPanel;
import lingfeng.bbsnext.ui.film.UIFilmPanel;
import lingfeng.bbsnext.utils.repos.FilmRepository;
import lingfeng.bbsnext.utils.repos.FolderManagerRepository;
import lingfeng.bbsnext.utils.repos.IRepository;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.util.function.Function;
import java.util.function.Supplier;

public class ContentType
{
    private static final IRepository<ParticleScheme> PARTICLE_REPOSITORY = new FolderManagerRepository<>(BBSModClient.getParticles());
    private static final IRepository<Film> FILMS_REPOSITORY = new FolderManagerRepository<>(BBSMod.getFilms());
    private static final IRepository<Film> FILMS_LOCAL_REPOSITORY = new FolderManagerRepository<>(new FilmManager(() -> new File(BBSMod.getAssetsFolder().getParentFile(), "data/films")));
    private static final IRepository<Film> FILMS_REMOTE_REPOSITORY = new FilmRepository();

    public static final ContentType FILMS = new ContentType("films", ContentType::getFilmsRepository, (dashboard) -> dashboard.getPanel(UIFilmPanel.class));

    private static IRepository<? extends ValueGroup> getFilmsRepository()
    {
        if (Minecraft.getInstance().getSingleplayerServer() != null)
        {
            return FILMS_REPOSITORY;
        }

        return ClientNetwork.isIsBBSModOnServer() ? FILMS_REMOTE_REPOSITORY : FILMS_LOCAL_REPOSITORY;
    }

    private final String id;
    private Supplier<IRepository<? extends ValueGroup>> manager;
    private Function<UIDashboard, UIDataDashboardPanel> dashboardPanel;

    public ContentType(String id, Supplier<IRepository<? extends ValueGroup>> manager, Function<UIDashboard, UIDataDashboardPanel> dashboardPanel)
    {
        this.id = id;
        this.manager = manager;
        this.dashboardPanel = dashboardPanel;
    }

    public String getId()
    {
        return this.id;
    }

    public IRepository<? extends ValueGroup> getRepository()
    {
        return this.manager.get();
    }

    public UIDataDashboardPanel get(UIDashboard dashboard)
    {
        return this.dashboardPanel.apply(dashboard);
    }
}


