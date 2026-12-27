# FloodPatrol: 2D Flood Rescue Strategy Game

FloodPatrol is a turn-based 2D rescue strategy game built with **Java 17**, **JavaFX 21**, **Maven**, and **JUnit 5**. Modeled as a Capacitated Vehicle Routing Problem on a dynamic flooded barangay graph, players dispatch Rescuer `R1` (Officer Cruz) from the dry Evacuation Center (`EVAC SAFE`), board the moored Rescue Boat (capacity: 2 residents), extract stranded victims from house rooftops using the permanent Rescue Ladder, and ferry them back to `EVAC SAFE` before the Danger Meter hits 100% or the turn budget expires.

## Object-Oriented Design Architecture

* **Encapsulation:** `MapTile`, `Inventory`, `FloodSystem`, `Rescuer`, and `ScoreManager` keep all state fields `private` with validated accessors and mutators.
* **Inheritance:**
  * Abstract `RescueEquipment` extended by `RescueLadder`, `RescueRope`, `RescueBoat`, and `ClearingTool`.
  * Abstract `Obstacle` extended by `Debris`, `DeepWater`, and `DamagedBridge`.
* **Polymorphism:** `GameController` invokes `equipment.deploy(...)` on `RescueEquipment` references without `instanceof` conditionals, and `MapTile` queries `obstacle.isPassableOnFoot()` and `obstacle.isPassableByBoat()`.
* **Abstraction:** The `com.floodpatrol.model` and `com.floodpatrol.game` packages contain zero `javafx.*` imports, isolating domain rules from rendering and UI.

## Controls

* **Navigate Streets & River Channels:** Click an adjacent highlighted tile or use `W A S D` / Arrow keys.
* **Rescue Rooftop Victims:** Click directly on an adjacent rooftop victim (or click `Use Ladder` / press `L`) to bring them down onto your boat or escort squad (1 turn).
* **Rescue Boat Operations:** Step onto the moored Rescue Boat outside `EVAC SAFE` to board automatically, click `Use Boat` (`B`) to deploy a spare boat, or click `Disembark` (`E`) / step into `EVAC SAFE` to moor and unload passengers.
* **End Turn:** Click `End Turn` or press `SPACE`.
