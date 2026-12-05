package lingfeng.bbsnext.ui.supporters;

import lingfeng.bbsnext.resources.Link;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Supporters
{
    private List<Supporter> supporters = new ArrayList<>();
    private List<Supporter> developers = new ArrayList<>();

    public void setup()
    {
        this.supporters.clear();
        this.developers.clear();
    }

    private Supporter add(String name)
    {
        return this.add(name, "");
    }

    private Supporter add(String name, String link)
    {
        return this.add(name, link, (Link) null);
    }

    private Supporter add(String name, String link, String banner)
    {
        return this.add(name, link, Link.create(banner));
    }

    private Supporter add(String name, String link, Link banner)
    {
        Supporter supporter = new Supporter(name, link, banner);

        this.supporters.add(supporter);

        return supporter;
    }

    public List<Supporter> getBBSEarlyAccessSupporters()
    {
        return this.supporters.stream().filter(Supporter::hasOnlyName).sorted(Comparator.comparing((a) -> a.date)).collect(Collectors.toList());
    }

    public List<Supporter> getSuperSupporters()
    {
        return this.supporters.stream().filter(Supporter::hasNoBanner).sorted(Comparator.comparing((a) -> a.date)).collect(Collectors.toList());
    }

    public List<Supporter> getCCSupporters()
    {
        return this.supporters.stream().filter(Supporter::hasBanner).sorted(Comparator.comparing((a) -> a.date)).collect(Collectors.toList());
    }

    public List<Supporter> getDevelopers()
    {
        return new ArrayList<>(this.developers);
    }
}
