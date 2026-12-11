package zone.moddev.mc.mineralogy;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import javax.imageio.ImageIO;
import org.junit.Test;
import static org.junit.Assert.*;

/** Numeric seam guards supplement, but never replace, native-size visual review. */
public class BrickTextureReadabilityTest {
    private static final String[] ROCKS = {"serpentinite", "skarn", "nepheline_syenite",
            "syenite", "carbonatite", "kimberlite", "vein_quartz"};
    private static final Path ROOT = Paths.get("src/main/resources/assets/mineralogy");

    @Test public void roughAndPolishedBricksHaveReadableMortarOnBothAxes() throws Exception {
        for (String rock : ROCKS) {
            for (String finish : new String[] {"_brick", "_smooth_brick"}) {
                String id = rock + finish;
                BufferedImage image = tile(id);
                double mean = 0D;
                double[] rows = new double[16], columns = new double[16];
                for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
                    int rgb = image.getRGB(x, y);
                    double light = .2126D * ((rgb >> 16) & 255)
                            + .7152D * ((rgb >> 8) & 255) + .0722D * (rgb & 255);
                    mean += light / 256D;
                    rows[y] += light / 16D; columns[x] += light / 16D;
                }
                assertTrue(id + " horizontal mortar", mean - Arrays.stream(rows).min().getAsDouble() >= 10D);
                assertTrue(id + " vertical mortar", mean - Arrays.stream(columns).min().getAsDouble() >= 6D);
                assertArrayEquals(id + " side", pixels(image), pixels(tile(id + "_side")));
                assertArrayEquals(id + " top", pixels(image), pixels(tile(id + "_top")));
                String uncut = rock + (finish.startsWith("_smooth") ? "_smooth" : "");
                assertFalse(id + " must not be raw/polished stone", Arrays.equals(pixels(image), pixels(tile(uncut))));
            }
            assertFalse(rock + " rough/polished bricks must differ",
                    Arrays.equals(pixels(tile(rock + "_brick")), pixels(tile(rock + "_smooth_brick"))));
        }
    }

    @Test public void fullBlocksAndStairsReferenceTheirOwnBrickFaces() throws Exception {
        for (String rock : ROCKS) for (String finish : new String[] {"_brick", "_smooth_brick"}) {
            String id = rock + finish;
            JsonObject block = model(id);
            assertEquals("mineralogy:block/brick", block.get("parent").getAsString());
            assertEquals("mineralogy:blocks/" + id + "_side", block.getAsJsonObject("textures").get("side").getAsString());
            assertEquals("mineralogy:blocks/" + id + "_top", block.getAsJsonObject("textures").get("top").getAsString());
            JsonObject stairs = model(id + "_stairs").getAsJsonObject("textures");
            assertEquals("mineralogy:blocks/" + id + "_side", stairs.get("side").getAsString());
            assertEquals("mineralogy:blocks/" + id + "_top", stairs.get("face").getAsString());
        }
    }

    private static JsonObject model(String id) throws Exception {
        return new JsonParser().parse(new String(Files.readAllBytes(ROOT.resolve("models/block/" + id + ".json")),
                StandardCharsets.UTF_8)).getAsJsonObject();
    }
    private static BufferedImage tile(String name) throws Exception {
        BufferedImage image = ImageIO.read(ROOT.resolve("textures/blocks/" + name + ".png").toFile());
        assertNotNull(name, image); assertEquals(name, 16, image.getWidth()); assertEquals(name, 16, image.getHeight());
        assertFalse(name, image.getColorModel().hasAlpha()); return image;
    }
    private static int[] pixels(BufferedImage image) { return image.getRGB(0, 0, 16, 16, null, 0, 16); }
}
