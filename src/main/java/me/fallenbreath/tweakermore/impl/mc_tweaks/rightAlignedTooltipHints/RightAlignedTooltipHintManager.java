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

package me.fallenbreath.tweakermore.impl.mc_tweaks.rightAlignedTooltipHints;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import me.fallenbreath.tweakermore.impl.mc_tweaks.rightAlignedTooltipHints.provider.ContainerTooltipHintProvider;
import me.fallenbreath.tweakermore.impl.mc_tweaks.rightAlignedTooltipHints.provider.TooltipHintProvider;
import me.fallenbreath.tweakermore.util.GameUtils;
import me.fallenbreath.tweakermore.util.Messenger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

//#if MC >= 11900
//$$ import me.fallenbreath.tweakermore.impl.mc_tweaks.rightAlignedTooltipHints.provider.TadpoleBucketTooltipHintProvider;
//#endif

public class RightAlignedTooltipHintManager
{
	private static final List<TooltipHintProvider> PROVIDERS = ImmutableList.of(
			new ContainerTooltipHintProvider()
			//#if MC >= 11900
			//$$ , new TadpoleBucketTooltipHintProvider()
			//#endif
	);

	public static void apply(ItemStack stack, List<Component> tooltip)
	{
		// Other mods may request tooltips off the render thread. See https://github.com/Fallen-Breath/tweakermore/issues/138
		if (!GameUtils.isOnRenderThread() || tooltip.isEmpty())
		{
			return;
		}

		List<Component> hints = Lists.newArrayList();
		Consumer<Component> consumer = hints::add;
		for (TooltipHintProvider provider : PROVIDERS)
		{
			provider.appendHints(stack, consumer);
		}
		if (!hints.isEmpty())
		{
			appendRightAlignedLines(tooltip, hints);
		}
	}

	private static void appendRightAlignedLines(List<Component> tooltip, List<Component> hints)
	{
		Font textRenderer = Minecraft.getInstance().font;
		ToIntFunction<Component> textLenCalc = text ->
				//#if MC >= 11600
				//$$ textRenderer.width(text);
				//#else
				textRenderer.width(text.getColoredString());
				//#endif

		// A later hint may widen the tooltip, so measure all lines before padding them.
		int maxWidth = tooltip.stream().mapToInt(textLenCalc).max().orElse(0);
		for (int i = 0; i < hints.size(); i++)
		{
			if (i == tooltip.size())
			{
				tooltip.add(Messenger.s(""));
			}
			Component line = Messenger.c(tooltip.get(i), " ", hints.get(i));
			tooltip.set(i, line);
			maxWidth = Math.max(maxWidth, textLenCalc.applyAsInt(line));
		}

		for (int i = 0; i < hints.size(); i++)
		{
			Component line = tooltip.get(i);
			List<Component> siblings = line.getSiblings();
			String spacing = " ";
			while (true)
			{
				spacing += " ";
				Component prevSpacing = siblings.get(1);
				siblings.set(1, Messenger.s(spacing));
				if (textLenCalc.applyAsInt(line) > maxWidth)
				{
					siblings.set(1, prevSpacing);  // rollback
					break;
				}
			}
		}
	}
}
