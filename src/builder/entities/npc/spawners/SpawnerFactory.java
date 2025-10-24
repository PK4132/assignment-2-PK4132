package builder.entities.npc.spawners;

import builder.entities.npc.enemies.EnemyManager;
import builder.world.OverlayBuilder;
import builder.world.SpawnerDetails;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * The following class is a Spawner Factory class that creates spawners based on the different
 * types of details inputted. It uses a map to associate spawner types and their corresponding
 * creation methods.
 */
public class SpawnerFactory {
    //Creates a map to associate spawner types with their creation functions
    private final Map<String, Function<SpawnerDetails, Spawner>> spawnerCreators;

    /**
     * The following Constructor initializes a new SpawnerFactory instance and sets up
     * the mapping between spawner types and their respective creation functions.
     */
    public SpawnerFactory() {
        spawnerCreators = new HashMap<>();
        spawnerCreators.put("magpiespawner", this::createMagpieSpawner);
        spawnerCreators.put("eaglespawner", this::createEagleSpawner);
        spawnerCreators.put("pigeonspawner", this::createPigeonSpawner);
    }

    /**
     * Private helper method to create a MagpieSpawner.
     * @param details - the details of the spawner
     * @return - a new spawner instance
     */
    private Spawner createMagpieSpawner(SpawnerDetails details) {
        return new MagpieSpawner(details.getX(), details.getY(), details.getDuration());
    }

    /**
     * Private helper method to create an EagleSpawner.
     * @param details - the details of the spawner
     * @return - a new spawner instance
     */
    private Spawner createEagleSpawner(SpawnerDetails details) {
        return new EagleSpawner(details.getX(), details.getY(), details.getDuration());
    }

    /**
     * Private helper method to create a PigeonSpawner.
     * @param details - the details of the spawner
     * @return - a new spawner instance
     */
    private Spawner createPigeonSpawner(SpawnerDetails details) {
        return new PigeonSpawner(details.getX(), details.getY(), details.getDuration());
    }

    /**
     * The following function creates a spawner instance based on the type and details.
     * @param type - the type of spawner (e.g. "magpiespawner")
     * @param details - the details of the spawner
     * @return a new spawner instance
     * @throws IllegalArgumentException if the spawner type is not in the map
     */
    public Spawner createSpawner(String type, SpawnerDetails details) {
        Function<SpawnerDetails, Spawner> creator = spawnerCreators.get(type.toLowerCase());
        if (creator == null) {
            throw new IllegalArgumentException("Unknown spawner type: " + type);
        }
        return creator.apply(details);
    }

    /**
     * The following function loads spawners into the enemy manager based on the details provided.
     * @param detailsContent - the details of the spawner
     * @param enemyManager - the enemy manager which will receive the spawners
     * @throws IOException if the details are invalid.
     */
    public void loadSpawners(String detailsContent, EnemyManager enemyManager)
            throws IOException {
        for (String spawnerType : spawnerCreators.keySet()) {
            List<SpawnerDetails> spawnPoints =
                    OverlayBuilder.getEnemySpawnDetailsFromString(spawnerType, detailsContent);

            for (SpawnerDetails details : spawnPoints) {
                enemyManager.add(createSpawner(spawnerType, details));
            }
        }
    }
}