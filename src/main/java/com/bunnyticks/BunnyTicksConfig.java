package com.bunnyticks;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("bunny-ticks")
public interface BunnyTicksConfig extends Config
{
    @Range(min = 1, max = 4)
    @ConfigItem(
        keyName = "scale",
        name = "Bunny size",
        description = "Each step adds 40 pixels. The default size is 80 by 80.",
        position = 0
    )
    default int scale()
    {
        return 2;
    }

    @ConfigItem(
        keyName = "sparkles",
        name = "Heart and sparkles",
        description = "Show a little heart and two sparkles at takeoff.",
        position = 1
    )
    default boolean sparkles()
    {
        return true;
    }

    @ConfigItem(
        keyName = "showCount",
        name = "Show tick number",
        description = "Count ticks in a little badge beside the bunny.",
        position = 2
    )
    default boolean showCount()
    {
        return false;
    }

    @Range(min = 2, max = 12)
    @ConfigItem(
        keyName = "cycle",
        name = "Ticks per cycle",
        description = "Restart the optional count after this many ticks. The bunny always hops once per tick.",
        position = 3
    )
    default int cycle()
    {
        return 4;
    }
}
