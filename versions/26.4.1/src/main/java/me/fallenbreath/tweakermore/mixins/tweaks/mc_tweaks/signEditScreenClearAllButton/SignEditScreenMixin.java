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

package me.fallenbreath.tweakermore.mixins.tweaks.mc_tweaks.signEditScreenClearAllButton;

import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import me.fallenbreath.tweakermore.util.Messenger;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * mc >= 26.4: subproject 26.4                    <--------
 * mc <  26.4: subproject 1.15.2 (main project)
 */
@Mixin(AbstractSignEditScreen.class)
public abstract class SignEditScreenMixin extends Screen
{
	@Shadow @Final private AbstractSignEditScreen.SignLineEditBox[] signLines;

	protected SignEditScreenMixin(Component title)
	{
		super(title);
	}

	@ModifyArg(
			method = "init",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToFooter(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"
			)
	)
	private LayoutElement signEditScreenClearAllButton_addClearAllButton(LayoutElement doneButton)
	{
		if (!TweakerMoreConfigs.SIGN_EDIT_SCREEN_CLEAR_ALL_BUTTON.getBooleanValue())
		{
			return doneButton;
		}

		ClearAllButton clearButton = new ClearAllButton(button -> {
			for (EditBox line : this.signLines)
			{
				line.setValue("");
			}
			this.setFocused(this.signLines[0]);
		});

		int spacing = 5;
		LinearLayout row = LinearLayout.horizontal().spacing(spacing);
		row.addChild(doneButton, settings -> settings.paddingLeft(clearButton.getWidth() + spacing));
		row.addChild(clearButton);

		return row;
	}

	private static class ClearAllButton extends Button.Plain
	{
		public ClearAllButton(OnPress onPress)
		{
			super(0, 0, 20, 20, Messenger.tr("tweakermore.gui.sign_edit_screen.clear_all"), onPress, DEFAULT_NARRATION);
			this.setTooltip(Tooltip.create(Messenger.tr("tweakermore.gui.sign_edit_screen.clear_all_hover")));
		}

		@Override
		public boolean shouldTakeFocusAfterInteraction()
		{
			return false;
		}
	}
}
