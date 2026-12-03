# FloodPatrol

A turn-based 2D rescue strategy game in object-oriented Java 17. Play it in a JavaFX window, or in the console if JavaFX is not installed.

You lead rescue teams through a flooding neighbourhood. Each turn you do one action (move, use a tool, clear debris). Then the flood rises. Walk the target number of residents to the safe zone before the turns run out or the Danger Meter reaches 100.

## Run it

### With JavaFX (window)

You need JDK 17 or newer and Maven.

```
mvn javafx:run
```

Options go after `-Djavafx.args`, for example `mvn javafx:run -Djavafx.args="--level=2"`.

If the window cannot open (no JavaFX, no screen), `app.Main` prints a message and starts the console game instead.

### Console only (no Maven, no JavaFX)

You need JDK 17 or newer. From the project folder:

```
mkdir out
javac --release 17 -d out @console-sources.txt
java -cp out app.Main --console
```

`console-sources.txt` lists every file that does not need JavaFX. The command works the same on Windows, macOS and Linux.

Options: `--console` (skip the window), `--level=N` (start on level 1, 2 or 3), `--all` (use Full Rescue mode), `--help`.

### Check that everything works

```
mkdir out
javac --release 17 -d out @test-sources.txt
java -cp out SelfCheck
```

`mvn test` runs the same checks. `SelfCheck` plays all three standard levels with planned winning moves, tests Full Rescue settings and objective behavior, and completes all 5 residents in Level 1 in Full Rescue mode (40 of 44 turns). It also checks loss rules, inventory, danger limits, the checked exception, and OOP rules (all fields private, no JavaFX in `model` or `game`, no `instanceof`).

## How to play

| Level | Name | Rescue | Turns | Danger per turn | Water rises every |
|---|---|---|---|---|---|
| 1 | Barangay Street | 3 residents | 20 | +2 | 5 turns |
| 2 | Riverside Homes | 4 residents | 25 | +3 | 4 turns |
| 3 | Typhoon Peak | 6 residents | 25 | +4 | 3 turns |

The start menu has a **Full Rescue** checkbox. Standard mode keeps the table above unchanged. Full Rescue mode aims to save every resident on the map (5, 6 or 8, depending on the level), adds 24 turns, increases the water-rise interval by three turns, and uses +1 Danger per turn. These are initial challenge-mode settings and should be play-tested and tuned separately from standard mode.

For console play, pass `--all`, for example `java -cp out app.Main --console --all --level=1`.

- One action uses one turn. If the rules refuse an action, nothing changes and no turn is used.
- After your action the flood advances. Danger goes up by the level's amount. Water rises on its schedule, and any dry tile whose height is below the water level floods.
- If floodwater reaches a resident who is not rescued yet, Danger goes up by 10 more, once for each resident.
- A rescuer has 2 spaces (see "Residents" below). Walk onto a resident to pick them up. Step on the safe zone to drop them off. Only one rescuer fits on a tile, so a rescuer who stays on the safe zone blocks that tile.
- In standard mode, you win when the level's rescue target is met. In Full Rescue mode, you must rescue every resident on the map.

### Residents

Every level has more people on the map than you need to rescue, so you choose who to save first. The people who are not rescued can still be reached by the water, which adds Danger.

| Resident | Space needed | Points (times the level number) | Notes |
|---|---|---|---|
| Child | 1 | 150 | Worth extra points |
| Adult | 1 | 100 | The base amount |
| Senior citizen | 2 | 200 | Needs support, so a rescuer who carries a senior citizen has no room for anyone else |

If a rescuer has no room for a waiting resident, the game says so, and the resident stays where they are. Take your group to the safe zone, then come back.

| Level | People on the map | Mix |
|---|---|---|
| 1 | 5 | 2 adults, 2 children, 1 senior citizen |
| 2 | 6 | 2 adults, 3 children, 1 senior citizen |
| 3 | 8 | 3 adults, 3 children, 2 senior citizens |

### Tools

| Tool | Cost | What it does |
|---|---|---|
| Rescue Ladder | 2 | Reaches a resident on a roof next to you, or secures a damaged bridge next to you |
| Rescue Rope | 1 | Pulls a resident across a gap, 2 tiles away in a straight line. Also secures a damaged bridge |
| Rescue Boat | 3 | Launches into floodwater or deep water next to you. The rescuer keeps the boat for the level |
| Sandbags | 1 | Keeps one dry tile free of water for 3 turns |
| Clearing Tools | 1 | Break debris next to you (big debris needs 2 hits) |

Walking into floodwater is not allowed without a boat. Deep water, debris and damaged bridges block the way until you deal with them.

