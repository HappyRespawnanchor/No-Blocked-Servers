package com.happyrespawnanchor.noblockedservers.mixin;

import com.mojang.patchy.BlockedServers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockedServers.class)
public abstract class ServerNameResolverMixin {
    @Inject(method = "isBlockedServerHostName", at = @At(value = "HEAD"), cancellable = true)
    private void redirectBlockedServerHostName(String server, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

}

