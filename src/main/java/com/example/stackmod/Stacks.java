package com.example.stackmod;

import com.example.stackmod.mixin.ItemEntityAccessor;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class Stacks {
    private static final int MAX_MOBS = 100;
    private static final int MAX_ITEMS = 100_000;
    private static final double MOB_RADIUS = 6.0;
    private static final double ITEM_RADIUS = 3.0;

    private static final Set<String> NEVER_STACK = Set.of(
            "villager", "wandering_trader", "ender_dragon", "wither", "warden", "elder_guardian",
            "slime", "magma_cube", "sulfur_cube", "sheep", "horse", "donkey", "mule", "llama",
            "trader_llama", "camel", "skeleton_horse", "zombie_horse");

    // สำหรับ mob = จำนวนตัว, สำหรับไอเทม = จำนวนส่วนที่เกินจากหนึ่งสแต็ก
    private static AttachmentType<Integer> MOB_COUNT;
    private static AttachmentType<Integer> EXTRA;

    static void init() {
        MOB_COUNT = AttachmentRegistry.createPersistent(Identifier.fromNamespaceAndPath("stackmod", "mob_count"), Codec.INT);
        EXTRA = AttachmentRegistry.createPersistent(Identifier.fromNamespaceAndPath("stackmod", "extra_items"), Codec.INT);
    }

    // ---------- ไอเทม ----------

    public static int extra(ItemEntity e) {
        return e.getAttachedOrElse(EXTRA, 0);
    }

    private static int total(ItemEntity e) {
        return e.getItem().getCount() + extra(e);
    }

    private static void setTotal(ItemEntity e, int total) {
        ItemStack stack = e.getItem();
        int inStack = Math.min(total, stack.getMaxStackSize());
        e.setItem(stack.copyWithCount(inStack));
        e.setAttached(EXTRA, total - inStack);
        boolean show = total > 1;
        e.setCustomName(show ? Component.empty().append(e.getItem().getHoverName()).append(" x" + total) : null);
        e.setCustomNameVisible(show);
    }

    /** แยกส่วนที่เกินออกเป็นกองใหม่ ให้กองนี้เหลือไม่เกิน 1 สแต็กปกติ ก่อนที่เกมจะเก็บ */
    public static void release(ItemEntity e) {
        int extra = extra(e);
        if (extra <= 0 || !e.isAlive()) return;
        ItemEntity rest = new ItemEntity(e.level(), e.getX(), e.getY(), e.getZ(), e.getItem().copy());
        rest.setDeltaMovement(Vec3.ZERO);
        setTotal(rest, extra);
        ((ItemEntityAccessor) rest).stackmod$setAge(((ItemEntityAccessor) e).stackmod$getAge());
        e.level().addFreshEntity(rest);
        setTotal(e, e.getItem().getCount());
    }

    static void mergeItems(ServerLevel level) {
        List<ItemEntity> items = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof ItemEntity item) items.add(item);
        }
        for (ItemEntity target : items) {
            if (!target.isAlive() || target.getItem().getMaxStackSize() <= 1) continue;
            for (ItemEntity other : level.getEntitiesOfClass(ItemEntity.class, target.getBoundingBox().inflate(ITEM_RADIUS, 1.0, ITEM_RADIUS))) {
                if (other == target || !other.isAlive()
                        || !ItemStack.isSameItemSameComponents(target.getItem(), other.getItem())) continue;
                int sum = total(target) + total(other);
                if (sum > MAX_ITEMS) continue;
                ItemEntityAccessor t = (ItemEntityAccessor) target;
                t.stackmod$setAge(Math.min(t.stackmod$getAge(), ((ItemEntityAccessor) other).stackmod$getAge()));
                setTotal(target, sum);
                other.discard();
            }
        }
    }

    // ---------- Mob ----------

    public static int get(Mob mob) {
        return mob.getAttachedOrElse(MOB_COUNT, 1);
    }

    static void setMob(Mob mob, int count) {
        mob.setAttached(MOB_COUNT, count);
        boolean show = count > 1;
        mob.setCustomName(show ? Component.empty().append(mob.getType().getDescription()).append(" x" + count) : null);
        mob.setCustomNameVisible(show);
    }

    private static boolean canStack(Mob mob) {
        if (!mob.isAlive() || mob.isLeashed() || mob.isPassenger() || mob.isVehicle() || mob.isPersistenceRequired()) return false;
        if (mob.hasCustomName() && get(mob) <= 1) return false; // ตั้งชื่อเอง
        if (mob instanceof TamableAnimal pet && pet.isTame()) return false;
        return !NEVER_STACK.contains(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath());
    }

    private static boolean sameKind(Mob a, Mob b) {
        if (a.getType() != b.getType() || a.isBaby() != b.isBaby()) return false;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (!ItemStack.isSameItem(a.getItemBySlot(slot), b.getItemBySlot(slot))) return false;
        }
        return true;
    }

    static void mergeMobs(ServerLevel level) {
        List<Mob> mobs = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof Mob mob) mobs.add(mob);
        }
        for (Mob target : mobs) {
            if (!canStack(target)) continue;
            for (Mob other : level.getEntitiesOfClass(Mob.class, target.getBoundingBox().inflate(MOB_RADIUS))) {
                if (other == target || !canStack(other) || !sameKind(target, other)) continue;
                int sum = get(target) + get(other);
                if (sum > MAX_MOBS) continue;
                setMob(target, sum);
                other.discard();
            }
        }
    }
}
