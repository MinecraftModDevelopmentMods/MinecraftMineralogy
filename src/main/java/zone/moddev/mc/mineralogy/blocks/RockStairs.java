package zone.moddev.mc.mineralogy.blocks;

import zone.moddev.mc.mineralogy.init.RegistrationProperties;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

public class RockStairs extends StairBlock implements NamedMineralogyBlock {
	private final String registryPath;

	public RockStairs(Block materialBlock, float hardness, float blastResistance, int toolHardnessLevel,
			ResourceKey<BlockSoundSet> sound, String name) {
		super(materialBlock.defaultBlockState(), RegistrationProperties.block(
				BlockBehaviour.Properties.ofFullCopy(materialBlock).strength(hardness, blastResistance)
						.sound(sound).requiresCorrectToolForDrops(), name));

		this.registryPath = name;
		this.toolHardnessLevel = toolHardnessLevel;
	}

	@Override
	public String mineralogyRegistryPath() {
		return registryPath;
	}

	private final int toolHardnessLevel;
}
