package com.dorimon.entity;

import com.dorimon.DoriMon;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 몹과 도리볼(던지는 공)의 종류를 등록한다. sized(가로, 세로)는 블록 단위 크기. */
public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, DoriMon.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Ppeppeli>> PPEPPELI = ENTITIES.register("ppeppeli",
            () -> EntityType.Builder.of(Ppeppeli::new, MobCategory.CREATURE).sized(0.45f, 1.2f).build("ppeppeli"));

    public static final DeferredHolder<EntityType<?>, EntityType<Kkoreuli>> KKOREULI = ENTITIES.register("kkoreuli",
            () -> EntityType.Builder.of(Kkoreuli::new, MobCategory.CREATURE).sized(0.7f, 1.3f).build("kkoreuli"));

    public static final DeferredHolder<EntityType<?>, EntityType<Bagarita>> BAGARITA = ENTITIES.register("bagarita",
            () -> EntityType.Builder.of(Bagarita::new, MobCategory.CREATURE).sized(0.6f, 1.4f).build("bagarita"));

    public static final DeferredHolder<EntityType<?>, EntityType<Aizbola>> AIZBOLA = ENTITIES.register("aizbola",
            () -> EntityType.Builder.of(Aizbola::new, MobCategory.CREATURE).sized(1.2f, 2.9f).build("aizbola"));

    public static final DeferredHolder<EntityType<?>, EntityType<Saessakmon>> SAESSAKMON = ENTITIES.register("saessakmon",
            () -> EntityType.Builder.of(Saessakmon::new, MobCategory.CREATURE).sized(0.7f, 0.8f).build("saessakmon"));

    public static final DeferredHolder<EntityType<?>, EntityType<Ppullong>> PPULLONG = ENTITIES.register("ppullong",
            () -> EntityType.Builder.of(Ppullong::new, MobCategory.CREATURE).sized(0.7f, 1.0f).build("ppullong"));

    public static final DeferredHolder<EntityType<?>, EntityType<Pongdang>> PONGDANG = ENTITIES.register("pongdang",
            () -> EntityType.Builder.of(Pongdang::new, MobCategory.CREATURE).sized(0.9f, 0.9f).build("pongdang"));

    public static final DeferredHolder<EntityType<?>, EntityType<DoriBallEntity>> DORI_BALL = ENTITIES.register("dori_ball",
            () -> EntityType.Builder.<DoriBallEntity>of(DoriBallEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build("dori_ball"));
}
