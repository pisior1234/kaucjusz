package com.example.kaucjusz.registry;

import com.example.kaucjusz.KaucjuszMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public final class KaucjuszItems {
    public static final RegistryKey<Item> KAUCJUSZ_SHEEP_SPAWN_EGG_KEY =
            RegistryKey.of(RegistryKeys.ITEM, KaucjuszMod.id("kaucjusz_sheep_spawn_egg"));

    public static final Item KAUCJUSZ_SHEEP_SPAWN_EGG = Registry.register(
            Registries.ITEM,
            KAUCJUSZ_SHEEP_SPAWN_EGG_KEY,
            new SpawnEggItem(KaucjuszEntities.KAUCJUSZ_SHEEP, new Item.Settings().registryKey(KAUCJUSZ_SHEEP_SPAWN_EGG_KEY))
    );

    private KaucjuszItems() {
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(KAUCJUSZ_SHEEP_SPAWN_EGG));
    }
}
