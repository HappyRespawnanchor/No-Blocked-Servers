package dev.architectury.com.happyrespawnanchor.noblockedservers.mixin;

import dev.architectury.com.happyrespawnanchor.noblockedservers.AlwaysAllowAddressCheck;
import net.minecraft.client.multiplayer.resolver.AddressCheck;
import net.minecraft.client.multiplayer.resolver.ServerNameResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerNameResolver.class)
public abstract class ServerNameResolverMixin {
    @Redirect(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/resolver/AddressCheck;createFromService()Lnet/minecraft/client/multiplayer/resolver/AddressCheck;"
            )
    )
    private static AddressCheck redirectCreateFromService() {
        return AlwaysAllowAddressCheck.INSTANCE;
    }
}
