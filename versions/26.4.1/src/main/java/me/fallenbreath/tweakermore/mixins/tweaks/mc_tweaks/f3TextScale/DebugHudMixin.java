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

package me.fallenbreath.tweakermore.mixins.tweaks.mc_tweaks.f3TextScale;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import me.fallenbreath.tweakermore.util.render.RenderUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * mc >= 26.4: subproject 26.4                    <--------
 * mc <  26.4: subproject 1.15.2 (main project)
 */
@Mixin(DebugColumn.class)
public abstract class DebugHudMixin
{
	@Inject(method = "add", at = @At("HEAD"))
	private void f3TextScale_scaleGroup(
			CallbackInfo ci,
			@Local(argsOnly = true) GuiGraphicsExtractor graphics,
			@Local(argsOnly = true) LocalIntRef scaledScreenWidth,
			@Share("scaler") LocalRef<RenderUtils.Scaler> scaler
	)
	{
		if (TweakerMoreConfigs.F3_TEXT_SCALE.isModified())
		{
			double factor = TweakerMoreConfigs.F3_TEXT_SCALE.getDoubleValue();
			scaler.set(RenderUtils.createScaler(0, 0, factor));
			scaler.get().apply(graphics.pose());
			scaledScreenWidth.set((int)(scaledScreenWidth.get() / factor));
		}
	}

	@Inject(method = "add", at = @At("TAIL"))
	private void f3TextScale_restoreScale(CallbackInfo ci, @Share("scaler") LocalRef<RenderUtils.Scaler> scaler)
	{
		if (scaler.get() != null)
		{
			scaler.get().restore();
		}
	}

	@ModifyVariable(method = "isFull", at = @At("HEAD"), argsOnly = true)
	private int f3TextScale_scaleAvailableHeight(int maxHeight)
	{
		return (int)(maxHeight / TweakerMoreConfigs.F3_TEXT_SCALE.getDoubleValue());
	}
}
