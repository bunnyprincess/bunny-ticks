package com.bunnyticks;

import com.google.inject.Provides;
import javax.inject.Inject;
import net.runelite.api.Client;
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
    description = "A little pixel pet that hops every tick. If you stop gaining XP they can have a little nap ^-^",
    tags = {"metronome", "tick", "counter", "rabbit", "pink", "timing", "pets"}
)
public class BunnyTicksPlugin extends Plugin
{
    @Inject
    Client client;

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
        // Sample the XP total once per tick. Boosts and floating XP drop settings don't affect it.
        beat = new Beat(System.nanoTime(), beat, client.getOverallExperience());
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

    // Only the current tick is retained. The XP total stays local to this session.
    static final class Beat
    {
        private static final long FRAME_NANOS = 34_000_000L;
        private static final int REST = 12;
        private final long start;
        private final long index;

        private final long totalXp;
        private final long lastGain;

        Beat(long start, Beat previous, long totalXp)
        {
            this.start = start;
            this.index = previous == null ? 0 : previous.index + 1;
            this.totalXp = totalXp;
            this.lastGain = previous == null || totalXp > previous.totalXp ? start : previous.lastGain;
        }

        boolean sleeping(BunnyTicksConfig config, long now)
        {
            switch (config.sleepMode())
            {
                case ON:
                    return true;
                case AUTO:
                    int seconds = Math.max(1, Math.min(3600, config.sleepAfter()));
                    return now - lastGain >= seconds * 1_000_000_000L;
                default:
                    return false;
            }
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
