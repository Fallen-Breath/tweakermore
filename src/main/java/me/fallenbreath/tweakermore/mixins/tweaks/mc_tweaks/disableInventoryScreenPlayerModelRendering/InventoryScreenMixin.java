/*
 * This file is part of the TweakerMore project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2025  Fallen_Breath and contributors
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

package me.fallenbreath.tweakermore.mixins.tweaks.mc_tweaks.disableInventoryScreenPlayerModelRendering;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//#if MC >= 26.4
//$$ import net.minecraft.world.entity.Entity;
//#else
import net.minecraft.world.entity.LivingEntity;
//#endif

//#if MC >= 1.21.11
//$$ import net.minecraft.client.gui.screens.inventory.AbstractMountInventoryScreen;
//#else
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
//#endif

//#if MC >= 12000
//$$ import net.minecraft.client.gui.GuiGraphics;
//#elseif MC >= 11904
//$$ import com.mojang.blaze3d.vertex.PoseStack;
//#endif

@Mixin(value = {
		InventoryScreen.class,
		CreativeModeInventoryScreen.class,
		//#if MC >= 1.21.11
		//$$ AbstractMountInventoryScreen.class,
		//#else
		HorseInventoryScreen.class,
		//#endif
})
public abstract class InventoryScreenMixin
{
	@WrapWithCondition(
			//#if MC >= 26.1
			//$$ method = "extractBackground",
			//#else
			method = "renderBg",
			//#endif
			at = @At(
					value = "INVOKE",
					//#if MC >= 26.4
					//$$ target = "Lnet/minecraft/client/gui/screens/social/EntityPortraitWidget;extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIFFLnet/minecraft/world/entity/Entity;)V"
					//#elseif MC >= 26.1
					//$$ target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIIFFFLnet/minecraft/world/entity/LivingEntity;)V"
					//#elseif MC >= 12002
					//$$ target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;renderEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphics;IIIIIFFFLnet/minecraft/world/entity/LivingEntity;)V"
					//#elseif MC >= 12000
					//$$ target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;renderEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphics;IIIFFLnet/minecraft/world/entity/LivingEntity;)V"
					//#elseif MC >= 11904
					//$$ target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;renderEntityInInventoryFollowsMouse(Lcom/mojang/blaze3d/vertex/PoseStack;IIIFFLnet/minecraft/world/entity/LivingEntity;)V"
					//#else
					target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;renderEntityInInventory(IIIFFLnet/minecraft/world/entity/LivingEntity;)V"
					//#endif
			)
	)
	private static boolean disableInventoryScreenPlayerModelRendering_cancel(
			//#if MC >= 12000
			//$$ GuiGraphics context,
			//#elseif MC >= 11904
			//$$ PoseStack matrixStack,
			//#endif

			//#if MC >= 26.4
			//$$ int x1, int y1, int x2, int y2, float size, float offsetY, Entity entity
			//#elseif MC >= 12002
			//$$ int x1, int y1, int x2, int y2, int size, float f, float mouseX, float mouseY, LivingEntity entity
			//#else
			int x, int y, int size, float mouseX, float mouseY, LivingEntity entity
			//#endif
	)
	{
		return !TweakerMoreConfigs.DISABLE_INVENTORY_SCREEN_PLAYER_MODEL_RENDERING.getBooleanValue();
	}
}
