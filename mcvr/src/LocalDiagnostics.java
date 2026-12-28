/* SPDX-License-Identifier: LGPL-3.0-only */
package org.valkyrienskies.mcvr;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// VS 2.4.11's integrated-server HUD calls KrunchDebug even on dummy physics.
@Mixin(targets="org.valkyrienskies.core.impl.shadow.FQ", remap=false)
abstract class LocalDiagnostics {
    @Inject(method="getLoadedVoxelChunks()I", at=@At("HEAD"), cancellable=true, require=1)
    private void mcvrNoNativeVoxels(CallbackInfoReturnable<Integer> ci) {
        ci.setReturnValue(0);
    }
}
