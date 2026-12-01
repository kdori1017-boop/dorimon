package com.dorimon.item;

import com.dorimon.DoriMon;
import com.dorimon.entity.ModEntities;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 아이템 등록: 도리볼(빈 볼), 몬스터가 든 도리볼, 스폰 알 3종 */
public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DoriMon.MODID);

    public static final DeferredItem<Item> DORI_BALL = ITEMS.register("dori_ball",
            () -> new DoriBallItem(new Item.Properties().stacksTo(16)));

    public static final DeferredItem<Item> FILLED_BALL = ITEMS.register("filled_ball",
            () -> new FilledBallItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> PPEPPELI_SPAWN_EGG = ITEMS.register("ppeppeli_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PPEPPELI, 0x6F3F2A, 0xE8B874, new Item.Properties()));

    public static final DeferredItem<Item> KKOREULI_SPAWN_EGG = ITEMS.register("kkoreuli_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.KKOREULI, 0x5C3420, 0xFF9EC0, new Item.Properties()));

    public static final DeferredItem<Item> AIZBOLA_SPAWN_EGG = ITEMS.register("aizbola_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.AIZBOLA, 0x46285F, 0x82FF78, new Item.Properties()));

    public static final DeferredItem<Item> SAESSAKMON_SPAWN_EGG = ITEMS.register("saessakmon_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.SAESSAKMON, 0x70C660, 0x7A5A34, new Item.Properties()));

    public static final DeferredItem<Item> PPULLONG_SPAWN_EGG = ITEMS.register("ppullong_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PPULLONG, 0xFFF8EC, 0xFFE7A3, new Item.Properties()));

    public static final DeferredItem<Item> PONGDANG_SPAWN_EGG = ITEMS.register("pongdang_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.PONGDANG, 0x70C6F2, 0x1E3C9C, new Item.Properties()));

    public static final DeferredItem<Item> BAGARITA_SPAWN_EGG = ITEMS.register("bagarita_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.BAGARITA, 0xD8C2F4, 0xFFC0DE, new Item.Properties()));
}
