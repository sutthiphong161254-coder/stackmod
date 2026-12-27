package com.example.stackmod.mixin;

import com.example.stackmod.Stacks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
public abstract class MobMixin {
    // mob ที่เก็บของได้ (ชาวบ้าน จิ้งจอก ฯลฯ) จะได้ไม่ทำส่วนเกินหาย
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V"))
    private void stackmod$beforeMobPickup(Mob mob, ServerLevel level, ItemEntity item, Operation<Void> original) {
        Stacks.release(item);
        original.call(mob, level, item);
    }
}
