package net.aqualoco.sec.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.clock.ServerClockManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

// We need the wake-up marker before Minecraft moves the clock.
@Mixin(ServerClockManager.ServerClockInstance.class)
public interface ServerClockInstanceAccessor {

    @Accessor("timeMarkers")
    Map<ResourceKey<ClockTimeMarker>, ClockTimeMarker> seamlesssleep$getTimeMarkers();
}
