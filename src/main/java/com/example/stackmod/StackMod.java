package com.example.stackmod;

import com.example.stackmod.mixin.LivingEntityAccessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;

public class StackMod implements ModInitializer {
    @Override
    public void onInitialize() {
        Stacks.init();

        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            long time = level.getGameTime();
            if (time % 20 == 0) Stacks.mergeItems(level);
            if (time % 40 == 0) Stacks.mergeMobs(level);
        });

        // ตัวที่ซ้อนกันอยู่ "ตาย" หนึ่งครั้ง = ดรอปของ 1 ตัว แล้วจำนวนลดลง 1
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (!(entity instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)) return true;
            int count = Stacks.get(mob);
            // /kill และตกโลก ให้หายทั้งกอง
            if (count <= 1 || source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.FELL_OUT_OF_WORLD)) return true;

            EnumMap<EquipmentSlot, ItemStack> gear = new EnumMap<>(EquipmentSlot.class);
            for (EquipmentSlot slot : EquipmentSlot.values()) gear.put(slot, mob.getItemBySlot(slot).copy());

            ((LivingEntityAccessor) mob).stackmod$dropAllDeathLoot(level, source);

            gear.forEach(mob::setItemSlot);
            mob.setHealth(mob.getMaxHealth());
            mob.clearFire();
            Stacks.setMob(mob, count - 1);
            return false;
        });
    }
}
