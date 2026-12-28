package com.example.anomalies;

import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.*;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.*;

public class ModContent {
    private static final String ID = Anomalies.ID;
    private static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, ID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ID);

    public static final RegistryObject<FluidType> OOZE_TYPE = FLUID_TYPES.register("divine_ooze",
        () -> new FluidType(FluidType.Properties.create().density(3000).viscosity(4000)) {
            @Override
            public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(new IClientFluidTypeExtensions() {
                    @Override
                    public ResourceLocation getStillTexture() {
                        return new ResourceLocation(ID, "block/ooze_still");
                    }
                    @Override
                    public ResourceLocation getFlowingTexture() {
                        return new ResourceLocation(ID, "block/ooze_flow");
                    }
                });
            }
        });

    public static final RegistryObject<FlowingFluid> OOZE = FLUIDS.register("divine_ooze",
        () -> new ForgeFlowingFluid.Source(ModContent.fluidProperties()));
    public static final RegistryObject<FlowingFluid> OOZE_FLOWING = FLUIDS.register("flowing_divine_ooze",
        () -> new ForgeFlowingFluid.Flowing(ModContent.fluidProperties()));

    public static final RegistryObject<LiquidBlock> OOZE_BLOCK = BLOCKS.register("divine_ooze",
        () -> new OozeBlock(ModContent.OOZE, BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK).replaceable().noCollission().strength(100.0F)
            .pushReaction(PushReaction.DESTROY).noLootTable().liquid()));

    public static final RegistryObject<Item> BUCKET = ITEMS.register("divine_ooze_bucket",
        () -> new BucketItem(ModContent.OOZE, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final RegistryObject<Item> SHARD = ITEMS.register("divinity_shard",
        () -> new DivinityShardItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<MobEffect> DEAD_ARM = EFFECTS.register("dead_arm", DeadArmEffect::new);

    public static final RegistryObject<Item> SAW = ITEMS.register("bone_saw",
        () -> new SawItem(new Item.Properties().durability(16)));
    public static final RegistryObject<Item> WOOD_ARM = ITEMS.register("wooden_prosthetic",
        () -> new ProstheticItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DEEPSLATE_ARM = ITEMS.register("deepslate_prosthetic",
        () -> new ProstheticItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DIVINE_ARM = ITEMS.register("divine_prosthetic",
        () -> new ProstheticItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, ID);
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
        .title(net.minecraft.network.chat.Component.translatable("itemGroup.anomalies"))
        .icon(() -> new ItemStack(ModContent.SHARD.get()))
        .displayItems((params, out) -> {
            out.accept(ModContent.SHARD.get());
            out.accept(ModContent.BUCKET.get());
            out.accept(ModContent.SAW.get());
            out.accept(ModContent.WOOD_ARM.get());
            out.accept(ModContent.DEEPSLATE_ARM.get());
            out.accept(ModContent.DIVINE_ARM.get());
        }).build());

    private static ForgeFlowingFluid.Properties fluidProperties() {
        return new ForgeFlowingFluid.Properties(OOZE_TYPE, OOZE, OOZE_FLOWING)
            .block(OOZE_BLOCK).bucket(BUCKET).slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(30);
    }

    public static void register(IEventBus bus) {
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        EFFECTS.register(bus);
        TABS.register(bus);
    }
}
