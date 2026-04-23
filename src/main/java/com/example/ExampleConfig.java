package com.example;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("rainbowcrabtrapping")
public interface ExampleConfig extends Config
{
	@ConfigItem(
		keyName = "emptyTrapIds",
		name = "Empty trap IDs",
		description = "Comma-separated object IDs for empty rainbow crab traps"
	)
	default String emptyTrapIds()
	{
		return "";
	}

	@ConfigItem(
		keyName = "baitedTrapIds",
		name = "Baited trap IDs",
		description = "Comma-separated object IDs for baited rainbow crab traps"
	)
	default String baitedTrapIds()
	{
		return "";
	}

	@ConfigItem(
		keyName = "fullTrapIds",
		name = "Full trap IDs",
		description = "Comma-separated object IDs for full rainbow crab traps"
	)
	default String fullTrapIds()
	{
		return "";
	}

	@ConfigItem(
		keyName = "emptyColor",
		name = "Empty color",
		description = "Overlay color for empty traps"
	)
	default Color emptyColor()
	{
		return Color.RED;
	}

	@ConfigItem(
		keyName = "baitedColor",
		name = "Baited color",
		description = "Overlay color for baited traps"
	)
	default Color baitedColor()
	{
		return Color.YELLOW;
	}

	@ConfigItem(
		keyName = "fullColor",
		name = "Full color",
		description = "Overlay color for full traps"
	)
	default Color fullColor()
	{
		return Color.GREEN;
	}
}
