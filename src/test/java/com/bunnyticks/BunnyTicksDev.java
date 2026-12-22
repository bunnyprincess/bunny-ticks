package com.bunnyticks;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/** Development entry point, excluded from the plugin jar. */
public final class BunnyTicksDev
{
    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception
    {
        ExternalPluginManager.loadBuiltin(BunnyTicksPlugin.class);
        RuneLite.main(args);
    }
}
