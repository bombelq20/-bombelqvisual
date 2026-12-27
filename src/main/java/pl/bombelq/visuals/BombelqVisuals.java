package pl.bombelq.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class BombelqVisuals implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        Spotify.start();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Menu bombelqvisuals", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "bombelqvisuals"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null || mc.world == null) {
                Effects.reset();
                return;
            }
            while (open.wasPressed()) mc.setScreen(new MenuScreen());
            if (!mc.isPaused()) Effects.tick(mc);
        });

        HudRenderCallback.EVENT.register((ctx, tick) -> Hud.render(ctx));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && entity instanceof PlayerEntity target) Effects.onAttack(target);
            return ActionResult.PASS;
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer instanceof PlayerEntityRenderer r) helper.register(new Cosmetics(r));
        });
    }
}
