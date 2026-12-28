# MCVR client preview for Fabric 1.20.1

This branch tracks Valkyrien Skies 2.4.11 (9a09dd2609d482948f261a02c8103c1ba44ba5c1).
The MCVR changes are a separate Fabric patch in this directory. It runs alongside
the official Fabric mod and Fabric API. MCVR loads the patch only with the matching
enabled JAR. The original mod, VS Core and Krunch binaries stay with the original
distribution. The companion contains none of them.

## Scope

Join a compatible PC server running VS 2.4.11 to test ship movement. The server
must run working Krunch physics. The patch skips local native loading and guards
the debug voxel count. Singleplayer and PS5-hosted LAN or playit.gg worlds do
not simulate ships. Avoid opening valued ship saves with this build. Keep a backup.
This preview has no console or multiplayer verification yet.

## Build and test

Use JDK 17 or newer. Set MCVR_MIXIN_JAR to the path to
net.fabricmc:sponge-mixin:0.17.4+mixin.0.8.7 and run `sh mcvr/build.sh`.
The output is `mcvr/build/mcvr-vs2.jar`. Its targets include a version-specific
VS Core class, so recheck the targets before updating the base mod.

For a disposable startup test only, run `sh mcvr/test.sh /path/to/fabric-loader-0.20.1.jar`.
Put the resulting probe JAR in a temporary Fabric instance alongside VS, Fabric API
and the patch. It exits before gameplay. Check for both "MCVR VS2 remote physics
only" and "PASS VS core and telemetry". Remove the probe before playing.
On hardware test a remote ship, disconnect, rejoin and disable the mod.
The probe cannot establish multiplayer or local physics support.

Upstream credits and license are in the repository root. MCVR modifications
are distributed under LGPL-3.0-only. This is an independent fork.

## Local world startup, preview 2

The missing Krunch thread pool throws before the default fallback begins.
The plugin routes just that missing-library exception to the existing handler
and supplies the empty VS buffer for the dummy allocator. This does not
implement local ship simulation. The probe now adds an empty dimension, runs
40 ticks with the simulation loop enabled and serializes and restores the ship pipeline. Look for "PASS restored".

The build uses ASM and ASM Tree 9.10.1 from the Gradle cache. Set MCVR_ASM_CP
to the two JAR paths separated by a colon for other layouts.

## Active fallback loop, preview 3

On local world entry VS can still submit native work after selecting dummy
physics. Skip the native submission coroutine only if its Krunch pool is absent.
The probe checks that the loop is advancing. Its log must also contain no
VS PHYSICS THREAD CRASHED lines. A live fallback loop does not simulate ships.
