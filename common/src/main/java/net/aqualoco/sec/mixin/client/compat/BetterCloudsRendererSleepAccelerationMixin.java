package net.aqualoco.sec.mixin.client.compat;

import net.aqualoco.sec.Constants;
import net.aqualoco.sec.client.CloudAccelerationController;
import net.aqualoco.sec.client.SeamlessSleepClientState;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

// Reuses the vanilla sleep acceleration curve for Better Clouds by overriding the custom renderer time inputs.
@Pseudo
@Mixin(targets = "com.qendolin.betterclouds.clouds.Renderer", remap = false)
public abstract class BetterCloudsRendererSleepAccelerationMixin {

    @Shadow
    private ClientLevel world;

    @Unique
    private static boolean seamlesssleep$loggedHookOnce;

    @Unique
    private final CloudAccelerationController seamlesssleep$cloudController = new CloudAccelerationController("Better Clouds");

    @Unique
    private boolean seamlesssleep$usesWorldClock;

    @Unique
    private float seamlesssleep$preparedExtraTicks;

    @Inject(
            method = "getCloudTicks(I)J",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ClientLevel;getOverworldClockTime()J"
            ),
            remap = false
    )
    private void seamlesssleep$markWorldClock(int rendererTicks, CallbackInfoReturnable<Long> cir) {
        seamlesssleep$usesWorldClock = true;
    }

    @ModifyArgs(
            method = "prepare(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;IFLorg/joml/Vector3d;)Lcom/qendolin/betterclouds/clouds/Renderer$PrepareResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/qendolin/betterclouds/clouds/ChunkedGenerator;update(Lorg/joml/Vector3d;JIFLcom/qendolin/betterclouds/config/Config;F)V"
            ),
            remap = false
    )
    private void seamlesssleep$adjustBetterCloudsGeneratorTime(Args args) {
        if (!seamlesssleep$loggedHookOnce) {
            seamlesssleep$loggedHookOnce = true;
            Constants.debug("Better Clouds acceleration hook active: Renderer.prepare/render visual time override.");
        }

        long now = System.currentTimeMillis();
        long cloudTicks = args.get(1);
        float tickDelta = args.get(3);
        var sample = seamlesssleep$cloudController.sample(0.0F, this.world, now);
        seamlesssleep$preparedExtraTicks = sample.extraTicks();

        // The world clock already follows the sleep animation on every frame.
        if (seamlesssleep$usesWorldClock) {
            seamlesssleep$usesWorldClock = false;
            if (SeamlessSleepClientState.SLEEP_ANIMATION.isActiveForWorld(this.world.dimension().identifier())) {
                args.set(3, 0.0F);
            }
        } else if (sample.extraTicks() != 0.0F) {
            // Keep the fractional offset out of the generator's tick counter.
            args.set(1, cloudTicks + sample.wholeTicks());
            args.set(3, tickDelta + sample.partialTick());
        }

        int rendererTicks = args.get(2);
        float baseTime = rendererTicks + tickDelta;
        seamlesssleep$cloudController.logApplied(now, baseTime, baseTime + sample.extraTicks());
    }

    @ModifyArg(
            method = "render(IFLorg/joml/Vector3d;Lorg/joml/Vector3d;Lnet/minecraft/client/renderer/culling/Frustum;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/qendolin/betterclouds/clouds/Renderer;drawCoverage(FLorg/joml/Vector3d;Lorg/joml/Vector3d;Lnet/minecraft/client/renderer/culling/Frustum;Lcom/qendolin/betterclouds/clouds/fog/FogProvider$Fog;)V"
            ),
            index = 0,
            remap = false
    )
    private float seamlesssleep$adjustBetterCloudsCoverageTime(float originalTime) {
        return originalTime + seamlesssleep$preparedExtraTicks;
    }
}
