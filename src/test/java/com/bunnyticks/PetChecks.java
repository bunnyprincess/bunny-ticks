package com.bunnyticks;

import com.bunnyticks.BunnyTicksConfig.Pet;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.events.GameTick;
import net.runelite.client.util.ImageUtil;

final class PetChecks implements BunnyTicksConfig
{
    private Pet selected = Pet.BUNNY;

    @Override
    public Pet pet()
    {
        return selected;
    }

    static void run()
    {
        PetChecks settings = new PetChecks();
        BunnyTicksConfig defaults = new BunnyTicksConfig() {};
        if (defaults.pet() != Pet.BUNNY || Pet.values().length != 6)
        {
            throw new AssertionError("Unexpected pet selection or default");
        }

        BufferedImage sheet = ImageUtil.loadImageResource(BunnyTicksOverlay.class, "hops.png");
        BunnyTicksPlugin plugin = BunnyTicksCheck.createPlugin();
        BunnyTicksOverlay overlay = new BunnyTicksOverlay(plugin, settings);
        for (int scale = 1; scale <= 4; scale++)
        {
            int side = 40 * scale;
            for (boolean effects : new boolean[]{false, true})
            {
                for (int frame = 0; frame < 13; frame++)
                {
                    plugin.onGameTick(new GameTick());
                    BunnyTicksPlugin.Beat beat = plugin.currentBeat();
                    int number = (frame + 1) % 13;
                    int width = side + (number == 0 ? 0 : 12 * scale);
                    Set<Integer> sprites = new HashSet<>();
                    for (Pet pet : Pet.values())
                    {
                        settings.selected = pet;
                        BufferedImage image = new BufferedImage(width, side, BufferedImage.TYPE_INT_ARGB);
                        Graphics2D g = image.createGraphics();
                        try
                        {
                            Dimension size = overlay.paintFrame(g, frame, scale, effects, number);
                            if (size.width != width || size.height != side)
                            {
                                throw new AssertionError("Wrong overlay bounds for " + pet);
                            }
                        }
                        finally
                        {
                            g.dispose();
                        }

                        int[] pixels = image.getRGB(0, 0, side, side, null, 0, side);
                        int sourceY = (pet.ordinal() + (effects ? Pet.values().length : 0)) * 40;
                        for (int y = 0; y < side; y++)
                        {
                            for (int x = 0; x < side; x++)
                            {
                                int expected = sheet.getRGB(frame * 40 + x / scale, sourceY + y / scale);
                                int actual = pixels[y * side + x];
                                // Java2D can round colour channels in the translucent shadow.
                                if ((expected >>> 24) != (actual >>> 24) || ((expected >>> 24) == 255 && expected != actual))
                                {
                                    throw new AssertionError("Wrong sprite for " + pet + " at frame " + frame);
                                }
                            }
                        }
                        sprites.add(Arrays.hashCode(pixels));
                        if (plugin.currentBeat() != beat)
                        {
                            throw new AssertionError("Changing skins restarted a tick");
                        }
                    }
                    if (sprites.size() != Pet.values().length)
                    {
                        throw new AssertionError("Missing or duplicated pet");
                    }
                }
            }
        }
    }
}
