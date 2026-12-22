package zone.moddev.mc.mineralogy.blocks;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams.Builder;

public class Chert extends Rock {
	private final Random prng = new Random();

	public Chert() {
		super(false, 1.5F, 10.0F, 1, BlockSoundSets.STONE, "chert");
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, Builder builder) {
		if (prng.nextInt(10) == 0) {
			return Collections.singletonList(
					new ItemStack(Items.FLINT, 1 + Math.max(0, getFortuneLevel(builder))));
		}
		return super.getDrops(state, builder);
	}
}
