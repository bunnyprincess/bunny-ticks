package com.bunnyticks;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
    name = "Bunny Ticks",
    description = "A pixel pet hops once per game tick. Choose a bunny, bear, snail, penguin or bee.",
    tags = {"metronome", "tick", "counter", "rabbit", "pink", "timing", "pets"}
)
public class BunnyTicksPlugin extends Plugin
{
    @Inject
    private OverlayManager overlayManager;

    @Inject
    private BunnyTicksOverlay overlay;

    private volatile Beat beat;

    @Provides
    BunnyTicksConfig provideConfig(ConfigManager manager)
    {
        return manager.getConfig(BunnyTicksConfig.class);
    }

    @Override
    protected void startUp()
    {
        beat = null;
        overlayManager.add(overlay);
    }

    @Override
    protected void shutDown()
    {
        overlayManager.remove(overlay);
        beat = null;
    }

    @Subscribe
    public void onGameTick(GameTick event)
    {
        Beat previous = beat;
        beat = new Beat(System.nanoTime(), previous == null ? 0 : previous.index + 1);
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        GameState state = event.getGameState();
        // A normal region load is still part of this session.
        if (state != GameState.LOGGED_IN && state != GameState.LOADING)
        {
            beat = null;
        }
    }

    Beat currentBeat()
    {
        return beat;
    }

    // Publish timestamp and count together. Only GameTick can start a hop.
    static final class Beat
    {
        private static final long FRAME_NANOS = 34_000_000L;
        private static final int REST = 12;
        private final long start;
        private final long index;

        Beat(long start, long index)
        {
            this.start = start;
            this.index = index;
        }

        int frame(long now)
        {
            long age = Math.max(0L, now - start);
            return (int) Math.min(REST, age / FRAME_NANOS);
        }

        int number(int cycle)
        {
            return 1 + (int) (index % Math.max(2, Math.min(12, cycle)));
        }
    }
}
