package net.aqualoco.sec;

import net.aqualoco.sec.config.SeamlessSleepClientConfigManager;
import net.aqualoco.sec.config.SeamlessSleepServerConfigManager;
import net.aqualoco.sec.network.SleepAnimationNetworking;
import net.aqualoco.sec.registry.ModBlocks;

// Common bootstrap that wires configs, networking, and shared registries.
public final class SeamlessSleepCommon {

    private SeamlessSleepCommon() {
    }

    public static void init() {
        SeamlessSleepClientConfigManager.init();
        SeamlessSleepServerConfigManager.init();
        SleepAnimationNetworking.initCommon();
        ModBlocks.registerModBlocks();
        Constants.info("Initialized common systems. Sleep animation, configs, payloads, and shared block definitions are ready.");
    }
}
