package com.autojr.event;

import com.autojr.config.JRConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Listens for damage on the local player and schedules a jump reset.
 *
 * Design decisions:
 * ─ Delay is measured with System.nanoTime() (monotonic, nanosecond resolution).
 * ─ AtomicBoolean + AtomicLong prevent duplicate scheduling for the same hit.
 * ─ The actual key-press is applied on the next CLIENT TICK after the deadline
 *   passes, because Minecraft processes input once per tick (≈50 ms). A 4–10 ms
 *   delay therefore fires on the very next tick — that is intentional and
 *   documented in the README.
 */
public class DamageEventHandler {

    private static final Random  RANDOM    = new Random();
    private static final long    NANOS_PER_MS = 1_000_000L;

    /** true  → a jump is pending, do not schedule another */
    private final AtomicBoolean jumpPending   = new AtomicBoolean(false);
    /** nanosecond deadline after which the jump may fire */
    private final AtomicLong    jumpDeadline  = new AtomicLong(0L);

    // ── Damage detection ─────────────────────────────────────────────────────

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!JRConfig.isEnabled()) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        // Only react to damage on the local player
        if (event.entity != mc.thePlayer) return;

        // Don't stack jump attempts
        if (jumpPending.get()) return;

        // Activation chance check
        if (RANDOM.nextDouble() * 100.0 >= JRConfig.getChance()) return;

        // Select a random delay in [minDelay, maxDelay] ms
        int min   = JRConfig.getMinDelay();
        int max   = JRConfig.getMaxDelay();
        int delay = (min == max) ? min : min + RANDOM.nextInt(max - min + 1);

        long deadlineNanos = System.nanoTime() + (long) delay * NANOS_PER_MS;
        jumpDeadline.set(deadlineNanos);
        jumpPending.set(true);
    }

    // ── Jump execution (client tick) ──────────────────────────────────────────

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        // Only process at the START of each tick, not the END
        if (event.phase != TickEvent.Phase.START) return;
        if (!jumpPending.get()) return;
        if (System.nanoTime() < jumpDeadline.get()) return;

        // Clear the pending flag first — prevents any re-entry
        jumpPending.set(false);

        Minecraft mc = Minecraft.getMinecraft();
        EntityClientPlayerMP player = mc.thePlayer;
        if (player == null) return;

        // Only jump if the player is on the ground
        if (!player.onGround) return;

        // Trigger the jump exactly as if the player pressed Space
        player.jump();
    }
}
