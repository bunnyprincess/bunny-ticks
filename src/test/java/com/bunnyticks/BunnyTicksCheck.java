package com.bunnyticks;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.eventbus.EventBus;

/** Offline integration check against the actual RuneLite event bus and renderer. */
public final class BunnyTicksCheck
{
    private static void require(boolean condition, String message)
    {
        if (!condition)
        {
            throw new AssertionError(message);
        }
    }

    private static void state(EventBus bus, GameState state)
    {
        GameStateChanged event = new GameStateChanged();
        event.setGameState(state);
        bus.post(event);
    }

    private static BufferedImage frame(BunnyTicksOverlay overlay, int stage, int scale, boolean effects, int count)
    {
        int side = 40 * scale;
        int w = side + (count > 0 ? 12 * scale : 0);
        BufferedImage image = new BufferedImage(w, side, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try
        {
            Dimension bounds = overlay.paintFrame(g, stage, scale, effects, count);
            require(bounds.equals(new Dimension(w, side)), "Unstable drag bounds");
        }
        finally
        {
            g.dispose();
        }
        return image;
    }

    private static int fingerprint(BufferedImage img)
    {
        int w = img.getWidth();
        return Arrays.hashCode(img.getRGB(0, 0, w, img.getHeight(), null, 0, w));
    }

    private static int top(BufferedImage img)
    {
        for (int y = 0; y < img.getHeight(); y++)
        {
            if (img.getRGB(img.getWidth() / 2, y) != 0)
            {
                return y;
            }
        }
        throw new AssertionError("Empty sprite");
    }

    static BunnyTicksPlugin createPlugin()
    {
        BunnyTicksPlugin p = new BunnyTicksPlugin();
        p.client = AutoChecks.client(() -> 0L);
        return p;
    }

    public static void main(String[] args)
    {
        BunnyTicksPlugin plugin = BunnyTicksCheck.createPlugin();
        BunnyTicksConfig defaults = new BunnyTicksConfig() {};
        BunnyTicksOverlay overlay = new BunnyTicksOverlay(plugin, defaults);
        EventBus bus = new EventBus(e -> { throw new AssertionError(e); });
        bus.register(plugin);
        require(overlay.isMovable(), "Must be movable");
        require(defaults.scale() == 2 && !defaults.showCount() && defaults.sparkles(), "Defaults");

        Graphics2D g = new BufferedImage(160, 160, BufferedImage.TYPE_INT_ARGB).createGraphics();
        try
        {
            require(overlay.render(g) == null, "Visible before first tick");
            state(bus, GameState.LOGGED_IN);
            for (int i = 0; i < 36; ++i)
            {
                bus.post(new GameTick());
                BunnyTicksPlugin.Beat beat = plugin.currentBeat();
                require(beat.number(4) == 1 + i % 4 && beat.number(12) == 1 + i % 12, "Wrong count");
                require(overlay.render(g).equals(new Dimension(80, 80)), "Wrong default size");
            }
            state(bus, GameState.LOADING);
            state(bus, GameState.LOGGED_IN);
            require(plugin.currentBeat().number(4) == 4, "Region load reset the count");
            for (GameState stop : new GameState[]{GameState.HOPPING, GameState.CONNECTION_LOST, GameState.LOGIN_SCREEN})
            {
                state(bus, stop);
                require(overlay.render(g) == null, "Visible between sessions");
                state(bus, GameState.LOGGED_IN);
                bus.post(new GameTick());
                require(plugin.currentBeat().number(4) == 1, "Did not reset on reconnect");
            }
            BunnyTicksPlugin.Beat last = plugin.currentBeat();
            bus.unregister(plugin);
            bus.post(new GameTick());
            require(plugin.currentBeat() == last, "Unregister failed");
        }
        finally
        {
            g.dispose();
        }

        BunnyTicksPlugin.Beat testBeat = new BunnyTicksPlugin.Beat(0L, null, 0L);
        require(testBeat.frame(0) == 0 && testBeat.frame(34_000_000) == 1, "Takeoff timing");
        require(testBeat.frame(408_000_000) == 12 && testBeat.frame(7_000_000_000L) == 12,
            "The animation restarted without a tick");
        require(top(frame(overlay, 4, 1, false, 0)) < top(frame(overlay, 12, 1, false, 0)), "No lift");
        require(fingerprint(frame(overlay, 0, 1, false, 0)) != fingerprint(frame(overlay, 0, 1, true, 0)),
            "Sparkles switch did not change the frame");
        Set<Integer> marks = new HashSet<>();
        for (int i = 0; i <= 12; ++i)
        {
            marks.add(fingerprint(frame(overlay, 12, 1, false, i)));
        }
        require(marks.size() == 13, "Missing or duplicate count badges");
        BufferedImage[] originals = new BufferedImage[13];
        for (int i = 0; i <= 12; i++)
        {
            originals[i] = frame(overlay, i, 1, true, 0);
        }
        for (int scale = 2; scale <= 4; ++scale)
        {
            for (int i = 0; i <= 12; ++i)
            {
                BufferedImage img = frame(overlay, i, scale, true, 0);
                require(img.getRGB(0, 0) == 0, "Opaque background");
                for (int y = 0; y < img.getHeight(); ++y)
                {
                    for (int x = 0; x < img.getWidth(); ++x)
                    {
                        require(img.getRGB(x, y) == originals[i].getRGB(x / scale, y / scale),
                            "A pixel changed during scaling");
                    }
                }
            }
        }
        PetChecks.run();
        SleepChecks.run();
        AutoChecks.run();
        System.out.println("Bunny Ticks checks passed. Event bus, resets, timing, badges and all sprite scales.");
    }
}
