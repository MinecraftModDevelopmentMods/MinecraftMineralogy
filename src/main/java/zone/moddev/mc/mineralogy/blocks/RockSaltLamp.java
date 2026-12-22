package zone.moddev.mc.mineralogy.blocks;

import zone.moddev.mc.mineralogy.init.RegistrationProperties;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.Level;

import net.minecraft.util.RandomSource;

public class RockSaltLamp extends Block implements NamedMineralogyBlock {
	public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class);

	private static final VoxelShape STANDING_SHAPE = Block.box(6.4D, 0.0D, 6.4D, 9.6D, 9.6D, 9.6D);
	private static final VoxelShape NORTH_SHAPE = Block.box(5.6D, 3.2D, 11.2D, 10.4D, 12.8D, 16.0D);
	private static final VoxelShape SOUTH_SHAPE = Block.box(5.6D, 3.2D, 0.0D, 10.4D, 12.8D, 4.8D);
	private static final VoxelShape WEST_SHAPE = Block.box(11.2D, 3.2D, 5.6D, 16.0D, 12.8D, 10.4D);
	private static final VoxelShape EAST_SHAPE = Block.box(0.0D, 3.2D, 5.6D, 4.8D, 12.8D, 10.4D);

	public RockSaltLamp() {
		super(RegistrationProperties.block(
				BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.STONE).strength(0.25F)
						.lightLevel(state -> 15).sound(BlockSoundSets.STONE), "rocksaltlamp"));
		this.registerDefaultState(this.getStateDefinition().any().setValue(FACING, Direction.UP));
	}

	@Override
	public String mineralogyRegistryPath() {
		return "rocksaltlamp";
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		switch (state.getValue(FACING)) {
			case EAST:
				return EAST_SHAPE;
			case WEST:
				return WEST_SHAPE;
			case SOUTH:
				return SOUTH_SHAPE;
			case NORTH:
				return NORTH_SHAPE;
			default:
				return STANDING_SHAPE;
		}
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return net.minecraft.world.phys.shapes.Shapes.empty();
	}

	public boolean isCollisionShapeFullBlock(BlockState state, BlockGetter world, BlockPos pos) {
		return false;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Level world = context.getLevel();
		BlockPos pos = context.getClickedPos();

		for (Direction facing : context.getNearestLookingDirections()) {
			BlockState state = this.defaultBlockState().setValue(FACING, facing);
			if (state.canSurvive(world, pos)) {
				return state;
			}
		}

		return null;
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks,
			BlockPos currentPos, Direction facing, BlockPos facingPos, BlockState facingState,
			RandomSource random) {
		return facing.getOpposite() == state.getValue(FACING) && !state.canSurvive(world, currentPos)
				? Blocks.AIR.defaultBlockState()
				: state;
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		Direction facing = state.getValue(FACING);
		BlockPos supportPos = pos.relative(facing.getOpposite());
		BlockState support = world.getBlockState(supportPos);

		if (facing.getAxis().isVertical()) {
			// Match vanilla standing-torch support, including fences. The legacy
			// lamp accepted canPlaceTorchOnTop blocks in both vertical orientations.
			return Block.canSupportCenter(world, supportPos, facing);
		}

		return support.isFaceSturdy(world, supportPos, facing);
	}

	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
		Direction facing = state.getValue(FACING);
		double x = (double) pos.getX() + 0.5D;
		double y = (double) pos.getY() + 0.7D;
		double z = (double) pos.getZ() + 0.5D;

		if (facing.getAxis().isHorizontal()) {
			Direction opposite = facing.getOpposite();
			world.addParticle(ParticleTypes.SMOKE,
					x + 0.27D * (double) opposite.getStepX(),
					y + 0.22D,
					z + 0.27D * (double) opposite.getStepZ(),
					0.0D, 0.0D, 0.0D);
		} else {
			world.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
		}
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return rotate(state, mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}
}
