package com.bunnyticks;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("bunny-ticks")
public interface BunnyTicksConfig extends Config
{
    enum Pet
    {
        BUNNY("Bunny"),
        BEAR("Bear"),
        SNAIL("Snail"),
        PENGUIN("Penguin"),
        BEE("Bee");

        private final String label;

        Pet(String label)
        {
            this.label = label;
        }

        @Override
        public String toString()
        {
            return label;
        }
    }

    @ConfigItem(
        keyName = "pet",
        name = "Pets",
        description = "Choose the skin for your tick counter.",
        position = 0
    )
    default Pet pet()
    {
        return Pet.BUNNY;
    }

    @Range(min = 1, max = 4)
    @ConfigItem(
        keyName = "scale",
        name = "Pet size",
        description = "Each step adds 40 pixels. The default size is 80 by 80.",
        position = 1
    )
    default int scale()
    {
        return 2;
    }

    @ConfigItem(
        keyName = "sparkles",
        name = "Heart and sparkles",
        description = "Show a little heart and two sparkles at takeoff.",
        position = 2
    )
    default boolean sparkles()
    {
        return true;
    }

    @ConfigItem(
        keyName = "showCount",
        name = "Show tick number",
        description = "Show the tick number beside your pet.",
        position = 3
    )
    default boolean showCount()
    {
        return false;
    }

    @Range(min = 2, max = 12)
    @ConfigItem(
        keyName = "cycle",
        name = "Ticks per cycle",
        description = "Restart the optional count after this many ticks. Your pet hops once per tick.",
        position = 4
    )
    default int cycle()
    {
        return 4;
    }
}
