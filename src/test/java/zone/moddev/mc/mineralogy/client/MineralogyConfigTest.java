package zone.moddev.mc.mineralogy.client;

import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.event.ConfigChangedEvent.OnConfigChangedEvent;
import net.minecraftforge.fml.client.config.IConfigElement;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import net.minecraftforge.fml.relauncher.FMLInjectionData;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import zone.moddev.mc.mineralogy.ContentPolicy;
import zone.moddev.mc.mineralogy.Mineralogy;

public class MineralogyConfigTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();
    private Field minecraftHome;
    private Object previousHome;

    @Before
    public void supplyForgeGameDirectory() throws Exception {
        minecraftHome = FMLInjectionData.class.getDeclaredField("minecraftHome");
        minecraftHome.setAccessible(true);
        previousHome = minecraftHome.get(null);
        minecraftHome.set(null, temporary.getRoot());
    }

    @After
    public void restoreForgeGameDirectory() throws Exception {
        if (minecraftHome != null) minecraftHome.set(null, previousHome);
    }

    @Test
    public void forgeFactoryAndOptionalDirectoryCompatibility() {
        assertEquals(MineralogyGuiFactory.class.getName(), Mineralogy.class.getAnnotation(Mod.class).guiFactory());
        assertEquals(MineralogyConfigScreen.class, new MineralogyGuiFactory().mainConfigGuiClass());
        assertFalse(MineralogyClientConfig.supportsDirectory(new DefaultArtifactVersion("4.0.6.110021")));
        assertTrue(MineralogyClientConfig.supportsDirectory(new DefaultArtifactVersion("4.1.0.110021")));
        assertTrue(MineralogyClientConfig.supportsDirectory(new DefaultArtifactVersion("4.1.7.110021")));
        assertFalse(MineralogyClientConfig.supportsDirectory(new DefaultArtifactVersion("5.0.0")));
    }

    @Test
    public void screenShowsExactlyTheStartupOptionsAndLeavesLegacyDataAlone() throws Exception {
        File file = legacyConfig();
        byte[] original = Files.readAllBytes(file.toPath());
        Configuration config = new Configuration(file);
        Set<String> keys = new HashSet<>();
        String source = new String(Files.readAllBytes(Paths.get(
                "src/main/java/zone/moddev/mc/mineralogy/Mineralogy.java")), StandardCharsets.UTF_8);
        Matcher booleanRead = Pattern.compile("config\\.getBoolean\\(\"([^\"]+)\", \"options\"").matcher(source);
        while (booleanRead.find()) keys.add(booleanRead.group(1));
        keys.add("GROUP_TABS_BY_TYPE");
        keys.add("COBBLESTONE_EQUIVILENT");
        keys.add(ContentPolicy.ENABLE_DRYWALLS);
        keys.add(ContentPolicy.ENABLE_ROCK_SALT_LAMPS);
        keys.add(ContentPolicy.ENABLE_MINERAL_DUSTS);
        keys.add(ContentPolicy.ENABLE_MINERAL_FERTILIZER);
        for (String key : keys) config.getBoolean(key, "options", true, "");

        List<IConfigElement> elements = MineralogyConfigScreen.elements(config);
        assertEquals(10, elements.size()); // nine ordinary options and one construction group
        assertEquals(20, elements.get(9).getChildElements().size());
        Set<String> exposed = new HashSet<>();
        Set<String> translations = new HashSet<>();
        for (String line : Files.readAllLines(Paths.get("src/main/resources/assets/mineralogy/lang/en_US.lang"),
                StandardCharsets.UTF_8)) {
            int separator = line.indexOf('=');
            if (separator > 0) translations.add(line.substring(0, separator));
        }
        assertElements(elements, exposed, translations);
        assertEquals(keys, exposed);
        assertArrayEquals(original, Files.readAllBytes(file.toPath()));
    }

    @Test
    public void onlyOurConfigDoneSavesAndPreservesUnrelatedValues() throws Exception {
        File file = legacyConfig();
        byte[] original = Files.readAllBytes(file.toPath());
        Configuration config = new Configuration(file);
        config.get("options", "DROP_COBBLESTONE", false).set(true);
        MineralogyClientConfig.saveIfChanged(config, new OnConfigChangedEvent(
                "orespawn", MineralogyClientConfig.CONFIG_ID, false, true));
        MineralogyClientConfig.saveIfChanged(config, new OnConfigChangedEvent(
                Mineralogy.MODID, "unrelated", false, true));
        MineralogyClientConfig.saveIfChanged(config, new OnConfigChangedEvent(
                Mineralogy.MODID, MineralogyClientConfig.CONFIG_ID, true, true));
        assertArrayEquals(original, Files.readAllBytes(file.toPath()));

        MineralogyClientConfig.saveIfChanged(config, new OnConfigChangedEvent(
                Mineralogy.MODID, MineralogyClientConfig.CONFIG_ID, false, true));
        Configuration reloaded = new Configuration(file);
        assertTrue(reloaded.getCategory("options").get("DROP_COBBLESTONE").getBoolean());
        assertTrue(reloaded.getCategory("options").get("unrelated").getBoolean());
        assertEquals(27, reloaded.getCategory("ores").get("sulphur_ore.quantity").getInt());
        byte[] saved = Files.readAllBytes(file.toPath());
        MineralogyClientConfig.saveIfChanged(reloaded, new OnConfigChangedEvent(
                Mineralogy.MODID, MineralogyClientConfig.CONFIG_ID, false, true));
        assertArrayEquals(saved, Files.readAllBytes(file.toPath()));
    }

    private File legacyConfig() throws Exception {
        File file = temporary.newFile("mineralogy.cfg");
        Files.write(file.toPath(), ("options {\n    B:DROP_COBBLESTONE=false\n    B:unrelated=true\n}\n"
                + "ores {\n    I:sulphur_ore.quantity=27\n}\n").getBytes(StandardCharsets.UTF_8));
        return file;
    }

    private static void assertElements(List<IConfigElement> elements, Set<String> names, Set<String> translations) {
        for (IConfigElement element : elements) {
            assertTrue("Missing label for " + element.getName(), translations.contains(element.getLanguageKey()));
            if (element.isProperty()) {
                assertTrue(names.add(element.getName()));
                assertTrue(element.requiresMcRestart());
                assertTrue(element.requiresWorldRestart());
            } else {
                assertElements(element.getChildElements(), names, translations);
            }
        }
    }
}
