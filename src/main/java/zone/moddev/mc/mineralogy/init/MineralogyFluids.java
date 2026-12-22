package zone.moddev.mc.mineralogy.init;

import zone.moddev.mc.mineralogy.Mineralogy;
import zone.moddev.mc.mineralogy.blocks.MineralogyLiquidBlock;
import zone.moddev.mc.mineralogy.items.MineralogyBucketItem;

import net.neoforged.neoforge.common.SoundActions;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class MineralogyFluids {
	private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID,
			Mineralogy.MODID);
	private static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS =
			DeferredRegister.create(BuiltInRegistries.BLOCK, Mineralogy.MODID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM,
			Mineralogy.MODID);

	private static final Identifier CRUDE_OIL_STILL = Identifier.fromNamespaceAndPath(Mineralogy.MODID, "blocks/crude_oil_still");
	private static final Identifier CRUDE_OIL_FLOW = Identifier.fromNamespaceAndPath(Mineralogy.MODID, "blocks/crude_oil_flow");

    private static BaseFlowingFluid createCrudeOil() {
        Fluid.Properties properties = Fluid.Properties.of()
                .bucketItem(net.minecraft.resources.ResourceKey.create(
                        net.minecraft.core.registries.Registries.ITEM,
                        Identifier.fromNamespaceAndPath(Mineralogy.MODID, "crude_oil_bucket")))
                .soundEvent(SoundEvents.BUCKET_FILL).explosionResistance(100.0F).pathfindable()
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY);
        return new BaseFlowingFluid(properties, MineralogyFluids::crudeOilBlock) {
            @Override
            protected int getSlopeFindDistance(net.minecraft.world.level.LevelReader level) { return 2; }
            @Override
            protected int getDropOff(net.minecraft.world.level.LevelReader level) { return 2; }
            @Override
            public int getTickDelay(net.minecraft.world.level.LevelReader level) { return 15; }
        };
    }

    public static final DeferredHolder<Fluid, BaseFlowingFluid> CRUDE_OIL =
            FLUIDS.register("crude_oil", MineralogyFluids::createCrudeOil);
    // Keep the old registry identity for saved ticks and external references.
    // New source and flowing states both use CRUDE_OIL on Minecraft 26.4.
    public static final DeferredHolder<Fluid, BaseFlowingFluid> FLOWING_CRUDE_OIL =
            FLUIDS.register("flowing_crude_oil", MineralogyFluids::createCrudeOil);
	public static final DeferredHolder<net.minecraft.world.level.block.Block, LiquidBlock> CRUDE_OIL_BLOCK = BLOCKS.register("crude_oil",
			() -> new MineralogyLiquidBlock(MineralogyFluids::crudeOilFlowing,
					RegistrationProperties.block(BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable()
							.noCollision().strength(100.0F).noLootTable().liquid()
							.pushReaction(PushReaction.POPPED), "crude_oil")));
	public static final DeferredHolder<Item, Item> CRUDE_OIL_BUCKET = ITEMS.register("crude_oil_bucket",
			() -> new MineralogyBucketItem(MineralogyFluids::crudeOil,
					RegistrationProperties.item(
							new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1), "crude_oil_bucket")));

	public static void register(IEventBus modEventBus) {
		FLUIDS.register(modEventBus);
		BLOCKS.register(modEventBus);
		ITEMS.register(modEventBus);
	}

	public static Identifier crudeOilStillTexture() {
		return CRUDE_OIL_STILL;
	}

	public static Identifier crudeOilFlowTexture() {
		return CRUDE_OIL_FLOW;
	}

	public static Fluid crudeOil() {
		return CRUDE_OIL.get();
	}

	public static FlowingFluid crudeOilFlowing() {
		return CRUDE_OIL.get();
	}

	public static Fluid flowingCrudeOil() {
		return FLOWING_CRUDE_OIL.get();
	}

	public static LiquidBlock crudeOilBlock() {
		return CRUDE_OIL_BLOCK.get();
	}

	public static Item crudeOilBucket() {
		return CRUDE_OIL_BUCKET.get();
	}

	private MineralogyFluids() {
		throw new IllegalAccessError("Not an instantiable class");
	}
}
