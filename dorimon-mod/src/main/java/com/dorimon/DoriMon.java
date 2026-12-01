package com.dorimon;

import com.dorimon.entity.BaseMon;
import com.dorimon.entity.Aizbola;
import com.dorimon.entity.Bagarita;
import com.dorimon.entity.Kkoreuli;
import com.dorimon.entity.Pongdang;
import com.dorimon.entity.Ppeppeli;
import com.dorimon.entity.Saessakmon;
import com.dorimon.entity.Ppullong;
import com.dorimon.item.ModItems;
import com.dorimon.entity.ModEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 도리몬 모드의 시작점.
 * 몹 3종(빼빼리, 꼬르리, 바가리타)과 도리볼을 게임에 등록한다.
 */
@Mod(DoriMon.MODID)
public class DoriMon {
    public static final String MODID = "dorimon";

    // 크리에이티브 탭 "도리몬"
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.dorimon"))
            .icon(() -> new ItemStack(ModItems.DORI_BALL.get()))
            .displayItems((params, out) -> {
                out.accept(ModItems.DORI_BALL.get());
                out.accept(ModItems.PPEPPELI_SPAWN_EGG.get());
                out.accept(ModItems.KKOREULI_SPAWN_EGG.get());
                out.accept(ModItems.BAGARITA_SPAWN_EGG.get());
                out.accept(ModItems.PONGDANG_SPAWN_EGG.get());
                out.accept(ModItems.SAESSAKMON_SPAWN_EGG.get());
                out.accept(ModItems.PPULLONG_SPAWN_EGG.get());
                out.accept(ModItems.AIZBOLA_SPAWN_EGG.get());
            })
            .build());

    public DoriMon(IEventBus modBus, ModContainer container) {
        ModEntities.ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        TABS.register(modBus);
        modBus.addListener(this::registerAttributes);
        modBus.addListener(this::registerSpawnPlacements);
        NeoForge.EVENT_BUS.addListener(this::onLivingDeath);
    }

    // 몹 능력치(체력, 속도, 공격력) 등록
    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.PPEPPELI.get(), Ppeppeli.createAttributes().build());
        event.put(ModEntities.KKOREULI.get(), Kkoreuli.createAttributes().build());
        event.put(ModEntities.BAGARITA.get(), Bagarita.createAttributes().build());
        event.put(ModEntities.AIZBOLA.get(), Aizbola.createAttributes().build());
        event.put(ModEntities.PONGDANG.get(), Pongdang.createAttributes().build());
        event.put(ModEntities.SAESSAKMON.get(), Saessakmon.createAttributes().build());
        event.put(ModEntities.PPULLONG.get(), Ppullong.createAttributes().build());
    }

    // 야생에서 풀 블록 위에 자연 스폰되도록 설정 (어느 바이옴인지는 data/.../biome_modifier 파일에서 정함)
    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(ModEntities.PPEPPELI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.KKOREULI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.BAGARITA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.AIZBOLA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // 퐁당이: 강·바다의 물속에서 태어남
        event.register(ModEntities.PONGDANG.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getFluidState(pos).is(FluidTags.WATER)
                        && level.getFluidState(pos.below()).is(FluidTags.WATER),
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SAESSAKMON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PPULLONG.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    // 내 몬스터가 다른 몹을 쓰러뜨리면 기록 (빼빼리 진화에 사용)
    private void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof BaseMon mon && !mon.level().isClientSide) {
            mon.onKilledMob();
        }
    }
}
