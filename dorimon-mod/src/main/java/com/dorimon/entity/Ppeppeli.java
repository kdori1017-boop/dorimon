package com.dorimon.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** 빼빼리 (노말). 내 빼빼리가 몹을 EVOLVE_KILLS 마리 쓰러뜨리면 꼬르리로 진화한다. */
public class Ppeppeli extends BaseMon {
    public static final int EVOLVE_KILLS = 5;

    public Ppeppeli(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, "ppeppeli");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COOKIE) || stack.is(Items.SUGAR);
    }

    @Override
    public void onKilledMob() {
        super.onKilledMob();
        if (this.isTame() && this.kills >= EVOLVE_KILLS && this.level() instanceof ServerLevel server) {
            evolve(server);
        }
    }

    private void evolve(ServerLevel server) {
        Kkoreuli next = ModEntities.KKOREULI.get().create(server);
        if (next == null) return;
        next.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
        next.setTame(true, false);
        next.setOwnerUUID(this.getOwnerUUID());
        if (this.hasCustomName()) next.setCustomName(this.getCustomName());
        next.setOrderedToSit(this.isOrderedToSit());
        server.addFreshEntity(next);

        server.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, getX(), getY() + 0.6, getZ(), 60, 0.4, 0.6, 0.4, 0.3);
        server.playSound(null, blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 1.0F, 1.2F);
        if (this.getOwner() instanceof Player owner) {
            owner.sendSystemMessage(Component.translatable("message.dorimon.evolved", this.getDisplayName(), next.getDisplayName()));
        }
        this.discard();
    }
}
