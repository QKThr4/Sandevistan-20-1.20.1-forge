package com.sandevistanmod.registry;

import com.sandevistanmod.SandevistanMod;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

/**
 * Fluido Refrigerante como fluido de verdade (azul forte): circula nos canos e tanques do Create (e de qualquer mod de fluidos).
 * O frasco de Fluido Refrigerante esvazia nele (Item Drain do Create) e, com um frasco de vidro, o Spout do Create enche de volta.
 */
public final class ModFluids {
    private ModFluids() {}

    public static final int BOTTLE = 250;
    public static final int COLOR = 0xFF0A3CFF;

    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, SandevistanMod.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, SandevistanMod.MODID);

    public static final RegistryObject<FluidType> TYPE = TYPES.register("refrigerante", () -> new FluidType(
            FluidType.Properties.create().density(1000).viscosity(1000).temperature(270)
                    .canSwim(false).canDrown(false).supportsBoating(false)) {
        // Na 1.20.1 o visual do fluido vem do proprio FluidType (initializeClient), nao de um evento.
        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
            consumer.accept(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return new ResourceLocation("minecraft", "block/water_still");
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return new ResourceLocation("minecraft", "block/water_flow");
                }

                @Override
                public int getTintColor() {
                    return COLOR;
                }
            });
        }
    });
    public static final RegistryObject<ForgeFlowingFluid> SOURCE = FLUIDS.register("refrigerante",
            () -> new ForgeFlowingFluid.Source(props()));
    public static final RegistryObject<ForgeFlowingFluid> FLOWING = FLUIDS.register("refrigerante_flowing",
            () -> new ForgeFlowingFluid.Flowing(props()));

    private static ForgeFlowingFluid.Properties props() {
        return new ForgeFlowingFluid.Properties(TYPE, SOURCE, FLOWING);
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        FLUIDS.register(bus);
    }

    /** O frasco cheio (250 mB): esvaziar vira um frasco de vidro. Encher e feito pela receita do Spout (create:filling). */
    public static final class BottleItem extends Item {
        public BottleItem(Properties props) {
            super(props);
        }

        // Na 1.20.1 a capability do item vem de initCapabilities (no lugar de registerItem do NeoForge).
        @Override
        public ICapabilityProvider initCapabilities(ItemStack stack, CompoundTag nbt) {
            return new ICapabilityProvider() {
                private final Bottle handler = new Bottle(stack);
                private final LazyOptional<IFluidHandlerItem> opt = LazyOptional.of(() -> handler);

                @NotNull
                @Override
                public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, Direction side) {
                    return ForgeCapabilities.FLUID_HANDLER_ITEM.orEmpty(cap, opt);
                }
            };
        }
    }

    private static final class Bottle implements IFluidHandlerItem {
        private ItemStack container;

        Bottle(ItemStack container) {
            this.container = container;
        }

        private boolean full() {
            return container.is(ModRegistries.FLUIDO.get());
        }

        @NotNull
        @Override
        public ItemStack getContainer() {
            return container;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @NotNull
        @Override
        public FluidStack getFluidInTank(int tank) {
            return full() ? new FluidStack(SOURCE.get(), BOTTLE) : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return BOTTLE;
        }

        @Override
        public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
            return 0;
        }

        @NotNull
        @Override
        public FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action) {
            if (!full() || resource.isEmpty() || resource.getFluid() != SOURCE.get() || resource.getAmount() < BOTTLE) return FluidStack.EMPTY;
            return drain(BOTTLE, action);
        }

        @NotNull
        @Override
        public FluidStack drain(int maxDrain, IFluidHandler.FluidAction action) {
            if (!full() || maxDrain < BOTTLE) return FluidStack.EMPTY;
            if (action.execute()) container = new ItemStack(Items.GLASS_BOTTLE);
            return new FluidStack(SOURCE.get(), BOTTLE);
        }
    }
}
