package com.dorimon.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.List;

/**
 * ✦ 전설의 도리몬 에이즈볼라 (독 · 악) ✦  - 손오공 모티브, 여의봉을 든 원숭이 왕
 * - 기술 "감염": 평소 공격. 맞은 적에게 독을 건다.
 * - 기술 "휘몰아치기": 4번째 공격마다 여의봉을 빙빙 돌리며 두 바퀴 회전, 주변 적 모두에게 피해 + 독.
 * - 독에 걸리지 않음. 야생일 때는 보스 체력바가 뜬다.
 * - 잡기 어려움 (보통 몬스터의 1/4 확률). 어두운 숲·늪에서 아주 드물게 나타남.
 */
public class Aizbola extends BaseMon {
    private static final RawAnimation SWIRL = RawAnimation.begin().thenPlay("animation.aizbola.swirl");
    private int attackCount;
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.dorimon.aizbola"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);

    public Aizbola(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, "aizbola");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.SPIDER_EYE) || stack.is(Items.FERMENTED_SPIDER_EYE) || stack.is(Items.GOLDEN_APPLE);
    }

    @Override
    public double catchRateMultiplier() {
        return 0.25D;
    }

    @Override
    protected void addExtraTriggers(AnimationController<BaseMon> controller) {
        controller.triggerableAnim("swirl", SWIRL);
    }

    // ---------- 기술 ----------
    @Override
    protected void onSuccessfulHit(Entity target) {
        this.attackCount++;
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this); // 감염: 독 II 5초
        }
        if (this.attackCount % 4 == 0 && this.level() instanceof ServerLevel server) {
            whirlwind(server);
        } else {
            this.triggerAnim("main", "attack");
        }
    }

    /** 휘몰아치기: 주변 3블록 안의 적 모두 공격 */
    private void whirlwind(ServerLevel server) {
        this.triggerAnim("main", "swirl");
        LivingEntity owner = this.getOwner();
        List<LivingEntity> around = server.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0D),
                e -> e != this && e != owner && e.isAlive() && this.wantsToAttack(e, owner));
        for (LivingEntity e : around) {
            e.hurt(this.damageSources().mobAttack(this), 7.0F);
            e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), this);
        }
        server.sendParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY() + 0.8, getZ(), 8, 1.5, 0.2, 1.5, 0.0);
        server.sendParticles(ParticleTypes.WITCH, getX(), getY() + 0.8, getZ(), 40, 1.8, 0.4, 1.8, 0.05);
        server.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.0F, 0.7F);
        if (owner != null) owner.sendSystemMessage(Component.translatable("message.dorimon.swirl", this.getDisplayName()));
    }

    // 독에 면역
    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.is(MobEffects.POISON)) return false;
        return super.canBeAffected(effect);
    }

    // ---------- 전설 연출 ----------
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.random.nextInt(3) == 0) {
            this.level().addParticle(ParticleTypes.WITCH,
                    getRandomX(0.6D), getRandomY(), getRandomZ(0.6D), 0.0D, 0.02D, 0.0D);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        this.bossEvent.setVisible(!this.isTame());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
