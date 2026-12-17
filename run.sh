#!/bin/sh
exec java -Dfile.encoding=UTF-8 -jar "$(dirname "$0")/DungeonMaster.jar" "$@"
