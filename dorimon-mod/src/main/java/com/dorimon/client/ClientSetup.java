package com.dorimon.client;

import com.dorimon.DoriMon;
import com.dorimon.entity.BaseMon;
import com.dorimon.entity.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * 화면에 그리는 방법 등록 (클라이언트 전용).
 * 모델/모션/텍스처는 assets/dorimon/geo/entity, animations/entity, textures/entity 에서 이름으로 찾는다.
 */
@EventBusSubscriber(modid = DoriMon.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.PPEPPELI.get(), ctx -> new MonRenderer<>(ctx, "ppeppeli", false, 0.3F));
        event.registerEntityRenderer(ModEntities.KKOREULI.get(), ctx -> new MonRenderer<>(ctx, "kkoreuli", false, 0.45F));
        event.registerEntityRenderer(ModEntities.BAGARITA.get(), ctx -> new MonRenderer<>(ctx, "bagarita", true, 0.4F));
        event.registerEntityRenderer(ModEntities.AIZBOLA.get(), ctx -> {
            MonRenderer<com.dorimon.entity.Aizbola> r = new MonRenderer<>(ctx, "aizbola", true, 1.0F);
            r.addRenderLayer(new AutoGlowingGeoLayer<>(r));   // 눈·보석·여의봉 룬이 어둠 속에서 빛남
            r.withScale(1.3F);   // 플레이어보다 훨씬 큰 전설 크기
            return r;
        });
        event.registerEntityRenderer(ModEntities.SAESSAKMON.get(), ctx -> new MonRenderer<>(ctx, "saessakmon", false, 0.4F));
        event.registerEntityRenderer(ModEntities.PPULLONG.get(), ctx -> new MonRenderer<>(ctx, "ppullong", true, 0.45F));
        event.registerEntityRenderer(ModEntities.PONGDANG.get(), ctx -> {
            MonRenderer<com.dorimon.entity.Pongdang> r = new MonRenderer<>(ctx, "pongdang", true, 0.5F);
            r.addRenderLayer(new AutoGlowingGeoLayer<>(r));   // 눈동자 반짝이가 어둠·물속에서도 빛남
            return r;
        });
        event.registerEntityRenderer(ModEntities.DORI_BALL.get(), ThrownItemRenderer::new);
    }

    public static class MonRenderer<T extends BaseMon> extends GeoEntityRenderer<T> {
        public MonRenderer(EntityRendererProvider.Context ctx, String name, boolean turnsHead, float shadow) {
            super(ctx, new DefaultedEntityGeoModel<>(ResourceLocation.fromNamespaceAndPath(DoriMon.MODID, name), turnsHead));
            this.shadowRadius = shadow;
        }
    }
}
