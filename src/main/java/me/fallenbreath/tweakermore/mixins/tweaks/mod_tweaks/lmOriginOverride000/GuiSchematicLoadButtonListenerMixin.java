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

package me.fallenbreath.tweakermore.mixins.tweaks.mod_tweaks.lmOriginOverride000;

import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.tweakermore.impl.mod_tweaks.lmOriginOverride000.LitematicaOriginOverrideGlobals;
import me.fallenbreath.tweakermore.util.ModIds;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Restriction(require = @Condition(
		value = ModIds.litematica,
		// Litematica versions where SchematicPlacement#createFor is still called directly in the button callback.
		// Since Litematica 0.26.18 / 0.27.16 / 0.28.10 / 0.29.3 / 0.30.3, creation moved to schematicLoadPostAction,
		// which is handled by GuiSchematicLoadButtonListenerPostActionMixin
		versionPredicates = {
				"<0.26.18",
				">=0.27.0 <0.27.16",
				">=0.28.0 <0.28.10",
				">=0.29.0 <0.29.3",
				">=0.30.0 <0.30.3"
		}
))
@Mixin(targets = "fi.dy.masa.litematica.gui.GuiSchematicLoad$ButtonListener")
public abstract class GuiSchematicLoadButtonListenerMixin
{
	@ModifyArg(
			//#if MC >= 26.4
			//$$ method = "handleAction",
			//#else
			method = "actionPerformedWithButton",
			//#endif
			at = @At(
					value = "INVOKE",
					target = "Lfi/dy/masa/litematica/schematic/placement/SchematicPlacement;createFor(Lfi/dy/masa/litematica/schematic/LitematicaSchematic;Lnet/minecraft/core/BlockPos;Ljava/lang/String;ZZ)Lfi/dy/masa/litematica/schematic/placement/SchematicPlacement;",
					remap = true
			),
			index = 1,
			remap = false
	)
	private BlockPos lmOriginOverride000_modifyPlacementOrigin(LitematicaSchematic schematic, BlockPos origin, String name, boolean enabled, boolean enableRender)
	{
		return LitematicaOriginOverrideGlobals.getPlacementOrigin(schematic, origin);
	}
}
