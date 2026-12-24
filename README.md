# Bunny Ticks

By **littlebunny**

A little pixel pet that hops once every game tick ^^ You can pick your favourite in **Pets**.

![Bunny, Bear, Snail, Penguin, Bee and Dog hopping and sleeping](Bunny-Ticks.gif)

## What's new in 1.2.0

A dog pet is now available to support you with your ticks ^^

Also, sleep mode is now available.

Choose between having sleep mode off, sleep mode on (always asleep!), or Auto.

Auto means that when you stop getting XP drops, your pet will go to sleep until you receive XP drops again.

Even if you have sleep mode on and your pet is always asleep, you can still have the tick counter show ^^.

Hope you like!

## Settings

Click the little cog next to **Bunny Ticks** in RuneLite. You can have one pet at a time and RuneLite remembers who you picked. Hold **Alt** and drag your pet wherever you like.

| Setting | Default | What it does |
| --- | --- | --- |
| Pets | Bunny | Choose Bunny, Bear, Snail, Penguin, Bee or Dog. |
| Sleep mode | Off | Off keeps them hopping. On is for a permanent nap. Auto wakes them up when you gain XP. |
| Sleep after (seconds) | 60 | How long your pet waits without XP before falling asleep in Auto. You can choose anything from 1 to 3600 seconds. |
| Pet size | 2 | Pick a size from 1 to 4 (40, 80, 120 or 160 pixels). |
| Heart and sparkles | On | A little pink heart and sparkles when your pet hops. |
| Show tick number | Off | Shows the tick number next to your pet, even when they're asleep. |
| Ticks per cycle | 4 | Pick a number from 2 to 12 to count up to before starting again at 1. |

Each hop starts on the game tick. You can change pets without losing count. Auto works even if you've hidden your XP drops.

## Development

The project targets Java 11 and uses the [RuneLite plugin template](https://github.com/runelite/example-plugin) layout.

- `gradle check` runs the offline checks for all six pets, sleep modes, XP gains and the tick counter.
- `gradle run` starts RuneLite in developer mode. See [RuneLite's Jagex account guide](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts) for sign-in instructions.
