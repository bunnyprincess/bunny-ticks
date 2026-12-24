package com.bunnyticks;

import com.bunnyticks.BunnyTicksPlugin.Beat;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.function.LongSupplier;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.eventbus.EventBus;

/** Offline tests only. No game process or account is required. */
final class AutoChecks implements BunnyTicksConfig
{
    static final long SECOND = 1_000_000_000L;
    private int delay = 60;
    private SleepMode mode = SleepMode.AUTO;
    private Pet selected = Pet.DOG;
    private long xp = 2_345_678_901L;
    @Override public SleepMode sleepMode() { return mode; }
    @Override public int sleepAfter() { return delay; }
    @Override public Pet pet() { return selected; }
    @Override public int scale() { return 1; }

    static Client client(LongSupplier total)
    {
        return (Client) Proxy.newProxyInstance(Client.class.getClassLoader(), new Class<?>[]{Client.class},
            (proxy, method, args) -> {
                if (!method.getName().equals("getOverallExperience")) throw new AssertionError(method.getName());
                return total.getAsLong();
            });
    }

    static void require(boolean pass, String why)
    {
        if (!pass) throw new AssertionError(why);
    }

    static int[] pixels(BunnyTicksOverlay overlay, long now)
    {
        BufferedImage img = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        try
        {
            require(overlay.renderAt(g, now) != null, "Missing pet");
        }
        finally { g.dispose(); }
        return img.getRGB(0, 0, 40, 40, null, 0, 40);
    }

    private void verifyTime()
    {
        require(new BunnyTicksConfig(){}.sleepAfter() == 60, "Default delay");
        Beat idle = new Beat(0, null, xp);
        for (int i=1; i<=100; ++i)
        {
            idle = new Beat(i * 600_000_000L, idle, xp);
        }
        require(!idle.sleeping(this, 60 * SECOND - 1), "Early sleep");
        require(idle.sleeping(this, 60 * SECOND), "60s timeout");
        Beat lower = new Beat(61 * SECOND, idle, xp - 5);
        require(lower.sleeping(this, 61 * SECOND), "XP decrease woke the pet");
        Beat gain = new Beat(62 * SECOND, idle, xp + 1);
        require(!gain.sleeping(this, 62 * SECOND), "One XP must wake the pet");
        require(!gain.sleeping(this, 122 * SECOND - 1), "No delay after waking");
        require(gain.sleeping(this, 122 * SECOND), "Second nap");
        Beat refreshed = new Beat(110 * SECOND, gain, xp + 2);
        require(!refreshed.sleeping(this, 122 * SECOND), "Gain during hop did not reset delay");
        for(int seconds : new int[]{1,5,30,60,300,3600})
        {
            delay=seconds;
            long timeout=(110L + seconds) * SECOND;
            require(!refreshed.sleeping(this,timeout - 1) && refreshed.sleeping(this,timeout), "Delay "+seconds);
        }
        mode=SleepMode.OFF;
        require(!idle.sleeping(this,7200L*SECOND),"Off fell asleep");
        mode=SleepMode.ON;
        require(gain.sleeping(this,62*SECOND),"On woke up");
        mode=SleepMode.AUTO;
    }

    private void verifyEventBus()
    {
        BunnyTicksPlugin p=new BunnyTicksPlugin();
        p.client=client(()->xp);
        EventBus bus=new EventBus(e->{throw new AssertionError(e);});
        bus.register(p);
        try
        {
            delay=5;
            for (Pet pet : Pet.values())
            {
                selected=pet;
                BunnyTicksOverlay overlay = new BunnyTicksOverlay(p, this);
                BunnyTicksOverlay reference = new BunnyTicksOverlay(p, this);
                GameStateChanged change = new GameStateChanged();
                change.setGameState(GameState.LOGIN_SCREEN);
                bus.post(change);
                require(p.currentBeat()==null,"Logout failed");
                change.setGameState(GameState.LOGGED_IN);
                bus.post(change);
                bus.post(new GameTick());
                long after = System.nanoTime()+6*SECOND;
                require(p.currentBeat().sleeping(this,after),"Auto did not nap");
                int[] nap = pixels(overlay,after);
                mode = SleepMode.ON;
                require(Arrays.equals(nap, pixels(reference,after)), "Auto used wrong sleep pose");
                mode = SleepMode.AUTO;
                change.setGameState(GameState.LOADING);
                bus.post(change);
                change.setGameState(GameState.LOGGED_IN);
                bus.post(change);
                bus.post(new GameTick());
                require(p.currentBeat().sleeping(this,after), "Travel or idle tick woke pet");
                ++xp;
                long before=System.nanoTime();
                bus.post(new GameTick());
                require(!p.currentBeat().sleeping(this,before+SECOND),"XP did not wake pet");
                int[] awake=pixels(overlay,before);
                mode=SleepMode.OFF;
                require(Arrays.equals(awake,pixels(reference,before)), "First wake tick missed");
                require(!Arrays.equals(awake,nap),"Sleep and hop identical");
                require(p.currentBeat().number(4)==3,"Auto changed the tick count");
                mode=SleepMode.AUTO;
            }
        }
        finally {bus.unregister(p);}
    }

    static void run()
    {
        AutoChecks test=new AutoChecks();
        test.verifyTime();
        test.verifyEventBus();
        System.out.println("Auto verified for all six pets: Off/On/Auto, 1-3600 seconds, XP wake, idle, resets, tick count and region loads.");
    }
}
