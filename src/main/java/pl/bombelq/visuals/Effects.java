package pl.bombelq.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;

public class Effects {
    private static final Random R = new Random();
    private static final DustParticleEffect PURPLE = new DustParticleEffect(0xA020F0, 1.6f);
    private static final DustParticleEffect PINK = new DustParticleEffect(0xFF66CC, 1.0f);
    private static final Map<PlayerEntity, Integer> hit = new HashMap<>();
    private static Vec3d spiral;
    private static int spiralAge;
    public static int kills;

    public static void onAttack(PlayerEntity target) { hit.put(target, 100); }

    public static void reset() { hit.clear(); spiral = null; }

    public static void tick(MinecraftClient mc) {
        Iterator<Map.Entry<PlayerEntity, Integer>> it = hit.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<PlayerEntity, Integer> e = it.next();
            PlayerEntity p = e.getKey();
            if (p.isDead() || p.getHealth() <= 0) {
                kills++;
                play(mc.world, new Vec3d(p.getX(), p.getY(), p.getZ()));
                it.remove();
            } else if (e.getValue() <= 0) {
                it.remove();
            } else {
                e.setValue(e.getValue() - 1);
            }
        }
        if (spiral != null) {
            for (int i = 0; i < 4; i++) {
                double a = spiralAge * 0.5 + i * Math.PI / 2;
                add(mc.world, ParticleTypes.SOUL_FIRE_FLAME, spiral.add(Math.cos(a), spiralAge * 0.1, Math.sin(a)), 0);
            }
            if (++spiralAge > 30) spiral = null;
        }
        trail(mc);
    }

    public static void play(ClientWorld w, Vec3d at) {
        if (Config.is("kill_lightning")) {
            double x = 0, z = 0;
            for (double y = 9; y > 0; y -= 1) {
                double nx = y <= 1 ? 0 : R.nextDouble() - 0.5, nz = y <= 1 ? 0 : R.nextDouble() - 0.5;
                for (int i = 0; i < 10; i++) {
                    double t = i / 10.0;
                    add(w, PURPLE, at.add(x + (nx - x) * t, y - t, z + (nz - z) * t), 0);
                }
                x = nx;
                z = nz;
            }
            w.playSound(at.x, at.y, at.z, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.6f, 1.2f, false);
        }
        if (Config.is("kill_explosion")) {
            add(w, ParticleTypes.EXPLOSION, at.add(0, 1, 0), 0);
            for (int i = 0; i < 60; i++) add(w, ParticleTypes.FIREWORK, at.add(0, 1, 0), 0.3);
        }
        if (Config.is("kill_hearts"))
            for (int i = 0; i < 25; i++)
                add(w, ParticleTypes.HEART, at.add(R.nextDouble() * 2 - 1, R.nextDouble() * 2, R.nextDouble() * 2 - 1), 0);
        if (Config.is("kill_totem"))
            for (int i = 0; i < 80; i++) add(w, ParticleTypes.TOTEM_OF_UNDYING, at.add(0, 1, 0), 0.6);
        if (Config.is("kill_souls")) {
            spiral = at;
            spiralAge = 0;
        }
    }

    private static void trail(MinecraftClient mc) {
        var p = mc.player;
        double dx = p.getX() - p.prevX, dz = p.getZ() - p.prevZ;
        if (dx * dx + dz * dz < 0.002) return;
        Vec3d at = new Vec3d(p.getX() - dx * 3, p.getY() + 0.2, p.getZ() - dz * 3);
        if (Config.is("trail_purple")) add(mc.world, PURPLE, at, 0);
        if (Config.is("trail_pink")) add(mc.world, PINK, at.add(0, 0.5, 0), 0);
        if (Config.is("trail_flame")) add(mc.world, ParticleTypes.FLAME, at, 0.01);
        if (Config.is("trail_stars")) add(mc.world, ParticleTypes.END_ROD, at, 0.02);
        if (Config.is("trail_hearts") && p.age % 4 == 0) add(mc.world, ParticleTypes.HEART, at, 0);
    }

    private static void add(ClientWorld w, ParticleEffect type, Vec3d p, double speed) {
        w.addParticle(type, p.x, p.y, p.z,
                (R.nextDouble() - 0.5) * speed, (R.nextDouble() - 0.5) * speed, (R.nextDouble() - 0.5) * speed);
    }
}
