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

package me.fallenbreath.tweakermore.mixins.tweaks.mc_tweaks.disableSignTextLengthLimit;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import me.fallenbreath.tweakermore.util.ColorUtils;
import me.fallenbreath.tweakermore.util.ModIds;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 *           mc >= 26.4  : subproject 26.4
 * 1.20.1 <= mc <  26.4  : subproject 1.20.1                 <--------
 * 1.14.4 <  mc <  1.20.1: subproject 1.15.2 (main project)
 *           mc <= 1.14.4: subproject 1.14.4
 */
@Restriction(conflict = @Condition(value = ModIds.caxton, versionPredicates = "<0.3.0-beta.2"))
@Mixin(AbstractSignEditScreen.class)
public abstract class SignEditScreenMixin extends Screen
{
	@Shadow @Final private SignBlockEntity sign;

	@Shadow @Final private String[] messages;

	//#if MC >= 26.3
	//$$ @Shadow @Final private SignText.Mutable text;
	//#else
	@Shadow private SignText text;
	//#endif

	@Unique private boolean filtered$TKM;

	protected SignEditScreenMixin(Component title)
	{
		super(title);
	}

	@Inject(
			//#if MC >= 26.3
			//$$ method = "<init>(Lnet/minecraft/world/level/block/entity/SignBlockEntity;Lnet/minecraft/world/level/block/entity/SignTextSlot;ZLnet/minecraft/network/chat/Component;)V",
			//#else
			method = "<init>(Lnet/minecraft/world/level/block/entity/SignBlockEntity;ZZLnet/minecraft/network/chat/Component;)V",
			//#endif
			at = @At("TAIL")
	)
	private void recordFilteredParam(
			CallbackInfo ci,
			//#if MC >= 26.3
			//$$ @Local(ordinal = 0, argsOnly = true) boolean filtered
			//#else
			@Local(ordinal = 1, argsOnly = true) boolean filtered
			//#endif
	)
	{
		this.filtered$TKM = filtered;
	}

	@ModifyExpressionValue(
			//#if MC >= 26.3
			//$$ method = "lambda$new$1",  // lambda method in init
			//#elseif MC >= 26.1
			//$$ method = "lambda$init$2",  // lambda method in init
			//#else
			method = "method_45658",  // lambda method in init
			//#endif
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/block/entity/SignBlockEntity;getMaxTextLineWidth()I",
					remap = true
			),
			remap = false
	)
	private int disableSignTextLengthLimitInSignEditor(int maxLength)
	{
		if (TweakerMoreConfigs.DISABLE_SIGN_TEXT_LENGTH_LIMIT.getBooleanValue())
		{
			maxLength = Integer.MAX_VALUE;
		}
		return maxLength;
	}

	@Inject(
			//#if MC >= 26.1
			//$$ method = "extractSignText",
			//#else
			method = "renderSignText",
			//#endif
			at = @At(
					value = "INVOKE",
					//#if MC >= 12106
					//$$ target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V",
					//#else
					target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I",
					//#endif
					ordinal = 0
			)
	)
	private void drawLineOverflowHint(
			CallbackInfo ci,
			@Local(argsOnly = true) GuiGraphics context,
			//#if MC >= 26.3
			//$$ @Local(ordinal = 4) int lineIdx,
			//$$ @Local(ordinal = 5) int xStart
			//#else
			@Local(ordinal = 5) int lineIdx,
			@Local(ordinal = 6) int xStart
			//#endif
	)
	{
		if (TweakerMoreConfigs.DISABLE_SIGN_TEXT_LENGTH_LIMIT.getBooleanValue())
		{
			int textArrayLen = this.messages.length;
			Minecraft mc = this.minecraft;
			if (mc != null && 0 <= lineIdx && lineIdx < textArrayLen)
			{
				//#if MC >= 26.3
				//$$ Component text = this.text.asImmutable().getMessages(this.filtered$TKM).get(lineIdx);
				//#else
				Component text = this.text.getMessage(lineIdx, this.filtered$TKM);
				//#endif

				int maxWidth = this.sign.getMaxTextLineWidth();
				List<?> wrapped = mc.font.split(text, maxWidth);
				boolean overflowed = wrapped.size() > 1;

				if (overflowed)
				{
					int lineHeight = this.sign.getTextLineHeight();
					int x = xStart - 10;
					int y = lineIdx * lineHeight - (4 * lineHeight / 2);
					context.drawString(this.font, "!", x, y, ColorUtils.getRedColor(), false);
				}
			}
		}
	}
}
