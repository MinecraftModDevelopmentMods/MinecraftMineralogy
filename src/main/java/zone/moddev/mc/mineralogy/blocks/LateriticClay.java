package zone.moddev.mc.mineralogy.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/** Raw regolith only: no mineral reward, decorative derivatives or stone-host behavior. */
public final class LateriticClay extends Block {
    public LateriticClay() {
        super(Material.CLAY);
        setHardness(0.6F); setResistance(3); setSoundType(SoundType.GROUND);
        setHarvestLevel("shovel",0);
    }
}
