@echo off
if not exist out mkdir out
javac -encoding UTF-8 --release 17 -d out src\game\*.java || exit /b 1
jar --create --file DungeonMaster.jar --main-class game.Main -C out .
