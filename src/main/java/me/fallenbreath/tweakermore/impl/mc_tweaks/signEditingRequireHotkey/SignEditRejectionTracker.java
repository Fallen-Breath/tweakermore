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

package me.fallenbreath.tweakermore.impl.mc_tweaks.signEditingRequireHotkey;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.datafixers.util.Pair;
import fi.dy.masa.malilib.interfaces.IWorldLoadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import org.apache.commons.lang3.mutable.MutableInt;
import org.jetbrains.annotations.Nullable;

//#if MC >= 1.18
//$$ import java.time.Duration;
//#else
import java.util.concurrent.TimeUnit;
//#endif

// used in mc >= 1.20.1
public final class SignEditRejectionTracker implements IWorldLoadListener
{
	public static final SignEditRejectionTracker INSTANCE = new SignEditRejectionTracker();

	private final Cache<Pair<BlockPos, Boolean>, MutableInt> rejections = CacheBuilder.newBuilder()
			.maximumSize(64)
			//#if MC >= 1.18
			//$$ .expireAfterWrite(Duration.ofSeconds(10))
			//#else
			.expireAfterWrite(10, TimeUnit.SECONDS)
			//#endif
			.build();

	private SignEditRejectionTracker()
	{
	}

	public void record(BlockPos pos, boolean front)
	{
		Pair<BlockPos, Boolean> key = Pair.of(pos.immutable(), front);
		MutableInt count = this.rejections.getIfPresent(key);
		this.rejections.put(key, new MutableInt(count == null ? 1 : count.intValue() + 1));
	}

	public boolean consume(BlockPos pos, boolean front)
	{
		Pair<BlockPos, Boolean> key = Pair.of(pos, front);
		MutableInt count = this.rejections.getIfPresent(key);
		if (count == null)
		{
			return false;
		}
		count.decrement();
		if (count.intValue() == 0)
		{
			this.rejections.invalidate(key);
		}
		return true;
	}

	public void clear()
	{
		this.rejections.invalidateAll();
	}

	@Override
	public void onWorldLoadPre(@Nullable ClientLevel worldBefore, @Nullable ClientLevel worldAfter, Minecraft mc)
	{
		if (worldBefore != worldAfter)
		{
			this.clear();
		}
	}
}
