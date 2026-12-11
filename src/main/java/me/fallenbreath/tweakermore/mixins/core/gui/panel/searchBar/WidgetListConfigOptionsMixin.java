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

package me.fallenbreath.tweakermore.mixins.core.gui.panel.searchBar;

import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.widgets.WidgetConfigOption;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptions;
import fi.dy.masa.malilib.gui.widgets.WidgetListConfigOptionsBase;
import fi.dy.masa.malilib.gui.widgets.WidgetSearchBarConfigs;
import fi.dy.masa.malilib.hotkeys.IHotkey;
import fi.dy.masa.malilib.hotkeys.IKeybind;
import me.fallenbreath.tweakermore.gui.TweakerMoreConfigGui;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

@Mixin(WidgetListConfigOptions.class)
public abstract class WidgetListConfigOptionsMixin extends WidgetListConfigOptionsBase<GuiConfigsBase.ConfigOptionWrapper, WidgetConfigOption>
{
	@Shadow(remap = false) @Final protected GuiConfigsBase parent;
	@Shadow(remap = false) @Final protected WidgetSearchBarConfigs widgetSearchConfigs;

	public WidgetListConfigOptionsMixin(int x, int y, int width, int height, int configWidth)
	{
		super(x, y, width, height, configWidth);
	}

	@ModifyArg(
			//#if MC >= 26.4
			//$$ method = "<init>(IIIIIZLfi/dy/masa/malilib/gui/GuiConfigsBase;)V",
			//#else
			method = "<init>",
			//#endif
			at = @At(
					value = "INVOKE",
					target = "Lfi/dy/masa/malilib/gui/widgets/WidgetSearchBar;<init>(IIIIILfi/dy/masa/malilib/gui/interfaces/IGuiIcon;Lfi/dy/masa/malilib/gui/LeftRight;)V"
			),
			index = 2,
			remap = false
	)
	private int tweakermoreSearchBarWidth(int width)
	{
		if (this.parent instanceof TweakerMoreConfigGui)
		{
			// a default value.
			// a more precise width control wil be applied during the initGui of TweakerMoreConfigGui
			width -= 150;
		}
		return width;
	}

	@Inject(
			//#if MC >= 26.4
			//$$ method = "<init>(IIIIIZLfi/dy/masa/malilib/gui/GuiConfigsBase;)V",
			//#else
			method = "<init>",
			//#endif
			at = @At("TAIL"),
			remap = false
	)
	private void tweakermoreRecordSearchBar(CallbackInfo ci)
	{
		if (this.parent instanceof TweakerMoreConfigGui)
		{
			((TweakerMoreConfigGui)this.parent).setSearchBar(this.widgetSearchBar);
		}
	}

	@Inject(
			method = "addFilteredContents",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void filterTweakerMoreConfigsByHotkey(Collection<GuiConfigsBase.ConfigOptionWrapper> entries, CallbackInfo ci)
	{
		if (!(this.parent instanceof TweakerMoreConfigGui) || this.widgetSearchConfigs == null)
		{
			return;
		}

		String filterText = this.widgetSearchConfigs.getFilter();
		IKeybind filterKeys = this.widgetSearchConfigs.getKeybind();
		boolean hasFilterKeys = this.widgetSearchConfigs.isSearchOpen() && !filterKeys.getKeys().isEmpty();

		for (GuiConfigsBase.ConfigOptionWrapper entry : entries)
		{
			IConfigBase config = entry.getConfig();
			if (config == null)
			{
				continue;
			}

			boolean matchesText = filterText.isEmpty() || this.entryMatchesFilter(entry, filterText);
			boolean matchesKeys = !hasFilterKeys || (config instanceof IHotkey && ((IHotkey)config).getKeybind().overlaps(filterKeys));
			if (matchesText && matchesKeys)
			{
				this.listContents.add(entry);
			}
		}

		ci.cancel();
	}
}
