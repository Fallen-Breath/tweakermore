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

package me.fallenbreath.tweakermore.impl.features.schematicProPlace;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.util.InventoryUtils;
import fi.dy.masa.litematica.util.ItemUtils;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import fi.dy.masa.malilib.util.LayerRange;
import me.fallenbreath.tweakermore.util.FabricUtils;
import me.fallenbreath.tweakermore.util.ModIds;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

//#if MC >= 26.4
//$$ import static fi.dy.masa.malilib.util.input.InputUtils.isCtrlDown;
//#else
import static fi.dy.masa.malilib.gui.GuiBase.isCtrlDown;
//#endif

//#if MC >= 11600
//$$ import fi.dy.masa.litematica.config.Configs;
//$$ import net.minecraft.world.inventory.Slot;
//#endif

public class SchematicBlockPicker
{
	private static final boolean TWEAKEROO_LOADED = FabricUtils.isModLoaded(ModIds.tweakeroo);

	/**
	 * Stolen from {@link fi.dy.masa.litematica.util.WorldUtils#doSchematicWorldPickBlock}
	 */
	public static void doSchematicWorldPickBlock(Minecraft mc, BlockPos pos, InteractionHand hand)
	{
		// do nothing if schematic rendering is not enabled
		if (!LitematicaConfigAccess.ENABLE_RENDERING().getBooleanValue() || !LitematicaConfigAccess.ENABLE_SCHEMATIC_RENDERING().getBooleanValue())
		{
			return;
		}

		Level schematicWorld = SchematicWorldHandler.getSchematicWorld();
		Level clientWorld = mc.level;
		if (schematicWorld != null && mc.player != null && clientWorld != null && mc.gameMode != null)
		{
			LayerRange layerRange = DataManager.getRenderLayerRange();
			if (!layerRange.isPositionWithinRange(pos))
			{
				return;
			}
			BlockState state = schematicWorld.getBlockState(pos);
			ItemStack stack = ProPlaceUtils.getItemForState(state, schematicWorld, pos);

			if (!stack.isEmpty())
			{
				boolean alreadyHolding = !isCtrlDown() && fi.dy.masa.malilib.util.InventoryUtils.areStacksEqual(stack, mc.player.getMainHandItem());
				if (!alreadyHolding)
				{
					pickSchematicBlock(mc, pos, schematicWorld, stack);
				}

				// so hand restore works fine
				fixTweakerooHandRestoreState(hand);
			}
		}
	}

	private static void pickSchematicBlock(Minecraft mc, BlockPos pos, Level schematicWorld, ItemStack stack)
	{
		if (mc.player == null || mc.gameMode == null || mc.level == null)
		{
			return;
		}

		//#if MC >= 11700
		//$$ InventoryUtils.schematicWorldPickBlock(stack, pos, schematicWorld, mc);
		//#else
		Inventory inv = mc.player.inventory;
		stack = stack.copy();
		if (mc.player.abilities.instabuild)
		{
			BlockEntity te = schematicWorld.getBlockEntity(pos);
			if (isCtrlDown() && te != null && mc.level.isEmptyBlock(pos))
			{
				ItemUtils.storeTEInStack(stack, te);
			}

			InventoryUtils.setPickedItemToHand(stack, mc);
			mc.gameMode.handleCreativeModeItemAdd(mc.player.getItemInHand(InteractionHand.MAIN_HAND), 36 + inv.selected);
		}
		else
		{
			int slot = inv.findSlotMatchingItem(stack);
			boolean shouldPick = inv.selected != slot;
			if (shouldPick && slot != -1)
			{
				InventoryUtils.setPickedItemToHand(stack, mc);
			}
			//#if MC >= 11600
			//$$ else if (slot == -1 && Configs.Generic.PICK_BLOCK_SHULKERS.getBooleanValue())
			//$$ {
			//$$ 	slot = InventoryUtils.findSlotWithBoxWithItem(mc.player.inventoryMenu, stack, false);
			//$$ 	if (slot != -1)
			//$$ 	{
			//$$ 		ItemStack boxStack = ((Slot) mc.player.inventoryMenu.slots.get(slot)).getItem();
			//$$ 		InventoryUtils.setPickedItemToHand(boxStack, mc);
			//$$ 	}
			//$$ }
			//#endif
		}
		//#endif
	}

	private static void fixTweakerooHandRestoreState(InteractionHand hand)
	{
		if (TWEAKEROO_LOADED)
		{
			fi.dy.masa.tweakeroo.tweaks.PlacementTweaks.cacheStackInHand(hand);
		}
	}
}
