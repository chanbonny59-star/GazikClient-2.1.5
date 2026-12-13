package pl.gazikclient;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class GazikClientMod implements ClientModInitializer {
    public static KeyBinding MENU_KEY;
    public static KeyBinding MENU_KEY_LEFT;
    private static boolean rightShiftWasDown = false;
    private static boolean leftShiftWasDown = false;

    @Override
    public void onInitializeClient() {
        ClientConfig.load();
        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.gazikclient.menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            KeyBinding.MISC_CATEGORY
        ));
        MENU_KEY_LEFT = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.gazikclient.menu_left",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_SHIFT,
            KeyBinding.MISC_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean openMenu = false;
            while (MENU_KEY.wasPressed()) openMenu = !openMenu;
            while (MENU_KEY_LEFT.wasPressed()) openMenu = !openMenu;

            // Fallback polling: works even if a key event is missed by the keybinding queue.
            if (client.getWindow() != null) {
                long handle = client.getWindow().getHandle();
                boolean rightDown = org.lwjgl.glfw.GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
                boolean leftDown = org.lwjgl.glfw.GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS;
                if (rightDown && !rightShiftWasDown) openMenu = !openMenu;
                if (leftDown && !leftShiftWasDown) openMenu = !openMenu;
                rightShiftWasDown = rightDown;
                leftShiftWasDown = leftDown;
            }
            if (openMenu) {
                if (client.currentScreen == null) client.setScreen(new GazikMenuScreen());
                else if (client.currentScreen instanceof GazikMenuScreen) client.setScreen(null);
            }
            if (ClientConfig.get().toggleSprint && client.player != null && client.options.forwardKey.isPressed()
                    && !client.options.sneakKey.isPressed()) {
                client.player.setSprinting(true);
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;
            ClientConfig cfg = ClientConfig.get();
            int y = 8;
            if (cfg.showFps) {
                context.drawTextWithShadow(client.textRenderer, "FPS: " + client.getCurrentFps(), 8, y, 0xFFFFFF);
                y += 11;
            }
            if (cfg.showCoords) {
                var p = client.player.getBlockPos();
                context.drawTextWithShadow(client.textRenderer,
                    "XYZ: " + p.getX() + " / " + p.getY() + " / " + p.getZ(), 8, y, 0xFFFFFF);
            }
            if (cfg.showKeystrokes) {
                int x = client.getWindow().getScaledWidth() - 74;
                int baseY = client.getWindow().getScaledHeight() - 62;
                drawKey(context, client, "W", client.options.forwardKey, x + 24, baseY);
                drawKey(context, client, "A", client.options.leftKey, x, baseY + 22);
                drawKey(context, client, "S", client.options.backKey, x + 24, baseY + 22);
                drawKey(context, client, "D", client.options.rightKey, x + 48, baseY + 22);
                drawKey(context, client, "JUMP", client.options.jumpKey, x + 8, baseY + 44);
            }
        });
    }

    private static void drawKey(net.minecraft.client.gui.DrawContext ctx, MinecraftClient client,
                                String label, KeyBinding key, int x, int y) {
        int color = key.isPressed() ? 0xAAE52E48 : 0xAA111116;
        ctx.fill(x, y, x + (label.equals("JUMP") ? 56 : 20), y + 18, color);
        ctx.drawCenteredTextWithShadow(client.textRenderer, label,
            x + (label.equals("JUMP") ? 28 : 10), y + 5, 0xFFFFFF);
    }
}
