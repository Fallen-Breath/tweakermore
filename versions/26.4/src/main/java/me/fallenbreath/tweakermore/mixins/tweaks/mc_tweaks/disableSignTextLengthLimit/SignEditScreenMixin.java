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

package me.fallenbreath.tweakermore.mixins.tweaks.mc_tweaks.disableSignTextLengthLimit;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import me.fallenbreath.tweakermore.util.ColorUtils;
import me.fallenbreath.tweakermore.util.ModIds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 *           mc >= 26.4  : subproject 26.4                   <--------
 * 1.20.1 <= mc <  26.4  : subproject 1.20.1
 * 1.14.4 <  mc <  1.20.1: subproject 1.15.2 (main project)
 *           mc <= 1.14.4: subproject 1.14.4
 */
@Restriction(conflict = @Condition(value = ModIds.caxton, versionPredicates = "<0.3.0-beta.2"))
@Mixin(AbstractSignEditScreen.class)
public abstract class SignEditScreenMixin extends Screen
{
	@Shadow @Final protected SignBlockEntity sign;
	@Shadow @Final private AbstractSignEditScreen.SignLineEditBox[] signLines;
	@Shadow protected abstract int getLineWidth(String value);

	protected SignEditScreenMixin(Component title)
	{
		super(title);
	}

	@Inject(method = "setMessage", at = @At("TAIL"))
	private void disableSignTextLengthLimit_resizeEditedLine(int line, String message, CallbackInfo ci)
	{
		if (TweakerMoreConfigs.DISABLE_SIGN_TEXT_LENGTH_LIMIT.getBooleanValue())
		{
			EditBox box = this.signLines[line];
			if (box.getWidth() != this.getLineWidth(box.getValue()))
			{
				this.repositionElements();
			}
		}
	}

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void disableSignTextLengthLimit_drawOverflowHints(GuiGraphicsExtractor graphics, CallbackInfo ci)
	{
		if (TweakerMoreConfigs.DISABLE_SIGN_TEXT_LENGTH_LIMIT.getBooleanValue())
		{
			for (EditBox line : this.signLines)
			{
				int textWidth = this.font.width(line.getValue());
				if (textWidth > this.sign.getMaxTextLineWidth())
				{
					int textX = line.getX() + (line.getWidth() - textWidth) / 2;
					graphics.text(this.font, "!", textX - 10, line.getY(), ARGB.opaque(ColorUtils.getRedColor()), false);
				}
			}
		}
	}
}