### Controls (window)

- Click a tile next to your rescuer to move, or press W A S D or the arrow keys.
- Q (or Tab) switches rescuer.
- Keys 1 to 6 pick a tool. Then click the tile to use it on. Esc goes back to Move.
- Hover a tile to read what is on it. Each resident on the map shows a letter and number (C1 child, A2 adult, S3 senior citizen), and the side panel has a short key.
- An orange frame on a tile means it floods at the next rise.

### Commands (console)

```
w a s d          move the active rescuer
move X Y         move to a next-door tile
who N            control rescuer N
ladder X Y       use a tool on a tile (also: rope, boat, sandbag)
clear X Y        break debris next to you
people           list every resident, what they need and where they are
map  help  restart  next  quit
```

The map shows dry ground as its height number, `~` floodwater, `#` buildings, `S` the safe zone, `D` debris, `W` deep water, `X` a damaged bridge, `=` sandbags and `R1 R2` the rescuers. Residents show a letter for the kind and their number: `c1` a child, `a2` an adult, `s3` a senior citizen. A `^` in front (`^c1`) means the resident waits on a roof. Type `people` to see who each number is.

## How the code follows the proposal

```
src/main/java
  model/   the rules and the data (no JavaFX imports)
  game/    GameController and the turn loop
  ui/      JavaFX screens and the console view (only show the model and send Actions)
  app/     Main, the launcher with the console fallback
src/test/java/SelfCheck.java
```

| Pillar | Where to see it |
|---|---|
| Encapsulation | Every field in every class is private. `Inventory` changes only through `addEquipment()` and `useEquipment()` and never drops below zero. `FloodSystem` keeps Danger from 0 to 100. |
| Inheritance | `RescueEquipment` is extended by `RescueLadder`, `RescueRope`, `RescueBoat`, `SandbagBarrier`. `Obstacle` is extended by `Debris`, `DeepWater`, `DamagedBridge`. `Resident` is extended by `Child`, `Adult`, `SeniorCitizen`. |
| Polymorphism | `DeployAction` calls `tool.deploy(...)` and `MapTile.allowsEntry()` calls `obstacle.canPass(...)`, whatever the subclass. The game never checks types. `ScoreManager.addPoints()` is overloaded. The `Action` classes (`MoveAction`, `DeployAction`, `ClearDebrisAction`) are chosen by the player and run by the controller the same way. |
| Abstraction | `RescueEquipment` and `Obstacle` only set the contract (`deploy()`, `getFailMessage()`, `canPass()`, `getHint()`). They hold no game loop. |

Other design notes:

- `GameController` tells views about changes through the `GameListener` interface (observer pattern). Views never change the model themselves.
- `InvalidMoveException` is a checked exception thrown by `GridMap.moveRescuer()` for moves off the map, moves farther than one tile, moves onto another rescuer, and moves into blocked or flooded tiles.
- `TileState` is an enum with `SAFE`, `FLOODED`, `BLOCKED`, `OCCUPIED`. A tile keeps its ground state and an occupied flag, so a rescuer standing on a tile does not erase whether it is flooded.
- Levels are drawn as text maps inside `Level`, so you can edit or add a level by changing a few lines. In those maps `0-9` is dry ground (the digit is its height), `a-j` is dry ground with a resident (the letter sets the height, a = 0 up to j = 9), `S` is the safe zone, `#` is a wall, `~` is floodwater, `W` is deep water, `X` is a damaged bridge, `D` and `B` are small and big debris, `H` is a house with a resident on the roof, and `r` is a rescuer. Each level also has a short string of letters that says who the residents are, in reading order (left to right, top to bottom): `C` child, `A` adult, `S` senior citizen. For example `"ACS"` is an adult, then a child, then a senior citizen. `Level` checks that the string and the map have the same number of residents.
- To add a new kind of person, extend `Resident`, answer its four abstract questions (type name, space needed, points, call for help), and add a letter in `Level.createResident()`.

## Tested here, and not tested here

Tested here: the model, game and console code compile with JDK 21 using `--release 17`, and `SelfCheck` passes 52 checks (including a scripted Level 1 Full Rescue run that saves all five residents). The console launcher was also smoke-tested in standard and Full Rescue mode.

Not tested in this revision: the JavaFX screens were not compiled or launched because Maven and JavaFX dependencies were unavailable. The current console/model tests do not validate the new JavaFX checkbox or visual layout. Run `mvn javafx:run` to check the window, then playtest Full Rescue Levels 2 and 3 before treating their balance as final. The `javac` commands above are the tested way to build and check the console game.
