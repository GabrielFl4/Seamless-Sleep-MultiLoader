package net.aqualoco.sec.mixin.client.compat;

import net.aqualoco.sec.Constants;
import net.aqualoco.sec.client.BetterCloudsClockAccess;
import net.aqualoco.sec.client.BetterCloudsSleepTimeAccess;
import net.aqualoco.sec.client.CloudAccelerationController;
import net.aqualoco.sec.client.SeamlessSleepClientState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

// Reuses the vanilla sleep acceleration curve for Better Clouds by overriding the custom renderer time inputs.
@Pseudo
@Mixin(targets = "com.qendolin.betterclouds.rendering.CloudRenderer", remap = false)
public abstract class BetterCloudsRendererSleepAccelerationMixin implements BetterCloudsSleepTimeAccess {

    @Unique
    private static final int seamlesssleep$windPeriod = 320000;

    @Unique
    private static boolean seamlesssleep$loggedHookOnce;

    @Unique
    private final CloudAccelerationController seamlesssleep$cloudController = new CloudAccelerationController("Better Clouds");

    @Unique
    private float seamlesssleep$preparedExtraTicks;

    @ModifyArgs(
            method = "updateGenerator(Lorg/joml/Vector3d;JJF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/qendolin/betterclouds/generator/ChunkedGenerator;update(Lorg/joml/Vector3d;JJFLcom/qendolin/betterclouds/config/Config;F)V"
            ),
            remap = false
    )
    private void seamlesssleep$adjustBetterCloudsGeneratorTime(Args args) {
        if (!seamlesssleep$loggedHookOnce) {
            seamlesssleep$loggedHookOnce = true;
            Constants.debug("Better Clouds acceleration hook active: CloudRenderer.updateGenerator and renderer visual time override.");
        }

        long now = System.currentTimeMillis();
        long cloudTicks = args.get(1);
        float tickDelta = args.get(3);
        BetterCloudsClockAccess config = args.get(4);
        var sample = seamlesssleep$cloudController.sample(0.0F, Minecraft.getInstance().level, now);
        if (config.seamlesssleep$usesWorldClock()) {
            // The world clock already gives us the time for this frame.
            boolean sleeping = SeamlessSleepClientState.SLEEP_ANIMATION.isActiveForWorld(Level.OVERWORLD.identifier());
            seamlesssleep$preparedExtraTicks = sleeping ? -tickDelta : 0.0F;
            if (sleeping) {
                args.set(3, 0.0F);
            }
            return;
        }

        // Leave the client tick counter alone. It tells the generator when a tick actually passed.
        long adjustedTicks = cloudTicks + sample.wholeTicks();
        args.set(1, adjustedTicks);
        args.set(3, tickDelta + sample.partialTick());

        // Better Clouds wraps the wind timer separately from the path.
        int windTicks = Math.floorMod(cloudTicks, seamlesssleep$windPeriod);
        seamlesssleep$preparedExtraTicks = Math.floorMod(adjustedTicks, seamlesssleep$windPeriod) - windTicks + sample.partialTick();
        seamlesssleep$cloudController.logApplied(now, cloudTicks + tickDelta, adjustedTicks + tickDelta + sample.partialTick());
    }

    @Override
    public float seamlesssleep$getCloudPhaseOffset() {
        return seamlesssleep$preparedExtraTicks;
    }
}
