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

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import me.fallenbreath.tweakermore.util.ModIds;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * mc >= 26.4: subproject 26.4                    <--------
 * mc <  26.4: subproject 1.15.2 (main project)
 */
@Restriction(conflict = @Condition(value = ModIds.caxton, versionPredicates = "<0.3.0-beta.2"))
@Mixin(EditBox.class)
public abstract class EditBoxMixin
{
	@ModifyExpressionValue(
			method = "canChangeValueTo",
			at = @At(
					value = "FIELD",
					target = "Lnet/minecraft/client/gui/components/EditBox;maxWidth:I"
			)
	)
	private int disableSignTextLengthLimit_allowWideSignText(int maxWidth)
	{
		return this.disableSignTextLengthLimit_isEnabledForSignLine() ? Integer.MAX_VALUE : maxWidth;
	}

	@ModifyReturnValue(method = "getInnerWidth", at = @At("RETURN"))
	private int disableSignTextLengthLimit_showFullSignText(int width)
	{
		return this.disableSignTextLengthLimit_isEnabledForSignLine() ? Integer.MAX_VALUE : width;
	}

	@Unique
	private boolean disableSignTextLengthLimit_isEnabledForSignLine()
	{
		return (Object)this instanceof AbstractSignEditScreen.SignLineEditBox && TweakerMoreConfigs.DISABLE_SIGN_TEXT_LENGTH_LIMIT.getBooleanValue();
	}
}
