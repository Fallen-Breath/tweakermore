/*
 * This file is part of the TweakerMore project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  Fallen_Breath and contributors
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

package me.fallenbreath.tweakermore.mixins.tweaks.mc_tweaks.itemTooltipHideUntilMouseMove;

import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import me.fallenbreath.tweakermore.impl.mc_tweaks.itemTooltipHideUntilMouseMove.ContainerScreenWithToolTipHideHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * mc >= 26.4: subproject 26.4                    <--------
 * mc <  26.4: subproject 1.15.2 (main project)
 */
@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin
{
	@Inject(method = "extractTooltipForNextRenderPass", at = @At("HEAD"), cancellable = true)
	private void itemTooltipHideUntilMouseMove_hideHoveredItem(GuiGraphicsExtractor graphics, CallbackInfo ci)
	{
		SlotWidget self = (SlotWidget)(Object)this;
		if (
				TweakerMoreConfigs.ITEM_TOOLTIP_HIDE_UNTIL_MOUSE_MOVE.getBooleanValue() && 
				self.isHovered() && self.slot().hasItem() &&
				Minecraft.getInstance().gui.screen() instanceof ContainerScreenWithToolTipHideHelper screen
		)
		{
			var helper = screen.getToolTipHideHelper$TKM();
			if (helper != null && helper.shouldHide(graphics.mouseX(), graphics.mouseY()))
			{
				ci.cancel();
			}
		}
	}
}
