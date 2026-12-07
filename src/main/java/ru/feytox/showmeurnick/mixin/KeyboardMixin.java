package ru.feytox.showmeurnick.mixin;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.feytox.showmeurnick.client.ShowMeUrNickClient;

@Mixin(KeyboardHandler.class)
public class KeyboardMixin {
    @Inject(method = "keyPress", at = @At("RETURN"))
    private void showYourself$onKeyPress(long window, int action, KeyEvent input, CallbackInfo ci) {
        if (Minecraft.getInstance().options.keyUse.matches(input)) {
            ShowMeUrNickClient.showNick();
        }
    }
}
