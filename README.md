# CMPT276F25_Group11
# SpacEscape (CMPT 276 - Group 11)

## 1. Project Overview
SpacEscape is a 2D maze-style game developed for CMPT 276 Phase 3. 
The player navigates through the map, avoids aliens, collects items, and reaches the goal before the timer runs out.

## 2. Build, Run, and Test

### Requirements
- Java 21+
- Maven 3.9+

### Build the Project
Compile all source code:
```bash
mvn clean compile
```

### Run Tests
Execute all unit tests:
```bash
mvn test
```

View test coverage report (after running tests):
```bash
open target/site/jacoco/index.html
```

### Create Executable JAR
Build the project and create runnable JAR files:
```bash
mvn clean package
```

This creates two JAR files in the `target/` directory:
- `Group11-GameProject-1.0-SNAPSHOT.jar` — Regular JAR
- `Group11-GameProject-1.0-SNAPSHOT-jar-with-dependencies.jar` — Executable fat JAR (includes all dependencies)

### Run the Game

**Option 1: Run from executable JAR (recommended)**
```bash
java -jar target/Group11-GameProject-1.0-SNAPSHOT-jar-with-dependencies.jar
```

**Option 2: Run directly with Maven**
```bash
mvn exec:java -Dexec.mainClass="Game.Main"
```

**Option 3: Run after compiling**
```bash
mvn compile exec:java
```

### Generate Javadocs
Generate API documentation from Javadoc comments:
```bash
mvn javadoc:javadoc
```

Documentation will be generated in `target/site/apidocs/index.html`

To view the generated Javadocs:
```bash
open target/site/apidocs/index.html
```

### Full Build Pipeline
To compile, test, package, and generate documentation in one command:
```bash
mvn clean package javadoc:javadoc
```

This will:
1. Clean previous builds
2. Compile the source code
3. Run all tests
4. Generate test coverage reports
5. Create executable JAR files
6. Generate Javadoc documentation

## 3. Game Controls
- **Arrow Up / Arrow Down** — Toggle gravity (up/down)  
- **A / D** — Move left / right  
- **P** — Pause  

## 4. Features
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

## 5. Project Structure
```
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
```

## 6. Testing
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

## 7. Known Issues
- Alien animation may be slightly abrupt  
- Aliens can occasionally get stuck against certain tile edges  
- Some tile map layouts may produce unexpected collision interactions  

## 8. Future Improvements
- Additional enemy types with improved AI  
- More item types and environmental hazards  
- Enhanced animations and sound effects   
- Ranking system enhancements  

## 9. Credits
CMPT 276 — Group 11  
Fall 2025

