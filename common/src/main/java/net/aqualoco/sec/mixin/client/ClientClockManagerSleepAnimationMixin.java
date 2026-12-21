package net.aqualoco.sec.mixin.client;

import net.aqualoco.sec.client.SeamlessSleepClientState;
import net.aqualoco.sec.sleep.ClientSleepAnimationState;
import net.minecraft.client.ClientClockManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Makes client timeline/environment clock reads follow the sleep interpolation while active.
@Mixin(ClientClockManager.ClientClockInstance.class)
public abstract class ClientClockManagerSleepAnimationMixin {

    @Inject(method = "totalTicks()J", at = @At("HEAD"), cancellable = true)
    private void seamlesssleep$overrideOverworldClockTicks(CallbackInfoReturnable<Long> cir) {
        ClientSleepAnimationState state = SeamlessSleepClientState.SLEEP_ANIMATION;
        if (!state.isActiveForWorld(Level.OVERWORLD.identifier())) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        ClientLevel world = client.level;
        if (world == null || !world.dimension().equals(Level.OVERWORLD)) {
            return;
        }

        Holder<WorldClock> clock = world.registryAccess().get(WorldClocks.OVERWORLD).orElse(null);
        if (clock != null && world.clockManager().getInstance(clock) == (Object) this) {
            cir.setReturnValue(state.getInterpolatedTime());
        }
    }
}
