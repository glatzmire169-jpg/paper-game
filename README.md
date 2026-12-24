# PaperGame Simulator (Fabric 1.21.11)

A standalone simulation. It does not read or change anything on a server.

## Build
Needs JDK 21, Gradle 9.2.1 and internet access for the first build.

    gradle wrapper --gradle-version 9.2.1
    ./gradlew build          (Windows: gradlew.bat build)

Output: build/libs/papergame-simulator-1.0.0.jar (not the -sources jar).

## Install
1. Install Fabric Loader for 1.21.11 (0.18.4 or newer).
2. Put Fabric API for 1.21.11 and the built jar into .minecraft/mods.
3. Join a world and press Right Shift. Rebind under Options > Controls > Key Binds.

## Rules
Numbers are 1-9, higher wins, equal is a tie. The slider sets the chance that
Side B wins. Of the other rounds, 20% are ties and 80% are Side A wins.
Settings are saved in config/papergame.json. Counters reset when the game closes.
