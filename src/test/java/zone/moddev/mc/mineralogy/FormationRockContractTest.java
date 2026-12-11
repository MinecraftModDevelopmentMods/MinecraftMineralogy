package zone.moddev.mc.mineralogy;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.*;

public class FormationRockContractTest {
    @Test
    public void rawRocksHaveCompleteAssetsButNoOrdinaryStratumRule() throws Exception {
        Path root = Paths.get("src/main/resources/assets/mineralogy");
        JsonObject provider = read(root.resolve("orespawn/provider.json"));
        assertEquals(32, provider.getAsJsonObject("rocks").entrySet().size());
        for (String id : new String[]{"vein_quartz", "kimberlite"}) {
            assertFalse(provider.getAsJsonObject("rocks").toString().contains(id));
            assertTrue(provider.getAsJsonObject("rock_formations").toString().contains(id));
            assertEquals("mineralogy:" + id, read(root.resolve("blockstates/" + id + ".json"))
                    .getAsJsonObject("variants").getAsJsonObject("normal").get("model").getAsString());
            assertEquals("mineralogy:block/" + id, read(root.resolve("models/item/" + id + ".json"))
                    .get("parent").getAsString());
            assertEquals("mineralogy:blocks/" + id, read(root.resolve("models/block/" + id + ".json"))
                    .getAsJsonObject("textures").get("face").getAsString());
            BufferedImage tile = ImageIO.read(root.resolve("textures/blocks/" + id + ".png").toFile());
            assertNotNull(tile);
            assertEquals(16, tile.getWidth());
            assertEquals(16, tile.getHeight());
            assertFalse(tile.getColorModel().hasAlpha());
        }
    }

    private static JsonObject read(Path file) throws Exception {
        try (InputStreamReader reader = new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader).getAsJsonObject();
        }
    }
}
