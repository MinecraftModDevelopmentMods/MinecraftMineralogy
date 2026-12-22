package zone.moddev.mc.mineralogy.blocks;

import java.util.Collections;
import java.util.List;

import zone.moddev.mc.mineralogy.init.RegistrationProperties;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.storage.loot.LootParams.Builder;

public class DoubleSlab extends Block implements NamedMineralogyBlock {
	private final Block drops;
	private final Block fullBlock;
	private final int toolHardnessLevel;
	private final String registryPath;

	public DoubleSlab(float hardness, float blastResistance, int toolHardnessLevel, ResourceKey<BlockSoundSet> sound, Block drops,
			String name) {
		this(hardness, blastResistance, toolHardnessLevel, sound, drops, drops, name);
	}

	public DoubleSlab(float hardness, float blastResistance, int toolHardnessLevel, ResourceKey<BlockSoundSet> sound, Block drops,
			Block fullBlock, String name) {
		super(RegistrationProperties.block(
				BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.STONE)
						.strength(hardness, blastResistance).sound(sound).requiresCorrectToolForDrops(), name));
		this.drops = drops;
		this.fullBlock = fullBlock;
		this.toolHardnessLevel = toolHardnessLevel;
		this.registryPath = name;
	}

	@Override
	public String mineralogyRegistryPath() {
		return registryPath;
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(drops);
	}

	public List<ItemStack> getDrops(BlockState state, Builder builder) {
		if (Rock.hasSilkTouch(builder)) {
			return Collections.singletonList(new ItemStack(fullBlock));
		}
		return Collections.singletonList(new ItemStack(drops, 2));
	}
}
