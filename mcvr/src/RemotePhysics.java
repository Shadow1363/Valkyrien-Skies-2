/* SPDX-License-Identifier: LGPL-3.0-only */
package org.valkyrienskies.mcvr;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The PS5 client receives transforms from the server. Leave the native
// "loaded" flag false, so local servers take VS Core's unsupported path.
@Mixin(targets="org.valkyrienskies.core.impl.program.VSCoreImpl$Companion", remap=false)
abstract class RemotePhysics {
    @Inject(method="loadKrunch()V", at=@At("HEAD"), cancellable=true, require=1)
    private void mcvrRemoteOnly(CallbackInfo ci) {
        System.err.println("MCVR VS2 remote physics only");
        ci.cancel();
    }
}
