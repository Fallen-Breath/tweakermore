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

package me.fallenbreath.tweakermore.mixins.tweaks.mc_tweaks.itemTooltipHideUntilMouseMove;

import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import me.fallenbreath.tweakermore.impl.mc_tweaks.itemTooltipHideUntilMouseMove.ContainerScreenWithToolTipHideHelper;
import me.fallenbreath.tweakermore.impl.mc_tweaks.itemTooltipHideUntilMouseMove.ItemTooltipHideUntilMouseMoveHelper;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//#if MC >= 26.4
//$$ import net.minecraft.client.gui.GuiGraphicsExtractor;
//#elseif MC >= 11600
//$$ import org.spongepowered.asm.mixin.injection.Coerce;
//#endif

@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenMixin implements ContainerScreenWithToolTipHideHelper
{
	@Unique
	private ItemTooltipHideUntilMouseMoveHelper tooltipHideHelper$TKM = null;

	@Override
	public ItemTooltipHideUntilMouseMoveHelper getToolTipHideHelper$TKM()
	{
		return this.tooltipHideHelper$TKM;
	}

	@Inject(
			//#if MC >= 26.4
			//$$ method = "extractContents",
			//#elseif MC >= 26.1
			//$$ method = "extractTooltip",
			//#else
			method = "renderTooltip",
			//#endif
			//#if MC < 26.4
			cancellable = true,
			//#endif
			at = @At("HEAD")
	)
	private void itemTooltipHideUntilMouseMove_impl(
			//#if MC >= 26.4
			//$$ GuiGraphicsExtractor graphics,
			//#elseif MC >= 11600
			//$$ @Coerce Object whatever, int mouseX, int mouseY,
			//#else
			int mouseX, int mouseY,
			//#endif
			CallbackInfo ci
	)
	{
		if (TweakerMoreConfigs.ITEM_TOOLTIP_HIDE_UNTIL_MOUSE_MOVE.getBooleanValue())
		{
			//#if MC >= 26.4
			//$$ int mouseX = graphics.mouseX();
			//$$ int mouseY = graphics.mouseY();
			//#endif
			if (this.tooltipHideHelper$TKM == null)
			{
				this.tooltipHideHelper$TKM = new ItemTooltipHideUntilMouseMoveHelper(mouseX, mouseY);
			}
			if (this.tooltipHideHelper$TKM.mouseHasMoved)
			{
				return;
			}

			if (!this.tooltipHideHelper$TKM.mouseHasNotMoved(mouseX, mouseY))
			{
				this.tooltipHideHelper$TKM.mouseHasMoved = true;
			}
			//#if MC < 26.4
			else
			{
				ci.cancel();
			}
			//#endif
		}
	}
}
