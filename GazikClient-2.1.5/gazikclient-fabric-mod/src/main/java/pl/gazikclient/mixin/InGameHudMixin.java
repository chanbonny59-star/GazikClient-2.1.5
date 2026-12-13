package pl.gazikclient.mixin;

import pl.gazikclient.ClientConfig;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void gazikclient$hideFireOverlay(net.minecraft.client.gui.DrawContext context,
                                             Identifier texture, float opacity, CallbackInfo ci) {
        if (ClientConfig.get().lowFire && texture.getPath().contains("fire")) ci.cancel();
    }
}
