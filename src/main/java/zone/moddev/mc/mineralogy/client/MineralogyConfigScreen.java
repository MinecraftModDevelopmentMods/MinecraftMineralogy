package zone.moddev.mc.mineralogy.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.client.config.DummyConfigElement.DummyCategoryElement;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import zone.moddev.mc.mineralogy.ContentPolicy;
import zone.moddev.mc.mineralogy.Mineralogy;

/** One restart-latched content screen, shared by Forge and OreSpawn. */
@SideOnly(Side.CLIENT)
public final class MineralogyConfigScreen extends GuiConfig {
    private static final String LANGUAGE = "config.mineralogy.";
    private static final String[] GENERAL_OPTIONS = {
        "patch_world", "SMELTABLE_GRAVEL", "DROP_COBBLESTONE", "COBBLESTONE_EQUIVILENT",
        "GROUP_TABS_BY_TYPE", ContentPolicy.ENABLE_DRYWALLS, ContentPolicy.ENABLE_ROCK_SALT_LAMPS,
        ContentPolicy.ENABLE_MINERAL_DUSTS, ContentPolicy.ENABLE_MINERAL_FERTILIZER
    };
    private static final String[] CONSTRUCTION_OPTIONS = {
        "GENERATE_ROCKSTAIRS", "GENERATE_ROCKSLAB", "GENERATE_ROCK_WALL", "GENERATE_ROCKFURNACES",
        "GENERATE_BRICK", "GENERATE_BRICKSTAIRS", "GENERATE_BRICKSLAB", "GENERATE_BRICK_WALL",
        "GENERATE_BRICKFURNACES", "GENERATE_SMOOTH", "GENERATE_SMOOTHSTAIRS", "GENERATE_SMOOTHSLAB",
        "GENERATE_SMOOTH_WALL", "GENERATE_SMOOTHFURNACES", "GENERATE_SMOOTHBRICK",
        "GENERATE_SMOOTHBRICKSTAIRS", "GENERATE_SMOOTHBRICKSLAB", "GENERATE_SMOOTHBRICK_WALL",
        "GENERATE_SMOOTHBRICKFURNACES", "GENERATE_RELIEFS"
    };

    public MineralogyConfigScreen(GuiScreen parent) {
        super(parent, elements(Mineralogy.getConfiguration()), Mineralogy.MODID,
                MineralogyClientConfig.CONFIG_ID, true, true,
                I18n.format(LANGUAGE + "title"), I18n.format(LANGUAGE + "restart"));
    }

    static List<IConfigElement> elements(Configuration configuration) {
        ConfigCategory options = configuration.getCategory(ContentPolicy.CATEGORY);
        List<IConfigElement> entries = elements(options, GENERAL_OPTIONS);
        entries.add(new DummyCategoryElement("construction", LANGUAGE + "construction",
                elements(options, CONSTRUCTION_OPTIONS)));
        return entries;
    }

    private static List<IConfigElement> elements(ConfigCategory options, String[] keys) {
        List<IConfigElement> entries = new ArrayList<>();
        for (String key : keys) {
            Property property = options.get(key);
            if (property != null && property.getType() == Property.Type.BOOLEAN && !property.isList()) {
                property.setLanguageKey(LANGUAGE + "option." + key.toLowerCase(Locale.ROOT));
                property.setRequiresMcRestart(true);
                property.setRequiresWorldRestart(true);
                entries.add(new ConfigElement(property));
            }
        }
        return entries;
    }
}
