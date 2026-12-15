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
@Mixin(targets = "com.qendolin.betterclouds.clouds.ChunkedGenerator", remap = false)
public abstract class BetterCloudsGeneratorSleepAccelerationMixin {

    @Shadow
    private long lastCloudTicks;

    @Shadow
    private float lastTickIncrement;

    @Unique
    private ClientLevel seamlesssleep$lastLevel;

    @Inject(
            method = "update(Lorg/joml/Vector3d;JIFLcom/qendolin/betterclouds/config/Config;F)V",
            at = @At("TAIL"),
            remap = false
    )
    private void seamlesssleep$skipExtraInterpolation(Vector3d camera, long cloudTicks, int rendererTicks, float tickDelta,
                                                       @Coerce Object options, float cloudiness, CallbackInfo ci) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != seamlesssleep$lastLevel || SeamlessSleepClientState.SLEEP_ANIMATION.isActiveForWorld(Level.OVERWORLD.identifier())) {
            seamlesssleep$lastLevel = level;
            this.lastCloudTicks = cloudTicks;
            this.lastTickIncrement = 1.0F;
        }
    }
}
