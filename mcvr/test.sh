#!/bin/sh
set -eu
loader=$1
root=$(dirname "$0")
mkdir -p "$root/build/probe"
javac --release 17 -proc:none -cp "$loader" -d "$root/build/probe" "$root/test/Probe.java"
jar cf "$root/build/probe.jar" -C "$root/build/probe" mcvr -C "$root/test" fabric.mod.json
