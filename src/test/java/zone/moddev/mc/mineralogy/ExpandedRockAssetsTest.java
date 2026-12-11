package zone.moddev.mc.mineralogy;

import static org.junit.Assert.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import org.junit.Test;
import com.google.gson.*;

public class ExpandedRockAssetsTest {
    private static final String[] NAMES = {"vein_quartz", "kimberlite", "carbonatite", "syenite",
            "nepheline_syenite", "skarn", "greisen", "serpentinite", "lamproite", "saprolitic_rock", "ferricrete"};
    @Test public void everyBuildingFormHasModelsAndOpaqueDistinctTiles() throws Exception {
        Path root = Paths.get("src/main/resources/assets/mineralogy");
        Set<Integer> rawFingerprints = new HashSet<>();
        int ids = 1;
        for (String name : NAMES) {
            for (String finish : new String[]{"", "_brick", "_smooth", "_smooth_brick"}) {
                String id = name + finish;
                BufferedImage tile = ImageIO.read(root.resolve("textures/blocks/"+id+".png").toFile());
                assertNotNull(id,tile); assertEquals(id,16,tile.getWidth()); assertEquals(id,16,tile.getHeight());
                assertFalse(id,tile.getColorModel().hasAlpha());
                if (finish.isEmpty()) assertTrue(id,rawFingerprints.add(Arrays.hashCode(tile.getRGB(0,0,16,16,null,0,16))));
                for (String form : new String[]{"", "_stairs", "_slab", "_double_slab", "_wall"}) {
                    assertTrue(id+form,Files.isRegularFile(root.resolve("blockstates/"+id+form+".json")));
                    assertTrue(id+form,Files.isRegularFile(root.resolve("models/item/"+id+form+".json")));
                    ids++;
                }
            }
            assertFalse(Files.exists(root.resolve("blockstates/"+name+"_furnace.json")));
            assertFalse(Files.exists(root.resolve("blockstates/"+name+"_relief_blank.json")));
        }
        assertEquals(221,ids); assertEquals(219,ids-2);
        assertTrue(Files.isRegularFile(root.resolve("blockstates/lateritic_clay.json")));
        assertFalse(Files.exists(root.resolve("blockstates/lateritic_clay_brick.json")));
    }
    @Test public void formationsDoNotChangeOrdinaryLayerCatalogueOrAlias() throws Exception {
        String provider = new String(Files.readAllBytes(Paths.get("src/main/resources/assets/mineralogy/orespawn/provider.json")),"UTF-8");
        JsonObject json = new JsonParser().parse(provider).getAsJsonObject();
        assertEquals(6,json.get("schema_version").getAsInt());
        assertEquals(32,json.getAsJsonObject("rocks").entrySet().size());
        assertEquals(7,json.getAsJsonObject("rock_formations").entrySet().size());
        for (String name : NAMES) assertFalse(json.getAsJsonObject("rocks").toString().contains("mineralogy:"+name+'"'));
        String aliases = new String(Files.readAllBytes(Paths.get("src/main/java/zone/moddev/mc/mineralogy/patching/PatchHandler.java")),"UTF-8");
        assertTrue(aliases.contains("saprolite")); assertTrue(aliases.contains("limestone"));
        assertFalse(aliases.contains("saprolitic_rock"));
    }
}
