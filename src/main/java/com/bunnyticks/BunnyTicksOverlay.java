package com.bunnyticks;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.util.ImageUtil;

final class BunnyTicksOverlay extends Overlay
{
    private static final int CELL = 40;
    private static final int BADGE = 12;
    private static final BufferedImage HOPS = ImageUtil.loadImageResource(BunnyTicksOverlay.class, "hops.png");
    private static final BufferedImage COUNTS = ImageUtil.loadImageResource(BunnyTicksOverlay.class, "counts.png");

    private final BunnyTicksPlugin plugin;
    private final BunnyTicksConfig config;
    private int scale;
    private Dimension size;
    private Dimension sizeWithBadge;
    private BufferedImage hops;
    private BufferedImage counts;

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
        BunnyTicksPlugin.Beat beat = plugin.currentBeat();
        if (beat == null)
        {
            return null;
        }

        int number = config.showCount() ? beat.number(config.cycle()) : 0;
        return paintFrame(graphics, beat.frame(System.nanoTime()), config.scale(), config.sparkles(), number);
    }

    // A fixed transparent cell keeps the drag target still during the hop.
    Dimension paintFrame(Graphics2D graphics, int frame, int requestedScale, boolean sparkles, int number)
    {
        int nextScale = Math.max(1, Math.min(4, requestedScale));
        if (nextScale != scale)
        {
            hops = enlarge(HOPS, nextScale);
            counts = enlarge(COUNTS, nextScale);
            scale = nextScale;
            int side = CELL * scale;
            size = new Dimension(side, side);
            sizeWithBadge = new Dimension(side + BADGE * scale, side);
        }
        BunnyTicksConfig.Pet pet = config.pet();
        int width = CELL * scale;
        int x = frame * width;
        // The upper five rows are plain sprites. The lower five include sparkles.
        int y = (pet.ordinal() + (sparkles ? 5 : 0)) * width;
        graphics.drawImage(hops, 0, 0, width, width, x, y, x + width, y + width, null);
        if (number > 0)
        {
            int badge = BADGE * scale;
            int from = (number - 1) * badge;
            graphics.drawImage(counts, width, width - badge, width + badge, width,
                from, 0, from + badge, badge, null);
        }
        return number > 0 ? sizeWithBadge : size;
    }

    // Only rescale when the size setting changes. Never smooth the pixel edges.
    private static BufferedImage enlarge(BufferedImage source, int factor)
    {
        if (factor == 1)
        {
            return source;
        }
        BufferedImage result = new BufferedImage(source.getWidth() * factor,
            source.getHeight() * factor, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = result.createGraphics();
        try
        {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.drawImage(source, 0, 0, result.getWidth(), result.getHeight(), null);
        }
        finally
        {
            graphics.dispose();
        }
        return result;
    }
}
