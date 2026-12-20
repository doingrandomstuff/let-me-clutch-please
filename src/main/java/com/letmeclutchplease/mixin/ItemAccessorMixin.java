package com.letmeclutchplease.mixin;

import net.minecraft.core.Holder.Reference;
import net.minecraft.world.item.Item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Item.class)
public interface ItemAccessorMixin {
	@Accessor("builtInRegistryHolder")
	Reference<Item> getBuiltInRegistryHolder();

	//@Accessor("builtInRegistryHolder")
	//void setBuiltInRegistryHolder(Reference<Item> value);
}