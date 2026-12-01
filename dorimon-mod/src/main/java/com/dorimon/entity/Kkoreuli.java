package com.dorimon.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** 꼬르리 (노말). 빼빼리의 진화형. 튼튼하고 몸통 박치기가 세다. */
public class Kkoreuli extends BaseMon {
    public Kkoreuli(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, "kkoreuli");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COOKIE) || stack.is(Items.SUGAR) || stack.is(Items.CAKE);
    }
}
