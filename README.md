# Bunny Ticks

By **littlebunny**

A visual metronome for RuneLite. Your chosen pixel pet hops once per game tick. **Takeoff marks the tick.** Each hop finishes in about 0.4 seconds. Your pet then sits still until RuneLite reports the next tick.

![The five available skins hopping side by side for comparison](Bunny-Ticks.gif)

The preview shows the five skins together so you can compare them. In RuneLite, you see one pet at a time.

The preview loops every 600 milliseconds. In the game, each hop starts with a RuneLite `GameTick` event. If a tick is delayed, your pet waits.

## Using the overlay

With the plugin loaded, enable **Bunny Ticks** in RuneLite's plugin list. Open the settings cog and select a skin under **Pets**. RuneLite remembers your choice for the current profile. Changing skins keeps the counter and position. Your pet appears near the top left after the first tick. Hold **Alt** and drag it to move it.

| Setting | Default | Effect |
| --- | --- | --- |
| Pets | Bunny | Choose Bunny, Bear, Snail, Penguin or Bee. |
| Pet size | 2 | Choose 40, 80, 120 or 160 pixels. |
| Heart and sparkles | On | Show a heart and two sparkles at takeoff. |
| Show tick number | Off | Display a small numbered badge next to your pet. |
| Ticks per cycle | 4 | Count from 1 to a chosen number between 2 and 12, then repeat. |

Changing the count length keeps the same hopping rhythm. The count resets on login, world hop or reconnect and continues across ordinary map loads.

## Development

The project targets Java 11 and uses the [RuneLite plugin template](https://github.com/runelite/example-plugin) layout. With Gradle and a compatible JDK installed, run these commands from the project folder.

- `gradle check` runs the offline checks for tick events, timing, resets, number badges and all five skins at every size.
- `gradle run` starts RuneLite in developer mode with the plugin loaded. See [RuneLite's Jagex account guide](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts) for sign-in instructions.

The overlay uses bundled pixel art and listens for game ticks and game state changes. It makes no network requests and sends no game inputs.
