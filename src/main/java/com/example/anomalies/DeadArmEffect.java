package com.example.anomalies;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

public class DeadArmEffect extends MobEffect {
    public DeadArmEffect() {
        super(MobEffectCategory.HARMFUL, 0x444444);
    }

    // молоко не лечит
    @Override
    public List<ItemStack> getCurativeItems() {
        return new ArrayList<>();
    }
}
