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

package me.fallenbreath.tweakermore.mixins.tweaks.mc_tweaks.signMultilinePasteSupport;

import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

/**
 * mc >= 26.4: subproject 26.4                       <--------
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

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void signMultilinePasteSupport(KeyEvent event, CallbackInfoReturnable<Boolean> cir)
	{
		if (!TweakerMoreConfigs.SIGN_MULTILINE_PASTE_SUPPORT.getBooleanValue() || !event.isPaste())
		{
			return;
		}

		int row = Arrays.asList(this.signLines).indexOf(this.getFocused());
		if (row < 0 || !this.signLines[row].capturesInput())
		{
			return;
		}

		String clipboard = this.minecraft.keyboardHandler.getClipboard();
		if (clipboard.indexOf('\n') < 0)
		{
			return;
		}

		String[] lines = clipboard.replace("\r", "").split("\n");
		for (int i = 0; i < lines.length; i++)
		{
			if (row == this.signLines.length - 1)
			{
				this.signLines[row].insertText(String.join("", Arrays.asList(lines).subList(i, lines.length)));
				break;
			}

			this.signLines[row].insertText(lines[i]);
			row++;
			this.setFocused(this.signLines[row]);
			this.signLines[row].moveCursorToEnd(false);
		}
		cir.setReturnValue(true);
	}
}
