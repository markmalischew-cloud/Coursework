#!/bin/sh
set -e
rm -rf out && mkdir out
javac -encoding UTF-8 --release 17 -d out src/game/*.java
jar --create --file DungeonMaster.jar --main-class game.Main -C out .
