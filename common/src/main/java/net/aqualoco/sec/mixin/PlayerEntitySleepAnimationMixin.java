package net.aqualoco.sec.mixin;

import net.aqualoco.sec.sleep.SleepAnimationAccess;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Keeps the vanilla wake-up call path intact while this mod controls timing elsewhere.
@Mixin(Player.class)
public abstract class PlayerEntitySleepAnimationMixin {

    @Redirect(
            method = "tick()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;stopSleepInBed(ZZ)V"
            )
    )
    private void seamlesssleep$forwardWakeUp(Player self,
                                             boolean skipSleepTimer,
                                             boolean updateSleepingPlayers) {
        if (self.level() instanceof SleepAnimationAccess world
                && world.seamlesssleep$isSleepAnimationActive()) {
            return;
        }
        self.stopSleepInBed(skipSleepTimer, updateSleepingPlayers);
    }
}
