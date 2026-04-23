package com.example;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.TileObject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

public class ExampleOverlay extends Overlay
{
	private final Client client;
	private final ExamplePlugin plugin;

	@Inject
	private ExampleOverlay(Client client, ExamplePlugin plugin)
	{
		this.client = client;
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (client.getGameState() != net.runelite.api.GameState.LOGGED_IN)
		{
			return null;
		}

		Scene scene = client.getScene();
		Tile[][][] tiles = scene.getTiles();
		int plane = client.getPlane();

		for (int x = 0; x < tiles[plane].length; x++)
		{
			for (int y = 0; y < tiles[plane][x].length; y++)
			{
				Tile tile = tiles[plane][x][y];
				if (tile == null)
				{
					continue;
				}

				for (GameObject gameObject : tile.getGameObjects())
				{
					if (gameObject == null)
					{
						continue;
					}

					TrapState state = plugin.resolveState(gameObject);
					if (state == null)
					{
						continue;
					}

					Polygon hull = gameObject.getConvexHull();
					if (hull != null)
					{
						OverlayUtil.renderPolygon(graphics, hull, colorForState(state));
					}
				}
			}
		}

		return null;
	}

	private Color colorForState(TrapState state)
	{
		switch (state)
		{
			case EMPTY:
				return plugin.getConfig().emptyColor();
			case BAITED:
				return plugin.getConfig().baitedColor();
			case FULL:
				return plugin.getConfig().fullColor();
			default:
				return Color.WHITE;
		}
	}
}
