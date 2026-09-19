package com.tiviacz.travelersbackpack.mixin;

import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
import com.tiviacz.travelersbackpack.config.TravelersBackpackConfig;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.upgrades.pickup.AutoPickupUpgrade;
import com.tiviacz.travelersbackpack.util.InventoryHelper;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Shadow
    public abstract ItemStack getItem();

    @Shadow
    public int pickupDelay;

    @Shadow
    public abstract void setItem(ItemStack stack);

    @Inject(method = "playerTouch", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getCount()I"), cancellable = true)
    private void playerTouch(Player player, CallbackInfo ci) {
        if(this.getItem().isEmpty() || this.pickupDelay > 0) {
            return;
        }

        Level level = player.level();

        if(AttachmentUtils.isWearingBackpack(player)) {
            BackpackWrapper wrapper = AttachmentUtils.getBackpackWrapper(player);
            boolean inventoryFirst = TravelersBackpackConfig.COMMON.pickupToBackpackWhenInventoryFull.get();
            boolean inventoryFull = false;

            if(inventoryFirst) {
                Inventory inventory = player.getInventory();
                inventoryFull = inventory.getSlotWithRemainingSpace(getItem()) == -1 && inventory.getFreeSlot() == -1;
                if(!inventoryFull) {
                    return; //Room in the inventory - vanilla pickup
                }
            }

            wrapper.getUpgradeManager().getUpgrade(AutoPickupUpgrade.class).ifPresent(pickupUpgrade -> {
                if(pickupUpgrade.canPickup(getItem()) && pickupUpgrade.tryPickup((ItemEntity)(Object)this, level, player.blockPosition())) {
                    ci.cancel();
                }
            });

            //Inventory is full for this stack - overflow goes to the backpack (partial pickups are finished by vanilla first)
            if(inventoryFull && !ci.isCancelled() && !level.isClientSide()) {
                ItemStack stack = getItem();
                int originalCount = stack.getCount();
                stack = InventoryHelper.insertItemStacked(wrapper.getStorageForInputOutput(), stack, false);
                if(originalCount != stack.getCount()) {
                    level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 1.4F + 2.0F);
                    setItem(stack);
                    ci.cancel();
                }
            }
        }
    }
}