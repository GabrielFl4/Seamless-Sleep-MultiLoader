package net.aqualoco.sec.mixin;

import net.aqualoco.sec.platform.Services;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

// Gates optional compat mixins so the base config stays loadable without external mods on the classpath.
public final class SeamlessSleepMixinPlugin implements IMixinConfigPlugin {

    private static final String BETTER_CLOUDS_MOD_ID = "betterclouds";
    private static final String BETTER_CLOUDS_LEGACY_MIXIN = "net.aqualoco.sec.mixin.client.compat.BetterCloudsLegacyRendererSleepAccelerationMixin";
    private static final Set<String> BETTER_CLOUDS_MIXINS = Set.of(
            "net.aqualoco.sec.mixin.client.compat.BetterCloudsRendererSleepAccelerationMixin",
            "net.aqualoco.sec.mixin.client.compat.BetterCloudsGeneratorSleepAccelerationMixin"
    );

    private boolean betterCloudsAvailable;
    private boolean betterCloudsHasTimeSource;

    @Override
    public void onLoad(String mixinPackage) {
        betterCloudsAvailable = isBetterCloudsPresent();
        betterCloudsHasTimeSource = betterCloudsAvailable && getClass().getClassLoader()
                .getResource("com/qendolin/betterclouds/config/Config$TimeSource.class") != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (BETTER_CLOUDS_LEGACY_MIXIN.equals(mixinClassName)) {
            return betterCloudsAvailable && !betterCloudsHasTimeSource;
        }
        if (BETTER_CLOUDS_MIXINS.contains(mixinClassName)) {
            return betterCloudsHasTimeSource;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    private boolean isBetterCloudsPresent() {
        try {
            return Services.PLATFORM.isModLoaded(BETTER_CLOUDS_MOD_ID);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
