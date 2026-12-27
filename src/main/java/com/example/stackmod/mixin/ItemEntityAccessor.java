package com.example.stackmod.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemEntity.class)
public interface ItemEntityAccessor {
    @Accessor("age")
    int stackmod$getAge();

    @Accessor("age")
    void stackmod$setAge(int age);
}
