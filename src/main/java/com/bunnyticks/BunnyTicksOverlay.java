package com.bunnyticks;

import com.bunnyticks.BunnyTicksConfig.Pet;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Locale;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.util.ImageUtil;

final class BunnyTicksOverlay extends Overlay
{
    private static final int CELL = 40;
    private static final int BADGE = 12;
    private static final long SLEEP_FRAME_NANOS = 110_000_000L;
    private static final int PET_COUNT = Pet.values().length;
    private static final BufferedImage HOPS = ImageUtil.loadImageResource(BunnyTicksOverlay.class, "hops.png");
    private static final BufferedImage COUNTS = ImageUtil.loadImageResource(BunnyTicksOverlay.class, "counts.png");

    private final BunnyTicksPlugin plugin;
    private final BunnyTicksConfig config;
    private int scale;
    private Dimension size;
    private Dimension sizeWithBadge;
    private Pet sleepingPet;
    private BufferedImage sleepStrip;
    private BunnyTicksPlugin.Beat lastSleepingBeat;
    private long sleepStart;

    @Inject
    BunnyTicksOverlay(BunnyTicksPlugin plugin, BunnyTicksConfig config)
    {
        super(plugin);
        this.plugin = plugin;
        this.config = config;
        setPosition(OverlayPosition.TOP_LEFT);
        setLayer(OverlayLayer.ABOVE_WIDGETS);
        setMovable(true);
        setResizable(false);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        return renderAt(graphics, System.nanoTime());
    }

    Dimension renderAt(Graphics2D graphics, long now)
    {
        BunnyTicksPlugin.Beat beat = plugin.currentBeat();
        if (beat == null)
        {
            clearSleep();
            return null;
        }

        int number = config.showCount() ? beat.number(config.cycle()) : 0;
        if (beat.sleeping(config, now))
        {
            Pet pet = config.pet();
            if (pet != sleepingPet)
            {
                String path = "sleep-" + pet.name().toLowerCase(Locale.ROOT) + ".png";
                sleepStrip = ImageUtil.loadImageResource(BunnyTicksOverlay.class, path);
                sleepingPet = pet;
            }
            if (lastSleepingBeat == null)
            {
                sleepStart = now;
            }
            lastSleepingBeat = beat;
            // A separate clock keeps the breathing loop continuous across ticks.
            int frame = (int) ((now - sleepStart) / SLEEP_FRAME_NANOS % (sleepStrip.getWidth() / CELL));
            return draw(graphics, sleepStrip, 0, frame, config.scale(), number);
        }

        if (beat == lastSleepingBeat)
        {
            // Wait for the next real tick instead of waking halfway through a hop.
            return paintFrame(graphics, HOPS.getWidth() / CELL - 1, config.scale(), false, number);
        }
        if (lastSleepingBeat != null)
        {
            clearSleep();
        }
        return paintFrame(graphics, beat.frame(now), config.scale(), config.sparkles(), number);
    }

    private void clearSleep()
    {
        lastSleepingBeat = null;
        sleepingPet = null;
        sleepStrip = null;
    }

    // A fixed transparent cell keeps the drag target still during the hop.
    Dimension paintFrame(Graphics2D graphics, int frame, int requestedScale, boolean sparkles, int number)
    {
        int row = config.pet().ordinal() + (sparkles ? PET_COUNT : 0);
        return draw(graphics, HOPS, row, frame, requestedScale, number);
    }

    private Dimension draw(Graphics2D graphics, BufferedImage source, int row, int frame, int requestedScale, int number)
    {
        int nextScale = Math.max(1, Math.min(4, requestedScale));
        if (nextScale != scale)
        {
            scale = nextScale;
            int side = CELL * scale;
            size = new Dimension(side, side);
            sizeWithBadge = new Dimension(side + BADGE * scale, side);
        }

        // Scale just the visible frame instead of keeping an enlarged copy of the entire strip.
        Graphics2D g = (Graphics2D) graphics.create();
        try
        {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            int width = CELL * scale;
            int x = frame * CELL;
            int y = row * CELL;
            g.drawImage(source, 0, 0, width, width, x, y, x + CELL, y + CELL, null);
            if (number > 0)
            {
                int badge = BADGE * scale;
                int from = (number - 1) * BADGE;
                g.drawImage(COUNTS, width, width - badge, width + badge, width,
                    from, 0, from + BADGE, BADGE, null);
            }
        }
        finally
        {
            g.dispose();
        }
        return number > 0 ? sizeWithBadge : size;
    }
}
