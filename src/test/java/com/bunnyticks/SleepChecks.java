package com.bunnyticks;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Locale;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.util.ImageUtil;

final class SleepChecks implements BunnyTicksConfig
{
    private Pet choice;
    private boolean sleep;
    private boolean count;
    private boolean fx;
    private int zoom;

    @Override public Pet pet() { return choice; }
    @Override public SleepMode sleepMode() { return sleep ? SleepMode.ON : SleepMode.OFF; }
    @Override public boolean showCount() { return count; }
    @Override public boolean sparkles() { return fx; }
    @Override public int scale() { return zoom; }

    private static void check(boolean ok, String why)
    {
        if (!ok) throw new AssertionError(why);
    }

    private BufferedImage paint(BunnyTicksOverlay overlay, long time)
    {
        int w = (count ? 52 : 40) * zoom;
        int h = 40 * zoom;
        BufferedImage canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        try
        {
            check(new Dimension(w, h).equals(overlay.renderAt(g, time)), "Changed bounds");
        }
        finally
        {
            g.dispose();
        }
        return canvas;
    }

    private void compare(BufferedImage actual, BufferedImage ref, int rx, int ry, int x0, int y0, int width)
    {
        for (int y = 0; y < width * zoom; ++y)
        {
            for (int x = 0; x < width * zoom; ++x)
            {
                int want = ref.getRGB(rx + x / zoom, ry + y / zoom);
                int got = actual.getRGB(x + x0 * zoom, y + y0 * zoom);
                if ((got >>> 24) != (want >>> 24) || ((want >>> 24) == 255 && got != want))
                {
                    throw new AssertionError("Frame mismatch at " + x + "," + y + " for " + choice + " at " + zoom + "x");
                }
            }
        }
    }

    private static BufferedImage sleepStrip(Pet pet)
    {
        String path = "sleep-" + pet.name().toLowerCase(Locale.ROOT) + ".png";
        BufferedImage strip = ImageUtil.loadImageResource(BunnyTicksOverlay.class, path);
        check(strip.getHeight() == 40 && strip.getWidth() == 36 * 40, "Wrong sleep strip size for " + pet);
        return strip;
    }

    private void exercise()
    {
        BufferedImage hops = ImageUtil.loadImageResource(BunnyTicksOverlay.class, "hops.png");
        BufferedImage counts = ImageUtil.loadImageResource(BunnyTicksOverlay.class, "counts.png");
        check(BunnyTicksOverlay.class.getResource("sleep.png") == null, "Combined sleep sheet still bundled");
        BunnyTicksPlugin plugin = BunnyTicksCheck.createPlugin();
        BunnyTicksOverlay overlay = new BunnyTicksOverlay(plugin, this);
        EventBus bus = new EventBus(e -> { throw new AssertionError(e); });
        bus.register(plugin);
        sleep = true;
        long start = 1_000_000_000L;
        long frame = 110_000_000L;
        long loop = frame * 36;
        check(overlay.renderAt(null, start) == null, "Pet before first tick");
        bus.post(new GameTick());
        int step = 0;
        for (int size = 1; size <= 4; ++size)
        {
            zoom = size;
            for (Pet pet : Pet.values())
            {
                choice = pet;
                BufferedImage naps = sleepStrip(pet);
                for (int i = 0; i < 36; ++i)
                {
                    long now = start + step++ * frame;
                    fx = (i % 2 == 0);
                    count = false;
                    BufferedImage image = paint(overlay, now);
                    compare(image, naps, i * 40, 0, 0, 0, 40);
                    fx = !fx;
                    count = true;
                    bus.post(new GameTick());
                    BufferedImage second = paint(overlay, now + frame - 1);
                    compare(second, naps, i * 40, 0, 0, 0, 40);
                    compare(second, counts, 12 * (step % 4), 0, 40, 28, 12);
                }
            }
        }
        count = false;
        zoom = 2;
        // Switching pets during a nap must keep the animation clock running.
        for (Pet pet : Pet.values())
        {
            choice = pet;
            compare(paint(overlay, start + (step + 11) * frame), sleepStrip(pet), 11 * 40, 0, 0, 0, 40);
        }
        choice = Pet.DOG;
        BufferedImage dog = sleepStrip(choice);
        long later = start + 9999 * loop;
        compare(paint(overlay, later), dog, 0, 0, 0, 0, 40);
        sleep = false;
        compare(paint(overlay, later), hops, 12 * 40, Pet.DOG.ordinal() * 40, 0, 0, 40);
        fx = true;
        long before = System.nanoTime();
        bus.post(new GameTick());
        compare(paint(overlay, before), hops, 0, (Pet.values().length + Pet.DOG.ordinal()) * 40, 0, 0, 40);
        sleep = true;
        compare(paint(overlay, before), dog, 0, 0, 0, 0, 40);
        GameStateChanged event = new GameStateChanged();
        event.setGameState(GameState.LOGIN_SCREEN);
        bus.post(event);
        check(overlay.renderAt(null, before) == null, "Overlay persisted on logout");
        bus.post(new GameTick());
        compare(paint(overlay, before + frame * 11), dog, 0, 0, 0, 0, 40);
        bus.unregister(plugin);
    }

    static void run()
    {
        check(new BunnyTicksConfig() {}.sleepMode() == SleepMode.OFF, "Sleep must be opt-in");
        new SleepChecks().exercise();
        System.out.println("Sleep checks passed for all six pets, all four sizes, 36 sleep frames, tick number, effects, wake and logout.");
    }
}
