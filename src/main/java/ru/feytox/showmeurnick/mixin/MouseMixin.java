package ru.feytox.showmeurnick.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.feytox.showmeurnick.client.ShowMeUrNickClient;

@Mixin(MouseHandler.class)
public class MouseMixin {
    @Inject(method = "onButton", at = @At("RETURN"))
    private void showYourself$onButton(long window, MouseButtonInfo input, int action, CallbackInfo ci) {
        InputConstants.Key button = InputConstants.Type.MOUSE.getOrCreate(input.button());
        if (Minecraft.getInstance().options.keyUse.matches(button)) {
            ShowMeUrNickClient.showNick();
        }
    }
}
