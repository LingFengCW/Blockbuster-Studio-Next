package lingfeng.bbsnext.selectors;

import lingfeng.bbsnext.BBSModClient;
import lingfeng.bbsnext.BBSSettings;
import lingfeng.bbsnext.forms.FormUtils;
import lingfeng.bbsnext.forms.entities.IEntity;
import lingfeng.bbsnext.forms.entities.MCEntity;
import lingfeng.bbsnext.forms.forms.Form;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class SelectorOwner
{
    public IEntity entity;

    private Form form;
    private long check;
    private int nbtCheck;
    private CompoundTag lastNbt;

    private LivingEntity mcEntity;

    public SelectorOwner(LivingEntity mcEntity)
    {
        this.mcEntity = mcEntity;
        this.entity = new MCEntity(mcEntity);
    }

    public Form getForm()
    {
        return form;
    }

    public void update()
    {
        Level world = net.minecraft.client.Minecraft.getInstance().level;

        if (!world.isClientSide())
        {
            return;
        }

        this.check();
        this.entity.update();

        if (this.form != null)
        {
            this.form.update(this.entity);
        }
    }

    public void check()
    {
        EntitySelectors selectors = BBSModClient.getSelectors();

        if (this.nbtCheck <= 0)
        {
            this.nbtCheck = 10;

            Set<String> keys = createWhitelist();
            CompoundTag compound = new CompoundTag();
            compound.putString("id", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(this.mcEntity.getType()).toString());
            CompoundTag newCompound = new CompoundTag();

            for (String key : keys)
            {
                Tag element = compound.get(key);

                if (element != null)
                {
                    newCompound.put(key, element);
                }
            }

            if (!Objects.equals(newCompound, this.lastNbt))
            {
                this.check = 0;
            }

            this.lastNbt = newCompound;
        }

        if (this.check < selectors.getLastUpdate())
        {
            this.check = selectors.getLastUpdate();

            EntitySelector selectorFor = selectors.getSelectorFor(this.mcEntity);

            if (selectorFor != null)
            {
                this.form = FormUtils.copy(selectorFor.form);

                if (this.form != null)
                {
                    this.form.playMain();
                }
            }
            else
            {
                this.form = null;
            }
        }

        this.nbtCheck -= 1;
    }

    private Set<String> createWhitelist()
    {
        HashSet<String> strings = new HashSet<>();
        String s = BBSSettings.entitySelectorsPropertyWhitelist.get();
        String[] split = s.split(",");

        for (String string : split)
        {
            strings.add(string.trim());
        }

        return strings;
    }
}


