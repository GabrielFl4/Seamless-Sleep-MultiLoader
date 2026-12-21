package net.aqualoco.sec.mixin.client.compat;

import net.aqualoco.sec.client.BetterCloudsClockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Check which clock Better Clouds actually read. Two clocks can show the same time.
@Pseudo
@Mixin(targets = "com.qendolin.betterclouds.config.Config", remap = false)
public abstract class BetterCloudsClockMixin implements BetterCloudsClockAccess {

    @Unique
    private boolean seamlesssleep$worldClock;

    @Inject(method = "getCloudTicks(Lnet/minecraft/client/Minecraft;J)J", at = @At("HEAD"), remap = false)
    private void seamlesssleep$resetClockSource(CallbackInfoReturnable<Long> cir) {
        this.seamlesssleep$worldClock = false;
    }

    @Inject(
            method = "getCloudTicks(Lnet/minecraft/client/Minecraft;J)J",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;getDefaultClockTime()J"
            ),
            remap = false
    )
    private void seamlesssleep$markWorldClock(CallbackInfoReturnable<Long> cir) {
        this.seamlesssleep$worldClock = true;
    }

    @Override
    public boolean seamlesssleep$usesWorldClock() {
        return this.seamlesssleep$worldClock;
    }
}
