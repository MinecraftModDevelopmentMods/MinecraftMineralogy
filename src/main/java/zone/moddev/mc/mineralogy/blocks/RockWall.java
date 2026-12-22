package zone.moddev.mc.mineralogy.blocks;

import zone.moddev.mc.mineralogy.init.RegistrationProperties;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
*
* @author Jasmine Iwanek
*
*/
public class RockWall extends WallBlock implements NamedMineralogyBlock {
	private final String registryPath;
	public RockWall(Block materialBlock, float hardness, float blastResistance, int toolHardnessLevel,
				ResourceKey<BlockSoundSet> sound, String name) {
		super(RegistrationProperties.block(
				BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.STONE)
						.strength(hardness, blastResistance).sound(sound).requiresCorrectToolForDrops(), name));

		this.registryPath = name;
		this.toolHardnessLevel = toolHardnessLevel;
	 }

	@Override
	public String mineralogyRegistryPath() {
		return registryPath;
	}

	private final int toolHardnessLevel;
}
