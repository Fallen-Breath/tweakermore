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

package me.fallenbreath.tweakermore.impl.mod_tweaks.lmOriginOverride000;

import fi.dy.masa.litematica.schematic.LitematicaSchematic;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.util.InfoUtils;
import me.fallenbreath.tweakermore.config.TweakerMoreConfigs;
import net.minecraft.core.BlockPos;

public class LitematicaOriginOverrideGlobals
{
	public static final String ORIGIN_OVERRIDE_FLAG = "OriginOverride000";
	public static final BlockPos POS_000 = new BlockPos(0, 0, 0);

	public static BlockPos getPlacementOrigin(LitematicaSchematic schematic, BlockPos origin)
	{
		if (TweakerMoreConfigs.LM_ORIGIN_OVERRIDE_000.getBooleanValue() && ((LitematicaSchematic000Origin)schematic).is000Origin$TKM())
		{
			InfoUtils.showGuiMessage(Message.MessageType.SUCCESS, "tweakermore.impl.lmOriginOverride000.placement_tweaked", schematic.getMetadata().getName());
			return POS_000;
		}
		return origin;
	}
}
