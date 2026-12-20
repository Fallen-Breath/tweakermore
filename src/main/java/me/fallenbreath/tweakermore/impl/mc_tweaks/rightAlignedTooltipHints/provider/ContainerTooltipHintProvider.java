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

package me.fallenbreath.tweakermore.impl.mc_tweaks.rightAlignedTooltipHints.provider;

import com.google.common.collect.ImmutableList;
import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import me.fallenbreath.tweakermore.util.InventoryUtils;
import me.fallenbreath.tweakermore.util.Messenger;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class ContainerTooltipHintProvider implements TooltipHintProvider
{
	private static final List<ContainerHint> HINTS = ImmutableList.of(
			new FillLevelHint(),
			new SignalStrengthHint()
	);

	@Override
	public void appendHints(ItemStack itemStack, Consumer<Component> consumer)
	{
		List<ContainerHint> hints = HINTS.stream().filter(ContainerHint::isEnabled).collect(Collectors.toList());
		if (hints.isEmpty())
		{
			return;
		}

		int slotAmount = InventoryUtils.getInventorySlotAmount(itemStack);
		if (slotAmount == -1)
		{
			return;
		}

		NonNullList<ItemStack> stackList = fi.dy.masa.malilib.util.InventoryUtils.getStoredItems(itemStack, slotAmount);
		if (stackList.isEmpty())
		{
			return;
		}

		hints.stream().
				map(hint -> hint.build(stackList, slotAmount)).
				filter(Objects::nonNull).
				forEach(consumer);
	}

	private interface ContainerHint
	{
		boolean isEnabled();

		@Nullable
		Component build(NonNullList<ItemStack> items, int slotAmount);
	}

	private static class FillLevelHint implements ContainerHint
	{
		@Override
		public boolean isEnabled()
		{
			return TweakerMoreConfigs.SHULKER_BOX_TOOLTIP_FILL_LEVEL_HINT.getBooleanValue();
		}

		@Override
		public Component build(NonNullList<ItemStack> items, int slotAmount)
		{
			double sum = 0;
			for (ItemStack stack : items)
			{
				sum += 1.0D * stack.getCount() / stack.getMaxStackSize();
			}

			double ratio = sum / slotAmount;
			ChatFormatting color = ratio >= 1.0D ? ChatFormatting.DARK_GREEN : ChatFormatting.GRAY;
			return Messenger.s(String.format("%.2f%%", 100 * ratio), color);
		}
	}

	private static class SignalStrengthHint implements ContainerHint
	{
		@Override
		public boolean isEnabled()
		{
			return TweakerMoreConfigs.SHULKER_BOX_TOOLTIP_SIGNAL_STRENGTH_HINT.getBooleanValue();
		}

		@Override
		@Nullable
		public Component build(NonNullList<ItemStack> items, int slotAmount)
		{
			SimpleContainer container = new SimpleContainer(items.toArray(new ItemStack[slotAmount]));
			int signalStrength = AbstractContainerMenu.getRedstoneSignalFromContainer(container);
			if (signalStrength == 0)
			{
				return null;
			}
			return Messenger.s("ss " + signalStrength, ChatFormatting.GRAY);
		}
	}
}
