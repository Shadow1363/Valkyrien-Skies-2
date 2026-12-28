#!/bin/sh
set -eu
cd "$(dirname "$0")"
: "${MCVR_MIXIN_JAR:?Set MCVR_MIXIN_JAR to the Sponge Mixin compile dependency}"
mkdir -p build/classes
asm=${MCVR_ASM_CP:-$(find "$HOME/.gradle/caches/modules-2/files-2.1/org.ow2.asm/asm/9.10.1" "$HOME/.gradle/caches/modules-2/files-2.1/org.ow2.asm/asm-tree/9.10.1" -name "*-9.10.1.jar" | paste -sd : -)}
javac --release 17 -proc:none -cp "$MCVR_MIXIN_JAR:$asm" -d build/classes src/*.java
jar cf build/mcvr-vs2.jar -C build/classes org -C resources fabric.mod.json -C resources mcvr-vs2.mixins.json -C .. LICENSE
