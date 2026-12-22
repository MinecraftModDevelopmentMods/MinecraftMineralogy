package zone.moddev.mc.mineralogy.blocks;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import zone.moddev.mc.mineralogy.Mineralogy;

import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.core.registries.BuiltInRegistries;

public class Gypsum extends Rock {
	private final Random prng = new Random();

	public Gypsum() {
		super(false, 0.75F, 1.0F, 0, BlockSoundSets.GRAVEL, "gypsum");
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, Builder builder) {
		if (hasSilkTouch(builder)) {
			return Collections.singletonList(new ItemStack(this));
		}

		Item dust = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(Mineralogy.MODID, "gypsum_dust"));
		if (dust != null) {
			return Collections.singletonList(new ItemStack(dust, prng.nextInt(3) + 1));
		}
		return super.getDrops(state, builder);
	}
}
