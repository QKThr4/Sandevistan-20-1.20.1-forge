package com.sandevistanmod.logic;

import com.sandevistanmod.SandevistanMod;
import com.sandevistanmod.registry.ModRegistries;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Aldeoes com profissao tem 15% de chance (sorteada uma unica vez por aldeao, inclusive os que ja existiam no mundo)
 * de vender 1 implante aleatorio por 2,5x a Carga Cibernetica em esmeraldas. Quanto melhor o implante, mais raro.
 */
@Mod.EventBusSubscriber(modid = SandevistanMod.MODID)
public final class VillagerImplantTrades {
    private VillagerImplantTrades() {}

    public static final float CHANCE = 0.15f;
    private static final String TAG = "sd_imp_roll";

    @SubscribeEvent
    public static void tick(LivingEvent.LivingTickEvent e) {
        if (!(e.getEntity() instanceof Villager v) || v.level().isClientSide || v.tickCount % 100 != 7) return;
        var data = v.getPersistentData();
        if (data.getBoolean(TAG)) return;
        VillagerProfession p = v.getVillagerData().getProfession();
        if (p == VillagerProfession.NONE || p == VillagerProfession.NITWIT || p == ModRegistries.RIPPERDOC.get() || v.isBaby()) return;
        data.putBoolean(TAG, true);
        if (v.getRandom().nextFloat() >= CHANCE) return;
        ImplantCatalog.Entry en = ImplantCatalog.all().get(ImplantCatalog.pick(v.getRandom(), null));
        int price = Math.min(64, ImplantCatalog.price(en, ImplantCatalog.VILLAGER_MULT));
        v.getOffers().add(new MerchantOffer(new ItemStack(Items.EMERALD, price), en.copy(), 1, 15, 0.05f));
    }
}
