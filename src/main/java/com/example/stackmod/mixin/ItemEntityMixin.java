package com.example.stackmod.mixin;

import com.example.stackmod.Stacks;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    // ปิดการรวมกองแบบเดิมของเกม เพื่อไม่ให้จำนวนส่วนเกินหาย
    @Inject(method = "mergeWithNeighbours", at = @At("HEAD"), cancellable = true)
    private void stackmod$noVanillaMerge(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "playerTouch", at = @At("HEAD"))
    private void stackmod$beforePickup(Player player, CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (self.level().isClientSide() || self.hasPickUpDelay()) return;
        // กระเป๋าเต็มก็ไม่ต้องแยกกอง
        if (player.getInventory().getFreeSlot() == -1
                && player.getInventory().getSlotWithRemainingSpace(self.getItem()) == -1) return;
        Stacks.release(self);
    }
}
