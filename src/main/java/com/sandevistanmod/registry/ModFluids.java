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
    public static final int COLOR = 0xFF00E5FF;
    /** Imunossupressor: verde. Estabilizador Neural (Mente Boa): roxo. */
    public static final int COLOR_IMUNO = 0xFF22DD44;
    public static final int COLOR_STAB = 0xFFAA33FF;

    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, SandevistanMod.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, SandevistanMod.MODID);

    /** Um fluido do mod (tipo + fonte + fluindo) e a cor dele. */
    public static final class Fl {
        public final int color;
        public RegistryObject<FluidType> type;
        public RegistryObject<ForgeFlowingFluid> source;
        public RegistryObject<ForgeFlowingFluid> flowing;

        Fl(int color) {
            this.color = color;
        }

        ForgeFlowingFluid.Properties props() {
            return new ForgeFlowingFluid.Properties(type, source, flowing);
        }
    }

    private static Fl make(String name, int color) {
        Fl f = new Fl(color);
        f.type = TYPES.register(name, () -> new FluidType(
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
                        return color;
                    }
                });
            }
        });
        f.source = FLUIDS.register(name, () -> new ForgeFlowingFluid.Source(f.props()));
        f.flowing = FLUIDS.register(name + "_flowing", () -> new ForgeFlowingFluid.Flowing(f.props()));
        return f;
    }

    public static final Fl REFRIG = make("refrigerante", COLOR);
    public static final Fl IMUNO_1 = make("imunossupressor", COLOR_IMUNO);
    public static final Fl IMUNO_2 = make("imunossupressor_2", COLOR_IMUNO);
    public static final Fl IMUNO_3 = make("imunossupressor_3", COLOR_IMUNO);
    public static final Fl STAB_1 = make("estabilizador_neural", COLOR_STAB);
    public static final Fl STAB_2 = make("estabilizador_neural_2", COLOR_STAB);
    public static final Fl STAB_3 = make("estabilizador_neural_3", COLOR_STAB);

    // atalhos do refrigerante
    public static final RegistryObject<FluidType> TYPE = REFRIG.type;
    public static final RegistryObject<ForgeFlowingFluid> SOURCE = REFRIG.source;
    public static final RegistryObject<ForgeFlowingFluid> FLOWING = REFRIG.flowing;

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
                private final Bottle handler = new Bottle(stack, REFRIG, Items.GLASS_BOTTLE);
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
        private final Fl fl;
        private final Item empty;

        Bottle(ItemStack container, Fl fl, Item empty) {
            this.container = container;
            this.fl = fl;
            this.empty = empty;
        }

        private boolean full() {
            return container.getCount() == 1;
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
            return full() ? new FluidStack(fl.source.get(), BOTTLE) : FluidStack.EMPTY;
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
            if (!full() || resource.isEmpty() || resource.getFluid() != fl.source.get() || resource.getAmount() < BOTTLE) return FluidStack.EMPTY;
            return drain(BOTTLE, action);
        }

        @NotNull
        @Override
        public FluidStack drain(int maxDrain, IFluidHandler.FluidAction action) {
            if (!full() || maxDrain < BOTTLE) return FluidStack.EMPTY;
            if (action.execute()) container = new ItemStack(empty);
            return new FluidStack(fl.source.get(), BOTTLE);
        }
    }

    /** Seringas cheias (imunossupressor/estabilizador) tambem esvaziam em fluido: capacidade ligada por evento. */
    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = SandevistanMod.MODID)
    public static final class Attach {
        @net.minecraftforge.eventbus.api.SubscribeEvent
        public static void onAttach(net.minecraftforge.event.AttachCapabilitiesEvent<ItemStack> ev) {
            ItemStack st = ev.getObject();
            Item it = st.getItem();
            Fl fl = it == ModRegistries.IMUNOSSUPRESSOR.get() ? IMUNO_1 : it == ModRegistries.IMUNOSSUPRESSOR_2.get() ? IMUNO_2
                    : it == ModRegistries.IMUNOSSUPRESSOR_3.get() ? IMUNO_3 : it == ModRegistries.ESTABILIZADOR.get() ? STAB_1
                    : it == ModRegistries.ESTABILIZADOR_2.get() ? STAB_2 : it == ModRegistries.ESTABILIZADOR_3.get() ? STAB_3 : null;
            if (fl == null) return;
            final Bottle handler = new Bottle(st, fl, ModRegistries.SERINGA.get());
            final LazyOptional<IFluidHandlerItem> opt = LazyOptional.of(() -> handler);
            ev.addCapability(new ResourceLocation(SandevistanMod.MODID, "seringa_fluid"), new ICapabilityProvider() {
                @NotNull
                @Override
                public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, Direction side) {
                    return ForgeCapabilities.FLUID_HANDLER_ITEM.orEmpty(cap, opt);
                }
            });
        }
    }
}
