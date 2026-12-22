package zone.moddev.mc.mineralogy.mixin;

import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zone.moddev.mc.mineralogy.patching.LegacyWorldDataHook;

/** Installs pre-flattening mappings before vanilla upgrades the selected save. */
@Mixin(LevelStorageSource.LevelStorageAccess.class)
abstract class LevelStorageAccessMixin {
    @Inject(method = "getUnfixedDataTag", at = @At("HEAD"))
    private void mineralogy$captureSelectedLegacySave(boolean useFallback,
            CallbackInfoReturnable<Dynamic<?>> callback) {
        LevelStorageSource.LevelStorageAccess access =
                (LevelStorageSource.LevelStorageAccess)(Object)this;
        LegacyWorldDataHook.captureLegacyLevelData(access, access.getLevelDirectory());
    }
}
