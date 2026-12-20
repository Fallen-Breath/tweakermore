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

package me.fallenbreath.tweakermore.impl.mc_tweaks.rightAlignedTooltipHints.provider;

import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import me.fallenbreath.tweakermore.util.Messenger;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Consumer;

//#if MC >= 12006
//$$ import net.minecraft.core.component.DataComponents;
//$$ import net.minecraft.world.item.component.CustomData;
//#endif

/**
 * mc >= 1.19: subproject 1.19.4                 <--------
 * mc <  1.19: subproject 1.15.2 (main project)
 */
public class TadpoleBucketTooltipHintProvider implements TooltipHintProvider
{
	@Override
	public void appendHints(ItemStack bucket, Consumer<Component> consumer)
	{
		if (!bucket.is(Items.TADPOLE_BUCKET) || !TweakerMoreConfigs.TADPOLE_BUCKET_GROWTH_LEFT_TIME.getBooleanValue())
		{
			return;
		}

		int ticks = getTadpoleLeftTicks(bucket);
		String time = formatTicksToMinuteSecond(ticks);
		consumer.accept(Messenger.s(time, ChatFormatting.GRAY));
	}

	private static int getTadpoleLeftTicks(ItemStack bucket)
	{
		CompoundTag tag =
				//#if MC < 12006
				bucket.getOrCreateTag();
		//#else
		//$$ bucket.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag();
		//#endif
		int age = tag.getInt("Age")
				//#if MC >= 12105
				//$$ .orElse(0)
				//#endif
				;
		return Math.max(Tadpole.ticksToBeFrog - age, 0);
	}

	private static String formatTicksToMinuteSecond(int ticks)
	{
		int totalSeconds = Mth.ceil((double)ticks / 20);
		int minutes = totalSeconds / 60;
		int seconds = totalSeconds % 60;
		return String.format("%d:%02d", minutes, seconds);
	}
}
