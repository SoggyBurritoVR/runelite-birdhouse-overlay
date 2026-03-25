package com.birdhouseOverlay;

import com.google.inject.Provides;
import javax.inject.Inject;

import java.awt.Color;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

import static net.runelite.api.NullObjectID.NULL_30565;
import static net.runelite.api.NullObjectID.NULL_30566;
import static net.runelite.api.NullObjectID.NULL_30567;
import static net.runelite.api.NullObjectID.NULL_30568;
import static net.runelite.api.VarPlayer.BIRD_HOUSE_MEADOW_NORTH;
import static net.runelite.api.VarPlayer.BIRD_HOUSE_MEADOW_SOUTH;
import static net.runelite.api.VarPlayer.BIRD_HOUSE_VALLEY_NORTH;
import static net.runelite.api.VarPlayer.BIRD_HOUSE_VALLEY_SOUTH;

@Slf4j
@PluginDescriptor(
	name = "Birdhouse Overlay"
)
public class BirdhouseOverlayPlugin extends Plugin
{
	private static final int MEADOW_NORTH = NULL_30565;
	private static final int MEADOW_SOUTH = NULL_30566;
	private static final int VALLEY_NORTH = NULL_30567;
	private static final int VALLEY_SOUTH = NULL_30568;

	@Inject
	private Client client;

	@Inject
	private BirdhouseOverlayConfig config;

	@Inject
	private BirdhouseColoringOverlay overlay;

	@Getter(AccessLevel.PACKAGE)
	private GameObject meadowNorth;
	@Getter(AccessLevel.PACKAGE)
	private GameObject meadowSouth;
	@Getter(AccessLevel.PACKAGE)
	private GameObject valleyNorth;
	@Getter(AccessLevel.PACKAGE)
	private GameObject valleySouth;

	// Cached birdhouse colors
	private Color meadowNorthColor;
	private Color meadowSouthColor;
	private Color valleyNorthColor;
	private Color valleySouthColor;

	@Inject
	private OverlayManager overlayManager;

	@Override
	protected void startUp() throws Exception
	{
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown() throws Exception
	{
		overlayManager.remove(overlay);
		meadowNorth = null;
		meadowSouth = null;
		valleyNorth = null;
		valleySouth = null;

		meadowNorthColor = null;
		meadowSouthColor = null;
		valleyNorthColor = null;
		valleySouthColor = null;
	}

	@Provides
	BirdhouseOverlayConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(BirdhouseOverlayConfig.class);
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		GameObject gameObject = event.getGameObject();

		switch (gameObject.getId())
		{
			case MEADOW_NORTH:
				meadowNorth = gameObject;
				break;
			case MEADOW_SOUTH:
				meadowSouth = gameObject;
				break;
			case VALLEY_NORTH:
				valleyNorth = gameObject;
				break;
			case VALLEY_SOUTH:
				valleySouth = gameObject;
				break;
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		GameObject gameObject = event.getGameObject();
		switch (gameObject.getId())
		{
			case MEADOW_NORTH:
				meadowNorth = null;
				meadowNorthColor = null;
				break;
			case MEADOW_SOUTH:
				meadowSouth = null;
				meadowSouthColor = null;
				break;
			case VALLEY_NORTH:
				valleyNorth = null;
				valleyNorthColor = null;
				break;
			case VALLEY_SOUTH:
				valleySouth = null;
				valleySouthColor = null;
				break;

		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOADING)
		{
			meadowNorth = null;
			meadowSouth = null;
			valleyNorth = null;
			valleySouth = null;

			meadowNorthColor = null;
			meadowSouthColor = null;
			valleyNorthColor = null;
			valleySouthColor = null;
		}
	}

	/** Compute color from VarPlayer once */
	private Color computeColor(int varpValue)
	{
		if (varpValue == 0)
			return config.getUnbuiltColor();
		else if (varpValue % 3 == 0)
			return config.getSeededColor();
		else
			return config.getUnseededColor();
	}

	/** Update cached colors once per GameTick */
	@Subscribe
	public void onGameTick(GameTick event)
	{
		updateCachedColor("Meadow North", BIRD_HOUSE_MEADOW_NORTH, meadowNorth);
		updateCachedColor("Meadow South", BIRD_HOUSE_MEADOW_SOUTH, meadowSouth);
		updateCachedColor("Valley North", BIRD_HOUSE_VALLEY_NORTH, valleyNorth);
		updateCachedColor("Valley South", BIRD_HOUSE_VALLEY_SOUTH, valleySouth);
	}

	private void updateCachedColor(String name, int varp, GameObject obj)
	{
		if (obj == null)
			return;

		Color newColor = computeColor(client.getVarpValue(varp));
		Color currentColor = null;

		switch (name)
		{
			case "Meadow North": currentColor = meadowNorthColor; break;
			case "Meadow South": currentColor = meadowSouthColor; break;
			case "Valley North": currentColor = valleyNorthColor; break;
			case "Valley South": currentColor = valleySouthColor; break;
		}

		if (!newColor.equals(currentColor))
		{
			log.debug("{} birdhouse rendered {}", name, newColor);
			switch (name)
			{
				case "Meadow North": meadowNorthColor = newColor; break;
				case "Meadow South": meadowSouthColor = newColor; break;
				case "Valley North": valleyNorthColor = newColor; break;
				case "Valley South": valleySouthColor = newColor; break;
			}
		}
	}
}