package com.finderfeed.fdbosses.mixin;

import com.finderfeed.fdbosses.content.util.top_down_camera.TopDownCameraHandler;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void turnPlayer(CallbackInfo ci){
        if (TopDownCameraHandler.isActive()){
            ci.cancel();
        }
    }

}
