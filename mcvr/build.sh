#!/bin/sh
set -eu
cd "$(dirname "$0")"
: "${MCVR_MIXIN_JAR:?Set MCVR_MIXIN_JAR to the Sponge Mixin compile dependency}"
mkdir -p build/classes
javac --release 17 -proc:none -cp "$MCVR_MIXIN_JAR" -d build/classes src/*.java
jar cf build/mcvr-vs2.jar -C build/classes org -C resources fabric.mod.json -C resources mcvr-vs2.mixins.json -C .. LICENSE
