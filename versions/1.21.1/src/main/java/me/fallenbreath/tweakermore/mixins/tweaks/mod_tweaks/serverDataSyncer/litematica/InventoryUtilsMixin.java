/*
 * This file is part of the TweakerMore project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2024  Fallen_Breath and contributors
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

package me.fallenbreath.tweakermore.mixins.tweaks.mod_tweaks.serverDataSyncer.litematica;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import fi.dy.masa.litematica.util.InventoryUtils;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import me.fallenbreath.tweakermore.impl.mod_tweaks.serverDataSyncer.ServerDataSyncer;
import me.fallenbreath.tweakermore.util.ModIds;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//#if MC >= 26.4
//$$ import net.minecraft.core.HolderGetter;
//#else
import net.minecraft.core.HolderLookup;
//#endif

@Restriction(require = @Condition(ModIds.litematica))
@Mixin(InventoryUtils.class)
public abstract class InventoryUtilsMixin
{
	@ModifyReceiver(
			method = "getTargetInventoryFromBlock",
			at = @At(
					value = "INVOKE",
					//#if MC >= 26.4
					//$$ target = "Lnet/minecraft/world/level/block/entity/BlockEntity;saveWithFullMetadata(Lnet/minecraft/core/HolderGetter$Provider;)Lnet/minecraft/nbt/CompoundTag;"
					//#else
					target = "Lnet/minecraft/world/level/block/entity/BlockEntity;saveWithFullMetadata(Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/nbt/CompoundTag;"
					//#endif
			)
	)
	private static BlockEntity serverDataSyncer4InventoryOverlay_blockEntity(
			BlockEntity blockEntity,
			//#if MC >= 26.4
			//$$ HolderGetter.Provider wrapperLookup
			//#else
			HolderLookup.Provider wrapperLookup
			//#endif
	)
	{
		if (TweakerMoreConfigs.SERVER_DATA_SYNCER.getBooleanValue())
		{
			if (blockEntity != null)
			{
				ServerDataSyncer.getInstance().syncBlockEntityToWorld(blockEntity);
			}
		}
		return blockEntity;
	}
}
