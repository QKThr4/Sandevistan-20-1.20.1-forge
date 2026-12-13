package com.sandevistanmod.bench;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sandevistanmod.SandevistanMod;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Compatibilidade com o Create (opcional): cada receita das bancadas tambem vira uma receita de Mechanical Crafting do Create,
 * entao da para fazer tudo com automacao, sem a Bancada de Montagem nem o Reciclador (a mao continua precisando delas).
 * As receitas sao criadas na hora (sem depender da API do Create) e so se o Create estiver instalado.
 */
@Mod.EventBusSubscriber(modid = SandevistanMod.MODID)
public final class CreateCompat {
    private CreateCompat() {}

    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final int MAX = 9;

    @SubscribeEvent
    public static void onReload(AddReloadListenerEvent e) {
        if (!ModList.get().isLoaded("create")) return;
        var resources = e.getServerResources();
        e.addListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) rm -> {
            try {
                inject(resources.getRecipeManager());
            } catch (RuntimeException ex) {
                LOG.warn("Create compat: nao foi possivel adicionar as receitas", ex);
            }
        });
    }

    private static void inject(RecipeManager rm) {
        List<Recipe<?>> all = new ArrayList<>(rm.getRecipes());
        int added = 0;
        for (int kind = 0; kind <= 2; kind++) {
            int n = 0;
            for (BenchRecipes.Recipe r : BenchRecipes.of(kind)) {
                n++;
                JsonObject json = toJson(r);
                if (json == null) continue;
                ResourceLocation outId = ForgeRegistries.ITEMS.getKey(r.out().getItem());
                ResourceLocation id = new ResourceLocation(SandevistanMod.MODID,
                        "create/" + kind + "_" + n + "_" + outId.getPath());
                try {
                    // na 1.20.1 a receita e um objeto Recipe direto (sem RecipeHolder); o id fica dentro dela
                    all.add(RecipeManager.fromJson(id, json));
                    added++;
                } catch (RuntimeException ex) {
                    LOG.warn("Create compat: receita invalida {}: {}", id, ex.getMessage());
                }
            }
        }
        rm.replaceRecipes(all);
        LOG.info("Create compat: {} receitas de Mechanical Crafting adicionadas", added);
    }

    /** Receita das bancadas -> Mechanical Crafting (os itens preenchem a grade em ordem; null se nao couber). */
    private static JsonObject toJson(BenchRecipes.Recipe r) {
        Map<Item, Character> keys = new LinkedHashMap<>();
        List<Character> cells = new ArrayList<>();
        char next = 'A';
        for (BenchRecipes.Req q : r.in()) {
            Item it = q.icon().getItem();
            Character c = keys.get(it);
            if (c == null) {
                if (next > 'Z') return null;
                c = next++;
                keys.put(it, c);
            }
            for (int k = 0; k < q.count(); k++) cells.add(c);
        }
        int n = cells.size();
        if (n == 0 || n > MAX * MAX) return null;
        int w = Math.min(MAX, (int) Math.ceil(Math.sqrt(n)));
        int h = (int) Math.ceil(n / (double) w);
        if (h > MAX) return null;
        JsonArray pattern = new JsonArray();
        for (int row = 0; row < h; row++) {
            StringBuilder sb = new StringBuilder();
            for (int col = 0; col < w; col++) {
                int idx = row * w + col;
                sb.append(idx < n ? cells.get(idx) : ' ');
            }
            pattern.add(sb.toString());
        }
        JsonObject key = new JsonObject();
        for (Map.Entry<Item, Character> en : keys.entrySet()) {
            JsonObject ing = new JsonObject();
            ing.addProperty("item", ForgeRegistries.ITEMS.getKey(en.getKey()).toString());
            key.add(String.valueOf(en.getValue()), ing);
        }
        JsonObject res = new JsonObject();
        res.addProperty("item", ForgeRegistries.ITEMS.getKey(r.out().getItem()).toString());
        res.addProperty("count", r.out().getCount());
        JsonObject o = new JsonObject();
        o.addProperty("type", "create:mechanical_crafting");
        o.addProperty("acceptMirrored", false);
        o.add("key", key);
        o.add("pattern", pattern);
        o.add("result", res);
        return o;
    }
}
