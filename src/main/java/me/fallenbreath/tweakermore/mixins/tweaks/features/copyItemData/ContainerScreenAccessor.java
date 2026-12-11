/*
 * This file is part of the TweakerMore project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2023  Fallen_Breath and contributors
 *
 * TweakerMore is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * TweakerMore is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with TweakerMore.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.fallenbreath.tweakermore.mixins.tweaks.features.copyItemData;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;

//#if MC >= 26.4
//$$ import net.minecraft.client.gui.components.inventory.SlotWidget;
//$$ import org.spongepowered.asm.mixin.gen.Invoker;
//#else
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.gen.Accessor;
//#endif

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor
{
	//#if MC >= 26.4
	//$$ @Invoker("getHoveredSlot")
	//$$ SlotWidget invokeGetHoveredSlot();
	//#else
	@Accessor("hoveredSlot")
	Slot getFocusedSlot();
	//#endif
}
