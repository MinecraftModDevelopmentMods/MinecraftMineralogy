package zone.moddev.mc.mineralogy.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.event.ConfigChangedEvent.OnConfigChangedEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.versioning.ArtifactVersion;
import net.minecraftforge.fml.common.versioning.VersionParser;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import zone.moddev.mc.mineralogy.Mineralogy;
import zone.moddev.mc.orespawn.api.client.WorldSettingsExtensionRegistry;

@SideOnly(Side.CLIENT)
public final class MineralogyClientConfig {
    static final String CONFIG_ID = "mineralogy.content";

    public static void register() {
        MinecraftForge.EVENT_BUS.register(new MineralogyClientConfig());
        ModContainer oreSpawn = Loader.instance().getIndexedModList().get("orespawn");
        if (oreSpawn != null && supportsDirectory(oreSpawn.getProcessedVersion())) {
            OreSpawnDirectory.register();
        }
    }

    static boolean supportsDirectory(ArtifactVersion version) {
        return VersionParser.parseRange("[4.1.0,5.0.0)").containsVersion(version);
    }

    @SubscribeEvent
    public void onConfigChanged(OnConfigChangedEvent event) {
        saveIfChanged(Mineralogy.getConfiguration(), event);
    }

    static void saveIfChanged(Configuration config, OnConfigChangedEvent event) {
        if (Mineralogy.MODID.equals(event.getModID()) && CONFIG_ID.equals(event.getConfigID())
                && !event.isWorldRunning() && config != null && config.hasChanged()) {
            config.save();
        }
    }

    /** Do not link the 4.1 API on the supported 4.0.x runtime path. */
    @SideOnly(Side.CLIENT)
    private static final class OreSpawnDirectory {
        static void register() {
            WorldSettingsExtensionRegistry.registerConfigScreen(Mineralogy.MODID, MineralogyConfigScreen::new);
        }
    }
}
