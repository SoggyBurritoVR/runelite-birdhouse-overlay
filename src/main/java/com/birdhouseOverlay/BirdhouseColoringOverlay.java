package com.birdhouseOverlay;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

@Slf4j
class BirdhouseColoringOverlay extends Overlay {

    private final Client client;
    private final BirdhouseOverlayConfig config;
    private final BirdhouseOverlayPlugin plugin;

    private static final int MAX_DISTANCE = 2350;

    // Tracks hover state per birdhouse
    private final Map<GameObject, Boolean> hoverMap = new HashMap<>();

    @Inject
    private BirdhouseColoringOverlay(Client client, BirdhouseOverlayPlugin plugin,
                                     BirdhouseOverlayConfig config, ModelOutlineRenderer modelOutlineRenderer)
    {
        this.plugin = plugin;
        this.client = client;
        this.config = config;

        setPosition(OverlayPosition.DYNAMIC);
        setPriority(OverlayPriority.LOW);
        setLayer(OverlayLayer.ABOVE_SCENE);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        renderBirdhouse(plugin.getMeadowNorth(), graphics);
        renderBirdhouse(plugin.getMeadowSouth(), graphics);
        renderBirdhouse(plugin.getValleyNorth(), graphics);
        renderBirdhouse(plugin.getValleySouth(), graphics);

        return null;
    }

    private void renderBirdhouse(GameObject birdhouse, Graphics2D graphics)
    {
        if (birdhouse == null) {
            // Remove any stale hover state to prevent memory leaks
            hoverMap.remove(birdhouse);
            return;
        }

        Color color = plugin.getCachedColor(birdhouse);
        if (color == null) {
            // Birdhouse exists but no color cached yet (rare at startup)
            return;
        }

        renderObject(birdhouse, graphics, color);
    }

    private void renderObject(GameObject object, Graphics2D graphics, Color color)
    {
        LocalPoint localLocation = client.getLocalPlayer().getLocalLocation();
        if (Objects.isNull(localLocation)) {
            return;
        }

        Point mousePosition = client.getMouseCanvasPosition();
        LocalPoint location = object.getLocalLocation();

        if (localLocation.distanceTo(location) <= MAX_DISTANCE)
        {
            Shape objectClickbox = object.getClickbox();
            if (objectClickbox != null)
            {
                boolean isHovered = objectClickbox.contains(mousePosition.getX(), mousePosition.getY());
                Boolean lastHover = hoverMap.getOrDefault(object, false);

                if (isHovered != lastHover)
                {
                    hoverMap.put(object, isHovered);
                    log.debug("Setting Clickbox - {} for {}", isHovered ? "Darker" : "Normal", object);
                }

                graphics.setColor(isHovered ? color.darker() : color);
                graphics.draw(objectClickbox);

                // semi-transparent fill
                graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20));
                graphics.fill(objectClickbox);
            }
        }
    }

    /** Called when/if birdhouse despawn/plugin resets to prevent memory leaks */
    public void removeBirdhouse(GameObject birdhouse)
    {
        if (birdhouse != null) {
            hoverMap.remove(birdhouse);
        }
    }

    /** Clear all hover state*/
    public void clearAll()
    {
        hoverMap.clear();
    }
}