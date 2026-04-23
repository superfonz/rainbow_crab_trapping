package com.example;

import com.google.inject.Provides;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.ObjectComposition;
import net.runelite.api.TileObject;
import net.runelite.api.events.ConfigChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ObjectManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "Rainbow Crab Trapping"
)
public class ExamplePlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	@Getter
	private ExampleConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ExampleOverlay overlay;

	@Inject
	private ObjectManager objectManager;

	private Set<Integer> emptyIds = Collections.emptySet();
	private Set<Integer> baitedIds = Collections.emptySet();
	private Set<Integer> fullIds = Collections.emptySet();

	@Override
	protected void startUp()
	{
		reloadConfiguredIds();
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!"rainbowcrabtrapping".equals(event.getGroup()))
		{
			return;
		}

		reloadConfiguredIds();
	}

	TrapState resolveState(TileObject object)
	{
		if (emptyIds.contains(object.getId()))
		{
			return TrapState.EMPTY;
		}
		if (baitedIds.contains(object.getId()))
		{
			return TrapState.BAITED;
		}
		if (fullIds.contains(object.getId()))
		{
			return TrapState.FULL;
		}

		ObjectComposition composition = objectManager.getObjectComposition(object.getId());
		if (composition == null)
		{
			return null;
		}

		ObjectComposition impostor = composition.getImpostor();
		if (impostor != null)
		{
			composition = impostor;
		}

		String name = composition.getName();
		if (name == null)
		{
			return null;
		}

		String normalizedName = name.toLowerCase(Locale.ENGLISH);
		if (!normalizedName.contains("rainbow") || !normalizedName.contains("crab"))
		{
			return null;
		}

		if (normalizedName.contains("full"))
		{
			return TrapState.FULL;
		}
		if (normalizedName.contains("bait"))
		{
			return TrapState.BAITED;
		}
		if (normalizedName.contains("empty"))
		{
			return TrapState.EMPTY;
		}

		String[] actions = composition.getActions();
		if (containsAction(actions, "Bait"))
		{
			return TrapState.EMPTY;
		}
		if (containsAction(actions, "Check") || containsAction(actions, "Loot"))
		{
			return TrapState.FULL;
		}

		return TrapState.BAITED;
	}

	private boolean containsAction(String[] actions, String action)
	{
		if (actions == null)
		{
			return false;
		}
		for (String candidate : actions)
		{
			if (action.equalsIgnoreCase(candidate))
			{
				return true;
			}
		}
		return false;
	}

	private void reloadConfiguredIds()
	{
		emptyIds = parseIds(config.emptyTrapIds());
		baitedIds = parseIds(config.baitedTrapIds());
		fullIds = parseIds(config.fullTrapIds());
	}

	private Set<Integer> parseIds(String idsConfig)
	{
		if (idsConfig == null || idsConfig.trim().isEmpty())
		{
			return Collections.emptySet();
		}

		Set<Integer> parsedIds = new HashSet<>();
		for (String token : Arrays.stream(idsConfig.split(","))
			.map(String::trim)
			.filter(s -> !s.isEmpty())
			.collect(Collectors.toList()))
		{
			try
			{
				parsedIds.add(Integer.parseInt(token));
			}
			catch (NumberFormatException ex)
			{
				log.warn("Skipping invalid object ID '{}' in config", token);
			}
		}

		return parsedIds;
	}

	@Provides
	ExampleConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ExampleConfig.class);
	}
}
