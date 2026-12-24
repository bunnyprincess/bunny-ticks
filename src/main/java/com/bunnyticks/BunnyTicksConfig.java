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
        BEE("Bee"),
        DOG("Dog");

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
        description = "Pick your little tick buddy.",
        position = 0
    )
    default Pet pet()
    {
        return Pet.BUNNY;
    }

    enum SleepMode
    {
        OFF("Off"),
        ON("On"),
        AUTO("Auto");

        private final String label;

        SleepMode(String label)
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
        keyName = "sleepMode",
        name = "Sleep mode",
        description = "Off keeps them hopping. On is nap time. Auto lets them nap until you gain XP again ^-^",
        position = 1
    )
    default SleepMode sleepMode()
    {
        return SleepMode.OFF;
    }

    @Range(min = 1, max = 3600)
    @ConfigItem(
        keyName = "sleepAfter",
        name = "Sleep after (seconds)",
        description = "In Auto, how long can you go without gaining XP before your pet falls asleep?",
        position = 2
    )
    default int sleepAfter()
    {
        return 60;
    }

    @Range(min = 1, max = 4)
    @ConfigItem(
        keyName = "scale",
        name = "Pet size",
        description = "1 is the tiniest and 4 is the biggest.",
        position = 3
    )
    default int scale()
    {
        return 2;
    }

    @ConfigItem(
        keyName = "sparkles",
        name = "Heart and sparkles",
        description = "A little heart and sparkles when your pet hops.",
        position = 4
    )
    default boolean sparkles()
    {
        return true;
    }

    @ConfigItem(
        keyName = "showCount",
        name = "Show tick number",
        description = "Show the tick number beside your pet.",
        position = 5
    )
    default boolean showCount()
    {
        return false;
    }

    @Range(min = 2, max = 12)
    @ConfigItem(
        keyName = "cycle",
        name = "Ticks per cycle",
        description = "How high to count before going back to 1.",
        position = 6
    )
    default int cycle()
    {
        return 4;
    }
}
