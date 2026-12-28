/* SPDX-License-Identifier: LGPL-3.0-only */
package org.valkyrienskies.mcvr;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets="org.valkyrienskies.core.impl.shadow.FN$d", remap=false)
abstract class PhysicsTick {}
