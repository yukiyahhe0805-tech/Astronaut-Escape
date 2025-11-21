# CMPT276F25_Group11
# SpacEscape (CMPT 276 - Group 11)

## 1. Project Overview
SpacEscape is a 2D maze-style game developed for CMPT 276 Phase 3. 
The player navigates through the map, avoids aliens, collects items, and reaches the goal before the timer runs out.

## 2. How to Run
### Requirements
- Java 21+
- Maven 3.9+

### Run Instructions
1. Clone the repository  
2. Open terminal at project root  
3. Run:

## Controls
- Arrow Up / Arrow Down — Toggle gravity (up/down)  
- A / D — Move left / right  
- P — Pause  

## Features
- Gravity-switch movement system  
- Alien enemy with chase AI, collision detection, and 2 HP damage  
- Player HP, stun effect, and invincibility window  
- Timer with start/stop/resume controls  
- Items: keys, doors, wrenches, wire traps, heart pickups  
- Multiple UI states:
  - Title  
  - Play  
  - Pause  
  - Game Over  
  - Name Entry  
  - Ranking  
- Tile-based world with obstacles  
- Sprite animations and sound feedback  

## Project Structure
/src/main/java/Game
    Main.java
    Board.java
    Player.java
    MON_Alien.java
    Entity.java
    CollisionChecker.java
    EventHandler.java
    ResourceSetter.java
    TileManager.java
    Tile.java
    UI.java
    Timer.java
    KeyHandler.java
    UtilityTool.java
    SuperObject.java
    OBJ_Key.java
    OBJ_Door.java
    OBJ_Heart.java
    OBJ_Wrench.java
    OBJ_WireTrap.java

/src/test/java/Game
    BoardIntegrationTest.java
    BoardTest.java
    CollisionCheckerTest.java
    EnemyTest.java
    KeyHandlerTest.java
    OBJ_WrenchTest.java
    PlayerTest.java
    TestableBoard.java
    TimerTest.java
    UITest.java

## Testing
This project uses **JUnit** for unit testing.

### Run Tests
mvn test

### Test Coverage Summary
Test Coverage Summary:
TileManager      – 55%
Board            – 70%
ResourceSetter   – 97%
OBJ_Items        – 90%+
CollisionChecker – 100%
UI               – 100%
MON_Alien        – 92%
Player           – 100%
Timer            – 97%
KeyHandler       – 96%   

Total coverage: 95%

## Known Issues
- Alien animation may be slightly abrupt  
- Aliens can occasionally get stuck against certain tile edges  
- Some tile map layouts may produce unexpected collision interactions  

## Future Improvements
- Additional enemy types with improved AI  
- More item types and environmental hazards  
- Enhanced animations and sound effects   
- Ranking system enhancements  

## Credits
CMPT 276 — Group 11  
Fall 2025

