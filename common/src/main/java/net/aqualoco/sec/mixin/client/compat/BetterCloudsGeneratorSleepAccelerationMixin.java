package net.aqualoco.sec.mixin.client.compat;

import net.aqualoco.sec.client.SeamlessSleepClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The renderer already interpolates cloud movement during sleep.
@Pseudo
@Mixin(targets = "com.qendolin.betterclouds.generator.ChunkedGenerator", remap = false)
public abstract class BetterCloudsGeneratorSleepAccelerationMixin {

    @Shadow
    private long lastCloudTicks;

    @Shadow
    private float lastTickIncrement;

    @Unique
    private ClientLevel seamlesssleep$lastLevel;

    @Unique
    private boolean seamlesssleep$wasSleeping;

    @Inject(
            method = "update(Lorg/joml/Vector3d;JJFLcom/qendolin/betterclouds/config/Config;F)V",
            at = @At("RETURN"),
            remap = false
    )
    private void seamlesssleep$skipExtraInterpolation(Vector3d camera, long cloudTicks, long clientTicks, float tickDelta,
                                                       @Coerce Object options, float cloudiness, CallbackInfo ci) {
        ClientLevel level = Minecraft.getInstance().level;
        boolean sleeping = SeamlessSleepClientState.SLEEP_ANIMATION.isActiveForWorld(Level.OVERWORLD.identifier());
        if (level != this.seamlesssleep$lastLevel || sleeping || this.seamlesssleep$wasSleeping) {
            this.seamlesssleep$lastLevel = level;
            this.seamlesssleep$wasSleeping = sleeping;
            this.lastCloudTicks = cloudTicks;
            this.lastTickIncrement = 1.0F;
        }
    }
}
