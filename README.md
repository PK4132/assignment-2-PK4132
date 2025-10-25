Document your refactoring choices here. Delete this file if you choose to use a PDF or txt file format instead.

Eagle
- Added a getter method for the amount of food the eagle has stolen - easier for JUnit tests.

Pigeon
- Created private helper methods to make the tick function easier to read
- Method 1: findCabbages(game). Goes through all the tiles to see if their stacked entities contains a cabbage.
- Method 2: findClosestTile(tiles). Loops through a list of tiles to see which one is the closest to the pigeon.
- Method 3: removeCabbageOnTile(tile). Marks the cabbage for removal on the tile.
- In tick, all 3 methods are called upon to ensure the Pigeon finds the closest cabbage and removes it provided there are no obstacles in the way.

Magpie
- Added a getter method for the amount of coins the magpie has stolen - easier for JUnit tests.

Enemy
- Added the trackedTarget variable in Enemy rather than having each individual one in Magpie, Pigeon and Eagle. Created Getter and Setter methods for them and used the setter methods in each of the enemy's constructors. Added the spawnX, spawnY and boolean variable attacking into Enemy and created Getter and Setter methods for each one. This helps with the SRP (less duplicate variables) and with Information Hiding.
- Added precondition for Setter methods for initialSpawnX and initialSpawnY to ensure neither are negative. This helps with contract programming.
- New Method: attack(trackedTarget, art). Calls upon changeDirection and changeSprite to go to the following target.

NPC
- Created several helper methods to shorten the code length in Eagle, Pigeon, Magpie and GuardBee.
- Method 1: changeDirection(targetX, targetY). Changes the NPC's direction depending on where it is relative to those coordinates
- Method 2: changeSprite(targetY, art). Changes the NPC's Sprite to be up or down whether it is above/below the target
- Method 3: isClose(positionX, positionY, engine). Checks if NPC is within a tile's distance from those coordinates
- Method 4: returnToSpawn(engine, spawnX, spawnY, art). Calls upon ChangeDirection and changeSprite and isClose to return to the point and then is marked for removal
- Method 5: checkLifeSpan(lifespan). Checks if the timer is finished. If so, NPC is marked for removal
- These 5 methods significantly improve the readability and cohesion of the 3 birds and the GuardBee tick methods. These 5 methods also have singular purposes (SRP) and help with method decomposition.

HelpSpawner
- Class was created as a helper class to handle all the common methods between the 3 spawners. This ensured that the amount of code for EagleSpawner, MagpieSpawner and PigeonSpawner was drastically shortened. This relates to the Single Responsibility Principle (SRP) and Extract Class as it is now easier to add new types of Spawners. Also improves the cohesion of each of the 3 Spawners.

SpawnerConstants
- Class was created to hold the timer intervals of the 3 spawners, Beehive and scarecrow. This gives the class one responsibility (SRP) and makes it easier to change any of the intervals in the future.

OverlayBuilder
- Added a private helper method extractIntFromChunk(chunk, index) which takes the value after the colon (:). This is an example of extract method refactoring and SRP
- Created a new method getEnemySpawnDetailsFromString which now requires an extra input which is the type of spawner. This prevents having 3 methods of just repeated code and makes it easier to add future spawners as before you would have needed to make an extra method of the same code.

SpawnerFactory
- Created a new class which helps create new Spawners. This class has one sole purpose (SRP) and it also makes it easier to add future spawners as you would only need to update SpawnerFactory, SpawnerConstants and HelpSpawner.

JavaBeanFarm
- Added two private helper methods
- Method 1: initialiseInventory(playerDetails, dimensions) creates a new instance of inventory
- Method 2: initialiseCabbages(detailsContent, dimensions, playerDetails) creates cabbages for the world
- Both helper methods improve the cohesion of the JavaBeanFarm constructor and also both methods have singular purposes which helps with SRP.
- Also uses the SpawnerFactory which significantly improves the cohesion of the constructor again rather than having repeated code of creating spawners.
- JavaBeanFarm also doesn't need to know how to construct spawners (SRP) as that job is entrusted to the SpawnerFactory in this case.

NpcManager
- Made the list of NPCs private for information hiding purposes but added a getter method. Also increases flexibility

EnemyManager
- Made the list of Enemies private for information hiding purposes but added a getter method. Also increases flexibility.

