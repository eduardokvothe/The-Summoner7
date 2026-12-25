package com.thesummoner.registry;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.item.BakersJournalItem;
import com.thesummoner.item.OrcSummoningScrollItem;
import com.thesummoner.item.SummoningLeatherItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public class ModItems {

    public static final Item ORC_SUMMONING_SCROLL = registerItem(
            "orc_summoning_scroll",
            props -> new OrcSummoningScrollItem(props.stacksTo(1))
    );

    public static final Item SUMMONING_LEATHER = registerItem(
            "summoning_leather",
            props -> new SummoningLeatherItem(props.stacksTo(1))
    );

    public static final Item BAKERS_JOURNAL = registerItem(
            "bakers_journal",
            props -> new BakersJournalItem(props.stacksTo(1))
    );

    public static final CreativeModeTab SUMMONER_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "main"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(SUMMONING_LEATHER))
                    .title(Component.translatable("itemGroup.the_summoner.main"))
                    .displayItems((context, entries) -> {
                        entries.accept(ORC_SUMMONING_SCROLL);
                        entries.accept(SUMMONING_LEATHER);
                        entries.accept(BAKERS_JOURNAL);
                    })
                    .build()
    );

    private static Item registerItem(String name, Function<Item.Properties, Item> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        Item.Properties properties = new Item.Properties().setId(key);
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties));
    }

    public static boolean isSummonerItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return item == ORC_SUMMONING_SCROLL || item == SUMMONING_LEATHER || item == BAKERS_JOURNAL;
    }

    public static void registerItems() {
        TheSummonerMod.LOGGER.info("Itens de The Summoner registrados.");
    }
}
