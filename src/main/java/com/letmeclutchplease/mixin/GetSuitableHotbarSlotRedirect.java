package com.letmeclutchplease.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mixin(Inventory.class)
public abstract class GetSuitableHotbarSlotRedirect implements Container, Nameable {
	//private static final Logger LOGGER = LoggerFactory.getLogger("let-me-clutch-please");

	private static final TagKey<Item> skippedByPickBlockTag = TagKey.create(Registries.ITEM,Identifier.fromNamespaceAndPath("letmeclutchplease", "skipped_by_pick_block"));

	private static final boolean modEnabled = true; // todo later

	@WrapOperation(method = "pickSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getSuitableHotbarSlot()I"))
	private int redirectedGetHotbarSlot(Inventory instance, Operation<Integer> original) {
		if (modEnabled) {
			InventoryAccessorMixin accessorInstance = (InventoryAccessorMixin)(Object)instance;

			for (int slot = 0; slot < 9; slot++) {
				int index = (accessorInstance.getSelected() + slot) % 9;
				if (accessorInstance.getItems().get(index).isEmpty()) {
					return index;
				}
			}

			for (int slot = 0; slot < 9; slot++) {
				int index = (accessorInstance.getSelected() + slot) % 9;

				ItemStack currentItemStack = accessorInstance.getItems().get(index);
				Item currentItem = currentItemStack.getItem();

				ItemAccessorMixin accessorCurrentItem = (ItemAccessorMixin)(Object)currentItem;

				final boolean isTaggedSkip = (accessorCurrentItem.getBuiltInRegistryHolder().is(skippedByPickBlockTag));

				if (!accessorInstance.getItems().get(index).isEnchanted() && !isTaggedSkip) {
					return index;
				}
			}

			return accessorInstance.getSelected();
		} else {
			return original.call(instance);
		}
	}
}