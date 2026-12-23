package dev.architectury.com.happyrespawnanchor.noblockedservers;

import net.minecraft.client.multiplayer.resolver.AddressCheck;
import net.minecraft.client.multiplayer.resolver.ResolvedServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public final class AlwaysAllowAddressCheck implements AddressCheck {
    public static final AddressCheck INSTANCE = new AlwaysAllowAddressCheck();

    private AlwaysAllowAddressCheck() {
    }

    @Override
    public boolean isAllowed(ResolvedServerAddress address) {
        return true;
    }

    @Override
    public boolean isAllowed(ServerAddress address) {
        return true;
    }
}
