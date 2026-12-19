package com.letmeclutchplease.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mixin(Inventory.class)
public abstract class GetSuitableHotbarSlotRedirect implements Container, Nameable {
	public final Logger LOGGER = LoggerFactory.getLogger("let-me-clutch-please");

	@WrapOperation(method = "pickSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getSuitableHotbarSlot()I"))
	private int redirectedGetHotbarSlot(Inventory instance, Operation<Integer> original) {
		InventoryAccessorMixin castedInstance = ((InventoryAccessorMixin)(Object)instance);

		for (int slot = 0; slot < 9; slot++) {
			int index = (castedInstance.getSelected() + slot) % 9;
			if (castedInstance.getItems().get(index).isEmpty()) {
				return index;
			}
		}

		for (int slot = 0; slot < 9; slot++) {
			int index = (castedInstance.getSelected() + slot) % 9;

			final boolean isWaterBucket = (castedInstance.getItems().get(index).getItem().toString().equals("minecraft:water_bucket"));

			if (!castedInstance.getItems().get(index).isEnchanted() && !isWaterBucket) {
				LOGGER.info(castedInstance.getItems().get(index).getItem().toString() + " " + Integer.toString(castedInstance.getItems().get(index).getItem().toString().length()));
				return index;
			}
		}

		return castedInstance.getSelected();
	}
}