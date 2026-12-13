package pl.gazikclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class GazikMenuScreen extends Screen {
    public GazikMenuScreen() { super(Text.literal("GazikClient")); }

    @Override
    protected void init() {
        int left = this.width / 2 - 110;
        int top = this.height / 2 - 92;
        addToggle("Low Fire", () -> ClientConfig.get().lowFire, v -> ClientConfig.get().lowFire = v, left, top);
        addToggle("Low Shield", () -> ClientConfig.get().lowShield, v -> ClientConfig.get().lowShield = v, left, top + 26);
        addToggle("FPS Counter", () -> ClientConfig.get().showFps, v -> ClientConfig.get().showFps = v, left, top + 52);
        addToggle("Coordinates", () -> ClientConfig.get().showCoords, v -> ClientConfig.get().showCoords = v, left, top + 78);
        addToggle("Keystrokes", () -> ClientConfig.get().showKeystrokes, v -> ClientConfig.get().showKeystrokes = v, left, top + 104);
        addToggle("Toggle Sprint", () -> ClientConfig.get().toggleSprint, v -> ClientConfig.get().toggleSprint = v, left, top + 130);
        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), b -> close())
            .dimensions(left, top + 164, 220, 20).build());
    }

    private void addToggle(String name, java.util.function.Supplier<Boolean> get,
                           java.util.function.Consumer<Boolean> set, int x, int y) {
        ButtonWidget button = ButtonWidget.builder(label(name, get.get()), b -> {
            set.accept(!get.get());
            ClientConfig.save();
            b.setMessage(label(name, get.get()));
        }).dimensions(x, y, 220, 20).build();
        addDrawableChild(button);
    }

    private Text label(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "§aWŁ." : "§cWYŁ."));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "§cGAZIKCLIENT §8/ §fMOD MENU",
            width / 2, height / 2 - 118, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Menu otwierane klawiszem RIGHT SHIFT",
            width / 2, height / 2 + 101, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
