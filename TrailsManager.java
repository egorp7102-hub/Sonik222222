package dev.aura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.Deque;

public class TrailsManager {
    public static final Deque<Vec3d> TRAIL_POINTS = new ArrayDeque<>();
    private static int tickCounter = 0;

    public static void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            TRAIL_POINTS.clear();
            return;
        }

        if (!ModuleManager.isEnabled("trails")) {
            if (!TRAIL_POINTS.isEmpty()) TRAIL_POINTS.clear();
            return;
        }

        Vec3d pos = client.player.getPos();
        if (TRAIL_POINTS.isEmpty() || TRAIL_POINTS.peekLast().squaredDistanceTo(pos) > 0.015) {
            TRAIL_POINTS.addLast(pos.add(0, 0.12, 0));
            while (TRAIL_POINTS.size() > 45) {
                TRAIL_POINTS.removeFirst();
            }
        }

        tickCounter++;
        String style = ModuleManager.getMode("trail_visual", "Аврора");
        if (tickCounter % 2 == 0) {
            if ("Звёзды".equals(style) || "Аврора".equals(style)) {
                client.world.addParticle(ParticleTypes.END_ROD, pos.x, pos.y + 0.25, pos.z, 0, 0.02, 0);
            } else if ("Плазма".equals(style) || "Рывок".equals(style)) {
                client.world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y + 0.2, pos.z, 0, 0.01, 0);
            } else if ("Кристаллы".equals(style)) {
                client.world.addParticle(ParticleTypes.GLOW, pos.x, pos.y + 0.2, pos.z, 0, 0.01, 0);
            }
        }
    }
}
